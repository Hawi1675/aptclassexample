package com.example.linearlayout2.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.example.linearlayout2.R;

/** A 32-team bracket whose slots are independently editable by the administrator. */
public class EliminationBracketView extends LinearLayout {
    private final Context context;
    private final String storageKey;
    private final boolean editable;
    private final android.content.SharedPreferences prefs;
    private final java.util.ArrayList<EditText> slots = new java.util.ArrayList<>();
    private int matchNumber;

    public EliminationBracketView(Context c, String competition, String sport, String gender, boolean canEdit) {
        super(c); context = c; editable = canEdit;
        storageKey = "bracket_" + competition + "_" + safe(sport) + "_" + safe(gender);
        prefs = c.getSharedPreferences("elimination_brackets", Context.MODE_PRIVATE);
        setOrientation(HORIZONTAL); setBackgroundColor(Color.TRANSPARENT);
        build();
    }
    private String safe(String s) { return s == null ? "General" : s.replaceAll("[^A-Za-z0-9]", "_"); }
    private void build() {
        String[] rounds = {"Round of 32", "Round of 16", "Quarter-finals", "Semi-finals", "Final"};
        int[] matches = {16,8,4,2,1};
        for (int r=0;r<rounds.length;r++) {
            LinearLayout column = new LinearLayout(context); column.setOrientation(VERTICAL); column.setGravity(Gravity.CENTER);
            TextView title = label(rounds[r], true); column.addView(title, new LayoutParams(220, 56));
            for (int m=0;m<matches[r];m++) {
                LinearLayout match = new LinearLayout(context); match.setOrientation(VERTICAL); match.setPadding(4, 4, 4, 4);
                final int currentMatch = matchNumber++;
                if (r == 0) { addSlot(match, r*32 + m*2); addSlot(match, r*32 + m*2 + 1); }
                else { addSlot(match, 32 + r*16 + m); }
                match.setOnClickListener(v -> editMatch(match, currentMatch));
                match.setMinimumHeight(82); column.addView(match, new LayoutParams(220, 0, 1));
            }
            addView(column, new LayoutParams(220, 980));
            if (r < rounds.length-1) { TextView arrow=label("→", false); addView(arrow,new LayoutParams(42,980)); }
        }
    }
    private TextView label(String text, boolean bold) { TextView v=new TextView(context); v.setText(text); v.setTextColor(context.getResources().getColor(R.color.dark_text)); v.setGravity(Gravity.CENTER); v.setTextSize(bold?15:28); if(bold)v.setTypeface(null,1); return v; }
    private void addSlot(LinearLayout parent, int index) {
        EditText e=new EditText(context); e.setSingleLine(true); e.setTextSize(14); e.setHint("Team"); e.setPadding(12,0,12,0);
        e.setText(prefs.getString(storageKey+"_"+index, "")); e.setEnabled(editable); e.setBackgroundResource(R.drawable.application_field_bg);
        if (editable) e.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){} public void onTextChanged(CharSequence s,int a,int b,int c){prefs.edit().putString(storageKey+"_"+index,s.toString().trim()).apply();} public void afterTextChanged(android.text.Editable x){}});
        parent.addView(e,new LayoutParams(-1,42)); slots.add(e);
    }
    public void save() { if(!editable)return; android.content.SharedPreferences.Editor e=prefs.edit(); for(int i=0;i<slots.size();i++)e.putString(storageKey+"_"+i,slots.get(i).getText().toString().trim()); e.apply(); }

    private void editMatch(LinearLayout match, int number) {
        boolean completed=prefs.getBoolean(storageKey+"_match_"+number+"_completed",false);
        if(completed&&!editable){android.widget.Toast.makeText(context,"Completed matches can only be edited by an admin",android.widget.Toast.LENGTH_SHORT).show();return;}
        LinearLayout form=new LinearLayout(context);form.setOrientation(VERTICAL);form.setPadding(24,0,24,0);EditText home=new EditText(context);home.setHint("Home score");home.setInputType(2);home.setText(prefs.getString(storageKey+"_match_"+number+"_home",""));form.addView(home);EditText away=new EditText(context);away.setHint("Away score");away.setInputType(2);away.setText(prefs.getString(storageKey+"_match_"+number+"_away",""));form.addView(away);
        new android.app.AlertDialog.Builder(context).setTitle("Match "+(number+1)).setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->prefs.edit().putString(storageKey+"_match_"+number+"_home",home.getText().toString()).putString(storageKey+"_match_"+number+"_away",away.getText().toString()).putBoolean(storageKey+"_match_"+number+"_completed",true).apply()).show();
    }
    public void reset(){if(!editable)return;prefs.edit().clear().apply();removeAllViews();slots.clear();matchNumber=0;build();}
    public String exportText(){StringBuilder out=new StringBuilder("Elimination bracket\n");for(int i=0;i<matchNumber;i++)out.append("Match ").append(i+1).append(": ").append(prefs.getString(storageKey+"_match_"+i+"_home","-")).append(" - ").append(prefs.getString(storageKey+"_match_"+i+"_away","-")).append('\n');return out.toString();}
}
