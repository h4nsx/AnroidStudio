package com.example.androidtest.models;

public class RateRequest {
    public float rating;
    public String review; // optional review text

    public RateRequest(float rating, String review) {
        this.rating = rating;
        this.review = review;
    }
}
