package com.pixelcraft.app.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/**
 * Sprites pixel-art dibujados desde texto.
 * '#' = color base, 'o' = más oscuro, 'w' = más claro, 'k' = tinta oscura, '.' = vacío.
 */
public final class PixelArt {
    private PixelArt() {}

    public static final String[] HEART = {
        ".##.##.", "#w#####", "#######", ".#####.", "..###..", "...#..."};
    public static final String[] FLAME = {
        "...#...", "..##...", "..###.#", ".######", "##w####", "#www###", "#wwww##", ".#www#.", "..###.."};
    public static final String[] GEM = {
        ".#####.", "#wwww##", "#wooo##", ".#ooo#.", "..#o#..", "...#..."};
    public static final String[] STAR = {
        "...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#."};
    public static final String[] LOCK = {
        "..###..", ".#...#.", ".#...#.", "#######", "#######", "###k###", "###k###", "#######"};
    public static final String[] CHECK = {
        "......#", ".....##", "#...##.", "##.##..", ".###...", "..#...."};
    public static final String[] ARROW_LEFT = {
        "...#...", "..##...", ".######", "#######", ".######", "..##...", "...#..."};
    public static final String[] CROSS = {
        "##...##", "###.###", ".#####.", "..###..", ".#####.", "###.###", "##...##"};

    public static final String[] TROPHY = {
        "#######", "#w#####", "#w#####", ".#####.", "..###..", "..###..", ".#####."};
    public static final String[] CROWN = {
        "#..#..#", "##.#.##", "#######", "#wwwww#", "#######"};

    public static int width(String[] s, float px) { return Math.round(s[0].length() * px); }
    public static int height(String[] s, float px) { return Math.round(s.length * px); }

    /** Dibuja el sprite con la esquina superior izquierda en (x, y). */
    public static void draw(Canvas c, Paint p, String[] sprite, float x, float y, float px, int base) {
        int dark = Theme.mix(base, 0xFF000000, 0.3f);
        int light = Theme.mix(base, 0xFFFFFFFF, 0.55f);
        for (int r = 0; r < sprite.length; r++) {
            String row = sprite[r];
            for (int col = 0; col < row.length(); col++) {
                int color;
                switch (row.charAt(col)) {
                    case '#': color = base; break;
                    case 'o': color = dark; break;
                    case 'w': color = light; break;
                    case 'k': color = Theme.INK; break;
                    default: continue;
                }
                p.setColor(color);
                // +0.5 evita rendijas entre píxeles al escalar
                c.drawRect(x + col * px, y + r * px, x + (col + 1) * px + 0.5f, y + (r + 1) * px + 0.5f, p);
            }
        }
    }

    public static void drawCentered(Canvas c, Paint p, String[] sprite, float cx, float cy, float px, int base) {
        draw(c, p, sprite, cx - sprite[0].length() * px / 2f, cy - sprite.length * px / 2f, px, base);
    }

    /** Caja con esquinas cortadas (look pixel-art) y borde. */
    public static void box(Canvas c, Paint p, float l, float t, float r, float b,
                           int fill, int border, float bw, float cut) {
        p.setStyle(Paint.Style.FILL);
        if (border != 0 && bw > 0) {
            p.setColor(border);
            c.drawPath(cutRect(l, t, r, b, cut), p);
            l += bw; t += bw; r -= bw; b -= bw;
            cut = Math.max(0, cut - bw * 0.5f);
        }
        p.setColor(fill);
        c.drawPath(cutRect(l, t, r, b, cut), p);
    }

    private static Path cutRect(float l, float t, float r, float b, float k) {
        Path path = new Path();
        path.moveTo(l + k, t);
        path.lineTo(r - k, t);
        path.lineTo(r, t + k);
        path.lineTo(r, b - k);
        path.lineTo(r - k, b);
        path.lineTo(l + k, b);
        path.lineTo(l, b - k);
        path.lineTo(l, t + k);
        path.close();
        return path;
    }
}
