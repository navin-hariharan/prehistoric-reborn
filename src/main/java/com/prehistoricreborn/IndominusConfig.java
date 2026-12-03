package com.prehistoricreborn;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Common config (config/prehistoricreborn-common.toml). Spawn biomes are configured by datapack - see README. */
public final class IndominusConfig {
    public static final ModConfigSpec SPEC;
    // [swimming] (entity/swim: the real swimmers)
    private static final ModConfigSpec.BooleanValue SWIM_REAL;
    private static final ModConfigSpec.BooleanValue SWIM_DIVING;
    private static final ModConfigSpec.DoubleValue SWIM_SPINO_SPEED;
    private static final ModConfigSpec.DoubleValue SWIM_FISH_EATER_SPEED;
    private static final ModConfigSpec.DoubleValue SWIM_HADROSAUR_SPEED;
    private static final ModConfigSpec.DoubleValue SWIM_SAUROPOD_SPEED;
    private static final ModConfigSpec.DoubleValue SWIM_OTHER_SPEED;
    private static final ModConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue BREAK_LEAVES;
    private static final ModConfigSpec.BooleanValue MOVE_SMART;
    private static final ModConfigSpec.BooleanValue MOVE_LEAPING;
    private static final ModConfigSpec.BooleanValue MOVE_CRASH;
    private static final ModConfigSpec.IntValue MOVE_BUDGET;
    private static final ModConfigSpec.IntValue MOVE_NODES;
    private static final ModConfigSpec.BooleanValue SMASH_BLOCKS;
    private static final ModConfigSpec.BooleanValue NATURAL_BREEDING;
    private static final ModConfigSpec.IntValue HEARING_RANGE;
    private static final ModConfigSpec.IntValue EXPLOSION_HEARING_RANGE;
    private static final ModConfigSpec.DoubleValue MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue ARMOR;
    private static final ModConfigSpec.BooleanValue TREX_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue TREX_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue TREX_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue TREX_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue TREX_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue TREX_ARMOR;
    private static final ModConfigSpec.BooleanValue SCORP_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue SCORP_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue SCORP_PARTHENOGENESIS;
    private static final ModConfigSpec.BooleanValue SCORP_CLIMBING;
    private static final ModConfigSpec.BooleanValue SCORP_SPINE_STRIKE;
    private static final ModConfigSpec.DoubleValue SCORP_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SCORP_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SCORP_ARMOR;
    private static final ModConfigSpec.BooleanValue DREX_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue DREX_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue DREX_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue DREX_LIGHT_ATTRACTION;
    private static final ModConfigSpec.BooleanValue DREX_GRAB;
    private static final ModConfigSpec.DoubleValue DREX_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DREX_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DREX_ARMOR;
    private static final ModConfigSpec.BooleanValue RAPHUS_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue RAPHUS_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue RAPHUS_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue RAPHUS_BEAK_CRUSH;
    private static final ModConfigSpec.BooleanValue RAPHUS_HOOK_TOSS;
    private static final ModConfigSpec.BooleanValue RAPHUS_FEATHER_DISPLAY;
    private static final ModConfigSpec.BooleanValue RAPHUS_CLUMSY_CHARGE;
    private static final ModConfigSpec.BooleanValue RAPHUS_FRUIT_LURE;
    private static final ModConfigSpec.DoubleValue RAPHUS_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue RAPHUS_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue RAPHUS_ARMOR;
    private static final ModConfigSpec.BooleanValue VREX_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue VREX_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue VREX_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue VREX_LURKING;
    private static final ModConfigSpec.BooleanValue VREX_JAW_GRAB;
    private static final ModConfigSpec.BooleanValue VREX_SCENT_TRACKING;
    private static final ModConfigSpec.DoubleValue VREX_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue VREX_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue VREX_ARMOR;
    private static final ModConfigSpec.BooleanValue INDO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue INDO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue INDO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue INDO_OPENS_DOORS;
    private static final ModConfigSpec.BooleanValue INDO_TRICKS;
    private static final ModConfigSpec.BooleanValue INDO_FEIGN_DEATH;
    private static final ModConfigSpec.BooleanValue INDO_LASER;
    private static final ModConfigSpec.BooleanValue INDO_NO_SLEEP;
    private static final ModConfigSpec.DoubleValue INDO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue INDO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue INDO_ARMOR;
    private static final ModConfigSpec.BooleanValue DILO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue DILO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue DILO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue DILO_SPIT;
    private static final ModConfigSpec.BooleanValue DILO_SCREEN_SPLAT;
    private static final ModConfigSpec.BooleanValue DILO_PACK_CALLS;
    private static final ModConfigSpec.DoubleValue DILO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DILO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DILO_ARMOR;
    private static final ModConfigSpec.BooleanValue RAPTOR_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue RAPTOR_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue RAPTOR_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue RAPTOR_PACK_CALLS;
    private static final ModConfigSpec.BooleanValue RAPTOR_OPENS_DOORS;
    private static final ModConfigSpec.DoubleValue RAPTOR_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue RAPTOR_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue RAPTOR_ARMOR;
    private static final ModConfigSpec.BooleanValue BARY_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue BARY_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue BARY_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue BARY_FISHING;
    private static final ModConfigSpec.BooleanValue BARY_SIBLING_PACK;
    private static final ModConfigSpec.DoubleValue BARY_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue BARY_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue BARY_ARMOR;
    private static final ModConfigSpec.BooleanValue GIGA_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue GIGA_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue GIGA_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue GIGA_TERRITORIAL;
    private static final ModConfigSpec.BooleanValue GIGA_RIVALRY;
    private static final ModConfigSpec.BooleanValue GIGA_LACERATION;
    private static final ModConfigSpec.BooleanValue GIGA_SCENT_TRACKING;
    private static final ModConfigSpec.BooleanValue GIGA_STOMP_SHOCKWAVE;
    private static final ModConfigSpec.BooleanValue GIGA_FLARE_DISTRACTION;
    private static final ModConfigSpec.DoubleValue GIGA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue GIGA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue GIGA_ARMOR;
    private static final ModConfigSpec.BooleanValue SPINO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue SPINO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue SPINO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue SPINO_REX_RIVALRY;
    private static final ModConfigSpec.BooleanValue SPINO_WATER_AMBUSH;
    private static final ModConfigSpec.BooleanValue SPINO_FISHING;
    private static final ModConfigSpec.DoubleValue SPINO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SPINO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SPINO_ARMOR;
    private static final ModConfigSpec.BooleanValue CARNO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue CARNO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue CARNO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue CARNO_CAMOUFLAGE;
    private static final ModConfigSpec.BooleanValue CARNO_PAIR_HUNTING;
    private static final ModConfigSpec.DoubleValue CARNO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue CARNO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue CARNO_ARMOR;
    private static final ModConfigSpec.BooleanValue ALLO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue ALLO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue ALLO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue ALLO_HATCHET_BITE;
    private static final ModConfigSpec.BooleanValue ALLO_GROUP_HUNTING;
    private static final ModConfigSpec.BooleanValue ALLO_CAMP_RAIDS;
    private static final ModConfigSpec.BooleanValue ALLO_STAMPEDE;
    private static final ModConfigSpec.DoubleValue ALLO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue ALLO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue ALLO_ARMOR;
    private static final ModConfigSpec.BooleanValue CERATO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue CERATO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue CERATO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue CERATO_WATER_AMBUSH;
    private static final ModConfigSpec.BooleanValue CERATO_FISHING;
    private static final ModConfigSpec.BooleanValue CERATO_BLADE_TEETH;
    private static final ModConfigSpec.BooleanValue CERATO_OSTEODERMS;
    private static final ModConfigSpec.BooleanValue CERATO_RIVALRY;
    private static final ModConfigSpec.BooleanValue CERATO_FEARS_SPINOSAURUS;
    private static final ModConfigSpec.BooleanValue CERATO_FEARS_LAVA;
    private static final ModConfigSpec.BooleanValue CERATO_STAMPEDE;
    private static final ModConfigSpec.BooleanValue CERATO_CALM_WHEN_FED;
    private static final ModConfigSpec.DoubleValue CERATO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue CERATO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue CERATO_ARMOR;
    private static final ModConfigSpec.BooleanValue HERRERA_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue HERRERA_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue HERRERA_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue HERRERA_POUNCE;
    private static final ModConfigSpec.BooleanValue HERRERA_JAW_GRIP;
    private static final ModConfigSpec.BooleanValue HERRERA_HAND_CLAWS;
    private static final ModConfigSpec.BooleanValue HERRERA_COVER_AMBUSH;
    private static final ModConfigSpec.BooleanValue HERRERA_NIGHT_HUNTER;
    private static final ModConfigSpec.BooleanValue HERRERA_SOLITARY;
    private static final ModConfigSpec.BooleanValue SMILO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue SMILO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue SMILO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue SMILO_POUNCE;
    private static final ModConfigSpec.BooleanValue SMILO_PIN_AND_STAB;
    private static final ModConfigSpec.BooleanValue SMILO_SABRE_BLEEDING;
    private static final ModConfigSpec.BooleanValue SMILO_BROKEN_SABRES;
    private static final ModConfigSpec.BooleanValue SMILO_COVER_AMBUSH;
    private static final ModConfigSpec.BooleanValue SMILO_PRIDES;
    private static final ModConfigSpec.BooleanValue SMILO_PRIDE_HUNTING;
    private static final ModConfigSpec.BooleanValue SMILO_PRIDE_CARE;
    private static final ModConfigSpec.BooleanValue SMILO_COLD_ADAPTED;
    private static final ModConfigSpec.DoubleValue SMILO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SMILO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SMILO_ARMOR;
    private static final ModConfigSpec.DoubleValue HERRERA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue HERRERA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue HERRERA_ARMOR;
    private static final ModConfigSpec.BooleanValue SUCHO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue SUCHO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue SUCHO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue SUCHO_FISHING;
    private static final ModConfigSpec.BooleanValue SUCHO_WATER_SNAP;
    private static final ModConfigSpec.BooleanValue SUCHO_THUMB_CLAWS;
    private static final ModConfigSpec.BooleanValue SUCHO_GIVES_WAY;
    private static final ModConfigSpec.DoubleValue SUCHO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SUCHO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SUCHO_ARMOR;
    private static final ModConfigSpec.BooleanValue TRIKE_TERRITORIAL;
    private static final ModConfigSpec.DoubleValue TRIKE_WARN_RADIUS;
    private static final ModConfigSpec.BooleanValue TRIKE_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue TRIKE_SICKNESS;
    private static final ModConfigSpec.DoubleValue TRIKE_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue TRIKE_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue TRIKE_ARMOR;
    private static final ModConfigSpec.BooleanValue GALLI_STAMPEDE;
    private static final ModConfigSpec.BooleanValue GALLI_TRAMPLE;
    private static final ModConfigSpec.DoubleValue GALLI_TRAMPLE_DAMAGE;
    private static final ModConfigSpec.BooleanValue GALLI_PACE_RIDERS;
    private static final ModConfigSpec.BooleanValue GALLI_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue GALLI_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue GALLI_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue GALLI_ARMOR;
    private static final ModConfigSpec.BooleanValue PACHY_TERRITORIAL;
    private static final ModConfigSpec.DoubleValue PACHY_WARN_RADIUS;
    private static final ModConfigSpec.DoubleValue PACHY_RAM_KNOCKBACK;
    private static final ModConfigSpec.BooleanValue PACHY_RAM_VEHICLES;
    private static final ModConfigSpec.BooleanValue PACHY_RAM_WALLS;
    private static final ModConfigSpec.BooleanValue PACHY_CONTESTS;
    private static final ModConfigSpec.DoubleValue PACHY_DOME_PROTECTION;
    private static final ModConfigSpec.BooleanValue PACHY_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue PACHY_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue PACHY_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue PACHY_ARMOR;
    private static final ModConfigSpec.BooleanValue PACHY_BARRIER_RAM;
    private static final ModConfigSpec.IntValue PACHY_GRUDGE_SECONDS;
    private static final ModConfigSpec.BooleanValue PACHY_TAUNT_BY_PROJECTILES;
    private static final ModConfigSpec.BooleanValue PACHY_HEARS_NOISES;
    private static final ModConfigSpec.IntValue PACHY_NOISE_RANGE;
    private static final ModConfigSpec.IntValue PACHY_NOISE_CALL_COOLDOWN;
    private static final ModConfigSpec.BooleanValue PACHY_RAM_IRON_DOORS;
    private static final ModConfigSpec.DoubleValue PACHY_BARRIER_TOUGHNESS;
    private static final ModConfigSpec.BooleanValue PACHY_BARRIER_DROPS;
    private static final ModConfigSpec.IntValue PACHY_FUTILE_RAMS;
    private static final ModConfigSpec.BooleanValue THERI_TERRITORIAL;
    private static final ModConfigSpec.DoubleValue THERI_WARN_RADIUS;
    private static final ModConfigSpec.BooleanValue THERI_MOVEMENT_VISION;
    private static final ModConfigSpec.BooleanValue THERI_CLAWS_BLEED;
    private static final ModConfigSpec.BooleanValue THERI_IMPALE;
    private static final ModConfigSpec.BooleanValue THERI_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue THERI_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue THERI_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue THERI_ARMOR;
    private static final ModConfigSpec.BooleanValue STEGO_GUARDS_CALVES;
    private static final ModConfigSpec.DoubleValue STEGO_WARN_RADIUS;
    private static final ModConfigSpec.BooleanValue STEGO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue STEGO_STARTLE;
    private static final ModConfigSpec.BooleanValue STEGO_PLATE_FLUSH;
    private static final ModConfigSpec.BooleanValue STEGO_THAGOMIZER_BLEEDS;
    private static final ModConfigSpec.BooleanValue STEGO_SICKNESS;
    private static final ModConfigSpec.DoubleValue STEGO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue STEGO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue STEGO_ARMOR;
    private static final ModConfigSpec.BooleanValue STYRACO_TERRITORIAL;
    private static final ModConfigSpec.DoubleValue STYRACO_WARN_RADIUS;
    private static final ModConfigSpec.BooleanValue STYRACO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue STYRACO_CALF_RING;
    private static final ModConfigSpec.BooleanValue STYRACO_SPIKED_FRILL;
    private static final ModConfigSpec.DoubleValue STYRACO_SPIKE_DAMAGE;
    private static final ModConfigSpec.BooleanValue STYRACO_GORE_BLEEDS;
    private static final ModConfigSpec.BooleanValue STYRACO_INTIMIDATION;
    private static final ModConfigSpec.BooleanValue STYRACO_MIXED_HERDS;
    private static final ModConfigSpec.DoubleValue STYRACO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue STYRACO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue STYRACO_ARMOR;
    private static final ModConfigSpec.BooleanValue SINO_TERRITORIAL;
    private static final ModConfigSpec.DoubleValue SINO_WARN_RADIUS;
    private static final ModConfigSpec.BooleanValue SINO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue SINO_CALF_RING;
    private static final ModConfigSpec.BooleanValue SINO_FOOD_CALMS;
    private static final ModConfigSpec.BooleanValue SINO_CURIOUS;
    private static final ModConfigSpec.BooleanValue SINO_BREAK_FREE;
    private static final ModConfigSpec.BooleanValue SINO_CROWN_SHIELD;
    private static final ModConfigSpec.BooleanValue SINO_STAMPEDE;
    private static final ModConfigSpec.BooleanValue SINO_FEARS_FIRE;
    private static final ModConfigSpec.BooleanValue SINO_MIXED_HERDS;
    private static final ModConfigSpec.DoubleValue SINO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SINO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SINO_ARMOR;
    private static final ModConfigSpec.BooleanValue ANKY_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue ANKY_HUNKER;
    private static final ModConfigSpec.BooleanValue ANKY_CAN_BE_FLIPPED;
    private static final ModConfigSpec.BooleanValue ANKY_CLUB_BREAKS_BONES;
    private static final ModConfigSpec.BooleanValue ANKY_STAMPEDE;
    private static final ModConfigSpec.BooleanValue ANKY_CLUB_CONTESTS;
    private static final ModConfigSpec.DoubleValue ANKY_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue ANKY_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue ANKY_ARMOR;
    private static final ModConfigSpec.DoubleValue HADRO_ALARM_RADIUS;
    private static final ModConfigSpec.BooleanValue HADRO_ALARM_MESSAGES;
    private static final ModConfigSpec.BooleanValue HADRO_TRAMPLE;
    private static final ModConfigSpec.BooleanValue PARA_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue PARA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue PARA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue PARA_ARMOR;
    private static final ModConfigSpec.BooleanValue CORY_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue CORY_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue CORY_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue CORY_ARMOR;
    private static final ModConfigSpec.DoubleValue CORY_BOOM_RADIUS;
    private static final ModConfigSpec.BooleanValue CORY_CREST_DISPLAY;
    private static final ModConfigSpec.BooleanValue CORY_WATER_REFUGE;
    private static final ModConfigSpec.BooleanValue EDMONTO_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue EDMONTO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue EDMONTO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue EDMONTO_ARMOR;
    private static final ModConfigSpec.BooleanValue EDMONTO_COMB_DISPLAY;
    private static final ModConfigSpec.BooleanValue EDMONTO_STANDOFF;
    private static final ModConfigSpec.DoubleValue EDMONTO_TAIL_BITE;
    private static final ModConfigSpec.BooleanValue EDMONTO_MIGRATION;
    private static final ModConfigSpec.DoubleValue EDMONTO_MIGRATION_DAYS;
    private static final ModConfigSpec.DoubleValue EDMONTO_MIGRATION_DISTANCE;
    private static final ModConfigSpec.BooleanValue EDMONTO_WATER_REFUGE;
    private static final ModConfigSpec.BooleanValue LAMBEO_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue LAMBEO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue LAMBEO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue LAMBEO_ARMOR;
    private static final ModConfigSpec.BooleanValue LAMBEO_SENTINELS;
    private static final ModConfigSpec.DoubleValue LAMBEO_SENTINEL_RANGE;
    private static final ModConfigSpec.IntValue LAMBEO_SENTINEL_HERD;
    private static final ModConfigSpec.IntValue LAMBEO_WATCH_SECONDS;
    private static final ModConfigSpec.BooleanValue LAMBEO_MOBBING;
    private static final ModConfigSpec.BooleanValue LAMBEO_WATER_REFUGE;
    private static final ModConfigSpec.BooleanValue SAUROPOD_REARING;
    private static final ModConfigSpec.BooleanValue SAUROPOD_SNEEZE;
    private static final ModConfigSpec.BooleanValue SAUROPOD_TRAMPLE;
    private static final ModConfigSpec.BooleanValue BRACHIO_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue BRACHIO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue BRACHIO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue BRACHIO_ARMOR;
    private static final ModConfigSpec.BooleanValue DIPLO_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue DIPLO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DIPLO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DIPLO_ARMOR;
    private static final ModConfigSpec.BooleanValue DIPLO_WHIP_CRACK;
    private static final ModConfigSpec.BooleanValue DIPLO_WARNING_CRACK;
    private static final ModConfigSpec.BooleanValue DIPLO_SWEEP_FEEDING;
    private static final ModConfigSpec.BooleanValue DIPLO_HATCHLINGS_HIDE;
    private static final ModConfigSpec.BooleanValue ANKYDOC_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue ANKYDOC_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue ANKYDOC_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue ANKYDOC_ARMOR;
    private static final ModConfigSpec.BooleanValue ANKYDOC_CLUB_BREAKS_BONES;
    private static final ModConfigSpec.BooleanValue ANKYDOC_SPIKES;
    private static final ModConfigSpec.DoubleValue ANKYDOC_SPIKE_DAMAGE;
    private static final ModConfigSpec.BooleanValue ANKYDOC_WARNING_SWING;
    private static final ModConfigSpec.BooleanValue ANKYDOC_GROUND_SHAKE;
    private static final ModConfigSpec.BooleanValue MAMEN_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue MAMEN_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue MAMEN_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue MAMEN_ARMOR;
    private static final ModConfigSpec.BooleanValue MAMEN_REACH_FEEDING;
    private static final ModConfigSpec.BooleanValue MAMEN_TAIL_CLUB;
    private static final ModConfigSpec.BooleanValue MAMEN_SENTINEL;
    private static final ModConfigSpec.BooleanValue MAMEN_ROUNDUP_PANIC;
    private static final ModConfigSpec.BooleanValue MAMEN_CALVES_SHELTER;
    private static final ModConfigSpec.BooleanValue APATO_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue APATO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue APATO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue APATO_ARMOR;
    private static final ModConfigSpec.BooleanValue APATO_TAIL_CRACK;
    private static final ModConfigSpec.BooleanValue APATO_MOURNING;
    private static final ModConfigSpec.BooleanValue APATO_STAMPEDE;
    private static final ModConfigSpec.BooleanValue APATO_CALF_RING;
    private static final ModConfigSpec.BooleanValue CAMARA_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue CAMARA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue CAMARA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue CAMARA_ARMOR;
    private static final ModConfigSpec.BooleanValue CAMARA_MIGRATION;
    private static final ModConfigSpec.BooleanValue CAMARA_TOUGH_DIET;
    private static final ModConfigSpec.BooleanValue CAMARA_HATCHLINGS_HIDE;
    private static final ModConfigSpec.BooleanValue CAMARA_CALF_RING;
    private static final ModConfigSpec.BooleanValue CAMARA_STOMP_BREAKS_BONES;
    private static final ModConfigSpec.BooleanValue NIGER_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue NIGER_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue NIGER_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue NIGER_ARMOR;
    private static final ModConfigSpec.BooleanValue NIGER_MOWING;
    private static final ModConfigSpec.BooleanValue NIGER_SHEDS_TEETH;
    private static final ModConfigSpec.BooleanValue NIGER_WATER_REFUGE;
    private static final ModConfigSpec.BooleanValue DREAD_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue DREAD_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DREAD_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DREAD_ARMOR;
    private static final ModConfigSpec.BooleanValue DREAD_FEARS_NOTHING;
    private static final ModConfigSpec.BooleanValue DREAD_OSTEODERMS;
    private static final ModConfigSpec.BooleanValue DREAD_TAIL_SWIPE;
    private static final ModConfigSpec.BooleanValue DREAD_GROUND_SHAKE;
    private static final ModConfigSpec.BooleanValue DREAD_FOREST_TRAMPLING;
    private static final ModConfigSpec.BooleanValue DREAD_BIG_APPETITE;
    private static final ModConfigSpec.BooleanValue DREAD_THROAT_DISPLAY;
    private static final ModConfigSpec.BooleanValue DREAD_WARM_NESTS;
    private static final ModConfigSpec.BooleanValue MOSA_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue MOSA_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue MOSA_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue MOSA_BREACH;
    private static final ModConfigSpec.BooleanValue MOSA_DRAG_UNDER;
    private static final ModConfigSpec.BooleanValue MOSA_BOATS;
    private static final ModConfigSpec.BooleanValue MOSA_BREAK_BOATS;
    private static final ModConfigSpec.BooleanValue MOSA_BLOOD_SCENT;
    private static final ModConfigSpec.BooleanValue MOSA_STRANDING;
    private static final ModConfigSpec.DoubleValue MOSA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue MOSA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue MOSA_ARMOR;
    private static final ModConfigSpec.BooleanValue MOSA_AMBUSH;
    private static final ModConfigSpec.BooleanValue MOSA_EDGE_LUNGE;
    private static final ModConfigSpec.DoubleValue MOSA_LEAP_CHANCE;
    private static final ModConfigSpec.DoubleValue MOSA_AMBUSH_DAMAGE;
    private static final ModConfigSpec.DoubleValue MOSA_PLAYER_HIT_CAP;
    private static final ModConfigSpec.DoubleValue MOSA_DRAG_SECONDS;
    private static final ModConfigSpec.BooleanValue DUNK_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue DUNK_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue DUNK_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue DUNK_ARMOUR_CRUSH;
    private static final ModConfigSpec.BooleanValue DUNK_SHIELD_BREAK;
    private static final ModConfigSpec.BooleanValue DUNK_SUCTION;
    private static final ModConfigSpec.BooleanValue DUNK_ARMOURED_HEAD;
    private static final ModConfigSpec.BooleanValue DUNK_BITE_BOATS;
    private static final ModConfigSpec.BooleanValue DUNK_BOLUSES;
    private static final ModConfigSpec.BooleanValue DUNK_CANNIBALISM;
    private static final ModConfigSpec.BooleanValue DUNK_SUFFOCATES;
    private static final ModConfigSpec.DoubleValue DUNK_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DUNK_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DUNK_ARMOR;
    private static final ModConfigSpec.BooleanValue TEMP_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue TEMP_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue TEMP_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue TEMP_FLIGHT;
    private static final ModConfigSpec.BooleanValue TEMP_PACK_CALLS;
    private static final ModConfigSpec.BooleanValue TEMP_SNATCH;
    private static final ModConfigSpec.BooleanValue TEMP_SNATCH_PLAYERS;
    private static final ModConfigSpec.DoubleValue TEMP_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue TEMP_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue TEMP_ARMOR;
    private static final ModConfigSpec.BooleanValue COMPY_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue COMPY_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue COMPY_TAMING;
    private static final ModConfigSpec.BooleanValue COMPY_VENOM;
    private static final ModConfigSpec.BooleanValue COMPY_FETCH;
    private static final ModConfigSpec.BooleanValue COMPY_SENTINEL;
    private static final ModConfigSpec.BooleanValue COMPY_HOARDING;
    private static final ModConfigSpec.DoubleValue COMPY_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue COMPY_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue COMPY_ARMOR;
    private static final ModConfigSpec.BooleanValue HYPSI_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue HYPSI_TAMING;
    private static final ModConfigSpec.BooleanValue HYPSI_ZIGZAG;
    private static final ModConfigSpec.BooleanValue HYPSI_HERD_ALARM;
    private static final ModConfigSpec.BooleanValue HYPSI_RUNNING_MATE;
    private static final ModConfigSpec.BooleanValue HYPSI_FORAGING;
    private static final ModConfigSpec.BooleanValue HYPSI_PATHFINDER;
    private static final ModConfigSpec.BooleanValue HYPSI_CROP_RAIDING;
    private static final ModConfigSpec.DoubleValue HYPSI_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue HYPSI_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue HYPSI_ARMOR;
    private static final ModConfigSpec.BooleanValue MICRO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue MICRO_TAMING;
    private static final ModConfigSpec.BooleanValue MICRO_GLIDING;
    private static final ModConfigSpec.BooleanValue MICRO_CLIMBING;
    private static final ModConfigSpec.BooleanValue MICRO_SHOULDER;
    private static final ModConfigSpec.BooleanValue MICRO_OWNER_GLIDE;
    private static final ModConfigSpec.BooleanValue MICRO_SCOUT;
    private static final ModConfigSpec.BooleanValue MICRO_HOARDING;
    private static final ModConfigSpec.BooleanValue MICRO_LANTERNS;
    private static final ModConfigSpec.DoubleValue MICRO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue MICRO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue MICRO_ARMOR;
    private static final ModConfigSpec.BooleanValue PROTO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue PROTO_TAMING;
    private static final ModConfigSpec.BooleanValue PROTO_BEAK_LOCK;
    private static final ModConfigSpec.BooleanValue PROTO_GUARD;
    private static final ModConfigSpec.BooleanValue PROTO_DIGGING;
    private static final ModConfigSpec.BooleanValue PROTO_EXCAVATING;
    private static final ModConfigSpec.BooleanValue PROTO_GRAZING;
    private static final ModConfigSpec.DoubleValue PROTO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue PROTO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue PROTO_ARMOR;
    private static final ModConfigSpec.BooleanValue MICROCERA_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue MICROCERA_TAMING;
    private static final ModConfigSpec.BooleanValue MICROCERA_SCATTER;
    private static final ModConfigSpec.BooleanValue MICROCERA_LITTER;
    private static final ModConfigSpec.BooleanValue MICROCERA_FORAGING;
    private static final ModConfigSpec.BooleanValue MICROCERA_PICK_FLOWERS;
    private static final ModConfigSpec.BooleanValue MICROCERA_EARLY_WARNING;
    private static final ModConfigSpec.BooleanValue MICROCERA_DECOY;
    private static final ModConfigSpec.DoubleValue MICROCERA_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue MICROCERA_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue MICROCERA_ARMOR;
    private static final ModConfigSpec.BooleanValue PTERO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue PTERO_SNATCH;
    private static final ModConfigSpec.BooleanValue PTERO_SNATCH_PLAYERS;
    private static final ModConfigSpec.BooleanValue PTERO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue PTERO_TAMING;
    private static final ModConfigSpec.BooleanValue PTERO_RIDING;
    private static final ModConfigSpec.BooleanValue PTERO_SAFE_DISMOUNT;
    private static final ModConfigSpec.BooleanValue PTERO_FISHING;
    private static final ModConfigSpec.DoubleValue PTERO_STAMINA;
    private static final ModConfigSpec.DoubleValue PTERO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue PTERO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue PTERO_ARMOR;
    private static final ModConfigSpec.BooleanValue QUETZ_ATTACK_AIRCRAFT;
    private static final ModConfigSpec.BooleanValue QUETZ_BREAK_ELYTRA;
    private static final ModConfigSpec.BooleanValue QUETZ_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue QUETZ_SWALLOW_WHOLE;
    private static final ModConfigSpec.BooleanValue QUETZ_DISPLAYS;
    private static final ModConfigSpec.BooleanValue QUETZ_SNATCH;
    private static final ModConfigSpec.BooleanValue QUETZ_SNATCH_PLAYERS;
    private static final ModConfigSpec.BooleanValue QUETZ_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue QUETZ_SOARING_RANGE;
    private static final ModConfigSpec.DoubleValue QUETZ_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue QUETZ_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue QUETZ_ARMOR;
    private static final ModConfigSpec.BooleanValue DIMORPH_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue DIMORPH_FLOCK_MOBBING;
    private static final ModConfigSpec.BooleanValue DIMORPH_TACKLE;
    private static final ModConfigSpec.BooleanValue DIMORPH_FLIGHT;
    private static final ModConfigSpec.BooleanValue DIMORPH_CLIMBING;
    private static final ModConfigSpec.BooleanValue DIMORPH_FISHING;
    private static final ModConfigSpec.BooleanValue DIMORPH_SNATCH;
    private static final ModConfigSpec.DoubleValue DIMORPH_STAMINA_COST;
    private static final ModConfigSpec.BooleanValue DIMORPH_NATURAL_BREEDING;
    private static final ModConfigSpec.DoubleValue DIMORPH_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DIMORPH_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DIMORPH_ARMOR;
    private static final ModConfigSpec.BooleanValue OVI_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue OVI_TAMING;
    private static final ModConfigSpec.BooleanValue OVI_RAID_NESTS;
    private static final ModConfigSpec.BooleanValue OVI_FLOCK_CALLS;
    private static final ModConfigSpec.BooleanValue OVI_FEATHERS;
    private static final ModConfigSpec.DoubleValue OVI_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue OVI_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue OVI_ARMOR;
    private static final ModConfigSpec.BooleanValue DIMETRO_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue DIMETRO_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue DIMETRO_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue DIMETRO_SUN_WARMTH;
    private static final ModConfigSpec.BooleanValue DIMETRO_SAIL_DISPLAY;
    private static final ModConfigSpec.DoubleValue DIMETRO_TERRITORY_RADIUS;
    private static final ModConfigSpec.BooleanValue DIMETRO_AMBUSH;
    private static final ModConfigSpec.BooleanValue DIMETRO_FISHING;
    private static final ModConfigSpec.BooleanValue DIMETRO_TWO_KINDS_OF_TEETH;
    private static final ModConfigSpec.BooleanValue DIMETRO_CANNIBALISM;
    private static final ModConfigSpec.BooleanValue DIMETRO_HUDDLE;
    private static final ModConfigSpec.DoubleValue DIMETRO_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue DIMETRO_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue DIMETRO_ARMOR;
    // [spinoraptor]
    private static final ModConfigSpec.BooleanValue SPINOR_ATTACK_PLAYERS;
    private static final ModConfigSpec.BooleanValue SPINOR_ATTACK_VILLAGERS;
    private static final ModConfigSpec.BooleanValue SPINOR_NATURAL_BREEDING;
    private static final ModConfigSpec.BooleanValue SPINOR_PACK_CALLS;
    private static final ModConfigSpec.BooleanValue SPINOR_FISHING;
    private static final ModConfigSpec.BooleanValue SPINOR_SAIL_DISPLAY;
    private static final ModConfigSpec.BooleanValue SPINOR_SICKLE_CLAWS;
    private static final ModConfigSpec.BooleanValue SPINOR_TOUGH_HIDE;
    private static final ModConfigSpec.BooleanValue SPINOR_SOCIAL_NEEDS;
    private static final ModConfigSpec.DoubleValue SPINOR_LONELY_MINUTES;
    private static final ModConfigSpec.BooleanValue SPINOR_BREAK_OUT;
    private static final ModConfigSpec.DoubleValue SPINOR_MAX_HEALTH;
    private static final ModConfigSpec.DoubleValue SPINOR_ATTACK_DAMAGE;
    private static final ModConfigSpec.DoubleValue SPINOR_ARMOR;
    private static final ModConfigSpec.BooleanValue FOOD_CHAIN;
    private static final ModConfigSpec.BooleanValue FC_HUNT_VANILLA;
    private static final ModConfigSpec.BooleanValue FC_FIGHT_HOSTILES;
    private static final ModConfigSpec.BooleanValue FC_VANILLA_REACT;
    private static final ModConfigSpec.BooleanValue FC_VILLAGERS_PREY;
    private static final ModConfigSpec.BooleanValue FC_FLIERS_MONSTERS;
    private static final ModConfigSpec.BooleanValue AGG_CARNIVORES_PLAYERS;
    private static final ModConfigSpec.IntValue AGG_SMALL_PACK;
    private static final ModConfigSpec.DoubleValue AGG_SMALL_HURT;
    private static final ModConfigSpec.DoubleValue AGG_STEALTH_FORGET;
    // [prey] (entity.sound.SoundResponse / PreyFright: what the prey and the big plant-eaters do about sounds)
    private static final ModConfigSpec.BooleanValue PREY_FLEE_SOUNDS;
    private static final ModConfigSpec.DoubleValue PREY_FLEE_MIN;
    private static final ModConfigSpec.DoubleValue PREY_FLEE_MAX;
    private static final ModConfigSpec.DoubleValue PREY_CALM_SECONDS;
    private static final ModConfigSpec.DoubleValue PREY_ALARM_COOLDOWN;
    private static final ModConfigSpec.BooleanValue PREY_HERD_ALARM;
    private static final ModConfigSpec.BooleanValue VERBOSE_LOGGING;
    private static final ModConfigSpec.BooleanValue HUNT_PACK;
    private static final ModConfigSpec.BooleanValue HUNT_INTERCEPT;
    private static final ModConfigSpec.BooleanValue HUNT_CORNERING;
    private static final ModConfigSpec.BooleanValue HUNT_SMART_PREY;
    private static final ModConfigSpec.DoubleValue HUNT_SEARCH_SECONDS;
    private static final ModConfigSpec.DoubleValue HUNT_SIEGE_SECONDS;
    private static final ModConfigSpec.BooleanValue HUNT_DEBUG_LOG;
    private static final ModConfigSpec.BooleanValue GIVE_HANDBOOK;
    private static final ModConfigSpec.BooleanValue DEBUG_TO_LATEST_LOG;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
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
        DILO_SCREEN_SPLAT = b.comment("Whether a player hit by the venom sees it splattered and dripping down the screen (client side).")
                .define("screenSplat", true);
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
        b.push("oviraptor");
        OVI_NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own, build a nest and lay eggs.")
                .define("naturalBreeding", true);
        OVI_TAMING = b.comment("Whether players can tame one by feeding it eggs (about 1 in 3 eggs works).").define("taming", true);
        OVI_RAID_NESTS = b.comment("Whether wild ones steal from turtle nests and from other dinosaurs' eggs (they always take dropped",
                "eggs and pester chickens for theirs; tamed ones never raid nests).").define("raidNests", true);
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
        b.push("logging");
        VERBOSE_LOGGING = b.comment("Log the detailed AI trace (sounds heard and reactions, sightings, states, actions, attacks, hunt",
                "phases, goals...) to logs/debug.log. Off by default: it writes constantly while animals are about. Turn it on to",
                "report a bug. Important events always go to logs/latest.log.").define("verboseLogging", false);
        DEBUG_TO_LATEST_LOG = b.comment("Also write the detailed trace to logs/latest.log (useful if debug.log is disabled). Very chatty.")
                .define("debugToLatestLog", false);
        b.pop();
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

    public static boolean diloScreenSplat() {
        return get(DILO_SCREEN_SPLAT, true);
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

    private static double getD(ModConfigSpec.DoubleValue value, double fallback) {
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

    private static boolean get(ModConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    private IndominusConfig() {}
}
