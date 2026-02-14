package com.example.bangladeshexplore;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

public class ProfileFragment extends Fragment {

    private ImageView imgProfile;
    private TextView tvName, tvEmail, tvUid, tvMemberSince, tvFavoritesCount;
    private Button btnLogout, btnChangePhoto;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgProfile = view.findViewById(R.id.imgProfile);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvUid = view.findViewById(R.id.tvUid);
        tvMemberSince = view.findViewById(R.id.tvMemberSince);
        tvFavoritesCount = view.findViewById(R.id.tvFavoritesCount);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnChangePhoto = view.findViewById(R.id.btnChangePhoto);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });

        // Placeholder for future profile photo feature
        btnChangePhoto.setOnClickListener(v ->
                Toast.makeText(requireContext(),
                        "Profile photo change coming soon",
                        Toast.LENGTH_SHORT).show()
        );

        // ⭐ My Favorites row → open FavoritesActivity
        View rowFavorites = view.findViewById(R.id.rowFavorites);
        rowFavorites.setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), FavoritesActivity.class);
            startActivity(i);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserInfo();
        updateFavoritesCount();
    }

    // ------------------ USER INFO FROM FIREBASE ------------------

    private void loadUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            // not logged in → go to Login
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
            return;
        }

        // Basic auth info
        tvEmail.setText(user.getEmail());
        tvUid.setText(user.getUid());

        // Load extra info from Firestore (users collection)
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        tvName.setText(name != null ? name : "");

                        Object createdAtObj = doc.get("createdAt");
                        if (createdAtObj instanceof Long) {
                            long ts = (Long) createdAtObj;
                            String formatted = formatDate(ts);
                            tvMemberSince.setText(formatted);
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load profile: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private String formatDate(long millis) {
        Date d = new Date(millis);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return sdf.format(d);
    }

    // ------------------ FAVORITES COUNT (LOCAL) ------------------

    private void updateFavoritesCount() {
        Set<String> favs = FavoriteManager.getFavorites(requireContext());
        int count = favs.size();
        tvFavoritesCount.setText("My favorites (" + count + ")");
    }
}