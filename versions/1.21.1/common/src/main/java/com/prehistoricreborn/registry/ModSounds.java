package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, PrehistoricReborn.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_AMBIENT = register("entity.indominus_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_HURT = register("entity.indominus_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_DEATH = register("entity.indominus_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_ROAR = register("entity.indominus_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_ATTACK = register("entity.indominus_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_CHIRP = register("entity.indominus_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_RUMBLE = register("entity.indominus_rex.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_HISS = register("entity.indominus_rex.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_SNARL = register("entity.indominus_rex.snarl");
    /** Heavy footfalls, played client-side on each foot plant (synced with the walk / run animation). */
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_STEP = register("entity.indominus_rex.step");
    /** Slow heartbeat, looped client-side while it rests or heals (see client/IndominusHeartbeatSound). */
    public static final DeferredHolder<SoundEvent, SoundEvent> INDOMINUS_HEARTBEAT = register("entity.indominus_rex.heartbeat");

    // ---- Tyrannosaurus rex (its footsteps use the same big-theropod footfall recordings; heartbeat is shared)
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_AMBIENT = register("entity.tyrannosaurus_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_HURT = register("entity.tyrannosaurus_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_DEATH = register("entity.tyrannosaurus_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_ROAR = register("entity.tyrannosaurus_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_ATTACK = register("entity.tyrannosaurus_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_CHIRP = register("entity.tyrannosaurus_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_RUMBLE = register("entity.tyrannosaurus_rex.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_SNARL = register("entity.tyrannosaurus_rex.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREX_STEP = register("entity.tyrannosaurus_rex.step");
    // Tarbosaurus (made from the T. rex recordings, a little higher; its own sniff and locked-bite growl)
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_AMBIENT = register("entity.tarbosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_ROAR = register("entity.tarbosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_ATTACK = register("entity.tarbosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_SNARL = register("entity.tarbosaurus.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_RUMBLE = register("entity.tarbosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_HURT = register("entity.tarbosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_DEATH = register("entity.tarbosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_CHIRP = register("entity.tarbosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_SNIFF = register("entity.tarbosaurus.sniff");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_GRIP = register("entity.tarbosaurus.grip");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARBO_STEP = register("entity.tarbosaurus.step");

    // ---- Scorpios rex (reworked Indominus recordings, as in the series, plus its laboured breathing)
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_AMBIENT = register("entity.scorpios_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_BREATH = register("entity.scorpios_rex.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_HURT = register("entity.scorpios_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_DEATH = register("entity.scorpios_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_ROAR = register("entity.scorpios_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_ATTACK = register("entity.scorpios_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_HISS = register("entity.scorpios_rex.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_SNARL = register("entity.scorpios_rex.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_CHIRP = register("entity.scorpios_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_STEP = register("entity.scorpios_rex.step");
    /** The whip-crack of the spine strike as the quills fly. */
    public static final DeferredHolder<SoundEvent, SoundEvent> SCORPIOS_SPINE = register("entity.scorpios_rex.spine");

    // ---- Distortus rex (its roar, and calls cut and reworked from it)
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_ROAR = register("entity.distortus_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_AMBIENT = register("entity.distortus_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_BREATH = register("entity.distortus_rex.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_HURT = register("entity.distortus_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_DEATH = register("entity.distortus_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_ATTACK = register("entity.distortus_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_SNARL = register("entity.distortus_rex.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_CHIRP = register("entity.distortus_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREX_STEP = register("entity.distortus_rex.step");

    // ---- Raphus rex (the DodoRex recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_ROAR = register("entity.raphus_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_AMBIENT = register("entity.raphus_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_CALL = register("entity.raphus_rex.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_THREAT = register("entity.raphus_rex.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_GROWL = register("entity.raphus_rex.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_BREATH = register("entity.raphus_rex.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_ATTACK = register("entity.raphus_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_HURT = register("entity.raphus_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_DEATH = register("entity.raphus_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_CHIRP = register("entity.raphus_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPHUS_STEP = register("entity.raphus_rex.step");

    // ---- Vastatosaurus rex (deeper, raspier calls reworked from the T. rex recordings; a bone crunch)
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_ROAR = register("entity.vastatosaurus_rex.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_AMBIENT = register("entity.vastatosaurus_rex.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_RUMBLE = register("entity.vastatosaurus_rex.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_HURT = register("entity.vastatosaurus_rex.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_DEATH = register("entity.vastatosaurus_rex.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_ATTACK = register("entity.vastatosaurus_rex.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_SNARL = register("entity.vastatosaurus_rex.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_CHIRP = register("entity.vastatosaurus_rex.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_CRUNCH = register("entity.vastatosaurus_rex.crunch");
    public static final DeferredHolder<SoundEvent, SoundEvent> VREX_STEP = register("entity.vastatosaurus_rex.step");

    // ---- Indoraptor (shrill, raptor-like calls reworked from the T. rex recordings; claws, a door, the laser unit)
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_ROAR = register("entity.indoraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_AMBIENT = register("entity.indoraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_HURT = register("entity.indoraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_DEATH = register("entity.indoraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_ATTACK = register("entity.indoraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_SNARL = register("entity.indoraptor.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_CHIRP = register("entity.indoraptor.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_STEP = register("entity.indoraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_STEP_RUN = register("entity.indoraptor.step_run");
    /** Its long claws ticking on the floor / on a door. */
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_CLAW_TAP = register("entity.indoraptor.claw_tap");
    /** A door drawn slowly open. */
    /** The Targeting Laser's beeps and the lock tone (the acoustic signal). */
    public static final DeferredHolder<SoundEvent, SoundEvent> INDO_LASER_BEEP = register("item.targeting_laser.beep");

    // Dilophosaurus
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_ROAR = register("entity.dilophosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_AMBIENT = register("entity.dilophosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_HURT = register("entity.dilophosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_DEATH = register("entity.dilophosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_ATTACK = register("entity.dilophosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_HISS = register("entity.dilophosaurus.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_CALL = register("entity.dilophosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_SPIT = register("entity.dilophosaurus.spit");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_STEP = register("entity.dilophosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> DILO_STEP_RUN = register("entity.dilophosaurus.step_run");
    // Velociraptor (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_ROAR = register("entity.velociraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_CALL = register("entity.velociraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_AMBIENT = register("entity.velociraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_HISS = register("entity.velociraptor.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_ATTACK = register("entity.velociraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_HURT = register("entity.velociraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_DEATH = register("entity.velociraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_STEP = register("entity.velociraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_STEP_RUN = register("entity.velociraptor.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAPTOR_CLICKER = register("item.raptor_clicker.click");
    // Pteranodon (the sound library's recordings: tools/sound_tools/library_sounds.py); wingbeats and dives use the Mutadon's
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_AMBIENT = register("entity.pteranodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_CALL = register("entity.pteranodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_ATTACK = register("entity.pteranodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_HURT = register("entity.pteranodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_DEATH = register("entity.pteranodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERO_CHICK = register("entity.pteranodon.chick");
    // Quetzalcoatlus (the sound library's recordings; tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_AMBIENT = register("entity.quetzalcoatlus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_CALL = register("entity.quetzalcoatlus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_THREAT = register("entity.quetzalcoatlus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_ATTACK = register("entity.quetzalcoatlus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_HURT = register("entity.quetzalcoatlus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_DEATH = register("entity.quetzalcoatlus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUETZ_CHICK = register("entity.quetzalcoatlus.chick");
    // Dimorphodon (the sound library's recordings: tools/sound_tools/library_sounds.py); wingbeats and dives use the Mutadon's,
    // footsteps the block it walks on
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_AMBIENT = register("entity.dimorphodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_CALL = register("entity.dimorphodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_THREAT = register("entity.dimorphodon.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_ATTACK = register("entity.dimorphodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_HURT = register("entity.dimorphodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_DEATH = register("entity.dimorphodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMORPH_CHICK = register("entity.dimorphodon.chick");
    // Zhenyuanopterus (its own recordings - death, hurt x2, living x4, roar, threat - with its call, the snap of the jaws
    // and the hatchling's cheeps made from them: tools/sound_tools/library_sounds.py); wingbeats and dives use the
    // Mutadon's, footsteps the block it walks on
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_AMBIENT = register("entity.zhenyuanopterus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_CALL = register("entity.zhenyuanopterus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_ROAR = register("entity.zhenyuanopterus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_THREAT = register("entity.zhenyuanopterus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_ATTACK = register("entity.zhenyuanopterus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_HURT = register("entity.zhenyuanopterus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_DEATH = register("entity.zhenyuanopterus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ZHEN_CHICK = register("entity.zhenyuanopterus.chick");
    // Ludodactylus (the sound library's recordings and calls derived from them: tools/sound_tools/library_sounds.py);
    // wingbeats and dives use the Mutadon's, footsteps the block it walks on
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_AMBIENT = register("entity.ludodactylus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_CALL = register("entity.ludodactylus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_THREAT = register("entity.ludodactylus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_ATTACK = register("entity.ludodactylus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_HURT = register("entity.ludodactylus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_DEATH = register("entity.ludodactylus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_CHICK = register("entity.ludodactylus.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_DISPLAY = register("entity.ludodactylus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> LUDO_COUGH = register("entity.ludodactylus.cough");
    // Cearadactylus (the sound library's recordings: tools/sound_tools/library_sounds.py; attack and chick derived from its own
    // calls); wingbeats and dives use the Mutadon's, pitched for a mid-size pterosaur
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_AMBIENT = register("entity.cearadactylus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_CALL = register("entity.cearadactylus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_THREAT = register("entity.cearadactylus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_ATTACK = register("entity.cearadactylus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_HURT = register("entity.cearadactylus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_DEATH = register("entity.cearadactylus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CEARA_CHICK = register("entity.cearadactylus.chick");
    // ---- Rugops (the sound library's Rugops recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_ROAR = register("entity.rugops.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_AMBIENT = register("entity.rugops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_CALL = register("entity.rugops.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_THREAT = register("entity.rugops.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_GROWL = register("entity.rugops.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_ATTACK = register("entity.rugops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_HURT = register("entity.rugops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_DEATH = register("entity.rugops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_CHIRP = register("entity.rugops.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_SNIFF = register("entity.rugops.sniff");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUGOPS_STEP = register("entity.rugops.step");

    // Carnotaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_AMBIENT = register("entity.carnotaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_ROAR = register("entity.carnotaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_CALL = register("entity.carnotaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_SNARL = register("entity.carnotaurus.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_ATTACK = register("entity.carnotaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_HURT = register("entity.carnotaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_DEATH = register("entity.carnotaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_BREATH = register("entity.carnotaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNO_STEP = register("entity.carnotaurus.step");
    // Allosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_AMBIENT = register("entity.allosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_ROAR = register("entity.allosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_CALL = register("entity.allosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_THREAT = register("entity.allosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_ATTACK = register("entity.allosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_HURT = register("entity.allosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_DEATH = register("entity.allosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALLO_STEP = register("entity.allosaurus.step");

    // ---- Metriacanthosaurus (its own recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_ROAR = register("entity.metriacanthosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_AMBIENT = register("entity.metriacanthosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_CALL = register("entity.metriacanthosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_THREAT = register("entity.metriacanthosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_GROWL = register("entity.metriacanthosaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_ATTACK = register("entity.metriacanthosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_HURT = register("entity.metriacanthosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_DEATH = register("entity.metriacanthosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_CHIRP = register("entity.metriacanthosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> METRIA_STEP = register("entity.metriacanthosaurus.step");
    // Ceratosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_AMBIENT = register("entity.ceratosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_ROAR = register("entity.ceratosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_CALL = register("entity.ceratosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_THREAT = register("entity.ceratosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_ATTACK = register("entity.ceratosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_HURT = register("entity.ceratosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_DEATH = register("entity.ceratosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_BREATH = register("entity.ceratosaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> CERATO_STEP = register("entity.ceratosaurus.step");
    // Herrerasaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_AMBIENT = register("entity.herrerasaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_ROAR = register("entity.herrerasaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_CALL = register("entity.herrerasaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_THREAT = register("entity.herrerasaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_ATTACK = register("entity.herrerasaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_HURT = register("entity.herrerasaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_DEATH = register("entity.herrerasaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_STEP = register("entity.herrerasaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> HERRERA_STEP_RUN = register("entity.herrerasaurus.step_run");
    // Proceratosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_AMBIENT = register("entity.proceratosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_ROAR = register("entity.proceratosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_CALL = register("entity.proceratosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_THREAT = register("entity.proceratosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_ATTACK = register("entity.proceratosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_HURT = register("entity.proceratosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_DEATH = register("entity.proceratosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_STEP = register("entity.proceratosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROCERA_STEP_RUN = register("entity.proceratosaurus.step_run");
    // Majungasaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_AMBIENT = register("entity.majungasaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_ROAR = register("entity.majungasaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_CALL = register("entity.majungasaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_THREAT = register("entity.majungasaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_ATTACK = register("entity.majungasaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_GROWL = register("entity.majungasaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_HURT = register("entity.majungasaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_DEATH = register("entity.majungasaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_BREATH = register("entity.majungasaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAJUNGA_STEP = register("entity.majungasaurus.step");
    // Smilodon (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_AMBIENT = register("entity.smilodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_ROAR = register("entity.smilodon.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_GROWL = register("entity.smilodon.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_CALL = register("entity.smilodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_ATTACK = register("entity.smilodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_HURT = register("entity.smilodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_DEATH = register("entity.smilodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_BREATH = register("entity.smilodon.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_CUB = register("entity.smilodon.cub");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_STEP = register("entity.smilodon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMILO_STEP_RUN = register("entity.smilodon.step_run");
    // Hyaenodon (the library's hyaenodon recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_AMBIENT = register("entity.hyaenodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_CALL = register("entity.hyaenodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_YIP = register("entity.hyaenodon.yip");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_THREAT = register("entity.hyaenodon.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_ATTACK = register("entity.hyaenodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_HURT = register("entity.hyaenodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_DEATH = register("entity.hyaenodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_BREATH = register("entity.hyaenodon.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_PUP = register("entity.hyaenodon.pup");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_STEP = register("entity.hyaenodon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYAENO_STEP_RUN = register("entity.hyaenodon.step_run");
    // Suchomimus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_AMBIENT = register("entity.suchomimus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_ROAR = register("entity.suchomimus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_CALL = register("entity.suchomimus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_THREAT = register("entity.suchomimus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_ATTACK = register("entity.suchomimus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_HURT = register("entity.suchomimus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_DEATH = register("entity.suchomimus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUCHO_STEP = register("entity.suchomimus.step");
    // Triceratops (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_AMBIENT = register("entity.triceratops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_BELLOW = register("entity.triceratops.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_SNORT = register("entity.triceratops.snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_ATTACK = register("entity.triceratops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_HURT = register("entity.triceratops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_DEATH = register("entity.triceratops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_CALF = register("entity.triceratops.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_SICK = register("entity.triceratops.sick");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIKE_STEP = register("entity.triceratops.step");
    // Styracosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_AMBIENT = register("entity.styracosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_BELLOW = register("entity.styracosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_THREAT = register("entity.styracosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_ATTACK = register("entity.styracosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_HURT = register("entity.styracosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_DEATH = register("entity.styracosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_CALF = register("entity.styracosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYRACO_STEP = register("entity.styracosaurus.step");
    // Sinoceratops (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_AMBIENT = register("entity.sinoceratops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_BELLOW = register("entity.sinoceratops.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_MATE = register("entity.sinoceratops.mate");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_THREAT = register("entity.sinoceratops.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_ATTACK = register("entity.sinoceratops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_HURT = register("entity.sinoceratops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_DEATH = register("entity.sinoceratops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_CALF = register("entity.sinoceratops.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_LICK = register("entity.sinoceratops.lick");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINO_STEP = register("entity.sinoceratops.step");
    // Gallimimus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_AMBIENT = register("entity.gallimimus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_CALL = register("entity.gallimimus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_ATTACK = register("entity.gallimimus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_HURT = register("entity.gallimimus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_DEATH = register("entity.gallimimus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_CHICK = register("entity.gallimimus.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_STEP = register("entity.gallimimus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> GALLI_STEP_RUN = register("entity.gallimimus.step_run");

    // Kairuku (its own recordings - calling, death, injured, living x2 - with the ecstatic display's bray, the chick's
    // peep, the threat call, the peck and the muffled underwater call derived from them only:
    // tools/sound_tools/library_sounds.py; footsteps: the block's own)
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_AMBIENT = register("entity.kairuku.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_CALL = register("entity.kairuku.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_BRAY = register("entity.kairuku.bray");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_CHICK = register("entity.kairuku.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_THREAT = register("entity.kairuku.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_ATTACK = register("entity.kairuku.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_SWIM = register("entity.kairuku.swim");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_HURT = register("entity.kairuku.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> KAIRU_DEATH = register("entity.kairuku.death");

    // Ornithomimus (its own recordings - death, hurt x3, living x4 - with its call, alarm, threat hiss, kick grunt and the
    // chick's peep made from them: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_AMBIENT = register("entity.ornithomimus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_CALL = register("entity.ornithomimus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_ALARM = register("entity.ornithomimus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_THREAT = register("entity.ornithomimus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_ATTACK = register("entity.ornithomimus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_HURT = register("entity.ornithomimus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_DEATH = register("entity.ornithomimus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_CHICK = register("entity.ornithomimus.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_STEP = register("entity.ornithomimus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ORNI_STEP_RUN = register("entity.ornithomimus.step_run");
    // Pachycephalosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_AMBIENT = register("entity.pachycephalosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_CALL = register("entity.pachycephalosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_THREAT = register("entity.pachycephalosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_ATTACK = register("entity.pachycephalosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_HURT = register("entity.pachycephalosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_DEATH = register("entity.pachycephalosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_CALF = register("entity.pachycephalosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_RAM = register("entity.pachycephalosaurus.ram");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHY_STEP = register("entity.pachycephalosaurus.step");
    // Stygimoloch (made from the Pachycephalosaurus recordings, higher)
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_AMBIENT = register("entity.stygimoloch.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_CALL = register("entity.stygimoloch.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_THREAT = register("entity.stygimoloch.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_DISPLAY = register("entity.stygimoloch.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_ATTACK = register("entity.stygimoloch.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_HURT = register("entity.stygimoloch.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_DEATH = register("entity.stygimoloch.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_CALF = register("entity.stygimoloch.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_STEP = register("entity.stygimoloch.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> STYGI_STEP_RUN = register("entity.stygimoloch.step_run");
    // Stegosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_AMBIENT = register("entity.stegosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_BELLOW = register("entity.stegosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_ALARM = register("entity.stegosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_ATTACK = register("entity.stegosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_HURT = register("entity.stegosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_DEATH = register("entity.stegosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_CALF = register("entity.stegosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_SICK = register("entity.stegosaurus.sick");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEGO_STEP = register("entity.stegosaurus.step");
    // Ankylosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_AMBIENT = register("entity.ankylosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_CALL = register("entity.ankylosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_THREAT = register("entity.ankylosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_ATTACK = register("entity.ankylosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_HURT = register("entity.ankylosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_DEATH = register("entity.ankylosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_CALF = register("entity.ankylosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKY_STEP = register("entity.ankylosaurus.step");
    // Parasaurolophus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_AMBIENT = register("entity.parasaurolophus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_CALL = register("entity.parasaurolophus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_ALARM = register("entity.parasaurolophus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_ATTACK = register("entity.parasaurolophus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_HURT = register("entity.parasaurolophus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_DEATH = register("entity.parasaurolophus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_CALF = register("entity.parasaurolophus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARA_STEP = register("entity.parasaurolophus.step");
    // Corythosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_AMBIENT = register("entity.corythosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_CALL = register("entity.corythosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_ALARM = register("entity.corythosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_DISPLAY = register("entity.corythosaurus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_ATTACK = register("entity.corythosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_HURT = register("entity.corythosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_DEATH = register("entity.corythosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_CALF = register("entity.corythosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> CORY_STEP = register("entity.corythosaurus.step");
    // Edmontosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_AMBIENT = register("entity.edmontosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_CALL = register("entity.edmontosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_ALARM = register("entity.edmontosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_BELLOW = register("entity.edmontosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_ATTACK = register("entity.edmontosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_HURT = register("entity.edmontosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_DEATH = register("entity.edmontosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_CALF = register("entity.edmontosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> EDMONTO_STEP = register("entity.edmontosaurus.step");
    // Iguanodon (made from the Edmontosaurus and Maiasaura recordings: a crestless voice; its stand bellow and stab grunt)
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_AMBIENT = register("entity.iguanodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_CALL = register("entity.iguanodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_ALARM = register("entity.iguanodon.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_STAND = register("entity.iguanodon.stand");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_ATTACK = register("entity.iguanodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_STAB = register("entity.iguanodon.stab");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_HURT = register("entity.iguanodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_DEATH = register("entity.iguanodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_CALF = register("entity.iguanodon.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> IGUANO_STEP = register("entity.iguanodon.step");
    // Vectipelta (the sound library's vectipelta recordings - byte-for-byte the Ankylosaurus' - varied to a smaller,
    // brighter voice: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_AMBIENT = register("entity.vectipelta.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_CALL = register("entity.vectipelta.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_THREAT = register("entity.vectipelta.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_ATTACK = register("entity.vectipelta.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_HURT = register("entity.vectipelta.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_DEATH = register("entity.vectipelta.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_CALF = register("entity.vectipelta.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> VECTI_STEP = register("entity.vectipelta.step");
    // Paraceratherium (the sound library's eight recordings, and the calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_AMBIENT = register("entity.paraceratherium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_CALL = register("entity.paraceratherium.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_ALARM = register("entity.paraceratherium.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_THREAT = register("entity.paraceratherium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_ATTACK = register("entity.paraceratherium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_HURT = register("entity.paraceratherium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_DEATH = register("entity.paraceratherium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_CALF = register("entity.paraceratherium.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> PARACER_STEP = register("entity.paraceratherium.step");
    // Maiasaura (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_AMBIENT = register("entity.maiasaura.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_CALL = register("entity.maiasaura.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_ALARM = register("entity.maiasaura.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_THREAT = register("entity.maiasaura.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_ATTACK = register("entity.maiasaura.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_HURT = register("entity.maiasaura.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_DEATH = register("entity.maiasaura.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_CALF = register("entity.maiasaura.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_BEG = register("entity.maiasaura.beg");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_FEED = register("entity.maiasaura.feed");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAIA_STEP = register("entity.maiasaura.step");
    // Deinotherium (the sound library's recordings, every one deepened and darkened from the shared Mammoth ones, and calls
    // derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_AMBIENT = register("entity.deinotherium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_TRUMPET = register("entity.deinotherium.trumpet");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_THREAT = register("entity.deinotherium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_ATTACK = register("entity.deinotherium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_HURT = register("entity.deinotherium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_DEATH = register("entity.deinotherium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_CALF = register("entity.deinotherium.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_MATE = register("entity.deinotherium.mate");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEINO_STEP = register("entity.deinotherium.step");
    // Chasmosaurus (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_AMBIENT = register("entity.chasmosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_BELLOW = register("entity.chasmosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_THREAT = register("entity.chasmosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_ATTACK = register("entity.chasmosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_HURT = register("entity.chasmosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_DEATH = register("entity.chasmosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_CALF = register("entity.chasmosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_MATE = register("entity.chasmosaurus.mate");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHASMO_STEP = register("entity.chasmosaurus.step");
    // Woolly mammoth (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_AMBIENT = register("entity.mammoth.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_TRUMPET = register("entity.mammoth.trumpet");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_THREAT = register("entity.mammoth.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_ALARM = register("entity.mammoth.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_RUMBLE = register("entity.mammoth.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_MATE = register("entity.mammoth.mate");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_MOURN = register("entity.mammoth.mourn");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_ATTACK = register("entity.mammoth.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_HURT = register("entity.mammoth.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_DEATH = register("entity.mammoth.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_CALF = register("entity.mammoth.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_SPRAY = register("entity.mammoth.spray");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMMOTH_STEP = register("entity.mammoth.step");
    // Elasmotherium (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_AMBIENT = register("entity.elasmotherium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_BELLOW = register("entity.elasmotherium.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_THREAT = register("entity.elasmotherium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_CHARGE = register("entity.elasmotherium.charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_ATTACK = register("entity.elasmotherium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_HURT = register("entity.elasmotherium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_DEATH = register("entity.elasmotherium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_CALF = register("entity.elasmotherium.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELASMO_STEP = register("entity.elasmotherium.step");
    // Arsinoitherium (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_AMBIENT = register("entity.arsinoitherium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_BELLOW = register("entity.arsinoitherium.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_THREAT = register("entity.arsinoitherium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_ATTACK = register("entity.arsinoitherium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_HURT = register("entity.arsinoitherium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_DEATH = register("entity.arsinoitherium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_CALF = register("entity.arsinoitherium.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_MATE = register("entity.arsinoitherium.mate");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARSINO_STEP = register("entity.arsinoitherium.step");
    // Megatherium (the sound library's recordings, and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_AMBIENT = register("entity.megatherium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_BELLOW = register("entity.megatherium.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_THREAT = register("entity.megatherium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_ATTACK = register("entity.megatherium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_SNIFF = register("entity.megatherium.sniff");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_HURT = register("entity.megatherium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_DEATH = register("entity.megatherium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_CALF = register("entity.megatherium.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGA_STEP = register("entity.megatherium.step");

    // Lambeosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_AMBIENT = register("entity.lambeosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_CALL = register("entity.lambeosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_ALARM = register("entity.lambeosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_THREAT = register("entity.lambeosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_ATTACK = register("entity.lambeosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_HURT = register("entity.lambeosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_DEATH = register("entity.lambeosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_CALF = register("entity.lambeosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAMBEO_STEP = register("entity.lambeosaurus.step");

    // Brachiosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_AMBIENT = register("entity.brachiosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_CALL = register("entity.brachiosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_RUMBLE = register("entity.brachiosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_CALF = register("entity.brachiosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_ATTACK = register("entity.brachiosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_HURT = register("entity.brachiosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_DEATH = register("entity.brachiosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_SNEEZE = register("entity.brachiosaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRACHIO_STEP = register("entity.brachiosaurus.step");

    // Diplodocus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_AMBIENT = register("entity.diplodocus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_CALL = register("entity.diplodocus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_RUMBLE = register("entity.diplodocus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_CALF = register("entity.diplodocus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_ATTACK = register("entity.diplodocus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_HURT = register("entity.diplodocus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_DEATH = register("entity.diplodocus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_SNEEZE = register("entity.diplodocus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIPLO_STEP = register("entity.diplodocus.step");
    // Ankylodocus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_AMBIENT = register("entity.ankylodocus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_CALL = register("entity.ankylodocus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_THREAT = register("entity.ankylodocus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_RUMBLE = register("entity.ankylodocus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_CALF = register("entity.ankylodocus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_ATTACK = register("entity.ankylodocus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_HURT = register("entity.ankylodocus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_DEATH = register("entity.ankylodocus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_SNEEZE = register("entity.ankylodocus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANKYDOC_STEP = register("entity.ankylodocus.step");

    // Mamenchisaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_AMBIENT = register("entity.mamenchisaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_CALL = register("entity.mamenchisaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_ALARM = register("entity.mamenchisaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_RUMBLE = register("entity.mamenchisaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_CALF = register("entity.mamenchisaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_ATTACK = register("entity.mamenchisaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_HURT = register("entity.mamenchisaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_DEATH = register("entity.mamenchisaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_SNEEZE = register("entity.mamenchisaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAMEN_STEP = register("entity.mamenchisaurus.step");

    // Apatosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_AMBIENT = register("entity.apatosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_CALL = register("entity.apatosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_RUMBLE = register("entity.apatosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_MOURN = register("entity.apatosaurus.mourn");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_THREAT = register("entity.apatosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_ATTACK = register("entity.apatosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_HURT = register("entity.apatosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_DEATH = register("entity.apatosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_CALF = register("entity.apatosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> APATO_STEP = register("entity.apatosaurus.step");
    // Brontosaurus (made from the Apatosaurus recordings; its own thunder stomp and infrasound rumble)
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_AMBIENT = register("entity.brontosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_CALL = register("entity.brontosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_RUMBLE = register("entity.brontosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_MOURN = register("entity.brontosaurus.mourn");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_THREAT = register("entity.brontosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_ATTACK = register("entity.brontosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_SPAR = register("entity.brontosaurus.spar");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_HURT = register("entity.brontosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_DEATH = register("entity.brontosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_CALF = register("entity.brontosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_STEP = register("entity.brontosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_THUNDER = register("entity.brontosaurus.thunder");
    public static final DeferredHolder<SoundEvent, SoundEvent> BRONTO_INFRASOUND = register("entity.brontosaurus.infrasound");

    // Nigersaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_AMBIENT = register("entity.nigersaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_CALL = register("entity.nigersaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_RUMBLE = register("entity.nigersaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_THREAT = register("entity.nigersaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_ATTACK = register("entity.nigersaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_HURT = register("entity.nigersaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_DEATH = register("entity.nigersaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_CALF = register("entity.nigersaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_SNORT = register("entity.nigersaurus.snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGER_STEP = register("entity.nigersaurus.step");

    // Camarasaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_AMBIENT = register("entity.camarasaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_CALL = register("entity.camarasaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_CONTACT = register("entity.camarasaurus.contact");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_RUMBLE = register("entity.camarasaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_THREAT = register("entity.camarasaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_ATTACK = register("entity.camarasaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_HURT = register("entity.camarasaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_DEATH = register("entity.camarasaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_CALF = register("entity.camarasaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> CAMARA_STEP = register("entity.camarasaurus.step");

    // Dreadnoughtus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_AMBIENT = register("entity.dreadnoughtus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_CALL = register("entity.dreadnoughtus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_DISPLAY = register("entity.dreadnoughtus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_THREAT = register("entity.dreadnoughtus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_RUMBLE = register("entity.dreadnoughtus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_CALF = register("entity.dreadnoughtus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_ATTACK = register("entity.dreadnoughtus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_HURT = register("entity.dreadnoughtus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_DEATH = register("entity.dreadnoughtus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_SNEEZE = register("entity.dreadnoughtus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_STEP = register("entity.dreadnoughtus.step");
    // Patagotitan (the sound library's patagotitan recordings, whole and derived: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_AMBIENT = register("entity.patagotitan.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_CALL = register("entity.patagotitan.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_INFRASOUND = register("entity.patagotitan.infrasound");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_RUMBLE = register("entity.patagotitan.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_THREAT = register("entity.patagotitan.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_ATTACK = register("entity.patagotitan.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_CALF = register("entity.patagotitan.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_HURT = register("entity.patagotitan.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_DEATH = register("entity.patagotitan.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_SNEEZE = register("entity.patagotitan.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> PATAGO_STEP = register("entity.patagotitan.step");
    // Dimetrodon (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_AMBIENT = register("entity.dimetrodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_ROAR = register("entity.dimetrodon.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_THREAT = register("entity.dimetrodon.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_ATTACK = register("entity.dimetrodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_HURT = register("entity.dimetrodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_DEATH = register("entity.dimetrodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_CALL = register("entity.dimetrodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_BABY = register("entity.dimetrodon.baby");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_BASK = register("entity.dimetrodon.bask");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_STEP = register("entity.dimetrodon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> DIMETRO_STEP_RUN = register("entity.dimetrodon.step_run");
    // Deinosuchus (the sound library's deinosuchus recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_AMBIENT = register("entity.deinosuchus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_CALL = register("entity.deinosuchus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_BELLOW = register("entity.deinosuchus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_HISS = register("entity.deinosuchus.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_THREAT = register("entity.deinosuchus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_ATTACK = register("entity.deinosuchus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_DEATH_ROLL = register("entity.deinosuchus.death_roll");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_HURT = register("entity.deinosuchus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_DEATH = register("entity.deinosuchus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_HATCHLING = register("entity.deinosuchus.hatchling");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_HEADSLAP = register("entity.deinosuchus.headslap");
    public static final DeferredHolder<SoundEvent, SoundEvent> DSUCH_STEP = register("entity.deinosuchus.step");
    // Postosuchus (the library's five postosuchus recordings and calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_AMBIENT = register("entity.postosuchus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_CALL = register("entity.postosuchus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_GROWL = register("entity.postosuchus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_THREAT = register("entity.postosuchus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_ATTACK = register("entity.postosuchus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_HURT = register("entity.postosuchus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_DEATH = register("entity.postosuchus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_YOUNG = register("entity.postosuchus.young");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_BREATH = register("entity.postosuchus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_STEP = register("entity.postosuchus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTO_STEP_RUN = register("entity.postosuchus.step_run");
    // Beelzebufo (the library's beelzebufo recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_CROAK = register("entity.beelzebufo.croak");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_CALL = register("entity.beelzebufo.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_WATER_CALL = register("entity.beelzebufo.water_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_THREAT = register("entity.beelzebufo.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_HURT = register("entity.beelzebufo.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_HURT_THREAT = register("entity.beelzebufo.hurt_threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_DEATH = register("entity.beelzebufo.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_SNAP = register("entity.beelzebufo.snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_TONGUE = register("entity.beelzebufo.tongue");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_GULP = register("entity.beelzebufo.gulp");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_FROGLET = register("entity.beelzebufo.froglet");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_DIG = register("entity.beelzebufo.dig");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_STEP = register("entity.beelzebufo.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEELZ_STEP_RUN = register("entity.beelzebufo.step_run");

    // Therizinosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_AMBIENT = register("entity.therizinosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_ROAR = register("entity.therizinosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_THREAT = register("entity.therizinosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_ATTACK = register("entity.therizinosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_HURT = register("entity.therizinosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_DEATH = register("entity.therizinosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_CALF = register("entity.therizinosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> THERI_STEP = register("entity.therizinosaurus.step");

    // Mosasaurus (the Mosasaurus recordings; the hatchling's chirps and the blow are made from them)
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_AMBIENT = register("entity.mosasaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_ROAR = register("entity.mosasaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_CALL = register("entity.mosasaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_ATTACK = register("entity.mosasaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_HURT = register("entity.mosasaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_DEATH = register("entity.mosasaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_CHIRP = register("entity.mosasaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOSA_BREATH = register("entity.mosasaurus.breath");

    // Dunkleosteus (the Dunkleosteus recordings; the fry's squeaks, the jaw snap and the gulp are made from them)
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_AMBIENT = register("entity.dunkleosteus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_THREAT = register("entity.dunkleosteus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_ATTACK = register("entity.dunkleosteus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_HURT = register("entity.dunkleosteus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_DEATH = register("entity.dunkleosteus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_CHIRP = register("entity.dunkleosteus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> DUNK_GULP = register("entity.dunkleosteus.gulp");
    // Livyatan (the Livyatan recordings; the echolocation clicks, the threat, the bite, the calf and the blow are made from them)
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_AMBIENT = register("entity.livyatan.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_CALL = register("entity.livyatan.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_CLICK = register("entity.livyatan.click");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_THREAT = register("entity.livyatan.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_ATTACK = register("entity.livyatan.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_HURT = register("entity.livyatan.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_DEATH = register("entity.livyatan.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_CALF = register("entity.livyatan.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVY_BLOW = register("entity.livyatan.blow");

    // Giganotosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_ROAR = register("entity.giganotosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_AMBIENT = register("entity.giganotosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_THREAT = register("entity.giganotosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_RUMBLE = register("entity.giganotosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_ATTACK = register("entity.giganotosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_HURT = register("entity.giganotosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_DEATH = register("entity.giganotosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_CHIRP = register("entity.giganotosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIGA_STEP = register("entity.giganotosaurus.step");

    // Carcharodontosaurus (its own recordings from the sound library, the missing calls derived from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_ROAR = register("entity.carcharodontosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_WARCRY = register("entity.carcharodontosaurus.warcry");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_AMBIENT = register("entity.carcharodontosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_GROWL = register("entity.carcharodontosaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_THREAT = register("entity.carcharodontosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_ATTACK = register("entity.carcharodontosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_HURT = register("entity.carcharodontosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_DEATH = register("entity.carcharodontosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_CHIRP = register("entity.carcharodontosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARCHA_STEP = register("entity.carcharodontosaurus.step");

    // Spinosaurus (the sound library's recordings: tools/sound_tools/library_sounds.py; footsteps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_ROAR = register("entity.spinosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_CALL = register("entity.spinosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_AMBIENT = register("entity.spinosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_THREAT = register("entity.spinosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_BREATH = register("entity.spinosaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_CHIRP = register("entity.spinosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_ATTACK = register("entity.spinosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_HURT = register("entity.spinosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_DEATH = register("entity.spinosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINO_STEP = register("entity.spinosaurus.step");

    // Oviraptor (all synthesised: honks, trills and hoots, a sharp beak clack, a hiss)
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_AMBIENT = register("entity.oviraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_CALL = register("entity.oviraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_ALARM = register("entity.oviraptor.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_SCREECH = register("entity.oviraptor.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_HISS = register("entity.oviraptor.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_PECK = register("entity.oviraptor.peck");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_HURT = register("entity.oviraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_DEATH = register("entity.oviraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> OVI_TAMED = register("entity.oviraptor.tamed");

    // Compsognathus (the sound library's recordings: tools/sound_tools/library_sounds.py; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_AMBIENT = register("entity.compsognathus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_CALL = register("entity.compsognathus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_ALARM = register("entity.compsognathus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_THREAT = register("entity.compsognathus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_ATTACK = register("entity.compsognathus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_HURT = register("entity.compsognathus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMPY_DEATH = register("entity.compsognathus.death");

    // Microraptor (the sound library's recordings: tools/sound_tools/library_sounds.py; wing flutters: the Mutadon's wingbeats, pitched
    // up; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_AMBIENT = register("entity.microraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_CALL = register("entity.microraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_ALARM = register("entity.microraptor.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_THREAT = register("entity.microraptor.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_ATTACK = register("entity.microraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_HURT = register("entity.microraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICRO_DEATH = register("entity.microraptor.death");

    // Protoceratops (the sound library's recordings: tools/sound_tools/library_sounds.py; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_AMBIENT = register("entity.protoceratops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_CALL = register("entity.protoceratops.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_ALARM = register("entity.protoceratops.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_THREAT = register("entity.protoceratops.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_ATTACK = register("entity.protoceratops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_HURT = register("entity.protoceratops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_DEATH = register("entity.protoceratops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PROTO_CHICK = register("entity.protoceratops.chick");

    // Hypsilophodon (the sound library's recordings: tools/sound_tools/library_sounds.py; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_AMBIENT = register("entity.hypsilophodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_CALL = register("entity.hypsilophodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_ALARM = register("entity.hypsilophodon.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_THREAT = register("entity.hypsilophodon.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_ATTACK = register("entity.hypsilophodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_HURT = register("entity.hypsilophodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HYPSI_DEATH = register("entity.hypsilophodon.death");

    // Leptictidium (its own recordings - death x2, hurt x2, living x4 - with its alarm squeak, happy chirp, threat hiss,
    // nip, snuffling and the pup's squeaks derived from them only: tools/sound_tools/library_sounds.py; footsteps: the block)
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_AMBIENT = register("entity.leptictidium.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_CHIRP = register("entity.leptictidium.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_ALARM = register("entity.leptictidium.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_THREAT = register("entity.leptictidium.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_ATTACK = register("entity.leptictidium.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_SNIFF = register("entity.leptictidium.sniff");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_HURT = register("entity.leptictidium.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_DEATH = register("entity.leptictidium.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEPTI_PUP = register("entity.leptictidium.pup");

    // Dodo (its own recordings - death x2, hurt x2, living x3 - with its happy call, alarm squawk, honking display, peck and
    // the chick's peeps made from them: tools/sound_tools/library_sounds.py; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_AMBIENT = register("entity.dodo.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_CALL = register("entity.dodo.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_ALARM = register("entity.dodo.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_THREAT = register("entity.dodo.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_ATTACK = register("entity.dodo.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_HURT = register("entity.dodo.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_DEATH = register("entity.dodo.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DODO_CHICK = register("entity.dodo.chick");
    // Leaellynasaura (its own recordings and calls derived from them: tools/sound_tools/library_sounds.py; footsteps: the block)
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_AMBIENT = register("entity.leaellynasaura.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_CALL = register("entity.leaellynasaura.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_ALARM = register("entity.leaellynasaura.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_CHIRP = register("entity.leaellynasaura.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_THREAT = register("entity.leaellynasaura.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_ATTACK = register("entity.leaellynasaura.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_HURT = register("entity.leaellynasaura.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEAELLYN_DEATH = register("entity.leaellynasaura.death");

    // Microceratus (the sound library's recordings: tools/sound_tools/library_sounds.py; footsteps: the block it walks on)
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_AMBIENT = register("entity.microceratus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_CALL = register("entity.microceratus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_ALARM = register("entity.microceratus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_THREAT = register("entity.microceratus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_ATTACK = register("entity.microceratus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_HURT = register("entity.microceratus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICROCERA_DEATH = register("entity.microceratus.death");

    // Mutadon (hawk-like screeches reworked from the T. rex recordings; synthesised wingbeats and dive)
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_ROAR = register("entity.mutadon.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_AMBIENT = register("entity.mutadon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_HURT = register("entity.mutadon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_DEATH = register("entity.mutadon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_ATTACK = register("entity.mutadon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_HISS = register("entity.mutadon.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_CALL = register("entity.mutadon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_FLAP = register("entity.mutadon.flap");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_DIVE = register("entity.mutadon.dive");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_STEP = register("entity.mutadon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMP_STEP_RUN = register("entity.mutadon.step_run");

    // Baryonyx (the sound library's recordings, whole: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_ROAR = register("entity.baryonyx.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_CALL = register("entity.baryonyx.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_AMBIENT = register("entity.baryonyx.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_THREAT = register("entity.baryonyx.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_ATTACK = register("entity.baryonyx.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_HURT = register("entity.baryonyx.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_DEATH = register("entity.baryonyx.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BARY_STEP = register("entity.baryonyx.step");

    // Spinoraptor (the Spinoraptor recordings - its roar, bite, threat hiss and the hatchling's chirp made from them:
    // tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_AMBIENT = register("entity.spinoraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_CALL = register("entity.spinoraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_ROAR = register("entity.spinoraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_THREAT = register("entity.spinoraptor.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_ATTACK = register("entity.spinoraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_HURT = register("entity.spinoraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_DEATH = register("entity.spinoraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_BREATH = register("entity.spinoraptor.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_CHIRP = register("entity.spinoraptor.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_STEP = register("entity.spinoraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPINOR_STEP_RUN = register("entity.spinoraptor.step_run");

    // Achillobator (its own recordings in tools/sound_library/dinosaurs/achillobator; roar, threat hiss, fight bouts,
    // the hatchling's chirp and the breath made from them: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_AMBIENT = register("entity.achillobator.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_CALL = register("entity.achillobator.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_ROAR = register("entity.achillobator.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_THREAT = register("entity.achillobator.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_ATTACK = register("entity.achillobator.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_HURT = register("entity.achillobator.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_DEATH = register("entity.achillobator.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_FIGHT = register("entity.achillobator.fight");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_MATE_CALL = register("entity.achillobator.mate_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_BREATH = register("entity.achillobator.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_CHIRP = register("entity.achillobator.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_STEP = register("entity.achillobator.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ACHILLO_STEP_RUN = register("entity.achillobator.step_run");

    // Utahraptor (made from the Achillobator's recordings, lower and heavier, and the Velociraptor's barks pitched far
    // down for its pack calls: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_AMBIENT = register("entity.utahraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_CALL = register("entity.utahraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_ROAR = register("entity.utahraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_THREAT = register("entity.utahraptor.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_ATTACK = register("entity.utahraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_PIN = register("entity.utahraptor.pin");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_HURT = register("entity.utahraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_DEATH = register("entity.utahraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_FIGHT = register("entity.utahraptor.fight");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_MATE_CALL = register("entity.utahraptor.mate_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_BREATH = register("entity.utahraptor.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_CHIRP = register("entity.utahraptor.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_STEP = register("entity.utahraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTAH_STEP_RUN = register("entity.utahraptor.step_run");

    // Titanis (its own recordings in tools/sound_library/dinosaurs/titanis - death, hurt x2, living x6, threat - with the
    // whistling call, the display screech, the strike, the beak clack and the chick's peeps made from them:
    // tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_AMBIENT = register("entity.titanis.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_CALL = register("entity.titanis.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_THREAT = register("entity.titanis.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_DISPLAY = register("entity.titanis.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_ATTACK = register("entity.titanis.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_CLACK = register("entity.titanis.clack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_HURT = register("entity.titanis.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_DEATH = register("entity.titanis.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_CHICK = register("entity.titanis.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_STEP = register("entity.titanis.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANIS_STEP_RUN = register("entity.titanis.step_run");

    // Coelurus (its own recordings - death x2, hurt x2, living x3, threat - with its call, alarm, snaps and the hatchling's
    // chirp made from them: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_AMBIENT = register("entity.coelurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_CALL = register("entity.coelurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_ALARM = register("entity.coelurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_THREAT = register("entity.coelurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_ATTACK = register("entity.coelurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_HURT = register("entity.coelurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_DEATH = register("entity.coelurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_CHIRP = register("entity.coelurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_STEP = register("entity.coelurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> COEL_STEP_RUN = register("entity.coelurus.step_run");

    // Guanlong (its own recordings in tools/sound_library/dinosaurs/guanlong: the calls, hurt cries and death cries; the
    // roar, threat, crest-display call, attack snaps and the hatchling's chirp are made from them -
    // tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_AMBIENT = register("entity.guanlong.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_CALL = register("entity.guanlong.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_ROAR = register("entity.guanlong.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_THREAT = register("entity.guanlong.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_DISPLAY = register("entity.guanlong.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_ATTACK = register("entity.guanlong.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_HURT = register("entity.guanlong.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_DEATH = register("entity.guanlong.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_CHIRP = register("entity.guanlong.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_STEP = register("entity.guanlong.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUAN_STEP_RUN = register("entity.guanlong.step_run");

    // Segisaurus (its own recordings - death x2, hurt, living x3, threat - with its call, alarm, snaps, a second hurt cry,
    // the hatchling's chirp and the "find" chirp made from them: tools/sound_tools/library_sounds.py; steps: the block's)
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_AMBIENT = register("entity.segisaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_CALL = register("entity.segisaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_ALARM = register("entity.segisaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_THREAT = register("entity.segisaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_ATTACK = register("entity.segisaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_HURT = register("entity.segisaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_DEATH = register("entity.segisaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_CHIRP = register("entity.segisaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEGI_FIND = register("entity.segisaurus.find");

    // Chilesaurus (its own recordings - death, hurt, living x3 - with its contact call, alarm, threat hiss, swipe grunt and
    // the chick's chirp made from them: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_AMBIENT = register("entity.chilesaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_CALL = register("entity.chilesaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_ALARM = register("entity.chilesaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_THREAT = register("entity.chilesaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_ATTACK = register("entity.chilesaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_HURT = register("entity.chilesaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_DEATH = register("entity.chilesaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_CHIRP = register("entity.chilesaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_STEP = register("entity.chilesaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHILE_STEP_RUN = register("entity.chilesaurus.step_run");

    // Mussaurus (its own recordings - attack x2, death, hurt x2, living x3, mate_call - with its contact call, alarm,
    // threat bellow and the hatchling's peeps made from them: tools/sound_tools/library_sounds.py; steps from the stomp
    // recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_AMBIENT = register("entity.mussaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_CALL = register("entity.mussaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_ALARM = register("entity.mussaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_THREAT = register("entity.mussaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_ATTACK = register("entity.mussaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_HURT = register("entity.mussaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_DEATH = register("entity.mussaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_CHIRP = register("entity.mussaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSS_STEP = register("entity.mussaurus.step");

    // Troodon (its own recordings - calling, death, hurt x3, living x3, mate_call, threat - with its alarm, snaps, night
    // clicks and the hatchling's chirp made from them: tools/sound_tools/library_sounds.py; steps from the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_AMBIENT = register("entity.troodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_CALL = register("entity.troodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_MATE_CALL = register("entity.troodon.mate_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_ALARM = register("entity.troodon.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_THREAT = register("entity.troodon.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_ATTACK = register("entity.troodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_CLICK = register("entity.troodon.click");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_HURT = register("entity.troodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_DEATH = register("entity.troodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_CHIRP = register("entity.troodon.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_STEP = register("entity.troodon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROODON_STEP_RUN = register("entity.troodon.step_run");

    // Othnielia (its own recordings - death, hurt, living x2 - with its call, alarm, the warning trill, hiss, kick squeak and
    // the hatchling's chirp made from them: tools/sound_tools/library_sounds.py; footsteps: the block it runs on)
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_AMBIENT = register("entity.othnielia.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_CALL = register("entity.othnielia.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_ALARM = register("entity.othnielia.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_THREAT = register("entity.othnielia.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_ATTACK = register("entity.othnielia.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_HURT = register("entity.othnielia.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_DEATH = register("entity.othnielia.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> OTHN_CHIRP = register("entity.othnielia.chirp");

    // Alvarezsaurus (its own recordings - calling, death, hurt x3, living x5, mate_call, threat - with its call, alarm,
    // snaps, the hatchling's chirp and the digging snuffle made from them: tools/sound_tools/library_sounds.py; steps from
    // the stomp recordings)
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_AMBIENT = register("entity.alvarezsaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_CALL = register("entity.alvarezsaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_ALARM = register("entity.alvarezsaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_THREAT = register("entity.alvarezsaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_ATTACK = register("entity.alvarezsaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_HURT = register("entity.alvarezsaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_DEATH = register("entity.alvarezsaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_CHIRP = register("entity.alvarezsaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_SNUFFLE = register("entity.alvarezsaurus.snuffle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_STEP = register("entity.alvarezsaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALVA_STEP_RUN = register("entity.alvarezsaurus.step_run");

    // Moganopterus (its own recordings - calling, death, hurt, living x3, threat - with its attack snap, the colony's
    // chatter and the hatchling's cheep made from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_AMBIENT = register("entity.moganopterus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_CALL = register("entity.moganopterus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_COLONY = register("entity.moganopterus.colony");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_THREAT = register("entity.moganopterus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_ATTACK = register("entity.moganopterus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_HURT = register("entity.moganopterus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_DEATH = register("entity.moganopterus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOGA_CHICK = register("entity.moganopterus.chick");

    // Tropeognathus (its own recordings - death, hurt x2, living x3, roar, threat - with its attack snaps, the lek display,
    // the crest clack and the hatchling's cheeps made from them: tools/sound_tools/library_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_AMBIENT = register("entity.tropeognathus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_CALL = register("entity.tropeognathus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_DISPLAY = register("entity.tropeognathus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_THREAT = register("entity.tropeognathus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_ATTACK = register("entity.tropeognathus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_CLACK = register("entity.tropeognathus.clack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_HURT = register("entity.tropeognathus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_DEATH = register("entity.tropeognathus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROPEO_CHICK = register("entity.tropeognathus.chick");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, name)));
    }

    // ---- genetics laboratory (restrained mechanical sounds, synthesised by tools/sound_tools/lab_sounds.py)
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_VIAL_CLICK = register("block.lab.vial_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_GEARS = register("block.lab.gears");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_PISTON = register("block.lab.piston");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_FLUID = register("block.lab.fluid");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_INCUBATOR_HUM = register("block.lab.incubator_hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_DONE = register("block.lab.done");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_FAIL = register("block.lab.fail");
    public static final DeferredHolder<SoundEvent, SoundEvent> LAB_SYRINGE = register("item.lab.syringe");

    // >>> new-species:sounds (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_AMBIENT = register("entity.abelisaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_ROAR = register("entity.abelisaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_ATTACK = register("entity.abelisaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_THREAT = register("entity.abelisaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_GROWL = register("entity.abelisaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_HURT = register("entity.abelisaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_DEATH = register("entity.abelisaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_CHIRP = register("entity.abelisaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABELI_STEP = register("entity.abelisaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_AMBIENT = register("entity.alamosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_CALL = register("entity.alamosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_THREAT = register("entity.alamosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_BELLOW = register("entity.alamosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_ATTACK = register("entity.alamosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_HURT = register("entity.alamosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_DEATH = register("entity.alamosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_CALF = register("entity.alamosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_STEP = register("entity.alamosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_SNEEZE = register("entity.alamosaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_INFRASOUND = register("entity.alamosaurus.infrasound");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALAMO_ARMOUR = register("entity.alamosaurus.armour");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_AMBIENT = register("entity.amargasaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_CALL = register("entity.amargasaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_THREAT = register("entity.amargasaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_ATTACK = register("entity.amargasaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_HURT = register("entity.amargasaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_DEATH = register("entity.amargasaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_CALF = register("entity.amargasaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_STEP = register("entity.amargasaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_SNEEZE = register("entity.amargasaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMARGA_RATTLE = register("entity.amargasaurus.rattle");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_AMBIENT = register("entity.aquilops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_CALL = register("entity.aquilops.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_ALARM = register("entity.aquilops.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_THREAT = register("entity.aquilops.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_ATTACK = register("entity.aquilops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_HURT = register("entity.aquilops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_DEATH = register("entity.aquilops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_CHICK = register("entity.aquilops.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> AQUILOPS_DIG = register("entity.aquilops.dig");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_AMBIENT = register("entity.atrociraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_CALL = register("entity.atrociraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_ROAR = register("entity.atrociraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_ATTACK = register("entity.atrociraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_HISS = register("entity.atrociraptor.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_SCREECH = register("entity.atrociraptor.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_HURT = register("entity.atrociraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_DEATH = register("entity.atrociraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_STEP = register("entity.atrociraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATRO_STEP_RUN = register("entity.atrociraptor.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_AMBIENT = register("entity.becklespinax.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_ROAR = register("entity.becklespinax.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_ATTACK = register("entity.becklespinax.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_THREAT = register("entity.becklespinax.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_GROWL = register("entity.becklespinax.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_HURT = register("entity.becklespinax.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_DEATH = register("entity.becklespinax.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_CHIRP = register("entity.becklespinax.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> BECKLE_STEP = register("entity.becklespinax.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_AMBIENT = register("entity.elaphrosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_CALL = register("entity.elaphrosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_ATTACK = register("entity.elaphrosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_HURT = register("entity.elaphrosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_DEATH = register("entity.elaphrosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_CHICK = register("entity.elaphrosaurus.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_STEP = register("entity.elaphrosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELAPHRO_STEP_RUN = register("entity.elaphrosaurus.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_AMBIENT = register("entity.ichthyosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_CALL = register("entity.ichthyosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_CLICK = register("entity.ichthyosaurus.click");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_ATTACK = register("entity.ichthyosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_HURT = register("entity.ichthyosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_DEATH = register("entity.ichthyosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_CHIRP = register("entity.ichthyosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICHTHY_BREATH = register("entity.ichthyosaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_AMBIENT = register("entity.kentrosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_BELLOW = register("entity.kentrosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_ALARM = register("entity.kentrosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_ATTACK = register("entity.kentrosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_HURT = register("entity.kentrosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_DEATH = register("entity.kentrosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_CALF = register("entity.kentrosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_LASH = register("entity.kentrosaurus.lash");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_RATTLE = register("entity.kentrosaurus.rattle");
    public static final DeferredHolder<SoundEvent, SoundEvent> KENTRO_STEP = register("entity.kentrosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_AMBIENT = register("entity.megalosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_ROAR = register("entity.megalosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_ATTACK = register("entity.megalosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_THREAT = register("entity.megalosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_GROWL = register("entity.megalosaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_HURT = register("entity.megalosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_DEATH = register("entity.megalosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_CHIRP = register("entity.megalosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MEGALO_STEP = register("entity.megalosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_AMBIENT = register("entity.monolophosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_ROAR = register("entity.monolophosaurus.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_ATTACK = register("entity.monolophosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_THREAT = register("entity.monolophosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_CALL = register("entity.monolophosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_GROWL = register("entity.monolophosaurus.growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_HURT = register("entity.monolophosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_DEATH = register("entity.monolophosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_CHIRP = register("entity.monolophosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MONO_STEP = register("entity.monolophosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_AMBIENT = register("entity.moros.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_ROAR = register("entity.moros.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_ATTACK = register("entity.moros.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_SNARL = register("entity.moros.snarl");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_CALL = register("entity.moros.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_PANT = register("entity.moros.pant");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_HURT = register("entity.moros.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_DEATH = register("entity.moros.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_CHIRP = register("entity.moros.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_STEP = register("entity.moros.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOROS_STEP_RUN = register("entity.moros.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_AMBIENT = register("entity.nasutoceratops.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_BELLOW = register("entity.nasutoceratops.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_SNORT = register("entity.nasutoceratops.snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_ATTACK = register("entity.nasutoceratops.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_HURT = register("entity.nasutoceratops.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_DEATH = register("entity.nasutoceratops.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_CALF = register("entity.nasutoceratops.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> NASUTO_STEP = register("entity.nasutoceratops.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_AMBIENT = register("entity.ouranosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_CALL = register("entity.ouranosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_ALARM = register("entity.ouranosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_DISPLAY = register("entity.ouranosaurus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_ATTACK = register("entity.ouranosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_HURT = register("entity.ouranosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_DEATH = register("entity.ouranosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_CALF = register("entity.ouranosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_STEP = register("entity.ouranosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> OURANO_STAB = register("entity.ouranosaurus.stab");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_AMBIENT = register("entity.pachyrhinosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_BELLOW = register("entity.pachyrhinosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_THREAT = register("entity.pachyrhinosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_ATTACK = register("entity.pachyrhinosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_HURT = register("entity.pachyrhinosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_DEATH = register("entity.pachyrhinosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_CALF = register("entity.pachyrhinosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_SHOVE = register("entity.pachyrhinosaurus.shove");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_SCRAPE = register("entity.pachyrhinosaurus.scrape");
    public static final DeferredHolder<SoundEvent, SoundEvent> PACHYRHINO_STEP = register("entity.pachyrhinosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_AMBIENT = register("entity.plateosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_CALL = register("entity.plateosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_ALARM = register("entity.plateosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_THREAT = register("entity.plateosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_ATTACK = register("entity.plateosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_HURT = register("entity.plateosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_DEATH = register("entity.plateosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_CHIRP = register("entity.plateosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_STEP = register("entity.plateosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLATEO_BELLOW = register("entity.plateosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_AMBIENT = register("entity.plesiosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_CALL = register("entity.plesiosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_ATTACK = register("entity.plesiosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_HURT = register("entity.plesiosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_DEATH = register("entity.plesiosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_CHIRP = register("entity.plesiosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLESIO_BREATH = register("entity.plesiosaurus.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_AMBIENT = register("entity.pterodactylus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_CALL = register("entity.pterodactylus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_ALERT = register("entity.pterodactylus.alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_THREAT = register("entity.pterodactylus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_ATTACK = register("entity.pterodactylus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_HURT = register("entity.pterodactylus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_DEATH = register("entity.pterodactylus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PTERODAC_CHICK = register("entity.pterodactylus.chick");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_AMBIENT = register("entity.pyroraptor.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_CALL = register("entity.pyroraptor.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_ROAR = register("entity.pyroraptor.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_ATTACK = register("entity.pyroraptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_HISS = register("entity.pyroraptor.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_TRILL = register("entity.pyroraptor.trill");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_HURT = register("entity.pyroraptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_DEATH = register("entity.pyroraptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_STEP = register("entity.pyroraptor.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> PYRO_STEP_RUN = register("entity.pyroraptor.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_AMBIENT = register("entity.shunosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_CALL = register("entity.shunosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_CONTACT = register("entity.shunosaurus.contact");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_THREAT = register("entity.shunosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_ATTACK = register("entity.shunosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_HURT = register("entity.shunosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_DEATH = register("entity.shunosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_CALF = register("entity.shunosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_STEP = register("entity.shunosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_SNEEZE = register("entity.shunosaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNO_CLUB = register("entity.shunosaurus.club");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_AMBIENT = register("entity.stenonychosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_CALL = register("entity.stenonychosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_ALARM = register("entity.stenonychosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_CLICK = register("entity.stenonychosaurus.click");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_THREAT = register("entity.stenonychosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_ATTACK = register("entity.stenonychosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_HURT = register("entity.stenonychosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_DEATH = register("entity.stenonychosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_CHIRP = register("entity.stenonychosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_STEP = register("entity.stenonychosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> STENO_STEP_RUN = register("entity.stenonychosaurus.step_run");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_AMBIENT = register("entity.titanosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_CALL = register("entity.titanosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_RUMBLE = register("entity.titanosaurus.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_THREAT = register("entity.titanosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_ATTACK = register("entity.titanosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_HURT = register("entity.titanosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_DEATH = register("entity.titanosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_CALF = register("entity.titanosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_STEP = register("entity.titanosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_SNEEZE = register("entity.titanosaurus.sneeze");
    public static final DeferredHolder<SoundEvent, SoundEvent> TITANO_INFRASOUND = register("entity.titanosaurus.infrasound");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_AMBIENT = register("entity.torosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_BELLOW = register("entity.torosaurus.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_DISPLAY = register("entity.torosaurus.display");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_SNORT = register("entity.torosaurus.snort");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_ATTACK = register("entity.torosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_HURT = register("entity.torosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_DEATH = register("entity.torosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_CALF = register("entity.torosaurus.calf");
    public static final DeferredHolder<SoundEvent, SoundEvent> TORO_STEP = register("entity.torosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_AMBIENT = register("entity.heterodontosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_CALL = register("entity.heterodontosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_ALARM = register("entity.heterodontosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_THREAT = register("entity.heterodontosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_ATTACK = register("entity.heterodontosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_HURT = register("entity.heterodontosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_DEATH = register("entity.heterodontosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_CHIRP = register("entity.heterodontosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> HETERO_DIG = register("entity.heterodontosaurus.dig");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_AMBIENT = register("entity.lesothosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_CALL = register("entity.lesothosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_ALARM = register("entity.lesothosaurus.alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_ATTACK = register("entity.lesothosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_HURT = register("entity.lesothosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_DEATH = register("entity.lesothosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LESOTHO_CHIRP = register("entity.lesothosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_AMBIENT = register("entity.liopleurodon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_ROAR = register("entity.liopleurodon.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_CALL = register("entity.liopleurodon.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_ATTACK = register("entity.liopleurodon.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_HURT = register("entity.liopleurodon.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_DEATH = register("entity.liopleurodon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_CHIRP = register("entity.liopleurodon.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_BREATH = register("entity.liopleurodon.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIO_SNIFF = register("entity.liopleurodon.sniff");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_AMBIENT = register("entity.lystrosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_CALL = register("entity.lystrosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_THREAT = register("entity.lystrosaurus.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_ATTACK = register("entity.lystrosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_HURT = register("entity.lystrosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_DEATH = register("entity.lystrosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_CHIRP = register("entity.lystrosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_DIG = register("entity.lystrosaurus.dig");
    public static final DeferredHolder<SoundEvent, SoundEvent> LYSTRO_STEP = register("entity.lystrosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_AMBIENT = register("entity.nothosaurus.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_CALL = register("entity.nothosaurus.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_ATTACK = register("entity.nothosaurus.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_HURT = register("entity.nothosaurus.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_DEATH = register("entity.nothosaurus.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_CHIRP = register("entity.nothosaurus.chirp");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_STEP = register("entity.nothosaurus.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOTHO_STEP_RUN = register("entity.nothosaurus.step_run");
    // <<< new-species:sounds
    private ModSounds() {}
}
