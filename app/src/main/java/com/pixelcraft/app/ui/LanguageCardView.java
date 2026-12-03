package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;

import com.pixelcraft.app.model.Language;

/** Tarjeta de un lenguaje: icono, nombre, descripción y progreso. */
public class LanguageCardView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Language language;
    private final int levels, done;
    private final Bitmap icon;

    public LanguageCardView(Context ctx, Language language, int levels, int done) {
        super(ctx);
        this.language = language;
        this.levels = levels;
        this.done = done;
        this.icon = BitmapFactory.decodeResource(ctx.getResources(), Ui.iconRes(ctx, language));
        setClickable(true);
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(Theme.dp(150), w), Theme.dp(200));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float pad = Theme.dp(14);
        float lift = isPressed() ? Theme.dp(4) : 0;
        float boxH = Theme.dp(190);
        float top = Theme.dp(2) + lift;

        // el borde inferior de color le da "profundidad" a la tarjeta
        PixelArt.box(c, paint, 0, top + Theme.dp(5), w, top + boxH, language.dark(), 0, 0, Theme.dp(6));
        PixelArt.box(c, paint, 0, top, w, top + boxH - Theme.dp(5), isPressed() ? Theme.PANEL_HI : Theme.PANEL,
                Theme.mix(Theme.LINE, language.color(), isPressed() ? 1f : 0.25f), Theme.dp(3), Theme.dp(6));

        float size = Theme.dp(46);
        if (icon != null) {
            c.drawBitmap(icon, null, new RectF(pad, top + pad, pad + size, top + pad + size), paint);
        }

        tp.setTypeface(Theme.MONO_BOLD);
        tp.setTextSize(Theme.sp(19));
        tp.setColor(Theme.TEXT);
        c.drawText(language.displayName(), pad, top + pad + size + Theme.dp(26), tp);

        tp.setTypeface(Theme.SANS_BOLD);
        tp.setTextSize(Theme.sp(11.5f));
        tp.setColor(Theme.TEXT_DIM);
        int tw = (int) (w - 2 * pad);
        StaticLayout sl = StaticLayout.Builder.obtain(language.tagline(), 0, language.tagline().length(), tp, tw)
                .setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).build();
        c.save();
        c.translate(pad, top + pad + size + Theme.dp(34));
        sl.draw(c);
        c.restore();

        // progreso: barrita + "2/5"
        float by = top + boxH - Theme.dp(5) - pad - Theme.dp(8);
        float barW = w - 2 * pad - Theme.dp(34);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Theme.BG);
        c.drawRect(pad, by, pad + barW, by + Theme.dp(8), paint);
        paint.setColor(language.color());
        float frac = levels == 0 ? 0 : (float) done / levels;
        c.drawRect(pad, by, pad + barW * frac, by + Theme.dp(8), paint);
        tp.setTypeface(Theme.MONO_BOLD);
        tp.setTextSize(Theme.sp(12));
        tp.setColor(done == levels && levels > 0 ? Theme.GREEN : Theme.TEXT_DIM);
        c.drawText(done + "/" + levels, pad + barW + Theme.dp(8), by + Theme.dp(9), tp);
    }

    @Override
    public void setPressed(boolean p) { super.setPressed(p); invalidate(); }
}
