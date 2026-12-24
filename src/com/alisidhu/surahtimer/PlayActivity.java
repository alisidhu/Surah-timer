package com.alisidhu.surahtimer;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.TextView;

/** Wakes the screen, waits for the network, then hands the video to YouTube. */
public class PlayActivity extends Activity {
    private static final long MIN_WAIT_MS = 12000;
    private static final long MAX_WAIT_MS = 5 * 60 * 1000L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock lock;
    private TextView text;
    private long started;
    private boolean urdu;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long waited = SystemClock.elapsedRealtime() - started;
            if (waited >= MIN_WAIT_MS && (online() || waited >= MAX_WAIT_MS)) { play(); return; }
            long left = (MIN_WAIT_MS - waited) / 1000 + 1;
            text.setText((waited < MIN_WAIT_MS
                ? (urdu ? "تلاوت " + left + " سیکنڈ میں شروع ہوگی" : "Recitation starts in " + left + " seconds")
                : (urdu ? "انٹرنیٹ کا انتظار..." : "Waiting for the internet..."))
                + "\n\n" + (urdu ? "روکنے کے لیے Back دبائیں" : "Press Back to cancel"));
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        urdu = new Store(this).urdu();
        text = new TextView(this);
        text.setTextSize(32);
        text.setTextColor(0xFFFFFFFF);
        text.setBackgroundColor(0xFF0B3D2E);
        text.setGravity(Gravity.CENTER);
        setContentView(text);
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        lock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK
            | PowerManager.ACQUIRE_CAUSES_WAKEUP, "surahtimer:play");
        lock.acquire(MAX_WAIT_MS + 60000);
        started = SystemClock.elapsedRealtime();
        handler.post(tick);
    }

    private boolean online() {
        NetworkInfo n = ((ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        return n != null && n.isConnected();
    }

    private void play() {
        Intent v = new Intent(Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/watch?v=" + Clock.videoId(new Store(this).link())));
        v.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(new Intent(v).setPackage("com.google.android.youtube.tv"));
        } catch (ActivityNotFoundException e) {
            try { startActivity(v); }
            catch (ActivityNotFoundException none) { text.setText(urdu ? "یوٹیوب ایپ نہیں ملی" : "YouTube is not installed"); return; }
        }
        nudge(getApplicationContext(), 8000);
        nudge(getApplicationContext(), 20000);
        finish();
    }

    /** YouTube can reopen a video that was left paused, so press Play when nothing is heard. */
    private static void nudge(final Context app, long delay) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                AudioManager audio = (AudioManager) app.getSystemService(AUDIO_SERVICE);
                if (audio.isMusicActive()) return;
                audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY));
                audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY));
            }
        }, delay);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(tick);
        if (lock != null && lock.isHeld()) lock.release();
        super.onDestroy();
    }
}
