package com.example.zenstate;

import android.util.ArrayMap;

import java.util.Map;

public class Streak {
    private String date;
    private long offTime;
    private long TotalDuration;
    private Map<String, Boolean> tasks;

    public Streak(){}

    public Streak(String date){
        this.date = date;
        this.tasks = new ArrayMap<>();
    }

    public String getDate() {
        return date;
    }

    public long getOffTime() {
        return offTime;
    }

    public void setOffTime(long offTime) {
        this.offTime = offTime;
    }

    public long getTotalDuration() {
        return TotalDuration;
    }

    public void setTotalDuration(long totalDuration) {
        TotalDuration = totalDuration;
    }

    public Map<String, Boolean> getTasks() {
        return tasks;
    }

    public void setTasks(Map<String, Boolean> tasks) {
        this.tasks = tasks;
    }

}
