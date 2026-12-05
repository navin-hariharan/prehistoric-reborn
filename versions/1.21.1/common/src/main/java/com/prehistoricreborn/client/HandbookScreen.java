package com.prehistoricreborn.client;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/**
 * The Paleontologist's Handbook: a two-page leather-bound field guide (art: textures/gui/handbook.png). Chapters come
 * from the lang file ({@code handbook.prehistoricreborn.<chapter>.title / .body}): paragraphs are split by blank lines,
 * a line starting "- " is a bullet and "1. " a numbered step (both with a hanging indent), and a one-line paragraph
 * ending in ':' is a sub-heading. Each chapter opens with its title and the items it talks about and flows over as many
 * pages as it needs, measured with the real font (no paragraph leaves a lone line at the foot or the head of a page).
 * The first pages are a clickable table of contents, grouped by {@code handbook.prehistoricreborn.section.<id>};
 * clicking a page number (or Backspace / Home) goes back to it. Add a chapter: one line in the constructor plus its two
 * lang keys. tools/lab_art/handbook_preview.py mirrors this layout to render every page offline - keep them in step.
 */
public class HandbookScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/handbook.png");
    private static final int W = 292, H = 184, TEX = 512;
    /** The text column of each page: 112 wide, 15 lines of 9 from y 18 (the art's parchment is 8..143 and 148..283). */
    private static final int PAGE_W = 112, TOP = 18, LINES = 15, LINE_H = 9, BOTTOM = TOP + LINES * LINE_H;
    private static final int[] PAGE_X = {24, 156};
    /** Page numbers sit centred under each page, clear of the arrow buttons at the outer corners. */
    private static final int NUMBER_Y = H - 18;
    private static final int ICON_STEP = 19, ICONS_PER_ROW = 6;
    private static final int TOC_INDENT = 4, TOC_GAP = 4;
    private static final int INK = 0x3A2A18, TITLE = 0x7A4A12, MUTED = 0x6E5A40, LINK = 0x9A2A10;

    /** A chapter: its lang id, the items pictured at its start and the contents section it is listed under. */
    private record Chapter(String id, List<ItemLike> icons, String section) {}

    /** One line of text; {@code marker} (a bullet or a step number) is drawn at the margin, the text {@code indent} in. */
    private record Line(FormattedCharSequence text, int indent, String marker, int color) {}

    /** A contents row: a section heading (chapter -1) or a chapter's title on 1-2 lines with its page number. */
    private record TocRow(int page, int line, int chapter, List<String> title, boolean numberOnOwnLine) {
        int height() {
            return this.title.size() + (this.numberOnOwnLine ? 1 : 0);
        }
    }

    /** One laid-out page: lines of text (null = gap), plus the chapter's title and icons if it starts here. */
    private static final class Page {
        final List<Line> lines = new ArrayList<>();
        Chapter startsChapter;
    }

    private final List<Chapter> chapters = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();
    private final List<TocRow> toc = new ArrayList<>();
    private final List<Integer> chapterFirstPage = new ArrayList<>();
    private int tocPages;
    private String section = "";
    private int spread;                                   // index of the left page / 2
    private int left, top;
    private PageButton back, forward;

    public HandbookScreen() {
        super(Component.translatable("item.prehistoricreborn.paleontologists_handbook"));
        section("guide");
        chapter("welcome", ModItems.HANDBOOK.get());
        chapter("dna", ModItems.DNA_EXTRACTION_SYRINGE.get(), ModItems.BLOOD_SAMPLE.get(), ModItems.machine(com.prehistoricreborn.lab.MachineKind.DNA_EXTRACTOR),
                ModItems.STORAGE_DISC.get());
        chapter("making", ModItems.machine(com.prehistoricreborn.lab.MachineKind.DNA_COMBINATOR_HYBRIDIZER), ModItems.machine(com.prehistoricreborn.lab.MachineKind.DNA_SYNTHESIZER),
                ModItems.machine(com.prehistoricreborn.lab.MachineKind.EMBRYONIC_MACHINE), ModItems.machine(com.prehistoricreborn.lab.MachineKind.EMBRYO_CALCIFICATION_MACHINE), ModItems.machine(com.prehistoricreborn.lab.MachineKind.INCUBATOR));
        chapter("formulas", ModItems.STORAGE_DISC.get(), net.minecraft.world.item.Items.CHICKEN, net.minecraft.world.item.Items.FEATHER);
        chapter("taming", ModItems.OVIRAPTOR_SPAWN_EGG.get(), ModItems.COMPSOGNATHUS_SPAWN_EGG.get(), ModItems.MICRORAPTOR_SPAWN_EGG.get(), ModItems.PROTOCERATOPS_SPAWN_EGG.get(), ModItems.HYPSILOPHODON_SPAWN_EGG.get(), ModItems.MICROCERATUS_SPAWN_EGG.get(), ModItems.TROODON_SPAWN_EGG.get(), net.minecraft.world.item.Items.EGG, ModItems.RAPTOR_CLICKER.get());
        chapter("breeding", ModItems.TYRANNOSAURUS_REX_EGG.get(), ModItems.OVIRAPTOR_EGG.get());
        chapter("survival", net.minecraft.world.item.Items.MILK_BUCKET, net.minecraft.world.item.Items.SHIELD, net.minecraft.world.item.Items.TORCH);
        chapter("foodchain", net.minecraft.world.item.Items.BEEF, net.minecraft.world.item.Items.ROTTEN_FLESH, net.minecraft.world.item.Items.BONE);
        section("small");
        chapter("oviraptor", ModItems.OVIRAPTOR_SPAWN_EGG.get(), ModItems.OVIRAPTOR_EGG.get());
        chapter("compsognathus", ModItems.COMPSOGNATHUS_SPAWN_EGG.get(), ModItems.COMPSOGNATHUS_EGG.get(), net.minecraft.world.item.Items.CHICKEN);
        chapter("microraptor", ModItems.MICRORAPTOR_SPAWN_EGG.get(), ModItems.MICRORAPTOR_EGG.get(), net.minecraft.world.item.Items.COD,
                net.minecraft.world.item.Items.FEATHER);
        chapter("protoceratops", ModItems.PROTOCERATOPS_SPAWN_EGG.get(), ModItems.PROTOCERATOPS_EGG.get(), net.minecraft.world.item.Items.DEAD_BUSH,
                net.minecraft.world.item.Items.SAND);
        chapter("hypsilophodon", ModItems.HYPSILOPHODON_SPAWN_EGG.get(), ModItems.HYPSILOPHODON_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES,
                net.minecraft.world.item.Items.COMPASS);
        chapter("othnielia", ModItems.OTHNIELIA_SPAWN_EGG.get(), ModItems.OTHNIELIA_EGG.get(), net.minecraft.world.item.Items.FERN,
                net.minecraft.world.item.Items.WHEAT_SEEDS);
        chapter("leaellynasaura", ModItems.LEAELLYNASAURA_SPAWN_EGG.get(), ModItems.LEAELLYNASAURA_EGG.get(), net.minecraft.world.item.Items.FERN,
                net.minecraft.world.item.Items.POWDER_SNOW_BUCKET);
        chapter("leptictidium", ModItems.LEPTICTIDIUM_SPAWN_EGG.get(), ModItems.LEPTICTIDIUM_EGG.get(), net.minecraft.world.item.Items.SPIDER_EYE,
                net.minecraft.world.item.Items.TRIPWIRE_HOOK);
        chapter("dodo", ModItems.DODO_SPAWN_EGG.get(), ModItems.DODO_EGG.get(), net.minecraft.world.item.Items.MELON_SLICE,
                net.minecraft.world.item.Items.WHEAT_SEEDS);
        chapter("microceratus", ModItems.MICROCERATUS_SPAWN_EGG.get(), ModItems.MICROCERATUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES,
                net.minecraft.world.item.Items.FERN);
        chapter("troodon", ModItems.TROODON_SPAWN_EGG.get(), ModItems.TROODON_EGG.get(), net.minecraft.world.item.Items.RABBIT,
                net.minecraft.world.item.Items.TORCH);
        section("hunters");
        chapter("tyrannosaurus_rex", ModItems.TYRANNOSAURUS_REX_SPAWN_EGG.get(), ModItems.TYRANNOSAURUS_REX_EGG.get());
        chapter("giganotosaurus", ModItems.GIGANOTOSAURUS_SPAWN_EGG.get(), ModItems.GIGANOTOSAURUS_EGG.get(), net.minecraft.world.item.Items.MILK_BUCKET);
        chapter("carcharodontosaurus", ModItems.CARCHARODONTOSAURUS_SPAWN_EGG.get(), ModItems.CARCHARODONTOSAURUS_EGG.get(), net.minecraft.world.item.Items.MILK_BUCKET);
        chapter("spinosaurus", ModItems.SPINOSAURUS_SPAWN_EGG.get(), ModItems.SPINOSAURUS_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("allosaurus", ModItems.ALLOSAURUS_SPAWN_EGG.get(), ModItems.ALLOSAURUS_EGG.get());
        chapter("metriacanthosaurus", ModItems.METRIACANTHOSAURUS_SPAWN_EGG.get(), ModItems.METRIACANTHOSAURUS_EGG.get(),
                net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("carnotaurus", ModItems.CARNOTAURUS_SPAWN_EGG.get(), ModItems.CARNOTAURUS_EGG.get());
        chapter("rugops", ModItems.RUGOPS_SPAWN_EGG.get(), ModItems.RUGOPS_EGG.get(), net.minecraft.world.item.Items.ROTTEN_FLESH);
        chapter("ceratosaurus", ModItems.CERATOSAURUS_SPAWN_EGG.get(), ModItems.CERATOSAURUS_EGG.get());
        chapter("baryonyx", ModItems.BARYONYX_SPAWN_EGG.get(), ModItems.BARYONYX_EGG.get(), net.minecraft.world.item.Items.SALMON);
        chapter("suchomimus", ModItems.SUCHOMIMUS_SPAWN_EGG.get(), ModItems.SUCHOMIMUS_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("herrerasaurus", ModItems.HERRERASAURUS_SPAWN_EGG.get(), ModItems.HERRERASAURUS_EGG.get());
        chapter("proceratosaurus", ModItems.PROCERATOSAURUS_SPAWN_EGG.get(), ModItems.PROCERATOSAURUS_EGG.get());
        chapter("coelurus", ModItems.COELURUS_SPAWN_EGG.get(), ModItems.COELURUS_EGG.get(), net.minecraft.world.item.Items.RABBIT);
        chapter("guanlong", ModItems.GUANLONG_SPAWN_EGG.get(), ModItems.GUANLONG_EGG.get());
        chapter("majungasaurus", ModItems.MAJUNGASAURUS_SPAWN_EGG.get(), ModItems.MAJUNGASAURUS_EGG.get());
        chapter("segisaurus", ModItems.SEGISAURUS_SPAWN_EGG.get(), ModItems.SEGISAURUS_EGG.get(), net.minecraft.world.item.Items.BRUSH);
        chapter("alvarezsaurus", ModItems.ALVAREZSAURUS_SPAWN_EGG.get(), ModItems.ALVAREZSAURUS_EGG.get(), net.minecraft.world.item.Items.INFESTED_STONE);
        chapter("dilophosaurus", ModItems.DILOPHOSAURUS_SPAWN_EGG.get(), ModItems.DILOPHOSAURUS_EGG.get());
        chapter("velociraptor", ModItems.VELOCIRAPTOR_SPAWN_EGG.get(), ModItems.VELOCIRAPTOR_EGG.get(), ModItems.RAPTOR_CLICKER.get());
        chapter("achillobator", ModItems.ACHILLOBATOR_SPAWN_EGG.get(), ModItems.ACHILLOBATOR_EGG.get());
        chapter("titanis", ModItems.TITANIS_SPAWN_EGG.get(), ModItems.TITANIS_EGG.get(), net.minecraft.world.item.Items.SHORT_GRASS);
        chapter("smilodon", ModItems.SMILODON_SPAWN_EGG.get(), ModItems.SMILODON_EGG.get(), net.minecraft.world.item.Items.NAME_TAG);
        chapter("hyaenodon", ModItems.HYAENODON_SPAWN_EGG.get(), ModItems.HYAENODON_EGG.get(), net.minecraft.world.item.Items.BONE);
        chapter("mammoth", ModItems.MAMMOTH_SPAWN_EGG.get(), ModItems.MAMMOTH_EGG.get(), net.minecraft.world.item.Items.APPLE);
        chapter("elasmotherium", ModItems.ELASMOTHERIUM_SPAWN_EGG.get(), ModItems.ELASMOTHERIUM_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("dimetrodon", ModItems.DIMETRODON_SPAWN_EGG.get(), ModItems.DIMETRODON_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("deinosuchus", ModItems.DEINOSUCHUS_SPAWN_EGG.get(), ModItems.DEINOSUCHUS_EGG.get(), net.minecraft.world.item.Items.TURTLE_SCUTE);
        chapter("postosuchus", ModItems.POSTOSUCHUS_SPAWN_EGG.get(), ModItems.POSTOSUCHUS_EGG.get(), net.minecraft.world.item.Items.PORKCHOP);
        chapter("beelzebufo", ModItems.BEELZEBUFO_SPAWN_EGG.get(), ModItems.BEELZEBUFO_EGG.get(), net.minecraft.world.item.Items.SLIME_BALL);
        section("hybrids");
        chapter("vastatosaurus_rex", ModItems.VASTATOSAURUS_REX_SPAWN_EGG.get(), ModItems.VASTATOSAURUS_REX_EGG.get());
        chapter("indominus_rex", ModItems.INDOMINUS_REX_SPAWN_EGG.get(), ModItems.INDOMINUS_REX_EGG.get());
        chapter("indoraptor", ModItems.INDORAPTOR_SPAWN_EGG.get(), ModItems.INDORAPTOR_EGG.get(), ModItems.TARGETING_LASER.get());
        chapter("scorpios_rex", ModItems.SCORPIOS_REX_SPAWN_EGG.get(), ModItems.SCORPIOS_REX_EGG.get());
        chapter("distortus_rex", ModItems.DISTORTUS_REX_SPAWN_EGG.get(), ModItems.DISTORTUS_REX_EGG.get());
        chapter("mutadon", ModItems.MUTADON_SPAWN_EGG.get(), ModItems.MUTADON_EGG.get());
        chapter("spinoraptor", ModItems.SPINORAPTOR_SPAWN_EGG.get(), ModItems.SPINORAPTOR_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("ankylodocus", ModItems.ANKYLODOCUS_SPAWN_EGG.get(), ModItems.ANKYLODOCUS_EGG.get(), net.minecraft.world.item.Items.SPRUCE_LEAVES);
        chapter("raphus_rex", ModItems.RAPHUS_REX_SPAWN_EGG.get(), ModItems.RAPHUS_REX_EGG.get(), net.minecraft.world.item.Items.MELON_SLICE,
                net.minecraft.world.item.Items.SHIELD);
        section("fliers");
        chapter("pteranodon", ModItems.PTERANODON_SPAWN_EGG.get(), ModItems.PTERANODON_EGG.get(), net.minecraft.world.item.Items.COD, net.minecraft.world.item.Items.SADDLE);
        chapter("quetzalcoatlus", ModItems.QUETZALCOATLUS_SPAWN_EGG.get(), ModItems.QUETZALCOATLUS_EGG.get(), net.minecraft.world.item.Items.ELYTRA,
                net.minecraft.world.item.Items.RABBIT);
        chapter("dimorphodon", ModItems.DIMORPHODON_SPAWN_EGG.get(), ModItems.DIMORPHODON_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("zhenyuanopterus", ModItems.ZHENYUANOPTERUS_SPAWN_EGG.get(), ModItems.ZHENYUANOPTERUS_EGG.get(), net.minecraft.world.item.Items.SALMON,
                net.minecraft.world.item.Items.TADPOLE_BUCKET);
        chapter("moganopterus", ModItems.MOGANOPTERUS_SPAWN_EGG.get(), ModItems.MOGANOPTERUS_EGG.get(), net.minecraft.world.item.Items.SALMON);
        chapter("tropeognathus", ModItems.TROPEOGNATHUS_SPAWN_EGG.get(), ModItems.TROPEOGNATHUS_EGG.get(), net.minecraft.world.item.Items.SALMON);
        chapter("ludodactylus", ModItems.LUDODACTYLUS_SPAWN_EGG.get(), ModItems.LUDODACTYLUS_EGG.get(), net.minecraft.world.item.Items.SALMON,
                net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("cearadactylus", ModItems.CEARADACTYLUS_SPAWN_EGG.get(), ModItems.CEARADACTYLUS_EGG.get(), net.minecraft.world.item.Items.SALMON);
        section("horned");
        chapter("triceratops", ModItems.TRICERATOPS_SPAWN_EGG.get(), ModItems.TRICERATOPS_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("styracosaurus", ModItems.STYRACOSAURUS_SPAWN_EGG.get(), ModItems.STYRACOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("sinoceratops", ModItems.SINOCERATOPS_SPAWN_EGG.get(), ModItems.SINOCERATOPS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("chasmosaurus", ModItems.CHASMOSAURUS_SPAWN_EGG.get(), ModItems.CHASMOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("deinotherium", ModItems.DEINOTHERIUM_SPAWN_EGG.get(), ModItems.DEINOTHERIUM_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("arsinoitherium", ModItems.ARSINOITHERIUM_SPAWN_EGG.get(), ModItems.ARSINOITHERIUM_EGG.get(), net.minecraft.world.item.Items.MANGROVE_PROPAGULE);
        chapter("megatherium", ModItems.MEGATHERIUM_SPAWN_EGG.get(), ModItems.MEGATHERIUM_EGG.get(), net.minecraft.world.item.Items.MELON_SLICE);
        chapter("pachycephalosaurus", ModItems.PACHYCEPHALOSAURUS_SPAWN_EGG.get(), ModItems.PACHYCEPHALOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("stegosaurus", ModItems.STEGOSAURUS_SPAWN_EGG.get(), ModItems.STEGOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("ankylosaurus", ModItems.ANKYLOSAURUS_SPAWN_EGG.get(), ModItems.ANKYLOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("vectipelta", ModItems.VECTIPELTA_SPAWN_EGG.get(), ModItems.VECTIPELTA_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("paraceratherium", ModItems.PARACERATHERIUM_SPAWN_EGG.get(), ModItems.PARACERATHERIUM_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("gallimimus", ModItems.GALLIMIMUS_SPAWN_EGG.get(), ModItems.GALLIMIMUS_EGG.get(), net.minecraft.world.item.Items.WHEAT_SEEDS);
        chapter("ornithomimus", ModItems.ORNITHOMIMUS_SPAWN_EGG.get(), ModItems.ORNITHOMIMUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES,
                net.minecraft.world.item.Items.FEATHER);
        chapter("therizinosaurus", ModItems.THERIZINOSAURUS_SPAWN_EGG.get(), ModItems.THERIZINOSAURUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("chilesaurus", ModItems.CHILESAURUS_SPAWN_EGG.get(), ModItems.CHILESAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("mussaurus", ModItems.MUSSAURUS_SPAWN_EGG.get(), ModItems.MUSSAURUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        section("duckbills");
        chapter("parasaurolophus", ModItems.PARASAUROLOPHUS_SPAWN_EGG.get(), ModItems.PARASAUROLOPHUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("corythosaurus", ModItems.CORYTHOSAURUS_SPAWN_EGG.get(), ModItems.CORYTHOSAURUS_EGG.get(), net.minecraft.world.item.Items.SPRUCE_SAPLING);
        chapter("edmontosaurus", ModItems.EDMONTOSAURUS_SPAWN_EGG.get(), ModItems.EDMONTOSAURUS_EGG.get(), net.minecraft.world.item.Items.SPRUCE_LEAVES);
        chapter("lambeosaurus", ModItems.LAMBEOSAURUS_SPAWN_EGG.get(), ModItems.LAMBEOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("maiasaura", ModItems.MAIASAURA_SPAWN_EGG.get(), ModItems.MAIASAURA_EGG.get(), net.minecraft.world.item.Items.MOSS_CARPET);
        section("sauropods");
        chapter("brachiosaurus", ModItems.BRACHIOSAURUS_SPAWN_EGG.get(), ModItems.BRACHIOSAURUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("diplodocus", ModItems.DIPLODOCUS_SPAWN_EGG.get(), ModItems.DIPLODOCUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("mamenchisaurus", ModItems.MAMENCHISAURUS_SPAWN_EGG.get(), ModItems.MAMENCHISAURUS_EGG.get(), net.minecraft.world.item.Items.BAMBOO);
        chapter("apatosaurus", ModItems.APATOSAURUS_SPAWN_EGG.get(), ModItems.APATOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("camarasaurus", ModItems.CAMARASAURUS_SPAWN_EGG.get(), ModItems.CAMARASAURUS_EGG.get(), net.minecraft.world.item.Items.STICK);
        chapter("nigersaurus", ModItems.NIGERSAURUS_SPAWN_EGG.get(), ModItems.NIGERSAURUS_EGG.get(), net.minecraft.world.item.Items.SHORT_GRASS);
        chapter("dreadnoughtus", ModItems.DREADNOUGHTUS_SPAWN_EGG.get(), ModItems.DREADNOUGHTUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("patagotitan", ModItems.PATAGOTITAN_SPAWN_EGG.get(), ModItems.PATAGOTITAN_EGG.get(), net.minecraft.world.item.Items.SPRUCE_LEAVES);
        section("sea");
        chapter("mosasaurus", ModItems.MOSASAURUS_SPAWN_EGG.get(), ModItems.MOSASAURUS_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("dunkleosteus", ModItems.DUNKLEOSTEUS_SPAWN_EGG.get(), ModItems.DUNKLEOSTEUS_EGG.get(), net.minecraft.world.item.Items.PUFFERFISH);
        chapter("livyatan", ModItems.LIVYATAN_SPAWN_EGG.get(), ModItems.LIVYATAN_EGG.get(), net.minecraft.world.item.Items.INK_SAC);
        chapter("kairuku", ModItems.KAIRUKU_SPAWN_EGG.get(), ModItems.KAIRUKU_EGG.get(), net.minecraft.world.item.Items.COD,
                net.minecraft.world.item.Items.POWDER_SNOW_BUCKET);
        section("operators");
        chapter("commands", net.minecraft.world.item.Items.COMMAND_BLOCK);
    }

    private void section(String id) {
        this.section = id;
    }

    private void chapter(String id, ItemLike... icons) {
        this.chapters.add(new Chapter(id, List.of(icons), this.section));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new HandbookScreen());
    }

    private static String text(String key) {
        return Language.getInstance().getOrDefault("handbook.prehistoricreborn." + key, "");
    }

    // ------------------------------------------------------------------------------------------------ layout

    @Override
    protected void init() {
        this.left = (this.width - W) / 2;
        this.top = (this.height - H) / 2;
        this.layout();
        this.back = this.addRenderableWidget(new PageButton(this.left + 18, this.top + H - 22, false, b -> this.turn(-1), true));
        this.forward = this.addRenderableWidget(new PageButton(this.left + W - 41, this.top + H - 22, true, b -> this.turn(1), true));
        this.spread = Math.min(this.spread, this.lastSpread());
        this.updateButtons();
    }

    private void layout() {
        List<Integer> numbers = null;          // the contents are wrapped round the real page numbers: lay out until they settle
        for (int pass = 0; pass < 4; pass++) {
            this.pages.clear();
            this.toc.clear();
            this.chapterFirstPage.clear();
            this.layoutContents(numbers);
            for (Chapter ch : this.chapters) {
                this.layoutChapter(ch);
            }
            if (this.chapterFirstPage.equals(numbers)) break;
            numbers = new ArrayList<>(this.chapterFirstPage);
        }
        if (this.pages.size() % 2 == 1) this.pages.add(new Page());
    }

    /** The contents: "Contents" over the first page, then each section's heading and its chapters, as many pages as it takes. */
    private void layoutContents(List<Integer> numbers) {
        int page = 0, line = 0, cap = this.contentsCapacity(0);
        String section = null;
        List<TocRow> rows = new ArrayList<>();
        for (int c = 0; c < this.chapters.size(); c++) {
            Chapter ch = this.chapters.get(c);
            if (!ch.section().equals(section)) {
                section = ch.section();
                rows.add(new TocRow(0, 0, -1, List.of(text("section." + section)), false));
            }
            rows.add(this.tocEntry(c, text(ch.id() + ".title"), numbers));
        }
        for (int r = 0; r < rows.size(); r++) {
            TocRow row = rows.get(r);
            int need = row.height() + (row.chapter() < 0 && r + 1 < rows.size() ? rows.get(r + 1).height() : 0);
            if (line + need > cap) {                       // a heading never ends a page
                page++;
                line = 0;
                cap = this.contentsCapacity(page);
            }
            this.toc.add(new TocRow(page, line, row.chapter(), row.title(), row.numberOnOwnLine()));
            line += row.height();
        }
        this.tocPages = page + 1;
        for (int p = 0; p < this.tocPages; p++) this.pages.add(new Page());
    }

    private int contentsCapacity(int page) {
        return page == 0 ? (BOTTOM - this.contentsTop(0)) / LINE_H : LINES;
    }

    /** Where the contents rows start on a contents page (the first one has the "Contents" heading above). */
    private int contentsTop(int page) {
        return TOP + (page == 0 ? LINE_H + 6 : 0);
    }

    /** A chapter's contents row: its title word-wrapped beside a page-number column; a word too long for that puts the number on a line of its own. */
    private TocRow tocEntry(int chapter, String title, List<Integer> numbers) {
        int numberW = this.font.width(numbers == null ? "000" : String.valueOf(numbers.get(chapter) + 1));
        int avail = PAGE_W - TOC_INDENT - numberW - TOC_GAP;
        List<String> lines = wrapWords(title, avail);
        boolean own = false;
        for (String w : title.split(" ")) {
            if (this.font.width(w) > avail) own = true;
        }
        if (own) lines = wrapWords(title, PAGE_W - TOC_INDENT);
        return new TocRow(0, 0, chapter, lines, own);
    }

    /** Greedy word wrap of a plain string (titles), never breaking a word. */
    private List<String> wrapWords(String s, int width) {
        List<String> out = new ArrayList<>();
        String cur = "";
        for (String w : s.split(" ")) {
            String next = cur.isEmpty() ? w : cur + " " + w;
            if (!cur.isEmpty() && this.font.width(next) > width) {
                out.add(cur);
                cur = w;
            } else {
                cur = next;
            }
        }
        out.add(cur);
        return out;
    }

    /** The y (from TOP) where a chapter's text starts on its first page: below the title, the rule and the icon rows. */
    private int bodyTop(Chapter ch) {
        int titleLines = this.font.split(this.title(ch), PAGE_W).size();
        int rows = (ch.icons().size() + ICONS_PER_ROW - 1) / ICONS_PER_ROW;
        return TOP + titleLines * LINE_H + 4 + rows * 18 + (rows > 0 ? 4 : 0);
    }

    /** The chapter title, bold - unless a word of it is too wide for the page in bold ("Pachycephalosaurus"). */
    private Component title(Chapter ch) {
        String t = text(ch.id() + ".title");
        for (String w : t.split(" ")) {
            if (this.font.width(Component.literal(w).withStyle(ChatFormatting.BOLD)) > PAGE_W) return Component.literal(t);
        }
        return Component.literal(t).withStyle(ChatFormatting.BOLD);
    }

    private void layoutChapter(Chapter ch) {
        Page page = new Page();
        page.startsChapter = ch;
        this.chapterFirstPage.add(this.pages.size());
        this.pages.add(page);
        int cap = (BOTTOM - this.bodyTop(ch)) / LINE_H, used = 0;
        List<List<Line>> blocks = new ArrayList<>();
        List<Boolean> headings = new ArrayList<>();
        for (String para : text(ch.id() + ".body").split("\n\n")) {
            List<Line> block = new ArrayList<>();
            boolean heading = !para.contains("\n") && para.endsWith(":") && marker(para) == null;
            for (String row : para.split("\n")) block.addAll(this.wrap(row, heading ? TITLE : INK));
            blocks.add(block);
            headings.add(heading);
        }
        for (int b = 0; b < blocks.size(); b++) {
            List<Line> block = blocks.get(b);
            if (used > 0) {                                                // the blank line between paragraphs
                if (used + 1 >= cap) {
                    page = this.nextPage();
                    used = 0;
                    cap = LINES;
                } else {
                    page.lines.add(null);
                    used++;
                }
            }
            if (headings.get(b) && b + 1 < blocks.size() && used > 0
                    && used + block.size() + 1 + Math.min(2, blocks.get(b + 1).size()) > cap) {
                page = this.nextPage();                                    // a sub-heading stays with what it heads
                used = 0;
                cap = LINES;
            }
            int i = 0;
            while (i < block.size()) {
                int rest = block.size() - i, room = cap - used;
                if (rest <= room) {
                    page.lines.addAll(block.subList(i, block.size()));
                    used += rest;
                    break;
                }
                int take = room;
                if (rest - take == 1) take--;                               // no lone last line at the head of the next page
                if (take < 2 && used > 0) take = 0;                         // no lone first line at the foot of this one
                if (take <= 0 && used == 0) take = room;
                page.lines.addAll(block.subList(i, i + take));
                i += take;
                page = this.nextPage();
                used = 0;
                cap = LINES;
            }
        }
    }

    private Page nextPage() {
        Page p = new Page();
        this.pages.add(p);
        return p;
    }

    /** "- " (a bullet) or "12. " (a step) at the start of a line, as drawn; null if neither. */
    private static String marker(String row) {
        if (row.startsWith("- ")) return "•";
        int i = 0;
        while (i < row.length() && Character.isDigit(row.charAt(i))) i++;
        return i > 0 && i < 3 && row.startsWith(". ", i) ? row.substring(0, i + 1) : null;
    }

    /** One source line word-wrapped to the page, with a hanging indent after a bullet or a step number. */
    private List<Line> wrap(String row, int color) {
        String marker = marker(row);
        String body = marker == null ? row : row.substring(marker.equals("•") ? 2 : marker.length() + 1);
        int indent = marker == null ? 0 : marker.equals("\u2022") ? this.font.width(marker) + 2 : this.font.width(marker + " ");
        List<Line> out = new ArrayList<>();
        for (FormattedCharSequence l : this.font.split(Component.literal(body), PAGE_W - indent)) {
            out.add(new Line(l, indent, out.isEmpty() ? marker : null, color));
        }
        return out;
    }

    private int lastSpread() {
        return Math.max(0, (this.pages.size() - 1) / 2);
    }

    private void turn(int dir) {
        this.goTo(this.spread + dir);
    }

    private void goTo(int spread) {
        this.spread = Math.max(0, Math.min(this.lastSpread(), spread));
        this.updateButtons();
    }

    private void updateButtons() {
        if (this.back != null) this.back.visible = this.spread > 0;
        if (this.forward != null) this.forward.visible = this.spread < this.lastSpread();
    }

    private void playTurn() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    // ------------------------------------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);           // background + book (renderBackground), then the page buttons
        ItemStack hoveredIcon = ItemStack.EMPTY;
        boolean numberHovered = false;
        for (int side = 0; side < 2; side++) {
            int index = this.spread * 2 + side;
            if (index >= this.pages.size()) continue;
            int x = this.left + PAGE_X[side];
            if (index < this.tocPages) this.renderContents(g, index, x, mouseX, mouseY);
            else {
                ItemStack icon = this.renderPage(g, this.pages.get(index), x, mouseX, mouseY);
                if (!icon.isEmpty()) hoveredIcon = icon;
            }
            String num = String.valueOf(index + 1);
            int nx = x + (PAGE_W - this.font.width(num)) / 2, ny = this.top + NUMBER_Y;
            boolean link = index >= this.tocPages && this.overNumber(num, x, mouseX, mouseY);
            numberHovered |= link;
            g.drawString(this.font, num, nx, ny, link ? LINK : MUTED, false);
        }
        if (!hoveredIcon.isEmpty()) g.renderTooltip(this.font, hoveredIcon, mouseX, mouseY);
        else if (numberHovered) g.renderTooltip(this.font, Component.translatable("handbook.prehistoricreborn.back_to_contents"), mouseX, mouseY);
    }

    private boolean overNumber(String num, int x, double mouseX, double mouseY) {
        int nx = x + (PAGE_W - this.font.width(num)) / 2, ny = this.top + NUMBER_Y;
        return mouseX >= nx - 3 && mouseX < nx + this.font.width(num) + 3 && mouseY >= ny - 2 && mouseY < ny + LINE_H;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(g);
        g.blit(TEXTURE, this.left, this.top, 0, 0, W, H, TEX, TEX);
    }

    /** Draws a page; returns the icon under the mouse, if any. */
    private ItemStack renderPage(GuiGraphics g, Page page, int x, int mouseX, int mouseY) {
        int y = this.top + TOP;
        ItemStack hovered = ItemStack.EMPTY;
        if (page.startsChapter != null) {
            for (FormattedCharSequence l : this.font.split(this.title(page.startsChapter), PAGE_W)) {
                g.drawString(this.font, l, x, y, TITLE, false);
                y += LINE_H;
            }
            g.fill(x, y, x + PAGE_W, y + 1, 0x60704020);             // a ruled line under the title
            y += 4;
            List<ItemLike> icons = page.startsChapter.icons();
            for (int i = 0; i < icons.size(); i++) {
                int ix = x + (i % ICONS_PER_ROW) * ICON_STEP, iy = y + (i / ICONS_PER_ROW) * 18;
                ItemStack stack = new ItemStack(icons.get(i));
                g.renderItem(stack, ix, iy);
                if (mouseX >= ix && mouseX < ix + 16 && mouseY >= iy && mouseY < iy + 16) hovered = stack;
            }
            y = this.top + this.bodyTop(page.startsChapter);
        }
        for (Line line : page.lines) {
            if (line != null) {
                if (line.marker() != null) g.drawString(this.font, line.marker(), x, y, line.color(), false);
                g.drawString(this.font, line.text(), x + line.indent(), y, line.color(), false);
            }
            y += LINE_H;
        }
        return hovered;
    }

    /** A contents page: section headings, and chapter titles with their page numbers; click a title to go there. */
    private void renderContents(GuiGraphics g, int page, int x, int mouseX, int mouseY) {
        if (page == 0) {
            g.drawString(this.font, Component.translatable("handbook.prehistoricreborn.contents").withStyle(ChatFormatting.BOLD),
                    x, this.top + TOP, TITLE, false);
        }
        for (TocRow row : this.toc) {
            if (row.page() != page) continue;
            int y = this.top + this.contentsTop(page) + row.line() * LINE_H;
            if (row.chapter() < 0) {
                g.drawString(this.font, row.title().get(0), x, y, MUTED, false);
                g.fill(x, y + LINE_H - 1, x + PAGE_W, y + LINE_H, 0x30704020);
                continue;
            }
            boolean hover = this.overRow(row, x, y, mouseX, mouseY);
            for (int i = 0; i < row.title().size(); i++) {
                g.drawString(this.font, row.title().get(i), x + TOC_INDENT, y + i * LINE_H, hover ? LINK : INK, false);
            }
            String num = String.valueOf(this.chapterFirstPage.get(row.chapter()) + 1);
            int ny = y + (row.height() - 1) * LINE_H;
            g.drawString(this.font, num, x + PAGE_W - this.font.width(num), ny, hover ? LINK : MUTED, false);
        }
    }

    private boolean overRow(TocRow row, int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + PAGE_W && mouseY >= y - 1 && mouseY < y + row.height() * LINE_H - 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int side = 0; side < 2; side++) {
            int index = this.spread * 2 + side, x = this.left + PAGE_X[side];
            if (index >= this.pages.size()) continue;
            if (index < this.tocPages) {
                for (TocRow row : this.toc) {
                    if (row.page() != index || row.chapter() < 0) continue;
                    int y = this.top + this.contentsTop(index) + row.line() * LINE_H;
                    if (this.overRow(row, x, y, mouseX, mouseY)) {
                        this.goTo(this.chapterFirstPage.get(row.chapter()) / 2);
                        this.playTurn();
                        return true;
                    }
                }
            } else if (this.overNumber(String.valueOf(index + 1), x, mouseX, mouseY)) {
                this.goTo(0);
                this.playTurn();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.turn(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 266 || key == 263) {               // page up / left arrow
            this.turn(-1);
            return true;
        }
        if (key == 267 || key == 262) {               // page down / right arrow
            this.turn(1);
            return true;
        }
        if (key == 259 || key == 268) {               // backspace / home: the contents
            this.goTo(0);
            return true;
        }
        if (key == 269) {                             // end
            this.goTo(this.lastSpread());
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
