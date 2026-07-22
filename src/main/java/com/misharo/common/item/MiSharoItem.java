package com.misharo.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Base item for Mi-Sharo gear. Applies the mod's quality colour to the item name and appends a
 * localised description line ({@code item.misharo.<name>.desc}) plus a quality badge to the tooltip.
 */
public class MiSharoItem extends Item {

    private final MiSharoRarity quality;

    public MiSharoItem(Properties properties, MiSharoRarity quality) {
        super(properties);
        this.quality = quality;
    }

    public MiSharoRarity getQuality() {
        return quality;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(quality.getColor());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = getDescriptionId(stack) + ".desc";
        MutableComponent desc = Component.translatable(key);
        // Only show if a translation actually exists (avoids showing the raw key).
        if (!desc.getString().equals(key)) {
            tooltip.add(desc.withStyle(ChatFormattingGray()));
        }
        tooltip.add(Component.translatable("misharo.quality." + quality.name().toLowerCase())
                .withStyle(quality.getColor()));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    private static net.minecraft.ChatFormatting ChatFormattingGray() {
        return net.minecraft.ChatFormatting.DARK_GRAY;
    }
}
