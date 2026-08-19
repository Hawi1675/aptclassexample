package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.databinding.ActivityApplyToBasketballTeamBinding;
import com.example.linearlayout2.model.Player;
import com.example.linearlayout2.viewmodel.BasketballViewModel;

public class applyToBasketballTeam extends AppCompatActivity {

    private ActivityApplyToBasketballTeamBinding binding;
    private BasketballViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityApplyToBasketballTeamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        viewModel = new ViewModelProvider(this).get(BasketballViewModel.class);

        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        viewModel.getIsSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Registration submitted successfully", Toast.LENGTH_SHORT).show();
                NavigationUtils.finishWithAnimation(this);
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.applyProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnApplyBB.setEnabled(!isLoading);
        });
    }

    private void setupListeners() {
        binding.btnApplyBB.setOnClickListener(view -> savePlayer());
    }

    private void savePlayer() {
        String name = binding.bbplayername.getText().toString().trim();
        String position = binding.bbposition.getText().toString().trim();

        if (name.isEmpty()) {
            binding.bbplayername.setError("Enter player name");
            binding.bbplayername.requestFocus();
            return;
        }

        if (position.isEmpty()) {
            binding.bbposition.setError("Enter playing position");
            binding.bbposition.requestFocus();
            return;
        }

        int genderId = binding.radioGender.getCheckedRadioButtonId();
        if (genderId == -1) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedGender = findViewById(genderId);
        String gender = selectedGender.getText().toString();

        if (binding.selectSchool.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a school", Toast.LENGTH_SHORT).show();
            return;
        }

        String school = binding.selectSchool.getSelectedItem().toString();

        Player player = new Player(name, position, gender, school);
        viewModel.addRegistration(player);
    }
}