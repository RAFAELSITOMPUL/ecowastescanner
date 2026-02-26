package com.rafael.ecowastescanner.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences("EcoWasteSession", Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(int id, String name, String email) {
        editor.putBoolean("isLoggedIn", true);
        editor.putInt("userId", id);
        editor.putString("userName", name);
        editor.putString("userEmail", email);
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean("isLoggedIn", false);
    }

    public int getUserId() {
        return pref.getInt("userId", -1);
    }

    public void logoutUser() {
        editor.clear();
        editor.commit();
    }

    public String getUserName() {
        return pref.getString("userName", "Guest");
    }

    public String getUserEmail() {
        return pref.getString("userEmail", "guest@example.com");
    }
}