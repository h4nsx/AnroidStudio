package com.example.androidtest.models;

import java.util.List;

public class OrdersResponse {
    private boolean success;
    private List<Order> orders;

    public boolean isSuccess() {
        return success;
    }

    public List<Order> getOrders() {
        return orders;
    }
}
