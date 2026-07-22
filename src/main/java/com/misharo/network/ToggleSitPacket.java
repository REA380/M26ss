package com.misharo.network;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client → server: toggle Mi-Sharo's ordered-to-sit (Stay) state from the GUI.
 */
public class ToggleSitPacket {

    private final int entityId;

    public ToggleSitPacket(int entityId) {
        this.entityId = entityId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
    }

    public static ToggleSitPacket decode(FriendlyByteBuf buf) {
        return new ToggleSitPacket(buf.readVarInt());
    }

    public static void handle(ToggleSitPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            MiSharoEntity misharo = PacketUtil.validate(context.getSender(), msg.entityId);
            if (misharo != null) {
                boolean sit = !misharo.isOrderedToSit();
                misharo.setOrderedToSit(sit);
                misharo.getNavigation().stop();
            }
        });
        context.setPacketHandled(true);
    }
}
