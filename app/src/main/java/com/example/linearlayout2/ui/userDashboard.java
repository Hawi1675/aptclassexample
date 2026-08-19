package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityUserDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

public class userDashboard extends AppCompatActivity {

    private ActivityUserDashboardBinding binding;
    private boolean hasResumedOnce = false;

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

        binding.tabHome.setOnClickListener(v -> selectTab(binding.tabHome, "Home"));
        binding.tabSports.setOnClickListener(v -> selectTab(binding.tabSports, "Sports"));
        binding.tabGames.setOnClickListener(v -> selectTab(binding.tabGames, "Games"));
        binding.tabNews.setOnClickListener(v -> selectTab(binding.tabNews, "News"));
        binding.quickSportsDb.setOnClickListener(v -> binding.tabSports.performClick());
        binding.quickGames.setOnClickListener(v -> binding.tabSports.performClick());
        binding.quickStandings.setOnClickListener(v -> Toast.makeText(this, "Standings are available from a sport page", Toast.LENGTH_SHORT).show());
        binding.quickTraining.setOnClickListener(v -> Toast.makeText(this, "Training schedule coming soon", Toast.LENGTH_SHORT).show());

        showHomePage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasResumedOnce) {
            showHomePage();
        }
        hasResumedOnce = true;
    }

    @Override
    public void onBackPressed() {
        if (binding.homeContent.getVisibility() != View.VISIBLE) {
            showHomePage();
        } else {
            super.onBackPressed();
        }
    }

    private void selectTab(TextView selected, String tabName) {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        selected.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        if (tabName.equals("Home")) {
            showHomePage();
        } else if (tabName.equals("Sports")) {
            showSportsPage();
        } else {
            showBlankPage();
        }
    }

    private void showSportsPage() {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("Select a Sport");
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        int visible = View.VISIBLE;
        binding.cardBasketball.setVisibility(visible);
        binding.cardHockey.setVisibility(visible);
        binding.cardFootball.setVisibility(visible);
        binding.cardRugby.setVisibility(visible);
        binding.cardSwimming.setVisibility(visible);
        binding.cardMartialArts.setVisibility(visible);
    }

    private void showHomePage() {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("Welcome back,");
        binding.welcomeName.setText(getUserFirstName());
        binding.welcomeName.setVisibility(View.VISIBLE);
        binding.homeContent.setVisibility(View.VISIBLE);
        // Keep only the reference dashboard content; hide legacy home sections.
        for (int i = 3; i < binding.homeContent.getChildCount(); i++) {
            binding.homeContent.getChildAt(i).setVisibility(View.GONE);
        }
        binding.cardBasketball.setVisibility(View.GONE);
        binding.cardHockey.setVisibility(View.GONE);
        binding.cardFootball.setVisibility(View.GONE);
        binding.cardRugby.setVisibility(View.GONE);
        binding.cardSwimming.setVisibility(View.GONE);
        binding.cardMartialArts.setVisibility(View.GONE);
    }

    private String getUserFirstName() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String displayName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            if (displayName != null && !displayName.trim().isEmpty()) {
                return displayName.trim().split("\\s+")[0];
            }

            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null && email.contains("@")) {
                String firstName = email.substring(0, email.indexOf('@')).replace('.', ' ').replace('_', ' ');
                return capitalize(firstName.trim().split("\\s+")[0]);
            }
        }
        return "Student";
    }

    private String capitalize(String value) {
        if (value.isEmpty()) return "Student";
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }

    private void showBlankPage() {
        binding.txtTitle.setVisibility(View.GONE);
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        binding.cardBasketball.setVisibility(View.GONE);
        binding.cardHockey.setVisibility(View.GONE);
        binding.cardFootball.setVisibility(View.GONE);
        binding.cardRugby.setVisibility(View.GONE);
        binding.cardSwimming.setVisibility(View.GONE);
        binding.cardMartialArts.setVisibility(View.GONE);
    }

    private void startGenderSelection(String sportName) {
        Intent intent = new Intent(this, GenderSelectionActivity.class);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
    }
}
