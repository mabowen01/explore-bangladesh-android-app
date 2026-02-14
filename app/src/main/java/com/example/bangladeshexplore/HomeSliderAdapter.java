package com.example.bangladeshexplore;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HomeSliderAdapter extends RecyclerView.Adapter<HomeSliderAdapter.SliderVH> {

    private final List<SliderItem> items;

    public HomeSliderAdapter(List<SliderItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public SliderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_slider, parent, false);
        return new SliderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderVH holder, int position) {
        SliderItem item = items.get(position);
        holder.imgSlider.setImageResource(item.getImageResId());
        holder.tvSliderText.setText(item.getText());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SliderVH extends RecyclerView.ViewHolder {
        ImageView imgSlider;
        TextView tvSliderText;

        public SliderVH(@NonNull View itemView) {
            super(itemView);
            imgSlider = itemView.findViewById(R.id.imgSlider);
            tvSliderText = itemView.findViewById(R.id.tvSliderText);
        }
    }
}