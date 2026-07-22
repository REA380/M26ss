package com.misharo.common.entity.ai;

import com.misharo.common.combat.CombatStyle;
import com.misharo.common.config.MiSharoConfig;
import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * Survival AI — the highest-priority behaviour layer (Chapter 4 — الطبقة الأولى: البقاء).
 *
 * <p>When health drops below the configured escape threshold, Mi-Sharo abandons its current task,
 * stops attacking, and flees toward its owner (or to safe ground) until it recovers — this also
 * implements Auto Escape (Chapter 5).</p>
 */
public class MiSharoSurvivalGoal extends Goal {

    private final MiSharoEntity misharo;
    private Vec3 fleeTarget;

    public MiSharoSurvivalGoal(MiSharoEntity misharo) {
        this.misharo = misharo;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (misharo.getCombatStyle() == CombatStyle.PASSIVE) {
            // Passive always prefers survival when any monster is near.
            if (!nearbyMonsters().isEmpty() && isLowHealth(50)) {
                return computeEscape();
            }
        }
        return isLowHealth(MiSharoConfig.COMMON.lowHealthEscapePercent.get()) && computeEscape();
    }

    private boolean isLowHealth(int percent) {
        return misharo.getHealth() <= misharo.getMaxHealth() * (percent / 100.0F);
    }

    private List<Monster> nearbyMonsters() {
        return misharo.level().getEntitiesOfClass(Monster.class, misharo.getBoundingBox().inflate(10.0D));
    }

    private boolean computeEscape() {
        // Prefer fleeing toward the owner; otherwise pick safe ground away from monsters.
        LivingEntity owner = misharo.getOwner();
        if (owner != null && owner.isAlive() && owner.level() == misharo.level()) {
            fleeTarget = owner.position();
            return true;
        }
        List<Monster> monsters = nearbyMonsters();
        Vec3 away = misharo.position();
        if (!monsters.isEmpty()) {
            away = DefaultRandomPos.getPosAway(misharo, 16, 7, monsters.get(0).position());
        }
        if (away == null) {
            away = DefaultRandomPos.getPos(misharo, 10, 7);
        }
        if (away == null) {
            return false;
        }
        fleeTarget = away;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return isLowHealth(MiSharoConfig.COMMON.lowHealthEscapePercent.get() + 15)
                && !misharo.getNavigation().isDone();
    }

    @Override
    public void start() {
        misharo.setTarget(null);
        if (fleeTarget != null) {
            misharo.getNavigation().moveTo(fleeTarget.x, fleeTarget.y, fleeTarget.z, 1.4D);
        }
    }

    @Override
    public void tick() {
        misharo.setTarget(null);
        if (misharo.getNavigation().isDone() && fleeTarget != null) {
            misharo.getNavigation().moveTo(fleeTarget.x, fleeTarget.y, fleeTarget.z, 1.4D);
        }
    }
}
