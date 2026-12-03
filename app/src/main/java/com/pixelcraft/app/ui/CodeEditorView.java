package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.pixelcraft.app.model.Language;

/** Ventana de código estilo editor: barra con puntos, nombre del archivo y el código coloreado. */
public class CodeEditorView extends LinearLayout {
    private final TextView code;
    private final TextView fileName;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int frame = Theme.LINE;

    public CodeEditorView(Context ctx) {
        super(ctx);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        int b = Theme.dp(3);
        setPadding(b, b, b, b);

        LinearLayout title = new LinearLayout(ctx);
        title.setOrientation(HORIZONTAL);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setBackgroundColor(Theme.PANEL);
        title.setPadding(Theme.dp(12), Theme.dp(8), Theme.dp(12), Theme.dp(8));
        int[] dots = {Theme.RED, Theme.GOLD, Theme.GREEN};
        for (int d : dots) {
            View dot = new View(ctx);
            dot.setBackgroundColor(d);
            LayoutParams lp = new LayoutParams(Theme.dp(9), Theme.dp(9));
            lp.rightMargin = Theme.dp(6);
            title.addView(dot, lp);
        }
        fileName = Ui.text(ctx, "main", 12, Theme.TEXT_DIM, true);
        LayoutParams flp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.leftMargin = Theme.dp(8);
        title.addView(fileName, flp);
        addView(title, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        code = new TextView(ctx);
        code.setTypeface(Theme.MONO);
        code.setTextSize(16.5f);
        code.setTextColor(Theme.TEXT);
        code.setLineSpacing(Theme.dp(6), 1f);
        code.setHorizontallyScrolling(true);
        code.setPadding(Theme.dp(16), Theme.dp(16), Theme.dp(16), Theme.dp(16));
        code.setBackgroundColor(Theme.EDITOR);
        HorizontalScrollView hs = new HorizontalScrollView(ctx);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setFillViewport(true);
        hs.setBackgroundColor(Theme.EDITOR);
        hs.addView(code);
        addView(hs, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public void setLanguage(Language lang) {
        fileName.setText("main." + lang.extension());
    }

    public void setCode(CharSequence spannable) { code.setText(spannable); }

    public void setFrame(int color) { frame = color; invalidate(); }

    @Override
    protected void onDraw(Canvas c) {
        paint.setColor(frame);
        c.drawRect(0, 0, getWidth(), getHeight(), paint);
    }
}
