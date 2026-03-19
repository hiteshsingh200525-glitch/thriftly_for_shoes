package com.thriftly.shoes;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.thriftly.shoes.utils.FirebaseAuthHelper;

/**
 * Splash screen shown on launch. Redirects to Login or MainActivity
 * depending on whether a session exists.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Delay 1.5 seconds then navigate
        new Handler().postDelayed(() -> {
            if (FirebaseAuthHelper.getInstance().isLoggedIn()) {
                startActivity(new Intent(this, MainActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 1500);
    }
}
