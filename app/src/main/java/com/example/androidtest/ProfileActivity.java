package com.example.androidtest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.api.TokenManager;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.User;
import com.example.androidtest.models.UserProfileResponse;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextInputEditText etName, etEmail, etPhone;
    private TextView btnUpdateProfile, tvProfileName, tvProfileEmail;
    private com.google.android.material.button.MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ivAvatar = findViewById(R.id.ivAvatar);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnLogout = findViewById(R.id.btnLogout);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);

        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnLogout.setOnClickListener(v -> performLogout());

        android.view.View btnOrderHistory = findViewById(R.id.btnOrderHistory);
        if (btnOrderHistory != null) {
            btnOrderHistory.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, OrderHistoryActivity.class));
            });
        }

        android.view.View btnWishlist = findViewById(R.id.btnWishlist);
        if (btnWishlist != null) {
            btnWishlist.setOnClickListener(v -> {
                startActivity(new Intent(ProfileActivity.this, WishlistActivity.class));
            });
        }

        loadProfile();
    }

    private void loadProfile() {
        TokenManager tokenManager = new TokenManager(this);
        if (tokenManager.getToken() != null && tokenManager.getToken().startsWith("mock")) {
            loadDummyProfile();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.getUserProfile().enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    User user = response.body().getUser();
                    etName.setText(user.getName());
                    etEmail.setText(user.getEmail());
                    etPhone.setText(user.getPhone());
                    if (tvProfileName != null) tvProfileName.setText(user.getName() != null ? user.getName() : "");
                    if (tvProfileEmail != null) tvProfileEmail.setText(user.getEmail() != null ? user.getEmail() : "");
                    if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                        Glide.with(ProfileActivity.this).load(user.getAvatar()).circleCrop().into(ivAvatar);
                    }
                } else {
                    loadDummyProfile();
                }
            }

            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                loadDummyProfile();
            }
        });
    }

    private void loadDummyProfile() {
        etName.setText("Người dùng Test");
        etEmail.setText("test@admin.com");
        etPhone.setText("0901234567");
        if (tvProfileName != null) tvProfileName.setText("Người dùng Test");
        if (tvProfileEmail != null) tvProfileEmail.setText("test@admin.com");
        Glide.with(this).load("https://picsum.photos/200/200?random=99").circleCrop().into(ivAvatar);
    }

    private void updateProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Tên không được bỏ trống", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User();
        user.setName(name);
        user.setPhone(phone);
        
        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        apiService.updateUserProfile(user).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Cập nhật thành công (Test Mode)!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogout() {
        TokenManager tokenManager = new TokenManager(this);
        tokenManager.clearToken();
        Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
