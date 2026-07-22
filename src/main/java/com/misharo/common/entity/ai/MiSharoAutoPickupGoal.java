package com.misharo.common.entity.ai;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Auto Pickup (Chapter 5 — المهام التلقائية). Collects nearby dropped items into the inventory.
 */
public class MiSharoAutoPickupGoal extends Goal {

    private static final double RANGE = 8.0D;

    private final MiSharoEntity misharo;
    private ItemEntity target;

    public MiSharoAutoPickupGoal(MiSharoEntity misharo) {
        this.misharo = misharo;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (isInventoryFull()) {
            return false;
        }
        List<ItemEntity> items = misharo.level().getEntitiesOfClass(ItemEntity.class,
                misharo.getBoundingBox().inflate(RANGE),
                item -> item.isAlive() && !item.hasPickUpDelay());
        target = items.stream().min(Comparator.comparingDouble(misharo::distanceToSqr)).orElse(null);
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && target.isAlive() && !isInventoryFull();
    }

    @Override
    public void start() {
        misharo.getNavigation().moveTo(target, 1.0D);
    }

    @Override
    public void stop() {
        target = null;
        misharo.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (target == null || !target.isAlive()) {
            return;
        }
        misharo.getNavigation().moveTo(target, 1.0D);
        if (misharo.distanceToSqr(target) < 2.5D) {
            ItemStack stack = target.getItem().copy();
            ItemStack remainder = misharo.getInventory().addItem(stack);
            if (remainder.isEmpty()) {
                target.discard();
            } else {
                target.setItem(remainder);
            }
            target = null;
        }
    }

    private boolean isInventoryFull() {
        var inv = misharo.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
