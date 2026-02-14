package com.example.bangladeshexplore;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DestinationDetailActivity extends AppCompatActivity {

    private TextView tvName, tvMeta, tvDescription;
    private Button btnEditDestination, btnDeleteDestination, btnViewComments;

    // ⭐ Rating UI
    private RatingBar ratingBarDestination;
    private TextView tvRatingSummary;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // Firestore document id (null for static/local items)
    private String docId;
    private String currentName;
    private String currentDistrict;
    private String currentCategory;
    private String currentDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destination_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // UI references (must match activity_destination_detail.xml)
        tvName = findViewById(R.id.tvDetailName);
        tvMeta = findViewById(R.id.tvDetailMeta);
        tvDescription = findViewById(R.id.tvDetailDescription);
        btnEditDestination = findViewById(R.id.btnEditDestination);
        btnDeleteDestination = findViewById(R.id.btnDeleteDestination);
        btnViewComments = findViewById(R.id.btnViewComments);

        ratingBarDestination = findViewById(R.id.ratingBarDestination);
        tvRatingSummary = findViewById(R.id.tvRatingSummary);

        // --------- Get data from Intent (sent from DestinationAdapter) ---------
        currentName = getIntent().getStringExtra("name");
        currentDistrict = getIntent().getStringExtra("district");
        currentCategory = getIntent().getStringExtra("category");
        currentDescription = getIntent().getStringExtra("description");
        docId = getIntent().getStringExtra("docId");   // may be null for static items

        // --------- Show data on screen ---------
        tvName.setText(currentName);

        String meta = currentDistrict != null ? currentDistrict : "";
        if (currentCategory != null && !currentCategory.isEmpty()) {
            if (!meta.isEmpty()) meta += " · ";
            meta += currentCategory;
        }
        tvMeta.setText(meta);
        tvDescription.setText(currentDescription);

        // --------- Permissions: admin vs. normal user ---------
        boolean isAdmin = SessionManager.getInstance(this).isAdmin();
        final boolean hasDoc = (docId != null && !docId.isEmpty());

        // Admin can edit/delete only if it's a Firestore item
        final boolean canEdit = isAdmin && hasDoc;

        // ⭐ Everyone can rate if it's a Firestore item (has docId)
        final boolean canRate = hasDoc;

        // Disable edit/delete for non-admin or static items
        if (!canEdit) {
            btnEditDestination.setEnabled(false);
            btnDeleteDestination.setEnabled(false);
            btnEditDestination.setAlpha(0.5f);
            btnDeleteDestination.setAlpha(0.5f);
        }

        // Rating behavior
        if (!canRate) {
            ratingBarDestination.setIsIndicator(true);
            tvRatingSummary.setText("Rating only available for online destinations");
        } else {
            ratingBarDestination.setIsIndicator(false);
            setupRatingSystem();  // ⭐ normal users can also rate
        }

        // Edit button
        btnEditDestination.setOnClickListener(v -> {
            if (!canEdit) {
                Toast.makeText(this,
                        "Only admin can edit this destination.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            openEditDialog();
        });

        // Delete button
        btnDeleteDestination.setOnClickListener(v -> {
            if (!canEdit) {
                Toast.makeText(this,
                        "Only admin can delete this destination.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            deleteDestination();
        });

        // View comments button
        btnViewComments.setOnClickListener(v -> {
            if (!hasDoc) {
                Toast.makeText(this,
                        "Comments only available for online destinations.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(DestinationDetailActivity.this, CommentsActivity.class);
            i.putExtra("destinationId", docId);
            i.putExtra("destinationName", currentName);
            startActivity(i);
        });
    }

    // -------------------------------------------------------------------------
    // ⭐ Rating system: load, show average, let user rate (1–5)
    // -------------------------------------------------------------------------
    private void setupRatingSystem() {
        if (docId == null || docId.isEmpty()) return;

        FirebaseUser user = mAuth.getCurrentUser();
        String uid = (user != null) ? user.getUid() : null;

        // 1) Listen to all ratings → compute average + count
        db.collection("destinations")
                .document(docId)
                .collection("ratings")
                .addSnapshotListener((snap, e) -> {
                    if (e != null || snap == null) {
                        return;
                    }

                    int count = 0;
                    int sum = 0;

                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Long r = d.getLong("rating");
                        if (r != null) {
                            sum += r.intValue();
                            count++;
                        }
                    }

                    if (count == 0) {
                        tvRatingSummary.setText("No ratings yet");
                    } else {
                        float avg = (float) sum / count;
                        String txt = String.format(
                                Locale.getDefault(),
                                "%.1f / 5.0 (%d ratings)",
                                avg, count
                        );
                        tvRatingSummary.setText(txt);
                    }
                });

        // 2) Load this user's rating (if it exists)
        if (uid != null) {
            db.collection("destinations")
                    .document(docId)
                    .collection("ratings")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            Long r = doc.getLong("rating");
                            if (r != null) {
                                ratingBarDestination.setRating(r);
                            }
                        }
                    });
        }

        // 3) When user changes rating → save/update in Firestore
        ratingBarDestination.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (!fromUser) return;  // ignore programmatic changes

            FirebaseUser userNow = mAuth.getCurrentUser();
            String uidNow = (userNow != null) ? userNow.getUid() : null;

            if (uidNow == null) {
                Toast.makeText(this,
                        "You must be logged in to rate.",
                        Toast.LENGTH_SHORT).show();
                ratingBar.setRating(0);
                return;
            }

            int rawRating = Math.round(rating);
            if (rawRating < 1) {
                Toast.makeText(this,
                        "Minimum rating is 1 star.",
                        Toast.LENGTH_SHORT).show();
                rawRating = 1;
                ratingBar.setRating(1);
            }

            final int finalRatingFixed = rawRating;  // effectively final for lambda

            Map<String, Object> data = new HashMap<>();
            data.put("rating", finalRatingFixed);
            data.put("userId", uidNow);
            data.put("createdAt", System.currentTimeMillis());

            db.collection("destinations")
                    .document(docId)
                    .collection("ratings")
                    .document(uidNow)        // one rating per user
                    .set(data)
                    .addOnSuccessListener(unused -> Toast.makeText(
                            this,
                            "Rating saved: " + finalRatingFixed + "★",
                            Toast.LENGTH_SHORT
                    ).show())
                    .addOnFailureListener(err -> Toast.makeText(
                            this,
                            "Failed to save rating: " + err.getMessage(),
                            Toast.LENGTH_LONG
                    ).show());
        });
    }

    // -------------------------------------------------------------------------
    // Show dialog to edit Firestore destination (ADMIN ONLY) — with category Spinner
    // -------------------------------------------------------------------------
    private void openEditDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_destination, null, false);

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etDistrict = dialogView.findViewById(R.id.etDistrict);
        Spinner spCategory = dialogView.findViewById(R.id.spCategory);   // ⬅ Spinner instead of EditText
        EditText etDescription = dialogView.findViewById(R.id.etDescription);

        // -------------------------
        // 1) Set up Spinner adapter
        // -------------------------
        String[] categories = getResources().getStringArray(R.array.destination_categories);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        // -------------------------
        // 2) Pre-fill existing values
        // -------------------------
        etName.setText(currentName);
        etDistrict.setText(currentDistrict);
        etDescription.setText(currentDescription);

        // pre-select currentCategory in spinner (if exists)
        int selectedIndex = 0;
        if (currentCategory != null) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(currentCategory)) {
                    selectedIndex = i;
                    break;
                }
            }
        }
        spCategory.setSelection(selectedIndex);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit destination")
                .setView(dialogView)
                .setPositiveButton("Save", null)  // override later in setOnShowListener
                .setNegativeButton("Cancel", (dialogInterface, which) -> dialogInterface.dismiss())
                .create();

        dialog.setOnShowListener(dlg -> {
            Button btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btn.setOnClickListener(view -> {
                String newName = etName.getText().toString().trim();
                String newDistrict = etDistrict.getText().toString().trim();
                String newCategory = spCategory.getSelectedItem().toString();  // ⬅ from Spinner
                String newDescription = etDescription.getText().toString().trim();

                if (newName.isEmpty()) {
                    etName.setError("Required");
                    return;
                }

                Map<String, Object> updates = new HashMap<>();
                updates.put("name", newName);
                updates.put("district", newDistrict);
                updates.put("category", newCategory);
                updates.put("description", newDescription);

                db.collection("destinations")
                        .document(docId)
                        .update(updates)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this,
                                    "Destination updated",
                                    Toast.LENGTH_SHORT).show();

                            // Update current values on screen
                            currentName = newName;
                            currentDistrict = newDistrict;
                            currentCategory = newCategory;
                            currentDescription = newDescription;

                            tvName.setText(currentName);

                            String metaNew = currentDistrict != null ? currentDistrict : "";
                            if (currentCategory != null && !currentCategory.isEmpty()) {
                                if (!metaNew.isEmpty()) metaNew += " · ";
                                metaNew += currentCategory;
                            }
                            tvMeta.setText(metaNew);
                            tvDescription.setText(currentDescription);

                            dialog.dismiss();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this,
                                        "Update failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
            });
        });

        dialog.show();
    }

    // -------------------------------------------------------------------------
    // Delete Firestore destination (ADMIN ONLY)
    // -------------------------------------------------------------------------
    private void deleteDestination() {
        db.collection("destinations")
                .document(docId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this,
                            "Destination deleted",
                            Toast.LENGTH_SHORT).show();
                    finish();   // go back to list
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Delete failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}