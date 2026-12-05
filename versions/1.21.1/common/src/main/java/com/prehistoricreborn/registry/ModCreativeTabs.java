package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.platform.Services;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The "Prehistoric Reborn" creative tab, laid out in collapsible sections: each section starts on its own row with a
 * full-width header banner (a row of invisible header markers the client draws the banner art over - see
 * client.CreativeTabSections), followed by its items; the last row is padded with invisible spacers so the next section
 * starts on a new row. Clicking a banner collapses / expands the section. A section with nothing in it yet is hidden.
 * The panel itself (frame, title plaque, slots) is drawn by the client too; art: tools/creative_tab_art/make_art.py.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PrehistoricReborn.MODID);

    /** A section of the tab, in display order. Add an item to its list and it appears there. */
    public enum Section {
        LAB("lab", 0xFF3A264F, () -> List.of(ModItems.INDOMINUS_REX_SPAWN_EGG.get(), ModItems.SCORPIOS_REX_SPAWN_EGG.get(),
                ModItems.DISTORTUS_REX_SPAWN_EGG.get(), ModItems.VASTATOSAURUS_REX_SPAWN_EGG.get(), ModItems.INDORAPTOR_SPAWN_EGG.get(),
                ModItems.MUTADON_SPAWN_EGG.get(),
                ModItems.SPINORAPTOR_SPAWN_EGG.get(),
                ModItems.ANKYLODOCUS_SPAWN_EGG.get(),
                ModItems.RAPHUS_REX_SPAWN_EGG.get())),
        CARNIVORES("carnivores", 0xFF531D1C, () -> List.of(ModItems.TYRANNOSAURUS_REX_SPAWN_EGG.get(),
                ModItems.DILOPHOSAURUS_SPAWN_EGG.get(), ModItems.VELOCIRAPTOR_SPAWN_EGG.get(), ModItems.BARYONYX_SPAWN_EGG.get(), ModItems.GIGANOTOSAURUS_SPAWN_EGG.get(),
                ModItems.SPINOSAURUS_SPAWN_EGG.get(),
                ModItems.CARCHARODONTOSAURUS_SPAWN_EGG.get(),
                ModItems.CARNOTAURUS_SPAWN_EGG.get(),
                ModItems.RUGOPS_SPAWN_EGG.get(),
                ModItems.ALLOSAURUS_SPAWN_EGG.get(),
                ModItems.METRIACANTHOSAURUS_SPAWN_EGG.get(),
                ModItems.CERATOSAURUS_SPAWN_EGG.get(),
                ModItems.HERRERASAURUS_SPAWN_EGG.get(),
                ModItems.PROCERATOSAURUS_SPAWN_EGG.get(),
                ModItems.GUANLONG_SPAWN_EGG.get(),
                ModItems.MAJUNGASAURUS_SPAWN_EGG.get(),
                ModItems.SMILODON_SPAWN_EGG.get(),
                ModItems.HYAENODON_SPAWN_EGG.get(),
                ModItems.SUCHOMIMUS_SPAWN_EGG.get(),
                ModItems.COMPSOGNATHUS_SPAWN_EGG.get(),
                ModItems.ACHILLOBATOR_SPAWN_EGG.get(),
                ModItems.TITANIS_SPAWN_EGG.get(),
                ModItems.COELURUS_SPAWN_EGG.get(),
                ModItems.SEGISAURUS_SPAWN_EGG.get(),
                ModItems.TROODON_SPAWN_EGG.get(),
                ModItems.ALVAREZSAURUS_SPAWN_EGG.get(),
                ModItems.MICRORAPTOR_SPAWN_EGG.get())),
        HERBIVORES("herbivores", 0xFF334C29, () -> List.of(ModItems.TRICERATOPS_SPAWN_EGG.get(), ModItems.STEGOSAURUS_SPAWN_EGG.get(), ModItems.ANKYLOSAURUS_SPAWN_EGG.get(),
                ModItems.PARASAUROLOPHUS_SPAWN_EGG.get(), ModItems.BRACHIOSAURUS_SPAWN_EGG.get(), ModItems.DIPLODOCUS_SPAWN_EGG.get(), ModItems.MAMENCHISAURUS_SPAWN_EGG.get(), ModItems.APATOSAURUS_SPAWN_EGG.get(), ModItems.CAMARASAURUS_SPAWN_EGG.get(), ModItems.NIGERSAURUS_SPAWN_EGG.get(), ModItems.DREADNOUGHTUS_SPAWN_EGG.get(), ModItems.STYRACOSAURUS_SPAWN_EGG.get(),
                ModItems.SINOCERATOPS_SPAWN_EGG.get(),
                ModItems.CHASMOSAURUS_SPAWN_EGG.get(),
                ModItems.MAMMOTH_SPAWN_EGG.get(),
                ModItems.DEINOTHERIUM_SPAWN_EGG.get(),
                ModItems.ELASMOTHERIUM_SPAWN_EGG.get(),
                ModItems.ARSINOITHERIUM_SPAWN_EGG.get(),
                ModItems.MEGATHERIUM_SPAWN_EGG.get(),
                ModItems.PROTOCERATOPS_SPAWN_EGG.get(),
                ModItems.PACHYCEPHALOSAURUS_SPAWN_EGG.get(),
                ModItems.THERIZINOSAURUS_SPAWN_EGG.get(),
                ModItems.CHILESAURUS_SPAWN_EGG.get(),
                ModItems.MUSSAURUS_SPAWN_EGG.get(),
                ModItems.CORYTHOSAURUS_SPAWN_EGG.get(),
                ModItems.EDMONTOSAURUS_SPAWN_EGG.get(),
                ModItems.LAMBEOSAURUS_SPAWN_EGG.get(),
                ModItems.VECTIPELTA_SPAWN_EGG.get(),
                ModItems.PARACERATHERIUM_SPAWN_EGG.get(),
                ModItems.MAIASAURA_SPAWN_EGG.get(),
                ModItems.PATAGOTITAN_SPAWN_EGG.get(),
                ModItems.HYPSILOPHODON_SPAWN_EGG.get(),
                ModItems.OTHNIELIA_SPAWN_EGG.get(),
                ModItems.LEAELLYNASAURA_SPAWN_EGG.get(),
                ModItems.MICROCERATUS_SPAWN_EGG.get())),
        OMNIVORES("omnivores", 0xFF634A1F, () -> List.of(ModItems.OVIRAPTOR_SPAWN_EGG.get(), ModItems.GALLIMIMUS_SPAWN_EGG.get(),
                ModItems.ORNITHOMIMUS_SPAWN_EGG.get())),
        // prehistoric animals that aren't dinosaurs (the Pteranodon and Quetzalcoatlus are flying reptiles)
        PREHISTORIC("prehistoric", 0xFF16344D, () -> List.of(ModItems.PTERANODON_SPAWN_EGG.get(), ModItems.QUETZALCOATLUS_SPAWN_EGG.get(), ModItems.DIMORPHODON_SPAWN_EGG.get(), ModItems.MOSASAURUS_SPAWN_EGG.get(),
                ModItems.DUNKLEOSTEUS_SPAWN_EGG.get(),
                ModItems.LIVYATAN_SPAWN_EGG.get(),
                ModItems.ZHENYUANOPTERUS_SPAWN_EGG.get(),
                ModItems.MOGANOPTERUS_SPAWN_EGG.get(),
                ModItems.TROPEOGNATHUS_SPAWN_EGG.get(),
                ModItems.LUDODACTYLUS_SPAWN_EGG.get(),
                ModItems.LEPTICTIDIUM_SPAWN_EGG.get(),
                ModItems.DODO_SPAWN_EGG.get(),
                ModItems.KAIRUKU_SPAWN_EGG.get(),
                ModItems.CEARADACTYLUS_SPAWN_EGG.get(),
                ModItems.DEINOSUCHUS_SPAWN_EGG.get(),
                ModItems.POSTOSUCHUS_SPAWN_EGG.get(),
                ModItems.BEELZEBUFO_SPAWN_EGG.get(),
                ModItems.DIMETRODON_SPAWN_EGG.get())),
        EGGS("eggs", 0xFF554A32, () -> List.of(ModItems.INDOMINUS_REX_EGG.get(), ModItems.TYRANNOSAURUS_REX_EGG.get(),
                ModItems.SCORPIOS_REX_EGG.get(), ModItems.DISTORTUS_REX_EGG.get(), ModItems.VASTATOSAURUS_REX_EGG.get(),
                ModItems.INDORAPTOR_EGG.get(), ModItems.DILOPHOSAURUS_EGG.get(),
                ModItems.RAPHUS_REX_EGG.get(),
                ModItems.MUTADON_EGG.get(),
                ModItems.ANKYLODOCUS_EGG.get(), ModItems.SPINORAPTOR_EGG.get(), ModItems.OVIRAPTOR_EGG.get(), ModItems.VELOCIRAPTOR_EGG.get(), ModItems.BARYONYX_EGG.get(),
                ModItems.GIGANOTOSAURUS_EGG.get(),
                ModItems.CARCHARODONTOSAURUS_EGG.get(),
                ModItems.SPINOSAURUS_EGG.get(),
                ModItems.CARNOTAURUS_EGG.get(),
                ModItems.RUGOPS_EGG.get(),
                ModItems.ALLOSAURUS_EGG.get(),
                ModItems.METRIACANTHOSAURUS_EGG.get(),
                ModItems.CERATOSAURUS_EGG.get(),
                ModItems.HERRERASAURUS_EGG.get(),
                ModItems.PROCERATOSAURUS_EGG.get(),
                ModItems.GUANLONG_EGG.get(),
                ModItems.MAJUNGASAURUS_EGG.get(),
                ModItems.SMILODON_EGG.get(),
                ModItems.HYAENODON_EGG.get(),
                ModItems.ACHILLOBATOR_EGG.get(),
                ModItems.TITANIS_EGG.get(),
                ModItems.SUCHOMIMUS_EGG.get(),
                ModItems.COMPSOGNATHUS_EGG.get(),
                ModItems.COELURUS_EGG.get(),
                ModItems.SEGISAURUS_EGG.get(),
                ModItems.TROODON_EGG.get(),
                ModItems.ALVAREZSAURUS_EGG.get(),
                ModItems.MICRORAPTOR_EGG.get(),
                ModItems.HYPSILOPHODON_EGG.get(),
                ModItems.OTHNIELIA_EGG.get(),
                ModItems.LEAELLYNASAURA_EGG.get(),
                ModItems.LEPTICTIDIUM_EGG.get(),
                ModItems.DODO_EGG.get(),
                ModItems.MICROCERATUS_EGG.get(),
                ModItems.PTERANODON_EGG.get(),
                ModItems.QUETZALCOATLUS_EGG.get(),
                ModItems.DIMORPHODON_EGG.get(),
                ModItems.ZHENYUANOPTERUS_EGG.get(),
                ModItems.MOGANOPTERUS_EGG.get(),
                ModItems.TROPEOGNATHUS_EGG.get(),
                ModItems.LUDODACTYLUS_EGG.get(),
                ModItems.CEARADACTYLUS_EGG.get(),
                ModItems.TRICERATOPS_EGG.get(),
                ModItems.STYRACOSAURUS_EGG.get(),
                ModItems.SINOCERATOPS_EGG.get(),
                ModItems.PROTOCERATOPS_EGG.get(),
                ModItems.GALLIMIMUS_EGG.get(),
                ModItems.KAIRUKU_EGG.get(),
                ModItems.ORNITHOMIMUS_EGG.get(),
                ModItems.PACHYCEPHALOSAURUS_EGG.get(),
                ModItems.STEGOSAURUS_EGG.get(),
                ModItems.ANKYLOSAURUS_EGG.get(),
                ModItems.VECTIPELTA_EGG.get(),
                ModItems.PARACERATHERIUM_EGG.get(),
                ModItems.PARASAUROLOPHUS_EGG.get(),
                ModItems.BRACHIOSAURUS_EGG.get(),
                ModItems.DIPLODOCUS_EGG.get(),
                ModItems.MAMENCHISAURUS_EGG.get(),
                ModItems.APATOSAURUS_EGG.get(),
                ModItems.CAMARASAURUS_EGG.get(),
                ModItems.NIGERSAURUS_EGG.get(),
                ModItems.DREADNOUGHTUS_EGG.get(),
                ModItems.PATAGOTITAN_EGG.get(),
                ModItems.THERIZINOSAURUS_EGG.get(),
                ModItems.CHILESAURUS_EGG.get(),
                ModItems.MUSSAURUS_EGG.get(),
                ModItems.CORYTHOSAURUS_EGG.get(),
                ModItems.EDMONTOSAURUS_EGG.get(),
                ModItems.LAMBEOSAURUS_EGG.get(),
                ModItems.MAIASAURA_EGG.get(),
                ModItems.CHASMOSAURUS_EGG.get(),
                ModItems.MAMMOTH_EGG.get(),
                ModItems.DEINOTHERIUM_EGG.get(),
                ModItems.ELASMOTHERIUM_EGG.get(),
                ModItems.ARSINOITHERIUM_EGG.get(),
                ModItems.MEGATHERIUM_EGG.get(),
                ModItems.MOSASAURUS_EGG.get(),
                ModItems.DUNKLEOSTEUS_EGG.get(),
                ModItems.LIVYATAN_EGG.get(),
                ModItems.DEINOSUCHUS_EGG.get(),
                ModItems.POSTOSUCHUS_EGG.get(),
                ModItems.BEELZEBUFO_EGG.get(),
                ModItems.DIMETRODON_EGG.get())),
        TOOLS("tools", 0xFF32302E, () -> List.of(ModItems.TARGETING_LASER.get(), ModItems.RAPTOR_CLICKER.get())),
        ITEMS("items", 0xFF133937, () -> {
            // the handbook, then the genetics lab: its machines in the order of the chain, then its items
            List<ItemLike> items = new java.util.ArrayList<>();
            items.add(ModItems.HANDBOOK.get());
            for (com.prehistoricreborn.lab.MachineKind kind : com.prehistoricreborn.lab.MachineKind.values()) items.add(ModItems.machine(kind));
            items.addAll(List.of(ModItems.DNA_EXTRACTION_SYRINGE.get(), ModItems.EMPTY_TEST_TUBE.get(), ModItems.BLOOD_SAMPLE.get(),
                    ModItems.STORAGE_DISC.get(), ModItems.DNA_NUCLEOTIDES.get(), ModItems.DNA.get(), ModItems.PETRI_DISH.get(),
                    ModItems.EMPTY_SYRINGE.get(), ModItems.EMBRYO_SYRINGE.get(), ModItems.PEAT_MOSS.get(), ModItems.HATCHED_EGG.get()));
            return items;
        });

        public final String key;
        /** Colour of the banner's count and arrow (ARGB). */
        public final int textColor;
        private final Supplier<List<? extends ItemLike>> items;

        Section(String key, int textColor, Supplier<List<? extends ItemLike>> items) {
            this.key = key;
            this.textColor = textColor;
            this.items = items;
        }

        /** The banner art (162 x 18 GUI px drawn from a 4x image): textures/gui/creative/banner_<key>.png. */
        public ResourceLocation banner() {
            return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/creative/banner_" + this.key + ".png");
        }

        public Component title() {
            return Component.translatable("creative." + PrehistoricReborn.MODID + ".section." + this.key);
        }

        public List<? extends ItemLike> items() {
            return this.items.get();
        }

        @Nullable
        public static Section byKey(String key) {
            for (Section s : values()) {
                if (s.key.equals(key)) return s;
            }
            return null;
        }
    }

    /** Collapsed sections (client side; the tab's contents are only ever built on the client). */
    private static final Set<Section> COLLAPSED = new HashSet<>();

    public static boolean isCollapsed(Section section) {
        return COLLAPSED.contains(section);
    }

    public static void toggle(Section section) {
        if (!COLLAPSED.remove(section)) COLLAPSED.add(section);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PREHISTORIC_REBORN = TABS.register("prehistoric_reborn",
            () -> {
                CreativeModeTab.Builder builder = Services.PLATFORM.creativeTabBuilder()
                        .title(Component.translatable("itemGroup." + PrehistoricReborn.MODID))
                        .icon(() -> new ItemStack(ModItems.LOGO.get()))
                        .backgroundTexture(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/gui/creative/tab_background.png"))
                        .hideTitle()                                          // (the title is engraved on the panel's plaque)
                        .displayItems((parameters, output) -> fill(output));
                Services.PLATFORM.tabsBefore(builder, CreativeModeTabs.SPAWN_EGGS);   // right after the spawn eggs (NeoForge / Forge)
                return builder.build();
            });

    private static void fill(CreativeModeTab.Output output) {
        int spacer = 0;
        for (Section section : Section.values()) {
            List<? extends ItemLike> items = section.items();
            if (items.isEmpty()) continue;                                    // nothing in it yet: hidden
            for (int seg = 0; seg < 9; seg++) {
                output.accept(header(section, seg, items.size()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
            if (isCollapsed(section)) continue;
            for (ItemLike item : items) output.accept(item);
            int rest = items.size() % 9;
            if (rest != 0) {
                for (int i = rest; i < 9; i++) output.accept(spacer(spacer++), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
        }
    }

    /** One of the 9 header markers of a section's banner row (each unique: the tab refuses duplicates). */
    private static ItemStack header(Section section, int segment, int count) {
        ItemStack stack = new ItemStack(ModItems.SECTION_HEADER.get());
        CompoundTag tag = new CompoundTag();
        tag.putString("section", section.key);
        tag.putInt("segment", segment);
        tag.putInt("count", count);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, section.title());
        return stack;
    }

    private static ItemStack spacer(int index) {
        ItemStack stack = new ItemStack(ModItems.SECTION_SPACER.get());
        CompoundTag tag = new CompoundTag();
        tag.putInt("spacer", index);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    /** The section a header marker belongs to (null: not a header). */
    @Nullable
    public static Section sectionOf(ItemStack stack) {
        if (!stack.is(ModItems.SECTION_HEADER.get())) return null;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : Section.byKey(data.copyTag().getString("section"));
    }

    public static int segmentOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? -1 : data.copyTag().getInt("segment");
    }

    public static int countOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getInt("count");
    }

    public static boolean isMarker(ItemStack stack) {
        return stack.is(ModItems.SECTION_HEADER.get()) || stack.is(ModItems.SECTION_SPACER.get());
    }

    private ModCreativeTabs() {}
}
