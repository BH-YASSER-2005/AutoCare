package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.autocare.R;
import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.databinding.ActivityLoginBinding;
import tn.isim.autocare.util.AuthValidator;
import tn.isim.autocare.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "tn.isim.autocare.EMAIL";

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AuthViewModel viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        if (savedInstanceState == null && email != null) binding.email.setText(email);

        viewModel.getBusy().observe(this, busy -> binding.submit.setEnabled(!busy));
        viewModel.getResult().observe(this, result -> {
            if (result == AuthRepository.Result.SUCCESS) {
                Navigation.startFresh(this, MainActivity.class);
            } else {
                binding.passwordLayout.setError(getString(R.string.error_credentials));
            }
        });

        binding.back.setOnClickListener(v -> finish());
        binding.toSignUp.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
            finish();
        });
        binding.submit.setOnClickListener(v -> {
            String typedEmail = String.valueOf(binding.email.getText());
            String password = String.valueOf(binding.password.getText());
            boolean emailOk = AuthValidator.isEmail(typedEmail);
            binding.emailLayout.setError(emailOk ? null : getString(R.string.error_email));
            binding.passwordLayout.setError(password.isEmpty()
                    ? getString(R.string.error_required) : null);
            if (emailOk && !password.isEmpty()) viewModel.login(typedEmail, password);
        });
    }
}
