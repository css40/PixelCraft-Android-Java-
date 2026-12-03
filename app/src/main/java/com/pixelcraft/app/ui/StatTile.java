package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Cuadro de estadística: sprite, número grande y etiqueta. */
public class StatTile extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] sprite;
    private final int color;
    private final String value, label;

    public StatTile(Context ctx, String[] sprite, int color, String value, String label) {
        super(ctx);
        this.sprite = sprite;
        this.color = color;
        this.value = value;
        this.label = label;
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Theme.dp(140), w), Theme.dp(84));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        PixelArt.box(c, paint, 0, 0, w, h, Theme.PANEL, Theme.LINE, Theme.dp(2), Theme.dp(5));
        float px = Theme.dp(3);
        PixelArt.draw(c, paint, sprite, Theme.dp(14), Theme.dp(14), px, color);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Theme.MONO_BOLD);
        paint.setTextSize(Theme.sp(22));
        paint.setColor(Theme.TEXT);
        c.drawText(value, Theme.dp(14) + PixelArt.width(sprite, px) + Theme.dp(10), Theme.dp(14) + Theme.dp(20), paint);
        paint.setTypeface(Theme.SANS_BOLD);
        paint.setTextSize(Theme.sp(12));
        paint.setColor(Theme.TEXT_DIM);
        c.drawText(label, Theme.dp(14), h - Theme.dp(14), paint);
    }
}
