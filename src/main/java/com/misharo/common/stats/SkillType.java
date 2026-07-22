package com.misharo.common.stats;

/**
 * The eight skill-tree specialisations (Chapter 8 — شجرة المهارات). Each success in a field grants
 * XP toward that skill; higher skill means fewer mistakes, more speed, better decisions.
 */
public enum SkillType {
    MINING,
    BUILDING,
    FARMING,
    COMBAT,
    COOKING,
    FISHING,
    EXPLORATION,
    MANAGEMENT;

    public String translationKey() {
        return "misharo.skill." + name().toLowerCase();
    }
}
