package com.misharo.common.leveling;

/**
 * Prestige ranks (Chapter 8 — نظام الرتب). Progresses alongside level and drives cosmetic effects.
 */
public enum MiSharoRank {
    BRONZE,
    SILVER,
    GOLD,
    PLATINUM,
    DIAMOND,
    EMERALD,
    NETHERITE,
    LEGEND,
    MYTHIC,
    PRIME;

    /** Ranks advance roughly one step per 10 levels. */
    public static MiSharoRank forLevel(int level) {
        int index = Math.max(0, Math.min(values().length - 1, (level - 1) / 10));
        return values()[index];
    }

    public String translationKey() {
        return "misharo.rank." + name().toLowerCase();
    }
}
