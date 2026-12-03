package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Muestra un sprite pixel-art suelto. */
public class SpriteView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] sprite;
    private final int color;
    private final float pxDp;

    public SpriteView(Context ctx, String[] sprite, int color, float pxDp) {
        super(ctx);
        this.sprite = sprite;
        this.color = color;
        this.pxDp = pxDp;
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(PixelArt.width(sprite, Theme.dp(pxDp)), PixelArt.height(sprite, Theme.dp(pxDp)));
    }

    @Override
    protected void onDraw(Canvas c) {
        PixelArt.draw(c, paint, sprite, 0, 0, Theme.dp(pxDp), color);
    }
}
