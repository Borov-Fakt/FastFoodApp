package com.example.fastfoodapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.UserDao;
import com.example.fastfoodapp.database.UserEntity;

import java.util.ArrayList;

public class ManageUsersActivity extends AppCompatActivity {

    private UserAdapter userAdapter;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rvUsers = findViewById(R.id.rvUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        userDao = AppDatabase.getInstance(this).userDao();

        userAdapter = new UserAdapter(new ArrayList<>(), user -> {

            String newRole = "admin".equals(user.role) ? "user" : "admin";
            userDao.updateUserRole(user.id, newRole);
            loadUsers();
        });

        rvUsers.setAdapter(userAdapter);
        loadUsers();
    }

    private void loadUsers() {
        userAdapter.setUserList(userDao.getAllUsers());
    }
}
