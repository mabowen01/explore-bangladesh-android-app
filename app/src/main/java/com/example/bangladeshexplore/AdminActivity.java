package com.example.bangladeshexplore;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdminActivity extends AppCompatActivity {

    private TextView tvAdminTitle, tvAdminEmail, tvAdminSubtitle;
    private Button btnGoToMain, btnLogoutAdmin;
    private android.view.View cardManageDestinations;
    private android.view.View cardManageUsers;
    private android.view.View cardCommunity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.getInstance(this).isAdmin()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);

        tvAdminTitle = findViewById(R.id.tvAdminTitle);
        tvAdminEmail = findViewById(R.id.tvAdminEmail);
        tvAdminSubtitle = findViewById(R.id.tvAdminSubtitle);

        cardManageDestinations = findViewById(R.id.cardManageDestinations);
        cardManageUsers       = findViewById(R.id.cardManageUsers);
        cardCommunity         = findViewById(R.id.cardCommunity);

        btnGoToMain   = findViewById(R.id.btnGoToMain);
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            tvAdminEmail.setText(user.getEmail());
        } else {
            tvAdminEmail.setText("Admin");
        }

        // Destinations → open normal app (Explore tab)
        cardManageDestinations.setOnClickListener(v -> {
            Intent i = new Intent(AdminActivity.this, MainActivity.class);
            startActivity(i);
        });

        // ✅ Manage users → open ManageUsersActivity
        cardManageUsers.setOnClickListener(v -> {
            Intent i = new Intent(AdminActivity.this, ManageUsersActivity.class);
            startActivity(i);
        });

        // Community (still placeholder)
        cardCommunity.setOnClickListener(v -> {
            // keep toast or later open another activity
        });

        btnGoToMain.setOnClickListener(v -> {
            Intent i = new Intent(AdminActivity.this, MainActivity.class);
            startActivity(i);
        });

        btnLogoutAdmin.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            SessionManager.getInstance(AdminActivity.this).setAdmin(false);

            Intent i = new Intent(AdminActivity.this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }
}