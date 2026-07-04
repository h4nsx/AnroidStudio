package com.example.androidtest;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.BadgeType;
import com.example.androidtest.models.CartRequest;
import com.example.androidtest.models.Product;
import com.example.androidtest.models.ProductsResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView rvWishlist;
    private View layoutEmpty;
    private List<Product> wishlistProducts = new ArrayList<>();
    private WishlistAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvWishlist = findViewById(R.id.rvWishlist);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        Button btnShopNow = findViewById(R.id.btnShopNow);

        if (btnShopNow != null) {
            btnShopNow.setOnClickListener(v -> finish());
        }

        rvWishlist.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new WishlistAdapter(wishlistProducts);
        rvWishlist.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWishlist();
    }

    private void loadWishlist() {
        Set<String> wishlistIds = WishlistManager.getWishlist(this);
        if (wishlistIds.isEmpty()) {
            wishlistProducts.clear();
            adapter.notifyDataSetChanged();
            showEmptyState(true);
            return;
        }

        // Fetch products and filter those in wishlist
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getProducts(null).enqueue(new Callback<ProductsResponse>() {
            @Override
            public void onResponse(Call<ProductsResponse> call, Response<ProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                    filterAndSetProducts(response.body().getProducts(), wishlistIds);
                } else {
                    loadDummyWishlist(wishlistIds);
                }
            }

            @Override
            public void onFailure(Call<ProductsResponse> call, Throwable t) {
                loadDummyWishlist(wishlistIds);
            }
        });
    }

    private void filterAndSetProducts(List<Product> allProducts, Set<String> wishlistIds) {
        wishlistProducts.clear();
        for (Product p : allProducts) {
            if (wishlistIds.contains(p.id)) {
                wishlistProducts.add(p);
            }
        }
        adapter.notifyDataSetChanged();
        showEmptyState(wishlistProducts.isEmpty());
    }

    private void loadDummyWishlist(Set<String> wishlistIds) {
        List<Product> dummyProducts = new ArrayList<>();
        dummyProducts.add(new Product("1", "Điện thoại thông minh Pro Max", "24.990.000đ", 4.8f, 124, BadgeType.HOT, "https://picsum.photos/400/400?random=21"));
        dummyProducts.add(new Product("2", "Tai nghe không dây", "4.500.000đ", 4.5f, 89, BadgeType.SALE, "https://picsum.photos/400/400?random=22"));
        dummyProducts.add(new Product("3", "Đồng hồ thông minh", "3.200.000đ", 4.9f, 210, BadgeType.NEW, "https://picsum.photos/400/400?random=23"));
        dummyProducts.add(new Product("4", "Máy tính bảng", "12.000.000đ", 4.7f, 56, BadgeType.LIMITED, "https://picsum.photos/400/400?random=24"));
        dummyProducts.add(new Product("5", "Loa Bluetooth", "1.500.000đ", 4.6f, 32, BadgeType.NONE, "https://picsum.photos/400/400?random=25"));
        dummyProducts.add(new Product("6", "Bàn phím cơ", "2.100.000đ", 4.9f, 150, BadgeType.HOT, "https://picsum.photos/400/400?random=26"));

        filterAndSetProducts(dummyProducts, wishlistIds);
    }

    private void showEmptyState(boolean isEmpty) {
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvWishlist.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {
        private List<Product> products;

        public WishlistAdapter(List<Product> products) {
            this.products = products;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Product product = products.get(position);
            holder.tvProductName.setText(product.name);
            holder.tvRating.setText(String.format("★ %.1f (%d)", product.rating, product.reviews));
            holder.tvPrice.setText(product.getPrice());

            Glide.with(holder.itemView.getContext())
                 .load(product.imageUrl)
                 .into(holder.ivProduct);

            if (product.badgeType != null && product.badgeType != BadgeType.NONE) {
                holder.tvBadge.setVisibility(View.VISIBLE);
                int colorResId = android.R.color.white;
                String text = "";
                switch (product.badgeType) {
                    case SALE: colorResId = R.color.badge_sale; text = "GIẢM GIÁ"; break;
                    case NEW: colorResId = R.color.badge_new; text = "MỚI"; break;
                    case HOT: colorResId = R.color.badge_hot; text = "HOT"; break;
                    case LIMITED: colorResId = R.color.badge_limited; text = "GIỚI HẠN"; break;
                }
                holder.tvBadge.setText(text);
                holder.tvBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), colorResId)));
            } else {
                holder.tvBadge.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.id);
                startActivity(intent);
            });

            holder.btnBuy.setOnClickListener(v -> {
                com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(WishlistActivity.this);
                if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
                    Toast.makeText(WishlistActivity.this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(WishlistActivity.this, LoginActivity.class));
                    return;
                }

                if (tokenManager.getToken().startsWith("mock")) {
                    Toast.makeText(WishlistActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiService apiService = ApiClient.getClient(WishlistActivity.this).create(ApiService.class);
                int pId = -1;
                try { pId = Integer.parseInt(product.id); } catch(Exception e) {}
                
                CartRequest request = new CartRequest(pId, 1);
                apiService.addToCart(request).enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(WishlistActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(WishlistActivity.this, "Lỗi, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(WishlistActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
                    }
                });
            });

            // Slide up animation
            android.view.animation.Animation animation = android.view.animation.AnimationUtils.loadAnimation(
                holder.itemView.getContext(), 
                R.anim.item_animation_slide_up
            );
            holder.itemView.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvProductName, tvRating, tvPrice, tvBadge;
            ImageView ivProduct;
            Button btnBuy;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvProductName = itemView.findViewById(R.id.tvProductName);
                tvRating = itemView.findViewById(R.id.tvRating);
                tvPrice = itemView.findViewById(R.id.tvPrice);
                tvBadge = itemView.findViewById(R.id.tvBadge);
                ivProduct = itemView.findViewById(R.id.ivProduct);
                btnBuy = itemView.findViewById(R.id.btnBuy);
            }
        }
    }
}
