package com.thriftly.shoes.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.RangeSlider;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.thriftly.shoes.ProductDetailActivity;
import com.thriftly.shoes.R;
import com.thriftly.shoes.adapters.ProductAdapter;
import com.thriftly.shoes.models.Product;
import com.thriftly.shoes.utils.FirestoreHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Explore fragment with live search + filter by size, brand, and price range.
 */
public class ExploreFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private EditText etSearch;
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private ProgressBar progressBar;
    private ChipGroup chipGroupSize;
    private RangeSlider priceSlider;
    private Button btnApplyFilter, btnClearFilter;

    private List<Product> allProducts  = new ArrayList<>();
    private List<Product> filtered     = new ArrayList<>();
    private String selectedSize        = "";
    private float  minPrice            = 0f, maxPrice = 50000f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        etSearch       = view.findViewById(R.id.etSearch);
        recyclerView   = view.findViewById(R.id.rvExplore);
        progressBar    = view.findViewById(R.id.progressBar);
        chipGroupSize  = view.findViewById(R.id.chipGroupSize);
        priceSlider    = view.findViewById(R.id.priceSlider);
        btnApplyFilter = view.findViewById(R.id.btnApplyFilter);
        btnClearFilter = view.findViewById(R.id.btnClearFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductAdapter(getContext(), filtered, this);
        recyclerView.setAdapter(adapter);

        priceSlider.setValues(0f, 50000f);

        // Live search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Size chip selection
        chipGroupSize.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = view.findViewById(checkedIds.get(0));
                selectedSize = chip != null ? chip.getText().toString() : "";
            } else {
                selectedSize = "";
            }
        });

        btnApplyFilter.setOnClickListener(v -> {
            List<Float> vals = priceSlider.getValues();
            minPrice = vals.get(0);
            maxPrice = vals.get(1);
            applyFilters();
        });

        btnClearFilter.setOnClickListener(v -> clearFilters());

        loadAllProducts();
        return view;
    }

    private void loadAllProducts() {
        progressBar.setVisibility(View.VISIBLE);
        FirestoreHelper.getInstance().getAllProductsQuery()
                .get()
                .addOnSuccessListener(snapshots -> {
                    allProducts.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Product p = doc.toObject(Product.class);
                        p.setProductId(doc.getId());
                        allProducts.add(p);
                    }
                    applyFilters();
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().toLowerCase(Locale.ROOT).trim();
        filtered.clear();
        for (Product p : allProducts) {
            boolean matchesSearch = query.isEmpty()
                    || p.getName().toLowerCase(Locale.ROOT).contains(query)
                    || p.getBrand().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesSize  = selectedSize.isEmpty()
                    || p.getSize().equalsIgnoreCase(selectedSize);
            boolean matchesPrice = p.getPrice() >= minPrice && p.getPrice() <= maxPrice;
            if (matchesSearch && matchesSize && matchesPrice) filtered.add(p);
        }
        adapter.notifyDataSetChanged();
    }

    private void clearFilters() {
        selectedSize = "";
        minPrice = 0f; maxPrice = 50000f;
        chipGroupSize.clearCheck();
        priceSlider.setValues(0f, 50000f);
        etSearch.setText("");
        applyFilters();
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
        intent.putExtra("productId",   product.getProductId());
        intent.putExtra("name",        product.getName());
        intent.putExtra("brand",       product.getBrand());
        intent.putExtra("size",        product.getSize());
        intent.putExtra("price",       product.getPrice());
        intent.putExtra("condition",   product.getCondition());
        intent.putExtra("imageUrl",    product.getImageUrl());
        intent.putExtra("description", product.getDescription());
        intent.putExtra("sellerId",    product.getSellerId());
        intent.putExtra("sellerName",  product.getSellerName());
        startActivity(intent);
    }
}
