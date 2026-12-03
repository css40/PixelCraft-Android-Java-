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
import android.widget.Toast;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;
import com.pixelcraft.app.model.LevelRepository;

import java.util.List;

/** El camino de niveles de un lenguaje. */
public class PathActivity extends Activity {
    public static final String EXTRA_LANG = "lang";

    private PixelBackdrop root;
    private Language language;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        language = Language.valueOf(getIntent().getStringExtra(EXTRA_LANG));
        root = new PixelBackdrop(this);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        build(); // al volver de una lección, el camino se actualiza
    }

    private void build() {
        root.removeAllViews();
        GameState gs = Ui.state(this);
        List<Level> levels = LevelRepository.forLanguage(Ui.levels(), language);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.addView(Ui.topBar(this, language.displayName(), language.color(), this::finish, gs));

        // banner con el avance
        int done = gs.completedLevels(language);
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setBackground(Ui.rounded(Theme.PANEL, Theme.mix(Theme.LINE, language.color(), 0.4f), 4, 2));
        banner.setPadding(Theme.dp(16), Theme.dp(12), Theme.dp(16), Theme.dp(14));
        TextView tag = Ui.text(this, language.tagline(), 13, Theme.TEXT, false);
        banner.addView(tag);
        LinearLayout stats = new LinearLayout(this);
        stats.setGravity(Gravity.CENTER_VERTICAL);
        TextView lv = Ui.text(this, done + "/" + levels.size() + " niveles", 12, Theme.GREEN, true);
        TextView st = Ui.text(this, gs.totalStars(language) + "/" + levels.size() * 3 + " ★", 12, Theme.GOLD, true);
        stats.addView(lv, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(st);
        banner.addView(stats, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 10, 0, 6));
        ProgressBarView bar = new ProgressBarView(this, 14, Theme.GREEN);
        bar.setValueNow(levels.isEmpty() ? 0 : done / (float) levels.size());
        banner.addView(bar, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(Theme.dp(16), Theme.dp(4), Theme.dp(16), Theme.dp(4));
        page.addView(banner, blp);

        PathView path = new PathView(this, language, levels, gs, (level, locked) -> {
            if (locked) {
                Toast.makeText(this, "Completa el nivel anterior para desbloquearlo", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, LessonActivity.class)
                        .putExtra(PathActivity.EXTRA_LANG, language.name())
                        .putExtra(LessonActivity.EXTRA_LEVEL, level.number()));
            }
        });
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(path);
        page.addView(scroll, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // deja el nivel actual a la vista
        scroll.post(() -> scroll.scrollTo(0, Math.max(0, path.currentCenterY() - scroll.getHeight() / 2)));
    }
}
