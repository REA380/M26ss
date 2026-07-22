package com.misharo.common.item;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import java.util.Comparator;
import java.util.List;

/**
 * Command Tablet (item #14). Opens Mi-Sharo's control GUI without needing to right-click the entity
 * — the mod uses GUIs and items instead of chat commands (Chapter 1 — أسلوب التحكم).
 */
public class CommandTabletItem extends MiSharoItem {

    private static final double SEARCH_RADIUS = 32.0D;

    public CommandTabletItem(Properties properties, MiSharoRarity quality) {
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
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
        if (nearest == null) {
            player.displayClientMessage(Component.translatable("misharo.message.none_found"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            final MiSharoEntity entity = nearest;
            NetworkHooks.openScreen(serverPlayer, entity, buf -> buf.writeInt(entity.getId()));
        }
        return InteractionResultHolder.consume(stack);
    }
}
