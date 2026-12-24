package com.alisidhu.surahtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        // Bridges the gap until PlayActivity holds its own lock
        PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "surahtimer:alarm").acquire(30000);
        new Store(c).playIfDue();
    }
}
