package com.thriftly.shoes.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.thriftly.shoes.R;
import com.thriftly.shoes.adapters.OrderAdapter;
import com.thriftly.shoes.models.Order;
import com.thriftly.shoes.utils.FirebaseAuthHelper;
import com.thriftly.shoes.utils.FirestoreHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Orders fragment — displays a list of orders the current user has placed.
 */
public class OrdersFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private List<Order> orderList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        recyclerView = view.findViewById(R.id.rvOrders);
        progressBar  = view.findViewById(R.id.progressBar);
        tvEmpty      = view.findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(getContext(), orderList);
        recyclerView.setAdapter(adapter);

        loadOrders();
        return view;
    }

    private void loadOrders() {
        String userId = FirebaseAuthHelper.getInstance().getCurrentUserId();
        if (userId == null) return;

        progressBar.setVisibility(View.VISIBLE);
        FirestoreHelper.getInstance().getUserOrdersQuery(userId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    orderList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Order o = doc.toObject(Order.class);
                        o.setOrderId(doc.getId());
                        orderList.add(o);
                    }
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Failed to load orders: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
