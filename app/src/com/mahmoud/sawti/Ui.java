package com.mahmoud.sawti;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public final class Ui {
    private static Typeface regular, bold;

    public static void init(Context c) {
        if (regular != null) return;
        try {
            regular = Typeface.createFromAsset(c.getAssets(), "fonts/Almarai-Regular.ttf");
            bold = Typeface.createFromAsset(c.getAssets(), "fonts/Almarai-Bold.ttf");
        } catch (Exception e) {
            regular = Typeface.DEFAULT;
            bold = Typeface.DEFAULT_BOLD;
        }
    }

    public static void font(View v) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            boolean b = t.getTypeface() != null && t.getTypeface().isBold();
            t.setTypeface(b ? bold : regular);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) font(g.getChildAt(i));
        }
    }

    public static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_LONG).show();
    }

    public static void setupBar(Activity a) {
        if (Build.VERSION.SDK_INT >= 21) {
            a.getWindow().setStatusBarColor(Color.parseColor("#1E1240"));
            a.getWindow().setNavigationBarColor(Color.parseColor("#0C0818"));
        }
    }

    public static String mmss(int seconds) {
        int m = seconds / 60, s = seconds % 60;
        return String.format("%02d:%02d", m, s);
    }
}
