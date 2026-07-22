package com.misharo.network;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/**
 * Shared server-side validation for incoming packets (Chapter 12 — التحقق من الملكية والمسافات).
 */
final class PacketUtil {

    private static final double MAX_INTERACT_DISTANCE_SQR = 64.0D * 64.0D;

    private PacketUtil() {
    }

    /**
     * Resolves the targeted Mi-Sharo and verifies the sender owns it and is close enough to command
     * it. Returns {@code null} (ignoring the packet) if any check fails.
     */
    @Nullable
    static MiSharoEntity validate(@Nullable ServerPlayer sender, int entityId) {
        if (sender == null) {
            return null;
        }
        Entity entity = sender.level().getEntity(entityId);
        if (!(entity instanceof MiSharoEntity misharo)) {
            return null;
        }
        if (!misharo.isAlive() || !misharo.canBeCommandedBy(sender)) {
            return null;
        }
        if (misharo.distanceToSqr(sender) > MAX_INTERACT_DISTANCE_SQR) {
            return null;
        }
        return misharo;
    }
}
