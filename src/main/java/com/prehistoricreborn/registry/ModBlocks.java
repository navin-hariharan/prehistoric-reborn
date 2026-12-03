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
import com.prehistoricreborn.block.PteranodonEggBlock;
import com.prehistoricreborn.block.QuetzalcoatlusEggBlock;
import com.prehistoricreborn.block.DimorphodonEggBlock;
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
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    public static final DeferredBlock<SpinosaurusEggBlock> SPINOSAURUS_EGG = BLOCKS.register("spinosaurus_egg",
            () -> new SpinosaurusEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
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

    /** The Smilodon's embryo pod (a mammal: the lab's artificial womb - it "hatches" like an egg). */
    public static final DeferredBlock<SmilodonEggBlock> SMILODON_EGG = BLOCKS.register("smilodon_egg",
            () -> new SmilodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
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

    public static final DeferredBlock<PachycephalosaurusEggBlock> PACHYCEPHALOSAURUS_EGG = BLOCKS.register("pachycephalosaurus_egg",
            () -> new PachycephalosaurusEggBlock(BlockBehaviour.Properties.of()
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

    public static final DeferredBlock<ParasaurolophusEggBlock> PARASAUROLOPHUS_EGG = BLOCKS.register("parasaurolophus_egg",
            () -> new ParasaurolophusEggBlock(BlockBehaviour.Properties.of()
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

    /** A leathery, rust-red egg mottled darker (the Permian red beds). */
    public static final DeferredBlock<com.prehistoricreborn.block.DimetrodonEggBlock> DIMETRODON_EGG = BLOCKS.register("dimetrodon_egg",
            () -> new com.prehistoricreborn.block.DimetrodonEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_RED)
                    .strength(0.5F)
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

    private ModBlocks() {}
}
