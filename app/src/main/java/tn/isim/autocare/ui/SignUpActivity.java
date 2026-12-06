package tn.isim.autocare.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputLayout;

import tn.isim.autocare.R;
import tn.isim.autocare.data.repository.AuthRepository;
import tn.isim.autocare.databinding.ActivitySignUpBinding;
import tn.isim.autocare.util.AuthValidator;
import tn.isim.autocare.viewmodel.AuthViewModel;

public class SignUpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySignUpBinding binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AuthViewModel viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        viewModel.getBusy().observe(this, busy -> binding.submit.setEnabled(!busy));
        viewModel.getResult().observe(this, result -> {
            if (result == AuthRepository.Result.SUCCESS) {
                Navigation.startFresh(this, MainActivity.class);
            } else {
                binding.emailLayout.setError(getString(R.string.error_email_taken));
            }
        });

        binding.back.setOnClickListener(v -> finish());
        binding.toLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class)
                    .putExtra(LoginActivity.EXTRA_EMAIL, String.valueOf(binding.email.getText())));
            finish();
        });
        binding.submit.setOnClickListener(v -> {
            String name = String.valueOf(binding.name.getText());
            String email = String.valueOf(binding.email.getText());
            String password = String.valueOf(binding.password.getText());
            String confirm = String.valueOf(binding.confirm.getText());

            boolean ok = check(binding.nameLayout, AuthValidator.isName(name), R.string.error_name);
            ok &= check(binding.emailLayout, AuthValidator.isEmail(email), R.string.error_email);
            ok &= check(binding.passwordLayout,
                    AuthValidator.isStrongPassword(password), R.string.error_password);
            ok &= check(binding.confirmLayout,
                    !confirm.isEmpty() && confirm.equals(password), R.string.error_confirm);
            if (ok) viewModel.signUp(name, email, password);
        });
    }

    private boolean check(TextInputLayout layout, boolean valid, int message) {
        layout.setError(valid ? null : getString(message));
        return valid;
    }
}
