package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;
import com.pixelcraft.app.model.LevelRepository;

import java.util.List;

/** Ayudas comunes para construir pantallas en código. */
final class Ui {
    private Ui() {}

    private static List<Level> levels;
    private static GameState state;

    /** Todos los niveles del juego (se crean una sola vez). */
    static synchronized List<Level> levels() {
        if (levels == null) levels = LevelRepository.createLevels();
        return levels;
    }

    static synchronized GameState state(Context ctx) {
        if (state == null) state = new GameState(ctx);
        return state;
    }

    static TextView text(Context ctx, String s, float sp, int color, boolean mono) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(mono ? Theme.MONO_BOLD : Theme.SANS_BOLD);
        t.setIncludeFontPadding(false);
        return t;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(Theme.dp(l), Theme.dp(t), Theme.dp(r), Theme.dp(b));
        return p;
    }

    static GradientDrawable rounded(int fill, int stroke, float radiusDp, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(Theme.dp(radiusDp));
        if (stroke != 0) g.setStroke(Theme.dp(strokeDp), stroke);
        return g;
    }

    static int iconRes(Context ctx, Language lang) {
        return ctx.getResources().getIdentifier("ic_lang_" + lang.name().toLowerCase(),
                "drawable", ctx.getPackageName());
    }

    /** Barra superior de las pantallas internas: volver + título + racha y XP. */
    static View topBar(Context ctx, String title, int accent, Runnable onBack, GameState gs) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Theme.dp(16), Theme.dp(12), Theme.dp(16), Theme.dp(8));

        if (onBack != null) {
            IconButton back = new IconButton(ctx, PixelArt.ARROW_LEFT, Theme.TEXT);
            back.setOnClickListener(v -> onBack.run());
            bar.addView(back, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 12, 0));
        }
        TextView t = text(ctx, title.toUpperCase(), 18, accent, true);
        t.setSingleLine(true);
        bar.addView(t, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StatPill streakPill = new StatPill(ctx, PixelArt.FLAME, Theme.ORANGE, String.valueOf(gs.getStreak()));
        StatPill xpPill = new StatPill(ctx, PixelArt.GEM, Theme.BLUE, String.valueOf(gs.getXp()));
        if (!(ctx instanceof ProfileActivity)) { // tocar las pastillas abre el perfil
            View.OnClickListener open = v -> ctx.startActivity(new android.content.Intent(ctx, ProfileActivity.class));
            streakPill.setOnClickListener(open);
            xpPill.setOnClickListener(open);
        }
        bar.addView(streakPill, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 8, 0, 0, 0));
        bar.addView(xpPill, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT), 8, 0, 0, 0));
        return bar;
    }
}
