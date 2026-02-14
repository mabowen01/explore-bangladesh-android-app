package com.example.bangladeshexplore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

public class OnboardingActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "onboarding_prefs";
    private static final String KEY_COMPLETED = "completed";

    private ViewPager2 viewPager;
    private Button btnSkip, btnNext;
    private int currentPage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPagerOnboarding);
        btnSkip = findViewById(R.id.btnSkip);
        btnNext = findViewById(R.id.btnNext);

        // Slide content
        int[] images = {
                R.drawable.app_logo,                         // Slide 1
                R.drawable.app_logo,                         // Slide 2 (replace later with other images)
                R.drawable.app_logo                          // Slide 3
        };

        String[] titles = {
                "Welcome to BangladeshExplore",
                "Explore Beautiful Bangladesh",
                "Plan & Save Your Trips"
        };

        String[] descriptions = {
                "Discover the most popular destinations, all in one modern app.",
                "From Cox's Bazar sea beach, Sajek Valley, Sundarbans to Saint Martin Island.",
                "Mark favourites, view map locations and enjoy a clean travel experience."
        };

        OnboardingAdapter adapter = new OnboardingAdapter(images, titles, descriptions);
        viewPager.setAdapter(adapter);

        // When page changes, update button text
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPage = position;
                updateNextButtonText();
            }
        });

        btnSkip.setOnClickListener(v -> finishOnboarding());

        btnNext.setOnClickListener(v -> {
            if (currentPage < titles.length - 1) {
                viewPager.setCurrentItem(currentPage + 1);
            } else {
                finishOnboarding();
            }
        });

        updateNextButtonText();
    }

    private void updateNextButtonText() {
        if (currentPage == 2) {
            btnNext.setText("Get Started");
        } else {
            btnNext.setText("Next");
        }
    }

    private void finishOnboarding() {
        // Mark onboarding as completed
        SharedPreferences sp = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        sp.edit().putBoolean(KEY_COMPLETED, true).apply();

        startActivity(new Intent(OnboardingActivity.this, MainActivity.class));
        finish();
    }

    public static boolean isOnboardingCompleted(AppCompatActivity activity) {
        SharedPreferences sp = activity.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sp.getBoolean(KEY_COMPLETED, false);
    }
}