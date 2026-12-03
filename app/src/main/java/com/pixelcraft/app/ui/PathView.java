package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;

import java.util.ArrayList;
import java.util.List;

/** El camino en zigzag de un lenguaje: nodos de nivel unidos por una línea de puntos. */
public class PathView extends View {
    public interface OnLevelClick { void onClick(Level level, boolean locked); }

    private static final int LOCKED = 0, CURRENT = 1, DONE = 2;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Language language;
    private final List<Level> levels;
    private final int[] status;
    private final int[] stars;
    private final List<Rect> hit = new ArrayList<>();
    private final OnLevelClick listener;
    private int pressedIndex = -1;
    private float downX, downY;

    public PathView(Context ctx, Language language, List<Level> levels, GameState state, OnLevelClick listener) {
        super(ctx);
        this.language = language;
        this.levels = levels;
        this.listener = listener;
        status = new int[levels.size()];
        stars = new int[levels.size()];
        int unlocked = state.unlockedLevel(language);
        for (int i = 0; i < levels.size(); i++) {
            Level l = levels.get(i);
            stars[i] = state.starsFor(language, l.number());
            status[i] = l.number() > unlocked ? LOCKED : stars[i] > 0 ? DONE : CURRENT;
        }
    }

    private int nodeSize() { return Theme.dp(84); }
    private int step() { return Theme.dp(176); }
    private int top() { return Theme.dp(34); }

    private float centerX(int i, int width) {
        float amp = Math.min(Theme.dp(88), width / 4f);
        int[] pattern = {0, 1, 0, -1};
        return width / 2f + pattern[i % 4] * amp;
    }

    private float nodeY(int i) { return top() + i * step(); }

    /** Altura (en px) del centro del nivel actual, para centrar el scroll. */
    public int currentCenterY() {
        int idx = levels.size() - 1;
        for (int i = 0; i < status.length; i++) if (status[i] == CURRENT) { idx = i; break; }
        return Math.round(nodeY(idx) + nodeSize() / 2f);
    }

    @Override
    protected void onMeasure(int w, int h) {
        int height = top() + Math.max(0, levels.size() - 1) * step() + nodeSize() + Theme.dp(110);
        setMeasuredDimension(resolveSize(Theme.dp(300), w), height);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int s = nodeSize();
        hit.clear();

        // línea de puntos entre nodos
        for (int i = 0; i + 1 < levels.size(); i++) {
            float x1 = centerX(i, w), y1 = nodeY(i) + s / 2f;
            float x2 = centerX(i + 1, w), y2 = nodeY(i + 1) + s / 2f;
            boolean reached = status[i + 1] != LOCKED;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(reached ? Theme.mix(language.color(), Theme.BG, 0.35f) : Theme.LINE);
            double len = Math.hypot(x2 - x1, y2 - y1);
            int dots = (int) (len / Theme.dp(18));
            for (int d = 1; d < dots; d++) {
                float t = d / (float) dots;
                float px = x1 + (x2 - x1) * t, py = y1 + (y2 - y1) * t;
                float r = Theme.dp(3.5f);
                c.drawRect(px - r, py - r, px + r, py + r, paint);
            }
        }

        for (int i = 0; i < levels.size(); i++) drawNode(c, i, w);

        // cartel al final del camino
        float endY = nodeY(Math.max(0, levels.size() - 1)) + s + Theme.dp(70);
        tp.setTypeface(Theme.MONO_BOLD);
        tp.setTextSize(Theme.sp(12));
        tp.setColor(Theme.LINE);
        tp.setTextAlign(Paint.Align.CENTER);
        c.drawText("· MÁS NIVELES PRONTO ·", w / 2f, endY, tp);
    }

