package com.misharo.common.memory;

/**
 * Categories of world locations Mi-Sharo remembers (Chapter 10 — نظام الذاكرة العالمية).
 */
public enum MemoryType {
    HOME,
    BED,
    DEATH,
    VILLAGE,
    MINE,
    FARM,
    WAREHOUSE,
    PORTAL,
    STRUCTURE;

    public String translationKey() {
        return "misharo.memory." + name().toLowerCase();
    }
}
