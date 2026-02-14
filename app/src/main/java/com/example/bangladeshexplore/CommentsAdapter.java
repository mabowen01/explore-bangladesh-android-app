package com.example.bangladeshexplore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.ViewHolder> {

    private final Context context;
    private final List<Comment> comments;

    public CommentsAdapter(Context context, List<Comment> comments) {
        this.context = context;
        this.comments = comments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.comment_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment c = comments.get(position);

        holder.tvCommentText.setText(c.getText());
        holder.tvCommentUser.setText(shortUserId(c.getUserId()));
        holder.tvCommentTime.setText(formatTime(c.getCreatedAt()));
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCommentText, tvCommentUser, tvCommentTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCommentText = itemView.findViewById(R.id.tvCommentText);
            tvCommentUser = itemView.findViewById(R.id.tvCommentUser);
            tvCommentTime = itemView.findViewById(R.id.tvCommentTime);
        }
    }

    // Convert UID → shorter format
    private String shortUserId(String uid) {
        if (uid == null) return "Unknown";
        if (uid.length() < 6) return uid;
        return "User-" + uid.substring(0, 6);
    }

    // Format timestamp → human readable date
    private String formatTime(long time) {
        if (time <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(new Date(time));
    }
}