package com.prehistoricreborn.client;

import org.jetbrains.annotations.Nullable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.systems.RenderSystem;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModCreativeTabs;
import com.prehistoricreborn.registry.ModCreativeTabs.Section;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * The look and the behaviour of the Prehistoric Reborn creative tab (client only):
 * <ul>
 *   <li>the panel: the stone-and-wood frame with rivets, the "Prehistoric Reborn" title plaque, the leaf-and-gear and
 *       acorn corner ornaments and the slot cells, drawn in HD over the tab's background;</li>
 *   <li>every section's header row becomes its banner: icon box, colour, name and motif, then the number of items and
 *       a collapse arrow;</li>
 *   <li>clicking a banner collapses / expands that section (the tab is rebuilt and the scroll position kept);</li>
 *   <li>the invisible markers under the banners can't be picked up, dragged or hot-keyed, and show no tooltip.</li>
 * </ul>
 * Art: cut from the design image by tools/creative_tab_art/make_art.py. Purely additive: other tabs and other screens
 * are never touched.
 */
public final class CreativeTabSections {
    private static final int GUI_W = 195, GUI_H = 136;
    private static final int BANNER_W = 162, BANNER_H = 18;
    /** The HD textures are 4 texture pixels per GUI pixel. */
    private static final int HD = 4;
    private static final ResourceLocation FRAME = tex("frame");
    private static final ResourceLocation GLYPHS = tex("glyphs");
    /** glyphs.png: digits 0-9 in 6 x 8 cells, then the down arrow (10 x 6) and the right arrow (6 x 10). */
    private static final int GLYPHS_W = (60 + 10 + 6) * HD, GLYPHS_H = 10 * HD;

