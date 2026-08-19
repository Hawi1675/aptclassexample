package com.example.linearlayout2.ui;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.linearlayout2.databinding.ActivityUniversityStandingsBinding;

public class UniversityStandingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivityUniversityStandingsBinding binding = ActivityUniversityStandingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        String gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        binding.toolbar.setTitle(gender + " " + sportName + " University Standings");

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));
    }
}
