package com.misharo.registry;

import com.misharo.MiSharoMod;
import com.misharo.common.item.CommandTabletItem;
import com.misharo.common.item.CompanionBellItem;
import com.misharo.common.item.MiSharoCoreItem;
import com.misharo.common.item.MiSharoItem;
import com.misharo.common.item.MiSharoRarity;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * All Mi-Sharo items (Chapter 2 — العناصر). Registered via a {@link DeferredRegister}.
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MiSharoMod.MOD_ID);

    private ModItems() {
    }

    private static Supplier<Item> plain(MiSharoRarity quality) {
        return () -> new MiSharoItem(new Item.Properties(), quality);
    }

    private static Supplier<Item> plainStack(MiSharoRarity quality, int maxStack) {
        return () -> new MiSharoItem(new Item.Properties().stacksTo(maxStack), quality);
    }

    // ----- Cores (summoning / upgrades) -----
    public static final RegistryObject<Item> MI_SHARO_CORE = ITEMS.register("mi_sharo_core",
            () -> new MiSharoCoreItem(new Item.Properties().stacksTo(1), MiSharoRarity.LEGENDARY, 1));
    public static final RegistryObject<Item> ELITE_CORE = ITEMS.register("elite_core",
            () -> new MiSharoCoreItem(new Item.Properties().stacksTo(1), MiSharoRarity.MYTHIC, 40));
    public static final RegistryObject<Item> ULTIMATE_CORE = ITEMS.register("ultimate_core",
            () -> new MiSharoCoreItem(new Item.Properties().stacksTo(1), MiSharoRarity.ANCIENT, 70));

    // ----- Crafting / utility crystals -----
    public static final RegistryObject<Item> HEART_CRYSTAL = ITEMS.register("heart_crystal", plain(MiSharoRarity.RARE));
    public static final RegistryObject<Item> MEMORY_CRYSTAL = ITEMS.register("memory_crystal", plain(MiSharoRarity.RARE));
    public static final RegistryObject<Item> REVIVAL_CRYSTAL = ITEMS.register("revival_crystal", plainStack(MiSharoRarity.LEGENDARY, 16));
    public static final RegistryObject<Item> UPGRADE_KIT = ITEMS.register("upgrade_kit", plainStack(MiSharoRarity.EPIC, 16));

    // ----- Consumables -----
    public static final RegistryObject<Item> TREAT = ITEMS.register("treat", plainStack(MiSharoRarity.UNCOMMON, 64));
    public static final RegistryObject<Item> ENERGY_CAPSULE = ITEMS.register("energy_capsule", plainStack(MiSharoRarity.UNCOMMON, 64));
    public static final RegistryObject<Item> REPAIR_KIT = ITEMS.register("repair_kit", plainStack(MiSharoRarity.RARE, 16));

    // ----- Storage -----
    public static final RegistryObject<Item> BACKPACK_SMALL = ITEMS.register("backpack_small", plainStack(MiSharoRarity.UNCOMMON, 1));
    public static final RegistryObject<Item> BACKPACK_MEDIUM = ITEMS.register("backpack_medium", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> BACKPACK_LARGE = ITEMS.register("backpack_large", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> BACKPACK_ELITE = ITEMS.register("backpack_elite", plainStack(MiSharoRarity.LEGENDARY, 1));
    public static final RegistryObject<Item> BACKPACK_ULTIMATE = ITEMS.register("backpack_ultimate", plainStack(MiSharoRarity.MYTHIC, 1));
    public static final RegistryObject<Item> PORTABLE_CHEST = ITEMS.register("portable_chest", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> FOOD_BAG = ITEMS.register("food_bag", plainStack(MiSharoRarity.UNCOMMON, 1));
    public static final RegistryObject<Item> TOOL_BAG = ITEMS.register("tool_bag", plainStack(MiSharoRarity.UNCOMMON, 1));

    // ----- Tools / gadgets -----
    public static final RegistryObject<Item> BUILDER_HAMMER = ITEMS.register("builder_hammer", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> MINING_SCANNER = ITEMS.register("mining_scanner", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> LIGHT_ORB = ITEMS.register("light_orb", plainStack(MiSharoRarity.UNCOMMON, 1));
    public static final RegistryObject<Item> HOME_BEACON = ITEMS.register("home_beacon", plainStack(MiSharoRarity.RARE, 1));

    // ----- Control -----
    public static final RegistryObject<Item> COMMAND_TABLET = ITEMS.register("command_tablet",
            () -> new CommandTabletItem(new Item.Properties().stacksTo(1), MiSharoRarity.EPIC));
    public static final RegistryObject<Item> COMPANION_BELL = ITEMS.register("companion_bell",
            () -> new CompanionBellItem(new Item.Properties().stacksTo(1), MiSharoRarity.RARE));
    public static final RegistryObject<Item> RECALL_STONE = ITEMS.register("recall_stone",
            () -> new CompanionBellItem(new Item.Properties().stacksTo(16), MiSharoRarity.RARE));

    // ----- Blueprints -----
    public static final RegistryObject<Item> BLUEPRINT_BOOK = ITEMS.register("blueprint_book", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> BLUEPRINT_SCROLL = ITEMS.register("blueprint_scroll", plainStack(MiSharoRarity.RARE, 16));

    // ----- Trinkets & badges -----
    public static final RegistryObject<Item> FRIENDSHIP_RING = ITEMS.register("friendship_ring", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> WARRIOR_BADGE = ITEMS.register("warrior_badge", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> FARMER_BADGE = ITEMS.register("farmer_badge", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> BUILDER_BADGE = ITEMS.register("builder_badge", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> MINER_BADGE = ITEMS.register("miner_badge", plainStack(MiSharoRarity.RARE, 1));
    public static final RegistryObject<Item> EXPLORER_BADGE = ITEMS.register("explorer_badge", plainStack(MiSharoRarity.RARE, 1));

    // ----- Cosmetics / Elite Armor Set -----
    public static final RegistryObject<Item> ROYAL_CAPE = ITEMS.register("royal_cape", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> ELITE_HELMET = ITEMS.register("elite_helmet", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> ELITE_CHESTPLATE = ITEMS.register("elite_chestplate", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> ELITE_LEGGINGS = ITEMS.register("elite_leggings", plainStack(MiSharoRarity.EPIC, 1));
    public static final RegistryObject<Item> ELITE_BOOTS = ITEMS.register("elite_boots", plainStack(MiSharoRarity.EPIC, 1));

    // ----- Skill reset -----
    public static final RegistryObject<Item> SKILL_RESET_CRYSTAL = ITEMS.register("skill_reset_crystal", plainStack(MiSharoRarity.EPIC, 16));

    // ----- Creative spawn egg -----
    public static final RegistryObject<Item> MI_SHARO_SPAWN_EGG = ITEMS.register("mi_sharo_spawn_egg",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(ModEntities.MI_SHARO, 0x2E64FE, 0xF2F2F2, new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
