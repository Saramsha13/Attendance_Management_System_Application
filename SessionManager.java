package com.example.attendancemanagementsystem;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String USER_NAME = "user_name";
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // Set user type ("admin" or "user")
    public void setUserType(String userType) {
        editor.putString(KEY_USER_TYPE, userType);
        editor.apply();
    }

    public void setUserName(String username) {
        editor.putString(USER_NAME, username);
        editor.apply();
    }

    // Get current user type
    public String getUserType() {
        return prefs.getString(KEY_USER_TYPE, "user");
    }

    public String getUserName() {
        return prefs.getString(USER_NAME, "user1");
    }

    // Check if admin
    public boolean isAdmin() {
        return "admin".equals(getUserType());
    }

    // Clear session
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
