package com.example.bangladeshexplore;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private ProgressBar progress;
    private TextView tvEmpty;

    private DestinationAdapter adapter;
    private final List<Destination> favoriteList = new ArrayList<>();

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        rvFavorites = findViewById(R.id.rvFavorites);
        progress = findViewById(R.id.progressFavorites);
        tvEmpty = findViewById(R.id.tvEmptyFavorites);

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DestinationAdapter(this, new ArrayList<>());
        rvFavorites.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadFavorites();
    }

    private void loadFavorites() {
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        rvFavorites.setVisibility(View.GONE);

        // 🔥 Load favorite IDs from SharedPreferences
        Set<String> favIds = FavoritesManager.getFavoriteNames(this);

        if (favIds.isEmpty()) {
            showEmpty();
            return;
        }

        db.collection("destinations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    favoriteList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        if (!favIds.contains(doc.getId())) continue;

                        Destination d = doc.toObject(Destination.class);
                        d.setId(doc.getId());
                        favoriteList.add(d);
                    }

                    if (favoriteList.isEmpty()) {
                        showEmpty();
                        return;
                    }

                    adapter.setItems(favoriteList);

                    progress.setVisibility(View.GONE);
                    rvFavorites.setVisibility(View.VISIBLE);
                })
                .addOnFailureListener(e -> showError());
    }

    private void showEmpty() {
        progress.setVisibility(View.GONE);
        rvFavorites.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void showError() {
        progress.setVisibility(View.GONE);
        rvFavorites.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
        tvEmpty.setText("Failed to load favorites.");
    }
}