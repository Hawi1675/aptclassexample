package com.example.linearlayout2.ui;
import android.content.Context;
public final class SeasonManager{private SeasonManager(){}private static final String PREF="season_settings";public static String active(Context c){return c.getSharedPreferences(PREF,0).getString("active","2026/2027");}public static void setActive(Context c,String season){c.getSharedPreferences(PREF,0).edit().putString("active",season).apply();}}
