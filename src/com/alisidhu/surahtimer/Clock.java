package com.alisidhu.surahtimer;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/** Pure time and link logic, no Android types, so it can be tested on a desktop JVM. */
final class Clock {
    static final long CATCH_UP_MS = 30 * 60 * 1000L;

    static final int TV_LEAD_MINUTES = 3;

    private Clock() {}

    static long today(long now, int hour, int minute, TimeZone zone) {
        Calendar c = Calendar.getInstance(zone);
        c.setTimeInMillis(now);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    static long next(long now, int hour, int minute, TimeZone zone) {
        long t = today(now, hour, minute, zone);
        if (t > now) return t;
        Calendar c = Calendar.getInstance(zone);
        c.setTimeInMillis(t);
        c.add(Calendar.DAY_OF_MONTH, 1);
        return c.getTimeInMillis();
    }

    /** True when a slot has just passed and has not been played: late alarm or TV booted late. */
    static boolean due(long now, long slot, long lastPlayedSlot) {
        return now >= slot && now - slot <= CATCH_UP_MS && lastPlayedSlot != slot;
    }

    /** Minutes of the day at which the TV should turn itself on. */
    static int tvOnMinute(int hour, int minute) {
        return (hour * 60 + minute - TV_LEAD_MINUTES + 24 * 60) % (24 * 60);
    }

    static String clock12(int minuteOfDay) {
        int h = minuteOfDay / 60, m = minuteOfDay % 60;
        return String.format(Locale.US, "%d:%02d %s", h % 12 == 0 ? 12 : h % 12, m, h < 12 ? "AM" : "PM");
    }

    static String clock24(int minuteOfDay) {
        return String.format(Locale.US, "%02d:%02d", minuteOfDay / 60, minuteOfDay % 60);
    }

    /** Moves to the next or previous multiple of five, staying within the hour. */
    static int stepFive(int minute, int direction) {
        int next = direction > 0 ? (minute / 5 + 1) * 5 : ((minute + 4) / 5 - 1) * 5;
        return (next + 60) % 60;
    }

    /** Returns the 11 character video id, or null if the text is not a YouTube link. */
    static String videoId(String link) {
        if (link == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
            "^https?://(?:(?:www\\.|m\\.)?youtube\\.com/(?:watch\\?(?:[^#]*&)?v=|live/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})(?:[?&#/].*)?$")
            .matcher(link.trim());
        return m.matches() ? m.group(1) : null;
    }
}
