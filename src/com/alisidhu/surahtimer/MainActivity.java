package com.alisidhu.surahtimer;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {
    private Store store;
    private TextView time, status;
    private Button toggle;
    private EditText link;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(80, 50, 80, 50);
        box.addView(label("Surah Timer", 30));
        time = label("", 56);
        box.addView(time);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.addView(step("Ghanta -", -1, 0));
        row.addView(step("Ghanta +", 1, 0));
        row.addView(step("Minute -", 0, -1));
        row.addView(step("Minute +", 0, 1));
        row.addView(step("Minute +10", 0, 10));
        box.addView(row);

        link = new EditText(this);
        link.setSingleLine(true);
        link.setTextSize(18);
        box.addView(link, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.addView(button("Link save karein", new View.OnClickListener() {
            @Override public void onClick(View v) { saveLink(link.getText().toString()); }
        }));
        toggle = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { store.setEnabled(!store.enabled()); render(); }
        });
        actions.addView(toggle);
        actions.addView(button("Abhi test karein", new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, PlayActivity.class)); }
        }));
        box.addView(actions);
        status = label("", 18);
        box.addView(status);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B3D2E);
        scroll.addView(box);
        setContentView(scroll);
        toggle.requestFocus();
        apply(getIntent());
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); apply(i); }
    @Override protected void onResume() { super.onResume(); store.schedule(); render(); }

    /** Lets adb set everything: --ei hour 20 --ei minute 0 --es link URL --ez enabled true */
    private void apply(Intent i) {
        int h = i.getIntExtra("hour", -1), m = i.getIntExtra("minute", -1);
        if (h >= 0 && h < 24 && m >= 0 && m < 60) {
            store.setTime(h, m);
            store.setEnabled(true);
        }
        if (i.hasExtra("enabled")) store.setEnabled(i.getBooleanExtra("enabled", true));
        if (i.hasExtra("link")) saveLink(i.getStringExtra("link"));
        i.replaceExtras((Bundle) null);
        render();
    }

    private void saveLink(String s) {
        if (Clock.videoId(s) == null) {
            Toast.makeText(this, "Ye YouTube video ka link nahi hai", Toast.LENGTH_LONG).show();
        } else {
            store.setLink(s.trim());
            Toast.makeText(this, "Link save ho gaya", Toast.LENGTH_SHORT).show();
        }
        render();
    }

    private void render() {
        time.setText(String.format(Locale.US, "%02d:%02d", store.hour(), store.minute()));
        link.setText(store.link());
        toggle.setText(store.enabled() ? "Timer: ON" : "Timer: OFF");
        SimpleDateFormat f = new SimpleDateFormat("EEE d MMM, HH:mm", Locale.US);
        long now = System.currentTimeMillis();
        String s = "TV ka time: " + f.format(new Date(now)) + " (" + TimeZone.getDefault().getID() + ")\n";
        s += store.enabled()
            ? "Agli dafa: " + f.format(new Date(Clock.next(now, store.hour(), store.minute(), TimeZone.getDefault())))
            : "Timer band hai";
        s += Settings.canDrawOverlays(this) ? "\nPermission: OK" : "\nPermission NAHI mili: adb se SYSTEM_ALERT_WINDOW allow karein";
        status.setText(s);
    }

    private TextView label(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(0xFFFFFFFF);
        t.setGravity(Gravity.CENTER); t.setPadding(0, 12, 0, 12);
        return t;
    }
    private Button button(String s, View.OnClickListener l) {
        Button x = new Button(this);
        x.setText(s); x.setAllCaps(false); x.setOnClickListener(l);
        return x;
    }
    private Button step(String s, final int dh, final int dm) {
        return button(s, new View.OnClickListener() {
            @Override public void onClick(View v) { store.setTime(store.hour() + dh, store.minute() + dm); render(); }
        });
    }
}
