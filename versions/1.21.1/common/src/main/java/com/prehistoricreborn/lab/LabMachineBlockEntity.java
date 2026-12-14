package com.prehistoricreborn.lab;

import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.HybridFormulas;
import com.prehistoricreborn.registry.ModBlockEntities;
import com.prehistoricreborn.registry.ModItems;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.prehistoricreborn.util.items.IItemHandler;
import com.prehistoricreborn.util.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * One block entity for every lab machine; what it does depends on its {@link MachineKind}. The original egg chain, with the
 * DNA of living creatures instead of fossils (slots as in the original menus, tools/lab_art/layout.py):
 * <ul>
 *   <li><b>DNA Extractor</b>: Blood Sample + empty Storage Disc -> a DNA disc of 50-99 % quality (+ the test tube back).</li>
 *   <li><b>DNA Sequencer</b> (3 lanes): Blood Sample + a disc of the same species -> the disc, 10-25 % better (up to
 *       100 %); Blood Sample + an empty disc -> a new disc of 2-50 %.</li>
 *   <li><b>DNA Hybridizer</b> (one mode of the Combinator / Hybridizer): the discs of a formula
 *       ({@link HybridFormulas}, any quality) -> the new species' disc, at their average quality. The discs are used up.</li>
 *   <li><b>DNA Combinator</b> (the other mode): two discs of one species -> one disc with their qualities added.</li>
 *   <li><b>DNA Synthesizer</b>: DNA disc (kept) + Empty Test Tube + DNA Nucleotides -> DNA.</li>
 *   <li><b>Embryonic Machine</b>: DNA + Petri Dish + Empty Syringe -> Embryo Syringe (dinosaur DNA only).</li>
 *   <li><b>Embryo Calcification Machine</b>: Embryo Syringe + Egg -> the dinosaur's egg.</li>
 *   <li><b>Incubator</b> (5 eggs): the mod's eggs on Peat Moss (one per hatch) -> Hatched Egg; each egg slot's
 *       temperature decides the sex (above 50: male).</li>
 * </ul>
 * No power: a machine runs while it has its inputs; a redstone signal pauses it. DNA quality makes better animals
 * (genetics.DinosaurGenes).
 */
