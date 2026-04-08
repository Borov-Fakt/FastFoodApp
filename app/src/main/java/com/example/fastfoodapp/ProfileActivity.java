package com.example.fastfoodapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fastfoodapp.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView tvProfileName = findViewById(R.id.tvProfileName);
        android.widget.EditText etProfileName = findViewById(R.id.etProfileName);
        android.widget.EditText etProfileEmail = findViewById(R.id.etProfileEmail);
        android.widget.EditText etProfilePhone = findViewById(R.id.etProfilePhone);
        android.widget.EditText etProfilePassword = findViewById(R.id.etProfilePassword);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);
        Button btnAdminPanel = findViewById(R.id.btnAdminPanel);
        Button btnLogout = findViewById(R.id.btnLogout);
        ImageView btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        SessionManager sessionManager = new SessionManager(this);
        tvProfileName.setText(sessionManager.getName());
        etProfileName.setText(sessionManager.getName());
        etProfileEmail.setText(sessionManager.getEmail());
        etProfilePhone.setText(sessionManager.getPhone());

        btnSaveProfile.setOnClickListener(v -> {
            int userId = sessionManager.getUserId();
            if (userId != -1) {
                String newName = etProfileName.getText().toString().trim();
                String newEmail = etProfileEmail.getText().toString().trim();
                String newPhone = etProfilePhone.getText().toString().trim();
                String newPassword = etProfilePassword.getText().toString();

                com.example.fastfoodapp.database.UserEntity user = com.example.fastfoodapp.database.AppDatabase.getInstance(ProfileActivity.this).userDao().getUserById(userId);
                if (user != null) {
                    user.name = newName;
                    user.email = newEmail;
                    user.phone = newPhone;
                    
                    if (!newPassword.isEmpty()) {
                        if (!newPassword.matches("^(?=.*[0-9])(?=.*[A-ZА-ЯЁ])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,20}$")) {
                            android.widget.Toast.makeText(ProfileActivity.this, "Пароль должен содержать от 8 до 20 символов, заглавную букву, цифру и спец. знак", android.widget.Toast.LENGTH_LONG).show();
                            return;
                        }
                        user.password = hashPassword(newPassword);
                    }
                    
                    com.example.fastfoodapp.database.AppDatabase.getInstance(ProfileActivity.this).userDao().update(user);
                    
                    sessionManager.createLoginSession(userId, newEmail, newName, newPhone, user.role);
                    tvProfileName.setText(newName);
                    android.widget.Toast.makeText(ProfileActivity.this, "Данные успешно обновлены", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(ProfileActivity.this, "Ошибка пользователя", android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        });

        if (sessionManager.isAdmin()) {
            btnAdminPanel.setVisibility(View.VISIBLE);
            btnAdminPanel.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, AdminPanelActivity.class));
            });
        }

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sessionManager.logoutUser();
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
