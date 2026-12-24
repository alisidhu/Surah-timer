package com.alisidhu.surahtimer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.content.res.ColorStateList;
import android.net.Uri;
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

/** One screen with four steps. Every step shows a tick when it is done. */
public class MainActivity extends Activity {
    private static final int GREEN = 0xFF0B3D2E, CARD = 0xFF14533F, LIGHT = 0xFF1F6E55;
    private static final int WHITE = 0xFFFFFFFF, SOFT = 0xFFCFE5DC, YELLOW = 0xFFFFD166;

    private static final String[][] SURAHS = {
        // English, Urdu, video
        { "Al-Baqarah", "البقرۃ", Store.DEFAULT_LINK },
        { "Ya-Sin", "یٰسٓ", "https://youtu.be/z-W_NfyAP3Q" },
        { "Ar-Rahman", "الرحمٰن", "https://youtu.be/TP4xqWzrn6s" },
        { "Al-Mulk", "الملک", "https://youtu.be/pCntKTOTV64" },
    };

    private Store store;
    private boolean urdu;
    private TextView banner, time, tickSurah, tickOpen, tickTv, openText, tvText;
    private Button openButton, tvDone, toggle, own;
    private final Button[] surahButtons = new Button[SURAHS.length];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        apply(getIntent());
        build();
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); apply(i); render(); }
    @Override protected void onResume() { super.onResume(); store.schedule(); render(); }

    private String t(String en, String ur) { return urdu ? ur : en; }

    private void build() {
        urdu = store.urdu();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(48), dp(20), dp(48), dp(20));
        root.setLayoutDirection(urdu ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        LinearLayout top = row();
        TextView title = text(t("Surah Timer", "سورۃ ٹائمر"), 26, WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(button(urdu ? "English" : "اردو", new View.OnClickListener() {
            @Override public void onClick(View v) { store.setUrdu(!urdu); build(); render(); }
        }));
        root.addView(top);

        banner = text("", 18, WHITE);
        banner.setPadding(dp(16), dp(8), dp(16), dp(8));
        banner.setBackground(shape(CARD));
        root.addView(banner, card());

        LinearLayout r1 = step("1", t("Time", "وقت"), null);
        tick((TextView) r1.getChildAt(0), true);
        LinearLayout clock = row();
        clock.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        clock.addView(button(t("- hour", "- گھنٹہ"), shift(-1, 0)));
        clock.addView(button(t("+ hour", "+ گھنٹہ"), shift(1, 0)));
        time = text("", 30, WHITE);
        time.setTypeface(Typeface.DEFAULT_BOLD);
        time.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        clock.addView(time, new LinearLayout.LayoutParams(dp(180), -2));
        clock.addView(button(t("- min", "- منٹ"), shift(0, -1)));
        clock.addView(button(t("+ min", "+ منٹ"), shift(0, 1)));
        r1.addView(clock);
        root.addView(r1, card());

        LinearLayout r2 = step("2", t("Surah", "سورۃ"), null);
        tickSurah = (TextView) r2.getChildAt(0);
        for (int i = 0; i < SURAHS.length; i++) {
            final String link = SURAHS[i][2];
            surahButtons[i] = button(t(SURAHS[i][0], SURAHS[i][1]), new View.OnClickListener() {
                @Override public void onClick(View v) { store.setLink(link); render(); }
            });
            r2.addView(surahButtons[i]);
        }
        own = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { askLink(); }
        });
        r2.addView(own);
        root.addView(r2, card());

        openText = text("", 15, SOFT);
        LinearLayout r3 = step("3", t("Permission", "اجازت"), openText);
        tickOpen = (TextView) r3.getChildAt(0);
        openButton = button(t("Allow", "اجازت دیں"), new View.OnClickListener() {
            @Override public void onClick(View v) { openPermission(); }
        });
        r3.addView(openButton);
        root.addView(r3, card());

        tvText = text("", 15, SOFT);
        LinearLayout r4 = step("4", t("TV timer", "ٹی وی ٹائمر"), tvText);
        tickTv = (TextView) r4.getChildAt(0);
        r4.addView(button(t("Open settings", "سیٹنگز کھولیں"), new View.OnClickListener() {
            @Override public void onClick(View v) { open(new Intent(Settings.ACTION_SETTINGS)); }
        }));
        tvDone = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { store.setTvTimerDone(!store.tvTimerDone()); render(); }
        });
        r4.addView(tvDone);
        root.addView(r4, card());

        LinearLayout bottom = row();
        bottom.setGravity(Gravity.CENTER);
        toggle = button("", new View.OnClickListener() {
            @Override public void onClick(View v) { store.setEnabled(!store.enabled()); render(); }
        });
        bottom.addView(toggle);
        bottom.addView(button(t("Test now", "ابھی چلا کر دیکھیں"), new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, PlayActivity.class)); }
        }));
        root.addView(bottom);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(GREEN);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);
        toggle.requestFocus();
    }

    private void render() {
        time.setText(Clock.clock12(store.minuteOfDay()));

        String id = Clock.videoId(store.link());
        boolean preset = false;
        for (int i = 0; i < SURAHS.length; i++) {
            boolean on = Clock.videoId(SURAHS[i][2]).equals(id);
            preset |= on;
            surahButtons[i].setText((on ? "✓ " : "") + t(SURAHS[i][0], SURAHS[i][1]));
        }
        own.setText((preset ? "" : "✓ ") + t("Other link", "اپنا لنک"));
        tick(tickSurah, true);

        boolean open = store.canOpenByItself();
        tick(tickOpen, open);
        openButton.setVisibility(open ? View.GONE : View.VISIBLE);
        openText.setText(open
            ? t("Done. The app can start by itself.", "ہو گیا۔ ایپ خود چل سکتی ہے۔")
            : t("Press Allow, choose Surah Timer and turn it on.", "بٹن دبائیں، Surah Timer چنیں اور اسے آن کریں۔"));

        int on = Clock.tvOnMinute(store.hour(), store.minute());
        String at = Clock.clock12(on) + " (" + Clock.clock24(on) + ")";
        boolean tv = store.tvTimerDone();
        tick(tickTv, tv);
        tvText.setText(t("In TV settings open Device Preferences, then Timer. Set Power On Timer to Daily, " + at + ".",
            "ٹی وی کی سیٹنگز میں Device Preferences پھر Timer کھولیں۔ Power On Timer کو Daily اور \u2066" + at + "\u2069 پر رکھیں۔"));
        tvDone.setText(tv ? t("✓ Done", "✓ ہو گیا") : t("I have set it", "میں نے لگا دیا"));

        toggle.setText(store.enabled() ? t("Timer is ON", "ٹائمر آن ہے") : t("Turn timer ON", "ٹائمر آن کریں"));

        String left = "";
        if (!open) left += t("\n• Step 3: permission", "\n• نمبر 3: اجازت");
        if (!tv) left += t("\n• Step 4: TV timer", "\n• نمبر 4: ٹی وی ٹائمر");
        if (!store.enabled()) left += t("\n• Turn the timer on below", "\n• نیچے ٹائمر آن کریں");
        String when = Clock.clock12(store.minuteOfDay());
        banner.setTextColor(left.isEmpty() ? WHITE : YELLOW);
        banner.setText(left.isEmpty()
            ? t("✓ All set. It will play every day at " + when + ".", "✓ سب تیار ہے۔ روزانہ \u2066" + when + "\u2069 پر چلے گی۔")
            : t("Still to do:", "یہ باقی ہے:") + left);
    }

    private void openPermission() {
        Uri me = Uri.parse("package:" + getPackageName());
        if (open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, me))) return;
        if (open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))) return;
        new AlertDialog.Builder(this)
            .setMessage(t("This TV hides the setting. It has to be allowed once from a computer or phone. See github.com/alisidhu/surah-timer",
                "اس ٹی وی میں یہ سیٹنگ چھپی ہوئی ہے۔ ایک بار کمپیوٹر یا فون سے اجازت دینی ہوگی۔ دیکھیں github.com/alisidhu/surah-timer"))
            .setPositiveButton("OK", null).show();
    }

    private boolean open(Intent i) {
        try { startActivity(i); return true; }
        catch (ActivityNotFoundException | SecurityException e) { return false; }
    }

    private void askLink() {
        final EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setText(store.link());
        new AlertDialog.Builder(this)
            .setTitle(t("YouTube video link", "یوٹیوب ویڈیو کا لنک"))
            .setView(field)
            .setPositiveButton(t("Save", "محفوظ کریں"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { saveLink(field.getText().toString()); render(); }
            })
            .setNegativeButton(t("Cancel", "منسوخ"), null).show();
    }

    private void saveLink(String s) {
        if (Clock.videoId(s) == null) {
            Toast.makeText(this, store.urdu() ? "یہ یوٹیوب ویڈیو کا لنک نہیں ہے" : "This is not a YouTube video link", Toast.LENGTH_LONG).show();
        } else {
            store.setLink(s.trim());
        }
    }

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
    }

    private View.OnClickListener shift(final int hours, final int fives) {
        return new View.OnClickListener() {
            @Override public void onClick(View v) {
                int m = store.minute();
                store.setTime(store.hour() + hours, fives == 0 ? m : Clock.stepFive(m, fives));
                render();
            }
        };
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void tick(TextView v, boolean done) {
        v.setText(done ? "✓" : (String) v.getTag());
        v.setTextColor(done ? WHITE : YELLOW);
    }

    /** Number or tick, then the name with an optional explanation. Controls are added after. */
    private LinearLayout step(String number, String name, TextView detail) {
        LinearLayout r = row();
        r.setPadding(dp(14), dp(8), dp(14), dp(8));
        r.setBackground(shape(CARD));
        TextView n = text(number, 22, YELLOW);
        n.setTag(number);
        n.setTypeface(Typeface.DEFAULT_BOLD);
        r.addView(n, new LinearLayout.LayoutParams(dp(34), -2));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(text(name, 18, WHITE));
        if (detail != null) words.addView(detail);
        r.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        return r;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private LinearLayout.LayoutParams card() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        return p;
    }

    private TextView text(String s, int size, int color) {
        TextView v = new TextView(this);
        v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return v;
    }

    /** The focused button turns white, so it is easy to follow from the sofa. */
    private Button button(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false); b.setTextSize(16); b.setOnClickListener(l);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setStateListAnimator(null);
        int[] focused = { android.R.attr.state_focused };
        StateListDrawable bg = new StateListDrawable();
        bg.addState(focused, shape(WHITE));
        bg.addState(new int[0], shape(LIGHT));
        b.setBackground(bg);
        b.setTextColor(new ColorStateList(new int[][] { focused, new int[0] }, new int[] { GREEN, WHITE }));
        b.setPadding(dp(14), dp(4), dp(14), dp(4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(42));
        p.setMarginStart(dp(4)); p.setMarginEnd(dp(4));
        b.setLayoutParams(p);
        return b;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(8));
        return g;
    }
}
