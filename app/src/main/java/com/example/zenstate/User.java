package com.example.zenstate;

import android.util.ArrayMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class User {
    private String userID;
    private String username;
    private String email;
    private int startYear;
    private Map<String, List<Streak>> yearStreaks;

    public User(){}

    public User(String userID, String username, String email, int startYear){
        this.userID = userID;
        this.username = username;
        this.email = email;
        this.startYear = startYear;
        this.yearStreaks = new ArrayMap<>();
        this.yearStreaks.put(String.valueOf(startYear), Utils.initializeStreaksForYear(startYear));
    }


    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public int getStartYear() {
        return startYear;
    }

    public void setStartYear(int startYear) {
        this.startYear = startYear;
    }

    public Map<String, List<Streak>> getYearStreaks() {
        return yearStreaks;
    }

    public void setYearStreaks(Map<String, List<Streak>> yearStreaks) {
        this.yearStreaks = yearStreaks;
    }

    public String getUserID() {
        return userID;
    }
}
