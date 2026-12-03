package com.pixelcraft.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.LevelRepository;

/** Elige un lenguaje. Muestra tu nivel de jugador, racha y XP. */
public class LanguagesActivity extends Activity {
    private PixelBackdrop root;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new PixelBackdrop(this);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        build(); // se reconstruye al volver para reflejar el progreso nuevo
    }

    private void build() {
        root.removeAllViews();
        GameState gs = Ui.state(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(Ui.topBar(this, "Lenguajes", Theme.TEXT, this::finish, gs));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(Theme.dp(16), Theme.dp(4), Theme.dp(16), Theme.dp(24));

        // tarjeta de nivel del jugador
        LinearLayout player = new LinearLayout(this);
        player.setOrientation(LinearLayout.VERTICAL);
        player.setBackground(Ui.rounded(Theme.PANEL, Theme.LINE, 4, 2));
        player.setPadding(Theme.dp(16), Theme.dp(14), Theme.dp(16), Theme.dp(16));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView lvl = Ui.text(this, "NIVEL " + gs.getPlayerLevel(), 20, Theme.GOLD, true);
        TextView xp = Ui.text(this, gs.getXpInLevel() + "/" + GameState.XP_PER_PLAYER_LEVEL + " XP", 13, Theme.TEXT_DIM, true);
        row.addView(lvl, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(xp);
        player.addView(row);
        ProgressBarView bar = new ProgressBarView(this, 16, Theme.GOLD);
        bar.setValueNow(gs.getXpInLevel() / (float) GameState.XP_PER_PLAYER_LEVEL);
        player.addView(bar, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 10, 0, 0));
        TextView tip = Ui.text(this, "Cada nivel completado te da XP. ¡Juega cada día para mantener tu racha!", 12, Theme.TEXT_DIM, false);
        player.addView(tip, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 10, 0, 0));
        body.addView(player, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, 16));

        // cuadrícula de 2 columnas
        Language[] langs = Language.values();
        for (int i = 0; i < langs.length; i += 2) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int k = 0; k < 2; k++) {
                LinearLayout.LayoutParams lp = Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(Theme.dp(5), Theme.dp(4), Theme.dp(5), Theme.dp(4));
                if (i + k < langs.length) r.addView(card(langs[i + k], gs), lp);
                else r.addView(new android.view.View(this), lp);
            }
            body.addView(r);
        }
        scroll.addView(body);
        page.addView(scroll, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private LanguageCardView card(Language lang, GameState gs) {
        int total = LevelRepository.forLanguage(Ui.levels(), lang).size();
        LanguageCardView v = new LanguageCardView(this, lang, total, gs.completedLevels(lang));
        v.setOnClickListener(x -> startActivity(new Intent(this, PathActivity.class)
                .putExtra(PathActivity.EXTRA_LANG, lang.name())));
        return v;
    }
}
