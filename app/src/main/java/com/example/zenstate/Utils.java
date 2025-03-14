package com.example.zenstate;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Utils {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static List<Streak> initializeStreaksForYear(int year) {
        List<Streak> streaks = new ArrayList<>();

        LocalDate startDate = LocalDate.of(year, 1, 1);
        int daysInYear = startDate.isLeapYear() ? 366 : 365;

        for (int i = 0; i < daysInYear; i++) {
            LocalDate currentDate = startDate.plusDays(i);
            String formattedDate = currentDate.format(DATE_FORMAT);
            streaks.add(new Streak(formattedDate));
        }
        return streaks;
    }

}
