package com.thriftly.shoes.models;

/**
 * Represents a cart item stored in Firestore under "carts/{userId}/items/{productId}"
 */
public class CartItem {
    private String productId;
    private String name;
    private String imageUrl;
    private double price;
    private String brand;
    private String size;

    // Required empty constructor for Firestore
    public CartItem() {}

    public CartItem(String productId, String name, String imageUrl,
                    double price, String brand, String size) {
        this.productId = productId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.price = price;
        this.brand = brand;
        this.size = size;
    }

    // Getters
    public String getProductId() { return productId; }
    public String getName()      { return name; }
    public String getImageUrl()  { return imageUrl; }
    public double getPrice()     { return price; }
    public String getBrand()     { return brand; }
    public String getSize()      { return size; }

    // Setters
    public void setProductId(String productId){ this.productId = productId; }
    public void setName(String name)          { this.name = name; }
    public void setImageUrl(String imageUrl)  { this.imageUrl = imageUrl; }
    public void setPrice(double price)        { this.price = price; }
    public void setBrand(String brand)        { this.brand = brand; }
    public void setSize(String size)          { this.size = size; }
}
