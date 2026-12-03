package dev.propulsionteam.computed.editor;

import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.FilterBlurMode;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.MaskFilter;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.PaintMode;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;

final class Draw implements AutoCloseable {
    final Paint paint = new Paint();

    static int withAlpha(int argb, float alpha) {
        int a = Math.round(((argb >>> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    void fillRect(Canvas c, float x, float y, float w, float h, int color) {
        paint.reset();
        paint.setColor(color);
        c.drawRect(Rect.makeXYWH(x, y, Math.max(0f, w), Math.max(0f, h)), paint);
    }

    void strokeRect(Canvas c, float x, float y, float w, float h, int color, float stroke) {
        paint.reset();
        paint.setMode(PaintMode.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(color);
        c.drawRect(Rect.makeXYWH(x + 0.5f, y + 0.5f, Math.max(0f, w - 1), Math.max(0f, h - 1)), paint);
    }

    void fillRRect(Canvas c, float x, float y, float w, float h, float r, int color) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        c.drawRRect(RRect.makeXYWH(x, y, w, h, r), paint);
    }

    void strokeRRect(Canvas c, float x, float y, float w, float h, float r, int color, float stroke) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setMode(PaintMode.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(color);
        c.drawRRect(RRect.makeXYWH(x + 0.5f, y + 0.5f, Math.max(0f, w - 1), Math.max(0f, h - 1), r), paint);
    }

    void shadow(Canvas c, float x, float y, float w, float h, float r, int color) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        try (MaskFilter blur = MaskFilter.makeBlur(FilterBlurMode.NORMAL, 4f)) {
            paint.setMaskFilter(blur);
            c.drawRRect(RRect.makeXYWH(x, y, w, h, r), paint);
        }
    }

    void line(Canvas c, float x0, float y0, float x1, float y1, int color, float stroke, boolean aa) {
        paint.reset();
        paint.setAntiAlias(aa);
        paint.setMode(PaintMode.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(color);
        c.drawLine(x0, y0, x1, y1, paint);
    }

    void circle(Canvas c, float x, float y, float r, int color, boolean stroke, float strokeWidth) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        if (stroke) {
            paint.setMode(PaintMode.STROKE);
            paint.setStrokeWidth(strokeWidth);
        }
        c.drawCircle(x, y, r, paint);
    }

    void text(Canvas c, String text, Font f, float x, float cy, int color, boolean rightAlign) {
        var m = f.getMetrics();
        float baseline = cy - (m.getAscent() + m.getDescent()) / 2f;
        float px = rightAlign ? x - f.measureTextWidth(text) : x;
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        c.drawString(text, px, baseline, f, paint);
    }

    @Override
    public void close() {
        paint.close();
    }
}
