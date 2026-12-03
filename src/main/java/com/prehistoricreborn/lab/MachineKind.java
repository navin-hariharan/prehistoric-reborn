package com.prehistoricreborn.lab;

import com.mojang.serialization.Codec;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;

import java.util.function.Supplier;

/**
 * Every machine of the genetics lab (Dinopark's egg chain, rebuilt). One block class, one block-entity class, one
 * menu and one screen serve them all; this table says what each one is called, how it is laid out (LabLayouts,
 * generated from tools/lab_art/layout.py), how long a job takes (Dinopark's times) and how it sounds. The models are Dinopark's (client.lab.LabMachineRenderer).
 *
 * <p>The machines need no power: give a machine its inputs and it works. A redstone signal pauses it.
 */
public enum MachineKind implements StringRepresentable {
    DNA_EXTRACTOR("dna_extractor", 2000, 1, ModSounds.LAB_VIAL_CLICK, 30),
    DNA_SEQUENCER("dna_sequencer", 2000, 3, ModSounds.LAB_GEARS, 36),
    DNA_COMBINATOR_HYBRIDIZER("dna_combinator_hybridizer", 1000, 1, ModSounds.LAB_FLUID, 50),
    DNA_SYNTHESIZER("dna_synthesizer", 1000, 1, ModSounds.LAB_PISTON, 40),
    EMBRYONIC_MACHINE("embryonic_machine", 200, 1, ModSounds.LAB_FLUID, 60),
    EMBRYO_CALCIFICATION_MACHINE("embryo_calcification_machine", 200, 1, ModSounds.LAB_PISTON, 50),
    INCUBATOR("incubator", 8000, 5, ModSounds.LAB_INCUBATOR_HUM, 80);

    public static final Codec<MachineKind> CODEC = StringRepresentable.fromEnum(MachineKind::values);


    private final String id;
    /** Ticks one job takes (Dinopark's process times). */
    public final int processTime;
    /** Jobs that run side by side (the sequencer's three lanes, the incubator's five eggs). */
    public final int lanes;
    private final Supplier<SoundEvent> workSound;
    /** Ticks between two plays of the work sound. */
    public final int soundInterval;
    private final int[][] slots;

    MachineKind(String id, int processTime, int lanes, Supplier<SoundEvent> workSound, int soundInterval) {
        this.id = id;
        this.processTime = processTime;
        this.lanes = lanes;
        this.workSound = workSound;
        this.soundInterval = soundInterval;
        this.slots = LabLayouts.SLOTS.get(id);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }

    public String id() {
        return this.id;
    }

    public SoundEvent workSound() {
        return this.workSound.get();
    }

    public int slotCount() {
        return this.slots.length;
    }

    public int slotX(int slot) { return this.slots[slot][0]; }
    public int slotY(int slot) { return this.slots[slot][1]; }
    public int slotRole(int slot) { return this.slots[slot][2]; }

    public boolean isOutput(int slot) { return this.slotRole(slot) == LabLayouts.ROLE_OUTPUT; }
    /** -1: the slot is always there; 0 / 1: only in Combinator / Hybridizer mode. */
    public int slotMode(int slot) { return this.slots[slot][3]; }

    /** The silhouette shown in the empty slot (an index into LabLayouts.HINTS), or -1. */
    public int slotHint(int slot) { return this.slots[slot][4]; }
}
