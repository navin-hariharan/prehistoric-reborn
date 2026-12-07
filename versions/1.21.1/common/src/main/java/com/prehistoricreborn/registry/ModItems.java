package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import com.prehistoricreborn.item.SectionMarkerItem;
import com.prehistoricreborn.item.TargetingLaserItem;
import com.prehistoricreborn.platform.Services;
import net.minecraft.world.item.SpawnEggItem;
import com.prehistoricreborn.platform.registry.DeferredItem;
import com.prehistoricreborn.platform.registry.DeferredRegister;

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

    public static final DeferredItem<SpawnEggItem> INDOMINUS_REX_SPAWN_EGG = ITEMS.register("indominus_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.INDOMINUS_REX, 0xDAD6CE, 0x3A3A3E, new Item.Properties()));

    public static final DeferredItem<BlockItem> INDOMINUS_REX_EGG = ITEMS.register("indominus_rex_egg",
            () -> new BlockItem(ModBlocks.INDOMINUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TYRANNOSAURUS_REX_SPAWN_EGG = ITEMS.register("tyrannosaurus_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TYRANNOSAURUS_REX, 0x84643F, 0x36261A, new Item.Properties()));

    public static final DeferredItem<BlockItem> TYRANNOSAURUS_REX_EGG = ITEMS.register("tyrannosaurus_rex_egg",
            () -> new BlockItem(ModBlocks.TYRANNOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TARBOSAURUS_SPAWN_EGG = ITEMS.register("tarbosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TARBOSAURUS, 0x7C6246, 0xA04A2C, new Item.Properties()));

    public static final DeferredItem<BlockItem> TARBOSAURUS_EGG = ITEMS.register("tarbosaurus_egg",
            () -> new BlockItem(ModBlocks.TARBOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SCORPIOS_REX_SPAWN_EGG = ITEMS.register("scorpios_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SCORPIOS_REX, 0x2C2A2C, 0x8A5A38, new Item.Properties()));

    public static final DeferredItem<BlockItem> SCORPIOS_REX_EGG = ITEMS.register("scorpios_rex_egg",
            () -> new BlockItem(ModBlocks.SCORPIOS_EGG.get(), new Item.Properties()));


    public static final DeferredItem<SpawnEggItem> DISTORTUS_REX_SPAWN_EGG = ITEMS.register("distortus_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DISTORTUS_REX, 0x7A7044, 0x2E2A1B, new Item.Properties()));

    public static final DeferredItem<BlockItem> DISTORTUS_REX_EGG = ITEMS.register("distortus_rex_egg",
            () -> new BlockItem(ModBlocks.DISTORTUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> RAPHUS_REX_SPAWN_EGG = ITEMS.register("raphus_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.RAPHUS_REX, 0x5C3D24, 0xC49A44, new Item.Properties()));

    public static final DeferredItem<BlockItem> RAPHUS_REX_EGG = ITEMS.register("raphus_rex_egg",
            () -> new BlockItem(ModBlocks.RAPHUS_REX_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> VASTATOSAURUS_REX_SPAWN_EGG = ITEMS.register("vastatosaurus_rex_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.VASTATOSAURUS_REX, 0x56604F, 0xA6A58F, new Item.Properties()));

    public static final DeferredItem<BlockItem> VASTATOSAURUS_REX_EGG = ITEMS.register("vastatosaurus_rex_egg",
            () -> new BlockItem(ModBlocks.VASTATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> INDORAPTOR_SPAWN_EGG = ITEMS.register("indoraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.INDORAPTOR, 0x1E1E23, 0xD49A34, new Item.Properties()));

    public static final DeferredItem<BlockItem> INDORAPTOR_EGG = ITEMS.register("indoraptor_egg",
            () -> new BlockItem(ModBlocks.INDORAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DILOPHOSAURUS_SPAWN_EGG = ITEMS.register("dilophosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DILOPHOSAURUS, 0xB08E5C, 0x1E6E7C, new Item.Properties()));

    public static final DeferredItem<BlockItem> DILOPHOSAURUS_EGG = ITEMS.register("dilophosaurus_egg",
            () -> new BlockItem(ModBlocks.DILOPHOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> VELOCIRAPTOR_SPAWN_EGG = ITEMS.register("velociraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.VELOCIRAPTOR, 0xBA9E6C, 0x3E4650, new Item.Properties()));

    public static final DeferredItem<BlockItem> VELOCIRAPTOR_EGG = ITEMS.register("velociraptor_egg",
            () -> new BlockItem(ModBlocks.VELOCIRAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> BARYONYX_SPAWN_EGG = ITEMS.register("baryonyx_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.BARYONYX, 0x6E706A, 0x3FA6A8, new Item.Properties()));

    public static final DeferredItem<BlockItem> BARYONYX_EGG = ITEMS.register("baryonyx_egg",
            () -> new BlockItem(ModBlocks.BARYONYX_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> GIGANOTOSAURUS_SPAWN_EGG = ITEMS.register("giganotosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.GIGANOTOSAURUS, 0x686E5E, 0x9C3A30, new Item.Properties()));

    public static final DeferredItem<BlockItem> GIGANOTOSAURUS_EGG = ITEMS.register("giganotosaurus_egg",
            () -> new BlockItem(ModBlocks.GIGANOTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CARCHARODONTOSAURUS_SPAWN_EGG = ITEMS.register("carcharodontosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CARCHARODONTOSAURUS, 0xB28A5C, 0x8E2A22, new Item.Properties()));

    public static final DeferredItem<BlockItem> CARCHARODONTOSAURUS_EGG = ITEMS.register("carcharodontosaurus_egg",
            () -> new BlockItem(ModBlocks.CARCHARODONTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SPINOSAURUS_SPAWN_EGG = ITEMS.register("spinosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SPINOSAURUS, 0x6E6650, 0xB0482C, new Item.Properties()));

    public static final DeferredItem<BlockItem> SPINOSAURUS_EGG = ITEMS.register("spinosaurus_egg",
            () -> new BlockItem(ModBlocks.SPINOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> RUGOPS_SPAWN_EGG = ITEMS.register("rugops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.RUGOPS, 0xB68A56, 0xA84E36, new Item.Properties()));

    public static final DeferredItem<BlockItem> RUGOPS_EGG = ITEMS.register("rugops_egg",
            () -> new BlockItem(ModBlocks.RUGOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CARNOTAURUS_SPAWN_EGG = ITEMS.register("carnotaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CARNOTAURUS, 0xAE4E30, 0x2E1A16, new Item.Properties()));

    public static final DeferredItem<BlockItem> CARNOTAURUS_EGG = ITEMS.register("carnotaurus_egg",
            () -> new BlockItem(ModBlocks.CARNOTAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ALLOSAURUS_SPAWN_EGG = ITEMS.register("allosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ALLOSAURUS, 0x806248, 0xB0482C, new Item.Properties()));

    public static final DeferredItem<BlockItem> ALLOSAURUS_EGG = ITEMS.register("allosaurus_egg",
            () -> new BlockItem(ModBlocks.ALLOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> METRIACANTHOSAURUS_SPAWN_EGG = ITEMS.register("metriacanthosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.METRIACANTHOSAURUS, 0x70624A, 0xC4422A, new Item.Properties()));

    public static final DeferredItem<BlockItem> METRIACANTHOSAURUS_EGG = ITEMS.register("metriacanthosaurus_egg",
            () -> new BlockItem(ModBlocks.METRIACANTHOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CERATOSAURUS_SPAWN_EGG = ITEMS.register("ceratosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CERATOSAURUS, 0x46464A, 0xD06C28, new Item.Properties()));

    public static final DeferredItem<BlockItem> CERATOSAURUS_EGG = ITEMS.register("ceratosaurus_egg",
            () -> new BlockItem(ModBlocks.CERATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> HERRERASAURUS_SPAWN_EGG = ITEMS.register("herrerasaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.HERRERASAURUS, 0xB22C20, 0xE0B23A, new Item.Properties()));

    public static final DeferredItem<BlockItem> HERRERASAURUS_EGG = ITEMS.register("herrerasaurus_egg",
            () -> new BlockItem(ModBlocks.HERRERASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PROCERATOSAURUS_SPAWN_EGG = ITEMS.register("proceratosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PROCERATOSAURUS, 0x965C3A, 0xEC7A34, new Item.Properties()));

    public static final DeferredItem<BlockItem> PROCERATOSAURUS_EGG = ITEMS.register("proceratosaurus_egg",
            () -> new BlockItem(ModBlocks.PROCERATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MAJUNGASAURUS_SPAWN_EGG = ITEMS.register("majungasaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MAJUNGASAURUS, 0x766A5C, 0xECE8DC, new Item.Properties()));

    public static final DeferredItem<BlockItem> MAJUNGASAURUS_EGG = ITEMS.register("majungasaurus_egg",
            () -> new BlockItem(ModBlocks.MAJUNGASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SMILODON_SPAWN_EGG = ITEMS.register("smilodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SMILODON, 0xC98A44, 0xF0E2C2, new Item.Properties()));

    /** The Smilodon embryo pod (lang: "Smilodon Embryo Pod"). */
    public static final DeferredItem<BlockItem> SMILODON_EGG = ITEMS.register("smilodon_egg",
            () -> new BlockItem(ModBlocks.SMILODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> HYAENODON_SPAWN_EGG = ITEMS.register("hyaenodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.HYAENODON, 0x7A6A58, 0x3A302A, new Item.Properties()));

    /** The Hyaenodon embryo pod (lang: "Hyaenodon Embryo Pod"). */
    public static final DeferredItem<BlockItem> HYAENODON_EGG = ITEMS.register("hyaenodon_egg",
            () -> new BlockItem(ModBlocks.HYAENODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SUCHOMIMUS_SPAWN_EGG = ITEMS.register("suchomimus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SUCHOMIMUS, 0xCC6E2E, 0xA8C448, new Item.Properties()));

    public static final DeferredItem<BlockItem> SUCHOMIMUS_EGG = ITEMS.register("suchomimus_egg",
            () -> new BlockItem(ModBlocks.SUCHOMIMUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> COMPSOGNATHUS_SPAWN_EGG = ITEMS.register("compsognathus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.COMPSOGNATHUS, 0x6E8A3C, 0xE2C64A, new Item.Properties()));

    public static final DeferredItem<BlockItem> COMPSOGNATHUS_EGG = ITEMS.register("compsognathus_egg",
            () -> new BlockItem(ModBlocks.COMPSOGNATHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> COELURUS_SPAWN_EGG = ITEMS.register("coelurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.COELURUS, 0xA8865A, 0x4A3424, new Item.Properties()));

    public static final DeferredItem<BlockItem> COELURUS_EGG = ITEMS.register("coelurus_egg",
            () -> new BlockItem(ModBlocks.COELURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SEGISAURUS_SPAWN_EGG = ITEMS.register("segisaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SEGISAURUS, 0xC49C60, 0x7A4C28, new Item.Properties()));

    public static final DeferredItem<BlockItem> SEGISAURUS_EGG = ITEMS.register("segisaurus_egg",
            () -> new BlockItem(ModBlocks.SEGISAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CHILESAURUS_SPAWN_EGG = ITEMS.register("chilesaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CHILESAURUS, 0x7E6E48, 0x2E241A, new Item.Properties()));

    public static final DeferredItem<BlockItem> CHILESAURUS_EGG = ITEMS.register("chilesaurus_egg",
            () -> new BlockItem(ModBlocks.CHILESAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MUSSAURUS_SPAWN_EGG = ITEMS.register("mussaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MUSSAURUS, 0xB27450, 0x461E16, new Item.Properties()));

    public static final DeferredItem<BlockItem> MUSSAURUS_EGG = ITEMS.register("mussaurus_egg",
            () -> new BlockItem(ModBlocks.MUSSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TROODON_SPAWN_EGG = ITEMS.register("troodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TROODON, 0x8C6A48, 0xD8E070, new Item.Properties()));

    public static final DeferredItem<BlockItem> TROODON_EGG = ITEMS.register("troodon_egg",
            () -> new BlockItem(ModBlocks.TROODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TROPEOGNATHUS_SPAWN_EGG = ITEMS.register("tropeognathus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TROPEOGNATHUS, 0xD6CAB4, 0xD8402A, new Item.Properties()));

    public static final DeferredItem<BlockItem> TROPEOGNATHUS_EGG = ITEMS.register("tropeognathus_egg",
            () -> new BlockItem(ModBlocks.TROPEOGNATHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ALVAREZSAURUS_SPAWN_EGG = ITEMS.register("alvarezsaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ALVAREZSAURUS, 0xC49A5A, 0xEFE8DA, new Item.Properties()));

    public static final DeferredItem<BlockItem> ALVAREZSAURUS_EGG = ITEMS.register("alvarezsaurus_egg",
            () -> new BlockItem(ModBlocks.ALVAREZSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MICRORAPTOR_SPAWN_EGG = ITEMS.register("microraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MICRORAPTOR, 0x15161E, 0x3C5ACD, new Item.Properties()));

    public static final DeferredItem<BlockItem> MICRORAPTOR_EGG = ITEMS.register("microraptor_egg",
            () -> new BlockItem(ModBlocks.MICRORAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PROTOCERATOPS_SPAWN_EGG = ITEMS.register("protoceratops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PROTOCERATOPS, 0xB2704A, 0xE8D2A6, new Item.Properties()));

    public static final DeferredItem<BlockItem> PROTOCERATOPS_EGG = ITEMS.register("protoceratops_egg",
            () -> new BlockItem(ModBlocks.PROTOCERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> HYPSILOPHODON_SPAWN_EGG = ITEMS.register("hypsilophodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.HYPSILOPHODON, 0x6C7248, 0xE2D8B8, new Item.Properties()));

    public static final DeferredItem<BlockItem> HYPSILOPHODON_EGG = ITEMS.register("hypsilophodon_egg",
            () -> new BlockItem(ModBlocks.HYPSILOPHODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> OTHNIELIA_SPAWN_EGG = ITEMS.register("othnielia_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.OTHNIELIA, 0x92805F, 0x4E4030, new Item.Properties()));

    public static final DeferredItem<BlockItem> OTHNIELIA_EGG = ITEMS.register("othnielia_egg",
            () -> new BlockItem(ModBlocks.OTHNIELIA_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> LEPTICTIDIUM_SPAWN_EGG = ITEMS.register("leptictidium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LEPTICTIDIUM, 0x96683F, 0xECE0CA, new Item.Properties()));

    public static final DeferredItem<BlockItem> LEPTICTIDIUM_EGG = ITEMS.register("leptictidium_egg",
            () -> new BlockItem(ModBlocks.LEPTICTIDIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DODO_SPAWN_EGG = ITEMS.register("dodo_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DODO, 0x7E8088, 0xD8B43E, new Item.Properties()));

    public static final DeferredItem<BlockItem> DODO_EGG = ITEMS.register("dodo_egg",
            () -> new BlockItem(ModBlocks.DODO_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> LEAELLYNASAURA_SPAWN_EGG = ITEMS.register("leaellynasaura_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LEAELLYNASAURA, 0x806C54, 0xDCD2BE, new Item.Properties()));

    public static final DeferredItem<BlockItem> LEAELLYNASAURA_EGG = ITEMS.register("leaellynasaura_egg",
            () -> new BlockItem(ModBlocks.LEAELLYNASAURA_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MICROCERATUS_SPAWN_EGG = ITEMS.register("microceratus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MICROCERATUS, 0x52688A, 0xE2C860, new Item.Properties()));

    public static final DeferredItem<BlockItem> MICROCERATUS_EGG = ITEMS.register("microceratus_egg",
            () -> new BlockItem(ModBlocks.MICROCERATUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PTERANODON_SPAWN_EGG = ITEMS.register("pteranodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PTERANODON, 0x6E625A, 0xB8402E, new Item.Properties()));

    public static final DeferredItem<BlockItem> PTERANODON_EGG = ITEMS.register("pteranodon_egg",
            () -> new BlockItem(ModBlocks.PTERANODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> QUETZALCOATLUS_SPAWN_EGG = ITEMS.register("quetzalcoatlus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.QUETZALCOATLUS, 0xB0B0AC, 0x2E5CA8, new Item.Properties()));

    public static final DeferredItem<BlockItem> QUETZALCOATLUS_EGG = ITEMS.register("quetzalcoatlus_egg",
            () -> new BlockItem(ModBlocks.QUETZALCOATLUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DIMORPHODON_SPAWN_EGG = ITEMS.register("dimorphodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DIMORPHODON, 0x5E6474, 0xC07A7E, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIMORPHODON_EGG = ITEMS.register("dimorphodon_egg",
            () -> new BlockItem(ModBlocks.DIMORPHODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ZHENYUANOPTERUS_SPAWN_EGG = ITEMS.register("zhenyuanopterus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ZHENYUANOPTERUS, 0x706250, 0xDC7034, new Item.Properties()));

    public static final DeferredItem<BlockItem> ZHENYUANOPTERUS_EGG = ITEMS.register("zhenyuanopterus_egg",
            () -> new BlockItem(ModBlocks.ZHENYUANOPTERUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MOGANOPTERUS_SPAWN_EGG = ITEMS.register("moganopterus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MOGANOPTERUS, 0x86684E, 0xC4502E, new Item.Properties()));

    public static final DeferredItem<BlockItem> MOGANOPTERUS_EGG = ITEMS.register("moganopterus_egg",
            () -> new BlockItem(ModBlocks.MOGANOPTERUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> LUDODACTYLUS_SPAWN_EGG = ITEMS.register("ludodactylus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LUDODACTYLUS, 0xD6D0C6, 0xDE4628, new Item.Properties()));

    public static final DeferredItem<BlockItem> LUDODACTYLUS_EGG = ITEMS.register("ludodactylus_egg",
            () -> new BlockItem(ModBlocks.LUDODACTYLUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CEARADACTYLUS_SPAWN_EGG = ITEMS.register("cearadactylus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CEARADACTYLUS, 0x70645A, 0xCE5C2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> CEARADACTYLUS_EGG = ITEMS.register("cearadactylus_egg",
            () -> new BlockItem(ModBlocks.CEARADACTYLUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TRICERATOPS_SPAWN_EGG = ITEMS.register("triceratops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TRICERATOPS, 0x80725E, 0xB6844E, new Item.Properties()));

    public static final DeferredItem<BlockItem> TRICERATOPS_EGG = ITEMS.register("triceratops_egg",
            () -> new BlockItem(ModBlocks.TRICERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> STYRACOSAURUS_SPAWN_EGG = ITEMS.register("styracosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.STYRACOSAURUS, 0x8A6C4C, 0xC4703A, new Item.Properties()));

    public static final DeferredItem<BlockItem> STYRACOSAURUS_EGG = ITEMS.register("styracosaurus_egg",
            () -> new BlockItem(ModBlocks.STYRACOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SINOCERATOPS_SPAWN_EGG = ITEMS.register("sinoceratops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SINOCERATOPS, 0x46703E, 0xE2782C, new Item.Properties()));

    public static final DeferredItem<BlockItem> SINOCERATOPS_EGG = ITEMS.register("sinoceratops_egg",
            () -> new BlockItem(ModBlocks.SINOCERATOPS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> GALLIMIMUS_SPAWN_EGG = ITEMS.register("gallimimus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.GALLIMIMUS, 0xA8926E, 0x4E3A28, new Item.Properties()));

    public static final DeferredItem<BlockItem> GALLIMIMUS_EGG = ITEMS.register("gallimimus_egg",
            () -> new BlockItem(ModBlocks.GALLIMIMUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> KAIRUKU_SPAWN_EGG = ITEMS.register("kairuku_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.KAIRUKU, 0x2A2E36, 0xF2F0EA, new Item.Properties()));

    public static final DeferredItem<BlockItem> KAIRUKU_EGG = ITEMS.register("kairuku_egg",
            () -> new BlockItem(ModBlocks.KAIRUKU_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ORNITHOMIMUS_SPAWN_EGG = ITEMS.register("ornithomimus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ORNITHOMIMUS, 0x7A5C44, 0xE6DCC4, new Item.Properties()));

    public static final DeferredItem<BlockItem> ORNITHOMIMUS_EGG = ITEMS.register("ornithomimus_egg",
            () -> new BlockItem(ModBlocks.ORNITHOMIMUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PACHYCEPHALOSAURUS_SPAWN_EGG = ITEMS.register("pachycephalosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PACHYCEPHALOSAURUS, 0x6E523A, 0xD4C4A0, new Item.Properties()));

    public static final DeferredItem<BlockItem> PACHYCEPHALOSAURUS_EGG = ITEMS.register("pachycephalosaurus_egg",
            () -> new BlockItem(ModBlocks.PACHYCEPHALOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> STYGIMOLOCH_SPAWN_EGG = ITEMS.register("stygimoloch_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.STYGIMOLOCH, 0x5E4632, 0xB8432E, new Item.Properties()));

    public static final DeferredItem<BlockItem> STYGIMOLOCH_EGG = ITEMS.register("stygimoloch_egg",
            () -> new BlockItem(ModBlocks.STYGIMOLOCH_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> STEGOSAURUS_SPAWN_EGG = ITEMS.register("stegosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.STEGOSAURUS, 0x746E5E, 0x963E28, new Item.Properties()));

    public static final DeferredItem<BlockItem> STEGOSAURUS_EGG = ITEMS.register("stegosaurus_egg",
            () -> new BlockItem(ModBlocks.STEGOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ANKYLOSAURUS_SPAWN_EGG = ITEMS.register("ankylosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ANKYLOSAURUS, 0x6E665A, 0xC4B08E, new Item.Properties()));

    public static final DeferredItem<BlockItem> ANKYLOSAURUS_EGG = ITEMS.register("ankylosaurus_egg",
            () -> new BlockItem(ModBlocks.ANKYLOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> VECTIPELTA_SPAWN_EGG = ITEMS.register("vectipelta_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.VECTIPELTA, 0x84694A, 0xDECBA4, new Item.Properties()));

    public static final DeferredItem<BlockItem> VECTIPELTA_EGG = ITEMS.register("vectipelta_egg",
            () -> new BlockItem(ModBlocks.VECTIPELTA_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PARACERATHERIUM_SPAWN_EGG = ITEMS.register("paraceratherium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PARACERATHERIUM, 0x7E7A74, 0xB09A78, new Item.Properties()));

    /** The Paraceratherium embryo pod (a mammal; lang: "Paraceratherium Embryo Pod"). */
    public static final DeferredItem<BlockItem> PARACERATHERIUM_EGG = ITEMS.register("paraceratherium_egg",
            () -> new BlockItem(ModBlocks.PARACERATHERIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PARASAUROLOPHUS_SPAWN_EGG = ITEMS.register("parasaurolophus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PARASAUROLOPHUS, 0xA88056, 0xCC5E2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> PARASAUROLOPHUS_EGG = ITEMS.register("parasaurolophus_egg",
            () -> new BlockItem(ModBlocks.PARASAUROLOPHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> IGUANODON_SPAWN_EGG = ITEMS.register("iguanodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.IGUANODON, 0x6E7C4C, 0xD8D0A8, new Item.Properties()));

    public static final DeferredItem<BlockItem> IGUANODON_EGG = ITEMS.register("iguanodon_egg",
            () -> new BlockItem(ModBlocks.IGUANODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CORYTHOSAURUS_SPAWN_EGG = ITEMS.register("corythosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CORYTHOSAURUS, 0x7E7C42, 0xC46264, new Item.Properties()));

    public static final DeferredItem<BlockItem> CORYTHOSAURUS_EGG = ITEMS.register("corythosaurus_egg",
            () -> new BlockItem(ModBlocks.CORYTHOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> EDMONTOSAURUS_SPAWN_EGG = ITEMS.register("edmontosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.EDMONTOSAURUS, 0x7E7A50, 0xB0403A, new Item.Properties()));

    public static final DeferredItem<BlockItem> EDMONTOSAURUS_EGG = ITEMS.register("edmontosaurus_egg",
            () -> new BlockItem(ModBlocks.EDMONTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> LAMBEOSAURUS_SPAWN_EGG = ITEMS.register("lambeosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LAMBEOSAURUS, 0xB28A5C, 0xE47C2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> LAMBEOSAURUS_EGG = ITEMS.register("lambeosaurus_egg",
            () -> new BlockItem(ModBlocks.LAMBEOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MAIASAURA_SPAWN_EGG = ITEMS.register("maiasaura_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MAIASAURA, 0x7A563A, 0xE8E2D2, new Item.Properties()));

    public static final DeferredItem<BlockItem> MAIASAURA_EGG = ITEMS.register("maiasaura_egg",
            () -> new BlockItem(ModBlocks.MAIASAURA_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MAMMOTH_SPAWN_EGG = ITEMS.register("mammoth_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MAMMOTH, 0x70462A, 0xE4D6B8, new Item.Properties()));

    public static final DeferredItem<BlockItem> MAMMOTH_EGG = ITEMS.register("mammoth_egg",
            () -> new BlockItem(ModBlocks.MAMMOTH_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DEINOTHERIUM_SPAWN_EGG = ITEMS.register("deinotherium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DEINOTHERIUM, 0x7A746C, 0xE6DCC2, new Item.Properties()));

    public static final DeferredItem<BlockItem> DEINOTHERIUM_EGG = ITEMS.register("deinotherium_egg",
            () -> new BlockItem(ModBlocks.DEINOTHERIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CHASMOSAURUS_SPAWN_EGG = ITEMS.register("chasmosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CHASMOSAURUS, 0x92543A, 0x688AA0, new Item.Properties()));

    public static final DeferredItem<BlockItem> CHASMOSAURUS_EGG = ITEMS.register("chasmosaurus_egg",
            () -> new BlockItem(ModBlocks.CHASMOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ELASMOTHERIUM_SPAWN_EGG = ITEMS.register("elasmotherium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ELASMOTHERIUM, 0x6E4E36, 0x3C3632, new Item.Properties()));

    public static final DeferredItem<BlockItem> ELASMOTHERIUM_EGG = ITEMS.register("elasmotherium_egg",
            () -> new BlockItem(ModBlocks.ELASMOTHERIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ARSINOITHERIUM_SPAWN_EGG = ITEMS.register("arsinoitherium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ARSINOITHERIUM, 0x7E7266, 0xC4B8A0, new Item.Properties()));

    public static final DeferredItem<BlockItem> ARSINOITHERIUM_EGG = ITEMS.register("arsinoitherium_egg",
            () -> new BlockItem(ModBlocks.ARSINOITHERIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MEGATHERIUM_SPAWN_EGG = ITEMS.register("megatherium_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MEGATHERIUM, 0x8E5834, 0xD8B48A, new Item.Properties()));

    /** The Megatherium embryo pod (lang: "Megatherium Embryo Pod"). */
    public static final DeferredItem<BlockItem> MEGATHERIUM_EGG = ITEMS.register("megatherium_egg",
            () -> new BlockItem(ModBlocks.MEGATHERIUM_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> BRACHIOSAURUS_SPAWN_EGG = ITEMS.register("brachiosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.BRACHIOSAURUS, 0x747A62, 0xBCB89C, new Item.Properties()));

    public static final DeferredItem<BlockItem> BRACHIOSAURUS_EGG = ITEMS.register("brachiosaurus_egg",
            () -> new BlockItem(ModBlocks.BRACHIOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DIPLODOCUS_SPAWN_EGG = ITEMS.register("diplodocus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DIPLODOCUS, 0x7E7C68, 0x54483A, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIPLODOCUS_EGG = ITEMS.register("diplodocus_egg",
            () -> new BlockItem(ModBlocks.DIPLODOCUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ANKYLODOCUS_SPAWN_EGG = ITEMS.register("ankylodocus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ANKYLODOCUS, 0x76745E, 0xC6B696, new Item.Properties()));

    public static final DeferredItem<BlockItem> ANKYLODOCUS_EGG = ITEMS.register("ankylodocus_egg",
            () -> new BlockItem(ModBlocks.ANKYLODOCUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MAMENCHISAURUS_SPAWN_EGG = ITEMS.register("mamenchisaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MAMENCHISAURUS, 0x80745F, 0x4E4438, new Item.Properties()));

    public static final DeferredItem<BlockItem> MAMENCHISAURUS_EGG = ITEMS.register("mamenchisaurus_egg",
            () -> new BlockItem(ModBlocks.MAMENCHISAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> APATOSAURUS_SPAWN_EGG = ITEMS.register("apatosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.APATOSAURUS, 0x84827A, 0xD4D0C0, new Item.Properties()));

    public static final DeferredItem<BlockItem> APATOSAURUS_EGG = ITEMS.register("apatosaurus_egg",
            () -> new BlockItem(ModBlocks.APATOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> BRONTOSAURUS_SPAWN_EGG = ITEMS.register("brontosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.BRONTOSAURUS, 0x80603F, 0xB06030, new Item.Properties()));

    public static final DeferredItem<BlockItem> BRONTOSAURUS_EGG = ITEMS.register("brontosaurus_egg",
            () -> new BlockItem(ModBlocks.BRONTOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> NIGERSAURUS_SPAWN_EGG = ITEMS.register("nigersaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.NIGERSAURUS, 0x84624A, 0xD6BE98, new Item.Properties()));

    public static final DeferredItem<BlockItem> NIGERSAURUS_EGG = ITEMS.register("nigersaurus_egg",
            () -> new BlockItem(ModBlocks.NIGERSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> CAMARASAURUS_SPAWN_EGG = ITEMS.register("camarasaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.CAMARASAURUS, 0x968A74, 0x60503C, new Item.Properties()));

    public static final DeferredItem<BlockItem> CAMARASAURUS_EGG = ITEMS.register("camarasaurus_egg",
            () -> new BlockItem(ModBlocks.CAMARASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DREADNOUGHTUS_SPAWN_EGG = ITEMS.register("dreadnoughtus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DREADNOUGHTUS, 0x928470, 0x5E5444, new Item.Properties()));

    public static final DeferredItem<BlockItem> DREADNOUGHTUS_EGG = ITEMS.register("dreadnoughtus_egg",
            () -> new BlockItem(ModBlocks.DREADNOUGHTUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> PATAGOTITAN_SPAWN_EGG = ITEMS.register("patagotitan_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PATAGOTITAN, 0x80786E, 0x5A3C28, new Item.Properties()));

    public static final DeferredItem<BlockItem> PATAGOTITAN_EGG = ITEMS.register("patagotitan_egg",
            () -> new BlockItem(ModBlocks.PATAGOTITAN_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DIMETRODON_SPAWN_EGG = ITEMS.register("dimetrodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DIMETRODON, 0x686246, 0xC85C2E, new Item.Properties()));

    public static final DeferredItem<BlockItem> DIMETRODON_EGG = ITEMS.register("dimetrodon_egg",
            () -> new BlockItem(ModBlocks.DIMETRODON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DEINOSUCHUS_SPAWN_EGG = ITEMS.register("deinosuchus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DEINOSUCHUS, 0x5E6446, 0xCFC49C, new Item.Properties()));

    public static final DeferredItem<BlockItem> DEINOSUCHUS_EGG = ITEMS.register("deinosuchus_egg",
            () -> new BlockItem(ModBlocks.DEINOSUCHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> POSTOSUCHUS_SPAWN_EGG = ITEMS.register("postosuchus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.POSTOSUCHUS, 0xA88C66, 0x54402C, new Item.Properties()));

    public static final DeferredItem<BlockItem> POSTOSUCHUS_EGG = ITEMS.register("postosuchus_egg",
            () -> new BlockItem(ModBlocks.POSTOSUCHUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> BEELZEBUFO_SPAWN_EGG = ITEMS.register("beelzebufo_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.BEELZEBUFO, 0x6E9C3E, 0x54462A, new Item.Properties()));

    /** The Beelzebufo's spawn (lang: "Beelzebufo Spawn"): a clutch of frog eggs, placed in the water. */
    public static final DeferredItem<BlockItem> BEELZEBUFO_EGG = ITEMS.register("beelzebufo_egg",
            () -> new BlockItem(ModBlocks.BEELZEBUFO_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> THERIZINOSAURUS_SPAWN_EGG = ITEMS.register("therizinosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.THERIZINOSAURUS, 0x5C4A3C, 0x1C1816, new Item.Properties()));

    public static final DeferredItem<BlockItem> THERIZINOSAURUS_EGG = ITEMS.register("therizinosaurus_egg",
            () -> new BlockItem(ModBlocks.THERIZINOSAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MOSASAURUS_SPAWN_EGG = ITEMS.register("mosasaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MOSASAURUS, 0x56646C, 0xD8D8CE, new Item.Properties()));

    public static final DeferredItem<BlockItem> MOSASAURUS_EGG = ITEMS.register("mosasaurus_egg",
            () -> new BlockItem(ModBlocks.MOSASAURUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> DUNKLEOSTEUS_SPAWN_EGG = ITEMS.register("dunkleosteus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.DUNKLEOSTEUS, 0x4E5458, 0xB8A27A, new Item.Properties()));

    public static final DeferredItem<BlockItem> DUNKLEOSTEUS_EGG = ITEMS.register("dunkleosteus_egg",
            () -> new BlockItem(ModBlocks.DUNKLEOSTEUS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> LIVYATAN_SPAWN_EGG = ITEMS.register("livyatan_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LIVYATAN, 0x5E5A58, 0xE6E2DA, new Item.Properties()));

    public static final DeferredItem<BlockItem> LIVYATAN_EGG = ITEMS.register("livyatan_egg",
            () -> new BlockItem(ModBlocks.LIVYATAN_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> OVIRAPTOR_SPAWN_EGG = ITEMS.register("oviraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.OVIRAPTOR, 0x34302E, 0xE0602A, new Item.Properties()));

    public static final DeferredItem<BlockItem> OVIRAPTOR_EGG = ITEMS.register("oviraptor_egg",
            () -> new BlockItem(ModBlocks.OVIRAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> MUTADON_SPAWN_EGG = ITEMS.register("mutadon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MUTADON, 0xB4B7BD, 0xCE6826, new Item.Properties()));

    public static final DeferredItem<BlockItem> MUTADON_EGG = ITEMS.register("mutadon_egg",
            () -> new BlockItem(ModBlocks.MUTADON_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> SPINORAPTOR_SPAWN_EGG = ITEMS.register("spinoraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SPINORAPTOR, 0x7A7E7C, 0xC4602A, new Item.Properties()));

    public static final DeferredItem<BlockItem> SPINORAPTOR_EGG = ITEMS.register("spinoraptor_egg",
            () -> new BlockItem(ModBlocks.SPINORAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> ACHILLOBATOR_SPAWN_EGG = ITEMS.register("achillobator_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ACHILLOBATOR, 0xA8582E, 0x2A2220, new Item.Properties()));

    public static final DeferredItem<BlockItem> ACHILLOBATOR_EGG = ITEMS.register("achillobator_egg",
            () -> new BlockItem(ModBlocks.ACHILLOBATOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> UTAHRAPTOR_SPAWN_EGG = ITEMS.register("utahraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.UTAHRAPTOR, 0x9C6840, 0x3E2A1E, new Item.Properties()));

    public static final DeferredItem<BlockItem> UTAHRAPTOR_EGG = ITEMS.register("utahraptor_egg",
            () -> new BlockItem(ModBlocks.UTAHRAPTOR_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> TITANIS_SPAWN_EGG = ITEMS.register("titanis_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TITANIS, 0x8E8070, 0xC8502E, new Item.Properties()));

    public static final DeferredItem<BlockItem> TITANIS_EGG = ITEMS.register("titanis_egg",
            () -> new BlockItem(ModBlocks.TITANIS_EGG.get(), new Item.Properties()));

    public static final DeferredItem<SpawnEggItem> GUANLONG_SPAWN_EGG = ITEMS.register("guanlong_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.GUANLONG, 0xAA5E36, 0xE8402A, new Item.Properties()));

    public static final DeferredItem<BlockItem> GUANLONG_EGG = ITEMS.register("guanlong_egg",
            () -> new BlockItem(ModBlocks.GUANLONG_EGG.get(), new Item.Properties()));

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
            LAB_MACHINES.put(kind, ITEMS.register(kind.id(), () -> Services.PLATFORM.createLabBlockItem(ModBlocks.LAB_MACHINES.get(kind).get(), new Item.Properties())));
        }
    }

    public static Item machine(com.prehistoricreborn.lab.MachineKind kind) {
        return LAB_MACHINES.get(kind).get();
    }

    private static DeferredItem<com.prehistoricreborn.item.lab.LabItem> lab(String name, int stack) {
        return ITEMS.register(name, () -> new com.prehistoricreborn.item.lab.LabItem(new Item.Properties().stacksTo(stack)));
    }

    // >>> new-species:items (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
    public static final DeferredItem<SpawnEggItem> ABELISAURUS_SPAWN_EGG = ITEMS.register("abelisaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ABELISAURUS, 0x967854, 0xA8522E, new Item.Properties()));
    public static final DeferredItem<BlockItem> ABELISAURUS_EGG = ITEMS.register("abelisaurus_egg",
            () -> new BlockItem(ModBlocks.ABELISAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> ALAMOSAURUS_SPAWN_EGG = ITEMS.register("alamosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ALAMOSAURUS, 0x7C7E82, 0xC8BCA0, new Item.Properties()));
    public static final DeferredItem<BlockItem> ALAMOSAURUS_EGG = ITEMS.register("alamosaurus_egg",
            () -> new BlockItem(ModBlocks.ALAMOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> AMARGASAURUS_SPAWN_EGG = ITEMS.register("amargasaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.AMARGASAURUS, 0xB09268, 0x2A2420, new Item.Properties()));
    public static final DeferredItem<BlockItem> AMARGASAURUS_EGG = ITEMS.register("amargasaurus_egg",
            () -> new BlockItem(ModBlocks.AMARGASAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> AQUILOPS_SPAWN_EGG = ITEMS.register("aquilops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.AQUILOPS, 0x6E8048, 0xE08A3C, new Item.Properties()));
    public static final DeferredItem<BlockItem> AQUILOPS_EGG = ITEMS.register("aquilops_egg",
            () -> new BlockItem(ModBlocks.AQUILOPS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> ATROCIRAPTOR_SPAWN_EGG = ITEMS.register("atrociraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ATROCIRAPTOR, 0xC47834, 0x1E1814, new Item.Properties()));
    public static final DeferredItem<BlockItem> ATROCIRAPTOR_EGG = ITEMS.register("atrociraptor_egg",
            () -> new BlockItem(ModBlocks.ATROCIRAPTOR_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> BECKLESPINAX_SPAWN_EGG = ITEMS.register("becklespinax_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.BECKLESPINAX, 0x78603E, 0xBE6E3C, new Item.Properties()));
    public static final DeferredItem<BlockItem> BECKLESPINAX_EGG = ITEMS.register("becklespinax_egg",
            () -> new BlockItem(ModBlocks.BECKLESPINAX_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> ELAPHROSAURUS_SPAWN_EGG = ITEMS.register("elaphrosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ELAPHROSAURUS, 0xB2926A, 0x6A4C30, new Item.Properties()));
    public static final DeferredItem<BlockItem> ELAPHROSAURUS_EGG = ITEMS.register("elaphrosaurus_egg",
            () -> new BlockItem(ModBlocks.ELAPHROSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> ICHTHYOSAURUS_SPAWN_EGG = ITEMS.register("ichthyosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.ICHTHYOSAURUS, 0x4A5664, 0xE2E4E4, new Item.Properties()));
    public static final DeferredItem<BlockItem> ICHTHYOSAURUS_EGG = ITEMS.register("ichthyosaurus_egg",
            () -> new BlockItem(ModBlocks.ICHTHYOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> KENTROSAURUS_SPAWN_EGG = ITEMS.register("kentrosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.KENTROSAURUS, 0xA0603E, 0xE8D8B8, new Item.Properties()));
    public static final DeferredItem<BlockItem> KENTROSAURUS_EGG = ITEMS.register("kentrosaurus_egg",
            () -> new BlockItem(ModBlocks.KENTROSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> MEGALOSAURUS_SPAWN_EGG = ITEMS.register("megalosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MEGALOSAURUS, 0x84745C, 0x3E3226, new Item.Properties()));
    public static final DeferredItem<BlockItem> MEGALOSAURUS_EGG = ITEMS.register("megalosaurus_egg",
            () -> new BlockItem(ModBlocks.MEGALOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> MONOLOPHOSAURUS_SPAWN_EGG = ITEMS.register("monolophosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MONOLOPHOSAURUS, 0x68746A, 0x4678C4, new Item.Properties()));
    public static final DeferredItem<BlockItem> MONOLOPHOSAURUS_EGG = ITEMS.register("monolophosaurus_egg",
            () -> new BlockItem(ModBlocks.MONOLOPHOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> MOROS_SPAWN_EGG = ITEMS.register("moros_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.MOROS, 0x958C78, 0x2C2824, new Item.Properties()));
    public static final DeferredItem<BlockItem> MOROS_EGG = ITEMS.register("moros_egg",
            () -> new BlockItem(ModBlocks.MOROS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> NASUTOCERATOPS_SPAWN_EGG = ITEMS.register("nasutoceratops_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.NASUTOCERATOPS, 0x8C5A3E, 0xE6DCC2, new Item.Properties()));
    public static final DeferredItem<BlockItem> NASUTOCERATOPS_EGG = ITEMS.register("nasutoceratops_egg",
            () -> new BlockItem(ModBlocks.NASUTOCERATOPS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> OURANOSAURUS_SPAWN_EGG = ITEMS.register("ouranosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.OURANOSAURUS, 0x6A4C34, 0xD8783A, new Item.Properties()));
    public static final DeferredItem<BlockItem> OURANOSAURUS_EGG = ITEMS.register("ouranosaurus_egg",
            () -> new BlockItem(ModBlocks.OURANOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> PACHYRHINOSAURUS_SPAWN_EGG = ITEMS.register("pachyrhinosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PACHYRHINOSAURUS, 0x7E6C5C, 0xD8D2C4, new Item.Properties()));
    public static final DeferredItem<BlockItem> PACHYRHINOSAURUS_EGG = ITEMS.register("pachyrhinosaurus_egg",
            () -> new BlockItem(ModBlocks.PACHYRHINOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> PLATEOSAURUS_SPAWN_EGG = ITEMS.register("plateosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PLATEOSAURUS, 0x7E704C, 0xC8B47C, new Item.Properties()));
    public static final DeferredItem<BlockItem> PLATEOSAURUS_EGG = ITEMS.register("plateosaurus_egg",
            () -> new BlockItem(ModBlocks.PLATEOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> PLESIOSAURUS_SPAWN_EGG = ITEMS.register("plesiosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PLESIOSAURUS, 0x4E5A52, 0xDAD6C0, new Item.Properties()));
    public static final DeferredItem<BlockItem> PLESIOSAURUS_EGG = ITEMS.register("plesiosaurus_egg",
            () -> new BlockItem(ModBlocks.PLESIOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> PTERODACTYLUS_SPAWN_EGG = ITEMS.register("pterodactylus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PTERODACTYLUS, 0x8C7C6A, 0xD24A30, new Item.Properties()));
    public static final DeferredItem<BlockItem> PTERODACTYLUS_EGG = ITEMS.register("pterodactylus_egg",
            () -> new BlockItem(ModBlocks.PTERODACTYLUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> PYRORAPTOR_SPAWN_EGG = ITEMS.register("pyroraptor_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.PYRORAPTOR, 0xC8401E, 0xF0A040, new Item.Properties()));
    public static final DeferredItem<BlockItem> PYRORAPTOR_EGG = ITEMS.register("pyroraptor_egg",
            () -> new BlockItem(ModBlocks.PYRORAPTOR_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> SHUNOSAURUS_SPAWN_EGG = ITEMS.register("shunosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.SHUNOSAURUS, 0x8A805C, 0xD8C8A0, new Item.Properties()));
    public static final DeferredItem<BlockItem> SHUNOSAURUS_EGG = ITEMS.register("shunosaurus_egg",
            () -> new BlockItem(ModBlocks.SHUNOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> STENONYCHOSAURUS_SPAWN_EGG = ITEMS.register("stenonychosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.STENONYCHOSAURUS, 0x96603C, 0xE8D2A8, new Item.Properties()));
    public static final DeferredItem<BlockItem> STENONYCHOSAURUS_EGG = ITEMS.register("stenonychosaurus_egg",
            () -> new BlockItem(ModBlocks.STENONYCHOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> TITANOSAURUS_SPAWN_EGG = ITEMS.register("titanosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TITANOSAURUS, 0x7E7E7C, 0xD8D0BC, new Item.Properties()));
    public static final DeferredItem<BlockItem> TITANOSAURUS_EGG = ITEMS.register("titanosaurus_egg",
            () -> new BlockItem(ModBlocks.TITANOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> TOROSAURUS_SPAWN_EGG = ITEMS.register("torosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.TOROSAURUS, 0x84644A, 0xCE7438, new Item.Properties()));
    public static final DeferredItem<BlockItem> TOROSAURUS_EGG = ITEMS.register("torosaurus_egg",
            () -> new BlockItem(ModBlocks.TOROSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> HETERODONTOSAURUS_SPAWN_EGG = ITEMS.register("heterodontosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.HETERODONTOSAURUS, 0xA8704A, 0x2E241E, new Item.Properties()));
    public static final DeferredItem<BlockItem> HETERODONTOSAURUS_EGG = ITEMS.register("heterodontosaurus_egg",
            () -> new BlockItem(ModBlocks.HETERODONTOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> LESOTHOSAURUS_SPAWN_EGG = ITEMS.register("lesothosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LESOTHOSAURUS, 0xC29A62, 0x5C3E22, new Item.Properties()));
    public static final DeferredItem<BlockItem> LESOTHOSAURUS_EGG = ITEMS.register("lesothosaurus_egg",
            () -> new BlockItem(ModBlocks.LESOTHOSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> LIOPLEURODON_SPAWN_EGG = ITEMS.register("liopleurodon_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LIOPLEURODON, 0x4A5248, 0xC9C6B4, new Item.Properties()));
    public static final DeferredItem<BlockItem> LIOPLEURODON_EGG = ITEMS.register("liopleurodon_egg",
            () -> new BlockItem(ModBlocks.LIOPLEURODON_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> LYSTROSAURUS_SPAWN_EGG = ITEMS.register("lystrosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.LYSTROSAURUS, 0xA88A78, 0x4A3A30, new Item.Properties()));
    public static final DeferredItem<BlockItem> LYSTROSAURUS_EGG = ITEMS.register("lystrosaurus_egg",
            () -> new BlockItem(ModBlocks.LYSTROSAURUS_EGG.get(), new Item.Properties()));
    public static final DeferredItem<SpawnEggItem> NOTHOSAURUS_SPAWN_EGG = ITEMS.register("nothosaurus_spawn_egg",
            () -> Services.PLATFORM.createSpawnEgg(ModEntities.NOTHOSAURUS, 0x9E845C, 0x5A4630, new Item.Properties()));
    public static final DeferredItem<BlockItem> NOTHOSAURUS_EGG = ITEMS.register("nothosaurus_egg",
            () -> new BlockItem(ModBlocks.NOTHOSAURUS_EGG.get(), new Item.Properties()));
    // <<< new-species:items
    private ModItems() {}
}
