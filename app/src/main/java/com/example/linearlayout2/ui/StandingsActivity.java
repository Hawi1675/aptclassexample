package com.example.linearlayout2.ui;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.linearlayout2.databinding.ActivityStandingsBinding;

public class StandingsActivity extends AppCompatActivity {

    private ActivityStandingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityStandingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        binding.cardLeagueStandings.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, LeagueStandingsActivity.class);
        });

        binding.cardUniversityStandings.setOnClickListener(v -> {
            NavigationUtils.startActivityWithAnimation(this, UniversityStandingsActivity.class);
        });
    }
}