package com.example.zenstate;

import android.os.Build;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Utils {

    public static List<Streak> initializeStreaksForYear(int year){
        List<Streak> streaks = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate startDate = LocalDate.of(year,1,1);
            int daysInYear = startDate.isLeapYear()? 366:365;

            for (int i = 0;i < daysInYear;i++){
                LocalDate currentDate = startDate.plusDays(i);
                streaks.add(new Streak(currentDate.toString()));
            }
        }
        return streaks;
    }
}
