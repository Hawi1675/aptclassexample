package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.linearlayout2.databinding.ActivityViewResultsBinding;
import com.example.linearlayout2.databinding.DialogUpdateScoreBinding;
import com.example.linearlayout2.model.Match;
import com.example.linearlayout2.viewmodel.AuthViewModel;
import com.example.linearlayout2.viewmodel.SportViewModel;

public class ViewResultsActivity extends AppCompatActivity {

    private ActivityViewResultsBinding binding;
    private SportViewModel viewModel;
    private AuthViewModel authViewModel;
    private MatchAdapter adapter;
    private String sportName;
    private String gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityViewResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";

        binding.toolbar.setTitle(gender + " " + sportName + " Results");

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, gender);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        
        setupRecyclerView();
        setupObservers();
        setupListeners();

        viewModel.fetchMatches();
        authViewModel.fetchUserRole();
    }

    private void setupRecyclerView() {
        adapter = new MatchAdapter();
        adapter.setOnMatchClickListener(new MatchAdapter.OnMatchClickListener() {
            @Override
            public void onUpdateScoreClick(Match match) {
                showUpdateScoreDialog(match);
            }

            @Override
            public void onDeleteClick(Match match) {
                showDeleteConfirmationDialog(match);
            }
            @Override public void onEditClick(Match match) { showEditMatchDialog(match); }
        });
        binding.matchesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.matchesRecyclerView.setAdapter(adapter);
    }

    private void showDeleteConfirmationDialog(Match match) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Match")
                .setMessage("Are you sure you want to delete this match between " + match.getTeam1() + " and " + match.getTeam2() + "?")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteMatch(match.getDocumentId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupObservers() {
        authViewModel.getUserRole().observe(this, role -> {
            if (role != null) {
                adapter.setUserRole(role);
                binding.fabAddMatch.setVisibility("Admin".equals(role) ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getMatchesList().observe(this, matches -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (matches != null) {
                adapter.setMatches(matches);
                binding.emptyStateText.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                binding.matchesProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));
        binding.swipeRefreshLayout.setOnRefreshListener(() -> viewModel.fetchMatches());
        binding.fabAddMatch.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddMatchActivity.class);
            intent.putExtra("EXTRA_SPORT_NAME", sportName);
            intent.putExtra("EXTRA_GENDER", gender);
            startActivity(intent);
            overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
        });
    }

    private void showUpdateScoreDialog(Match match) {
        DialogUpdateScoreBinding dialogBinding = DialogUpdateScoreBinding.inflate(getLayoutInflater());
        
        dialogBinding.team1Label.setText(match.getTeam1());
        dialogBinding.team2Label.setText(match.getTeam2());
        dialogBinding.editScore1.setText(String.valueOf(match.getScore1()));
        dialogBinding.editScore2.setText(String.valueOf(match.getScore2()));

        new AlertDialog.Builder(this)
                .setTitle("Update Match Score")
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Update", (dialog, which) -> {
                    String s1Str = dialogBinding.editScore1.getText().toString();
                    String s2Str = dialogBinding.editScore2.getText().toString();
                    
                    if (!s1Str.isEmpty() && !s2Str.isEmpty()) {
                        int s1 = Integer.parseInt(s1Str);
                        int s2 = Integer.parseInt(s2Str);
                        viewModel.updateMatchScore(match.getDocumentId(), s1, s2, "Finished");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditMatchDialog(Match match) {
        android.widget.LinearLayout form = new android.widget.LinearLayout(this);
        form.setOrientation(android.widget.LinearLayout.VERTICAL); form.setPadding(24, 0, 24, 0);
        android.widget.EditText team1 = field(form, "Team 1", match.getTeam1());
        android.widget.EditText team2 = field(form, "Team 2", match.getTeam2());
        android.widget.EditText venue = field(form, "Venue", match.getVenue());
        android.widget.EditText date = field(form, "Date", match.getDateText());
        android.widget.EditText time = field(form, "Time", match.getTimeText());
        new AlertDialog.Builder(this).setTitle("Edit Match").setView(form).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> viewModel.updateMatchDetails(match.getDocumentId(), team1.getText().toString().trim(), team2.getText().toString().trim(), venue.getText().toString().trim(), date.getText().toString().trim(), time.getText().toString().trim())).show();
    }

    private android.widget.EditText field(android.widget.LinearLayout parent, String hint, String value) {
        android.widget.EditText input = new android.widget.EditText(this); input.setHint(hint); input.setText(value == null ? "" : value); parent.addView(input); return input;
    }
}
