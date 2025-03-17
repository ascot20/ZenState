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

    private void saveZenTimesMillis(long startTimeMillis, long endTimeMillis){
        sharedPref.edit()
                .putLong(KEY_ZEN_START_TIME, startTimeMillis)
                .putLong(KEY_ZEN_END_TIME, endTimeMillis)
                .apply();
    }

    public void saveZenTimes(String startTime, String endTime) {
        long startTimeMillis = Utils.timeToMillis(startTime);
        long endTimeMillis = Utils.timeToMillis(endTime);
        this.saveZenTimesMillis(startTimeMillis,endTimeMillis);

    }

    public String getZenStartTime(){
        return Utils.millisToTime(this.getZenStartTimeMillis());
    }

    public String getZenEndTime(){
        return  Utils.millisToTime(this.getZenEndTimeMillis());
    }

    public long getZenStartTimeMillis(){
        return sharedPref.getLong(KEY_ZEN_START_TIME, 0);
    }

    public long getZenEndTimeMillis(){
        return sharedPref.getLong(KEY_ZEN_END_TIME, 0);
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
