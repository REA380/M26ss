package com.misharo.common.item;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

/**
 * Companion Bell (item #21) / Recall Stone (#22). Teleports the user's Mi-Sharo to them when it has
 * wandered too far or gotten stuck. Searches a wide radius around the player.
 */
public class CompanionBellItem extends MiSharoItem {

    private static final double SEARCH_RADIUS = 128.0D;

    public CompanionBellItem(Properties properties, MiSharoRarity quality) {
        super(properties, quality);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        AABB box = player.getBoundingBox().inflate(SEARCH_RADIUS);
        List<MiSharoEntity> owned = level.getEntitiesOfClass(MiSharoEntity.class, box,
                m -> m.isAlive() && m.isOwnedBy(player));
        MiSharoEntity nearest = owned.stream()
                .max(Comparator.comparingDouble(player::distanceToSqr)) // recall the farthest / most-lost one
                .orElse(null);
        if (nearest == null) {
            player.displayClientMessage(Component.translatable("misharo.message.none_found"), true);
            return InteractionResultHolder.fail(stack);
        }
        nearest.setOrderedToSit(false);
        nearest.teleportTo(player.getX(), player.getY(), player.getZ());
        nearest.getNavigation().stop();
        if (level instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,
                    nearest.getX(), nearest.getY() + 1.0D, nearest.getZ(), 30, 0.5D, 1.0D, 0.5D, 0.1D);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.5F);
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.consume(stack);
    }
}
