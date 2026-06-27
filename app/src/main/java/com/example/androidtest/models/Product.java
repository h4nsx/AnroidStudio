package com.example.androidtest.models;

import com.google.gson.annotations.SerializedName;

public class Product {
    public String id;
    public String name;
    public String price;
    
    @SerializedName(value = "imageUrl", alternate = {"image"})
    public String imageUrl;
    
    public float rating = 5.0f;
    public int reviews = 12;
    public BadgeType badgeType = BadgeType.NONE;
    public String description;

    public Product(String id, String name, String price, float rating, int reviews, BadgeType badgeType, String imageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.reviews = reviews;
        this.badgeType = badgeType;
        this.imageUrl = imageUrl;
    }

    public String getPrice() {
        if (price != null && !price.contains("đ")) {
            try {
                double pVal = Double.parseDouble(price);
                return String.format("%,.0fđ", pVal).replace(',', '.');
            } catch (Exception e) {
                return price + "đ";
            }
        }
        return price;
    }
}
