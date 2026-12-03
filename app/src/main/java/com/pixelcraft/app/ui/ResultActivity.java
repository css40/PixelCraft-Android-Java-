package com.pixelcraft.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;
import com.pixelcraft.app.model.LevelRepository;

import java.util.List;

/** Resultado de una lección: estrellas, XP y qué hacer después. */
public class ResultActivity extends Activity {
    public static final String EXTRA_SUCCESS = "success";
    public static final String EXTRA_STARS = "stars";
    public static final String EXTRA_XP = "xp";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Language lang = Language.valueOf(getIntent().getStringExtra(PathActivity.EXTRA_LANG));
        int number = getIntent().getIntExtra(LessonActivity.EXTRA_LEVEL, 1);
        boolean success = getIntent().getBooleanExtra(EXTRA_SUCCESS, false);
        int stars = getIntent().getIntExtra(EXTRA_STARS, 0);
        int xp = getIntent().getIntExtra(EXTRA_XP, 0);

        List<Level> levels = LevelRepository.forLanguage(Ui.levels(), lang);
        Level level = null, next = null;
        for (Level l : levels) {
            if (l.number() == number) level = l;
            if (l.number() == number + 1) next = l;
        }
        final Level nextLevel = next;
        int accent = success ? Theme.GREEN : Theme.RED;

        PixelBackdrop root = new PixelBackdrop(this);
        LinearLayout center = new LinearLayout(this);
        center.setGravity(Gravity.CENTER);
        center.setPadding(Theme.dp(20), Theme.dp(20), Theme.dp(20), Theme.dp(20));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(Ui.rounded(Theme.PANEL, accent, 6, 3));
        card.setPadding(Theme.dp(24), Theme.dp(28), Theme.dp(24), Theme.dp(24));

        card.addView(centered(Ui.text(this, lang.displayName().toUpperCase() + "  ·  NIVEL " + number, 13, lang.color(), true)));
        card.addView(centered(Ui.text(this, success ? "¡NIVEL COMPLETADO!" : "¡SIN VIDAS!", 25, accent, true)),
                Ui.margins(wrap(), 0, 12, 0, 0));
        TextView sub = Ui.text(this, success && level != null ? level.title() : "Repasa y vuelve a intentarlo",
                16, Theme.TEXT, false);
        sub.setGravity(Gravity.CENTER);
        card.addView(sub, Ui.margins(wrap(), 0, 6, 0, 24));

        StarsView sv = new StarsView(this, success ? stars : 0, 5f);
        card.addView(sv, Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (success) {
            TextView xpText = Ui.text(this, "+" + xp + " XP", 22, Theme.GOLD, true);
            card.addView(centered(xpText), Ui.margins(wrap(), 0, 16, 0, 0));
        }

        View gap = new View(this);
        card.addView(gap, Ui.lp(1, Theme.dp(28)));

        Runnable toPath = this::finish;
        if (success) {
            if (nextLevel != null) {
                card.addView(button("SIGUIENTE NIVEL", Theme.GREEN, Theme.GREEN_DARK, Theme.GREEN, Theme.INK, () -> {
                    startActivity(new Intent(this, LessonActivity.class)
                            .putExtra(PathActivity.EXTRA_LANG, lang.name())
                            .putExtra(LessonActivity.EXTRA_LEVEL, nextLevel.number()));
                    finish();
                }));
                card.addView(button("VOLVER AL CAMINO", Theme.PANEL_HI, Theme.BG, Theme.LINE, Theme.TEXT, toPath));
            } else {
                card.addView(button("VOLVER AL CAMINO", Theme.GREEN, Theme.GREEN_DARK, Theme.GREEN, Theme.INK, toPath));
            }
        } else {
            card.addView(button("REINTENTAR", Theme.BLUE, Theme.BLUE_DARK, Theme.BLUE, Theme.INK, () -> {
                startActivity(new Intent(this, LessonActivity.class)
                        .putExtra(PathActivity.EXTRA_LANG, lang.name())
                        .putExtra(LessonActivity.EXTRA_LEVEL, number));
                finish();
            }));
            card.addView(button("VOLVER AL CAMINO", Theme.PANEL_HI, Theme.BG, Theme.LINE, Theme.TEXT, toPath));
        }

        center.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(center, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private static LinearLayout.LayoutParams wrap() {
        return Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static TextView centered(TextView t) {
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private PixelButton button(String text, int face, int shadow, int border, int fg, Runnable r) {
        PixelButton b = new PixelButton(this, text, face, shadow, border, fg).textSize(16);
        b.setOnClickListener(v -> r.run());
        b.setLayoutParams(Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 4, 0, 4));
        return b;
    }
}
