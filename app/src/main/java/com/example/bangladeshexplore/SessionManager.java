package com.example.bangladeshexplore;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS_NAME = "bangladesh_explore_session";
    private static final String KEY_IS_ADMIN = "is_admin";

    private static SessionManager instance;
    private final SharedPreferences prefs;

    private SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void setAdmin(boolean isAdmin) {
        prefs.edit()
                .putBoolean(KEY_IS_ADMIN, isAdmin)
                .apply();
    }

    public boolean isAdmin() {
        return prefs.getBoolean(KEY_IS_ADMIN, false);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}