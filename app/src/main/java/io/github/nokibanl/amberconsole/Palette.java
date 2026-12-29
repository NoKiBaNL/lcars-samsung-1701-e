package io.github.nokibanl.amberconsole;

/**
 * Every colour of the app. A scheme is one set of colours, and Look decides which one is in use.
 * Change a colour here and it changes everywhere in the app. The icons have their own list in tools/build_icons.mjs.
 */
final class Palette {
    /** The scheme that Red Alert shows. It is not in the list that the user chooses from. */
    static final int ALERT = 5;
    /** How many schemes the user can choose from. */
    static final int CHOICES = 5;

    /** Text, frame, block, aux, deep, active, warning, surface. All blocks are light enough for black text. */
    private static final int[][] SCHEMES = {
            {0xFFEF9A72, 0xFFEC943A, 0xFFC082A9, 0xFFC47D69, 0xFF9C698A, 0xFFF3B77A, 0xFFEEBB55, 0xFF2B1B27}, // Amber
            {0xFFFFCC99, 0xFFFF9900, 0xFFCC99CC, 0xFF9999CC, 0xFF8899FF, 0xFFFFCC33, 0xFFFFFF40, 0xFF161616}, // Classic
            {0xFFB4D0FF, 0xFF2F6FFF, 0xFFD29270, 0xFF6699FF, 0xFF77779A, 0xFF88BBFF, 0xFFFFB84D, 0xFF0D1A40}, // Blue
            {0xFF70B5FF, 0xFF828CAD, 0xFFCC9966, 0xFF99CCFF, 0xFF74788B, 0xFFFFBB33, 0xFFFB9004, 0xFF1B2233}, // Slate
            {0xFFD2D5DF, 0xFF6D748C, 0xFF37A6D1, 0xFF9EA5BA, 0xFF747B93, 0xFFFF977B, 0xFFFFB957, 0xFF141925}, // Steel
            {0xFFFF9C8A, 0xFFEE3344, 0xFFFF6B57, 0xFFD9524F, 0xFFCC4C50, 0xFFFFB3A1, 0xFFFFC24D, 0xFF2E0A10}, // Red Alert
    };

    static final int BACKGROUND = 0xFF000000;
    static final int ON_BLOCK = 0xFF000000;
    // The scheme in use. Only use() changes these.
    static int TEXT, FRAME, BLOCK, AUX, DEEP, ACTIVE, WARNING, SURFACE;

    static {
        use(0);
    }

    private Palette() {}

    /** Puts a scheme in use for everything that is drawn after this. */
    static synchronized void use(int scheme) {
        int[] colors = SCHEMES[scheme];
        TEXT = colors[0];
        FRAME = colors[1];
        BLOCK = colors[2];
        AUX = colors[3];
        DEEP = colors[4];
        ACTIVE = colors[5];
        WARNING = colors[6];
        SURFACE = colors[7];
    }

    /** The five most visible colours of a scheme, to show it without using it. */
    static int[] sample(int scheme) {
        int[] colors = SCHEMES[scheme];
        return new int[] {colors[1], colors[2], colors[5], colors[3], colors[4]};
    }

    /** The colour behind a name in the string array "colours". */
    static int named(String name) {
        switch (name) {
            case "TEXT": return TEXT;
            case "FRAME": return FRAME;
            case "BLOCK": return BLOCK;
            case "AUX": return AUX;
            case "DEEP": return DEEP;
            case "ACTIVE": return ACTIVE;
            case "SURFACE": return SURFACE;
            default: return BACKGROUND;
        }
    }
}
