package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Botón con "profundidad": se hunde al presionarlo. */
public class PixelButton extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String text;
    private int face, shadow, border, fg;
    private float textSp = 16f;
    private int heightDp = 56;

    public PixelButton(Context ctx, String text, int face, int shadow, int fg) {
        this(ctx, text, face, shadow, face, fg);
    }

    public PixelButton(Context ctx, String text, int face, int shadow, int border, int fg) {
        super(ctx);
        this.text = text;
        setColors(face, shadow, border, fg);
        setClickable(true);
    }

    public void setColors(int face, int shadow, int border, int fg) {
        this.face = face;
        this.shadow = shadow;
        this.border = border;
        this.fg = fg;
        invalidate();
    }

    public void setText(String text) { this.text = text; invalidate(); }
    public String getText() { return text; }
    public PixelButton textSize(float sp) { this.textSp = sp; return this; }
    public PixelButton heightDp(int dp) { this.heightDp = dp; requestLayout(); return this; }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        invalidate();
    }

    @Override
    public void setPressed(boolean pressed) {
        super.setPressed(pressed);
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        setMeasuredDimension(resolveSize(Theme.dp(160), wSpec), Theme.dp(heightDp) + Theme.dp(6));
    }

    @Override
    protected void onDraw(Canvas c) {
        float depth = Theme.dp(5);
        float w = getWidth(), h = getHeight();
        float top = isPressed() && isEnabled() ? depth * 0.8f : 0f;
        boolean on = isEnabled();
        int f = on ? face : Theme.PANEL;
        int s = on ? shadow : Theme.BG;
        int b = on ? border : Theme.LINE;
        int t = on ? fg : Theme.TEXT_DIM;

        float cut = Theme.dp(4);
        PixelArt.box(c, paint, 0, depth, w, h, s, 0, 0, cut);               // sombra
        PixelArt.box(c, paint, 0, top, w, h - depth + top, f, b, Theme.dp(2), cut); // cara

        paint.setTypeface(Theme.MONO_BOLD);
        paint.setTextSize(Theme.sp(textSp));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(t);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float cy = top + (h - depth) / 2f - (fm.ascent + fm.descent) / 2f;
        c.drawText(text, w / 2f, cy, paint);
    }
}
