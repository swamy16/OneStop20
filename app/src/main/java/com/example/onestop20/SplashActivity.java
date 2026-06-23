package com.example.onestop20;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Using super.setContentView to resolve ambiguous method call error
        super.setContentView(R.layout.activity_splash);

        // Check if user is already logged in
        SharedPreferences newsPrefs = getSharedPreferences("NewsPrefs", Context.MODE_PRIVATE);
        boolean isLoggedIn = newsPrefs.getBoolean("isLoggedIn", false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isLoggedIn) {
                // Skip login if session exists
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // Otherwise go to Login
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 3000);
    }
}