package com.prehistoricreborn.client.guidebook;

import com.mojang.blaze3d.systems.RenderSystem;
import com.prehistoricreborn.client.HandbookScreen;
import com.prehistoricreborn.client.guidebook.GuideData.Animal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The Paleontologist's Handbook, drawn as an open field book on a 576 x 320 canvas scaled to fit the window (every
 * position comes from guidebook/layout.json; tools/guidebook/preview.py draws the same pages offline - keep the two
 * in step). Tabs on the right open the book's sections: the guide, each group of animals (a photo index, then each
 * animal's spreads: profile, abilities and skins, genetics, and the full chapter text) and the genetics lab; ribbons
 * at the foot open the stamp page and the search. Anything clickable gets a white outline when hovered. Left/right
 * arrows (or the mouse wheel) turn pages, Backspace goes up a level, Esc closes a picture, then the book.
 */
public class GuideScreen extends Screen {
    static final int W = 576, H = 320;
    static final int INK = 0x3B2A17, MUTED = 0x6E5233, LIGHT = 0x9A7C55, LINK = 0x9A2A10, CREAM = 0xFBF0D8;
    static final String P = "guidebook." + GuideData.NS + ".";
    static final String[] TABS = {"guide", "small", "hunters", "hybrids", "fliers", "horned", "duckbills", "sauropods", "sea", "lab"};
    static final String[] ANIMAL_PAGES = {"profile", "abilities", "genetics"};
    static final String[] LAB_ICONS = {"dna_extraction_syringe", "dna_extractor", "dna_sequencer", "dna_combinator_hybridizer", "dna_synthesizer",
            "embryonic_machine", "embryo_calcification_machine", "incubator"};
    private static final Map<String, Integer> GROUP_DARK = Map.ofEntries(Map.entry("guide", 0x6A3F10), Map.entry("small", 0x2F4A17),
            Map.entry("hunters", 0x4E120C), Map.entry("hybrids", 0x2A1446), Map.entry("fliers", 0x163650), Map.entry("horned", 0x5A2A0C),
            Map.entry("duckbills", 0x0F3F3A), Map.entry("sauropods", 0x3A4210), Map.entry("sea", 0x0F2448),
            Map.entry("lab", 0x0F3A2A), Map.entry("stamps", 0x5A3A08), Map.entry("search", 0x2A2048));

    enum View { GUIDE, CHAPTER, GROUP, ANIMAL, LAB, STAMPS, SEARCH }

    /** Something clickable / hoverable drawn this frame (canvas coordinates). */
    private record Hot(float x, float y, float w, float h, Runnable click, List<Component> tip, ItemStack item) {}

    private final GuideData data;
    private final List<HandbookScreen.Chapter> chapters;
    /** section -> its chapter ids, in the book's order. */
    private final Map<String, List<String>> sections = new LinkedHashMap<>();
    private final Map<String, List<List<NoteLine>>> noteCache = new HashMap<>();
    private final List<Hot> hots = new ArrayList<>();
    private View view = View.GUIDE;
    private String id = "";
    private String sub = "profile";
    private int page;
    private boolean popup;
    private String query = "";
    private GuideStamps stamps;
    private float scale = 1;
    private float ox, oy;
    private float mx = -1, my = -1;

    record NoteLine(String text, int indent, String marker, int color) {}

    private record LabRow(String tier, String animal) {}

    public GuideScreen(List<HandbookScreen.Chapter> chapters) {
        super(Component.translatable(P + "ui.title"));
        GuideData.invalidate();
        this.data = GuideData.get();
        this.chapters = chapters;
        for (HandbookScreen.Chapter ch : chapters) {
            this.sections.computeIfAbsent(ch.section(), k -> new ArrayList<>()).add(ch.id());
        }
    }

    // ============================================================================================ basics

    static String tr(String key, Object... args) {
        return I18n.get(key, args);
    }

    static String ui(String key, Object... args) {
        return tr(P + "ui." + key, args);
    }

    private static String name(String animal) {
        return tr("entity." + GuideData.NS + "." + animal);
    }

