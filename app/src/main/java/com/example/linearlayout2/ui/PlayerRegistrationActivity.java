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

import com.example.linearlayout2.databinding.ActivityPlayerRegistrationBinding;
import com.example.linearlayout2.model.Player;
import com.example.linearlayout2.viewmodel.SportViewModel;

public class PlayerRegistrationActivity extends AppCompatActivity {

    private ActivityPlayerRegistrationBinding binding;
    private SportViewModel viewModel;
    private String sportName;
    private String gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPlayerRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        binding.toolbar.setTitle("Apply for Team");
        binding.txtCategoryLabel.setText("Category: " + gender + " " + sportName);
        binding.genderValue.setText(gender);
        binding.sportValue.setText(sportName);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, gender);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);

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
            binding.registrationProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSubmitRegistration.setEnabled(!isLoading);
        });
    }

    private void setupListeners() {
        binding.btnSubmitRegistration.setOnClickListener(view -> savePlayer());
    }

    private void savePlayer() {
        String name = binding.editPlayerName.getText().toString().trim();
        String position = binding.editPosition.getText().toString().trim();
        String schoolId = binding.editSchoolId.getText().toString().trim();

        if (name.isEmpty()) {
            binding.editPlayerName.setError("Enter player name");
            binding.editPlayerName.requestFocus();
            return;
        }

        if (position.isEmpty()) {
            binding.editPosition.setError("Enter playing position");
            binding.editPosition.requestFocus();
            return;
        }

        if (schoolId.isEmpty()) {
            binding.editSchoolId.setError("Enter school ID");
            binding.editSchoolId.requestFocus();
            return;
        }

        if (binding.selectSchool.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a school", Toast.LENGTH_SHORT).show();
            return;
        }

        String school = binding.selectSchool.getSelectedItem().toString();

        // Use the fixed gender from the context, not user input
        Player player = new Player(name, position, gender, school);
        viewModel.addRegistration(player);
    }
}
