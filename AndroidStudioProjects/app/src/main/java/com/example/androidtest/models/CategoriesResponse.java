package com.example.androidtest.models;

import java.util.List;

public class CategoriesResponse {
    private boolean success;
    private List<Category> categories;

    public boolean isSuccess() {
        return success;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
