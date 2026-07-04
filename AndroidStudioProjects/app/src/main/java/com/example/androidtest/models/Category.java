package com.example.androidtest.models;

import com.google.gson.annotations.SerializedName;

public class Category {
    public int id;
    public String name;
    @SerializedName("image")
    public String imageUrl;

    public Category(String name, String imageUrl) {
        this.name = name;
        this.imageUrl = imageUrl;
    }
}
