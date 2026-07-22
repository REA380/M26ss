package com.misharo.client;

import com.misharo.client.model.MiSharoModel;
import com.misharo.client.render.MiSharoRenderer;
import com.misharo.client.screen.MiSharoScreen;
import com.misharo.registry.ModEntities;
import com.misharo.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only setup: entity renderer, model layer and GUI screen registration (Chapter 3 & 12).
 */
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(ClientSetup::onClientSetup);
        modBus.addListener(ClientSetup::onRegisterRenderers);
        modBus.addListener(ClientSetup::onRegisterLayers);
    }

    private static void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.MI_SHARO_MENU.get(), MiSharoScreen::new));
    }

    private static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MI_SHARO.get(), MiSharoRenderer::new);
    }

    private static void onRegisterLayers(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MiSharoModel.LAYER, MiSharoModel::createBodyLayer);
    }
}
