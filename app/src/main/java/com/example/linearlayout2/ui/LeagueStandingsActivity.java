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

public class LeagueStandingsActivity extends AppCompatActivity {
    private final List<String> teams = new ArrayList<>(Arrays.asList("Harbor Lions", "Capital Falcons", "Rift Valley Titans", "Coastal United", "Nairobi Comets", "Lake Region FC"));
    private final List<int[]> stats = new ArrayList<>(Arrays.asList(new int[]{18,1,0,54},new int[]{15,4,0,45},new int[]{12,7,0,36},new int[]{9,10,0,27},new int[]{6,13,0,18},new int[]{3,16,0,9}));
    private LinearLayout list;
    private boolean admin;
@Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_university_standings);((TextView)findViewById(R.id.toolbar)).setText("League Standings");findViewById(R.id.universityTeamAnalytics).setVisibility(View.GONE);findViewById(R.id.universityPlayerAnalytics).setVisibility(View.GONE);list=findViewById(R.id.standingsList);admin=FirebaseAuth.getInstance().getCurrentUser()!=null&&"wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail());restore();findViewById(R.id.adminControls).setVisibility(admin?View.VISIBLE:View.GONE);findViewById(R.id.addTeam).setOnClickListener(v->add());findViewById(R.id.removeTeam).setOnClickListener(v->remove());findViewById(R.id.saveStandings).setOnClickListener(v->save());android.widget.Spinner type=findViewById(R.id.standingType);type.setSelection(0);type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(pos==1)open(UniversityStandingsActivity.class);}public void onNothingSelected(android.widget.AdapterView<?> p){}});render();}
    private void open(Class<?> c){android.content.Intent i=new android.content.Intent(this,c);i.putExtras(getIntent());startActivity(i);finish();}
    private void render(){while(list.getChildCount()>1)list.removeViewAt(1);for(int i=0;i<teams.size();i++){LinearLayout r=(LinearLayout)LayoutInflater.from(this).inflate(R.layout.item_standing,list,false);r.setTag(i);((TextView)r.findViewById(R.id.rank)).setText(String.valueOf(i+1));((TextView)r.findViewById(R.id.team)).setText(teams.get(i));int[] s=stats.get(i);((TextView)r.findViewById(R.id.wins)).setText(String.valueOf(s[0]));((TextView)r.findViewById(R.id.losses)).setText(String.valueOf(s[1]));((TextView)r.findViewById(R.id.forfeits)).setText(String.valueOf(s[2]));((TextView)r.findViewById(R.id.points)).setText(String.valueOf(s[3]));if(admin){r.setOnClickListener(v->edit(r));r.setOnLongClickListener(v->{v.startDragAndDrop(null,new View.DragShadowBuilder(v),v,0);return true;});r.setOnDragListener(this::drop);}list.addView(r);}}
    private boolean drop(View t,DragEvent e){if(e.getAction()!=DragEvent.ACTION_DROP)return true;View s=(View)e.getLocalState();int a=list.indexOfChild(s)-1,z=list.indexOfChild(t)-1;if(a>=0&&z>=0&&a!=z){Collections.swap(teams,a,z);Collections.swap(stats,a,z);render();}return true;}
    private void edit(LinearLayout r){int i=list.indexOfChild(r)-1;LinearLayout f=new LinearLayout(this);f.setOrientation(LinearLayout.VERTICAL);EditText n=new EditText(this);n.setText(teams.get(i));f.addView(n);EditText v=new EditText(this);v.setInputType(InputType.TYPE_CLASS_NUMBER);int[] s=stats.get(i);v.setText(s[0]+", "+s[1]+", "+s[2]+", "+s[3]);f.addView(v);new AlertDialog.Builder(this).setTitle("Edit league standing").setView(f).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{teams.set(i,n.getText().toString());String[] p=v.getText().toString().split(",");for(int j=0;j<4&&j<p.length;j++)try{s[j]=Integer.parseInt(p[j].trim());}catch(Exception ignored){}render();}).show();}
    private void add(){teams.add("New League Team");stats.add(new int[]{0,0,0,0});render();} private void remove(){if(!teams.isEmpty()){teams.remove(teams.size()-1);stats.remove(stats.size()-1);render();}}
    private void save(){android.content.SharedPreferences.Editor e=standingsPrefs().edit();e.putInt("count",teams.size());for(int i=0;i<teams.size();i++){e.putString("team"+i,teams.get(i));for(int j=0;j<4;j++)e.putInt("value"+i+"_"+j,stats.get(i)[j]);}e.apply();Toast.makeText(this,"League standings saved",Toast.LENGTH_SHORT).show();}
    private void restore(){android.content.SharedPreferences p=standingsPrefs();if(!p.contains("count"))return;teams.clear();stats.clear();for(int i=0;i<p.getInt("count",0);i++){teams.add(p.getString("team"+i,"New League Team"));stats.add(new int[]{p.getInt("value"+i+"_0",0),p.getInt("value"+i+"_1",0),p.getInt("value"+i+"_2",0),p.getInt("value"+i+"_3",0)});}}
    private android.content.SharedPreferences standingsPrefs(){return getSharedPreferences("league_standings_"+key(getIntent().getStringExtra("EXTRA_SPORT_NAME"))+"_"+key(getIntent().getStringExtra("EXTRA_GENDER"))+"_"+key(SeasonManager.active(this)),MODE_PRIVATE);}
    private String key(String value){return value==null?"General":value.replaceAll("[^A-Za-z0-9]","_");}
}
