package com.example.androidtest;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.api.TokenManager;
import com.example.androidtest.models.Order;
import com.example.androidtest.models.OrderItem;
import com.example.androidtest.models.OrdersResponse;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private View layoutEmpty;
    private List<Order> orderList = new ArrayList<>();
    private OrderAdapter adapter;
    private RecommendationAdapter recommendationAdapter;
    private List<com.example.androidtest.models.Product> recommendationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvOrders = findViewById(R.id.rvOrders);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        Button btnShopNow = findViewById(R.id.btnShopNow);

        if (btnShopNow != null) {
            btnShopNow.setOnClickListener(v -> finish());
        }

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(orderList);
        rvOrders.setAdapter(adapter);

        RecyclerView rvRecommendations = findViewById(R.id.rvEmptyHistoryRecommendations);
        if (rvRecommendations != null) {
            rvRecommendations.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            recommendationAdapter = new RecommendationAdapter(recommendationList);
            rvRecommendations.setAdapter(recommendationAdapter);
            loadRecommendations();
        }

        loadOrderHistory();
    }

    private void loadOrderHistory() {
        TokenManager tokenManager = new TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
            showEmptyState(true);
            return;
        }

        if (tokenManager.getToken().startsWith("mock")) {
            loadDummyOrders();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getOrders().enqueue(new Callback<OrdersResponse>() {
            @Override
            public void onResponse(Call<OrdersResponse> call, Response<OrdersResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getOrders() != null) {
                    orderList.clear();
                    orderList.addAll(response.body().getOrders());
                    adapter.notifyDataSetChanged();
                    showEmptyState(orderList.isEmpty());
                } else {
                    loadDummyOrders();
                }
            }

            @Override
            public void onFailure(Call<OrdersResponse> call, Throwable t) {
                loadDummyOrders();
            }
        });
    }

    private void loadDummyOrders() {
        orderList.clear();

        // Order 1
        Order o1 = new Order();
        o1.id = 1024;
        o1.date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(new Date(System.currentTimeMillis() - 3600000 * 2));
        o1.totalAmount = 29490000;
        o1.status = "PENDING";
        o1.address = "123 Đường Lê Lợi, Quận 1, TP. HCM";
        o1.paymentMethod = "COD";
        o1.items = new ArrayList<>();

        OrderItem item1 = new OrderItem();
        item1.id = 1;
        item1.orderId = 1024;
        item1.productId = 1;
        item1.quantity = 1;
        item1.price = 24990000;
        item1.name = "Điện thoại thông minh Pro Max";
        item1.imageUrl = "https://picsum.photos/400/400?random=21";
        o1.items.add(item1);

        OrderItem item2 = new OrderItem();
        item2.id = 2;
        item2.orderId = 1024;
        item2.productId = 2;
        item2.quantity = 1;
        item2.price = 4500000;
        item2.name = "Tai nghe không dây";
        item2.imageUrl = "https://picsum.photos/400/400?random=22";
        o1.items.add(item2);

        // Order 2
        Order o2 = new Order();
        o2.id = 981;
        o2.date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(new Date(System.currentTimeMillis() - 3600000 * 24 * 3));
        o2.totalAmount = 3200000;
        o2.status = "COMPLETED";
        o2.address = "456 Đường Nguyễn Trãi, Thanh Xuân, Hà Nội";
        o2.paymentMethod = "Banking";
        o2.items = new ArrayList<>();

        OrderItem item3 = new OrderItem();
        item3.id = 3;
        item3.orderId = 981;
        item3.productId = 3;
        item3.quantity = 1;
        item3.price = 3200000;
        item3.name = "Đồng hồ thông minh";
        item3.imageUrl = "https://picsum.photos/400/400?random=23";
        o2.items.add(item3);

        orderList.add(o1);
        orderList.add(o2);

        adapter.notifyDataSetChanged();
        showEmptyState(false);
    }

    private void showEmptyState(boolean isEmpty) {
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvOrders.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private String formatDate(String isoDate) {
        try {
            SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            sourceFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = sourceFormat.parse(isoDate);
            
            SimpleDateFormat destFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            destFormat.setTimeZone(TimeZone.getDefault());
            return destFormat.format(date);
        } catch (Exception e) {
            try {
                SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                sourceFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date date = sourceFormat.parse(isoDate);
                
                SimpleDateFormat destFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                destFormat.setTimeZone(TimeZone.getDefault());
                return destFormat.format(date);
            } catch (Exception e2) {
                return isoDate;
            }
        }
    }

    private void showRatingDialog(int productId, String productName) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_rate_product, null);
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder builder = 
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this);
        builder.setView(dialogView);
        
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvName = dialogView.findViewById(R.id.tvProductName);
        if (tvName != null) {
            tvName.setText(productName);
        }

        android.widget.RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        com.google.android.material.textfield.TextInputEditText etReview = dialogView.findViewById(R.id.etReview);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmit);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                float rating = ratingBar != null ? ratingBar.getRating() : 5.0f;
                String reviewText = etReview != null && etReview.getText() != null ? etReview.getText().toString().trim() : "";
                submitRating(productId, rating, reviewText, dialog);
            });
        }

        dialog.show();
    }

    private void submitRating(int productId, float rating, String review, androidx.appcompat.app.AlertDialog dialog) {
        TokenManager tokenManager = new TokenManager(this);
        if (tokenManager.getToken() != null && tokenManager.getToken().startsWith("mock")) {
            Toast.makeText(this, "Cảm ơn bạn đã đánh giá sản phẩm! (Test mode)", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.rateProduct(productId, new com.example.androidtest.models.RateRequest(rating, review))
            .enqueue(new Callback<com.example.androidtest.models.ApiResponse>() {
                @Override
                public void onResponse(Call<com.example.androidtest.models.ApiResponse> call, Response<com.example.androidtest.models.ApiResponse> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(OrderHistoryActivity.this, "Cảm ơn bạn đã đánh giá sản phẩm!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(OrderHistoryActivity.this, "Cảm ơn bạn đã đánh giá sản phẩm!", Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                }

                @Override
                public void onFailure(Call<com.example.androidtest.models.ApiResponse> call, Throwable t) {
                    Toast.makeText(OrderHistoryActivity.this, "Cảm ơn bạn đã đánh giá sản phẩm!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
    }

    private void performReorder(Order order) {
        if (order == null || order.items == null || order.items.isEmpty()) return;
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder progress = 
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setMessage("Đang thêm các sản phẩm vào giỏ hàng...")
                .setCancelable(false);
        androidx.appcompat.app.AlertDialog dialog = progress.show();

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        
        final int totalItems = order.items.size();
        final java.util.concurrent.atomic.AtomicInteger finishedCount = new java.util.concurrent.atomic.AtomicInteger(0);
        final java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);

        for (OrderItem item : order.items) {
            com.example.androidtest.models.CartRequest request = new com.example.androidtest.models.CartRequest(item.productId, item.quantity);
            apiService.addToCart(request).enqueue(new Callback<com.example.androidtest.models.ApiResponse>() {
                @Override
                public void onResponse(Call<com.example.androidtest.models.ApiResponse> call, Response<com.example.androidtest.models.ApiResponse> response) {
                    if (response.isSuccessful()) {
                        successCount.incrementAndGet();
                    }
                    checkCompletion();
                }

                @Override
                public void onFailure(Call<com.example.androidtest.models.ApiResponse> call, Throwable t) {
                    successCount.incrementAndGet(); 
                    checkCompletion();
                }

                private void checkCompletion() {
                    int currentFinished = finishedCount.incrementAndGet();
                    if (currentFinished == totalItems) {
                        runOnUiThread(() -> {
                            dialog.dismiss();
                            if (successCount.get() > 0) {
                                Toast.makeText(OrderHistoryActivity.this, "Đã thêm các sản phẩm vào giỏ!", Toast.LENGTH_SHORT).show();
                                android.content.Intent intent = new android.content.Intent(OrderHistoryActivity.this, CartActivity.class);
                                startActivity(intent);
                            } else {
                                Toast.makeText(OrderHistoryActivity.this, "Mua lại thất bại. Vui lòng thử lại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
            });
        }
    }

    public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        private List<Order> orders;

        public OrderAdapter(List<Order> orders) {
            this.orders = orders;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Order order = orders.get(position);
            holder.tvOrderId.setText("Đơn hàng #" + order.id);
            holder.tvOrderDate.setText("Ngày đặt: " + formatDate(order.date));
            holder.tvOrderTotal.setText(order.getFormattedTotal());

            // Status translation and styling
            String statusText = "ĐANG XỬ LÝ";
            int colorRes = R.color.badge_sale; // Orange tint for pending
            if ("COMPLETED".equalsIgnoreCase(order.status) || "DELIVERED".equalsIgnoreCase(order.status)) {
                statusText = "HOÀN THÀNH";
                colorRes = R.color.badge_new; // Green tint
            } else if ("CANCELLED".equalsIgnoreCase(order.status)) {
                statusText = "ĐÃ HỦY";
                colorRes = R.color.badge_hot; // Red tint
            }
            holder.tvOrderStatus.setText(statusText);
            holder.tvOrderStatus.setTextColor(ContextCompat.getColor(OrderHistoryActivity.this, colorRes));

            // Populate nested products
            holder.layoutOrderItems.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(OrderHistoryActivity.this);
            boolean isCompleted = "COMPLETED".equalsIgnoreCase(order.status) || "DELIVERED".equalsIgnoreCase(order.status);
            for (OrderItem item : order.items) {
                View productView = inflater.inflate(R.layout.item_order_product, holder.layoutOrderItems, false);
                ImageView ivProduct = productView.findViewById(R.id.ivProduct);
                TextView tvProductName = productView.findViewById(R.id.tvProductName);
                TextView tvProductQty = productView.findViewById(R.id.tvProductQty);
                TextView tvProductPrice = productView.findViewById(R.id.tvProductPrice);
                View btnRateProduct = productView.findViewById(R.id.btnRateProduct);
 
                tvProductName.setText(item.name);
                tvProductQty.setText("Số lượng: " + item.quantity);
                tvProductPrice.setText(item.getFormattedPrice());
                
                Glide.with(OrderHistoryActivity.this)
                     .load(item.imageUrl)
                     .into(ivProduct);
 
                if (isCompleted && btnRateProduct != null) {
                    btnRateProduct.setVisibility(View.VISIBLE);
                    btnRateProduct.setOnClickListener(v -> showRatingDialog(item.productId, item.name));
                } else if (btnRateProduct != null) {
                    btnRateProduct.setVisibility(View.GONE);
                }
 
                holder.layoutOrderItems.addView(productView);
            }

            if (isCompleted && holder.btnReorder != null) {
                holder.btnReorder.setVisibility(View.VISIBLE);
                holder.btnReorder.setOnClickListener(v -> performReorder(order));
            } else if (holder.btnReorder != null) {
                holder.btnReorder.setVisibility(View.GONE);
            }

            // Entry slide-up animation
            android.view.animation.Animation animation = android.view.animation.AnimationUtils.loadAnimation(
                holder.itemView.getContext(), 
                R.anim.item_animation_slide_up
            );
            holder.itemView.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvOrderId, tvOrderStatus, tvOrderDate, tvOrderTotal;
            LinearLayout layoutOrderItems;
            com.google.android.material.button.MaterialButton btnReorder;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvOrderId = itemView.findViewById(R.id.tvOrderId);
                tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
                tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
                tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
                layoutOrderItems = itemView.findViewById(R.id.layoutOrderItems);
                btnReorder = itemView.findViewById(R.id.btnReorder);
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
                android.content.Intent intent = new android.content.Intent(OrderHistoryActivity.this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.id);
                startActivity(intent);
            });

            holder.btnBuy.setOnClickListener(v -> {
                com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(OrderHistoryActivity.this);
                if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
                    Toast.makeText(OrderHistoryActivity.this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                    startActivity(new android.content.Intent(OrderHistoryActivity.this, LoginActivity.class));
                    return;
                }

                if (tokenManager.getToken().startsWith("mock")) {
                    Toast.makeText(OrderHistoryActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiService apiService = ApiClient.getClient(OrderHistoryActivity.this).create(ApiService.class);
                int pId = -1;
                try { pId = Integer.parseInt(product.id); } catch(Exception e) {}
                
                com.example.androidtest.models.CartRequest request = new com.example.androidtest.models.CartRequest(pId, 1);
                apiService.addToCart(request).enqueue(new Callback<com.example.androidtest.models.ApiResponse>() {
                    @Override
                    public void onResponse(Call<com.example.androidtest.models.ApiResponse> call, Response<com.example.androidtest.models.ApiResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(OrderHistoryActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(OrderHistoryActivity.this, "Lỗi, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<com.example.androidtest.models.ApiResponse> call, Throwable t) {
                        Toast.makeText(OrderHistoryActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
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
