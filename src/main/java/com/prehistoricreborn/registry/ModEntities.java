package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.TyrannosaurusRex;
import com.prehistoricreborn.entity.ScorpiosQuill;
import com.prehistoricreborn.entity.ScorpiosRex;
import com.prehistoricreborn.entity.DistortusRex;
import com.prehistoricreborn.entity.RaphusRex;
import com.prehistoricreborn.entity.VastatosaurusRex;
import com.prehistoricreborn.entity.Dilophosaurus;
import com.prehistoricreborn.entity.Velociraptor;
import com.prehistoricreborn.entity.Baryonyx;
import com.prehistoricreborn.entity.Giganotosaurus;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.entity.Carnotaurus;
import com.prehistoricreborn.entity.Allosaurus;
import com.prehistoricreborn.entity.Ceratosaurus;
import com.prehistoricreborn.entity.Herrerasaurus;
import com.prehistoricreborn.entity.Smilodon;
import com.prehistoricreborn.entity.Suchomimus;
import com.prehistoricreborn.entity.Compsognathus;
import com.prehistoricreborn.entity.Microceratus;
import com.prehistoricreborn.entity.Microraptor;
import com.prehistoricreborn.entity.Protoceratops;
import com.prehistoricreborn.entity.Hypsilophodon;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.Triceratops;
import com.prehistoricreborn.entity.Styracosaurus;
import com.prehistoricreborn.entity.Sinoceratops;
import com.prehistoricreborn.entity.Gallimimus;
import com.prehistoricreborn.entity.Pachycephalosaurus;
import com.prehistoricreborn.entity.Stegosaurus;
import com.prehistoricreborn.entity.Ankylosaurus;
import com.prehistoricreborn.entity.Parasaurolophus;
import com.prehistoricreborn.entity.Corythosaurus;
import com.prehistoricreborn.entity.Edmontosaurus;
import com.prehistoricreborn.entity.Lambeosaurus;
import com.prehistoricreborn.entity.Mosasaurus;
import com.prehistoricreborn.entity.Brachiosaurus;
import com.prehistoricreborn.entity.Diplodocus;
import com.prehistoricreborn.entity.Ankylodocus;
import com.prehistoricreborn.entity.Mamenchisaurus;
import com.prehistoricreborn.entity.Apatosaurus;
import com.prehistoricreborn.entity.Camarasaurus;
import com.prehistoricreborn.entity.Nigersaurus;
import com.prehistoricreborn.entity.Dreadnoughtus;
import com.prehistoricreborn.entity.Therizinosaurus;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.entity.Mutadon;
import com.prehistoricreborn.entity.Oviraptor;
import com.prehistoricreborn.entity.VenomSpit;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, PrehistoricReborn.MODID);

    /**
     * Hitbox covers the torso (2.6 x 5.0 blocks); the rendered animal is ~6.5 blocks tall to the spike tips and
     * ~16 blocks from snout to tail. Attacks use their own reach arcs (IndominusRex#inArc) to match the model.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<IndominusRex>> INDOMINUS_REX =
            ENTITY_TYPES.register("indominus_rex", () -> EntityType.Builder.of(IndominusRex::new, MobCategory.CREATURE)
                    .sized(2.6F, 5.0F)
                    .eyeHeight(4.5F)
                    .clientTrackingRange(12)
                    .build("indominus_rex"));

    /** A bit smaller than the Indominus (4.5 blocks tall) but just as broad; ~14.5 blocks from snout to tail. */
    public static final DeferredHolder<EntityType<?>, EntityType<TyrannosaurusRex>> TYRANNOSAURUS_REX =
            ENTITY_TYPES.register("tyrannosaurus_rex", () -> EntityType.Builder.of(TyrannosaurusRex::new, MobCategory.CREATURE)
                    .sized(2.6F, 4.5F)
                    .eyeHeight(3.9F)
                    .clientTrackingRange(12)
                    .build("tyrannosaurus_rex"));

    /** Smaller and leaner than the Indominus: about 3.1 blocks tall, ~11 blocks from snout to tail tip. */
    public static final DeferredHolder<EntityType<?>, EntityType<ScorpiosRex>> SCORPIOS_REX =
            ENTITY_TYPES.register("scorpios_rex", () -> EntityType.Builder.of(ScorpiosRex::new, MobCategory.CREATURE)
                    .sized(1.6F, 3.1F)
                    .eyeHeight(2.8F)
                    .clientTrackingRange(10)
                    .build("scorpios_rex"));

    /** The biggest: about 6 blocks tall at the hump, very broad, ~17 blocks from snout to tail. */
    public static final DeferredHolder<EntityType<?>, EntityType<DistortusRex>> DISTORTUS_REX =
            ENTITY_TYPES.register("distortus_rex", () -> EntityType.Builder.of(DistortusRex::new, MobCategory.CREATURE)
                    .sized(3.2F, 6.0F)
                    .eyeHeight(4.8F)
                    .clientTrackingRange(14)
                    .build("distortus_rex"));

    /**
     * The DodoRex: the T. rex's frame (~4.5 blocks to the back) with a dodo's head and beak, ~15 blocks from the tip of its
     * hook to the tail (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<RaphusRex>> RAPHUS_REX =
            ENTITY_TYPES.register("raphus_rex", () -> EntityType.Builder.of(RaphusRex::new, MobCategory.CREATURE)
                    .sized(2.6F, 4.5F)
                    .eyeHeight(3.9F)
                    .clientTrackingRange(12)
                    .build("raphus_rex"));

    /** Bigger than the T. rex: about 5.5 blocks to the top of the head, ~17 blocks from snout to tail tip. */
    public static final DeferredHolder<EntityType<?>, EntityType<VastatosaurusRex>> VASTATOSAURUS_REX =
            ENTITY_TYPES.register("vastatosaurus_rex", () -> EntityType.Builder.of(VastatosaurusRex::new, MobCategory.CREATURE)
                    .sized(2.8F, 4.9F)
                    .eyeHeight(4.4F)
                    .clientTrackingRange(12)
                    .build("vastatosaurus_rex"));

    /**
     * Lean and long-limbed: hips ~1.6 blocks up, ~6.5 blocks from snout to tail tip. The hitbox (torso) is under a block
     * wide and under two tall so it fits through a doorway (the head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Indoraptor>> INDORAPTOR =
            ENTITY_TYPES.register("indoraptor", () -> EntityType.Builder.of(Indoraptor::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.9F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build("indoraptor"));

    /** Venom quill flicked from the Scorpios' tail. */
    public static final DeferredHolder<EntityType<?>, EntityType<ScorpiosQuill>> SCORPIOS_QUILL =
            ENTITY_TYPES.register("scorpios_quill", () -> EntityType.Builder.<ScorpiosQuill>of(ScorpiosQuill::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("scorpios_quill"));

    /** Slender and light: hips ~1.2 blocks up, ~5 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Dilophosaurus>> DILOPHOSAURUS =
            ENTITY_TYPES.register("dilophosaurus", () -> EntityType.Builder.of(Dilophosaurus::new, MobCategory.CREATURE)
                    .sized(0.8F, 1.5F)
                    .eyeHeight(1.35F)
                    .clientTrackingRange(10)
                    .build("dilophosaurus"));

    /** The agile pack hunter: hips ~1.2 blocks up, ~4.5 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Velociraptor>> VELOCIRAPTOR =
            ENTITY_TYPES.register("velociraptor", () -> EntityType.Builder.of(Velociraptor::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.4F)
                    .eyeHeight(1.25F)
                    .clientTrackingRange(10)
                    .build("velociraptor"));

    /**
     * The fish-eating spinosaurid: hips ~2.4 blocks up, ~3.4 to the top of the back, ~11 blocks from snout to tail tip
     * (the long head and neck and the tail have their own hitboxes). Smaller and leaner than the T. rex.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Baryonyx>> BARYONYX =
            ENTITY_TYPES.register("baryonyx", () -> EntityType.Builder.of(Baryonyx::new, MobCategory.CREATURE)
                    .sized(1.7F, 3.2F)
                    .eyeHeight(2.9F)
                    .clientTrackingRange(12)
                    .build("baryonyx"));

    /** The biggest land carnivore: about 6 blocks to the top of the head, ~18 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Giganotosaurus>> GIGANOTOSAURUS =
            ENTITY_TYPES.register("giganotosaurus", () -> EntityType.Builder.of(Giganotosaurus::new, MobCategory.CREATURE)
                    .sized(2.7F, 5.0F)
                    .eyeHeight(4.6F)
                    .clientTrackingRange(12)
                    .build("giganotosaurus"));

    /** The horned "meat-eating bull": hips ~2 blocks up, ~10 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Carnotaurus>> CARNOTAURUS =
            ENTITY_TYPES.register("carnotaurus", () -> EntityType.Builder.of(Carnotaurus::new, MobCategory.CREATURE)
                    .sized(1.6F, 3.0F)
                    .eyeHeight(2.8F)
                    .clientTrackingRange(10)
                    .build("carnotaurus"));

    /** The Jurassic's apex hunter: hips ~2.2 blocks up, ~11 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Allosaurus>> ALLOSAURUS =
            ENTITY_TYPES.register("allosaurus", () -> EntityType.Builder.of(Allosaurus::new, MobCategory.CREATURE)
                    .sized(1.8F, 3.4F)
                    .eyeHeight(3.1F)
                    .clientTrackingRange(10)
                    .build("allosaurus"));

    /** The horned river hunter: hips ~1.9 blocks up, ~9 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Ceratosaurus>> CERATOSAURUS =
            ENTITY_TYPES.register("ceratosaurus", () -> EntityType.Builder.of(Ceratosaurus::new, MobCategory.CREATURE)
                    .sized(1.5F, 2.9F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("ceratosaurus"));

    /** The Triassic ambusher: hips ~1.4 blocks up, ~7 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Herrerasaurus>> HERRERASAURUS =
            ENTITY_TYPES.register("herrerasaurus", () -> EntityType.Builder.of(Herrerasaurus::new, MobCategory.CREATURE)
                    .sized(1.1F, 2.0F)
                    .eyeHeight(1.85F)
                    .clientTrackingRange(10)
                    .build("herrerasaurus"));

    /** The sabre-toothed cat (a mammal): ~1.15 blocks at the shoulder, ~2.9 from nose to tail tip (head and neck have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Smilodon>> SMILODON =
            ENTITY_TYPES.register("smilodon", () -> EntityType.Builder.of(Smilodon::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.5F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(10)
                    .build("smilodon"));

    /** The "crocodile mimic": hips ~2.7 blocks up, ~12 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Suchomimus>> SUCHOMIMUS =
            ENTITY_TYPES.register("suchomimus", () -> EntityType.Builder.of(Suchomimus::new, MobCategory.CREATURE)
                    .sized(1.9F, 3.5F)
                    .eyeHeight(3.2F)
                    .clientTrackingRange(12)
                    .build("suchomimus"));

    /** The "compy": chicken-sized - hips ~0.3 blocks up, about a metre (1.2 blocks) from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Compsognathus>> COMPSOGNATHUS =
            ENTITY_TYPES.register("compsognathus", () -> EntityType.Builder.of(Compsognathus::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.5F)
                    .eyeHeight(0.45F)
                    .clientTrackingRange(8)
                    .build("compsognathus"));

    /** Microraptor: crow-sized - hips ~0.19 blocks up, ~0.8 blocks from snout to tail tip; four feathered wings (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Microraptor>> MICRORAPTOR =
            ENTITY_TYPES.register("microraptor", () -> EntityType.Builder.of(Microraptor::new, MobCategory.CREATURE)
                    .sized(0.3F, 0.4F)
                    .eyeHeight(0.36F)
                    .clientTrackingRange(8)
                    .build("microraptor"));

    /** Protoceratops: sheep-sized - hips ~0.55 blocks up, ~2 blocks from beak to tail tip, the frill's top ~0.95 blocks up (head and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Protoceratops>> PROTOCERATOPS =
            ENTITY_TYPES.register("protoceratops", () -> EntityType.Builder.of(Protoceratops::new, MobCategory.CREATURE)
                    .sized(0.8F, 0.9F)
                    .eyeHeight(0.7F)
                    .clientTrackingRange(10)
                    .build("protoceratops"));

    /** Hypsilophodon: a small, fast plant-eater - hips ~0.53 blocks up, ~1.85 blocks from beak to tail tip (the head, neck
     *  and tail have their own hitboxes). A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<Hypsilophodon>> HYPSILOPHODON =
            ENTITY_TYPES.register("hypsilophodon", () -> EntityType.Builder.of(Hypsilophodon::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.85F)
                    .eyeHeight(0.78F)
                    .clientTrackingRange(8)
                    .build("hypsilophodon"));

    /** Microceratus: the tiniest ceratopsian - about 60 cm (0.6 blocks) from beak to tail tip, hips ~0.2 blocks up (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Microceratus>> MICROCERATUS =
            ENTITY_TYPES.register("microceratus", () -> EntityType.Builder.of(Microceratus::new, MobCategory.CREATURE)
                    .sized(0.3F, 0.32F)
                    .eyeHeight(0.27F)
                    .clientTrackingRange(8)
                    .build("microceratus"));

    /** The crested pterosaur: ~1 block at the hips on all fours, ~7 blocks of wingspan (a female ~6); the beak and neck
     *  have their own hitboxes. The one flying mount. */
    public static final DeferredHolder<EntityType<?>, EntityType<Pteranodon>> PTERANODON =
            ENTITY_TYPES.register("pteranodon", () -> EntityType.Builder.of(Pteranodon::new, MobCategory.CREATURE)
                    .sized(1.2F, 1.5F)
                    .eyeHeight(1.35F)
                    .clientTrackingRange(12)
                    .build("pteranodon"));

    /** The giant azhdarchid: ~1.7 blocks at the hips on all fours, ~5.2 blocks to the top of the crest (as tall as a
     *  giraffe), ~10.5 blocks of wingspan (a female ~90 %); the long neck and the huge head have their own hitboxes.
     *  Not tameable, not a mount. */
    public static final DeferredHolder<EntityType<?>, EntityType<Quetzalcoatlus>> QUETZALCOATLUS =
            ENTITY_TYPES.register("quetzalcoatlus", () -> EntityType.Builder.of(Quetzalcoatlus::new, MobCategory.CREATURE)
                    .sized(1.6F, 2.6F)
                    .eyeHeight(2.4F)
                    .clientTrackingRange(16)
                    .build("quetzalcoatlus"));

    /** The little toothed pterosaur: ~0.2 blocks at the hips on all fours, ~1.5 blocks of wingspan, ~1.1 from snout to
     *  tail vane (the big head and the long tail have their own hitboxes). Not tameable. */
    public static final DeferredHolder<EntityType<?>, EntityType<Dimorphodon>> DIMORPHODON =
            ENTITY_TYPES.register("dimorphodon", () -> EntityType.Builder.of(Dimorphodon::new, MobCategory.CREATURE)
                    .sized(0.4F, 0.45F)
                    .eyeHeight(0.38F)
                    .clientTrackingRange(8)
                    .build("dimorphodon"));

    /** The three-horned herbivore: ~3.5 blocks to the top of the back, ~10.5 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Triceratops>> TRICERATOPS =
            ENTITY_TYPES.register("triceratops", () -> EntityType.Builder.of(Triceratops::new, MobCategory.CREATURE)
                    .sized(2.6F, 3.4F)
                    .eyeHeight(2.2F)
                    .clientTrackingRange(10)
                    .build("triceratops"));

    /** The spiked ceratopsian, two thirds of a Triceratops: ~2.1 blocks to the top of the hips, ~2.6 to the frill spikes,
     *  ~6.8 blocks from the beak to the tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Styracosaurus>> STYRACOSAURUS =
            ENTITY_TYPES.register("styracosaurus", () -> EntityType.Builder.of(Styracosaurus::new, MobCategory.CREATURE)
                    .sized(1.8F, 2.4F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(10)
                    .build("styracosaurus"));

    /** The crowned ceratopsian, between a Styracosaurus and a Triceratops: ~2.5 blocks to the top of the hips, ~3.2 to the
     *  crown of hornlets, ~8.2 blocks from the beak to the tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Sinoceratops>> SINOCERATOPS =
            ENTITY_TYPES.register("sinoceratops", () -> EntityType.Builder.of(Sinoceratops::new, MobCategory.CREATURE)
                    .sized(2.15F, 2.9F)
                    .eyeHeight(1.8F)
                    .clientTrackingRange(10)
                    .build("sinoceratops"));

    /** The ostrich dinosaur: hips ~1.7 blocks up, the head ~3.3 blocks up, ~6.7 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Gallimimus>> GALLIMIMUS =
            ENTITY_TYPES.register("gallimimus", () -> EntityType.Builder.of(Gallimimus::new, MobCategory.CREATURE)
                    .sized(1.0F, 2.4F)
                    .eyeHeight(2.2F)
                    .clientTrackingRange(10)
                    .build("gallimimus"));

    /** The dome-head: hips ~1.4 blocks up, the top of the dome ~2.2 blocks up, ~4.8 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Pachycephalosaurus>> PACHYCEPHALOSAURUS =
            ENTITY_TYPES.register("pachycephalosaurus", () -> EntityType.Builder.of(Pachycephalosaurus::new, MobCategory.CREATURE)
                    // as narrow as its trunk (~0.6 blocks; the head, neck and tail have their own part boxes) and under 2
                    // high: it fits through a doorway, past an open door or through a gap in a fence - after you
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build("pachycephalosaurus"));

    /** The plated herbivore: ~3.6 blocks to the top of the hips, ~4.5 to the tips of the biggest plates, ~10 blocks from
     *  the beak to the thagomizer (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Stegosaurus>> STEGOSAURUS =
            ENTITY_TYPES.register("stegosaurus", () -> EntityType.Builder.of(Stegosaurus::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.6F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(10)
                    .build("stegosaurus"));

    /** The armoured herbivore: very wide and low - ~1.8 blocks to the top of the back, ~2.3 wide with its flank spikes,
     *  ~7.5 blocks from the beak to the tail club (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Ankylosaurus>> ANKYLOSAURUS =
            ENTITY_TYPES.register("ankylosaurus", () -> EntityType.Builder.of(Ankylosaurus::new, MobCategory.CREATURE)
                    .sized(2.3F, 1.8F)
                    .eyeHeight(0.9F)
                    .clientTrackingRange(10)
                    .build("ankylosaurus"));

    /** The crested duck-bill: ~2.65 blocks at the hip, ~11 blocks from bill to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Parasaurolophus>> PARASAUROLOPHUS =
            ENTITY_TYPES.register("parasaurolophus", () -> EntityType.Builder.of(Parasaurolophus::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.5F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("parasaurolophus"));

    /** The helmet-crested duck-bill: ~2.6 blocks at the hip, ~10 blocks from bill to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Corythosaurus>> CORYTHOSAURUS =
            ENTITY_TYPES.register("corythosaurus", () -> EntityType.Builder.of(Corythosaurus::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.4F)
                    .eyeHeight(2.55F)
                    .clientTrackingRange(10)
                    .build("corythosaurus"));

    /** The big crestless duck-bill: ~3.2 blocks at the hip, ~14 blocks from bill to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Edmontosaurus>> EDMONTOSAURUS =
            ENTITY_TYPES.register("edmontosaurus", () -> EntityType.Builder.of(Edmontosaurus::new, MobCategory.CREATURE)
                    .sized(2.6F, 4.0F)
                    .eyeHeight(3.05F)
                    .clientTrackingRange(10)
                    .build("edmontosaurus"));

    /** The hatchet-crested duck-bill, the biggest of them: ~2.9 blocks at the hip, ~11 blocks from bill to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Lambeosaurus>> LAMBEOSAURUS =
            ENTITY_TYPES.register("lambeosaurus", () -> EntityType.Builder.of(Lambeosaurus::new, MobCategory.CREATURE)
                    .sized(2.45F, 3.75F)
                    .eyeHeight(2.85F)
                    .clientTrackingRange(10)
                    .build("lambeosaurus"));

    /**
     * The first sauropod, at the true scale: ~13 blocks to the top of its head, ~22 blocks from nose to tail. The hitbox
     * is the body (4 wide, 6.5 to the withers); the long neck, the head and the tail have their own hitboxes
     * (entity/sauropod). Tracked from far off: you see it over the trees.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Brachiosaurus>> BRACHIOSAURUS =
            ENTITY_TYPES.register("brachiosaurus", () -> EntityType.Builder.of(Brachiosaurus::new, MobCategory.CREATURE)
                    .sized(4.0F, 6.5F)
                    .eyeHeight(5.8F)
                    .clientTrackingRange(16)
                    .build("brachiosaurus"));

    /**
     * One of the longest dinosaurs, at the true scale: ~26 blocks from the nose to the tip of the whip tail, ~3.5 blocks
     * at the hips. The hitbox is the slender body (3.2 wide, 4.4 high); the long level neck, the head and the tail have
     * their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Diplodocus>> DIPLODOCUS =
            ENTITY_TYPES.register("diplodocus", () -> EntityType.Builder.of(Diplodocus::new, MobCategory.CREATURE)
                    .sized(3.2F, 4.4F)
                    .eyeHeight(4.2F)
                    .clientTrackingRange(16)
                    .build("diplodocus"));

    /**
     * The Ankylodocus (lab hybrid: Ankylosaurus x Diplodocus), at the true scale: ~27 blocks from the nose to the tail
     * club, ~3.5 blocks at the hips, ~5.5 to the tips of the back spikes. The hitbox is the armoured body (3.8 wide, 5.0
     * high); the level neck, the head and the tail have their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Ankylodocus>> ANKYLODOCUS =
            ENTITY_TYPES.register("ankylodocus", () -> EntityType.Builder.of(Ankylodocus::new, MobCategory.CREATURE)
                    .sized(3.8F, 5.0F)
                    .eyeHeight(4.4F)
                    .clientTrackingRange(16)
                    .build("ankylodocus"));

    /**
     * The longest neck of any animal, at the true scale: ~26 blocks from the nose to the tail club, half of it neck, the
     * head ~10 blocks up. The hitbox is the compact body (3.4 wide, 4.6 high); the neck, the head and the tail have their
     * own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Mamenchisaurus>> MAMENCHISAURUS =
            ENTITY_TYPES.register("mamenchisaurus", () -> EntityType.Builder.of(Mamenchisaurus::new, MobCategory.CREATURE)
                    .sized(3.4F, 4.6F)
                    .eyeHeight(4.4F)
                    .clientTrackingRange(16)
                    .build("mamenchisaurus"));

    /**
     * Apatosaurus - the whip-tailed sauropod of the Gyrosphere valley, at the true scale: the hips ~4.5 blocks up, the
     * head carried ~7 blocks up on a massive neck held out in front, ~23 blocks from nose to whip tip; the neck and
     * tail have their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Apatosaurus>> APATOSAURUS =
            ENTITY_TYPES.register("apatosaurus", () -> EntityType.Builder.of(Apatosaurus::new, MobCategory.CREATURE)
                    .sized(4.2F, 5.4F)
                    .eyeHeight(4.6F)
                    .clientTrackingRange(16)
                    .build("apatosaurus"));

    /**
     * Nigersaurus - the small, head-down "ground mower" sauropod at the true scale: ~9.5 blocks from the muzzle to the tail
     * tip, the hips ~2 blocks up, the head carried down at the ground ~4 blocks in front; the neck and tail have their own
     * hitboxes (entity/sauropod).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Nigersaurus>> NIGERSAURUS =
            ENTITY_TYPES.register("nigersaurus", () -> EntityType.Builder.of(Nigersaurus::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.6F)
                    .eyeHeight(1.3F)
                    .clientTrackingRange(12)
                    .build("nigersaurus"));

    /**
     * Camarasaurus - the commonest sauropod of the Morrison, shorter and boxier than the diplodocids, at the true scale:
     * the hips ~4 blocks up, the head carried ~9 blocks up on a short neck held up at ~45 degrees, ~18 blocks from nose
     * to tail tip; the neck and tail have their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Camarasaurus>> CAMARASAURUS =
            ENTITY_TYPES.register("camarasaurus", () -> EntityType.Builder.of(Camarasaurus::new, MobCategory.CREATURE)
                    .sized(3.6F, 5.2F)
                    .eyeHeight(4.8F)
                    .clientTrackingRange(16)
                    .build("camarasaurus"));

    /**
     * Dreadnoughtus - a giant titanosaur, the heaviest animal in the mod, at the true scale: ~26 blocks from nose to tail
     * tip, the hips ~4.6 blocks up, a massive body ~4.4 blocks wide, the thick neck carried out nearly level; the neck
     * and tail have their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Dreadnoughtus>> DREADNOUGHTUS =
            ENTITY_TYPES.register("dreadnoughtus", () -> EntityType.Builder.of(Dreadnoughtus::new, MobCategory.CREATURE)
                    .sized(4.4F, 6.2F)
                    .eyeHeight(5.6F)
                    .clientTrackingRange(16)
                    .build("dreadnoughtus"));

    /** Dimetrodon, the sail-backed synapsid (not a dinosaur): low and sprawling - hips ~0.45 blocks up, the top of the
     *  sail ~1.65 blocks up, ~3.3 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Dimetrodon>> DIMETRODON =
            ENTITY_TYPES.register("dimetrodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Dimetrodon::new, MobCategory.CREATURE)
                    .sized(1.3F, 1.5F)
                    .eyeHeight(0.55F)
                    .clientTrackingRange(10)
                    .build("dimetrodon"));

    /** The scythe-clawed giant: hips ~2.6 blocks up, the head ~5.4 blocks up, ~8.5 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Therizinosaurus>> THERIZINOSAURUS =
            ENTITY_TYPES.register("therizinosaurus", () -> EntityType.Builder.of(Therizinosaurus::new, MobCategory.CREATURE)
                    .sized(2.2F, 4.4F)
                    .eyeHeight(4.2F)
                    .clientTrackingRange(12)
                    .build("therizinosaurus"));

    /**
     * The giant marine reptile (a swimmer: entity/marine): the hitbox is its barrel of a body (2.8 wide, 2.4 deep), ~19
     * blocks from snout to fluke - the long head and the long tail have their own hitboxes. Eyes up on the head so it
     * breathes with its back awash.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Mosasaurus>> MOSASAURUS =
            ENTITY_TYPES.register("mosasaurus", () -> EntityType.Builder.of(Mosasaurus::new, MobCategory.CREATURE)
                    .sized(2.8F, 2.4F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(14)
                    .build("mosasaurus"));

    /**
     * The armoured Devonian fish (a swimmer: entity/marine, breathes water): the hitbox is its deep, armoured chest
     * (1.8 wide, 1.6 deep), ~7.5 blocks from snout to tail fin - the bony head and the tail have their own hitboxes.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Dunkleosteus>> DUNKLEOSTEUS =
            ENTITY_TYPES.register("dunkleosteus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Dunkleosteus::new, MobCategory.CREATURE)
                    .sized(1.8F, 1.6F)
                    .eyeHeight(1.05F)
                    .clientTrackingRange(12)
                    .build("dunkleosteus"));

    /** Small and bird-like: hips ~0.8 blocks up, ~3.5 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Oviraptor>> OVIRAPTOR =
            ENTITY_TYPES.register("oviraptor", () -> EntityType.Builder.of(Oviraptor::new, MobCategory.CREATURE)
                    .sized(0.55F, 1.0F)
                    .eyeHeight(0.95F)
                    .clientTrackingRange(10)
                    .build("oviraptor"));

    /** Heavy-set and feathered: hips ~1.7 blocks up, ~7 blocks from snout to tail tip, ~7 blocks of wingspan. */
    public static final DeferredHolder<EntityType<?>, EntityType<Mutadon>> MUTADON =
            ENTITY_TYPES.register("mutadon", () -> EntityType.Builder.of(Mutadon::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.9F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(12)
                    .build("mutadon"));

    /**
     * Dr. Wu's Spinosaurus x Velociraptor hybrid (Jurassic World Evolution): the raptor frame built heavier - hips ~1.5
     * blocks up, its low sail ~2.4 blocks up, ~6.8 blocks from snout to tail tip (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Spinoraptor>> SPINORAPTOR =
            ENTITY_TYPES.register("spinoraptor", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Spinoraptor::new, MobCategory.CREATURE)
                    .sized(1.1F, 2.2F)
                    .eyeHeight(2.0F)
                    .clientTrackingRange(12)
                    .build("spinoraptor"));

    /**
     * Longer than the T. rex but a little lighter: the hitbox covers the body (~5.7 blocks to the top of the sail), ~16 blocks from snout to tail
     * tip (the long crocodile head, the neck and the tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Spinosaurus>> SPINOSAURUS =
            ENTITY_TYPES.register("spinosaurus", () -> EntityType.Builder.of(Spinosaurus::new, MobCategory.CREATURE)
                    .sized(2.4F, 4.6F)
                    .eyeHeight(3.7F)
                    .clientTrackingRange(12)
                    .build("spinosaurus"));

    /** A gob of the Dilophosaurus' black venom. */
    public static final DeferredHolder<EntityType<?>, EntityType<VenomSpit>> VENOM_SPIT =
            ENTITY_TYPES.register("venom_spit", () -> EntityType.Builder.<VenomSpit>of(VenomSpit::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("venom_spit"));

    private ModEntities() {}
}
