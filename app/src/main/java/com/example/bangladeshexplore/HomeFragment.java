package com.example.bangladeshexplore;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Top controls
        Button btnStartExploring = view.findViewById(R.id.btnStartExploring);
        TextView tvSearchFake = view.findViewById(R.id.tvSearchFake);
        TextView tvSeeAllCategories = view.findViewById(R.id.tvSeeAllCategories);

        // First row categories
        View catOcean = view.findViewById(R.id.catOcean);
        View catMountain = view.findViewById(R.id.catMountain);
        View catCamp = view.findViewById(R.id.catCamp);
        View catForest = view.findViewById(R.id.catForest);

        // Grid categories
        View catAdventure = view.findViewById(R.id.catAdventure);
        View catWellness = view.findViewById(R.id.catWellness);
        View catNightlife = view.findViewById(R.id.catNightlife);
        View catShopping = view.findViewById(R.id.catShopping);
        View catCulture = view.findViewById(R.id.catCulture);
        View catTech = view.findViewById(R.id.catTech);


        // 🔹 Open Explore tab only
        View.OnClickListener openExploreTabOnly = v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openExploreTab();
            }
        };

        btnStartExploring.setOnClickListener(openExploreTabOnly);
        tvSearchFake.setOnClickListener(openExploreTabOnly);
        tvSeeAllCategories.setOnClickListener(openExploreTabOnly);


        // 🔹 Category opening
        catOcean.setOnClickListener(v -> openCategory("Beach", "Beach Destinations"));
        catMountain.setOnClickListener(v -> openCategory("Hill", "Hill & Valley"));
        catCamp.setOnClickListener(v -> openCategory("Camp", "Camping Spots"));
        catForest.setOnClickListener(v -> openCategory("Forest", "Forest & Nature"));

        catAdventure.setOnClickListener(v -> openCategory("Adventure", "Adventure"));
        catWellness.setOnClickListener(v -> openCategory("Wellness", "Wellness & Relax"));
        catNightlife.setOnClickListener(v -> openCategory("Nightlife", "Nightlife"));
        catShopping.setOnClickListener(v -> openCategory("Shopping", "Shopping"));
        catCulture.setOnClickListener(v -> openCategory("Culture", "Culture & Heritage"));
        catTech.setOnClickListener(v -> openCategory("Tech", "Tech & Innovation"));



        // 🔥🔥 SIMPLE AUTO SLIDER (NO VIEWPAGER) 🔥🔥
        ImageView sliderImage = view.findViewById(R.id.sliderImage);

        // Make sure the ID exists in XML!
        if (sliderImage != null) {

            int[] sliderImages = {
                    R.drawable.img_coxs_bazar,
                    R.drawable.img_sajek_valley,
                    R.drawable.img_forest_example   // replace if needed
            };

            final int[] index = {0};

            Handler handler = new Handler();
            Runnable runnable = new Runnable() {
                @Override
                public void run() {

                    index[0] = (index[0] + 1) % sliderImages.length;

                    sliderImage.setImageResource(sliderImages[index[0]]);

                    handler.postDelayed(this, 2000); // 2 sec
                }
            };

            handler.postDelayed(runnable, 2000);
        }



        return view;
    }

    private void openCategory(String key, String title) {
        if (getActivity() == null) return;

        Intent i = new Intent(getActivity(), CategoryActivity.class);
        i.putExtra(CategoryActivity.EXTRA_CATEGORY_KEY, key);
        i.putExtra(CategoryActivity.EXTRA_CATEGORY_TITLE, title);
        startActivity(i);
    }
}