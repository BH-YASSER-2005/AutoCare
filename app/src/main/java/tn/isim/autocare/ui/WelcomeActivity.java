package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.autocare.databinding.ActivityWelcomeBinding;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityWelcomeBinding binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.createAccount.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
        binding.login.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }
}
