package com.example.fastfoodapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.UserDao;
import com.example.fastfoodapp.database.UserEntity;
import com.example.fastfoodapp.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegName, etRegPhone, etRegEmail, etRegPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etRegName = findViewById(R.id.etRegName);
        etRegPhone = findViewById(R.id.etRegPhone);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);

        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        UserDao userDao = AppDatabase.getInstance(this).userDao();
        SessionManager sessionManager = new SessionManager(this);

        btnRegister.setOnClickListener(v -> {
            String name = etRegName.getText().toString().trim();
            String phone = etRegPhone.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim().toLowerCase();
            String password = etRegPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все обязательные поля (Имя, Email, Пароль)", Toast.LENGTH_SHORT).show();
                return;
            }


            if (!password.matches("^(?=.*[0-9])(?=.*[A-ZА-ЯЁ])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,20}$")) {
                Toast.makeText(this, "Пароль должен содержать от 8 до 20 символов, заглавную букву, цифру и спец. знак", Toast.LENGTH_LONG).show();
                return;
            }

            if (userDao.getUserByEmail(email) != null) {
                Toast.makeText(this, "Такой Email уже зарегистрирован", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Пожалуйста, введите корректный Email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userDao.getUserByName(name) != null) {
                Toast.makeText(this, "Такое Имя пользователя уже занято", Toast.LENGTH_SHORT).show();
                return;
            }

            UserEntity user = new UserEntity();
            user.name = name;
            user.phone = phone;
            user.email = email;
            user.password = hashPassword(password);
            

            if (email.equals("admin@admin.com")) {
                user.role = "admin";
            } else {
                user.role = "user";
            }

            long id = userDao.insert(user);
            if (id > 0) {
                Toast.makeText(this, "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                sessionManager.createLoginSession((int)id, email, name, phone, user.role);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });

        tvGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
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