    private void drawNode(Canvas c, int i, int w) {
        Level level = levels.get(i);
        int s = nodeSize();
        float cx = centerX(i, w);
        float x = cx - s / 2f;
        float y = nodeY(i) + (pressedIndex == i ? Theme.dp(4) : 0);
        int st = status[i];

        int face, shadow, border;
        if (st == LOCKED) { face = Theme.PANEL_HI; shadow = Theme.PANEL; border = Theme.LINE; }
        else if (st == DONE) { face = Theme.GREEN; shadow = Theme.GREEN_DARK; border = Theme.GREEN; }
        else { face = language.color(); shadow = language.dark(); border = language.color(); }

        float depth = Theme.dp(7);
        PixelArt.box(c, paint, x, y + depth, x + s, y + s + depth, shadow, 0, 0, Theme.dp(10));
        PixelArt.box(c, paint, x, y, x + s, y + s, face, Theme.mix(border, 0xFFFFFFFF, 0.2f), Theme.dp(3), Theme.dp(10));

        float cy = y + s / 2f;
        if (st == LOCKED) {
            PixelArt.drawCentered(c, paint, PixelArt.LOCK, cx, cy, Theme.dp(4), Theme.TEXT_DIM);
        } else if (st == DONE) {
            PixelArt.drawCentered(c, paint, PixelArt.CHECK, cx, cy, Theme.dp(5), Theme.INK);
        } else {
            tp.setTypeface(Theme.MONO_BOLD);
            tp.setTextSize(Theme.sp(32));
            tp.setColor(Theme.INK);
            tp.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = tp.getFontMetrics();
            c.drawText(String.valueOf(level.number()), cx, cy - (fm.ascent + fm.descent) / 2f, tp);
        }

        // etiqueta "EMPEZAR" sobre el nivel actual
        if (st == CURRENT) {
            tp.setTypeface(Theme.MONO_BOLD);
            tp.setTextSize(Theme.sp(11));
            tp.setTextAlign(Paint.Align.CENTER);
            float lw = tp.measureText("EMPEZAR") + Theme.dp(20);
            float ly = y - Theme.dp(26);
            PixelArt.box(c, paint, cx - lw / 2, ly, cx + lw / 2, ly + Theme.dp(22), Theme.PANEL, language.color(),
                    Theme.dp(2), Theme.dp(3));
            tp.setColor(language.color());
            c.drawText("EMPEZAR", cx, ly + Theme.dp(15), tp);
        }

        // título y estrellas debajo
        tp.setTypeface(Theme.SANS_BOLD);
        tp.setTextSize(Theme.sp(13));
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setColor(st == LOCKED ? Theme.TEXT_DIM : Theme.TEXT);
        float maxW = Math.min(Theme.dp(170), w * 0.5f);
        CharSequence title = TextUtils.ellipsize(level.title(), tp, maxW, TextUtils.TruncateAt.END);
        c.drawText(title.toString(), cx, y + s + depth + Theme.dp(20), tp);
        if (st != LOCKED) {
            int px = Theme.dp(2);
            int sw = PixelArt.width(PixelArt.STAR, px);
            int gap = Theme.dp(4);
            float sx = cx - (3 * sw + 2 * gap) / 2f;
            for (int k = 0; k < 3; k++) {
                PixelArt.draw(c, paint, PixelArt.STAR, sx + k * (sw + gap), y + s + depth + Theme.dp(28), px,
                        k < stars[i] ? Theme.GOLD : Theme.LINE);
            }
        }

        hit.add(new Rect((int) x - Theme.dp(12), (int) nodeY(i) - Theme.dp(10),
                (int) (x + s) + Theme.dp(12), (int) (nodeY(i) + s + Theme.dp(54))));
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX(); downY = e.getY();
                pressedIndex = indexAt(downX, downY);
                invalidate();
                return pressedIndex >= 0;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(e.getY() - downY) > Theme.dp(10) || Math.abs(e.getX() - downX) > Theme.dp(10)) {
                    pressedIndex = -1;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                int idx = pressedIndex;
                pressedIndex = -1;
                invalidate();
                if (idx >= 0 && idx == indexAt(e.getX(), e.getY())) {
                    performClick();
                    listener.onClick(levels.get(idx), status[idx] == LOCKED);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressedIndex = -1;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    @Override
    public boolean performClick() { return super.performClick(); }

    private int indexAt(float x, float y) {
        for (int i = 0; i < hit.size(); i++) if (hit.get(i).contains((int) x, (int) y)) return i;
        return -1;
    }
}
