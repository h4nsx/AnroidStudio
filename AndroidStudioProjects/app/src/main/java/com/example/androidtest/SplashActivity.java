package com.example.androidtest;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_AndroidTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View cardLogo = findViewById(R.id.cardLogo);
        View tvAppName = findViewById(R.id.tvAppName);
        View tvAppSlogan = findViewById(R.id.tvAppSlogan);

        Animation scaleIn = AnimationUtils.loadAnimation(this, R.anim.splash_scale_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.item_animation_slide_up);

        if (cardLogo != null) {
            cardLogo.startAnimation(scaleIn);
        }
        if (tvAppName != null) {
            tvAppName.startAnimation(slideUp);
        }
        if (tvAppSlogan != null) {
            tvAppSlogan.startAnimation(slideUp);
        }

        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2500);
    }
}
