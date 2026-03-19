package com.thriftly.shoes.models;

/**
 * Represents an app user stored in Firestore under "users/{userId}"
 */
public class User {
    private String userId;
    private String name;
    private String email;
    private boolean isAdmin;

    // Required empty constructor for Firestore deserialization
    public User() {}

    public User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.isAdmin = false;
    }

    public String getUserId()  { return userId; }
    public String getName()    { return name; }
    public String getEmail()   { return email; }
    public boolean isAdmin()   { return isAdmin; }

    public void setUserId(String userId)  { this.userId = userId; }
    public void setName(String name)      { this.name = name; }
    public void setEmail(String email)    { this.email = email; }
    public void setAdmin(boolean admin)   { isAdmin = admin; }
}
