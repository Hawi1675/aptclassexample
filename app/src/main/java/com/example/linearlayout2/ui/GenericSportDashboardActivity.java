package com.example.linearlayout2.ui;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityGenericSportDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        if (sportName == null) sportName = "Sport";

        binding.toolbar.setTitle(sportName + " Dashboard");
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        setupRoleBasedUI();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        // For now, these will just show a Toast or stay as placeholders
        // To fully implement, we'd pass sportName to each of these Activities
        binding.cardApply.setOnClickListener(v -> {
            // Implementation for other sports can be added here
        });

        binding.cardPlayers.setOnClickListener(v -> {
            // Implementation for other sports can be added here
        });

        binding.cardResults.setOnClickListener(v -> {
            // Implementation for other sports can be added here
        });

        binding.cardStandings.setOnClickListener(v -> {
            // Implementation for other sports can be added here
        });

        binding.cardAchievements.setOnClickListener(v -> {
            // Implementation for other sports can be added here
        });

        binding.cardManageRegistrations.setOnClickListener(v -> {
            // Implementation for other sports can be added here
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
