package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Tres estrellas pixel; las no ganadas quedan apagadas. */
public class StarsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float pxDp;
    private int earned;

    public StarsView(Context ctx, int earned, float pxDp) {
        super(ctx);
        this.earned = earned;
        this.pxDp = pxDp;
    }

    public void setEarned(int e) { earned = e; invalidate(); }

    @Override
    protected void onMeasure(int w, int h) {
        int sw = PixelArt.width(PixelArt.STAR, Theme.dp(pxDp));
        int gap = Theme.dp(pxDp * 2);
        setMeasuredDimension(3 * sw + 2 * gap, PixelArt.height(PixelArt.STAR, Theme.dp(pxDp)));
    }

    @Override
    protected void onDraw(Canvas c) {
        int px = Theme.dp(pxDp);
        int sw = PixelArt.width(PixelArt.STAR, px);
        int gap = Theme.dp(pxDp * 2);
        for (int i = 0; i < 3; i++) {
            PixelArt.draw(c, paint, PixelArt.STAR, i * (sw + gap), 0, px, i < earned ? Theme.GOLD : Theme.LINE);
        }
    }
}
