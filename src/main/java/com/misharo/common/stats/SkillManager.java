package com.misharo.common.stats;

import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tracks skill experience and allocated skill points per {@link SkillType}
 * (Chapter 8 — نقاط المهارة). Each level grants one distributable skill point.
 */
public class SkillManager {

    private static final int MAX_STARS = 10;

    private final Map<SkillType, Integer> allocated = new EnumMap<>(SkillType.class);
    private final Map<SkillType, Integer> experience = new EnumMap<>(SkillType.class);
    private int availablePoints;

    public SkillManager() {
        for (SkillType type : SkillType.values()) {
            allocated.put(type, 0);
            experience.put(type, 0);
        }
    }

    public int getStars(SkillType type) {
        return allocated.getOrDefault(type, 0);
    }

    public int getExperience(SkillType type) {
        return experience.getOrDefault(type, 0);
    }

    public int getAvailablePoints() {
        return availablePoints;
    }

    public void grantPoints(int amount) {
        availablePoints += amount;
    }

    public boolean allocate(SkillType type, int points) {
        if (points <= 0 || availablePoints < points) {
            return false;
        }
        int current = allocated.getOrDefault(type, 0);
        if (current + points > MAX_STARS) {
            return false;
        }
        allocated.put(type, current + points);
        availablePoints -= points;
        return true;
    }

    /** Adds practical experience toward a skill; every 100 xp auto-grants a free star (max 5 free). */
    public void addExperience(SkillType type, int amount) {
        experience.merge(type, amount, Integer::sum);
    }

    /** Multiplier applied to task speed/efficiency for a given skill (1.0 .. ~2.0). */
    public float efficiency(SkillType type) {
        return 1.0F + getStars(type) * 0.1F;
    }

    public void resetAll() {
        int refund = 0;
        for (SkillType type : SkillType.values()) {
            refund += allocated.getOrDefault(type, 0);
            allocated.put(type, 0);
        }
        availablePoints += refund;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Points", availablePoints);
        CompoundTag stars = new CompoundTag();
        CompoundTag xp = new CompoundTag();
        for (SkillType type : SkillType.values()) {
            stars.putInt(type.name(), allocated.getOrDefault(type, 0));
            xp.putInt(type.name(), experience.getOrDefault(type, 0));
        }
        tag.put("Stars", stars);
        tag.put("Xp", xp);
        return tag;
    }

    public void load(CompoundTag tag) {
        availablePoints = tag.getInt("Points");
        CompoundTag stars = tag.getCompound("Stars");
        CompoundTag xp = tag.getCompound("Xp");
        for (SkillType type : SkillType.values()) {
            allocated.put(type, stars.getInt(type.name()));
            experience.put(type, xp.getInt(type.name()));
        }
    }
}
