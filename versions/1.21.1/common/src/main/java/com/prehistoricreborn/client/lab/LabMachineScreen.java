package com.prehistoricreborn.client.lab;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabLayouts;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.lab.LabMenu;
import com.prehistoricreborn.lab.MachineKind;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The machine menus (art: tools/lab_art/menus.py, layout: tools/lab_art/layout.py -> LabLayouts).
 * <ul>
 *   <li>a title bar (the DNA Combinator / Hybridizer has its mode switch at the right of it);</li>
 *   <li>the machine's slots, each showing a faint silhouette of what goes in while it is empty;</li>
 *   <li>amber progress arrows (the incubator: a bar and a temperature slider under each egg);</li>
 *   <li>a status screen: the time left while working, otherwise what to put in, or what is wrong.</li>
 * </ul>
 * The arrows have no tooltip of their own: with JEI installed, hovering them shows JEI's "Show Recipes".
 */
public class LabMachineScreen extends AbstractContainerScreen<LabMenu> {
    private static final ResourceLocation SPRITES = tex("menu_sprites");
    private static final int TITLE_COLOR = 0xF2C14E, LABEL_COLOR = 0xCDBF8E;
    private static final int SCREEN_GREEN = 0x7CFC8C, SCREEN_AMBER = 0xFFC04A, SCREEN_RED = 0xFF6B57;
    /** Sprite sheet positions of the arrow fills by type. */
    private static final int[][] ARROW_UV = {{0, 0}, {0, 20}, {30, 0}};
    private final int[] sentTemperature = {-1, -1, -1, -1, -1};

    public LabMachineScreen(LabMenu menu, Inventory inventory, Component title) {
        //#if MC >= 260100
        //$$ super(menu, inventory, title, LabLayouts.WIDTH, LabLayouts.HEIGHT);
        //#else
        super(menu, inventory, title);
        this.imageWidth = LabLayouts.WIDTH;
        this.imageHeight = LabLayouts.HEIGHT;
        //#endif
        this.inventoryLabelY = LabLayouts.LABEL_Y;
        this.titleLabelY = LabLayouts.TITLE_Y;
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/lab/" + name + ".png");
    }

    private boolean isSwitchable() {
        return this.menu.kind == MachineKind.DNA_COMBINATOR_HYBRIDIZER;
    }

    /** The screen's id: the machine's, or for the combinator / hybridizer the current mode's. */
    private String screenId() {
        if (this.isSwitchable()) return this.menu.mode() == LabMachineBlockEntity.MODE_COMBINATOR ? "dna_combinator" : "dna_hybridizer";
        return this.menu.kind.id();
    }

