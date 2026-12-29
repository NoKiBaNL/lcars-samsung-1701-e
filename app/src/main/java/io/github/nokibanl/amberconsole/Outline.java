package io.github.nokibanl.amberconsole;

import android.graphics.Path;

/** Reads the path commands that Material Symbols use. Android has no public class for this. */
final class Outline {
    private final String data;
    private int at;

    private Outline(String data) {
        this.data = data;
    }

    static Path parse(String data) {
        return new Outline(data).read();
    }

    /** Uppercase commands hold positions on the grid, lowercase ones the distance from the last point. */
    private Path read() {
        Path path = new Path();
        float x = 0, y = 0, startX = 0, startY = 0, controlX = 0, controlY = 0;
        char command = 0;
        boolean afterCurve = false;
        while (more()) {
            if (Character.isLetter(data.charAt(at))) command = data.charAt(at++);
            boolean relative = Character.isLowerCase(command);
            float baseX = relative ? x : 0, baseY = relative ? y : 0;
            boolean curve = false;
            switch (Character.toUpperCase(command)) {
                case 'M':
                    x = startX = baseX + number();
                    y = startY = baseY + number();
                    path.moveTo(x, y);
                    // More numbers after a move are lines
                    command = relative ? 'l' : 'L';
                    break;
                case 'L':
                    x = baseX + number();
                    y = baseY + number();
                    path.lineTo(x, y);
                    break;
                case 'H':
                    x = baseX + number();
                    path.lineTo(x, y);
                    break;
                case 'V':
                    y = baseY + number();
                    path.lineTo(x, y);
                    break;
                case 'Q':
                    controlX = baseX + number();
                    controlY = baseY + number();
                    x = baseX + number();
                    y = baseY + number();
                    path.quadTo(controlX, controlY, x, y);
                    curve = true;
                    break;
                case 'T':
                    // The control point mirrors the previous one
                    controlX = afterCurve ? 2 * x - controlX : x;
                    controlY = afterCurve ? 2 * y - controlY : y;
                    x = baseX + number();
                    y = baseY + number();
                    path.quadTo(controlX, controlY, x, y);
                    curve = true;
                    break;
                case 'Z':
                    path.close();
                    x = startX;
                    y = startY;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown path command: " + command);
            }
            afterCurve = curve;
        }
        return path;
    }

    /** Skips spaces and tells whether anything is left. */
    private boolean more() {
        while (at < data.length() && (data.charAt(at) == ' ' || data.charAt(at) == ',')) at++;
        return at < data.length();
    }

    /** Reads one number. The outlines leave out every space they can do without. */
    private float number() {
        more();
        int from = at;
        boolean dot = false;
        while (at < data.length()) {
            char c = data.charAt(at);
            // "5-3" and ".5.3" are two numbers each
            if (!(Character.isDigit(c) || c == '-' && at == from || c == '.' && !dot)) break;
            dot |= c == '.';
            at++;
        }
        return Float.parseFloat(data.substring(from, at));
    }
}
