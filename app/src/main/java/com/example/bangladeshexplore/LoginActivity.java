package com.example.bangladeshexplore;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnDoLogin;
    private TextView tvGoToRegister, tvForgotPassword;

    private FirebaseAuth mAuth;

    // 🔑 TODO: PUT YOUR REAL ADMIN EMAILS HERE
    // Example: "myadmin@gmail.com"
    private static final String ADMIN_EMAIL_1 = "admin@myapp.com";
    private static final String ADMIN_EMAIL_2 = "secondadmin@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnDoLogin = findViewById(R.id.btnDoLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnDoLogin.setOnClickListener(v -> doLogin());

        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });

        tvForgotPassword.setOnClickListener(v -> sendPasswordReset());
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            etPassword.setError("Password required");
            return;
        }

        btnDoLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener((AuthResult authResult) -> {

                    // ✅ detect admin by email
                    boolean isAdmin = email.equalsIgnoreCase(ADMIN_EMAIL_1)
                            || email.equalsIgnoreCase(ADMIN_EMAIL_2);

                    // Debug toast so you can SEE what’s happening
                    Toast.makeText(
                            LoginActivity.this,
                            "Email: " + email + "\nIsAdmin: " + isAdmin,
                            Toast.LENGTH_LONG
                    ).show();

                    // ✅ store admin flag
                    SessionManager.getInstance(LoginActivity.this)
                            .setAdmin(isAdmin);

                    if (isAdmin) {
                        // ADMIN → AdminActivity
                        Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                        startActivity(intent);
                    } else {
                        // USER → MainActivity
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                    }

                    finish();
                })
                .addOnFailureListener(e -> {
                    btnDoLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this,
                            "Login failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void sendPasswordReset() {
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter your email first");
            Toast.makeText(this,
                    "Please type your email, then tap 'Forgot password?'",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> Toast.makeText(
                        this,
                        "Reset link sent to: " + email,
                        Toast.LENGTH_LONG
                ).show())
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Failed to send reset email: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }
}