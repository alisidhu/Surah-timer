package com.alisidhu.surahtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class SystemReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        // After a power cut the TV can finish booting a little after the set time
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) new Store(c).playIfDue();
        else new Store(c).schedule();
    }
}
