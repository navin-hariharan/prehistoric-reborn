package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.block.TyrannosaurusEggBlock;
import com.prehistoricreborn.block.ScorpiosEggBlock;
import com.prehistoricreborn.block.DistortusEggBlock;
import com.prehistoricreborn.block.VastatosaurusEggBlock;
import com.prehistoricreborn.block.DilophosaurusEggBlock;
import com.prehistoricreborn.block.VelociraptorEggBlock;
import com.prehistoricreborn.block.BaryonyxEggBlock;
import com.prehistoricreborn.block.GiganotosaurusEggBlock;
import com.prehistoricreborn.block.SpinosaurusEggBlock;
import com.prehistoricreborn.block.CarnotaurusEggBlock;
import com.prehistoricreborn.block.AllosaurusEggBlock;
import com.prehistoricreborn.block.CeratosaurusEggBlock;
import com.prehistoricreborn.block.HerrerasaurusEggBlock;
import com.prehistoricreborn.block.SmilodonEggBlock;
import com.prehistoricreborn.block.SuchomimusEggBlock;
import com.prehistoricreborn.block.CompsognathusEggBlock;
import com.prehistoricreborn.block.MicroceratusEggBlock;
import com.prehistoricreborn.block.MicroraptorEggBlock;
import com.prehistoricreborn.block.ProtoceratopsEggBlock;
import com.prehistoricreborn.block.HypsilophodonEggBlock;
import com.prehistoricreborn.block.LeaellynasauraEggBlock;
import com.prehistoricreborn.block.PteranodonEggBlock;
import com.prehistoricreborn.block.QuetzalcoatlusEggBlock;
import com.prehistoricreborn.block.DimorphodonEggBlock;
import com.prehistoricreborn.block.CearadactylusEggBlock;
import com.prehistoricreborn.block.TriceratopsEggBlock;
import com.prehistoricreborn.block.StyracosaurusEggBlock;
import com.prehistoricreborn.block.SinoceratopsEggBlock;
import com.prehistoricreborn.block.GallimimusEggBlock;
import com.prehistoricreborn.block.PachycephalosaurusEggBlock;
import com.prehistoricreborn.block.TherizinosaurusEggBlock;
import com.prehistoricreborn.block.StegosaurusEggBlock;
import com.prehistoricreborn.block.AnkylosaurusEggBlock;
import com.prehistoricreborn.block.ParasaurolophusEggBlock;
import com.prehistoricreborn.block.CorythosaurusEggBlock;
import com.prehistoricreborn.block.EdmontosaurusEggBlock;
import com.prehistoricreborn.block.LambeosaurusEggBlock;
import com.prehistoricreborn.block.MosasaurusEggBlock;
import com.prehistoricreborn.block.DunkleosteusEggBlock;
import com.prehistoricreborn.block.BrachiosaurusEggBlock;
import com.prehistoricreborn.block.DiplodocusEggBlock;
import com.prehistoricreborn.block.AnkylodocusEggBlock;
import com.prehistoricreborn.block.MamenchisaurusEggBlock;
import com.prehistoricreborn.block.ApatosaurusEggBlock;
import com.prehistoricreborn.block.CamarasaurusEggBlock;
import com.prehistoricreborn.block.NigersaurusEggBlock;
import com.prehistoricreborn.block.DreadnoughtusEggBlock;
import com.prehistoricreborn.block.MutadonEggBlock;
import com.prehistoricreborn.block.OviraptorEggBlock;
import com.prehistoricreborn.block.IndoraptorEggBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import com.prehistoricreborn.platform.registry.DeferredBlock;
import com.prehistoricreborn.platform.registry.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PrehistoricReborn.MODID);

    public static final DeferredBlock<IndominusEggBlock> INDOMINUS_EGG = BLOCKS.register("indominus_rex_egg",
            () -> new IndominusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<TyrannosaurusEggBlock> TYRANNOSAURUS_EGG = BLOCKS.register("tyrannosaurus_rex_egg",
            () -> new TyrannosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.TarbosaurusEggBlock> TARBOSAURUS_EGG = BLOCKS.register("tarbosaurus_egg",
            () -> new com.prehistoricreborn.block.TarbosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<ScorpiosEggBlock> SCORPIOS_EGG = BLOCKS.register("scorpios_rex_egg",
            () -> new ScorpiosEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<DistortusEggBlock> DISTORTUS_EGG = BLOCKS.register("distortus_rex_egg",
            () -> new DistortusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.6F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.RaphusRexEggBlock> RAPHUS_REX_EGG = BLOCKS.register("raphus_rex_egg",
            () -> new com.prehistoricreborn.block.RaphusRexEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<VastatosaurusEggBlock> VASTATOSAURUS_EGG = BLOCKS.register("vastatosaurus_rex_egg",
            () -> new VastatosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.6F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<IndoraptorEggBlock> INDORAPTOR_EGG = BLOCKS.register("indoraptor_egg",
            () -> new IndoraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<DilophosaurusEggBlock> DILOPHOSAURUS_EGG = BLOCKS.register("dilophosaurus_egg",
            () -> new DilophosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<VelociraptorEggBlock> VELOCIRAPTOR_EGG = BLOCKS.register("velociraptor_egg",
            () -> new VelociraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<BaryonyxEggBlock> BARYONYX_EGG = BLOCKS.register("baryonyx_egg",
            () -> new BaryonyxEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<GiganotosaurusEggBlock> GIGANOTOSAURUS_EGG = BLOCKS.register("giganotosaurus_egg",
            () -> new GiganotosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.CarcharodontosaurusEggBlock> CARCHARODONTOSAURUS_EGG = BLOCKS.register("carcharodontosaurus_egg",
            () -> new com.prehistoricreborn.block.CarcharodontosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<SpinosaurusEggBlock> SPINOSAURUS_EGG = BLOCKS.register("spinosaurus_egg",
            () -> new SpinosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.RugopsEggBlock> RUGOPS_EGG = BLOCKS.register("rugops_egg",
            () -> new com.prehistoricreborn.block.RugopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<CarnotaurusEggBlock> CARNOTAURUS_EGG = BLOCKS.register("carnotaurus_egg",
            () -> new CarnotaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<AllosaurusEggBlock> ALLOSAURUS_EGG = BLOCKS.register("allosaurus_egg",
            () -> new AllosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.MetriacanthosaurusEggBlock> METRIACANTHOSAURUS_EGG = BLOCKS.register("metriacanthosaurus_egg",
            () -> new com.prehistoricreborn.block.MetriacanthosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<CeratosaurusEggBlock> CERATOSAURUS_EGG = BLOCKS.register("ceratosaurus_egg",
            () -> new CeratosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<HerrerasaurusEggBlock> HERRERASAURUS_EGG = BLOCKS.register("herrerasaurus_egg",
            () -> new HerrerasaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.ProceratosaurusEggBlock> PROCERATOSAURUS_EGG = BLOCKS.register("proceratosaurus_egg",
            () -> new com.prehistoricreborn.block.ProceratosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.MajungasaurusEggBlock> MAJUNGASAURUS_EGG = BLOCKS.register("majungasaurus_egg",
            () -> new com.prehistoricreborn.block.MajungasaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** The Woolly Mammoth's embryo pod (a mammal: the lab's artificial womb, as the Smilodon's - it "hatches" like an egg). */
    public static final DeferredBlock<com.prehistoricreborn.block.MammothEggBlock> MAMMOTH_EGG = BLOCKS.register("mammoth_egg",
            () -> new com.prehistoricreborn.block.MammothEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** The Smilodon's embryo pod (a mammal: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<SmilodonEggBlock> SMILODON_EGG = BLOCKS.register("smilodon_egg",
            () -> new SmilodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** The Hyaenodon's embryo pod (a mammal, like the Smilodon: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<com.prehistoricreborn.block.HyaenodonEggBlock> HYAENODON_EGG = BLOCKS.register("hyaenodon_egg",
            () -> new com.prehistoricreborn.block.HyaenodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<SuchomimusEggBlock> SUCHOMIMUS_EGG = BLOCKS.register("suchomimus_egg",
            () -> new SuchomimusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<CompsognathusEggBlock> COMPSOGNATHUS_EGG = BLOCKS.register("compsognathus_egg",
            () -> new CompsognathusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.CoelurusEggBlock> COELURUS_EGG = BLOCKS.register("coelurus_egg",
            () -> new com.prehistoricreborn.block.CoelurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.SegisaurusEggBlock> SEGISAURUS_EGG = BLOCKS.register("segisaurus_egg",
            () -> new com.prehistoricreborn.block.SegisaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.TroodonEggBlock> TROODON_EGG = BLOCKS.register("troodon_egg",
            () -> new com.prehistoricreborn.block.TroodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Tropeognathus: a pliable, leathery pterosaur egg, sea-grey speckled with sand. */
    public static final DeferredBlock<com.prehistoricreborn.block.TropeognathusEggBlock> TROPEOGNATHUS_EGG = BLOCKS.register("tropeognathus_egg",
            () -> new com.prehistoricreborn.block.TropeognathusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.AlvarezsaurusEggBlock> ALVAREZSAURUS_EGG = BLOCKS.register("alvarezsaurus_egg",
            () -> new com.prehistoricreborn.block.AlvarezsaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<MicroraptorEggBlock> MICRORAPTOR_EGG = BLOCKS.register("microraptor_egg",
            () -> new MicroraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Protoceratops: a ring of soft, leathery eggs half buried in a mound of sand (they hatch fastest buried in sand). */
    public static final DeferredBlock<ProtoceratopsEggBlock> PROTOCERATOPS_EGG = BLOCKS.register("protoceratops_egg",
            () -> new ProtoceratopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.3F)
                    .sound(SoundType.SAND)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<HypsilophodonEggBlock> HYPSILOPHODON_EGG = BLOCKS.register("hypsilophodon_egg",
            () -> new HypsilophodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.OthnieliaEggBlock> OTHNIELIA_EGG = BLOCKS.register("othnielia_egg",
            () -> new com.prehistoricreborn.block.OthnieliaEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.LeptictidiumEggBlock> LEPTICTIDIUM_EGG = BLOCKS.register("leptictidium_egg",
            () -> new com.prehistoricreborn.block.LeptictidiumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.DodoEggBlock> DODO_EGG = BLOCKS.register("dodo_egg",
            () -> new com.prehistoricreborn.block.DodoEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<LeaellynasauraEggBlock> LEAELLYNASAURA_EGG = BLOCKS.register("leaellynasaura_egg",
            () -> new LeaellynasauraEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<MicroceratusEggBlock> MICROCERATUS_EGG = BLOCKS.register("microceratus_egg",
            () -> new MicroceratusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<PteranodonEggBlock> PTERANODON_EGG = BLOCKS.register("pteranodon_egg",
            () -> new PteranodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Quetzalcoatlus: a big, pliable, leathery pterosaur egg. */
    public static final DeferredBlock<QuetzalcoatlusEggBlock> QUETZALCOATLUS_EGG = BLOCKS.register("quetzalcoatlus_egg",
            () -> new QuetzalcoatlusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Two soft, leathery eggs in a scrape of grit on a cliff ledge. */
    public static final DeferredBlock<DimorphodonEggBlock> DIMORPHODON_EGG = BLOCKS.register("dimorphodon_egg",
            () -> new DimorphodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Two soft, leathery eggs in a scrape of sand by a lake shore. */
    public static final DeferredBlock<com.prehistoricreborn.block.ZhenyuanopterusEggBlock> ZHENYUANOPTERUS_EGG = BLOCKS.register("zhenyuanopterus_egg",
            () -> new com.prehistoricreborn.block.ZhenyuanopterusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Moganopterus: a pliable, leathery pterosaur egg. */
    public static final DeferredBlock<com.prehistoricreborn.block.MoganopterusEggBlock> MOGANOPTERUS_EGG = BLOCKS.register("moganopterus_egg",
            () -> new com.prehistoricreborn.block.MoganopterusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Two soft, leathery eggs in a sandy scrape on a coastal crag. */
    public static final DeferredBlock<com.prehistoricreborn.block.LudodactylusEggBlock> LUDODACTYLUS_EGG = BLOCKS.register("ludodactylus_egg",
            () -> new com.prehistoricreborn.block.LudodactylusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Two pale, leathery eggs in a scrape on a cliff ledge or a treetop platform (the Cearadactylus' colony). */
    public static final DeferredBlock<CearadactylusEggBlock> CEARADACTYLUS_EGG = BLOCKS.register("cearadactylus_egg",
            () -> new CearadactylusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<TriceratopsEggBlock> TRICERATOPS_EGG = BLOCKS.register("triceratops_egg",
            () -> new TriceratopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<StyracosaurusEggBlock> STYRACOSAURUS_EGG = BLOCKS.register("styracosaurus_egg",
            () -> new StyracosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<SinoceratopsEggBlock> SINOCERATOPS_EGG = BLOCKS.register("sinoceratops_egg",
            () -> new SinoceratopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<GallimimusEggBlock> GALLIMIMUS_EGG = BLOCKS.register("gallimimus_egg",
            () -> new GallimimusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.KairukuEggBlock> KAIRUKU_EGG = BLOCKS.register("kairuku_egg",
            () -> new com.prehistoricreborn.block.KairukuEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.OrnithomimusEggBlock> ORNITHOMIMUS_EGG = BLOCKS.register("ornithomimus_egg",
            () -> new com.prehistoricreborn.block.OrnithomimusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<PachycephalosaurusEggBlock> PACHYCEPHALOSAURUS_EGG = BLOCKS.register("pachycephalosaurus_egg",
            () -> new PachycephalosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.StygimolochEggBlock> STYGIMOLOCH_EGG = BLOCKS.register("stygimoloch_egg",
            () -> new com.prehistoricreborn.block.StygimolochEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<StegosaurusEggBlock> STEGOSAURUS_EGG = BLOCKS.register("stegosaurus_egg",
            () -> new StegosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<AnkylosaurusEggBlock> ANKYLOSAURUS_EGG = BLOCKS.register("ankylosaurus_egg",
            () -> new AnkylosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A small, round, thick-shelled ankylosaur egg: dull ochre-buff, finely speckled rust-brown (the Wessex Formation's colours). */
    public static final DeferredBlock<com.prehistoricreborn.block.VectipeltaEggBlock> VECTIPELTA_EGG = BLOCKS.register("vectipelta_egg",
            () -> new com.prehistoricreborn.block.VectipeltaEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<ParasaurolophusEggBlock> PARASAUROLOPHUS_EGG = BLOCKS.register("parasaurolophus_egg",
            () -> new ParasaurolophusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.IguanodonEggBlock> IGUANODON_EGG = BLOCKS.register("iguanodon_egg",
            () -> new com.prehistoricreborn.block.IguanodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A round hadrosaur egg, stone-grey blotched rusty brown (the lambeosaurine nesting grounds of Alberta). */
    public static final DeferredBlock<CorythosaurusEggBlock> CORYTHOSAURUS_EGG = BLOCKS.register("corythosaurus_egg",
            () -> new CorythosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, round, pebbly hadrosaur egg, olive-grey speckled dark brown (the nesting grounds of Alberta and Montana). */
    public static final DeferredBlock<EdmontosaurusEggBlock> EDMONTOSAURUS_EGG = BLOCKS.register("edmontosaurus_egg",
            () -> new EdmontosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** An oval hadrosaur egg the size of an ostrich's, one end a little pointed: pale grey-buff, finely pitted (Egg Mountain). */
    public static final DeferredBlock<com.prehistoricreborn.block.MaiasauraEggBlock> MAIASAURA_EGG = BLOCKS.register("maiasaura_egg",
            () -> new com.prehistoricreborn.block.MaiasauraEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** The Deinotherium's embryo pod (a mammal: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<com.prehistoricreborn.block.DeinotheriumEggBlock> DEINOTHERIUM_EGG = BLOCKS.register("deinotherium_egg",
            () -> new com.prehistoricreborn.block.DeinotheriumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** A round, chalky ceratopsian egg: warm cream, blotched rust-brown. */
    public static final DeferredBlock<com.prehistoricreborn.block.ChasmosaurusEggBlock> CHASMOSAURUS_EGG = BLOCKS.register("chasmosaurus_egg",
            () -> new com.prehistoricreborn.block.ChasmosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** The Elasmotherium EMBRYO POD (a mammal: the lab grows the calf in an egg-shaped artificial womb, like the Smilodon's). */
    public static final DeferredBlock<com.prehistoricreborn.block.ElasmotheriumEggBlock> ELASMOTHERIUM_EGG = BLOCKS.register("elasmotherium_egg",
            () -> new com.prehistoricreborn.block.ElasmotheriumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** The Arsinoitherium EMBRYO POD (a mammal, as the Smilodon's): frosted glass, murky mangrove-green fluid, the grey calf curled inside. */
    public static final DeferredBlock<com.prehistoricreborn.block.ArsinoitheriumEggBlock> ARSINOITHERIUM_EGG = BLOCKS.register("arsinoitherium_egg",
            () -> new com.prehistoricreborn.block.ArsinoitheriumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** The Megatherium's embryo pod (a mammal: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<com.prehistoricreborn.block.MegatheriumEggBlock> MEGATHERIUM_EGG = BLOCKS.register("megatherium_egg",
            () -> new com.prehistoricreborn.block.MegatheriumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** A big round hadrosaur egg, pale buff with dark brown streaks (the Lambeosaurus' nesting grounds along the coast). */
    public static final DeferredBlock<LambeosaurusEggBlock> LAMBEOSAURUS_EGG = BLOCKS.register("lambeosaurus_egg",
            () -> new LambeosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, round, rough-shelled sauropod egg (a football's size, as the fossil clutches). */
    public static final DeferredBlock<BrachiosaurusEggBlock> BRACHIOSAURUS_EGG = BLOCKS.register("brachiosaurus_egg",
            () -> new BrachiosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A round, rough-shelled sauropod egg, pale grey-green dappled brown - laid in a clutch at the forest edge. */
    public static final DeferredBlock<DiplodocusEggBlock> DIPLODOCUS_EGG = BLOCKS.register("diplodocus_egg",
            () -> new DiplodocusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, round lab-grown sauropod egg, its thick shell knobbed with little bony bumps (the Ankylodocus). */
    public static final DeferredBlock<AnkylodocusEggBlock> ANKYLODOCUS_EGG = BLOCKS.register("ankylodocus_egg",
            () -> new AnkylodocusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .strength(0.6F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A round sauropod egg, pale sandy cream speckled rust-brown - laid among the bamboo. */
    public static final DeferredBlock<MamenchisaurusEggBlock> MAMENCHISAURUS_EGG = BLOCKS.register("mamenchisaurus_egg",
            () -> new MamenchisaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, round sauropod egg, grey-white blotched with slate (laid in long lines as the mother walks, like the fossil trails). */
    public static final DeferredBlock<ApatosaurusEggBlock> APATOSAURUS_EGG = BLOCKS.register("apatosaurus_egg",
            () -> new ApatosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.BrontosaurusEggBlock> BRONTOSAURUS_EGG = BLOCKS.register("brontosaurus_egg",
            () -> new com.prehistoricreborn.block.BrontosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A small, round sauropod egg, sandy white flecked with rust (laid in a nest by the river). */
    public static final DeferredBlock<NigersaurusEggBlock> NIGERSAURUS_EGG = BLOCKS.register("nigersaurus_egg",
            () -> new NigersaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, round sauropod egg, chalky buff-white speckled with brown (the commonest sauropod's eggs of the Morrison). */
    public static final DeferredBlock<CamarasaurusEggBlock> CAMARASAURUS_EGG = BLOCKS.register("camarasaurus_egg",
            () -> new CamarasaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A round titanosaur egg the size of a grapefruit, rough grey-white and soil-stained (buried in warm ground). */
    public static final DeferredBlock<DreadnoughtusEggBlock> DREADNOUGHTUS_EGG = BLOCKS.register("dreadnoughtus_egg",
            () -> new DreadnoughtusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big round titanosaur egg, chalky cream-grey, pitted and earth-stained (laid in a scraped pit under the trees). */
    public static final DeferredBlock<com.prehistoricreborn.block.PatagotitanEggBlock> PATAGOTITAN_EGG = BLOCKS.register("patagotitan_egg",
            () -> new com.prehistoricreborn.block.PatagotitanEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, hard-shelled, oblong white egg stained with the mud and rotting plants of the nest mound (a crocodilian's). */
    public static final DeferredBlock<com.prehistoricreborn.block.DeinosuchusEggBlock> DEINOSUCHUS_EGG = BLOCKS.register("deinosuchus_egg",
            () -> new com.prehistoricreborn.block.DeinosuchusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** The Postosuchus' egg: a leathery, oblong shell, dull ochre blotched with brown (a croc-line archosaur's). */
    public static final DeferredBlock<com.prehistoricreborn.block.PostosuchusEggBlock> POSTOSUCHUS_EGG = BLOCKS.register("postosuchus_egg",
            () -> new com.prehistoricreborn.block.PostosuchusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A leathery, rust-red egg mottled darker (the Permian red beds). */
    public static final DeferredBlock<com.prehistoricreborn.block.DimetrodonEggBlock> DIMETRODON_EGG = BLOCKS.register("dimetrodon_egg",
            () -> new com.prehistoricreborn.block.DimetrodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** Beelzebufo spawn: a low clutch of big jelly-coated frog eggs, laid in the water (waterlogged, like the swimmers' eggs). */
    public static final DeferredBlock<com.prehistoricreborn.block.BeelzebufoEggBlock> BEELZEBUFO_EGG = BLOCKS.register("beelzebufo_egg",
            () -> new com.prehistoricreborn.block.BeelzebufoEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.3F)
                    .sound(SoundType.SLIME_BLOCK)
                    .randomTicks()
                    .noOcclusion()));

    /** A medium, elongate egg, pale buff speckled brown (Chilesaurus: a herd animal of southern Chile). */
    public static final DeferredBlock<com.prehistoricreborn.block.ChilesaurusEggBlock> CHILESAURUS_EGG = BLOCKS.register("chilesaurus_egg",
            () -> new com.prehistoricreborn.block.ChilesaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.4F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A small, oval, chalky off-white egg, hen-sized (Mussaurus: the communal nesting ground of Laguna Colorada). */
    public static final DeferredBlock<com.prehistoricreborn.block.MussaurusEggBlock> MUSSAURUS_EGG = BLOCKS.register("mussaurus_egg",
            () -> new com.prehistoricreborn.block.MussaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A big, rounded, thick-shelled egg (the therizinosaur nesting colony of Javkhlant, Mongolia). */
    public static final DeferredBlock<TherizinosaurusEggBlock> THERIZINOSAURUS_EGG = BLOCKS.register("therizinosaurus_egg",
            () -> new TherizinosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** A soft, leathery egg that can lie under water (waterloggable): the lab's Mosasaurus hatches in the water. */
    public static final DeferredBlock<MosasaurusEggBlock> MOSASAURUS_EGG = BLOCKS.register("mosasaurus_egg",
            () -> new MosasaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.FROGSPAWN)
                    .randomTicks()
                    .noOcclusion()));

    /** A clutch of fish eggs that lies on the bottom under water (waterloggable): the Dunkleosteus' fry hatch into the water. */
    public static final DeferredBlock<DunkleosteusEggBlock> DUNKLEOSTEUS_EGG = BLOCKS.register("dunkleosteus_egg",
            () -> new DunkleosteusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.5F)
                    .sound(SoundType.FROGSPAWN)
                    .randomTicks()
                    .noOcclusion()));

    /** A soft, leathery egg that can lie under water (waterloggable): the lab's Livyatan calf hatches in the water. */
    public static final DeferredBlock<com.prehistoricreborn.block.LivyatanEggBlock> LIVYATAN_EGG = BLOCKS.register("livyatan_egg",
            () -> new com.prehistoricreborn.block.LivyatanEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** A clutch in a twig nest: no collision, so a parent can stand in it to brood. */
    public static final DeferredBlock<OviraptorEggBlock> OVIRAPTOR_EGG = BLOCKS.register("oviraptor_egg",
            () -> new OviraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.GRASS)
                    .randomTicks()
                    .noOcclusion()
                    .noCollission()));

    public static final DeferredBlock<MutadonEggBlock> MUTADON_EGG = BLOCKS.register("mutadon_egg",
            () -> new MutadonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.SpinoraptorEggBlock> SPINORAPTOR_EGG = BLOCKS.register("spinoraptor_egg",
            () -> new com.prehistoricreborn.block.SpinoraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.AchillobatorEggBlock> ACHILLOBATOR_EGG = BLOCKS.register("achillobator_egg",
            () -> new com.prehistoricreborn.block.AchillobatorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.UtahraptorEggBlock> UTAHRAPTOR_EGG = BLOCKS.register("utahraptor_egg",
            () -> new com.prehistoricreborn.block.UtahraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.TitanisEggBlock> TITANIS_EGG = BLOCKS.register("titanis_egg",
            () -> new com.prehistoricreborn.block.TitanisEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredBlock<com.prehistoricreborn.block.GuanlongEggBlock> GUANLONG_EGG = BLOCKS.register("guanlong_egg",
            () -> new com.prehistoricreborn.block.GuanlongEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    /** The Paraceratherium's embryo pod (a mammal: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<com.prehistoricreborn.block.ParaceratheriumEggBlock> PARACERATHERIUM_EGG = BLOCKS.register("paraceratherium_egg",
            () -> new com.prehistoricreborn.block.ParaceratheriumEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .randomTicks()
                    .noOcclusion()));

    /** The genetics-lab machines (one block class; behaviour per com.prehistoricreborn.lab.MachineKind). */
    public static final java.util.Map<com.prehistoricreborn.lab.MachineKind, DeferredBlock<com.prehistoricreborn.lab.LabMachineBlock>> LAB_MACHINES = new java.util.EnumMap<>(com.prehistoricreborn.lab.MachineKind.class);

    static {
        for (com.prehistoricreborn.lab.MachineKind kind : com.prehistoricreborn.lab.MachineKind.values()) {
            boolean glows = kind == com.prehistoricreborn.lab.MachineKind.INCUBATOR;
            LAB_MACHINES.put(kind, BLOCKS.register(kind.id(), () -> new com.prehistoricreborn.lab.LabMachineBlock(kind, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .lightLevel(state -> glows && state.getValue(com.prehistoricreborn.lab.LabMachineBlock.ACTIVE) ? 5 : 0))));
        }
    }

    public static com.prehistoricreborn.lab.LabMachineBlock[] labMachineBlocks() {
        return LAB_MACHINES.values().stream().map(DeferredBlock::get).toArray(com.prehistoricreborn.lab.LabMachineBlock[]::new);
    }

    // >>> new-species:blocks (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
    public static final DeferredBlock<com.prehistoricreborn.block.AbelisaurusEggBlock> ABELISAURUS_EGG = BLOCKS.register("abelisaurus_egg",
            () -> new com.prehistoricreborn.block.AbelisaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.AlamosaurusEggBlock> ALAMOSAURUS_EGG = BLOCKS.register("alamosaurus_egg",
            () -> new com.prehistoricreborn.block.AlamosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.AmargasaurusEggBlock> AMARGASAURUS_EGG = BLOCKS.register("amargasaurus_egg",
            () -> new com.prehistoricreborn.block.AmargasaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.AquilopsEggBlock> AQUILOPS_EGG = BLOCKS.register("aquilops_egg",
            () -> new com.prehistoricreborn.block.AquilopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.AtrociraptorEggBlock> ATROCIRAPTOR_EGG = BLOCKS.register("atrociraptor_egg",
            () -> new com.prehistoricreborn.block.AtrociraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.BecklespinaxEggBlock> BECKLESPINAX_EGG = BLOCKS.register("becklespinax_egg",
            () -> new com.prehistoricreborn.block.BecklespinaxEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.ElaphrosaurusEggBlock> ELAPHROSAURUS_EGG = BLOCKS.register("elaphrosaurus_egg",
            () -> new com.prehistoricreborn.block.ElaphrosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.IchthyosaurusEggBlock> ICHTHYOSAURUS_EGG = BLOCKS.register("ichthyosaurus_egg",
            () -> new com.prehistoricreborn.block.IchthyosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.KentrosaurusEggBlock> KENTROSAURUS_EGG = BLOCKS.register("kentrosaurus_egg",
            () -> new com.prehistoricreborn.block.KentrosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.MegalosaurusEggBlock> MEGALOSAURUS_EGG = BLOCKS.register("megalosaurus_egg",
            () -> new com.prehistoricreborn.block.MegalosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.MonolophosaurusEggBlock> MONOLOPHOSAURUS_EGG = BLOCKS.register("monolophosaurus_egg",
            () -> new com.prehistoricreborn.block.MonolophosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_CYAN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.MorosEggBlock> MOROS_EGG = BLOCKS.register("moros_egg",
            () -> new com.prehistoricreborn.block.MorosEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.NasutoceratopsEggBlock> NASUTOCERATOPS_EGG = BLOCKS.register("nasutoceratops_egg",
            () -> new com.prehistoricreborn.block.NasutoceratopsEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PINK)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.OuranosaurusEggBlock> OURANOSAURUS_EGG = BLOCKS.register("ouranosaurus_egg",
            () -> new com.prehistoricreborn.block.OuranosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.PachyrhinosaurusEggBlock> PACHYRHINOSAURUS_EGG = BLOCKS.register("pachyrhinosaurus_egg",
            () -> new com.prehistoricreborn.block.PachyrhinosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.PlateosaurusEggBlock> PLATEOSAURUS_EGG = BLOCKS.register("plateosaurus_egg",
            () -> new com.prehistoricreborn.block.PlateosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.PlesiosaurusEggBlock> PLESIOSAURUS_EGG = BLOCKS.register("plesiosaurus_egg",
            () -> new com.prehistoricreborn.block.PlesiosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.PterodactylusEggBlock> PTERODACTYLUS_EGG = BLOCKS.register("pterodactylus_egg",
            () -> new com.prehistoricreborn.block.PterodactylusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.PyroraptorEggBlock> PYRORAPTOR_EGG = BLOCKS.register("pyroraptor_egg",
            () -> new com.prehistoricreborn.block.PyroraptorEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PINK)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.ShunosaurusEggBlock> SHUNOSAURUS_EGG = BLOCKS.register("shunosaurus_egg",
            () -> new com.prehistoricreborn.block.ShunosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_GREEN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.StenonychosaurusEggBlock> STENONYCHOSAURUS_EGG = BLOCKS.register("stenonychosaurus_egg",
            () -> new com.prehistoricreborn.block.StenonychosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.TitanosaurusEggBlock> TITANOSAURUS_EGG = BLOCKS.register("titanosaurus_egg",
            () -> new com.prehistoricreborn.block.TitanosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.TorosaurusEggBlock> TOROSAURUS_EGG = BLOCKS.register("torosaurus_egg",
            () -> new com.prehistoricreborn.block.TorosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.HeterodontosaurusEggBlock> HETERODONTOSAURUS_EGG = BLOCKS.register("heterodontosaurus_egg",
            () -> new com.prehistoricreborn.block.HeterodontosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.LesothosaurusEggBlock> LESOTHOSAURUS_EGG = BLOCKS.register("lesothosaurus_egg",
            () -> new com.prehistoricreborn.block.LesothosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.LiopleurodonEggBlock> LIOPLEURODON_EGG = BLOCKS.register("liopleurodon_egg",
            () -> new com.prehistoricreborn.block.LiopleurodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.LystrosaurusEggBlock> LYSTROSAURUS_EGG = BLOCKS.register("lystrosaurus_egg",
            () -> new com.prehistoricreborn.block.LystrosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PINK)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    public static final DeferredBlock<com.prehistoricreborn.block.NothosaurusEggBlock> NOTHOSAURUS_EGG = BLOCKS.register("nothosaurus_egg",
            () -> new com.prehistoricreborn.block.NothosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));
    // <<< new-species:blocks
    private ModBlocks() {}
}
