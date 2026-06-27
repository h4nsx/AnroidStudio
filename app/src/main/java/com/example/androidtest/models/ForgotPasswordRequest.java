package com.example.androidtest.models;

public class ForgotPasswordRequest {
    private String email;
    private String newPassword;

    public ForgotPasswordRequest(String email, String newPassword) {
        this.email = email;
        this.newPassword = newPassword;
    }
}
