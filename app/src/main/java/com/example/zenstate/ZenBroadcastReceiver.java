package com.example.zenstate;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

public class ZenBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "ZenBroadcastReceiver";
    public static final String CHANNEL_ID = "ZenStateChannel";
    public static final int NOTIFICATION_ID = 1;
    public static final String ZEN_START_ACTION = "com.example.zenstate.ACTION_ZEN_START";
    public static final String ZEN_END_ACTION = "com.example.zenstate.ACTION_ZEN_END";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Broadcast Received: " + intent.getAction());

        if (intent.getAction().equals(ZEN_START_ACTION)) {
            enableZenState(context);
        } else if (intent.getAction().equals(ZEN_END_ACTION)) {
            disableZenState(context);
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    CHANNEL_ID, NotificationManager.IMPORTANCE_HIGH);

            channel.setDescription("Channel for ZenState notifications");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
