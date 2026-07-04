# AppBanHang API Description and Guide

This guide provides full documentation for the AppBanHang backend API and explains how to connect and consume these endpoints from your frontend (such as Android with Retrofit).

## Base URL
Assuming you are running the backend locally on port 3000, your base URL will be:
- **Emulator**: `http://10.0.2.2:3000/api`
- **Physical Device**: `http://<YOUR_LOCAL_IP>:3000/api`

## Authentication Setup
APIs that require a logged-in user use JSON Web Tokens (JWT). 
When you receive a `token` from the Login API, you must include it in the Header of all subsequent authenticated requests:
```http
Authorization: Bearer <YOUR_TOKEN_HERE>
```

---

## 1. Authentication APIs (No Token Required)

### 1.1. Login (Xác thực đăng nhập)
- **Endpoint**: `/auth/login`
- **Method**: `POST`
- **Body**:
  ```json
  {
      "email": "user@example.com",
      "password": "123"
  }
  ```
- **Response**: Returns a `token` and `user` profile data. Save this token locally (e.g., SharedPreferences) to use in authenticated endpoints.

### 1.2. Register (Lưu tài khoản mới)
- **Endpoint**: `/auth/register`
- **Method**: `POST`
- **Body**:
  ```json
  {
      "name": "Nguyen Van A",
      "email": "user@example.com",
      "password": "123",
      "phone": "0901234567" // Optional
  }
  ```

### 1.3. Forgot Password (Xử lý khôi phục)
- **Endpoint**: `/auth/forgot-password`
- **Method**: `POST`
- **Body**:
  ```json
  {
      "email": "user@example.com",
      "newPassword": "newpassword456"
  }
  ```

---

## 2. Product APIs (No Token Required)

### 2.1. Home - Load Danh Sách Sản Phẩm
- **Endpoint**: `/products`
- **Method**: `GET`
- **Query Params**: `?q=keyword` (Optional: used for search feature)
- **Example**: `/products?q=iphone`

### 2.2. Detail - Load Chi Tiết Sản Phẩm
- **Endpoint**: `/products/:id`
- **Method**: `GET`
- **Example**: `/products/1`

---

## 3. User APIs (Token Required)

### 3.1. Info - Load Thông tin User
- **Endpoint**: `/users/profile`
- **Method**: `GET`
- **Response**: Returns your profile data.

### 3.2. Update - Cập nhật Thông tin User
- **Endpoint**: `/users/profile`
- **Method**: `PUT`
- **Body**: (You only need to send the fields you want to change)
  ```json
  {
      "name": "New Name",
      "phone": "0987654321",
      "avatar": "http://url-to-new-avatar.png"
  }
  ```

---

## 4. Cart APIs (Token Required)

### 4.1. Cart - Xem Giỏ Hàng
- **Endpoint**: `/cart`
- **Method**: `GET`
- **Response**: Returns the array of cart items with product details and a `total` price.

### 4.2. Thêm vào Giỏ Hàng
- **Endpoint**: `/cart`
- **Method**: `POST`
- **Body**:
  ```json
  {
      "productId": 1,
      "quantity": 1 // Defaults to 1 if omitted
  }
  ```
- **Note**: If the product already exists in the cart, its quantity will simply be incremented.

### 4.3. Cập nhật Số Lượng (Sửa Giỏ Hàng)
- **Endpoint**: `/cart/:id` (Replace `:id` with the `cartId`, NOT `productId`)
- **Method**: `PUT`
- **Body**:
  ```json
  {
      "quantity": 3
  }
  ```
- **Note**: Setting quantity to 0 will remove it.

### 4.4. Xóa khỏi Giỏ Hàng
- **Endpoint**: `/cart/:id`
- **Method**: `DELETE`

---

## 5. Payment APIs (Token Required)

### 5.1. Payment - Lưu Đơn Hàng (Checkout)
- **Endpoint**: `/orders/checkout`
- **Method**: `POST`
- **Body**:
  ```json
  {
      "address": "123 Tran Hung Dao, Q1, HCM",
      "paymentMethod": "COD" // Optional, default is COD
  }
  ```
- **Action**: This endpoint will read all items in your cart, calculate the total, insert into `Orders` & `OrderDetails`, and completely **EMPTY** the user's cart automatically using an SQL Transaction.

---

## Connecting via Retrofit (Android Example)

Create an interface in your Android App:

```kotlin
interface ApiService {

    // Login
    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // Get Products (with optional search)
    @GET("products")
    fun getProducts(@Query("q") query: String?): Call<ProductResponse>

    // Add to Cart (Requires Token)
    @POST("cart")
    fun addToCart(
        @Header("Authorization") token: String, 
        @Body request: CartRequest
    ): Call<ApiResponse>
    
    // Checkout (Requires Token)
    @POST("orders/checkout")
    fun checkout(
        @Header("Authorization") token: String,
        @Body request: CheckoutRequest
    ): Call<ApiResponse>
}
```

### Retrofit Interceptor Tip
Instead of manually passing `@Header("Authorization") token: String` in every function, it's recommended to set up an OkHttp Interceptor that automatically adds the `Bearer <token>` to the headers if the token exists in your SharedPreferences.
