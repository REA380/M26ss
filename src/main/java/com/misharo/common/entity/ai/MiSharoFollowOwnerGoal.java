package com.misharo.common.entity.ai;

import com.misharo.common.config.MiSharoConfig;
import com.misharo.common.entity.MiSharoEntity;
import com.misharo.common.tasks.TaskType;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;

/**
 * Follow AI (Chapter 4 — نظام التتبع). Keeps a comfortable distance from the owner, paths around
 * obstacles, and teleports when the owner gets too far. Only runs while the current task is a
 * movement/follow task (never while ordered to STAY or sit).
 */
public class MiSharoFollowOwnerGoal extends FollowOwnerGoal {

    private final MiSharoEntity misharo;

    public MiSharoFollowOwnerGoal(MiSharoEntity misharo, double speedModifier) {
        super(misharo, speedModifier,
                MiSharoConfig.COMMON.followStartDistance.get().floatValue(),
                MiSharoConfig.COMMON.followStopDistance.get().floatValue(),
                false);
        this.misharo = misharo;
    }

    @Override
    public boolean canUse() {
        TaskType task = misharo.getCurrentTask();
        if (task == TaskType.STAY || task == TaskType.GUARD_AREA) {
            return false;
        }
        return super.canUse();
    }
}
