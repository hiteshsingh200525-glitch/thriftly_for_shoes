package com.thriftly.shoes.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.thriftly.shoes.CartActivity;
import com.thriftly.shoes.ProductDetailActivity;
import com.thriftly.shoes.R;
import com.thriftly.shoes.adapters.ProductAdapter;
import com.thriftly.shoes.models.Product;
import com.thriftly.shoes.utils.FirestoreHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Home screen fragment — shows all shoe listings in a 2-column grid.
 */
public class HomeFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private List<Product> productList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView  = view.findViewById(R.id.rvProducts);
        progressBar   = view.findViewById(R.id.progressBar);
        swipeRefresh  = view.findViewById(R.id.swipeRefresh);
        ImageButton btnCart = view.findViewById(R.id.btnCart);

        // 2-column grid layout
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new ProductAdapter(getContext(), productList, this);
        recyclerView.setAdapter(adapter);

        btnCart.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CartActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadProducts);

        loadProducts();
        return view;
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        FirestoreHelper.getInstance().getAllProductsQuery()
                .get()
                .addOnSuccessListener(snapshots -> {
                    productList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Product p = doc.toObject(Product.class);
                        p.setProductId(doc.getId());
                        productList.add(p);
                    }
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(getContext(), "Failed to load products: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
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
