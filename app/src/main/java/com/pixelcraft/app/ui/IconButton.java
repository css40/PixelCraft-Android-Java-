package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Botón cuadrado con un sprite (volver, cerrar...). */
public class IconButton extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] sprite;
    private final int color;

    public IconButton(Context ctx, String[] sprite, int color) {
        super(ctx);
        this.sprite = sprite;
        this.color = color;
        setClickable(true);
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(Theme.dp(48), Theme.dp(48));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        PixelArt.box(c, paint, 0, 0, w, h, isPressed() ? Theme.PANEL_HI : Theme.PANEL, Theme.LINE,
                Theme.dp(2), Theme.dp(4));
        PixelArt.drawCentered(c, paint, sprite, w / 2f, h / 2f, Theme.dp(2.5f), color);
    }

    @Override
    public void setPressed(boolean p) { super.setPressed(p); invalidate(); }
}
