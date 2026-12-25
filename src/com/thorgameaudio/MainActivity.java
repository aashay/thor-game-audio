package com.thorgameaudio;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Thor Bluetooth Lag Fix: opens Qualcomm's hidden aptX settings screen so players can
 * switch aptX Adaptive earbuds/headphones to Gaming Mode. No permissions needed.
 */
public class MainActivity extends Activity {
    static final ComponentName APTX = new ComponentName(
            "com.qualcomm.qtil.aptxacu", "com.qualcomm.qtil.aptxacu.aptxacuSettingsActivity");

    static final int BG = Color.rgb(12, 18, 32), CARD = Color.rgb(24, 33, 54),
            INK = Color.rgb(236, 241, 250), MUTED = Color.rgb(160, 172, 196),
            ACCENT = Color.rgb(0, 200, 140), FOCUS = Color.WHITE;

    LinearLayout col;
    ScrollView sv;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int p = dp(24);
        col.setPadding(p, p, p, p);
        sv.addView(col);
        setContentView(sv);

        boolean available = getPackageManager().resolveActivity(new Intent().setComponent(APTX), 0) != null;

        text("Thor Bluetooth Lag Fix", 30, INK, true, 0);
        text("Fix late game sounds on aptX Adaptive earbuds and headphones.", 18, ACCENT, true, dp(4));

        if (!available) {
            card("This fix doesn\u2019t work on this device",
                    "The app needs Qualcomm\u2019s aptX settings, which the AYN Thor has.");
            return;
        }

        card("Fix it",
                "1.  Press the green button.\n"
                + "2.  Tap \u201cSet audio profile preference\u201d.\n"
                + "3.  Pick \u201cGaming Mode\u201d.\n"
                + "4.  Go back. The setting stays on after a restart.");
        Button go = button("Open the sound setting", true);
        go.requestFocus();
        sv.post(() -> sv.scrollTo(0, 0));
        picture("step2", "Step 2: tap \u201cSet audio profile preference\u201d.");
        picture("step3", "Step 3: pick \u201cGaming Mode\u201d.");

        card("Why are sounds late?",
                "Your Thor uses High Quality mode for most games. That mode is built for music and "
                + "delays every sound by about half a second. Gaming Mode removes the delay.");

        card("Which earbuds and headphones?",
                "Only aptX Adaptive ones. If an aptX Adaptive pop-up appears when they connect, "
                + "this fix works for you.");

        card("Still late in a streaming or Steam game?",
                "Reconnect your earbuds or headphones while the game is open.");

        card("Undo",
                "Open the setting again and pick \u201cAuto-adjust\u201d.");
        button("Open the sound setting", false);

        text("In Gaming Mode, your Thor may not connect to new Bluetooth controllers while sound plays. "
                + "This app needs no permissions and collects nothing.", 14, MUTED, false, dp(20));
    }

    void open() {
        try {
            startActivity(new Intent(Intent.ACTION_MAIN).setComponent(APTX)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            text("Couldn’t open the aptX settings on this device.", 16, Color.rgb(255, 120, 120), true, dp(8));
        }
    }

    TextView text(String s, int sp, int color, boolean bold, int top) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = top;
        col.addView(t, lp);
        return t;
    }

    void picture(String name, String caption) {
        int id = getResources().getIdentifier(name, "drawable", getPackageName());
        if (id == 0) return;
        text(caption, 16, INK, true, dp(20));
        android.widget.ImageView iv = new android.widget.ImageView(this);
        iv.setImageResource(id);
        iv.setAdjustViewBounds(true);
        iv.setContentDescription(caption);
        GradientDrawable frame = new GradientDrawable();
        frame.setCornerRadius(dp(10));
        frame.setColor(CARD);
        frame.setStroke(dp(3), MUTED);
        iv.setBackground(frame);
        int pad = dp(3);
        iv.setPadding(pad, pad, pad, pad);
        iv.setOnClickListener(v -> open());
        int w = Math.min(getResources().getDisplayMetrics().widthPixels - dp(48), dp(420));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, -2);
        lp.topMargin = dp(8);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        col.addView(iv, lp);
    }

    void card(String title, String body) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        c.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(dp(14));
        c.setBackground(bg);
        TextView h = new TextView(this);
        h.setText(title);
        h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        h.setTextColor(INK);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        c.addView(h);
        TextView t = new TextView(this);
        t.setText(body);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t.setTextColor(MUTED);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(0, dp(6), 0, 0);
        c.addView(t);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(16);
        col.addView(c, lp);
    }

    Button button(String label, boolean primary) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(primary ? BG : INK);
        btn.setMinHeight(dp(60));
        btn.setFocusable(true);
        btn.setBackground(bg(primary ? ACCENT : CARD, primary));
        btn.setOnClickListener(v -> open());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        btn.setGravity(Gravity.CENTER);
        col.addView(btn, lp);
        return btn;
    }

    StateListDrawable bg(int color, boolean primary) {
        GradientDrawable n = new GradientDrawable();
        n.setColor(color);
        n.setCornerRadius(dp(30));
        if (!primary) n.setStroke(dp(2), MUTED);
        GradientDrawable f = new GradientDrawable();
        f.setColor(color);
        f.setCornerRadius(dp(30));
        f.setStroke(dp(4), FOCUS);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_focused}, f);
        s.addState(new int[]{android.R.attr.state_pressed}, f);
        s.addState(new int[]{}, n);
        return s;
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
