package com.thriftly.shoes.utils;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.thriftly.shoes.models.Order;
import com.thriftly.shoes.models.Product;
import com.thriftly.shoes.models.Review;
import com.thriftly.shoes.models.User;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class wrapping all Firestore CRUD operations for Thriftly.
 */
public class FirestoreHelper {
    private static FirestoreHelper instance;
    private final FirebaseFirestore db;

    // Collection names
    public static final String COL_USERS    = "users";
    public static final String COL_PRODUCTS = "products";
    public static final String COL_ORDERS   = "orders";
    public static final String COL_REVIEWS  = "reviews";
    public static final String COL_CARTS    = "carts";

    private FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
    }

    public static FirestoreHelper getInstance() {
        if (instance == null) instance = new FirestoreHelper();
        return instance;
    }

    // ─── Users ──────────────────────────────────────────────────────────────

    /** Save or update a user document */
    public Task<Void> saveUser(User user) {
        return db.collection(COL_USERS).document(user.getUserId()).set(user);
    }

    /** Fetch a single user by UID */
    public Task<com.google.firebase.firestore.DocumentSnapshot> getUser(String userId) {
        return db.collection(COL_USERS).document(userId).get();
    }

    /** Fetch all users (admin only) */
    public Task<com.google.firebase.firestore.QuerySnapshot> getAllUsers() {
        return db.collection(COL_USERS).get();
    }

    // ─── Products ───────────────────────────────────────────────────────────

    /** Add a new product – Firestore auto-generates the ID */
    public Task<DocumentReference> addProduct(Product product) {
        return db.collection(COL_PRODUCTS).add(product);
    }

    /** Fetch all products ordered by timestamp descending */
    public Query getAllProductsQuery() {
        return db.collection(COL_PRODUCTS).orderBy("timestamp",
                com.google.firebase.firestore.Query.Direction.DESCENDING);
    }

    /** Fetch products by a specific seller */
    public Query getProductsBySellerQuery(String sellerId) {
        return db.collection(COL_PRODUCTS).whereEqualTo("sellerId", sellerId);
    }

    /** Delete a product (admin or seller) */
    public Task<Void> deleteProduct(String productId) {
        return db.collection(COL_PRODUCTS).document(productId).delete();
    }

    // ─── Orders ─────────────────────────────────────────────────────────────

    /** Place an order */
    public Task<DocumentReference> addOrder(Order order) {
        return db.collection(COL_ORDERS).add(order);
    }

    /** Fetch all orders of the current user */
    public Query getUserOrdersQuery(String userId) {
        return db.collection(COL_ORDERS)
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING);
    }

    // ─── Reviews ────────────────────────────────────────────────────────────

    /** Add a review for a product */
    public Task<DocumentReference> addReview(Review review) {
        return db.collection(COL_REVIEWS).add(review);
    }

    /** Fetch all reviews for a specific product */
    public Query getProductReviewsQuery(String productId) {
        return db.collection(COL_REVIEWS).whereEqualTo("productId", productId);
    }

    // ─── Cart (subcollection: carts/{userId}/items/{productId}) ─────────────

    /** Return the cart items collection for a user */
    public CollectionReference getCartRef(String userId) {
        return db.collection(COL_CARTS).document(userId).collection("items");
    }

    /** Add item to cart */
    public Task<Void> addCartItem(String userId, com.thriftly.shoes.models.CartItem item) {
        return getCartRef(userId).document(item.getProductId()).set(item);
    }

    /** Remove an item from cart by productId */
    public Task<Void> removeCartItem(String userId, String productId) {
        return getCartRef(userId).document(productId).delete();
    }

    /** Clear the entire cart for a user */
    public void clearCart(String userId, com.google.android.gms.tasks.OnSuccessListener<Void> listener) {
        getCartRef(userId).get().addOnSuccessListener(snapshots -> {
            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                doc.getReference().delete();
            }
            listener.onSuccess(null);
        });
    }

    /** Fetch all cart items for a user */
    public Task<com.google.firebase.firestore.QuerySnapshot> getCartItems(String userId) {
        return getCartRef(userId).get();
    }
}
