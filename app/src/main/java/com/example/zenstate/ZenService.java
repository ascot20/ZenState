package com.example.zenstate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

public class ZenService extends Service {

    private final String TAG = "ZenService";
    private AlarmManager alarmManager;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started in background");
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                scheduleZenSession();
            } else {
                Log.w(TAG, "SCHEDULE_EXACT_ALARM permission not granted");
                stopSelf();
            }
        } else {
            scheduleZenSession();
        }

        return START_STICKY;
    }

    private void scheduleZenSession() {
        ZenStatePreferences sharePref = new ZenStatePreferences(this);

        Set<String> zenDays = sharePref.getZenDays();
        String zenStartTime = sharePref.getZenStartTime();
        String zenEndTime = sharePref.getZenEndTime();

        if (zenDays.isEmpty() || zenStartTime.isEmpty() || zenEndTime.isEmpty()) {
            Log.w(TAG, "Zen Session not configured");
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm a", Locale.US);
        Date startTime;
        Date endTime;

        try {
            startTime = dateFormat.parse(zenStartTime);
            endTime = dateFormat.parse(zenEndTime);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing time", e);
            return;
        }

        Calendar startTimeCalendar = Calendar.getInstance();
        Calendar endTimeCalendar = Calendar.getInstance();

        if (startTime != null && endTime != null) {
            startTimeCalendar.setTime(startTime);
            endTimeCalendar.setTime(endTime);
        }

        for (String day : zenDays) {
            int dayOfWeek = getDayOfWeek(day);
            if (dayOfWeek != -1) {
                scheduleAlarm(dayOfWeek, startTimeCalendar.get(Calendar.HOUR_OF_DAY),
                        startTimeCalendar.get(Calendar.MINUTE),
                        ZenBroadcastReceiver.ZEN_START_ACTION);
                scheduleAlarm(dayOfWeek, endTimeCalendar.get(Calendar.HOUR_OF_DAY),
                        endTimeCalendar.get(Calendar.MINUTE),
                        ZenBroadcastReceiver.ZEN_END_ACTION);
            }
        }
    }

    private int getDayOfWeek(String day) {
        switch (day) {
            case "Sun":
                return Calendar.SUNDAY;
            case "Mon":
                return Calendar.MONDAY;
            case "Tue":
                return Calendar.TUESDAY;
            case "Wed":
                return Calendar.WEDNESDAY;
            case "Thu":
                return Calendar.THURSDAY;
            case "Fri":
                return Calendar.FRIDAY;
            case "Sat":
                return Calendar.SATURDAY;
            default:
                return -1;
        }
    }

    private void scheduleAlarm(int dayOfWeek, int hour, int minute, String action) {
        Intent intent = new Intent(this, ZenBroadcastReceiver.class);
        intent.setAction(action);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());

        calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        //if time has passed schedule for next week
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 7);
        }

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                pendingIntent);

        Log.d(TAG,
                "Alarm scheduled for " + action + " on " + dayOfWeek + " at " + hour + ":" + minute);

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
