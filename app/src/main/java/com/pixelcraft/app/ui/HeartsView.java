package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Corazones pixel; los perdidos quedan apagados. */
public class HeartsView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int max;
    private int lives;

    public HeartsView(Context ctx, int max) {
        super(ctx);
        this.max = max;
        this.lives = max;
    }

    public void setLives(int lives) { this.lives = lives; invalidate(); }

    private float px() { return Theme.dp(3.5f); }

    @Override
    protected void onMeasure(int w, int h) {
        int hw = PixelArt.width(PixelArt.HEART, px());
        setMeasuredDimension(max * hw + (max - 1) * Theme.dp(5), Theme.dp(32));
    }

    @Override
    protected void onDraw(Canvas c) {
        int hw = PixelArt.width(PixelArt.HEART, px());
        float y = (getHeight() - PixelArt.height(PixelArt.HEART, px())) / 2f;
        for (int i = 0; i < max; i++) {
            PixelArt.draw(c, paint, PixelArt.HEART, i * (hw + Theme.dp(5)), y, px(),
                    i < lives ? Theme.RED : Theme.LINE);
        }
    }
}
