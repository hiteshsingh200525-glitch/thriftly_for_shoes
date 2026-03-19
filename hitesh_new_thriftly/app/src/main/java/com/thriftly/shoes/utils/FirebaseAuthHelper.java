package com.thriftly.shoes.utils;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Helper class that wraps Firebase Authentication operations.
 */
public class FirebaseAuthHelper {
    private static FirebaseAuthHelper instance;
    private final FirebaseAuth auth;

    private FirebaseAuthHelper() {
        auth = FirebaseAuth.getInstance();
    }

    /** Singleton accessor */
    public static FirebaseAuthHelper getInstance() {
        if (instance == null) instance = new FirebaseAuthHelper();
        return instance;
    }

    /** Register a new user with email + password */
    public Task<AuthResult> signUp(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    /** Login an existing user */
    public Task<AuthResult> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    /** Sign out the current user */
    public void logout() {
        auth.signOut();
    }

    /** Returns the currently logged-in user, or null if not authenticated */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /** Returns true if a user session is active */
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /** Returns the UID of the current user */
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }
}
