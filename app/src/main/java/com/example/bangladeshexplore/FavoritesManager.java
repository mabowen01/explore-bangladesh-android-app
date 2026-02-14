package com.example.bangladeshexplore;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {

    private static final String PREF_NAME = "favorites_pref";
    private static final String KEY_FAVORITES = "favorite_names";

    // Add a favorite
    public static void addFavorite(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> favs = prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
        favs = new HashSet<>(favs); // Create new instance
        favs.add(id);
        prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
    }

    // Remove a favorite
    public static void removeFavorite(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> favs = prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
        favs = new HashSet<>(favs);
        favs.remove(id);
        prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
    }

    // ⭐ Toggle favorite (add/remove)
    public static void toggleFavorite(Context context, String id) {
        if (isFavorite(context, id)) {
            removeFavorite(context, id);
        } else {
            addFavorite(context, id);
        }
    }

    // Check if destination is favorite
    public static boolean isFavorite(Context context, String id) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> favs = prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
        return favs.contains(id);
    }

    // Get all favorite IDs
    public static Set<String> getFavoriteNames(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getStringSet(KEY_FAVORITES, new HashSet<>());
    }
}