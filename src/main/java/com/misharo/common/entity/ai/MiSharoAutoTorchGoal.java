package com.misharo.common.entity.ai;

import com.misharo.common.config.MiSharoConfig;
import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Auto Torch (Chapter 5 — المهام التلقائية). Places a torch when standing in the dark, if allowed and
 * torches are available in the inventory.
 */
public class MiSharoAutoTorchGoal extends Goal {

    private static final int COOLDOWN = 60;

    private final MiSharoEntity misharo;
    private int cooldown;

    public MiSharoAutoTorchGoal(MiSharoEntity misharo) {
        this.misharo = misharo;
    }

    @Override
    public boolean canUse() {
        if (!MiSharoConfig.COMMON.autoTorch.get() || !MiSharoConfig.COMMON.allowBlockPlacing.get()) {
            return false;
        }
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        Level level = misharo.level();
        BlockPos pos = misharo.blockPosition();
        if (level.getBrightness(LightLayer.BLOCK, pos) > 7) {
            return false;
        }
        return findTorchSlot() >= 0 && canPlaceAt(pos);
    }

    @Override
    public boolean isInterruptable() {
        return true;
    }

    @Override
    public void start() {
        cooldown = COOLDOWN;
        Level level = misharo.level();
        BlockPos pos = misharo.blockPosition();
        if (canPlaceAt(pos)) {
            level.setBlockAndUpdate(pos, Blocks.TORCH.defaultBlockState());
            int slot = findTorchSlot();
            if (slot >= 0) {
                ItemStack stack = misharo.getInventory().getItem(slot);
                stack.shrink(1);
            }
            misharo.recordBlockPlaced();
        }
    }

    private boolean canPlaceAt(BlockPos pos) {
        Level level = misharo.level();
        BlockState here = level.getBlockState(pos);
        BlockState below = level.getBlockState(pos.below());
        return here.isAir() && below.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    private int findTorchSlot() {
        var inv = misharo.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(Items.TORCH)) {
                return i;
            }
        }
        return -1;
    }
}
