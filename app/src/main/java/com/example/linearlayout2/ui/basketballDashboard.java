package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityBasketballDashboardBinding;

public class basketballDashboard extends AppCompatActivity {

    private ActivityBasketballDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityBasketballDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        binding.cardApply.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, applyToBasketballTeam.class);
        });

        binding.cardPlayers.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, ViewPlayersActivity.class);
        });

        binding.cardResults.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, ViewResultsActivity.class);
        });

        binding.cardManageRegistrations.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, ManageRegistrationsActivity.class);
        });
    }
}