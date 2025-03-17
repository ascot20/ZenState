package com.example.zenstate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.icu.util.Calendar;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.Set;

public class ZenService extends Service {

    private final String TAG = "ZenService";
    private AlarmManager alarmManager;
    private ZenBroadcastReceiver zenBroadcastReceiver;

    @Override
    public void onCreate() {
        super.onCreate();

        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Intent.ACTION_SCREEN_OFF);
        intentFilter.addAction(Intent.ACTION_USER_PRESENT);
        zenBroadcastReceiver = new ZenBroadcastReceiver();
        registerReceiver(zenBroadcastReceiver, intentFilter);
    }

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

    public void scheduleZenSession() {
        ZenStatePreferences sharePref = new ZenStatePreferences(this);

        Set<String> zenDays = sharePref.getZenDays();
        long zenStartTimeMillis = sharePref.getZenStartTimeMillis();
        long zenEndTimeMillis = sharePref.getZenEndTimeMillis();

        if (zenDays.isEmpty() || zenStartTimeMillis == 0 || zenEndTimeMillis == 0) {
            Log.w(TAG, "Zen Session not configured");
            return;
        }

        for (String day : zenDays) {
            int dayOfWeek = getDayOfWeek(day);
            if (dayOfWeek != -1) {
                scheduleAlarm(dayOfWeek, zenStartTimeMillis, ZenBroadcastReceiver.ZEN_START_ACTION);

                scheduleAlarm(dayOfWeek, zenEndTimeMillis, ZenBroadcastReceiver.ZEN_END_ACTION);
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

    private void scheduleAlarm(int dayOfWeek, long timeInMillis, String action) {
        Intent intent = new Intent(this, ZenBroadcastReceiver.class);
        intent.setAction(action);
        int requestCode = dayOfWeek + action.hashCode();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Utils.getCalendarForTime(dayOfWeek, timeInMillis);

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                pendingIntent);

        Log.d(TAG,
                "Alarm scheduled for " + action + " on " + calendar.get(Calendar.DAY_OF_WEEK) +
                        " at " + calendar.get(Calendar.HOUR_OF_DAY) +
                        ":" + calendar.get(Calendar.MINUTE));

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if(zenBroadcastReceiver != null){
            unregisterReceiver(zenBroadcastReceiver);
            zenBroadcastReceiver = null;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
