package com.healthtool.carecompanionz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2500; // 2.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Get views
        ImageView doctorIcon = findViewById(R.id.doctor_icon);
        View pulseCircle = findViewById(R.id.pulse_circle);
        TextView appTitle = findViewById(R.id.app_title);
        TextView appTagline = findViewById(R.id.app_tagline);

        // Load animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1000);

        // Start animations
        doctorIcon.startAnimation(fadeIn);
        
        // Fade in the doctor icon
        doctorIcon.animate()
                .alpha(1f)
                .setDuration(1000)
                .start();

        // Fade in the title and tagline with a slight delay
        new Handler().postDelayed(() -> {
            appTitle.animate()
                    .alpha(1f)
                    .setDuration(1000)
                    .start();
            
            appTagline.animate()
                    .alpha(1f)
                    .setDuration(1000)
                    .start();
        }, 500);

        // Navigate to MainActivity after delay
        new Handler().postDelayed(() -> navigateToMain(), SPLASH_DELAY);
    }

    private void navigateToMain() {
        // Navigate directly to MainActivity
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
