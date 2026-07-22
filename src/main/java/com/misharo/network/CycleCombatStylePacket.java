package com.misharo.network;

import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client → server: cycle Mi-Sharo's combat style (defensive → balanced → aggressive → passive).
 */
public class CycleCombatStylePacket {

    private final int entityId;

    public CycleCombatStylePacket(int entityId) {
        this.entityId = entityId;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
    }

    public static CycleCombatStylePacket decode(FriendlyByteBuf buf) {
        return new CycleCombatStylePacket(buf.readVarInt());
    }

    public static void handle(CycleCombatStylePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            MiSharoEntity misharo = PacketUtil.validate(context.getSender(), msg.entityId);
            if (misharo != null) {
                misharo.setCombatStyle(misharo.getCombatStyle().next());
            }
        });
        context.setPacketHandled(true);
    }
}
