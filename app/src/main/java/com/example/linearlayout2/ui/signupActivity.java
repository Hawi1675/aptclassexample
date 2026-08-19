package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.R;
import com.example.linearlayout2.databinding.ActivitySignupBinding;
import com.example.linearlayout2.viewmodel.AuthViewModel;

public class signupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private AuthViewModel viewModel;
    private boolean isEmailSignup = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        viewModel.getAuthResult().observe(this, authResult -> {
            if (authResult != null) {
                Toast.makeText(this, "Sign-up successful", Toast.LENGTH_SHORT).show();
                // A successful registration is also a successful sign-in in
                // Firebase, so take the user directly into the app.
                NavigationUtils.startActivityWithAnimation(this, userDashboard.class);
                finish();
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.signupProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            updateLoadingState(isLoading);
        });

        viewModel.getCodeSent().observe(this, codeSent -> {
            if (codeSent) {
                Toast.makeText(this, "OTP sent successfully", Toast.LENGTH_SHORT).show();
                binding.otpInput.setVisibility(View.VISIBLE);
                binding.verifyOtpButton.setVisibility(View.VISIBLE);
                binding.sendOtpButton.setVisibility(View.GONE);
            }
        });
    }

    private void updateLoadingState(boolean isLoading) {
        binding.signUpButton.setEnabled(!isLoading);
        binding.sendOtpButton.setEnabled(!isLoading);
        binding.verifyOtpButton.setEnabled(!isLoading);
    }

    private void setupListeners() {
        binding.linkToLoginPage.setOnClickListener(view -> NavigationUtils.finishWithAnimation(this));

        binding.toggleSignupMethod.setOnClickListener(view -> {
            isEmailSignup = !isEmailSignup;
            if (isEmailSignup) {
                binding.emailSignupContainer.setVisibility(View.VISIBLE);
                binding.phoneSignupContainer.setVisibility(View.GONE);
                binding.toggleSignupMethod.setText(R.string.toggle_phone_signup);
            } else {
                binding.emailSignupContainer.setVisibility(View.GONE);
                binding.phoneSignupContainer.setVisibility(View.VISIBLE);
                binding.toggleSignupMethod.setText(R.string.toggle_email_signup);
            }
        });

        binding.signUpButton.setOnClickListener(view -> {
            String email = binding.emailInput.getText().toString().trim();
            String password = binding.passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.signUp(email, password);
        });

        binding.sendOtpButton.setOnClickListener(view -> {
            String phone = binding.phoneInput.getText().toString().trim();
            if (phone.isEmpty()) {
                Toast.makeText(this, "Please enter phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.sendVerificationCode(phone, this);
        });

        binding.verifyOtpButton.setOnClickListener(view -> {
            String otp = binding.otpInput.getText().toString().trim();
            String verId = viewModel.getVerificationId().getValue();
            if (otp.isEmpty()) {
                Toast.makeText(this, "Please enter OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            if (verId != null) {
                viewModel.verifyOtp(verId, otp);
            }
        });
    }
}
