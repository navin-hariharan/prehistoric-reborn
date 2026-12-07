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
import com.prehistoricreborn.entity.Leaellynasaura;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.Cearadactylus;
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
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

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

    /** The T. rex's Asian cousin: ~3.8 blocks tall, ~11 blocks from snout to tail. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Tarbosaurus>> TARBOSAURUS =
            ENTITY_TYPES.register("tarbosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Tarbosaurus::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.8F)
                    .eyeHeight(3.3F)
                    .clientTrackingRange(12)
                    .build("tarbosaurus"));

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

    /** Rugops: a small abelisaurid - hips ~1.55 blocks up, the head ~2.4 blocks, ~7.4 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Rugops>> RUGOPS =
            ENTITY_TYPES.register("rugops", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Rugops::new, MobCategory.CREATURE)
                    .sized(1.2F, 2.2F)
                    .eyeHeight(2.0F)
                    .clientTrackingRange(10)
                    .build("rugops"));

    /** The shark-toothed giant of the Kem Kem: about 5.5 blocks to the top of the head, ~16 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Carcharodontosaurus>> CARCHARODONTOSAURUS =
            ENTITY_TYPES.register("carcharodontosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Carcharodontosaurus::new, MobCategory.CREATURE)
                    .sized(2.5F, 4.6F)
                    .eyeHeight(4.2F)
                    .clientTrackingRange(12)
                    .build("carcharodontosaurus"));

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

    /**
     * The "moderately-spined lizard" of the Oxford Clay: hips ~2 blocks up, the ridge along its back a little higher,
     * ~10 blocks from snout to tail tip (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Metriacanthosaurus>> METRIACANTHOSAURUS =
            ENTITY_TYPES.register("metriacanthosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Metriacanthosaurus::new, MobCategory.CREATURE)
                    .sized(1.7F, 3.2F)
                    .eyeHeight(2.9F)
                    .clientTrackingRange(10)
                    .build("metriacanthosaurus"));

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

    /** The small crested tyrannosauroid: hips ~0.7 blocks up, ~3.6 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Proceratosaurus>> PROCERATOSAURUS =
            ENTITY_TYPES.register("proceratosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Proceratosaurus::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.05F)
                    .eyeHeight(0.95F)
                    .clientTrackingRange(10)
                    .build("proceratosaurus"));

    /** The Madagascan abelisaurid: hips ~1.7 blocks up, ~8.5 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Majungasaurus>> MAJUNGASAURUS =
            ENTITY_TYPES.register("majungasaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Majungasaurus::new, MobCategory.CREATURE)
                    .sized(1.5F, 2.6F)
                    .eyeHeight(2.35F)
                    .clientTrackingRange(10)
                    .build("majungasaurus"));

    /** The woolly mammoth (a mammal): a bull ~3.3 blocks to the top of the hump, ~5 blocks from the tusk tips to the tail
     *  (head, neck and tail have their own hitboxes); a cow is smaller (its model; the hitbox is the bull's). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Mammoth>> MAMMOTH =
            ENTITY_TYPES.register("mammoth", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Mammoth::new, MobCategory.CREATURE)
                    .sized(2.4F, 3.2F)
                    .eyeHeight(2.7F)
                    .clientTrackingRange(10)
                    .build("mammoth"));

    /** The sabre-toothed cat (a mammal): ~1.15 blocks at the shoulder, ~2.9 from nose to tail tip (head and neck have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Smilodon>> SMILODON =
            ENTITY_TYPES.register("smilodon", () -> EntityType.Builder.of(Smilodon::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.5F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(10)
                    .build("smilodon"));

    /** The giant hyaenodont (a mammal): ~1.05 blocks at the shoulder, ~2.7 from nose to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Hyaenodon>> HYAENODON =
            ENTITY_TYPES.register("hyaenodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Hyaenodon::new, MobCategory.CREATURE)
                    .sized(0.95F, 1.25F)
                    .eyeHeight(1.15F)
                    .clientTrackingRange(10)
                    .build("hyaenodon"));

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

    /** Segisaurus: goose-sized - hips ~0.36 blocks up, ~1.15 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Segisaurus>> SEGISAURUS =
            ENTITY_TYPES.register("segisaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Segisaurus::new, MobCategory.CREATURE)
                    .sized(0.4F, 0.6F)
                    .eyeHeight(0.52F)
                    .clientTrackingRange(8)
                    .build("segisaurus"));

    /** Coelurus: a light, long-legged runner - hips ~0.67 blocks up, ~2.4 blocks from snout to tail tip, its head ~1.1 blocks up (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Coelurus>> COELURUS =
            ENTITY_TYPES.register("coelurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Coelurus::new, MobCategory.CREATURE)
                    .sized(0.5F, 1.05F)
                    .eyeHeight(0.95F)
                    .clientTrackingRange(10)
                    .build("coelurus"));

    /** Chilesaurus: a 3 m herd plant-eater on a theropod's frame - hips ~0.86 blocks up, ~3.3 blocks from beak to tail tip, its head ~1.5 blocks up (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Chilesaurus>> CHILESAURUS =
            ENTITY_TYPES.register("chilesaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Chilesaurus::new, MobCategory.CREATURE)
                    .sized(0.8F, 1.4F)
                    .eyeHeight(1.3F)
                    .clientTrackingRange(10)
                    .build("chilesaurus"));

    /** Mussaurus: a 6 m, one-ton early sauropodomorph on two legs - hips ~1.6 blocks up, ~6.3 blocks from snout to tail tip, its head ~2.5 blocks up (head, neck and tail have their own hitboxes); a hatchling is ~0.16 of that and grows continuously (Mussaurus#getAgeScale). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Mussaurus>> MUSSAURUS =
            ENTITY_TYPES.register("mussaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Mussaurus::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.1F)
                    .eyeHeight(2.0F)
                    .clientTrackingRange(10)
                    .build("mussaurus"));

    /** Troodon: a long-legged, big-eyed night hunter - hips ~0.77 blocks up, ~2.4 blocks from snout to tail tip, its head ~1.2 blocks up (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Troodon>> TROODON =
            ENTITY_TYPES.register("troodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Troodon::new, MobCategory.CREATURE)
                    .sized(0.55F, 1.15F)
                    .eyeHeight(1.05F)
                    .clientTrackingRange(10)
                    .build("troodon"));

    /** Tropeognathus: the great ornithocheirid sea soarer - ~1.0 block at the hips on all fours, ~2.3 blocks to the top of
     *  the keel, ~8.3 blocks of wingspan (a female ~88 %); the long neck and the head have their own hitboxes. Not
     *  tameable, not a mount. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Tropeognathus>> TROPEOGNATHUS =
            ENTITY_TYPES.register("tropeognathus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Tropeognathus::new, MobCategory.CREATURE)
                    .sized(1.35F, 1.75F)
                    .eyeHeight(1.6F)
                    .clientTrackingRange(14)
                    .build("tropeognathus"));

    /** Alvarezsaurus: a tiny, long-legged runner - hips ~0.41 blocks up, ~1.3 blocks from snout to tail tip, its head ~0.6 blocks up (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Alvarezsaurus>> ALVAREZSAURUS =
            ENTITY_TYPES.register("alvarezsaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Alvarezsaurus::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.65F)
                    .eyeHeight(0.58F)
                    .clientTrackingRange(8)
                    .build("alvarezsaurus"));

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

    /** Othnielia: a light, long-tailed little runner of the Morrison - hips ~0.48 blocks up, ~2.1 blocks from beak to tail
     *  tip (the head, neck and tail have their own hitboxes). A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Othnielia>> OTHNIELIA =
            ENTITY_TYPES.register("othnielia", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Othnielia::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.75F)
                    .eyeHeight(0.68F)
                    .clientTrackingRange(8)
                    .build("othnielia"));

    /** Leptictidium: the little hopping insectivore MAMMAL of Messel - ~0.8 blocks from nose to tail tip (more than half of it
     *  tail), the hips ~0.14 blocks up (the head, neck and tail have their own hitboxes). A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Leptictidium>> LEPTICTIDIUM =
            ENTITY_TYPES.register("leptictidium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Leptictidium::new, MobCategory.CREATURE)
                    .sized(0.3F, 0.3F)
                    .eyeHeight(0.22F)
                    .clientTrackingRange(8)
                    .build("leptictidium"));

    /** Dodo: the flightless giant pigeon of Mauritius - ~0.7 blocks tall to the crown, the hips ~0.34 up, a round body
     *  (the head, neck and tail tuft have their own hitboxes). A tameable companion (the gardener). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Dodo>> DODO =
            ENTITY_TYPES.register("dodo", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Dodo::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.7F)
                    .eyeHeight(0.62F)
                    .clientTrackingRange(8)
                    .build("dodo"));

    /** Leaellynasaura: the small polar ornithopod - hips ~0.4 blocks up, ~2 blocks from beak to tail tip, three quarters
     *  of it tail (the head, neck and tail have their own hitboxes). A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<Leaellynasaura>> LEAELLYNASAURA =
            ENTITY_TYPES.register("leaellynasaura", () -> EntityType.Builder.of(Leaellynasaura::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.65F)
                    .eyeHeight(0.58F)
                    .clientTrackingRange(8)
                    .build("leaellynasaura"));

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

    /** Zhenyuanopterus: the boreopterid lake fisher - ~4 blocks of wingspan, ~1.2 blocks to the top of its head on all fours,
     *  the long needle-toothed snout ~0.55 blocks (head, neck and tail have their own hitboxes). Not tameable, not a mount. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Zhenyuanopterus>> ZHENYUANOPTERUS =
            ENTITY_TYPES.register("zhenyuanopterus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Zhenyuanopterus::new, MobCategory.CREATURE)
                    .sized(0.8F, 1.0F)
                    .eyeHeight(0.9F)
                    .clientTrackingRange(10)
                    .build("zhenyuanopterus"));

    /** The big fishing pterosaur with the needle head: ~1 block at the hips on all fours, ~2.3 blocks to the top of its
     *  head, ~7 blocks of wingspan (a female ~90 %); the long neck and the head have their own hitboxes. Not tameable,
     *  not a mount. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Moganopterus>> MOGANOPTERUS =
            ENTITY_TYPES.register("moganopterus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Moganopterus::new, MobCategory.CREATURE)
                    .sized(1.1F, 1.6F)
                    .eyeHeight(1.45F)
                    .clientTrackingRange(12)
                    .build("moganopterus"));

    /** The toothed, crested pterosaur of the Crato Formation: ~0.6 blocks at the hips on all fours, ~4 blocks of
     *  wingspan (the long snout and crest have their own hitbox). Not tameable. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Ludodactylus>> LUDODACTYLUS =
            ENTITY_TYPES.register("ludodactylus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Ludodactylus::new, MobCategory.CREATURE)
                    .sized(0.75F, 0.9F)
                    .eyeHeight(0.8F)
                    .clientTrackingRange(10)
                    .build("ludodactylus"));

    /** The toothed fish-grabbing pterosaur: ~0.7 blocks at the hips on all fours, ~4.6 blocks of wingspan, the long
     *  jaws with their rosette of fangs ~0.55 blocks (the head and neck have their own hitboxes). Not tameable. */
    public static final DeferredHolder<EntityType<?>, EntityType<Cearadactylus>> CEARADACTYLUS =
            ENTITY_TYPES.register("cearadactylus", () -> EntityType.Builder.of(Cearadactylus::new, MobCategory.CREATURE)
                    .sized(0.85F, 1.05F)
                    .eyeHeight(0.95F)
                    .clientTrackingRange(10)
                    .build("cearadactylus"));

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

    /** The long-frilled chasmosaurine, a little smaller than a Styracosaurus: ~2.0 blocks to the top of the hips, ~2.6 to
     *  the frill's back edge, ~6.6 blocks from the beak to the tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Chasmosaurus>> CHASMOSAURUS =
            ENTITY_TYPES.register("chasmosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Chasmosaurus::new, MobCategory.CREATURE)
                    .sized(1.75F, 2.3F)
                    .eyeHeight(1.45F)
                    .clientTrackingRange(10)
                    .build("chasmosaurus"));

    /** The hoe-tusker (a proboscidean mammal), one of the largest land mammals: ~4.6 blocks at the shoulder, ~7.5 blocks from
     *  the trunk to the tail (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Deinotherium>> DEINOTHERIUM =
            ENTITY_TYPES.register("deinotherium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Deinotherium::new, MobCategory.CREATURE)
                    .sized(2.6F, 4.6F)
                    .eyeHeight(3.7F)
                    .clientTrackingRange(12)
                    .build("deinotherium"));

    /** The "Siberian unicorn", a giant woolly rhinoceros (true scale: 2 m+ at the shoulder, 4.5 m long): ~2.8 blocks to the
     *  top of the hump, ~6.2 blocks from the lips to the rump (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Elasmotherium>> ELASMOTHERIUM =
            ENTITY_TYPES.register("elasmotherium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Elasmotherium::new, MobCategory.CREATURE)
                    .sized(2.2F, 2.7F)
                    .eyeHeight(1.6F)
                    .clientTrackingRange(10)
                    .build("elasmotherium"));

    /** The two-horned embrithopod (a mammal), true scale: ~2.5 blocks to the top of the withers, ~4.3 blocks from the
     *  nose to the rump (the head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Arsinoitherium>> ARSINOITHERIUM =
            ENTITY_TYPES.register("arsinoitherium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Arsinoitherium::new, MobCategory.CREATURE)
                    .sized(1.8F, 2.4F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build("arsinoitherium"));

    /** The giant ground sloth (a mammal): ~2.6 blocks to the top of the rump, ~6 blocks from nose to tail tip, ~4 blocks
     *  tall reared up on its hind legs and tail (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Megatherium>> MEGATHERIUM =
            ENTITY_TYPES.register("megatherium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Megatherium::new, MobCategory.CREATURE)
                    .sized(1.8F, 2.5F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(10)
                    .build("megatherium"));

    /** The ostrich dinosaur: hips ~1.7 blocks up, the head ~3.3 blocks up, ~6.7 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Gallimimus>> GALLIMIMUS =
            ENTITY_TYPES.register("gallimimus", () -> EntityType.Builder.of(Gallimimus::new, MobCategory.CREATURE)
                    .sized(1.0F, 2.4F)
                    .eyeHeight(2.2F)
                    .clientTrackingRange(10)
                    .build("gallimimus"));

    /** The "bird mimic", smaller than the Gallimimus: hips ~1.3 blocks up, the head ~2.5 blocks up, ~4.7 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Ornithomimus>> ORNITHOMIMUS =
            ENTITY_TYPES.register("ornithomimus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Ornithomimus::new, MobCategory.CREATURE)
                    .sized(0.8F, 1.8F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10)
                    .build("ornithomimus"));

    /** Kairuku: the giant penguin of Oligocene New Zealand - ~1.3 blocks tall standing, upright on its webbed feet (the head
     *  and tail have their own hitboxes). A colony seabird that flies under water. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Kairuku>> KAIRUKU =
            ENTITY_TYPES.register("kairuku", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Kairuku::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.3F)
                    .eyeHeight(1.15F)
                    .clientTrackingRange(10)
                    .build("kairuku"));

    /** The dome-head: hips ~1.4 blocks up, the top of the dome ~2.2 blocks up, ~4.8 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<Pachycephalosaurus>> PACHYCEPHALOSAURUS =
            ENTITY_TYPES.register("pachycephalosaurus", () -> EntityType.Builder.of(Pachycephalosaurus::new, MobCategory.CREATURE)
                    // as narrow as its trunk (~0.6 blocks; the head, neck and tail have their own part boxes) and under 2
                    // high: it fits through a doorway, past an open door or through a gap in a fence - after you
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build("pachycephalosaurus"));

    /** The small dome-head: the top of the crown ~1.5 blocks up, ~3.2 blocks from beak to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Stygimoloch>> STYGIMOLOCH =
            ENTITY_TYPES.register("stygimoloch", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Stygimoloch::new, MobCategory.CREATURE)
                    .sized(0.5F, 1.35F)
                    .eyeHeight(1.2F)
                    .clientTrackingRange(10)
                    .build("stygimoloch"));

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

    /** The small spiky ankylosaur of the Isle of Wight: ~1.25 blocks to the top of the back, ~1.6 to the tips of the shoulder
     *  spikes, ~4.2 blocks from the beak to the tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Vectipelta>> VECTIPELTA =
            ENTITY_TYPES.register("vectipelta", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Vectipelta::new, MobCategory.CREATURE)
                    .sized(1.4F, 1.3F)
                    .eyeHeight(0.6F)
                    .clientTrackingRange(10)
                    .build("vectipelta"));

    /**
     * Paraceratherium - the largest land mammal ever, a giant hornless rhino (a mammal) at the true scale: ~4.8 blocks to
     * the withers, the head carried ~6.5-7 blocks up on its long neck, ~8 blocks from the lip to the rump. The hitbox is
     * the body on its long legs (2.8 wide, 5.0 to the withers); the neck, the head and the tail have their own hitboxes.
     * Tracked from far off: you see its head over the trees.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Paraceratherium>> PARACERATHERIUM =
            ENTITY_TYPES.register("paraceratherium", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Paraceratherium::new, MobCategory.CREATURE)
                    .sized(2.8F, 5.0F)
                    .eyeHeight(4.8F)
                    .clientTrackingRange(16)
                    .build("paraceratherium"));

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

    /** The thumb-spiked iguanodont: ~2.7 blocks at the hip, ~11.5 blocks from beak to tail tip. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Iguanodon>> IGUANODON =
            ENTITY_TYPES.register("iguanodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Iguanodon::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.4F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("iguanodon"));

    /** The "good mother" duck-bill of the Egg Mountain colonies: ~2.6 blocks at the hip, ~10.5 blocks from bill to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Maiasaura>> MAIASAURA =
            ENTITY_TYPES.register("maiasaura", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Maiasaura::new, MobCategory.CREATURE)
                    .sized(2.2F, 3.4F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("maiasaura"));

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

    /** Brontosaurus - the Apatosaurus' cousin at the true scale: the head carried ~9 blocks up on a longer, higher neck, ~22 blocks from nose to whip tip. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Brontosaurus>> BRONTOSAURUS =
            ENTITY_TYPES.register("brontosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Brontosaurus::new, MobCategory.CREATURE)
                    .sized(4.0F, 5.6F)
                    .eyeHeight(4.8F)
                    .clientTrackingRange(16)
                    .build("brontosaurus"));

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

    /**
     * Patagotitan - the "giant of Patagonia", an Early Cretaceous titanosaur, the BIGGEST animal in the mod, at the true
     * scale: ~34 blocks from nose to tail tip, the hips ~5.7 blocks up, the back ~8, a long body ~4.6 blocks wide, the long
     * neck carried out low ahead; the neck and tail have their own hitboxes (entity/sauropod). Tracked from far off.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Patagotitan>> PATAGOTITAN =
            ENTITY_TYPES.register("patagotitan", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Patagotitan::new, MobCategory.CREATURE)
                    .sized(4.6F, 7.0F)
                    .eyeHeight(6.4F)
                    .clientTrackingRange(16)
                    .build("patagotitan"));

    /** Dimetrodon, the sail-backed synapsid (not a dinosaur): low and sprawling - hips ~0.45 blocks up, the top of the
     *  sail ~1.65 blocks up, ~3.3 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Dimetrodon>> DIMETRODON =
            ENTITY_TYPES.register("dimetrodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Dimetrodon::new, MobCategory.CREATURE)
                    .sized(1.3F, 1.5F)
                    .eyeHeight(0.55F)
                    .clientTrackingRange(10)
                    .build("dimetrodon"));

    /** Deinosuchus, the "terror crocodile" (a giant alligatoroid, not a dinosaur): long and low - the back ~1.7 blocks up,
     *  ~12.5 blocks from snout to tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Deinosuchus>> DEINOSUCHUS =
            ENTITY_TYPES.register("deinosuchus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Deinosuchus::new, MobCategory.CREATURE)
                    .sized(2.2F, 1.7F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(12)
                    .build("deinosuchus"));

    /** The rauisuchian (a croc-line archosaur): ~1.15 blocks at the hips, ~4.6 from the snout to the tail tip (head, neck and tail have their own hitboxes). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Postosuchus>> POSTOSUCHUS =
            ENTITY_TYPES.register("postosuchus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Postosuchus::new, MobCategory.CREATURE)
                    .sized(1.35F, 1.55F)
                    .eyeHeight(1.35F)
                    .clientTrackingRange(10)
                    .build("postosuchus"));

    /** Beelzebufo, the "devil frog" (an amphibian): ~0.8 blocks across, ~1.1 from snout to rump, ~0.5 tall sitting (the head
     *  has its own hitbox; the others sit inside the round body). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Beelzebufo>> BEELZEBUFO =
            ENTITY_TYPES.register("beelzebufo", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Beelzebufo::new, MobCategory.CREATURE)
                    .sized(0.8F, 0.55F)
                    .eyeHeight(0.5F)
                    .clientTrackingRange(10)
                    .build("beelzebufo"));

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

    /**
     * The raptorial sperm whale (a swimmer: entity/marine, a whale - it breathes air): the hitbox is its deep, rounded
     * trunk (3.2 wide, 3.2 deep), ~16 blocks from snout to flukes - the great head and the tail have their own hitboxes.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Livyatan>> LIVYATAN =
            ENTITY_TYPES.register("livyatan", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Livyatan::new, MobCategory.CREATURE)
                    .sized(3.2F, 3.2F)
                    .eyeHeight(2.1F)
                    .clientTrackingRange(16)
                    .build("livyatan"));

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
     * Achillobator, the giant Mongolian dromaeosaur: the raptor frame built robust - hips ~1.45 blocks up, ~5.4 blocks
     * from snout to tail tip (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Achillobator>> ACHILLOBATOR =
            ENTITY_TYPES.register("achillobator", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Achillobator::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.8F)
                    .eyeHeight(1.6F)
                    .clientTrackingRange(10)
                    .build("achillobator"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Utahraptor>> UTAHRAPTOR =
            ENTITY_TYPES.register("utahraptor", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Utahraptor::new, MobCategory.CREATURE)
                    .sized(1.3F, 2.2F)
                    .eyeHeight(2.0F)
                    .clientTrackingRange(10)
                    .build("utahraptor"));

    /**
     * Titanis, the North American terror bird: a flightless predatory bird ~2 m tall - hips ~1.06 blocks up, the crown
     * ~1.95 blocks up, ~2 blocks from the hook of the beak to the tail plumes (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Titanis>> TITANIS =
            ENTITY_TYPES.register("titanis", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Titanis::new, MobCategory.CREATURE)
                    .sized(0.85F, 1.9F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build("titanis"));

    /**
     * The crowned dragon, a small early tyrannosauroid (~3 m): hips ~0.85 blocks up, the crest ~1.45 blocks up, ~3.3
     * blocks from snout to tail tip (head, neck and tail have their own hitboxes).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Guanlong>> GUANLONG =
            ENTITY_TYPES.register("guanlong", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Guanlong::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.25F)
                    .eyeHeight(1.15F)
                    .clientTrackingRange(10)
                    .build("guanlong"));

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

    // >>> new-species:entities (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
    /** Abelisaurus comahuensis (the namesake of the abelisaurids: the head-slam combo, rending bites, the armoured skull). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Abelisaurus>> ABELISAURUS =
            ENTITY_TYPES.register("abelisaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Abelisaurus::new, MobCategory.CREATURE)
                    .sized(1.6F, 2.9F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("abelisaurus"));
    /** Alamosaurus, the last North American titanosaur (the Patagotitan's cousin): ~26 blocks long, osteoderm-armoured back; the neck and tail have their own hitboxes (entity/sauropod). Tracked from far off. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Alamosaurus>> ALAMOSAURUS =
            ENTITY_TYPES.register("alamosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Alamosaurus::new, MobCategory.CREATURE)
                    .sized(4.2F, 6.5F)
                    .eyeHeight(6.0F)
                    .clientTrackingRange(16)
                    .build("alamosaurus"));
    /** Amargasaurus, the spiny-necked dicraeosaurid (the Diplodocus' cousin): ~10.7 blocks long, two rows of tall neck spines; the neck and tail have their own hitboxes (entity/sauropod). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Amargasaurus>> AMARGASAURUS =
            ENTITY_TYPES.register("amargasaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Amargasaurus::new, MobCategory.CREATURE)
                    .sized(1.9F, 2.8F)
                    .eyeHeight(2.3F)
                    .clientTrackingRange(10)
                    .build("amargasaurus"));
    /** Aquilops, the raven-sized eagle-beaked early ceratopsian (the Protoceratops' small cousin, a pet): ~0.6 blocks long. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Aquilops>> AQUILOPS =
            ENTITY_TYPES.register("aquilops", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Aquilops::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.35F)
                    .eyeHeight(0.25F)
                    .clientTrackingRange(8)
                    .build("aquilops"));
    /** Atrociraptor, the short-snouted 'savage robber' of Alberta (the Velociraptor's cousin) and Jurassic World Dominion's laser-trained attack raptors: hunts whatever its trainer's laser marks. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Atrociraptor>> ATROCIRAPTOR =
            ENTITY_TYPES.register("atrociraptor", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Atrociraptor::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.5F)
                    .eyeHeight(1.35F)
                    .clientTrackingRange(10)
                    .build("atrociraptor"));
    /** Becklespinax altispinax (the tall-spined allosauroid of the Wealden: the sail display, the sun-warmed sail, sail duels). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Becklespinax>> BECKLESPINAX =
            ENTITY_TYPES.register("becklespinax", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Becklespinax::new, MobCategory.CREATURE)
                    .sized(1.7F, 3.3F)
                    .eyeHeight(2.9F)
                    .clientTrackingRange(10)
                    .build("becklespinax"));
    /** Elaphrosaurus, the light-footed Late Jurassic ceratosaur of Tanzania (on the Gallimimus' frame): long-necked, tiny-armed, the fastest runner - a nimble, snatching omnivore. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Elaphrosaurus>> ELAPHROSAURUS =
            ENTITY_TYPES.register("elaphrosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Elaphrosaurus::new, MobCategory.CREATURE)
                    .sized(0.9F, 2.1F)
                    .eyeHeight(2.0F)
                    .clientTrackingRange(10)
                    .build("elaphrosaurus"));
    /** Ichthyosaurus: the dolphin-shaped fish lizard - a fast, tameable, rideable sea mount on the swimmer framework. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Ichthyosaurus>> ICHTHYOSAURUS =
            ENTITY_TYPES.register("ichthyosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Ichthyosaurus::new, MobCategory.CREATURE)
                    .sized(0.9F, 0.85F)
                    .eyeHeight(0.6F)
                    .clientTrackingRange(10)
                    .build("ichthyosaurus"));
    /** Kentrosaurus, the spiky stegosaur of Tanzania (the Stegosaurus' small cousin): ~5 blocks, plates in front, pairs of spikes over the hips and down the tail, a spike from each shoulder. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Kentrosaurus>> KENTROSAURUS =
            ENTITY_TYPES.register("kentrosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Kentrosaurus::new, MobCategory.CREATURE)
                    .sized(1.3F, 1.9F)
                    .eyeHeight(0.8F)
                    .clientTrackingRange(10)
                    .build("kentrosaurus"));
    /** Megalosaurus bucklandii (the first dinosaur ever named: the river ambush, raking thumb claws, the scavenger). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Megalosaurus>> MEGALOSAURUS =
            ENTITY_TYPES.register("megalosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Megalosaurus::new, MobCategory.CREATURE)
                    .sized(1.7F, 3.0F)
                    .eyeHeight(2.7F)
                    .clientTrackingRange(10)
                    .build("megalosaurus"));
    /** Monolophosaurus jiangi (the single-crested lizard: the crest display, the resonating call, pair hunting, lake fishing). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Monolophosaurus>> MONOLOPHOSAURUS =
            ENTITY_TYPES.register("monolophosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Monolophosaurus::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.6F)
                    .eyeHeight(2.4F)
                    .clientTrackingRange(10)
                    .build("monolophosaurus"));
    /** Moros intrepidus (the small, long-legged early tyrannosaur of Utah: sprint bursts, the harrier, hit-and-run, the stowaway). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Moros>> MOROS =
            ENTITY_TYPES.register("moros", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Moros::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.3F)
                    .eyeHeight(1.2F)
                    .clientTrackingRange(10)
                    .build("moros"));
    /** Nasutoceratops, the big-nosed longhorn of Utah (a Triceratops cousin on the Styracosaurus' frame): ~6 blocks, long brow horns curving out and forward. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Nasutoceratops>> NASUTOCERATOPS =
            ENTITY_TYPES.register("nasutoceratops", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Nasutoceratops::new, MobCategory.CREATURE)
                    .sized(1.7F, 2.2F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(10)
                    .build("nasutoceratops"));
    /** Ouranosaurus nigeriensis, the sail-backed iguanodont of the Niger desert (the Iguanodon's cousin): ~8 blocks long, a tall sail of spines over the back and tail, a flat duck-like bill. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Ouranosaurus>> OURANOSAURUS =
            ENTITY_TYPES.register("ouranosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Ouranosaurus::new, MobCategory.CREATURE)
                    .sized(1.8F, 2.9F)
                    .eyeHeight(2.2F)
                    .clientTrackingRange(10)
                    .build("ouranosaurus"));
    /** Pachyrhinosaurus, the thick-nosed ceratopsian of the polar herds (the Styracosaurus' cousin): ~8 blocks, a huge bony boss on its nose instead of a horn. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Pachyrhinosaurus>> PACHYRHINOSAURUS =
            ENTITY_TYPES.register("pachyrhinosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Pachyrhinosaurus::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.6F)
                    .eyeHeight(1.7F)
                    .clientTrackingRange(10)
                    .build("pachyrhinosaurus"));
    /** Plateosaurus, the Triassic sauropodomorph (the Mussaurus' cousin): ~8.5 blocks long, walks on two legs (its hatchlings on four), a long neck, a huge thumb claw. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Plateosaurus>> PLATEOSAURUS =
            ENTITY_TYPES.register("plateosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Plateosaurus::new, MobCategory.CREATURE)
                    .sized(1.8F, 2.7F)
                    .eyeHeight(2.6F)
                    .clientTrackingRange(10)
                    .build("plateosaurus"));
    /** Plesiosaurus: the long-necked plesiosaur - a gentle, tameable, rideable sea mount on the swimmer framework. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Plesiosaurus>> PLESIOSAURUS =
            ENTITY_TYPES.register("plesiosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Plesiosaurus::new, MobCategory.CREATURE)
                    .sized(1.1F, 0.85F)
                    .eyeHeight(0.6F)
                    .clientTrackingRange(10)
                    .build("plesiosaurus"));
    /** Pterodactylus, the first pterosaur ever named (Solnhofen; on the Dimorphodon's rig): a hatch-imprinted shoulder pet that flies alongside, scouts for monsters and fetches fish. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Pterodactylus>> PTERODACTYLUS =
            ENTITY_TYPES.register("pterodactylus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Pterodactylus::new, MobCategory.CREATURE)
                    .sized(0.35F, 0.4F)
                    .eyeHeight(0.34F)
                    .clientTrackingRange(8)
                    .build("pterodactylus"));
    /** Pyroraptor, the feathered 'fire thief' of Provence (the Velociraptor's cousin) and Jurassic World Dominion's diving raptor that hunts under the ice. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Pyroraptor>> PYRORAPTOR =
            ENTITY_TYPES.register("pyroraptor", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Pyroraptor::new, MobCategory.CREATURE)
                    .sized(0.7F, 1.45F)
                    .eyeHeight(1.3F)
                    .clientTrackingRange(10)
                    .build("pyroraptor"));
    /** Shunosaurus, the club-tailed sauropod (the Camarasaurus' cousin): ~11 blocks long, a spiked bony club at the end of the tail; the neck and tail have their own hitboxes (entity/sauropod). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Shunosaurus>> SHUNOSAURUS =
            ENTITY_TYPES.register("shunosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Shunosaurus::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.9F)
                    .eyeHeight(2.7F)
                    .clientTrackingRange(10)
                    .build("shunosaurus"));
    /** Stenonychosaurus, the big-brained, big-eyed troodontid of Alberta (the Troodon's cousin, a tameable small pet): clever hands, mimicry, the lure; the 'dinosauroid' easter egg. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Stenonychosaurus>> STENONYCHOSAURUS =
            ENTITY_TYPES.register("stenonychosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Stenonychosaurus::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.25F)
                    .eyeHeight(1.15F)
                    .clientTrackingRange(10)
                    .build("stenonychosaurus"));
    /** Titanosaurus, the namesake titanosaur (the Patagotitan's cousin; ARK's walking base): ~32 blocks long, massive; players it trusts ride on its back; the neck and tail have their own hitboxes (entity/sauropod). Tracked from far off. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Titanosaurus>> TITANOSAURUS =
            ENTITY_TYPES.register("titanosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Titanosaurus::new, MobCategory.CREATURE)
                    .sized(4.8F, 7.2F)
                    .eyeHeight(6.6F)
                    .clientTrackingRange(16)
                    .build("titanosaurus"));
    /** Torosaurus, the biggest skull of any land animal (the Triceratops' great cousin): ~11 blocks, a huge frill pierced by two oval openings, long brow horns. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Torosaurus>> TOROSAURUS =
            ENTITY_TYPES.register("torosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Torosaurus::new, MobCategory.CREATURE)
                    .sized(2.6F, 3.6F)
                    .eyeHeight(2.3F)
                    .clientTrackingRange(10)
                    .build("torosaurus"));
    /** Heterodontosaurus: the tiny tusked, bristled ornithischian of the Early Jurassic (the Hypsilophodon's cousin) - ~1.3 blocks long, three kinds of teeth, an omnivore that hides in a burrow. A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Heterodontosaurus>> HETERODONTOSAURUS =
            ENTITY_TYPES.register("heterodontosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Heterodontosaurus::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.7F)
                    .eyeHeight(0.62F)
                    .clientTrackingRange(8)
                    .build("heterodontosaurus"));
    /** Lesothosaurus: one of the first ornithischians, a tiny, very fast flock runner of the Early Jurassic (the Hypsilophodon's cousin) - ~1.3 blocks long, the flock's sentinel. A tameable companion. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Lesothosaurus>> LESOTHOSAURUS =
            ENTITY_TYPES.register("lesothosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Lesothosaurus::new, MobCategory.CREATURE)
                    .sized(0.4F, 0.62F)
                    .eyeHeight(0.55F)
                    .clientTrackingRange(8)
                    .build("lesothosaurus"));
    /** Liopleurodon: the Jurassic pliosaur - a wild apex of the sea on the swimmer framework (built on the Mosasaurus). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Liopleurodon>> LIOPLEURODON =
            ENTITY_TYPES.register("liopleurodon", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Liopleurodon::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.2F)
                    .eyeHeight(0.85F)
                    .clientTrackingRange(10)
                    .build("liopleurodon"));
    /** Lystrosaurus: the tusked, beaked dicynodont that survived the Great Dying (a synapsid, the Dimetrodon's distant cousin) - ~1.25 blocks long, a burrowing survivor. A tameable companion (ARK's XP-boosting Lystro). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Lystrosaurus>> LYSTROSAURUS =
            ENTITY_TYPES.register("lystrosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Lystrosaurus::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.45F)
                    .eyeHeight(0.38F)
                    .clientTrackingRange(8)
                    .build("lystrosaurus"));
    /** Nothosaurus: the seal-like Triassic sauropterygian - a tameable shore pet that swims, fishes and basks on the shore. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.Nothosaurus>> NOTHOSAURUS =
            ENTITY_TYPES.register("nothosaurus", () -> EntityType.Builder.of(com.prehistoricreborn.entity.Nothosaurus::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.5F)
                    .eyeHeight(0.4F)
                    .clientTrackingRange(10)
                    .build("nothosaurus"));
    // <<< new-species:entities
    private ModEntities() {}
}
