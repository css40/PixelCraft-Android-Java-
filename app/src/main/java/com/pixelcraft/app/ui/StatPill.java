package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Cajita con un sprite y un número (racha, XP...). */
public class StatPill extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] sprite;
    private final int color;
    private String value;

    public StatPill(Context ctx, String[] sprite, int color, String value) {
        super(ctx);
        this.sprite = sprite;
        this.color = color;
        this.value = value;
        paint.setTypeface(Theme.MONO_BOLD);
    }

    public void setValue(String v) { value = v; requestLayout(); invalidate(); }

    private float px() { return Theme.dp(2.5f); }

    @Override
    protected void onMeasure(int w, int h) {
        paint.setTextSize(Theme.sp(15));
        int width = Theme.dp(12) + PixelArt.width(sprite, px()) + Theme.dp(8)
                + (int) paint.measureText(value) + Theme.dp(12);
        setMeasuredDimension(width, Theme.dp(40));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        PixelArt.box(c, paint, 0, 0, w, h, Theme.PANEL, Theme.LINE, Theme.dp(2), Theme.dp(3));
        PixelArt.draw(c, paint, sprite, Theme.dp(12), (h - PixelArt.height(sprite, px())) / 2f, px(), color);
        paint.setTextSize(Theme.sp(15));
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(Theme.TEXT);
        Paint.FontMetrics fm = paint.getFontMetrics();
        c.drawText(value, Theme.dp(12) + PixelArt.width(sprite, px()) + Theme.dp(8),
                h / 2f - (fm.ascent + fm.descent) / 2f, paint);
    }
}
