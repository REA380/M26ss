package com.misharo;

import com.misharo.client.ClientSetup;
import com.misharo.common.config.MiSharoConfig;
import com.misharo.network.MiSharoNetwork;
import com.misharo.registry.ModCreativeTabs;
import com.misharo.registry.ModEntities;
import com.misharo.registry.ModItems;
import com.misharo.registry.ModMenus;
import com.misharo.registry.ModSounds;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mi-Sharo Helper — main mod entry point.
 *
 * <p>Mi-Sharo is an intelligent, living companion for Minecraft: an Artificial Spirit that the
 * player summons, tames, and grows over time. It has its own personality, memory, stats, skills
 * and level, and it can mine, build, farm, fish, cook, fight and protect its owner.</p>
 *
 * <p>The mod is organised into independent modules mirroring the design bible:
 * {@code common} (entity/ai/tasks/inventory/combat/builder/leveling/stats/memory/personality/
 * blueprint/config), {@code registry}, {@code network} and {@code client}.</p>
 */
@Mod(MiSharoMod.MOD_ID)
public class MiSharoMod {

    public static final String MOD_ID = "misharo";
    public static final Logger LOGGER = LoggerFactory.getLogger("Mi-Sharo");

    public MiSharoMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        // ----- Registries (Deferred Register) -----
        ModItems.register(modBus);
        ModEntities.register(modBus);
        ModSounds.register(modBus);
        ModMenus.register(modBus);
        ModCreativeTabs.register(modBus);

        // ----- Lifecycle -----
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModEntities::onEntityAttributeCreation);

        // ----- Config -----
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MiSharoConfig.SPEC, "misharo-common.toml");

        // ----- Client-only wiring -----
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            ClientSetup.init(modBus);
        }

        // ----- Forge event bus (gameplay events) -----
        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("Mi-Sharo Helper initialised (build {}).", "0.1.0-alpha");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(MiSharoNetwork::register);
        LOGGER.info("Mi-Sharo common setup complete.");
    }
}