    private CreativeTabSections() {}

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/creative/" + name + ".png");
    }


    // ------------------------------------------------------------------------------------------ which tab is open

    private static Field selectedTabField;
    private static boolean selectedTabFieldFailed;

    /**
     * The container screen's position and hovered slot, and vanilla's private creative-screen state. NeoForge and Forge
     * have getters for the first three (and run with Mojang's names, so {@link Reflective} finds the rest); on Fabric
     * the Fabric module answers with accessor mixins. Each loader's client setup sets {@link #access}.
     */
    public interface ScreenAccess {
        int guiLeft(AbstractContainerScreen<?> screen);

        int guiTop(AbstractContainerScreen<?> screen);

        @Nullable
        Slot slotUnderMouse(AbstractContainerScreen<?> screen);

        @Nullable
        CreativeModeTab selectedTab();

        float getScroll(CreativeModeInventoryScreen screen);

        void setScroll(CreativeModeInventoryScreen screen, float scroll);
    }

    /** The private creative-screen state by reflection, by Mojang name (NeoForge, Forge). */
    public abstract static class Reflective implements ScreenAccess {
        @Nullable
        @Override
        public CreativeModeTab selectedTab() {
            if (selectedTabFieldFailed) return null;
            try {
                if (selectedTabField == null) {
                    selectedTabField = CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
                    selectedTabField.setAccessible(true);
                }
                return (CreativeModeTab) selectedTabField.get(null);
            } catch (ReflectiveOperationException | RuntimeException e) {
                selectedTabFieldFailed = true;
                return null;
            }
        }

        @Override
        public float getScroll(CreativeModeInventoryScreen screen) {
            try {
                return scrollField().getFloat(screen);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return 0.0F;
            }
        }

        @Override
        public void setScroll(CreativeModeInventoryScreen screen, float s) {
            try {
                scrollField().setFloat(screen, s);
                Method scrollTo = CreativeModeInventoryScreen.ItemPickerMenu.class.getDeclaredMethod("scrollTo", float.class);
                scrollTo.setAccessible(true);
                scrollTo.invoke(screen.getMenu(), s);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // keep the top
            }
        }
    }

    /** Set by the loader's client setup. */
    public static ScreenAccess access;

    /** Is the Prehistoric Reborn tab the one showing? (it is the selected tab, or its section markers are on screen) */
    private static boolean isOurTab(CreativeModeInventoryScreen screen) {
        CreativeModeTab selected = access.selectedTab();
        if (selected != null && selected == ModCreativeTabs.PREHISTORIC_REBORN.get()) return true;
        for (Slot slot : screen.getMenu().slots) {
            if (ModCreativeTabs.isMarker(slot.getItem())) return true;
        }
        return false;
    }

    /** Where the GUI's top-left corner is in the current pose (the events differ in whether it is translated there). */
    private static int[] origin(GuiGraphics g, CreativeModeInventoryScreen screen) {
        //#if MC >= 12106
        //$$ return new int[]{Math.round(access.guiLeft(screen) - com.prehistoricreborn.client.version.Gfx.originX(g)),
        //$$         Math.round(access.guiTop(screen) - com.prehistoricreborn.client.version.Gfx.originY(g))};
        //#else
        Matrix4f m = g.pose().last().pose();
        return new int[]{Math.round(access.guiLeft(screen) - m.m30()), Math.round(access.guiTop(screen) - m.m31())};
        //#endif
    }

    // ------------------------------------------------------------------------------------------ the panel

    /** After the container screen drew its background (loader glue: NeoForge / Forge ContainerScreenEvent.Render.Background, Fabric mixin). */
    public static void renderBackground(AbstractContainerScreen<?> container, GuiGraphics g) {
        if (!(container instanceof CreativeModeInventoryScreen screen) || !isOurTab(screen)) return;
        int[] o = origin(g, screen);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(FRAME, o[0], o[1], GUI_W, GUI_H, 0.0F, 0.0F, GUI_W * HD, GUI_H * HD, GUI_W * HD, GUI_H * HD);
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------------------------------ the banners

    /** After the container screen drew its labels, in its translated pose (loader glue: ContainerScreenEvent.Render.Foreground / Fabric mixin). */
    public static void renderForeground(AbstractContainerScreen<?> container, GuiGraphics g, int mx, int my) {
        if (!(container instanceof CreativeModeInventoryScreen screen)) return;
        int[] o = origin(g, screen);
        boolean any = false;
        for (Slot slot : screen.getMenu().slots) {
            ItemStack stack = slot.getItem();
            Section section = ModCreativeTabs.sectionOf(stack);
            if (section == null || ModCreativeTabs.segmentOf(stack) != 0) continue;   // drawn once, from the first piece
            if (!any) {
                g.pose().pushPose();
                g.pose().translate(0.0F, 0.0F, 300.0F);                   // over the slot items, under the tooltips
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                any = true;
            }
            int x = o[0] + slot.x - 1, y = o[1] + slot.y - 1;
            int sx = access.guiLeft(screen) + slot.x - 1, sy = access.guiTop(screen) + slot.y - 1;
            boolean hover = mx >= sx && mx < sx + BANNER_W && my >= sy && my < sy + BANNER_H;
            drawBanner(g, section, ModCreativeTabs.countOf(stack), x, y, hover);
        }
        if (any) {
            RenderSystem.disableBlend();
            g.pose().popPose();
        }
    }

    private static void drawBanner(GuiGraphics g, Section section, int count, int x, int y, boolean hover) {
        g.blit(section.banner(), x, y, BANNER_W, BANNER_H, 0.0F, 0.0F, BANNER_W * HD, BANNER_H * HD, BANNER_W * HD, BANNER_H * HD);
        if (hover) g.fill(x + 17, y + 2, x + BANNER_W - 2, y + BANNER_H - 2, 0x22FFFFFF);
        // the count (right-aligned before the arrow) and the arrow, in the section's lettering colour
        int c = section.textColor;
        g.setColor((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, 1.0F);
        String n = Integer.toString(count);
        int left = x + 135 - (n.length() - 1) * 5;                                // one digit sits at 135..141
        for (int i = 0; i < n.length(); i++) {
            int digit = n.charAt(i) - '0';
            g.blit(GLYPHS, left + i * 5, y + 6, 6, 8, digit * 6 * HD, 0.0F, 6 * HD, 8 * HD, GLYPHS_W, GLYPHS_H);
        }
        if (ModCreativeTabs.isCollapsed(section)) {                               // pointing right when collapsed
            g.blit(GLYPHS, x + 150, y + 4, 6, 10, 70 * HD, 0.0F, 6 * HD, 10 * HD, GLYPHS_W, GLYPHS_H);
        } else {
            g.blit(GLYPHS, x + 148, y + 7, 10, 6, 60 * HD, 0.0F, 10 * HD, 6 * HD, GLYPHS_W, GLYPHS_H);
        }
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    // ------------------------------------------------------------------------------------------ input

    /** @return true: no tooltip for this stack (the section markers) */
    public static boolean hideTooltip(ItemStack stack) {
        return ModCreativeTabs.isMarker(stack);
    }

    /** A mouse click on a screen, before the screen handles it. @return true: cancel the click */
    public static boolean mouseClicked(Screen anyScreen, int button) {
        if (!(anyScreen instanceof CreativeModeInventoryScreen screen)) return false;
        Slot slot = access.slotUnderMouse(screen);
        if (slot == null || !ModCreativeTabs.isMarker(slot.getItem())) return false;
        // markers are never picked up: the click is cancelled
        Section section = ModCreativeTabs.sectionOf(slot.getItem());
        if (section == null || button != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return true;
        ModCreativeTabs.toggle(section);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        refresh(screen);
        return true;
    }

    /** A key press on a screen, before the screen handles it. @return true: cancel the key press */
    public static boolean keyPressed(Screen anyScreen, int key, int scan) {
        if (!(anyScreen instanceof CreativeModeInventoryScreen screen)) return false;
        Slot slot = access.slotUnderMouse(screen);
        if (slot == null || !ModCreativeTabs.isMarker(slot.getItem())) return false;
        // number keys / drop / pick / swap: nothing happens to a marker (Escape, E and the rest still work)
        Minecraft mc = Minecraft.getInstance();
        boolean blocked = mc.options.keyDrop.matches(key, scan) || mc.options.keyPickItem.matches(key, scan)
                || mc.options.keySwapOffhand.matches(key, scan);
        for (int i = 0; i < 9 && !blocked; i++) blocked = mc.options.keyHotbarSlots[i].matches(key, scan);
        return blocked;
    }

    /** Rebuilds the tab with the new collapsed set and reopens the screen on it, keeping the scroll position. */
    private static void refresh(CreativeModeInventoryScreen old) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        boolean op = mc.options.operatorItemsTab().get();
        CreativeModeTab tab = ModCreativeTabs.PREHISTORIC_REBORN.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(player.connection.enabledFeatures(),
                op && player.canUseGameMasterBlocks(), player.level().registryAccess()));
        float scroll = getScroll(old);
        CreativeModeInventoryScreen screen = new CreativeModeInventoryScreen(player, player.connection.enabledFeatures(), op);
        mc.setScreen(screen);
        setScroll(screen, scroll);
    }

    // The scroll position is private to the vanilla screen: carried over by reflection (Mojang names at runtime on
    // NeoForge); if that ever fails the tab simply reopens at the top.
    private static Field scrollField() throws NoSuchFieldException {
        Field f = CreativeModeInventoryScreen.class.getDeclaredField("scrollOffs");
        f.setAccessible(true);
        return f;
    }

    private static float getScroll(CreativeModeInventoryScreen screen) {
        return access.getScroll(screen);
    }

    private static void setScroll(CreativeModeInventoryScreen screen, float scroll) {
        if (scroll > 0.0F) access.setScroll(screen, Math.min(1.0F, scroll));
    }
}
