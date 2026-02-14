package com.example.bangladeshexplore;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;

    // 🔥 Used to send category filter from Home → Explore
    public static String pendingCategoryFilter = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);

        // Load Home by default
        loadFragment(new HomeFragment());

        // Bottom Navigation actions
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            }
            if (id == R.id.nav_explore) {
                loadFragment(new ExploreFragment());
                return true;
            }
            if (id == R.id.nav_favorites) {
                loadFragment(new FavoritesFragment());
                return true;
            }
            if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }

            return false;
        });
    }

    // 🔵 Load fragment helper
    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container_main, fragment)
                .commit();
    }

    // 🔥 Called when the Home search or “Start Exploring” button is clicked
    public void openExploreTab() {
        bottomNav.setSelectedItemId(R.id.nav_explore);
    }

    // 🔥 Called when a home category chip is clicked (Ocean, Mountain, etc.)
    public void openExploreWithCategory(String category) {
        pendingCategoryFilter = category;   // send data → ExploreFragment
        bottomNav.setSelectedItemId(R.id.nav_explore);
    }
}