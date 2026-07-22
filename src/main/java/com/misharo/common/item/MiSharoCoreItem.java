package com.misharo.common.item;

import com.misharo.common.entity.MiSharoEntity;
import com.misharo.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Mi-Sharo Core (Chapter 2, item #1) — Legendary summoning item.
 *
 * <p>Right-click a block to summon Mi-Sharo for the first time and bind it to the user. Ownership is
 * permanent once activated (Chapter 1 — لا يمكن نقل الملكية بعد التفعيل).</p>
 */
public class MiSharoCoreItem extends MiSharoItem {

    private final int startLevel;

    public MiSharoCoreItem(Properties properties, MiSharoRarity quality, int startLevel) {
        super(properties, quality);
        this.startLevel = startLevel;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        if (context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());

        MiSharoEntity misharo = ModEntities.MI_SHARO.get().create(level);
        if (misharo == null) {
            return InteractionResult.FAIL;
        }
        misharo.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                context.getPlayer().getYRot(), 0.0F);
        misharo.tame(context.getPlayer());
        misharo.setLevel(Math.max(1, startLevel));
        misharo.setHealth(misharo.getMaxHealth());
        misharo.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, null, null);
        level.addFreshEntity(misharo);

        level.playSound(null, spawnPos, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.4F);
        misharo.playSound(com.misharo.registry.ModSounds.SUMMON.get(), 1.0F, 1.0F);
        context.getPlayer().displayClientMessage(Component.translatable("misharo.message.summoned"), true);

        ItemStack stack = context.getItemInHand();
        if (!context.getPlayer().getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
