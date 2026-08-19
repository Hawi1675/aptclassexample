package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.linearlayout2.databinding.ActivityStandingsBinding;

public class StandingsActivity extends AppCompatActivity {

    private ActivityStandingsBinding binding;
    private String sportName;
    private String gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityStandingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        binding.toolbar.setTitle(gender + " " + sportName + " Standings");

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        binding.cardLeagueStandings.setOnClickListener(v -> startStanding(LeagueStandingsActivity.class));
        binding.cardUniversityStandings.setOnClickListener(v -> startStanding(UniversityStandingsActivity.class));
    }

    private void startStanding(Class<?> destination) {
        Intent intent = new Intent(this, destination);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        intent.putExtra("EXTRA_GENDER", gender);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
    }
}
