package com.thriftly.shoes;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.thriftly.shoes.adapters.CartAdapter;
import com.thriftly.shoes.models.CartItem;
import com.thriftly.shoes.models.Order;
import com.thriftly.shoes.utils.FirebaseAuthHelper;
import com.thriftly.shoes.utils.FirestoreHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart screen — shows items in cart, total price, and allows placing an order.
 */
public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemRemoveListener {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvTotal, tvEmpty;
    private Button btnPlaceOrder;
    private List<CartItem> cartItems = new ArrayList<>();

    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Cart");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        userId = FirebaseAuthHelper.getInstance().getCurrentUserId();

        recyclerView   = findViewById(R.id.rvCart);
        progressBar    = findViewById(R.id.progressBar);
        tvTotal        = findViewById(R.id.tvTotal);
        tvEmpty        = findViewById(R.id.tvEmpty);
        btnPlaceOrder  = findViewById(R.id.btnPlaceOrder);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, cartItems, this);
        recyclerView.setAdapter(adapter);

        loadCartItems();

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadCartItems() {
        if (userId == null) return;
        progressBar.setVisibility(View.VISIBLE);
        FirestoreHelper.getInstance().getCartItems(userId)
                .addOnSuccessListener(snapshots -> {
                    cartItems.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        CartItem item = doc.toObject(CartItem.class);
                        cartItems.add(item);
                    }
                    adapter.notifyDataSetChanged();
                    updateTotal();
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(cartItems.isEmpty() ? View.VISIBLE : View.GONE);
                    btnPlaceOrder.setEnabled(!cartItems.isEmpty());
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading cart: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) total += item.getPrice();
        tvTotal.setText("Total: ₹" + String.format("%.0f", total));
    }

    private void placeOrder() {
        if (cartItems.isEmpty()) return;
        progressBar.setVisibility(View.VISIBLE);
        btnPlaceOrder.setEnabled(false);

        // Create one order per cart item
        final int[] pending = {cartItems.size()};
        for (CartItem item : cartItems) {
            Order order = new Order(userId, item.getProductId(), item.getName(),
                    item.getImageUrl(), item.getPrice());
            FirestoreHelper.getInstance().addOrder(order)
                    .addOnSuccessListener(ref -> {
                        pending[0]--;
                        if (pending[0] == 0) {
                            // All orders placed → clear cart
                            FirestoreHelper.getInstance().clearCart(userId, v -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "✅ Order placed successfully!", Toast.LENGTH_LONG).show();
                                finish();
                            });
                        }
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnPlaceOrder.setEnabled(true);
                        Toast.makeText(this, "Order failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onRemoveItem(CartItem item, int position) {
        FirestoreHelper.getInstance().removeCartItem(userId, item.getProductId())
                .addOnSuccessListener(v -> {
                    cartItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateTotal();
                    tvEmpty.setVisibility(cartItems.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
