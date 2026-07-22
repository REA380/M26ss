package com.misharo.client.screen;

import com.misharo.common.entity.MiSharoEntity;
import com.misharo.common.inventory.MiSharoMenu;
import com.misharo.common.tasks.TaskType;
import com.misharo.network.ChangeTaskPacket;
import com.misharo.network.CycleCombatStylePacket;
import com.misharo.network.MiSharoNetwork;
import com.misharo.network.ToggleSitPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Mi-Sharo control &amp; inventory GUI (Chapter 3 — نظام الواجهة). Shows the companion's stats, a
 * quick task selector, combat-style toggle and stay toggle, plus its inventory.
 */
public class MiSharoScreen extends AbstractContainerScreen<MiSharoMenu> {

    /** A curated subset of tasks cycled by the "Task" button (full list is available via items/API). */
    private static final TaskType[] QUICK_TASKS = {
            TaskType.FOLLOW, TaskType.STAY, TaskType.GUARD_AREA,
            TaskType.MINE_NEARBY, TaskType.MINE_IRON, TaskType.MINE_DIAMOND,
            TaskType.HUNT_MONSTERS, TaskType.DEFEND_OWNER, TaskType.AUTO_PICKUP
    };

    private static final int PANEL_X = 180;

    private Button taskButton;
    private Button combatButton;
    private Button sitButton;

    public MiSharoScreen(MiSharoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 256;
        this.imageHeight = 178;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        int bx = this.leftPos + PANEL_X;
        int by = this.topPos + 74;
        this.taskButton = addRenderableWidget(Button.builder(Component.literal("Task"), b -> cycleTask())
                .bounds(bx, by, 68, 20).build());
        this.combatButton = addRenderableWidget(Button.builder(Component.literal("Combat"), b -> cycleCombat())
                .bounds(bx, by + 22, 68, 20).build());
        this.sitButton = addRenderableWidget(Button.builder(Component.literal("Stay"), b -> toggleSit())
                .bounds(bx, by + 44, 68, 20).build());
        refreshButtons();
    }

    private MiSharoEntity entity() {
        return this.menu.getEntity();
    }

    private void cycleTask() {
        MiSharoEntity e = entity();
        if (e == null) {
            return;
        }
        TaskType current = e.getCurrentTask();
        int index = 0;
        for (int i = 0; i < QUICK_TASKS.length; i++) {
            if (QUICK_TASKS[i] == current) {
                index = (i + 1) % QUICK_TASKS.length;
                break;
            }
        }
        MiSharoNetwork.CHANNEL.sendToServer(new ChangeTaskPacket(e.getId(), QUICK_TASKS[index]));
    }

    private void cycleCombat() {
        MiSharoEntity e = entity();
        if (e != null) {
            MiSharoNetwork.CHANNEL.sendToServer(new CycleCombatStylePacket(e.getId()));
        }
    }

    private void toggleSit() {
        MiSharoEntity e = entity();
        if (e != null) {
            MiSharoNetwork.CHANNEL.sendToServer(new ToggleSitPacket(e.getId()));
        }
    }

    private void refreshButtons() {
        MiSharoEntity e = entity();
        if (e == null) {
            return;
        }
        taskButton.setMessage(Component.translatable(e.getCurrentTask().translationKey()));
        combatButton.setMessage(Component.translatable(e.getCombatStyle().translationKey()));
        sitButton.setMessage(Component.translatable(e.isOrderedToSit()
                ? "misharo.gui.following" : "misharo.gui.stay"));
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        // Main panel background.
        gfx.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xF0202030);
        gfx.fill(x + 1, y + 1, x + this.imageWidth - 1, y + this.imageHeight - 1, 0xF04A4A5A);

        // Slot backgrounds.
        for (var slot : this.menu.slots) {
            gfx.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF2B2B33);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(this.font, this.title, 8, 6, 0xFFFFFF, false);
        gfx.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xE0E0E0, false);

        MiSharoEntity e = entity();
        if (e == null) {
            return;
        }
        int tx = PANEL_X;
        int ty = 6;
        line(gfx, tx, ty, "Lv " + e.getLevel() + "  " + tierName(e), 0xFFAA00);
        line(gfx, tx, ty + 11, "XP " + e.getXp() + "/" + e.getXpToNext(), 0xB0FF80);
        line(gfx, tx, ty + 22, "HP " + (int) e.getHealth() + "/" + (int) e.getMaxHealth(), 0xFF6060);
        line(gfx, tx, ty + 33, "Energy " + e.getEnergy(), 0x60D0FF);
        line(gfx, tx, ty + 44, "Hunger " + e.getHunger(), 0xFFC060);
        line(gfx, tx, ty + 55, "Mood " + e.getMood() + "  Loy " + e.getLoyalty(), 0xC0A0FF);
    }

    private void line(GuiGraphics gfx, int x, int y, String text, int color) {
        gfx.drawString(this.font, text, x, y, color, false);
    }

    private static String tierName(MiSharoEntity e) {
        return e.getTier().name().charAt(0) + e.getTier().name().substring(1).toLowerCase();
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gfx);
        refreshButtons();
        super.render(gfx, mouseX, mouseY, partialTick);
        this.renderTooltip(gfx, mouseX, mouseY);
    }
}
