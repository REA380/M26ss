package com.misharo.common.combat;

/**
 * Combat modes (Chapter 9 — أنماط القتال).
 */
public enum CombatStyle {
    /** Stays near owner, attacks only when necessary, retreats on low health. */
    DEFENSIVE,
    /** Attacks and defends in balance, may pull aggro from the owner, uses potions when needed. */
    BALANCED,
    /** Proactively hunts hostiles within range, chases a limited distance, then returns. */
    AGGRESSIVE,
    /** Never attacks, flees from danger, focuses on survival. */
    PASSIVE;

    public CombatStyle next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "misharo.combat_style." + name().toLowerCase();
    }
}
