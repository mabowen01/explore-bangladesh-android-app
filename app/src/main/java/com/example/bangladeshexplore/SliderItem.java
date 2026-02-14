package com.example.bangladeshexplore;

public class SliderItem {
    private int imageResId;
    private String text;

    public SliderItem(int imageResId, String text) {
        this.imageResId = imageResId;
        this.text = text;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getText() {
        return text;
    }
}