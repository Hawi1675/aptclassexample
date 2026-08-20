package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.databinding.ActivityGenericSportDashboardBinding;
import com.example.linearlayout2.viewmodel.AuthViewModel;

public class GenericSportDashboardActivity extends AppCompatActivity {

    private ActivityGenericSportDashboardBinding binding;
    private AuthViewModel authViewModel;
    private String sportName;
    private String gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityGenericSportDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AdminPhotoManager.attach(this, binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        if (sportName == null) sportName = "Sport";

        gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (gender == null) gender = "";
        
        binding.toolbar.setTitle(gender + " " + sportName + " Dashboard");
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        setupRoleBasedUI();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        binding.cardApply.setOnClickListener(v -> startAction(PlayerRegistrationActivity.class));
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
            if (role != null && role.equalsIgnoreCase("Admin")) {
                binding.cardManageRegistrations.setVisibility(View.VISIBLE);
            } else {
                binding.cardManageRegistrations.setVisibility(View.GONE);
            }
        });
        authViewModel.fetchUserRole();
    }
}
