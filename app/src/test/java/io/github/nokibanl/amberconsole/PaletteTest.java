package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

public class PaletteTest {
    @After
    public void restore() {
        Palette.use(0);
    }

    /** At least 4.5 to 1, the usual minimum for text (WCAG AA). */
    @Test
    public void everyTextIsReadableInEveryScheme() {
        for (int scheme = 0; scheme <= Palette.ALERT; scheme++) {
            Palette.use(scheme);
            for (int block : new int[] {Palette.FRAME, Palette.BLOCK, Palette.AUX, Palette.DEEP, Palette.ACTIVE, Palette.WARNING}) {
                readable(scheme, Palette.ON_BLOCK, block);
            }
            for (int background : new int[] {Palette.BACKGROUND, Palette.SURFACE}) {
                readable(scheme, Palette.TEXT, background);
                readable(scheme, Palette.ACTIVE, background);
            }
        }
    }

    private static void readable(int scheme, int one, int other) {
        double a = light(one) + 0.05, b = light(other) + 0.05, contrast = Math.max(a, b) / Math.min(a, b);
        assertTrue(String.format("scheme %d: %08X on %08X is %.2f", scheme, one, other, contrast), contrast >= 4.5);
    }

    private static double light(int color) {
        return 0.2126 * part(color >> 16) + 0.7152 * part(color >> 8) + 0.0722 * part(color);
    }

    private static double part(int value) {
        double part = (value & 0xFF) / 255.0;
        return part <= 0.04045 ? part / 12.92 : Math.pow((part + 0.055) / 1.055, 2.4);
    }
}
