package com.misharo.common.leveling;

/**
 * Evolution tiers (Chapter 8 — تقسيم المستويات). Each 10 levels unlocks a new tier and abilities.
 */
public enum MiSharoTier {
    NOVICE(1, 10),
    HELPER(11, 20),
    WORKER(21, 30),
    PROFESSIONAL(31, 40),
    ELITE(41, 50),
    GUARDIAN(51, 60),
    MASTER(61, 70),
    LEGEND(71, 80),
    ANCIENT(81, 90),
    PRIME(91, 100);

    private final int minLevel;
    private final int maxLevel;

    MiSharoTier(int minLevel, int maxLevel) {
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
    }

    public int getMinLevel() {
        return minLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public static MiSharoTier forLevel(int level) {
        for (MiSharoTier tier : values()) {
            if (level >= tier.minLevel && level <= tier.maxLevel) {
                return tier;
            }
        }
        return level < 1 ? NOVICE : PRIME;
    }

    public String translationKey() {
        return "misharo.tier." + name().toLowerCase();
    }
}
