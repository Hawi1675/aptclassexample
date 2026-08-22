package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.linearlayout2.databinding.ActivityAddMatchBinding;
import com.example.linearlayout2.model.Match;
import com.example.linearlayout2.viewmodel.SportViewModel;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Date;

public class AddMatchActivity extends AppCompatActivity {

    private ActivityAddMatchBinding binding;
    private SportViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddMatchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        String gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, gender);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);

        if (!isAdmin()) { Toast.makeText(this, "Only administrators can schedule matches", Toast.LENGTH_SHORT).show(); finish(); return; }
        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        viewModel.getIsSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Match scheduled successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.addMatchProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnAddMatch.setEnabled(!isLoading);
        });
    }

    private void setupListeners() {
        binding.btnAddMatch.setOnClickListener(v -> {
            String team1 = binding.team1Input.getText().toString().trim();
            String team2 = binding.team2Input.getText().toString().trim();

            if (team1.isEmpty() || team2.isEmpty()) {
                Toast.makeText(this, "Please enter both team names", Toast.LENGTH_SHORT).show();
                return;
            }

            Match match = new Match(team1, team2, 0, 0, "Fixture", new Timestamp(new Date()));
            match.setCompetition(binding.competitionSpinner.getSelectedItem().toString());
            match.setSeason(SeasonManager.active(this));
            match.setVenue(binding.venueInput.getText().toString().trim());
            match.setDateText(binding.dateInput.getText().toString().trim());
            match.setTimeText(binding.timeInput.getText().toString().trim());
            viewModel.addMatch(match);
        });
    }

    private boolean isAdmin() { return FirebaseAuth.getInstance().getCurrentUser() != null && "wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail()); }
}
