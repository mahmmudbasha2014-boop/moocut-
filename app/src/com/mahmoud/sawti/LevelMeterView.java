package com.mahmoud.sawti;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

public class LevelMeterView extends View {
    private final float[] levels = new float[56];
    private int head = 0;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active = false;

    public LevelMeterView(Context c) { super(c); }
    public LevelMeterView(Context c, AttributeSet a) { super(c, a); }

    public void push(float level) {
        levels[head] = level;
        head = (head + 1) % levels.length;
        active = true;
        invalidate();
    }

    public void reset() {
        for (int i = 0; i < levels.length; i++) levels[i] = 0;
        head = 0;
        active = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        int n = levels.length;
        float gap = 2f * getResources().getDisplayMetrics().density;
        float bw = (w - gap * (n - 1)) / n;
        paint.setShader(new LinearGradient(0, h, 0, 0,
                new int[]{0xFF8A6BFF, 0xFFEFC05A, 0xFFFF6B7C},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        for (int i = 0; i < n; i++) {
            float v = levels[(head + i) % n];
            if (!active) v = 0.06f;
            float bh = Math.max(3f, v * (h - 4));
            float x = i * (bw + gap);
            float y = h - bh;
            canvas.drawRoundRect(x, y, x + bw, h, bw / 2, bw / 2, paint);
        }
    }
}
