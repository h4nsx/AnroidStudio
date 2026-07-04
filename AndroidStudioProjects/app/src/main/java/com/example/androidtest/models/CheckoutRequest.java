package com.example.androidtest.models;

public class CheckoutRequest {
    private String address;
    private String paymentMethod;

    public CheckoutRequest(String address, String paymentMethod) {
        this.address = address;
        this.paymentMethod = paymentMethod;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
