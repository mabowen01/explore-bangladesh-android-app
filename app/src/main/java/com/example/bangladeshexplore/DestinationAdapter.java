package com.example.bangladeshexplore;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;           // ⭐ NEW
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows list of destinations in Explore / Favorites.
 * Supports:
 *  - tap card -> DestinationDetailActivity
 *  - heart icon -> toggle favorite (+ update likes count in Firestore)
 *  - comment icon -> open CommentsActivity
 */
public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.ViewHolder> {

    private final Context context;
    private final FirebaseFirestore db;
    private List<Destination> items = new ArrayList<>();

    public DestinationAdapter(Context context, List<Destination> items) {
        this.context = context;
        this.items = items;
        this.db = FirebaseFirestore.getInstance();
    }

    public void setItems(List<Destination> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.destination_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Destination d = items.get(position);

        // ---------- 🖼️ IMAGE ----------
        // ---------- 🖼️ IMAGE ----------
        if (holder.imgDestination != null) {

            String uriStr = d.getImageUri();
            if (uriStr != null && !uriStr.isEmpty()) {
                // ⭐ Use user-chosen local image
                try {
                    Uri uri = Uri.parse(uriStr);
                    holder.imgDestination.setImageURI(uri);
                } catch (Exception e) {
                    // if something goes wrong, fall back to category image
                    setImageByCategory(holder, d);
                }
            } else {
                // No imageUri -> use category-based image
                setImageByCategory(holder, d);
            }
        }
        // ---------- Texts ----------
        holder.tvName.setText(d.getName());

        String meta = "";
        if (d.getDistrict() != null && !d.getDistrict().isEmpty()) {
            meta = d.getDistrict();
        }
        if (d.getCategory() != null && !d.getCategory().isEmpty()) {
            if (!meta.isEmpty()) meta += " · ";
            meta += d.getCategory();
        }
        holder.tvDistrict.setText(meta);

        holder.tvDescription.setText(d.getDescription());

        // ---------- Counts ----------
        holder.tvLikeCount.setText(String.valueOf(d.getLikes()));
        holder.tvCommentCount.setText(String.valueOf(d.getCommentsCount()));

        // ---------- Favorite icon ----------
        boolean isFav = FavoritesManager.isFavorite(context, d.getId());
        holder.imgFav.setImageResource(
                isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );

        holder.imgFav.setOnClickListener(v -> {
            // Toggle local favorite
            FavoritesManager.toggleFavorite(context, d.getId());

            // Check new state
            boolean nowFav = FavoritesManager.isFavorite(context, d.getId());
            holder.imgFav.setImageResource(
                    nowFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
            );

            // Update likes count visually
            int currentLikes = d.getLikes();
            if (nowFav) {
                currentLikes += 1;
            } else {
                currentLikes -= 1;
                if (currentLikes < 0) currentLikes = 0;
            }
            d.setLikes(currentLikes);
            holder.tvLikeCount.setText(String.valueOf(currentLikes));

            // Update Firestore likes field only for real online documents
            String docId = d.getId();
            if (docId != null && !docId.startsWith("local_")) {
                db.collection("destinations")
                        .document(docId)
                        .update("likes", FieldValue.increment(nowFav ? 1 : -1))
                        .addOnFailureListener(e ->
                                Toast.makeText(context,
                                        "Failed to update likes: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show());
            }
        });

        // ---------- Comment button ----------
        holder.imgComment.setOnClickListener(v -> {
            String docId = d.getId();

            if (docId == null || docId.startsWith("local_")) {
                Toast.makeText(context,
                        "Comments are only available for online destinations.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(context, CommentsActivity.class);
            i.putExtra("docId", docId);
            i.putExtra("name", d.getName());
            context.startActivity(i);
        });

        // ---------- Click whole card -> open detail page ----------
        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, DestinationDetailActivity.class);
            i.putExtra("docId", d.getId());
            i.putExtra("name", d.getName());
            i.putExtra("district", d.getDistrict());
            i.putExtra("category", d.getCategory());
            i.putExtra("description", d.getDescription());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Helper: set image based on category (fallback)
    private void setImageByCategory(ViewHolder holder, Destination d) {
        String cat = d.getCategory() != null ? d.getCategory() : "";

        if (cat.equalsIgnoreCase("Beach")) {
            holder.imgDestination.setImageResource(R.drawable.img_coxs_bazar);
        } else if (cat.equalsIgnoreCase("Hill")) {
            holder.imgDestination.setImageResource(R.drawable.img_sajek_valley);
        } else if (cat.equalsIgnoreCase("Forest")) {
            holder.imgDestination.setImageResource(R.drawable.img_forest_example);
        } else if (cat.equalsIgnoreCase("Camp")) {
            holder.imgDestination.setImageResource(R.drawable.img_camp_example);
        } else if (cat.equalsIgnoreCase("Adventure")) {
            holder.imgDestination.setImageResource(R.drawable.img_adventure_example);
        } else if (cat.equalsIgnoreCase("City")) {
            holder.imgDestination.setImageResource(R.drawable.app_logo);
        } else {
            // generic fallback
            holder.imgDestination.setImageResource(R.mipmap.ic_launcher_round);
        }
    }

    // -------------------- ViewHolder --------------------
    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgDestination;
        TextView tvName, tvDistrict, tvDescription;
        TextView tvLikeCount, tvCommentCount;
        ImageView imgFav, imgComment;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDestination = itemView.findViewById(R.id.imgDestination);

            tvName = itemView.findViewById(R.id.tvDestName);
            tvDistrict = itemView.findViewById(R.id.tvDestDistrict);
            tvDescription = itemView.findViewById(R.id.tvDestDescription);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            tvCommentCount = itemView.findViewById(R.id.tvCommentCount);
            imgFav = itemView.findViewById(R.id.imgFav);
            imgComment = itemView.findViewById(R.id.imgComment);
        }
    }
}