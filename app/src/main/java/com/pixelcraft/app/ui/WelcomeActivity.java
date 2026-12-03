package com.pixelcraft.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.model.Level;

import java.util.HashSet;
import java.util.List;

/** Pantalla de bienvenida. */
public class WelcomeActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        GameState gs = Ui.state(this);
        List<Level> levels = Ui.levels();

        PixelBackdrop root = new PixelBackdrop(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(Theme.dp(24), Theme.dp(24), Theme.dp(24), Theme.dp(24));

        col.addView(new android.view.View(this), Ui.lp(0, 0, 1f));
        col.addView(new PixelLogoView(this), Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView sub = Ui.text(this, "Aprende a programar completando código de verdad", 16, Theme.TEXT_DIM, false);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 10, 0, 24));

        HashSet<Object> langs = new HashSet<>();
        for (Level l : levels) langs.add(l.language());
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER);
        chips.addView(chip(String.valueOf(langs.size()), "lenguajes", Theme.BLUE));
        chips.addView(chip(String.valueOf(levels.size()), "niveles", Theme.GREEN));
        chips.addView(chip(String.valueOf(levels.get(0).exercises().size()), "ejercicios/nivel", Theme.GOLD));
        col.addView(chips, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (gs.hasProgress()) {
            TextView prog = Ui.text(this, "NIVEL " + gs.getPlayerLevel() + "  ·  " + gs.getXp() + " XP  ·  RACHA " + gs.getStreak(),
                    13, Theme.GOLD, true);
            prog.setGravity(Gravity.CENTER);
            col.addView(prog, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 20, 0, 0));
        }

        PixelButton start = new PixelButton(this, gs.hasProgress() ? "CONTINUAR" : "EMPEZAR",
                Theme.GREEN, Theme.GREEN_DARK, Theme.INK).textSize(22).heightDp(64);
        start.setOnClickListener(v -> startActivity(new Intent(this, LanguagesActivity.class)));
        col.addView(start, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 8, 32, 8, 0));

        col.addView(new android.view.View(this), Ui.lp(0, 0, 1.2f));
        root.addView(col, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private LinearLayout chip(String number, String label, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(Ui.rounded(Theme.PANEL, Theme.LINE, 4, 2));
        box.setPadding(Theme.dp(8), Theme.dp(10), Theme.dp(8), Theme.dp(10));
        TextView n = Ui.text(this, number, 22, color, true);
        TextView l = Ui.text(this, label, 11, Theme.TEXT, false);
        n.setGravity(Gravity.CENTER);
        l.setGravity(Gravity.CENTER);
        box.addView(n);
        box.addView(l);
        LinearLayout.LayoutParams lp = Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Theme.dp(4), 0, Theme.dp(4), 0);
        box.setLayoutParams(lp);
        return box;
    }
}
