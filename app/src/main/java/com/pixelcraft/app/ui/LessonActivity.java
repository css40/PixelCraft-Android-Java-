package com.pixelcraft.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.pixelcraft.app.game.GameState;
import com.pixelcraft.app.game.LessonSession;
import com.pixelcraft.app.model.Exercise;
import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;
import com.pixelcraft.app.model.LevelRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Una lección: completa el hueco del código escribiendo (o tocando una pista).
 * Si fallas, el ejercicio vuelve al final de la cola y pierdes una vida.
 */
public class LessonActivity extends Activity {
    public static final String EXTRA_LEVEL = "level";

    private GameState gs;
    private Language lang;
    private Level level;
    private LessonSession session;
    private Exercise current;
    private boolean answered;

    private ProgressBarView progress;
    private HeartsView hearts;
    private TextView instruction;
    private CodeEditorView editor;
    private EditText answerField;
    private LinearLayout chipsBox;
    private TextView hintToggle;
    private final List<PixelButton> chips = new ArrayList<>();

    private LinearLayout feedback;
    private View feedbackLine;
    private TextView feedbackTitle, feedbackBody;
    private PixelButton action;
    private boolean ignoreTextChange;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        gs = Ui.state(this);
        lang = Language.valueOf(getIntent().getStringExtra(PathActivity.EXTRA_LANG));
        int number = getIntent().getIntExtra(EXTRA_LEVEL, 1);
        for (Level l : LevelRepository.forLanguage(Ui.levels(), lang)) {
            if (l.number() == number) level = l;
        }
        session = new LessonSession(level);
        buildUi();
        loadExercise();
    }

    // ---------------------------------------------------------------- construcción

    private void buildUi() {
        PixelBackdrop root = new PixelBackdrop(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        // barra superior: salir, progreso, vidas
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(Theme.dp(16), Theme.dp(12), Theme.dp(16), Theme.dp(8));
        IconButton close = new IconButton(this, PixelArt.CROSS, Theme.TEXT_DIM);
        close.setOnClickListener(v -> confirmExit());
        top.addView(close);
        progress = new ProgressBarView(this, 18, Theme.GREEN);
        top.addView(progress, Ui.margins(Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 14, 0, 14, 0));
        hearts = new HeartsView(this, LessonSession.MAX_LIVES);
        top.addView(hearts);
        page.addView(top);

        // contenido desplazable
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Theme.dp(20), Theme.dp(12), Theme.dp(20), Theme.dp(16));

        TextView tag = Ui.text(this, lang.displayName().toUpperCase() + "  ·  NIVEL " + level.number()
                + "  ·  " + level.title().toUpperCase(), 12, lang.color(), true);
        col.addView(tag);

        instruction = Ui.text(this, "", 21, Theme.TEXT, false);
        instruction.setLineSpacing(Theme.dp(2), 1f);
        col.addView(instruction, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 8, 0, 18));

        editor = new CodeEditorView(this);
        editor.setLanguage(lang);
        col.addView(editor, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // campo de respuesta
        answerField = new EditText(this);
        answerField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        answerField.setMaxLines(1);
        answerField.setImeOptions(EditorInfo.IME_ACTION_DONE);
        answerField.setTypeface(Theme.MONO_BOLD);
        answerField.setTextSize(19);
        answerField.setTextColor(Theme.TEXT);
        answerField.setHint("Escribe lo que va en el hueco");
        answerField.setHintTextColor(Theme.mix(Theme.TEXT_DIM, Theme.BG, 0.35f));
        answerField.setBackground(Ui.rounded(Theme.EDITOR, Theme.BLUE_DARK, 6, 2));
        answerField.setPadding(Theme.dp(14), Theme.dp(12), Theme.dp(14), Theme.dp(12));
        answerField.setOnEditorActionListener((v, id, e) -> { onAction(); return true; });
        answerField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            @Override public void afterTextChanged(Editable s) { if (!ignoreTextChange) onTypedChanged(); }
        });
        col.addView(answerField, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 16, 0, 0));

        // pistas
        LinearLayout hintRow = new LinearLayout(this);
        hintRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView hintLabel = Ui.text(this, "PISTAS", 12, Theme.TEXT_DIM, true);
        hintRow.addView(hintLabel, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hintToggle = Ui.text(this, "", 12, Theme.BLUE, true);
        hintToggle.setPadding(Theme.dp(10), Theme.dp(8), Theme.dp(10), Theme.dp(8));
        hintToggle.setOnClickListener(v -> { gs.setHints(!gs.isHints()); applyHints(); });
        hintRow.addView(hintToggle);
        col.addView(hintRow, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 14, 0, 4));

        chipsBox = new LinearLayout(this);
        chipsBox.setOrientation(LinearLayout.VERTICAL);
        col.addView(chipsBox, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll.addView(col);
        page.addView(scroll, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // barra inferior de resultado
        feedback = new LinearLayout(this);
        feedback.setOrientation(LinearLayout.VERTICAL);
        feedbackLine = new View(this);
        feedback.addView(feedbackLine, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Theme.dp(4)));
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(Theme.dp(20), Theme.dp(12), Theme.dp(20), Theme.dp(14));
        feedbackTitle = Ui.text(this, "", 18, Theme.TEXT_DIM, true);
        feedbackBody = Ui.text(this, "", 14, Theme.TEXT_DIM, false);
        feedbackBody.setTypeface(android.graphics.Typeface.DEFAULT);
        inner.addView(feedbackTitle);
        inner.addView(feedbackBody, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 4, 0, 10));
        action = new PixelButton(this, "COMPROBAR", Theme.GREEN, Theme.GREEN_DARK, Theme.INK).textSize(17);
        action.setOnClickListener(v -> onAction());
        inner.addView(action, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        feedback.addView(inner);
        page.addView(feedback, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        applyHints();
    }

    // ---------------------------------------------------------------- flujo

    private void loadExercise() {
        current = session.current();
        answered = false;
        instruction.setText(current.instruction());

        ignoreTextChange = true;
        answerField.setText("");
        ignoreTextChange = false;
        answerField.setEnabled(true);
        answerField.setBackground(Ui.rounded(Theme.EDITOR, Theme.BLUE_DARK, 6, 2));
        editor.setFrame(Theme.LINE);
        refreshCode(CodeHighlighter.NEUTRAL);

        // pistas en orden aleatorio, en filas de 2
        List<String> options = new ArrayList<>(current.options());
        Collections.shuffle(options);
        chipsBox.removeAllViews();
        chips.clear();
        LinearLayout row = null;
        for (int i = 0; i < options.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                chipsBox.addView(row, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            String option = options.get(i);
            PixelButton chip = new PixelButton(this, option, Theme.PANEL_HI, Theme.BG, Theme.LINE, Theme.TEXT)
                    .textSize(15).heightDp(44);
            chip.setOnClickListener(v -> {
                if (answered) return;
                answerField.setText(option);
                answerField.setSelection(option.length());
            });
            chips.add(chip);
            row.addView(chip, Ui.margins(Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 4, 0, 4, 2));
        }

        showFeedback(0, "Escribe tu respuesta", "Completa el hueco del código. Si te atoras, toca una pista.");
        action.setText("COMPROBAR");
        action.setColors(Theme.GREEN, Theme.GREEN_DARK, Theme.GREEN, Theme.INK);
        action.setEnabled(false);
        hearts.setLives(session.lives());
        progress.setValue((float) session.progress());

        answerField.requestFocus();
        showKeyboard();
    }

    private void onTypedChanged() {
        if (answered) return;
        String typed = answerField.getText().toString().trim();
        action.setEnabled(!typed.isEmpty());
        refreshCode(CodeHighlighter.NEUTRAL);
        for (PixelButton c : chips) {
            boolean sel = c.getText().equals(typed);
            c.setColors(sel ? Theme.BLUE_BG : Theme.PANEL_HI, Theme.BG, sel ? Theme.BLUE : Theme.LINE,
                    sel ? Theme.BLUE : Theme.TEXT);
        }
    }

    private void onAction() {
        if (!answered) {
            if (answerField.getText().toString().trim().isEmpty()) return;
            checkAnswer();
        } else if (session.failed() || session.finished()) {
            finishLesson();
        } else {
            loadExercise();
        }
    }

    private void checkAnswer() {
        answered = true;
        String typed = answerField.getText().toString().trim();
        boolean ok = session.submit(typed);
        answerField.setEnabled(false);
        hideKeyboard();
        editor.setFrame(ok ? Theme.GREEN_DARK : Theme.RED_DARK);
        refreshCode(ok ? CodeHighlighter.CORRECT : CodeHighlighter.WRONG);
        answerField.setBackground(Ui.rounded(ok ? Theme.GREEN_BG : Theme.RED_BG, ok ? Theme.GREEN_DARK : Theme.RED_DARK, 6, 2));
        for (PixelButton c : chips) {
            boolean mine = c.getText().equals(typed);
            if (mine) c.setColors(ok ? Theme.GREEN_BG : Theme.RED_BG, Theme.BG, ok ? Theme.GREEN : Theme.RED, ok ? Theme.GREEN : Theme.RED);
            else c.setColors(Theme.PANEL_HI, Theme.BG, Theme.LINE, Theme.TEXT);
        }
        hearts.setLives(session.lives());
        progress.setValue((float) session.progress());
        if (!ok) action.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);

        if (ok) showFeedback(1, "¡CORRECTO!", current.explanation());
        else showFeedback(2, "Respuesta: " + current.displayAnswer(), current.explanation());
        boolean last = session.failed() || session.finished();
        action.setText(last ? "TERMINAR" : "CONTINUAR");
        int fg = ok ? Theme.GREEN : Theme.RED;
        action.setColors(fg, ok ? Theme.GREEN_DARK : Theme.RED_DARK, fg, Theme.INK);
        action.setEnabled(true);
    }

    private void finishLesson() {
        boolean success = !session.failed();
        if (success) gs.completeLevel(level, session.stars(), session.xpEarned());
        startActivity(new Intent(this, ResultActivity.class)
                .putExtra(PathActivity.EXTRA_LANG, lang.name())
                .putExtra(LessonActivity.EXTRA_LEVEL, level.number())
                .putExtra(ResultActivity.EXTRA_SUCCESS, success)
                .putExtra(ResultActivity.EXTRA_STARS, session.stars())
                .putExtra(ResultActivity.EXTRA_XP, session.xpEarned()));
        finish();
    }

    // ---------------------------------------------------------------- apoyo

    private void refreshCode(int state) {
        editor.setCode(CodeHighlighter.build(current.code(), lang,
                answerField.getText().toString().trim(), current.answer(), state));
    }

    /** kind: 0 neutro, 1 acierto, 2 error. */
    private void showFeedback(int kind, String title, String body) {
        int bg = kind == 1 ? Theme.GREEN_BG : kind == 2 ? Theme.RED_BG : Theme.PANEL;
        int line = kind == 1 ? Theme.GREEN_DARK : kind == 2 ? Theme.RED_DARK : Theme.LINE;
        int fg = kind == 1 ? Theme.GREEN : kind == 2 ? Theme.RED : Theme.TEXT_DIM;
        feedback.setBackgroundColor(bg);
        feedbackLine.setBackgroundColor(line);
        feedbackTitle.setText(title);
        feedbackTitle.setTextColor(fg);
        feedbackBody.setText(body);
        feedbackBody.setTextColor(kind == 0 ? Theme.TEXT_DIM : Theme.mix(fg, 0xFFFFFFFF, 0.35f));
    }

    private void applyHints() {
        boolean on = gs.isHints();
        chipsBox.setVisibility(on ? View.VISIBLE : View.GONE);
        hintToggle.setText(on ? "OCULTAR" : "MOSTRAR");
    }

    private void showKeyboard() {
        answerField.post(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(answerField, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(answerField.getWindowToken(), 0);
    }

    private void confirmExit() {
        new AlertDialog.Builder(this)
                .setTitle("¿Salir de la lección?")
                .setMessage("Perderás el avance de este nivel.")
                .setPositiveButton("Salir", (d, w) -> finish())
                .setNegativeButton("Seguir", null)
                .show();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() { confirmExit(); }
}
