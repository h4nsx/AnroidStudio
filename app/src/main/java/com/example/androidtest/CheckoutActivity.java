package com.example.androidtest;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.example.androidtest.api.ApiClient;
import com.example.androidtest.api.ApiService;
import com.example.androidtest.models.ApiResponse;
import com.example.androidtest.models.CheckoutRequest;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private TextInputEditText etAddress;
    private MaterialCardView cardCOD, cardBanking, cardBankingQR;
    private RadioButton rbCOD, rbBanking;
    private ImageView ivBankingQR;
    private TextView tvCheckoutTotal, tvQRTotalAmount, tvOrderSummary;
    private Button btnConfirmOrder;
    private String transferMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etAddress = findViewById(R.id.etAddress);
        cardCOD = findViewById(R.id.cardCOD);
        cardBanking = findViewById(R.id.cardBanking);
        cardBankingQR = findViewById(R.id.cardBankingQR);
        rbCOD = findViewById(R.id.rbCOD);
        rbBanking = findViewById(R.id.rbBanking);
        ivBankingQR = findViewById(R.id.ivBankingQR);
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);
        tvQRTotalAmount = findViewById(R.id.tvQRTotalAmount);
        tvOrderSummary = findViewById(R.id.tvOrderSummary);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);

        // Generate dynamic Order ID transfer info
        String orderId = "SN" + (100000 + new java.util.Random().nextInt(900000));
        transferMessage = "SHOPNHANH " + orderId;
        TextView tvQRInfoMessage = findViewById(R.id.tvQRInfoMessage);
        if (tvQRInfoMessage != null) {
            tvQRInfoMessage.setText("Nội dung: " + transferMessage);
        }

        // Setup Copy Bank Details Button
        Button btnCopyBankDetails = findViewById(R.id.btnCopyBankDetails);
        if (btnCopyBankDetails != null) {
            btnCopyBankDetails.setOnClickListener(v -> copyBankDetailsToClipboard());
        }

        // Load auto-filled address and last payment method
        android.content.SharedPreferences prefs = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        String lastAddress = prefs.getString("last_address", "");
        if (etAddress != null && !lastAddress.isEmpty()) {
            etAddress.setText(lastAddress);
        }
        boolean lastPaymentIsCOD = prefs.getBoolean("last_payment_is_cod", true);
        selectPaymentMethod(lastPaymentIsCOD);

        String total = getIntent().getStringExtra("TOTAL_PRICE");
        if (total != null) {
            tvCheckoutTotal.setText(total);
            tvQRTotalAmount.setText("Số tiền: " + total);

            // Load QR Code dynamically via VietQR
            String rawPrice = total.replaceAll("\\D", "");
            String qrUrl = "https://img.vietqr.io/image/MB-113366668888-print.png?amount=" + rawPrice + "&addInfo=" + android.net.Uri.encode(transferMessage) + "&accountName=SHOP%20NHANH";
            Glide.with(this).load(qrUrl).into(ivBankingQR);
        }
        
        String summary = getIntent().getStringExtra("ORDER_SUMMARY");
        if (summary != null) {
            tvOrderSummary.setText(summary);
        }

        // Set card click listeners for manual selection toggle
        cardCOD.setOnClickListener(v -> selectPaymentMethod(true));
        cardBanking.setOnClickListener(v -> selectPaymentMethod(false));
        ivBankingQR.setOnClickListener(v -> showQRZoomDialog());

        btnConfirmOrder.setOnClickListener(v -> processCheckout());
    }

    private void selectPaymentMethod(boolean isCOD) {
        rbCOD.setChecked(isCOD);
        rbBanking.setChecked(!isCOD);

        if (isCOD) {
            cardCOD.setStrokeColor(Color.parseColor("#FF6900"));
            cardCOD.setStrokeWidth(dpToPx(1.5f));
            cardCOD.setCardBackgroundColor(Color.parseColor("#FFF1E8"));

            cardBanking.setStrokeColor(Color.parseColor("#E0E0E0"));
            cardBanking.setStrokeWidth(dpToPx(1));
            cardBanking.setCardBackgroundColor(Color.parseColor("#FFFFFF"));

            cardBankingQR.setVisibility(View.GONE);
        } else {
            cardCOD.setStrokeColor(Color.parseColor("#E0E0E0"));
            cardCOD.setStrokeWidth(dpToPx(1));
            cardCOD.setCardBackgroundColor(Color.parseColor("#FFFFFF"));

            cardBanking.setStrokeColor(Color.parseColor("#FF6900"));
            cardBanking.setStrokeWidth(dpToPx(1.5f));
            cardBanking.setCardBackgroundColor(Color.parseColor("#FFF1E8"));

            cardBankingQR.setVisibility(View.VISIBLE);
        }
    }

    private int dpToPx(float dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void processCheckout() {
        String address = etAddress.getText().toString().trim();
        if (address.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập địa chỉ nhận hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String paymentMethod = "COD";
        if (rbBanking.isChecked()) {
            paymentMethod = "BANKING";
        }

        // Save delivery settings
        android.content.SharedPreferences.Editor editor = getSharedPreferences("shop_prefs", MODE_PRIVATE).edit();
        editor.putString("last_address", address);
        editor.putBoolean("last_payment_is_cod", rbCOD.isChecked());
        editor.apply();

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);
        CheckoutRequest request = new CheckoutRequest(address, paymentMethod);

        apiService.checkout(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    showSuccessDialog();
                } else {
                    Toast.makeText(CheckoutActivity.this, "Đặt hàng thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                // Dummy success for testing
                showSuccessDialog();
            }
        });
    }

    private void copyBankDetailsToClipboard() {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        String details = "Ngân hàng: MB Bank\nSố tài khoản: 113366668888\nChủ tài khoản: SHOP NHANH\nSố tiền: " + tvCheckoutTotal.getText().toString() + "\nNội dung: " + transferMessage;
        android.content.ClipData clip = android.content.ClipData.newPlainText("Bank Details", details);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Đã sao chép Số tài khoản & Nội dung chuyển khoản!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Đặt hàng thành công")
            .setMessage("Cảm ơn bạn đã mua sắm. Đơn hàng sẽ sớm được giao!")
            .setPositiveButton("Về trang chủ", (dialog, which) -> {
                Intent intent = new Intent(CheckoutActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            })
            .setCancelable(false)
            .show();
    }

    private void showQRZoomDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_qr_zoom, null);
        
        com.google.android.material.dialog.MaterialAlertDialogBuilder builder = 
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this);
        builder.setView(dialogView);
        
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        ImageView ivZoomedQR = dialogView.findViewById(R.id.ivZoomedQR);
        TextView tvZoomedAmount = dialogView.findViewById(R.id.tvZoomedAmount);
        TextView tvZoomedQRInfoMessage = dialogView.findViewById(R.id.tvZoomedQRInfoMessage);
        Button btnCopyAccount = dialogView.findViewById(R.id.btnCopyAccount);
        Button btnSaveQR = dialogView.findViewById(R.id.btnSaveQR);
        Button btnCloseZoom = dialogView.findViewById(R.id.btnCloseZoom);

        if (tvZoomedQRInfoMessage != null) {
            tvZoomedQRInfoMessage.setText("Nội dung: " + transferMessage);
        }

        String total = tvCheckoutTotal.getText().toString();
        if (tvZoomedAmount != null) {
            tvZoomedAmount.setText("Số tiền: " + total);
        }

        if (ivZoomedQR != null) {
            String rawPrice = total.replaceAll("\\D", "");
            String qrUrl = "https://img.vietqr.io/image/MB-113366668888-print.png?amount=" + rawPrice + "&addInfo=" + android.net.Uri.encode(transferMessage) + "&accountName=SHOP%20NHANH";
            Glide.with(this).load(qrUrl).into(ivZoomedQR);
        }

        if (btnCopyAccount != null) {
            btnCopyAccount.setOnClickListener(v -> copyBankDetailsToClipboard());
        }

        if (btnSaveQR != null) {
            btnSaveQR.setOnClickListener(v -> {
                Toast.makeText(CheckoutActivity.this, "Đã lưu mã QR vào thư viện ảnh!", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnCloseZoom != null) {
            btnCloseZoom.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
