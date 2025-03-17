package com.example.zenstate;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.Objects;

public class ZenBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "ZenBroadcastReceiver";
    public static final String CHANNEL_ID = "ZenStateChannel";
    public static final int NOTIFICATION_ID = 1;
    public static final String ZEN_START_ACTION = "com.example.zenstate.ACTION_ZEN_START";
    public static final String ZEN_END_ACTION = "com.example.zenstate.ACTION_ZEN_END";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Broadcast Received: " + intent.getAction());

        if (Objects.equals(intent.getAction(), ZEN_START_ACTION)) {
            ZenTimerManager.getInstance().resetZenTimer();
            enableZenState(context);
        } else if (Objects.equals(intent.getAction(), ZEN_END_ACTION)) {
            disableZenState(context);
            ZenTimerManager.getInstance().onUserReturn();
            long totalAwayTime = ZenTimerManager.getInstance().getTotalAwayTime();
            Utils.updateStreak(totalAwayTime, context);
            Log.d(TAG,"Total away time after session ended: " + totalAwayTime);
        } else if (Objects.equals(intent.getAction(), Intent.ACTION_USER_PRESENT)) {
            ZenTimerManager.getInstance().onUserReturn();
        } else if (Objects.equals(intent.getAction(), Intent.ACTION_SCREEN_OFF)) {
            ZenTimerManager.getInstance().onUserAway();
        }
    }

    private void enableZenState(Context context) {
        Log.d(TAG, "Enabling Zen State");

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        sendZenNotification(context, "Zen State Active", "Zen session started. Get productive!");
        audioManager.setRingerMode(AudioManager.RINGER_MODE_SILENT);


    }

    private void disableZenState(Context context) {
        Log.d(TAG, "Disabling Zen State");
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        audioManager.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        sendZenNotification(context, "Zen State Deactivated", "Your zen session is over.");

    }


    private void sendZenNotification(Context context, String title, String text) {
        Log.d(TAG, "Sending Zen Notification");

        createNotificationChannel(context);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context,
                CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(R.mipmap.zen_logo)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(Notification.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true);

        Notification notification = builder.build();
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(NOTIFICATION_ID, notification);
    }

    private void createNotificationChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                CHANNEL_ID, NotificationManager.IMPORTANCE_HIGH);

        channel.setDescription("Channel for ZenState notifications");
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

        NotificationManager notificationManager =
                context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(channel);
    }
}
