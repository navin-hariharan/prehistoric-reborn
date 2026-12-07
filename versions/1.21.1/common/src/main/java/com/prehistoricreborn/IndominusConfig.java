package com.prehistoricreborn;

import com.prehistoricreborn.config.ConfigSpec;

/** Common config (config/prehistoricreborn-common.toml). Spawn biomes are configured by datapack - see README. */
public final class IndominusConfig {
    public static final ConfigSpec SPEC;
    // [swimming] (entity/swim: the real swimmers)
    private static final ConfigSpec.BooleanValue SWIM_REAL;
    private static final ConfigSpec.BooleanValue SWIM_DIVING;
    private static final ConfigSpec.DoubleValue SWIM_SPINO_SPEED;
    private static final ConfigSpec.DoubleValue SWIM_FISH_EATER_SPEED;
    private static final ConfigSpec.DoubleValue SWIM_HADROSAUR_SPEED;
    private static final ConfigSpec.DoubleValue SWIM_SAUROPOD_SPEED;
    private static final ConfigSpec.DoubleValue SWIM_OTHER_SPEED;
    private static final ConfigSpec.DoubleValue SWIM_LAND_SPEED;
    private static final ConfigSpec.BooleanValue SWIM_LAND_ANIMALS;
    private static final ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue BREAK_LEAVES;
    private static final ConfigSpec.BooleanValue MOVE_SMART;
    private static final ConfigSpec.BooleanValue MOVE_LEAPING;
    private static final ConfigSpec.BooleanValue MOVE_CRASH;
    private static final ConfigSpec.IntValue MOVE_BUDGET;
    private static final ConfigSpec.IntValue MOVE_NODES;
    private static final ConfigSpec.BooleanValue SMASH_BLOCKS;
    private static final ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static final ConfigSpec.IntValue HEARING_RANGE;
    private static final ConfigSpec.IntValue EXPLOSION_HEARING_RANGE;
    private static final ConfigSpec.DoubleValue MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ARMOR;
    private static final ConfigSpec.BooleanValue TREX_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue TREX_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue TREX_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue TREX_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TREX_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TREX_ARMOR;
    private static final ConfigSpec.BooleanValue SCORP_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SCORP_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue SCORP_PARTHENOGENESIS;
    private static final ConfigSpec.BooleanValue SCORP_CLIMBING;
    private static final ConfigSpec.BooleanValue SCORP_SPINE_STRIKE;
    private static final ConfigSpec.DoubleValue SCORP_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SCORP_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SCORP_ARMOR;
    private static final ConfigSpec.BooleanValue DREX_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DREX_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue DREX_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DREX_LIGHT_ATTRACTION;
    private static final ConfigSpec.BooleanValue DREX_GRAB;
    private static final ConfigSpec.DoubleValue DREX_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DREX_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DREX_ARMOR;
    private static final ConfigSpec.BooleanValue RAPHUS_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue RAPHUS_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue RAPHUS_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue RAPHUS_BEAK_CRUSH;
    private static final ConfigSpec.BooleanValue RAPHUS_HOOK_TOSS;
    private static final ConfigSpec.BooleanValue RAPHUS_FEATHER_DISPLAY;
    private static final ConfigSpec.BooleanValue RAPHUS_CLUMSY_CHARGE;
    private static final ConfigSpec.BooleanValue RAPHUS_FRUIT_LURE;
    private static final ConfigSpec.DoubleValue RAPHUS_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue RAPHUS_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue RAPHUS_ARMOR;
    // [segisaurus]
    private static final ConfigSpec.BooleanValue SEGI_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SEGI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SEGI_TAMING;
    private static final ConfigSpec.BooleanValue SEGI_SCOUT;
    private static final ConfigSpec.BooleanValue SEGI_EXCAVATING;
    private static final ConfigSpec.BooleanValue SEGI_DIGGING;
    private static final ConfigSpec.IntValue SEGI_DIG_MINUTES;
    private static final ConfigSpec.BooleanValue SEGI_HEAT_SHELTER;
    private static final ConfigSpec.BooleanValue SEGI_SAND_BATH;
    private static final ConfigSpec.DoubleValue SEGI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SEGI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SEGI_ARMOR;
    // [maiasaura]
    private static final ConfigSpec.BooleanValue MAIA_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue MAIA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MAIA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MAIA_ARMOR;
    private static final ConfigSpec.BooleanValue MAIA_COLONY_NESTING;
    private static final ConfigSpec.BooleanValue MAIA_BUILD_NESTS;
    private static final ConfigSpec.DoubleValue MAIA_NESTLING_MINUTES;
    private static final ConfigSpec.BooleanValue MAIA_PARENT_FEEDING;
    private static final ConfigSpec.BooleanValue MAIA_NEST_DEFENCE;
    private static final ConfigSpec.BooleanValue MAIA_COLONY_MOBBING;
    private static final ConfigSpec.BooleanValue MAIA_MIGRATION;
    private static final ConfigSpec.DoubleValue MAIA_MIGRATION_DAYS;
    private static final ConfigSpec.DoubleValue MAIA_MIGRATION_DISTANCE;
    // [deinotherium]
    private static final ConfigSpec.BooleanValue DEINO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue DEINO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue DEINO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DEINO_CALF_RING;
    private static final ConfigSpec.BooleanValue DEINO_BARK_STRIPPING;
    private static final ConfigSpec.BooleanValue DEINO_BRANCH_PULLING;
    private static final ConfigSpec.BooleanValue DEINO_BATHING;
    private static final ConfigSpec.BooleanValue DEINO_MUSTH;
    private static final ConfigSpec.IntValue DEINO_MUSTH_INTERVAL_DAYS;
    private static final ConfigSpec.BooleanValue DEINO_WATERHOLE_DOMINANCE;
    private static final ConfigSpec.BooleanValue DEINO_RALLY_CALL;
    private static final ConfigSpec.BooleanValue DEINO_TUSK_HOOK;
    private static final ConfigSpec.BooleanValue DEINO_SOLITARY_BULLS;
    private static final ConfigSpec.DoubleValue DEINO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DEINO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DEINO_ARMOR;
    // [chasmosaurus]
    private static final ConfigSpec.BooleanValue CHASMO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue CHASMO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue CHASMO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue CHASMO_CALF_RING;
    private static final ConfigSpec.BooleanValue CHASMO_FRILL_FLUSH;
    private static final ConfigSpec.BooleanValue CHASMO_INTIMIDATION;
    private static final ConfigSpec.BooleanValue CHASMO_BLUFF_CHARGE;
    private static final ConfigSpec.BooleanValue CHASMO_DISPLAY_CONTESTS;
    private static final ConfigSpec.BooleanValue CHASMO_COURTSHIP;
    private static final ConfigSpec.BooleanValue CHASMO_BEAK_BITE;
    private static final ConfigSpec.BooleanValue CHASMO_MIXED_HERDS;
    private static final ConfigSpec.DoubleValue CHASMO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CHASMO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CHASMO_ARMOR;
    // [mammoth]
    private static final ConfigSpec.BooleanValue MAMMOTH_TERRITORIAL;
    private static final ConfigSpec.DoubleValue MAMMOTH_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue MAMMOTH_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MAMMOTH_CALF_RING;
    private static final ConfigSpec.BooleanValue MAMMOTH_RIDING;
    private static final ConfigSpec.BooleanValue MAMMOTH_TAMING;
    private static final ConfigSpec.BooleanValue MAMMOTH_TRUNK_FETCH;
    private static final ConfigSpec.BooleanValue MAMMOTH_SNOW_SWEEP;
    private static final ConfigSpec.BooleanValue MAMMOTH_TRUNK_SPRAY;
    private static final ConfigSpec.BooleanValue MAMMOTH_MOURNING;
    private static final ConfigSpec.BooleanValue MAMMOTH_CONTACT_RUMBLES;
    private static final ConfigSpec.BooleanValue MAMMOTH_HEAT_STRESS;
    private static final ConfigSpec.BooleanValue MAMMOTH_CHARGE_KNOCK;
    private static final ConfigSpec.DoubleValue MAMMOTH_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MAMMOTH_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MAMMOTH_ARMOR;
    // [elasmotherium]
    private static final ConfigSpec.BooleanValue ELASMO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue ELASMO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue ELASMO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue ELASMO_CHARGE_MULTIPLIER;
    private static final ConfigSpec.BooleanValue ELASMO_CHARGE_SMASHES;
    private static final ConfigSpec.BooleanValue ELASMO_MOTHER_CHARGES;
    private static final ConfigSpec.BooleanValue ELASMO_HORN_DUELS;
    private static final ConfigSpec.BooleanValue ELASMO_SNOW_DIGGING;
    private static final ConfigSpec.BooleanValue ELASMO_COLD_ADAPTED;
    private static final ConfigSpec.BooleanValue ELASMO_OVERHEATS;
    private static final ConfigSpec.BooleanValue ELASMO_TAMING;
    private static final ConfigSpec.BooleanValue ELASMO_RIDING;
    private static final ConfigSpec.BooleanValue ELASMO_CHARGE_KNOCK;
    private static final ConfigSpec.DoubleValue ELASMO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ELASMO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ELASMO_ARMOR;
    // [arsinoitherium]
    private static final ConfigSpec.BooleanValue ARSINO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue ARSINO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue ARSINO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ARSINO_HORN_CONTESTS;
    private static final ConfigSpec.BooleanValue ARSINO_BELLOW;
    private static final ConfigSpec.DoubleValue ARSINO_BELLOW_RADIUS;
    private static final ConfigSpec.BooleanValue ARSINO_FOOT_DRUM;
    private static final ConfigSpec.BooleanValue ARSINO_SHOVE;
    private static final ConfigSpec.BooleanValue ARSINO_WADING;
    private static final ConfigSpec.BooleanValue ARSINO_WATER_REFUGE;
    private static final ConfigSpec.DoubleValue ARSINO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ARSINO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ARSINO_ARMOR;
    // [megatherium]
    private static final ConfigSpec.BooleanValue MEGA_TERRITORIAL;
    private static final ConfigSpec.DoubleValue MEGA_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue MEGA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MEGA_REARING_DISPLAY;
    private static final ConfigSpec.BooleanValue MEGA_CLAWS_BLEED;
    private static final ConfigSpec.BooleanValue MEGA_CLAW_STAB;
    private static final ConfigSpec.BooleanValue MEGA_OSSICLE_HIDE;
    private static final ConfigSpec.BooleanValue MEGA_KILL_THIEF;
    private static final ConfigSpec.BooleanValue MEGA_INSECT_HATER;
    private static final ConfigSpec.BooleanValue MEGA_BRANCH_PULLING;
    private static final ConfigSpec.DoubleValue MEGA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MEGA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MEGA_ARMOR;
    // [coelurus]
    private static final ConfigSpec.BooleanValue COEL_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue COEL_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue COEL_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue COEL_DART_ESCAPE;
    private static final ConfigSpec.BooleanValue COEL_SNATCH;
    private static final ConfigSpec.BooleanValue COEL_SCAVENGING;
    private static final ConfigSpec.BooleanValue COEL_FORAGING;
    private static final ConfigSpec.DoubleValue COEL_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue COEL_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue COEL_ARMOR;
    // [troodon]
    private static final ConfigSpec.BooleanValue TROODON_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue TROODON_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TROODON_TAMING;
    private static final ConfigSpec.BooleanValue TROODON_NOCTURNAL;
    private static final ConfigSpec.BooleanValue TROODON_VENOM;
    private static final ConfigSpec.IntValue TROODON_PARALYSIS_TICKS;
    private static final ConfigSpec.BooleanValue TROODON_HIT_AND_RUN;
    private static final ConfigSpec.BooleanValue TROODON_LIGHT_SHY;
    private static final ConfigSpec.BooleanValue TROODON_BROODING;
    private static final ConfigSpec.BooleanValue TROODON_NIGHT_WATCHER;
    private static final ConfigSpec.DoubleValue TROODON_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TROODON_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TROODON_ARMOR;
    // [othnielia]
    private static final ConfigSpec.BooleanValue OTHN_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue OTHN_TAMING;
    private static final ConfigSpec.BooleanValue OTHN_ZIGZAG;
    private static final ConfigSpec.BooleanValue OTHN_GIANT_FOLLOWER;
    private static final ConfigSpec.BooleanValue OTHN_FOOT_DODGE;
    private static final ConfigSpec.BooleanValue OTHN_SENTINEL;
    private static final ConfigSpec.BooleanValue OTHN_LOOKOUT;
    private static final ConfigSpec.BooleanValue OTHN_RALLY_GIANTS;
    private static final ConfigSpec.BooleanValue OTHN_NIGHT_WATCH;
    private static final ConfigSpec.DoubleValue OTHN_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue OTHN_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue OTHN_ARMOR;
    // [zhenyuanopterus]
    private static final ConfigSpec.BooleanValue ZHEN_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ZHEN_FISHING;
    private static final ConfigSpec.DoubleValue ZHEN_SWEEP_CHANCE;
    private static final ConfigSpec.BooleanValue ZHEN_FLIGHT;
    private static final ConfigSpec.BooleanValue ZHEN_SNATCH;
    private static final ConfigSpec.BooleanValue ZHEN_FIGHTS_BACK;
    private static final ConfigSpec.DoubleValue ZHEN_STAMINA_COST;
    private static final ConfigSpec.DoubleValue ZHEN_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ZHEN_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ZHEN_ARMOR;
    // [moganopterus]
    private static final ConfigSpec.BooleanValue MOGA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MOGA_WADE_FISHING;
    private static final ConfigSpec.BooleanValue MOGA_SKIM_FISHING;
    private static final ConfigSpec.BooleanValue MOGA_SNATCH;
    private static final ConfigSpec.BooleanValue MOGA_COLONY;
    private static final ConfigSpec.BooleanValue MOGA_NEST_DEFENCE;
    private static final ConfigSpec.DoubleValue MOGA_SOARING_RANGE;
    private static final ConfigSpec.DoubleValue MOGA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MOGA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MOGA_ARMOR;
    // [tropeognathus]
    private static final ConfigSpec.BooleanValue TROPEO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TROPEO_SKIM_FISHING;
    private static final ConfigSpec.BooleanValue TROPEO_DYNAMIC_SOARING;
    private static final ConfigSpec.BooleanValue TROPEO_VOYAGES;
    private static final ConfigSpec.DoubleValue TROPEO_VOYAGE_RANGE;
    private static final ConfigSpec.BooleanValue TROPEO_LEK;
    private static final ConfigSpec.BooleanValue TROPEO_CREST_DUELS;
    private static final ConfigSpec.BooleanValue TROPEO_STORM_SHELTER;
    private static final ConfigSpec.BooleanValue TROPEO_SNATCH;
    private static final ConfigSpec.BooleanValue TROPEO_DEFENDS_ITSELF;
    private static final ConfigSpec.DoubleValue TROPEO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TROPEO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TROPEO_ARMOR;
    // [alvarezsaurus]
    private static final ConfigSpec.BooleanValue ALVA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ALVA_DIGGING;
    private static final ConfigSpec.BooleanValue ALVA_SILVERFISH_DIGGING;
    private static final ConfigSpec.BooleanValue ALVA_NOCTURNAL;
    private static final ConfigSpec.BooleanValue ALVA_KEEN_EARS;
    private static final ConfigSpec.BooleanValue ALVA_FLOCK_ALARM;
    private static final ConfigSpec.BooleanValue ALVA_FIGHTS_BACK;
    private static final ConfigSpec.DoubleValue ALVA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ALVA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ALVA_ARMOR;
    private static final ConfigSpec.BooleanValue VREX_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue VREX_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue VREX_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue VREX_LURKING;
    private static final ConfigSpec.BooleanValue VREX_JAW_GRAB;
    private static final ConfigSpec.BooleanValue VREX_SCENT_TRACKING;
    private static final ConfigSpec.DoubleValue VREX_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue VREX_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue VREX_ARMOR;
    private static final ConfigSpec.BooleanValue INDO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue INDO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue INDO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue INDO_OPENS_DOORS;
    private static final ConfigSpec.BooleanValue INDO_TRICKS;
    private static final ConfigSpec.BooleanValue INDO_FEIGN_DEATH;
    private static final ConfigSpec.BooleanValue INDO_LASER;
    private static final ConfigSpec.BooleanValue INDO_NO_SLEEP;
    private static final ConfigSpec.DoubleValue INDO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue INDO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue INDO_ARMOR;
    private static final ConfigSpec.BooleanValue DILO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DILO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue DILO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DILO_SPIT;
    private static final ConfigSpec.BooleanValue DILO_PACK_CALLS;
    private static final ConfigSpec.DoubleValue DILO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DILO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DILO_ARMOR;
    private static final ConfigSpec.BooleanValue RAPTOR_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue RAPTOR_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue RAPTOR_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue RAPTOR_PACK_CALLS;
    private static final ConfigSpec.BooleanValue RAPTOR_OPENS_DOORS;
    private static final ConfigSpec.DoubleValue RAPTOR_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue RAPTOR_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue RAPTOR_ARMOR;
    private static final ConfigSpec.BooleanValue BARY_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue BARY_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue BARY_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue BARY_FISHING;
    private static final ConfigSpec.BooleanValue BARY_SIBLING_PACK;
    private static final ConfigSpec.DoubleValue BARY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue BARY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue BARY_ARMOR;
    private static final ConfigSpec.BooleanValue GIGA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue GIGA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue GIGA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue GIGA_TERRITORIAL;
    private static final ConfigSpec.BooleanValue GIGA_RIVALRY;
    private static final ConfigSpec.BooleanValue GIGA_LACERATION;
    private static final ConfigSpec.BooleanValue GIGA_SCENT_TRACKING;
    private static final ConfigSpec.BooleanValue GIGA_STOMP_SHOCKWAVE;
    private static final ConfigSpec.BooleanValue GIGA_FLARE_DISTRACTION;
    private static final ConfigSpec.DoubleValue GIGA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue GIGA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue GIGA_ARMOR;
    // [carcharodontosaurus]
    private static final ConfigSpec.BooleanValue CARCHA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue CARCHA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue CARCHA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue CARCHA_LACERATION;
    private static final ConfigSpec.BooleanValue CARCHA_BLOODRAGE;
    private static final ConfigSpec.BooleanValue CARCHA_WAR_CRY;
    private static final ConfigSpec.BooleanValue CARCHA_TAIL_SWEEP;
    private static final ConfigSpec.BooleanValue CARCHA_WOUND_AND_FOLLOW;
    private static final ConfigSpec.BooleanValue CARCHA_SCENT_TRACKING;
    private static final ConfigSpec.BooleanValue CARCHA_MOTION_VISION;
    private static final ConfigSpec.BooleanValue CARCHA_RIVALRY;
    private static final ConfigSpec.BooleanValue CARCHA_PAIR_HUNTING;
    private static final ConfigSpec.DoubleValue CARCHA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CARCHA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CARCHA_ARMOR;
    private static final ConfigSpec.BooleanValue SPINO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SPINO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue SPINO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SPINO_REX_RIVALRY;
    private static final ConfigSpec.BooleanValue SPINO_WATER_AMBUSH;
    private static final ConfigSpec.BooleanValue SPINO_FISHING;
    private static final ConfigSpec.DoubleValue SPINO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SPINO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SPINO_ARMOR;
    private static final ConfigSpec.BooleanValue CARNO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue CARNO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue CARNO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue CARNO_CAMOUFLAGE;
    private static final ConfigSpec.BooleanValue CARNO_PAIR_HUNTING;
    private static final ConfigSpec.DoubleValue CARNO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CARNO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CARNO_ARMOR;
    private static final ConfigSpec.BooleanValue RUGOPS_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue RUGOPS_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue RUGOPS_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue RUGOPS_SCAVENGING;
    private static final ConfigSpec.BooleanValue RUGOPS_KILL_STEALING;
    private static final ConfigSpec.BooleanValue RUGOPS_FACE_DISPLAY;
    private static final ConfigSpec.BooleanValue RUGOPS_OPPORTUNIST;
    private static final ConfigSpec.DoubleValue RUGOPS_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue RUGOPS_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue RUGOPS_ARMOR;
    private static final ConfigSpec.BooleanValue ALLO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue ALLO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue ALLO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ALLO_HATCHET_BITE;
    private static final ConfigSpec.BooleanValue ALLO_GROUP_HUNTING;
    private static final ConfigSpec.BooleanValue ALLO_CAMP_RAIDS;
    private static final ConfigSpec.BooleanValue ALLO_STAMPEDE;
    private static final ConfigSpec.DoubleValue ALLO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ALLO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ALLO_ARMOR;
    private static final ConfigSpec.BooleanValue METRIA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue METRIA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue METRIA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue METRIA_RIDGE_DISPLAY;
    private static final ConfigSpec.BooleanValue METRIA_TERRITORIAL;
    private static final ConfigSpec.BooleanValue METRIA_FOREST_LEAP;
    private static final ConfigSpec.BooleanValue METRIA_NIGHT_STALKER;
    private static final ConfigSpec.DoubleValue METRIA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue METRIA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue METRIA_ARMOR;
    private static final ConfigSpec.BooleanValue CERATO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue CERATO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue CERATO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue CERATO_WATER_AMBUSH;
    private static final ConfigSpec.BooleanValue CERATO_FISHING;
    private static final ConfigSpec.BooleanValue CERATO_BLADE_TEETH;
    private static final ConfigSpec.BooleanValue CERATO_OSTEODERMS;
    private static final ConfigSpec.BooleanValue CERATO_RIVALRY;
    private static final ConfigSpec.BooleanValue CERATO_FEARS_SPINOSAURUS;
    private static final ConfigSpec.BooleanValue CERATO_FEARS_LAVA;
    private static final ConfigSpec.BooleanValue CERATO_STAMPEDE;
    private static final ConfigSpec.BooleanValue CERATO_CALM_WHEN_FED;
    private static final ConfigSpec.DoubleValue CERATO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CERATO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CERATO_ARMOR;
    private static final ConfigSpec.BooleanValue HERRERA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue HERRERA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue HERRERA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue HERRERA_POUNCE;
    private static final ConfigSpec.BooleanValue HERRERA_JAW_GRIP;
    private static final ConfigSpec.BooleanValue HERRERA_HAND_CLAWS;
    private static final ConfigSpec.BooleanValue HERRERA_COVER_AMBUSH;
    private static final ConfigSpec.BooleanValue HERRERA_NIGHT_HUNTER;
    private static final ConfigSpec.BooleanValue HERRERA_SOLITARY;
    private static final ConfigSpec.BooleanValue SMILO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SMILO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue SMILO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SMILO_POUNCE;
    private static final ConfigSpec.BooleanValue SMILO_PIN_AND_STAB;
    private static final ConfigSpec.BooleanValue SMILO_SABRE_BLEEDING;
    private static final ConfigSpec.BooleanValue SMILO_BROKEN_SABRES;
    private static final ConfigSpec.BooleanValue SMILO_COVER_AMBUSH;
    private static final ConfigSpec.BooleanValue SMILO_PRIDES;
    private static final ConfigSpec.BooleanValue SMILO_PRIDE_HUNTING;
    private static final ConfigSpec.BooleanValue SMILO_PRIDE_CARE;
    private static final ConfigSpec.BooleanValue SMILO_COLD_ADAPTED;
    private static final ConfigSpec.DoubleValue SMILO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SMILO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SMILO_ARMOR;
    private static final ConfigSpec.DoubleValue HERRERA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue HERRERA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue HERRERA_ARMOR;
    // Majungasaurus
    private static final ConfigSpec.BooleanValue MAJUNGA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue MAJUNGA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue MAJUNGA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MAJUNGA_BITE_AND_HOLD;
    private static final ConfigSpec.BooleanValue MAJUNGA_CANNIBALISM;
    private static final ConfigSpec.BooleanValue MAJUNGA_HORN_DISPLAY;
    private static final ConfigSpec.BooleanValue MAJUNGA_COVER_AMBUSH;
    private static final ConfigSpec.BooleanValue MAJUNGA_SAUROPOD_HUNTER;
    private static final ConfigSpec.DoubleValue MAJUNGA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MAJUNGA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MAJUNGA_ARMOR;
    private static final ConfigSpec.BooleanValue SUCHO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SUCHO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue SUCHO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SUCHO_FISHING;
    private static final ConfigSpec.BooleanValue SUCHO_WATER_SNAP;
    private static final ConfigSpec.BooleanValue SUCHO_THUMB_CLAWS;
    private static final ConfigSpec.BooleanValue SUCHO_GIVES_WAY;
    private static final ConfigSpec.DoubleValue SUCHO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SUCHO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SUCHO_ARMOR;
    private static final ConfigSpec.BooleanValue TRIKE_TERRITORIAL;
    private static final ConfigSpec.DoubleValue TRIKE_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue TRIKE_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TRIKE_SICKNESS;
    private static final ConfigSpec.DoubleValue TRIKE_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TRIKE_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TRIKE_ARMOR;
    private static final ConfigSpec.BooleanValue GALLI_STAMPEDE;
    private static final ConfigSpec.BooleanValue GALLI_TRAMPLE;
    private static final ConfigSpec.DoubleValue GALLI_TRAMPLE_DAMAGE;
    private static final ConfigSpec.BooleanValue GALLI_PACE_RIDERS;
    private static final ConfigSpec.BooleanValue GALLI_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue GALLI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue GALLI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue GALLI_ARMOR;
    // [kairuku]
    private static final ConfigSpec.BooleanValue KAIRU_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue KAIRU_SWIMMING;
    private static final ConfigSpec.BooleanValue KAIRU_PORPOISING;
    private static final ConfigSpec.BooleanValue KAIRU_SLIDING;
    private static final ConfigSpec.BooleanValue KAIRU_FISHING;
    private static final ConfigSpec.BooleanValue KAIRU_COLONY;
    private static final ConfigSpec.BooleanValue KAIRU_BROODING;
    private static final ConfigSpec.BooleanValue KAIRU_WARMTH;
    private static final ConfigSpec.DoubleValue KAIRU_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue KAIRU_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue KAIRU_ARMOR;
    // [ornithomimus]
    private static final ConfigSpec.BooleanValue ORNI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ORNI_SWERVE;
    private static final ConfigSpec.BooleanValue ORNI_WING_DISPLAY;
    private static final ConfigSpec.BooleanValue ORNI_CORNERED_KICK;
    private static final ConfigSpec.BooleanValue ORNI_FORAGING;
    private static final ConfigSpec.DoubleValue ORNI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ORNI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ORNI_ARMOR;
    private static final ConfigSpec.BooleanValue PACHY_TERRITORIAL;
    private static final ConfigSpec.DoubleValue PACHY_WARN_RADIUS;
    private static final ConfigSpec.DoubleValue PACHY_RAM_KNOCKBACK;
    private static final ConfigSpec.BooleanValue PACHY_RAM_VEHICLES;
    private static final ConfigSpec.BooleanValue PACHY_RAM_WALLS;
    private static final ConfigSpec.BooleanValue PACHY_CONTESTS;
    private static final ConfigSpec.DoubleValue PACHY_DOME_PROTECTION;
    private static final ConfigSpec.BooleanValue PACHY_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue PACHY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PACHY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PACHY_ARMOR;
    private static final ConfigSpec.BooleanValue PACHY_BARRIER_RAM;
    private static final ConfigSpec.IntValue PACHY_GRUDGE_SECONDS;
    private static final ConfigSpec.BooleanValue PACHY_TAUNT_BY_PROJECTILES;
    private static final ConfigSpec.BooleanValue PACHY_HEARS_NOISES;
    private static final ConfigSpec.IntValue PACHY_NOISE_RANGE;
    private static final ConfigSpec.IntValue PACHY_NOISE_CALL_COOLDOWN;
    private static final ConfigSpec.BooleanValue PACHY_RAM_IRON_DOORS;
    private static final ConfigSpec.DoubleValue PACHY_BARRIER_TOUGHNESS;
    private static final ConfigSpec.BooleanValue PACHY_BARRIER_DROPS;
    private static final ConfigSpec.IntValue PACHY_FUTILE_RAMS;
    private static final ConfigSpec.BooleanValue CHILE_BLUFF;
    private static final ConfigSpec.DoubleValue CHILE_BLUFF_CHANCE;
    private static final ConfigSpec.BooleanValue CHILE_SWIPE;
    private static final ConfigSpec.IntValue CHILE_HERD_SIZE;
    private static final ConfigSpec.BooleanValue CHILE_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue CHILE_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CHILE_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CHILE_ARMOR;
    // [mussaurus]
    private static final ConfigSpec.BooleanValue MUSS_NATURAL_BREEDING;
    private static final ConfigSpec.IntValue MUSS_HERD_SIZE;
    private static final ConfigSpec.DoubleValue MUSS_CRECHE_RADIUS;
    private static final ConfigSpec.BooleanValue MUSS_COLONY_NESTING;
    private static final ConfigSpec.BooleanValue MUSS_REARING_DISPLAY;
    private static final ConfigSpec.BooleanValue MUSS_THUMB_CLAW_BLEEDS;
    private static final ConfigSpec.DoubleValue MUSS_HATCHLING_SPEED;
    private static final ConfigSpec.DoubleValue MUSS_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MUSS_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MUSS_ARMOR;
    private static final ConfigSpec.BooleanValue THERI_TERRITORIAL;
    private static final ConfigSpec.DoubleValue THERI_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue THERI_MOVEMENT_VISION;
    private static final ConfigSpec.BooleanValue THERI_CLAWS_BLEED;
    private static final ConfigSpec.BooleanValue THERI_IMPALE;
    private static final ConfigSpec.BooleanValue THERI_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue THERI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue THERI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue THERI_ARMOR;
    private static final ConfigSpec.BooleanValue STEGO_GUARDS_CALVES;
    private static final ConfigSpec.DoubleValue STEGO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue STEGO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue STEGO_STARTLE;
    private static final ConfigSpec.BooleanValue STEGO_PLATE_FLUSH;
    private static final ConfigSpec.BooleanValue STEGO_THAGOMIZER_BLEEDS;
    private static final ConfigSpec.BooleanValue STEGO_SICKNESS;
    private static final ConfigSpec.DoubleValue STEGO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue STEGO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue STEGO_ARMOR;
    private static final ConfigSpec.BooleanValue STYRACO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue STYRACO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue STYRACO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue STYRACO_CALF_RING;
    private static final ConfigSpec.BooleanValue STYRACO_SPIKED_FRILL;
    private static final ConfigSpec.DoubleValue STYRACO_SPIKE_DAMAGE;
    private static final ConfigSpec.BooleanValue STYRACO_GORE_BLEEDS;
    private static final ConfigSpec.BooleanValue STYRACO_INTIMIDATION;
    private static final ConfigSpec.BooleanValue STYRACO_MIXED_HERDS;
    private static final ConfigSpec.DoubleValue STYRACO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue STYRACO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue STYRACO_ARMOR;
    private static final ConfigSpec.BooleanValue SINO_TERRITORIAL;
    private static final ConfigSpec.DoubleValue SINO_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue SINO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SINO_CALF_RING;
    private static final ConfigSpec.BooleanValue SINO_FOOD_CALMS;
    private static final ConfigSpec.BooleanValue SINO_CURIOUS;
    private static final ConfigSpec.BooleanValue SINO_BREAK_FREE;
    private static final ConfigSpec.BooleanValue SINO_CROWN_SHIELD;
    private static final ConfigSpec.BooleanValue SINO_STAMPEDE;
    private static final ConfigSpec.BooleanValue SINO_FEARS_FIRE;
    private static final ConfigSpec.BooleanValue SINO_MIXED_HERDS;
    private static final ConfigSpec.DoubleValue SINO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SINO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SINO_ARMOR;
    private static final ConfigSpec.BooleanValue ANKY_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ANKY_HUNKER;
    private static final ConfigSpec.BooleanValue ANKY_CAN_BE_FLIPPED;
    private static final ConfigSpec.BooleanValue ANKY_CLUB_BREAKS_BONES;
    private static final ConfigSpec.BooleanValue ANKY_STAMPEDE;
    private static final ConfigSpec.BooleanValue ANKY_CLUB_CONTESTS;
    private static final ConfigSpec.DoubleValue ANKY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ANKY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ANKY_ARMOR;
    // [paraceratherium]
    private static final ConfigSpec.BooleanValue PARACER_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue PARACER_PROTECTIVE_MOTHERS;
    private static final ConfigSpec.DoubleValue PARACER_WARN_RADIUS;
    private static final ConfigSpec.BooleanValue PARACER_CALF_SHELTER;
    private static final ConfigSpec.BooleanValue PARACER_NECK_FIGHTS;
    private static final ConfigSpec.BooleanValue PARACER_STOMP;
    private static final ConfigSpec.BooleanValue PARACER_DUST_BATHS;
    private static final ConfigSpec.BooleanValue PARACER_DROUGHT_HARDY;
    private static final ConfigSpec.BooleanValue PARACER_TAMING;
    private static final ConfigSpec.IntValue PARACER_TAME_FEEDINGS;
    private static final ConfigSpec.BooleanValue PARACER_RIDING;
    private static final ConfigSpec.BooleanValue PARACER_CHARGE_KNOCK;
    private static final ConfigSpec.DoubleValue PARACER_CALF_GROWTH_DAYS;
    private static final ConfigSpec.DoubleValue PARACER_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PARACER_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PARACER_ARMOR;
    // [vectipelta]
    private static final ConfigSpec.BooleanValue VECTI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue VECTI_CROUCH;
    private static final ConfigSpec.BooleanValue VECTI_CAN_BE_FLIPPED;
    private static final ConfigSpec.BooleanValue VECTI_SPIKES;
    private static final ConfigSpec.DoubleValue VECTI_SPIKE_DAMAGE;
    private static final ConfigSpec.BooleanValue VECTI_FLANK_SWING;
    private static final ConfigSpec.BooleanValue VECTI_TAIL_BLEEDS;
    private static final ConfigSpec.IntValue VECTI_GROUP_SIZE;
    private static final ConfigSpec.DoubleValue VECTI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue VECTI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue VECTI_ARMOR;
    private static final ConfigSpec.DoubleValue HADRO_ALARM_RADIUS;
    private static final ConfigSpec.BooleanValue HADRO_ALARM_MESSAGES;
    private static final ConfigSpec.BooleanValue HADRO_TRAMPLE;
    private static final ConfigSpec.BooleanValue PARA_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue PARA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PARA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PARA_ARMOR;
    private static final ConfigSpec.BooleanValue CORY_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue CORY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CORY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CORY_ARMOR;
    private static final ConfigSpec.DoubleValue CORY_BOOM_RADIUS;
    private static final ConfigSpec.BooleanValue CORY_CREST_DISPLAY;
    private static final ConfigSpec.BooleanValue CORY_WATER_REFUGE;
    private static final ConfigSpec.BooleanValue EDMONTO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue EDMONTO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue EDMONTO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue EDMONTO_ARMOR;
    private static final ConfigSpec.BooleanValue EDMONTO_COMB_DISPLAY;
    private static final ConfigSpec.BooleanValue EDMONTO_STANDOFF;
    private static final ConfigSpec.DoubleValue EDMONTO_TAIL_BITE;
    private static final ConfigSpec.BooleanValue EDMONTO_MIGRATION;
    private static final ConfigSpec.DoubleValue EDMONTO_MIGRATION_DAYS;
    private static final ConfigSpec.DoubleValue EDMONTO_MIGRATION_DISTANCE;
    private static final ConfigSpec.BooleanValue EDMONTO_WATER_REFUGE;
    private static final ConfigSpec.BooleanValue LAMBEO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue LAMBEO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue LAMBEO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue LAMBEO_ARMOR;
    private static final ConfigSpec.BooleanValue LAMBEO_SENTINELS;
    private static final ConfigSpec.DoubleValue LAMBEO_SENTINEL_RANGE;
    private static final ConfigSpec.IntValue LAMBEO_SENTINEL_HERD;
    private static final ConfigSpec.IntValue LAMBEO_WATCH_SECONDS;
    private static final ConfigSpec.BooleanValue LAMBEO_MOBBING;
    private static final ConfigSpec.BooleanValue LAMBEO_WATER_REFUGE;
    private static final ConfigSpec.BooleanValue SAUROPOD_REARING;
    private static final ConfigSpec.BooleanValue SAUROPOD_SNEEZE;
    private static final ConfigSpec.BooleanValue SAUROPOD_TRAMPLE;
    private static final ConfigSpec.BooleanValue BRACHIO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue BRACHIO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue BRACHIO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue BRACHIO_ARMOR;
    private static final ConfigSpec.BooleanValue DIPLO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue DIPLO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DIPLO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DIPLO_ARMOR;
    private static final ConfigSpec.BooleanValue DIPLO_WHIP_CRACK;
    private static final ConfigSpec.BooleanValue DIPLO_WARNING_CRACK;
    private static final ConfigSpec.BooleanValue DIPLO_SWEEP_FEEDING;
    private static final ConfigSpec.BooleanValue DIPLO_HATCHLINGS_HIDE;
    private static final ConfigSpec.BooleanValue ANKYDOC_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue ANKYDOC_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ANKYDOC_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ANKYDOC_ARMOR;
    private static final ConfigSpec.BooleanValue ANKYDOC_CLUB_BREAKS_BONES;
    private static final ConfigSpec.BooleanValue ANKYDOC_SPIKES;
    private static final ConfigSpec.DoubleValue ANKYDOC_SPIKE_DAMAGE;
    private static final ConfigSpec.BooleanValue ANKYDOC_WARNING_SWING;
    private static final ConfigSpec.BooleanValue ANKYDOC_GROUND_SHAKE;
    private static final ConfigSpec.BooleanValue MAMEN_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue MAMEN_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MAMEN_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MAMEN_ARMOR;
    private static final ConfigSpec.BooleanValue MAMEN_REACH_FEEDING;
    private static final ConfigSpec.BooleanValue MAMEN_TAIL_CLUB;
    private static final ConfigSpec.BooleanValue MAMEN_SENTINEL;
    private static final ConfigSpec.BooleanValue MAMEN_ROUNDUP_PANIC;
    private static final ConfigSpec.BooleanValue MAMEN_CALVES_SHELTER;
    private static final ConfigSpec.BooleanValue APATO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue APATO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue APATO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue APATO_ARMOR;
    private static final ConfigSpec.BooleanValue APATO_TAIL_CRACK;
    private static final ConfigSpec.BooleanValue APATO_MOURNING;
    private static final ConfigSpec.BooleanValue APATO_STAMPEDE;
    private static final ConfigSpec.BooleanValue APATO_CALF_RING;
    private static final ConfigSpec.BooleanValue CAMARA_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue CAMARA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CAMARA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CAMARA_ARMOR;
    private static final ConfigSpec.BooleanValue CAMARA_MIGRATION;
    private static final ConfigSpec.BooleanValue CAMARA_TOUGH_DIET;
    private static final ConfigSpec.BooleanValue CAMARA_HATCHLINGS_HIDE;
    private static final ConfigSpec.BooleanValue CAMARA_CALF_RING;
    private static final ConfigSpec.BooleanValue CAMARA_STOMP_BREAKS_BONES;
    private static final ConfigSpec.BooleanValue NIGER_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue NIGER_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue NIGER_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue NIGER_ARMOR;
    private static final ConfigSpec.BooleanValue NIGER_MOWING;
    private static final ConfigSpec.BooleanValue NIGER_SHEDS_TEETH;
    private static final ConfigSpec.BooleanValue NIGER_WATER_REFUGE;
    private static final ConfigSpec.BooleanValue DREAD_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue DREAD_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DREAD_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DREAD_ARMOR;
    private static final ConfigSpec.BooleanValue DREAD_FEARS_NOTHING;
    private static final ConfigSpec.BooleanValue DREAD_OSTEODERMS;
    private static final ConfigSpec.BooleanValue DREAD_TAIL_SWIPE;
    private static final ConfigSpec.BooleanValue DREAD_GROUND_SHAKE;
    private static final ConfigSpec.BooleanValue DREAD_FOREST_TRAMPLING;
    private static final ConfigSpec.BooleanValue DREAD_BIG_APPETITE;
    private static final ConfigSpec.BooleanValue DREAD_THROAT_DISPLAY;
    private static final ConfigSpec.BooleanValue DREAD_WARM_NESTS;
    // [patagotitan]
    private static final ConfigSpec.BooleanValue PATAGO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue PATAGO_INFRASOUND;
    private static final ConfigSpec.BooleanValue PATAGO_MIGRATION;
    private static final ConfigSpec.BooleanValue PATAGO_TITANIC_STOMP;
    private static final ConfigSpec.BooleanValue PATAGO_GROUND_SHAKE;
    private static final ConfigSpec.BooleanValue PATAGO_FOREST_TRAMPLING;
    private static final ConfigSpec.BooleanValue PATAGO_HATCHLINGS_HIDE;
    private static final ConfigSpec.BooleanValue PATAGO_GUARDIAN_PARENTS;
    private static final ConfigSpec.BooleanValue PATAGO_TAIL_SWIPE;
    private static final ConfigSpec.BooleanValue PATAGO_LONG_LIVED;
    private static final ConfigSpec.DoubleValue PATAGO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PATAGO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PATAGO_ARMOR;
    private static final ConfigSpec.DoubleValue PATAGO_INFRASOUND_RANGE;
    private static final ConfigSpec.BooleanValue MOSA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue MOSA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue MOSA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MOSA_BREACH;
    private static final ConfigSpec.BooleanValue MOSA_DRAG_UNDER;
    private static final ConfigSpec.BooleanValue MOSA_BOATS;
    private static final ConfigSpec.BooleanValue MOSA_BREAK_BOATS;
    private static final ConfigSpec.BooleanValue MOSA_BLOOD_SCENT;
    private static final ConfigSpec.BooleanValue MOSA_STRANDING;
    private static final ConfigSpec.DoubleValue MOSA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MOSA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MOSA_ARMOR;
    private static final ConfigSpec.BooleanValue MOSA_AMBUSH;
    private static final ConfigSpec.BooleanValue MOSA_EDGE_LUNGE;
    private static final ConfigSpec.DoubleValue MOSA_LEAP_CHANCE;
    private static final ConfigSpec.DoubleValue MOSA_AMBUSH_DAMAGE;
    private static final ConfigSpec.DoubleValue MOSA_PLAYER_HIT_CAP;
    private static final ConfigSpec.DoubleValue MOSA_DRAG_SECONDS;
    private static final ConfigSpec.BooleanValue DUNK_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DUNK_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue DUNK_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DUNK_ARMOUR_CRUSH;
    private static final ConfigSpec.BooleanValue DUNK_SHIELD_BREAK;
    private static final ConfigSpec.BooleanValue DUNK_SUCTION;
    private static final ConfigSpec.BooleanValue DUNK_ARMOURED_HEAD;
    private static final ConfigSpec.BooleanValue DUNK_BITE_BOATS;
    private static final ConfigSpec.BooleanValue DUNK_BOLUSES;
    private static final ConfigSpec.BooleanValue DUNK_CANNIBALISM;
    private static final ConfigSpec.BooleanValue DUNK_SUFFOCATES;
    private static final ConfigSpec.DoubleValue DUNK_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DUNK_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DUNK_ARMOR;
    private static final ConfigSpec.BooleanValue LIVY_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue LIVY_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue LIVY_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue LIVY_ECHOLOCATION;
    private static final ConfigSpec.DoubleValue LIVY_ECHO_RANGE;
    private static final ConfigSpec.BooleanValue LIVY_ECHO_REVEAL;
    private static final ConfigSpec.BooleanValue LIVY_STUN_CLICK;
    private static final ConfigSpec.BooleanValue LIVY_HEAD_RAM;
    private static final ConfigSpec.DoubleValue LIVY_RAM_DAMAGE;
    private static final ConfigSpec.BooleanValue LIVY_BREAK_BOATS;
    private static final ConfigSpec.BooleanValue LIVY_DRAG_UNDER;
    private static final ConfigSpec.DoubleValue LIVY_DRAG_SECONDS;
    private static final ConfigSpec.BooleanValue LIVY_TEARING_BITE;
    private static final ConfigSpec.BooleanValue LIVY_PODS;
    private static final ConfigSpec.BooleanValue LIVY_FIGHTS_MOSASAURUS;
    private static final ConfigSpec.BooleanValue LIVY_BREACHING;
    private static final ConfigSpec.IntValue LIVY_BREATH_SECONDS;
    private static final ConfigSpec.BooleanValue LIVY_STRANDING;
    private static final ConfigSpec.DoubleValue LIVY_PLAYER_HIT_CAP;
    private static final ConfigSpec.DoubleValue LIVY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue LIVY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue LIVY_ARMOR;
    private static final ConfigSpec.BooleanValue TEMP_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue TEMP_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue TEMP_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TEMP_FLIGHT;
    private static final ConfigSpec.BooleanValue TEMP_PACK_CALLS;
    private static final ConfigSpec.BooleanValue TEMP_SNATCH;
    private static final ConfigSpec.BooleanValue TEMP_SNATCH_PLAYERS;
    private static final ConfigSpec.DoubleValue TEMP_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TEMP_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TEMP_ARMOR;
    private static final ConfigSpec.BooleanValue COMPY_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue COMPY_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue COMPY_TAMING;
    private static final ConfigSpec.BooleanValue COMPY_VENOM;
    private static final ConfigSpec.BooleanValue COMPY_FETCH;
    private static final ConfigSpec.BooleanValue COMPY_SENTINEL;
    private static final ConfigSpec.BooleanValue COMPY_HOARDING;
    private static final ConfigSpec.DoubleValue COMPY_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue COMPY_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue COMPY_ARMOR;
    private static final ConfigSpec.BooleanValue HYPSI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue HYPSI_TAMING;
    private static final ConfigSpec.BooleanValue HYPSI_ZIGZAG;
    private static final ConfigSpec.BooleanValue HYPSI_HERD_ALARM;
    private static final ConfigSpec.BooleanValue HYPSI_RUNNING_MATE;
    private static final ConfigSpec.BooleanValue HYPSI_FORAGING;
    private static final ConfigSpec.BooleanValue HYPSI_PATHFINDER;
    private static final ConfigSpec.BooleanValue HYPSI_CROP_RAIDING;
    private static final ConfigSpec.DoubleValue HYPSI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue HYPSI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue HYPSI_ARMOR;
    private static final ConfigSpec.BooleanValue LEAELLYN_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue LEAELLYN_TAMING;
    private static final ConfigSpec.BooleanValue LEAELLYN_COLD_RESISTANT;
    private static final ConfigSpec.BooleanValue LEAELLYN_NIGHT_EYES;
    private static final ConfigSpec.BooleanValue LEAELLYN_CLAN_ALARM;
    private static final ConfigSpec.BooleanValue LEAELLYN_DODGE;
    private static final ConfigSpec.BooleanValue LEAELLYN_SNOW_GRAZING;
    private static final ConfigSpec.BooleanValue LEAELLYN_STORM_REST;
    private static final ConfigSpec.BooleanValue LEAELLYN_WARMTH;
    private static final ConfigSpec.BooleanValue LEAELLYN_NIGHT_WATCH;
    private static final ConfigSpec.DoubleValue LEAELLYN_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue LEAELLYN_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue LEAELLYN_ARMOR;
    // [leptictidium]
    private static final ConfigSpec.BooleanValue LEPTI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue LEPTI_TAMING;
    private static final ConfigSpec.BooleanValue LEPTI_SKITTISH;
    private static final ConfigSpec.BooleanValue LEPTI_FORAGING;
    private static final ConfigSpec.BooleanValue LEPTI_DODGE;
    private static final ConfigSpec.BooleanValue LEPTI_SNUFFLER;
    private static final ConfigSpec.IntValue LEPTI_SNUFFLE_RANGE;
    private static final ConfigSpec.BooleanValue LEPTI_PEST_CONTROL;
    private static final ConfigSpec.DoubleValue LEPTI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue LEPTI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue LEPTI_ARMOR;
    // [dodo]
    private static final ConfigSpec.BooleanValue DODO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DODO_TAMING;
    private static final ConfigSpec.BooleanValue DODO_NAIVE;
    private static final ConfigSpec.BooleanValue DODO_CLUMSY;
    private static final ConfigSpec.BooleanValue DODO_MELON_CRAZE;
    private static final ConfigSpec.BooleanValue DODO_WING_DISPLAY;
    private static final ConfigSpec.BooleanValue DODO_LAYS_EGGS;
    private static final ConfigSpec.BooleanValue DODO_GARDENER;
    private static final ConfigSpec.BooleanValue DODO_GIZZARD_SOWN;
    private static final ConfigSpec.DoubleValue DODO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DODO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DODO_ARMOR;
    private static final ConfigSpec.BooleanValue MICRO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MICRO_TAMING;
    private static final ConfigSpec.BooleanValue MICRO_GLIDING;
    private static final ConfigSpec.BooleanValue MICRO_CLIMBING;
    private static final ConfigSpec.BooleanValue MICRO_SHOULDER;
    private static final ConfigSpec.BooleanValue MICRO_OWNER_GLIDE;
    private static final ConfigSpec.BooleanValue MICRO_SCOUT;
    private static final ConfigSpec.BooleanValue MICRO_HOARDING;
    private static final ConfigSpec.BooleanValue MICRO_LANTERNS;
    private static final ConfigSpec.DoubleValue MICRO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MICRO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MICRO_ARMOR;
    private static final ConfigSpec.BooleanValue PROTO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue PROTO_TAMING;
    private static final ConfigSpec.BooleanValue PROTO_BEAK_LOCK;
    private static final ConfigSpec.BooleanValue PROTO_GUARD;
    private static final ConfigSpec.BooleanValue PROTO_DIGGING;
    private static final ConfigSpec.BooleanValue PROTO_EXCAVATING;
    private static final ConfigSpec.BooleanValue PROTO_GRAZING;
    private static final ConfigSpec.DoubleValue PROTO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PROTO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PROTO_ARMOR;
    private static final ConfigSpec.BooleanValue MICROCERA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue MICROCERA_TAMING;
    private static final ConfigSpec.BooleanValue MICROCERA_SCATTER;
    private static final ConfigSpec.BooleanValue MICROCERA_LITTER;
    private static final ConfigSpec.BooleanValue MICROCERA_FORAGING;
    private static final ConfigSpec.BooleanValue MICROCERA_PICK_FLOWERS;
    private static final ConfigSpec.BooleanValue MICROCERA_EARLY_WARNING;
    private static final ConfigSpec.BooleanValue MICROCERA_DECOY;
    private static final ConfigSpec.DoubleValue MICROCERA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue MICROCERA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue MICROCERA_ARMOR;
    private static final ConfigSpec.BooleanValue PTERO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue PTERO_SNATCH;
    private static final ConfigSpec.BooleanValue PTERO_SNATCH_PLAYERS;
    private static final ConfigSpec.BooleanValue PTERO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue PTERO_TAMING;
    private static final ConfigSpec.BooleanValue PTERO_RIDING;
    private static final ConfigSpec.BooleanValue PTERO_SAFE_DISMOUNT;
    private static final ConfigSpec.BooleanValue PTERO_FISHING;
    private static final ConfigSpec.DoubleValue PTERO_STAMINA;
    private static final ConfigSpec.DoubleValue PTERO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PTERO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PTERO_ARMOR;
    private static final ConfigSpec.BooleanValue QUETZ_ATTACK_AIRCRAFT;
    private static final ConfigSpec.BooleanValue QUETZ_BREAK_ELYTRA;
    private static final ConfigSpec.BooleanValue QUETZ_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue QUETZ_SWALLOW_WHOLE;
    private static final ConfigSpec.BooleanValue QUETZ_DISPLAYS;
    private static final ConfigSpec.BooleanValue QUETZ_SNATCH;
    private static final ConfigSpec.BooleanValue QUETZ_SNATCH_PLAYERS;
    private static final ConfigSpec.BooleanValue QUETZ_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue QUETZ_SOARING_RANGE;
    private static final ConfigSpec.DoubleValue QUETZ_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue QUETZ_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue QUETZ_ARMOR;
    private static final ConfigSpec.BooleanValue DIMORPH_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DIMORPH_FLOCK_MOBBING;
    private static final ConfigSpec.BooleanValue DIMORPH_TACKLE;
    private static final ConfigSpec.BooleanValue DIMORPH_FLIGHT;
    private static final ConfigSpec.BooleanValue DIMORPH_CLIMBING;
    private static final ConfigSpec.BooleanValue DIMORPH_FISHING;
    private static final ConfigSpec.BooleanValue DIMORPH_SNATCH;
    private static final ConfigSpec.DoubleValue DIMORPH_STAMINA_COST;
    private static final ConfigSpec.BooleanValue DIMORPH_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue DIMORPH_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DIMORPH_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DIMORPH_ARMOR;
    // [ludodactylus]
    private static final ConfigSpec.BooleanValue LUDO_NEST_DEFENCE;
    private static final ConfigSpec.BooleanValue LUDO_COLONY_MOBBING;
    private static final ConfigSpec.BooleanValue LUDO_FLIGHT;
    private static final ConfigSpec.BooleanValue LUDO_FISHING;
    private static final ConfigSpec.BooleanValue LUDO_SNATCH;
    private static final ConfigSpec.BooleanValue LUDO_CREST_DISPLAY;
    private static final ConfigSpec.BooleanValue LUDO_LEAF_COUGH;
    private static final ConfigSpec.BooleanValue LUDO_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue LUDO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue LUDO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue LUDO_ARMOR;
    private static final ConfigSpec.BooleanValue CEARA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue CEARA_COLONY_MOBBING;
    private static final ConfigSpec.BooleanValue CEARA_FLIGHT;
    private static final ConfigSpec.BooleanValue CEARA_FISHING;
    private static final ConfigSpec.BooleanValue CEARA_SNATCH;
    private static final ConfigSpec.DoubleValue CEARA_STAMINA_COST;
    private static final ConfigSpec.BooleanValue CEARA_NATURAL_BREEDING;
    private static final ConfigSpec.DoubleValue CEARA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue CEARA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue CEARA_ARMOR;
    private static final ConfigSpec.BooleanValue OVI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue OVI_TAMING;
    private static final ConfigSpec.BooleanValue OVI_RAID_NESTS;
    private static final ConfigSpec.BooleanValue OVI_FLOCK_CALLS;
    private static final ConfigSpec.BooleanValue OVI_FEATHERS;
    private static final ConfigSpec.DoubleValue OVI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue OVI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue OVI_ARMOR;
    private static final ConfigSpec.BooleanValue DIMETRO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DIMETRO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue DIMETRO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DIMETRO_SUN_WARMTH;
    private static final ConfigSpec.BooleanValue DIMETRO_SAIL_DISPLAY;
    private static final ConfigSpec.DoubleValue DIMETRO_TERRITORY_RADIUS;
    private static final ConfigSpec.BooleanValue DIMETRO_AMBUSH;
    private static final ConfigSpec.BooleanValue DIMETRO_FISHING;
    private static final ConfigSpec.BooleanValue DIMETRO_TWO_KINDS_OF_TEETH;
    private static final ConfigSpec.BooleanValue DIMETRO_CANNIBALISM;
    private static final ConfigSpec.BooleanValue DIMETRO_HUDDLE;
    private static final ConfigSpec.DoubleValue DIMETRO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DIMETRO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DIMETRO_ARMOR;
    // [deinosuchus]
    private static final ConfigSpec.BooleanValue DSUCH_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue DSUCH_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue DSUCH_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue DSUCH_AMBUSH;
    private static final ConfigSpec.BooleanValue DSUCH_DEATH_ROLL;
    private static final ConfigSpec.BooleanValue DSUCH_DROWN_PREY;
    private static final ConfigSpec.BooleanValue DSUCH_SHELL_CRUSHER;
    private static final ConfigSpec.BooleanValue DSUCH_BASKING;
    private static final ConfigSpec.BooleanValue DSUCH_BELLOW;
    private static final ConfigSpec.BooleanValue DSUCH_NEST_GUARD;
    private static final ConfigSpec.BooleanValue DSUCH_NEST_MOUND;
    private static final ConfigSpec.BooleanValue DSUCH_FISHING;
    private static final ConfigSpec.DoubleValue DSUCH_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue DSUCH_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue DSUCH_ARMOR;
    // [postosuchus]
    private static final ConfigSpec.BooleanValue POSTO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue POSTO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue POSTO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue POSTO_COVER_AMBUSH;
    private static final ConfigSpec.BooleanValue POSTO_GRAB_AND_SHAKE;
    private static final ConfigSpec.BooleanValue POSTO_REARING;
    private static final ConfigSpec.BooleanValue POSTO_DOMINANCE_FIGHTS;
    private static final ConfigSpec.BooleanValue POSTO_SCENT_MARKING;
    private static final ConfigSpec.IntValue POSTO_TERRITORY_RADIUS;
    private static final ConfigSpec.BooleanValue POSTO_SCATTERS_PACKS;
    private static final ConfigSpec.BooleanValue POSTO_HERD_STRAGGLERS;
    private static final ConfigSpec.BooleanValue POSTO_DROUGHT;
    private static final ConfigSpec.DoubleValue POSTO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue POSTO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue POSTO_ARMOR;
    // [beelzebufo]
    private static final ConfigSpec.BooleanValue BEELZ_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue BEELZ_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue BEELZ_NATURAL_BREEDING;
    private static final ConfigSpec.IntValue BEELZ_GROUP_FOR_PLAYERS;
    private static final ConfigSpec.BooleanValue BEELZ_AMBUSH;
    private static final ConfigSpec.BooleanValue BEELZ_LURE;
    private static final ConfigSpec.BooleanValue BEELZ_TONGUE;
    private static final ConfigSpec.BooleanValue BEELZ_CEMENTING_PASTE;
    private static final ConfigSpec.BooleanValue BEELZ_SWALLOW_WHOLE;
    private static final ConfigSpec.BooleanValue BEELZ_INFLATE;
    private static final ConfigSpec.BooleanValue BEELZ_HEAD_SHIELD;
    private static final ConfigSpec.BooleanValue BEELZ_CHORUS;
    private static final ConfigSpec.BooleanValue BEELZ_BITE_WHEN_HANDLED;
    private static final ConfigSpec.BooleanValue BEELZ_TADPOLES;
    private static final ConfigSpec.DoubleValue BEELZ_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue BEELZ_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue BEELZ_ARMOR;
    // [spinoraptor]
    private static final ConfigSpec.BooleanValue SPINOR_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue SPINOR_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue SPINOR_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue SPINOR_PACK_CALLS;
    private static final ConfigSpec.BooleanValue SPINOR_FISHING;
    private static final ConfigSpec.BooleanValue SPINOR_SAIL_DISPLAY;
    private static final ConfigSpec.BooleanValue SPINOR_SICKLE_CLAWS;
    private static final ConfigSpec.BooleanValue SPINOR_TOUGH_HIDE;
    private static final ConfigSpec.BooleanValue SPINOR_SOCIAL_NEEDS;
    private static final ConfigSpec.DoubleValue SPINOR_LONELY_MINUTES;
    private static final ConfigSpec.BooleanValue SPINOR_BREAK_OUT;
    private static final ConfigSpec.DoubleValue SPINOR_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue SPINOR_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue SPINOR_ARMOR;
    // [proceratosaurus]
    private static final ConfigSpec.BooleanValue PROCERA_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue PROCERA_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue PROCERA_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue PROCERA_SCISSOR_BITE;
    private static final ConfigSpec.BooleanValue PROCERA_POUNCE;
    private static final ConfigSpec.BooleanValue PROCERA_GROUP_HUNTING;
    private static final ConfigSpec.BooleanValue PROCERA_CREST_DISPLAY;
    private static final ConfigSpec.BooleanValue PROCERA_WARY;
    private static final ConfigSpec.DoubleValue PROCERA_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue PROCERA_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue PROCERA_ARMOR;
    // [achillobator]
    private static final ConfigSpec.BooleanValue ACHILLO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue ACHILLO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue ACHILLO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue ACHILLO_PACK_CALLS;
    private static final ConfigSpec.BooleanValue ACHILLO_LEADS_RAPTORS;
    private static final ConfigSpec.BooleanValue ACHILLO_HEAVY_POUNCE;
    private static final ConfigSpec.BooleanValue ACHILLO_SICKLE_CLAWS;
    private static final ConfigSpec.BooleanValue ACHILLO_DOMINANCE_FIGHTS;
    private static final ConfigSpec.BooleanValue ACHILLO_MATE_DISPLAY;
    private static final ConfigSpec.DoubleValue ACHILLO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue ACHILLO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue ACHILLO_ARMOR;
    // [titanis]
    private static final ConfigSpec.BooleanValue TITANIS_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue TITANIS_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue TITANIS_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TITANIS_HATCHET_STRIKES;
    private static final ConfigSpec.BooleanValue TITANIS_GRAB_AND_SLAM;
    private static final ConfigSpec.BooleanValue TITANIS_TALON_KICK;
    private static final ConfigSpec.BooleanValue TITANIS_GRASS_AMBUSH;
    private static final ConfigSpec.BooleanValue TITANIS_PAIR_HUNTING;
    private static final ConfigSpec.BooleanValue TITANIS_DISPLAY;
    private static final ConfigSpec.BooleanValue TITANIS_KILL_THIEF;
    private static final ConfigSpec.BooleanValue TITANIS_DUST_BATH;
    private static final ConfigSpec.DoubleValue TITANIS_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TITANIS_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TITANIS_ARMOR;
    // Hyaenodon
    private static final ConfigSpec.BooleanValue HYAENO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue HYAENO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue HYAENO_NATURAL_BREEDING;
    private static final ConfigSpec.IntValue HYAENO_PACK_FOR_PLAYERS;
    private static final ConfigSpec.BooleanValue HYAENO_PACK_HUNTING;
    private static final ConfigSpec.BooleanValue HYAENO_LUNGE;
    private static final ConfigSpec.BooleanValue HYAENO_BONE_CRUSHER;
    private static final ConfigSpec.BooleanValue HYAENO_SCAVENGING;
    private static final ConfigSpec.BooleanValue HYAENO_MOBBING;
    private static final ConfigSpec.BooleanValue HYAENO_PECKING_ORDER;
    private static final ConfigSpec.BooleanValue HYAENO_WHOOPS;
    private static final ConfigSpec.DoubleValue HYAENO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue HYAENO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue HYAENO_ARMOR;
    // [guanlong]
    private static final ConfigSpec.BooleanValue GUAN_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue GUAN_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue GUAN_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue GUAN_CREST_DISPLAY;
    private static final ConfigSpec.BooleanValue GUAN_FRAGILE_CREST;
    private static final ConfigSpec.BooleanValue GUAN_FAMILY_CALLS;
    private static final ConfigSpec.BooleanValue GUAN_POUNCE;
    private static final ConfigSpec.BooleanValue GUAN_SAUROPOD_WARY;
    private static final ConfigSpec.DoubleValue GUAN_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue GUAN_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue GUAN_ARMOR;
    private static final ConfigSpec.BooleanValue FOOD_CHAIN;
    private static final ConfigSpec.BooleanValue FC_HUNT_VANILLA;
    private static final ConfigSpec.BooleanValue FC_FIGHT_HOSTILES;
    private static final ConfigSpec.BooleanValue FC_VANILLA_REACT;
    private static final ConfigSpec.BooleanValue FC_VILLAGERS_PREY;
    private static final ConfigSpec.BooleanValue FC_FLIERS_MONSTERS;
    private static final ConfigSpec.BooleanValue AGG_CARNIVORES_PLAYERS;
    private static final ConfigSpec.IntValue AGG_SMALL_PACK;
    private static final ConfigSpec.DoubleValue AGG_SMALL_HURT;
    private static final ConfigSpec.DoubleValue AGG_STEALTH_FORGET;
    // [prey] (entity.sound.SoundResponse / PreyFright: what the prey and the big plant-eaters do about sounds)
    private static final ConfigSpec.BooleanValue PREY_FLEE_SOUNDS;
    private static final ConfigSpec.DoubleValue PREY_FLEE_MIN;
    private static final ConfigSpec.DoubleValue PREY_FLEE_MAX;
    private static final ConfigSpec.DoubleValue PREY_CALM_SECONDS;
    private static final ConfigSpec.DoubleValue PREY_ALARM_COOLDOWN;
    private static final ConfigSpec.BooleanValue PREY_HERD_ALARM;
    private static final ConfigSpec.BooleanValue VERBOSE_LOGGING;
    private static final ConfigSpec.BooleanValue HUNT_PACK;
    private static final ConfigSpec.BooleanValue HUNT_INTERCEPT;
    private static final ConfigSpec.BooleanValue HUNT_CORNERING;
    private static final ConfigSpec.BooleanValue HUNT_SMART_PREY;
    private static final ConfigSpec.DoubleValue HUNT_SEARCH_SECONDS;
    private static final ConfigSpec.DoubleValue HUNT_SIEGE_SECONDS;
    private static final ConfigSpec.BooleanValue HUNT_DEBUG_LOG;
    private static final ConfigSpec.BooleanValue GIVE_HANDBOOK;
    private static final ConfigSpec.BooleanValue DEBUG_TO_LATEST_LOG;

    // [utahraptor]
    private static final ConfigSpec.BooleanValue UTAH_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue UTAH_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue UTAH_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue UTAH_PACK_CALLS;
    private static final ConfigSpec.BooleanValue UTAH_PIN_PREY;
    private static final ConfigSpec.BooleanValue UTAH_SICKLE_CLAWS;
    private static final ConfigSpec.BooleanValue UTAH_TRAP_OPPORTUNIST;
    private static final ConfigSpec.BooleanValue UTAH_DOMINANCE_FIGHTS;
    private static final ConfigSpec.BooleanValue UTAH_MATE_DISPLAY;
    private static final ConfigSpec.BooleanValue UTAH_TAMING;
    private static final ConfigSpec.BooleanValue UTAH_RIDING;
    private static final ConfigSpec.DoubleValue UTAH_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue UTAH_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue UTAH_ARMOR;

    // [stygimoloch]
    private static final ConfigSpec.BooleanValue STYGI_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue STYGI_SPIKED_RAM;
    private static final ConfigSpec.BooleanValue STYGI_BOWLING_CHARGE;
    private static final ConfigSpec.BooleanValue STYGI_RESTLESS_CAPTIVE;
    private static final ConfigSpec.BooleanValue STYGI_CROWN_DISPLAY;
    private static final ConfigSpec.DoubleValue STYGI_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue STYGI_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue STYGI_ARMOR;

    // [brontosaurus]
    private static final ConfigSpec.BooleanValue BRONTO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue BRONTO_THUNDER_STOMP;
    private static final ConfigSpec.BooleanValue BRONTO_NECK_SLAM;
    private static final ConfigSpec.BooleanValue BRONTO_NECK_SPARRING;
    private static final ConfigSpec.BooleanValue BRONTO_INFRASOUND_CALL;
    private static final ConfigSpec.DoubleValue BRONTO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue BRONTO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue BRONTO_ARMOR;

    // [tarbosaurus]
    private static final ConfigSpec.BooleanValue TARBO_ATTACK_PLAYERS;
    private static final ConfigSpec.BooleanValue TARBO_ATTACK_VILLAGERS;
    private static final ConfigSpec.BooleanValue TARBO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue TARBO_LOCKING_BITE;
    private static final ConfigSpec.BooleanValue TARBO_SCENT_TRACKING;
    private static final ConfigSpec.BooleanValue TARBO_TYRANT_FEUD;
    private static final ConfigSpec.DoubleValue TARBO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue TARBO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue TARBO_ARMOR;

    // [iguanodon]
    private static final ConfigSpec.BooleanValue IGUANO_NATURAL_BREEDING;
    private static final ConfigSpec.BooleanValue IGUANO_THUMB_SPIKE;
    private static final ConfigSpec.BooleanValue IGUANO_STAND_TOGETHER;
    private static final ConfigSpec.BooleanValue IGUANO_MIGRATION;
    private static final ConfigSpec.DoubleValue IGUANO_MIGRATION_DAYS;
    private static final ConfigSpec.DoubleValue IGUANO_MAX_HEALTH;
    private static final ConfigSpec.DoubleValue IGUANO_ATTACK_DAMAGE;
    private static final ConfigSpec.DoubleValue IGUANO_ARMOR;

    // [flying_mounts]
    private static final ConfigSpec.BooleanValue FLYMOUNT_QUETZ_TAMING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_QUETZ_RIDING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_TROPEO_TAMING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_TROPEO_RIDING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_MOGA_TAMING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_MOGA_RIDING;
    private static final ConfigSpec.BooleanValue FLYMOUNT_TAKE_OFF;
    private static final ConfigSpec.DoubleValue FLYMOUNT_AIRBORNE;

    static {
        ConfigSpec.Builder b = new ConfigSpec.Builder();
        b.push("indominus_rex");
        ATTACK_PLAYERS = b.comment("Whether the Indominus rex hunts players.").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders (like players: on sight).").define("attackVillagers", true);
        BREAK_LEAVES = b.comment("Whether it smashes through leaves (also needs the mobGriefing gamerule).").define("breakLeaves", true);
        SMASH_BLOCKS = b.comment("Whether it smashes through weak blocks (glass, panes, wooden fences, gates and doors - the",
                "#prehistoricreborn:indominus_smashable block tag) while charging or hunting. Also needs mobGriefing.")
                .define("smashBlocks", true);
        NATURAL_BREEDING = b.comment("Whether well-fed adults breed on their own and lay eggs.").define("naturalBreeding", true);
        HEARING_RANGE = b.comment("How far it hears a normal-volume sound, in blocks (louder sounds carry further; vibrations",
                "such as footsteps or a snowball landing are limited to ~16 blocks by vanilla).").defineInRange("hearingRange", 24, 4, 64);
        EXPLOSION_HEARING_RANGE = b.comment("How far away it hears an explosion (TNT, creepers, other mods' bombs) and goes to look.")
                .defineInRange("explosionHearingRange", 250, 32, 512);
        MAX_HEALTH = b.comment("Max health of an adult (a hatchling gets the same; vanilla Ravager = 100, Warden = 500).")
                .defineInRange("maxHealth", 150.0D, 20.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (claw swipe x0.75, tail whip x0.8, stomp x1.0, headbutt x1.2; hatchlings x0.15).")
                .defineInRange("attackDamage", 14.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("tyrannosaurus_rex");
        TREX_ATTACK_PLAYERS = b.comment("Whether the T. rex attacks players on sight (it hunts animals only when hungry).").define("attackPlayers", true);
        TREX_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders on sight.").define("attackVillagers", true);
        TREX_NATURAL_BREEDING = b.comment("Whether well-fed male + female pairs breed on their own and lay eggs.").define("naturalBreeding", true);
        TREX_MAX_HEALTH = b.comment("Max health of an adult (the Indominus has 150).").defineInRange("maxHealth", 140.0D, 20.0D, 1000.0D);
        TREX_ATTACK_DAMAGE = b.comment("Bite damage - the strongest bite of any land animal (headbutt x1.2, stomp x1.0, tail x0.8).")
                .defineInRange("attackDamage", 16.0D, 1.0D, 100.0D);
        TREX_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        b.pop();
        b.push("tarbosaurus");
        TARBO_ATTACK_PLAYERS = b.comment("Whether the Tarbosaurus (a wild carnivore, like the T. rex: it attacks players on sight) hunts players.").define("attackPlayers", true);
        TARBO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        TARBO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        TARBO_LOCKING_BITE = b.comment("Whether its bite LOCKS on anything up to a player-sized one: held in its jaws and shaken for a few seconds,", "each shake breaking bone (Broken Bone); a player breaks free by hitting it three times (Hurum & Sabath 2003: its lower jaw", "locked stiff at the joint).").define("lockingBite", true);
        TARBO_SCENT_TRACKING = b.comment("Whether it hunts by smell (the biggest olfactory bulbs of any tyrannosaur): it follows the blood trail", "of anything badly wounded up to 64 blocks off, and smells you out close by even when its eyes cannot (dark, invisibility).").define("scentTracking", true);
        TARBO_TYRANT_FEUD = b.comment("Whether a Tarbosaurus and a T. rex always fight when they meet (cousins, and rivals for the same prey).").define("tyrantFeud", true);
        TARBO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 115.0D, 10.0D, 2000.0D);
        TARBO_ATTACK_DAMAGE = b.comment("Bite damage (each shake of the locked bite x0.45).").defineInRange("attackDamage", 14.0D, 1.0D, 300.0D);
        TARBO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("scorpios_rex");
        SCORP_ATTACK_PLAYERS = b.comment("Whether the Scorpios rex attacks players (it is feral: everything it sees).").define("attackPlayers", true);
        SCORP_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders.").define("attackVillagers", true);
        SCORP_PARTHENOGENESIS = b.comment("Whether a well-fed Scorpios lays eggs on its own (parthenogenesis, as in the series).")
                .define("parthenogenesis", true);
        SCORP_CLIMBING = b.comment("Whether it climbs walls and tree trunks (and perches in trees to ambush from above).")
                .define("climbing", true);
        SCORP_SPINE_STRIKE = b.comment("Whether it flicks venomous quills from its tail at targets (spine strike).").define("spineStrike", true);
        SCORP_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 110.0D, 20.0D, 1000.0D);
        SCORP_ATTACK_DAMAGE = b.comment("Bite / claw damage (pounce x1.4; each quill 2.5 plus venom).").defineInRange("attackDamage", 12.0D, 1.0D, 100.0D);
        SCORP_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("distortus_rex");
        DREX_ATTACK_PLAYERS = b.comment("Whether the Distortus rex attacks players.").define("attackPlayers", true);
        DREX_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders.").define("attackVillagers", true);
        DREX_NATURAL_BREEDING = b.comment("Whether well-fed adult pairs breed on their own and lay eggs.").define("naturalBreeding", true);
        DREX_LIGHT_ATTRACTION = b.comment("Super sensitive to light: flares (fireworks) and dropped lights lure it, carried lights",
                "are seen from afar, and in the dark it sees poorly.").define("lightAttraction", true);
        DREX_GRAB = b.comment("Whether it grabs people / small creatures in its huge hand, holds them up and bites.").define("grab", true);
        DREX_MAX_HEALTH = b.comment("Max health of an adult (the biggest animal in the mod).").defineInRange("maxHealth", 220.0D, 20.0D, 2000.0D);
        DREX_ATTACK_DAMAGE = b.comment("Bite damage (grab-bite x1.6, grip x0.2 per squeeze).").defineInRange("attackDamage", 18.0D, 1.0D, 200.0D);
        DREX_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 10.0D, 0.0D, 30.0D);
        b.pop();
        b.push("segisaurus");
        SEGI_ATTACK_PLAYERS = b.comment("Whether wild ones hunt players - only under the small hunters' rules ([aggression]",
                "smallCarnivorePackSize / smallCarnivoreHurtFraction): a flock takes on a healthy player, a lone one only a hurt or",
                "sleeping one. Otherwise they keep their distance.").define("attackPlayers", true);
        SEGI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SEGI_TAMING = b.comment("Whether players can tame one by hand-feeding it (raw rabbit or chicken: about 1 in 3; spider eyes and",
                "other raw meat less often).").define("taming", true);
        SEGI_SCOUT = b.comment("The dune scout's ears: a tamed one warns its owner of hostile mobs coming for them that they can't see",
                "(over a dune, round a corner): an alarm call and a message saying which way (a creeper also glows).").define("scout", true);
        SEGI_EXCAVATING = b.comment("Whether a tamed one following its owner sniffs out suspicious sand and gravel nearby and excavates it",
                "(the find pops out as if brushed; needs the mobGriefing game rule).").define("excavating", true);
        SEGI_DIGGING = b.comment("Whether a tamed one on desert sand now and then digs up a find (loot table",
                "prehistoricreborn:gameplay/segisaurus_dig) and brings it to its owner.").define("digging", true);
        SEGI_DIG_MINUTES = b.comment("Roughly how many minutes between those finds (0.5x to 1.5x this).").defineInRange("digMinutes", 6, 1, 120);
        SEGI_HEAT_SHELTER = b.comment("Whether it gets out of the midday sun in hot biomes (shade, or a hollow scraped in the sand; out in",
                "the sun it pants).").define("heatShelter", true);
        SEGI_SAND_BATH = b.comment("Whether it takes sand baths (clearing its harmful effects and healing a little).").define("sandBath", true);
        SEGI_MAX_HEALTH = b.comment("Max health of an adult (the Compsognathus has 6).").defineInRange("maxHealth", 8.0D, 1.0D, 2000.0D);
        SEGI_ATTACK_DAMAGE = b.comment("Bite damage (the leap x1.25).").defineInRange("attackDamage", 2.0D, 0.0D, 200.0D);
        SEGI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("maiasaura");
        MAIA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay their clutch in the colony.")
                .define("naturalBreeding", true);
        MAIA_MAX_HEALTH = b.comment("Max health of an adult (the Parasaurolophus has 80, the Edmontosaurus 120): a heavily built",
                "mid-sized duck-bill.").defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        MAIA_ATTACK_DAMAGE = b.comment("Tail swing / kick / rearing strike damage (a hatchling x0.15).")
                .defineInRange("attackDamage", 7.5D, 1.0D, 200.0D);
        MAIA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        MAIA_COLONY_NESTING = b.comment("Whether it nests in COLONIES (Egg Mountain): a female lays her clutch a few blocks from the other",
                "Maiasaura nests nearby (about an adult's length apart), and 2-3 hatchlings come out of each clutch.").define("colonyNesting", true);
        MAIA_BUILD_NESTS = b.comment("Whether it builds the nest (mobGriefing permitting): a mound of earth (coarse dirt) under the eggs, covered",
                "with plants (moss carpet) whose rotting warmth incubates them - eggs under it hatch faster.").define("buildNests", true);
        MAIA_NESTLING_MINUTES = b.comment("How long (minutes) a hatchling stays in its nest - it can't walk far yet and is fed there by the",
                "adults - before it joins the herd (0 = never a nestling).").defineInRange("nestlingMinutes", 6.0D, 0.0D, 20.0D);
        MAIA_PARENT_FEEDING = b.comment("Whether the adults bring food to the hatchlings in the colony's nests: a grown one that has been",
                "grazing carries mouthfuls back and drops them in front of a begging nestling (it eats, heals and grows a little).")
                .define("parentFeeding", true);
        MAIA_NEST_DEFENCE = b.comment("Whether adults with eggs or nestlings in the colony STAND THEIR GROUND instead of running: they face a",
                "hunter that comes near and fight one that comes for the nests.").define("nestDefence", true);
        MAIA_COLONY_MOBBING = b.comment("Whether the colony MOBS egg thieves (an Oviraptor, a Troodon, a fox, small hunters, a player who breaks",
                "an egg or hurts a nestling): the honking threat call, and every grown Maiasaura near goes for it.").define("colonyMobbing", true);
        MAIA_MIGRATION = b.comment("Whether herds of three or more migrate when they have no nests to tend: every few days the leader takes",
                "the herd a long way across country, then back the other way the next time (the bonebeds of thousands).")
                .define("migration", true);
        MAIA_MIGRATION_DAYS = b.comment("Minecraft days between a herd's migrations.").defineInRange("migrationDays", 4.0D, 1.0D, 100.0D);
        MAIA_MIGRATION_DISTANCE = b.comment("How far one migration goes (blocks).").defineInRange("migrationDistance", 140.0D, 32.0D, 1024.0D);
        b.pop();
        b.push("deinotherium");
        DEINO_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (ears spread, the head raised and shaken, a",
                "trumpet) - and charges if they keep coming.").define("territorial", true);
        DEINO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about, x1.6 for a",
                "bull in musth).").defineInRange("warnRadius", 12.0D, 2.0D, 48.0D);
        DEINO_NATURAL_BREEDING = b.comment("Whether a well-fed bull and cow breed on their own (the calf comes in an embryo pod).")
                .define("naturalBreeding", true);
        DEINO_CALF_RING = b.comment("Whether the herd RINGS its calves when a predator comes (the adults round them, facing out).")
                .define("calfRing", true);
        DEINO_BARK_STRIPPING = b.comment("Whether it strips bark from tree trunks with its tusks (the log turned into a stripped log; needs",
                "mobGriefing for the block to change - without it, it still feeds there).").define("barkStripping", true);
        DEINO_BRANCH_PULLING = b.comment("Whether it pulls down branches beyond its reach (leaves 4-7 blocks up torn down, dropping what",
                "leaves drop; needs mobGriefing for the blocks - without it, it still feeds there).").define("branchPulling", true);
        DEINO_BATHING = b.comment("Whether it takes mud baths (mud, shallow water) and dust baths in the heat; the coat halves fire and",
                "heat damage for a few minutes.").define("bathing", true);
        DEINO_MUSTH = b.comment("Whether grown bulls come into MUSTH now and then for about a day (Walking with Beasts): the streaming",
                "temple glands, a wider warning circle, a quicker charge, bullying and sparring.").define("musth", true);
        DEINO_MUSTH_INTERVAL_DAYS = b.comment("Minecraft days between a bull's spells of musth (plus up to two at random).")
                .defineInRange("musthIntervalDays", 6, 1, 365);
        DEINO_WATERHOLE_DOMINANCE = b.comment("Whether it drives smaller animals away from the water while it drinks - and warns off, then",
                "charges, a player who crowds it (Walking with Beasts' waterhole bully).").define("waterholeDominance", true);
        DEINO_RALLY_CALL = b.comment("Whether its trumpet, when it takes on an enemy, rallies the herd: adults close by get Strength and",
                "Resistance for 10 seconds (ARK).").define("rallyCall", true);
        DEINO_TUSK_HOOK = b.comment("Whether its close-range tusk strike HOOKS smaller targets - raked down and pulled in, slowed, a raised",
                "shield wrenched aside (off: it always shoves).").define("tuskHook", true);
        DEINO_SOLITARY_BULLS = b.comment("Whether grown bulls wander alone while cows and calves keep together behind the oldest cow (off: one",
                "mixed herd behind the oldest adult).").define("solitaryBulls", true);
        DEINO_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130, the Brachiosaurus more): a 10-tonne proboscidean.")
                .defineInRange("maxHealth", 220.0D, 10.0D, 2000.0D);
        DEINO_ATTACK_DAMAGE = b.comment("Tusk strike damage (the hook x1.35, the shove x1.1, the charge's tusk blow x2.2; a calf x0.15).")
                .defineInRange("attackDamage", 14.0D, 1.0D, 200.0D);
        DEINO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick, wrinkled hide.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("chasmosaurus");
        CHASMO_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (the frill flushed and tilted at them, snorts,",
                "pawing the ground) - and bluff-charges, then charges, if they keep coming.").define("territorial", true);
        CHASMO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about).")
                .defineInRange("warnRadius", 10.0D, 2.0D, 48.0D);
        CHASMO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CHASMO_CALF_RING = b.comment("Whether a herd with calves forms a defensive RING when a predator comes (the adults round the calves,",
                "facing outward; only the ones nearest a hunter that reaches the ring go for it).").define("calfRing", true);
        CHASMO_FRILL_FLUSH = b.comment("Whether the frill FLUSHES with colour and is tilted at the enemy in its threat display (the flush",
                "always shows when it bluffs, courts or duels a rival).").define("frillFlush", true);
        CHASMO_INTIMIDATION = b.comment("Whether its frill display can bluff off a predator that isn't starving - the more of the herd",
                "displaying, the bigger the hunter (never the lab hybrids). The long frill bluffs bigger hunters than a Styracosaurus' spikes.")
                .define("intimidation", true);
        CHASMO_BLUFF_CHARGE = b.comment("Whether the first time it has to drive something off it only makes a BLUFF CHARGE (the rush that pulls",
                "up short, the frill flashed): the real charge comes only if they come again within a minute or hurt it.").define("bluffCharge", true);
        CHASMO_DISPLAY_CONTESTS = b.comment("Whether rival males hold FRILL CONTESTS (displays side-on, the smaller show backing down; an even match",
                "locks horns and shoves).").define("displayContests", true);
        CHASMO_COURTSHIP = b.comment("Whether a male in love flushes and waves his frill at a female.").define("courtship", true);
        CHASMO_BEAK_BITE = b.comment("Whether it often bites with its shearing beak up close instead of using its short horns (a cutting",
                "bite that bleeds).").define("beakBite", true);
        CHASMO_MIXED_HERDS = b.comment("Whether a lone adult joins a herd of Triceratops, Styracosaurus or Sinoceratops and defends their calves.")
                .define("mixedHerds", true);
        CHASMO_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130, the Styracosaurus 90): a 4.5-5 m ceratopsian.")
                .defineInRange("maxHealth", 80.0D, 10.0D, 2000.0D);
        CHASMO_ATTACK_DAMAGE = b.comment("Horn thrust damage (weak horns: the gore at the end of a charge x1.1; the beak bite x1.3; a hatchling x0.15).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        CHASMO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide - the frill is a light frame, no armour.")
                .defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("mammoth");
        MAMMOTH_TERRITORIAL = b.comment("Whether a wild herd with calves warns off players who come too close (ears spread, trunk up, a",
                "trumpet) - and charges if they keep coming. A mammoth never warns its friend or its owner.").define("territorial", true);
        MAMMOTH_WARN_RADIUS = b.comment("How close (blocks) a player may come to a herd with calves before it warns them off.")
                .defineInRange("warnRadius", 12.0D, 2.0D, 48.0D);
        MAMMOTH_NATURAL_BREEDING = b.comment("Whether a well-fed bull and cow breed on their own (an embryo pod, standing in for a birth).")
                .define("naturalBreeding", true);
        MAMMOTH_CALF_RING = b.comment("Whether the herd forms a defensive RING round its calves when a predator comes (the adults facing",
                "outward, tusks to the front, the calves in the middle).").define("calfRing", true);
        MAMMOTH_RIDING = b.comment("Whether a tamed, saddled adult can be ridden by its owner (and carry a passenger behind).").define("riding", true);
        MAMMOTH_TAMING = b.comment("Whether a calf's friend (the player it imprinted on) can bond with it by hand-feeding it apples - and so",
                "tame it. Wild adults that never imprinted can't be tamed.").define("taming", true);
        MAMMOTH_TRUNK_FETCH = b.comment("Whether a tamed mammoth picks up items lying near its owner with its trunk and brings them over",
                "(not ones its owner threw down).").define("trunkFetch", true);
        MAMMOTH_SNOW_SWEEP = b.comment("Whether it sweeps snow layers off the grass with its tusks to graze in the snow (only with",
                "mobGriefing on).").define("snowSweep", true);
        MAMMOTH_TRUNK_SPRAY = b.comment("Whether it sprays water (or snow) from its trunk over itself, its rider and its owner when they are",
                "burning, and over itself to cool off in the heat.").define("trunkSpray", true);
        MAMMOTH_MOURNING = b.comment("Whether the herd gathers round the spot where one of them died, touching it with their trunks and",
                "rumbling, before moving on (elephants do).").define("mourning", true);
        MAMMOTH_CONTACT_RUMBLES = b.comment("Whether herd members keep in touch with low contact rumbles, answer each other, and a calf that",
                "strays squeals until an adult comes for it.").define("contactRumbles", true);
        MAMMOTH_HEAT_STRESS = b.comment("Whether its thick coat makes it slow and tire quickly in hot biomes (deserts, badlands, savannas,",
                "the Nether) - it seeks water and sprays itself to cool off.").define("heatStress", true);
        MAMMOTH_CHARGE_KNOCK = b.comment("Whether its ridden sprint CHARGE throws aside (and hurts) mobs it runs into that are much smaller",
                "than it.").define("chargeKnockAside", true);
        MAMMOTH_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130): ~6 t of mammoth.")
                .defineInRange("maxHealth", 170.0D, 10.0D, 2000.0D);
        MAMMOTH_ATTACK_DAMAGE = b.comment("Tusk swing damage (the stomp x1.5 on what is under its feet; the charge's gore x2.0; a calf x0.15).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        MAMMOTH_ARMOR = b.comment("Natural armor points: a thick hide under a dense coat and 10 cm of fat.")
                .defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("elasmotherium");
        ELASMO_TERRITORIAL = b.comment("Whether a bull (and a cow with a calf at foot) holds a territory: a player who comes too close is warned",
                "off (the snort, the pawing) and charged if they keep coming. A cow with a calf charges without warning (motherCharges).")
                .define("territorial", true);
        ELASMO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about).")
                .defineInRange("warnRadius", 12.0D, 2.0D, 48.0D);
        ELASMO_NATURAL_BREEDING = b.comment("Whether a well-fed bull and cow breed on their own and lay eggs.").define("naturalBreeding", true);
        ELASMO_CHARGE_MULTIPLIER = b.comment("The horn's gore at the end of a charge at full gallop, x the attack damage (scaled down by its",
                "momentum: x0.35 of this from a standstill). The Triceratops' gore is x1.8.").defineInRange("chargeMultiplier", 2.6D, 0.5D, 10.0D);
        ELASMO_CHARGE_SMASHES = b.comment("Whether a charge at speed smashes leaves, glass, glass panes, snow and ice in its path (mobGriefing too).")
                .define("chargeSmashes", true);
        ELASMO_MOTHER_CHARGES = b.comment("Whether a cow with a calf at foot charges a player or a hunter that comes close without warning first.")
                .define("motherCharges", true);
        ELASMO_HORN_DUELS = b.comment("Whether rival bulls hold ritual HORN DUELS (squaring up, then horns crossed and fenced, shoving; the",
                "loser backs off - nobody is killed).").define("hornDuels", true);
        ELASMO_SNOW_DIGGING = b.comment("Whether it grazes in the snow: it sweeps a snow layer (up to 3 deep) aside with its head and crops the",
                "grass beneath (the snow is removed; mobGriefing).").define("snowDigging", true);
        ELASMO_COLD_ADAPTED = b.comment("Whether its woolly coat keeps it from ever freezing (powder snow).").define("coldAdapted", true);
        ELASMO_OVERHEATS = b.comment("Whether it overheats in hot biomes (temperature over 1.0: deserts, savannas, badlands): running and",
                "charging tire it twice as fast.").define("overheats", true);
        ELASMO_TAMING = b.comment("Whether the player a calf imprinted on can TAME it by hand-feeding it (5-8 meals). Tamed, it follows",
                "them, stays when told (sneak + empty hand), never warns or charges them and defends them.").define("taming", true);
        ELASMO_RIDING = b.comment("Whether a tamed, saddled adult can be ridden by its owner (one seat; the jump key launches its horn",
                "charge where the rider looks).").define("riding", true);
        ELASMO_CHARGE_KNOCK = b.comment("Whether its ridden GALLOP (the sprint key) bowls aside (and hurts) mobs it runs into that are much",
                "smaller than it (the horn charge always gores what it meets).").define("chargeKnockAside", true);
        ELASMO_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130): a 3.5 t, 4.5 m rhinoceros.")
                .defineInRange("maxHealth", 120.0D, 10.0D, 2000.0D);
        ELASMO_ATTACK_DAMAGE = b.comment("Horn thrust damage (the charge's gore x chargeMultiplier by momentum; a calf x0.15).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        ELASMO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide under a dense woolly coat.")
                .defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("arsinoitherium");
        ARSINO_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (it turns its great horns on them, bellows,",
                "paws the ground) - and comes at them with a horn butt and a shove if they keep coming.").define("territorial", true);
        ARSINO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about).")
                .defineInRange("warnRadius", 9.0D, 2.0D, 48.0D);
        ARSINO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (a calf in an embryo pod - a mammal).")
                .define("naturalBreeding", true);
        ARSINO_HORN_CONTESTS = b.comment("Whether rival males hold HORN CONTESTS: the horns shown side-on and tossed, a bellow; the smaller",
                "show backs down - an even match comes to CLASHING horns, head to head, shoving until one gives way.").define("hornContests", true);
        ARSINO_BELLOW = b.comment("Whether an adult male gives the deep TERRITORIAL BELLOW now and then (the hollow horns as resonators is",
                "a speculation): other herds answer, rival males come to contest it, a hunter that isn't starving and is smaller than",
                "it is warned off.").define("territorialBellow", true);
        ARSINO_BELLOW_RADIUS = b.comment("How far (blocks) the bellow carries to other Arsinoitherium (and warns small hunters within a third of it).")
                .defineInRange("bellowRadius", 64.0D, 8.0D, 160.0D);
        ARSINO_FOOT_DRUM = b.comment("Whether the one that spots a predator DRUMS the ground with its fore feet (low-frequency alarm, like an",
                "elephant's: its ears were tuned to low sounds) - herd mates far out of sight are alerted.").define("footDrumAlarm", true);
        ARSINO_SHOVE = b.comment("Whether its horn butt SHOVES the target back several blocks (smaller creatures are bowled over).")
                .define("shove", true);
        ARSINO_WADING = b.comment("Whether it goes WADING in shallow water and WALLOWS in mud on warm days (mangrove and swamp country:",
                "the hide comes out wet and muddy).").define("wading", true);
        ARSINO_WATER_REFUGE = b.comment("Whether it takes to deep water to escape land predators (it swims well; never from a swimmer).")
                .define("waterRefuge", true);
        ARSINO_MAX_HEALTH = b.comment("Max health of an adult (a 1.75 m, 1-2 t embrithopod; the Chasmosaurus has 80, the Triceratops 130).")
                .defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        ARSINO_ATTACK_DAMAGE = b.comment("Horn butt damage (x1.25 with the shove; a calf x0.15).")
                .defineInRange("attackDamage", 8.0D, 1.0D, 200.0D);
        ARSINO_ARMOR = b.comment("Natural armor points: a thick, hairless hide.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("megatherium");
        MEGA_TERRITORIAL = b.comment("Whether an adult Megatherium warns off players who come too close (it rears up on its hind legs and",
                "tail, claws spread, bellowing) - and comes at them with its claws if they keep coming.").define("territorial", true);
        MEGA_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with its calf about).")
                .defineInRange("warnRadius", 9.0D, 2.0D, 48.0D);
        MEGA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (leaving an embryo pod at the den).")
                .define("naturalBreeding", true);
        MEGA_REARING_DISPLAY = b.comment("Whether it REARS UP on its hind legs and tail to threaten (warning players off, facing a predator),",
                "and whether that display makes a predator that isn't starving, a lab hybrid or a giant back off.").define("rearingDisplay", true);
        MEGA_CLAWS_BLEED = b.comment("Whether its claw swipes leave a bleeding wound (laceration) that deepens with every blow.")
                .define("clawsBleed", true);
        MEGA_CLAW_STAB = b.comment("Whether, reared up, it brings both fore claws down together on a big enemy (the stab: x2.2 damage,",
                "bleeding badly, the enemy staggered) - Farina and Blanco's 'Megatherium, the stabber'.").define("clawStab", true);
        MEGA_OSSICLE_HIDE = b.comment("Whether its shaggy hide, studded with bony ossicles, takes less from blows, bites and claws (x0.8) and",
                "from arrows and other projectiles (x0.6).").define("ossicleHide", true);
        MEGA_KILL_THIEF = b.comment("Whether it is an opportunistic scavenger: it smells a predator's fresh kill, drives the predator off",
                "it with the rearing display (anything that doesn't dwarf it; a starving one is fought) and feeds on the carcass; it also",
                "eats raw meat it finds lying about.").define("killThief", true);
        MEGA_INSECT_HATER = b.comment("Whether it attacks insects on sight (spiders, cave spiders, silverfish, endermites, angry bees) and claws",
                "them for x2.5 damage; killing one sends it into a two-minute rage (Strength II, Resistance II) - as in ARK.").define("insectHater", true);
        MEGA_BRANCH_PULLING = b.comment("Whether, browsing high, the branches it hooks down with its claws sometimes drop sticks (or an apple).")
                .define("branchPulling", true);
        MEGA_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130, the Therizinosaurus 150): a 4-tonne, 6 m ground sloth.")
                .defineInRange("maxHealth", 180.0D, 10.0D, 2000.0D);
        MEGA_ATTACK_DAMAGE = b.comment("Claw swipe damage (the stab x2.2; insects x2.5; a calf x0.15).")
                .defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        MEGA_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide with bony ossicles under the fur.")
                .defineInRange("armor", 10.0D, 0.0D, 30.0D);
        b.pop();
        b.push("coelurus");
        COEL_ATTACK_PLAYERS = b.comment("Whether the Coelurus hunts players - only under the small hunters' rules ([aggression]",
                "smallCarnivorePackSize / smallCarnivoreHurtFraction): a group takes on a healthy player, a lone one only a hurt or",
                "sleeping one.").define("attackPlayers", true);
        COEL_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders (far bigger than its usual prey).")
                .define("attackVillagers", false);
        COEL_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        COEL_DART_ESCAPE = b.comment("The zig-zag escape: running from anything big it darts from side to side and jinks aside with a",
                "sideways hop when the pursuer closes in. Off: it runs in a straight line like the others.").define("dartEscape", true);
        COEL_SNATCH = b.comment("The running snatch: a darting lunge at small prey on the run; prey of 10 health or less is gulped down.")
                .define("snatch", true);
        COEL_SCAVENGING = b.comment("The kill-skulker: hungry, it waits at the edge of a big predator's kill and darts in once the big one",
                "has gone.").define("scavenging", true);
        COEL_FORAGING = b.comment("Hungry with nothing to hunt, it scratches the grass and leaf litter for insects (a snack).")
                .define("insectForaging", true);
        COEL_MAX_HEALTH = b.comment("Max health of an adult (the Compsognathus has 6, the Velociraptor 30).")
                .defineInRange("maxHealth", 14.0D, 2.0D, 2000.0D);
        COEL_ATTACK_DAMAGE = b.comment("Bite damage (the running snatch x1.4).").defineInRange("attackDamage", 3.0D, 0.5D, 200.0D);
        COEL_ARMOR = b.comment("Natural armor points (light, hollow bones: none).").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("troodon");
        TROODON_ATTACK_PLAYERS = b.comment("Whether wild Troodons hunt players - only under the small hunters' rules ([aggression]",
                "smallCarnivorePackSize / smallCarnivoreHurtFraction): a pack takes on a healthy player, a lone one only a hurt or",
                "sleeping one (a player it remembers counts one hunter less).").define("attackPlayers", true);
        TROODON_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay a clutch of paired eggs.")
                .define("naturalBreeding", true);
        TROODON_TAMING = b.comment("Whether players can tame one by hand-feeding it (raw rabbit, chicken or cod: about 1 in 4, likelier with",
                "every meal from the same hand; other meat, fish and eggs less often).").define("taming", true);
        TROODON_NOCTURNAL = b.comment("Whether it is a night animal: it sleeps through the day, hunts at night, and the dark hides little from",
                "its huge eyes. Off: it keeps the others' hours and eyes.").define("nocturnal", true);
        TROODON_VENOM = b.comment("The venomous bite: each bite slows the victim more; the third in a row paralyses it for a moment",
                "(paralysisTicks) and leaves it dizzy; then it is immune for 10 seconds.").define("venom", true);
        TROODON_PARALYSIS_TICKS = b.comment("How long the venom's paralysis lasts (ticks; 20 = a second).")
                .defineInRange("paralysisTicks", 50, 10, 400);
        TROODON_HIT_AND_RUN = b.comment("Bite and back off (Jurassic Park: The Game): a wild one skips out of reach after a venomous bite",
                "and circles while the venom works, then goes back in.").define("hitAndRun", true);
        TROODON_LIGHT_SHY = b.comment("Whether wild ones shy away from a player carrying a light (torch, lantern...) in the dark.")
                .define("lightShy", true);
        TROODON_BROODING = b.comment("Whether the male (or a lone female) broods the clutch - sitting on it all day, guarding it - and",
                "brooded eggs hatch sooner.").define("brooding", true);
        TROODON_NIGHT_WATCHER = b.comment("The tamed one's gift: in the dark near it its owner sees with its eyes (Night Vision), and the",
                "monsters it spots in the dark round its owner are marked (they glow).").define("nightWatcher", true);
        TROODON_MAX_HEALTH = b.comment("Max health of an adult (the Coelurus has 14, the Velociraptor 30).")
                .defineInRange("maxHealth", 16.0D, 2.0D, 2000.0D);
        TROODON_ATTACK_DAMAGE = b.comment("Bite damage (the leap x1.3).").defineInRange("attackDamage", 3.0D, 0.5D, 200.0D);
        TROODON_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("othnielia");
        OTHN_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        OTHN_TAMING = b.comment("Whether players can tame one by hand-feeding it (ferns or wheat seeds: about 1 in 3; other seeds, wheat",
                "and carrots less often).").define("taming", true);
        OTHN_ZIGZAG = b.comment("Whether it escapes in a zig-zag dash: running from danger it cuts sharply left and right, and a blow aimed",
                "at it in the middle of a cut may miss.").define("zigzagEscape", true);
        OTHN_GIANT_FOLLOWER = b.comment("Whether wild ones keep to the big plant-eaters (the sauropods, the Stegosaurus): they stay near a herd",
                "of giants, glean the plants and seeds the giants knock loose, and run to them for cover when a hunter comes.")
                .define("giantFollower", true);
        OTHN_FOOT_DODGE = b.comment("Whether it dodges a sauropod's feet: it hops aside from a giant walking over it and is (nearly) never",
                "trodden on.").define("footDodge", true);
        OTHN_SENTINEL = b.comment("Whether its alarm call warns the giants too: the sauropods and other big plant-eaters near it turn to",
                "face the hunter it spotted (the timid ones run) - the herd's early-warning system.").define("sentinel", true);
        OTHN_LOOKOUT = b.comment("Whether a tamed one is its owner's lookout: a monster or hunting dinosaur coming within 24 blocks of its",
                "owner gets an alarm call, a warning on screen and a glow.").define("lookout", true);
        OTHN_RALLY_GIANTS = b.comment("Whether a tamed one's alarm rallies its owner's giants: the plant-eaters imprinted on the owner within",
                "32 blocks answer it - the big ones turn on the threat, the timid ones run.").define("rallyGiants", true);
        OTHN_NIGHT_WATCH = b.comment("Whether a tamed one keeps watch while its owner sleeps nearby, and wakes them if a monster comes.")
                .define("nightWatch", true);
        OTHN_MAX_HEALTH = b.comment("Max health of an adult (a goat has 10).").defineInRange("maxHealth", 8.0D, 1.0D, 2000.0D);
        OTHN_ATTACK_DAMAGE = b.comment("Its kick (it fights only to defend itself or its owner).").defineInRange("attackDamage", 1.0D, 0.0D, 200.0D);
        OTHN_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("zhenyuanopterus");
        ZHEN_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ZHEN_FISHING = b.comment("The lake fisher: a hungry one wades into the shallows or settles on the water, lowers its head and sweeps",
                "its open jaws sideways through the water to trap fish in its needle teeth (real fish in reach are caught first).")
                .define("fishing", true);
        ZHEN_SWEEP_CHANCE = b.comment("Chance that a sweep with no real fish in reach still catches one it saw under the surface.")
                .defineInRange("sweepChance", 0.45D, 0.0D, 1.0D);
        ZHEN_FLIGHT = b.comment("Whether it flies (the quad launch from the ground or the water, flights to lakes, perching on cliffs and",
                "treetops, escaping into the air). Off: it walks, wades and swims.").define("flight", true);
        ZHEN_SNATCH = b.comment("Whether a hungry one snatches what it eats from the air - a fish stranded on the bank, a frog, a tadpole out",
                "of the water; never anything else, never anyone's pet, never players.").define("snatch", true);
        ZHEN_FIGHTS_BACK = b.comment("Whether it sometimes bites back at a small attacker on the ground (it always flies from players and big",
                "predators). Off: it always flies off.").define("fightsBack", true);
        ZHEN_STAMINA_COST = b.comment("How fast flying tires it (1 = about 40 seconds of flapping from full breath; gliding costs a sixth of",
                "that; it gets its breath back on the ground, on the water or on a perch).").defineInRange("staminaCost", 1.0D, 0.05D, 20.0D);
        ZHEN_MAX_HEALTH = b.comment("Max health of an adult (the Pteranodon has 40, the Dimorphodon 8).").defineInRange("maxHealth", 22.0D, 2.0D, 2000.0D);
        ZHEN_ATTACK_DAMAGE = b.comment("Bite damage: a nip of the needle teeth (it fights only in self-defence).").defineInRange("attackDamage", 3.0D, 0.0D, 200.0D);
        ZHEN_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("moganopterus");
        MOGA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MOGA_WADE_FISHING = b.comment("The heron's way: hungry (or now and then just peckish), it wades into the shallows, stands still over a",
                "fish with its neck drawn down, and snaps it out of the water with its needle-toothed jaws.").define("wadeFishing", true);
        MOGA_SKIM_FISHING = b.comment("Skim-fishing: it flies low over open water with its long lower jaw dropped into it and snaps up the fish",
                "it meets (a real fish entity in reach, else most of the time one it saw from above).").define("skimFishing", true);
        MOGA_SNATCH = b.comment("Whether a hungry adult snatches small animals from the ground in flight (chickens, rabbits, frogs, the",
                "young of others; only creatures far smaller than itself - never a player, never farm stock).").define("snatchSmallPrey", true);
        MOGA_COLONY = b.comment("Colony life: it roosts and nests near others of its kind, flies to join them, and answers their calls.")
                .define("colony", true);
        MOGA_NEST_DEFENCE = b.comment("It defends its eggs and young (and itself): anything coming too close to the nest gets the gape and the",
                "needle teeth. It never hunts players.").define("nestDefence", true);
        MOGA_SOARING_RANGE = b.comment("How far (blocks) it soars from its colony on its thermal-riding flights over lakes and rivers.")
                .defineInRange("soaringRange", 96.0D, 16.0D, 512.0D);
        MOGA_MAX_HEALTH = b.comment("Max health of an adult (the Pteranodon has 40, the Quetzalcoatlus 80).").defineInRange("maxHealth", 44.0D, 4.0D, 2000.0D);
        MOGA_ATTACK_DAMAGE = b.comment("Needle-tooth snap damage (it fights only to defend itself or its nest).").defineInRange("attackDamage", 6.0D, 0.5D, 200.0D);
        MOGA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("tropeognathus");
        TROPEO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs (and a male that wins his",
                "place at the lek mates with a female watching him).").define("naturalBreeding", true);
        TROPEO_SKIM_FISHING = b.comment("Whether a hungry one goes skim-fishing: it flies low over open water, the keel of its lower jaw",
                "cutting the surface, and snatches the fish it meets (real fish entities near the surface, or a catch of its own).")
                .define("skimFishing", true);
        TROPEO_DYNAMIC_SOARING = b.comment("The ocean soarer: over water it soars like an albatross - swooping down to the waves and wheeling up",
                "into the wind - almost without a wingbeat, and gets its breath back on the wing. Off: it flies over the sea like over land.")
                .define("dynamicSoaring", true);
        TROPEO_VOYAGES = b.comment("Whether a healthy adult now and then sets out on a long voyage over the sea (Walking with Dinosaurs'",
                "migration) - out to a far fishing ground and back to its colony.").define("voyages", true);
        TROPEO_VOYAGE_RANGE = b.comment("How far (blocks) its voyages take it from its colony.").defineInRange("voyageRange", 256.0D, 32.0D, 2048.0D);
        TROPEO_LEK = b.comment("The lek (Walking with Dinosaurs: the gathering at Cantabria): grown males at their colony with others",
                "of their kind come into colour - the keels on the snout and the chin flush red - and display to the females.")
                .define("lek", true);
        TROPEO_CREST_DUELS = b.comment("Whether two males in colour at the lek fight for their place by slapping their keel crests together",
                "(all show: no damage, a shove); the loser gives way, the winner may mate with a female watching.").define("crestDuels", true);
        TROPEO_STORM_SHELTER = b.comment("Whether it comes down and sits out a thunderstorm on the ground (Walking with Dinosaurs).")
                .define("stormShelter", true);
        TROPEO_SNATCH = b.comment("Whether a hungry adult snatches small animals from the ground in flight (chickens, rabbits, frogs,",
                "hatchlings - only things much smaller than itself; never players, never farm stock).").define("snatch", true);
        TROPEO_DEFENDS_ITSELF = b.comment("Whether it bites back at a player who attacks it (it never hunts players: it is a fish-eater).")
                .define("defendsItself", true);
        TROPEO_MAX_HEALTH = b.comment("Max health of an adult (the Pteranodon has 40, the Quetzalcoatlus 80).").defineInRange("maxHealth", 54.0D, 4.0D, 2000.0D);
        TROPEO_ATTACK_DAMAGE = b.comment("Bite damage (its teeth are for fish).").defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        TROPEO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("alvarezsaurus");
        ALVA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ALVA_DIGGING = b.comment("The insect digger: it claws into dirt, coarse dirt, podzol, rooted dirt, mud and grass after termites and",
                "grubs and eats what it finds (cosmetic: the ground is not changed).").define("insectDigging", true);
        ALVA_SILVERFISH_DIGGING = b.comment("It hears silverfish in infested stone, claws the block open (it turns back into plain stone) and",
                "eats the silverfish. Only when the mobGriefing game rule is on.").define("silverfishDigging", true);
        ALVA_NOCTURNAL = b.comment("A night forager: it sleeps by day and is active at night.").define("nocturnal", true);
        ALVA_KEEN_EARS = b.comment("Owl-like ears: it hears faint sounds from 1.5x as far as the other animals.").define("keenEars", true);
        ALVA_FLOCK_ALARM = b.comment("Its alarm call sends every one of its flock near by bolting from the same danger.").define("flockAlarm", true);
        ALVA_FIGHTS_BACK = b.comment("A cornered, badly hurt one bites and claws back instead of running (players: [aggression] the small hunters' rule).")
                .define("fightsBackCornered", true);
        ALVA_MAX_HEALTH = b.comment("Max health of an adult (the Compsognathus has 6, the Coelurus 14).").defineInRange("maxHealth", 8.0D, 2.0D, 2000.0D);
        ALVA_ATTACK_DAMAGE = b.comment("Bite / thumb-claw damage.").defineInRange("attackDamage", 1.5D, 0.5D, 200.0D);
        ALVA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("raphus_rex");
        RAPHUS_ATTACK_PLAYERS = b.comment("Whether the Raphus rex (the DodoRex) attacks players.").define("attackPlayers", true);
        RAPHUS_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders.").define("attackVillagers", true);
        RAPHUS_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        RAPHUS_BEAK_CRUSH = b.comment("The crushing beak: a raised shield is wrenched aside (disabled for 5 seconds, damaged) and every bite",
                "grinds the armour it closes on.").define("beakCrush", true);
        RAPHUS_HOOK_TOSS = b.comment("Whether it hooks smaller creatures (players, villagers, animals up to a sheep) on its beak and flings them.")
                .define("hookAndToss", true);
        RAPHUS_FEATHER_DISPLAY = b.comment("The feather display: it puffs up its coat and spreads its wings at a quarry; small creatures nearby",
                "scatter.").define("featherDisplay", true);
        RAPHUS_CLUMSY_CHARGE = b.comment("Whether a missed charge makes it overshoot and stumble (a moment to get away).").define("clumsyCharge", true);
        RAPHUS_FRUIT_LURE = b.comment("The greedy dodo: dropped fruit within 24 blocks draws it off its quarry to gobble it (each lure works",
                "less well than the last for a few minutes).").define("fruitLure", true);
        RAPHUS_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 150.0D, 20.0D, 2000.0D);
        RAPHUS_ATTACK_DAMAGE = b.comment("Beak damage (the hook x1.0, the charge's ram x1.2, stomp x1.0, tail x0.8).")
                .defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        RAPHUS_ARMOR = b.comment("Natural armor points (feathers, not scales: less than the T. rex's 7).").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("vastatosaurus_rex");
        VREX_ATTACK_PLAYERS = b.comment("Whether the Vastatosaurus rex attacks players.").define("attackPlayers", true);
        VREX_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders.").define("attackVillagers", true);
        VREX_NATURAL_BREEDING = b.comment("Whether a well-fed adult male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        VREX_LURKING = b.comment("Whether it lies in wait in dense foliage and bursts out at what passes.").define("lurking", true);
        VREX_JAW_GRAB = b.comment("Whether it seizes people / small creatures in its jaws, shakes and crushes them.").define("jawGrab", true);
        VREX_SCENT_TRACKING = b.comment("Scent: it follows a quarry it can't see, smells raw meat you carry and bleeding prey from",
                "further away, and comes to scavenge fresh kills.").define("scentTracking", true);
        VREX_MAX_HEALTH = b.comment("Max health of an adult male (the female is a little bigger, the juvenile smaller).")
                .defineInRange("maxHealth", 170.0D, 20.0D, 2000.0D);
        VREX_ATTACK_DAMAGE = b.comment("Bite damage (jaw crush: x0.5 on the seize, x0.3 per shake, x1.4 at the end).")
                .defineInRange("attackDamage", 17.0D, 1.0D, 200.0D);
        VREX_ARMOR = b.comment("Natural armor points (crocodilian scutes).").defineInRange("armor", 9.0D, 0.0D, 30.0D);
        b.pop();
        b.push("indoraptor");
        INDO_ATTACK_PLAYERS = b.comment("Whether the Indoraptor hunts players.").define("attackPlayers", true);
        INDO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders (it comes into their houses at night).")
                .define("attackVillagers", true);
        INDO_NATURAL_BREEDING = b.comment("Whether two well-fed adults breed on their own and lay eggs (off: the film's Indoraptor",
                "was a one-off prototype).").define("naturalBreeding", false);
        INDO_OPENS_DOORS = b.comment("Whether it opens wooden doors with its claws and follows you into buildings.").define("opensDoors", true);
        INDO_TRICKS = b.comment("Its games with players: pretending not to look at you while it creeps closer whenever you look",
                "away, tapping its claws to make you turn round, circling round to come at you from another side.").define("tricks", true);
        INDO_FEIGN_DEATH = b.comment("Whether, badly hurt, it plays dead and springs on whoever comes close (or tries to finish it off).")
                .define("feignDeath", true);
        INDO_LASER = b.comment("Whether it answers the Targeting Laser: it attacks whatever the laser dot marks.").define("laserTargeting", true);
        INDO_NO_SLEEP = b.comment("Whether you can't sleep while an Indoraptor hunts nearby at night (it comes for the bed instead).")
                .define("preventSleep", true);
        INDO_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        INDO_ATTACK_DAMAGE = b.comment("Bite damage (the spring from playing dead x1.7, the slow reach x1.3, the pounce x1.3).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        INDO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("dilophosaurus");
        DILO_ATTACK_PLAYERS = b.comment("Whether the Dilophosaurus hunts players.").define("attackPlayers", true);
        DILO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        DILO_NATURAL_BREEDING = b.comment("Whether two well-fed adults breed on their own and lay eggs.").define("naturalBreeding", true);
        DILO_SPIT = b.comment("Whether it spits venom at the face: blindness, nausea, slowness and weakness.").define("spit", true);
        DILO_PACK_CALLS = b.comment("Whether one that finds prey calls the other Dilophosaurus around to join the hunt.")
                .define("packCalls", true);
        DILO_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 40.0D, 5.0D, 2000.0D);
        DILO_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.8; the venom itself does 2).").defineInRange("attackDamage", 6.0D, 1.0D, 200.0D);
        DILO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("velociraptor");
        RAPTOR_ATTACK_PLAYERS = b.comment("Whether the Velociraptor hunts players.").define("attackPlayers", true);
        RAPTOR_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        RAPTOR_NATURAL_BREEDING = b.comment("Whether two well-fed adults breed on their own and lay eggs.").define("naturalBreeding", true);
        RAPTOR_PACK_CALLS = b.comment("Whether one that finds prey barks for the other Velociraptors around to join the hunt (and flank it).")
                .define("packCalls", true);
        RAPTOR_OPENS_DOORS = b.comment("Whether it opens wooden doors with its claws and follows its quarry indoors.").define("opensDoors", true);
        RAPTOR_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 30.0D, 5.0D, 2000.0D);
        RAPTOR_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.8, the pounce x1.4).").defineInRange("attackDamage", 5.0D, 1.0D, 200.0D);
        RAPTOR_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("baryonyx");
        BARY_ATTACK_PLAYERS = b.comment("Whether the Baryonyx hunts players (it hunts animals and fish only when hungry).").define("attackPlayers", true);
        BARY_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        BARY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        BARY_FISHING = b.comment("Whether it wades into rivers and lakes to hook fish out of the water with its thumb claw and eat them.")
                .define("fishing", true);
        BARY_SIBLING_PACK = b.comment("Whether siblings (and a pair and their young) hunt as a pack: they answer each other's calls, and",
                "when one is killed the others track its killer down to avenge it (Camp Cretaceous).").define("siblingPack", true);
        BARY_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        BARY_ATTACK_DAMAGE = b.comment("Bite damage (the hooked thumb-claw swipe x0.9 and hooks its victim in, the tail x0.8).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        BARY_ARMOR = b.comment("Natural armor points (the films' armoured, crocodile-like back).").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("giganotosaurus");
        GIGA_ATTACK_PLAYERS = b.comment("Whether the Giganotosaurus attacks players on sight.").define("attackPlayers", true);
        GIGA_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders on sight.").define("attackVillagers", true);
        GIGA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        GIGA_TERRITORIAL = b.comment("Territorial: any big creature (horse-sized or more) within 24 blocks is attacked, hungry or not",
                "(every big dinosaur is a rival anyway).").define("territorial", true);
        GIGA_RIVALRY = b.comment("Arch-rival of the T. rex: it seeks out any T. rex within 64 blocks and challenges it with a roar.")
                .define("rivalry", true);
        GIGA_LACERATION = b.comment("Its blade-like teeth leave a bleeding wound (Laceration) that deepens with every bite; milk cures it.")
                .define("laceration", true);
        GIGA_SCENT_TRACKING = b.comment("Scent: it follows a quarry it can't see, smells raw meat you carry and bleeding prey from",
                "further away, and comes to steal other predators' kills.").define("scentTracking", true);
        GIGA_STOMP_SHOCKWAVE = b.comment("Whether its stomp shakes the ground: creatures standing close by are jolted and slowed.")
                .define("stompShockwave", true);
        GIGA_FLARE_DISTRACTION = b.comment("Whether a flare (a firework rocket) within 48 blocks draws it off its quarry.")
                .define("flareDistraction", true);
        GIGA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the V-Rex 170).").defineInRange("maxHealth", 165.0D, 20.0D, 2000.0D);
        GIGA_ATTACK_DAMAGE = b.comment("Bite damage - a slicing bite, a little weaker than the T. rex's crushing one, but it bleeds",
                "(slam x0.9, stomp x1.0, tail x0.8).").defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        GIGA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("carcharodontosaurus");
        CARCHA_ATTACK_PLAYERS = b.comment("Whether the Carcharodontosaurus attacks players on sight.").define("attackPlayers", true);
        CARCHA_ATTACK_VILLAGERS = b.comment("Whether it attacks villagers and wandering traders on sight.").define("attackVillagers", true);
        CARCHA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CARCHA_LACERATION = b.comment("The shredding bite: its serrated blade teeth leave a bleeding wound (Laceration) that deepens with",
                "every bite and strips Regeneration (the wound won't close); milk cures it.").define("laceration", true);
        CARCHA_BLOODRAGE = b.comment("Bloodrage (ARK): every kill adds stacks (up to 20: +4 % bite damage each, and faster healing) that",
                "ebb away slowly, and starts a 10-second killing frenzy (faster; nothing staggers, knocks back or slows it).")
                .define("bloodrage", true);
        CARCHA_WAR_CRY = b.comment("The war cry: a roar with 6+ Bloodrage stacks and its mate or young close by spends them all to make",
                "those faster and stronger for 5 s + 2.5 s a stack (max 55 s).").define("warCry", true);
        CARCHA_TAIL_SWEEP = b.comment("Whether it sweeps its tail at what stands at its flanks or behind it (or a crowd round it), throwing",
                "it off its feet.").define("tailSweep", true);
        CARCHA_WOUND_AND_FOLLOW = b.comment("Wound, then follow (Planet Dinosaur): after biting prey bigger than itself it backs off and",
                "shadows it while it bleeds, then goes in for the kill.").define("woundAndFollow", true);
        CARCHA_SCENT_TRACKING = b.comment("Scent: it follows a quarry it can't see (up to 16 blocks), a bleeding one up to 48 blocks away,",
                "and comes to take other predators' kills.").define("scentTracking", true);
        CARCHA_MOTION_VISION = b.comment("Eyes for movement: it notices moving creatures sooner and still ones much later.").define("motionVision", true);
        CARCHA_RIVALRY = b.comment("The rivals of the Kem Kem: it roars a challenge at a Spinosaurus, Giganotosaurus or T. rex (the rival",
                "answers), and hungry it goes for the kill another predator is feeding on.").define("rivalry", true);
        CARCHA_PAIR_HUNTING = b.comment("Whether a bonded pair hunt together and share what they see.").define("pairHunting", true);
        CARCHA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Giganotosaurus 165).")
                .defineInRange("maxHealth", 155.0D, 20.0D, 2000.0D);
        CARCHA_ATTACK_DAMAGE = b.comment("Bite damage before Bloodrage - a slicing bite that bleeds (the tail sweep x0.8).")
                .defineInRange("attackDamage", 14.0D, 1.0D, 200.0D);
        CARCHA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("spinosaurus");
        SPINO_ATTACK_PLAYERS = b.comment("Whether the Spinosaurus hunts players.").define("attackPlayers", true);
        SPINO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        SPINO_NATURAL_BREEDING = b.comment("Whether two well-fed adults breed on their own and lay eggs.").define("naturalBreeding", true);
        SPINO_REX_RIVALRY = b.comment("Whether it seeks out every T. rex it hears or sees within 48 blocks and fights it (Jurassic Park III),",
                "finishing a beaten one with a neck-snapping bite.").define("rexRivalry", true);
        SPINO_WATER_AMBUSH = b.comment("Whether it lies in wait submerged in rivers and lakes and bursts out of the water at prey that",
                "comes to the bank.").define("waterAmbush", true);
        SPINO_FISHING = b.comment("Whether it hunts fish and squid in the water (and eats them on the spot).").define("fishing", true);
        SPINO_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 150.0D, 5.0D, 2000.0D);
        SPINO_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.9 and they pin small prey; the lunge from the water x1.3).")
                .defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        SPINO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("carnotaurus");
        CARNO_ATTACK_PLAYERS = b.comment("Whether the Carnotaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        CARNO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        CARNO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female pair up, breed on their own and lay eggs.").define("naturalBreeding", true);
        CARNO_CAMOUFLAGE = b.comment("Whether it has the chameleon skin of the novel: it blends into its surroundings while it stalks and",
                "lies in wait (best at night); a light shone on it gives it away.").define("camouflage", true);
        CARNO_PAIR_HUNTING = b.comment("Whether a bonded pair hunts together: when one finds prey or is attacked, its partner comes.")
                .define("pairHunting", true);
        CARNO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        CARNO_ATTACK_DAMAGE = b.comment("Bite damage (the horn ram x1.3, x1.8 at the end of a charge; the stomp x1.0, the tail x0.8).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        CARNO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("rugops");
        RUGOPS_ATTACK_PLAYERS = b.comment("Whether the Rugops attacks players (warily: a well-armed, healthy player is sized up first).")
                .define("attackPlayers", true);
        RUGOPS_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        RUGOPS_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        RUGOPS_SCAVENGING = b.comment("The scavenger's nose: a hungry Rugops smells deaths within 64 blocks, meat on the ground within 48",
                "and wounded creatures within 40, and comes for them.").define("scavenging", true);
        RUGOPS_KILL_STEALING = b.comment("Whether it steals from bigger predators' kills (dashes in, snatches a mouthful and runs) and drives",
                "smaller ones off theirs.").define("killStealing", true);
        RUGOPS_FACE_DISPLAY = b.comment("The face display: the nasal crest swells and the face flushes; small creatures scatter.")
                .define("faceDisplay", true);
        RUGOPS_OPPORTUNIST = b.comment("The opportunist: it goes for wounded creatures more readily (and bites them harder) and sizes up",
                "strong ones before it commits.").define("opportunist", true);
        RUGOPS_MAX_HEALTH = b.comment("Max health of an adult (the Carnotaurus has 90).").defineInRange("maxHealth", 55.0D, 10.0D, 2000.0D);
        RUGOPS_ATTACK_DAMAGE = b.comment("Bite damage - a weak bite (x1.3 on a wounded quarry; the head-butt x0.7).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        RUGOPS_ARMOR = b.comment("Natural armor points (the armour-like skin of the face).").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("allosaurus");
        ALLO_ATTACK_PLAYERS = b.comment("Whether the Allosaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        ALLO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        ALLO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ALLO_HATCHET_BITE = b.comment("The hatchet bite: it gapes its jaws wide and slashes down like an axe, leaving a bleeding wound",
                "(Laceration, milk cures it); on big prey it then hangs back and waits for the quarry to weaken.").define("hatchetBite", true);
        ALLO_GROUP_HUNTING = b.comment("Whether Allosaurus hunt in loose groups: others nearby join a hunt or a fight, and together",
                "they take on big plant-eaters (sauropods, stegosaurs, hadrosaurs) that one alone leaves be.").define("groupHunting", true);
        ALLO_CAMP_RAIDS = b.comment("Battle at Big Rock: a hungry one at night is drawn to a lit campfire with people round it.")
                .define("campRaids", true);
        ALLO_STAMPEDE = b.comment("Fallen Kingdom: burnt or caught in an explosion it bolts, and the others nearby stampede with it.")
                .define("stampede", true);
        ALLO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 110.0D, 10.0D, 2000.0D);
        ALLO_ATTACK_DAMAGE = b.comment("Bite damage (the hatchet bite x1.5 plus the bleeding, the claws x0.75, the tail x0.8).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        ALLO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("metriacanthosaurus");
        METRIA_ATTACK_PLAYERS = b.comment("Whether the Metriacanthosaurus hunts players (it goes for one as soon as it sees one).")
                .define("attackPlayers", true);
        METRIA_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        METRIA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        METRIA_RIDGE_DISPLAY = b.comment("The ridge display: side-on, it raises the flushed ridge along its back and hisses; a smaller",
                "predator squaring up to it backs down and small creatures scatter.").define("ridgeDisplay", true);
        METRIA_TERRITORIAL = b.comment("Territory (Jurassic World Evolution: alone or in pairs): it holds a home range, shares it with a mate",
                "and meets any other adult of its kind there with a head-shoving contest (no deaths: the loser is driven out).")
                .define("territorial", true);
        METRIA_FOREST_LEAP = b.comment("The ambush leap: under the trees it springs from cover onto a medium-sized quarry that hasn't seen it",
                "(heavier blow, slows the quarry).").define("forestLeap", true);
        METRIA_NIGHT_STALKER = b.comment("Semi-nocturnal: it hunts from dusk through the night, sees well in the dark and rests through the",
                "middle of the day.").define("nightStalker", true);
        METRIA_MAX_HEALTH = b.comment("Max health of an adult (the Allosaurus has 110).").defineInRange("maxHealth", 95.0D, 10.0D, 2000.0D);
        METRIA_ATTACK_DAMAGE = b.comment("Bite damage (the leap x1.4, the claws x0.75, the tail x0.8).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        METRIA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("ceratosaurus");
        CERATO_ATTACK_PLAYERS = b.comment("Whether the Ceratosaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        CERATO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        CERATO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CERATO_WATER_AMBUSH = b.comment("The water ambush: hungry, it lies low in a river or lake and lunges at whatever comes to the bank",
                "(the first bite out of the water x1.5).").define("waterAmbush", true);
        CERATO_FISHING = b.comment("Whether it catches fish and squid in the water when hungry.").define("fishing", true);
        CERATO_BLADE_TEETH = b.comment("The blade teeth: its bites often leave a bleeding wound (Laceration, milk cures it).").define("bladeTeeth", true);
        CERATO_OSTEODERMS = b.comment("The osteoderm row: a quarter less damage from blows from behind and from above.").define("osteoderms", true);
        CERATO_RIVALRY = b.comment("Rivalry with the Allosaurus: a hungry one challenges a feeding Allosaurus for its kill (and backs",
                "down from a stronger one).").define("rivalry", true);
        CERATO_FEARS_SPINOSAURUS = b.comment("Jurassic Park III: it slinks away from a Spinosaurus (or a Scorpios rex) it sees or smells.")
                .define("fearsSpinosaurus", true);
        CERATO_FEARS_LAVA = b.comment("Fallen Kingdom: it keeps away from lava, and gives up a quarry standing by it.").define("fearsLava", true);
        CERATO_STAMPEDE = b.comment("Fallen Kingdom: burnt or caught in an explosion it bolts, and the others nearby stampede with it.")
                .define("stampede", true);
        CERATO_CALM_WHEN_FED = b.comment("Camp Cretaceous: a fed one leaves players alone unless attacked, and comes over to sniff at them.")
                .define("calmWhenFed", true);
        CERATO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Allosaurus 110).").defineInRange("maxHealth", 85.0D, 10.0D, 2000.0D);
        CERATO_ATTACK_DAMAGE = b.comment("Bite damage (the ambush bite x1.5, plus the bleeding).").defineInRange("attackDamage", 10.0D, 1.0D, 200.0D);
        CERATO_ARMOR = b.comment("Natural armor points (the osteoderms).").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("herrerasaurus");
        HERRERA_ATTACK_PLAYERS = b.comment("Whether the Herrerasaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        HERRERA_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        HERRERA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        HERRERA_POUNCE = b.comment("The pounce: it leaps at its quarry across open ground and up onto ledges.").define("pounce", true);
        HERRERA_JAW_GRIP = b.comment("The jaw grip: a bite or pounce that lands on something its size or smaller clamps on and pins it,",
                "biting again and again until the prey breaks free (by hurting it) or dies.").define("jawGrip", true);
        HERRERA_HAND_CLAWS = b.comment("The hooked hand claws: its claw rakes often leave a bleeding wound (Laceration, milk cures it).")
                .define("handClaws", true);
        HERRERA_COVER_AMBUSH = b.comment("The ambush from cover: hungry, it crouches in thick undergrowth (or any dark place at night) and",
                "bursts out at whatever passes (the first bite x1.5).").define("coverAmbush", true);
        HERRERA_NIGHT_HUNTER = b.comment("A night hunter: it sees well in the dark, rests through the middle of the day and is silent while",
                "it hunts at night.").define("nightHunter", true);
        HERRERA_SOLITARY = b.comment("A loner: strangers of its kind are rivals (the fight ends when one gives in). Off: they tolerate each other.")
                .define("solitary", true);
        HERRERA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Ceratosaurus 85, the Velociraptor 30).")
                .defineInRange("maxHealth", 50.0D, 10.0D, 2000.0D);
        HERRERA_ATTACK_DAMAGE = b.comment("Bite damage (the pounce x1.3, the ambush bite x1.5, plus the grip's bites).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        HERRERA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        b.pop();
        b.push("majungasaurus");
        MAJUNGA_ATTACK_PLAYERS = b.comment("Whether the Majungasaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        MAJUNGA_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        MAJUNGA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAJUNGA_BITE_AND_HOLD = b.comment("Bite and hold (the short, broad skull and the strong neck, like a big cat's): a bite clamps on - prey",
                "its size or smaller is pinned, bigger prey is held on to and dragged down (slowed, bleeding) - until it breaks",
                "free by hurting it, or dies.").define("biteAndHold", true);
        MAJUNGA_CANNIBALISM = b.comment("Cannibalism (the tooth marks on Majungasaurus bones): a hungry one hunts the young and the wounded of",
                "other families of its kind, eats the dead of its kind, and fights strangers to the death when it is hungry.",
                "The parents defend their young against it.").define("cannibalism", true);
        MAJUNGA_HORN_DISPLAY = b.comment("The horn display: it lowers its head, shows the horn on its forehead and shoves with it at a rival;",
                "a contest between two that aren't hungry ends when one gives way.").define("hornDisplay", true);
        MAJUNGA_COVER_AMBUSH = b.comment("The ambush: hungry, it lies in wait in thick cover and bursts out at whatever passes (the first bite",
                "x1.5, and it holds on).").define("coverAmbush", true);
        MAJUNGA_SAUROPOD_HUNTER = b.comment("A sauropod hunter (its bite marks on Rapetosaurus bones): hungry, it takes on the young and the",
                "smaller sauropods, holding on until they weaken.").define("sauropodHunter", true);
        MAJUNGA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Carnotaurus 90, the Ceratosaurus 85).")
                .defineInRange("maxHealth", 85.0D, 10.0D, 2000.0D);
        MAJUNGA_ATTACK_DAMAGE = b.comment("Bite damage (the ambush bite x1.5, plus the held bites).")
                .defineInRange("attackDamage", 10.0D, 1.0D, 200.0D);
        MAJUNGA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("smilodon");
        SMILO_ATTACK_PLAYERS = b.comment("Whether the Smilodon hunts players (it hunts animals only when hungry). One named \"Diego\" never does.")
                .define("attackPlayers", true);
        SMILO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        SMILO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (and leave an embryo pod at the den).")
                .define("naturalBreeding", true);
        SMILO_POUNCE = b.comment("The pounce: it leaps at its quarry across open ground and up onto ledges.").define("pounce", true);
        SMILO_PIN_AND_STAB = b.comment("Pin, then stab: a pounce or bite on prey up to about twice its size wrestles it down and pins it,",
                "then the sabres go in (a huge bite and a deep bleeding wound). Hit it hard to break free.").define("pinAndStab", true);
        SMILO_SABRE_BLEEDING = b.comment("The sabres and claws leave bleeding wounds (Laceration, milk cures it).").define("sabreBleeding", true);
        SMILO_BROKEN_SABRES = b.comment("A sabre stab into armour (armor 10+) can snap a sabre: a \"Half Tooth\" stabs weaker and gives in to rivals.")
                .define("brokenSabres", true);
        SMILO_COVER_AMBUSH = b.comment("The ambush from cover: hungry, it crouches in tall grass, bushes, snow (pale coat) or the dark and",
                "bursts out at whatever passes (the first bite x1.5).").define("coverAmbush", true);
        SMILO_PRIDES = b.comment("Prides: Smilodons are allies, except strange adult males, who are rivals (the fight ends when one gives in).",
                "Off: they all tolerate each other.").define("prides", true);
        SMILO_PRIDE_HUNTING = b.comment("Pridemates join each other's hunts and take on big game together (an adult plant-eater up to ~3x its size).")
                .define("prideHunting", true);
        SMILO_PRIDE_CARE = b.comment("The pride cares for its wounded: shares its kills, defends and guards a hurt pridemate (which heals as it",
                "rests near them), and roars together at dusk.").define("prideCare", true);
        SMILO_COLD_ADAPTED = b.comment("Cold-adapted: it heals as it rests in cold biomes and never freezes; a hot day (desert, savanna, badlands)",
                "tires it when it runs in the sun, and it rests longer at midday.").define("coldAdapted", true);
        SMILO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Herrerasaurus 50, the Velociraptor 30).")
                .defineInRange("maxHealth", 55.0D, 10.0D, 2000.0D);
        SMILO_ATTACK_DAMAGE = b.comment("Bite damage (the pounce x1.2, the ambush bite x1.5, the sabre stab x2.6 - x1.6 with a broken sabre).")
                .defineInRange("attackDamage", 8.0D, 1.0D, 200.0D);
        SMILO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("suchomimus");
        SUCHO_ATTACK_PLAYERS = b.comment("Whether the Suchomimus hunts players (it hunts animals and fish only when hungry).").define("attackPlayers", true);
        SUCHO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        SUCHO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SUCHO_FISHING = b.comment("Whether it wades into rivers and lakes, stands still over a fish and snaps it out of the water with its jaws.")
                .define("fishing", true);
        SUCHO_WATER_SNAP = b.comment("The water's edge: by day it stands in the shallows at the bank and watches; whatever comes down to the",
                "water gets the crocodile snap - a surge and a bite (x1.35) that grips and drags its victim toward (or under) the water.")
                .define("waterSnap", true);
        SUCHO_THUMB_CLAWS = b.comment("The sickle thumb claws: its claw swipes leave a bleeding wound (Laceration, milk cures it).")
                .define("thumbClaws", true);
        SUCHO_GIVES_WAY = b.comment("It gives way to a Spinosaurus: head low, it backs off and leaves the river to it (it fights one only",
                "when cornered). Off: the Spinosaurus is a rival like any other big predator.").define("givesWayToSpinosaurus", true);
        SUCHO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Spinosaurus 150, the Baryonyx 90).")
                .defineInRange("maxHealth", 110.0D, 10.0D, 2000.0D);
        SUCHO_ATTACK_DAMAGE = b.comment("Bite damage (the crocodile snap x1.35, the thumb-claw swipe x0.75 plus the bleeding, the tail x0.8).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        SUCHO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("pteranodon");
        PTERO_ATTACK_PLAYERS = b.comment("Whether wild (untamed) Pteranodons dive at players' heads (they always go for small prey when hungry).")
                .define("attackPlayers", true);
        PTERO_SNATCH = b.comment("Whether a wild adult snatches prey (Jurassic Park III, Jurassic World): hungry, it dives on farm animals",
                "out in the open (pigs, sheep, goats and calves in its feet, chickens and rabbits in its beak), carries them up and drops",
                "them from a height - then lands and feeds on the carcass (eating the meat it drops).").define("snatch", true);
        PTERO_SNATCH_PLAYERS = b.comment("Whether it snatches players too: carried up and dropped - painful, but never fatal (the fall leaves",
                "you at least half a heart). Hit it, or press sneak again and again, to struggle free.").define("snatchPlayers", true);
        PTERO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        PTERO_TAMING = b.comment("Whether players can tame one: a hatchling bonds with the player who hatches it; an adult is won over",
                "with fish (cod, salmon, tropical fish), fed by hand while it trusts you.").define("taming", true);
        PTERO_RIDING = b.comment("Whether a saddled, tamed adult can be ridden and flown by its owner.").define("riding", true);
        PTERO_SAFE_DISMOUNT = b.comment("Whether sneaking in mid-air makes it come down instead of dropping you (you get off once it lands).")
                .define("safeDismount", true);
        PTERO_FISHING = b.comment("Whether a tamed one following its owner near water now and then dives for a fish and brings it back.")
                .define("fishesForOwner", true);
        PTERO_STAMINA = b.comment("Flight stamina multiplier for a ridden Pteranodon (1 = about two minutes of gliding, less when climbing;",
                "it recovers on the ground).").defineInRange("flightStamina", 1.0D, 0.1D, 20.0D);
        PTERO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140).").defineInRange("maxHealth", 40.0D, 4.0D, 2000.0D);
        PTERO_ATTACK_DAMAGE = b.comment("Beak stab damage (the diving strike from the air x1.5).").defineInRange("attackDamage", 6.0D, 1.0D, 200.0D);
        PTERO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("quetzalcoatlus");
        QUETZ_ATTACK_AIRCRAFT = b.comment("Whether an adult treats its airspace as its own (Jurassic World Dominion): it climbs after players",
                "flying with an elytra or riding a Pteranodon, rams them and knocks them out of the sky - riders are thrown off their",
                "mount. Off: it ignores what flies.").define("attackAircraft", true);
        QUETZ_BREAK_ELYTRA = b.comment("Whether its strike tears an elytra (it loses a chunk of durability) besides stopping the glide.")
                .define("damagesElytra", true);
        QUETZ_ATTACK_PLAYERS = b.comment("Whether a hungry (or badly hurt) adult stalks and stabs players on foot too. Off: on the ground",
                "it only fights back.").define("attackPlayers", true);
        QUETZ_SWALLOW_WHOLE = b.comment("Whether it swallows small prey whole (chickens, rabbits, cats, foxes, hatchlings and the smallest",
                "dinosaurs - never players or other players' pets): one stab and a gulp, nothing left behind.").define("swallowWhole", true);
        QUETZ_DISPLAYS = b.comment("Whether males meeting a rival (or courting a female) put on the crest display: drawn up tall, beak",
                "raised, wings mantled - and the beak-jabbing sparring match that follows; the loser walks away.").define("crestDisplays", true);
        QUETZ_SNATCH = b.comment("Whether a hungry adult snatches prey from the air: it stoops on a sheep, a pig, a goat, a calf or a cow out",
                "in the open, carries it off in its beak and drops it from a height, then lands and feeds on the carcass (the small",
                "stuff it still swallows whole on the ground).").define("snatch", true);
        QUETZ_SNATCH_PLAYERS = b.comment("Whether it snatches players it is hunting too: carried up in its beak and dropped - painful, but never",
                "fatal (the fall leaves you at least half a heart). Hit it, or press sneak again and again, to struggle free.")
                .define("snatchPlayers", true);
        QUETZ_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        QUETZ_SOARING_RANGE = b.comment("How far (blocks) it soars from its home ground on its long thermal-riding flights by day.")
                .defineInRange("soaringRange", 128.0D, 16.0D, 1024.0D);
        QUETZ_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Pteranodon 40).").defineInRange("maxHealth", 80.0D, 4.0D, 2000.0D);
        QUETZ_ATTACK_DAMAGE = b.comment("Beak stab damage (the ram from the air x1.5).").defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        QUETZ_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("dimorphodon");
        DIMORPH_ATTACK_PLAYERS = b.comment("Whether Dimorphodons mob players: anyone who comes near their eggs or chicks (after a warning screech),",
                "attacks one of them, or is being mobbed by a Pteranodon colony nearby. Off: they only ever go for small prey.")
                .define("attackPlayers", true);
        DIMORPH_FLOCK_MOBBING = b.comment("Whether one's shrill warning cry brings every Dimorphodon around to mob the threat (Jurassic World's",
                "Main Street swarm). Off: each fights its own battles.").define("flockMobbing", true);
        DIMORPH_TACKLE = b.comment("Whether its diving strike knocks people off balance (slowed for a moment) and now and then lifts a player",
                "clean off their feet before dropping them.").define("tackle", true);
        DIMORPH_FLIGHT = b.comment("Whether it flies (short flights from perch to perch, the diving attacks, fishing, riding a Pteranodon's",
                "wake). Off: it climbs and scrambles about on the ground.").define("flight", true);
        DIMORPH_CLIMBING = b.comment("Whether it climbs trunks, cliffs and walls and clings to them to rest, watch and roost.")
                .define("climbing", true);
        DIMORPH_FISHING = b.comment("Whether a hungry one flutters out over water and dips to snatch fish at the surface.").define("fishing", true);
        DIMORPH_SNATCH = b.comment("Whether a hungry one snatches small animals from the air - only what is smaller than itself: chicks,",
                "young rabbits, kittens and fox kits, silverfish, endermites, tadpoles, Microraptors, Microceratus and hatchlings",
                "(never anyone's pet, never players) - drops them from a height and lands to feed on the kill.")
                .define("snatch", true);
        DIMORPH_STAMINA_COST = b.comment("How fast flying tires it (1 = about 20 seconds of flapping from full breath; gliding and riding a",
                "Pteranodon's wake cost far less; it gets its breath back on the ground or clinging to a perch).")
                .defineInRange("staminaCost", 1.0D, 0.05D, 20.0D);
        DIMORPH_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        DIMORPH_MAX_HEALTH = b.comment("Max health of an adult (fragile: a hit in the air knocks it out of the sky; a chicken has 4).")
                .defineInRange("maxHealth", 8.0D, 1.0D, 2000.0D);
        DIMORPH_ATTACK_DAMAGE = b.comment("Bite damage (the diving strike x1.2, small prey snapped up x2.5).").defineInRange("attackDamage", 3.0D, 0.0D, 200.0D);
        DIMORPH_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("ludodactylus");
        LUDO_NEST_DEFENCE = b.comment("Whether it defends its colony's eggs and chicks: anyone who comes near gets the crest display and a",
                "screech, then the beak - and the colony joins in. Off: it only fights back when attacked.").define("nestDefence", true);
        LUDO_COLONY_MOBBING = b.comment("Whether one that is attacked (or is defending the nest) screeches and the whole colony mobs the",
                "attacker from the air. Off: each fights its own battles.").define("colonyMobbing", true);
        LUDO_FLIGHT = b.comment("Whether it flies (the quad launch, soaring over the coast, perching on cliffs, the fishing dives).",
                "Off: it walks on its folded wings.").define("flight", true);
        LUDO_FISHING = b.comment("Whether a hungry one flies out over water and plunges to seize fish in its toothed jaws.").define("fishing", true);
        LUDO_SNATCH = b.comment("Whether a hungry one snatches small animals from the air - only what is smaller than itself: chickens,",
                "rabbits, cats, foxes, frogs, hatchlings and the smallest dinosaurs (never anyone's pet, never players) - drops them",
                "from a height and lands to feed on the kill.").define("snatch", true);
        LUDO_CREST_DISPLAY = b.comment("Whether males show off their crests at the colony: drawn up tall, toothy jaws agape, head bobbing - to",
                "females and to rival males (who answer in kind; it never comes to blows).").define("crestDisplay", true);
        LUDO_LEAF_COUGH = b.comment("The fossil's leaf (the holotype has a leaf stuck in its jaw): now and then one snaps up a leaf by mistake",
                "and has a coughing, head-shaking fit to get it out again (cosmetic).").define("leafCough", true);
        LUDO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        LUDO_MAX_HEALTH = b.comment("Max health of an adult (the Pteranodon has 40, the Dimorphodon 8).").defineInRange("maxHealth", 24.0D, 2.0D, 2000.0D);
        LUDO_ATTACK_DAMAGE = b.comment("Bite damage of the toothed jaws (the strike from the air x1.3).").defineInRange("attackDamage", 4.0D, 0.0D, 200.0D);
        LUDO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("cearadactylus");
        CEARA_ATTACK_PLAYERS = b.comment("Whether Cearadactylus defend their nests against players: come near their eggs or chicks and they",
                "screech a warning; stay, and they dive at you from the air again and again (Crichton's aviary). Players who hit one",
                "are mobbed either way. Off: they never go for players (they don't hunt people in any case).").define("attackPlayers", true);
        CEARA_COLONY_MOBBING = b.comment("Whether one's colony call brings every adult around to mob the threat. Off: each fights alone.")
                .define("colonyMobbing", true);
        CEARA_FLIGHT = b.comment("Whether it flies (the quad launch, soaring, perching on cliffs and treetops, the skim, the dives).",
                "Off: it walks about on all fours on the ground.").define("flight", true);
        CEARA_FISHING = b.comment("Whether a hungry one skims open water for fish - long low passes with the toothed jaw tip in the water.")
                .define("fishing", true);
        CEARA_SNATCH = b.comment("Whether a hungry one snatches small animals from the air in its jaws - only what is much smaller than",
                "itself: chicks, young rabbits, frogs, tadpoles, the smallest hatchlings (never anyone's pet, never players).")
                .define("snatch", true);
        CEARA_STAMINA_COST = b.comment("How fast flying tires it (1 = about 35 seconds of flapping from full breath; gliding and skimming",
                "cost far less; it gets its breath back on a perch or on the ground).").defineInRange("staminaCost", 1.0D, 0.05D, 20.0D);
        CEARA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CEARA_MAX_HEALTH = b.comment("Max health of an adult (the Pteranodon has 40, the Dimorphodon 8).").defineInRange("maxHealth", 22.0D, 1.0D, 2000.0D);
        CEARA_ATTACK_DAMAGE = b.comment("Bite damage (the diving stab x1.0, small prey seized x2).").defineInRange("attackDamage", 5.0D, 0.0D, 200.0D);
        CEARA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("triceratops");
        TRIKE_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (display, snorts, pawing the ground) and",
                "charges them if they keep coming. Off: it only fights back.").define("territorial", true);
        TRIKE_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about).")
                .defineInRange("warnRadius", 12.0D, 4.0D, 48.0D);
        TRIKE_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        TRIKE_SICKNESS = b.comment("Whether eating lilac makes it sick, as in Jurassic Park (it lies down for a while; milk cures it).")
                .define("sickness", true);
        TRIKE_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140): a very hard animal to bring down.")
                .defineInRange("maxHealth", 130.0D, 10.0D, 2000.0D);
        TRIKE_ATTACK_DAMAGE = b.comment("Horn thrust damage (the gore at the end of a charge x1.8; a hatchling x0.15).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        TRIKE_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide and a bony frill.").defineInRange("armor", 10.0D, 0.0D, 30.0D);
        b.pop();
        b.push("gallimimus");
        GALLI_STAMPEDE = b.comment("Whether explosions, a predator's roar, fire and lava send the whole flock stampeding (a hunter it",
                "sees always does).").define("stampede", true);
        GALLI_TRAMPLE = b.comment("Whether a stampeding Gallimimus bowls over players and mobs in its way.").define("trample", true);
        GALLI_TRAMPLE_DAMAGE = b.comment("Damage dealt to whatever a stampeding Gallimimus runs into.").defineInRange("trampleDamage", 2.0D, 0.0D, 50.0D);
        GALLI_PACE_RIDERS = b.comment("Whether a flock races alongside players riding (or sprinting) past it, as in Jurassic World's",
                "Gyrosphere valley.").define("raceRiders", true);
        GALLI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        GALLI_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140): light-boned prey that lives by running.")
                .defineInRange("maxHealth", 30.0D, 4.0D, 2000.0D);
        GALLI_ATTACK_DAMAGE = b.comment("Damage of its defensive kick (a hatchling x0.15).").defineInRange("attackDamage", 5.0D, 0.0D, 200.0D);
        GALLI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("kairuku");
        KAIRU_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay their single egg.").define("naturalBreeding", true);
        KAIRU_SWIMMING = b.comment("Whether it flies under water: in deep water it tips forward and beats its flippers like wings, steering straight",
                "to its fish, diving after it, and racing away from marine predators (off: it only paddles at the surface).").define("swimming", true);
        KAIRU_PORPOISING = b.comment("Whether, racing along just under the surface (fleeing), it leaps clear of the water in arcs now and then.")
                .define("porpoising", true);
        KAIRU_SLIDING = b.comment("Whether it drops onto its belly and toboggans on snow and ice (and down slopes when it flees), much faster than it waddles.")
                .define("sliding", true);
        KAIRU_FISHING = b.comment("Whether it dives after fish and squid (and picks up raw fish lying about) when it is hungry.").define("fishing", true);
        KAIRU_COLONY = b.comment("The colony life: the ecstatic display (the braying chorus), preening each other, the huddle at night and in the cold,",
                "the chicks' creche and keeping to the coast.").define("colony", true);
        KAIRU_BROODING = b.comment("Whether the adults take turns standing over their egg (the egg on their feet) - it hatches sooner brooded.")
                .define("brooding", true);
        KAIRU_WARMTH = b.comment("Whether a player standing among a huddle of three or more is kept from freezing (powder snow).").define("warmth", true);
        KAIRU_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 20.0D, 1.0D, 2000.0D);
        KAIRU_ATTACK_DAMAGE = b.comment("Its peck (it never hunts players: it pecks back when hurt up close, and defends its chick).")
                .defineInRange("attackDamage", 3.0D, 0.0D, 200.0D);
        KAIRU_ARMOR = b.comment("Natural armor points (dense feathers over thick blubber).").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("ornithomimus");
        ORNI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ORNI_SWERVE = b.comment("The swerving escape: the flock wheels twice as often as the Gallimimus', and with a hunter close behind",
                "each one jinks aside with a sideways hop. (The stampede itself follows [gallimimus] stampede / trample.)").define("swerve", true);
        ORNI_WING_DISPLAY = b.comment("The wing display: males court females by spreading and fluttering their feathered arms, and a",
                "cornered one flings them open at its attacker.").define("wingDisplay", true);
        ORNI_CORNERED_KICK = b.comment("Run down with nowhere to go, it turns on the hunter (a player too) and kicks - then bolts again.")
                .define("corneredKick", true);
        ORNI_FORAGING = b.comment("The omnivore: hungry, it runs down and pecks up chickens, rabbits, frogs, silverfish and endermites, snaps",
                "up dropped eggs, raids turtle nests and pecks the berries off sweet-berry bushes.").define("foraging", true);
        ORNI_MAX_HEALTH = b.comment("Max health of an adult (the Gallimimus has 30).").defineInRange("maxHealth", 22.0D, 4.0D, 2000.0D);
        ORNI_ATTACK_DAMAGE = b.comment("Damage of its peck and kick (the cornered kick x1.4; a hatchling x0.15).")
                .defineInRange("attackDamage", 4.0D, 0.0D, 200.0D);
        ORNI_ARMOR = b.comment("Natural armor points (light, hollow bones: none).").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("pachycephalosaurus");
        PACHY_TERRITORIAL = b.comment("Whether adults warn off (head down, pawing, snorting), then ram, players who come too close.",
                "Off: it only fights back.").define("territorial", true);
        PACHY_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about;",
                "it rams inside about half of this).").defineInRange("warnRadius", 10.0D, 3.0D, 48.0D);
        PACHY_RAM_KNOCKBACK = b.comment("Strength of the knockback of a full dome ram (a goat's ram is about 2.5).")
                .defineInRange("ramKnockback", 4.5D, 0.0D, 20.0D);
        PACHY_RAM_VEHICLES = b.comment("Whether a ram knocks riders out of boats, minecarts and saddles and dents (damages) the vehicle,",
                "as the dome-head rammed the InGen hunters' vehicles in The Lost World.").define("ramVehicles", true);
        PACHY_RAM_WALLS = b.comment("Whether a charging Pachycephalosaurus smashes through weak walls in its way (planks, glass,",
                "doors, fences, mud brick... the #prehistoricreborn:pachycephalosaurus_rammable tag) - Fallen Kingdom's Stiggy.",
                "Needs mobGriefing and smashBlocks.").define("ramWalls", true);
        PACHY_CONTESTS = b.comment("Whether rival males hold head-butting contests (backing off and running at each other, domes",
                "cracking together, or shoving at each other's flanks).").define("contests", true);
        PACHY_DOME_PROTECTION = b.comment("Share of the damage the thick dome turns aside when hit from the front (0 = none).")
                .defineInRange("domeProtection", 0.35D, 0.0D, 0.9D);
        PACHY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        PACHY_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130): a stocky, 450 kg animal.")
                .defineInRange("maxHealth", 60.0D, 4.0D, 2000.0D);
        PACHY_ATTACK_DAMAGE = b.comment("Damage of a close head-butt (a full charging ram x1.7; a hatchling x0.15).")
                .defineInRange("attackDamage", 8.0D, 0.0D, 200.0D);
        PACHY_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        PACHY_BARRIER_RAM = b.comment("Whether a taunted Pachycephalosaurus goes after you through doors, gates, trapdoors, fences, walls",
                "and glass panes (the #prehistoricreborn:pachycephalosaurus_barriers tag) when you hide behind one: it walks up,",
                "backs off and rams it until it breaks (mobGriefing on) - or presses doors, gates and trapdoors open with its",
                "dome (mobGriefing off; then it never breaks a block, and rams a fence or an iron door only in vain).",
                "It does the same to get to a loud noise (a bell, a goat horn, a note block) from the other side.")
                .define("barrierRam", true);
        PACHY_GRUDGE_SECONDS = b.comment("How long (seconds) it holds a grudge against a player who taunted it (hit it, shot or threw",
                "something at it, ignored its warning, made a loud noise near it) - and comes after them, through doors.",
                "0 = no grudge (it only fights back while it can see you).").defineInRange("grudgeSeconds", 120, 0, 3600);
        PACHY_TAUNT_BY_PROJECTILES = b.comment("Whether anything a player throws or shoots that hits it - even a harmless snowball or",
                "egg - counts as a taunt.").define("tauntByProjectiles", true);
        PACHY_HEARS_NOISES = b.comment("Whether loud noises - a bell rung, a goat horn blown, a note block played - provoke it: it",
                "listens, then goes for the noise (the player who made it earns a grudge), through a door or fence if needed.")
                .define("hearsNoises", true);
        PACHY_NOISE_RANGE = b.comment("How far (blocks) such a noise provokes it.").defineInRange("noiseRange", 16, 4, 48);
        PACHY_NOISE_CALL_COOLDOWN = b.comment("Seconds between two angry calls (the threat snort, the bellow, the head toss, the listening",
                "stance) at what it hears - a bell on a redstone clock or rung over and over still draws it, but it calls at most",
                "this often (a herd takes turns). Real blows are not limited by this. 0 = no limit.")
                .defineInRange("noiseCallCooldownSeconds", 15, 0, 300);
        PACHY_RAM_IRON_DOORS = b.comment("Whether it can batter iron doors and iron trapdoors down too (more rams; mobGriefing on).",
                "Off: they stop it like a stone wall.").define("ramIronDoors", true);
        PACHY_BARRIER_TOUGHNESS = b.comment("Multiplier on the number of rams a barrier takes (glass pane 1, wooden fence or gate 2,",
                "wooden door 3, cobblestone wall 4, iron door 6 at 1.0).").defineInRange("barrierToughness", 1.0D, 0.1D, 10.0D);
        PACHY_BARRIER_DROPS = b.comment("Whether a smashed barrier drops as an item (like a block broken by hand) or is destroyed.")
                .define("barrierDrops", true);
        PACHY_FUTILE_RAMS = b.comment("mobGriefing off: how many times it rams a fence, wall or iron door it cannot open before it",
                "gives up (0 = it doesn't try).").defineInRange("futileRams", 2, 0, 10);
        b.pop();
        b.push("stygimoloch");
        STYGI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.", "(Its ram, the grudge, the door-ramming and its hearing follow the [pachycephalosaurus] settings: it is a dome-head too.)").define("naturalBreeding", true);
        STYGI_SPIKED_RAM = b.comment("Whether its ram rakes the target with the crown of horns (Laceration: bleeding; milk cures it).").define("spikedRam", true);
        STYGI_BOWLING_CHARGE = b.comment("Whether its charge bowls over everything smaller in its way - not only what it is after", "(knocked aside, off its feet and slowed: Stiggy bowling the guards over in Fallen Kingdom).").define("bowlingCharge", true);
        STYGI_RESTLESS_CAPTIVE = b.comment("Whether one shut in a small pen gets restless and rams the walls now and then -", "a wall of the weak blocks it can ram (the pachycephalosaurus_rammable tag) gives way after a few rams (needs mobGriefing).").define("restlessCaptive", true);
        STYGI_CROWN_DISPLAY = b.comment("Whether it warns off a threat (and its rivals) with its crown display: head lowered and", "swung from side to side, the horns shown off, with a rattling snort.").define("crownDisplay", true);
        STYGI_MAX_HEALTH = b.comment("Max health of an adult (the Pachycephalosaurus has 60).").defineInRange("maxHealth", 36.0D, 4.0D, 2000.0D);
        STYGI_ATTACK_DAMAGE = b.comment("Ram damage (a full charging ram x1.7).").defineInRange("attackDamage", 6.0D, 1.0D, 200.0D);
        STYGI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        b.pop();
        b.push("chilesaurus");
        CHILE_BLUFF = b.comment("Whether it bluffs small hunters (a Compsognathus, a Coelurus, a raptor, a wolf, a fox): it rears up and",
                "spreads its arms like a meat-eater, the herd joins in, and the hunter may back off. Off: it runs from every hunter.")
                .define("bluff", true);
        CHILE_BLUFF_CHANCE = b.comment("The chance a small hunter falls for the bluff (+8 % for each other adult of the herd displaying, -20 % if",
                "the hunter is hungry).").defineInRange("bluffChance", 0.6D, 0.0D, 1.0D);
        CHILE_SWIPE = b.comment("Whether, cornered or with its bluff called, it swipes with its blunt claws (a bruising shove: knocked back,",
                "slowed) before it runs. Off: it only runs.").define("swipe", true);
        CHILE_HERD_SIZE = b.comment("The most adults that keep together as one herd.").defineInRange("herdSize", 20, 2, 64);
        CHILE_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CHILE_MAX_HEALTH = b.comment("Max health of an adult (the Gallimimus has 30, the Hypsilophodon 16).")
                .defineInRange("maxHealth", 26.0D, 4.0D, 500.0D);
        CHILE_ATTACK_DAMAGE = b.comment("Claw swipe damage (a hatchling x0.15).").defineInRange("attackDamage", 4.0D, 0.0D, 100.0D);
        CHILE_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("mussaurus");
        MUSS_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MUSS_HERD_SIZE = b.comment("The most adults that keep together (adults keep to themselves: alone, in pairs or small herds; the",
                "young keep their own company - the hatchlings' creche, the juveniles' cohort).").defineInRange("herdSize", 6, 1, 64);
        MUSS_CRECHE_RADIUS = b.comment("How far (blocks) a hatchling on all fours wanders from the nesting ground it hatched at (its creche).")
                .defineInRange("crecheRadius", 10.0D, 3.0D, 64.0D);
        MUSS_COLONY_NESTING = b.comment("Whether a female lays her eggs among the other Mussaurus nests near by (or back at the nesting",
                "ground she hatched at): communal nesting grounds. Off: anywhere near.").define("colonyNesting", true);
        MUSS_REARING_DISPLAY = b.comment("Whether an adult meets an enemy with the rearing display (up on its hind legs, arms raised,",
                "thumb claws out) before it fights.").define("rearingDisplay", true);
        MUSS_THUMB_CLAW_BLEEDS = b.comment("Whether its thumb-claw swipe leaves a bleeding gash (laceration).").define("thumbClawBleeds", true);
        MUSS_HATCHLING_SPEED = b.comment("A hatchling's (on all fours) speed against an adult's.").defineInRange("hatchlingSpeed", 0.5D, 0.1D, 1.0D);
        MUSS_MAX_HEALTH = b.comment("Max health of an adult (the Chilesaurus has 26, the Maiasaura 90).")
                .defineInRange("maxHealth", 60.0D, 4.0D, 2000.0D);
        MUSS_ATTACK_DAMAGE = b.comment("Thumb-claw swipe damage (the tail swipe 0.8 x; a hatchling x0.15).").defineInRange("attackDamage", 7.0D, 0.0D, 200.0D);
        MUSS_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("therizinosaurus");
        THERI_TERRITORIAL = b.comment("Whether it warns off, then charges, players who come too close (Jurassic World Dominion). Off: it",
                "only fights back.").define("territorial", true);
        THERI_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (it charges inside half of it).")
                .defineInRange("warnRadius", 14.0D, 3.0D, 48.0D);
        THERI_MOVEMENT_VISION = b.comment("Whether its poor eyes only pick up movement: keep still (and quiet) and it loses you, even",
                "close up. Off: it sees like the other animals.").define("movementVision", true);
        THERI_CLAWS_BLEED = b.comment("Whether its claws leave a bleeding wound (laceration) that deepens with every slash.").define("clawsBleed", true);
        THERI_IMPALE = b.comment("Whether it impales big opponents on its claws (both arms driven in: x2.5 damage, pinned in place).")
                .define("impale", true);
        THERI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        THERI_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Giganotosaurus 165).")
                .defineInRange("maxHealth", 150.0D, 10.0D, 2000.0D);
        THERI_ATTACK_DAMAGE = b.comment("Claw slash damage (the impale x2.5 on a big animal, x1.6 on anything smaller; a hatchling x0.15).")
                .defineInRange("attackDamage", 14.0D, 1.0D, 200.0D);
        THERI_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        b.pop();
        b.push("stegosaurus");
        STEGO_GUARDS_CALVES = b.comment("Whether adults with calves about warn off, then tail-swing, players who come near (The Lost World),",
                "and come for a stranger who grabs at a calf. Off: it only fights back.").define("guardsCalves", true);
        STEGO_WARN_RADIUS = b.comment("How close (blocks) a player may come to an adult with calves before it warns them off (x1.5).")
                .defineInRange("warnRadius", 8.0D, 3.0D, 48.0D);
        STEGO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        STEGO_STARTLE = b.comment("Whether loud noises close by and blows from behind startle it (a small brain): it jumps and lashes",
                "out with its tail at whatever is behind it.").define("startle", true);
        STEGO_PLATE_FLUSH = b.comment("Whether its plates flush red when it is alarmed, threatened or fighting.").define("plateFlush", true);
        STEGO_THAGOMIZER_BLEEDS = b.comment("Whether a hit from the tail spikes (the thagomizer) leaves a bleeding wound (laceration).")
                .define("thagomizerBleeds", true);
        STEGO_SICKNESS = b.comment("Whether eating lilac makes it sick, as in the Jurassic Park novel (it lies down for a while; milk cures it).")
                .define("sickness", true);
        STEGO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130).")
                .defineInRange("maxHealth", 110.0D, 10.0D, 2000.0D);
        STEGO_ATTACK_DAMAGE = b.comment("Tail spike damage (a thagomizer swing x1.6; a hatchling x0.15).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        STEGO_ARMOR = b.comment("Natural armor points (the T. rex has 7): the plates and the throat ossicles.").defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("styracosaurus");
        STYRACO_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (the spiked frill shaken, snorts, pawing",
                "the ground) and charges them if they keep coming. Off: it only fights back.").define("territorial", true);
        STYRACO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about).")
                .defineInRange("warnRadius", 10.0D, 3.0D, 48.0D);
        STYRACO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        STYRACO_CALF_RING = b.comment("Whether a herd with calves forms a defensive RING when a predator comes: the adults stand round the",
                "calves facing outward, horns and spikes to the front, and charge out at a hunter that comes too close.").define("calfRing", true);
        STYRACO_SPIKED_FRILL = b.comment("Whether the frill spikes and the nasal horn hurt whatever bites or strikes its head, neck or frill",
                "(like Thorns).").define("spikedFrill", true);
        STYRACO_SPIKE_DAMAGE = b.comment("Damage the frill spikes deal back to an attacker (plus a little of the blow it took).")
                .defineInRange("spikeDamage", 3.0D, 0.0D, 40.0D);
        STYRACO_GORE_BLEEDS = b.comment("Whether a gore from the long nasal horn leaves a bleeding wound (laceration).").define("goreBleeds", true);
        STYRACO_INTIMIDATION = b.comment("Whether its frill display can bluff off a predator that isn't starving - the more of the herd",
                "displaying together, the bigger the hunter they can face down.").define("intimidation", true);
        STYRACO_MIXED_HERDS = b.comment("Whether a lone adult joins a herd of Triceratops or Stegosaurus (the mixed herds of the films) and",
                "helps defend their calves.").define("mixedHerds", true);
        STYRACO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130): two thirds of a Triceratops' size.")
                .defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        STYRACO_ATTACK_DAMAGE = b.comment("Horn thrust damage (the gore at the end of a charge x2.0; a hatchling x0.15).")
                .defineInRange("attackDamage", 10.0D, 1.0D, 200.0D);
        STYRACO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide and the bony, spiked frill.")
                .defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("ankylosaurus");
        ANKY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ANKY_HUNKER = b.comment("Whether it crouches low to guard its soft belly when a predator threatens it or it is fighting",
                "(slower, harder to hurt, impossible to flip).").define("hunker", true);
        ANKY_CAN_BE_FLIPPED = b.comment("Whether a big predator (T. rex, Indominus, Giganotosaurus...) can flip a standing Ankylosaurus onto its",
                "back (Jurassic World) - helpless for a few seconds, its unarmoured belly taking double damage.").define("canBeFlipped", true);
        ANKY_CLUB_BREAKS_BONES = b.comment("Whether a blow of the tail club breaks bones (Broken Bone: slower, weaker jumps; deepens with",
                "each hit) and staggers big predators.").define("clubBreaksBones", true);
        ANKY_STAMPEDE = b.comment("Whether explosions, fire and lava send the herd stampeding away, bowling over whatever is in the way",
                "(the eruption of Fallen Kingdom).").define("stampede", true);
        ANKY_CLUB_CONTESTS = b.comment("Whether rival males hold tail-club contests, swinging at each other's flanks until one gives way",
                "(the flank injuries of the fossil ankylosaur Zuul).").define("clubContests", true);
        ANKY_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130; its armour does the rest).")
                .defineInRange("maxHealth", 120.0D, 10.0D, 2000.0D);
        ANKY_ATTACK_DAMAGE = b.comment("Tail club damage (a club blow x1.9; a hatchling x0.15).")
                .defineInRange("attackDamage", 12.0D, 1.0D, 200.0D);
        ANKY_ARMOR = b.comment("Natural armor points (the T. rex has 7): the osteoderm armour (blows from above and the sides are",
                "reduced further; the belly is its weak spot).").defineInRange("armor", 16.0D, 0.0D, 30.0D);
        b.pop();
        b.push("paraceratherium");
        PARACER_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (the pair leaves an embryo pod: a mammal).")
                .define("naturalBreeding", true);
        PARACER_PROTECTIVE_MOTHERS = b.comment("Whether a mother with a calf is fiercely PROTECTIVE (Walking with Beasts): she warns off players",
                "and predators that come too close to it, stands over it when a hunter shows up, and goes for whatever hurts it, harder",
                "and further than she would for herself. Off: it is a placid giant that only fights back.").define("protectiveMothers", true);
        PARACER_WARN_RADIUS = b.comment("How close (blocks) a player may come to a mother's calf before she warns them off.")
                .defineInRange("warnRadius", 12.0D, 3.0D, 48.0D);
        PARACER_CALF_SHELTER = b.comment("Whether a calf keeps close to its mother and, when danger comes, runs in UNDER her - between her long",
                "legs, where no hunter can reach it without facing her.").define("calfShelter", true);
        PARACER_NECK_FIGHTS = b.comment("Whether rival males fight for dominance by NECKING, like giraffes: side by side, swinging their long",
                "necks and heavy heads into each other and shoving, until one gives way (no one is killed).").define("neckFights", true);
        PARACER_STOMP = b.comment("Whether it fights with the REARING STOMP (it rears up on its hind legs and brings its fore feet down",
                "on what is in front of it - crushing to anything small) and the hind-leg KICK at what is behind it. Off: only",
                "the swing of its neck and head.").define("stompAndKick", true);
        PARACER_DUST_BATHS = b.comment("Whether it takes DUST BATHS on sand, red sand, coarse dirt and the like - lying down and rolling to",
                "coat itself against the sun and the flies (more often in the heat): it shakes off harmful effects and heals a little.")
                .define("dustBaths", true);
        PARACER_DROUGHT_HARDY = b.comment("Whether it is built for the heat and the drought of the Oligocene's dry basins: it drinks half as",
                "often as other animals, and browses cactus and dead bushes when it must.").define("droughtHardy", true);
        PARACER_TAMING = b.comment("Whether it can be TAMED: a calf imprints on whoever hatches or first feeds it, and when that player has",
                "hand-fed it often enough it is theirs (it follows them, waits when told, defends them) - and a grown one can be",
                "ridden (the biggest mount in the mod).").define("taming", true);
        PARACER_TAME_FEEDINGS = b.comment("How many times (at least 5 seconds apart) its imprinted player must hand-feed it to tame it.")
                .defineInRange("tameFeedings", 8, 1, 100);
        PARACER_RIDING = b.comment("Whether a tamed, saddled adult can be ridden by its owner (two seats: a passenger climbs on behind; the",
                "jump key rears it for the stomp, held it kicks behind or swings its neck).").define("riding", true);
        PARACER_CHARGE_KNOCK = b.comment("Whether its ridden heavy TROT (the sprint key) shoulders aside (and hurts) mobs it runs into that are",
                "much smaller than it.").define("chargeKnockAside", true);
        PARACER_CALF_GROWTH_DAYS = b.comment("How many Minecraft days a calf takes to grow up (most animals take one: a slow-growing,",
                "long-lived giant).").defineInRange("calfGrowthDays", 2.5D, 1.0D, 20.0D);
        PARACER_MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130, the Brachiosaurus 360, the Patagotitan 520): the",
                "largest land mammal ever, 15 tonnes.").defineInRange("maxHealth", 300.0D, 10.0D, 4000.0D);
        PARACER_ATTACK_DAMAGE = b.comment("Base damage (the rearing stomp x1.6 - x2 on anything small; the hind kick x1.4; the neck swing x1.0;",
                "a calf x0.15).").defineInRange("attackDamage", 16.0D, 1.0D, 200.0D);
        PARACER_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick, folded rhinoceros hide.")
                .defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("vectipelta");
        VECTI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        VECTI_CROUCH = b.comment("Whether it drops into its DEFENSIVE CROUCH when a predator comes close, threatens it or fights it: the",
                "belly pressed to the ground, the spikes out - slow, hard to hurt, and impossible to get under or flip.").define("crouch", true);
        VECTI_CAN_BE_FLIPPED = b.comment("Whether a big predator (twice its size or more) can roll a standing (not crouched) Vectipelta onto its",
                "back - helpless for a few seconds, its soft belly taking double damage.").define("canBeFlipped", true);
        VECTI_SPIKES = b.comment("Whether whatever bites or claws at it up close is hurt by its blade spikes (and bleeds) - more so when it",
                "is crouched with the spikes turned out.").define("spikes", true);
        VECTI_SPIKE_DAMAGE = b.comment("Damage the spikes do back (plus 20% of the blow, up to 5 more; x1.4 crouched).")
                .defineInRange("spikeDamage", 3.0D, 0.0D, 50.0D);
        VECTI_FLANK_SWING = b.comment("Whether it fights with the FLANK SWING: something beside it gets the shoulder and flank spikes driven",
                "into it by a sideways lunge of the whole body (as well as the spiked tail).").define("flankSwing", true);
        VECTI_TAIL_BLEEDS = b.comment("Whether the spiked tail swipe and the flank swing leave a bleeding wound (Laceration, deepens with each",
                "hit).").define("spikesBleed", true);
        VECTI_GROUP_SIZE = b.comment("The most adults that keep together (it lives alone or in a small group).")
                .defineInRange("groupSize", 3, 1, 12);
        VECTI_MAX_HEALTH = b.comment("Max health of an adult (the Ankylosaurus has 120, the Stegosaurus 110): a small armoured dinosaur.")
                .defineInRange("maxHealth", 60.0D, 10.0D, 2000.0D);
        VECTI_ATTACK_DAMAGE = b.comment("Spiked tail swipe damage (the swipe x1.3, the flank swing x1.1; a hatchling x0.15).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        VECTI_ARMOR = b.comment("Natural armor points (the T. rex has 7, the Ankylosaurus 16): osteoderms, the blade spikes and the",
                "sacral shield over the hips (blows to the hips and arrows are reduced further; the belly is its weak spot).")
                .defineInRange("armor", 12.0D, 0.0D, 30.0D);
        b.pop();
        b.push("sinoceratops");
        SINO_TERRITORIAL = b.comment("Whether an adult warns off players who come too close (the crowned frill shaken, snorts, pawing",
                "the ground) and charges them if they keep coming. Off: it only fights back.").define("territorial", true);
        SINO_WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off (x1.5 with calves about). Smaller",
                "than a Triceratops': it is more tolerant.").defineInRange("warnRadius", 8.0D, 3.0D, 48.0D);
        SINO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SINO_CALF_RING = b.comment("Whether a herd with calves forms a defensive RING when a predator comes (the adults round the calves,",
                "facing outward) and charges out at a hunter that comes too close.").define("calfRing", true);
        SINO_FOOD_CALMS = b.comment("Whether food calms it: holding out its food stops a warning (it comes over to sniff instead), and",
                "feeding an angry adult by hand - or holding food out to one that hasn't been hurt by you - makes it",
                "forgive you; fed, it tolerates you for a few minutes.").define("foodCalms", true);
        SINO_CURIOUS = b.comment("Whether it is curious about players lying down (asleep, crawling or badly hurt): it comes over,",
                "sniffs them and licks their face (Fallen Kingdom, Owen paralysed on the ground), and trusts them afterwards.")
                .define("curious", true);
        SINO_BREAK_FREE = b.comment("Whether an adult bitten by a big predator twists free with a crushing headbutt that throws the",
                "hunter back and staggers it (Fallen Kingdom: the Carnotaurus) - then bolts if it is badly hurt.").define("breakFree", true);
        SINO_CROWN_SHIELD = b.comment("Whether the frill and its crown of hornlets turn blows aimed at its head and face (a quarter less",
                "damage from the front).").define("crownShield", true);
        SINO_STAMPEDE = b.comment("Whether a herd STAMPEDES from a lab hybrid (Indominus, Scorpios...) instead of standing its ground,",
                "knocking aside whatever is in its way - and crashing into walls (Camp Cretaceous).").define("stampede", true);
        SINO_FEARS_FIRE = b.comment("Whether it backs away from lava and fire close by (Fallen Kingdom: driven off by the lava).")
                .define("fearsFire", true);
        SINO_MIXED_HERDS = b.comment("Whether a lone adult joins a herd of Triceratops or Styracosaurus (the mixed ceratopsian herds of",
                "Dominion's Biosyn Valley).").define("mixedHerds", true);
        SINO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130, the Styracosaurus 90).")
                .defineInRange("maxHealth", 110.0D, 10.0D, 2000.0D);
        SINO_ATTACK_DAMAGE = b.comment("Horn thrust / headbutt damage (the gore at the end of a charge x1.9; the break-free ram x1.4; a",
                "hatchling x0.15).").defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        SINO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide and the bony, crowned frill.")
                .defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("hadrosaurs");
        HADRO_ALARM_RADIUS = b.comment("How far (blocks) a duck-bill's alarm call (Parasaurolophus...) sets every plant-eater running",
                "(the big ones that stand their ground turn to face the danger instead); animals within half of it scatter.")
                .defineInRange("alarmRadius", 48.0D, 0.0D, 160.0D);
        HADRO_ALARM_MESSAGES = b.comment("Whether players within twice that range are told an alarm call was heard, and from which direction.")
                .define("alarmMessages", true);
        HADRO_TRAMPLE = b.comment("Whether a stampeding herd tramples flowers, crops, saplings and fences in its way (also needs mobGriefing",
                "and smashBlocks). People and animals in the way are bowled over either way.").define("trample", true);
        b.pop();
        b.push("parasaurolophus");
        PARA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        PARA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Triceratops 130): it runs rather than fights.")
                .defineInRange("maxHealth", 80.0D, 10.0D, 2000.0D);
        PARA_ATTACK_DAMAGE = b.comment("Tail swing / kick / rearing strike damage (a hatchling x0.15).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        PARA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("corythosaurus");
        CORY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs (a male's crest display in the",
                "breeding season can also win a female over).").define("naturalBreeding", true);
        CORY_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Parasaurolophus 80): it runs rather than fights.")
                .defineInRange("maxHealth", 85.0D, 10.0D, 2000.0D);
        CORY_ATTACK_DAMAGE = b.comment("Tail swing / kick / rearing strike damage (a hatchling x0.15).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        CORY_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        CORY_BOOM_RADIUS = b.comment("How far (blocks) its booming contact call carries: herd mates that have strayed further than the herd's",
                "range head back to the caller. 0 = off.").defineInRange("boomRadius", 72.0D, 0.0D, 192.0D);
        CORY_CREST_DISPLAY = b.comment("Whether adult males flush their crests in bright breeding colours in the breeding season (the three days",
                "around each full moon, or while in love) and show them off to the females - and face down rival males.")
                .define("crestDisplay", true);
        CORY_WATER_REFUGE = b.comment("Whether it takes to deep water to escape a land predator (it outswims them; not from the swimmers).")
                .define("waterRefuge", true);
        b.pop();
        b.push("edmontosaurus");
        EDMONTO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs (a male's comb display in the",
                "breeding season can also win a female over).").define("naturalBreeding", true);
        EDMONTO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Parasaurolophus 80): one of the biggest duck-bills.")
                .defineInRange("maxHealth", 120.0D, 10.0D, 2000.0D);
        EDMONTO_ATTACK_DAMAGE = b.comment("Tail swing / kick / rearing strike damage (a hatchling x0.15).")
                .defineInRange("attackDamage", 9.0D, 1.0D, 200.0D);
        EDMONTO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        EDMONTO_COMB_DISPLAY = b.comment("Whether grown males flush their fleshy combs in the breeding season (the three days around each full",
                "moon, or while in love) and in a stand-off, and show them off to the females.").define("combDisplay", true);
        EDMONTO_STANDOFF = b.comment("Whether a herd of three or more healthy adults first stands and faces a big predator (the males bellow,",
                "the females rear) until one breaks ranks and the herd stampedes (Walking with Dinosaurs).").define("standoff", true);
        EDMONTO_TAIL_BITE = b.comment("Chance that a big predator's bite from behind lands on the tail: half damage, it tears free and runs, and",
                "it carries the healed scars (the bitten fossil tails). 0 = off.").defineInRange("tailBiteChance", 0.6D, 0.0D, 1.0D);
        EDMONTO_MIGRATION = b.comment("Whether herds of three or more migrate: every few days the leader takes the herd a long way across",
                "country, then back the other way the next time.").define("migration", true);
        EDMONTO_MIGRATION_DAYS = b.comment("Minecraft days between a herd's migrations.").defineInRange("migrationDays", 3.0D, 1.0D, 100.0D);
        EDMONTO_MIGRATION_DISTANCE = b.comment("How far one migration goes (blocks).").defineInRange("migrationDistance", 160.0D, 32.0D, 1024.0D);
        EDMONTO_WATER_REFUGE = b.comment("Whether it takes to deep water to escape a land predator (not from the swimmers).")
                .define("waterRefuge", true);
        b.pop();
        b.push("iguanodon");
        IGUANO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        IGUANO_THUMB_SPIKE = b.comment("Whether it fights with its thumb spikes: rearing up, it stabs down with them - a deep, bleeding wound", "(Laceration) that knocks a raised shield aside.").define("thumbSpike", true);
        IGUANO_STAND_TOGETHER = b.comment("Whether a herd of three or more adults stands its ground against a predator instead of running:", "shoulder to shoulder, facing it, bellowing and stabbing with their thumb spikes.").define("standTogether", true);
        IGUANO_MIGRATION = b.comment("Whether the herd now and then treks a long way across country to new nesting grounds (and next time back).").define("migration", true);
        IGUANO_MIGRATION_DAYS = b.comment("Days between treks.").defineInRange("migrationDays", 4.0D, 1.0D, 100.0D);
        IGUANO_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 90.0D, 4.0D, 2000.0D);
        IGUANO_ATTACK_DAMAGE = b.comment("Damage (the thumb-spike stab x1.4).").defineInRange("attackDamage", 9.0D, 1.0D, 200.0D);
        IGUANO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("lambeosaurus");
        LAMBEO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        LAMBEO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Corythosaurus 85): the biggest crested duck-bill, but it",
                "still runs rather than fights.").defineInRange("maxHealth", 95.0D, 10.0D, 2000.0D);
        LAMBEO_ATTACK_DAMAGE = b.comment("Tail swing / kick / rearing strike damage (a hatchling x0.15).")
                .defineInRange("attackDamage", 8.0D, 1.0D, 200.0D);
        LAMBEO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        LAMBEO_SENTINELS = b.comment("Whether a herd posts SENTINELS: one adult (two in a big herd) stands watch up on its hind legs while the",
                "others feed, taking turns; a sentinel spots predators much further off and gives the alarm.").define("sentinels", true);
        LAMBEO_SENTINEL_RANGE = b.comment("How far (blocks) a sentinel spots a predator it can see (the others notice only hunters close by or",
                "coming for the herd).").defineInRange("sentinelRange", 64.0D, 16.0D, 128.0D);
        LAMBEO_SENTINEL_HERD = b.comment("The smallest herd (grown animals) that posts a sentinel.").defineInRange("sentinelHerdSize", 3, 2, 16);
        LAMBEO_WATCH_SECONDS = b.comment("How long (seconds) one animal stands watch before it hands over to the next.")
                .defineInRange("watchSeconds", 45, 10, 600);
        LAMBEO_MOBBING = b.comment("Whether the herd MOBS a small hunter (a lone raptor, a wolf...) instead of running: the honking threat call,",
                "the grown animals turn on it with kicks and tail while the calves run. A pack, or a big hunter, still sends it running.")
                .define("mobbing", true);
        LAMBEO_WATER_REFUGE = b.comment("Whether it takes to deep water to escape a land predator (a coast and river-delta animal; not from the",
                "swimmers).").define("waterRefuge", true);
        b.pop();
        b.push("sauropods");
        SAUROPOD_REARING = b.comment("Whether the long-necked giants rear up on their hind legs - to reach the highest leaves, to call, and to",
                "stomp an enemy in front of them - and come down with a ground-shaking thud.").define("rearing", true);
        SAUROPOD_SNEEZE = b.comment("Whether one you hand-feed up close sometimes sneezes all over you (Jurassic Park).").define("sneeze", true);
        SAUROPOD_TRAMPLE = b.comment("Whether their feet crush flowers, grass, saplings and crops as they walk (needs mobGriefing) and tread",
                "on chicken-sized animals that don't get out of the way.").define("trample", true);
        b.pop();
        b.push("brachiosaurus");
        BRACHIO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        BRACHIO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140): the biggest animal in the mod.")
                .defineInRange("maxHealth", 300.0D, 10.0D, 4000.0D);
        BRACHIO_ATTACK_DAMAGE = b.comment("Tail swing damage (the rear-up stomp x1.6; a hatchling x0.15).").defineInRange("attackDamage", 16.0D, 1.0D, 200.0D);
        BRACHIO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide.").defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("diplodocus");
        DIPLO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay a clutch of eggs.").define("naturalBreeding", true);
        DIPLO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Brachiosaurus 300): long but lightly built.")
                .defineInRange("maxHealth", 220.0D, 10.0D, 4000.0D);
        DIPLO_ATTACK_DAMAGE = b.comment("Tail swing damage (the whip crack of the lash x2, the thick of the tail x0.9, the thumb-claw stomp x1.6;",
                "a hatchling x0.15).").defineInRange("attackDamage", 14.0D, 1.0D, 200.0D);
        DIPLO_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        DIPLO_WHIP_CRACK = b.comment("Whether what the lash at the end of the tail catches is struck with the CRACK (double damage, thrown far,",
                "a player left reeling).").define("whipCrack", true);
        DIPLO_WARNING_CRACK = b.comment("Whether it warns prowling predators off with a crack of its tail (ordinary predators usually give up",
                "their quarry) or by rearing up in the tripod.").define("warningCrack", true);
        DIPLO_SWEEP_FEEDING = b.comment("Whether, grazing, it sweeps its long neck across a wide arc and crops the plants all round it from one spot",
                "(needs mobGriefing to remove them).").define("sweepFeeding", true);
        DIPLO_HATCHLINGS_HIDE = b.comment("Whether hatchlings run for the cover of the trees and, keeping still under the canopy, go unseen by",
                "hunters until they come close (Walking with Dinosaurs).").define("hatchlingsHide", true);
        b.pop();
        b.push("ankylodocus");
        ANKYDOC_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ANKYDOC_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Diplodocus 220, the Brachiosaurus 300): the largest",
                "bioengineered species.").defineInRange("maxHealth", 320.0D, 10.0D, 4000.0D);
        ANKYDOC_ATTACK_DAMAGE = b.comment("Tail club damage (the club x1.9, the thick of the tail sweeping past x0.5, the rear-up stomp x1.6;",
                "a hatchling x0.15).").defineInRange("attackDamage", 16.0D, 1.0D, 200.0D);
        ANKYDOC_ARMOR = b.comment("Natural armor points (the T. rex has 7, the Ankylosaurus 16): osteoderm chainmail.")
                .defineInRange("armor", 18.0D, 0.0D, 30.0D);
        ANKYDOC_CLUB_BREAKS_BONES = b.comment("Whether the tail club gives what it strikes a Broken Bone (slower, weaker jumps; each blow deepens",
                "it) and makes a big predator stagger.").define("clubBreaksBones", true);
        ANKYDOC_SPIKES = b.comment("Whether whatever bites or claws at it up close is hurt by its spikes (a predator bleeds).").define("spikes", true);
        ANKYDOC_SPIKE_DAMAGE = b.comment("Damage the spikes do back (plus 15% of the blow, up to 5 more).")
                .defineInRange("spikeDamage", 3.0D, 0.0D, 50.0D);
        ANKYDOC_WARNING_SWING = b.comment("Whether it warns prowling predators off with a swing of its club through the air (ordinary predators",
                "usually give up; a starving one or a lab hybrid does not).").define("warningSwing", true);
        ANKYDOC_GROUND_SHAKE = b.comment("Whether an adult's footfalls shake the ground (dust, a camera tremble close by).").define("groundShake", true);
        b.pop();
        b.push("mamenchisaurus");
        MAMEN_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAMEN_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Diplodocus 220, the Brachiosaurus 300).")
                .defineInRange("maxHealth", 260.0D, 10.0D, 4000.0D);
        MAMEN_ATTACK_DAMAGE = b.comment("Tail swing damage (the tail club x1.8, the thick of the tail x0.9, the rear-up stomp x1.6;",
                "a hatchling x0.15).").defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        MAMEN_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        MAMEN_REACH_FEEDING = b.comment("Whether it feeds from one spot as far as its 13-block neck reaches - across water, ravines and walls",
                "(bamboo first; needs mobGriefing to remove the plants).").define("reachFeeding", true);
        MAMEN_TAIL_CLUB = b.comment("Whether what its tail club hits gets a broken bone (and a big predator staggers).").define("tailClub", true);
        MAMEN_SENTINEL = b.comment("Whether it keeps a lookout over 56 blocks and its alarm bellow warns every plant-eater round about.")
                .define("sentinel", true);
        MAMEN_ROUNDUP_PANIC = b.comment("Whether riders and vehicles racing through the herd or under its belly (The Lost World's roundup),",
                "fire and explosions set the herd stampeding.").define("roundupPanic", true);
        MAMEN_CALVES_SHELTER = b.comment("Whether calves in danger run to keep under an adult's belly, where hunters can't get at them.")
                .define("calvesShelter", true);
        b.pop();
        b.push("apatosaurus");
        APATO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        APATO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Brachiosaurus 300): a massive, heavy sauropod.")
                .defineInRange("maxHealth", 280.0D, 10.0D, 4000.0D);
        APATO_ATTACK_DAMAGE = b.comment("Tail crack damage (the rear-up stomp x1.6; a hatchling x0.15).").defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        APATO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide.").defineInRange("armor", 8.0D, 0.0D, 30.0D);
        APATO_TAIL_CRACK = b.comment("Whether its whip tail cracks with a supersonic BANG: a shockwave that throws everything in the sweep",
                "back and leaves players near it dazed; it also cracks it as a warning at predators that come near the herd.")
                .define("tailCrack", true);
        APATO_MOURNING = b.comment("Whether the herd mourns its dead: when one dies, the others gather round where it fell and low-call over",
                "it for a while (the Gyrosphere valley, Jurassic World).").define("mourning", true);
        APATO_STAMPEDE = b.comment("Whether fire, lava and explosions panic the herd into a stampede that tramples whatever is in its way",
                "(the eruption of Mount Sibo, Fallen Kingdom).").define("stampede", true);
        APATO_CALF_RING = b.comment("Whether the adults ring the calves (calves in the middle, the adults round them) when a predator comes.")
                .define("calfRing", true);
        b.pop();
        b.push("brontosaurus");
        BRONTO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.", "(The whip crack, the mourning, comforting the wounded, the stampede and the calf ring follow the [apatosaurus] settings:", "it is its closest cousin.)").define("naturalBreeding", true);
        BRONTO_THUNDER_STOMP = b.comment("Whether its rear-up stomp lands like thunder (the \"thunder lizard\"): a boom heard far off and a", "shockwave that throws everything around it back, hurts and slows it.").define("thunderStomp", true);
        BRONTO_NECK_SLAM = b.comment("Whether it swings its long neck sideways into an attacker beside it (Taylor et al. 2015:", "apatosaurine necks as weapons) - a heavy blow that knocks it far aside.").define("neckSlam", true);
        BRONTO_NECK_SPARRING = b.comment("Whether rival adult males now and then stand side by side and spar, slamming their necks", "together (no real wounds): the loser walks off.").define("neckSparring", true);
        BRONTO_INFRASOUND_CALL = b.comment("Whether it keeps in touch with its herd by a deep, far-carrying rumble (heard 200 blocks off):", "a lone one walks to the call, and an alarm rumble puts every one within 96 blocks on guard.").define("infrasoundCall", true);
        BRONTO_MAX_HEALTH = b.comment("Max health of an adult (the Apatosaurus has 280).").defineInRange("maxHealth", 300.0D, 10.0D, 4000.0D);
        BRONTO_ATTACK_DAMAGE = b.comment("Damage (the whip crack, the neck slam x1.3, the thunder stomp x1.6 plus its shockwave).").defineInRange("attackDamage", 16.0D, 1.0D, 400.0D);
        BRONTO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 8.0D, 0.0D, 30.0D);
        b.pop();
        b.push("camarasaurus");
        CAMARA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CAMARA_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Apatosaurus 280): a compact, heavy sauropod.")
                .defineInRange("maxHealth", 240.0D, 10.0D, 4000.0D);
        CAMARA_ATTACK_DAMAGE = b.comment("Tail sweep damage (the rear-up stomp x1.6; a hatchling x0.15).").defineInRange("attackDamage", 13.0D, 1.0D, 200.0D);
        CAMARA_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick hide.").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        CAMARA_MIGRATION = b.comment("Whether the herd migrates: every day or two the leader trumpets and sets off on a long trek (100-200 blocks),",
                "the herd following in a single-file column with the calves in the middle (the isotopes in its teeth).").define("migration", true);
        CAMARA_TOUGH_DIET = b.comment("Whether its spoon teeth crop the coarse plants the other plant-eaters leave: dead bushes, cacti, bamboo,",
                "sugar cane, vines, azaleas, saplings - and it chews twigs (sticks are hand food).").define("toughDiet", true);
        CAMARA_HATCHLINGS_HIDE = b.comment("Whether a calf in danger (with no adults close by) runs into the undergrowth and freezes there, all but",
                "invisible to hunters until they come very close.").define("hatchlingsHide", true);
        CAMARA_CALF_RING = b.comment("Whether the adults ring the calves when hunters (an Allosaurus pack...) come.").define("calfRing", true);
        CAMARA_STOMP_BREAKS_BONES = b.comment("Whether its heavy rear-up stomp leaves what it lands on with broken bones (slowed, weakened).")
                .define("stompBreaksBones", true);
        b.pop();
        b.push("nigersaurus");
        NIGER_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs (in a nest near water).").define("naturalBreeding", true);
        NIGER_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Camarasaurus 240): a small sauropod with light, air-filled bones.")
                .defineInRange("maxHealth", 90.0D, 10.0D, 4000.0D);
        NIGER_ATTACK_DAMAGE = b.comment("Tail swing / head shove damage (a hatchling x0.15).").defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        NIGER_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        NIGER_MOWING = b.comment("Whether it mows: on a patch of grass, ferns or flowers it walks slowly on with its wide muzzle sweeping from side",
                "to side, cropping a whole swath at every bite (mobGriefing) and hoovering up food lying on the ground.").define("mowing", true);
        NIGER_SHEDS_TEETH = b.comment("Whether it now and then sheds a worn row of its 500 teeth while it mows (dropped as bone meal).")
                .define("shedsTeeth", true);
        NIGER_WATER_REFUGE = b.comment("Whether it escapes land predators into deep water (its air-filled bones make it a good swimmer).")
                .define("waterRefuge", true);
        b.pop();
        b.push("dreadnoughtus");
        DREAD_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        DREAD_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Apatosaurus 280): the heaviest animal in the mod.")
                .defineInRange("maxHealth", 420.0D, 10.0D, 4000.0D);
        DREAD_ATTACK_DAMAGE = b.comment("Tail swipe damage (the rear-up stomp x1.6; a hatchling x0.15).").defineInRange("attackDamage", 18.0D, 1.0D, 200.0D);
        DREAD_ARMOR = b.comment("Natural armor points (the T. rex has 7): a hide set with bony osteoderms.").defineInRange("armor", 14.0D, 0.0D, 30.0D);
        DREAD_FEARS_NOTHING = b.comment("Whether a grown one 'fears nothing': it never flees or retreats, and no natural predator hunts it - only",
                "the lab hybrids, when hungry. Its calves are prey like any sauropod's.").define("fearsNothing", true);
        DREAD_OSTEODERMS = b.comment("Whether its osteoderms protect it: projectiles often glance off, small attackers barely hurt it, no single",
                "blow from a creature takes more than ~8% of its health, and small things biting at it are shrugged off.").define("osteoderms", true);
        DREAD_TAIL_SWIPE = b.comment("Whether its tail swipe sends what it hits flying (a big predator staggers instead).").define("tailSwipe", true);
        DREAD_GROUND_SHAKE = b.comment("Whether an adult's footfalls shake the ground: dust at its feet and the camera of anyone close by trembles.")
                .define("groundShake", true);
        DREAD_FOREST_TRAMPLING = b.comment("Whether it shoulders through forests, tearing leaves out of its way and pushing over small trees",
                "(needs mobGriefing).").define("forestTrampling", true);
        DREAD_BIG_APPETITE = b.comment("Whether it feeds in long bouts, stripping the plants round each mouthful bare (needs mobGriefing to",
                "strip blocks).").define("bigAppetite", true);
        DREAD_THROAT_DISPLAY = b.comment("Whether a male blows up his throat sac and booms - to the females in the breeding season, and at predators.")
                .define("throatDisplay", true);
        DREAD_WARM_NESTS = b.comment("Whether it buries its eggs in soft soil, warm ground (near lava, magma or fire, or a hot land) preferred;",
                "a heated egg hatches sooner either way.").define("warmNests", true);
        b.pop();
        b.push("patagotitan");
        PATAGO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        PATAGO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Dreadnoughtus 420): the biggest animal in the mod.")
                .defineInRange("maxHealth", 520.0D, 10.0D, 4000.0D);
        PATAGO_ATTACK_DAMAGE = b.comment("Tail swipe damage (the titanic stomp up to x1.4 at its centre, less further out; a hatchling x0.15).")
                .defineInRange("attackDamage", 20.0D, 1.0D, 200.0D);
        PATAGO_ARMOR = b.comment("Natural armor points (the T. rex has 7): a thick, wrinkled hide - no osteoderms are known from it.")
                .defineInRange("armor", 10.0D, 0.0D, 30.0D);
        PATAGO_INFRASOUND = b.comment("The infrasound call: now and then (most at dawn and dusk, when the herd sets off, when a calf is in danger)",
                "an adult gives a deep, ground-felt rumble that carries a very long way: its herd answers and gathers to it, and every",
                "other sauropod that hears it looks up and calls back.").define("infrasound", true);
        PATAGO_INFRASOUND_RANGE = b.comment("How far the infrasound call is heard by other animals (blocks).")
                .defineInRange("infrasoundRange", 160.0D, 16.0D, 512.0D);
        PATAGO_MIGRATION = b.comment("Whether the herd now and then sets off on a long trek together, side by side in a broad front (the calves in",
                "the middle, behind), the leader rumbling to set off and to gather the stragglers.").define("migration", true);
        PATAGO_TITANIC_STOMP = b.comment("The titanic stomp: too heavy to rear up far, it heaves its fore quarters up and slams them down - every",
                "creature on the ground round about is knocked off its feet (thrown, slowed, a big one staggers), hurt more the",
                "closer it stood.").define("titanicStomp", true);
        PATAGO_GROUND_SHAKE = b.comment("Whether an adult's footfalls shake the ground: dust at its feet, the camera of anyone close by trembles and",
                "small animals nearby scatter out of its way.").define("groundShake", true);
        PATAGO_FOREST_TRAMPLING = b.comment("Whether it walks through forests, tearing the leaves out of its way and pushing over trees of up to ten",
                "logs (needs mobGriefing).").define("forestTrampling", true);
        PATAGO_HATCHLINGS_HIDE = b.comment("Whether hatchlings keep to the forest - they wander under the trees, and in danger they run for the",
                "thickest cover and freeze there, nearly invisible to hunters.").define("hatchlingsHide", true);
        PATAGO_GUARDIAN_PARENTS = b.comment("Whether the adults guard the young (Jurassic World Evolution 3: protective and nurturing): a calf's",
                "distress cry brings every adult within 64 blocks to fight what hurt it.").define("guardianParents", true);
        PATAGO_TAIL_SWIPE = b.comment("Whether its long, muscular tail sweeps what it hits aside, sending it flying (a big predator staggers instead).")
                .define("tailSwipe", true);
        PATAGO_LONG_LIVED = b.comment("Whether a grown one slowly heals over time when it is not fighting (a long-lived giant).").define("longLived", true);
        b.pop();
        b.push("mosasaurus");
        MOSA_ATTACK_PLAYERS = b.comment("Whether the Mosasaurus hunts players in the water, in boats and at the water's edge.").define("attackPlayers", true);
        MOSA_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders that come within its reach.").define("attackVillagers", true);
        MOSA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (live young, born in the water).").define("naturalBreeding", true);
        MOSA_BREACH = b.comment("Whether it leaps out of the water at prey above the surface (the Jurassic World lagoon show): creatures",
                "hanging over the water, someone at the water's edge or on a dock, low-flying animals, food thrown to it.").define("breach", true);
        MOSA_DRAG_UNDER = b.comment("Whether it seizes what it can carry (players included) and drags it under until it drowns or breaks free.")
                .define("dragUnder", true);
        MOSA_BOATS = b.comment("Whether it rams boats from below and capsizes them, throwing everyone into the water (Dominion, Rebirth).")
                .define("capsizeBoats", true);
        MOSA_BREAK_BOATS = b.comment("Whether a boat it rams breaks apart (it drops as an item). Needs capsizeBoats.").define("breakBoats", true);
        MOSA_BLOOD_SCENT = b.comment("Whether it smells blood in the water (anything wounded, swimming) from 48 blocks and comes.").define("bloodScent", true);
        MOSA_STRANDING = b.comment("Whether it dries out and takes damage when stranded out of the water for long (rain keeps it wet).")
                .define("strandingDamage", true);
        MOSA_MAX_HEALTH = b.comment("Max health of an adult (the biggest animal in the mod with the Distortus: 220).").defineInRange("maxHealth", 220.0D, 10.0D, 2000.0D);
        MOSA_ATTACK_DAMAGE = b.comment("Bite damage (the breach x1.4, the grip x0.3 every second while it drags you under, the ram x1.1).")
                .defineInRange("attackDamage", 20.0D, 1.0D, 200.0D);
        MOSA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        MOSA_AMBUSH = b.comment("Whether it hunts prey at the surface (swimmers, boats) by diving deep out of sight below it and then",
                "charging straight up at it from beneath at a burst of speed (the surfers at the end of Fallen Kingdom).").define("diveCharge", true);
        MOSA_EDGE_LUNGE = b.comment("Whether it surges half out of the water onto the bank to grab prey standing (or drinking) at the water's",
                "edge, and slides back in with it.").define("edgeLunge", true);
        MOSA_LEAP_CHANCE = b.comment("Chance that a charge from below at prey on the surface ends in a full leap out of the water (needs breach).")
                .defineInRange("leapChance", 0.35D, 0.0D, 1.0D);
        MOSA_AMBUSH_DAMAGE = b.comment("Damage multiplier of the strike from below / from the lunge (on top of attackDamage).")
                .defineInRange("ambushDamageMultiplier", 1.5D, 0.1D, 10.0D);
        MOSA_PLAYER_HIT_CAP = b.comment("The most one of its blows can deal to a player, as a fraction of the player's max health (before armour):",
                "keeps it from killing a healthy player outright. 1.0 = no cap.").defineInRange("playerHitCap", 0.6D, 0.05D, 10.0D);
        MOSA_DRAG_SECONDS = b.comment("How long it holds a player under before it lets go (it lets go sooner if you hit it hard enough).")
                .defineInRange("dragUnderSecondsPlayers", 4.0D, 0.5D, 30.0D);
        b.pop();
        b.push("dunkleosteus");
        DUNK_ATTACK_PLAYERS = b.comment("Whether the Dunkleosteus hunts players that swim (or float in boats) within its reach.").define("attackPlayers", true);
        DUNK_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders in the water.").define("attackVillagers", true);
        DUNK_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (eggs laid on the bottom).").define("naturalBreeding", true);
        DUNK_ARMOUR_CRUSH = b.comment("Whether its bony blades cut through armour: the bite ignores half of the victim's armour and wears",
                "the worn armour down several times faster than a normal blow.").define("armourCrushingBite", true);
        DUNK_SHIELD_BREAK = b.comment("Whether its bite smashes a raised shield aside (disabled for 5 seconds, badly damaged) instead of being blocked.")
                .define("shieldBreakingBite", true);
        DUNK_SUCTION = b.comment("Whether its jaws snap open so fast that the water rushing in pulls small swimmers (and you) into its mouth.")
                .define("suctionBite", true);
        DUNK_ARMOURED_HEAD = b.comment("Whether its bony head and chest shield blunt blows from the front (arrows glance off) while its",
                "unarmoured rear half takes extra damage.").define("armouredHead", true);
        DUNK_BITE_BOATS = b.comment("Whether it bites through boats (they break and their riders fall into the water).").define("biteBoats", true);
        DUNK_BOLUSES = b.comment("Whether it coughs up a bolus of bones it could not digest some time after a big meal (bones and bone meal).")
                .define("regurgitateBoluses", true);
        DUNK_CANNIBALISM = b.comment("Whether hungry adults eat the young of other Dunkleosteus (the fossils show bite wounds from their own kind).")
                .define("cannibalism", true);
        DUNK_SUFFOCATES = b.comment("Whether it suffocates out of the water (it is a fish: it breathes with gills).").define("suffocatesOnLand", true);
        DUNK_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 120.0D, 10.0D, 2000.0D);
        DUNK_ATTACK_DAMAGE = b.comment("Bite damage (the lunge x1.3; armour piercing and shield breaking come on top, see above).")
                .defineInRange("attackDamage", 17.0D, 1.0D, 200.0D);
        DUNK_ARMOR = b.comment("Natural armor points (its head and chest shield blunt frontal blows further, see armouredHead).")
                .defineInRange("armor", 10.0D, 0.0D, 30.0D);
        b.pop();
        b.push("livyatan");
        LIVY_ATTACK_PLAYERS = b.comment("Whether the Livyatan goes for players in the water or in boats on sight (an apex predator).").define("attackPlayers", true);
        LIVY_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders in the water.").define("attackVillagers", true);
        LIVY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (a calf born in the water).").define("naturalBreeding", true);
        LIVY_ECHOLOCATION = b.comment("Whether it echolocates: while hunting or hungry it sends out click trains that locate everything",
                "swimming within echoRange - through murky water, darkness and round corners - as if it saw it.").define("echolocation", true);
        LIVY_ECHO_RANGE = b.comment("How far its clicks locate things (blocks).").defineInRange("echoRange", 48.0D, 8.0D, 128.0D);
        LIVY_ECHO_REVEAL = b.comment("Whether what its clicks locate (its prey, and you) glows for a moment.").define("echoReveal", true);
        LIVY_STUN_CLICK = b.comment("Whether it fires a stunning click at close quarry (speculative - the sperm whale \"big bang\" idea): small fish",
                "and squid in front of it are stunned or killed, swimmers are dazed (nausea, slowness).").define("stunClick", true);
        LIVY_HEAD_RAM = b.comment("Whether it charges big quarry, rivals and boats and rams them with its great forehead (the spermaceti",
                "organ as a battering ram, like the whale that sank the Essex): a crushing blow; riders are knocked out of their boats.")
                .define("headRam", true);
        LIVY_RAM_DAMAGE = b.comment("Damage multiplier of the head-butt ram (on top of attackDamage).").defineInRange("ramDamageMultiplier", 1.4D, 0.1D, 10.0D);
        LIVY_BREAK_BOATS = b.comment("Whether a rammed boat breaks apart (off: it is only overturned).").define("breakBoats", true);
        LIVY_DRAG_UNDER = b.comment("Whether it seizes prey up to a horse's size (and you) and drags it under.").define("dragUnder", true);
        LIVY_DRAG_SECONDS = b.comment("How long it holds a player under before it lets go (sooner if you hit it hard enough).")
                .defineInRange("dragUnderSecondsPlayers", 3.0D, 0.5D, 30.0D);
        LIVY_TEARING_BITE = b.comment("Whether its bite grips and tears: wounds bleed, and a big animal loses a chunk of its health with each bite.")
                .define("tearingBite", true);
        LIVY_PODS = b.comment("Whether Livyatans form pods (speculative): they tolerate each other, join each other's hunts and defend",
                "each other's calves. Off: strangers are rivals that fight.").define("pods", true);
        LIVY_FIGHTS_MOSASAURUS = b.comment("Whether it goes for a grown Mosasaurus on sight (the two giants of the sea).").define("fightsMosasaurus", true);
        LIVY_BREACHING = b.comment("Whether it now and then breaches at the surface (a wave that swamps boats close by).").define("breaching", true);
        LIVY_BREATH_SECONDS = b.comment("How long it holds its breath on a dive before it must surface and blow (seconds).")
                .defineInRange("breathSeconds", 300, 20, 3600);
        LIVY_STRANDING = b.comment("Whether it dries out and takes damage when stranded out of the water.").define("strandingDamage", true);
        LIVY_PLAYER_HIT_CAP = b.comment("The most one of its blows can deal to a player, as a fraction of the player's max health (before armour).",
                "1.0 = no cap.").defineInRange("playerHitCap", 0.6D, 0.05D, 10.0D);
        LIVY_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 300.0D, 10.0D, 4000.0D);
        LIVY_ATTACK_DAMAGE = b.comment("Bite damage (the ram and the tear come on top, see above).").defineInRange("attackDamage", 24.0D, 1.0D, 200.0D);
        LIVY_ARMOR = b.comment("Natural armor points (thick blubber).").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("mutadon");
        TEMP_ATTACK_PLAYERS = b.comment("Whether the Mutadon hunts players.").define("attackPlayers", true);
        TEMP_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        TEMP_NATURAL_BREEDING = b.comment("Whether two well-fed adults breed on their own and lay eggs.").define("naturalBreeding", true);
        TEMP_FLIGHT = b.comment("Whether it flies: takes off, patrols, perches up high and dives on its prey from the air (off: it stays",
                "on the ground like a raptor).").define("flight", true);
        TEMP_PACK_CALLS = b.comment("Whether one that finds prey calls the other Mutadons around to join the hunt.").define("packCalls", true);
        TEMP_SNATCH = b.comment("Whether it snatches prey from the air: it stoops on a farm animal out in the open (when hungry), seizes it",
                "in its feet, carries it up and drops it from a height, then lands on the carcass and feeds, wings mantled.")
                .define("snatch", true);
        TEMP_SNATCH_PLAYERS = b.comment("Whether it snatches players it is hunting too: carried up and dropped - painful, but never fatal (the",
                "fall leaves you at least half a heart). Hit it, or press sneak again and again, to struggle free.").define("snatchPlayers", true);
        TEMP_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 70.0D, 5.0D, 2000.0D);
        TEMP_ATTACK_DAMAGE = b.comment("Bite / claw damage (the ground pounce x1.25, the dive strike from the air x1.6).")
                .defineInRange("attackDamage", 9.0D, 1.0D, 200.0D);
        TEMP_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("compsognathus");
        COMPY_ATTACK_PLAYERS = b.comment("Whether wild packs swarm players (The Lost World): a pack of three or more follows you and attacks",
                "once you are hurt, trapped or asleep - or if you hurt one of them. A lone one only ever runs.").define("attackPlayers", true);
        COMPY_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        COMPY_TAMING = b.comment("Whether players can tame one by hand-feeding it meat (raw chicken or rabbit: about 1 in 3).").define("taming", true);
        COMPY_VENOM = b.comment("Whether its bite carries a mild venom (the novels, Camp Cretaceous): a bitten creature is slowed, and",
                "several bites in a row leave it weak and dizzy.").define("venom", true);
        COMPY_FETCH = b.comment("Whether a tamed one picks up items lying around (dropped loot) and brings them to its owner.").define("fetch", true);
        COMPY_SENTINEL = b.comment("Whether a tamed one warns its owner of hostile mobs coming close: an alarm chirp, a message, and the",
                "mob glows for a few seconds.").define("sentinel", true);
        COMPY_HOARDING = b.comment("Whether wild ones steal shiny things left lying around (ingots, nuggets, gems, compasses, clocks...) and",
                "carry them off.").define("hoarding", true);
        COMPY_MAX_HEALTH = b.comment("Max health of an adult (a chicken has 4).").defineInRange("maxHealth", 6.0D, 1.0D, 2000.0D);
        COMPY_ATTACK_DAMAGE = b.comment("Nip damage (+25% for each other compy biting the same target, up to double; the pounce x1.2).")
                .defineInRange("attackDamage", 1.5D, 0.0D, 200.0D);
        COMPY_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("hypsilophodon");
        HYPSI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        HYPSI_TAMING = b.comment("Whether players can tame one by hand-feeding it (sweet berries or carrots: about 1 in 3; other plant food less often).")
                .define("taming", true);
        HYPSI_ZIGZAG = b.comment("Whether it escapes in a zig-zag sprint: running from danger it cuts sharply left and right, bounding like a",
                "kangaroo, and a predator's (or anyone's) blow aimed at it in the middle of a cut may miss.").define("zigzagEscape", true);
        HYPSI_HERD_ALARM = b.comment("Whether a wild herd keeps a lookout: one of them watches while the others feed, and whichever spots a",
                "predator (or a player rushing them) honks the alarm - and the whole herd bolts.").define("herdAlarm", true);
        HYPSI_RUNNING_MATE = b.comment("Whether a tamed one running at its owner's side while they sprint gives them Speed I (its pace is catching).")
                .define("runningMate", true);
        HYPSI_FORAGING = b.comment("Whether a tamed one now and then scratches in the soil and digs up a root (a carrot, a potato or a",
                "beetroot) and brings it to its owner.").define("foraging", true);
        HYPSI_PATHFINDER = b.comment("Whether a tamed one shown a compass leads its owner home: to their bed / respawn point (or the world",
                "spawn) - or, with a lodestone compass, to its lodestone - running ahead and waiting for them.").define("pathfinder", true);
        HYPSI_CROP_RAIDING = b.comment("Whether hungry wild ones raid farms (ripe carrots, potatoes, beetroots, berry bushes) - mobGriefing must be on.")
                .define("cropRaiding", true);
        HYPSI_MAX_HEALTH = b.comment("Max health of an adult (a goat has 10).").defineInRange("maxHealth", 10.0D, 1.0D, 2000.0D);
        HYPSI_ATTACK_DAMAGE = b.comment("Its kick / beak nip (it fights only to defend itself or its owner).").defineInRange("attackDamage", 1.5D, 0.0D, 200.0D);
        HYPSI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("leaellynasaura");
        LEAELLYN_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        LEAELLYN_TAMING = b.comment("Whether players can tame one by hand-feeding it (ferns, sweet berries or glow berries: about 1 in 3; other plant food less often).").define("taming", true);
        LEAELLYN_COLD_RESISTANT = b.comment("Whether it never freezes (powder snow does nothing to it) - the polar dinosaur. (It always walks over powder snow.)").define("coldResistant", true);
        LEAELLYN_NIGHT_EYES = b.comment("Whether its night eyes spot monsters and small hunters creeping up in the dark at the full range (other prey only half as far).").define("nightEyes", true);
        LEAELLYN_CLAN_ALARM = b.comment("Whether a wild clan keeps a sentry (clicking \"all clear\" now and then) while the others feed and follow their matriarch,", "and whichever spots a predator (or a player rushing them) calls the alarm - and the whole clan runs.").define("clanAlarm", true);
        LEAELLYN_DODGE = b.comment("Whether an alert or fleeing one springs aside from a blow aimed at it now and then (the blow misses).").define("dodge", true);
        LEAELLYN_SNOW_GRAZING = b.comment("Whether it paws thin snow aside to graze the grass under it (mobGriefing must be on for the snow and the grass to go).").define("snowGrazing", true);
        LEAELLYN_STORM_REST = b.comment("Whether the clan lies down huddled, tails wrapped round them, through a snowstorm (as well as at midday).").define("stormRest", true);
        LEAELLYN_WARMTH = b.comment("Whether a tamed one keeps its owner warm: within 8 blocks of it they never freeze (powder snow's frost wears off).").define("warmth", true);
        LEAELLYN_NIGHT_WATCH = b.comment("Whether a tamed one in the dark spots the monsters within 24 blocks of its owner, calls the alarm and makes them glow for 10 s.").define("nightWatch", true);
        LEAELLYN_MAX_HEALTH = b.comment("Max health of an adult (a rabbit has 3, a goat 10).").defineInRange("maxHealth", 8.0D, 1.0D, 2000.0D);
        LEAELLYN_ATTACK_DAMAGE = b.comment("Its kick / beak nip (it fights only to defend itself or its owner).").defineInRange("attackDamage", 1.0D, 0.0D, 200.0D);
        LEAELLYN_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("leptictidium");
        LEPTI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        LEPTI_TAMING = b.comment("Whether players can tame one by hand-feeding it (spider eyes: about 1 in 3; raw rabbit, chicken or fish, then berries,",
                "less often).").define("taming", true);
        LEPTI_SKITTISH = b.comment("Whether a wild one freezes, rears up on its hind legs to look at anything bigger coming near (a hunter, a monster, a fox,",
                "a cat, a player walking up), then bolts in zig-zag hops with an alarm squeak and a drum of its feet - and the others near it run too.")
                .define("skittish", true);
        LEPTI_FORAGING = b.comment("Whether it snuffles through the leaf litter with its long snout for insects and grubs whenever it is peckish (it has to",
                "eat all the time: a high metabolism).").define("foraging", true);
        LEPTI_DODGE = b.comment("Whether an alert or fleeing one hops aside from a blow aimed at it now and then (the blow misses).").define("dodge", true);
        LEPTI_SNUFFLER = b.comment("The Snuffler: whether a tamed one near its owner sniffs out hidden dangers - silverfish in infested stone, tripwires",
                "and TNT, sculk sensors and shriekers, monster spawners - points its snout at them, marks the spot and tells its owner where.")
                .define("snuffler", true);
        LEPTI_SNUFFLE_RANGE = b.comment("How far round its owner (blocks, sideways; half that up and down) it sniffs them out.").defineInRange("snuffleRange", 10, 3, 24);
        LEPTI_PEST_CONTROL = b.comment("Whether a tamed one hunts the silverfish and endermites near its owner (its bite kills them fast).")
                .define("pestControl", true);
        LEPTI_MAX_HEALTH = b.comment("Max health of an adult (a rabbit has 3).").defineInRange("maxHealth", 5.0D, 1.0D, 2000.0D);
        LEPTI_ATTACK_DAMAGE = b.comment("Its nip (x4 against silverfish, endermites and tadpoles). It never hunts players.").defineInRange("attackDamage", 1.0D, 0.0D, 200.0D);
        LEPTI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("dodo");
        DODO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay an egg.").define("naturalBreeding", true);
        DODO_TAMING = b.comment("Whether players can tame one by hand-feeding it (melon slices: about 1 in 2; apples and berries 1 in 4; seeds,",
                "then carrots, beetroot, potatoes and wheat less often).").define("taming", true);
        DODO_NAIVE = b.comment("Whether it is fearless of people, as the real dodo was: a wild one never runs from a player - it waddles up",
                "to look at you, and if you hit it, it squawks, flaps and pecks back. Off: it runs from players like other prey.").define("naive", true);
        DODO_CLUMSY = b.comment("Whether it trips over its own feet now and then while running away (Ice Age's dodos).").define("clumsy", true);
        DODO_MELON_CRAZE = b.comment("Whether melons drive it wild (Ice Age): it rushes a melon slice from 20 blocks, the flock squabbles over",
                "it, and a wild one pecks a melon block to pieces (needs mobGriefing). A tamed one never touches melon blocks.")
                .define("melonCraze", true);
        DODO_WING_DISPLAY = b.comment("Whether it flaps its stubby wings in display (greeting, squabbling, bluffing).").define("wingDisplay", true);
        DODO_LAYS_EGGS = b.comment("Whether a tamed, well-fed female (fed by hand in the last five minutes) lays an egg every few minutes (ARK).")
                .define("laysEggs", true);
        DODO_GARDENER = b.comment("The dodo-tree gardener: whether a tamed one near its owner picks up the seeds, saplings, carrots and",
                "potatoes lying about and plants them - crops in empty farmland, saplings on open ground (needs mobGriefing).")
                .define("gardener", true);
        DODO_GIZZARD_SOWN = b.comment("Whether what it plants gets a bone-meal boost at once (\"gizzard-sown\": the tambalacoque legend).")
                .define("gizzardSown", true);
        DODO_MAX_HEALTH = b.comment("Max health of an adult (a chicken has 4, a goat 10).").defineInRange("maxHealth", 10.0D, 1.0D, 2000.0D);
        DODO_ATTACK_DAMAGE = b.comment("Its peck (it fights only to defend itself or its owner).").defineInRange("attackDamage", 1.5D, 0.0D, 200.0D);
        DODO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("microraptor");
        MICRO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MICRO_TAMING = b.comment("Whether players can tame one by hand-feeding it (raw cod or salmon: about 1 in 3; other small prey less often).")
                .define("taming", true);
        MICRO_GLIDING = b.comment("Whether it glides on its four wings: falling, it spreads them and glides down instead of dropping, and it",
                "launches itself off trees and ledges to glide after its prey or its owner. Off: it falls like any animal (but takes no fall damage).")
                .define("gliding", true);
        MICRO_CLIMBING = b.comment("Whether it climbs tree trunks and walls it runs into (and scrambles up through the leaves), and roosts",
                "high in the trees at night.").define("climbing", true);
        MICRO_SHOULDER = b.comment("Whether a tamed one following its owner hops up onto their shoulder, like a parrot (sneak to put it down).")
                .define("shoulderRiding", true);
        MICRO_OWNER_GLIDE = b.comment("Whether one riding on its owner's shoulder spreads its wings when they fall, slowing their fall to a gentle",
                "glide (Slow Falling) - no fall damage.").define("ownerGlide", true);
        MICRO_SCOUT = b.comment("Whether a tamed one on its owner's shoulder (or perched up high near them) spots hostile mobs that are hidden",
                "from its owner - behind walls, round corners, in the dark - and marks them: a warning chirp, a message, and they glow.")
                .define("scout", true);
        MICRO_HOARDING = b.comment("Whether wild ones steal shiny things left lying around (ingots, nuggets, gems...) and carry them off; a tamed",
                "one fetches them (and fish it catches) to its owner instead.").define("hoarding", true);
        MICRO_LANTERNS = b.comment("Whether wild ones are drawn to lanterns, torches and campfires at night (Jurassic World Dominion) - and, if",
                "mobGriefing is on, now and then knock a lantern down: it may set fire to whatever it falls on.").define("lanternMischief", true);
        MICRO_MAX_HEALTH = b.comment("Max health of an adult (a parrot has 6).").defineInRange("maxHealth", 6.0D, 1.0D, 2000.0D);
        MICRO_ATTACK_DAMAGE = b.comment("Bite / claw damage (the pounce from a glide x1.5).").defineInRange("attackDamage", 1.5D, 0.0D, 200.0D);
        MICRO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("protoceratops");
        PROTO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and bury a clutch of soft-shelled eggs.")
                .define("naturalBreeding", true);
        PROTO_TAMING = b.comment("Whether players can tame one by hand-feeding it (dead bushes, cactus or beetroot: about 1 in 3; other",
                "plants less often).").define("taming", true);
        PROTO_BEAK_LOCK = b.comment("The 'Fighting Dinosaurs': whether it clamps its beak on a Velociraptor (or Microraptor) that fights it",
                "and holds on - the raptor is pinned, bitten again and again, left with a broken bone and backs off.").define("beakLock", true);
        PROTO_GUARD = b.comment("Whether a tamed one guards its owner: it squares up (frill display) to monsters and raptors that come for",
                "them, places itself between, and charges in - and raptors that see it back off.").define("guard", true);
        PROTO_DIGGING = b.comment("Whether a tamed one following its owner over sand, red sand or gravel now and then digs and turns up",
                "something buried (bones, flint, gold nuggets, now and then a gem or an amber-like treasure; the Griffin legend).")
                .define("digging", true);
        PROTO_EXCAVATING = b.comment("Whether a tamed one digs out suspicious sand and suspicious gravel near its owner, as a brush would,",
                "and brings the find to them.").define("excavating", true);
        PROTO_GRAZING = b.comment("Whether it crops plants in the world (dead bushes, grass, ferns, berry bushes, ripe crops, cactus tops) when",
                "hungry. Off: it only eats food lying on the ground or from your hand.").define("grazing", true);
        PROTO_MAX_HEALTH = b.comment("Max health of an adult (a sheep has 8, a Velociraptor 30).").defineInRange("maxHealth", 26.0D, 1.0D, 2000.0D);
        PROTO_ATTACK_DAMAGE = b.comment("Beak bite damage (x1.75 against raptors; the beak lock bites again every second).")
                .defineInRange("attackDamage", 4.0D, 0.0D, 200.0D);
        PROTO_ARMOR = b.comment("Natural armor points (a sturdy little animal: its frill and thick hide).").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("microceratus");
        MICROCERA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MICROCERA_TAMING = b.comment("Whether players can tame one by hand-feeding it (sweet or glow berries: about 1 in 3; other plant food less",
                "often). Sneak up on a wild herd - running at it scatters it.").define("taming", true);
        MICROCERA_SCATTER = b.comment("Whether a startled wild herd scatters in every direction (each one its own way) and hides in tall grass",
                "and ferns, where a hunter has trouble seeing it. Off: it simply runs off like any small pet.").define("scatter", true);
        MICROCERA_LITTER = b.comment("Whether wild ones eat food left lying about - bread, cookies, apples... (Jurassic World: they took the",
                "visitors' litter for food).").define("eatsLitter", true);
        MICROCERA_FORAGING = b.comment("Whether a tamed one following its owner sniffs out ripe sweet berries, glow berries and mushrooms nearby",
                "and brings them back (it picks a bush's berries as a fox does).").define("foraging", true);
        MICROCERA_PICK_FLOWERS = b.comment("Whether a foraging one also picks wild flowers for its owner now and then (needs mobGriefing).")
                .define("pickFlowers", true);
        MICROCERA_EARLY_WARNING = b.comment("Whether a tamed one warns its owner of hunters and monsters from far off (it hears and sees them long",
                "before you do): an alarm call, which way the danger is, and a short burst of speed (Speed I) to get away.")
                .define("earlyWarning", true);
        MICROCERA_DECOY = b.comment("Whether tamed ones defend their owner by running rings round an attacker instead of fighting it: the",
                "monster loses track of its owner and chases the dodging little decoys instead (two or more confuse it).")
                .define("decoy", true);
        MICROCERA_MAX_HEALTH = b.comment("Max health of an adult (a rabbit has 3).").defineInRange("maxHealth", 5.0D, 1.0D, 2000.0D);
        MICROCERA_ATTACK_DAMAGE = b.comment("Beak nip damage (only when cornered by something its own size).").defineInRange("attackDamage", 1.0D, 0.0D, 200.0D);
        MICROCERA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("dimetrodon");
        DIMETRO_ATTACK_PLAYERS = b.comment("Whether the Dimetrodon attacks players: when it is hungry, when they come back into its",
                "territory after its sail display, or when they attack it.").define("attackPlayers", true);
        DIMETRO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", false);
        DIMETRO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        DIMETRO_SUN_WARMTH = b.comment("Whether its body warmth follows the sun (it basks side-on to it in the morning, its sail flushing),",
                "making it sluggish when cold (night, rain, water, cold biomes) and fast when warm. Off: always comfortably warm.")
                .define("sunWarmth", true);
        DIMETRO_SAIL_DISPLAY = b.comment("Whether it warns off players in its territory with the sail display (and attacks those who come",
                "closer), and settles meetings with its own kind by a sail-display contest.").define("sailDisplay", true);
        DIMETRO_TERRITORY_RADIUS = b.comment("How close (blocks) a player may come before it shows its sail.")
                .defineInRange("territoryRadius", 10.0D, 3.0D, 32.0D);
        DIMETRO_AMBUSH = b.comment("Whether, hungry, it lies in wait on a river bank (or in a dark place without sky, like the amber mine",
                "of Jurassic World Dominion) and lunges at what comes near.").define("ambush", true);
        DIMETRO_FISHING = b.comment("Whether it catches fish in the shallows.").define("fishing", true);
        DIMETRO_TWO_KINDS_OF_TEETH = b.comment("Whether its bite grips (slowness: the big fangs) and often slices (a bleeding wound: the",
                "serrated cheek teeth).").define("twoKindsOfTeeth", true);
        DIMETRO_CANNIBALISM = b.comment("Walking with Monsters: whether hungry adults hunt hatchlings of their kind that aren't their own",
                "(and hatchlings run from them).").define("cannibalism", true);
        DIMETRO_HUDDLE = b.comment("Whether at night it lies down beside others of its kind, and they keep each other warm.").define("huddle", true);
        DIMETRO_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Herrerasaurus 50, the Dilophosaurus 40).")
                .defineInRange("maxHealth", 55.0D, 5.0D, 2000.0D);
        DIMETRO_ATTACK_DAMAGE = b.comment("Bite damage (up to 15 % more when it is warmed up, 30 % less when cold; a hatchling x0.15).")
                .defineInRange("attackDamage", 9.0D, 1.0D, 200.0D);
        DIMETRO_ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        b.pop();
        b.push("deinosuchus");
        DSUCH_ATTACK_PLAYERS = b.comment("Whether the Deinosuchus (the ~10 m \"terror crocodile\") attacks players: on sight with",
                "[aggression] carnivoresAttackPlayers (the default), otherwise when it is hungry, near its nest, or attacked.")
                .define("attackPlayers", true);
        DSUCH_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", false);
        DSUCH_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        DSUCH_AMBUSH = b.comment("Whether, hungry, it lies in wait in the water off a bank with only its eyes and nostrils out (seen only",
                "close up) and lunges out at what comes to the water's edge.").define("ambush", true);
        DSUCH_DEATH_ROLL = b.comment("Whether it seizes what it can hold in its jaws (people, villagers, animals up to a horse, small and",
                "young dinosaurs), drags it to the water and spins in death rolls.").define("deathRoll", true);
        DSUCH_DROWN_PREY = b.comment("Whether in deep water it drags what it holds UNDER (it drowns - a held player loses breath fast).")
                .define("drownPrey", true);
        DSUCH_SHELL_CRUSHER = b.comment("Whether its bite goes partly through armour (and wears it), cracks a raised shield aside, and",
                "crushes turtles and armoured dinosaurs (the blunt rear teeth).").define("shellCrusher", true);
        DSUCH_BASKING = b.comment("Whether, fed, it basks on sunny banks with its jaws agape (healing a little).").define("basking", true);
        DSUCH_BELLOW = b.comment("Whether it bellows in the water in the morning and at rivals - the water dances on its back - and",
                "others of its kind answer.").define("bellow", true);
        DSUCH_NEST_GUARD = b.comment("Whether the female guards her nest (hisses at and attacks intruders), the adults answer a hatchling's",
                "distress calls, and the mother carries hatchlings down to the water in her jaws.").define("nestGuard", true);
        DSUCH_NEST_MOUND = b.comment("Whether the female heaps a mound of vegetation (moss carpet and ferns on the free ground) round her",
                "eggs. Nothing is replaced.").define("nestMound", true);
        DSUCH_FISHING = b.comment("Whether it snaps fish out of the water.").define("fishing", true);
        DSUCH_MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140, the Spinosaurus 150).")
                .defineInRange("maxHealth", 130.0D, 10.0D, 2000.0D);
        DSUCH_ATTACK_DAMAGE = b.comment("Bite damage (the first bite from the water x1.5; plus what goes through armour; a hatchling x0.15).")
                .defineInRange("attackDamage", 15.0D, 1.0D, 200.0D);
        DSUCH_ARMOR = b.comment("Natural armor points (its osteoderms; the T. rex has 7, the Ankylosaurus more).")
                .defineInRange("armor", 10.0D, 0.0D, 30.0D);
        b.pop();
        b.push("postosuchus");
        POSTO_ATTACK_PLAYERS = b.comment("Whether the Postosuchus (the Late Triassic's top predator, ~4.6 m) hunts players: on sight",
                "(with [aggression] carnivoresAttackPlayers; otherwise only when hungry or trespassing on its marked territory) -",
                "inside its territory after a brief rearing threat display.").define("attackPlayers", true);
        POSTO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        POSTO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (and lay a clutch of eggs).")
                .define("naturalBreeding", true);
        POSTO_COVER_AMBUSH = b.comment("The ambush from cover: hungry, it slips into thick foliage (or the dark), sinks low and bursts out at",
                "whatever passes; the first bite is harder.").define("coverAmbush", true);
        POSTO_GRAB_AND_SHAKE = b.comment("Bite, grab and shake: prey up to about its own size is seized in the jaws, shaken and flung aside;",
                "a player is shaken (extra damage, a bleeding wound) and thrown.").define("grabAndShake", true);
        POSTO_REARING = b.comment("Rearing up on its hind legs: in the threat display, in dominance fights, and to look over cover at a",
                "noise.").define("rearing", true);
        POSTO_DOMINANCE_FIGHTS = b.comment("Walking with Dinosaurs: two adults of different families that meet fight for dominance - roaring,",
                "rearing, shoving and biting (half damage) - until one gives way and leaves; never to the death. Mates don't fight.")
                .define("dominanceFights", true);
        POSTO_SCENT_MARKING = b.comment("Walking with Dinosaurs: it marks its territory with scent on trees, logs and rocks; a stranger that",
                "smells the marks challenges the owner or keeps out.").define("scentMarking", true);
        POSTO_TERRITORY_RADIUS = b.comment("How far its marked territory reaches round its first mark (blocks).")
                .defineInRange("territoryRadius", 24, 8, 96);
        POSTO_SCATTERS_PACKS = b.comment("Walking with Dinosaurs: it drives off packs of small hunters (Coelophysis-sized: Compsognathus,",
                "Coelurus, Segisaurus... and wolves and foxes) that come near it or its kill - a roar and a rush and they scatter.")
                .define("scattersPacks", true);
        POSTO_HERD_STRAGGLERS = b.comment("Walking with Dinosaurs (the Placerias herd): hunting a herd, it picks the member furthest from the",
                "others, or the weakest.").define("herdStragglers", true);
        POSTO_DROUGHT = b.comment("Walking with Dinosaurs (the drought): parched in the open sun of a hot, dry land it seeks water far",
                "and wide; if it finds none it weakens, and in the end it dies of thirst and heat.").define("drought", true);
        POSTO_MAX_HEALTH = b.comment("Max health of an adult (the Dimetrodon has 55, the Allosaurus 120).")
                .defineInRange("maxHealth", 75.0D, 10.0D, 2000.0D);
        POSTO_ATTACK_DAMAGE = b.comment("Bite damage (the ambush bite x1.5; the shake adds to it).")
                .defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        POSTO_ARMOR = b.comment("Natural armor points (its osteoderms; the T. rex has 7).").defineInRange("armor", 6.0D, 0.0D, 30.0D);
        b.pop();
        b.push("beelzebufo");
        BEELZ_ATTACK_PLAYERS = b.comment("Whether the Beelzebufo (the devil frog) goes for players: two or more of them together go for a",
                "healthy player (see groupSizeForPlayers), a lone one only a hurt or sleeping player ([aggression] smallCarnivoreHurtFraction).",
                "It always bites the hand that handles it, and what steps on it in the mud.").define("attackPlayers", true);
        BEELZ_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", false);
        BEELZ_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (and lay a clutch of spawn in the water).")
                .define("naturalBreeding", true);
        BEELZ_GROUP_FOR_PLAYERS = b.comment("How many adult Beelzebufos (itself included, within 16 blocks) make a group bold enough to go for",
                "a healthy player.").defineInRange("groupSizeForPlayers", 2, 1, 32);
        BEELZ_AMBUSH = b.comment("The ambush: hungry (or resting out the day) it buries itself in mud, soft earth or a pond's shallows - only",
                "its eyes showing - and strikes at whatever comes within reach (a gulp or a leap).").define("ambush", true);
        BEELZ_LURE = b.comment("The toe lure: buried and hungry, it wriggles the toes of a raised hind foot and small animals come over to look.")
                .define("lure", true);
        BEELZ_TONGUE = b.comment("The sticky tongue: it snatches insects (silverfish, endermites, bees, cave spiders), small slimes and small",
                "animals from up to 4 blocks away.").define("tongue", true);
        BEELZ_CEMENTING_PASTE = b.comment("ARK's cementing paste: an insect it eats leaves a slime ball (a small slime a slime ball, a magma cube",
                "magma cream).").define("cementingPaste", true);
        BEELZ_SWALLOW_WHOLE = b.comment("Its huge mouth swallows small animals whole (chickens, rabbits, frogs, insects, hatchlings): gone in one",
                "gulp, no carcass. Off: it only bites.").define("swallowWhole", true);
        BEELZ_INFLATE = b.comment("The threat: it puffs itself up, gapes and screams at something too big to eat (and takes a quarter less damage",
                "while puffed); come closer and it bites.").define("inflate", true);
        BEELZ_HEAD_SHIELD = b.comment("The armoured head: a blow from in front loses a quarter of its damage on the bony head shield.")
                .define("headShield", true);
        BEELZ_CHORUS = b.comment("The chorus: at night and in the rain near water the males call (heard 48 blocks off) and the others answer;",
                "females come to the call. A loud noise silences them.").define("chorus", true);
        BEELZ_BITE_WHEN_HANDLED = b.comment("Handled (right-clicked with an empty hand), it bites - and hangs on.")
                .define("biteWhenHandled", true);
        BEELZ_TADPOLES = b.comment("Spawn laid in water hatches into legless tadpoles that live in the water until they grow legs (froglets);",
                "off: they hatch as froglets.").define("tadpoles", true);
        BEELZ_MAX_HEALTH = b.comment("Max health of an adult (a vanilla frog has 10).").defineInRange("maxHealth", 22.0D, 2.0D, 2000.0D);
        BEELZ_ATTACK_DAMAGE = b.comment("Bite damage (the leap strike x1.2; it hangs on and bites again).").defineInRange("attackDamage", 6.0D, 0.0D, 200.0D);
        BEELZ_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("guanlong");
        GUAN_ATTACK_PLAYERS = b.comment("Whether the Guanlong (a small hunter, ~3 m) goes for players - only by the small hunters' rule",
                "([aggression] smallCarnivorePackSize / smallCarnivoreHurtFraction): a family group, or a hurt or sleeping player.",
                "It always fights back.").define("attackPlayers", true);
        GUAN_ATTACK_VILLAGERS = b.comment("Whether a family group hunts villagers and wandering traders.").define("attackVillagers", false);
        GUAN_NATURAL_BREEDING = b.comment("Whether a bonded male and female breed on their own and lay eggs (their young join the family).")
                .define("naturalBreeding", true);
        GUAN_CREST_DISPLAY = b.comment("Whether males show off their crests: rival males from other families duel by display (head-bobbing,",
                "the crest flushed) until one gives way; a male courts a grown female the same way; it flushes its crest at",
                "a player or a big animal that comes too close.").define("crestDisplay", true);
        GUAN_FRAGILE_CREST = b.comment("Whether its thin, hollow crest can crack under a heavy blow (it heals in a few days; a cracked crest",
                "loses every display duel). It never head-butts.").define("fragileCrest", true);
        GUAN_FAMILY_CALLS = b.comment("Whether one that finds prey (or is attacked, or whose young is attacked) calls its family:",
                "every grown member within 32 blocks joins in.").define("familyCalls", true);
        GUAN_POUNCE = b.comment("Whether it leaps at its quarry (3-8 blocks, up onto ledges too).").define("pounce", true);
        GUAN_SAUROPOD_WARY = b.comment("Whether it keeps clear of the feet of walking sauropods (the Shishugou 'death pits': small",
                "theropods drowned in the mud of giant footprints).").define("sauropodWary", true);
        GUAN_MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30, the Oviraptor 16).")
                .defineInRange("maxHealth", 24.0D, 4.0D, 2000.0D);
        GUAN_ATTACK_DAMAGE = b.comment("Bite damage (the pounce x1.3).").defineInRange("attackDamage", 4.0D, 1.0D, 200.0D);
        GUAN_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("spinoraptor");
        SPINOR_ATTACK_PLAYERS = b.comment("Whether the Spinoraptor (a lab hybrid: it attacks everything it sees) hunts players.")
                .define("attackPlayers", true);
        SPINOR_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        SPINOR_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SPINOR_PACK_CALLS = b.comment("Whether one that finds prey (or is attacked) barks, and every other Spinoraptor within 48 blocks",
                "barks back and joins the hunt.").define("packCalls", true);
        SPINOR_FISHING = b.comment("Whether it wades into rivers and lakes and snaps fish out of the water (Evolution: a piscivore).")
                .define("fishing", true);
        SPINOR_SAIL_DISPLAY = b.comment("Whether it turns side-on and raises its flushed sail at a player or a big animal before it attacks.")
                .define("sailDisplay", true);
        SPINOR_SICKLE_CLAWS = b.comment("Whether its pounce leaves a bleeding wound (Laceration) from the sickle claws; milk cures it.")
                .define("sickleClaws", true);
        SPINOR_TOUGH_HIDE = b.comment("The toughened hide (the Tacano embryo that could not be subdued): immune to slowness, weakness,",
                "poison, nausea, blindness, darkness, mining fatigue and dinosaur venom; arrows and missiles do 40 % less.")
                .define("toughHide", true);
        SPINOR_SOCIAL_NEEDS = b.comment("Whether it needs its kind (Evolution: a group of 2-4): content with others close by (it heals a",
                "little faster), agitated when kept alone - it calls, roams to find them and breaks out of its pen.").define("socialNeeds", true);
        SPINOR_LONELY_MINUTES = b.comment("Minutes alone (no other Spinoraptor within 32 blocks) before it grows agitated.")
                .defineInRange("lonelyMinutes", 3.0D, 0.25D, 120.0D);
        SPINOR_BREAK_OUT = b.comment("Whether an agitated one smashes through fences, fence gates and glass (mobGriefing must be on).")
                .define("breakOut", true);
        SPINOR_MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30, the Indoraptor 90, the Spinosaurus 150).")
                .defineInRange("maxHealth", 80.0D, 10.0D, 2000.0D);
        SPINOR_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.8, the pounce x1.4).").defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        SPINOR_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("proceratosaurus");
        PROCERA_ATTACK_PLAYERS = b.comment("Whether the Proceratosaurus hunts players. A small hunter: only in a group (aggression",
                "smallCarnivorePackSize) or when you are hurt or asleep.").define("attackPlayers", true);
        PROCERA_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        PROCERA_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        PROCERA_SCISSOR_BITE = b.comment("The scissor bite (Jurassic World: The Game): a bite that lands is followed at once by a second,",
                "fast snap of its long, slender jaws.").define("scissorBite", true);
        PROCERA_POUNCE = b.comment("The leap: agile, it leaps at its quarry across open ground and up onto ledges.").define("pounce", true);
        PROCERA_GROUP_HUNTING = b.comment("Small hunting groups: one that finds prey calls, and up to three others close by join the hunt.",
                "Off: each hunts alone.").define("groupHunting", true);
        PROCERA_CREST_DISPLAY = b.comment("The nasal crest display: the crest flushes red and it bobs its head - to warn off a player or a",
                "bigger animal before it attacks, at a rival, and to court a mate with its call.").define("crestDisplay", true);
        PROCERA_WARY = b.comment("Wary of the big predators (Jurassic World: The Game: \"it must watch for larger predators, even while",
                "hunting\"): one that comes near makes it break off its hunt, give the alarm and run with its group.").define("wary", true);
        PROCERA_MAX_HEALTH = b.comment("Max health of an adult (a glass cannon: the Velociraptor has 30, the Herrerasaurus 50).")
                .defineInRange("maxHealth", 24.0D, 4.0D, 2000.0D);
        PROCERA_ATTACK_DAMAGE = b.comment("Bite damage (the scissor snap x0.6 after it, the leap x1.2).").defineInRange("attackDamage", 6.0D, 1.0D, 200.0D);
        PROCERA_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("achillobator");
        ACHILLO_ATTACK_PLAYERS = b.comment("Whether the Achillobator (a wild carnivore: it attacks players on sight) hunts players.")
                .define("attackPlayers", true);
        ACHILLO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        ACHILLO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        ACHILLO_PACK_CALLS = b.comment("Whether one that finds prey (or is attacked) barks, and every other Achillobator within 48 blocks",
                "barks back and joins the hunt (they flank together).").define("packCalls", true);
        ACHILLO_LEADS_RAPTORS = b.comment("Whether its bark also brings the Velociraptors close by into its hunt (Path of Titans: the big",
                "raptor that leads the small ones); it leaves Velociraptors alone unless one goes for it.").define("leadsRaptors", true);
        ACHILLO_HEAVY_POUNCE = b.comment("Whether its heavy pounce knocks down and pins prey up to twice its size (they stagger, slowed).")
                .define("heavyPounce", true);
        ACHILLO_SICKLE_CLAWS = b.comment("Whether its pounce and its talon kick leave a bleeding wound (Laceration) from the sickle claws;",
                "milk cures it.").define("sickleClaws", true);
        ACHILLO_DOMINANCE_FIGHTS = b.comment("Whether adults now and then hold a ritual dominance fight (hissing, claw swipes, shoves - no",
                "real wounds): the loser submits and the winner leads the pack.").define("dominanceFights", true);
        ACHILLO_MATE_DISPLAY = b.comment("Whether one ready to breed spreads its feathered arms and tail in a display and gives its mate call",
                "(others ready to breed come to it).").define("mateDisplay", true);
        ACHILLO_MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30, the Spinoraptor 80).")
                .defineInRange("maxHealth", 60.0D, 10.0D, 2000.0D);
        ACHILLO_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.8, the talon kick x1.15, the pounce x1.5).")
                .defineInRange("attackDamage", 9.0D, 1.0D, 200.0D);
        ACHILLO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
        b.push("utahraptor");
        UTAH_ATTACK_PLAYERS = b.comment("Whether the Utahraptor (a wild carnivore: it attacks players on sight; a tamed one never does) hunts players.").define("attackPlayers", true);
        UTAH_ATTACK_VILLAGERS = b.comment("Whether a wild one hunts villagers and wandering traders.").define("attackVillagers", true);
        UTAH_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        UTAH_PACK_CALLS = b.comment("Whether one that finds prey (or is attacked) barks, and every other wild Utahraptor within 48 blocks", "barks back and joins the hunt - adults and half-grown young together (the Stikes Quarry \"megablock\").").define("packCalls", true);
        UTAH_PIN_PREY = b.comment("Whether its pounce PINS prey no bigger than itself under its feet for a few seconds (a player can", "break free by hitting it), tearing at it while its arms beat for balance (the \"raptor prey restraint\" of Fowler et al. 2011;", "the survival games' raptor pin).").define("pinPrey", true);
        UTAH_SICKLE_CLAWS = b.comment("Whether its pounce, the pin and its talon kick leave a bleeding wound (Laceration) from the", "sickle claws; milk cures it.").define("sickleClaws", true);
        UTAH_TRAP_OPPORTUNIST = b.comment("Whether wild Utahraptors are drawn from far off to an animal that is stuck (in cobwebs,", "powder snow, honey or slime, pinned or crippled) - as a whole family was drawn to the mired iguanodont of the megablock.").define("trapOpportunist", true);
        UTAH_DOMINANCE_FIGHTS = b.comment("Whether adults now and then hold a ritual dominance fight (hissing, claw swipes, shoves - no", "real wounds): the loser submits and the winner leads the pack.").define("dominanceFights", true);
        UTAH_MATE_DISPLAY = b.comment("Whether one ready to breed raises its crest, spreads its feathered arms and tail and gives its", "mate call (others ready to breed come to it).").define("mateDisplay", true);
        UTAH_TAMING = b.comment("Whether a lab-hatched Utahraptor imprints on the player who hatched it and can be bonded by hand-feeding", "it raw meat (then it is tamed: it follows, guards and fights for its owner).").define("taming", true);
        UTAH_RIDING = b.comment("Whether a tamed adult takes a saddle and can be ridden (the jump key: a pounce at what you look at).").define("riding", true);
        UTAH_MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30, the Achillobator 60).").defineInRange("maxHealth", 75.0D, 10.0D, 2000.0D);
        UTAH_ATTACK_DAMAGE = b.comment("Bite damage (the claws x0.8, the talon kick x1.15, the pounce x1.5, each rake of the pin x0.6).").defineInRange("attackDamage", 11.0D, 1.0D, 200.0D);
        UTAH_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
        b.push("titanis");
        TITANIS_ATTACK_PLAYERS = b.comment("Whether the Titanis (a wild carnivore: it attacks players on sight) hunts players.")
                .define("attackPlayers", true);
        TITANIS_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        TITANIS_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        TITANIS_HATCHET_STRIKES = b.comment("The hatchet: in reach it chops down with its beak 2 to 4 times in quick succession, each blow",
                "harder than the last (a blow on a raised shield knocks it aside, as an axe does); then, from a big quarry, it skips back",
                "out of reach and circles before going back in (attack and retreat).").define("hatchetStrikes", true);
        TITANIS_GRAB_AND_SLAM = b.comment("Whether small prey (12 health or less, well under its size: chickens, rabbits, foxes, cats, the",
                "smallest dinosaurs, hatchlings) is seized in the beak, slammed against the ground twice and swallowed whole.")
                .define("grabAndSlam", true);
        TITANIS_TALON_KICK = b.comment("Whether it kicks with its hooked toe claws close in (a hop and a raking kick that knocks back).")
                .define("talonKick", true);
        TITANIS_GRASS_AMBUSH = b.comment("Whether a hungry one slips into long grass or ferns, crouches and waits, and bursts out at a quarry",
                "passing close (the first strike harder).").define("grassAmbush", true);
        TITANIS_PAIR_HUNTING = b.comment("Whether pairs hunt together: one that goes for a quarry whistles; its partner (the nearest other",
                "adult within 48 blocks) answers, runs wide round to the far side of the quarry and lies low there while the first drives",
                "the quarry toward it (the flusher and the ambusher). A partner also comes to the aid of one that is attacked.")
                .define("pairHunting", true);
        TITANIS_DISPLAY = b.comment("Whether it raises its crest, spreads its small clawed wings, fans its tail and clacks its beak at a",
                "player or a bigger animal before it attacks (and at a smaller hunter whose kill it takes).").define("display", true);
        TITANIS_KILL_THIEF = b.comment("Whether a hungry one marches up to a smaller predator on its kill (within 40 blocks), displays and",
                "drives it off, and eats the kill itself.").define("killThief", true);
        TITANIS_DUST_BATH = b.comment("Whether it now and then takes a dust bath on sand, dirt or gravel by day (cosmetic).")
                .define("dustBath", true);
        TITANIS_MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30, the Achillobator 60).")
                .defineInRange("maxHealth", 40.0D, 10.0D, 2000.0D);
        TITANIS_ATTACK_DAMAGE = b.comment("Strike damage (each blow of a flurry +15 %, the ambush strike x1.6, the talon kick x1.1).")
                .defineInRange("attackDamage", 8.0D, 1.0D, 200.0D);
        TITANIS_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
        b.push("oviraptor");
        OVI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own, build a nest and lay eggs.")
                .define("naturalBreeding", true);
        OVI_TAMING = b.comment("Whether players can tame one by feeding it eggs (about 1 in 3 eggs works).").define("taming", true);
        OVI_RAID_NESTS = b.comment("Whether wild ones steal from turtle nests and from other dinosaurs' eggs (they always take dropped",
                "eggs and pester chickens for theirs; tamed ones never raid nests). Needs mobGriefing.").define("raidNests", true);
        OVI_FLOCK_CALLS = b.comment("Whether a flock calls to each other: alarm calls when a predator shows up (the flock flees), and the",
                "whole flock mobs whatever attacks one of them.").define("flockCalls", true);
        OVI_FEATHERS = b.comment("Whether a tamed adult now and then drops a feather.").define("featherDrops", true);
        OVI_MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 18.0D, 2.0D, 2000.0D);
        OVI_ATTACK_DAMAGE = b.comment("Peck damage (the claws x0.8). It only ever fights back, or defends its owner.")
                .defineInRange("attackDamage", 3.0D, 0.5D, 200.0D);
        OVI_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        b.pop();
        b.push("food_chain");
        FOOD_CHAIN = b.comment("The food chain with every vanilla mob (README: \"Food chain & vanilla mobs\"; the entity type tags in",
                "data/prehistoricreborn/tags/entity_type/ classify each mob - a datapack can add other mods' mobs). Off: the",
                "behaviour before it (vanilla animals as food by size, monsters only fought back, no vanilla reactions).")
                .define("enabled", true);
        FC_HUNT_VANILLA = b.comment("Whether the predators hunt vanilla animals (and fish) by their size class: a Compsognathus takes",
                "chickens and rabbits, a Velociraptor sheep and pigs, a Carnotaurus or a T. rex cows, horses and camels.")
                .define("huntVanillaAnimals", true);
        FC_FIGHT_HOSTILES = b.comment("Whether the predators fight monsters (zombies, skeletons, spiders, illagers, slimes...) that come",
                "close or go for them, their family or their owner - if they are big enough for them (only the big ones take",
                "on iron golems, ravagers and hoglins). Tamed pets also go for monsters that go for their owner.")
                .define("fightHostileMobs", true);
        FC_VANILLA_REACT = b.comment("Whether vanilla mobs react to the dinosaurs: prey animals, fish and traders run from a predator",
                "that could eat them, villagers panic, wild wolves / foxes / cats / polar bears hunt the smallest dinosaurs and",
                "hatchlings, and iron golems go for a predator attacking a villager.").define("vanillaMobsReact", true);
        FC_VILLAGERS_PREY = b.comment("Whether the natural predators (and the fliers) go for villagers and wandering traders at all (each",
                "species' own attackVillagers still applies). The lab hybrids always do. Off: villagers are left alone.")
                .define("villagersArePrey", true);
        FC_FLIERS_MONSTERS = b.comment("Whether the big fliers (Pteranodon, Quetzalcoatlus, Mutadon) snatch a monster they are fighting -",
                "a zombie, a skeleton, a small slime - carry it up and drop it (they never eat it).").define("fliersSnatchMonsters", true);
        b.pop();
        b.push("aggression");
        AGG_CARNIVORES_PLAYERS = b.comment("Whether every wild meat-eater attacks players on sight (within its sight; the lab hybrids always do,",
                "each species' own attackPlayers still applies). The small ones (Compsognathus, Microraptor, Dimorphodon) only in a",
                "group or when you are hurt or asleep. Off: the older, milder rules (a fed Ceratosaurus or Quetzalcoatlus leaves you",
                "alone, a Dimetrodon only warns you off, a Microraptor or a lone Dimorphodon never attacks). Tamed / imprinted",
                "animals never attack their owner; creative / spectator players and Peaceful are never attacked.")
                .define("carnivoresAttackPlayers", true);
        AGG_SMALL_PACK = b.comment("How many small hunters of a kind (Compsognathus, Microraptor, Dimorphodon) must be together to attack a",
                "healthy player.").defineInRange("smallCarnivorePackSize", 3, 1, 32);
        AGG_SMALL_HURT = b.comment("At or below this fraction of their health, a player is attacked even by a single small hunter.")
                .defineInRange("smallCarnivoreHurtFraction", 0.5D, 0.0D, 1.0D);
        AGG_STEALTH_FORGET = b.comment("Stealth: a hunter sneaks up (stalks and ambushes) only on a quarry that hasn't seen it - or hasn't",
                "for this many seconds. One that has seen it (or was attacked, roared at or charged) is chased at full speed.")
                .defineInRange("stealthForgetSeconds", 30.0D, 0.0D, 600.0D);
        b.pop();
        b.push("prey");
        PREY_FLEE_SOUNDS = b.comment("Whether the small and mid-sized prey (Hypsilophodon, Gallimimus, the duck-bills, Protoceratops,",
                "Microceratus and wild Oviraptors and Compsognathus) RUN from a frightening sound - a blast, a predator's roar or",
                "footfalls, and close by a player's footsteps (sneaking is silent), voices, blocks broken, doors, bells, an arrow",
                "landing - with their herd, then stop and watch it from a safe distance. Off: they only stop and face it. Either",
                "way no plant-eater (and no small prey) ever walks over to see what made a sound: only the hunters do; the big",
                "plant-eaters face it, the calves come in to the adults; a tamed pet by its owner only glances round.")
                .define("fleeFromSounds", true);
        PREY_FLEE_MIN = b.comment("How far (blocks) prey runs from a faint or distant frightening sound.")
                .defineInRange("fleeDistanceMin", 12.0D, 2.0D, 64.0D);
        PREY_FLEE_MAX = b.comment("How far (blocks) prey runs from a loud or close one.").defineInRange("fleeDistanceMax", 24.0D, 2.0D, 96.0D);
        PREY_CALM_SECONDS = b.comment("Seconds without another sound before prey that ran stops watching and goes back to grazing.")
                .defineInRange("calmSeconds", 8.0D, 1.0D, 120.0D);
        PREY_ALARM_COOLDOWN = b.comment("Seconds between two alarm calls of one animal at sounds (the herd takes turns: a bell on a",
                "redstone clock doesn't set them all calling every second).").defineInRange("alarmCallCooldownSeconds", 8.0D, 1.0D, 120.0D);
        PREY_HERD_ALARM = b.comment("Whether its herd-mates within 16 blocks run with it (a few ticks apart; they don't pass it on).")
                .define("herdAlarm", true);
        b.pop();
        b.push("hunting");
        HUNT_PACK = b.comment("Pack tactics: hunters of a pack on the same quarry (Velociraptors, Dilophosaurus, Compsognathus, Allosaurus",
                "groups, Carnotaurus pairs, T. rex allies, a Smilodon pride...) share a plan - one drives it, others run wide to its",
                "sides (the side a player isn't watching first) or wait ahead on its line of escape; a raptor watched by a player",
                "feints; then they all close in at once from different sides. Off: each hunts on its own (the raptors' old flank).")
                .define("packTactics", true);
        HUNT_INTERCEPT = b.comment("Smart pursuit: run to where the quarry WILL be (lead it, cut its corners), steer straight in over open",
                "ground for the last stretch, lunge the last gap, brake into a turn instead of circling, go round the other way",
                "when it dodges round a tree, keep on along its line when it slips out of sight, follow the line it took when",
                "searching, wait on the bank for a swimmer it can't follow, flank a raised shield. Off: the old chase (path",
                "to where the quarry is now).").define("interception", true);
        HUNT_CORNERING = b.comment("Cornering: a hunter drives its quarry toward a wall, a cliff or water (coming at it from the open side).")
                .define("cornering", true);
        HUNT_SMART_PREY = b.comment("Smart flight: hunted or frightened animals run where they have room to keep running (not into pens,",
                "corners or against cliffs), get there before the hunter, keep to their herd, take to the water if they swim",
                "better, and small ones jink sideways with a hunter on their heels. Off: they run to a random spot away from it.")
                .define("smartPrey", true);
        HUNT_SEARCH_SECONDS = b.comment("How long a hunter searches for a quarry it lost before it gives up (with a frustrated roar).")
                .defineInRange("searchSeconds", 45.0D, 5.0D, 600.0D);
        HUNT_SIEGE_SECONDS = b.comment("A quarry that climbs out of reach (a pillar, a tree, a roof) close by is waited for, out of its",
                "sight, this long before the hunter gives up. 0: it gives up at once (the old behaviour).")
                .defineInRange("siegeSeconds", 60.0D, 0.0D, 600.0D);
        HUNT_DEBUG_LOG = b.comment("Log every tactical decision (intercepting, flanking, cornering, the pack's roles, prey flight, the search)",
                "to logs/latest.log, tagged [hunting]. Very chatty: for testing.").define("debugLog", false);
        b.pop();
        b.push("swimming");
        SWIM_REAL = b.comment("Real swimming for the animals that swim in life (the Spinosaurus, Baryonyx, Suchomimus, Ceratosaurus, T. rex,",
                "the duck-billed dinosaurs, the sauropods, the Dimetrodon and the Smilodon): faster in the water, in proportion",
                "to the animal; they float at their own depth with the head up, cross rivers and lakes on their way instead of",
                "going round, haul themselves out up the bank and only leave the water when they have nothing more to do in it.",
                "Off: they keep afloat like the others (vanilla's float) and get out as soon as they can.").define("realSwimming", true);
        SWIM_DIVING = b.comment("Whether the Spinosaurus cruises under the water now and then (and every fish-eater dives after prey",
                "under the water); they all come up again for air.").define("diving", true);
        SWIM_SPINO_SPEED = b.comment("Water speed multiplier for the Spinosaurus (1 = its natural speed: faster than it walks).")
                .defineInRange("spinosaurusSpeed", 1.0D, 0.25D, 3.0D);
        SWIM_FISH_EATER_SPEED = b.comment("Water speed multiplier for the Baryonyx, Suchomimus and Ceratosaurus (1 = ~90% of their land speed).")
                .defineInRange("fishEaterSpeed", 1.0D, 0.25D, 3.0D);
        SWIM_HADROSAUR_SPEED = b.comment("Water speed multiplier for the duck-billed dinosaurs (1 = ~75% of their land speed).")
                .defineInRange("hadrosaurSpeed", 1.0D, 0.25D, 3.0D);
        SWIM_SAUROPOD_SPEED = b.comment("Water speed multiplier for the sauropods (1 = half their land speed: slow but steady).")
                .defineInRange("sauropodSpeed", 1.0D, 0.25D, 3.0D);
        SWIM_OTHER_SPEED = b.comment("Water speed multiplier for the T. rex, the Dimetrodon and the Smilodon.")
                .defineInRange("otherSwimmerSpeed", 1.0D, 0.25D, 3.0D);
        SWIM_LAND_ANIMALS = b.comment("Whether every other land animal swims too when it has to (needs realSwimming): it paddles across rivers",
                "and lakes the way its body plan does - slower than it moves on land (see landAnimalSpeed) - instead of going a",
                "long way round, follows its prey into the water, and gets out again as soon as it has nothing more to do there.",
                "Off: they keep vanilla's keep-afloat and avoid water.").define("landAnimalsSwim", true);
        SWIM_LAND_SPEED = b.comment("Water speed multiplier for those land animals (1 = about half their land speed).")
                .defineInRange("landAnimalSpeed", 1.0D, 0.25D, 3.0D);
        b.pop();
        b.push("flying_mounts");
        FLYMOUNT_QUETZ_TAMING = b.comment("The Quetzalcoatlus can be tamed: hand-feed a wild adult meat, again and again, until it trusts you (a youngster takes one meal)").define("quetzalcoatlusTaming", true);
        FLYMOUNT_QUETZ_RIDING = b.comment("A tamed adult Quetzalcoatlus with a saddle can be ridden and flown (the Pteranodon controls)").define("quetzalcoatlusRiding", true);
        FLYMOUNT_TROPEO_TAMING = b.comment("The Tropeognathus can be tamed: hand-feed a wild adult fish until it trusts you").define("tropeognathusTaming", true);
        FLYMOUNT_TROPEO_RIDING = b.comment("A tamed adult Tropeognathus with a saddle can be ridden and flown").define("tropeognathusRiding", true);
        FLYMOUNT_MOGA_TAMING = b.comment("The Moganopterus can be tamed: hand-feed a wild adult fish until it trusts you").define("moganopterusTaming", true);
        FLYMOUNT_MOGA_RIDING = b.comment("A tamed adult Moganopterus with a saddle can be ridden and flown").define("moganopterusRiding", true);
        FLYMOUNT_TAKE_OFF = b.comment("Wild fliers take to the air when a player walks up to them: a bold hunter climbs and comes back down at them from the sky, the rest fly off").define("takeOffWhenApproached", true);
        FLYMOUNT_AIRBORNE = b.comment("How much of their time the big fliers spend in the air (1 = mostly on the wing; 0.25 = mostly on the ground, as before 1.6)").defineInRange("airborneTime", 1.0D, 0.25D, 3.0D);
        b.pop();
        b.push("movement");
        MOVE_SMART = b.comment("The dinosaurs' own path-finding for their real bodies: big animals thread trees where they fit (and",
                "never try a gap they can't get through), run in straight lines instead of zig-zagging from block to block, slow",
                "down before sharp turns, get themselves unstuck (sidestep, back up, re-plan round the obstacle). Off: vanilla's",
                "path-finding (as before).").define("smartPathfinding", true);
        MOVE_LEAPING = b.comment("Agile animals (raptors, the small bipeds, the Smilodon...) leap gaps of 2-4 blocks and hop up 2-block",
                "ledges like foxes, and pounce; big theropods stride over 1-block gaps.").define("leaping", true);
        MOVE_CRASH = b.comment("Big animals moving with a purpose (chasing, fleeing, charging) crash through leaves, bushes, flowers, tall",
                "grass, ferns, crops and vines instead of going round (the #prehistoricreborn:dinosaur_crashable block tag; logs,",
                "walls and fences are always walked round). Also needs the mobGriefing gamerule and breakLeaves; with either off,",
                "plants are solid to them.").define("crashThroughPlants", true);
        MOVE_BUDGET = b.comment("Path searches all the dinosaurs together may run per tick (more = snappier with many animals, but more",
                "server time; an animal over the budget keeps its old path and plans next tick).").defineInRange("pathSearchesPerTick", 6, 1, 64);
        MOVE_NODES = b.comment("Nodes one path search may visit (how hard it tries to find a way round a long obstacle).")
                .defineInRange("pathSearchNodes", 1800, 200, 20000);
        b.pop();
        b.push("handbook");
        GIVE_HANDBOOK = b.comment("Give every player the Paleontologist's Handbook (a field guide to every animal in the mod) the",
                "first time they join a world. It can also be crafted: Book + Egg + Bone.").define("giveHandbookOnFirstJoin", true);
        b.pop();
        b.push("hyaenodon");
        HYAENO_ATTACK_PLAYERS = b.comment("Whether the Hyaenodon hunts players: a pack of them on sight (see packSizeForPlayers), a lone one only",
                "a hurt or sleeping player ([aggression] smallCarnivoreHurtFraction).").define("attackPlayers", true);
        HYAENO_ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        HYAENO_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (and leave an embryo pod at the den).")
                .define("naturalBreeding", true);
        HYAENO_PACK_FOR_PLAYERS = b.comment("How many adult Hyaenodons (itself included, within 24 blocks) make a pack bold enough to hunt a",
                "healthy player.").defineInRange("packSizeForPlayers", 2, 1, 32);
        HYAENO_PACK_HUNTING = b.comment("Packs: one that starts a hunt whoops and the pack joins in (driving, flanking, cutting off); with its",
                "pack it takes big game (horses, cows, plant-eaters up to ~3x its size); it calls the hungry pack to its kills.")
                .define("packHunting", true);
        HYAENO_LUNGE = b.comment("The lunge: a short leap at its quarry, jaws first.").define("lunge", true);
        HYAENO_BONE_CRUSHER = b.comment("The bone-crushing bite: half the armour's protection is bitten through, the armour is worn down, a",
                "raised shield is cracked aside (down for 5 s), the shearing teeth now and then leave a bleeding gash; it eats bones.")
                .define("boneCrusher", true);
        HYAENO_SCAVENGING = b.comment("Scavenging: hungry, it smells kills from 48 blocks away and takes any its owner has left unguarded.")
                .define("scavenging", true);
        HYAENO_MOBBING = b.comment("Kill-stealing: a pack that outweighs a predator (no giant: up to ~4.5x one Hyaenodon) mobs it off its kill",
                "until it gives up (it has lost a fifth of its health or is below half) and leaves the carcass to them.")
                .define("mobbing", true);
        HYAENO_PECKING_ORDER = b.comment("The pecking order at a kill: the higher-ranked feeds first and snaps lower-ranked ones off the carcass;",
                "two of close rank squabble (a nip; the winner moves up). Pups are never driven off.").define("peckingOrder", true);
        HYAENO_WHOOPS = b.comment("The pack whoops together at dusk.").define("whoops", true);
        HYAENO_MAX_HEALTH = b.comment("Max health of an adult (the Smilodon has 55, the Velociraptor 30).")
                .defineInRange("maxHealth", 45.0D, 10.0D, 2000.0D);
        HYAENO_ATTACK_DAMAGE = b.comment("Bite damage (the lunge x1.15; plus what goes through armour).")
                .defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        HYAENO_ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        b.pop();
        b.push("logging");
        VERBOSE_LOGGING = b.comment("Log the detailed AI trace (sounds heard and reactions, sightings, states, actions, attacks, hunt",
                "phases, goals...) to logs/debug.log. Off by default: it writes constantly while animals are about. Turn it on to",
                "report a bug. Important events always go to logs/latest.log.").define("verboseLogging", false);
        DEBUG_TO_LATEST_LOG = b.comment("Also write the detailed trace to logs/latest.log (useful if debug.log is disabled). Very chatty.")
                .define("debugToLatestLog", false);
        b.pop();
        com.prehistoricreborn.config.species.SpeciesConfigs.defineAll(b);   // the animals added from tools/new_species/specs
        SPEC = b.build();
    }

    public static boolean attackPlayers() {
        return get(ATTACK_PLAYERS, true);
    }

    public static boolean attackVillagers() {
        return get(ATTACK_VILLAGERS, true);
    }

    public static boolean breakLeaves() {
        return get(BREAK_LEAVES, true);
    }

    public static boolean smashBlocks() {
        return get(SMASH_BLOCKS, true);
    }

    public static boolean naturalBreeding() {
        return get(NATURAL_BREEDING, true);
    }

    public static int hearingRange() {
        try {
            return HEARING_RANGE.get();
        } catch (IllegalStateException e) {   // config not loaded yet
            return 24;
        }
    }

    public static int explosionHearingRange() {
        try {
            return EXPLOSION_HEARING_RANGE.get();
        } catch (IllegalStateException e) {
            return 250;
        }
    }

    public static boolean giveHandbookOnFirstJoin() {
        return get(GIVE_HANDBOOK, true);
    }

    public static boolean verboseLogging() {
        return get(VERBOSE_LOGGING, false);
    }

    public static boolean debugToLatestLog() {
        return get(DEBUG_TO_LATEST_LOG, false);
    }

    public static double maxHealth() {
        return getD(MAX_HEALTH, 150.0D);
    }

    public static double attackDamage() {
        return getD(ATTACK_DAMAGE, 14.0D);
    }

    public static double armor() {
        return getD(ARMOR, 6.0D);
    }

    public static boolean trexAttackPlayers() {
        return get(TREX_ATTACK_PLAYERS, true);
    }

    public static boolean trexAttackVillagers() {
        return get(TREX_ATTACK_VILLAGERS, true);
    }

    public static boolean trexNaturalBreeding() {
        return get(TREX_NATURAL_BREEDING, true);
    }

    public static double trexMaxHealth() {
        return getD(TREX_MAX_HEALTH, 140.0D);
    }

    public static double trexAttackDamage() {
        return getD(TREX_ATTACK_DAMAGE, 16.0D);
    }

    public static double trexArmor() {
        return getD(TREX_ARMOR, 7.0D);
    }

    public static boolean scorpAttackPlayers() {
        return get(SCORP_ATTACK_PLAYERS, true);
    }

    public static boolean scorpAttackVillagers() {
        return get(SCORP_ATTACK_VILLAGERS, true);
    }

    public static boolean scorpParthenogenesis() {
        return get(SCORP_PARTHENOGENESIS, true);
    }

    public static boolean scorpClimbing() {
        return get(SCORP_CLIMBING, true);
    }

    public static boolean scorpSpineStrike() {
        return get(SCORP_SPINE_STRIKE, true);
    }

    public static double scorpMaxHealth() {
        return getD(SCORP_MAX_HEALTH, 110.0D);
    }

    public static double scorpAttackDamage() {
        return getD(SCORP_ATTACK_DAMAGE, 12.0D);
    }

    public static double scorpArmor() {
        return getD(SCORP_ARMOR, 4.0D);
    }

    public static boolean distortusAttackPlayers() {
        return get(DREX_ATTACK_PLAYERS, true);
    }

    public static boolean distortusAttackVillagers() {
        return get(DREX_ATTACK_VILLAGERS, true);
    }

    public static boolean distortusNaturalBreeding() {
        return get(DREX_NATURAL_BREEDING, true);
    }

    public static boolean distortusLightAttraction() {
        return get(DREX_LIGHT_ATTRACTION, true);
    }

    public static boolean distortusGrab() {
        return get(DREX_GRAB, true);
    }

    public static double distortusMaxHealth() {
        return getD(DREX_MAX_HEALTH, 220.0D);
    }

    public static double distortusAttackDamage() {
        return getD(DREX_ATTACK_DAMAGE, 18.0D);
    }

    public static double distortusArmor() {
        return getD(DREX_ARMOR, 10.0D);
    }

    // ---- [segisaurus]

    public static boolean segiAttackPlayers() {
        return get(SEGI_ATTACK_PLAYERS, true);
    }

    public static boolean segiNaturalBreeding() {
        return get(SEGI_NATURAL_BREEDING, true);
    }

    public static boolean segiTaming() {
        return get(SEGI_TAMING, true);
    }

    public static boolean segiScout() {
        return get(SEGI_SCOUT, true);
    }

    public static boolean segiExcavating() {
        return get(SEGI_EXCAVATING, true);
    }

    public static boolean segiDigging() {
        return get(SEGI_DIGGING, true);
    }

    public static int segiDigMinutes() {
        try {
            return SEGI_DIG_MINUTES.get();
        } catch (IllegalStateException e) {
            return 6;
        }
    }

    public static boolean segiHeatShelter() {
        return get(SEGI_HEAT_SHELTER, true);
    }

    public static boolean segiSandBath() {
        return get(SEGI_SAND_BATH, true);
    }

    public static double segiMaxHealth() {
        return getD(SEGI_MAX_HEALTH, 8.0D);
    }

    public static double segiAttackDamage() {
        return getD(SEGI_ATTACK_DAMAGE, 2.0D);
    }

    public static double segiArmor() {
        return getD(SEGI_ARMOR, 0.0D);
    }

    // ---- [maiasaura]

    public static boolean maiaNaturalBreeding() {
        return get(MAIA_NATURAL_BREEDING, true);
    }

    public static double maiaMaxHealth() {
        return getD(MAIA_MAX_HEALTH, 90.0D);
    }

    public static double maiaAttackDamage() {
        return getD(MAIA_ATTACK_DAMAGE, 7.5D);
    }

    public static double maiaArmor() {
        return getD(MAIA_ARMOR, 4.0D);
    }

    public static boolean maiaColonyNesting() {
        return get(MAIA_COLONY_NESTING, true);
    }

    public static boolean maiaBuildNests() {
        return get(MAIA_BUILD_NESTS, true);
    }

    /** How long a hatchling stays in its nest (ticks). */
    public static int maiaNestlingTicks() {
        return (int) Math.round(getD(MAIA_NESTLING_MINUTES, 6.0D) * 1200.0D);
    }

    public static boolean maiaParentFeeding() {
        return get(MAIA_PARENT_FEEDING, true);
    }

    public static boolean maiaNestDefence() {
        return get(MAIA_NEST_DEFENCE, true);
    }

    public static boolean maiaColonyMobbing() {
        return get(MAIA_COLONY_MOBBING, true);
    }

    public static boolean maiaMigration() {
        return get(MAIA_MIGRATION, true);
    }

    public static int maiaMigrationDays() {
        return (int) Math.round(getD(MAIA_MIGRATION_DAYS, 4.0D));
    }

    public static int maiaMigrationDistance() {
        return (int) Math.round(getD(MAIA_MIGRATION_DISTANCE, 140.0D));
    }

    // ---- [zhenyuanopterus]

    public static boolean zhenNaturalBreeding() {
        return get(ZHEN_NATURAL_BREEDING, true);
    }

    public static boolean zhenFishing() {
        return get(ZHEN_FISHING, true);
    }

    public static double zhenSweepChance() {
        return getD(ZHEN_SWEEP_CHANCE, 0.45D);
    }

    public static boolean zhenFlight() {
        return get(ZHEN_FLIGHT, true);
    }

    public static boolean zhenSnatch() {
        return get(ZHEN_SNATCH, true);
    }

    public static boolean zhenFightsBack() {
        return get(ZHEN_FIGHTS_BACK, true);
    }

    public static double zhenStaminaCost() {
        return getD(ZHEN_STAMINA_COST, 1.0D);
    }

    public static double zhenMaxHealth() {
        return getD(ZHEN_MAX_HEALTH, 22.0D);
    }

    public static double zhenAttackDamage() {
        return getD(ZHEN_ATTACK_DAMAGE, 3.0D);
    }

    public static double zhenArmor() {
        return getD(ZHEN_ARMOR, 0.0D);
    }

    // ---- [moganopterus]

    public static boolean mogaNaturalBreeding() {
        return get(MOGA_NATURAL_BREEDING, true);
    }

    public static boolean mogaWadeFishing() {
        return get(MOGA_WADE_FISHING, true);
    }

    public static boolean mogaSkimFishing() {
        return get(MOGA_SKIM_FISHING, true);
    }

    public static boolean mogaSnatch() {
        return get(MOGA_SNATCH, true);
    }

    public static boolean mogaColony() {
        return get(MOGA_COLONY, true);
    }

    public static boolean mogaNestDefence() {
        return get(MOGA_NEST_DEFENCE, true);
    }

    public static double mogaSoaringRange() {
        return getD(MOGA_SOARING_RANGE, 96.0D);
    }

    public static double mogaMaxHealth() {
        return getD(MOGA_MAX_HEALTH, 44.0D);
    }

    public static double mogaAttackDamage() {
        return getD(MOGA_ATTACK_DAMAGE, 6.0D);
    }

    public static double mogaArmor() {
        return getD(MOGA_ARMOR, 0.0D);
    }

    // ---- [tropeognathus]

    public static boolean tropeoNaturalBreeding() {
        return get(TROPEO_NATURAL_BREEDING, true);
    }

    public static boolean tropeoSkimFishing() {
        return get(TROPEO_SKIM_FISHING, true);
    }

    public static boolean tropeoDynamicSoaring() {
        return get(TROPEO_DYNAMIC_SOARING, true);
    }

    public static boolean tropeoVoyages() {
        return get(TROPEO_VOYAGES, true);
    }

    public static double tropeoVoyageRange() {
        return getD(TROPEO_VOYAGE_RANGE, 256.0D);
    }

    public static boolean tropeoLek() {
        return get(TROPEO_LEK, true);
    }

    public static boolean tropeoCrestDuels() {
        return get(TROPEO_CREST_DUELS, true);
    }

    public static boolean tropeoStormShelter() {
        return get(TROPEO_STORM_SHELTER, true);
    }

    public static boolean tropeoSnatch() {
        return get(TROPEO_SNATCH, true);
    }

    public static boolean tropeoDefendsItself() {
        return get(TROPEO_DEFENDS_ITSELF, true);
    }

    public static double tropeoMaxHealth() {
        return getD(TROPEO_MAX_HEALTH, 54.0D);
    }

    public static double tropeoAttackDamage() {
        return getD(TROPEO_ATTACK_DAMAGE, 7.0D);
    }

    public static double tropeoArmor() {
        return getD(TROPEO_ARMOR, 1.0D);
    }

    // ---- [deinotherium]

    public static boolean deinoTerritorial() {
        return get(DEINO_TERRITORIAL, true);
    }

    public static double deinoWarnRadius() {
        return getD(DEINO_WARN_RADIUS, 12.0D);
    }

    public static boolean deinoNaturalBreeding() {
        return get(DEINO_NATURAL_BREEDING, true);
    }

    public static boolean deinoCalfRing() {
        return get(DEINO_CALF_RING, true);
    }

    public static boolean deinoBarkStripping() {
        return get(DEINO_BARK_STRIPPING, true);
    }

    public static boolean deinoBranchPulling() {
        return get(DEINO_BRANCH_PULLING, true);
    }

    public static boolean deinoBathing() {
        return get(DEINO_BATHING, true);
    }

    public static boolean deinoMusth() {
        return get(DEINO_MUSTH, true);
    }

    public static int deinoMusthIntervalDays() {
        try {
            return DEINO_MUSTH_INTERVAL_DAYS.get();
        } catch (IllegalStateException e) {
            return 6;
        }
    }

    public static boolean deinoWaterholeDominance() {
        return get(DEINO_WATERHOLE_DOMINANCE, true);
    }

    public static boolean deinoRallyCall() {
        return get(DEINO_RALLY_CALL, true);
    }

    public static boolean deinoTuskHook() {
        return get(DEINO_TUSK_HOOK, true);
    }

    public static boolean deinoSolitaryBulls() {
        return get(DEINO_SOLITARY_BULLS, true);
    }

    public static double deinoMaxHealth() {
        return getD(DEINO_MAX_HEALTH, 220.0D);
    }

    public static double deinoAttackDamage() {
        return getD(DEINO_ATTACK_DAMAGE, 14.0D);
    }

    public static double deinoArmor() {
        return getD(DEINO_ARMOR, 6.0D);
    }

    // ---- [chasmosaurus]

    public static boolean chasmoTerritorial() {
        return get(CHASMO_TERRITORIAL, true);
    }

    public static double chasmoWarnRadius() {
        return getD(CHASMO_WARN_RADIUS, 10.0D);
    }

    public static boolean chasmoNaturalBreeding() {
        return get(CHASMO_NATURAL_BREEDING, true);
    }

    public static boolean chasmoCalfRing() {
        return get(CHASMO_CALF_RING, true);
    }

    public static boolean chasmoFrillFlush() {
        return get(CHASMO_FRILL_FLUSH, true);
    }

    public static boolean chasmoIntimidation() {
        return get(CHASMO_INTIMIDATION, true);
    }

    public static boolean chasmoBluffCharge() {
        return get(CHASMO_BLUFF_CHARGE, true);
    }

    public static boolean chasmoDisplayContests() {
        return get(CHASMO_DISPLAY_CONTESTS, true);
    }

    public static boolean chasmoCourtship() {
        return get(CHASMO_COURTSHIP, true);
    }

    public static boolean chasmoBeakBite() {
        return get(CHASMO_BEAK_BITE, true);
    }

    public static boolean chasmoMixedHerds() {
        return get(CHASMO_MIXED_HERDS, true);
    }

    public static double chasmoMaxHealth() {
        return getD(CHASMO_MAX_HEALTH, 80.0D);
    }

    public static double chasmoAttackDamage() {
        return getD(CHASMO_ATTACK_DAMAGE, 7.0D);
    }

    public static double chasmoArmor() {
        return getD(CHASMO_ARMOR, 5.0D);
    }

    // ---- [mammoth]

    public static boolean mammothTerritorial() {
        return get(MAMMOTH_TERRITORIAL, true);
    }

    public static double mammothWarnRadius() {
        return getD(MAMMOTH_WARN_RADIUS, 12.0D);
    }

    public static boolean mammothNaturalBreeding() {
        return get(MAMMOTH_NATURAL_BREEDING, true);
    }

    public static boolean mammothCalfRing() {
        return get(MAMMOTH_CALF_RING, true);
    }

    public static boolean mammothRiding() {
        return get(MAMMOTH_RIDING, true);
    }

    public static boolean mammothTaming() {
        return get(MAMMOTH_TAMING, true);
    }

    public static boolean mammothTrunkFetch() {
        return get(MAMMOTH_TRUNK_FETCH, true);
    }

    public static boolean mammothSnowSweep() {
        return get(MAMMOTH_SNOW_SWEEP, true);
    }

    public static boolean mammothTrunkSpray() {
        return get(MAMMOTH_TRUNK_SPRAY, true);
    }

    public static boolean mammothMourning() {
        return get(MAMMOTH_MOURNING, true);
    }

    public static boolean mammothContactRumbles() {
        return get(MAMMOTH_CONTACT_RUMBLES, true);
    }

    public static boolean mammothHeatStress() {
        return get(MAMMOTH_HEAT_STRESS, true);
    }

    public static boolean mammothChargeKnock() {
        return get(MAMMOTH_CHARGE_KNOCK, true);
    }

    public static double mammothMaxHealth() {
        return getD(MAMMOTH_MAX_HEALTH, 170.0D);
    }

    public static double mammothAttackDamage() {
        return getD(MAMMOTH_ATTACK_DAMAGE, 11.0D);
    }

    public static double mammothArmor() {
        return getD(MAMMOTH_ARMOR, 6.0D);
    }

    // ---- [elasmotherium]

    public static boolean elasmoTerritorial() {
        return get(ELASMO_TERRITORIAL, true);
    }

    public static double elasmoWarnRadius() {
        return getD(ELASMO_WARN_RADIUS, 12.0D);
    }

    public static boolean elasmoNaturalBreeding() {
        return get(ELASMO_NATURAL_BREEDING, true);
    }

    public static double elasmoChargeMultiplier() {
        return getD(ELASMO_CHARGE_MULTIPLIER, 2.6D);
    }

    public static boolean elasmoChargeSmashes() {
        return get(ELASMO_CHARGE_SMASHES, true);
    }

    public static boolean elasmoMotherCharges() {
        return get(ELASMO_MOTHER_CHARGES, true);
    }

    public static boolean elasmoHornDuels() {
        return get(ELASMO_HORN_DUELS, true);
    }

    public static boolean elasmoSnowDigging() {
        return get(ELASMO_SNOW_DIGGING, true);
    }

    public static boolean elasmoColdAdapted() {
        return get(ELASMO_COLD_ADAPTED, true);
    }

    public static boolean elasmoOverheats() {
        return get(ELASMO_OVERHEATS, true);
    }

    public static boolean elasmoTaming() {
        return get(ELASMO_TAMING, true);
    }

    public static boolean elasmoRiding() {
        return get(ELASMO_RIDING, true);
    }

    public static boolean elasmoChargeKnock() {
        return get(ELASMO_CHARGE_KNOCK, true);
    }

    public static double elasmoMaxHealth() {
        return getD(ELASMO_MAX_HEALTH, 120.0D);
    }

    public static double elasmoAttackDamage() {
        return getD(ELASMO_ATTACK_DAMAGE, 12.0D);
    }

    public static double elasmoArmor() {
        return getD(ELASMO_ARMOR, 6.0D);
    }

    // ---- [arsinoitherium]

    public static boolean arsinoTerritorial() {
        return get(ARSINO_TERRITORIAL, true);
    }

    public static double arsinoWarnRadius() {
        return getD(ARSINO_WARN_RADIUS, 9.0D);
    }

    public static boolean arsinoNaturalBreeding() {
        return get(ARSINO_NATURAL_BREEDING, true);
    }

    public static boolean arsinoHornContests() {
        return get(ARSINO_HORN_CONTESTS, true);
    }

    public static boolean arsinoBellow() {
        return get(ARSINO_BELLOW, true);
    }

    public static double arsinoBellowRadius() {
        return getD(ARSINO_BELLOW_RADIUS, 64.0D);
    }

    public static boolean arsinoFootDrum() {
        return get(ARSINO_FOOT_DRUM, true);
    }

    public static boolean arsinoShove() {
        return get(ARSINO_SHOVE, true);
    }

    public static boolean arsinoWading() {
        return get(ARSINO_WADING, true);
    }

    public static boolean arsinoWaterRefuge() {
        return get(ARSINO_WATER_REFUGE, true);
    }

    public static double arsinoMaxHealth() {
        return getD(ARSINO_MAX_HEALTH, 90.0D);
    }

    public static double arsinoAttackDamage() {
        return getD(ARSINO_ATTACK_DAMAGE, 8.0D);
    }

    public static double arsinoArmor() {
        return getD(ARSINO_ARMOR, 6.0D);
    }

    // ---- [megatherium]

    public static boolean megaTerritorial() {
        return get(MEGA_TERRITORIAL, true);
    }

    public static double megaWarnRadius() {
        return getD(MEGA_WARN_RADIUS, 9.0D);
    }

    public static boolean megaNaturalBreeding() {
        return get(MEGA_NATURAL_BREEDING, true);
    }

    public static boolean megaRearingDisplay() {
        return get(MEGA_REARING_DISPLAY, true);
    }

    public static boolean megaClawsBleed() {
        return get(MEGA_CLAWS_BLEED, true);
    }

    public static boolean megaClawStab() {
        return get(MEGA_CLAW_STAB, true);
    }

    public static boolean megaOssicleHide() {
        return get(MEGA_OSSICLE_HIDE, true);
    }

    public static boolean megaKillThief() {
        return get(MEGA_KILL_THIEF, true);
    }

    public static boolean megaInsectHater() {
        return get(MEGA_INSECT_HATER, true);
    }

    public static boolean megaBranchPulling() {
        return get(MEGA_BRANCH_PULLING, true);
    }

    public static double megaMaxHealth() {
        return getD(MEGA_MAX_HEALTH, 180.0D);
    }

    public static double megaAttackDamage() {
        return getD(MEGA_ATTACK_DAMAGE, 15.0D);
    }

    public static double megaArmor() {
        return getD(MEGA_ARMOR, 10.0D);
    }

    // ---- [alvarezsaurus]

    public static boolean alvaNaturalBreeding() {
        return get(ALVA_NATURAL_BREEDING, true);
    }

    public static boolean alvaDigging() {
        return get(ALVA_DIGGING, true);
    }

    public static boolean alvaSilverfishDigging() {
        return get(ALVA_SILVERFISH_DIGGING, true);
    }

    public static boolean alvaNocturnal() {
        return get(ALVA_NOCTURNAL, true);
    }

    public static boolean alvaKeenEars() {
        return get(ALVA_KEEN_EARS, true);
    }

    public static boolean alvaFlockAlarm() {
        return get(ALVA_FLOCK_ALARM, true);
    }

    public static boolean alvaFightsBack() {
        return get(ALVA_FIGHTS_BACK, true);
    }

    public static double alvaMaxHealth() {
        return getD(ALVA_MAX_HEALTH, 8.0D);
    }

    public static double alvaAttackDamage() {
        return getD(ALVA_ATTACK_DAMAGE, 1.5D);
    }

    public static double alvaArmor() {
        return getD(ALVA_ARMOR, 0.0D);
    }

    // ---- [coelurus]

    public static boolean coelAttackPlayers() {
        return get(COEL_ATTACK_PLAYERS, true);
    }

    public static boolean coelAttackVillagers() {
        return get(COEL_ATTACK_VILLAGERS, false);
    }

    public static boolean coelNaturalBreeding() {
        return get(COEL_NATURAL_BREEDING, true);
    }

    public static boolean coelDartEscape() {
        return get(COEL_DART_ESCAPE, true);
    }

    public static boolean coelSnatch() {
        return get(COEL_SNATCH, true);
    }

    public static boolean coelScavenging() {
        return get(COEL_SCAVENGING, true);
    }

    public static boolean coelForaging() {
        return get(COEL_FORAGING, true);
    }

    public static double coelMaxHealth() {
        return getD(COEL_MAX_HEALTH, 14.0D);
    }

    public static double coelAttackDamage() {
        return getD(COEL_ATTACK_DAMAGE, 3.0D);
    }

    public static double coelArmor() {
        return getD(COEL_ARMOR, 0.0D);
    }

    // ---- [troodon]

    public static boolean troodonAttackPlayers() {
        return get(TROODON_ATTACK_PLAYERS, true);
    }

    public static boolean troodonNaturalBreeding() {
        return get(TROODON_NATURAL_BREEDING, true);
    }

    public static boolean troodonTaming() {
        return get(TROODON_TAMING, true);
    }

    public static boolean troodonNocturnal() {
        return get(TROODON_NOCTURNAL, true);
    }

    public static boolean troodonVenom() {
        return get(TROODON_VENOM, true);
    }

    public static int troodonParalysisTicks() {
        try {
            return TROODON_PARALYSIS_TICKS.get();
        } catch (IllegalStateException e) {
            return 50;
        }
    }

    public static boolean troodonHitAndRun() {
        return get(TROODON_HIT_AND_RUN, true);
    }

    public static boolean troodonLightShy() {
        return get(TROODON_LIGHT_SHY, true);
    }

    public static boolean troodonBrooding() {
        return get(TROODON_BROODING, true);
    }

    public static boolean troodonNightWatcher() {
        return get(TROODON_NIGHT_WATCHER, true);
    }

    public static double troodonMaxHealth() {
        return getD(TROODON_MAX_HEALTH, 16.0D);
    }

    public static double troodonAttackDamage() {
        return getD(TROODON_ATTACK_DAMAGE, 3.0D);
    }

    public static double troodonArmor() {
        return getD(TROODON_ARMOR, 0.0D);
    }

    // ---- [othnielia]

    public static boolean othnNaturalBreeding() {
        return get(OTHN_NATURAL_BREEDING, true);
    }

    public static boolean othnTaming() {
        return get(OTHN_TAMING, true);
    }

    public static boolean othnZigzag() {
        return get(OTHN_ZIGZAG, true);
    }

    public static boolean othnGiantFollower() {
        return get(OTHN_GIANT_FOLLOWER, true);
    }

    public static boolean othnFootDodge() {
        return get(OTHN_FOOT_DODGE, true);
    }

    public static boolean othnSentinel() {
        return get(OTHN_SENTINEL, true);
    }

    public static boolean othnLookout() {
        return get(OTHN_LOOKOUT, true);
    }

    public static boolean othnRallyGiants() {
        return get(OTHN_RALLY_GIANTS, true);
    }

    public static boolean othnNightWatch() {
        return get(OTHN_NIGHT_WATCH, true);
    }

    public static double othnMaxHealth() {
        return getD(OTHN_MAX_HEALTH, 8.0D);
    }

    public static double othnAttackDamage() {
        return getD(OTHN_ATTACK_DAMAGE, 1.0D);
    }

    public static double othnArmor() {
        return getD(OTHN_ARMOR, 0.0D);
    }

    // ---- [raphus_rex]

    public static boolean raphusAttackPlayers() {
        return get(RAPHUS_ATTACK_PLAYERS, true);
    }

    public static boolean raphusAttackVillagers() {
        return get(RAPHUS_ATTACK_VILLAGERS, true);
    }

    public static boolean raphusNaturalBreeding() {
        return get(RAPHUS_NATURAL_BREEDING, true);
    }

    public static boolean raphusBeakCrush() {
        return get(RAPHUS_BEAK_CRUSH, true);
    }

    public static boolean raphusHookToss() {
        return get(RAPHUS_HOOK_TOSS, true);
    }

    public static boolean raphusFeatherDisplay() {
        return get(RAPHUS_FEATHER_DISPLAY, true);
    }

    public static boolean raphusClumsyCharge() {
        return get(RAPHUS_CLUMSY_CHARGE, true);
    }

    public static boolean raphusFruitLure() {
        return get(RAPHUS_FRUIT_LURE, true);
    }

    public static double raphusMaxHealth() {
        return getD(RAPHUS_MAX_HEALTH, 150.0D);
    }

    public static double raphusAttackDamage() {
        return getD(RAPHUS_ATTACK_DAMAGE, 15.0D);
    }

    public static double raphusArmor() {
        return getD(RAPHUS_ARMOR, 5.0D);
    }

    public static boolean vrexAttackPlayers() {
        return get(VREX_ATTACK_PLAYERS, true);
    }

    public static boolean vrexAttackVillagers() {
        return get(VREX_ATTACK_VILLAGERS, true);
    }

    public static boolean vrexNaturalBreeding() {
        return get(VREX_NATURAL_BREEDING, true);
    }

    public static boolean vrexLurking() {
        return get(VREX_LURKING, true);
    }

    public static boolean vrexJawGrab() {
        return get(VREX_JAW_GRAB, true);
    }

    public static boolean vrexScentTracking() {
        return get(VREX_SCENT_TRACKING, true);
    }

    public static double vrexMaxHealth() {
        return getD(VREX_MAX_HEALTH, 170.0D);
    }

    public static double vrexAttackDamage() {
        return getD(VREX_ATTACK_DAMAGE, 17.0D);
    }

    public static double vrexArmor() {
        return getD(VREX_ARMOR, 9.0D);
    }

    public static boolean indoAttackPlayers() {
        return get(INDO_ATTACK_PLAYERS, true);
    }

    public static boolean indoAttackVillagers() {
        return get(INDO_ATTACK_VILLAGERS, true);
    }

    public static boolean indoNaturalBreeding() {
        return get(INDO_NATURAL_BREEDING, false);
    }

    public static boolean indoOpensDoors() {
        return get(INDO_OPENS_DOORS, true);
    }

    public static boolean indoTricks() {
        return get(INDO_TRICKS, true);
    }

    public static boolean indoFeignDeath() {
        return get(INDO_FEIGN_DEATH, true);
    }

    public static boolean indoLaserTargeting() {
        return get(INDO_LASER, true);
    }

    public static boolean indoPreventSleep() {
        return get(INDO_NO_SLEEP, true);
    }

    public static double indoMaxHealth() {
        return getD(INDO_MAX_HEALTH, 90.0D);
    }

    public static double indoAttackDamage() {
        return getD(INDO_ATTACK_DAMAGE, 12.0D);
    }

    public static double indoArmor() {
        return getD(INDO_ARMOR, 4.0D);
    }

    public static boolean diloAttackPlayers() {
        return get(DILO_ATTACK_PLAYERS, true);
    }

    public static boolean diloAttackVillagers() {
        return get(DILO_ATTACK_VILLAGERS, true);
    }

    public static boolean diloNaturalBreeding() {
        return get(DILO_NATURAL_BREEDING, true);
    }

    public static boolean diloSpit() {
        return get(DILO_SPIT, true);
    }

    public static boolean diloPackCalls() {
        return get(DILO_PACK_CALLS, true);
    }

    public static double diloMaxHealth() {
        return getD(DILO_MAX_HEALTH, 40.0D);
    }

    public static double diloAttackDamage() {
        return getD(DILO_ATTACK_DAMAGE, 6.0D);
    }

    public static double diloArmor() {
        return getD(DILO_ARMOR, 2.0D);
    }

    public static boolean raptorAttackPlayers() {
        return get(RAPTOR_ATTACK_PLAYERS, true);
    }

    public static boolean raptorAttackVillagers() {
        return get(RAPTOR_ATTACK_VILLAGERS, true);
    }

    public static boolean raptorNaturalBreeding() {
        return get(RAPTOR_NATURAL_BREEDING, true);
    }

    public static boolean raptorPackCalls() {
        return get(RAPTOR_PACK_CALLS, true);
    }

    public static boolean raptorOpensDoors() {
        return get(RAPTOR_OPENS_DOORS, true);
    }

    public static double raptorMaxHealth() {
        return getD(RAPTOR_MAX_HEALTH, 30.0D);
    }

    public static double raptorAttackDamage() {
        return getD(RAPTOR_ATTACK_DAMAGE, 5.0D);
    }

    public static double raptorArmor() {
        return getD(RAPTOR_ARMOR, 2.0D);
    }

    public static boolean baryAttackPlayers() {
        return get(BARY_ATTACK_PLAYERS, true);
    }

    public static boolean baryAttackVillagers() {
        return get(BARY_ATTACK_VILLAGERS, true);
    }

    public static boolean baryNaturalBreeding() {
        return get(BARY_NATURAL_BREEDING, true);
    }

    public static boolean baryFishing() {
        return get(BARY_FISHING, true);
    }

    public static boolean barySiblingPack() {
        return get(BARY_SIBLING_PACK, true);
    }

    public static double baryMaxHealth() {
        return getD(BARY_MAX_HEALTH, 90.0D);
    }

    public static double baryAttackDamage() {
        return getD(BARY_ATTACK_DAMAGE, 11.0D);
    }

    public static double baryArmor() {
        return getD(BARY_ARMOR, 6.0D);
    }

    public static boolean gigaAttackPlayers() {
        return get(GIGA_ATTACK_PLAYERS, true);
    }

    public static boolean gigaAttackVillagers() {
        return get(GIGA_ATTACK_VILLAGERS, true);
    }

    public static boolean gigaNaturalBreeding() {
        return get(GIGA_NATURAL_BREEDING, true);
    }

    public static boolean gigaTerritorial() {
        return get(GIGA_TERRITORIAL, true);
    }

    public static boolean gigaRivalry() {
        return get(GIGA_RIVALRY, true);
    }

    public static boolean gigaLaceration() {
        return get(GIGA_LACERATION, true);
    }

    public static boolean gigaScentTracking() {
        return get(GIGA_SCENT_TRACKING, true);
    }

    public static boolean gigaStompShockwave() {
        return get(GIGA_STOMP_SHOCKWAVE, true);
    }

    public static boolean gigaFlareDistraction() {
        return get(GIGA_FLARE_DISTRACTION, true);
    }

    public static double gigaMaxHealth() {
        return getD(GIGA_MAX_HEALTH, 165.0D);
    }

    public static double gigaAttackDamage() {
        return getD(GIGA_ATTACK_DAMAGE, 15.0D);
    }

    public static double gigaArmor() {
        return getD(GIGA_ARMOR, 6.0D);
    }

    public static boolean spinoAttackPlayers() {
        return get(SPINO_ATTACK_PLAYERS, true);
    }

    public static boolean spinoAttackVillagers() {
        return get(SPINO_ATTACK_VILLAGERS, true);
    }

    public static boolean spinoNaturalBreeding() {
        return get(SPINO_NATURAL_BREEDING, true);
    }

    public static boolean spinoRexRivalry() {
        return get(SPINO_REX_RIVALRY, true);
    }

    public static boolean spinoWaterAmbush() {
        return get(SPINO_WATER_AMBUSH, true);
    }

    public static boolean spinoFishing() {
        return get(SPINO_FISHING, true);
    }

    public static double spinoMaxHealth() {
        return getD(SPINO_MAX_HEALTH, 150.0D);
    }

    public static double spinoAttackDamage() {
        return getD(SPINO_ATTACK_DAMAGE, 15.0D);
    }

    public static double spinoArmor() {
        return getD(SPINO_ARMOR, 6.0D);
    }

    public static boolean carnoAttackPlayers() {
        return get(CARNO_ATTACK_PLAYERS, true);
    }

    public static boolean carnoAttackVillagers() {
        return get(CARNO_ATTACK_VILLAGERS, true);
    }

    public static boolean carnoNaturalBreeding() {
        return get(CARNO_NATURAL_BREEDING, true);
    }

    public static boolean carnoCamouflage() {
        return get(CARNO_CAMOUFLAGE, true);
    }

    public static boolean carnoPairHunting() {
        return get(CARNO_PAIR_HUNTING, true);
    }

    public static double carnoMaxHealth() {
        return getD(CARNO_MAX_HEALTH, 90.0D);
    }

    public static double carnoAttackDamage() {
        return getD(CARNO_ATTACK_DAMAGE, 11.0D);
    }

    public static double carnoArmor() {
        return getD(CARNO_ARMOR, 5.0D);
    }

    // ---- [rugops]

    public static boolean rugopsAttackPlayers() {
        return get(RUGOPS_ATTACK_PLAYERS, true);
    }

    public static boolean rugopsAttackVillagers() {
        return get(RUGOPS_ATTACK_VILLAGERS, true);
    }

    public static boolean rugopsNaturalBreeding() {
        return get(RUGOPS_NATURAL_BREEDING, true);
    }

    public static boolean rugopsScavenging() {
        return get(RUGOPS_SCAVENGING, true);
    }

    public static boolean rugopsKillStealing() {
        return get(RUGOPS_KILL_STEALING, true);
    }

    public static boolean rugopsFaceDisplay() {
        return get(RUGOPS_FACE_DISPLAY, true);
    }

    public static boolean rugopsOpportunist() {
        return get(RUGOPS_OPPORTUNIST, true);
    }

    public static double rugopsMaxHealth() {
        return getD(RUGOPS_MAX_HEALTH, 55.0D);
    }

    public static double rugopsAttackDamage() {
        return getD(RUGOPS_ATTACK_DAMAGE, 7.0D);
    }

    public static double rugopsArmor() {
        return getD(RUGOPS_ARMOR, 4.0D);
    }

    public static boolean alloAttackPlayers() {
        return get(ALLO_ATTACK_PLAYERS, true);
    }

    public static boolean alloAttackVillagers() {
        return get(ALLO_ATTACK_VILLAGERS, true);
    }

    public static boolean alloNaturalBreeding() {
        return get(ALLO_NATURAL_BREEDING, true);
    }

    public static boolean alloHatchetBite() {
        return get(ALLO_HATCHET_BITE, true);
    }

    public static boolean alloGroupHunting() {
        return get(ALLO_GROUP_HUNTING, true);
    }

    public static boolean alloCampRaids() {
        return get(ALLO_CAMP_RAIDS, true);
    }

    public static boolean alloStampede() {
        return get(ALLO_STAMPEDE, true);
    }

    public static double alloMaxHealth() {
        return getD(ALLO_MAX_HEALTH, 110.0D);
    }

    public static double alloAttackDamage() {
        return getD(ALLO_ATTACK_DAMAGE, 12.0D);
    }

    public static double alloArmor() {
        return getD(ALLO_ARMOR, 5.0D);
    }

    // ---- [metriacanthosaurus]

    public static boolean metriaAttackPlayers() {
        return get(METRIA_ATTACK_PLAYERS, true);
    }

    public static boolean metriaAttackVillagers() {
        return get(METRIA_ATTACK_VILLAGERS, true);
    }

    public static boolean metriaNaturalBreeding() {
        return get(METRIA_NATURAL_BREEDING, true);
    }

    public static boolean metriaRidgeDisplay() {
        return get(METRIA_RIDGE_DISPLAY, true);
    }

    public static boolean metriaTerritorial() {
        return get(METRIA_TERRITORIAL, true);
    }

    public static boolean metriaForestLeap() {
        return get(METRIA_FOREST_LEAP, true);
    }

    public static boolean metriaNightStalker() {
        return get(METRIA_NIGHT_STALKER, true);
    }

    public static double metriaMaxHealth() {
        return getD(METRIA_MAX_HEALTH, 95.0D);
    }

    public static double metriaAttackDamage() {
        return getD(METRIA_ATTACK_DAMAGE, 11.0D);
    }

    public static double metriaArmor() {
        return getD(METRIA_ARMOR, 4.0D);
    }

    public static boolean ceratoAttackPlayers() {
        return get(CERATO_ATTACK_PLAYERS, true);
    }

    public static boolean ceratoAttackVillagers() {
        return get(CERATO_ATTACK_VILLAGERS, true);
    }

    public static boolean ceratoNaturalBreeding() {
        return get(CERATO_NATURAL_BREEDING, true);
    }

    public static boolean ceratoWaterAmbush() {
        return get(CERATO_WATER_AMBUSH, true);
    }

    public static boolean ceratoFishing() {
        return get(CERATO_FISHING, true);
    }

    public static boolean ceratoBladeTeeth() {
        return get(CERATO_BLADE_TEETH, true);
    }

    public static boolean ceratoOsteoderms() {
        return get(CERATO_OSTEODERMS, true);
    }

    public static boolean ceratoRivalry() {
        return get(CERATO_RIVALRY, true);
    }

    public static boolean ceratoFearsSpinosaurus() {
        return get(CERATO_FEARS_SPINOSAURUS, true);
    }

    public static boolean ceratoFearsLava() {
        return get(CERATO_FEARS_LAVA, true);
    }

    public static boolean ceratoStampede() {
        return get(CERATO_STAMPEDE, true);
    }

    public static boolean ceratoCalmWhenFed() {
        return get(CERATO_CALM_WHEN_FED, true);
    }

    public static double ceratoMaxHealth() {
        return getD(CERATO_MAX_HEALTH, 85.0D);
    }

    public static double ceratoAttackDamage() {
        return getD(CERATO_ATTACK_DAMAGE, 10.0D);
    }

    public static double ceratoArmor() {
        return getD(CERATO_ARMOR, 6.0D);
    }

    public static boolean herreraAttackPlayers() {
        return get(HERRERA_ATTACK_PLAYERS, true);
    }

    public static boolean herreraAttackVillagers() {
        return get(HERRERA_ATTACK_VILLAGERS, true);
    }

    public static boolean herreraNaturalBreeding() {
        return get(HERRERA_NATURAL_BREEDING, true);
    }

    public static boolean herreraPounce() {
        return get(HERRERA_POUNCE, true);
    }

    public static boolean herreraJawGrip() {
        return get(HERRERA_JAW_GRIP, true);
    }

    public static boolean herreraHandClaws() {
        return get(HERRERA_HAND_CLAWS, true);
    }

    public static boolean herreraCoverAmbush() {
        return get(HERRERA_COVER_AMBUSH, true);
    }

    public static boolean herreraNightHunter() {
        return get(HERRERA_NIGHT_HUNTER, true);
    }

    public static boolean herreraSolitary() {
        return get(HERRERA_SOLITARY, true);
    }

    public static double herreraMaxHealth() {
        return getD(HERRERA_MAX_HEALTH, 50.0D);
    }

    public static double herreraAttackDamage() {
        return getD(HERRERA_ATTACK_DAMAGE, 7.0D);
    }

    public static double herreraArmor() {
        return getD(HERRERA_ARMOR, 3.0D);
    }

    public static boolean majungaAttackPlayers() {
        return get(MAJUNGA_ATTACK_PLAYERS, true);
    }

    public static boolean majungaAttackVillagers() {
        return get(MAJUNGA_ATTACK_VILLAGERS, true);
    }

    public static boolean majungaNaturalBreeding() {
        return get(MAJUNGA_NATURAL_BREEDING, true);
    }

    public static boolean majungaBiteAndHold() {
        return get(MAJUNGA_BITE_AND_HOLD, true);
    }

    public static boolean majungaCannibalism() {
        return get(MAJUNGA_CANNIBALISM, true);
    }

    public static boolean majungaHornDisplay() {
        return get(MAJUNGA_HORN_DISPLAY, true);
    }

    public static boolean majungaCoverAmbush() {
        return get(MAJUNGA_COVER_AMBUSH, true);
    }

    public static boolean majungaSauropodHunter() {
        return get(MAJUNGA_SAUROPOD_HUNTER, true);
    }

    public static double majungaMaxHealth() {
        return getD(MAJUNGA_MAX_HEALTH, 85.0D);
    }

    public static double majungaAttackDamage() {
        return getD(MAJUNGA_ATTACK_DAMAGE, 10.0D);
    }

    public static double majungaArmor() {
        return getD(MAJUNGA_ARMOR, 5.0D);
    }

    public static boolean smiloAttackPlayers() {
        return get(SMILO_ATTACK_PLAYERS, true);
    }

    public static boolean smiloAttackVillagers() {
        return get(SMILO_ATTACK_VILLAGERS, true);
    }

    public static boolean smiloNaturalBreeding() {
        return get(SMILO_NATURAL_BREEDING, true);
    }

    public static boolean smiloPounce() {
        return get(SMILO_POUNCE, true);
    }

    public static boolean smiloPinAndStab() {
        return get(SMILO_PIN_AND_STAB, true);
    }

    public static boolean smiloSabreBleeding() {
        return get(SMILO_SABRE_BLEEDING, true);
    }

    public static boolean smiloBrokenSabres() {
        return get(SMILO_BROKEN_SABRES, true);
    }

    public static boolean smiloCoverAmbush() {
        return get(SMILO_COVER_AMBUSH, true);
    }

    public static boolean smiloPrides() {
        return get(SMILO_PRIDES, true);
    }

    public static boolean smiloPrideHunting() {
        return get(SMILO_PRIDE_HUNTING, true);
    }

    public static boolean smiloPrideCare() {
        return get(SMILO_PRIDE_CARE, true);
    }

    public static boolean smiloColdAdapted() {
        return get(SMILO_COLD_ADAPTED, true);
    }

    public static double smiloMaxHealth() {
        return getD(SMILO_MAX_HEALTH, 55.0D);
    }

    public static double smiloAttackDamage() {
        return getD(SMILO_ATTACK_DAMAGE, 8.0D);
    }

    public static double smiloArmor() {
        return getD(SMILO_ARMOR, 2.0D);
    }

    public static boolean suchoAttackPlayers() {
        return get(SUCHO_ATTACK_PLAYERS, true);
    }

    public static boolean suchoAttackVillagers() {
        return get(SUCHO_ATTACK_VILLAGERS, true);
    }

    public static boolean suchoNaturalBreeding() {
        return get(SUCHO_NATURAL_BREEDING, true);
    }

    public static boolean suchoFishing() {
        return get(SUCHO_FISHING, true);
    }

    public static boolean suchoWaterSnap() {
        return get(SUCHO_WATER_SNAP, true);
    }

    public static boolean suchoThumbClaws() {
        return get(SUCHO_THUMB_CLAWS, true);
    }

    public static boolean suchoGivesWay() {
        return get(SUCHO_GIVES_WAY, true);
    }

    public static double suchoMaxHealth() {
        return getD(SUCHO_MAX_HEALTH, 110.0D);
    }

    public static double suchoAttackDamage() {
        return getD(SUCHO_ATTACK_DAMAGE, 12.0D);
    }

    public static double suchoArmor() {
        return getD(SUCHO_ARMOR, 5.0D);
    }

    public static boolean pteroAttackPlayers() {
        return get(PTERO_ATTACK_PLAYERS, true);
    }

    public static boolean pteroSnatch() {
        return get(PTERO_SNATCH, true);
    }

    public static boolean pteroSnatchPlayers() {
        return get(PTERO_SNATCH_PLAYERS, true);
    }

    public static boolean pteroNaturalBreeding() {
        return get(PTERO_NATURAL_BREEDING, true);
    }

    public static boolean pteroTaming() {
        return get(PTERO_TAMING, true);
    }

    public static boolean pteroRiding() {
        return get(PTERO_RIDING, true);
    }

    public static boolean pteroSafeDismount() {
        return get(PTERO_SAFE_DISMOUNT, true);
    }

    public static boolean pteroFishing() {
        return get(PTERO_FISHING, true);
    }

    public static double pteroStamina() {
        return getD(PTERO_STAMINA, 1.0D);
    }

    public static double pteroMaxHealth() {
        return getD(PTERO_MAX_HEALTH, 40.0D);
    }

    public static double pteroAttackDamage() {
        return getD(PTERO_ATTACK_DAMAGE, 6.0D);
    }

    public static double pteroArmor() {
        return getD(PTERO_ARMOR, 1.0D);
    }

    public static boolean quetzAttackAircraft() {
        return get(QUETZ_ATTACK_AIRCRAFT, true);
    }

    public static boolean quetzBreakElytra() {
        return get(QUETZ_BREAK_ELYTRA, true);
    }

    public static boolean quetzAttackPlayers() {
        return get(QUETZ_ATTACK_PLAYERS, true);
    }

    public static boolean quetzSwallowWhole() {
        return get(QUETZ_SWALLOW_WHOLE, true);
    }

    public static boolean quetzDisplays() {
        return get(QUETZ_DISPLAYS, true);
    }

    public static boolean quetzSnatch() {
        return get(QUETZ_SNATCH, true);
    }

    public static boolean quetzSnatchPlayers() {
        return get(QUETZ_SNATCH_PLAYERS, true);
    }

    public static boolean quetzNaturalBreeding() {
        return get(QUETZ_NATURAL_BREEDING, true);
    }

    public static double quetzSoaringRange() {
        return getD(QUETZ_SOARING_RANGE, 128.0D);
    }

    public static double quetzMaxHealth() {
        return getD(QUETZ_MAX_HEALTH, 80.0D);
    }

    public static double quetzAttackDamage() {
        return getD(QUETZ_ATTACK_DAMAGE, 12.0D);
    }

    public static double quetzArmor() {
        return getD(QUETZ_ARMOR, 2.0D);
    }

    public static boolean dimorphAttackPlayers() {
        return get(DIMORPH_ATTACK_PLAYERS, true);
    }

    public static boolean dimorphFlockMobbing() {
        return get(DIMORPH_FLOCK_MOBBING, true);
    }

    public static boolean dimorphTackle() {
        return get(DIMORPH_TACKLE, true);
    }

    public static boolean dimorphFlight() {
        return get(DIMORPH_FLIGHT, true);
    }

    public static boolean dimorphClimbing() {
        return get(DIMORPH_CLIMBING, true);
    }

    public static boolean dimorphFishing() {
        return get(DIMORPH_FISHING, true);
    }

    public static boolean dimorphSnatch() {
        return get(DIMORPH_SNATCH, true);
    }

    public static double dimorphStaminaCost() {
        return getD(DIMORPH_STAMINA_COST, 1.0D);
    }

    public static boolean dimorphNaturalBreeding() {
        return get(DIMORPH_NATURAL_BREEDING, true);
    }

    public static double dimorphMaxHealth() {
        return getD(DIMORPH_MAX_HEALTH, 8.0D);
    }

    public static double dimorphAttackDamage() {
        return getD(DIMORPH_ATTACK_DAMAGE, 3.0D);
    }

    public static double dimorphArmor() {
        return getD(DIMORPH_ARMOR, 0.0D);
    }

    // ---- [ludodactylus]

    public static boolean ludoNestDefence() {
        return get(LUDO_NEST_DEFENCE, true);
    }

    public static boolean ludoColonyMobbing() {
        return get(LUDO_COLONY_MOBBING, true);
    }

    public static boolean ludoFlight() {
        return get(LUDO_FLIGHT, true);
    }

    public static boolean ludoFishing() {
        return get(LUDO_FISHING, true);
    }

    public static boolean ludoSnatch() {
        return get(LUDO_SNATCH, true);
    }

    public static boolean ludoCrestDisplay() {
        return get(LUDO_CREST_DISPLAY, true);
    }

    public static boolean ludoLeafCough() {
        return get(LUDO_LEAF_COUGH, true);
    }

    public static boolean ludoNaturalBreeding() {
        return get(LUDO_NATURAL_BREEDING, true);
    }

    public static double ludoMaxHealth() {
        return getD(LUDO_MAX_HEALTH, 24.0D);
    }

    public static double ludoAttackDamage() {
        return getD(LUDO_ATTACK_DAMAGE, 4.0D);
    }

    public static double ludoArmor() {
        return getD(LUDO_ARMOR, 0.0D);
    }

    public static boolean cearaAttackPlayers() {
        return get(CEARA_ATTACK_PLAYERS, true);
    }

    public static boolean cearaColonyMobbing() {
        return get(CEARA_COLONY_MOBBING, true);
    }

    public static boolean cearaFlight() {
        return get(CEARA_FLIGHT, true);
    }

    public static boolean cearaFishing() {
        return get(CEARA_FISHING, true);
    }

    public static boolean cearaSnatch() {
        return get(CEARA_SNATCH, true);
    }

    public static double cearaStaminaCost() {
        return getD(CEARA_STAMINA_COST, 1.0D);
    }

    public static boolean cearaNaturalBreeding() {
        return get(CEARA_NATURAL_BREEDING, true);
    }

    public static double cearaMaxHealth() {
        return getD(CEARA_MAX_HEALTH, 22.0D);
    }

    public static double cearaAttackDamage() {
        return getD(CEARA_ATTACK_DAMAGE, 5.0D);
    }

    public static double cearaArmor() {
        return getD(CEARA_ARMOR, 0.0D);
    }

    public static boolean trikeTerritorial() {
        return get(TRIKE_TERRITORIAL, true);
    }

    public static double trikeWarnRadius() {
        return getD(TRIKE_WARN_RADIUS, 12.0D);
    }

    public static boolean trikeNaturalBreeding() {
        return get(TRIKE_NATURAL_BREEDING, true);
    }

    public static boolean trikeSickness() {
        return get(TRIKE_SICKNESS, true);
    }

    public static double trikeMaxHealth() {
        return getD(TRIKE_MAX_HEALTH, 130.0D);
    }

    public static double trikeAttackDamage() {
        return getD(TRIKE_ATTACK_DAMAGE, 12.0D);
    }

    public static double trikeArmor() {
        return getD(TRIKE_ARMOR, 10.0D);
    }

    public static boolean galliStampede() {
        return get(GALLI_STAMPEDE, true);
    }

    public static boolean galliTrample() {
        return get(GALLI_TRAMPLE, true);
    }

    public static double galliTrampleDamage() {
        return getD(GALLI_TRAMPLE_DAMAGE, 2.0D);
    }

    public static boolean galliPaceRiders() {
        return get(GALLI_PACE_RIDERS, true);
    }

    public static boolean galliNaturalBreeding() {
        return get(GALLI_NATURAL_BREEDING, true);
    }

    public static double galliMaxHealth() {
        return getD(GALLI_MAX_HEALTH, 30.0D);
    }

    public static double galliAttackDamage() {
        return getD(GALLI_ATTACK_DAMAGE, 5.0D);
    }

    public static double galliArmor() {
        return getD(GALLI_ARMOR, 1.0D);
    }

    // ---- [kairuku]

    public static boolean kairuNaturalBreeding() {
        return get(KAIRU_NATURAL_BREEDING, true);
    }

    public static boolean kairuSwimming() {
        return get(KAIRU_SWIMMING, true);
    }

    public static boolean kairuPorpoising() {
        return get(KAIRU_PORPOISING, true);
    }

    public static boolean kairuSliding() {
        return get(KAIRU_SLIDING, true);
    }

    public static boolean kairuFishing() {
        return get(KAIRU_FISHING, true);
    }

    public static boolean kairuColony() {
        return get(KAIRU_COLONY, true);
    }

    public static boolean kairuBrooding() {
        return get(KAIRU_BROODING, true);
    }

    public static boolean kairuWarmth() {
        return get(KAIRU_WARMTH, true);
    }

    public static double kairuMaxHealth() {
        return getD(KAIRU_MAX_HEALTH, 20.0D);
    }

    public static double kairuAttackDamage() {
        return getD(KAIRU_ATTACK_DAMAGE, 3.0D);
    }

    public static double kairuArmor() {
        return getD(KAIRU_ARMOR, 2.0D);
    }

    // ---- [ornithomimus]
    public static boolean orniNaturalBreeding() {
        return get(ORNI_NATURAL_BREEDING, true);
    }

    public static boolean orniSwerve() {
        return get(ORNI_SWERVE, true);
    }

    public static boolean orniWingDisplay() {
        return get(ORNI_WING_DISPLAY, true);
    }

    public static boolean orniCorneredKick() {
        return get(ORNI_CORNERED_KICK, true);
    }

    public static boolean orniForaging() {
        return get(ORNI_FORAGING, true);
    }

    public static double orniMaxHealth() {
        return getD(ORNI_MAX_HEALTH, 22.0D);
    }

    public static double orniAttackDamage() {
        return getD(ORNI_ATTACK_DAMAGE, 4.0D);
    }

    public static double orniArmor() {
        return getD(ORNI_ARMOR, 0.0D);
    }

    public static boolean pachyTerritorial() {
        return get(PACHY_TERRITORIAL, true);
    }

    public static double pachyWarnRadius() {
        return getD(PACHY_WARN_RADIUS, 10.0D);
    }

    public static double pachyRamKnockback() {
        return getD(PACHY_RAM_KNOCKBACK, 4.5D);
    }

    public static boolean pachyRamVehicles() {
        return get(PACHY_RAM_VEHICLES, true);
    }

    public static boolean pachyRamWalls() {
        return get(PACHY_RAM_WALLS, true);
    }

    public static boolean pachyContests() {
        return get(PACHY_CONTESTS, true);
    }

    public static double pachyDomeProtection() {
        return getD(PACHY_DOME_PROTECTION, 0.35D);
    }

    public static boolean pachyNaturalBreeding() {
        return get(PACHY_NATURAL_BREEDING, true);
    }

    public static double pachyMaxHealth() {
        return getD(PACHY_MAX_HEALTH, 60.0D);
    }

    public static double pachyAttackDamage() {
        return getD(PACHY_ATTACK_DAMAGE, 8.0D);
    }

    public static double pachyArmor() {
        return getD(PACHY_ARMOR, 4.0D);
    }

    public static boolean pachyBarrierRam() {
        return get(PACHY_BARRIER_RAM, true);
    }

    public static int pachyGrudgeSeconds() {
        try {
            return PACHY_GRUDGE_SECONDS.get();
        } catch (IllegalStateException e) {
            return 120;
        }
    }

    public static boolean pachyTauntByProjectiles() {
        return get(PACHY_TAUNT_BY_PROJECTILES, true);
    }

    public static boolean pachyHearsNoises() {
        return get(PACHY_HEARS_NOISES, true);
    }

    public static int pachyNoiseRange() {
        try {
            return PACHY_NOISE_RANGE.get();
        } catch (IllegalStateException e) {
            return 16;
        }
    }

    /** Ticks between two calls at a noise (config {@code noiseCallCooldownSeconds} x 20). */
    public static int pachyNoiseCallCooldownTicks() {
        try {
            return PACHY_NOISE_CALL_COOLDOWN.get() * 20;
        } catch (IllegalStateException e) {
            return 15 * 20;
        }
    }

    public static boolean pachyRamIronDoors() {
        return get(PACHY_RAM_IRON_DOORS, true);
    }

    public static double pachyBarrierToughness() {
        return getD(PACHY_BARRIER_TOUGHNESS, 1.0D);
    }

    public static boolean pachyBarrierDrops() {
        return get(PACHY_BARRIER_DROPS, true);
    }

    public static int pachyFutileRams() {
        try {
            return PACHY_FUTILE_RAMS.get();
        } catch (IllegalStateException e) {
            return 2;
        }
    }

    public static boolean chileBluff() {
        return get(CHILE_BLUFF, true);
    }

    public static double chileBluffChance() {
        return getD(CHILE_BLUFF_CHANCE, 0.6D);
    }

    public static boolean chileSwipe() {
        return get(CHILE_SWIPE, true);
    }

    public static int chileHerdSize() {
        try {
            return CHILE_HERD_SIZE.get();
        } catch (IllegalStateException e) {
            return 20;
        }
    }

    public static boolean chileNaturalBreeding() {
        return get(CHILE_NATURAL_BREEDING, true);
    }

    public static double chileMaxHealth() {
        return getD(CHILE_MAX_HEALTH, 26.0D);
    }

    public static double chileAttackDamage() {
        return getD(CHILE_ATTACK_DAMAGE, 4.0D);
    }

    public static double chileArmor() {
        return getD(CHILE_ARMOR, 1.0D);
    }

    // ---- [mussaurus]

    public static boolean mussNaturalBreeding() {
        return get(MUSS_NATURAL_BREEDING, true);
    }

    public static int mussHerdSize() {
        try {
            return MUSS_HERD_SIZE.get();
        } catch (IllegalStateException e) {
            return 6;
        }
    }

    public static double mussCrecheRadius() {
        return getD(MUSS_CRECHE_RADIUS, 10.0D);
    }

    public static boolean mussColonyNesting() {
        return get(MUSS_COLONY_NESTING, true);
    }

    public static boolean mussRearingDisplay() {
        return get(MUSS_REARING_DISPLAY, true);
    }

    public static boolean mussThumbClawBleeds() {
        return get(MUSS_THUMB_CLAW_BLEEDS, true);
    }

    public static double mussHatchlingSpeed() {
        return getD(MUSS_HATCHLING_SPEED, 0.5D);
    }

    public static double mussMaxHealth() {
        return getD(MUSS_MAX_HEALTH, 60.0D);
    }

    public static double mussAttackDamage() {
        return getD(MUSS_ATTACK_DAMAGE, 7.0D);
    }

    public static double mussArmor() {
        return getD(MUSS_ARMOR, 2.0D);
    }

    public static boolean theriTerritorial() {
        return get(THERI_TERRITORIAL, true);
    }

    public static double theriWarnRadius() {
        return getD(THERI_WARN_RADIUS, 14.0D);
    }

    public static boolean theriMovementVision() {
        return get(THERI_MOVEMENT_VISION, true);
    }

    public static boolean theriClawsBleed() {
        return get(THERI_CLAWS_BLEED, true);
    }

    public static boolean theriImpale() {
        return get(THERI_IMPALE, true);
    }

    public static boolean theriNaturalBreeding() {
        return get(THERI_NATURAL_BREEDING, true);
    }

    public static double theriMaxHealth() {
        return getD(THERI_MAX_HEALTH, 150.0D);
    }

    public static double theriAttackDamage() {
        return getD(THERI_ATTACK_DAMAGE, 14.0D);
    }

    public static double theriArmor() {
        return getD(THERI_ARMOR, 7.0D);
    }

    public static boolean stegoGuardsCalves() {
        return get(STEGO_GUARDS_CALVES, true);
    }

    public static double stegoWarnRadius() {
        return getD(STEGO_WARN_RADIUS, 8.0D);
    }

    public static boolean stegoNaturalBreeding() {
        return get(STEGO_NATURAL_BREEDING, true);
    }

    public static boolean stegoStartle() {
        return get(STEGO_STARTLE, true);
    }

    public static boolean stegoPlateFlush() {
        return get(STEGO_PLATE_FLUSH, true);
    }

    public static boolean stegoThagomizerBleeds() {
        return get(STEGO_THAGOMIZER_BLEEDS, true);
    }

    public static boolean stegoSickness() {
        return get(STEGO_SICKNESS, true);
    }

    public static double stegoMaxHealth() {
        return getD(STEGO_MAX_HEALTH, 110.0D);
    }

    public static double stegoAttackDamage() {
        return getD(STEGO_ATTACK_DAMAGE, 11.0D);
    }

    public static double stegoArmor() {
        return getD(STEGO_ARMOR, 8.0D);
    }

    public static boolean styracoTerritorial() {
        return get(STYRACO_TERRITORIAL, true);
    }

    public static double styracoWarnRadius() {
        return getD(STYRACO_WARN_RADIUS, 10.0D);
    }

    public static boolean styracoNaturalBreeding() {
        return get(STYRACO_NATURAL_BREEDING, true);
    }

    public static boolean styracoCalfRing() {
        return get(STYRACO_CALF_RING, true);
    }

    public static boolean styracoSpikedFrill() {
        return get(STYRACO_SPIKED_FRILL, true);
    }

    public static double styracoSpikeDamage() {
        return getD(STYRACO_SPIKE_DAMAGE, 3.0D);
    }

    public static boolean styracoGoreBleeds() {
        return get(STYRACO_GORE_BLEEDS, true);
    }

    public static boolean styracoIntimidation() {
        return get(STYRACO_INTIMIDATION, true);
    }

    public static boolean styracoMixedHerds() {
        return get(STYRACO_MIXED_HERDS, true);
    }

    public static double styracoMaxHealth() {
        return getD(STYRACO_MAX_HEALTH, 90.0D);
    }

    public static double styracoAttackDamage() {
        return getD(STYRACO_ATTACK_DAMAGE, 10.0D);
    }

    public static double styracoArmor() {
        return getD(STYRACO_ARMOR, 8.0D);
    }

    public static boolean sinoTerritorial() {
        return get(SINO_TERRITORIAL, true);
    }

    public static double sinoWarnRadius() {
        return getD(SINO_WARN_RADIUS, 8.0D);
    }

    public static boolean sinoNaturalBreeding() {
        return get(SINO_NATURAL_BREEDING, true);
    }

    public static boolean sinoCalfRing() {
        return get(SINO_CALF_RING, true);
    }

    public static boolean sinoFoodCalms() {
        return get(SINO_FOOD_CALMS, true);
    }

    public static boolean sinoCurious() {
        return get(SINO_CURIOUS, true);
    }

    public static boolean sinoBreakFree() {
        return get(SINO_BREAK_FREE, true);
    }

    public static boolean sinoCrownShield() {
        return get(SINO_CROWN_SHIELD, true);
    }

    public static boolean sinoStampede() {
        return get(SINO_STAMPEDE, true);
    }

    public static boolean sinoFearsFire() {
        return get(SINO_FEARS_FIRE, true);
    }

    public static boolean sinoMixedHerds() {
        return get(SINO_MIXED_HERDS, true);
    }

    public static double sinoMaxHealth() {
        return getD(SINO_MAX_HEALTH, 110.0D);
    }

    public static double sinoAttackDamage() {
        return getD(SINO_ATTACK_DAMAGE, 11.0D);
    }

    public static double sinoArmor() {
        return getD(SINO_ARMOR, 8.0D);
    }

    public static boolean ankyNaturalBreeding() {
        return get(ANKY_NATURAL_BREEDING, true);
    }

    public static boolean ankyHunker() {
        return get(ANKY_HUNKER, true);
    }

    public static boolean ankyCanBeFlipped() {
        return get(ANKY_CAN_BE_FLIPPED, true);
    }

    public static boolean ankyClubBreaksBones() {
        return get(ANKY_CLUB_BREAKS_BONES, true);
    }

    public static boolean ankyStampede() {
        return get(ANKY_STAMPEDE, true);
    }

    public static boolean ankyClubContests() {
        return get(ANKY_CLUB_CONTESTS, true);
    }

    public static double ankyMaxHealth() {
        return getD(ANKY_MAX_HEALTH, 120.0D);
    }

    public static double ankyAttackDamage() {
        return getD(ANKY_ATTACK_DAMAGE, 12.0D);
    }

    public static double ankyArmor() {
        return getD(ANKY_ARMOR, 16.0D);
    }

    // ---- [paraceratherium]

    public static boolean paracerNaturalBreeding() {
        return get(PARACER_NATURAL_BREEDING, true);
    }

    public static boolean paracerProtectiveMothers() {
        return get(PARACER_PROTECTIVE_MOTHERS, true);
    }

    public static double paracerWarnRadius() {
        return getD(PARACER_WARN_RADIUS, 12.0D);
    }

    public static boolean paracerCalfShelter() {
        return get(PARACER_CALF_SHELTER, true);
    }

    public static boolean paracerNeckFights() {
        return get(PARACER_NECK_FIGHTS, true);
    }

    public static boolean paracerStompAndKick() {
        return get(PARACER_STOMP, true);
    }

    public static boolean paracerDustBaths() {
        return get(PARACER_DUST_BATHS, true);
    }

    public static boolean paracerDroughtHardy() {
        return get(PARACER_DROUGHT_HARDY, true);
    }

    public static boolean paracerTaming() {
        return get(PARACER_TAMING, true);
    }

    public static boolean paracerRiding() {
        return get(PARACER_RIDING, true);
    }

    public static boolean paracerChargeKnock() {
        return get(PARACER_CHARGE_KNOCK, true);
    }

    public static int paracerTameFeedings() {
        try {
            return PARACER_TAME_FEEDINGS.get();
        } catch (IllegalStateException e) {
            return 8;
        }
    }

    public static double paracerCalfGrowthDays() {
        return getD(PARACER_CALF_GROWTH_DAYS, 2.5D);
    }

    public static double paracerMaxHealth() {
        return getD(PARACER_MAX_HEALTH, 300.0D);
    }

    public static double paracerAttackDamage() {
        return getD(PARACER_ATTACK_DAMAGE, 16.0D);
    }

    public static double paracerArmor() {
        return getD(PARACER_ARMOR, 8.0D);
    }

    // ---- [vectipelta]

    public static boolean vectiNaturalBreeding() {
        return get(VECTI_NATURAL_BREEDING, true);
    }

    public static boolean vectiCrouch() {
        return get(VECTI_CROUCH, true);
    }

    public static boolean vectiCanBeFlipped() {
        return get(VECTI_CAN_BE_FLIPPED, true);
    }

    public static boolean vectiSpikes() {
        return get(VECTI_SPIKES, true);
    }

    public static double vectiSpikeDamage() {
        return getD(VECTI_SPIKE_DAMAGE, 3.0D);
    }

    public static boolean vectiFlankSwing() {
        return get(VECTI_FLANK_SWING, true);
    }

    public static boolean vectiSpikesBleed() {
        return get(VECTI_TAIL_BLEEDS, true);
    }

    public static int vectiGroupSize() {
        try {
            return VECTI_GROUP_SIZE.get();
        } catch (IllegalStateException e) {
            return 3;
        }
    }

    public static double vectiMaxHealth() {
        return getD(VECTI_MAX_HEALTH, 60.0D);
    }

    public static double vectiAttackDamage() {
        return getD(VECTI_ATTACK_DAMAGE, 7.0D);
    }

    public static double vectiArmor() {
        return getD(VECTI_ARMOR, 12.0D);
    }

    public static double hadrosaurAlarmRadius() {
        return getD(HADRO_ALARM_RADIUS, 48.0D);
    }

    public static boolean hadrosaurAlarmMessages() {
        return get(HADRO_ALARM_MESSAGES, true);
    }

    public static boolean hadrosaurTrample() {
        return get(HADRO_TRAMPLE, true);
    }

    public static boolean paraNaturalBreeding() {
        return get(PARA_NATURAL_BREEDING, true);
    }

    public static double paraMaxHealth() {
        return getD(PARA_MAX_HEALTH, 80.0D);
    }

    public static double paraAttackDamage() {
        return getD(PARA_ATTACK_DAMAGE, 7.0D);
    }

    public static double paraArmor() {
        return getD(PARA_ARMOR, 4.0D);
    }

    public static boolean coryNaturalBreeding() {
        return get(CORY_NATURAL_BREEDING, true);
    }

    public static double coryMaxHealth() {
        return getD(CORY_MAX_HEALTH, 85.0D);
    }

    public static double coryAttackDamage() {
        return getD(CORY_ATTACK_DAMAGE, 7.0D);
    }

    public static double coryArmor() {
        return getD(CORY_ARMOR, 4.0D);
    }

    public static double coryBoomRadius() {
        return getD(CORY_BOOM_RADIUS, 72.0D);
    }

    public static boolean coryCrestDisplay() {
        return get(CORY_CREST_DISPLAY, true);
    }

    public static boolean coryWaterRefuge() {
        return get(CORY_WATER_REFUGE, true);
    }

    public static boolean edmontoNaturalBreeding() {
        return get(EDMONTO_NATURAL_BREEDING, true);
    }

    public static double edmontoMaxHealth() {
        return getD(EDMONTO_MAX_HEALTH, 120.0D);
    }

    public static double edmontoAttackDamage() {
        return getD(EDMONTO_ATTACK_DAMAGE, 9.0D);
    }

    public static double edmontoArmor() {
        return getD(EDMONTO_ARMOR, 5.0D);
    }

    public static boolean edmontoCombDisplay() {
        return get(EDMONTO_COMB_DISPLAY, true);
    }

    public static boolean edmontoStandoff() {
        return get(EDMONTO_STANDOFF, true);
    }

    public static double edmontoTailBite() {
        return getD(EDMONTO_TAIL_BITE, 0.6D);
    }

    public static boolean edmontoMigration() {
        return get(EDMONTO_MIGRATION, true);
    }

    public static int edmontoMigrationDays() {
        return (int) Math.round(getD(EDMONTO_MIGRATION_DAYS, 3.0D));
    }

    public static int edmontoMigrationDistance() {
        return (int) Math.round(getD(EDMONTO_MIGRATION_DISTANCE, 160.0D));
    }

    public static boolean edmontoWaterRefuge() {
        return get(EDMONTO_WATER_REFUGE, true);
    }

    public static boolean lambeoNaturalBreeding() {
        return get(LAMBEO_NATURAL_BREEDING, true);
    }

    public static double lambeoMaxHealth() {
        return getD(LAMBEO_MAX_HEALTH, 95.0D);
    }

    public static double lambeoAttackDamage() {
        return getD(LAMBEO_ATTACK_DAMAGE, 8.0D);
    }

    public static double lambeoArmor() {
        return getD(LAMBEO_ARMOR, 4.0D);
    }

    public static boolean lambeoSentinels() {
        return get(LAMBEO_SENTINELS, true);
    }

    public static double lambeoSentinelRange() {
        return getD(LAMBEO_SENTINEL_RANGE, 64.0D);
    }

    public static int lambeoSentinelHerdSize() {
        try {
            return LAMBEO_SENTINEL_HERD.get();
        } catch (IllegalStateException e) {
            return 3;
        }
    }

    public static int lambeoWatchSeconds() {
        try {
            return LAMBEO_WATCH_SECONDS.get();
        } catch (IllegalStateException e) {
            return 45;
        }
    }

    public static boolean lambeoMobbing() {
        return get(LAMBEO_MOBBING, true);
    }

    public static boolean lambeoWaterRefuge() {
        return get(LAMBEO_WATER_REFUGE, true);
    }

    public static boolean sauropodRearing() {
        return get(SAUROPOD_REARING, true);
    }

    public static boolean sauropodSneeze() {
        return get(SAUROPOD_SNEEZE, true);
    }

    public static boolean sauropodTrample() {
        return get(SAUROPOD_TRAMPLE, true);
    }

    public static boolean brachioNaturalBreeding() {
        return get(BRACHIO_NATURAL_BREEDING, true);
    }

    public static double brachioMaxHealth() {
        return getD(BRACHIO_MAX_HEALTH, 300.0D);
    }

    public static double brachioAttackDamage() {
        return getD(BRACHIO_ATTACK_DAMAGE, 16.0D);
    }

    public static double brachioArmor() {
        return getD(BRACHIO_ARMOR, 8.0D);
    }

    public static boolean diploNaturalBreeding() {
        return get(DIPLO_NATURAL_BREEDING, true);
    }

    public static double diploMaxHealth() {
        return getD(DIPLO_MAX_HEALTH, 220.0D);
    }

    public static double diploAttackDamage() {
        return getD(DIPLO_ATTACK_DAMAGE, 14.0D);
    }

    public static double diploArmor() {
        return getD(DIPLO_ARMOR, 5.0D);
    }

    public static boolean diploWhipCrack() {
        return get(DIPLO_WHIP_CRACK, true);
    }

    public static boolean diploWarningCrack() {
        return get(DIPLO_WARNING_CRACK, true);
    }

    public static boolean diploSweepFeeding() {
        return get(DIPLO_SWEEP_FEEDING, true);
    }

    public static boolean diploHatchlingsHide() {
        return get(DIPLO_HATCHLINGS_HIDE, true);
    }

    public static boolean ankydocNaturalBreeding() {
        return get(ANKYDOC_NATURAL_BREEDING, true);
    }

    public static double ankydocMaxHealth() {
        return getD(ANKYDOC_MAX_HEALTH, 320.0D);
    }

    public static double ankydocAttackDamage() {
        return getD(ANKYDOC_ATTACK_DAMAGE, 16.0D);
    }

    public static double ankydocArmor() {
        return getD(ANKYDOC_ARMOR, 18.0D);
    }

    public static boolean ankydocClubBreaksBones() {
        return get(ANKYDOC_CLUB_BREAKS_BONES, true);
    }

    public static boolean ankydocSpikes() {
        return get(ANKYDOC_SPIKES, true);
    }

    public static double ankydocSpikeDamage() {
        return getD(ANKYDOC_SPIKE_DAMAGE, 3.0D);
    }

    public static boolean ankydocWarningSwing() {
        return get(ANKYDOC_WARNING_SWING, true);
    }

    public static boolean ankydocGroundShake() {
        return get(ANKYDOC_GROUND_SHAKE, true);
    }

    public static boolean mamenNaturalBreeding() {
        return get(MAMEN_NATURAL_BREEDING, true);
    }

    public static double mamenMaxHealth() {
        return getD(MAMEN_MAX_HEALTH, 260.0D);
    }

    public static double mamenAttackDamage() {
        return getD(MAMEN_ATTACK_DAMAGE, 15.0D);
    }

    public static double mamenArmor() {
        return getD(MAMEN_ARMOR, 6.0D);
    }

    public static boolean mamenReachFeeding() {
        return get(MAMEN_REACH_FEEDING, true);
    }

    public static boolean mamenTailClub() {
        return get(MAMEN_TAIL_CLUB, true);
    }

    public static boolean mamenSentinel() {
        return get(MAMEN_SENTINEL, true);
    }

    public static boolean mamenRoundupPanic() {
        return get(MAMEN_ROUNDUP_PANIC, true);
    }

    public static boolean mamenCalvesShelter() {
        return get(MAMEN_CALVES_SHELTER, true);
    }

    public static boolean apatoNaturalBreeding() {
        return get(APATO_NATURAL_BREEDING, true);
    }

    public static double apatoMaxHealth() {
        return getD(APATO_MAX_HEALTH, 280.0D);
    }

    public static double apatoAttackDamage() {
        return getD(APATO_ATTACK_DAMAGE, 15.0D);
    }

    public static double apatoArmor() {
        return getD(APATO_ARMOR, 8.0D);
    }

    public static boolean apatoTailCrack() {
        return get(APATO_TAIL_CRACK, true);
    }

    public static boolean apatoMourning() {
        return get(APATO_MOURNING, true);
    }

    public static boolean apatoStampede() {
        return get(APATO_STAMPEDE, true);
    }

    public static boolean apatoCalfRing() {
        return get(APATO_CALF_RING, true);
    }

    public static boolean camaraNaturalBreeding() {
        return get(CAMARA_NATURAL_BREEDING, true);
    }

    public static double camaraMaxHealth() {
        return getD(CAMARA_MAX_HEALTH, 240.0D);
    }

    public static double camaraAttackDamage() {
        return getD(CAMARA_ATTACK_DAMAGE, 13.0D);
    }

    public static double camaraArmor() {
        return getD(CAMARA_ARMOR, 7.0D);
    }

    public static boolean camaraMigration() {
        return get(CAMARA_MIGRATION, true);
    }

    public static boolean camaraToughDiet() {
        return get(CAMARA_TOUGH_DIET, true);
    }

    public static boolean camaraHatchlingsHide() {
        return get(CAMARA_HATCHLINGS_HIDE, true);
    }

    public static boolean camaraCalfRing() {
        return get(CAMARA_CALF_RING, true);
    }

    public static boolean camaraStompBreaksBones() {
        return get(CAMARA_STOMP_BREAKS_BONES, true);
    }

    public static boolean nigerNaturalBreeding() {
        return get(NIGER_NATURAL_BREEDING, true);
    }

    public static double nigerMaxHealth() {
        return getD(NIGER_MAX_HEALTH, 90.0D);
    }

    public static double nigerAttackDamage() {
        return getD(NIGER_ATTACK_DAMAGE, 7.0D);
    }

    public static double nigerArmor() {
        return getD(NIGER_ARMOR, 3.0D);
    }

    public static boolean nigerMowing() {
        return get(NIGER_MOWING, true);
    }

    public static boolean nigerShedsTeeth() {
        return get(NIGER_SHEDS_TEETH, true);
    }

    public static boolean nigerWaterRefuge() {
        return get(NIGER_WATER_REFUGE, true);
    }

    public static boolean dreadNaturalBreeding() {
        return get(DREAD_NATURAL_BREEDING, true);
    }

    public static double dreadMaxHealth() {
        return getD(DREAD_MAX_HEALTH, 420.0D);
    }

    public static double dreadAttackDamage() {
        return getD(DREAD_ATTACK_DAMAGE, 18.0D);
    }

    public static double dreadArmor() {
        return getD(DREAD_ARMOR, 14.0D);
    }

    public static boolean dreadFearsNothing() {
        return get(DREAD_FEARS_NOTHING, true);
    }

    public static boolean dreadOsteoderms() {
        return get(DREAD_OSTEODERMS, true);
    }

    public static boolean dreadTailSwipe() {
        return get(DREAD_TAIL_SWIPE, true);
    }

    public static boolean dreadGroundShake() {
        return get(DREAD_GROUND_SHAKE, true);
    }

    public static boolean dreadForestTrampling() {
        return get(DREAD_FOREST_TRAMPLING, true);
    }

    public static boolean dreadBigAppetite() {
        return get(DREAD_BIG_APPETITE, true);
    }

    public static boolean dreadThroatDisplay() {
        return get(DREAD_THROAT_DISPLAY, true);
    }

    public static boolean dreadWarmNests() {
        return get(DREAD_WARM_NESTS, true);
    }

    public static boolean patagoNaturalBreeding() {
        return get(PATAGO_NATURAL_BREEDING, true);
    }

    public static boolean patagoInfrasound() {
        return get(PATAGO_INFRASOUND, true);
    }

    public static boolean patagoMigration() {
        return get(PATAGO_MIGRATION, true);
    }

    public static boolean patagoTitanicStomp() {
        return get(PATAGO_TITANIC_STOMP, true);
    }

    public static boolean patagoGroundShake() {
        return get(PATAGO_GROUND_SHAKE, true);
    }

    public static boolean patagoForestTrampling() {
        return get(PATAGO_FOREST_TRAMPLING, true);
    }

    public static boolean patagoHatchlingsHide() {
        return get(PATAGO_HATCHLINGS_HIDE, true);
    }

    public static boolean patagoGuardianParents() {
        return get(PATAGO_GUARDIAN_PARENTS, true);
    }

    public static boolean patagoTailSwipe() {
        return get(PATAGO_TAIL_SWIPE, true);
    }

    public static boolean patagoLongLived() {
        return get(PATAGO_LONG_LIVED, true);
    }

    public static double patagoMaxHealth() {
        return getD(PATAGO_MAX_HEALTH, 520.0D);
    }

    public static double patagoAttackDamage() {
        return getD(PATAGO_ATTACK_DAMAGE, 20.0D);
    }

    public static double patagoArmor() {
        return getD(PATAGO_ARMOR, 10.0D);
    }

    public static double patagoInfrasoundRange() {
        return getD(PATAGO_INFRASOUND_RANGE, 160.0D);
    }

    public static boolean mosaAttackPlayers() {
        return get(MOSA_ATTACK_PLAYERS, true);
    }

    public static boolean mosaAttackVillagers() {
        return get(MOSA_ATTACK_VILLAGERS, true);
    }

    public static boolean mosaNaturalBreeding() {
        return get(MOSA_NATURAL_BREEDING, true);
    }

    public static boolean mosaBreach() {
        return get(MOSA_BREACH, true);
    }

    public static boolean mosaDiveCharge() {
        return get(MOSA_AMBUSH, true);
    }

    public static boolean mosaEdgeLunge() {
        return get(MOSA_EDGE_LUNGE, true);
    }

    public static double mosaLeapChance() {
        return getD(MOSA_LEAP_CHANCE, 0.35D);
    }

    public static double mosaAmbushDamage() {
        return getD(MOSA_AMBUSH_DAMAGE, 1.5D);
    }

    public static double mosaPlayerHitCap() {
        return getD(MOSA_PLAYER_HIT_CAP, 0.6D);
    }

    public static double mosaDragSecondsPlayers() {
        return getD(MOSA_DRAG_SECONDS, 4.0D);
    }

    public static boolean mosaDragUnder() {
        return get(MOSA_DRAG_UNDER, true);
    }

    public static boolean mosaBoats() {
        return get(MOSA_BOATS, true);
    }

    public static boolean mosaBreakBoats() {
        return get(MOSA_BREAK_BOATS, true);
    }

    public static boolean mosaBloodScent() {
        return get(MOSA_BLOOD_SCENT, true);
    }

    public static boolean mosaStranding() {
        return get(MOSA_STRANDING, true);
    }

    public static double mosaMaxHealth() {
        return getD(MOSA_MAX_HEALTH, 220.0D);
    }

    public static double mosaAttackDamage() {
        return getD(MOSA_ATTACK_DAMAGE, 20.0D);
    }

    public static double mosaArmor() {
        return getD(MOSA_ARMOR, 6.0D);
    }

    public static boolean dunkAttackPlayers() {
        return get(DUNK_ATTACK_PLAYERS, true);
    }

    public static boolean dunkAttackVillagers() {
        return get(DUNK_ATTACK_VILLAGERS, true);
    }

    public static boolean dunkNaturalBreeding() {
        return get(DUNK_NATURAL_BREEDING, true);
    }

    public static boolean dunkArmourCrush() {
        return get(DUNK_ARMOUR_CRUSH, true);
    }

    public static boolean dunkShieldBreak() {
        return get(DUNK_SHIELD_BREAK, true);
    }

    public static boolean dunkSuction() {
        return get(DUNK_SUCTION, true);
    }

    public static boolean dunkArmouredHead() {
        return get(DUNK_ARMOURED_HEAD, true);
    }

    public static boolean dunkBiteBoats() {
        return get(DUNK_BITE_BOATS, true);
    }

    public static boolean dunkBoluses() {
        return get(DUNK_BOLUSES, true);
    }

    public static boolean dunkCannibalism() {
        return get(DUNK_CANNIBALISM, true);
    }

    public static boolean dunkSuffocates() {
        return get(DUNK_SUFFOCATES, true);
    }

    public static double dunkMaxHealth() {
        return getD(DUNK_MAX_HEALTH, 120.0D);
    }

    public static double dunkAttackDamage() {
        return getD(DUNK_ATTACK_DAMAGE, 17.0D);
    }

    public static double dunkArmor() {
        return getD(DUNK_ARMOR, 10.0D);
    }

    public static boolean livyAttackPlayers() {
        return get(LIVY_ATTACK_PLAYERS, true);
    }

    public static boolean livyAttackVillagers() {
        return get(LIVY_ATTACK_VILLAGERS, true);
    }

    public static boolean livyNaturalBreeding() {
        return get(LIVY_NATURAL_BREEDING, true);
    }

    public static boolean livyEcholocation() {
        return get(LIVY_ECHOLOCATION, true);
    }

    public static double livyEchoRange() {
        return getD(LIVY_ECHO_RANGE, 48.0D);
    }

    public static boolean livyEchoReveal() {
        return get(LIVY_ECHO_REVEAL, true);
    }

    public static boolean livyStunClick() {
        return get(LIVY_STUN_CLICK, true);
    }

    public static boolean livyHeadRam() {
        return get(LIVY_HEAD_RAM, true);
    }

    public static double livyRamDamage() {
        return getD(LIVY_RAM_DAMAGE, 1.4D);
    }

    public static boolean livyBreakBoats() {
        return get(LIVY_BREAK_BOATS, true);
    }

    public static boolean livyDragUnder() {
        return get(LIVY_DRAG_UNDER, true);
    }

    public static double livyDragSecondsPlayers() {
        return getD(LIVY_DRAG_SECONDS, 3.0D);
    }

    public static boolean livyTearingBite() {
        return get(LIVY_TEARING_BITE, true);
    }

    public static boolean livyPods() {
        return get(LIVY_PODS, true);
    }

    public static boolean livyFightsMosasaurus() {
        return get(LIVY_FIGHTS_MOSASAURUS, true);
    }

    public static boolean livyBreaching() {
        return get(LIVY_BREACHING, true);
    }

    public static int livyBreathSeconds() {
        try {
            return LIVY_BREATH_SECONDS.get();
        } catch (IllegalStateException e) {
            return 300;
        }
    }

    public static boolean livyStranding() {
        return get(LIVY_STRANDING, true);
    }

    public static double livyPlayerHitCap() {
        return getD(LIVY_PLAYER_HIT_CAP, 0.6D);
    }

    public static double livyMaxHealth() {
        return getD(LIVY_MAX_HEALTH, 300.0D);
    }

    public static double livyAttackDamage() {
        return getD(LIVY_ATTACK_DAMAGE, 24.0D);
    }

    public static double livyArmor() {
        return getD(LIVY_ARMOR, 6.0D);
    }

    public static boolean tempAttackPlayers() {
        return get(TEMP_ATTACK_PLAYERS, true);
    }

    public static boolean tempAttackVillagers() {
        return get(TEMP_ATTACK_VILLAGERS, true);
    }

    public static boolean tempNaturalBreeding() {
        return get(TEMP_NATURAL_BREEDING, true);
    }

    public static boolean tempFlight() {
        return get(TEMP_FLIGHT, true);
    }

    public static boolean tempPackCalls() {
        return get(TEMP_PACK_CALLS, true);
    }

    public static boolean tempSnatch() {
        return get(TEMP_SNATCH, true);
    }

    public static boolean tempSnatchPlayers() {
        return get(TEMP_SNATCH_PLAYERS, true);
    }

    public static double tempMaxHealth() {
        return getD(TEMP_MAX_HEALTH, 70.0D);
    }

    public static double tempAttackDamage() {
        return getD(TEMP_ATTACK_DAMAGE, 9.0D);
    }

    public static double tempArmor() {
        return getD(TEMP_ARMOR, 2.0D);
    }

    public static boolean compyAttackPlayers() {
        return get(COMPY_ATTACK_PLAYERS, true);
    }

    public static boolean compyNaturalBreeding() {
        return get(COMPY_NATURAL_BREEDING, true);
    }

    public static boolean compyTaming() {
        return get(COMPY_TAMING, true);
    }

    public static boolean compyVenom() {
        return get(COMPY_VENOM, true);
    }

    public static boolean compyFetch() {
        return get(COMPY_FETCH, true);
    }

    public static boolean compySentinel() {
        return get(COMPY_SENTINEL, true);
    }

    public static boolean compyHoarding() {
        return get(COMPY_HOARDING, true);
    }

    public static double compyMaxHealth() {
        return getD(COMPY_MAX_HEALTH, 6.0D);
    }

    public static double compyAttackDamage() {
        return getD(COMPY_ATTACK_DAMAGE, 1.5D);
    }

    public static double compyArmor() {
        return getD(COMPY_ARMOR, 0.0D);
    }

    public static boolean microNaturalBreeding() {
        return get(MICRO_NATURAL_BREEDING, true);
    }

    public static boolean microTaming() {
        return get(MICRO_TAMING, true);
    }

    public static boolean microGliding() {
        return get(MICRO_GLIDING, true);
    }

    public static boolean microClimbing() {
        return get(MICRO_CLIMBING, true);
    }

    public static boolean microShoulder() {
        return get(MICRO_SHOULDER, true);
    }

    public static boolean microOwnerGlide() {
        return get(MICRO_OWNER_GLIDE, true);
    }

    public static boolean microScout() {
        return get(MICRO_SCOUT, true);
    }

    public static boolean microHoarding() {
        return get(MICRO_HOARDING, true);
    }

    public static boolean microLanterns() {
        return get(MICRO_LANTERNS, true);
    }

    public static double microMaxHealth() {
        return getD(MICRO_MAX_HEALTH, 6.0D);
    }

    public static double microAttackDamage() {
        return getD(MICRO_ATTACK_DAMAGE, 1.5D);
    }

    public static double microArmor() {
        return getD(MICRO_ARMOR, 0.0D);
    }

    public static boolean protoNaturalBreeding() {
        return get(PROTO_NATURAL_BREEDING, true);
    }

    public static boolean protoTaming() {
        return get(PROTO_TAMING, true);
    }

    public static boolean protoBeakLock() {
        return get(PROTO_BEAK_LOCK, true);
    }

    public static boolean protoGuard() {
        return get(PROTO_GUARD, true);
    }

    public static boolean protoDigging() {
        return get(PROTO_DIGGING, true);
    }

    public static boolean protoExcavating() {
        return get(PROTO_EXCAVATING, true);
    }

    public static boolean protoGrazing() {
        return get(PROTO_GRAZING, true);
    }

    public static double protoMaxHealth() {
        return getD(PROTO_MAX_HEALTH, 26.0D);
    }

    public static double protoAttackDamage() {
        return getD(PROTO_ATTACK_DAMAGE, 4.0D);
    }

    public static double protoArmor() {
        return getD(PROTO_ARMOR, 4.0D);
    }

    public static boolean hypsiNaturalBreeding() {
        return get(HYPSI_NATURAL_BREEDING, true);
    }

    public static boolean hypsiTaming() {
        return get(HYPSI_TAMING, true);
    }

    public static boolean hypsiZigzag() {
        return get(HYPSI_ZIGZAG, true);
    }

    public static boolean hypsiHerdAlarm() {
        return get(HYPSI_HERD_ALARM, true);
    }

    public static boolean hypsiRunningMate() {
        return get(HYPSI_RUNNING_MATE, true);
    }

    public static boolean hypsiForaging() {
        return get(HYPSI_FORAGING, true);
    }

    public static boolean hypsiPathfinder() {
        return get(HYPSI_PATHFINDER, true);
    }

    public static boolean hypsiCropRaiding() {
        return get(HYPSI_CROP_RAIDING, true);
    }

    public static double hypsiMaxHealth() {
        return getD(HYPSI_MAX_HEALTH, 10.0D);
    }

    public static double hypsiAttackDamage() {
        return getD(HYPSI_ATTACK_DAMAGE, 1.5D);
    }

    public static double hypsiArmor() {
        return getD(HYPSI_ARMOR, 0.0D);
    }

    public static boolean leaellynNaturalBreeding() {
        return get(LEAELLYN_NATURAL_BREEDING, true);
    }

    public static boolean leaellynTaming() {
        return get(LEAELLYN_TAMING, true);
    }

    public static boolean leaellynColdResistant() {
        return get(LEAELLYN_COLD_RESISTANT, true);
    }

    public static boolean leaellynNightEyes() {
        return get(LEAELLYN_NIGHT_EYES, true);
    }

    public static boolean leaellynClanAlarm() {
        return get(LEAELLYN_CLAN_ALARM, true);
    }

    public static boolean leaellynDodge() {
        return get(LEAELLYN_DODGE, true);
    }

    public static boolean leaellynSnowGrazing() {
        return get(LEAELLYN_SNOW_GRAZING, true);
    }

    public static boolean leaellynStormRest() {
        return get(LEAELLYN_STORM_REST, true);
    }

    public static boolean leaellynWarmth() {
        return get(LEAELLYN_WARMTH, true);
    }

    public static boolean leaellynNightWatch() {
        return get(LEAELLYN_NIGHT_WATCH, true);
    }

    public static double leaellynMaxHealth() {
        return getD(LEAELLYN_MAX_HEALTH, 8.0D);
    }

    public static double leaellynAttackDamage() {
        return getD(LEAELLYN_ATTACK_DAMAGE, 1.0D);
    }

    public static double leaellynArmor() {
        return getD(LEAELLYN_ARMOR, 0.0D);
    }

    // ---- [dodo]

    public static boolean dodoNaturalBreeding() {
        return get(DODO_NATURAL_BREEDING, true);
    }

    public static boolean dodoTaming() {
        return get(DODO_TAMING, true);
    }

    public static boolean dodoNaive() {
        return get(DODO_NAIVE, true);
    }

    public static boolean dodoClumsy() {
        return get(DODO_CLUMSY, true);
    }

    public static boolean dodoMelonCraze() {
        return get(DODO_MELON_CRAZE, true);
    }

    public static boolean dodoWingDisplay() {
        return get(DODO_WING_DISPLAY, true);
    }

    public static boolean dodoLaysEggs() {
        return get(DODO_LAYS_EGGS, true);
    }

    public static boolean dodoGardener() {
        return get(DODO_GARDENER, true);
    }

    public static boolean dodoGizzardSown() {
        return get(DODO_GIZZARD_SOWN, true);
    }

    public static double dodoMaxHealth() {
        return getD(DODO_MAX_HEALTH, 10.0D);
    }

    public static double dodoAttackDamage() {
        return getD(DODO_ATTACK_DAMAGE, 1.5D);
    }

    public static double dodoArmor() {
        return getD(DODO_ARMOR, 0.0D);
    }

    // ---- [leptictidium]

    public static boolean leptiNaturalBreeding() {
        return get(LEPTI_NATURAL_BREEDING, true);
    }

    public static boolean leptiTaming() {
        return get(LEPTI_TAMING, true);
    }

    public static boolean leptiSkittish() {
        return get(LEPTI_SKITTISH, true);
    }

    public static boolean leptiForaging() {
        return get(LEPTI_FORAGING, true);
    }

    public static boolean leptiDodge() {
        return get(LEPTI_DODGE, true);
    }

    public static boolean leptiSnuffler() {
        return get(LEPTI_SNUFFLER, true);
    }

    public static int leptiSnuffleRange() {
        try {
            return LEPTI_SNUFFLE_RANGE.get();
        } catch (IllegalStateException e) {
            return 10;
        }
    }

    public static boolean leptiPestControl() {
        return get(LEPTI_PEST_CONTROL, true);
    }

    public static double leptiMaxHealth() {
        return getD(LEPTI_MAX_HEALTH, 5.0D);
    }

    public static double leptiAttackDamage() {
        return getD(LEPTI_ATTACK_DAMAGE, 1.0D);
    }

    public static double leptiArmor() {
        return getD(LEPTI_ARMOR, 0.0D);
    }

    public static boolean microceraNaturalBreeding() {
        return get(MICROCERA_NATURAL_BREEDING, true);
    }

    public static boolean microceraTaming() {
        return get(MICROCERA_TAMING, true);
    }

    public static boolean microceraScatter() {
        return get(MICROCERA_SCATTER, true);
    }

    public static boolean microceraLitter() {
        return get(MICROCERA_LITTER, true);
    }

    public static boolean microceraForaging() {
        return get(MICROCERA_FORAGING, true);
    }

    public static boolean microceraPickFlowers() {
        return get(MICROCERA_PICK_FLOWERS, true);
    }

    public static boolean microceraEarlyWarning() {
        return get(MICROCERA_EARLY_WARNING, true);
    }

    public static boolean microceraDecoy() {
        return get(MICROCERA_DECOY, true);
    }

    public static double microceraMaxHealth() {
        return getD(MICROCERA_MAX_HEALTH, 5.0D);
    }

    public static double microceraAttackDamage() {
        return getD(MICROCERA_ATTACK_DAMAGE, 1.0D);
    }

    public static double microceraArmor() {
        return getD(MICROCERA_ARMOR, 0.0D);
    }

    public static boolean oviNaturalBreeding() {
        return get(OVI_NATURAL_BREEDING, true);
    }

    public static boolean oviTaming() {
        return get(OVI_TAMING, true);
    }

    public static boolean oviRaidNests() {
        return get(OVI_RAID_NESTS, true);
    }

    public static boolean oviFlockCalls() {
        return get(OVI_FLOCK_CALLS, true);
    }

    public static boolean oviFeathers() {
        return get(OVI_FEATHERS, true);
    }

    public static double oviMaxHealth() {
        return getD(OVI_MAX_HEALTH, 18.0D);
    }

    public static double oviAttackDamage() {
        return getD(OVI_ATTACK_DAMAGE, 3.0D);
    }

    public static double oviArmor() {
        return getD(OVI_ARMOR, 0.0D);
    }

    public static boolean dimetroAttackPlayers() {
        return get(DIMETRO_ATTACK_PLAYERS, true);
    }

    public static boolean dimetroAttackVillagers() {
        return get(DIMETRO_ATTACK_VILLAGERS, false);
    }

    public static boolean dimetroNaturalBreeding() {
        return get(DIMETRO_NATURAL_BREEDING, true);
    }

    public static boolean dimetroSunWarmth() {
        return get(DIMETRO_SUN_WARMTH, true);
    }

    public static boolean dimetroSailDisplay() {
        return get(DIMETRO_SAIL_DISPLAY, true);
    }

    public static double dimetroTerritoryRadius() {
        return getD(DIMETRO_TERRITORY_RADIUS, 10.0D);
    }

    public static boolean dimetroAmbush() {
        return get(DIMETRO_AMBUSH, true);
    }

    public static boolean dimetroFishing() {
        return get(DIMETRO_FISHING, true);
    }

    public static boolean dimetroTwoKindsOfTeeth() {
        return get(DIMETRO_TWO_KINDS_OF_TEETH, true);
    }

    public static boolean dimetroCannibalism() {
        return get(DIMETRO_CANNIBALISM, true);
    }

    public static boolean dimetroHuddle() {
        return get(DIMETRO_HUDDLE, true);
    }

    public static double dimetroMaxHealth() {
        return getD(DIMETRO_MAX_HEALTH, 55.0D);
    }

    public static double dimetroAttackDamage() {
        return getD(DIMETRO_ATTACK_DAMAGE, 9.0D);
    }

    public static double dimetroArmor() {
        return getD(DIMETRO_ARMOR, 3.0D);
    }

    public static boolean dsuchAttackPlayers() {
        return get(DSUCH_ATTACK_PLAYERS, true);
    }

    public static boolean dsuchAttackVillagers() {
        return get(DSUCH_ATTACK_VILLAGERS, false);
    }

    public static boolean dsuchNaturalBreeding() {
        return get(DSUCH_NATURAL_BREEDING, true);
    }

    public static boolean dsuchAmbush() {
        return get(DSUCH_AMBUSH, true);
    }

    public static boolean dsuchDeathRoll() {
        return get(DSUCH_DEATH_ROLL, true);
    }

    public static boolean dsuchDrownPrey() {
        return get(DSUCH_DROWN_PREY, true);
    }

    public static boolean dsuchShellCrusher() {
        return get(DSUCH_SHELL_CRUSHER, true);
    }

    public static boolean dsuchBasking() {
        return get(DSUCH_BASKING, true);
    }

    public static boolean dsuchBellow() {
        return get(DSUCH_BELLOW, true);
    }

    public static boolean dsuchNestGuard() {
        return get(DSUCH_NEST_GUARD, true);
    }

    public static boolean dsuchNestMound() {
        return get(DSUCH_NEST_MOUND, true);
    }

    public static boolean dsuchFishing() {
        return get(DSUCH_FISHING, true);
    }

    public static double dsuchMaxHealth() {
        return getD(DSUCH_MAX_HEALTH, 130.0D);
    }

    public static double dsuchAttackDamage() {
        return getD(DSUCH_ATTACK_DAMAGE, 15.0D);
    }

    public static double dsuchArmor() {
        return getD(DSUCH_ARMOR, 10.0D);
    }

    // ---- Postosuchus

    public static boolean postoAttackPlayers() {
        return get(POSTO_ATTACK_PLAYERS, true);
    }

    public static boolean postoAttackVillagers() {
        return get(POSTO_ATTACK_VILLAGERS, true);
    }

    public static boolean postoNaturalBreeding() {
        return get(POSTO_NATURAL_BREEDING, true);
    }

    public static boolean postoCoverAmbush() {
        return get(POSTO_COVER_AMBUSH, true);
    }

    public static boolean postoGrabAndShake() {
        return get(POSTO_GRAB_AND_SHAKE, true);
    }

    public static boolean postoRearing() {
        return get(POSTO_REARING, true);
    }

    public static boolean postoDominanceFights() {
        return get(POSTO_DOMINANCE_FIGHTS, true);
    }

    public static boolean postoScentMarking() {
        return get(POSTO_SCENT_MARKING, true);
    }

    public static int postoTerritoryRadius() {
        try {
            return POSTO_TERRITORY_RADIUS.get();
        } catch (IllegalStateException e) {
            return 24;
        }
    }

    public static boolean postoScattersPacks() {
        return get(POSTO_SCATTERS_PACKS, true);
    }

    public static boolean postoHerdStragglers() {
        return get(POSTO_HERD_STRAGGLERS, true);
    }

    public static boolean postoDrought() {
        return get(POSTO_DROUGHT, true);
    }

    public static double postoMaxHealth() {
        return getD(POSTO_MAX_HEALTH, 75.0D);
    }

    public static double postoAttackDamage() {
        return getD(POSTO_ATTACK_DAMAGE, 11.0D);
    }

    public static double postoArmor() {
        return getD(POSTO_ARMOR, 6.0D);
    }

    // ---- Beelzebufo

    public static boolean beelzAttackPlayers() {
        return get(BEELZ_ATTACK_PLAYERS, true);
    }

    public static boolean beelzAttackVillagers() {
        return get(BEELZ_ATTACK_VILLAGERS, false);
    }

    public static boolean beelzNaturalBreeding() {
        return get(BEELZ_NATURAL_BREEDING, true);
    }

    public static int beelzGroupForPlayers() {
        try {
            return BEELZ_GROUP_FOR_PLAYERS.get();
        } catch (IllegalStateException e) {
            return 2;
        }
    }

    public static boolean beelzAmbush() {
        return get(BEELZ_AMBUSH, true);
    }

    public static boolean beelzLure() {
        return get(BEELZ_LURE, true);
    }

    public static boolean beelzTongue() {
        return get(BEELZ_TONGUE, true);
    }

    public static boolean beelzCementingPaste() {
        return get(BEELZ_CEMENTING_PASTE, true);
    }

    public static boolean beelzSwallowWhole() {
        return get(BEELZ_SWALLOW_WHOLE, true);
    }

    public static boolean beelzInflate() {
        return get(BEELZ_INFLATE, true);
    }

    public static boolean beelzHeadShield() {
        return get(BEELZ_HEAD_SHIELD, true);
    }

    public static boolean beelzChorus() {
        return get(BEELZ_CHORUS, true);
    }

    public static boolean beelzBiteWhenHandled() {
        return get(BEELZ_BITE_WHEN_HANDLED, true);
    }

    public static boolean beelzTadpoles() {
        return get(BEELZ_TADPOLES, true);
    }

    public static double beelzMaxHealth() {
        return getD(BEELZ_MAX_HEALTH, 22.0D);
    }

    public static double beelzAttackDamage() {
        return getD(BEELZ_ATTACK_DAMAGE, 6.0D);
    }

    public static double beelzArmor() {
        return getD(BEELZ_ARMOR, 4.0D);
    }

    public static boolean foodChainEnabled() {
        return get(FOOD_CHAIN, true);
    }

    public static boolean huntVanillaAnimals() {
        return get(FC_HUNT_VANILLA, true);
    }

    public static boolean fightHostileMobs() {
        return get(FC_FIGHT_HOSTILES, true);
    }

    public static boolean vanillaMobsReact() {
        return get(FC_VANILLA_REACT, true);
    }

    public static boolean villagersArePrey() {
        return get(FC_VILLAGERS_PREY, true);
    }

    public static boolean fliersSnatchMonsters() {
        return get(FC_FLIERS_MONSTERS, true);
    }

    public static boolean carnivoresAttackPlayers() {
        return get(AGG_CARNIVORES_PLAYERS, true);
    }

    public static int smallCarnivorePackSize() {
        try {
            return AGG_SMALL_PACK.get();
        } catch (IllegalStateException e) {
            return 3;
        }
    }

    public static float smallCarnivoreHurtFraction() {
        return (float) getD(AGG_SMALL_HURT, 0.5D);
    }

    public static double stealthForgetSeconds() {
        return getD(AGG_STEALTH_FORGET, 30.0D);
    }

    public static boolean huntPackTactics() {
        return get(HUNT_PACK, true);
    }

    public static boolean huntInterception() {
        return get(HUNT_INTERCEPT, true);
    }

    public static boolean huntCornering() {
        return get(HUNT_CORNERING, true);
    }

    public static boolean huntSmartPrey() {
        return get(HUNT_SMART_PREY, true);
    }

    public static double huntSearchSeconds() {
        return getD(HUNT_SEARCH_SECONDS, 45.0D);
    }

    public static double huntSiegeSeconds() {
        return getD(HUNT_SIEGE_SECONDS, 60.0D);
    }

    public static boolean huntDebugLog() {
        return get(HUNT_DEBUG_LOG, false);
    }

    public static boolean swimLandAnimals() {
        return SWIM_LAND_ANIMALS.get();
    }

    public static double swimLandAnimalSpeed() {
        return SWIM_LAND_SPEED.get();
    }

    public static boolean swimRealSwimming() {
        return get(SWIM_REAL, true);
    }

    public static boolean swimDiving() {
        return get(SWIM_DIVING, true);
    }

    public static double swimSpinosaurusSpeed() {
        return getD(SWIM_SPINO_SPEED, 1.0D);
    }

    public static double swimFishEaterSpeed() {
        return getD(SWIM_FISH_EATER_SPEED, 1.0D);
    }

    public static double swimHadrosaurSpeed() {
        return getD(SWIM_HADROSAUR_SPEED, 1.0D);
    }

    public static double swimSauropodSpeed() {
        return getD(SWIM_SAUROPOD_SPEED, 1.0D);
    }

    public static double swimOtherSpeed() {
        return getD(SWIM_OTHER_SPEED, 1.0D);
    }

    public static boolean smartPathfinding() {
        return get(MOVE_SMART, true);
    }

    public static boolean leaping() {
        return get(MOVE_LEAPING, true);
    }

    public static boolean crashThroughPlants() {
        return get(MOVE_CRASH, true);
    }

    public static int pathBudget() {
        try {
            return MOVE_BUDGET.get();
        } catch (IllegalStateException e) {
            return 6;
        }
    }

    public static int pathNodes() {
        try {
            return MOVE_NODES.get();
        } catch (IllegalStateException e) {
            return 1800;
        }
    }

    private static double getD(ConfigSpec.DoubleValue value, double fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    // ---- [prey]

    public static boolean preyFleeFromSounds() {
        return get(PREY_FLEE_SOUNDS, true);
    }

    public static double preyFleeDistanceMin() {
        return Math.min(getD(PREY_FLEE_MIN, 12.0D), preyFleeDistanceMax());
    }

    public static double preyFleeDistanceMax() {
        return getD(PREY_FLEE_MAX, 24.0D);
    }

    /** Ticks without a sound before prey calms down ({@code calmSeconds} x 20). */
    public static int preyCalmTicks() {
        return (int) Math.round(getD(PREY_CALM_SECONDS, 8.0D) * 20.0D);
    }

    /** Ticks between two alarm calls at sounds ({@code alarmCallCooldownSeconds} x 20). */
    public static int preyAlarmCooldownTicks() {
        return (int) Math.round(getD(PREY_ALARM_COOLDOWN, 8.0D) * 20.0D);
    }

    public static boolean preyHerdAlarm() {
        return get(PREY_HERD_ALARM, true);
    }

    // ---- [guanlong]
    public static boolean guanAttackPlayers() {
        return get(GUAN_ATTACK_PLAYERS, true);
    }

    public static boolean guanAttackVillagers() {
        return get(GUAN_ATTACK_VILLAGERS, false);
    }

    public static boolean guanNaturalBreeding() {
        return get(GUAN_NATURAL_BREEDING, true);
    }

    public static boolean guanCrestDisplay() {
        return get(GUAN_CREST_DISPLAY, true);
    }

    public static boolean guanFragileCrest() {
        return get(GUAN_FRAGILE_CREST, true);
    }

    public static boolean guanFamilyCalls() {
        return get(GUAN_FAMILY_CALLS, true);
    }

    public static boolean guanPounce() {
        return get(GUAN_POUNCE, true);
    }

    public static boolean guanSauropodWary() {
        return get(GUAN_SAUROPOD_WARY, true);
    }

    public static double guanMaxHealth() {
        return getD(GUAN_MAX_HEALTH, 24.0D);
    }

    public static double guanAttackDamage() {
        return getD(GUAN_ATTACK_DAMAGE, 4.0D);
    }

    public static double guanArmor() {
        return getD(GUAN_ARMOR, 1.0D);
    }

    // ---- [spinoraptor]
    public static boolean spinorAttackPlayers() {
        return get(SPINOR_ATTACK_PLAYERS, true);
    }

    public static boolean spinorAttackVillagers() {
        return get(SPINOR_ATTACK_VILLAGERS, true);
    }

    public static boolean spinorNaturalBreeding() {
        return get(SPINOR_NATURAL_BREEDING, true);
    }

    public static boolean spinorPackCalls() {
        return get(SPINOR_PACK_CALLS, true);
    }

    public static boolean spinorFishing() {
        return get(SPINOR_FISHING, true);
    }

    public static boolean spinorSailDisplay() {
        return get(SPINOR_SAIL_DISPLAY, true);
    }

    public static boolean spinorSickleClaws() {
        return get(SPINOR_SICKLE_CLAWS, true);
    }

    public static boolean spinorToughHide() {
        return get(SPINOR_TOUGH_HIDE, true);
    }

    public static boolean spinorSocialNeeds() {
        return get(SPINOR_SOCIAL_NEEDS, true);
    }

    /** Ticks alone before it grows agitated ({@code lonelyMinutes} x 1200). */
    public static int spinorLonelyTicks() {
        return (int) Math.round(getD(SPINOR_LONELY_MINUTES, 3.0D) * 1200.0D);
    }

    public static boolean spinorBreakOut() {
        return get(SPINOR_BREAK_OUT, true);
    }

    public static double spinorMaxHealth() {
        return getD(SPINOR_MAX_HEALTH, 80.0D);
    }

    public static double spinorAttackDamage() {
        return getD(SPINOR_ATTACK_DAMAGE, 11.0D);
    }

    public static double spinorArmor() {
        return getD(SPINOR_ARMOR, 5.0D);
    }

    // ---- [proceratosaurus]
    public static boolean proceraAttackPlayers() {
        return get(PROCERA_ATTACK_PLAYERS, true);
    }

    public static boolean proceraAttackVillagers() {
        return get(PROCERA_ATTACK_VILLAGERS, true);
    }

    public static boolean proceraNaturalBreeding() {
        return get(PROCERA_NATURAL_BREEDING, true);
    }

    public static boolean proceraScissorBite() {
        return get(PROCERA_SCISSOR_BITE, true);
    }

    public static boolean proceraPounce() {
        return get(PROCERA_POUNCE, true);
    }

    public static boolean proceraGroupHunting() {
        return get(PROCERA_GROUP_HUNTING, true);
    }

    public static boolean proceraCrestDisplay() {
        return get(PROCERA_CREST_DISPLAY, true);
    }

    public static boolean proceraWary() {
        return get(PROCERA_WARY, true);
    }

    public static double proceraMaxHealth() {
        return getD(PROCERA_MAX_HEALTH, 24.0D);
    }

    public static double proceraAttackDamage() {
        return getD(PROCERA_ATTACK_DAMAGE, 6.0D);
    }

    public static double proceraArmor() {
        return getD(PROCERA_ARMOR, 1.0D);
    }

    // ---- [carcharodontosaurus]
    public static boolean carchaAttackPlayers() {
        return get(CARCHA_ATTACK_PLAYERS, true);
    }

    public static boolean carchaAttackVillagers() {
        return get(CARCHA_ATTACK_VILLAGERS, true);
    }

    public static boolean carchaNaturalBreeding() {
        return get(CARCHA_NATURAL_BREEDING, true);
    }

    public static boolean carchaLaceration() {
        return get(CARCHA_LACERATION, true);
    }

    public static boolean carchaBloodrage() {
        return get(CARCHA_BLOODRAGE, true);
    }

    public static boolean carchaWarCry() {
        return get(CARCHA_WAR_CRY, true);
    }

    public static boolean carchaTailSweep() {
        return get(CARCHA_TAIL_SWEEP, true);
    }

    public static boolean carchaWoundAndFollow() {
        return get(CARCHA_WOUND_AND_FOLLOW, true);
    }

    public static boolean carchaScentTracking() {
        return get(CARCHA_SCENT_TRACKING, true);
    }

    public static boolean carchaMotionVision() {
        return get(CARCHA_MOTION_VISION, true);
    }

    public static boolean carchaRivalry() {
        return get(CARCHA_RIVALRY, true);
    }

    public static boolean carchaPairHunting() {
        return get(CARCHA_PAIR_HUNTING, true);
    }

    public static double carchaMaxHealth() {
        return getD(CARCHA_MAX_HEALTH, 155.0D);
    }

    public static double carchaAttackDamage() {
        return getD(CARCHA_ATTACK_DAMAGE, 14.0D);
    }

    public static double carchaArmor() {
        return getD(CARCHA_ARMOR, 5.0D);
    }

    // ---- [achillobator]
    public static boolean achilloAttackPlayers() {
        return get(ACHILLO_ATTACK_PLAYERS, true);
    }

    public static boolean achilloAttackVillagers() {
        return get(ACHILLO_ATTACK_VILLAGERS, true);
    }

    public static boolean achilloNaturalBreeding() {
        return get(ACHILLO_NATURAL_BREEDING, true);
    }

    public static boolean achilloPackCalls() {
        return get(ACHILLO_PACK_CALLS, true);
    }

    public static boolean achilloLeadsRaptors() {
        return get(ACHILLO_LEADS_RAPTORS, true);
    }

    public static boolean achilloHeavyPounce() {
        return get(ACHILLO_HEAVY_POUNCE, true);
    }

    public static boolean achilloSickleClaws() {
        return get(ACHILLO_SICKLE_CLAWS, true);
    }

    public static boolean achilloDominanceFights() {
        return get(ACHILLO_DOMINANCE_FIGHTS, true);
    }

    public static boolean achilloMateDisplay() {
        return get(ACHILLO_MATE_DISPLAY, true);
    }

    public static double achilloMaxHealth() {
        return getD(ACHILLO_MAX_HEALTH, 60.0D);
    }

    public static double achilloAttackDamage() {
        return getD(ACHILLO_ATTACK_DAMAGE, 9.0D);
    }

    public static double achilloArmor() {
        return getD(ACHILLO_ARMOR, 4.0D);
    }

    // ---- [titanis]
    public static boolean titanisAttackPlayers() {
        return get(TITANIS_ATTACK_PLAYERS, true);
    }

    public static boolean titanisAttackVillagers() {
        return get(TITANIS_ATTACK_VILLAGERS, true);
    }

    public static boolean titanisNaturalBreeding() {
        return get(TITANIS_NATURAL_BREEDING, true);
    }

    public static boolean titanisHatchetStrikes() {
        return get(TITANIS_HATCHET_STRIKES, true);
    }

    public static boolean titanisGrabAndSlam() {
        return get(TITANIS_GRAB_AND_SLAM, true);
    }

    public static boolean titanisTalonKick() {
        return get(TITANIS_TALON_KICK, true);
    }

    public static boolean titanisGrassAmbush() {
        return get(TITANIS_GRASS_AMBUSH, true);
    }

    public static boolean titanisPairHunting() {
        return get(TITANIS_PAIR_HUNTING, true);
    }

    public static boolean titanisDisplay() {
        return get(TITANIS_DISPLAY, true);
    }

    public static boolean titanisKillThief() {
        return get(TITANIS_KILL_THIEF, true);
    }

    public static boolean titanisDustBath() {
        return get(TITANIS_DUST_BATH, true);
    }

    public static double titanisMaxHealth() {
        return getD(TITANIS_MAX_HEALTH, 40.0D);
    }

    public static double titanisAttackDamage() {
        return getD(TITANIS_ATTACK_DAMAGE, 8.0D);
    }

    public static double titanisArmor() {
        return getD(TITANIS_ARMOR, 1.0D);
    }

    // ---- Hyaenodon

    public static boolean hyaenoAttackPlayers() {
        return get(HYAENO_ATTACK_PLAYERS, true);
    }

    public static boolean hyaenoAttackVillagers() {
        return get(HYAENO_ATTACK_VILLAGERS, true);
    }

    public static boolean hyaenoNaturalBreeding() {
        return get(HYAENO_NATURAL_BREEDING, true);
    }

    public static int hyaenoPackSizeForPlayers() {
        try {
            return HYAENO_PACK_FOR_PLAYERS.get();
        } catch (IllegalStateException e) {
            return 2;
        }
    }

    public static boolean hyaenoPackHunting() {
        return get(HYAENO_PACK_HUNTING, true);
    }

    public static boolean hyaenoLunge() {
        return get(HYAENO_LUNGE, true);
    }

    public static boolean hyaenoBoneCrusher() {
        return get(HYAENO_BONE_CRUSHER, true);
    }

    public static boolean hyaenoScavenging() {
        return get(HYAENO_SCAVENGING, true);
    }

    public static boolean hyaenoMobbing() {
        return get(HYAENO_MOBBING, true);
    }

    public static boolean hyaenoPeckingOrder() {
        return get(HYAENO_PECKING_ORDER, true);
    }

    public static boolean hyaenoWhoops() {
        return get(HYAENO_WHOOPS, true);
    }

    public static double hyaenoMaxHealth() {
        return getD(HYAENO_MAX_HEALTH, 45.0D);
    }

    public static double hyaenoAttackDamage() {
        return getD(HYAENO_ATTACK_DAMAGE, 7.0D);
    }

    public static double hyaenoArmor() {
        return getD(HYAENO_ARMOR, 2.0D);
    }

    // ---- [utahraptor]
    public static boolean utahAttackPlayers() {
        return get(UTAH_ATTACK_PLAYERS, true);
    }

    public static boolean utahAttackVillagers() {
        return get(UTAH_ATTACK_VILLAGERS, true);
    }

    public static boolean utahNaturalBreeding() {
        return get(UTAH_NATURAL_BREEDING, true);
    }

    public static boolean utahPackCalls() {
        return get(UTAH_PACK_CALLS, true);
    }

    public static boolean utahPinPrey() {
        return get(UTAH_PIN_PREY, true);
    }

    public static boolean utahSickleClaws() {
        return get(UTAH_SICKLE_CLAWS, true);
    }

    public static boolean utahTrapOpportunist() {
        return get(UTAH_TRAP_OPPORTUNIST, true);
    }

    public static boolean utahDominanceFights() {
        return get(UTAH_DOMINANCE_FIGHTS, true);
    }

    public static boolean utahMateDisplay() {
        return get(UTAH_MATE_DISPLAY, true);
    }

    public static boolean utahTaming() {
        return get(UTAH_TAMING, true);
    }

    public static boolean utahRiding() {
        return get(UTAH_RIDING, true);
    }

    public static double utahMaxHealth() {
        return getD(UTAH_MAX_HEALTH, 75.0D);
    }

    public static double utahAttackDamage() {
        return getD(UTAH_ATTACK_DAMAGE, 11.0D);
    }

    public static double utahArmor() {
        return getD(UTAH_ARMOR, 5.0D);
    }

    // ---- [stygimoloch]
    public static boolean stygiNaturalBreeding() {
        return get(STYGI_NATURAL_BREEDING, true);
    }

    public static boolean stygiSpikedRam() {
        return get(STYGI_SPIKED_RAM, true);
    }

    public static boolean stygiBowlingCharge() {
        return get(STYGI_BOWLING_CHARGE, true);
    }

    public static boolean stygiRestlessCaptive() {
        return get(STYGI_RESTLESS_CAPTIVE, true);
    }

    public static boolean stygiCrownDisplay() {
        return get(STYGI_CROWN_DISPLAY, true);
    }

    public static double stygiMaxHealth() {
        return getD(STYGI_MAX_HEALTH, 36.0D);
    }

    public static double stygiAttackDamage() {
        return getD(STYGI_ATTACK_DAMAGE, 6.0D);
    }

    public static double stygiArmor() {
        return getD(STYGI_ARMOR, 3.0D);
    }

    // ---- [brontosaurus]
    public static boolean brontoNaturalBreeding() {
        return get(BRONTO_NATURAL_BREEDING, true);
    }

    public static boolean brontoThunderStomp() {
        return get(BRONTO_THUNDER_STOMP, true);
    }

    public static boolean brontoNeckSlam() {
        return get(BRONTO_NECK_SLAM, true);
    }

    public static boolean brontoNeckSparring() {
        return get(BRONTO_NECK_SPARRING, true);
    }

    public static boolean brontoInfrasoundCall() {
        return get(BRONTO_INFRASOUND_CALL, true);
    }

    public static double brontoMaxHealth() {
        return getD(BRONTO_MAX_HEALTH, 300.0D);
    }

    public static double brontoAttackDamage() {
        return getD(BRONTO_ATTACK_DAMAGE, 16.0D);
    }

    public static double brontoArmor() {
        return getD(BRONTO_ARMOR, 8.0D);
    }

    // ---- [tarbosaurus]
    public static boolean tarboAttackPlayers() {
        return get(TARBO_ATTACK_PLAYERS, true);
    }

    public static boolean tarboAttackVillagers() {
        return get(TARBO_ATTACK_VILLAGERS, true);
    }

    public static boolean tarboNaturalBreeding() {
        return get(TARBO_NATURAL_BREEDING, true);
    }

    public static boolean tarboLockingBite() {
        return get(TARBO_LOCKING_BITE, true);
    }

    public static boolean tarboScentTracking() {
        return get(TARBO_SCENT_TRACKING, true);
    }

    public static boolean tarboTyrantFeud() {
        return get(TARBO_TYRANT_FEUD, true);
    }

    public static double tarboMaxHealth() {
        return getD(TARBO_MAX_HEALTH, 115.0D);
    }

    public static double tarboAttackDamage() {
        return getD(TARBO_ATTACK_DAMAGE, 14.0D);
    }

    public static double tarboArmor() {
        return getD(TARBO_ARMOR, 6.0D);
    }

    // ---- [iguanodon]
    public static boolean iguanoNaturalBreeding() {
        return get(IGUANO_NATURAL_BREEDING, true);
    }

    public static boolean iguanoThumbSpike() {
        return get(IGUANO_THUMB_SPIKE, true);
    }

    public static boolean iguanoStandTogether() {
        return get(IGUANO_STAND_TOGETHER, true);
    }

    public static boolean iguanoMigration() {
        return get(IGUANO_MIGRATION, true);
    }

    public static double iguanoMigrationDays() {
        return getD(IGUANO_MIGRATION_DAYS, 4.0D);
    }

    public static double iguanoMaxHealth() {
        return getD(IGUANO_MAX_HEALTH, 90.0D);
    }

    public static double iguanoAttackDamage() {
        return getD(IGUANO_ATTACK_DAMAGE, 9.0D);
    }

    public static double iguanoArmor() {
        return getD(IGUANO_ARMOR, 4.0D);
    }

    // ---- [flying_mounts]
    public static boolean flymountQuetzTaming() {
        return get(FLYMOUNT_QUETZ_TAMING, true);
    }

    public static boolean flymountQuetzRiding() {
        return get(FLYMOUNT_QUETZ_RIDING, true);
    }

    public static boolean flymountTropeoTaming() {
        return get(FLYMOUNT_TROPEO_TAMING, true);
    }

    public static boolean flymountTropeoRiding() {
        return get(FLYMOUNT_TROPEO_RIDING, true);
    }

    public static boolean flymountMogaTaming() {
        return get(FLYMOUNT_MOGA_TAMING, true);
    }

    public static boolean flymountMogaRiding() {
        return get(FLYMOUNT_MOGA_RIDING, true);
    }

    public static boolean flymountTakeOff() {
        return get(FLYMOUNT_TAKE_OFF, true);
    }

    public static double flymountAirborne() {
        return getD(FLYMOUNT_AIRBORNE, 1.0D);
    }

    private static boolean get(ConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    private IndominusConfig() {}
}
