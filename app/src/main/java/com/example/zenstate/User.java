package com.example.zenstate;

import java.util.Map;

public class User {
    private String username;
    private String email;
    private int startYear;
    private int zenTimeStart;
    private int zenTimeEnd;
    private Map<String, Streak> yearStreaks;

    public User(){}

    public User(String username, String email, int startYear){
        this.username = username;
        this.email = email;
        this.startYear = startYear;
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

    public int getZenTimeStart() {
        return zenTimeStart;
    }

    public void setZenTimeStart(int zenTimeStart) {
        this.zenTimeStart = zenTimeStart;
    }

    public int getZenTimeEnd() {
        return zenTimeEnd;
    }

    public void setZenTimeEnd(int zenTimeEnd) {
        this.zenTimeEnd = zenTimeEnd;
    }

    public Map<String, Streak> getYearStreaks() {
        return yearStreaks;
    }

    public void setYearStreaks(Map<String, Streak> yearStreaks) {
        this.yearStreaks = yearStreaks;
    }
}
