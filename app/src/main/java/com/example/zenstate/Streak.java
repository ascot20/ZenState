package com.example.zenstate;

import java.time.LocalDate;
import java.util.HashMap;

public class Streak {
    private String date;
    private int offTimeMinutes;
    private int TotalDuration;
    private HashMap<String, Boolean> tasks;

    public Streak(){}

    public Streak(String date){
        this.date = date;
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

    public HashMap<String, Boolean> getTasks() {
        return tasks;
    }

    public void setTasks(HashMap<String, Boolean> tasks) {
        this.tasks = tasks;
    }
}
