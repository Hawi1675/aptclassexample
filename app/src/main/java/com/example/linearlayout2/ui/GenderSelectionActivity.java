package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityGenderSelectionBinding;

public class GenderSelectionActivity extends AppCompatActivity {

    private ActivityGenderSelectionBinding binding;
    private String sportName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityGenderSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AdminPhotoManager.attach(this, binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        if (sportName == null) sportName = "Sport";
        if ("Basketball".equalsIgnoreCase(sportName)) {
            binding.maleSportIcon.setImageResource(com.example.linearlayout2.R.drawable.ic_launcher_foreground);
            binding.femaleSportIcon.setImageResource(com.example.linearlayout2.R.drawable.ic_launcher_foreground);
        }

        binding.toolbar.setTitle(sportName + " Category");
        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.cardMale.setOnClickListener(v -> navigateToDashboard("Male"));
        binding.cardFemale.setOnClickListener(v -> navigateToDashboard("Female"));
    }

    private void navigateToDashboard(String gender) {
        Intent intent = new Intent(this, GenericSportDashboardActivity.class);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        intent.putExtra("EXTRA_GENDER", gender);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
    }
}
