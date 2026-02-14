package com.example.bangladeshexplore;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {

    private RecyclerView rvDestinations;
    private EditText etSearch;
    private FloatingActionButton btnAddDestination;

    private TextView chipAll, chipFood, chipTravel, chipSports, chipMovies, chipSongs;

    private DestinationAdapter adapter;
    private final List<Destination> allDestinations = new ArrayList<>();

    private FirebaseFirestore db;

    // current filters
    private String activeCategory = "ALL";
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        rvDestinations = view.findViewById(R.id.rvDestinations);
        etSearch = view.findViewById(R.id.etSearch);
        btnAddDestination = view.findViewById(R.id.btnAddDestination);

        chipAll = view.findViewById(R.id.chipAll);
        chipFood = view.findViewById(R.id.chipFood);
        chipTravel = view.findViewById(R.id.chipTravel);
        chipSports = view.findViewById(R.id.chipSports);
        chipMovies = view.findViewById(R.id.chipMovies);
        chipSongs = view.findViewById(R.id.chipSongs);

        rvDestinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DestinationAdapter(requireContext(), new ArrayList<>());
        rvDestinations.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Hide "+" for normal user
        boolean isAdmin = SessionManager.getInstance(requireContext()).isAdmin();
        if (!isAdmin) {
            btnAddDestination.hide();
        }

        // First load
        loadDestinationsFromFirestore();

        // Search filter
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                currentQuery = s.toString();
                applyFilters();
            }
        });

        // + button → Add new destination (admin only in UI, but detail screen also checks)
        btnAddDestination.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddDestinationActivity.class))
        );

        // Category chip clicks
        chipAll.setOnClickListener(v -> setCategory("ALL"));
        chipFood.setOnClickListener(v -> setCategory("Food"));
        chipTravel.setOnClickListener(v -> setCategory("Travel"));
        chipSports.setOnClickListener(v -> setCategory("Sports"));
        chipMovies.setOnClickListener(v -> setCategory("Movies"));
        chipSongs.setOnClickListener(v -> setCategory("Songs"));

        return view;
    }

    // 🔁 Refresh when we come back
    @Override
    public void onResume() {
        super.onResume();
        loadDestinationsFromFirestore();
    }

    // ---------------------------------------------------------------------
    // Load from Firestore + static data
    // ---------------------------------------------------------------------
    private void loadDestinationsFromFirestore() {
        db.collection("destinations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allDestinations.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Destination d = doc.toObject(Destination.class);
                        d.setId(doc.getId());
                        allDestinations.add(d);
                    }

                    // Optional: static demo data
                    allDestinations.addAll(DestinationData.getAllDestinations());

                    applyFilters();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(),
                            "Load failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    allDestinations.clear();
                    allDestinations.addAll(DestinationData.getAllDestinations());
                    applyFilters();
                });
    }

    // ---------------------------------------------------------------------
    // Category chip handling
    // ---------------------------------------------------------------------
    private void setCategory(String category) {
        activeCategory = category;
        updateChipStyles();
        applyFilters();
    }

    private void updateChipStyles() {
        // reset all to unselected
        resetChip(chipAll);
        resetChip(chipFood);
        resetChip(chipTravel);
        resetChip(chipSports);
        resetChip(chipMovies);
        resetChip(chipSongs);

        // highlight selected
        switch (activeCategory) {
            case "Food":
                selectChip(chipFood);
                break;
            case "Travel":
                selectChip(chipTravel);
                break;
            case "Sports":
                selectChip(chipSports);
                break;
            case "Movies":
                selectChip(chipMovies);
                break;
            case "Songs":
                selectChip(chipSongs);
                break;
            case "ALL":
            default:
                selectChip(chipAll);
                break;
        }
    }

    private void resetChip(TextView tv) {
        tv.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_unselected));
        tv.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black));
    }

    private void selectChip(TextView tv) {
        tv.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_selected));
        tv.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white));
    }

    // ---------------------------------------------------------------------
    // Apply BOTH text search + category filter
    // ---------------------------------------------------------------------
    private void applyFilters() {
        String q = currentQuery == null ? "" : currentQuery.trim().toLowerCase();
        List<Destination> filtered = new ArrayList<>();

        for (Destination d : allDestinations) {
            // 1) Category filter
            if (!"ALL".equals(activeCategory)) {
                String cat = d.getCategory();
                if (cat == null || !cat.equalsIgnoreCase(activeCategory)) {
                    continue;
                }
            }

            // 2) Text search filter
            if (!q.isEmpty()) {
                boolean match =
                        (d.getName() != null && d.getName().toLowerCase().contains(q)) ||
                                (d.getDistrict() != null && d.getDistrict().toLowerCase().contains(q)) ||
                                (d.getCategory() != null && d.getCategory().toLowerCase().contains(q));

                if (!match) continue;
            }

            filtered.add(d);
        }

        adapter.setItems(filtered);
    }
}