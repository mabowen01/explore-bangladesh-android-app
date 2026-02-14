package com.example.bangladeshexplore;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    private RecyclerView rvFavorites;
    private DestinationAdapter adapter;
    private List<Destination> favorites = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        rvFavorites = view.findViewById(R.id.rvFavorites);
        rvFavorites.setLayoutManager(new LinearLayoutManager(getContext()));

        loadFavorites();

        return view;
    }

    private void loadFavorites() {
        if (getContext() == null) return;

        Set<String> favoriteNames = FavoritesManager.getFavoriteNames(getContext());
        List<Destination> all = DestinationData.getAllDestinations();

        favorites.clear();
        for (Destination d : all) {
            if (favoriteNames.contains(d.getName())) {
                favorites.add(d);
            }
        }

        // ✅ Again: pass context + list
        adapter = new DestinationAdapter(requireContext(), favorites);
        rvFavorites.setAdapter(adapter);
    }
}