package com.misharo.common.leveling;

/**
 * XP curve helper (Chapter 8 — نظام الخبرة). Converts between level and required XP.
 *
 * <p>Uses a smooth quadratic curve so early levels come quickly and later levels require investment:
 * {@code xpForLevel(n) = 50 * n^2 + 50 * n}.</p>
 */
public final class LevelCurve {

    public static final int MAX_LEVEL = 100;

    private LevelCurve() {
    }

    /** Total XP required to advance from {@code level} to {@code level + 1}. */
    public static int xpToNext(int level) {
        int l = Math.max(1, level);
        return 50 * l * l + 50 * l;
    }
}
