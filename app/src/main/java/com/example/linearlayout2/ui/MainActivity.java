package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.R;
import com.example.linearlayout2.databinding.ActivityMainBinding;
import com.example.linearlayout2.viewmodel.AuthViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Firebase restores an authenticated session between app launches. Do not
        // make returning users sign in again.
        if (viewModel.isUserLoggedIn()) {
            openDashboard();
            return;
        }

        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        viewModel.getAuthResult().observe(this, authResult -> {
            if (authResult != null) {
                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                openDashboard();
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, "Login Failed: " + message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.loginProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.loginButton.setEnabled(!isLoading);
        });
    }

    private void openDashboard() {
        NavigationUtils.startActivityWithAnimation(this, userDashboard.class);
        finish();
    }

    private void setupListeners() {
        binding.linkToSignUpPage.setOnClickListener(view -> {
            NavigationUtils.startActivityWithAnimation(this, signupActivity.class);
        });

        binding.loginButton.setOnClickListener(view -> {
            String email = binding.loginEmail.getText().toString().trim();
            String password = binding.loginPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in the email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.signIn(email, password);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.optionsbeforelogin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.aboutApp) {
            Toast.makeText(this, "About App Item clicked", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.exitapp) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
