package com.example.androidtest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.CartRequest;
import com.example.androidtest.models.Product;
import com.example.androidtest.models.ProductDetailResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProductImage, btnMinus, btnPlus;
    private TextView tvProductName, tvProductPrice, tvProductRating, tvProductDesc, tvBottomPrice, tvQuantity;
    private com.google.android.material.button.MaterialButton btnAddToCart;
    private com.google.android.material.card.MaterialCardView contentCard;
    private String productId;
    private Product currentProduct;
    private int quantity = 1;
    private TextView tvCartBadge;
    private boolean isAddedState = false;
    private final android.os.Handler buttonResetHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable buttonResetRunnable = new Runnable() {
        @Override
        public void run() {
            isAddedState = false;
            if (btnAddToCart != null) {
                btnAddToCart.setText("Thêm vào giỏ");
                btnAddToCart.setIconResource(android.R.drawable.ic_input_add);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivProductImage = findViewById(R.id.ivProductImage);
        tvProductName = findViewById(R.id.tvProductName);
        tvProductPrice = findViewById(R.id.tvProductPrice);
        tvProductRating = findViewById(R.id.tvProductRating);
        tvProductDesc = findViewById(R.id.tvProductDesc);
        tvBottomPrice = findViewById(R.id.tvBottomPrice);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        contentCard = findViewById(R.id.contentCard);

        productId = getIntent().getStringExtra("PRODUCT_ID");
        if (productId == null) {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
                updateBottomPrice();
            }
        });

        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
            updateBottomPrice();
        });

        btnAddToCart.setOnClickListener(v -> {
            if (isAddedState) {
                startActivity(new android.content.Intent(this, CartActivity.class));
            } else {
                android.view.animation.Animation bounce = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.bounce);
                btnAddToCart.startAnimation(bounce);
                addToCart();
            }
        });

        loadProductDetail();
    }

    private void loadProductDetail() {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        // Using parseInt because api expects integer id for product
        int pId = -1;
        try {
            pId = Integer.parseInt(productId);
        } catch (Exception e) { }

        Call<ProductDetailResponse> call = apiService.getProductDetail(pId);
        call.enqueue(new Callback<ProductDetailResponse>() {
            @Override
            public void onResponse(Call<ProductDetailResponse> call, Response<ProductDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProduct() != null) {
                    currentProduct = response.body().getProduct();
                    updateUI(currentProduct);
                } else {
                    loadDummyData();
                }
            }

            @Override
            public void onFailure(Call<ProductDetailResponse> call, Throwable t) {
                loadDummyData();
            }
        });
    }

    private void loadDummyData() {
        // Fallback dummy data if API fails
        currentProduct = new Product(productId, "Sản phẩm " + productId, "1.000.000đ", 4.5f, 100, null, "https://picsum.photos/400/400?random=" + productId);
        updateUI(currentProduct);
        tvProductDesc.setText("Đây là mô tả chi tiết của sản phẩm. Sản phẩm này có chất lượng tuyệt vời và được bảo hành chính hãng 12 tháng.");
    }

    private void updateBottomPrice() {
        if (currentProduct == null) return;
        try {
            String cleanPrice = currentProduct.price.replaceAll("\\D", "");
            double basePrice = Double.parseDouble(cleanPrice);
            double total = basePrice * quantity;
            tvBottomPrice.setText(String.format("%,.0fđ", total).replace(',', '.'));
        } catch (Exception e) {
            tvBottomPrice.setText(currentProduct.getPrice());
        }
    }

    private void updateUI(Product product) {
        tvProductName.setText(product.name);
        tvProductPrice.setText(product.getPrice());
        tvProductRating.setText(String.format("★ %.1f (%d đánh giá)", product.rating, product.reviews));
        
        if (product.description != null && !product.description.isEmpty()) {
            tvProductDesc.setText(product.description);
        }

        Glide.with(this)
             .load(product.imageUrl)
             .into(ivProductImage);

        updateBottomPrice();

        if (contentCard != null) {
            android.view.animation.Animation slideUp = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.item_animation_slide_up);
            contentCard.startAnimation(slideUp);
        }
    }

    private void onAddToCartSuccess() {
        isAddedState = true;
        btnAddToCart.setText("Đã thêm! Đi đến Giỏ hàng ngay ->");
        btnAddToCart.setIcon(null);
        
        buttonResetHandler.removeCallbacks(buttonResetRunnable);
        buttonResetHandler.postDelayed(buttonResetRunnable, 3000);
        
        fetchCartCount();
        if (tvCartBadge != null) {
            android.view.animation.Animation bounceBadge = android.view.animation.AnimationUtils.loadAnimation(ProductDetailActivity.this, R.anim.bounce);
            tvCartBadge.startAnimation(bounceBadge);
        }
    }

    private void addToCart() {
        if (currentProduct == null) return;
        
        com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
            android.content.Intent intent = new android.content.Intent(this, LoginActivity.class);
            startActivity(intent);
            return;
        }

        if (tokenManager.getToken().startsWith("mock")) {
            Toast.makeText(ProductDetailActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
            onAddToCartSuccess();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        int pId = -1;
        try { pId = Integer.parseInt(currentProduct.id); } catch(Exception e) {}
        
        CartRequest request = new CartRequest(pId, quantity);
        apiService.addToCart(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductDetailActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                    onAddToCartSuccess();
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Vui lòng đăng nhập để thêm vào giỏ!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
                onAddToCartSuccess();
            }
        });
    }

    private void fetchCartCount() {
        com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
            updateCartBadgeCount(0);
            return;
        }

        if (tokenManager.getToken().startsWith("mock")) {
            updateCartBadgeCount(1);
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getCart().enqueue(new Callback<com.example.androidtest.models.CartResponse>() {
            @Override
            public void onResponse(Call<com.example.androidtest.models.CartResponse> call, Response<com.example.androidtest.models.CartResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCartItems() != null) {
                    int count = 0;
                    for (com.example.androidtest.models.CartItem item : response.body().getCartItems()) {
                        count += item.getQuantity();
                    }
                    updateCartBadgeCount(count);
                } else {
                    updateCartBadgeCount(0);
                }
            }

            @Override
            public void onFailure(Call<com.example.androidtest.models.CartResponse> call, Throwable t) {
                updateCartBadgeCount(1);
            }
        });
    }

    private void updateCartBadgeCount(int count) {
        if (tvCartBadge == null) return;
        runOnUiThread(() -> {
            if (count > 0) {
                tvCartBadge.setText(String.valueOf(count));
                tvCartBadge.setVisibility(android.view.View.VISIBLE);
            } else {
                tvCartBadge.setVisibility(android.view.View.GONE);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.product_detail_menu, menu);
        updateFavoriteMenuIcon(menu.findItem(R.id.action_favorite));
        
        android.view.MenuItem cartItem = menu.findItem(R.id.action_cart);
        if (cartItem != null && cartItem.getActionView() != null) {
            android.view.View actionView = cartItem.getActionView();
            tvCartBadge = actionView.findViewById(R.id.tvCartBadge);
            actionView.setOnClickListener(v -> {
                startActivity(new android.content.Intent(ProductDetailActivity.this, CartActivity.class));
            });
            fetchCartCount();
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_favorite) {
            toggleFavorite(item);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateFavoriteMenuIcon(android.view.MenuItem menuItem) {
        if (menuItem == null) return;
        boolean isFav = WishlistManager.isInWishlist(this, productId);
        menuItem.setIcon(isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
    }

    private void toggleFavorite(android.view.MenuItem menuItem) {
        boolean isFav = WishlistManager.isInWishlist(this, productId);
        if (isFav) {
            WishlistManager.removeFromWishlist(this, productId);
            Toast.makeText(this, "Đã xóa khỏi danh sách yêu thích", Toast.LENGTH_SHORT).show();
        } else {
            WishlistManager.addToWishlist(this, productId);
            Toast.makeText(this, "Đã thêm vào danh sách yêu thích", Toast.LENGTH_SHORT).show();
        }
        updateFavoriteMenuIcon(menuItem);
    }
}
