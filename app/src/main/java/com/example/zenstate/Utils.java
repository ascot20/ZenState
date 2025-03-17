package com.example.zenstate;


import android.icu.util.Calendar;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Utils {

    private static final String TAG = "Utils";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);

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

    public static long timeToMillis(String time) {
        try{
            Date date = timeFormat.parse(time);
            if(date != null){
                return date.getTime();
            }else {
                Log.e(TAG, "timeToMillis returned null for " + time);
                return 0;
            }
        } catch (ParseException e){
            Log.e(TAG, "timeToMillis parsing error", e);
            return 0;
        }
    }

    public static String millisToTime(long millis) {
        if(millis == 0){
            return "";
        }
        return timeFormat.format(new Date(millis));
    }

    public static Calendar getCalendarForTime(int dayOfWeek, long timeInMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeInMillis);

        Calendar currentCalendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);
        calendar.set(Calendar.YEAR, currentCalendar.get(Calendar.YEAR));
        calendar.set(Calendar.MONTH, currentCalendar.get(Calendar.MONTH));
        calendar.set(Calendar.DAY_OF_MONTH, currentCalendar.get(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // If the time has already passed today, schedule for next week
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 7);
            Log.d(TAG, "Scheduling for next week");
        }
        return calendar;
    }
}
