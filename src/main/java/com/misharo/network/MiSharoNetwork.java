package com.misharo.network;

import com.misharo.MiSharoMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Central network channel (Chapter 12 — نظام الشبكة). All GUI → server intents (change task, combat
 * style, personality, toggle sit) travel through here. Each handler re-validates ownership and range
 * server-side so other players cannot control someone else's Mi-Sharo.
 */
public final class MiSharoNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MiSharoMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private MiSharoNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ChangeTaskPacket.class,
                ChangeTaskPacket::encode, ChangeTaskPacket::decode, ChangeTaskPacket::handle);
        CHANNEL.registerMessage(id++, CycleCombatStylePacket.class,
                CycleCombatStylePacket::encode, CycleCombatStylePacket::decode, CycleCombatStylePacket::handle);
        CHANNEL.registerMessage(id++, ToggleSitPacket.class,
                ToggleSitPacket::encode, ToggleSitPacket::decode, ToggleSitPacket::handle);
        MiSharoMod.LOGGER.info("Mi-Sharo network channel registered ({} packets).", id);
    }
}
