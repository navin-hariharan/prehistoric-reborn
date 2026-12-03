package com.prehistoricreborn.client;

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
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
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

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CreativeTabSections::onBackground);
        NeoForge.EVENT_BUS.addListener(CreativeTabSections::onForeground);
        NeoForge.EVENT_BUS.addListener(CreativeTabSections::onTooltip);
        NeoForge.EVENT_BUS.addListener(CreativeTabSections::onMouse);
        NeoForge.EVENT_BUS.addListener(CreativeTabSections::onKey);
    }

    // ------------------------------------------------------------------------------------------ which tab is open

    private static Field selectedTabField;
    private static boolean selectedTabFieldFailed;

    /** Is the Prehistoric Reborn tab the one showing? (the selected tab, or - failing that - a banner on screen) */
    private static boolean isOurTab(CreativeModeInventoryScreen screen) {
        if (!selectedTabFieldFailed) {
            try {
                if (selectedTabField == null) {
                    selectedTabField = CreativeModeInventoryScreen.class.getDeclaredField("selectedTab");
                    selectedTabField.setAccessible(true);
                }
                return selectedTabField.get(null) == ModCreativeTabs.PREHISTORIC_REBORN.get();
            } catch (ReflectiveOperationException | RuntimeException e) {
                selectedTabFieldFailed = true;
            }
        }
        for (Slot slot : screen.getMenu().slots) {
            if (ModCreativeTabs.isMarker(slot.getItem())) return true;
        }
        return false;
    }

    /** Where the GUI's top-left corner is in the current pose (the events differ in whether it is translated there). */
    private static int[] origin(GuiGraphics g, CreativeModeInventoryScreen screen) {
        Matrix4f m = g.pose().last().pose();
        return new int[]{Math.round(screen.getGuiLeft() - m.m30()), Math.round(screen.getGuiTop() - m.m31())};
    }

    // ------------------------------------------------------------------------------------------ the panel

    private static void onBackground(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof CreativeModeInventoryScreen screen) || !isOurTab(screen)) return;
        GuiGraphics g = event.getGuiGraphics();
        int[] o = origin(g, screen);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(FRAME, o[0], o[1], GUI_W, GUI_H, 0.0F, 0.0F, GUI_W * HD, GUI_H * HD, GUI_W * HD, GUI_H * HD);
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------------------------------ the banners

    private static void onForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof CreativeModeInventoryScreen screen)) return;
        GuiGraphics g = event.getGuiGraphics();
        int[] o = origin(g, screen);
        int mx = event.getMouseX(), my = event.getMouseY();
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
            int sx = screen.getGuiLeft() + slot.x - 1, sy = screen.getGuiTop() + slot.y - 1;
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

    private static void onTooltip(RenderTooltipEvent.Pre event) {
        if (ModCreativeTabs.isMarker(event.getItemStack())) event.setCanceled(true);
    }

    private static void onMouse(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !ModCreativeTabs.isMarker(slot.getItem())) return;
        event.setCanceled(true);                                      // markers are never picked up
        Section section = ModCreativeTabs.sectionOf(slot.getItem());
        if (section == null || event.getButton() != 0) return;
        ModCreativeTabs.toggle(section);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        refresh(screen);
    }

    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) return;
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !ModCreativeTabs.isMarker(slot.getItem())) return;
        // number keys / drop / pick / swap: nothing happens to a marker (Escape, E and the rest still work)
        Minecraft mc = Minecraft.getInstance();
        int key = event.getKeyCode(), scan = event.getScanCode();
        boolean blocked = mc.options.keyDrop.matches(key, scan) || mc.options.keyPickItem.matches(key, scan)
                || mc.options.keySwapOffhand.matches(key, scan);
        for (int i = 0; i < 9 && !blocked; i++) blocked = mc.options.keyHotbarSlots[i].matches(key, scan);
        if (blocked) event.setCanceled(true);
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
        try {
            return scrollField().getFloat(screen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0.0F;
        }
    }

    private static void setScroll(CreativeModeInventoryScreen screen, float scroll) {
        if (scroll <= 0.0F) return;
        try {
            float s = Math.min(1.0F, scroll);
            scrollField().setFloat(screen, s);
            Method scrollTo = CreativeModeInventoryScreen.ItemPickerMenu.class.getDeclaredMethod("scrollTo", float.class);
            scrollTo.setAccessible(true);
            scrollTo.invoke(screen.getMenu(), s);
        } catch (ReflectiveOperationException | RuntimeException e) {
            // keep the top
        }
    }
}
