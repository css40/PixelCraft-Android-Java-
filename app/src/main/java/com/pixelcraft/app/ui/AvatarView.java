package com.pixelcraft.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Avatar pixel-art; su color cambia cada vez que subes de nivel de jugador. */
public class AvatarView extends View {
    private static final String[] FACE = {
        ".######.",
        "########",
        "##k##k##",
        "########",
        "#k####k#",
        "##kkkk##",
        ".######."};
    private static final int[] COLORS = {
        Theme.GREEN, Theme.BLUE, Theme.ORANGE, 0xFFB070C0, 0xFFD66E9F, Theme.GOLD};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int color;

    public AvatarView(Context ctx, int playerLevel) {
        super(ctx);
        color = COLORS[(Math.max(1, playerLevel) - 1) % COLORS.length];
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(Theme.dp(88), Theme.dp(88));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        PixelArt.box(c, paint, 0, Theme.dp(5), w, h, Theme.mix(color, 0xFF000000, 0.45f), 0, 0, Theme.dp(8));
        PixelArt.box(c, paint, 0, 0, w, h - Theme.dp(5), Theme.PANEL_HI, color, Theme.dp(3), Theme.dp(8));
        PixelArt.drawCentered(c, paint, FACE, w / 2f, (h - Theme.dp(5)) / 2f, Theme.dp(6), color);
    }
}
