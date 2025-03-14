package com.example.zenstate;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class ZenStatePreferences {

    private static final String PREF_NAME = "com.example.ZenState_Preferences";
    private static final String KEY_ZEN_DAYS = "zenDays";
    private static final String KEY_ZEN_START_TIME = "zenStartTime";
    private static final String KEY_ZEN_END_TIME = "zenEndTime";
    private static final String KEY_IS_NEW_USER = "isNewUser";

    private SharedPreferences sharedPref;

    public ZenStatePreferences(Context context) {
        sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveZenDays(Set<String> zenDays) {
        sharedPref.edit().putStringSet(KEY_ZEN_DAYS, zenDays).apply();
    }

    public Set<String> getZenDays() {
        return sharedPref.getStringSet(KEY_ZEN_DAYS, new HashSet<>());
    }

    public void saveZenTimes(String startTime, String endTime) {
        sharedPref.edit()
                .putString(KEY_ZEN_START_TIME, startTime)
                .putString(KEY_ZEN_END_TIME, endTime)
                .apply();

    }

    public String getZenStartTime(){
        return sharedPref.getString(KEY_ZEN_START_TIME, "");
    }

    public String getZenEndTime(){
        return  sharedPref.getString(KEY_ZEN_END_TIME, "");
    }

    public void changeUserStatus(){
        sharedPref.edit().putBoolean(KEY_IS_NEW_USER, false).apply();
    }

    public boolean getIsNewUser(){
        return sharedPref.getBoolean(KEY_IS_NEW_USER, true);
    }

    public void clearZenDataFromPref(){
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.remove(KEY_ZEN_DAYS);
        editor.remove(KEY_ZEN_START_TIME);
        editor.remove(KEY_ZEN_END_TIME);

        editor.apply();
    }
}
