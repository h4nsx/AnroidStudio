package com.example.androidtest.models;

import com.google.gson.annotations.SerializedName;

public class CartItem {
    @SerializedName("cartId")
    private int id; // Cart item ID
    private int productId;
    private int quantity;
    private Product product;
    
    // Flat fields from SQLite join query
    private String name;
    private String image;
    @SerializedName("productPrice")
    private String price;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public Product getProduct() { 
        if (product != null) {
            return product;
        }
        if (name != null) {
            // Construct Product on the fly from flat fields
            String formattedPrice = price;
            if (formattedPrice != null && !formattedPrice.contains("đ")) {
                try {
                    double pVal = Double.parseDouble(formattedPrice);
                    formattedPrice = String.format("%,.0fđ", pVal).replace(',', '.');
                } catch (Exception e) {
                    formattedPrice = formattedPrice + "đ";
                }
            }
            product = new Product(String.valueOf(productId), name, formattedPrice, 5.0f, 0, BadgeType.NONE, image);
            return product;
        }
        return null; 
    }
    public void setProduct(Product product) { this.product = product; }
}
