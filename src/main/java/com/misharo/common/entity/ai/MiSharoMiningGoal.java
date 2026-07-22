package com.misharo.common.entity.ai;

import com.misharo.common.config.MiSharoConfig;
import com.misharo.common.entity.MiSharoEntity;
import com.misharo.common.tasks.TaskCategory;
import com.misharo.common.tasks.TaskType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.EnumSet;
import java.util.List;

/**
 * Mining task (Chapter 5 — مهام التعدين). Scans for the requested ore, walks to it, mines it after a
 * short delay, and stores drops in Mi-Sharo's inventory. Grants mining XP/skill and updates stats.
 */
public class MiSharoMiningGoal extends Goal {

    private static final int SCAN_RADIUS = 8;
    private static final int SCAN_COOLDOWN = 20;
    private static final int MINE_TIME = 16;

    private final MiSharoEntity misharo;
    private BlockPos target;
    private int scanCooldown;
    private int mineTimer;

    public MiSharoMiningGoal(MiSharoEntity misharo) {
        this.misharo = misharo;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!MiSharoConfig.COMMON.allowBlockBreaking.get()) {
            return false;
        }
        if (misharo.getCurrentTask().getCategory() != TaskCategory.MINING) {
            return false;
        }
        if (misharo.getEnergy() <= 0 || isInventoryFull()) {
            return false;
        }
        if (scanCooldown > 0) {
            scanCooldown--;
            return false;
        }
        scanCooldown = SCAN_COOLDOWN;
        target = findTarget();
        return target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null
                && misharo.getCurrentTask().getCategory() == TaskCategory.MINING
                && !isInventoryFull()
                && misharo.level().getBlockState(target).getBlock() == cachedBlock;
    }

    private BlockState cachedState;
    private Block cachedBlock;

    private BlockPos findTarget() {
        TagKey<Block> tag = oreTagFor(misharo.getCurrentTask());
        BlockPos origin = misharo.blockPosition();
        Level level = misharo.level();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS),
                origin.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(tag)) {
                double d = pos.distSqr(origin);
                if (d < bestDist) {
                    bestDist = d;
                    best = pos.immutable();
                    cachedState = state;
                    cachedBlock = state.getBlock();
                }
            }
        }
        return best;
    }

    private static TagKey<Block> oreTagFor(TaskType task) {
        return switch (task) {
            case MINE_IRON -> Tags.Blocks.ORES_IRON;
            case MINE_COAL -> Tags.Blocks.ORES_COAL;
            case MINE_GOLD -> Tags.Blocks.ORES_GOLD;
            case MINE_DIAMOND -> Tags.Blocks.ORES_DIAMOND;
            case MINE_EMERALD -> Tags.Blocks.ORES_EMERALD;
            case MINE_ANCIENT_DEBRIS -> Tags.Blocks.ORES_NETHERITE_SCRAP;
            default -> Tags.Blocks.ORES;
        };
    }

    @Override
    public void start() {
        mineTimer = 0;
        moveToTarget();
    }

    @Override
    public void stop() {
        target = null;
        cachedState = null;
        cachedBlock = null;
        mineTimer = 0;
        misharo.getNavigation().stop();
    }

    private void moveToTarget() {
        if (target != null) {
            misharo.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 1.0D);
        }
    }

    @Override
    public void tick() {
        if (target == null) {
            return;
        }
        misharo.getLookControl().setLookAt(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
        double distSqr = misharo.distanceToSqr(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
        if (distSqr > 6.0D) {
            if (misharo.getNavigation().isDone()) {
                moveToTarget();
            }
            return;
        }
        // In range — mine.
        misharo.getNavigation().stop();
        misharo.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (++mineTimer >= MINE_TIME) {
            mineTimer = 0;
            breakBlock();
        }
    }

    private void breakBlock() {
        if (!(misharo.level() instanceof ServerLevel server)) {
            return;
        }
        BlockState state = server.getBlockState(target);
        if (state.getBlock() != cachedBlock) {
            target = null;
            return;
        }
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        List<ItemStack> drops = Block.getDrops(state, server, target, server.getBlockEntity(target), misharo, tool);
        server.destroyBlock(target, false);
        for (ItemStack drop : drops) {
            if (!addToInventory(drop)) {
                misharo.spawnAtLocation(drop);
            }
        }
        misharo.recordBlockMined();
        misharo.setEnergy(misharo.getEnergy() - 1);
        target = null; // look for next ore next tick
    }

    private boolean addToInventory(ItemStack stack) {
        ItemStack remainder = misharo.getInventory().addItem(stack);
        return remainder.isEmpty();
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
