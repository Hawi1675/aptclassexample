package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.linearlayout2.databinding.ActivityStandingsBinding;

public class StandingsActivity extends AppCompatActivity {
    private ActivityStandingsBinding binding;
    private String sportName;
    private String gender;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); binding=ActivityStandingsBinding.inflate(getLayoutInflater()); setContentView(binding.getRoot());
        sportName=getIntent().getStringExtra("EXTRA_SPORT_NAME"); gender=getIntent().getStringExtra("EXTRA_GENDER"); if(sportName==null)sportName="Basketball"; if(gender==null)gender="Male";
        binding.toolbar.setTitle(gender+" "+sportName+" Standings");
        ViewCompat.setOnApplyWindowInsetsListener(binding.main,(v,insets)->{Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
        binding.toolbar.setNavigationOnClickListener(v->NavigationUtils.finishWithAnimation(this));
        binding.cardLeagueStandings.setOnClickListener(v->startStanding(LeagueStandingsActivity.class));
        binding.cardUniversityStandings.setOnClickListener(v->startStanding(UniversityStandingsActivity.class));
        findViewById(com.example.linearlayout2.R.id.openAnalytics).setOnClickListener(v->{Intent i=new Intent(this,AnalyticsActivity.class);i.putExtra("EXTRA_SPORT_NAME",sportName);i.putExtra("EXTRA_GENDER",gender);startActivity(i);});
        findViewById(com.example.linearlayout2.R.id.openPlayerAnalytics).setOnClickListener(v->{Intent i=new Intent(this,PlayerAnalyticsActivity.class);i.putExtra("EXTRA_SPORT_NAME",sportName);i.putExtra("EXTRA_GENDER",gender);startActivity(i);});
        findViewById(com.example.linearlayout2.R.id.openSeasons).setOnClickListener(v->startActivity(new Intent(this,SeasonsActivity.class)));
        findViewById(com.example.linearlayout2.R.id.leagueBracket).setOnClickListener(v->startBracket("league"));
        findViewById(com.example.linearlayout2.R.id.universityBracket).setOnClickListener(v->startBracket("university"));
    }
    private void startStanding(Class<?> destination){Intent intent=new Intent(this,destination);intent.putExtra("EXTRA_SPORT_NAME",sportName);intent.putExtra("EXTRA_GENDER",gender);startActivity(intent);overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right,com.example.linearlayout2.R.anim.slide_out_left);}
    private void startBracket(String competition){Intent intent=new Intent(this,BracketActivity.class);intent.putExtra("COMPETITION",competition);intent.putExtra("EXTRA_SPORT_NAME",sportName);intent.putExtra("EXTRA_GENDER",gender);startActivity(intent);}
}
