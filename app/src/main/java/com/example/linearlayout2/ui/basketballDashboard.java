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
    private String gender;
    private final String sportName = "Basketball";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityBasketballDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AdminPhotoManager.attach(this, binding.getRoot());

        gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (gender == null) gender = "";
        binding.toolbar.setTitle(gender + " Basketball Dashboard");

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        setupRoleBasedUI();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        binding.cardApply.setOnClickListener(v -> {
            Intent intent = new Intent(this, PlayerRegistrationActivity.class);
            intent.putExtra("EXTRA_SPORT_NAME", "Basketball");
            intent.putExtra("EXTRA_GENDER", gender);
            startActivity(intent);
        });
        binding.cardPlayers.setOnClickListener(v -> startAction(ViewPlayersActivity.class));
        binding.cardResults.setOnClickListener(v -> startAction(ViewResultsActivity.class));
        binding.cardStandings.setOnClickListener(v -> startAction(StandingsActivity.class));
        binding.cardAchievements.setOnClickListener(v -> startAction(AchievementsActivity.class));
        binding.cardManageRegistrations.setOnClickListener(v -> startAction(ManageRegistrationsActivity.class));
    }

    private void startAction(Class<?> destination) {
        Intent intent = new Intent(this, destination);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        intent.putExtra("EXTRA_GENDER", gender);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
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
