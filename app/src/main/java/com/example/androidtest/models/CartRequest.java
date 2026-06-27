package com.example.androidtest.models;

public class CartRequest {
    private int productId;
    private int quantity;

    public CartRequest(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}
