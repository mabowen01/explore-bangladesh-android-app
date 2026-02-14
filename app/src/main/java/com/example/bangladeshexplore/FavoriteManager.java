package com.example.bangladeshexplore;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {

    private static final String PREF_NAME = "bangladesh_favorites";
    private static final String KEY_FAVORITES = "favorite_ids";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static Set<String> getFavorites(Context context) {
        SharedPreferences sp = getPrefs(context);
        Set<String> stored = sp.getStringSet(KEY_FAVORITES, null);
        if (stored == null) {
            return new HashSet<>();
        }
        // return a copy to avoid modifying internal reference
        return new HashSet<>(stored);
    }

    public static boolean isFavorite(Context context, String key) {
        if (key == null) return false;
        return getFavorites(context).contains(key);
    }

    public static void toggleFavorite(Context context, String key) {
        if (key == null) return;
        SharedPreferences sp = getPrefs(context);
        Set<String> favs = getFavorites(context);
        if (favs.contains(key)) {
            favs.remove(key);
        } else {
            favs.add(key);
        }
        sp.edit().putStringSet(KEY_FAVORITES, favs).apply();
    }
}