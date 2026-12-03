package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    private ModSounds() {}
}
