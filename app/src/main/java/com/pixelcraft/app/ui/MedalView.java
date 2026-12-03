package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import com.pixelcraft.app.game.Medal;

/** Una medalla: brillante si la ganaste, apagada con candado si no. */
public class MedalView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Medal medal;
    private final boolean unlocked;

    public MedalView(Context ctx, Medal medal, boolean unlocked) {
        super(ctx);
        this.medal = medal;
        this.unlocked = unlocked;
        setClickable(true);
    }

    public Medal medal() { return medal; }
    public boolean isUnlocked() { return unlocked; }

    private static String[] spriteFor(Medal m) {
        switch (m) {
            case STREAK_3: case STREAK_7: case STREAK_30: return PixelArt.FLAME;
            case XP_100: case XP_500: return PixelArt.GEM;
            case PERFECT: case PERFECT_10: return PixelArt.STAR;
            case MASTER: return PixelArt.CROWN;
            case POLYGLOT: return PixelArt.HEART;
            case LEVELS_25: return PixelArt.TROPHY;
            default: return PixelArt.CHECK;
        }
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Theme.dp(100), w), Theme.dp(124));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float s = Theme.dp(66);
        float x = (w - s) / 2f;
        float y = Theme.dp(4) + (isPressed() ? Theme.dp(3) : 0);
        float depth = Theme.dp(5);

        if (unlocked) {
            int base = medal.color();
            PixelArt.box(c, paint, x, y + depth, x + s, y + s + depth, Theme.mix(base, 0xFF000000, 0.45f), 0, 0, Theme.dp(10));
            PixelArt.box(c, paint, x, y, x + s, y + s, base, Theme.mix(base, 0xFFFFFFFF, 0.35f), Theme.dp(3), Theme.dp(10));
            PixelArt.drawCentered(c, paint, spriteFor(medal), w / 2f, y + s / 2f, Theme.dp(4), Theme.INK);
        } else {
            PixelArt.box(c, paint, x, y + depth, x + s, y + s + depth, Theme.PANEL, 0, 0, Theme.dp(10));
            PixelArt.box(c, paint, x, y, x + s, y + s, Theme.PANEL_HI, Theme.LINE, Theme.dp(3), Theme.dp(10));
            PixelArt.drawCentered(c, paint, PixelArt.LOCK, w / 2f, y + s / 2f, Theme.dp(3.5f), Theme.LINE);
        }

        tp.setTypeface(Theme.SANS_BOLD);
        tp.setTextSize(Theme.sp(12));
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setColor(unlocked ? Theme.TEXT : Theme.TEXT_DIM);
        CharSequence t = TextUtils.ellipsize(medal.title(), tp, w - Theme.dp(8), TextUtils.TruncateAt.END);
        c.drawText(t.toString(), w / 2f, y + s + depth + Theme.dp(20), tp);
    }

    @Override
    public void setPressed(boolean p) { super.setPressed(p); invalidate(); }
}
