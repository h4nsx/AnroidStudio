package com.example.androidtest.models;

import java.util.List;

public class CartResponse {
    private boolean success;
    private List<CartItem> cartItems;
    private double total;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public List<CartItem> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItem> cartItems) { this.cartItems = cartItems; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
