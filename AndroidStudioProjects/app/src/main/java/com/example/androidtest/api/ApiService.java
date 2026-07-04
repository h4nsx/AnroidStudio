package com.example.androidtest.api;

import com.example.androidtest.models.*;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // 1. Authentication
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<ApiResponse> register(@Body RegisterRequest request);

    @POST("auth/forgot-password")
    Call<ApiResponse> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("auth/verify-email")
    Call<ApiResponse> verifyEmail(@Body VerifyEmailRequest request);

    // 2. Products
    @GET("products")
    Call<ProductsResponse> getProducts(@Query("q") String query);

    @GET("products/{id}")
    Call<ProductDetailResponse> getProductDetail(@Path("id") int id);

    // 3. User
    @GET("users/profile")
    Call<UserProfileResponse> getUserProfile();

    @PUT("users/profile")
    Call<ApiResponse> updateUserProfile(@Body User user);

    // 4. Cart
    @GET("cart")
    Call<CartResponse> getCart();

    @POST("cart")
    Call<ApiResponse> addToCart(@Body CartRequest request);

    @PUT("cart/{id}")
    Call<ApiResponse> updateCartQuantity(@Path("id") int cartId, @Body CartUpdateQuantityRequest request);

    @DELETE("cart/{id}")
    Call<ApiResponse> removeFromCart(@Path("id") int cartId);

    // 5. Payment
    @POST("orders/checkout")
    Call<ApiResponse> checkout(@Body CheckoutRequest request);

    // 6. Categories
    @GET("categories")
    Call<CategoriesResponse> getCategories();

    // 7. Orders
    @GET("orders")
    Call<com.example.androidtest.models.OrdersResponse> getOrders();

    @POST("products/{id}/rate")
    Call<ApiResponse> rateProduct(@Path("id") int productId, @Body RateRequest request);
}
