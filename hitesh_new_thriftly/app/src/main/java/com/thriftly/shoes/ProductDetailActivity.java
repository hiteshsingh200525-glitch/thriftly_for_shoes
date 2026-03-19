package com.thriftly.shoes;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.thriftly.shoes.adapters.ReviewAdapter;
import com.thriftly.shoes.models.CartItem;
import com.thriftly.shoes.models.Order;
import com.thriftly.shoes.models.Review;
import com.thriftly.shoes.utils.FirebaseAuthHelper;
import com.thriftly.shoes.utils.FirestoreHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows full product details with Add-to-Cart, Buy Now, and Review functionality.
 */
public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProduct;
    private TextView tvName, tvBrand, tvSize, tvPrice, tvCondition, tvDescription, tvSeller;
    private Button btnAddToCart, btnBuyNow, btnWriteReview;
    private RecyclerView rvReviews;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList = new ArrayList<>();

    private String productId, name, brand, size, condition, imageUrl, description,
            sellerId, sellerName;
    private double price;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Retrieve extras
        productId   = getIntent().getStringExtra("productId");
        name        = getIntent().getStringExtra("name");
        brand       = getIntent().getStringExtra("brand");
        size        = getIntent().getStringExtra("size");
        price       = getIntent().getDoubleExtra("price", 0);
        condition   = getIntent().getStringExtra("condition");
        imageUrl    = getIntent().getStringExtra("imageUrl");
        description = getIntent().getStringExtra("description");
        sellerId    = getIntent().getStringExtra("sellerId");
        sellerName  = getIntent().getStringExtra("sellerName");

        // Bind views
        ivProduct      = findViewById(R.id.ivProduct);
        tvName         = findViewById(R.id.tvName);
        tvBrand        = findViewById(R.id.tvBrand);
        tvSize         = findViewById(R.id.tvSize);
        tvPrice        = findViewById(R.id.tvPrice);
        tvCondition    = findViewById(R.id.tvCondition);
        tvDescription  = findViewById(R.id.tvDescription);
        tvSeller       = findViewById(R.id.tvSeller);
        btnAddToCart   = findViewById(R.id.btnAddToCart);
        btnBuyNow      = findViewById(R.id.btnBuyNow);
        btnWriteReview = findViewById(R.id.btnWriteReview);
        rvReviews      = findViewById(R.id.rvReviews);

        // Populate fields
        tvName.setText(name);
        tvBrand.setText("Brand: " + brand);
        tvSize.setText("Size: " + size);
        tvPrice.setText("₹" + String.format("%.0f", price));
        tvCondition.setText("Condition: " + condition);
        tvDescription.setText(description);
        tvSeller.setText("Sold by: " + sellerName);
        Glide.with(this).load(imageUrl).placeholder(R.drawable.ic_shoe_placeholder).into(ivProduct);

        // Back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(name);
        }

        // Reviews
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        reviewAdapter = new ReviewAdapter(this, reviewList);
        rvReviews.setAdapter(reviewAdapter);
        loadReviews();

        // Add to cart
        btnAddToCart.setOnClickListener(v -> addToCart());

        // Buy now → place order directly
        btnBuyNow.setOnClickListener(v -> placeOrder());

        // Review dialog
        btnWriteReview.setOnClickListener(v -> showReviewDialog());
    }

    private void addToCart() {
        String userId = FirebaseAuthHelper.getInstance().getCurrentUserId();
        if (userId == null) { toastNotLoggedIn(); return; }

        CartItem item = new CartItem(productId, name, imageUrl, price, brand, size);
        FirestoreHelper.getInstance().addCartItem(userId, item)
                .addOnSuccessListener(v ->
                        Toast.makeText(this, "Added to cart 🛒", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void placeOrder() {
        String userId = FirebaseAuthHelper.getInstance().getCurrentUserId();
        if (userId == null) { toastNotLoggedIn(); return; }

        Order order = new Order(userId, productId, name, imageUrl, price);
        FirestoreHelper.getInstance().addOrder(order)
                .addOnSuccessListener(ref ->
                        Toast.makeText(this, "Order placed! 🎉", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Order failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    private void loadReviews() {
        FirestoreHelper.getInstance().getProductReviewsQuery(productId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    reviewList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Review r = doc.toObject(Review.class);
                        r.setReviewId(doc.getId());
                        reviewList.add(r);
                    }
                    reviewAdapter.notifyDataSetChanged();
                });
    }

    private void showReviewDialog() {
        String userId = FirebaseAuthHelper.getInstance().getCurrentUserId();
        if (userId == null) { toastNotLoggedIn(); return; }

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_review);
        dialog.getWindow().setLayout(
                android.view.WindowManager.LayoutParams.MATCH_PARENT,
                android.view.WindowManager.LayoutParams.WRAP_CONTENT);

        RatingBar ratingBar     = dialog.findViewById(R.id.ratingBar);
        TextInputEditText etComment = dialog.findViewById(R.id.etComment);
        Button btnSubmit        = dialog.findViewById(R.id.btnSubmitReview);
        Button btnCancel        = dialog.findViewById(R.id.btnCancelReview);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSubmit.setOnClickListener(v -> {
            float rating  = ratingBar.getRating();
            String comment = etComment.getText() != null
                    ? etComment.getText().toString().trim() : "";
            // Fetch userName then save review
            FirestoreHelper.getInstance().getUser(userId)
                    .addOnSuccessListener(doc -> {
                        String userName = doc.getString("name");
                        Review review = new Review(userId, userName, productId, rating, comment);
                        FirestoreHelper.getInstance().addReview(review)
                                .addOnSuccessListener(ref -> {
                                    Toast.makeText(this, "Review submitted!", Toast.LENGTH_SHORT).show();
                                    loadReviews();
                                    dialog.dismiss();
                                });
                    });
        });
        dialog.show();
    }

    private void toastNotLoggedIn() {
        Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
