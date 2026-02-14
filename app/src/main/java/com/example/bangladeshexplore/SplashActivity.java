package com.example.bangladeshexplore;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 1500; // 1.5s

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(this::goNext, SPLASH_DELAY);
    }

    private void goNext() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            // Not logged in → go to login
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Logged in: check if admin
        boolean isAdmin = SessionManager.getInstance(this).isAdmin();

        if (isAdmin) {
            startActivity(new Intent(SplashActivity.this, AdminActivity.class));
        } else {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
        }

        finish();
    }
}