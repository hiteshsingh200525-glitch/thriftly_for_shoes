package com.thriftly.shoes.models;

/**
 * Represents a product review stored in Firestore under "reviews/{reviewId}"
 */
public class Review {
    private String reviewId;
    private String userId;
    private String userName;
    private String productId;
    private float rating;      // 1.0 – 5.0
    private String comment;

    // Required empty constructor for Firestore
    public Review() {}

    public Review(String userId, String userName, String productId, float rating, String comment) {
        this.userId = userId;
        this.userName = userName;
        this.productId = productId;
        this.rating = rating;
        this.comment = comment;
    }

    // Getters
    public String getReviewId()  { return reviewId; }
    public String getUserId()    { return userId; }
    public String getUserName()  { return userName; }
    public String getProductId() { return productId; }
    public float  getRating()    { return rating; }
    public String getComment()   { return comment; }

    // Setters
    public void setReviewId(String reviewId)  { this.reviewId = reviewId; }
    public void setUserId(String userId)      { this.userId = userId; }
    public void setUserName(String userName)  { this.userName = userName; }
    public void setProductId(String productId){ this.productId = productId; }
    public void setRating(float rating)       { this.rating = rating; }
    public void setComment(String comment)    { this.comment = comment; }
}