public class LabMachineBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int IDLE = 0, WORKING = 1, PAUSED = 2, OUTPUT_FULL = 3, NO_FORMULA = 4, DIFFERENT_SPECIES = 5,
            ALREADY_COMPLETE = 6, NEEDS_PEAT_MOSS = 7, NOT_A_DINOSAUR = 8;
    public static final String[] STATUS_KEYS = {"idle", "working", "paused", "output_full", "no_formula", "different_species",
            "already_complete", "needs_peat_moss", "not_a_dinosaur"};

    /** Synced to the menu: progress of 5 lanes, the job length, 5 temperatures, the hybridizer mode, the status. */
    public static final int DATA_COUNT = 13;
    public static final int MODE_COMBINATOR = 0, MODE_HYBRIDIZER = 1;
    public static final int INCUBATOR_ENV_SLOT = 5;

    public final MachineKind kind;
    private final MachineItems items;
    private final IItemHandler automation;
    private final int[] progress = new int[5];
    private final int[] temperature = {50, 50, 50, 50, 50};
    private int mode = MODE_HYBRIDIZER;            // the original opened on the hybridizer
    private int status = IDLE;
    private int lastStatus = IDLE;
    private boolean redstone;
    private int ticks;
    private int soundCooldown;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            LabMachineBlockEntity be = LabMachineBlockEntity.this;
            if (i < 5) return be.progress[i];
            if (i == 5) return be.kind.processTime;
            if (i < 11) return be.temperature[i - 6];
            return i == 11 ? be.mode : be.status;
        }

        @Override
        public void set(int i, int value) {
            LabMachineBlockEntity be = LabMachineBlockEntity.this;
            if (i < 5) be.progress[i] = value;
            else if (i >= 6 && i < 11) be.temperature[i - 6] = value;
            else if (i == 11) be.mode = value;
            else if (i == 12) be.status = value;
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public LabMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAB_MACHINE.get(), pos, state);
        this.kind = ((LabMachineBlock) state.getBlock()).kind;
        this.items = new MachineItems(this.kind.slotCount());
        this.automation = new AutomationHandler();
        this.shown = new ItemStack[this.kind.slotCount()];
        java.util.Arrays.fill(this.shown, ItemStack.EMPTY);
    }

    public IItemHandler itemHandler(@Nullable Direction side) {
        return this.automation;
    }

    public ItemStackHandler items() {
        return this.items;
    }

    // ================================================================================================ slot rules

    /** May this stack go into this machine slot (by hand, hopper or pipe)? Outputs are checked separately. */
    public static boolean accepts(MachineKind kind, int slot, ItemStack stack, @Nullable Level level) {
        if (stack.isEmpty()) return false;
        DinoDNA dna = DinoDNA.of(stack);
        boolean disc = stack.is(ModItems.STORAGE_DISC.get());
        return switch (kind) {
            case DNA_EXTRACTOR -> slot == 0 ? stack.is(ModItems.BLOOD_SAMPLE.get()) && dna != null : slot == 1 && disc && dna == null;
            case DNA_SEQUENCER -> slot < 6 && (slot % 2 == 0 ? stack.is(ModItems.BLOOD_SAMPLE.get()) && dna != null : disc);
            case DNA_COMBINATOR_HYBRIDIZER -> slot < 10 && disc && dna != null;
            case DNA_SYNTHESIZER -> switch (slot) {
                case 0 -> disc && dna != null && eggOf(dna.species()) != null;      // dinosaur DNA only: mix the discs first
                case 1 -> stack.is(ModItems.EMPTY_TEST_TUBE.get());
                case 2 -> stack.is(ModItems.DNA_NUCLEOTIDES.get());
                default -> false;
            };
            case EMBRYONIC_MACHINE -> switch (slot) {
                case 0 -> stack.is(ModItems.DNA.get()) && dna != null && eggOf(dna.species()) != null;
                case 1 -> stack.is(ModItems.PETRI_DISH.get());
                case 2 -> stack.is(ModItems.EMPTY_SYRINGE.get());
                default -> false;
            };
            case EMBRYO_CALCIFICATION_MACHINE -> switch (slot) {
                case 0 -> stack.is(ModItems.EMBRYO_SYRINGE.get()) && dna != null;
                case 1 -> stack.is(Items.EGG);
                default -> false;
            };
            case INCUBATOR -> slot == INCUBATOR_ENV_SLOT ? stack.is(ModItems.PEAT_MOSS.get()) : slot < 5 && isCreatureEgg(stack);
        };
    }

    /** One of the mod's dinosaur eggs (the egg block items). */
    public static boolean isCreatureEgg(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof IndominusEggBlock;
    }

    /** The egg item of a species ({@code <species>_egg}), or null for creatures that have none (Minecraft animals). */
    @Nullable
    public static Item eggOf(ResourceLocation species) {
        Item egg = BuiltInRegistries.ITEM.getOptional(species.withSuffix("_egg")).orElse(null);
        return egg != null && isCreatureEgg(new ItemStack(egg)) ? egg : null;
    }

    /** The species an egg item hatches into ({@code <species>_egg} -> species). */
    @Nullable
    public static ResourceLocation speciesOfEgg(ItemStack egg) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(egg.getItem());
        return id.getPath().endsWith("_egg") ? id.withPath(id.getPath().substring(0, id.getPath().length() - 4)) : null;
    }

    // ================================================================================================ ticking

    public void serverTick() {
        if (!(this.level instanceof ServerLevel level)) return;
        this.ticks++;
        if (this.soundCooldown > 0) this.soundCooldown--;
        if (this.ticks % 10 == 1) this.redstone = level.hasNeighborSignal(this.worldPosition);
        boolean working = false;
        int run = 0;
        int firstProblem = IDLE;
        for (int lane = 0; lane < this.kind.lanes; lane++) {
            int check = this.check(lane);
            if (check != WORKING) {
                this.progress[lane] = 0;
                if (firstProblem == IDLE) firstProblem = check;
                continue;
            }
            if (this.redstone) {
                firstProblem = PAUSED;
                continue;
            }
            working = true;
            run |= 1 << lane;
            if (++this.progress[lane] >= this.kind.processTime) {
                this.progress[lane] = 0;
                this.complete(level, lane);
                this.play(level, ModSounds.LAB_DONE.get(), 0.5F, 1.0F);
            }
        }
        this.status = working ? WORKING : firstProblem;
        this.running = run;
        this.syncProgress(level);
        if (working) this.playWorkSound(level);
        if (this.status != this.lastStatus) {
            if (this.status == OUTPUT_FULL || this.status == NO_FORMULA || this.status == DIFFERENT_SPECIES) {
                this.play(level, ModSounds.LAB_FAIL.get(), 0.5F, 1.0F);
            }
            this.lastStatus = this.status;
        }
        BlockState state = this.getBlockState();
        if (state.getValue(LabMachineBlock.ACTIVE) != working) {
            level.setBlock(this.worldPosition, state.setValue(LabMachineBlock.ACTIVE, working), 3);
        }
    }

    private ItemStack at(int slot) {
        return this.items.getStackInSlot(slot);
    }

    private boolean fits(int slot, ItemStack out) {
        ItemStack there = this.at(slot);
        return there.isEmpty() || ItemStack.isSameItemSameComponents(there, out) && there.getCount() + out.getCount() <= there.getMaxStackSize();
    }

    private void insert(int slot, ItemStack out) {
        ItemStack there = this.at(slot);
        if (there.isEmpty()) this.items.setStackInSlot(slot, out);
        else {
            there.grow(out.getCount());
            this.items.setStackInSlot(slot, there);
        }
    }

    private void take(int slot) {
        ItemStack s = this.at(slot).copy();
        s.shrink(1);
        this.items.setStackInSlot(slot, s);
    }

    /** The first output slot (from..to) that can take this stack, or -1. */
    private int outputFor(int from, int to, ItemStack out) {
        for (int i = from; i <= to; i++) if (this.fits(i, out)) return i;
        return -1;
    }

    /** The first empty slot (from..to), or -1. */
    private int emptyIn(int from, int to) {
        for (int i = from; i <= to; i++) if (this.at(i).isEmpty()) return i;
        return -1;
    }

    /** Where the extractor's empty test tube goes once the new disc is in slot {@code discSlot}, or -1 if there is no room for both. */
    private int extractorTubeSlot(int discSlot) {
        if (discSlot < 0) return -1;
        ItemStack tube = new ItemStack(ModItems.EMPTY_TEST_TUBE.get());
        for (int i = 2; i <= 5; i++) {
            if (i == discSlot ? false : this.fits(i, tube)) return i;
        }
        return -1;
    }

    private static ItemStack disc(DinoDNA dna) {
        return DinoDNA.put(new ItemStack(ModItems.STORAGE_DISC.get()), dna);
    }

    /** WORKING if the lane's job can run, otherwise why not (IDLE = nothing to do). */
    private int check(int lane) {
        return switch (this.kind) {
            case DNA_EXTRACTOR -> {
                DinoDNA dna = DinoDNA.of(this.at(0));
                if (dna == null || !this.at(1).is(ModItems.STORAGE_DISC.get()) || DinoDNA.of(this.at(1)) != null) yield IDLE;
                // (the disc comes out with a random quality, so only an empty slot is sure to take it)
                yield this.extractorTubeSlot(this.emptyIn(2, 5)) >= 0 ? WORKING : OUTPUT_FULL;
            }
            case DNA_SEQUENCER -> {
                DinoDNA sample = DinoDNA.of(this.at(lane * 2));
                ItemStack d = this.at(lane * 2 + 1);
                if (sample == null || !d.is(ModItems.STORAGE_DISC.get())) yield IDLE;
                DinoDNA old = DinoDNA.of(d);
                if (old != null && !old.species().equals(sample.species())) yield DIFFERENT_SPECIES;
                if (old != null && old.isComplete()) yield ALREADY_COMPLETE;
                yield this.at(6 + lane).isEmpty() ? WORKING : OUTPUT_FULL;
            }
            case DNA_COMBINATOR_HYBRIDIZER -> {
                if (this.mode == MODE_COMBINATOR) {
                    DinoDNA a = DinoDNA.of(this.at(8)), b = DinoDNA.of(this.at(9));
                    if (a == null || b == null) yield IDLE;
                    if (!this.at(11).isEmpty()) yield OUTPUT_FULL;
                    yield a.species().equals(b.species()) ? WORKING : DIFFERENT_SPECIES;
                }
                List<DinoDNA> discs = this.discs();
                if (discs.isEmpty()) yield IDLE;
                if (!this.at(10).isEmpty()) yield OUTPUT_FULL;
                yield HybridFormulas.match(discs.stream().map(DinoDNA::species).distinct().toList()) != null ? WORKING : NO_FORMULA;
            }
            case DNA_SYNTHESIZER -> {
                DinoDNA dna = DinoDNA.of(this.at(0));
                if (dna == null || !this.at(1).is(ModItems.EMPTY_TEST_TUBE.get()) || !this.at(2).is(ModItems.DNA_NUCLEOTIDES.get())) yield IDLE;
                if (eggOf(dna.species()) == null) yield NOT_A_DINOSAUR;           // a disc left in from before this rule
                yield this.outputFor(3, 6, DinoDNA.put(new ItemStack(ModItems.DNA.get()), dna)) >= 0 ? WORKING : OUTPUT_FULL;
            }
            case EMBRYONIC_MACHINE -> {
                DinoDNA dna = DinoDNA.of(this.at(0));
                if (dna == null || !this.at(1).is(ModItems.PETRI_DISH.get()) || !this.at(2).is(ModItems.EMPTY_SYRINGE.get())) yield IDLE;
                if (eggOf(dna.species()) == null) yield NOT_A_DINOSAUR;
                yield this.outputFor(3, 6, DinoDNA.put(new ItemStack(ModItems.EMBRYO_SYRINGE.get()), dna)) >= 0 ? WORKING : OUTPUT_FULL;
            }
            case EMBRYO_CALCIFICATION_MACHINE -> {
                DinoDNA dna = DinoDNA.of(this.at(0));
                if (dna == null || !this.at(1).is(Items.EGG)) yield IDLE;
                if (eggOf(dna.species()) == null) yield NOT_A_DINOSAUR;
                yield this.at(2).isEmpty() ? WORKING : OUTPUT_FULL;
            }
            case INCUBATOR -> {
                if (!isCreatureEgg(this.at(lane))) yield IDLE;
                yield this.at(INCUBATOR_ENV_SLOT).is(ModItems.PEAT_MOSS.get()) ? WORKING : NEEDS_PEAT_MOSS;
            }
        };
    }

    /** The hybridizer's discs (slots 0-7). */
    private List<DinoDNA> discs() {
        List<DinoDNA> out = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            DinoDNA d = DinoDNA.of(this.at(i));
            if (d != null) out.add(d);
        }
        return out;
    }

    private void complete(ServerLevel level, int lane) {
        switch (this.kind) {
            case DNA_EXTRACTOR -> {
                DinoDNA dna = DinoDNA.of(this.at(0)).withQuality(50 + level.random.nextInt(50));
                ItemStack out = disc(dna);
                int d = this.outputFor(2, 5, out);
                int t = this.extractorTubeSlot(d);
                if (d < 0 || t < 0) return;                  // (no room after all: try again next time)
                this.insert(d, out);
                this.insert(t, new ItemStack(ModItems.EMPTY_TEST_TUBE.get()));
                this.take(0);
                this.take(1);
            }
            case DNA_SEQUENCER -> {
                DinoDNA sample = DinoDNA.of(this.at(lane * 2));
                DinoDNA old = DinoDNA.of(this.at(lane * 2 + 1));
                DinoDNA dna = old == null ? sample.withQuality(DinoDNA.sequencedQuality(level.random))
                        : old.withQuality(old.quality() + 10 + level.random.nextInt(16));
                this.items.setStackInSlot(6 + lane, disc(dna));
                this.take(lane * 2);
                this.take(lane * 2 + 1);
            }
            case DNA_COMBINATOR_HYBRIDIZER -> {
                if (this.mode == MODE_COMBINATOR) {
                    DinoDNA a = DinoDNA.of(this.at(8)), b = DinoDNA.of(this.at(9));
                    this.items.setStackInSlot(11, disc(a.withQuality(Math.max(0, a.quality()) + Math.max(0, b.quality()))));
                    this.take(8);
                    this.take(9);
                } else {
                    List<DinoDNA> discs = this.discs();
                    HybridFormulas.Formula f = HybridFormulas.match(discs.stream().map(DinoDNA::species).distinct().toList());
                    int quality = (int) Math.round(discs.stream().mapToInt(d -> Math.max(0, d.quality())).average().orElse(0));
                    // the new species takes the genetic code of the first disc (as in the original)
                    this.items.setStackInSlot(10, disc(new DinoDNA(f.result(), quality, discs.get(0).code(), DinoDNA.SEX_UNKNOWN)));
                    for (int i = 0; i < 8; i++) if (DinoDNA.of(this.at(i)) != null) this.take(i);
                }
            }
            case DNA_SYNTHESIZER -> {
                ItemStack out = DinoDNA.put(new ItemStack(ModItems.DNA.get()), DinoDNA.of(this.at(0)));
                this.insert(this.outputFor(3, 6, out), out);
                this.take(1);
                this.take(2);
            }
            case EMBRYONIC_MACHINE -> {
                ItemStack out = DinoDNA.put(new ItemStack(ModItems.EMBRYO_SYRINGE.get()), DinoDNA.of(this.at(0)));
                this.insert(this.outputFor(3, 6, out), out);
                this.take(0);
                this.take(1);
                this.take(2);
            }
            case EMBRYO_CALCIFICATION_MACHINE -> {
                DinoDNA dna = DinoDNA.of(this.at(0));
                this.items.setStackInSlot(2, DinoDNA.put(new ItemStack(eggOf(dna.species())), dna));
                this.take(0);
                this.take(1);
            }
            case INCUBATOR -> {
                ItemStack egg = this.at(lane);
                DinoDNA dna = DinoDNA.of(egg);
                if (dna == null) {                          // a nest egg: its species, a fresh code, good DNA
                    dna = new DinoDNA(speciesOfEgg(egg), 100, DinoDNA.randomCode(level.random), DinoDNA.SEX_UNKNOWN);
                }
                // the temperature decides the sex; asexual species (unconfirmed sex) have none
                dna = dna.withSex(!com.prehistoricreborn.genetics.Reproduction.of(dna.species()).hasSexes() ? DinoDNA.SEX_UNKNOWN
                        : this.temperature[lane] > 50 ? DinoDNA.SEX_MALE : DinoDNA.SEX_FEMALE);
                this.items.setStackInSlot(lane, DinoDNA.put(new ItemStack(ModItems.HATCHED_EGG.get()), dna));
                this.take(INCUBATOR_ENV_SLOT);
            }
        }
    }

    // ================================================================================================ GUI buttons

    /**
     * Menu buttons (vanilla's menu-button packet): 0 switches Combinator / Hybridizer; 1000 + lane * 128 + t sets an
     * incubator egg slot's temperature to t (0-100, dragged on the menu's slider).
     */
    public boolean button(int id) {
        if (id == 0 && this.kind == MachineKind.DNA_COMBINATOR_HYBRIDIZER) {
            this.mode = this.mode == MODE_COMBINATOR ? MODE_HYBRIDIZER : MODE_COMBINATOR;
            this.progress[0] = 0;
            this.syncDisplay();
        } else if (this.kind == MachineKind.INCUBATOR && id >= 1000 && id < 1000 + 5 * 128) {
            int lane = (id - 1000) / 128;
            this.temperature[lane] = Mth.clamp((id - 1000) % 128, 0, 100);
        } else {
            return false;
        }
        this.setChanged();
        return true;
    }

    // ================================================================================================ what the renderer shows

    /*
     * What the clients see of the machine (the renderer draws the slots' real items, the status display shows the
     * state and each lane's progress, Jade lists it all): sent with the block-entity update packet (getUpdateTag /
     * handleUpdateTag) whenever the items or the status change, and when a lane's progress passes a sixteenth of its
     * job (at most every PROGRESS_SYNC ticks) - the client runs the bars on between two updates.
     */
    /** Progress is resent when a lane passes one of this many steps of its job... */
    public static final int PROGRESS_STEPS = 16;
    /** ...but not more often than every this many ticks (status and item changes go at once). */
    public static final int PROGRESS_SYNC = 10;

    /** bit 0: Hybridizer mode; bit 1 + slot: the slot holds something. */
    private int display;
    /** Client copy of the slots (what the renderer draws inside the machine). */
    private final ItemStack[] shown;
    /** Client copy of the status and the lanes' progress, and the client game time they arrived at. */
    private int shownStatus = IDLE;
    /** Client: bit n = lane n is running (its bar moves - from 0 too: a lane that has just started or restarted). */
    private int shownRunning;
    private final int[] shownProgress = new int[5];
    private long shownAt;
    /** Server: what was sent last (to send only changes). */
    private int syncedStatus = -1;
    private int syncedRunning = -1;
    /** Server: bit n = lane n worked this tick. */
    private int running;
    private final int[] syncedStep = {-1, -1, -1, -1, -1};
    private long lastSync = Long.MIN_VALUE / 2;

    private int computeDisplay() {
        int d = this.mode == MODE_HYBRIDIZER ? 1 : 0;
        for (int i = 0; i < Math.min(30, this.items.getSlots()); i++) if (!this.at(i).isEmpty()) d |= 2 << i;
        return d;
    }

    /** Server: the items changed (a slot was filled, emptied or swapped): tell the clients. */
    private void syncDisplay() {
        if (this.level == null || this.level.isClientSide) return;
        this.display = this.computeDisplay();
        this.sendUpdate();
    }

    /** Server, every tick: resend when the status or the running lanes change, or a lane's progress passes a step (throttled). */
    private void syncProgress(ServerLevel level) {
        boolean statusChanged = this.status != this.syncedStatus || this.running != this.syncedRunning;
        boolean stepped = false;
        for (int lane = 0; lane < 5; lane++) {
            if (this.step(lane) != this.syncedStep[lane]) stepped = true;
        }
        if (statusChanged || stepped && level.getGameTime() - this.lastSync >= PROGRESS_SYNC) this.sendUpdate();
    }

    private int step(int lane) {
        return this.kind.processTime <= 0 ? 0 : this.progress[lane] * PROGRESS_STEPS / this.kind.processTime;
    }

    private void sendUpdate() {
        if (!(this.level instanceof ServerLevel level)) return;
        this.syncedStatus = this.status;
        this.syncedRunning = this.running;
        for (int lane = 0; lane < 5; lane++) this.syncedStep[lane] = this.step(lane);
        this.lastSync = level.getGameTime();
        level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }

    public boolean hybridizerMode() {
        return (this.display & 1) != 0;
    }

    public boolean slotFilled(int slot) {
        return (this.display & (2 << slot)) != 0;
    }

    /** Client: what a slot holds (as last sent; empty if out of range). */
    public ItemStack shownItem(int slot) {
        return slot >= 0 && slot < this.shown.length ? this.shown[slot] : ItemStack.EMPTY;
    }

    /** Client: the incubator's egg in a lane. */
    public ItemStack shownEgg(int lane) {
        return this.shownItem(lane);
    }

    /** Client: the machine's status (IDLE, WORKING, PAUSED, ... as last sent). */
    public int shownStatus() {
        return this.shownStatus;
    }

    /**
     * Client: how far a lane is through its job (0..1): the last value sent, run on with the game clock while that
     * lane runs - from 0 too, a job that has just started (the server resends every sixteenth of a job, and at once
     * when a lane starts or stops, so the bar never runs far ahead).
     */
    public float shownProgress(int lane, float partialTick) {
        if (lane < 0 || lane >= 5 || this.kind.processTime <= 0) return 0.0F;
        float p = this.shownProgress[lane];
        if (this.shownStatus == WORKING && (this.shownRunning & (1 << lane)) != 0 && this.level != null) {
            p += Math.min(this.kind.processTime / (float) PROGRESS_STEPS, this.level.getGameTime() - this.shownAt + partialTick);
        }
        return Mth.clamp(p / this.kind.processTime, 0.0F, 1.0F);
    }

    /** Client: anything finished waiting to be taken out (an output slot, or a hatched egg in the incubator). */
    public boolean shownDone() {
        for (int i = 0; i < this.shown.length; i++) {
            ItemStack s = this.shown[i];
            if (s.isEmpty()) continue;
            if (this.kind.isOutput(i) || this.kind.slotRole(i) == LabLayouts.ROLE_LANE && s.is(ModItems.HATCHED_EGG.get())) return true;
        }
        return false;
    }

    /** Client: some input is in but the machine is not working (it waits for the rest, or something blocks it). */
    public boolean shownWaiting() {
        for (int i = 0; i < this.shown.length; i++) {
            if (!this.shown[i].isEmpty() && !this.kind.isOutput(i) && !this.shown[i].is(ModItems.HATCHED_EGG.get())) return true;
        }
        return false;
    }

    @Override
    //#if MC >= 12005
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    //#else
    //$$ public CompoundTag getUpdateTag() {
    //$$     HolderLookup.Provider registries = this.level != null ? this.level.registryAccess() : null;
    //#endif
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(CLIENT_VIEW, true);
        tag.putInt("Display", this.computeDisplay());
        tag.putInt("Status", this.status);
        tag.putIntArray("Progress", this.progress);
        tag.putInt("Running", this.running);
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < this.items.getSlots(); i++) {
            ItemStack s = this.at(i);
            if (s.isEmpty()) continue;
            CompoundTag e = com.prehistoricreborn.platform.version.VersionCompat.saveItem(s, registries);
            e.putByte("Slot", (byte) i);
            list.add(e);
        }
        tag.put("Shown", list);
        return tag;
    }

    /**
     * The update tag marker: the client gets this view (not the save data). It arrives through vanilla's
     * loadWithComponents -> loadAdditional on every loader (NeoForge's / Forge's handleUpdateTag and onDataPacket
     * default to that too), and loadAdditional hands it to readClientView.
     */
    private static final String CLIENT_VIEW = "ClientView";

    private void readClientView(CompoundTag tag, HolderLookup.Provider registries) {
        this.display = tag.getInt("Display");
        this.shownStatus = tag.getInt("Status");
        this.shownRunning = tag.getInt("Running");
        int[] p = tag.getIntArray("Progress");
        for (int i = 0; i < 5; i++) this.shownProgress[i] = i < p.length ? p[i] : 0;
        this.shownAt = this.level != null ? this.level.getGameTime() : 0L;
        java.util.Arrays.fill(this.shown, ItemStack.EMPTY);
        net.minecraft.nbt.ListTag list = tag.getList("Shown", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int k = 0; k < list.size(); k++) {
            CompoundTag e = list.getCompound(k);
            int slot = e.getByte("Slot") & 255;
            if (slot < this.shown.length) this.shown[slot] = com.prehistoricreborn.platform.version.VersionCompat.loadItem(registries, e);
        }
    }

    @Nullable
    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }


    // client-side animation clock (eases the moving parts up to speed and down again)
    public float animTime;
    public float animSpeed;
    public long animLastFrame;

    // ================================================================================================ misc

    private void playWorkSound(Level level) {
        if (this.kind.soundInterval <= 0 || this.soundCooldown > 0) return;
        this.soundCooldown = this.kind.soundInterval;
        this.play(level, this.kind.workSound(), 0.45F, 0.95F + level.random.nextFloat() * 0.1F);
    }

    private void play(Level level, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
    }

    public int comparatorSignal() {
        int best = 0;
        for (int lane = 0; lane < this.kind.lanes; lane++) best = Math.max(best, this.progress[lane]);
        if (best > 0) return 1 + Mth.floor(14.0F * best / this.kind.processTime);
        return ItemStackHandler.calcRedstone(this.items);
    }

    public void dropContents() {
        if (this.level == null) return;
        for (int i = 0; i < this.items.getSlots(); i++) {
            ItemStack s = this.items.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), s.copy());
            this.items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new LabMenu(containerId, inventory, this);
    }

    //#if MC >= 12105
    //$$ /** 1.21.5: the block's onRemove is gone; the block entity drops what it holds when the machine is broken. */
    //$$ @Override
    //$$ public void preRemoveSideEffects(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
    //$$     this.dropContents();
    //$$     super.preRemoveSideEffects(pos, state);
    //$$ }
    //$$
    //#endif
    // ================================================================================================ persistence

    @Override
    //#if MC >= 12106
    //$$ protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
    //$$     super.saveAdditional(output);
    //$$     CompoundTag tag = new CompoundTag();
    //$$     this.saveTag(tag, this.level != null ? this.level.registryAccess() : null);
    //$$     com.prehistoricreborn.platform.version.NbtCompat.store(output, tag);
    //$$ }
    //$$
    //$$ /** 1.21.1's save (into a CompoundTag), stored flat by saveAdditional. */
    //$$ private void saveTag(CompoundTag tag, HolderLookup.Provider registries) {
    //#elseif MC >= 12005
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
    //#else
    //$$ protected void saveAdditional(CompoundTag tag) {
    //$$     super.saveAdditional(tag);
    //$$     HolderLookup.Provider registries = this.level != null ? this.level.registryAccess() : null;
    //#endif
        tag.put("Items", this.items.serializeNBT(registries));
        tag.putIntArray("Progress", this.progress);
        tag.putIntArray("Temperature", this.temperature);
        tag.putInt("Mode", this.mode);
    }

    @Override
    //#if MC >= 12106
    //$$ protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
    //$$     super.loadAdditional(input);
    //$$     this.loadTag(com.prehistoricreborn.platform.version.NbtCompat.read(input), input.lookup());
    //$$ }
    //$$
    //$$ private void loadTag(CompoundTag tag, HolderLookup.Provider registries) {
    //#elseif MC >= 12005
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
    //#else
    //$$ public void load(CompoundTag tag) {
    //$$     super.load(tag);
    //$$     HolderLookup.Provider registries = this.level != null ? this.level.registryAccess() : null;
    //#endif
        if (tag.getBoolean(CLIENT_VIEW)) {                            // the client's view (getUpdateTag), not save data
            this.readClientView(tag, registries);
            return;
        }
        if (tag.contains("Items")) {
            ItemStackHandler loaded = new ItemStackHandler();
            loaded.deserializeNBT(registries, tag.getCompound("Items"));
            for (int i = 0; i < this.items.getSlots(); i++) {
                this.items.setStackInSlot(i, i < loaded.getSlots() ? loaded.getStackInSlot(i) : ItemStack.EMPTY);
            }
        }
        int[] p = tag.getIntArray("Progress");
        for (int i = 0; i < Math.min(p.length, 5); i++) this.progress[i] = p[i];
        int[] t = tag.getIntArray("Temperature");
        for (int i = 0; i < Math.min(t.length, 5); i++) this.temperature[i] = t[i];
        if (tag.contains("Mode")) this.mode = tag.getInt("Mode");
        this.display = this.computeDisplay();
    }

    // ================================================================================================ container view
    // Vanilla hoppers (and Fabric's transfer API, which wraps vanilla containers) see the machine through these, with the
    // same rules as the item handler: inputs go in where valid, only outputs and finished Hatched Eggs come out.

    private int[] allSlots;

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (this.allSlots == null) {
            this.allSlots = new int[this.items.getSlots()];
            for (int i = 0; i < this.allSlots.length; i++) this.allSlots[i] = i;
        }
        return this.allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !stack.isEmpty() && this.automation.insertItem(slot, stack, true).getCount() < stack.getCount();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !this.automation.extractItem(slot, 1, true).isEmpty();
    }

    @Override
    public int getContainerSize() {
        return this.items.getSlots();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.items.getSlots(); i++) if (!this.items.getStackInSlot(i).isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.items.extractItem(slot, amount, false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack s = this.items.getStackInSlot(slot);
        this.items.setStackInSlot(slot, ItemStack.EMPTY);
        return s;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.setStackInSlot(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return this.items.isItemValid(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.items.getSlots(); i++) this.items.setStackInSlot(i, ItemStack.EMPTY);
    }

    // ================================================================================================ inventories

    private class MachineItems extends ItemStackHandler {
        MachineItems(int size) {
            super(size);
        }

        @Override
        protected void onContentsChanged(int slot) {
            LabMachineBlockEntity.this.setChanged();
            LabMachineBlockEntity.this.syncDisplay();
        }

        @Override
        public int getSlotLimit(int slot) {
            return LabMachineBlockEntity.this.kind.slotRole(slot) == LabLayouts.ROLE_LANE ? 1 : super.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            MachineKind kind = LabMachineBlockEntity.this.kind;
            return kind.isOutput(slot) || kind.slotRole(slot) == LabLayouts.ROLE_LANE && stack.is(ModItems.HATCHED_EGG.get())
                    || accepts(kind, slot, stack, LabMachineBlockEntity.this.level);
        }
    }

    /**
     * What hoppers and pipes see: inputs can be inserted where they are valid; only outputs and finished Hatched
     * Eggs can be extracted.
     */
    private class AutomationHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return LabMachineBlockEntity.this.items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return LabMachineBlockEntity.this.items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (LabMachineBlockEntity.this.kind.isOutput(slot) || !this.isItemValid(slot, stack)) return stack;
            return LabMachineBlockEntity.this.items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            MachineKind kind = LabMachineBlockEntity.this.kind;
            boolean hatched = kind.slotRole(slot) == LabLayouts.ROLE_LANE && LabMachineBlockEntity.this.at(slot).is(ModItems.HATCHED_EGG.get());
            return kind.isOutput(slot) || hatched ? LabMachineBlockEntity.this.items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return LabMachineBlockEntity.this.items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !LabMachineBlockEntity.this.kind.isOutput(slot) && accepts(LabMachineBlockEntity.this.kind, slot, stack, LabMachineBlockEntity.this.level);
        }
    }
}
