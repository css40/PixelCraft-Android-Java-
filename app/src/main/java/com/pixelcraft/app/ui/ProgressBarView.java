package com.pixelcraft.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Barra de progreso con animación suave. */
public class ProgressBarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int color;
    private final int heightDp;
    private float value;

    public ProgressBarView(Context ctx, int heightDp, int color) {
        super(ctx);
        this.heightDp = heightDp;
        this.color = color;
    }

    public void setValueNow(float v) { value = clamp(v); invalidate(); }

    public void setValue(float v) {
        ValueAnimator a = ValueAnimator.ofFloat(value, clamp(v));
        a.setDuration(350);
        a.addUpdateListener(an -> { value = (float) an.getAnimatedValue(); invalidate(); });
        a.start();
    }

    private static float clamp(float v) { return Math.max(0f, Math.min(1f, v)); }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Theme.dp(100), w), Theme.dp(heightDp));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cut = Theme.dp(3);
        PixelArt.box(c, paint, 0, 0, w, h, Theme.BG, Theme.LINE, Theme.dp(2), cut);
        float inset = Theme.dp(4);
        float fillW = (w - 2 * inset) * value;
        if (fillW > 1) {
            PixelArt.box(c, paint, inset, inset, inset + fillW, h - inset, color, 0, 0, Math.min(cut, fillW / 2));
            paint.setColor(Theme.mix(color, 0xFFFFFFFF, 0.35f));
            c.drawRect(inset + cut, inset, inset + Math.max(cut, fillW - cut), inset + Theme.dp(2), paint);
        }
    }
}
