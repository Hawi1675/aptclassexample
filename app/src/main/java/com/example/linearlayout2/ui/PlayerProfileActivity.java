package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.linearlayout2.R;
import com.example.linearlayout2.viewmodel.SportViewModel;
import androidx.lifecycle.ViewModelProvider;

public class PlayerProfileActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_profile);

        String name = getIntent().getStringExtra("PLAYER_NAME");
        String position = getIntent().getStringExtra("PLAYER_POSITION");
        String gender = getIntent().getStringExtra("PLAYER_GENDER");
        String school = getIntent().getStringExtra("PLAYER_SCHOOL");

        ((TextView) findViewById(R.id.profileName)).setText(name);
        ((TextView) findViewById(R.id.profilePosition)).setText(position + " • " + gender);
        ((TextView) findViewById(R.id.profileSchool)).setText(school);
        TextView biographyView = findViewById(R.id.profileBio);
        String biography = getIntent().getStringExtra("PLAYER_BIOGRAPHY");
        biographyView.setText(biography == null || biography.trim().isEmpty()
                ? name + " is a university athlete representing " + school + ". Their profile and performance information is shown below."
                : biography);
        String honors = getIntent().getStringExtra("PLAYER_HONORS");
        TextView honorsView = findViewById(R.id.honorsValue);
        honorsView.setText(honors == null || honors.trim().isEmpty() ? "No honors recorded yet" : honors);
        Button editHonors = findViewById(R.id.editHonors);
        if (getIntent().getBooleanExtra("IS_ADMIN", false)) {
            editHonors.setVisibility(android.view.View.VISIBLE);
            editHonors.setOnClickListener(v -> editHonors(honorsView));
            Button editBiography = findViewById(R.id.editBiography);
            editBiography.setVisibility(android.view.View.VISIBLE);
            editBiography.setOnClickListener(v -> editBiography(biographyView));
        }
        ((TextView) findViewById(R.id.gamesValue)).setText(String.valueOf(getIntent().getIntExtra("PLAYER_GAMES", 0)));
        ((TextView) findViewById(R.id.pointsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_POINTS", 0)));
        ((TextView) findViewById(R.id.assistsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_ASSISTS", 0)));
        ((TextView) findViewById(R.id.reboundsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_REBOUNDS", 0)));
        findViewById(R.id.profileBack).setOnClickListener(v -> finish());
    }

    private void editBiography(TextView biographyView) {
        EditText input = new EditText(this);
        input.setMinLines(4);
        input.setGravity(android.view.Gravity.TOP);
        input.setText(biographyView.getText());
        input.setHint("Write a short player biography");
        new AlertDialog.Builder(this).setTitle("Edit Player Biography").setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String biography = input.getText().toString().trim();
                    SportViewModel.Factory factory = new SportViewModel.Factory(
                            getIntent().getStringExtra("SPORT_NAME"), getIntent().getStringExtra("GENDER"));
                    new ViewModelProvider(this, factory).get(SportViewModel.class)
                            .updatePlayerBiography(getIntent().getStringExtra("PLAYER_ID"), biography);
                    biographyView.setText(biography);
                    Toast.makeText(this, "Biography updated", Toast.LENGTH_SHORT).show();
                }).show();
    }

    private String format(double value) { return String.format(java.util.Locale.US, "%.1f", value); }

    private void editHonors(TextView honorsView) {
        EditText input = new EditText(this);
        input.setText(honorsView.getText().toString().replace("No honors recorded yet", ""));
        input.setHint("e.g. 2024 All-Conference First Team");
        new AlertDialog.Builder(this).setTitle("Edit Player Honors").setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String sport = getIntent().getStringExtra("SPORT_NAME");
                    String gender = getIntent().getStringExtra("GENDER");
                    SportViewModel.Factory factory = new SportViewModel.Factory(sport, gender);
                    SportViewModel vm = new ViewModelProvider(this, factory).get(SportViewModel.class);
                    vm.updatePlayerHonors(getIntent().getStringExtra("PLAYER_ID"), input.getText().toString().trim());
                    honorsView.setText(input.getText().toString().trim());
                    Toast.makeText(this, "Honors updated", Toast.LENGTH_SHORT).show();
                }).show();
    }
}
