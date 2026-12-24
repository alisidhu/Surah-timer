package com.alisidhu.surahtimer;

import java.util.TimeZone;

/** Runs on a plain JVM: ./build.sh test */
public class ClockTest {
    private static int failed = 0;

    private static void check(boolean ok, String name) {
        System.out.println((ok ? "ok   " : "FAIL ") + name);
        if (!ok) failed++;
    }

    public static void main(String[] args) {
        TimeZone z = TimeZone.getTimeZone("Asia/Karachi");
        long minute = 60000L;
        long n = Clock.today(1798095600000L, 12, 30, z);

        check(Clock.next(n, 20, 0, z) - n == (7 * 60 + 30) * minute, "later today");
        check(Clock.next(n, 12, 30, z) - n == 24 * 60 * minute, "exactly now moves to tomorrow");
        check(Clock.next(n, 5, 0, z) - n == (16 * 60 + 30) * minute, "earlier time is tomorrow");

        check(Clock.due(n + 5, n, 0), "due just after the slot");
        check(!Clock.due(n + 5, n, n), "not played twice");
        check(!Clock.due(n + 31 * minute, n, 0), "not after 30 minutes");
        check(!Clock.due(n - 1, n, 0), "not early");

        String id = "-mqciYVx0_A";
        String[] good = {
            "https://youtu.be/" + id,
            "https://youtu.be/" + id + "?si=abc",
            "https://www.youtube.com/watch?v=" + id + "&t=3",
            "https://www.youtube.com/watch?t=3&v=" + id,
        };
        for (String s : good) check(id.equals(Clock.videoId(s)), "accepts " + s);
        String[] bad = { "", "https://evil.com/youtu.be/" + id, "https://youtu.be/short", null };
        for (String s : bad) check(Clock.videoId(s) == null, "rejects " + s);

        if (failed > 0) System.exit(1);
    }
}
