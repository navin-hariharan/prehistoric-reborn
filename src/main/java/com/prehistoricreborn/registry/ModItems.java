package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import com.prehistoricreborn.item.SectionMarkerItem;
import com.prehistoricreborn.item.TargetingLaserItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PrehistoricReborn.MODID);

    /** Layout markers of the creative tab (invisible; see ModCreativeTabs): section-header row pieces and row spacers. */
    public static final DeferredItem<SectionMarkerItem> SECTION_HEADER = ITEMS.register("section_header",
            () -> new SectionMarkerItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<SectionMarkerItem> SECTION_SPACER = ITEMS.register("section_spacer",
            () -> new SectionMarkerItem(new Item.Properties().stacksTo(1)));

    /** The mod's emblem (a hatching egg) as the icon of the creative tab. Not listed in any tab. */
    public static final DeferredItem<Item> LOGO = ITEMS.register("logo",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<DeferredSpawnEggItem> INDOMINUS_REX_SPAWN_EGG = ITEMS.register("indominus_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INDOMINUS_REX, 0xDAD6CE, 0x3A3A3E, new Item.Properties()));

    public static final DeferredItem<BlockItem> INDOMINUS_REX_EGG = ITEMS.register("indominus_rex_egg",
            () -> new BlockItem(ModBlocks.INDOMINUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> TYRANNOSAURUS_REX_SPAWN_EGG = ITEMS.register("tyrannosaurus_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TYRANNOSAURUS_REX, 0x84643F, 0x36261A, new Item.Properties()));

    public static final DeferredItem<BlockItem> TYRANNOSAURUS_REX_EGG = ITEMS.register("tyrannosaurus_rex_egg",
            () -> new BlockItem(ModBlocks.TYRANNOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SCORPIOS_REX_SPAWN_EGG = ITEMS.register("scorpios_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SCORPIOS_REX, 0x2C2A2C, 0x8A5A38, new Item.Properties()));

    public static final DeferredItem<BlockItem> SCORPIOS_REX_EGG = ITEMS.register("scorpios_rex_egg",
            () -> new BlockItem(ModBlocks.SCORPIOS_EGG.get(), new Item.Properties()));


    public static final DeferredItem<DeferredSpawnEggItem> DISTORTUS_REX_SPAWN_EGG = ITEMS.register("distortus_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DISTORTUS_REX, 0x7A7044, 0x2E2A1B, new Item.Properties()));

    public static final DeferredItem<BlockItem> DISTORTUS_REX_EGG = ITEMS.register("distortus_rex_egg",
            () -> new BlockItem(ModBlocks.DISTORTUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> RAPHUS_REX_SPAWN_EGG = ITEMS.register("raphus_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.RAPHUS_REX, 0x5C3D24, 0xC49A44, new Item.Properties()));

    public static final DeferredItem<BlockItem> RAPHUS_REX_EGG = ITEMS.register("raphus_rex_egg",
            () -> new BlockItem(ModBlocks.RAPHUS_REX_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> VASTATOSAURUS_REX_SPAWN_EGG = ITEMS.register("vastatosaurus_rex_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.VASTATOSAURUS_REX, 0x56604F, 0xA6A58F, new Item.Properties()));

    public static final DeferredItem<BlockItem> VASTATOSAURUS_REX_EGG = ITEMS.register("vastatosaurus_rex_egg",
            () -> new BlockItem(ModBlocks.VASTATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> INDORAPTOR_SPAWN_EGG = ITEMS.register("indoraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.INDORAPTOR, 0x1E1E23, 0xD49A34, new Item.Properties()));

    public static final DeferredItem<BlockItem> INDORAPTOR_EGG = ITEMS.register("indoraptor_egg",
            () -> new BlockItem(ModBlocks.INDORAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DILOPHOSAURUS_SPAWN_EGG = ITEMS.register("dilophosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DILOPHOSAURUS, 0xB08E5C, 0x1E6E7C, new Item.Properties()));

    public static final DeferredItem<BlockItem> DILOPHOSAURUS_EGG = ITEMS.register("dilophosaurus_egg",
            () -> new BlockItem(ModBlocks.DILOPHOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> VELOCIRAPTOR_SPAWN_EGG = ITEMS.register("velociraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.VELOCIRAPTOR, 0xBA9E6C, 0x3E4650, new Item.Properties()));

    public static final DeferredItem<BlockItem> VELOCIRAPTOR_EGG = ITEMS.register("velociraptor_egg",
            () -> new BlockItem(ModBlocks.VELOCIRAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BARYONYX_SPAWN_EGG = ITEMS.register("baryonyx_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BARYONYX, 0x6E706A, 0x3FA6A8, new Item.Properties()));

    public static final DeferredItem<BlockItem> BARYONYX_EGG = ITEMS.register("baryonyx_egg",
            () -> new BlockItem(ModBlocks.BARYONYX_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> GIGANOTOSAURUS_SPAWN_EGG = ITEMS.register("giganotosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GIGANOTOSAURUS, 0x686E5E, 0x9C3A30, new Item.Properties()));

    public static final DeferredItem<BlockItem> GIGANOTOSAURUS_EGG = ITEMS.register("giganotosaurus_egg",
            () -> new BlockItem(ModBlocks.GIGANOTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SPINOSAURUS_SPAWN_EGG = ITEMS.register("spinosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPINOSAURUS, 0x6E6650, 0xB0482C, new Item.Properties()));

    public static final DeferredItem<BlockItem> SPINOSAURUS_EGG = ITEMS.register("spinosaurus_egg",
            () -> new BlockItem(ModBlocks.SPINOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CARNOTAURUS_SPAWN_EGG = ITEMS.register("carnotaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CARNOTAURUS, 0xAE4E30, 0x2E1A16, new Item.Properties()));

    public static final DeferredItem<BlockItem> CARNOTAURUS_EGG = ITEMS.register("carnotaurus_egg",
            () -> new BlockItem(ModBlocks.CARNOTAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ALLOSAURUS_SPAWN_EGG = ITEMS.register("allosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ALLOSAURUS, 0x806248, 0xB0482C, new Item.Properties()));

    public static final DeferredItem<BlockItem> ALLOSAURUS_EGG = ITEMS.register("allosaurus_egg",
            () -> new BlockItem(ModBlocks.ALLOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CERATOSAURUS_SPAWN_EGG = ITEMS.register("ceratosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CERATOSAURUS, 0x46464A, 0xD06C28, new Item.Properties()));

    public static final DeferredItem<BlockItem> CERATOSAURUS_EGG = ITEMS.register("ceratosaurus_egg",
            () -> new BlockItem(ModBlocks.CERATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HERRERASAURUS_SPAWN_EGG = ITEMS.register("herrerasaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HERRERASAURUS, 0xB22C20, 0xE0B23A, new Item.Properties()));

    public static final DeferredItem<BlockItem> HERRERASAURUS_EGG = ITEMS.register("herrerasaurus_egg",
            () -> new BlockItem(ModBlocks.HERRERASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SMILODON_SPAWN_EGG = ITEMS.register("smilodon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SMILODON, 0xC98A44, 0xF0E2C2, new Item.Properties()));

    /** The Smilodon embryo pod (lang: "Smilodon Embryo Pod"). */
    public static final DeferredItem<BlockItem> SMILODON_EGG = ITEMS.register("smilodon_egg",
            () -> new BlockItem(ModBlocks.SMILODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SUCHOMIMUS_SPAWN_EGG = ITEMS.register("suchomimus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SUCHOMIMUS, 0xCC6E2E, 0xA8C448, new Item.Properties()));

    public static final DeferredItem<BlockItem> SUCHOMIMUS_EGG = ITEMS.register("suchomimus_egg",
            () -> new BlockItem(ModBlocks.SUCHOMIMUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> COMPSOGNATHUS_SPAWN_EGG = ITEMS.register("compsognathus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.COMPSOGNATHUS, 0x6E8A3C, 0xE2C64A, new Item.Properties()));

    public static final DeferredItem<BlockItem> COMPSOGNATHUS_EGG = ITEMS.register("compsognathus_egg",
            () -> new BlockItem(ModBlocks.COMPSOGNATHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MICRORAPTOR_SPAWN_EGG = ITEMS.register("microraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MICRORAPTOR, 0x15161E, 0x3C5ACD, new Item.Properties()));

    public static final DeferredItem<BlockItem> MICRORAPTOR_EGG = ITEMS.register("microraptor_egg",
            () -> new BlockItem(ModBlocks.MICRORAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> PROTOCERATOPS_SPAWN_EGG = ITEMS.register("protoceratops_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PROTOCERATOPS, 0xB2704A, 0xE8D2A6, new Item.Properties()));

    public static final DeferredItem<BlockItem> PROTOCERATOPS_EGG = ITEMS.register("protoceratops_egg",
            () -> new BlockItem(ModBlocks.PROTOCERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HYPSILOPHODON_SPAWN_EGG = ITEMS.register("hypsilophodon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HYPSILOPHODON, 0x6C7248, 0xE2D8B8, new Item.Properties()));

    public static final DeferredItem<BlockItem> HYPSILOPHODON_EGG = ITEMS.register("hypsilophodon_egg",
            () -> new BlockItem(ModBlocks.HYPSILOPHODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MICROCERATUS_SPAWN_EGG = ITEMS.register("microceratus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MICROCERATUS, 0x52688A, 0xE2C860, new Item.Properties()));

    public static final DeferredItem<BlockItem> MICROCERATUS_EGG = ITEMS.register("microceratus_egg",
            () -> new BlockItem(ModBlocks.MICROCERATUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> PTERANODON_SPAWN_EGG = ITEMS.register("pteranodon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PTERANODON, 0x6E625A, 0xB8402E, new Item.Properties()));

    public static final DeferredItem<BlockItem> PTERANODON_EGG = ITEMS.register("pteranodon_egg",
            () -> new BlockItem(ModBlocks.PTERANODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> QUETZALCOATLUS_SPAWN_EGG = ITEMS.register("quetzalcoatlus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.QUETZALCOATLUS, 0xB0B0AC, 0x2E5CA8, new Item.Properties()));

    public static final DeferredItem<BlockItem> QUETZALCOATLUS_EGG = ITEMS.register("quetzalcoatlus_egg",
            () -> new BlockItem(ModBlocks.QUETZALCOATLUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DIMORPHODON_SPAWN_EGG = ITEMS.register("dimorphodon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DIMORPHODON, 0x5E6474, 0xC07A7E, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIMORPHODON_EGG = ITEMS.register("dimorphodon_egg",
            () -> new BlockItem(ModBlocks.DIMORPHODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> TRICERATOPS_SPAWN_EGG = ITEMS.register("triceratops_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.TRICERATOPS, 0x80725E, 0xB6844E, new Item.Properties()));

    public static final DeferredItem<BlockItem> TRICERATOPS_EGG = ITEMS.register("triceratops_egg",
            () -> new BlockItem(ModBlocks.TRICERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> STYRACOSAURUS_SPAWN_EGG = ITEMS.register("styracosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STYRACOSAURUS, 0x8A6C4C, 0xC4703A, new Item.Properties()));

    public static final DeferredItem<BlockItem> STYRACOSAURUS_EGG = ITEMS.register("styracosaurus_egg",
            () -> new BlockItem(ModBlocks.STYRACOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SINOCERATOPS_SPAWN_EGG = ITEMS.register("sinoceratops_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SINOCERATOPS, 0x46703E, 0xE2782C, new Item.Properties()));

    public static final DeferredItem<BlockItem> SINOCERATOPS_EGG = ITEMS.register("sinoceratops_egg",
            () -> new BlockItem(ModBlocks.SINOCERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> GALLIMIMUS_SPAWN_EGG = ITEMS.register("gallimimus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GALLIMIMUS, 0xA8926E, 0x4E3A28, new Item.Properties()));

    public static final DeferredItem<BlockItem> GALLIMIMUS_EGG = ITEMS.register("gallimimus_egg",
            () -> new BlockItem(ModBlocks.GALLIMIMUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> PACHYCEPHALOSAURUS_SPAWN_EGG = ITEMS.register("pachycephalosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PACHYCEPHALOSAURUS, 0x6E523A, 0xD4C4A0, new Item.Properties()));

    public static final DeferredItem<BlockItem> PACHYCEPHALOSAURUS_EGG = ITEMS.register("pachycephalosaurus_egg",
            () -> new BlockItem(ModBlocks.PACHYCEPHALOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> STEGOSAURUS_SPAWN_EGG = ITEMS.register("stegosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.STEGOSAURUS, 0x746E5E, 0x963E28, new Item.Properties()));

    public static final DeferredItem<BlockItem> STEGOSAURUS_EGG = ITEMS.register("stegosaurus_egg",
            () -> new BlockItem(ModBlocks.STEGOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ANKYLOSAURUS_SPAWN_EGG = ITEMS.register("ankylosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ANKYLOSAURUS, 0x6E665A, 0xC4B08E, new Item.Properties()));

    public static final DeferredItem<BlockItem> ANKYLOSAURUS_EGG = ITEMS.register("ankylosaurus_egg",
            () -> new BlockItem(ModBlocks.ANKYLOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> PARASAUROLOPHUS_SPAWN_EGG = ITEMS.register("parasaurolophus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PARASAUROLOPHUS, 0xA88056, 0xCC5E2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> PARASAUROLOPHUS_EGG = ITEMS.register("parasaurolophus_egg",
            () -> new BlockItem(ModBlocks.PARASAUROLOPHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CORYTHOSAURUS_SPAWN_EGG = ITEMS.register("corythosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CORYTHOSAURUS, 0x7E7C42, 0xC46264, new Item.Properties()));

    public static final DeferredItem<BlockItem> CORYTHOSAURUS_EGG = ITEMS.register("corythosaurus_egg",
            () -> new BlockItem(ModBlocks.CORYTHOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> EDMONTOSAURUS_SPAWN_EGG = ITEMS.register("edmontosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.EDMONTOSAURUS, 0x7E7A50, 0xB0403A, new Item.Properties()));

    public static final DeferredItem<BlockItem> EDMONTOSAURUS_EGG = ITEMS.register("edmontosaurus_egg",
            () -> new BlockItem(ModBlocks.EDMONTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> LAMBEOSAURUS_SPAWN_EGG = ITEMS.register("lambeosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.LAMBEOSAURUS, 0xB28A5C, 0xE47C2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> LAMBEOSAURUS_EGG = ITEMS.register("lambeosaurus_egg",
            () -> new BlockItem(ModBlocks.LAMBEOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BRACHIOSAURUS_SPAWN_EGG = ITEMS.register("brachiosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BRACHIOSAURUS, 0x747A62, 0xBCB89C, new Item.Properties()));

    public static final DeferredItem<BlockItem> BRACHIOSAURUS_EGG = ITEMS.register("brachiosaurus_egg",
            () -> new BlockItem(ModBlocks.BRACHIOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DIPLODOCUS_SPAWN_EGG = ITEMS.register("diplodocus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DIPLODOCUS, 0x7E7C68, 0x54483A, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIPLODOCUS_EGG = ITEMS.register("diplodocus_egg",
            () -> new BlockItem(ModBlocks.DIPLODOCUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ANKYLODOCUS_SPAWN_EGG = ITEMS.register("ankylodocus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ANKYLODOCUS, 0x76745E, 0xC6B696, new Item.Properties()));

    public static final DeferredItem<BlockItem> ANKYLODOCUS_EGG = ITEMS.register("ankylodocus_egg",
            () -> new BlockItem(ModBlocks.ANKYLODOCUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MAMENCHISAURUS_SPAWN_EGG = ITEMS.register("mamenchisaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MAMENCHISAURUS, 0x80745F, 0x4E4438, new Item.Properties()));

    public static final DeferredItem<BlockItem> MAMENCHISAURUS_EGG = ITEMS.register("mamenchisaurus_egg",
            () -> new BlockItem(ModBlocks.MAMENCHISAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> APATOSAURUS_SPAWN_EGG = ITEMS.register("apatosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.APATOSAURUS, 0x84827A, 0xD4D0C0, new Item.Properties()));

    public static final DeferredItem<BlockItem> APATOSAURUS_EGG = ITEMS.register("apatosaurus_egg",
            () -> new BlockItem(ModBlocks.APATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> NIGERSAURUS_SPAWN_EGG = ITEMS.register("nigersaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.NIGERSAURUS, 0x84624A, 0xD6BE98, new Item.Properties()));

    public static final DeferredItem<BlockItem> NIGERSAURUS_EGG = ITEMS.register("nigersaurus_egg",
            () -> new BlockItem(ModBlocks.NIGERSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CAMARASAURUS_SPAWN_EGG = ITEMS.register("camarasaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CAMARASAURUS, 0x968A74, 0x60503C, new Item.Properties()));

    public static final DeferredItem<BlockItem> CAMARASAURUS_EGG = ITEMS.register("camarasaurus_egg",
            () -> new BlockItem(ModBlocks.CAMARASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DREADNOUGHTUS_SPAWN_EGG = ITEMS.register("dreadnoughtus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DREADNOUGHTUS, 0x928470, 0x5E5444, new Item.Properties()));

    public static final DeferredItem<BlockItem> DREADNOUGHTUS_EGG = ITEMS.register("dreadnoughtus_egg",
            () -> new BlockItem(ModBlocks.DREADNOUGHTUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DIMETRODON_SPAWN_EGG = ITEMS.register("dimetrodon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DIMETRODON, 0x686246, 0xC85C2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIMETRODON_EGG = ITEMS.register("dimetrodon_egg",
            () -> new BlockItem(ModBlocks.DIMETRODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> THERIZINOSAURUS_SPAWN_EGG = ITEMS.register("therizinosaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.THERIZINOSAURUS, 0x5C4A3C, 0x1C1816, new Item.Properties()));

    public static final DeferredItem<BlockItem> THERIZINOSAURUS_EGG = ITEMS.register("therizinosaurus_egg",
            () -> new BlockItem(ModBlocks.THERIZINOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MOSASAURUS_SPAWN_EGG = ITEMS.register("mosasaurus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MOSASAURUS, 0x56646C, 0xD8D8CE, new Item.Properties()));

    public static final DeferredItem<BlockItem> MOSASAURUS_EGG = ITEMS.register("mosasaurus_egg",
            () -> new BlockItem(ModBlocks.MOSASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> DUNKLEOSTEUS_SPAWN_EGG = ITEMS.register("dunkleosteus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.DUNKLEOSTEUS, 0x4E5458, 0xB8A27A, new Item.Properties()));

    public static final DeferredItem<BlockItem> DUNKLEOSTEUS_EGG = ITEMS.register("dunkleosteus_egg",
            () -> new BlockItem(ModBlocks.DUNKLEOSTEUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> OVIRAPTOR_SPAWN_EGG = ITEMS.register("oviraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.OVIRAPTOR, 0x34302E, 0xE0602A, new Item.Properties()));

    public static final DeferredItem<BlockItem> OVIRAPTOR_EGG = ITEMS.register("oviraptor_egg",
            () -> new BlockItem(ModBlocks.OVIRAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MUTADON_SPAWN_EGG = ITEMS.register("mutadon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MUTADON, 0xB4B7BD, 0xCE6826, new Item.Properties()));

    public static final DeferredItem<BlockItem> MUTADON_EGG = ITEMS.register("mutadon_egg",
            () -> new BlockItem(ModBlocks.MUTADON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> SPINORAPTOR_SPAWN_EGG = ITEMS.register("spinoraptor_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SPINORAPTOR, 0x7A7E7C, 0xC4602A, new Item.Properties()));

    public static final DeferredItem<BlockItem> SPINORAPTOR_EGG = ITEMS.register("spinoraptor_egg",
            () -> new BlockItem(ModBlocks.SPINORAPTOR_EGG.get(), new Item.Properties()));

    /** The laser sight and acoustic signal the Indoraptor was trained to answer (it attacks what the dot marks). */
    public static final DeferredItem<TargetingLaserItem> TARGETING_LASER = ITEMS.register("targeting_laser",
            () -> new TargetingLaserItem(new Item.Properties().stacksTo(1)));

    /** The trainer's clicker: calls (and calms) the Velociraptors imprinted on you, or sends them after a creature. */
    public static final DeferredItem<com.prehistoricreborn.item.RaptorClickerItem> RAPTOR_CLICKER = ITEMS.register("raptor_clicker",
            () -> new com.prehistoricreborn.item.RaptorClickerItem(new Item.Properties().stacksTo(1)));

    /** The Paleontologist's Handbook: the field guide every player gets on first join (also craftable). */
    public static final DeferredItem<com.prehistoricreborn.item.HandbookItem> HANDBOOK = ITEMS.register("paleontologists_handbook",
            () -> new com.prehistoricreborn.item.HandbookItem(new Item.Properties().stacksTo(1)));

    // =========================================================================== genetics laboratory (the egg chain)

    public static final DeferredItem<com.prehistoricreborn.item.lab.DnaSyringeItem> DNA_EXTRACTION_SYRINGE = ITEMS.register("dna_extraction_syringe",
            () -> new com.prehistoricreborn.item.lab.DnaSyringeItem(new Item.Properties().durability(64)));
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> EMPTY_TEST_TUBE = lab("empty_test_tube", 64);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> BLOOD_SAMPLE = lab("blood_sample", 1);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> STORAGE_DISC = lab("storage_disc", 16);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> DNA_NUCLEOTIDES = lab("dna_nucleotides", 64);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> DNA = lab("dna", 1);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> PETRI_DISH = lab("petri_dish", 64);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> EMPTY_SYRINGE = lab("empty_syringe", 16);
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> EMBRYO_SYRINGE = ITEMS.register("embryo_syringe",
            () -> new com.prehistoricreborn.item.lab.LabItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<com.prehistoricreborn.item.lab.LabItem> PEAT_MOSS = lab("peat_moss", 64);
    public static final DeferredItem<com.prehistoricreborn.item.lab.HatchedEggItem> HATCHED_EGG = ITEMS.register("hatched_egg",
            () -> new com.prehistoricreborn.item.lab.HatchedEggItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    /** The machines' block items. */
    public static final java.util.Map<com.prehistoricreborn.lab.MachineKind, DeferredItem<com.prehistoricreborn.item.lab.LabBlockItem>> LAB_MACHINES =
            new java.util.EnumMap<>(com.prehistoricreborn.lab.MachineKind.class);

    static {
        for (com.prehistoricreborn.lab.MachineKind kind : com.prehistoricreborn.lab.MachineKind.values()) {
            LAB_MACHINES.put(kind, ITEMS.register(kind.id(), () -> new com.prehistoricreborn.item.lab.LabBlockItem(ModBlocks.LAB_MACHINES.get(kind).get(), new Item.Properties())));
        }
    }

    public static Item machine(com.prehistoricreborn.lab.MachineKind kind) {
        return LAB_MACHINES.get(kind).get();
    }

    private static DeferredItem<com.prehistoricreborn.item.lab.LabItem> lab(String name, int stack) {
        return ITEMS.register(name, () -> new com.prehistoricreborn.item.lab.LabItem(new Item.Properties().stacksTo(stack)));
    }

    private ModItems() {}
}
