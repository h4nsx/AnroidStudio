package com.example.androidtest;

import android.content.Intent;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.CartItem;
import com.example.androidtest.models.CartUpdateQuantityRequest;
import com.example.androidtest.models.CartResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private CartAdapter cartAdapter;
    private List<CartItem> cartList = new ArrayList<>();
    private TextView tvTotalPrice;
    private Button btnGoToCheckout;
    private String currentTotalStr = "0đ";
    private RecommendationAdapter recommendationAdapter;
    private List<com.example.androidtest.models.Product> recommendationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnGoToCheckout = findViewById(R.id.btnGoToCheckout);

        rvCart = findViewById(R.id.rvCart);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(cartList);
        rvCart.setAdapter(cartAdapter);

        RecyclerView rvRecommendations = findViewById(R.id.rvEmptyCartRecommendations);
        if (rvRecommendations != null) {
            rvRecommendations.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            recommendationAdapter = new RecommendationAdapter(recommendationList);
            rvRecommendations.setAdapter(recommendationAdapter);
            loadRecommendations();
        }

        // Implement Swipe-to-Delete
        androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback itemTouchHelperCallback = 
            new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(0, androidx.recyclerview.widget.ItemTouchHelper.LEFT) {
                @Override
                public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                    return false;
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    int position = viewHolder.getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && position < cartList.size()) {
                        CartItem item = cartList.get(position);
                        deleteCartItem(item.getId(), position);
                    }
                }

                @Override
                public void onChildDraw(@NonNull android.graphics.Canvas c, @NonNull RecyclerView recyclerView, 
                                       @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, 
                                       int actionState, boolean isCurrentlyActive) {
                    View itemView = viewHolder.itemView;
                    android.graphics.Paint paint = new android.graphics.Paint();
                    paint.setColor(android.graphics.Color.parseColor("#FF3B30")); // iOS style vibrant red

                    if (dX < 0) { // Swiping left
                        c.drawRect((float) itemView.getRight() + dX, (float) itemView.getTop(),
                                (float) itemView.getRight(), (float) itemView.getBottom(), paint);
                    }

                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                }
            };
        
        new androidx.recyclerview.widget.ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(rvCart);

        btnGoToCheckout.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
                return;
            }
            
            StringBuilder summary = new StringBuilder();
            for (CartItem item : cartList) {
                if (item.getProduct() != null) {
                    summary.append(item.getQuantity()).append("x ").append(item.getProduct().name).append("\n");
                }
            }
            
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            intent.putExtra("TOTAL_PRICE", currentTotalStr);
            intent.putExtra("ORDER_SUMMARY", summary.toString());
            startActivity(intent);
        });

        View btnGoShopping = findViewById(R.id.btnGoShopping);
        if (btnGoShopping != null) {
            btnGoShopping.setOnClickListener(v -> finish());
        }

        loadCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart(); // Refresh cart if returning from checkout
    }

    private void loadCart() {
        com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
        if (tokenManager.getToken() != null && tokenManager.getToken().startsWith("mock")) {
            loadDummyCart();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getCart().enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCartItems() != null) {
                    cartList.clear();
                    cartList.addAll(response.body().getCartItems());
                    cartAdapter.notifyDataSetChanged();
                    calculateTotal();
                } else {
                    loadDummyCart();
                }
            }
            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                loadDummyCart();
            }
        });
    }

    private void loadDummyCart() {
        cartList.clear();
        // Since we are bypassing login in tests, we load dummy data if server is off
        CartItem item1 = new CartItem();
        item1.setId(1);
        item1.setQuantity(1);
        com.example.androidtest.models.Product p1 = new com.example.androidtest.models.Product("1", "Sản phẩm Test", "1.500.000đ", 5.0f, 10, null, "https://picsum.photos/400/400?random=1");
        item1.setProduct(p1);
        cartList.add(item1);
        cartAdapter.notifyDataSetChanged();
        calculateTotal();
    }

    private void calculateTotal() {
        long total = 0;
        for (CartItem item : cartList) {
            if (item.getProduct() != null && item.getProduct().price != null) {
                try {
                    String priceStr = item.getProduct().price.replaceAll("\\D", "");
                    total += Long.parseLong(priceStr) * item.getQuantity();
                } catch (Exception e) {}
            }
        }
        currentTotalStr = String.format("%,dđ", total).replace(",", ".");
        tvTotalPrice.setText(currentTotalStr);
        showEmptyState(cartList.isEmpty());
    }

    private void showEmptyState(boolean isEmpty) {
        View layoutEmptyCart = findViewById(R.id.layoutEmptyCart);
        View cardSummary = findViewById(R.id.cardSummary);
        if (layoutEmptyCart != null) {
            layoutEmptyCart.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (cardSummary != null) {
            cardSummary.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
        rvCart.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void updateCartQuantity(int cartId, int newQuantity, int position) {
        if (newQuantity <= 0) {
            deleteCartItem(cartId, position);
            return;
        }
        
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.updateCartQuantity(cartId, new CartUpdateQuantityRequest(newQuantity)).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    cartList.get(position).setQuantity(newQuantity);
                    cartAdapter.notifyItemChanged(position);
                    calculateTotal();
                }
            }
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                // If dummy mode
                cartList.get(position).setQuantity(newQuantity);
                cartAdapter.notifyItemChanged(position);
                calculateTotal();
            }
        });
    }

    private void deleteCartItem(int cartId, int position) {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.removeFromCart(cartId).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    cartList.remove(position);
                    cartAdapter.notifyItemRemoved(position);
                    calculateTotal();
                }
            }
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                cartList.remove(position);
                cartAdapter.notifyItemRemoved(position);
                calculateTotal();
            }
        });
    }

    public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
        private List<CartItem> items;
        public CartAdapter(List<CartItem> items) { this.items = items; }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            CartItem item = items.get(position);
            if (item.getProduct() != null) {
                holder.tvName.setText(item.getProduct().name);
                holder.tvPrice.setText(item.getProduct().getPrice());
                Glide.with(holder.itemView.getContext()).load(item.getProduct().imageUrl).into(holder.ivImage);
            }
            holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

            holder.btnMinus.setOnClickListener(v -> updateCartQuantity(item.getId(), item.getQuantity() - 1, position));
            holder.btnPlus.setOnClickListener(v -> updateCartQuantity(item.getId(), item.getQuantity() + 1, position));
            holder.btnDelete.setOnClickListener(v -> deleteCartItem(item.getId(), position));
        }

        @Override
        public int getItemCount() { return items.size(); }

        class CartViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage, btnMinus, btnPlus, btnDelete;
            TextView tvName, tvPrice, tvQuantity;
            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                ivImage = itemView.findViewById(R.id.ivCartItem);
                tvName = itemView.findViewById(R.id.tvCartItemName);
                tvPrice = itemView.findViewById(R.id.tvCartItemPrice);
                tvQuantity = itemView.findViewById(R.id.tvQuantity);
                btnMinus = itemView.findViewById(R.id.btnMinus);
                btnPlus = itemView.findViewById(R.id.btnPlus);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }

    private void loadRecommendations() {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getProducts(null).enqueue(new Callback<com.example.androidtest.models.ProductsResponse>() {
            @Override
            public void onResponse(Call<com.example.androidtest.models.ProductsResponse> call, Response<com.example.androidtest.models.ProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                    recommendationList.clear();
                    List<com.example.androidtest.models.Product> list = response.body().getProducts();
                    if (list.size() > 8) {
                        recommendationList.addAll(list.subList(0, 8));
                    } else {
                        recommendationList.addAll(list);
                    }
                    recommendationAdapter.notifyDataSetChanged();
                } else {
                    loadDummyRecommendations();
                }
            }

            @Override
            public void onFailure(Call<com.example.androidtest.models.ProductsResponse> call, Throwable t) {
                loadDummyRecommendations();
            }
        });
    }

    private void loadDummyRecommendations() {
        recommendationList.clear();
        recommendationList.add(new com.example.androidtest.models.Product("1", "Táo Envy Mỹ", "120.000đ", 4.8f, 15, null, "https://picsum.photos/400/400?random=11"));
        recommendationList.add(new com.example.androidtest.models.Product("2", "Cam Sành Hàm Yên", "45.000đ", 4.5f, 22, null, "https://picsum.photos/400/400?random=12"));
        recommendationList.add(new com.example.androidtest.models.Product("3", "Nho Mẫu Đơn", "350.000đ", 4.9f, 8, null, "https://picsum.photos/400/400?random=13"));
        recommendationAdapter.notifyDataSetChanged();
    }

    public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {
        private List<com.example.androidtest.models.Product> list;
        public RecommendationAdapter(List<com.example.androidtest.models.Product> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null) {
                params.width = (int) (170 * parent.getContext().getResources().getDisplayMetrics().density);
                view.setLayoutParams(params);
            }
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            com.example.androidtest.models.Product product = list.get(position);
            holder.tvProductName.setText(product.name);
            holder.tvRating.setText(String.format("★ %.1f", product.rating));
            holder.tvPrice.setText(product.getPrice());
            Glide.with(holder.itemView.getContext()).load(product.imageUrl).into(holder.ivProduct);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(CartActivity.this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.id);
                startActivity(intent);
            });

            holder.btnBuy.setOnClickListener(v -> {
                com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(CartActivity.this);
                if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
                    Toast.makeText(CartActivity.this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(CartActivity.this, LoginActivity.class));
                    return;
                }

                if (tokenManager.getToken().startsWith("mock")) {
                    Toast.makeText(CartActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                    loadCart();
                    return;
                }

                ApiService apiService = ApiClient.getClient(CartActivity.this).create(ApiService.class);
                int pId = -1;
                try { pId = Integer.parseInt(product.id); } catch(Exception e) {}
                
                com.example.androidtest.models.CartRequest request = new com.example.androidtest.models.CartRequest(pId, 1);
                apiService.addToCart(request).enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(CartActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                            loadCart();
                        } else {
                            Toast.makeText(CartActivity.this, "Lỗi, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(CartActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                        loadCart();
                    }
                });
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivProduct;
            TextView tvProductName, tvRating, tvPrice;
            com.google.android.material.button.MaterialButton btnBuy;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                ivProduct = itemView.findViewById(R.id.ivProduct);
                tvProductName = itemView.findViewById(R.id.tvProductName);
                tvRating = itemView.findViewById(R.id.tvRating);
                tvPrice = itemView.findViewById(R.id.tvPrice);
                btnBuy = itemView.findViewById(R.id.btnBuy);
            }
        }
    }
}
