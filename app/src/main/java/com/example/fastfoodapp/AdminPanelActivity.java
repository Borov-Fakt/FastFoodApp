package com.example.fastfoodapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fastfoodapp.utils.SessionManager;

public class AdminPanelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_panel);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        Button btnAddProduct = findViewById(R.id.btnAddProduct);
        Button btnAddPromo = findViewById(R.id.btnAddPromo);
        Button btnManageUsers = findViewById(R.id.btnManageUsers);

        btnAddProduct.setOnClickListener(v -> {
            startActivity(new Intent(AdminPanelActivity.this, AddProductActivity.class));
        });

        btnAddPromo.setOnClickListener(v -> {
            startActivity(new Intent(AdminPanelActivity.this, AddPromoActivity.class));
        });

        btnManageUsers.setOnClickListener(v -> {
            startActivity(new Intent(AdminPanelActivity.this, ManageUsersActivity.class));
        });
    }
}
