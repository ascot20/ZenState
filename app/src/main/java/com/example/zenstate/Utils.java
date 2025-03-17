package com.example.zenstate;


import android.content.Context;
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
    private static final int YEAR_INDEX = 2;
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

    public static void updateStreak(long totalAwayTime, Context context){
        AuthHelper authHelper = AuthHelper.getInstance();
        DatabaseHelper databaseHelper = DatabaseHelper.getInstance();
        String userId = authHelper.getCurrentUserId();

        if (userId == null){
            Log.w(TAG, "No authenticated user found");
            return;
        }

        authHelper.loadUserFromDB(new DatabaseCallback() {
            @Override
            public void onSuccess(User user) {
                String todayDate = LocalDate.now().format(DATE_FORMAT);
                String year = todayDate.split("/")[YEAR_INDEX];
                List<Streak> streaks = user.getYearStreaks().get(year);

                Streak todayStreak = null;

                for (Streak streak : streaks) {
                    if (streak.getDate().equals(todayDate)) {
                        todayStreak = streak;
                        break;
                    }
                }

                ZenStatePreferences sharePrefs = new ZenStatePreferences(context);
                long sessionDuration = sharePrefs.getZenEndTimeMillis() - sharePrefs.getZenStartTimeMillis();

                todayStreak.setTotalDuration(sessionDuration);
                todayStreak.setOffTime(totalAwayTime);

                databaseHelper.saveUserToDB(user);
            }

            @Override
            public void onFailure(Exception e) {

            }
        });
    }
}
