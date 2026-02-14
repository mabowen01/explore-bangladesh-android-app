package com.example.bangladeshexplore;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddDestinationActivity extends AppCompatActivity {

    private static final int REQUEST_PICK_IMAGE = 1001;

    private EditText etName, etDistrict, etDescription;
    private Spinner spCategory;
    private ImageView imgPreview;
    private Button btnPickImage, btnSave, btnCancel;

    private FirebaseFirestore db;

    // will hold the chosen image URI (local)
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_destination);

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etDistrict = findViewById(R.id.etDistrict);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        imgPreview = findViewById(R.id.imgPreview);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // -------------------------
        // Set up category spinner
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
        // Image picker button
        // -------------------------
        btnPickImage.setOnClickListener(v -> openImagePicker());

        btnSave.setOnClickListener(v -> saveDestination());
        btnCancel.setOnClickListener(v -> finish());
    }

    // open gallery to pick image
    private void openImagePicker() {
        Intent intent = new Intent(
                Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        );
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    @Override
    @SuppressWarnings("deprecation") // startActivityForResult is fine for now
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                imgPreview.setImageURI(selectedImageUri);
            }
        }
    }

    private void saveDestination() {
        String name = etName.getText().toString().trim();
        String district = etDistrict.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name required");
            return;
        }
        if (TextUtils.isEmpty(district)) {
            etDistrict.setError("District required");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description required");
            return;
        }

        btnSave.setEnabled(false);

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("district", district);
        data.put("category", category);
        data.put("description", description);
        data.put("createdAt", System.currentTimeMillis());

        // store local URI string if user chose an image
        if (selectedImageUri != null) {
            data.put("imageUri", selectedImageUri.toString());
        }

        db.collection("destinations")
                .add(data)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Destination saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this,
                            "Save failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}