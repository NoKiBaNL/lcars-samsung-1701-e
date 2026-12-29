package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Draws the building blocks of the style: segments, elbows, symbols and text.
 * All sizes are in dp, because the caller scales the canvas once.
 */
final class Console {
    static final float GAP = 4;
    /** For "dimmed": every segment. */
    static final int ALL = -2;
    private static Typeface font;

    final Canvas canvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    /** The segment that dims, ALL, or -1 for none. Used by the moving wallpaper. */
    int dimmed = -1;
    /** 0 is the normal colour, 1 is black. */
    float dimming;
    /** From 0 to 1: the place of the light that travels through all segments, or -1 for no light. */
    float signal = -1;
    /** How many segments the light has to pass. */
    int total;
    private int count;

    Console(Context context, Canvas canvas) {
        this.canvas = canvas;
        paint.setTypeface(font(context));
    }

    /** Reads the font once and shares it, because reading it for every widget would be slow. */
    static synchronized Typeface font(Context context) {
        if (font == null) font = Typeface.createFromAsset(context.getAssets(), "antonio.ttf");
        return font;
    }

    /** How many segments have been drawn. */
    int segments() {
        return count;
    }

    /** Counts the segment and sets its colour. Counting makes it possible to dim one of them. */
    private void nextSegment(int color) {
        boolean dim = dimmed == ALL || dimmed == count;
        if (signal >= 0 && total > 0) {
            // The light fades out behind it, so it glides and never flashes
            float behind = ((signal - (float) count / total) % 1 + 1) % 1;
            float light = Math.min(1, Math.max(0, 1 - behind * 4) + Math.max(0, 1 - (1 - behind) * 10));
            color = light > 0.5f ? mix(color, 0xFFFFFFFF, (light - 0.5f) * 0.7f) : mix(color, Palette.BACKGROUND, 0.16f - light * 0.32f);
        }
        count++;
        paint.setColor(dim ? mix(color, Palette.BACKGROUND, dimming) : color);
    }

    /** A colour between two others: 0 gives the first, 1 the second. */
    static int mix(int from, int to, float amount) {
        float keep = 1 - amount;
        return Color.rgb((int) (Color.red(from) * keep + Color.red(to) * amount), (int) (Color.green(from) * keep + Color.green(to) * amount),
                (int) (Color.blue(from) * keep + Color.blue(to) * amount));
    }

    void segment(float x, float y, float width, float height, int color) {
        nextSegment(color);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    /** A light that glides over a bar. It is not a segment, so it never dims. */
    void light(float x, float y, float width, float height) {
        paint.setColor(mix(Palette.ACTIVE, 0xFFFFFFFF, 0.55f));
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    /** A block with its own radius per corner: top left, top right, bottom right, bottom left. */
    void block(float x, float y, float width, float height, int color, float tl, float tr, float br, float bl) {
        nextSegment(color);
        path.rewind();
        path.addRoundRect(new RectF(x, y, x + width, y + height), new float[] {tl, tl, tr, tr, br, br, bl, bl}, Path.Direction.CW);
        canvas.drawPath(path, paint);
    }

    /** A curved block: part of a ring, with angles in degrees that start on the right and go clockwise. */
    void arc(float x, float y, float radius, float thickness, float start, float sweep, int color) {
        nextSegment(color);
        float inner = radius - thickness;
        path.rewind();
        path.arcTo(new RectF(x - radius, y - radius, x + radius, y + radius), start, sweep, true);
        path.arcTo(new RectF(x - inner, y - inner, x + inner, y + inner), start + sweep, -sweep, false);
        path.close();
        canvas.drawPath(path, paint);
    }

    /** A column that bends to the right at its lower end. */
    void elbowDown(float top, float column, float barY, float thickness, float end, float outer, float inner, int color) {
        nextSegment(color);
        float bottom = barY + thickness;
        path.rewind();
        path.moveTo(0, top);
        path.lineTo(column, top);
        path.lineTo(column, barY - inner);
        path.arcTo(new RectF(column, barY - 2 * inner, column + 2 * inner, barY), 180, -90, false);
        path.lineTo(end, barY);
        path.lineTo(end, bottom);
        path.lineTo(outer, bottom);
        path.arcTo(new RectF(0, bottom - 2 * outer, 2 * outer, bottom), 90, 90, false);
        path.close();
        canvas.drawPath(path, paint);
    }

    /** A bar that bends down into a column at its left end. */
    void elbowUp(float bottom, float column, float barY, float thickness, float end, float outer, float inner, int color) {
        nextSegment(color);
        float under = barY + thickness;
        path.rewind();
        path.moveTo(outer, barY);
        path.lineTo(end, barY);
        path.lineTo(end, under);
        path.lineTo(column + inner, under);
        path.arcTo(new RectF(column, under, column + 2 * inner, under + 2 * inner), 270, -90, false);
        path.lineTo(column, bottom);
        path.lineTo(0, bottom);
        path.lineTo(0, barY + outer);
        path.arcTo(new RectF(0, barY, 2 * outer, barY + 2 * outer), 180, 90, false);
        path.close();
        canvas.drawPath(path, paint);
    }

    /**
     * A segmented bar. The shares are divided over the width that is left after the gaps,
     * so a bar always ends exactly at the edge, whatever the screen size.
     */
    void bar(float x, float y, float width, float height, float[] shares, int[] colors, boolean round) {
        float total = 0;
        for (float share : shares) total += share;
        float usable = width - GAP * (shares.length - 1);
        for (int i = 0; i < shares.length; i++) {
            float part = usable * shares[i] / total;
            float end = round && i == shares.length - 1 ? height / 2 : 0;
            block(x, y, part, height, colors[i], 0, end, end, 0);
            x += part + GAP;
        }
    }

    float textWidth(String text, float size) {
        paint.setTextSize(size);
        return paint.measureText(text);
    }

    /** Draws text on its vertical middle. Text that does not fit first gets smaller, and is shortened after that. */
    void text(String text, float x, float middle, float size, int color, Paint.Align align, float maxWidth) {
        paint.setTextSize(size);
        paint.setColor(color);
        paint.setTextAlign(align);
        float width = paint.measureText(text);
        if (width > maxWidth) paint.setTextSize(size * Math.max(0.7f, maxWidth / width * 0.99f));
        if (paint.measureText(text) > maxWidth) {
            int length = text.length();
            while (length > 1 && paint.measureText(text.substring(0, length) + "…") > maxWidth) length--;
            text = text.substring(0, length).trim() + "…";
        }
        Paint.FontMetrics metrics = paint.getFontMetrics();
        canvas.drawText(text, x, middle - (metrics.ascent + metrics.descent) / 2, paint);
    }

    /** Draws a Material Symbol, whose outline runs from (0, -960) to (960, 0). */
    void glyph(String outline, float centerX, float centerY, float size, int color) {
        paint.setColor(color);
        canvas.save();
        canvas.translate(centerX - size / 2, centerY + size / 2);
        canvas.scale(size / 960, size / 960);
        canvas.drawPath(Outline.parse(outline), paint);
        canvas.restore();
    }
}
