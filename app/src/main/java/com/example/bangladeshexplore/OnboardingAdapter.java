package com.example.bangladeshexplore;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private final int[] images;
    private final String[] titles;
    private final String[] descriptions;

    public OnboardingAdapter(int[] images, String[] titles, String[] descriptions) {
        this.images = images;
        this.titles = titles;
        this.descriptions = descriptions;
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.onboarding_item, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        holder.imgSlide.setImageResource(images[position]);
        holder.tvTitle.setText(titles[position]);
        holder.tvDescription.setText(descriptions[position]);

        // Footer credit only on last slide (position 2)
        if (position == 2) {
            holder.tvFooter.setText("Developed by Md Mahadi Hasan (马博文)  202237022");
            holder.tvFooter.setVisibility(View.VISIBLE);
        } else {
            holder.tvFooter.setText("");
            holder.tvFooter.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {

        ImageView imgSlide;
        TextView tvTitle, tvDescription, tvFooter;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSlide = itemView.findViewById(R.id.imgSlide);
            tvTitle = itemView.findViewById(R.id.tvSlideTitle);
            tvDescription = itemView.findViewById(R.id.tvSlideDescription);
            tvFooter = itemView.findViewById(R.id.tvSlideFooter);
        }
    }
}