    private void press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
        this.renderOwnTooltips(g, mouseX, mouseY);
    }

    private int scaled(int lane, int size) {
        int max = this.menu.maxProgress(), p = this.menu.progress(lane);
        return max > 0 && p > 0 ? Math.min(size, p * size / max) : 0;
    }

    // ------------------------------------------------------------------------------------------------ drawing

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos, y = this.topPos;
        g.blit(tex("menu_" + this.screenId()), x, y, 0, 0, this.imageWidth, this.imageHeight);
        // the hints in empty slots
        MachineKind kind = this.menu.kind;
        for (int i = 0; i < kind.slotCount(); i++) {
            Slot slot = this.menu.slots.get(i);
            int hint = kind.slotHint(i);
            if (hint < 0 || slot.hasItem() || !slot.isActive()) continue;
            g.blit(SPRITES, x + slot.x, y + slot.y, hint * 16, 64, 16, 16);
        }
        // the progress arrows
        for (int[] a : LabLayouts.ARROWS.get(this.screenId())) {
            int type = a[2], w = LabLayouts.ARROW_SIZE[type][0], h = LabLayouts.ARROW_SIZE[type][1];
            int u = ARROW_UV[type][0], v = ARROW_UV[type][1];
            if (type == 2) {
                int p = this.scaled(a[3], h);
                if (p > 0) g.blit(SPRITES, x + a[0], y + a[1], u, v, w, p);
            } else {
                int p = this.scaled(a[3], w);
                if (p > 0) g.blit(SPRITES, x + a[0], y + a[1], u, v, p, h);
            }
        }
        if (kind == MachineKind.INCUBATOR) {
            for (int i = 0; i < 5; i++) {
                int ex = x + LabLayouts.EGGS[i][0], ey = y + LabLayouts.EGGS[i][1];
                int p = this.scaled(i, 16);
                if (p > 0) g.blit(SPRITES, ex + LabLayouts.EGG_BAR[0] + 1, ey + LabLayouts.EGG_BAR[1] + 1, 0, 40, p, 2);
                int sx = ex + LabLayouts.EGG_SLIDER[0], sy = ey + LabLayouts.EGG_SLIDER[1], sw = LabLayouts.EGG_SLIDER[2];
                int knob = sx + this.menu.temperature(i) * (sw - 1) / 100 - 1;
                g.blit(SPRITES, knob, sy - 1, 20, 40, 3, 7);
            }
        }
        if (this.isSwitchable()) {
            int[] b = LabLayouts.MODE_BUTTON;
            boolean hover = this.isHovering(b[0], b[1], b[2], b[3], mouseX, mouseY);
            g.blit(SPRITES, x + b[0], y + b[1], hover ? 20 : 0, 50, b[2], b[3]);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Component title = this.isSwitchable() ? Component.translatable("gui.prehistoricreborn.lab.mode." + (this.menu.mode()
                == LabMachineBlockEntity.MODE_COMBINATOR ? "combinator" : "hybridizer")) : this.title;
        g.drawString(this.font, title, this.imageWidth / 2 - this.font.width(title) / 2, this.titleLabelY, TITLE_COLOR, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, LABEL_COLOR, false);
        // the status screen
        int[] m = LabLayouts.MONITOR;
        int color = SCREEN_GREEN;
        int status = this.menu.status();
        Component text;
        if (status == LabMachineBlockEntity.WORKING) {
            text = Component.translatable("gui.prehistoricreborn.lab.screen.working", this.timeLeft());
        } else if (status == LabMachineBlockEntity.IDLE || status < 0 || status >= LabMachineBlockEntity.STATUS_KEYS.length) {
            text = Component.translatable("gui.prehistoricreborn.lab.screen.idle." + this.screenId());
        } else {
            text = Component.translatable("gui.prehistoricreborn.lab.status." + LabMachineBlockEntity.STATUS_KEYS[status]);
            color = status == LabMachineBlockEntity.PAUSED ? SCREEN_AMBER : SCREEN_RED;
        }
        String s = text.getString();
        int room = m[2] - 6;
        if (this.font.width(s) > room) s = this.font.plainSubstrByWidth(s, room - this.font.width("...")) + "...";
        g.drawString(this.font, s, m[0] + m[2] / 2 - this.font.width(s) / 2, m[1] + (m[3] - 8) / 2 + 1, color, false);
    }

    /** The longest time left among the lanes at work, as m:ss. */
    private String timeLeft() {
        int max = this.menu.maxProgress(), ticks = 0;
        for (int lane = 0; lane < Math.max(1, this.menu.kind.lanes); lane++) {
            int p = this.menu.progress(lane);
            if (p > 0) ticks = Math.max(ticks, max - p);
        }
        int seconds = (ticks + 19) / 20;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    // ------------------------------------------------------------------------------------------------ tooltips

    /** The progress arrows {x, y, w, h}, for JEI's "Show Recipes" areas. */
    public int[][] progressAreasForJei() {
        if (this.menu.kind == MachineKind.INCUBATOR) {
            int[][] a = new int[5][];
            for (int i = 0; i < 5; i++) {
                a[i] = new int[]{LabLayouts.EGGS[i][0] + LabLayouts.EGG_BAR[0], LabLayouts.EGGS[i][1] + LabLayouts.EGG_BAR[1],
                        LabLayouts.EGG_BAR[2], LabLayouts.EGG_BAR[3]};
            }
            return a;
        }
        int[][] arrows = LabLayouts.ARROWS.get(this.screenId());
        int[][] a = new int[arrows.length][];
        for (int i = 0; i < arrows.length; i++) {
            a[i] = new int[]{arrows[i][0], arrows[i][1], LabLayouts.ARROW_SIZE[arrows[i][2]][0], LabLayouts.ARROW_SIZE[arrows[i][2]][1]};
        }
        return a;
    }

    private void renderOwnTooltips(GuiGraphics g, int mouseX, int mouseY) {
        if (this.isSwitchable()) {
            int[] b = LabLayouts.MODE_BUTTON;
            if (this.isHovering(b[0], b[1], b[2], b[3], mouseX, mouseY)) {
                g.renderTooltip(this.font, Component.translatable(this.menu.mode() == LabMachineBlockEntity.MODE_COMBINATOR
                        ? "gui.prehistoricreborn.lab.mode.to_hybridizer" : "gui.prehistoricreborn.lab.mode.to_combinator"), mouseX, mouseY);
                return;
            }
        }
        if (this.menu.kind == MachineKind.INCUBATOR) {
            for (int i = 0; i < 5; i++) {
                int sx = LabLayouts.EGGS[i][0] + LabLayouts.EGG_SLIDER[0], sy = LabLayouts.EGGS[i][1] + LabLayouts.EGG_SLIDER[1];
                if (this.isHovering(sx, sy - 1, LabLayouts.EGG_SLIDER[2], LabLayouts.EGG_SLIDER[3] + 2, mouseX, mouseY)) {
                    int t = this.menu.temperature(i);
                    g.renderTooltip(this.font, Component.translatable(t > 50 ? "gui.prehistoricreborn.lab.temperature.male"
                            : "gui.prehistoricreborn.lab.temperature.female", t).withStyle(t > 50 ? ChatFormatting.RED : ChatFormatting.AQUA),
                            mouseX, mouseY);
                    return;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.isSwitchable()) {
            int[] b = LabLayouts.MODE_BUTTON;
            if (this.isHovering(b[0], b[1], b[2], b[3], mouseX, mouseY)) {
                this.press(0);
                if (this.minecraft != null) {
                    this.minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                }
                return true;
            }
        }
        if (button == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && this.menu.getCarried().isEmpty()) {
            this.draggingSlider = this.sliderAt(mouseX, mouseY);
            if (this.draggingSlider >= 0) {
                this.setTemperature(this.draggingSlider, mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        // only a drag that started on a slider moves it (not an item being dragged across the slots over it)
        if (this.draggingSlider >= 0) {
            this.setTemperature(this.draggingSlider, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.draggingSlider >= 0) {
            this.draggingSlider = -1;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    /** Which of the incubator's sliders is under the mouse (or -1). */
    private int sliderAt(double mouseX, double mouseY) {
        if (this.menu.kind != MachineKind.INCUBATOR) return -1;
        for (int i = 0; i < 5; i++) {
            int sx = LabLayouts.EGGS[i][0] + LabLayouts.EGG_SLIDER[0], sy = LabLayouts.EGGS[i][1] + LabLayouts.EGG_SLIDER[1];
            int sw = LabLayouts.EGG_SLIDER[2];
            if (this.isHovering(sx - 1, sy - 2, sw + 2, LabLayouts.EGG_SLIDER[3] + 4, mouseX, mouseY)) return i;
        }
        return -1;
    }

    /** The incubator's sliders: the temperature runs 0-100 across each one. */
    private void setTemperature(int i, double mouseX) {
        int sx = LabLayouts.EGGS[i][0] + LabLayouts.EGG_SLIDER[0];
        int sw = LabLayouts.EGG_SLIDER[2];
        int temp = (int) Math.round((mouseX - this.leftPos - sx) * 100.0 / (sw - 1));
        temp = Math.max(0, Math.min(100, temp));
        if (temp != this.sentTemperature[i]) {
            this.sentTemperature[i] = temp;
            this.press(1000 + i * 128 + temp);
        }
    }

    /** The slider being dragged (-1: none). */
    private int draggingSlider = -1;
}
