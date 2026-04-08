package com.example.fastfoodapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences("FastFoodSession", Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(int userId, String email, String name, String phone, String role) {
        editor.putBoolean("IsLoggedIn", true);
        editor.putInt("userId", userId);
        editor.putString("email", email);
        editor.putString("name", name);
        editor.putString("phone", phone);
        editor.putString("role", role);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean("IsLoggedIn", false);
    }
    
    public boolean isAdmin() {
        return "admin".equals(pref.getString("role", "user"));
    }

    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
    
    public String getName() {
        return pref.getString("name", "Пользователь");
    }
    
    public String getPhone() {
        return pref.getString("phone", "");
    }
    
    public int getUserId() {
        return pref.getInt("userId", -1);
    }
    
    public String getEmail() {
        return pref.getString("email", "");
    }
}
