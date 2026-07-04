package com.example.androidtest;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.BadgeType;
import com.example.androidtest.models.Category;
import com.example.androidtest.models.Product;
import com.example.androidtest.models.ProductsResponse;
import com.example.androidtest.models.CategoriesResponse;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    
    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> originalProductList = new ArrayList<>();

    private RecyclerView rvCategories;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList = new ArrayList<>();

    private com.facebook.shimmer.ShimmerFrameLayout shimmerCategories;
    private com.facebook.shimmer.ShimmerFrameLayout shimmerProducts;
    private int selectedSortChipId = -1;
    private int selectedBadgeChipId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        shimmerCategories = findViewById(R.id.shimmerCategories);
        shimmerProducts = findViewById(R.id.shimmerProducts);

        if (shimmerCategories != null) shimmerCategories.startShimmer();
        if (shimmerProducts != null) shimmerProducts.startShimmer();

        // Load Banner Image
        ImageView ivBanner = findViewById(R.id.ivBanner);
        if (ivBanner != null) {
            Glide.with(this).load("https://cdn.hoanghamobile.vn/Uploads/2026/06/04/xa-kho-1200x200.png;width=1200;mode=pad;format=webp").centerCrop().into(ivBanner);
        }

        // Setup Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            }
            
            com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
            if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
                Toast.makeText(this, "Vui lòng đăng nhập trước", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                return false;
            }

            if (id == R.id.nav_cart) {
                startActivity(new Intent(MainActivity.this, CartActivity.class));
                return true;
            } else if (id == R.id.nav_info) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        // Setup Categories
        rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter(categoryList);
        rvCategories.setAdapter(categoryAdapter);
        fetchCategories();

        // Setup Products
        rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(productList);
        rvProducts.setAdapter(productAdapter);

        // Setup Search
        EditText etSearch = findViewById(R.id.etSearch);
        android.widget.LinearLayout layoutRecentSearches = findViewById(R.id.layoutRecentSearches);
        com.google.android.material.chip.ChipGroup chipGroupRecent = findViewById(R.id.chipGroupRecent);

        // Load initial recent searches
        loadRecentSearches(layoutRecentSearches, chipGroupRecent, etSearch);

        // Handler for debounce search
        final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable searchRunnable = new Runnable() {
            @Override
            public void run() {
                String query = etSearch.getText().toString().trim();
                fetchProducts(query.isEmpty() ? null : query);
                if (!query.isEmpty()) {
                    saveRecentSearch(query);
                    loadRecentSearches(layoutRecentSearches, chipGroupRecent, etSearch);
                }
            }
        };

        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacks(searchRunnable);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                searchHandler.postDelayed(searchRunnable, 300);
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || 
               (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                searchHandler.removeCallbacks(searchRunnable);
                String query = etSearch.getText().toString().trim();
                fetchProducts(query.isEmpty() ? null : query);
                if (!query.isEmpty()) {
                    saveRecentSearch(query);
                    loadRecentSearches(layoutRecentSearches, chipGroupRecent, etSearch);
                }
                return true;
            }
            return false;
        });

        // Setup Filter
        ImageView btnFilter = findViewById(R.id.btnFilter);
        btnFilter.setOnClickListener(v -> showFilterDialog());

        // Fetch initial products
        fetchProducts(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPendingRating();
    }

    private void showFilterDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = 
            new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_filter_bottom_sheet, null);
        dialog.setContentView(view);

        com.google.android.material.chip.ChipGroup cgSort = view.findViewById(R.id.cgSort);
        com.google.android.material.chip.ChipGroup cgBadge = view.findViewById(R.id.cgBadge);
        com.google.android.material.button.MaterialButton btnApply = view.findViewById(R.id.btnApplyFilter);
        TextView btnReset = view.findViewById(R.id.btnResetFilter);

        // Pre-select previous values
        if (selectedSortChipId != -1) {
            cgSort.check(selectedSortChipId);
        }
        if (selectedBadgeChipId != -1) {
            cgBadge.check(selectedBadgeChipId);
        }

        btnReset.setOnClickListener(v -> {
            cgSort.clearCheck();
            cgBadge.clearCheck();
        });

        btnApply.setOnClickListener(v -> {
            selectedSortChipId = cgSort.getCheckedChipId();
            selectedBadgeChipId = cgBadge.getCheckedChipId();

            applyFiltersAndSort();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void applyFiltersAndSort() {
        productList.clear();

        // 1. Filter by Badge
        if (selectedBadgeChipId == R.id.chipBadgeHot) {
            for (Product p : originalProductList) {
                if (p.badgeType == com.example.androidtest.models.BadgeType.HOT) productList.add(p);
            }
        } else if (selectedBadgeChipId == R.id.chipBadgeSale) {
            for (Product p : originalProductList) {
                if (p.badgeType == com.example.androidtest.models.BadgeType.SALE) productList.add(p);
            }
        } else if (selectedBadgeChipId == R.id.chipBadgeNew) {
            for (Product p : originalProductList) {
                if (p.badgeType == com.example.androidtest.models.BadgeType.NEW) productList.add(p);
            }
        } else {
            productList.addAll(originalProductList);
        }

        // 2. Sort
        if (selectedSortChipId == R.id.chipSortRating) {
            Collections.sort(productList, (p1, p2) -> Float.compare(p2.rating, p1.rating));
        } else if (selectedSortChipId == R.id.chipSortPriceAsc) {
            Collections.sort(productList, (p1, p2) -> {
                int price1 = parsePrice(p1.price);
                int price2 = parsePrice(p2.price);
                return Integer.compare(price1, price2);
            });
        } else if (selectedSortChipId == R.id.chipSortPriceDesc) {
            Collections.sort(productList, (p1, p2) -> {
                int price1 = parsePrice(p1.price);
                int price2 = parsePrice(p2.price);
                return Integer.compare(price2, price1);
            });
        }

        productAdapter.notifyDataSetChanged();
    }

    private int parsePrice(String priceStr) {
        if (priceStr == null) return 0;
        try {
            return Integer.parseInt(priceStr.replaceAll("\\D", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private void fetchProducts(String query) {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        Call<ProductsResponse> call = apiService.getProducts(query);
        
        call.enqueue(new Callback<ProductsResponse>() {
            @Override
            public void onResponse(Call<ProductsResponse> call, Response<ProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                    originalProductList.clear();
                    originalProductList.addAll(response.body().getProducts());
                    productList.clear();
                    productList.addAll(originalProductList);
                    productAdapter.notifyDataSetChanged();
                    hideProductLoading();
                } else {
                    loadDummyProducts(query);
                }
            }

            @Override
            public void onFailure(Call<ProductsResponse> call, Throwable t) {
                loadDummyProducts(query);
            }
        });
    }

    private void loadDummyProducts(String query) {
        originalProductList.clear();
        originalProductList.add(new Product("1", "Điện thoại thông minh Pro Max", "24.990.000đ", 4.8f, 124, BadgeType.HOT, "https://picsum.photos/400/400?random=21"));
        originalProductList.add(new Product("2", "Tai nghe không dây", "4.500.000đ", 4.5f, 89, BadgeType.SALE, "https://picsum.photos/400/400?random=22"));
        originalProductList.add(new Product("3", "Đồng hồ thông minh", "3.200.000đ", 4.9f, 210, BadgeType.NEW, "https://picsum.photos/400/400?random=23"));
        originalProductList.add(new Product("4", "Máy tính bảng", "12.000.000đ", 4.7f, 56, BadgeType.LIMITED, "https://picsum.photos/400/400?random=24"));
        originalProductList.add(new Product("5", "Loa Bluetooth", "1.500.000đ", 4.6f, 32, BadgeType.NONE, "https://picsum.photos/400/400?random=25"));
        originalProductList.add(new Product("6", "Bàn phím cơ", "2.100.000đ", 4.9f, 150, BadgeType.HOT, "https://picsum.photos/400/400?random=26"));

        productList.clear();
        if (query != null && !query.isEmpty()) {
            String queryLower = query.toLowerCase();
            for (Product p : originalProductList) {
                boolean matches = p.name.toLowerCase().contains(queryLower);
                
                // Add mapping for categories in dummy data
                if (!matches) {
                    if (queryLower.contains("điện tử") && (p.name.contains("Điện thoại") || p.name.contains("MacBook") || p.name.contains("Bàn phím") || p.name.contains("Loa") || p.name.contains("Tai nghe") || p.name.contains("Đồng hồ"))) {
                        matches = true;
                    } else if (queryLower.contains("quần áo") && p.name.contains("Áo")) {
                        matches = true;
                    } else if (queryLower.contains("sách") && p.name.contains("Sách")) {
                        matches = true;
                    } else if (queryLower.contains("nhà cửa") && (p.name.contains("Nồi") || p.name.contains("Chảo"))) {
                        matches = true;
                    } else if (queryLower.contains("thể thao") && (p.name.contains("Vợt") || p.name.contains("bóng"))) {
                        matches = true;
                    } else if (queryLower.contains("đồ chơi") && (p.name.contains("LEGO") || p.name.contains("Rubik"))) {
                        matches = true;
                    }
                }
                
                if (matches) {
                    productList.add(p);
                }
            }
        } else {
            productList.addAll(originalProductList);
        }
        productAdapter.notifyDataSetChanged();
        hideProductLoading();
    }

    private void fetchCategories() {
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getCategories() != null) {
                    categoryList.clear();
                    categoryList.addAll(response.body().getCategories());
                    categoryAdapter.notifyDataSetChanged();
                    hideCategoryLoading();
                } else {
                    loadDummyCategories();
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                loadDummyCategories();
            }
        });
    }

    private void loadDummyCategories() {
        categoryList.clear();
        categoryList.add(new Category("Điện thoại", "https://picsum.photos/150/150?random=11"));
        categoryList.add(new Category("Laptop", "https://picsum.photos/150/150?random=12"));
        categoryList.add(new Category("Máy tính bảng", "https://picsum.photos/150/150?random=13"));
        categoryList.add(new Category("Âm thanh", "https://picsum.photos/150/150?random=14"));
        categoryList.add(new Category("Phụ kiện", "https://picsum.photos/150/150?random=15"));
        categoryAdapter.notifyDataSetChanged();
        hideCategoryLoading();
    }

    private void hideProductLoading() {
        if (shimmerProducts != null) {
            shimmerProducts.stopShimmer();
            shimmerProducts.setVisibility(View.GONE);
        }
        
        boolean isEmpty = productList.isEmpty();
        View layoutEmptyProducts = findViewById(R.id.layoutEmptyProducts);
        if (layoutEmptyProducts != null) {
            layoutEmptyProducts.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        
        if (rvProducts != null) {
            rvProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void hideCategoryLoading() {
        if (shimmerCategories != null) {
            shimmerCategories.stopShimmer();
            shimmerCategories.setVisibility(View.GONE);
        }
        if (rvCategories != null) {
            rvCategories.setVisibility(View.VISIBLE);
        }
    }

    public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
        private List<Category> categories;

        public CategoryAdapter(List<Category> categories) {
            this.categories = categories;
        }

        @NonNull
        @Override
        public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
            return new CategoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
            Category category = categories.get(position);
            holder.tvCategoryName.setText(category.name);
            Glide.with(holder.itemView.getContext())
                 .load(category.imageUrl)
                 .circleCrop()
                 .into(holder.ivCategoryIcon);
                 
            holder.itemView.setOnClickListener(v -> {
                fetchProducts(category.name); // Using category name as search query
            });

            android.view.animation.Animation animation = android.view.animation.AnimationUtils.loadAnimation(
                holder.itemView.getContext(), 
                R.anim.item_animation_slide_up
            );
            holder.itemView.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return categories.size();
        }

        class CategoryViewHolder extends RecyclerView.ViewHolder {
            TextView tvCategoryName;
            ImageView ivCategoryIcon;
            public CategoryViewHolder(@NonNull View itemView) {
                super(itemView);
                tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
                ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            }
        }
    }

    public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
        private List<Product> products;

        public ProductAdapter(List<Product> products) {
            this.products = products;
        }

        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
            return new ProductViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            Product product = products.get(position);
            holder.tvProductName.setText(product.name);
            holder.tvRating.setText(String.format("★ %.1f (%d)", product.rating, product.reviews));
            holder.tvPrice.setText(product.getPrice());

            Glide.with(holder.itemView.getContext())
                 .load(product.imageUrl)
                 .into(holder.ivProduct);

            if (product.badgeType != null && product.badgeType != BadgeType.NONE) {
                holder.tvBadge.setVisibility(View.VISIBLE);
                int bgDrawableId = R.drawable.bg_badge_hot;
                String text = "";
                switch (product.badgeType) {
                    case SALE: bgDrawableId = R.drawable.bg_badge_sale; text = "GIẢM GIÁ"; break;
                    case NEW: bgDrawableId = R.drawable.bg_badge_new; text = "MỚI"; break;
                    case HOT: bgDrawableId = R.drawable.bg_badge_hot; text = "HOT"; break;
                    case LIMITED: bgDrawableId = R.drawable.bg_badge_limited; text = "GIỚI HẠN"; break;
                }
                holder.tvBadge.setText(text);
                holder.tvBadge.setBackgroundTintList(null);
                holder.tvBadge.setBackgroundResource(bgDrawableId);
                holder.tvBadge.setTextColor(android.graphics.Color.WHITE);
            } else {
                holder.tvBadge.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.id);
                startActivity(intent);
            });

            holder.itemView.setOnLongClickListener(v -> {
                showProductPreviewDialog(product);
                return true;
            });

            holder.btnBuy.setOnClickListener(v -> {
                com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(MainActivity.this);
                if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    return;
                }

                if (tokenManager.getToken().startsWith("mock")) {
                    Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiService apiService = ApiClient.getClient(MainActivity.this).create(ApiService.class);
                int pId = -1;
                try { pId = Integer.parseInt(product.id); } catch(Exception e) {}
                
                com.example.androidtest.models.CartRequest request = new com.example.androidtest.models.CartRequest(pId, 1);
                apiService.addToCart(request).enqueue(new Callback<com.example.androidtest.models.ApiResponse>() {
                    @Override
                    public void onResponse(Call<com.example.androidtest.models.ApiResponse> call, Response<com.example.androidtest.models.ApiResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Lỗi, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<com.example.androidtest.models.ApiResponse> call, Throwable t) {
                        Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
                    }
                });
            });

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

        class ProductViewHolder extends RecyclerView.ViewHolder {
            TextView tvProductName, tvRating, tvPrice, tvBadge;
            ImageView ivProduct;
            android.widget.Button btnBuy;
            public ProductViewHolder(@NonNull View itemView) {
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

    private void showProductPreviewDialog(com.example.androidtest.models.Product product) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_product_preview, null);
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder builder = 
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this);
        builder.setView(dialogView);
        
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        ImageView ivProductImage = dialogView.findViewById(R.id.ivProductImage);
        TextView tvProductName = dialogView.findViewById(R.id.tvProductName);
        TextView tvProductRating = dialogView.findViewById(R.id.tvProductRating);
        TextView tvProductPrice = dialogView.findViewById(R.id.tvProductPrice);
        TextView tvProductDesc = dialogView.findViewById(R.id.tvProductDesc);
        android.widget.Button btnClose = dialogView.findViewById(R.id.btnClose);
        android.widget.Button btnQuickAdd = dialogView.findViewById(R.id.btnQuickAdd);

        if (tvProductName != null) tvProductName.setText(product.name);
        if (tvProductPrice != null) tvProductPrice.setText(product.getPrice());
        if (tvProductRating != null) tvProductRating.setText(String.format("★ %.1f (%d đánh giá)", product.rating, product.reviews));
        if (tvProductDesc != null && product.description != null && !product.description.isEmpty()) {
            tvProductDesc.setText(product.description);
        }

        if (ivProductImage != null) {
            Glide.with(this)
                 .load(product.imageUrl)
                 .into(ivProductImage);
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnQuickAdd != null) {
            btnQuickAdd.setOnClickListener(v -> {
                dialog.dismiss();
                quickAddToCart(product);
            });
        }

        dialog.show();
    }

    private void quickAddToCart(com.example.androidtest.models.Product product) {
        com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        if (tokenManager.getToken().startsWith("mock")) {
            Toast.makeText(this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        int pId = -1;
        try { pId = Integer.parseInt(product.id); } catch(Exception e) {}
        
        com.example.androidtest.models.CartRequest request = new com.example.androidtest.models.CartRequest(pId, 1);
        apiService.addToCart(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Vui lòng đăng nhập để thêm vào giỏ!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Đã thêm vào giỏ hàng (Test mode)!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveRecentSearch(String query) {
        if (query == null || query.trim().isEmpty()) return;
        query = query.trim();
        android.content.SharedPreferences prefs = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        String saved = prefs.getString("recent_searches", "");
        String[] parts = saved.split("\\|");
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        list.add(query);
        for (String p : parts) {
            if (!p.trim().isEmpty() && !p.trim().equalsIgnoreCase(query)) {
                list.add(p.trim());
            }
            if (list.size() >= 5) break; // Limit to 5 recent searches
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) sb.append("|");
        }
        prefs.edit().putString("recent_searches", sb.toString()).apply();
    }

    private void loadRecentSearches(android.widget.LinearLayout layout, com.google.android.material.chip.ChipGroup chipGroup, EditText etSearch) {
        if (layout == null || chipGroup == null) return;
        chipGroup.removeAllViews();
        android.content.SharedPreferences prefs = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        String saved = prefs.getString("recent_searches", "");
        if (saved.isEmpty()) {
            layout.setVisibility(View.GONE);
            return;
        }
        String[] parts = saved.split("\\|");
        boolean hasItems = false;
        for (String p : parts) {
            if (p.trim().isEmpty()) continue;
            hasItems = true;
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(this);
            chip.setText(p.trim());
            chip.setChipBackgroundColorResource(android.R.color.white);
            chip.setChipStrokeColor(ColorStateList.valueOf(android.graphics.Color.parseColor("#E0E0E0")));
            chip.setChipStrokeWidth(1.0f);
            chip.setOnClickListener(v -> {
                etSearch.setText(p.trim());
                etSearch.setSelection(p.trim().length());
                fetchProducts(p.trim());
            });
            chipGroup.addView(chip);
        }
        layout.setVisibility(hasItems ? View.VISIBLE : View.GONE);
    }

    private void checkPendingRating() {
        com.example.androidtest.api.TokenManager tokenManager = new com.example.androidtest.api.TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getToken().isEmpty() || tokenManager.getToken().startsWith("mock")) {
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getOrders().enqueue(new Callback<com.example.androidtest.models.OrdersResponse>() {
            @Override
            public void onResponse(Call<com.example.androidtest.models.OrdersResponse> call, Response<com.example.androidtest.models.OrdersResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getOrders() != null) {
                    com.example.androidtest.models.Order targetOrder = null;
                    for (com.example.androidtest.models.Order o : response.body().getOrders()) {
                        if ("COMPLETED".equalsIgnoreCase(o.status) || "DELIVERED".equalsIgnoreCase(o.status)) {
                            targetOrder = o;
                            break;
                        }
                    }
                    if (targetOrder != null && targetOrder.items != null && !targetOrder.items.isEmpty()) {
                        showInlineRatingBanner(targetOrder);
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.androidtest.models.OrdersResponse> call, Throwable t) {
                // Ignore
            }
        });
    }

    private void showInlineRatingBanner(com.example.androidtest.models.Order order) {
        android.content.SharedPreferences prefs = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        boolean hasBeenPrompted = prefs.getBoolean("prompted_order_" + order.id, false);
        if (hasBeenPrompted) return;

        com.google.android.material.card.MaterialCardView cardRatingBanner = findViewById(R.id.cardRatingBanner);
        TextView tvRatingBannerTitle = findViewById(R.id.tvRatingBannerTitle);
        android.widget.ImageButton btnDismissRatingBanner = findViewById(R.id.btnDismissRatingBanner);

        if (cardRatingBanner == null) return;

        tvRatingBannerTitle.setText("Bạn vừa nhận được đơn hàng #" + order.id + "!");
        cardRatingBanner.setVisibility(View.VISIBLE);

        if (btnDismissRatingBanner != null) {
            btnDismissRatingBanner.setOnClickListener(v -> {
                prefs.edit().putBoolean("prompted_order_" + order.id, true).apply();
                cardRatingBanner.setVisibility(View.GONE);
            });
        }

        TextView[] stars = new TextView[]{
            findViewById(R.id.star1),
            findViewById(R.id.star2),
            findViewById(R.id.star3),
            findViewById(R.id.star4),
            findViewById(R.id.star5)
        };

        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            if (stars[i] != null) {
                stars[i].setOnClickListener(v -> {
                    prefs.edit().putBoolean("prompted_order_" + order.id, true).apply();
                    cardRatingBanner.setVisibility(View.GONE);
                    com.example.androidtest.models.OrderItem firstProduct = order.items.get(0);
                    showInlineRatingDialog(firstProduct.productId, firstProduct.name, starIndex);
                });
            }
        }
    }

    private void showInlineRatingDialog(int productId, String productName, int initialRating) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_rate_product, null);
        com.google.android.material.dialog.MaterialAlertDialogBuilder builder = 
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this);
        builder.setView(dialogView);
        
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView tvProductName = dialogView.findViewById(R.id.tvProductName);
        if (tvProductName != null) {
            tvProductName.setText(productName);
        }

        android.widget.RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        if (ratingBar != null) {
            ratingBar.setRating((float) initialRating);
        }

        EditText etReview = dialogView.findViewById(R.id.etReview);
        android.widget.Button btnSubmit = dialogView.findViewById(R.id.btnSubmit);
        android.widget.Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                int ratingVal = ratingBar != null ? (int) ratingBar.getRating() : 5;
                String comment = etReview != null ? etReview.getText().toString().trim() : "";
                
                ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
                com.example.androidtest.models.RateRequest request = new com.example.androidtest.models.RateRequest(ratingVal, comment);
                
                apiService.rateProduct(productId, request).enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        Toast.makeText(MainActivity.this, "Cảm ơn bạn đã đánh giá sản phẩm!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(MainActivity.this, "Cảm ơn bạn đã đánh giá sản phẩm!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                });
            });
        }

        dialog.show();
    }
}
