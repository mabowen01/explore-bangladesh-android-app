package com.example.bangladeshexplore;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Simple comments screen for one destination
public class CommentsActivity extends AppCompatActivity {

    private TextView tvTitle;
    private RecyclerView rvComments;
    private EditText etComment;
    private Button btnSend;

    private CommentsAdapter adapter;   // your own small adapter
    private final List<Comment> comments = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String docId;   // destination document id

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);

        tvTitle = findViewById(R.id.tvCommentsTitle);
        rvComments = findViewById(R.id.rvComments);
        etComment = findViewById(R.id.etComment);
        btnSend = findViewById(R.id.btnSendComment);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        docId = getIntent().getStringExtra("docId");
        String destName = getIntent().getStringExtra("name");

        if (destName != null) {
            tvTitle.setText("Comments • " + destName);
        }

        rvComments.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CommentsAdapter(this, comments);
        rvComments.setAdapter(adapter);

        loadComments();

        btnSend.setOnClickListener(v -> sendComment());
    }

    private void loadComments() {
        if (docId == null || docId.isEmpty()) return;

        db.collection("destinations")
                .document(docId)
                .collection("comments")
                .orderBy("createdAt")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    comments.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Comment c = doc.toObject(Comment.class);
                        comments.add(c);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load comments: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void sendComment() {
        String text = etComment.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            etComment.setError("Write something");
            return;
        }

        if (docId == null || docId.isEmpty()) {
            Toast.makeText(this, "Invalid destination", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = (mAuth.getCurrentUser() != null)
                ? mAuth.getCurrentUser().getUid()
                : "anonymous";

        Map<String, Object> data = new HashMap<>();
        data.put("text", text);
        data.put("userId", uid);
        data.put("createdAt", System.currentTimeMillis());

        // 1) add comment document
        db.collection("destinations")
                .document(docId)
                .collection("comments")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    etComment.setText("");
                    Toast.makeText(this, "Comment added", Toast.LENGTH_SHORT).show();

                    // 2) increment commentsCount on the destination document
                    db.collection("destinations")
                            .document(docId)
                            .update("commentsCount", FieldValue.increment(1))
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Failed to update comment count: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());

                    // reload comments quickly
                    loadComments();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to send comment: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}