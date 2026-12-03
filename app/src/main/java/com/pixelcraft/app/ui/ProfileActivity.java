package com.pixelcraft.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.game.Medal;
import com.pixelcraft.app.model.Level;

import java.util.List;

/** Perfil: nivel, racha de días, estadísticas y medallas. */
public class ProfileActivity extends Activity {
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;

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
        build();
    }

    private void build() {
        root.removeAllViews();
        GameState gs = Ui.state(this);
        List<Level> levels = Ui.levels();

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(Ui.topBar(this, "Mi perfil", Theme.GOLD, this::finish, gs));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(Theme.dp(16), Theme.dp(4), Theme.dp(16), Theme.dp(28));

        body.addView(heroCard(gs), Ui.lp(MATCH, WRAP));

        body.addView(section("RACHA"), Ui.margins(Ui.lp(MATCH, WRAP), 4, 22, 0, 8));
        body.addView(streakCard(gs), Ui.lp(MATCH, WRAP));

        body.addView(section("ESTADÍSTICAS"), Ui.margins(Ui.lp(MATCH, WRAP), 4, 22, 0, 8));
        body.addView(statRow(
                new StatTile(this, PixelArt.GEM, Theme.BLUE, String.valueOf(gs.getXp()), "XP total"),
                new StatTile(this, PixelArt.CHECK, Theme.GREEN, gs.totalCompletedLevels() + "/" + levels.size(), "Niveles")));
        body.addView(statRow(
                new StatTile(this, PixelArt.STAR, Theme.GOLD, String.valueOf(gs.totalStars()), "Estrellas"),
                new StatTile(this, PixelArt.TROPHY, Theme.ORANGE, String.valueOf(gs.getBestStreak()), "Mejor racha")));

        int won = 0;
        for (Medal m : Medal.values()) if (m.unlocked(gs, levels)) won++;
        body.addView(section("MEDALLAS  " + won + "/" + Medal.values().length),
                Ui.margins(Ui.lp(MATCH, WRAP), 4, 22, 0, 8));
        body.addView(medalGrid(gs, levels), Ui.lp(MATCH, WRAP));

        scroll.addView(body);
        page.addView(scroll, Ui.lp(MATCH, 0, 1f));
        root.addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    // ---------------------------------------------------------------- secciones

    private LinearLayout heroCard(GameState gs) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(Theme.PANEL, Theme.LINE, 6, 2));
        card.setPadding(Theme.dp(16), Theme.dp(16), Theme.dp(16), Theme.dp(16));

        card.addView(new AvatarView(this, gs.getPlayerLevel()), Ui.lp(WRAP, WRAP));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView name = Ui.text(this, gs.getName() + "  ✎", 20, Theme.TEXT, true);
        name.setSingleLine(true);
        name.setOnClickListener(v -> askName(gs));
        info.addView(name);

        TextView level = Ui.text(this, "NIVEL " + gs.getPlayerLevel(), 14, Theme.GOLD, true);
        info.addView(level, Ui.margins(Ui.lp(WRAP, WRAP), 0, 4, 0, 10));

        ProgressBarView bar = new ProgressBarView(this, 16, Theme.GOLD);
        bar.setValueNow(gs.getXpInLevel() / (float) GameState.XP_PER_PLAYER_LEVEL);
        info.addView(bar, Ui.lp(MATCH, WRAP));

        int missing = GameState.XP_PER_PLAYER_LEVEL - gs.getXpInLevel();
        TextView xp = Ui.text(this, "Te faltan " + missing + " XP para el nivel " + (gs.getPlayerLevel() + 1),
                12, Theme.TEXT_DIM, false);
        info.addView(xp, Ui.margins(Ui.lp(WRAP, WRAP), 0, 8, 0, 0));

        card.addView(info, Ui.margins(Ui.lp(0, WRAP, 1f), 16, 0, 0, 0));
        return card;
    }

    private LinearLayout streakCard(GameState gs) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.rounded(Theme.PANEL, Theme.mix(Theme.LINE, Theme.ORANGE, 0.4f), 6, 2));
        card.setPadding(Theme.dp(16), Theme.dp(16), Theme.dp(16), Theme.dp(16));

        int streak = gs.getStreak();
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(new SpriteView(this, PixelArt.FLAME, streak > 0 ? Theme.ORANGE : Theme.LINE, 5), Ui.lp(WRAP, WRAP));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, streak + (streak == 1 ? " día" : " días"), 26,
                streak > 0 ? Theme.ORANGE : Theme.TEXT_DIM, true));
        String msg = gs.playedOn(0) ? "¡Hoy ya sumaste! Vuelve mañana."
                : streak > 0 ? "Completa un nivel hoy para no perder tu racha."
                : "Completa un nivel hoy para empezar una racha.";
        texts.addView(Ui.text(this, msg, 12, Theme.TEXT_DIM, false), Ui.margins(Ui.lp(WRAP, WRAP), 0, 4, 0, 0));
        top.addView(texts, Ui.margins(Ui.lp(0, WRAP, 1f), 16, 0, 0, 0));
        card.addView(top, Ui.lp(MATCH, WRAP));

        boolean[] played = new boolean[7];
        for (int i = 0; i < 7; i++) played[i] = gs.playedOn(6 - i);
        card.addView(new StreakWeekView(this, played), Ui.margins(Ui.lp(MATCH, WRAP), 0, 16, 0, 0));
        return card;
    }

    private LinearLayout statRow(StatTile a, StatTile b) {
        LinearLayout row = new LinearLayout(this);
        row.addView(a, Ui.margins(Ui.lp(0, WRAP, 1f), 0, 0, 5, 10));
        row.addView(b, Ui.margins(Ui.lp(0, WRAP, 1f), 5, 0, 0, 10));
        return row;
    }

    private LinearLayout medalGrid(GameState gs, List<Level> levels) {
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        Medal[] all = Medal.values();
        for (int i = 0; i < all.length; i += 3) {
            LinearLayout row = new LinearLayout(this);
            for (int k = 0; k < 3; k++) {
                if (i + k < all.length) {
                    Medal m = all[i + k];
                    boolean on = m.unlocked(gs, levels);
                    MedalView v = new MedalView(this, m, on);
                    v.setOnClickListener(x -> new AlertDialog.Builder(this)
                            .setTitle(m.title())
                            .setMessage(m.description() + "\n\n" + (on ? "¡Medalla conseguida!" : "Aún no la tienes."))
                            .setPositiveButton("OK", null)
                            .show());
                    row.addView(v, Ui.lp(0, WRAP, 1f));
                } else {
                    row.addView(new android.view.View(this), Ui.lp(0, 1, 1f));
                }
            }
            grid.addView(row, Ui.lp(MATCH, WRAP));
        }
        return grid;
    }

    private TextView section(String title) {
        return Ui.text(this, title, 13, Theme.TEXT_DIM, true);
    }

    private void askName(GameState gs) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(14)});
        input.setText(gs.getName());
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(this)
                .setTitle("Tu nombre")
                .setView(input)
                .setPositiveButton("Guardar", (d, w) -> { gs.setName(input.getText().toString()); build(); })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
