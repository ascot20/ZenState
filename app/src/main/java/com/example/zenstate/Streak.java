package com.example.zenstate;

import android.util.ArrayMap;

import java.util.Map;

public class Streak {
    private String date;
    private int offTimeMinutes;
    private int TotalDuration;
    private Map<String, Boolean> tasks;

    public Streak(){}

    public Streak(String date){
        this.date = date;
        this.tasks = new ArrayMap<>();
    }

    public String getDate() {
        return date;
    }

    public int getOffTimeMinutes() {
        return offTimeMinutes;
    }

    public void setOffTimeMinutes(int offTimeMinutes) {
        this.offTimeMinutes = offTimeMinutes;
    }

    public int getTotalDuration() {
        return TotalDuration;
    }

    public void setTotalDuration(int totalDuration) {
        TotalDuration = totalDuration;
    }

    public Map<String, Boolean> getTasks() {
        return tasks;
    }

    public void setTasks(Map<String, Boolean> tasks) {
        this.tasks = tasks;
    }

}