    private static int lineH(float scale) {
        return (int) Math.floor(10 * scale + 0.5);
    }

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(GuideData.NS, "textures/gui/guidebook/" + path);
    }

    private ResourceLocation sheet(String animal) {
        return tex("animals/" + animal + ".png");
    }

    private Animal animal(String id) {
        return this.data.animals.get(id);
    }

    private List<String> group(String g) {
        List<String> out = new ArrayList<>();
        for (String c : this.sections.getOrDefault(g, List.of())) out.add(c);
        return out;
    }

    private String groupOf() {
        return switch (this.view) {
            case ANIMAL -> this.sectionOf(this.id);
            case GROUP -> this.id;
            case LAB -> "lab";
            case STAMPS -> "stamps";
            case SEARCH -> "search";
            default -> "guide";
        };
    }

    private String sectionOf(String chapter) {
        for (HandbookScreen.Chapter ch : this.chapters) if (ch.id().equals(chapter)) return ch.section();
        return "guide";
    }

    private static ItemStack stack(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl)) return ItemStack.EMPTY;
        return new ItemStack(BuiltInRegistries.ITEM.get(rl));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    //#if MC >= 12002
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(g);
    }
    //#endif

    private void layoutCanvas() {
        float s = Math.min((this.width - 4) / (float) W, (this.height - 4) / (float) H);
        if (s >= 1) s = (float) Math.floor(s * 2) / 2;   // crisp pixels at whole and half scales
        this.scale = Math.max(0.25F, s);
        this.ox = (this.width - W * this.scale) / 2;
        this.oy = (this.height - H * this.scale) / 2;
    }

    // ============================================================================================ drawing primitives

    private void blit(GuiGraphics g, ResourceLocation t, float x, float y, int u, int v, int w, int h, int tw, int th) {
        RenderSystem.enableBlend();          // (an item drawn before may have turned it off)
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.blit(t, 0, 0, u, v, w, h, tw, th);
        g.pose().popPose();
    }

    private void blitScaled(GuiGraphics g, ResourceLocation t, float x, float y, float dw, float dh, int u, int v, int w, int h, int tw, int th) {
        RenderSystem.enableBlend();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(dw / w, dh / h, 1);
        g.blit(t, 0, 0, u, v, w, h, tw, th);
        g.pose().popPose();
    }

    private int[] sprite(GuiGraphics g, String name, float x, float y) {
        int[] s = this.data.sprites.get(name);
        if (s == null) return new int[]{0, 0, 0, 0};
        this.blit(g, tex("sprites.png"), x, y, s[0], s[1], s[2], s[3], this.data.sheetW, this.data.sheetH);
        return s;
    }

    private boolean over(float x, float y, float w, float h) {
        return this.mx >= x && this.mx < x + w && this.my >= y && this.my < y + h;
    }

    private boolean spriteHover(GuiGraphics g, String name, float x, float y, float w, float h) {
        if (this.over(x, y, w, h) && this.data.sprites.containsKey(name + "_hover")) {
            this.sprite(g, name + "_hover", x - 1, y - 1);
            return true;
        }
        return false;
    }

    private void hot(float x, float y, float w, float h, Runnable click, Component... tip) {
        this.hots.add(new Hot(x, y, w, h, click, List.of(tip), ItemStack.EMPTY));
    }

    private void item(GuiGraphics g, String id, float x, float y, float s, boolean tooltip) {
        ItemStack st = stack(id);
        if (st.isEmpty()) return;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1);
        g.renderItem(st, 0, 0);
        g.pose().popPose();
        if (tooltip) this.hots.add(new Hot(x, y, 16 * s, 16 * s, null, List.of(), st));
    }

    private float width(String s, float sc) {
        return this.font.width(s) * sc;
    }

    void text(GuiGraphics g, String s, float x, float y, int color, float sc, int align, int shadow) {
        float w = this.width(s, sc);
        if (align == 1) x -= w / 2;
        if (align == 2) x -= w;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);   // over item icons
        if (shadow >= 0) this.rawText(g, s, x + sc, y + sc, shadow, sc);
        this.rawText(g, s, x, y, color, sc);
        g.pose().popPose();
    }

    private void rawText(GuiGraphics g, String s, float x, float y, int color, float sc) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(sc, sc, 1);
        g.drawString(this.font, s, 0, 0, 0xFF000000 | color, false);
        g.pose().popPose();
    }

    List<String> split(String s, float width, float sc) {
        List<String> out = new ArrayList<>();
        for (FormattedText t : this.font.getSplitter().splitLines(s, (int) (width / sc), Style.EMPTY)) out.add(t.getString());
        return out;
    }

    /** Word-wrapped text; returns its height. */
    int para(GuiGraphics g, String s, float x, float y, float width, int color, float sc, int maxLines) {
        List<String> lines = new ArrayList<>();
        for (String part : s.split("\n")) {
            List<String> l = this.split(part, width, sc);
            lines.addAll(l.isEmpty() ? List.of("") : l);
        }
        if (maxLines > 0 && lines.size() > maxLines) lines = lines.subList(0, maxLines);
        for (int i = 0; i < lines.size(); i++) this.text(g, lines.get(i), x, y + i * lineH(sc), color, sc, 0, -1);
        return lines.size() * lineH(sc);
    }

    /** One line, shrunk to fit max width (not below minScale). */
    float fitted(GuiGraphics g, String s, float x, float y, float maxW, int color, float sc, boolean center, int shadow, float minScale) {
        float w = this.width(s, 1);
        float k = w > 0 ? Math.min(sc, maxW / w) : sc;
        k = Math.max(k, minScale);
        this.text(g, s, x, y + 8 * (sc - k) / 2, color, k, center ? 1 : 0, shadow);
        return k;
    }

    // ============================================================================================ render

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        this.layoutCanvas();
        this.mx = (mouseX - this.ox) / this.scale;
        this.my = (mouseY - this.oy) / this.scale;
        this.hots.clear();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.pose().pushPose();
        g.pose().translate(this.ox, this.oy, 0);
        g.pose().scale(this.scale, this.scale, 1);
        float popMx = this.mx, popMy = this.my;
        if (this.popup) {                 // nothing under the picture is hovered
            this.mx = -100;
            this.my = -100;
        }
        int[] pages = this.pageCount();
        this.frame(g, pages);
        switch (this.view) {
            case GUIDE -> this.guide(g);
            case CHAPTER -> this.notes(g, this.id, this.page, this.groupOf(), tr("handbook." + GuideData.NS + "." + this.id + ".title"));
            case GROUP -> this.index(g);
            case ANIMAL -> this.animalPage(g);
            case LAB -> this.lab(g);
            case STAMPS -> this.stampPage(g);
            case SEARCH -> this.search(g);
        }
        if (this.popup && this.view == View.ANIMAL) {
            this.mx = popMx;
            this.my = popMy;
            this.hots.clear();
            this.popupPicture(g);
        }
        g.pose().popPose();
        // tooltips, in screen coordinates
        for (int i = this.hots.size() - 1; i >= 0; i--) {
            Hot h = this.hots.get(i);
            if (!this.over(h.x(), h.y(), h.w(), h.h())) continue;
            if (!h.item().isEmpty()) {
                g.renderTooltip(this.font, h.item(), mouseX, mouseY);
                break;
            }
            if (!h.tip().isEmpty()) {
                g.renderComponentTooltip(this.font, h.tip(), mouseX, mouseY);
                break;
            }
        }
    }

    /** [current page, page count] of what is open (count 0: no page arrows). */
    private int[] pageCount() {
        return switch (this.view) {
            case GROUP -> new int[]{this.page, Math.max(1, (this.group(this.id).size() + 17) / 18)};
            case CHAPTER -> new int[]{this.page, (this.notePages(this.id).size() + 1) / 2};
            case LAB -> new int[]{this.page, 1 + (this.labPages().size() + 1) / 2};
            case STAMPS -> new int[]{this.page, Math.max(1, (this.allAnimals().size() + this.stampsPerSpread() - 1) / this.stampsPerSpread())};
            case ANIMAL -> {
                List<String> seq = this.animalSpreads(this.id);
                List<String> grp = this.group(this.sectionOf(this.id));
                int at = seq.indexOf(this.sub), pos = grp.indexOf(this.id);
                boolean back = at > 0 || pos > 0, fwd = at < seq.size() - 1 || pos < grp.size() - 1;
                yield new int[]{back ? 1 : 0, fwd ? 3 : 1};
            }
            default -> new int[]{0, 0};
        };
    }

    private void frame(GuiGraphics g, int[] pages) {
        String grp = this.groupOf();
        this.blit(g, tex("book.png"), 0, 0, 0, 0, W, H, W, H);
        this.blit(g, tex("deco/" + grp + ".png"), 0, 0, 0, 0, W, H, W, H);
        GuideData d = this.data;
        for (int i = 0; i < TABS.length; i++) {
            String tab = TABS[i];
            float y = d.f("tabs.y") + i * d.f("tabs.step");
            boolean on = tab.equals(grp);
            float x = on ? d.f("tabs.x_on") : d.f("tabs.x");
            this.sprite(g, on ? "tab_" + tab + "_on" : "tab_" + tab, x, y);
            if (!on) this.spriteHover(g, "tab_" + tab, x, y, d.f("tabs.w"), d.f("tabs.h"));
            this.item(g, tabIcon(tab), x + d.f("tabs.icon_dx"), y + d.f("tabs.icon_dy"), 1, false);
            String label = tab.equals("lab") ? ui("tab.lab") : tr("handbook." + GuideData.NS + ".section." + tab);
            this.hot(x, y, d.f("tabs.w"), d.f("tabs.h"), () -> this.openTab(tab), Component.literal(label));
        }
        for (String k : new String[]{"stamps", "search"}) {
            float x = d.f("bookmarks." + k, 0), y = d.f("bookmarks." + k, 1);
            boolean on = this.view == (k.equals("stamps") ? View.STAMPS : View.SEARCH);
            float dy = on ? 2 : 0;
            this.sprite(g, on ? "bookmark_" + k + "_on" : "bookmark_" + k, x, y + dy);
            if (!on) this.spriteHover(g, "bookmark_" + k, x, y, d.f("bookmarks.w"), d.f("bookmarks.h"));
            this.sprite(g, k.equals("stamps") ? "trophy" : "magnifier", x + d.f("bookmarks.icon_dx"), y + d.f("bookmarks.icon_dy") + dy);
            this.hot(x, y, d.f("bookmarks.w"), d.f("bookmarks.h"), () -> this.go(k.equals("stamps") ? View.STAMPS : View.SEARCH, "", 0),
                    Component.literal(ui("tip." + k)));
        }
        float cx = d.f("close", 0), cy = d.f("close", 1);
        this.sprite(g, "close", cx, cy);
        this.spriteHover(g, "close", cx, cy, d.f("close", 2), d.f("close", 3));
        this.hot(cx, cy, d.f("close", 2), d.f("close", 3), this::onClose, Component.literal(ui("nav.close")));
        if (pages[1] > 0) {
            for (int k = 0; k < 2; k++) {
                boolean ok = k == 0 ? pages[0] > 0 : pages[0] < pages[1] - 1;
                if (!ok) continue;
                String nm = k == 0 ? "arrow_prev" : "arrow_next";
                float x = d.f(nm, 0), y = d.f(nm, 1);
                this.sprite(g, nm, x, y);
                this.spriteHover(g, nm, x, y, d.f(nm, 2), d.f(nm, 3));
                int dir = k == 0 ? -1 : 1;
                this.hot(x, y, d.f(nm, 2), d.f(nm, 3), () -> this.turn(dir), Component.literal(ui(k == 0 ? "nav.back" : "nav.next")));
            }
        }
    }

    static String tabIcon(String tab) {
        return switch (tab) {
            case "guide" -> GuideData.NS + ":paleontologists_handbook";
            case "small" -> GuideData.NS + ":compsognathus_egg";
            case "hunters" -> GuideData.NS + ":tyrannosaurus_rex_egg";
            case "hybrids" -> GuideData.NS + ":indominus_rex_egg";
            case "fliers" -> GuideData.NS + ":pteranodon_egg";
            case "horned" -> GuideData.NS + ":triceratops_egg";
            case "duckbills" -> GuideData.NS + ":parasaurolophus_egg";
            case "sauropods" -> GuideData.NS + ":brachiosaurus_egg";
            case "sea" -> GuideData.NS + ":mosasaurus_egg";
            default -> GuideData.NS + ":dna_extractor";
        };
    }

    private void ribbon(GuiGraphics g, String title, String grp) {
        GuideData d = this.data;
        float x = d.f("ribbon", 0), y = d.f("ribbon", 1), w = d.f("ribbon", 2);
        this.sprite(g, "ribbon_" + grp, x, y);
        this.fitted(g, title, x + w / 2, y + 6, w - 30, CREAM, 1.5F, true, GROUP_DARK.getOrDefault(grp, 0), 0.9F);
    }

    private void banner(GuiGraphics g, String side, String title, String grp) {
        GuideData d = this.data;
        String k = "banner_" + side;
        float x = d.f(k, 0), y = d.f(k, 1), w = d.f(k, 2);
        this.sprite(g, "banner_" + grp, x, y);
        this.fitted(g, title, x + w / 2, y + 4, w - 22, CREAM, 1, true, GROUP_DARK.getOrDefault(grp, 0), 0.6F);
    }

    // ============================================================================================ navigation

    private void go(View v, String id, int page) {
        if (v == View.STAMPS && this.view != View.STAMPS) this.stamps = GuideStamps.read();
        this.view = v;
        this.id = id;
        this.page = page;
        this.popup = false;
        this.playTurn();
    }

    private void openTab(String tab) {
        switch (tab) {
            case "guide" -> this.go(View.GUIDE, "", 0);
            case "lab" -> this.go(View.LAB, "", 0);
            default -> this.go(View.GROUP, tab, 0);
        }
    }

    private void openAnimal(String animal, String sub) {
        this.go(View.ANIMAL, animal, 0);
        this.sub = this.animal(animal) == null ? "notes0" : sub;
    }

    private List<String> animalSpreads(String animal) {
        List<String> out = new ArrayList<>();
        if (this.animal(animal) != null) out.addAll(List.of(ANIMAL_PAGES));
        int n = Math.max(1, (this.notePages(animal).size() + 1) / 2);
        for (int i = 0; i < n; i++) out.add("notes" + i);
        return out;
    }

    private void turn(int dir) {
        if (this.view == View.ANIMAL) {
            List<String> seq = this.animalSpreads(this.id);
            int at = seq.indexOf(this.sub) + dir;
            if (at >= 0 && at < seq.size()) {
                this.sub = seq.get(at);
                this.popup = false;
                this.playTurn();
                return;
            }
            List<String> grp = this.group(this.sectionOf(this.id));
            int pos = grp.indexOf(this.id) + dir;
            if (pos >= 0 && pos < grp.size()) this.openAnimal(grp.get(pos), "profile");
            return;
        }
        int[] pc = this.pageCount();
        int np = this.page + dir;
        if (pc[1] > 0 && np >= 0 && np < pc[1]) {
            this.page = np;
            this.playTurn();
        }
    }

    private void up() {
        if (this.popup) {
            this.popup = false;
        } else if (this.view == View.ANIMAL) {
            List<String> grp = this.group(this.sectionOf(this.id));
            this.go(View.GROUP, this.sectionOf(this.id), Math.max(0, grp.indexOf(this.id)) / 18);
        } else if (this.view != View.GUIDE) {
            this.go(View.GUIDE, "", 0);
        }
    }

    private void playTurn() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, button);
        float x = (float) ((mouseX - this.ox) / this.scale), y = (float) ((mouseY - this.oy) / this.scale);
        if (this.popup) {
            this.popup = false;
            return true;
        }
        for (int i = this.hots.size() - 1; i >= 0; i--) {
            Hot h = this.hots.get(i);
            if (h.click() != null && x >= h.x() && x < h.x() + h.w() && y >= h.y() && y < h.y() + h.h()) {
                h.click().run();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    //#if MC >= 12002
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    //#else
    //$$ public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
    //#endif
        if (!this.popup && scrollY != 0) this.turn(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE && this.popup) {             // Esc: the picture first
            this.popup = false;
            return true;
        }
        if (this.view == View.SEARCH) {
            if (key == com.mojang.blaze3d.platform.InputConstants.KEY_BACKSPACE && !this.query.isEmpty()) {
                this.query = this.query.substring(0, this.query.length() - 1);
                return true;
            }
            if (key == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || key == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) {          // Enter: the first result
                List<String> res = this.searchResults();
                if (!res.isEmpty()) this.openAnimal(res.get(0), "profile");
                return true;
            }
        }
        if (key == com.mojang.blaze3d.platform.InputConstants.KEY_LEFT || key == com.mojang.blaze3d.platform.InputConstants.KEY_PAGEUP) {
            this.turn(-1);
            return true;
        }
        if (key == com.mojang.blaze3d.platform.InputConstants.KEY_RIGHT || key == com.mojang.blaze3d.platform.InputConstants.KEY_PAGEDOWN) {
            this.turn(1);
            return true;
        }
        if (key == com.mojang.blaze3d.platform.InputConstants.KEY_BACKSPACE || key == com.mojang.blaze3d.platform.InputConstants.KEY_HOME) {
            this.up();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (this.view == View.SEARCH && c >= ' ' && this.query.length() < 24) {
            this.query += c;
            return true;
        }
        return super.charTyped(c, modifiers);
    }

    // ============================================================================================ the animal

    private void animalPage(GuiGraphics g) {
        this.leftTabs(g);
        Animal a = this.animal(this.id);
        if (a == null || this.sub.startsWith("notes")) {
            int spread = this.sub.startsWith("notes") ? Integer.parseInt(this.sub.substring(5)) : 0;
            this.notes(g, this.id, spread, this.sectionOf(this.id), a == null ? name(this.id) : ui("page.notes"));
            return;
        }
        switch (this.sub) {
            case "abilities" -> GuidePages.abilities(this, g, a);
            case "genetics" -> GuidePages.genetics(this, g, a);
            default -> GuidePages.profile(this, g, a);
        }
    }

    private void leftTabs(GuiGraphics g) {
        GuideData d = this.data;
        boolean full = this.animal(this.id) != null;
        String[] icons = {GuideData.NS + ":" + this.id + "_spawn_egg", null, GuideData.NS + ":storage_disc", GuideData.NS + ":paleontologists_handbook"};
        String[] tips = {"page.profile", "page.abilities", "page.genetics", "page.notes"};
        int cur = this.sub.startsWith("notes") ? 3 : List.of(ANIMAL_PAGES).indexOf(this.sub);
        for (int i = 0; i < 4; i++) {
            if (!full && i < 3) continue;
            float y = d.f("left_tabs.y") + i * d.f("left_tabs.step");
            boolean on = i == cur;
            float x = on ? d.f("left_tabs.x_on") : d.f("left_tabs.x");
            this.sprite(g, on ? "lefttab_on" : "lefttab_off", x, y);
            if (!on) this.spriteHover(g, "lefttab_off", x, y, d.f("left_tabs.w"), d.f("left_tabs.h"));
            if (icons[i] != null) this.item(g, icons[i], x + d.f("left_tabs.icon_dx"), y + d.f("left_tabs.icon_dy"), 1, false);
            else this.sprite(g, "ability_claw", x + d.f("left_tabs.icon_dx") - 2, y + d.f("left_tabs.icon_dy") - 2);
            String target = i == 3 ? "notes0" : ANIMAL_PAGES[i];
            this.hot(x, y, d.f("left_tabs.w"), d.f("left_tabs.h"), () -> {
                this.sub = target;
                this.playTurn();
            }, Component.literal(ui(tips[i])));
        }
    }

    // (used by GuidePages)
    GuideData data() {
        return this.data;
    }

    String id() {
        return this.id;
    }

    void ribbonFor(GuiGraphics g, String title, String grp) {
        this.ribbon(g, title, grp);
    }

    void bannerFor(GuiGraphics g, String side, String title, String grp) {
        this.banner(g, side, title, grp);
    }

    int[] spriteAt(GuiGraphics g, String name, float x, float y) {
        return this.sprite(g, name, x, y);
    }

    boolean hoverOutline(GuiGraphics g, String name, float x, float y, float w, float h) {
        return this.spriteHover(g, name, x, y, w, h);
    }

    void sheetPart(GuiGraphics g, String animal, String part, float x, float y, float dw, float dh) {
        GuideData d = this.data;
        int u = d.i("sheet." + part, 0), v = d.i("sheet." + part, 1), w = d.i("sheet." + part, 2), h = d.i("sheet." + part, 3);
        this.blitScaled(g, this.sheet(animal), x, y, dw <= 0 ? w : dw, dh <= 0 ? h : dh, u, v, w, h, d.i("sheet.size", 0), d.i("sheet.size", 1));
    }

    void skin(GuiGraphics g, String animal, int index, float x, float y) {
        GuideData d = this.data;
        int per = d.i("sheet.skins_per_row");
        int u = d.i("sheet.skin0", 0) + (index % per) * d.i("sheet.skin_step", 0);
        int v = d.i("sheet.skin0", 1) + (index / per) * d.i("sheet.skin_step", 1);
        this.blit(g, this.sheet(animal), x, y, u, v, d.i("sheet.skin", 0), d.i("sheet.skin", 1), d.i("sheet.size", 0), d.i("sheet.size", 1));
    }

    void itemAt(GuiGraphics g, String id, float x, float y, float s, boolean tooltip) {
        this.item(g, id, x, y, s, tooltip);
    }

    void hotspot(float x, float y, float w, float h, Runnable click, Component... tip) {
        this.hot(x, y, w, h, click, tip);
    }

    boolean isOver(float x, float y, float w, float h) {
        return this.over(x, y, w, h);
    }

    void showPopup() {
        this.popup = true;
    }

    void open(String animal, String page) {
        this.openAnimal(animal, page);
    }

    private void popupPicture(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(-2000, -2000, 4000, 4000, 0x96100C08);
        this.blit(g, tex("popup.png"), 0, 0, 0, 0, W, H, W, H);
        GuideData d = this.data;
        this.blit(g, tex("animals/" + this.id + "_popup.png"), d.f("popup.image", 0), d.f("popup.image", 1), 0, 0,
                d.i("popup.image", 2), d.i("popup.image", 3), d.i("sheet.popup", 0), d.i("sheet.popup", 1));
        this.text(g, name(this.id), d.f("popup.caption", 0), d.f("popup.caption", 1), INK, 1.5F, 1, -1);
        g.pose().popPose();
    }

    // ============================================================================================ notes

    private List<List<NoteLine>> notePages(String chapter) {
        return this.noteCache.computeIfAbsent(chapter, this::layoutNotes);
    }

    private List<List<NoteLine>> layoutNotes(String chapter) {
        GuideData d = this.data;
        String body = tr("handbook." + GuideData.NS + "." + chapter + ".body");
        float width = d.f("page_left", 2);
        List<NoteLine> lines = new ArrayList<>();
        boolean first = true;
        for (String para : body.split("\n\n")) {
            boolean heading = !para.contains("\n") && para.endsWith(":") && !para.startsWith("- ");
            if (!first) lines.add(null);
            first = false;
            for (String row : para.split("\n")) {
                String marker = null, txt = row;
                int indent = 0;
                int digits = 0;
                while (digits < row.length() && Character.isDigit(row.charAt(digits))) digits++;
                if (row.startsWith("- ")) {
                    marker = "•";
                    txt = row.substring(2);
                    indent = this.font.width(marker) + 2;
                } else if (digits > 0 && digits < 3 && row.startsWith(". ", digits)) {
                    marker = row.substring(0, digits + 1);
                    txt = row.substring(digits + 2);
                    indent = this.font.width(marker + " ");
                }
                List<String> parts = this.split(txt, width - indent, 1);
                for (int i = 0; i < parts.size(); i++) lines.add(new NoteLine(parts.get(i), indent, i == 0 ? marker : null, heading ? LINK : INK));
            }
        }
        int line = d.i("notes.line");
        int capFirst = (d.i("notes.bottom") - d.i("notes.first_top")) / line, cap = (d.i("notes.bottom") - d.i("notes.lines_top")) / line;
        List<List<NoteLine>> pages = new ArrayList<>();
        List<NoteLine> cur = new ArrayList<>();
        int limit = capFirst;
        for (NoteLine ln : lines) {
            if (ln == null && cur.isEmpty()) continue;
            if (cur.size() >= limit) {
                pages.add(cur);
                cur = new ArrayList<>();
                limit = cap;
                if (ln == null) continue;
            }
            cur.add(ln);
        }
        if (!cur.isEmpty()) pages.add(cur);
        return pages;
    }

    private void notes(GuiGraphics g, String chapter, int spread, String grp, String title) {
        GuideData d = this.data;
        List<List<NoteLine>> pages = this.notePages(chapter);
        for (int side = 0; side < 2; side++) {
            int idx = spread * 2 + side;
            if (idx >= pages.size()) break;
            float x = side == 0 ? d.f("page_left", 0) : d.f("page_right", 0);
            float y = idx == 0 ? d.f("notes.first_top") : d.f("notes.lines_top");
            if (idx == 0) this.ribbon(g, title, grp);
            for (NoteLine ln : pages.get(idx)) {
                if (ln != null) {
                    if (ln.marker() != null) this.text(g, ln.marker(), x, y, ln.color(), 1, 0, -1);
                    this.text(g, ln.text(), x + ln.indent(), y, ln.color(), 1, 0, -1);
                }
                y += d.f("notes.line");
            }
            this.text(g, String.valueOf(idx + 1), (side == 0 ? d.f("page_left", 0) : d.f("page_right", 0)) + 108, 282, LIGHT, 0.7F, 1, -1);
        }
    }

    // ============================================================================================ index, guide, lab, stamps, search

    private void index(GuiGraphics g) {
        GuideData d = this.data;
        List<String> ids = this.group(this.id);
        int per = 18, count = Math.max(1, (ids.size() + per - 1) / per);
        this.ribbon(g, tr("handbook." + GuideData.NS + ".section." + this.id), this.id);
        String counter = ui("group.count", ids.size()) + (count > 1 ? "  " + ui("index.page", this.page + 1, count) : "");
        this.text(g, counter, d.f("index.counter", 0), d.f("index.counter", 1), LIGHT, 0.7F, 2, -1);
        float fw = d.f("index.frame", 0), fh = d.f("index.frame", 1);
        for (int i = 0; i < per && this.page * per + i < ids.size(); i++) {
            String aid = ids.get(this.page * per + i);
            int side = i / 9, k = i % 9, row = k / 3, col = k % 3;
            float x = d.f(side == 0 ? "index.cols" : "index.cols_right", col);
            float y = d.f("index.rows", row) + ((row + col) % 2 == 1 ? 2 : 0);
            this.sprite(g, "thumb_frame", x, y);
            this.spriteHover(g, "thumb_frame", x, y, fw, fh);
            if (this.animal(aid) != null) this.sheetPart(g, aid, "thumb", x + 3, y + 3, 0, 0);
            else this.item(g, GuideData.NS + ":" + aid + "_spawn_egg", x + 21, y + 14, 1, false);
            this.fitted(g, name(aid), x + fw / 2, y + d.f("index.caption_y"), fw - 4, INK, 0.7F, true, -1, 0.45F);
            this.hot(x, y, fw, fh, () -> this.openAnimal(aid, "profile"), Component.literal(name(aid)));
        }
    }

    private void guide(GuiGraphics g) {
        GuideData d = this.data;
        this.ribbon(g, tr("handbook." + GuideData.NS + ".section.guide"), "guide");
        this.para(g, ui("guide.intro"), d.f("guide.intro", 0), d.f("guide.intro", 1), d.f("guide.intro", 2), MUTED, d.f("guide.intro", 3), 4);
        List<HandbookScreen.Chapter> guideChapters = new ArrayList<>();
        for (HandbookScreen.Chapter ch : this.chapters) if (ch.section().equals("guide")) guideChapters.add(ch);
        float cw = d.f("guide.card", 0), chh = d.f("guide.card", 1);
        for (int i = 0; i < guideChapters.size(); i++) {
            HandbookScreen.Chapter ch = guideChapters.get(i);
            float cx = d.f("guide.cards", 0) + (i % 2) * d.f("guide.card_step", 0);
            float cy = d.f("guide.cards", 1) + (i / 2) * d.f("guide.card_step", 1);
            this.sprite(g, "note_card", cx, cy);
            this.spriteHover(g, "note_card", cx, cy, cw, chh);
            if (!ch.icons().isEmpty()) {
                g.pose().pushPose();
                g.pose().translate(cx + 4, cy + 5, 0);
                g.renderItem(new ItemStack(ch.icons().get(0)), 0, 0);
                g.pose().popPose();
            }
            String t = tr("handbook." + GuideData.NS + "." + ch.id() + ".title");
            List<String> lines = this.split(t, cw - 26, 0.8F);
            for (int k = 0; k < Math.min(2, lines.size()); k++) {
                this.text(g, lines.get(k), cx + 23, cy + (lines.size() == 1 ? 9 : 5) + k * 8, INK, 0.8F, 0, -1);
            }
            this.hot(cx, cy, cw, chh, () -> this.go(View.CHAPTER, ch.id(), 0), Component.literal(t));
        }
        this.banner(g, "right", ui("nav.contents"), "guide");
        float x = d.f("guide.contents", 0), y = d.f("guide.contents", 1);
        for (int i = 1; i < TABS.length; i++) {
            String tab = TABS[i];
            float yy = y + (i - 1) * d.f("guide.contents_step");
            this.item(g, tabIcon(tab), x, yy, 1, false);
            String nm = tab.equals("lab") ? ui("tab.lab") : tr("handbook." + GuideData.NS + ".section." + tab);
            boolean hover = this.over(x, yy, 210, 18);
            this.text(g, nm, x + 22, yy + 4, hover ? LINK : INK, 1, 0, -1);
            int n = tab.equals("lab") ? 0 : this.group(tab).size();
            if (n > 0) this.text(g, ui("group.count", n), 516, yy + 5, LIGHT, 0.7F, 2, -1);
            this.hot(x, yy, 210, 18, () -> this.openTab(tab));
        }
    }

    private List<String> allAnimals() {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, List<String>> e : this.sections.entrySet()) {
            if (e.getKey().equals("guide")) continue;
            for (String c : e.getValue()) if (this.animal(c) != null) out.add(c);
        }
        return out;
    }

    private List<List<LabRow>> labPages() {
        GuideData d = this.data;
        List<LabRow> rows = new ArrayList<>();
        for (String tier : new String[]{"STAGE_1", "STAGE_2", "HYBRID"}) {
            rows.add(new LabRow(tier, null));
            for (Animal a : this.data.animals.values()) if (a.tier().equals(tier) && !a.parents().isEmpty()) rows.add(new LabRow(null, a.id()));
        }
        int rh = d.i("lab.row_h");
        int capFirst = (278 - d.i("lab.rows_top", 0)) / rh, cap = (278 - d.i("lab.rows_top", 1)) / rh;
        List<List<LabRow>> pages = new ArrayList<>();
        List<LabRow> cur = new ArrayList<>();
        for (LabRow r : rows) {
            int lim = pages.isEmpty() ? capFirst : cap;
            if (cur.size() >= lim || (r.tier() != null && cur.size() >= lim - 1)) {
                pages.add(cur);
                cur = new ArrayList<>();
            }
            cur.add(r);
        }
        pages.add(cur);
        return pages;
    }

    private void lab(GuiGraphics g) {
        GuideData d = this.data;
        List<List<LabRow>> pages = this.labPages();
        if (this.page == 0) {
            this.ribbon(g, ui("lab.title"), "lab");
            float x = d.f("lab.steps", 0), y = d.f("lab.steps", 1);
            for (int i = 0; i < 8; i++) {
                float yy = y + i * d.f("lab.step_h");
                this.item(g, GuideData.NS + ":" + LAB_ICONS[i], x, yy + 2, 1, true);
                this.para(g, ui("lab.step." + (i + 1)), d.f("lab.text_x"), yy + 1, d.f("lab.text_w"), INK, d.f("lab.text_scale"), 3);
            }
            this.banner(g, "right", ui("lab.formulas"), "lab");
            float ty = 42;
            for (String t : new String[]{"stage_1", "stage_2", "hybrid"}) {
                this.sprite(g, "tier_" + t, 304, ty);
                this.fitted(g, ui("tier." + t).toUpperCase(Locale.ROOT), 324, ty + 16, 30,
                        t.equals("stage_1") ? 0x3F7A3A : t.equals("stage_2") ? 0x2F6C9C : 0x9A2A10, 0.7F, true, -1, 0.4F);
                this.text(g, ui("tier." + t), 350, ty + 6, INK, 1, 0, -1);
                this.para(g, ui("tier." + t + ".text"), 350, ty + 17, 166, MUTED, 0.75F, 3);
                ty += 52;
            }
            this.para(g, ui("formula.lab"), 304, ty + 4, 212, LIGHT, 0.7F, 4);
            return;
        }
        for (int side = 0; side < 2; side++) {
            int idx = (this.page - 1) * 2 + side;
            if (idx >= pages.size()) break;
            float x = side == 0 ? d.f("page_left", 0) : d.f("page_right", 0);
            float y = d.f("lab.rows_top", idx == 0 ? 0 : 1);
            if (idx == 0) this.ribbon(g, ui("lab.formulas"), "lab");
            for (LabRow r : pages.get(idx)) {
                if (r.tier() != null) {
                    this.text(g, ui("tier." + r.tier().toLowerCase(Locale.ROOT)), x, y + 8, LINK, 1, 0, -1);
                } else {
                    Animal a = this.animal(r.animal());
                    this.item(g, GuideData.NS + ":" + a.id() + "_egg", x, y + 2, 1, false);
                    boolean hover = this.over(x, y, 112, d.f("lab.row_h"));
                    this.fitted(g, name(a.id()), x + 19, y + 6, 92, hover ? LINK : INK, 0.85F, false, -1, 0.5F);
                    for (int k = 0; k < a.parents().size(); k++) {
                        this.item(g, a.parents().get(k) + "_spawn_egg", x + 116 + k * 25, y + 4, 0.75F, true);
                        if (k > 0) this.sprite(g, "plus", x + 116 + k * 25 - 7, y + 8);
                    }
                    String target = a.id();
                    this.hot(x, y, 112, d.f("lab.row_h"), () -> this.openAnimal(target, "genetics"), Component.literal(name(target)));
                }
                y += d.f("lab.row_h");
            }
        }
    }

    private int stampsPerSpread() {
        GuideData d = this.data;
        int row = d.i("stamps.row");
        return (278 - d.i("stamps.top", 0)) / row * 2 + (278 - d.i("stamps.top", 1)) / row * 2;
    }

    private void stampPage(GuiGraphics g) {
        GuideData d = this.data;
        if (this.stamps == null) this.stamps = GuideStamps.read();
        List<String> ids = this.allAnimals();
        int row = d.i("stamps.row");
        int perLeft = (278 - d.i("stamps.top", 0)) / row * 2, per = this.stampsPerSpread();
        this.ribbon(g, ui("stamps.title"), "stamps");
        int hatched = 0, tamed = 0, tameTotal = 0;
        for (String aid : ids) {
            Animal a = this.animal(aid);
            if (this.stamps.hatched(aid)) hatched++;
            if (a.tameStamp() != null) {
                tameTotal++;
                if (this.stamps.tamed(a.tameStamp(), aid)) tamed++;
            }
        }
        this.para(g, ui("stamps.progress", hatched, ids.size(), tamed, tameTotal), d.f("stamps.progress", 0), d.f("stamps.progress", 1),
                d.f("stamps.progress", 2), MUTED, 0.75F, 1);
        for (int i = 0; i < per && this.page * per + i < ids.size(); i++) {
            String aid = ids.get(this.page * per + i);
            Animal a = this.animal(aid);
            int side = i < perLeft ? 0 : 1, k = side == 0 ? i : i - perLeft, r = k / 2, col = k % 2;
            float cx = d.f(side == 0 ? "stamps.cols" : "stamps.cols_right", col);
            float cy = d.f("stamps.top", side) + r * row;
            this.sprite(g, "stamp_frame", cx, cy);
            this.sheetPart(g, aid, "thumb", cx + 2, cy + 2, 32, 23.4F);
            this.fitted(g, name(aid), cx + d.f("stamps.name_dx"), cy + 1, 64, INK, 0.7F, false, -1, 0.45F);
            boolean h = this.stamps.hatched(aid);
            float sx = cx + d.f("stamps.name_dx"), sy = cy + d.f("stamps.stamp_dy");
            this.sprite(g, h ? "stamp_hatched" : "stamp_hatched_blank", sx, sy);
            this.hot(sx, sy, 18, 18, null, Component.literal(ui("stamps.hatched") + (h ? " ✔" : "")));
            if (a.tameStamp() != null) {
                boolean t = this.stamps.tamed(a.tameStamp(), aid);
                this.sprite(g, t ? "stamp_tamed" : "stamp_tamed_blank", sx + 20, sy);
                this.hot(sx + 20, sy, 18, 18, null, Component.literal(ui("stamps.tamed") + (t ? " ✔" : "")));
            }
            this.hot(cx, cy, 36, 28, () -> this.openAnimal(aid, "profile"), Component.literal(name(aid)));
        }
    }

    private List<String> searchResults() {
        List<String> out = new ArrayList<>();
        String q = this.query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return out;
        for (Map.Entry<String, List<String>> e : this.sections.entrySet()) {
            if (e.getKey().equals("guide")) continue;
            for (String c : e.getValue()) if (name(c).toLowerCase(Locale.ROOT).contains(q) || c.contains(q.replace(' ', '_'))) out.add(c);
        }
        return out;
    }

    private void search(GuiGraphics g) {
        GuideData d = this.data;
        this.ribbon(g, ui("search.title"), "search");
        float x = d.f("search.box", 0), y = d.f("search.box", 1), w = d.f("search.box", 2);
        this.sprite(g, "search_box", x, y);
        this.sprite(g, "magnifier", x + 4, y + 4);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        if (this.query.isEmpty()) this.text(g, ui("search.hint"), x + 18, y + 5, LIGHT, 1, 0, -1);
        else this.text(g, this.query + (blink ? "_" : ""), x + 18, y + 5, INK, 1, 0, -1);
        List<String> res = this.searchResults();
        if (!this.query.isEmpty()) this.text(g, ui("search.results", res.size()), x + w + 4, y + 6, LIGHT, 0.7F, 0, -1);
        float rowH = d.f("search.row"), bottom = d.f("search.bottom");
        int perLeft = (int) ((bottom - d.f("search.rows_top", 0)) / rowH);
        for (int i = 0; i < res.size(); i++) {
            String aid = res.get(i);
            int side = i < perLeft ? 0 : 1, k = side == 0 ? i : i - perLeft;
            float rx = side == 0 ? d.f("page_left", 0) : d.f("page_right", 0);
            float ry = d.f("search.rows_top", side) + k * rowH;
            if (ry + rowH > bottom + 4) break;
            this.item(g, GuideData.NS + ":" + aid + "_spawn_egg", rx, ry, 1, false);
            boolean hover = this.over(rx, ry, 212, rowH);
            this.text(g, name(aid), rx + 20, ry + 4, hover || i == 0 ? LINK : INK, 1, 0, -1);
            this.text(g, tr("handbook." + GuideData.NS + ".section." + this.sectionOf(aid)), rx + 210, ry + 5, LIGHT, 0.6F, 2, -1);
            this.hot(rx, ry, 212, rowH, () -> this.openAnimal(aid, "profile"));
        }
        if (!this.query.isEmpty() && res.isEmpty()) this.text(g, ui("search.none"), d.f("page_left", 0), d.f("search.rows_top", 0) + 4, LIGHT, 1, 0, -1);
        else if (!res.isEmpty()) this.text(g, ui("search.enter"), x + 2, y + 20, LIGHT, 0.6F, 0, -1);
    }

    static String fmt(double v) {
        if (v >= 10) return String.valueOf(Math.round(v));
        String s = String.format(Locale.ROOT, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }
}
