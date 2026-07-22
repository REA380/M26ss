package com.misharo.network;

import com.misharo.common.entity.MiSharoEntity;
import com.misharo.common.tasks.TaskType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client → server: set Mi-Sharo's current task from the GUI.
 */
public class ChangeTaskPacket {

    private final int entityId;
    private final int taskOrdinal;

    public ChangeTaskPacket(int entityId, TaskType task) {
        this.entityId = entityId;
        this.taskOrdinal = task.ordinal();
    }

    private ChangeTaskPacket(int entityId, int taskOrdinal) {
        this.entityId = entityId;
        this.taskOrdinal = taskOrdinal;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(taskOrdinal);
    }

    public static ChangeTaskPacket decode(FriendlyByteBuf buf) {
        return new ChangeTaskPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(ChangeTaskPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            MiSharoEntity misharo = PacketUtil.validate(context.getSender(), msg.entityId);
            if (misharo != null) {
                misharo.setCurrentTask(TaskType.byIndex(msg.taskOrdinal));
            }
        });
        context.setPacketHandled(true);
    }
}
