package com.misharo.common.item;

import net.minecraft.ChatFormatting;

/**
 * Item quality system (Chapter 2 — نظام جودة العناصر).
 *
 * <p>Eight grades, each with its own name colour, mirroring the design bible's colour ladder:
 * gray → white → green → blue → purple → orange → red → gold.</p>
 */
public enum MiSharoRarity {
    COMMON(ChatFormatting.GRAY),
    UNCOMMON(ChatFormatting.WHITE),
    RARE(ChatFormatting.GREEN),
    EPIC(ChatFormatting.AQUA),
    LEGENDARY(ChatFormatting.LIGHT_PURPLE),
    MYTHIC(ChatFormatting.GOLD),
    ANCIENT(ChatFormatting.RED),
    DIVINE(ChatFormatting.YELLOW);

    private final ChatFormatting color;

    MiSharoRarity(ChatFormatting color) {
        this.color = color;
    }

    public ChatFormatting getColor() {
        return color;
    }
}
