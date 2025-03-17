package com.example.zenstate;

import android.os.SystemClock;
import android.util.Log;

public class ZenTimerManager {

    private static final String TAG = "ZenTimerManager";
    private static ZenTimerManager instance;

    private long awayStartTime = 0;
    private long totalAwayTime = 0;

    private ZenTimerManager() {
    }

    public static ZenTimerManager getInstance() {
        if (instance == null) {
            Log.d(TAG, "creating new instance");
            instance = new ZenTimerManager();
        }
        return instance;
    }

    public void onUserAway(){
        if(awayStartTime == 0){
            awayStartTime = SystemClock.elapsedRealtime();
            Log.d(TAG, "User away started at: " + awayStartTime);
        }
    }

    public void onUserReturn(){
        if(awayStartTime != 0){
            long currentTime = SystemClock.elapsedRealtime();
            long awayDuration = currentTime - awayStartTime;
            totalAwayTime += awayDuration;
            Log.d(TAG,
                    "User returned. Away duration: " + awayDuration + " ms. Total away time: "+ totalAwayTime + " ms");
            awayStartTime = 0;
        }
    }

    public long getTotalAwayTime(){
        return totalAwayTime;
    }

    public void resetZenTimer(){
        awayStartTime = 0;
        totalAwayTime = 0;
        Log.d(TAG, "Timer has been reset");
    }
}
