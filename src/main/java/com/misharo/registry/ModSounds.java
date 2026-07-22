package com.misharo.registry;

import com.misharo.MiSharoMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Sound events (Chapter 11 — الأصوات). Each key maps to an entry in {@code sounds.json}.
 */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MiSharoMod.MOD_ID);

    public static final RegistryObject<SoundEvent> AMBIENT = register("misharo_ambient");
    public static final RegistryObject<SoundEvent> HURT = register("misharo_hurt");
    public static final RegistryObject<SoundEvent> DEATH = register("misharo_death");
    public static final RegistryObject<SoundEvent> SUMMON = register("misharo_summon");
    public static final RegistryObject<SoundEvent> LEVEL_UP = register("misharo_level_up");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MiSharoMod.MOD_ID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
