package com.misharo.api;

import com.misharo.common.entity.MiSharoEntity;
import com.misharo.common.tasks.TaskType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * Stable public entry point for other mods and add-ons (Chapter 12 — API للتوافق مع مودات أخرى).
 *
 * <p>Everything here is intentionally small and side-effect-free where possible so external code can
 * query and lightly steer a player's Mi-Sharo without depending on internal classes. Internal
 * behaviour classes may change between versions; this surface will not without a major version bump.</p>
 */
public final class MiSharoAPI {

    private MiSharoAPI() {
    }

    /** Finds the nearest living Mi-Sharo owned by the given player within {@code radius} blocks. */
    @Nullable
    public static MiSharoEntity findNearestOwned(Player player, double radius) {
        Level level = player.level();
        AABB box = player.getBoundingBox().inflate(radius);
        List<MiSharoEntity> owned = level.getEntitiesOfClass(MiSharoEntity.class, box,
                m -> m.isAlive() && m.isOwnedBy(player));
        return owned.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    /** Returns whether the player currently has at least one Mi-Sharo loaded nearby. */
    public static boolean hasCompanion(Player player, double radius) {
        return findNearestOwned(player, radius) != null;
    }

    /** Assigns a task to a Mi-Sharo. Returns false if the entity is null or dead. */
    public static boolean assignTask(@Nullable MiSharoEntity misharo, TaskType task) {
        if (misharo == null || !misharo.isAlive()) {
            return false;
        }
        misharo.setCurrentTask(task);
        return true;
    }

    /** Grants experience to a Mi-Sharo (e.g. rewarding it from another mod's activity). */
    public static void grantExperience(@Nullable MiSharoEntity misharo, int amount) {
        if (misharo != null && misharo.isAlive()) {
            misharo.addXp(amount);
        }
    }

    /** Reads the current level of a Mi-Sharo, or 0 if none. */
    public static int getLevel(@Nullable MiSharoEntity misharo) {
        return misharo == null ? 0 : misharo.getLevel();
    }
}
