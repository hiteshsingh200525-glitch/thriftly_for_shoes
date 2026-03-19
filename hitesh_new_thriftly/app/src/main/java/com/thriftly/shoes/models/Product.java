package com.thriftly.shoes.models;

import com.google.firebase.Timestamp;

/**
 * Represents a shoe listing stored in Firestore under "products/{productId}"
 */
public class Product {
    private String productId;
    private String name;
    private String brand;
    private String size;
    private double price;
    private String condition;   // e.g. "New", "Like New", "Good", "Fair"
    private String imageUrl;
    private String sellerId;
    private String sellerName;
    private String description;
    private Timestamp timestamp;

    // Required empty constructor for Firestore
    public Product() {}

    public Product(String name, String brand, String size, double price,
                   String condition, String imageUrl, String sellerId,
                   String sellerName, String description) {
        this.name = name;
        this.brand = brand;
        this.size = size;
        this.price = price;
        this.condition = condition;
        this.imageUrl = imageUrl;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.description = description;
        this.timestamp = Timestamp.now();
    }

    // Getters
    public String getProductId()  { return productId; }
    public String getName()       { return name; }
    public String getBrand()      { return brand; }
    public String getSize()       { return size; }
    public double getPrice()      { return price; }
    public String getCondition()  { return condition; }
    public String getImageUrl()   { return imageUrl; }
    public String getSellerId()   { return sellerId; }
    public String getSellerName() { return sellerName; }
    public String getDescription(){ return description; }
    public Timestamp getTimestamp(){ return timestamp; }

    // Setters
    public void setProductId(String productId)   { this.productId = productId; }
    public void setName(String name)             { this.name = name; }
    public void setBrand(String brand)           { this.brand = brand; }
    public void setSize(String size)             { this.size = size; }
    public void setPrice(double price)           { this.price = price; }
    public void setCondition(String condition)   { this.condition = condition; }
    public void setImageUrl(String imageUrl)     { this.imageUrl = imageUrl; }
    public void setSellerId(String sellerId)     { this.sellerId = sellerId; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public void setDescription(String description){ this.description = description; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
