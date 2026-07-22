package com.misharo.common.personality;

/**
 * Personality profiles (Chapter 11 — الشخصيات). Affects idle behaviour, chatter frequency and the
 * priority of task suggestions, but never prevents the owner from choosing tasks manually.
 */
public enum Personality {
    CALM,
    CHEERFUL,
    SERIOUS,
    WARRIOR,
    EXPLORER;

    public String translationKey() {
        return "misharo.personality." + name().toLowerCase();
    }

    public static Personality byIndex(int index) {
        Personality[] v = values();
        return v[Math.floorMod(index, v.length)];
    }
}
