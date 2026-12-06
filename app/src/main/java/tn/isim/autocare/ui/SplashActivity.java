package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {
    private static final long DELAY_MS = 1500;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNext = () -> {
        // A saved session skips the welcome and login screens.
        Class<?> next = new AuthRepository(this).isLoggedIn()
                ? MainActivity.class : WelcomeActivity.class;
        startActivity(new Intent(this, next));
        finish(); // Back must not return to the splash screen.
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.brandBlock.setAlpha(0f);
        binding.brandBlock.animate().alpha(1f).setDuration(800);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(openNext, DELAY_MS);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(openNext);
        super.onStop();
    }
}
