package com.thriftly.shoes.models;

import com.google.firebase.Timestamp;

/**
 * Represents a placed order stored in Firestore under "orders/{orderId}"
 */
public class Order {
    private String orderId;
    private String userId;
    private String productId;
    private String productName;
    private String productImageUrl;
    private double totalPrice;
    private String status;   // "Placed" | "Completed"
    private Timestamp timestamp;

    // Required empty constructor for Firestore
    public Order() {}

    public Order(String userId, String productId, String productName,
                 String productImageUrl, double totalPrice) {
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.productImageUrl = productImageUrl;
        this.totalPrice = totalPrice;
        this.status = "Placed";
        this.timestamp = Timestamp.now();
    }

    // Getters
    public String getOrderId()          { return orderId; }
    public String getUserId()           { return userId; }
    public String getProductId()        { return productId; }
    public String getProductName()      { return productName; }
    public String getProductImageUrl()  { return productImageUrl; }
    public double getTotalPrice()       { return totalPrice; }
    public String getStatus()           { return status; }
    public Timestamp getTimestamp()     { return timestamp; }

    // Setters
    public void setOrderId(String orderId)                { this.orderId = orderId; }
    public void setUserId(String userId)                  { this.userId = userId; }
    public void setProductId(String productId)            { this.productId = productId; }
    public void setProductName(String productName)        { this.productName = productName; }
    public void setProductImageUrl(String productImageUrl){ this.productImageUrl = productImageUrl; }
    public void setTotalPrice(double totalPrice)          { this.totalPrice = totalPrice; }
    public void setStatus(String status)                  { this.status = status; }
    public void setTimestamp(Timestamp timestamp)         { this.timestamp = timestamp; }
}
