package com.prehistoricreborn.client;

import com.prehistoricreborn.client.guidebook.GuideScreen;
import com.prehistoricreborn.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/**
 * The Paleontologist's Handbook: the list of its chapters, in order, grouped in sections (the book's tabs), each with
 * the items pictured beside it. The book itself is {@link GuideScreen} (client/guidebook): a 576 x 320 field book with
 * a tab per section, a photo index of each section's animals and, for every animal, a profile spread, its abilities
 * and skins, its genetics and the full chapter text ({@code handbook.prehistoricreborn.<chapter>.title / .body}).
 * Add a chapter: one line here plus its two lang keys (and run tools/guidebook/gen.py for an animal's pages).
 * tools/new_species/apply.py writes the generated blocks below; tools/guidebook/gen.py reads this list.
 */
public final class HandbookScreen {
    /** A chapter: its lang id, the items pictured with it and the section (tab) it is in. */
    public record Chapter(String id, List<ItemLike> icons, String section) {}

    private final List<Chapter> chapters = new ArrayList<>();
    private String section = "";

    public HandbookScreen() {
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
        // >>> new-species:handbook:small (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("stenonychosaurus", ModItems.STENONYCHOSAURUS_SPAWN_EGG.get(), ModItems.STENONYCHOSAURUS_EGG.get(), net.minecraft.world.item.Items.LEVER, net.minecraft.world.item.Items.RABBIT);
        chapter("heterodontosaurus", ModItems.HETERODONTOSAURUS_SPAWN_EGG.get(), ModItems.HETERODONTOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES, net.minecraft.world.item.Items.EGG);
        chapter("lesothosaurus", ModItems.LESOTHOSAURUS_SPAWN_EGG.get(), ModItems.LESOTHOSAURUS_EGG.get(), net.minecraft.world.item.Items.CARROT);
        chapter("lystrosaurus", ModItems.LYSTROSAURUS_SPAWN_EGG.get(), ModItems.LYSTROSAURUS_EGG.get(), net.minecraft.world.item.Items.TORCHFLOWER, net.minecraft.world.item.Items.BRUSH);
        // <<< new-species:handbook:small
        section("hunters");
        chapter("tyrannosaurus_rex", ModItems.TYRANNOSAURUS_REX_SPAWN_EGG.get(), ModItems.TYRANNOSAURUS_REX_EGG.get());
        chapter("tarbosaurus", ModItems.TARBOSAURUS_SPAWN_EGG.get(), ModItems.TARBOSAURUS_EGG.get());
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
        chapter("utahraptor", ModItems.UTAHRAPTOR_SPAWN_EGG.get(), ModItems.UTAHRAPTOR_EGG.get());
        chapter("titanis", ModItems.TITANIS_SPAWN_EGG.get(), ModItems.TITANIS_EGG.get(), net.minecraft.world.item.Items.SHORT_GRASS);
        chapter("smilodon", ModItems.SMILODON_SPAWN_EGG.get(), ModItems.SMILODON_EGG.get(), net.minecraft.world.item.Items.NAME_TAG);
        chapter("hyaenodon", ModItems.HYAENODON_SPAWN_EGG.get(), ModItems.HYAENODON_EGG.get(), net.minecraft.world.item.Items.BONE);
        chapter("mammoth", ModItems.MAMMOTH_SPAWN_EGG.get(), ModItems.MAMMOTH_EGG.get(), net.minecraft.world.item.Items.APPLE);
        chapter("elasmotherium", ModItems.ELASMOTHERIUM_SPAWN_EGG.get(), ModItems.ELASMOTHERIUM_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("dimetrodon", ModItems.DIMETRODON_SPAWN_EGG.get(), ModItems.DIMETRODON_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("deinosuchus", ModItems.DEINOSUCHUS_SPAWN_EGG.get(), ModItems.DEINOSUCHUS_EGG.get(), net.minecraft.world.item.Items.TURTLE_SCUTE);
        chapter("postosuchus", ModItems.POSTOSUCHUS_SPAWN_EGG.get(), ModItems.POSTOSUCHUS_EGG.get(), net.minecraft.world.item.Items.PORKCHOP);
        chapter("beelzebufo", ModItems.BEELZEBUFO_SPAWN_EGG.get(), ModItems.BEELZEBUFO_EGG.get(), net.minecraft.world.item.Items.SLIME_BALL);
        // >>> new-species:handbook:hunters (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("abelisaurus", ModItems.ABELISAURUS_SPAWN_EGG.get(), ModItems.ABELISAURUS_EGG.get());
        chapter("atrociraptor", ModItems.ATROCIRAPTOR_SPAWN_EGG.get(), ModItems.ATROCIRAPTOR_EGG.get(), ModItems.TARGETING_LASER.get());
        chapter("becklespinax", ModItems.BECKLESPINAX_SPAWN_EGG.get(), ModItems.BECKLESPINAX_EGG.get());
        chapter("megalosaurus", ModItems.MEGALOSAURUS_SPAWN_EGG.get(), ModItems.MEGALOSAURUS_EGG.get());
        chapter("monolophosaurus", ModItems.MONOLOPHOSAURUS_SPAWN_EGG.get(), ModItems.MONOLOPHOSAURUS_EGG.get());
        chapter("moros", ModItems.MOROS_SPAWN_EGG.get(), ModItems.MOROS_EGG.get());
        chapter("pyroraptor", ModItems.PYRORAPTOR_SPAWN_EGG.get(), ModItems.PYRORAPTOR_EGG.get(), net.minecraft.world.item.Items.ICE);
        // <<< new-species:handbook:hunters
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
        // >>> new-species:handbook:hybrids (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        // <<< new-species:handbook:hybrids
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
        // >>> new-species:handbook:fliers (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("pterodactylus", ModItems.PTERODACTYLUS_SPAWN_EGG.get(), ModItems.PTERODACTYLUS_EGG.get(), net.minecraft.world.item.Items.COD);
        // <<< new-species:handbook:fliers
        section("horned");
        chapter("triceratops", ModItems.TRICERATOPS_SPAWN_EGG.get(), ModItems.TRICERATOPS_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("styracosaurus", ModItems.STYRACOSAURUS_SPAWN_EGG.get(), ModItems.STYRACOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("sinoceratops", ModItems.SINOCERATOPS_SPAWN_EGG.get(), ModItems.SINOCERATOPS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("chasmosaurus", ModItems.CHASMOSAURUS_SPAWN_EGG.get(), ModItems.CHASMOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("deinotherium", ModItems.DEINOTHERIUM_SPAWN_EGG.get(), ModItems.DEINOTHERIUM_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("arsinoitherium", ModItems.ARSINOITHERIUM_SPAWN_EGG.get(), ModItems.ARSINOITHERIUM_EGG.get(), net.minecraft.world.item.Items.MANGROVE_PROPAGULE);
        chapter("megatherium", ModItems.MEGATHERIUM_SPAWN_EGG.get(), ModItems.MEGATHERIUM_EGG.get(), net.minecraft.world.item.Items.MELON_SLICE);
        chapter("pachycephalosaurus", ModItems.PACHYCEPHALOSAURUS_SPAWN_EGG.get(), ModItems.PACHYCEPHALOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("stygimoloch", ModItems.STYGIMOLOCH_SPAWN_EGG.get(), ModItems.STYGIMOLOCH_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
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
        // >>> new-species:handbook:horned (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("aquilops", ModItems.AQUILOPS_SPAWN_EGG.get(), ModItems.AQUILOPS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("elaphrosaurus", ModItems.ELAPHROSAURUS_SPAWN_EGG.get(), ModItems.ELAPHROSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("kentrosaurus", ModItems.KENTROSAURUS_SPAWN_EGG.get(), ModItems.KENTROSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("nasutoceratops", ModItems.NASUTOCERATOPS_SPAWN_EGG.get(), ModItems.NASUTOCERATOPS_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("pachyrhinosaurus", ModItems.PACHYRHINOSAURUS_SPAWN_EGG.get(), ModItems.PACHYRHINOSAURUS_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        chapter("torosaurus", ModItems.TOROSAURUS_SPAWN_EGG.get(), ModItems.TOROSAURUS_EGG.get(), net.minecraft.world.item.Items.WHEAT);
        // <<< new-species:handbook:horned
        section("duckbills");
        chapter("parasaurolophus", ModItems.PARASAUROLOPHUS_SPAWN_EGG.get(), ModItems.PARASAUROLOPHUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("iguanodon", ModItems.IGUANODON_SPAWN_EGG.get(), ModItems.IGUANODON_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("corythosaurus", ModItems.CORYTHOSAURUS_SPAWN_EGG.get(), ModItems.CORYTHOSAURUS_EGG.get(), net.minecraft.world.item.Items.SPRUCE_SAPLING);
        chapter("edmontosaurus", ModItems.EDMONTOSAURUS_SPAWN_EGG.get(), ModItems.EDMONTOSAURUS_EGG.get(), net.minecraft.world.item.Items.SPRUCE_LEAVES);
        chapter("lambeosaurus", ModItems.LAMBEOSAURUS_SPAWN_EGG.get(), ModItems.LAMBEOSAURUS_EGG.get(), net.minecraft.world.item.Items.SWEET_BERRIES);
        chapter("maiasaura", ModItems.MAIASAURA_SPAWN_EGG.get(), ModItems.MAIASAURA_EGG.get(), net.minecraft.world.item.Items.MOSS_CARPET);
        // >>> new-species:handbook:duckbills (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("ouranosaurus", ModItems.OURANOSAURUS_SPAWN_EGG.get(), ModItems.OURANOSAURUS_EGG.get(), net.minecraft.world.item.Items.CACTUS);
        // <<< new-species:handbook:duckbills
        section("sauropods");
        chapter("brachiosaurus", ModItems.BRACHIOSAURUS_SPAWN_EGG.get(), ModItems.BRACHIOSAURUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("diplodocus", ModItems.DIPLODOCUS_SPAWN_EGG.get(), ModItems.DIPLODOCUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("mamenchisaurus", ModItems.MAMENCHISAURUS_SPAWN_EGG.get(), ModItems.MAMENCHISAURUS_EGG.get(), net.minecraft.world.item.Items.BAMBOO);
        chapter("apatosaurus", ModItems.APATOSAURUS_SPAWN_EGG.get(), ModItems.APATOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("brontosaurus", ModItems.BRONTOSAURUS_SPAWN_EGG.get(), ModItems.BRONTOSAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("camarasaurus", ModItems.CAMARASAURUS_SPAWN_EGG.get(), ModItems.CAMARASAURUS_EGG.get(), net.minecraft.world.item.Items.STICK);
        chapter("nigersaurus", ModItems.NIGERSAURUS_SPAWN_EGG.get(), ModItems.NIGERSAURUS_EGG.get(), net.minecraft.world.item.Items.SHORT_GRASS);
        chapter("dreadnoughtus", ModItems.DREADNOUGHTUS_SPAWN_EGG.get(), ModItems.DREADNOUGHTUS_EGG.get(), net.minecraft.world.item.Items.OAK_LEAVES);
        chapter("patagotitan", ModItems.PATAGOTITAN_SPAWN_EGG.get(), ModItems.PATAGOTITAN_EGG.get(), net.minecraft.world.item.Items.SPRUCE_LEAVES);
        // >>> new-species:handbook:sauropods (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("alamosaurus", ModItems.ALAMOSAURUS_SPAWN_EGG.get(), ModItems.ALAMOSAURUS_EGG.get(), net.minecraft.world.item.Items.DEAD_BUSH);
        chapter("amargasaurus", ModItems.AMARGASAURUS_SPAWN_EGG.get(), ModItems.AMARGASAURUS_EGG.get(), net.minecraft.world.item.Items.FERN);
        chapter("plateosaurus", ModItems.PLATEOSAURUS_SPAWN_EGG.get(), ModItems.PLATEOSAURUS_EGG.get(), net.minecraft.world.item.Items.MUD);
        chapter("shunosaurus", ModItems.SHUNOSAURUS_SPAWN_EGG.get(), ModItems.SHUNOSAURUS_EGG.get(), net.minecraft.world.item.Items.BAMBOO);
        chapter("titanosaurus", ModItems.TITANOSAURUS_SPAWN_EGG.get(), ModItems.TITANOSAURUS_EGG.get(), net.minecraft.world.item.Items.SADDLE);
        // <<< new-species:handbook:sauropods
        section("sea");
        chapter("mosasaurus", ModItems.MOSASAURUS_SPAWN_EGG.get(), ModItems.MOSASAURUS_EGG.get(), net.minecraft.world.item.Items.COD);
        chapter("dunkleosteus", ModItems.DUNKLEOSTEUS_SPAWN_EGG.get(), ModItems.DUNKLEOSTEUS_EGG.get(), net.minecraft.world.item.Items.PUFFERFISH);
        chapter("livyatan", ModItems.LIVYATAN_SPAWN_EGG.get(), ModItems.LIVYATAN_EGG.get(), net.minecraft.world.item.Items.INK_SAC);
        chapter("kairuku", ModItems.KAIRUKU_SPAWN_EGG.get(), ModItems.KAIRUKU_EGG.get(), net.minecraft.world.item.Items.COD,
                net.minecraft.world.item.Items.POWDER_SNOW_BUCKET);
        // >>> new-species:handbook:sea (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        chapter("ichthyosaurus", ModItems.ICHTHYOSAURUS_SPAWN_EGG.get(), ModItems.ICHTHYOSAURUS_EGG.get(), net.minecraft.world.item.Items.SADDLE, net.minecraft.world.item.Items.INK_SAC);
        chapter("plesiosaurus", ModItems.PLESIOSAURUS_SPAWN_EGG.get(), ModItems.PLESIOSAURUS_EGG.get(), net.minecraft.world.item.Items.SADDLE, net.minecraft.world.item.Items.GRAVEL);
        chapter("liopleurodon", ModItems.LIOPLEURODON_SPAWN_EGG.get(), ModItems.LIOPLEURODON_EGG.get(), net.minecraft.world.item.Items.SALMON);
        chapter("nothosaurus", ModItems.NOTHOSAURUS_SPAWN_EGG.get(), ModItems.NOTHOSAURUS_EGG.get(), net.minecraft.world.item.Items.COD);
        // <<< new-species:handbook:sea
    }

    private void section(String id) {
        this.section = id;
    }

    private void chapter(String id, ItemLike... icons) {
        this.chapters.add(new Chapter(id, List.of(icons), this.section));
    }

    public List<Chapter> chapters() {
        return this.chapters;
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new GuideScreen(new HandbookScreen().chapters()));
    }
}
