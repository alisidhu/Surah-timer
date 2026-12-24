package com.alisidhu.surahtimer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.TimeZone;

final class Store {
    static final String DEFAULT_LINK = "https://youtu.be/-mqciYVx0_A";
    private final Context context;
    private final SharedPreferences prefs;

    Store(Context c) {
        context = c.getApplicationContext();
        prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    boolean enabled() { return prefs.getBoolean("enabled", false); }
    int hour() { return prefs.getInt("hour", 20); }
    int minute() { return prefs.getInt("minute", 0); }
    String link() { return prefs.getString("link", DEFAULT_LINK); }

    void setTime(int h, int m) {
        prefs.edit().putInt("hour", (h + 24) % 24).putInt("minute", (m + 60) % 60).commit();
        schedule();
    }
    void setEnabled(boolean on) { prefs.edit().putBoolean("enabled", on).commit(); schedule(); }
    void setLink(String link) { prefs.edit().putString("link", link).commit(); }

    int minuteOfDay() { return hour() * 60 + minute(); }

    /** The TV's own timer has to be set by hand, so remember which time it was set for. */
    boolean tvTimerDone() { return prefs.getInt("tvTimerFor", -1) == minuteOfDay(); }
    void setTvTimerDone(boolean done) { prefs.edit().putInt("tvTimerFor", done ? minuteOfDay() : -1).commit(); }

    boolean urdu() {
        return prefs.getBoolean("urdu", "ur".equals(java.util.Locale.getDefault().getLanguage()));
    }
    void setUrdu(boolean on) { prefs.edit().putBoolean("urdu", on).commit(); }

    /** Before Android 10 an app may open a screen by itself without any permission. */
    boolean canOpenByItself() {
        return android.os.Build.VERSION.SDK_INT < 29 || android.provider.Settings.canDrawOverlays(context);
    }

    void schedule() {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent fire = PendingIntent.getBroadcast(context, 1,
            new Intent(context, AlarmReceiver.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(fire);
        if (!enabled()) return;
        PendingIntent show = PendingIntent.getActivity(context, 2,
            new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        long at = Clock.next(System.currentTimeMillis(), hour(), minute(), TimeZone.getDefault());
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), fire);
    }

    /** Plays when today's slot has just passed, then books the next one. */
    void playIfDue() {
        long now = System.currentTimeMillis();
        long slot = Clock.today(now, hour(), minute(), TimeZone.getDefault());
        // Just after midnight, the slot that is due can belong to yesterday
        if (slot > now) slot -= 24 * 60 * 60 * 1000L;
        if (enabled() && Clock.due(now, slot, prefs.getLong("lastSlot", 0))) {
            prefs.edit().putLong("lastSlot", slot).commit();
            context.startActivity(new Intent(context, PlayActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        schedule();
    }
}
