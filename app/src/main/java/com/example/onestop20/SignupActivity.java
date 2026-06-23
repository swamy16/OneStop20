package com.example.onestop20;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private LinearLayout step1Layout, step2Layout;
    private TextInputEditText emailEditText, signupUsernameEditText, signupPasswordEditText;
    private MaterialButton btnContinueToStep2, btnCompleteSignup;
    private TextView btnBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        step1Layout = findViewById(R.id.step1_layout);
        step2Layout = findViewById(R.id.step2_layout);
        emailEditText = findViewById(R.id.email_edit_text);
        signupUsernameEditText = findViewById(R.id.signup_username_edit_text);
        signupPasswordEditText = findViewById(R.id.signup_password_edit_text);
        btnContinueToStep2 = findViewById(R.id.btn_continue_to_step2);
        btnCompleteSignup = findViewById(R.id.btn_complete_signup);
        btnBackToLogin = findViewById(R.id.btn_back_to_login);

        // Step 1: Continue to Step 2
        btnContinueToStep2.setOnClickListener(v -> {
            String email = emailEditText.getText().toString();
            if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid Gmail address", Toast.LENGTH_SHORT).show();
            } else {
                step1Layout.setVisibility(View.GONE);
                step2Layout.setVisibility(View.VISIBLE);
            }
        });

        // Step 2: Complete Signup
        btnCompleteSignup.setOnClickListener(v -> {
            String username = signupUsernameEditText.getText().toString();
            String password = signupPasswordEditText.getText().toString();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            } else {
                // Save user details in SharedPreferences for later login
                SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("saved_username", username);
                editor.putString("saved_password", password);
                editor.putString("saved_email", emailEditText.getText().toString());
                editor.apply();

                Toast.makeText(this, "Signup Successful! Please Login.", Toast.LENGTH_LONG).show();
                
                // Go back to Login Page
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        btnBackToLogin.setOnClickListener(v -> {
            finish();
        });
    }
}
