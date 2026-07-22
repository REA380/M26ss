package com.misharo.common.inventory;

import com.misharo.common.entity.MiSharoEntity;
import com.misharo.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Container menu backing Mi-Sharo's GUI (Chapter 3 — الواجهة, Chapter 7 — المخزون).
 * Exposes the companion's 27-slot inventory alongside the player's inventory.
 */
public class MiSharoMenu extends AbstractContainerMenu {

    private static final int INV_COLUMNS = 9;
    private static final int INV_ROWS = 3;
    private static final int MISHARO_SLOTS = INV_COLUMNS * INV_ROWS;

    private final Container misharoInventory;
    @Nullable
    private final MiSharoEntity entity;

    /** Client-side factory constructor (reads the entity id from the network buffer). */
    public MiSharoMenu(int windowId, Inventory playerInventory, FriendlyByteBuf data) {
        this(windowId, playerInventory, resolve(playerInventory, data.readInt()));
    }

    /** Server-side constructor. */
    public MiSharoMenu(int windowId, Inventory playerInventory, @Nullable MiSharoEntity entity) {
        super(ModMenus.MI_SHARO_MENU.get(), windowId);
        this.entity = entity;
        this.misharoInventory = entity != null ? entity.getInventory() : new SimpleContainer(MISHARO_SLOTS);

        // Mi-Sharo inventory (3x9) — top.
        for (int row = 0; row < INV_ROWS; row++) {
            for (int col = 0; col < INV_COLUMNS; col++) {
                addSlot(new Slot(misharoInventory, col + row * INV_COLUMNS, 8 + col * 18, 18 + row * 18));
            }
        }

        // Player inventory (3x9) — middle.
        int playerY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, playerY + row * 18));
            }
        }
        // Player hotbar.
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, playerY + 58));
        }
    }

    @Nullable
    public MiSharoEntity getEntity() {
        return entity;
    }

    @Nullable
    private static MiSharoEntity resolve(Inventory playerInventory, int entityId) {
        Entity e = playerInventory.player.level().getEntity(entityId);
        return e instanceof MiSharoEntity m ? m : null;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < MISHARO_SLOTS) {
                if (!this.moveItemStackTo(stack, MISHARO_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, MISHARO_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return entity != null && entity.isAlive() && entity.distanceToSqr(player) < 64.0D
                && entity.canBeCommandedBy(player);
    }
}
