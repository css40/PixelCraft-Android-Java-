package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.FrameLayout;

/** Fondo oscuro con puntitos, como el de la versión de escritorio. */
public class PixelBackdrop extends FrameLayout {
    private final Paint paint = new Paint();

    public PixelBackdrop(Context ctx) {
        super(ctx);
        setWillNotDraw(false);
        setBackgroundColor(Theme.BG);
        setFitsSystemWindows(true);
    }

    @Override
    protected void onDraw(Canvas c) {
        paint.setColor(Theme.BG_DOT);
        int step = Theme.dp(28), dot = Theme.dp(3);
        for (int y = step / 2; y < getHeight(); y += step) {
            int off = ((y / step) % 2 == 0) ? 0 : step / 2;
            for (int x = step / 2 + off; x < getWidth(); x += step) {
                c.drawRect(x, y, x + dot, y + dot, paint);
            }
        }
    }
}
