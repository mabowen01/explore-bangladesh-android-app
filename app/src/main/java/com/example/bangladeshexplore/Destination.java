package com.example.bangladeshexplore;

public class Destination {

    private String id;
    private String name;
    private String district;
    private String category;
    private String description;
    private String imageUri;      // ⭐ new field
    private int likes;
    private int commentsCount;

    public Destination() {
        // required empty constructor for Firestore
    }

    // Optional convenience constructor
    public Destination(String id, String name, String district,
                       String category, String description,
                       String imageUri, int likes, int commentsCount) {
        this.id = id;
        this.name = name;
        this.district = district;
        this.category = category;
        this.description = description;
        this.imageUri = imageUri;
        this.likes = likes;
        this.commentsCount = commentsCount;
    }

    // ---- getters / setters ----
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // ⭐ imageUri getter/setter
    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public int getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(int commentsCount) {
        this.commentsCount = commentsCount;
    }
}