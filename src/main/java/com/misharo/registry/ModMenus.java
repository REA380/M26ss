package com.misharo.registry;

import com.misharo.MiSharoMod;
import com.misharo.common.inventory.MiSharoMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Menu (container) type registration for the Mi-Sharo GUI.
 */
public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MiSharoMod.MOD_ID);

    public static final RegistryObject<MenuType<MiSharoMenu>> MI_SHARO_MENU = MENUS.register("misharo_menu",
            () -> IForgeMenuType.create(MiSharoMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
