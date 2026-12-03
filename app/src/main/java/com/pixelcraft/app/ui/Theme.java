package com.pixelcraft.app.ui;

import android.content.res.Resources;
import android.graphics.Typeface;
import android.util.TypedValue;

/** Paleta apagada (para no cansar la vista), medidas y fuentes. */
public final class Theme {
    private Theme() {}

    public static final int BG = 0xFF13161D;
    public static final int BG_DOT = 0xFF1A1E28;
    public static final int PANEL = 0xFF1E2330;
    public static final int PANEL_HI = 0xFF293042;
    public static final int EDITOR = 0xFF0F1217;
    public static final int LINE = 0xFF3A4259;

    public static final int TEXT = 0xFFDCE1EC;
    public static final int TEXT_DIM = 0xFF8D96AC;
    public static final int INK = 0xFF10141A;

    public static final int GREEN = 0xFF7FC783;
    public static final int GREEN_DARK = 0xFF4A8A50;
    public static final int GREEN_BG = 0xFF1B3326;
    public static final int RED = 0xFFE8736E;
    public static final int RED_DARK = 0xFF9C403C;
    public static final int RED_BG = 0xFF3A2226;
    public static final int BLUE = 0xFF62AEE0;
    public static final int BLUE_DARK = 0xFF38719B;
    public static final int BLUE_BG = 0xFF1D3144;
    public static final int GOLD = 0xFFEBC25E;
    public static final int GOLD_DARK = 0xFFA78431;
    public static final int ORANGE = 0xFFE39A55;

    // colores del código
    public static final int C_STRING = 0xFFA5CF86;
    public static final int C_NUMBER = 0xFFE39A55;
    public static final int C_KEYWORD = 0xFFB48EE0;
    public static final int C_TAG = 0xFFE0846B;

    public static final Typeface MONO_BOLD = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    public static final Typeface MONO = Typeface.MONOSPACE;
    public static final Typeface SANS_BOLD = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);

    /** dp → píxeles. */
    public static int dp(float v) {
        return Math.round(v * Resources.getSystem().getDisplayMetrics().density);
    }

    /** sp → píxeles (para Paint.setTextSize). */
    public static float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v,
                Resources.getSystem().getDisplayMetrics());
    }

    /** Mezcla dos colores: t=0 → a, t=1 → b. */
    public static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
