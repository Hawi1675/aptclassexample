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

import com.example.linearlayout2.databinding.ActivityViewPlayersBinding;
import com.example.linearlayout2.databinding.DialogUpdateStatsBinding;
import com.example.linearlayout2.model.Player;
import com.example.linearlayout2.viewmodel.AuthViewModel;
import com.example.linearlayout2.viewmodel.SportViewModel;

public class ViewPlayersActivity extends AppCompatActivity {

    private ActivityViewPlayersBinding binding;
    private SportViewModel viewModel;
    private AuthViewModel authViewModel;
    private PlayerAdapter adapter;
    private java.util.List<Player> allPlayers = new java.util.ArrayList<>();
    private String selectedSport;
    private String selectedGender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityViewPlayersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String sportName = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        String gender = getIntent().getStringExtra("EXTRA_GENDER");
        if (sportName == null) sportName = "Basketball";
        if (gender == null) gender = "Male";
        selectedSport = sportName;
        selectedGender = gender;

        binding.toolbar.setTitle(gender + " " + sportName + " Players");
        // The adapter uses this sport to render the correct stat labels on every player card.

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SportViewModel.Factory factory = new SportViewModel.Factory(sportName, gender);
        viewModel = new ViewModelProvider(this, factory).get(SportViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        
        setupRecyclerView();
        binding.exportRoster.setVisibility(com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null && "wenwahawi@gmail.com".equalsIgnoreCase(com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getEmail()) ? View.VISIBLE : View.GONE);
        binding.exportRoster.setOnClickListener(v -> exportRoster());
        binding.rosterSearch.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { filterPlayers(s.toString()); }
            public void afterTextChanged(android.text.Editable s) { }
        });
        setupSwipeToRefresh();
        setupObservers();

        binding.toolbar.setNavigationOnClickListener(v -> NavigationUtils.finishWithAnimation(this));

        viewModel.fetchPlayers();
        authViewModel.fetchUserRole();
    }

    private void setupRecyclerView() {
        adapter = new PlayerAdapter();
        adapter.setSportName(getIntent().getStringExtra("EXTRA_SPORT_NAME"));
        adapter.setOnPlayerClickListener(new PlayerAdapter.OnPlayerClickListener() {
            @Override
            public void onPlayerClick(Player player) {
                showPlayerDetails(player);
            }

            @Override
            public void onUpdateStatsClick(Player player) {
                showUpdateStatsDialog(player);
            }

            @Override
            public void onDeleteClick(Player player) {
                showDeleteConfirmationDialog(player);
            }
        });
        binding.playersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.playersRecyclerView.setAdapter(adapter);
    }

    private void showDeleteConfirmationDialog(Player player) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Player")
                .setMessage("Are you sure you want to delete " + player.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deletePlayer(player.getDocumentId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupSwipeToRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> viewModel.fetchPlayers());
    }

    private void showPlayerDetails(Player player) {
        Intent intent = new Intent(this, PlayerProfileActivity.class);
        intent.putExtra("PLAYER_NAME", player.getName());
        intent.putExtra("PLAYER_POSITION", player.getPosition());
        intent.putExtra("PLAYER_GENDER", player.getGender());
        intent.putExtra("PLAYER_HEIGHT", player.getHeight());
        intent.putExtra("PLAYER_SCHOOL", player.getSchool());
        intent.putExtra("PLAYER_GAMES", player.getGamesPlayed());
        intent.putExtra("PLAYER_POINTS", player.getPointsAvg());
        intent.putExtra("PLAYER_REBOUNDS", player.getReboundsAvg());
        intent.putExtra("PLAYER_ASSISTS", player.getAssistsAvg());
        intent.putExtra("PLAYER_HONORS", player.getHonors());
        intent.putExtra("PLAYER_BIOGRAPHY", player.getBiography());
        intent.putExtra("PLAYER_ID", player.getDocumentId());
        intent.putExtra("SPORT_NAME", getIntent().getStringExtra("EXTRA_SPORT_NAME"));
        intent.putExtra("GENDER", getIntent().getStringExtra("EXTRA_GENDER"));
        intent.putExtra("IS_ADMIN", "Admin".equals(authViewModel.getUserRole().getValue()));
        startActivity(intent);
    }

    private void showUpdateStatsDialog(Player player) {
        DialogUpdateStatsBinding dialogBinding = DialogUpdateStatsBinding.inflate(getLayoutInflater());
        
        dialogBinding.editGamesPlayed.setText(String.valueOf(player.getGamesPlayed()));
        dialogBinding.editPointsAvg.setText(String.valueOf(player.getPointsAvg()));
        dialogBinding.editReboundsAvg.setText(String.valueOf(player.getReboundsAvg()));
        dialogBinding.editAssistsAvg.setText(String.valueOf(player.getAssistsAvg()));
        String sport = getIntent().getStringExtra("EXTRA_SPORT_NAME");
        if (sport == null) sport = "Basketball";
        if (sport.equalsIgnoreCase("Basketball")) {
            dialogBinding.labelPointsAvg.setText("Points"); dialogBinding.labelReboundsAvg.setText("Rebounds"); dialogBinding.labelAssistsAvg.setText("Assists");
        } else if (sport.equalsIgnoreCase("Hockey") || sport.equalsIgnoreCase("Football")) {
            dialogBinding.labelPointsAvg.setText("Goals"); dialogBinding.labelReboundsAvg.setText("Clean Sheets"); dialogBinding.labelAssistsAvg.setText("Assists");
        } else if (sport.equalsIgnoreCase("Rugby")) {
            dialogBinding.labelGamesPlayed.setText("Games Played"); dialogBinding.labelPointsAvg.setText("Tries"); dialogBinding.labelReboundsAvg.setText("Points / Carries"); dialogBinding.labelAssistsAvg.setText("Assists");
        } else if (sport.equalsIgnoreCase("Swimming")) {
            dialogBinding.labelGamesPlayed.setText("Distance"); dialogBinding.labelPointsAvg.setText("Times"); dialogBinding.labelReboundsAvg.setText("Pace"); dialogBinding.labelAssistsAvg.setText("Split");
        } else if (sport.equalsIgnoreCase("Martial Arts")) {
            dialogBinding.labelGamesPlayed.setText("Games Played"); dialogBinding.labelPointsAvg.setText("Wins"); dialogBinding.labelReboundsAvg.setText("Losses"); dialogBinding.labelAssistsAvg.setText("KO");
        }

        new AlertDialog.Builder(this)
                .setTitle("Update Stats: " + player.getName())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Save", (dialog, which) -> {
                    String gamesStr = dialogBinding.editGamesPlayed.getText().toString();
                    String pointsStr = dialogBinding.editPointsAvg.getText().toString();
                    String reboundsStr = dialogBinding.editReboundsAvg.getText().toString();
                    String assistsStr = dialogBinding.editAssistsAvg.getText().toString();

                    if (gamesStr.isEmpty() || pointsStr.isEmpty() || reboundsStr.isEmpty() || assistsStr.isEmpty()) {
                        Toast.makeText(this, "Please enter all statistics", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int games = Integer.parseInt(gamesStr);
                        double points = Double.parseDouble(pointsStr);
                        double rebounds = Double.parseDouble(reboundsStr);
                        double assists = Double.parseDouble(assistsStr);
                        if (games < 0 || points < 0 || rebounds < 0 || assists < 0) throw new NumberFormatException();
                        viewModel.updatePlayerStats(player.getDocumentId(), games, points, rebounds, assists);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Enter valid non-negative numbers", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupObservers() {
        authViewModel.getUserRole().observe(this, role -> {
            if (role != null) {
                adapter.setUserRole(role);
            }
        });

        viewModel.getPlayersList().observe(this, players -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (players != null) {
                allPlayers = players;
                filterPlayers(binding.rosterSearch.getText().toString());
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (!binding.swipeRefreshLayout.isRefreshing()) {
                binding.playersProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterPlayers(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.US);
        java.util.List<Player> filtered = new java.util.ArrayList<>();
        for (Player player : allPlayers) {
            // The ViewModel loads the sport-specific collection. Keep the
            // gender check too so a mixed/legacy record cannot leak into
            // another gender screen.
            boolean genderMatches = selectedGender.equalsIgnoreCase(player.getGender());
            boolean textMatches = q.isEmpty()
                    || contains(player.getName(), q)
                    || contains(player.getPosition(), q)
                    || contains(player.getSchool(), q);
            if (genderMatches && textMatches) filtered.add(player);
        }
        adapter.setPlayers(filtered);
        binding.emptyStateText.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(java.util.Locale.US).contains(query);
    }

    private void exportRoster() {
        StringBuilder csv = new StringBuilder("Name,Position,Gender,Height,School,Games Played,PPG,RPG,APG\n");
        for (Player p : allPlayers) {
            csv.append(csv(p.getName())).append(',').append(csv(p.getPosition())).append(',')
                    .append(csv(p.getGender())).append(',').append(csv(p.getHeight())).append(',')
                    .append(csv(p.getSchool())).append(',').append(p.getGamesPlayed()).append(',')
                    .append(p.getPointsAvg()).append(',').append(p.getReboundsAvg()).append(',')
                    .append(p.getAssistsAvg()).append('\n');
        }
        java.io.File file = new java.io.File(getCacheDir(), "roster_" + selectedSport + "_" + selectedGender + ".csv");
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) { out.write(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
        catch (java.io.IOException e) { Toast.makeText(this, "Could not export roster", Toast.LENGTH_SHORT).show(); return; }
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent share = new Intent(Intent.ACTION_SEND); share.setType("text/csv"); share.putExtra(Intent.EXTRA_STREAM, uri); share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); startActivity(Intent.createChooser(share, "Share roster"));
    }
    private String csv(String value) { if (value == null) return ""; return "\"" + value.replace("\"", "\"\"") + "\""; }
}
