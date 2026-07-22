package com.misharo.common.tasks;

import static com.misharo.common.tasks.TaskCategory.*;

/**
 * Every task Mi-Sharo can be assigned (Chapter 5 — نظام المهام). Over 60 tasks across eight
 * categories. Each carries a base priority used by the decision engine when tasks conflict.
 */
public enum TaskType {
    // Idle / default
    IDLE(AUTOMATIC, 0),

    // Movement
    FOLLOW(MOVEMENT, 30),
    STAY(MOVEMENT, 30),
    PATROL(MOVEMENT, 25),
    ESCORT(MOVEMENT, 40),

    // Mining
    MINE_NEARBY(MINING, 20),
    MINE_IRON(MINING, 20),
    MINE_COAL(MINING, 20),
    MINE_GOLD(MINING, 20),
    MINE_DIAMOND(MINING, 22),
    MINE_EMERALD(MINING, 22),
    MINE_ANCIENT_DEBRIS(MINING, 22),
    TUNNEL(MINING, 18),
    STRIP_MINE(MINING, 18),
    QUARRY(MINING, 18),

    // Farming
    HARVEST(FARMING, 20),
    PLANT(FARMING, 20),
    FULL_FARM(FARMING, 22),
    TREE_FARM(FARMING, 20),
    ANIMAL_CARE(FARMING, 18),

    // Building
    BUILD_BLUEPRINT(BUILDING, 24),
    REPAIR_STRUCTURE(BUILDING, 22),
    UPGRADE_BUILDING(BUILDING, 22),
    BRIDGE_BUILDER(BUILDING, 20),
    WALL_BUILDER(BUILDING, 20),
    TOWER_BUILDER(BUILDING, 20),

    // Combat
    DEFEND_OWNER(COMBAT, 90),
    GUARD_AREA(COMBAT, 45),
    HUNT_MONSTERS(COMBAT, 35),
    BOSS_SUPPORT(COMBAT, 50),

    // Management
    DEPOSIT(MANAGEMENT, 15),
    TAKE_RESOURCES(MANAGEMENT, 15),
    SORT_INVENTORY(MANAGEMENT, 12),
    REPAIR_TOOLS(MANAGEMENT, 15),
    CRAFT_ITEMS(MANAGEMENT, 15),

    // Exploration
    EXPLORE(EXPLORATION, 18),
    FIND_VILLAGE(EXPLORATION, 18),
    FIND_STRONGHOLD(EXPLORATION, 18),
    FIND_OCEAN(EXPLORATION, 18),
    FIND_DESERT(EXPLORATION, 18),
    FIND_CHERRY_GROVE(EXPLORATION, 18),
    FIND_TRIAL_CHAMBER(EXPLORATION, 18),

    // Automatic (no owner command required)
    AUTO_EAT(AUTOMATIC, 55),
    AUTO_SLEEP(AUTOMATIC, 10),
    AUTO_HEAL(AUTOMATIC, 60),
    AUTO_TORCH(AUTOMATIC, 14),
    AUTO_PICKUP(AUTOMATIC, 16),
    AUTO_RETURN(AUTOMATIC, 40),
    AUTO_ESCAPE(AUTOMATIC, 95),
    AUTO_RESCUE(AUTOMATIC, 85);

    private final TaskCategory category;
    private final int basePriority;

    TaskType(TaskCategory category, int basePriority) {
        this.category = category;
        this.basePriority = basePriority;
    }

    public TaskCategory getCategory() {
        return category;
    }

    public int getBasePriority() {
        return basePriority;
    }

    public String translationKey() {
        return "misharo.task." + name().toLowerCase();
    }

    public static TaskType byIndex(int index) {
        TaskType[] v = values();
        if (index < 0 || index >= v.length) {
            return IDLE;
        }
        return v[index];
    }
}
