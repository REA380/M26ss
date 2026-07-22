package com.misharo.common.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Central configuration for Mi-Sharo (Chapter 12 — Config / Game Balance).
 *
 * <p>Players can tune the companion's difficulty, intelligence, and behaviour to match their
 * playstyle without touching code.</p>
 */
public final class MiSharoConfig {

    public static final ForgeConfigSpec SPEC;
    public static final Common COMMON;

    static {
        final Pair<Common, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Common::new);
        SPEC = pair.getRight();
        COMMON = pair.getLeft();
    }

    private MiSharoConfig() {
    }

    public static final class Common {

        public final ForgeConfigSpec.DoubleValue followStartDistance;
        public final ForgeConfigSpec.DoubleValue followStopDistance;
        public final ForgeConfigSpec.DoubleValue teleportDistance;

        public final ForgeConfigSpec.BooleanValue allowBlockBreaking;
        public final ForgeConfigSpec.BooleanValue allowBlockPlacing;
        public final ForgeConfigSpec.BooleanValue protectVillagers;
        public final ForgeConfigSpec.BooleanValue autoTorch;
        public final ForgeConfigSpec.BooleanValue autoEat;

        public final ForgeConfigSpec.IntValue autoSaveIntervalTicks;
        public final ForgeConfigSpec.IntValue hungerDrainTicks;
        public final ForgeConfigSpec.IntValue energyDrainTicks;
        public final ForgeConfigSpec.DoubleValue combatDamageMultiplier;
        public final ForgeConfigSpec.IntValue maxLevel;
        public final ForgeConfigSpec.IntValue lowHealthEscapePercent;
        public final ForgeConfigSpec.BooleanValue ownerOnlyCommands;

        Common(ForgeConfigSpec.Builder b) {
            b.comment("Mi-Sharo Helper — behaviour and balance settings").push("behaviour");

            followStartDistance = b.comment("Distance (blocks) at which Mi-Sharo starts following the owner")
                    .defineInRange("followStartDistance", 4.0D, 1.0D, 32.0D);
            followStopDistance = b.comment("Distance (blocks) at which Mi-Sharo stops approaching the owner")
                    .defineInRange("followStopDistance", 2.0D, 0.5D, 16.0D);
            teleportDistance = b.comment("Distance (blocks) beyond which Mi-Sharo teleports to the owner")
                    .defineInRange("teleportDistance", 24.0D, 8.0D, 128.0D);

            allowBlockBreaking = b.comment("Allow Mi-Sharo to break blocks (mining, land clearing)")
                    .define("allowBlockBreaking", true);
            allowBlockPlacing = b.comment("Allow Mi-Sharo to place blocks (building, torches, bridges)")
                    .define("allowBlockPlacing", true);
            protectVillagers = b.comment("Mi-Sharo defends nearby villagers from monsters")
                    .define("protectVillagers", true);
            autoTorch = b.comment("Mi-Sharo automatically places torches in dark areas")
                    .define("autoTorch", true);
            autoEat = b.comment("Mi-Sharo automatically eats when hungry")
                    .define("autoEat", true);

            b.pop().push("systems");

            autoSaveIntervalTicks = b.comment("Interval (ticks) between periodic state logging / auto-save hooks")
                    .defineInRange("autoSaveIntervalTicks", 1200, 100, 12000);
            hungerDrainTicks = b.comment("Ticks between each point of hunger drain")
                    .defineInRange("hungerDrainTicks", 600, 20, 24000);
            energyDrainTicks = b.comment("Ticks between each point of energy drain while working")
                    .defineInRange("energyDrainTicks", 200, 20, 24000);
            combatDamageMultiplier = b.comment("Global multiplier applied to Mi-Sharo attack damage (game balance)")
                    .defineInRange("combatDamageMultiplier", 1.0D, 0.1D, 5.0D);
            maxLevel = b.comment("Maximum level Mi-Sharo can reach")
                    .defineInRange("maxLevel", 100, 1, 100);
            lowHealthEscapePercent = b.comment("Health percent below which Mi-Sharo flees (Auto Escape)")
                    .defineInRange("lowHealthEscapePercent", 20, 0, 100);
            ownerOnlyCommands = b.comment("Only the owner may command / open GUI (recommended for servers)")
                    .define("ownerOnlyCommands", true);

            b.pop();
        }
    }
}
