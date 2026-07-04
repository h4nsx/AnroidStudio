package com.example.androidtest.models;

import java.util.List;

public class Order {
    public int id;
    public int userId;
    public String date;
    public double totalAmount;
    public String status;
    public String address;
    public String paymentMethod;
    public List<OrderItem> items;

    public String getFormattedTotal() {
        return String.format("%,.0fđ", totalAmount).replace(',', '.');
    }
}
