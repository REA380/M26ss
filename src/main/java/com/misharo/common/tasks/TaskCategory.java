package com.misharo.common.tasks;

/**
 * The eight top-level task categories (Chapter 5 — تصنيف المهام).
 */
public enum TaskCategory {
    MOVEMENT,
    MINING,
    FARMING,
    BUILDING,
    COMBAT,
    MANAGEMENT,
    EXPLORATION,
    AUTOMATIC;

    public String translationKey() {
        return "misharo.task_category." + name().toLowerCase();
    }
}
