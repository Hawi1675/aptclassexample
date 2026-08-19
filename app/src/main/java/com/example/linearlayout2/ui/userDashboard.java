package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityUserDashboardBinding;

public class userDashboard extends AppCompatActivity {

    private ActivityUserDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityUserDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.cardBasketball.setOnClickListener(v -> startGenderSelection("Basketball"));
        binding.cardHockey.setOnClickListener(v -> startGenderSelection("Hockey"));
        binding.cardFootball.setOnClickListener(v -> startGenderSelection("Football"));
        binding.cardRugby.setOnClickListener(v -> startGenderSelection("Rugby"));
        binding.cardSwimming.setOnClickListener(v -> startGenderSelection("Swimming"));
        binding.cardMartialArts.setOnClickListener(v -> startGenderSelection("Martial Arts"));
    }

    private void startGenderSelection(String sportName) {
        Intent intent = new Intent(this, GenderSelectionActivity.class);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
    }
}