package com.example.linearlayout2.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.linearlayout2.R;
import com.example.linearlayout2.model.Player;
import com.example.linearlayout2.viewmodel.SportViewModel;
import java.util.*;

public class PlayerAnalyticsActivity extends AppCompatActivity {
    private LinearLayout list; private String sport, gender, selectedStat, selectedPosition = "All Positions"; private int minimumGames = 0; private List<Player> currentPlayers = new ArrayList<>();
    @Override protected void onCreate(Bundle b) { super.onCreate(b); setContentView(R.layout.activity_player_analytics); WindowInsetsHelper.applyTopInset(findViewById(android.R.id.content));
        sport=getIntent().getStringExtra("EXTRA_SPORT_NAME"); gender=getIntent().getStringExtra("EXTRA_GENDER"); if(sport==null)sport="Basketball"; if(gender==null)gender="Male";
        ((TextView)findViewById(R.id.title)).setText(gender+" "+sport+" Player Analytics"); list=findViewById(R.id.list);
        String[] stats=statNames(); selectedStat=stats[0]; Spinner spinner=findViewById(R.id.rankStat); spinner.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,stats));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){selectedStat=stats[pos];if(!currentPlayers.isEmpty())render(currentPlayers);}public void onNothingSelected(AdapterView<?> p){}});
        LinearLayout filters = (LinearLayout) spinner.getParent();
        Spinner positions = new Spinner(this);
        positions.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"All Positions","Goalkeeper","Defender","Midfielder","Forward","Guard","Center","Other"}));
        filters.addView(positions, new LinearLayout.LayoutParams(-1, -2));
        positions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){selectedPosition=p.getItemAtPosition(pos).toString();if(!currentPlayers.isEmpty())render(currentPlayers);}public void onNothingSelected(AdapterView<?> p){}});
        EditText games = new EditText(this); games.setHint("Minimum games played (0)"); games.setInputType(2); filters.addView(games, new LinearLayout.LayoutParams(-1, -2));
        games.setOnEditorActionListener((v, action, event) -> { updateMinimumGames(games); return false; });
        games.setOnFocusChangeListener((v, hasFocus) -> { if (!hasFocus) updateMinimumGames(games); });
        SportViewModel vm=new ViewModelProvider(this,new SportViewModel.Factory(sport,gender)).get(SportViewModel.class); vm.getPlayersList().observe(this,p->{if(p!=null)render(p);}); vm.fetchPlayers();
    }
    private void render(List<Player> players){currentPlayers=players;list.removeAllViews();ArrayList<Player> sorted=new ArrayList<>();for(Player p:players){if(p.getGamesPlayed()<minimumGames)continue;if(!selectedPosition.equals("All Positions")&&!positionMatches(p.getPosition(),selectedPosition))continue;sorted.add(p);}sorted.sort((a,b)->Double.compare(value(b,selectedStat),value(a,selectedStat)));((TextView)findViewById(R.id.summary)).setText(sorted.size()+" of "+players.size()+" players • ranked by "+selectedStat);int rank=1;for(Player p:sorted){TextView v=new TextView(this);v.setText(rank+". "+p.getName()+"\n"+selectedStat+": "+fmt(value(p,selectedStat))+"\n"+labels(p));v.setTextColor(Color.WHITE);v.setTextSize(16);v.setPadding(18,18,18,18);list.addView(v);rank++;}}
    private void updateMinimumGames(EditText input){try{minimumGames=Math.max(0,Integer.parseInt(input.getText().toString().trim()));}catch(Exception e){minimumGames=0;}if(!currentPlayers.isEmpty())render(currentPlayers);}
    private boolean positionMatches(String actual,String selected){if(actual==null)return false;String a=actual.toLowerCase(Locale.US),s=selected.toLowerCase(Locale.US);if(selected.equals("Other"))return !(a.contains("goal")||a.contains("defend")||a.contains("mid")||a.contains("forward")||a.contains("guard")||a.contains("center"));return a.contains(s);}
    private String labels(Player p){StringBuilder s=new StringBuilder();for(String n:statNames())s.append(n).append(": ").append(fmt(value(p,n))).append("   ");return s.toString().trim();}
    private String[] statNames(){if(sport.equalsIgnoreCase("Volleyball"))return new String[]{"Kills","Blocks","Aces","Games Played"};if(sport.equalsIgnoreCase("Football")||sport.equalsIgnoreCase("Soccer"))return new String[]{"Goals","Assists","Tackles","Games Played"};if(sport.equalsIgnoreCase("Rugby"))return new String[]{"Tries","Tackles","Conversions","Games Played"};if(sport.equalsIgnoreCase("Hockey"))return new String[]{"Goals","Assists","Clean Sheets","Games Played"};if(sport.equalsIgnoreCase("Swimming"))return new String[]{"Times","Pace","Split","Distance"};if(sport.equalsIgnoreCase("Martial Arts"))return new String[]{"Wins","Losses","KO","Games Played"};if(sport.equalsIgnoreCase("Athletics"))return new String[]{"Best Performance","Attempts","Personal Bests","Events"};return new String[]{"Points","Assists","Rebounds","Games Played"};}
    private double value(Player p,String stat){int i=Arrays.asList(statNames()).indexOf(stat);if(i==0)return p.getPointsAvg();if(i==1)return p.getAssistsAvg();if(i==2)return p.getReboundsAvg();return p.getGamesPlayed();}
    private String fmt(double v){return String.format(Locale.US,"%.1f",v);}
}
