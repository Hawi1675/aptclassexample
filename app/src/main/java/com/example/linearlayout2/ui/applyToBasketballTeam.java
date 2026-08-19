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
import com.example.linearlayout2.viewmodel.SportViewModel;

public class applyToBasketballTeam extends AppCompatActivity {

    private ActivityApplyToBasketballTeamBinding binding;
    private SportViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityApplyToBasketballTeamBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        String genderExtra = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (genderExtra == null) genderExtra = "Male";

        binding.toolbar.setTitle(genderExtra + " " + sportName + " Registration");

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, genderExtra);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);

        setupObservers();
        setupListeners();

        // Pre-select gender if available
        if ("Male".equalsIgnoreCase(genderExtra)) {
            binding.radioMale.setChecked(true);
        } else if ("Female".equalsIgnoreCase(genderExtra)) {
            binding.radioFemale.setChecked(true);
        }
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
