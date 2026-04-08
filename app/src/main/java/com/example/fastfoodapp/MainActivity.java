package com.example.fastfoodapp;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;
import com.example.fastfoodapp.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);


        android.content.SharedPreferences p = getSharedPreferences("FastFoodPrefs", MODE_PRIVATE);
        if (!p.getBoolean("is_assets_v4", false)) {
            try {
                String[] files = getAssets().list("pictures");
                java.io.File destDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
                if (destDir != null && !destDir.exists()) destDir.mkdirs();
                
                if (files != null) {
                    for (String filename : files) {
                        java.io.InputStream in = getAssets().open("pictures/" + filename);
                        java.io.File outFile = new java.io.File(destDir, filename);
                        java.io.OutputStream out = new java.io.FileOutputStream(outFile);
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                        in.close(); out.flush(); out.close();
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
            

            p.edit().putBoolean("is_assets_v4", true).apply();
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new HomeFragment())
                .commit();

        bottomNav.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;

                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                } else if (id == R.id.nav_cart) {
                    selectedFragment = new CartFragment();
                } else if (id == R.id.nav_map) {
                    selectedFragment = new MapFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                }
                return true;
            }
        });
    }
}