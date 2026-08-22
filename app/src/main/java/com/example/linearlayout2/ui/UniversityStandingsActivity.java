package com.example.linearlayout2.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.linearlayout2.R;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UniversityStandingsActivity extends AppCompatActivity {
    private final List<String> teams = new ArrayList<>(Arrays.asList("State Owls","Metro Hawks","Tech Rovers","Valley Bears","Coast Sharks","City Wolves"));
    private final List<int[]> stats = new ArrayList<>(Arrays.asList(new int[]{16,2,0,48},new int[]{14,4,0,42},new int[]{12,6,0,36},new int[]{10,8,0,30},new int[]{8,10,0,24},new int[]{6,12,0,18}));
    private LinearLayout list;
    private boolean admin;
    @Override protected void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); setContentView(R.layout.activity_university_standings); ((TextView)findViewById(R.id.toolbar)).setText("University Standings"); list=findViewById(R.id.standingsList); admin=FirebaseAuth.getInstance().getCurrentUser()!=null && "wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail()); restoreStandings(); findViewById(R.id.adminControls).setVisibility(admin?View.VISIBLE:View.GONE); findViewById(R.id.addTeam).setOnClickListener(v->addTeam()); findViewById(R.id.removeTeam).setOnClickListener(v->removeTeam()); findViewById(R.id.saveStandings).setOnClickListener(v->saveStandings()); android.widget.Spinner type=findViewById(R.id.standingType); type.setSelection(1); type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){ public void onItemSelected(android.widget.AdapterView<?> p, View v,int position,long id){ if(position==0) open(LeagueStandingsActivity.class); } public void onNothingSelected(android.widget.AdapterView<?> p){} }); render(); }
    private void open(Class<?> type){android.content.Intent i=new android.content.Intent(this,type);i.putExtra("EXTRA_SPORT_NAME",getIntent().getStringExtra("EXTRA_SPORT_NAME"));i.putExtra("EXTRA_GENDER",getIntent().getStringExtra("EXTRA_GENDER"));startActivity(i);finish();}
    private void openUniversityAnalytics(){String sport=getIntent().getStringExtra("EXTRA_SPORT_NAME"),gender=getIntent().getStringExtra("EXTRA_GENDER");findViewById(R.id.universityTeamAnalytics).setOnClickListener(v->{android.content.Intent i=new android.content.Intent(this,AnalyticsActivity.class);i.putExtra("COMPETITION","University");i.putExtra("EXTRA_SPORT_NAME",sport);i.putExtra("EXTRA_GENDER",gender);startActivity(i);});findViewById(R.id.universityPlayerAnalytics).setOnClickListener(v->{android.content.Intent i=new android.content.Intent(this,PlayerAnalyticsActivity.class);i.putExtra("COMPETITION","University");i.putExtra("EXTRA_SPORT_NAME",sport);i.putExtra("EXTRA_GENDER",gender);startActivity(i);});}
    private void render(){ while(list.getChildCount()>1) list.removeViewAt(1); for(int i=0;i<teams.size();i++){ LinearLayout row=(LinearLayout)LayoutInflater.from(this).inflate(R.layout.item_standing,list,false); row.setTag(i); ((TextView)row.findViewById(R.id.rank)).setText(String.valueOf(i+1)); ((TextView)row.findViewById(R.id.team)).setText(teams.get(i)); int[] s=stats.get(i); ((TextView)row.findViewById(R.id.wins)).setText(String.valueOf(s[0])); ((TextView)row.findViewById(R.id.losses)).setText(String.valueOf(s[1])); ((TextView)row.findViewById(R.id.forfeits)).setText(String.valueOf(s[2])); ((TextView)row.findViewById(R.id.points)).setText(String.valueOf(s[3])); if(admin){ row.setOnClickListener(v->editTeam(row)); row.setOnLongClickListener(v->{v.startDragAndDrop(null,new View.DragShadowBuilder(v),v,0);return true;}); row.setOnDragListener(this::dropRow); } list.addView(row); } }
    private boolean dropRow(View target, DragEvent event){ if(event.getAction()!=DragEvent.ACTION_DROP)return true; View source=(View)event.getLocalState(); int from=list.indexOfChild(source)-1,to=list.indexOfChild(target)-1;if(from>=0&&to>=0&&from!=to){Collections.swap(teams,from,to);Collections.swap(stats,from,to);render();}return true; }
    private void editTeam(LinearLayout row){int index=list.indexOfChild(row)-1; LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(24,0,24,0);EditText name=new EditText(this);name.setHint("Team name");name.setText(teams.get(index));form.addView(name);EditText values=new EditText(this);values.setHint("Wins, Losses, Forfeits, Points");values.setInputType(InputType.TYPE_CLASS_NUMBER);int[] s=stats.get(index);values.setText(s[0]+", "+s[1]+", "+s[2]+", "+s[3]);form.addView(values);new AlertDialog.Builder(this).setTitle("Edit standing").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{teams.set(index,name.getText().toString().trim().isEmpty()?teams.get(index):name.getText().toString().trim());String[] parts=values.getText().toString().split(",");for(int i=0;i<4&&i<parts.length;i++)try{s[i]=Integer.parseInt(parts[i].trim());}catch(Exception ignored){}render();}).show();}
    private void addTeam(){teams.add("New Team");stats.add(new int[]{0,0,0,0});render();}
    private void removeTeam(){if(!teams.isEmpty()){teams.remove(teams.size()-1);stats.remove(stats.size()-1);render();}}
    private void saveStandings(){android.content.SharedPreferences p=standingsPrefs();android.content.SharedPreferences.Editor e=p.edit();e.putInt("count",teams.size());for(int i=0;i<teams.size();i++){e.putString("team"+i,teams.get(i));for(int j=0;j<4;j++)e.putInt("value"+i+"_"+j,stats.get(i)[j]);}e.apply();Toast.makeText(this,"Standings saved",Toast.LENGTH_SHORT).show();}
    private void restoreStandings(){android.content.SharedPreferences p=standingsPrefs();if(!p.contains("count"))return;teams.clear();stats.clear();int count=p.getInt("count",0);for(int i=0;i<count;i++){teams.add(p.getString("team"+i,"New Team"));stats.add(new int[]{p.getInt("value"+i+"_0",0),p.getInt("value"+i+"_1",0),p.getInt("value"+i+"_2",0),p.getInt("value"+i+"_3",0)});}}
    private android.content.SharedPreferences standingsPrefs(){return getSharedPreferences("standings_"+key(getIntent().getStringExtra("EXTRA_SPORT_NAME"))+"_"+key(getIntent().getStringExtra("EXTRA_GENDER"))+"_"+key(SeasonManager.active(this)),MODE_PRIVATE);}
    private String key(String value){return value==null?"General":value.replaceAll("[^A-Za-z0-9]","_");}
    @Override protected void onResume(){super.onResume(); if(findViewById(R.id.universityTeamAnalytics)!=null) openUniversityAnalytics();}
}
