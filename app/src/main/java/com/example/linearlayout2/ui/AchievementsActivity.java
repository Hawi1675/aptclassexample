package com.example.linearlayout2.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.linearlayout2.R;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AchievementsActivity extends AppCompatActivity {
    private final List<String[]> achievements = new ArrayList<>(Arrays.asList(new String[]{"Championship Trophy","State Varsity League 2024","2024"},new String[]{"MVP Athlete Award","Awarded to Marcus Carter","2024"},new String[]{"Regional Cup","Tri-State Conference","2023"}));
    private LinearLayout list; private boolean admin;
    @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.activity_achievements);list=findViewById(R.id.achievementsList);admin=FirebaseAuth.getInstance().getCurrentUser()!=null&&"wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail());restore();Button saveButton=new Button(this);saveButton.setText("Save");saveButton.setVisibility(admin?View.VISIBLE:View.GONE);((LinearLayout)findViewById(R.id.main)).addView(saveButton,1);saveButton.setOnClickListener(v->save());findViewById(R.id.addAchievement).setVisibility(admin?View.VISIBLE:View.GONE);findViewById(R.id.addAchievement).setOnClickListener(v->addAchievement());render();}
    private void render(){list.removeAllViews();for(int i=0;i<achievements.size();i++){View row=LayoutInflater.from(this).inflate(R.layout.item_achievement,list,false);String[] a=achievements.get(i);((TextView)row.findViewById(R.id.achievementTitle)).setText(a[0]);((TextView)row.findViewById(R.id.achievementSubtitle)).setText(a[1]);((TextView)row.findViewById(R.id.achievementYear)).setText(a[2]);TextView del=row.findViewById(R.id.deleteAchievement);del.setVisibility(admin?View.VISIBLE:View.GONE);final int index=i;del.setOnClickListener(v->{achievements.remove(index);save();render();});row.setOnClickListener(v->{if(admin) editAchievement(index);});list.addView(row);}}
    private void editAchievement(int index){String[] a=achievements.get(index);LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(24,0,24,0);EditText title=new EditText(this);title.setText(a[0]);form.addView(title);EditText details=new EditText(this);details.setText(a[1]);form.addView(details);EditText year=new EditText(this);year.setText(a[2]);form.addView(year);new AlertDialog.Builder(this).setTitle("Edit Achievement").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{achievements.set(index,new String[]{title.getText().toString(),details.getText().toString(),year.getText().toString()});save();render();}).show();}
    private void addAchievement(){LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(24,0,24,0);EditText title=new EditText(this);title.setHint("Achievement or trophy");form.addView(title);EditText details=new EditText(this);details.setHint("Description");form.addView(details);EditText year=new EditText(this);year.setHint("Year");form.addView(year);new AlertDialog.Builder(this).setTitle("Add Achievement").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Add",(d,w)->{achievements.add(new String[]{title.getText().toString(),details.getText().toString(),year.getText().toString()});save();render();}).show();}
    private String storageKey(){String sport=getIntent().getStringExtra("EXTRA_SPORT_NAME");String gender=getIntent().getStringExtra("EXTRA_GENDER");if(sport==null)sport="General";if(gender==null)gender="All";return "achievements_"+sport.replaceAll("[^A-Za-z0-9]","_")+"_"+gender.replaceAll("[^A-Za-z0-9]","_");}
    private void save(){android.content.SharedPreferences.Editor e=getSharedPreferences(storageKey(),MODE_PRIVATE).edit();e.putInt("count",achievements.size());for(int i=0;i<achievements.size();i++)for(int j=0;j<3;j++)e.putString(i+"_"+j,achievements.get(i)[j]);e.apply();Toast.makeText(this,"Achievements saved",Toast.LENGTH_SHORT).show();}
    private void restore(){android.content.SharedPreferences p=getSharedPreferences(storageKey(),MODE_PRIVATE);if(!p.contains("count"))return;achievements.clear();for(int i=0;i<p.getInt("count",0);i++)achievements.add(new String[]{p.getString(i+"_0","Achievement"),p.getString(i+"_1",""),p.getString(i+"_2","")});}
}
