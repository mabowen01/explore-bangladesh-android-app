package com.example.bangladeshexplore;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ManageUsersActivity extends AppCompatActivity {

    private TextView tvAdminUsersTitle, tvTotalUsers;
    private RecyclerView rvAdminUsers;
    private ProgressBar progressUsers;

    private FirebaseFirestore db;
    private UsersAdapter adapter;
    private final List<UserItem> usersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // extra safety: only admin
        if (!SessionManager.getInstance(this).isAdmin()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_users);

        // ---- find views ----
        tvAdminUsersTitle = findViewById(R.id.tvAdminUsersTitle);
        tvTotalUsers      = findViewById(R.id.tvTotalUsers);
        rvAdminUsers      = findViewById(R.id.rvAdminUsers);
        progressUsers     = findViewById(R.id.progressUsers);

        db = FirebaseFirestore.getInstance();

        // title text (optional)
        tvAdminUsersTitle.setText("All Users");

        // recycler setup
        rvAdminUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsersAdapter(usersList);
        rvAdminUsers.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        progressUsers.setVisibility(View.VISIBLE);
        usersList.clear();
        adapter.notifyDataSetChanged();

        db.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        UserItem item = new UserItem();
                        item.uid   = doc.getId();
                        item.name  = doc.getString("name");
                        item.email = doc.getString("email");
                        item.photoUrl = doc.getString("photoUrl");
                        Long created  = doc.getLong("createdAt");
                        item.createdAt = (created != null) ? created : 0L;

                        usersList.add(item);
                    }

                    adapter.notifyDataSetChanged();
                    tvTotalUsers.setText("Total users: " + usersList.size());
                    progressUsers.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressUsers.setVisibility(View.GONE);
                    Toast.makeText(this,
                            "Failed to load users: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // --------------------------------------------------------------------
    // Simple POJO for each user row
    // --------------------------------------------------------------------
    private static class UserItem {
        String uid;
        String name;
        String email;
        String photoUrl;
        long createdAt;
    }

    // --------------------------------------------------------------------
    // RecyclerView adapter
    // --------------------------------------------------------------------
    private static class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserVH> {

        private final List<UserItem> data;
        private final SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        UsersAdapter(List<UserItem> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public UserVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_admin_user, parent, false);
            return new UserVH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull UserVH holder, int position) {
            UserItem u = data.get(position);

            holder.tvName.setText(u.name != null ? u.name : "Unknown");
            holder.tvEmail.setText(u.email != null ? u.email : "No email");

            if (u.createdAt > 0) {
                String date = dateFormat.format(new Date(u.createdAt));
                holder.tvSince.setText("Member since " + date);
            } else {
                holder.tvSince.setText("Member since –");
            }

            // For now we just show a default avatar.
            // Later you can load u.photoUrl with Glide/Picasso if you want.
            holder.ivAvatar.setImageResource(R.drawable.ic_user_avatar);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class UserVH extends RecyclerView.ViewHolder {
            ImageView ivAvatar;
            TextView tvName, tvEmail, tvSince;

            UserVH(@NonNull View itemView) {
                super(itemView);
                ivAvatar = itemView.findViewById(R.id.ivUserAvatar);
                tvName   = itemView.findViewById(R.id.tvUserName);
                tvEmail  = itemView.findViewById(R.id.tvUserEmail);
                tvSince  = itemView.findViewById(R.id.tvUserSince);
            }
        }
    }
}