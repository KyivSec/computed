package dev.propulsionteam.computed.editor;

import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.PaintMode;
import io.github.humbleui.skija.PaintStrokeCap;
import io.github.humbleui.skija.Path;
import io.github.humbleui.skija.PathBuilder;
import io.github.humbleui.skija.PathEffect;

final class WireRenderer {
    private static final float WIDTH = 2.4f;
    private static final int CONNECTED_ALPHA = 0x66;
    private static final int PENDING_ALPHA = 0xAA;
    private static final float[] DASH = {5f, 15f};

    private static final float PULSE_SPEED = 36f;

    private WireRenderer() {}

    static float phase(long millis) {
        return (millis % 100000L) / 1000f * PULSE_SPEED;
    }

    static void draw(Draw d, Canvas c, float x0, float y0, float x1, float y1, int color, float phase,
            boolean animate) {
        float dx = Math.max(40f, Math.abs(x1 - x0) * 0.5f);
        try (PathBuilder builder = new PathBuilder();
                Path wire = builder.moveTo(x0, y0).cubicTo(x0 + dx, y0, x1 - dx, y1, x1, y1).build()) {
            d.paint.reset();
            d.paint.setAntiAlias(true);
            d.paint.setMode(PaintMode.STROKE);
            d.paint.setStrokeCap(PaintStrokeCap.ROUND);
            d.paint.setStrokeWidth(WIDTH);
            d.paint.setColor(Draw.withAlpha(color, (animate ? CONNECTED_ALPHA : PENDING_ALPHA) / 255f));
            c.drawPath(wire, d.paint);
            if (animate) {
                try (PathEffect dash = PathEffect.makeDash(DASH, -phase)) {
                    d.paint.setPathEffect(dash);
                    d.paint.setColor(color);
                    c.drawPath(wire, d.paint);
                }
            }
        }
    }
}
