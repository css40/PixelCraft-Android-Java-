package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Calendar;

/** Los últimos 7 días: una llama en cada día que jugaste. El último es hoy. */
public class StreakWeekView extends View {
    private static final String DAYS = "DLMXJVS"; // domingo ... sábado

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean[] played; // [0] = hace 6 días ... [6] = hoy
    private final String[] letters = new String[7];

    public StreakWeekView(Context ctx, boolean[] played) {
        super(ctx);
        this.played = played;
        for (int i = 0; i < 7; i++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -(6 - i));
            letters[i] = String.valueOf(DAYS.charAt(cal.get(Calendar.DAY_OF_WEEK) - 1));
        }
    }

    private float cell(float w) { return Math.min(Theme.dp(46), (w - 6 * Theme.dp(6)) / 7f); }

    @Override
    protected void onMeasure(int wSpec, int h) {
        int w = MeasureSpec.getSize(wSpec);
        setMeasuredDimension(w, Theme.dp(24) + Math.round(cell(w)) + Theme.dp(4));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float cell = cell(w);
        float gap = (w - 7 * cell) / 6f;
        for (int i = 0; i < 7; i++) {
            float x = i * (cell + gap);
            boolean today = i == 6;
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Theme.SANS_BOLD);
            paint.setTextSize(Theme.sp(12));
            paint.setColor(today ? Theme.TEXT : Theme.TEXT_DIM);
            c.drawText(letters[i], x + cell / 2f, Theme.dp(14), paint);

            float top = Theme.dp(22);
            if (played[i]) {
                PixelArt.box(c, paint, x, top, x + cell, top + cell, Theme.mix(Theme.ORANGE, Theme.BG, 0.65f),
                        Theme.ORANGE, Theme.dp(2), Theme.dp(4));
                PixelArt.drawCentered(c, paint, PixelArt.FLAME, x + cell / 2f, top + cell / 2f,
                        Math.max(2f, cell / 14f), Theme.ORANGE);
            } else {
                PixelArt.box(c, paint, x, top, x + cell, top + cell, Theme.PANEL,
                        today ? Theme.ORANGE : Theme.LINE, Theme.dp(2), Theme.dp(4));
            }
        }
    }
}
