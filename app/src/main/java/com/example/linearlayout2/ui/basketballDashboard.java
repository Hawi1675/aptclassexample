package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityBasketballDashboardBinding;
import com.example.linearlayout2.viewmodel.AuthViewModel;
import androidx.lifecycle.ViewModelProvider;

public class basketballDashboard extends AppCompatActivity {

    private ActivityBasketballDashboardBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityBasketballDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        setupRoleBasedUI();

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

        binding.cardStandings.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, StandingsActivity.class);
        });

        binding.cardAchievements.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, AchievementsActivity.class);
        });

        binding.cardManageRegistrations.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, ManageRegistrationsActivity.class);
        });
    }

    private void setupRoleBasedUI() {
        authViewModel.getUserRole().observe(this, role -> {
            if ("Admin".equals(role)) {
                binding.cardManageRegistrations.setVisibility(View.VISIBLE);
            } else {
                binding.cardManageRegistrations.setVisibility(View.GONE);
            }
        });
        authViewModel.fetchUserRole();
    }
}