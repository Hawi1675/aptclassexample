package com.example.linearlayout2.ui;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ImageView;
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
        String height = getIntent().getStringExtra("PLAYER_HEIGHT");
        if (height == null || height.trim().isEmpty()) height = "N/A";
        ((TextView) findViewById(R.id.profilePosition)).append(" • " + height);
        ((TextView) findViewById(R.id.profileName)).setTextSize(17);
        ((TextView) findViewById(R.id.profilePosition)).setTextColor(getColor(R.color.status_upcoming));
        TextView biographyView = findViewById(R.id.profileBio);
        String biography = getIntent().getStringExtra("PLAYER_BIOGRAPHY");
        biographyView.setText(biography == null || biography.trim().isEmpty()
                ? name + " is a university athlete representing " + school + ". Their profile and performance information is shown below."
                : biography);
        ((androidx.cardview.widget.CardView) biographyView.getParent().getParent()).setCardBackgroundColor(getColor(R.color.surfaceVariant));
        biographyView.setTextColor(getColor(R.color.white));
        String honors = getIntent().getStringExtra("PLAYER_HONORS");
        TextView honorsView = findViewById(R.id.honorsValue);
        honorsView.setText(honors == null || honors.trim().isEmpty() ? "No honors recorded yet" : honors);
        ((androidx.cardview.widget.CardView) honorsView.getParent().getParent()).setCardBackgroundColor(getColor(R.color.surfaceVariant));
        honorsView.setTextColor(getColor(R.color.white));
        Button editHonors = findViewById(R.id.editHonors);
        if (getIntent().getBooleanExtra("IS_ADMIN", false)) {
            editHonors.setVisibility(android.view.View.VISIBLE);
            editHonors.setOnClickListener(v -> editHonors(honorsView));
            Button editBiography = findViewById(R.id.editBiography);
            editBiography.setVisibility(android.view.View.VISIBLE);
            editBiography.setOnClickListener(v -> editBiography(biographyView));
            Button editProfile = new Button(this);
            editProfile.setText("Edit Player Details");
            ((android.view.ViewGroup) biographyView.getParent()).addView(editProfile, 0);
            editProfile.setOnClickListener(v -> editPlayerDetails());
        }
        ((TextView) findViewById(R.id.gamesValue)).setText(String.valueOf(getIntent().getIntExtra("PLAYER_GAMES", 0)));
        ((TextView) findViewById(R.id.pointsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_POINTS", 0)));
        ((TextView) findViewById(R.id.assistsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_ASSISTS", 0)));
        ((TextView) findViewById(R.id.reboundsValue)).setText(format(getIntent().getDoubleExtra("PLAYER_REBOUNDS", 0)));
        configureSportStats();
        findViewById(R.id.profileBack).setOnClickListener(v -> finish());
    }



    private void editPlayerDetails() {
        android.widget.LinearLayout form = new android.widget.LinearLayout(this);
        form.setOrientation(android.widget.LinearLayout.VERTICAL); form.setPadding(24, 0, 24, 0);
        EditText name = new EditText(this); name.setHint("Name"); name.setText(getIntent().getStringExtra("PLAYER_NAME")); form.addView(name);
        EditText position = new EditText(this); position.setHint("Position"); position.setText(getIntent().getStringExtra("PLAYER_POSITION")); form.addView(position);
        EditText school = new EditText(this); school.setHint("School"); school.setText(getIntent().getStringExtra("PLAYER_SCHOOL")); form.addView(school);
        EditText height = new EditText(this); height.setHint("Height (e.g. 1.85 m)"); height.setText(getIntent().getStringExtra("PLAYER_HEIGHT")); form.addView(height);
        new AlertDialog.Builder(this).setTitle("Edit Player Details").setView(form).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    SportViewModel vm = new ViewModelProvider(this, new SportViewModel.Factory(getIntent().getStringExtra("SPORT_NAME"), getIntent().getStringExtra("GENDER"))).get(SportViewModel.class);
                    vm.updatePlayerDetails(getIntent().getStringExtra("PLAYER_ID"), name.getText().toString().trim(), position.getText().toString().trim(), school.getText().toString().trim(), height.getText().toString().trim());
                    Toast.makeText(this, "Player details saved", Toast.LENGTH_SHORT).show(); finish();
                }).show();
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

    private void configureSportStats() {
        String sport=getIntent().getStringExtra("SPORT_NAME"); if(sport==null)sport="Basketball";
        TextView a=findViewById(R.id.pointsValue), b=findViewById(R.id.assistsValue), c=findViewById(R.id.reboundsValue), d=findViewById(R.id.gamesValue);
        String x=a.getText().toString().split("\\n")[0], y=b.getText().toString().split("\\n")[0], z=c.getText().toString().split("\\n")[0], g=d.getText().toString().split("\\n")[0];
        if(sport.equalsIgnoreCase("Basketball")){a.setText(x+"\nPoints");b.setText(y+"\nAssists");c.setText(z+"\nRebounds");d.setText(g+"\nGames Played");}
        else if(sport.equalsIgnoreCase("Hockey")||sport.equalsIgnoreCase("Football")){a.setText(x+"\nGoals");b.setText(y+"\nAssists");c.setText(z+"\nClean Sheets");d.setText(g+"\nGames Played");}
        else if(sport.equalsIgnoreCase("Rugby")){a.setText(x+"\nTries");b.setText(y+"\nPoints");c.setText(z+"\nCarries");d.setText(g+"\nGames Played"); TextView extra=new TextView(this); extra.setText("0\nAssists"); extra.setGravity(android.view.Gravity.CENTER); extra.setTextColor(getColor(R.color.primary)); extra.setTextSize(11); ((android.view.ViewGroup)d.getParent()).addView(extra);}
        else if(sport.equalsIgnoreCase("Swimming")){a.setText(x+"\nTimes");b.setText(y+"\nPace");c.setText(z+"\nSplit");d.setText(g+"\nDistance");}
        else if(sport.equalsIgnoreCase("Martial Arts")){a.setText(x+"\nWins");b.setText(y+"\nLosses");c.setText(z+"\nKO");d.setText(g+"\nGames Played");}
    }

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
