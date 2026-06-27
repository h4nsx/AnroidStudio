package com.example.androidtest.models;

import com.google.gson.annotations.SerializedName;

public class OrderItem {
    public int id;
    public int orderId;
    public int productId;
    public int quantity;
    public double price;
    public String name;
    
    @SerializedName(value = "imageUrl", alternate = {"image"})
    public String imageUrl;

    public String getFormattedPrice() {
        return String.format("%,.0fđ", price).replace(',', '.');
    }
}
