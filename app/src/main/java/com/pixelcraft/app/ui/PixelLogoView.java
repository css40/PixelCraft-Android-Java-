package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Logo "PIXEL / CRAFT" con sombra de color y un par de sprites. */
public class PixelLogoView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public PixelLogoView(Context ctx) { super(ctx); }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Theme.dp(300), w), Theme.dp(150));
    }

    @Override
    protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f;
        paint.setTypeface(Theme.MONO_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(Theme.sp(50));
        drawShadowed(c, "PIXEL", cx, Theme.dp(62), Theme.GREEN, Theme.GREEN_DARK);
        paint.setTextSize(Theme.sp(50));
        drawShadowed(c, "CRAFT", cx, Theme.dp(122), Theme.BLUE, Theme.BLUE_DARK);

        float px = Theme.dp(4);
        PixelArt.draw(c, paint, PixelArt.STAR, cx - Theme.dp(150), Theme.dp(10), px, Theme.GOLD);
        PixelArt.draw(c, paint, PixelArt.GEM, cx + Theme.dp(122), Theme.dp(20), px, Theme.BLUE);
        PixelArt.draw(c, paint, PixelArt.HEART, cx - Theme.dp(146), Theme.dp(110), px, Theme.RED);
        PixelArt.draw(c, paint, PixelArt.FLAME, cx + Theme.dp(122), Theme.dp(92), px, Theme.ORANGE);
    }

    private void drawShadowed(Canvas c, String s, float x, float y, int color, int shadow) {
        paint.setColor(shadow);
        c.drawText(s, x + Theme.dp(4), y + Theme.dp(4), paint);
        paint.setColor(color);
        c.drawText(s, x, y, paint);
    }
}
