package com.example.bangladeshexplore;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_KEY = "categoryKey";     // e.g. "Forest"
    public static final String EXTRA_CATEGORY_TITLE = "categoryTitle"; // displayed title

    private ImageView btnBackCategory, imgCategoryHeader;
    private TextView tvCategoryTitle, tvCategoryDescription, tvCategoryEmpty;
    private ProgressBar progressCategory;
    private RecyclerView rvCategoryDestinations;

    private FirebaseFirestore db;
    private DestinationAdapter adapter;
    private final List<Destination> categoryDestinations = new ArrayList<>();

    private String categoryKey;
    private String categoryTitle;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        db = FirebaseFirestore.getInstance();

        // UI
        btnBackCategory = findViewById(R.id.btnBackCategory);
        imgCategoryHeader = findViewById(R.id.imgCategoryHeader);
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle);
        tvCategoryDescription = findViewById(R.id.tvCategoryDescription);
        tvCategoryEmpty = findViewById(R.id.tvCategoryEmpty);
        progressCategory = findViewById(R.id.progressCategory);
        rvCategoryDestinations = findViewById(R.id.rvCategoryDestinations);

        // Get data from Intent
        categoryKey = getIntent().getStringExtra(EXTRA_CATEGORY_KEY);
        categoryTitle = getIntent().getStringExtra(EXTRA_CATEGORY_TITLE);

        if (categoryKey == null) categoryKey = "";
        if (categoryTitle == null) categoryTitle = categoryKey;

        tvCategoryTitle.setText(categoryTitle);

        // Set header image + demo description
        setupHeaderForCategory(categoryKey);

        // Back button
        btnBackCategory.setOnClickListener(v -> onBackPressed());

        // RecyclerView setup
        rvCategoryDestinations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DestinationAdapter(this, new ArrayList<>());
        rvCategoryDestinations.setAdapter(adapter);

        // Load data
        loadCategoryDestinations();
    }

    // -------------------------------------------------------------------
    // 🖼️ Set image + description based on category
    // -------------------------------------------------------------------
    private void setupHeaderForCategory(String key) {
        key = key == null ? "" : key;

        switch (key) {

            case "Beach":
                imgCategoryHeader.setImageResource(R.drawable.img_coxs_bazar);
                tvCategoryDescription.setText("Relax on peaceful beaches, enjoy sunsets, and explore sea life.");
                break;

            case "Hill":
                imgCategoryHeader.setImageResource(R.drawable.img_sajek_valley);
                tvCategoryDescription.setText("Breathtaking hill views, cool weather, and scenic hiking trails.");
                break;

            case "Camp":
                imgCategoryHeader.setImageResource(R.drawable.img_camp_example);
                tvCategoryDescription.setText("Outdoor camping spots perfect for adventures and overnight stays.");
                break;

            case "Forest":
                imgCategoryHeader.setImageResource(R.drawable.img_forest_example);
                tvCategoryDescription.setText("Dense forests filled with wildlife, trekking routes, and fresh air.");
                break;

            case "Adventure":
                imgCategoryHeader.setImageResource(R.drawable.img_adventure_example);
                tvCategoryDescription.setText("High-energy adventures like trekking, climbing, rafting and more.");
                break;

            case "Wellness":
                imgCategoryHeader.setImageResource(R.drawable.img_wellness_example);
                tvCategoryDescription.setText("Relaxing wellness retreats, spa experiences, and peaceful escapes.");
                break;

            case "Nightlife":
                imgCategoryHeader.setImageResource(R.drawable.img_nightlife_example);
                tvCategoryDescription.setText("Night clubs, city lights, restaurants and fun nighttime activities.");
                break;

            case "Shopping":
                imgCategoryHeader.setImageResource(R.drawable.img_shopping_example);
                tvCategoryDescription.setText("Popular markets and malls with fashion, electronics, and local goods.");
                break;

            case "Culture":
                imgCategoryHeader.setImageResource(R.drawable.img_culture_example);
                tvCategoryDescription.setText("Cultural landmarks, museums, traditions, heritage sites and festivals.");
                break;

            case "Tech":
                imgCategoryHeader.setImageResource(R.drawable.img_tech_example);
                tvCategoryDescription.setText("Innovation hubs, tech events, digital experiences and science centers.");
                break;

            default:
                imgCategoryHeader.setImageResource(R.drawable.img_coxs_bazar);
                tvCategoryDescription.setText("Discover amazing destinations and experiences in this category.");
                break;
        }
    }

    // -------------------------------------------------------------------
    // 📌 Load destinations from Firestore + add static local ones
    // -------------------------------------------------------------------
    private void loadCategoryDestinations() {

        progressCategory.setVisibility(View.VISIBLE);
        tvCategoryEmpty.setVisibility(View.GONE);

        categoryDestinations.clear();

        db.collection("destinations")
                .whereEqualTo("category", categoryKey)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Destination d = doc.toObject(Destination.class);
                        d.setId(doc.getId());
                        categoryDestinations.add(d);
                    }

                    // Add static data too
                    for (Destination dLocal : DestinationData.getAllDestinations()) {
                        if (dLocal.getCategory() != null &&
                                dLocal.getCategory().equalsIgnoreCase(categoryKey)) {
                            categoryDestinations.add(dLocal);
                        }
                    }

                    progressCategory.setVisibility(View.GONE);

                    if (categoryDestinations.isEmpty()) {
                        tvCategoryEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvCategoryEmpty.setVisibility(View.GONE);
                    }

                    adapter.setItems(categoryDestinations);
                })

                .addOnFailureListener(e -> {
                    progressCategory.setVisibility(View.GONE);
                    Toast.makeText(this,
                            "Failed to load: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    // fallback: only local data
                    for (Destination dLocal : DestinationData.getAllDestinations()) {
                        if (dLocal.getCategory() != null &&
                                dLocal.getCategory().equalsIgnoreCase(categoryKey)) {
                            categoryDestinations.add(dLocal);
                        }
                    }

                    if (categoryDestinations.isEmpty()) {
                        tvCategoryEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvCategoryEmpty.setVisibility(View.GONE);
                    }

                    adapter.setItems(categoryDestinations);
                });
    }
}