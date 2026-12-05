package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Livyatan melvillei: the raptorial sperm whale of the Miocene seas off Peru (the Pisco Formation, ~9-10 million years
 * ago; teeth from Chile, Australia, South Africa and California show it roamed far) - ~16 blocks long (the holotype's
 * 13.5-17.5 m), a 3 m skull, and the largest biting teeth of any animal (up to 36 cm) in BOTH jaws, unlike the toothless
 * upper jaw of today's sperm whale. Named for Leviathan and for Herman Melville (Moby-Dick). A WHALE on the swimmer
 * framework (MarineAnimal): it never leaves the water, breathes air, and lies helpless if stranded. Its own:
 * <ul>
 *   <li><b>An air-breather</b>: it holds its breath for a long dive (config, 5 minutes), then surfaces and BLOWS - a
 *       bushy spout thrown forward and to the left from its one blowhole (the sperm whale's), with the roar of the
 *       exhale - and fills its lungs in a few breaths.</li>
 *   <li><b>Echolocation</b>: the spermaceti organ in its head focused sound like the sperm whale's (Lambert et al. 2010).
 *       Every few seconds while it hunts or is hungry it sends out a train of clicks (you hear them): everything that
 *       swims within 48 blocks is LOCATED - through murky water, darkness and round corners - and counts as seen; its
 *       prey (and you) glow for a moment (config). Hiding in deep, dark water does not work against it.</li>
 *   <li><b>The stunning click</b> (speculative - the "big bang" hypothesis for sperm whales, proposed for Livyatan's
 *       organ too): close to its quarry it fires one huge click: small fish and squid in front of it are stunned
 *       (killed, if tiny), swimmers are dazed (nausea, slowness).</li>
 *   <li><b>The head-butt ram</b> (one hypothesis for the spermaceti organ; sperm whales have rammed and sunk ships - the
 *       whaleship Essex, 1820, the story behind Moby-Dick): at a big quarry, a rival or a BOAT it charges in with its
 *       jaws clamped and drives the great forehead into it - a crushing blow that throws it aside, and knocks you
 *       right out of your boat (the boat may break: config).</li>
 *   <li><b>Grip and tear</b>: its teeth interlocked and sheared past each other - it clamps on and tears. Every bite
 *       leaves a bleeding wound; anything big loses a chunk of its health with it. Anything up to the size of a horse
 *       or a player is seized and dragged under (like a killer whale drowning its prey); small prey is swallowed.</li>
 *   <li><b>The apex hunter of its seas</b>: it hunted whales of 7-10 m, seals, sharks and dolphins. It goes for dolphins,
 *       squid, turtles, fish, drowned and guardians, the mod's marine reptiles and fish (it is the Mosasaurus' match: it
 *       fights it on sight, config), dinosaurs in the water - and players in the water or in boats, on sight.</li>
 *   <li><b>Pods</b> (speculative: today's sperm whales live in pods; nothing is known of Livyatan's social life):
 *       Livyatans tolerate each other, and when one goes for something, the others near it join the hunt.</li>
 *   <li><b>Lobtailing</b>: whatever comes at it from behind gets the flukes - a slap that hurls it away; and now and then
 *       at the surface it <b>breaches</b>, a whole whale out of the water, crashing down in a wave that swamps boats.</li>
 *   <li>A mammal: <b>live birth</b> in the water (lab eggs hatch in the water too), a calf of ~4 blocks that follows its
 *       mother; the adults defend it. Its calls carry far through the sea.</li>
 *   <li><b>Four colour schemes</b>: Pisco, Melville (the white whale), Beaumaris and Bahia; a calf takes a parent's.</li>
 * </ul>
 */
public class Livyatan extends MarineAnimal {

    /** Renderer scale (one block = 10 model units): ~16 blocks from snout to fluke, 3.2 blocks deep. */
    public static final float LIVY_MODEL_SCALE = 1.6F;
    /** A newborn calf's size (of an adult's): ~4 blocks long (a sperm whale's calf is 4 m). */
    public static final float LIVY_BABY_SCALE = 0.25F;
    /** The colour schemes, by variant id (textures/entity/livyatan/<name>.png). Never reorder (saved, and on eggs). */
    public static final String[] VARIANT_NAMES = {"pisco", "melville", "beaumaris", "bahia"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/livyatan/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/livyatan/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How long a creature stays "located" after a click train (ticks). */
    private static final int ECHO_MEMORY = 100;

    private int echoCooldown = 60;
    private int stunCooldown = 100;
    private int ramCooldown = 60;
    private int seizeCooldown;
    private int tailCooldown;
    private int breachCooldown = 2400;
    private int callCooldown = 600;
    /** Ticks left of the ram's charge (the model's charge pose), then the ram itself. */
    private int chargeTicks;
    private int ramPhaseTicks;
    @Nullable
    private Boat ramBoat;
    /** Entity ids it has located by echolocation -> the tick until which it knows where they are. */
    private final java.util.Map<Integer, Integer> echoContacts = new java.util.HashMap<>();
    /** When it last sent out a click train (Jade: "echolocating"). */
    private int lastEchoTick = -1000;
    /** Damage multiplier of the strike being resolved right now (the ram). */
    private float strikeMul = 1.0F;
    /** (guards the pod call against calling itself back) */
    private boolean rallying;

    public Livyatan(EntityType<? extends Livyatan> type, Level level) {
        super(type, level);
        this.xpReward = 160;
        // the great head out in front, the short join to the trunk, the long tail stock (adult offsets in blocks at the
        // Indominus' scale: this model is drawn at 1.6, a third bigger)
        this.placePart("head", 4.3F, 0.2F);
        this.placePart("neck", 2.8F, 0.15F);
        this.placePart("tail_base", -3.4F, 0.45F);
        this.placePart("tail_mid", -4.9F, 0.6F);
        this.placePart("tail_tip", -6.4F, 0.75F);
    }

    public static AttributeSupplier.Builder createLivyatanAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Livyatan";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.getHeldPrey() != null ? name + " (prey in its jaws)" : this.isStranded() ? name + " (stranded)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return LIVY_MODEL_SCALE * (this.isBaby() ? LIVY_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? LIVY_BABY_SCALE : 1.0F;
    }

    /** No chromatophores. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    // =========================================================================== the swimmer's settings

    /** A deep diver: it holds its breath for minutes (config), then comes up and blows. */
    @Override
    public int airSeconds() {
        return Math.max(20, IndominusConfig.livyBreathSeconds());
    }

    @Override
    public int strandTolerance() {
        return IndominusConfig.livyStranding() ? (this.isBaby() ? 600 : 900) : Integer.MAX_VALUE;
    }

    @Override
    public double swimSpeedFactor() {
        return this.isBaby() ? 0.1D : 0.12D;      // cruising ~0.2 blocks a tick, a full chase ~0.45: faster than you swim
    }

    /** A whale turns in wide arcs. */
    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 16.0F : 5.5F;
    }

    @Override
    public float mouthAhead() {
        return 1.2F;
    }

    @Override
    public float biteReach() {
        return 2.2F;
    }

    /** (Its breaches are displays at the surface, not leaps at prey: see tickBreachDisplay. Prey above the surface is out of reach.) */
    @Override
    public boolean canBreach() {
        return false;
    }

    @Override
    public boolean ambushesFromBelow() {
        return true;
    }

    @Override
    public double bloodScentRange() {
        return this.isBaby() ? 0.0D : 48.0D;
    }

    /** A mammal: a calf born in the water. */
    @Override
    public boolean givesLiveBirth() {
        return true;
    }

    /** Anything it can carry off in its jaws (people, villagers, animals up to a horse, small dinosaurs): dragged under. */
    @Override
    public boolean canSeize(LivingEntity e) {
        if (!IndominusConfig.livyDragUnder() || this.isBaby() || !e.isAlive() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r && !(r.isBaby() || dwarfs(this, r))) return false;
        return e.getBbWidth() <= 1.6F && e.getBbHeight() <= 2.6F;
    }

    @Override
    protected int holdDuration() {
        return 100 + this.random.nextInt(40);
    }

    /** A player is held for a few seconds (config) - dangerous, not a certain death. */
    @Override
    protected int holdDuration(LivingEntity prey) {
        if (prey instanceof Player) return Math.max(10, (int) Math.round(IndominusConfig.livyDragSecondsPlayers() * 20.0D));
        return this.holdDuration();
    }

    @Override
    protected float holdDamage(LivingEntity prey) {
        return prey instanceof Player ? 0.12F : 0.35F;
    }

    @Override
    protected float releaseBite(LivingEntity prey) {
        return prey instanceof Player ? 0.0F : 1.2F;
    }

    @Override
    protected float escapeThreshold(LivingEntity prey) {
        return prey instanceof Player ? 6.0F : super.escapeThreshold(prey);
    }

    /** Only what is in the water, or on a boat on it: it never leaps at prey (and never chases anything inland). */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e.isInWater()) return true;
        Entity v = e.getVehicle();
        return v instanceof Boat boat && (boat.isInWater() || this.overWater(boat.getX(), boat.getY(), boat.getZ(), 2));
    }

    // =========================================================================== echolocation

    /** Did a click train locate this creature in the last few seconds? */
    public boolean isEchoContact(@Nullable LivingEntity e) {
        return e != null && this.echoContacts.getOrDefault(e.getId(), 0) > this.tickCount;
    }

    /** Did it just send out a click train? (Jade) */
    public boolean isEchoLocating() {
        return this.tickCount - this.lastEchoTick < 60;
    }

    /** It "sees" what its clicks located: through murky water, darkness and round corners. */
    @Override
    public boolean canSee(LivingEntity e, boolean hunting) {
        return super.canSee(e, hunting) || IndominusConfig.livyEcholocation() && this.isEchoContact(e) && e.isAlive();
    }

    /** Every few seconds, hunting or hungry: a train of clicks - everything that swims within range is located. */
    private void tickEcholocation() {
        if (!IndominusConfig.livyEcholocation() || this.isBaby() || !this.isInWater() || --this.echoCooldown > 0) return;
        if (this.getBehaviourState() == IndominusState.SLEEP) {
            this.echoCooldown = 100;
            return;
        }
        LivingEntity target = this.getTarget();
        boolean searching = target != null || this.wantsFood() || this.getBehaviourState() == IndominusState.ALERT;
        if (!searching) {
            this.echoCooldown = 200 + this.random.nextInt(200);
            return;
        }
        this.echoCooldown = (target != null ? 80 : 140) + this.random.nextInt(60);
        double range = IndominusConfig.livyEchoRange();
        this.echoContacts.clear();
        this.lastEchoTick = this.tickCount;
        this.playSound(ModSounds.LIVY_CLICK.get(), 3.0F, 0.9F + this.random.nextFloat() * 0.2F);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        int found = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range),
                e -> e != this && e.isAlive() && (e.isInWater() || e.getVehicle() instanceof Boat)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (this.distanceToSqr(e) > range * range) continue;
            this.echoContacts.put(e.getId(), this.tickCount + ECHO_MEMORY);
            found++;
            if (!this.isHuntable(e)) continue;
            if (IndominusConfig.livyEchoReveal() && !(e instanceof Livyatan)) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, false, false), this);
            }
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        ModLog.debug("{} echolocates: {} contacts in {} blocks", ModLog.who(this), found, (int) range);
        if (target == null && best != null && this.canHunt() && !this.isRetreating()) {
            ModLog.info("{} LOCATES {} by echolocation ({} blocks)", ModLog.who(this), ModLog.who(best), ModLog.num(Math.sqrt(bestD), 1));
            this.setTarget(best);
        }
    }

    /**
     * The stunning click (speculative): one huge click into the cone in front - small fish and squid are stunned (tiny
     * ones killed), everything else in the water dazed: swimmers get nausea and slowness.
     */
    private void stunClick(LivingEntity target) {
        this.stunCooldown = 300 + this.random.nextInt(200);
        float s = this.sizeFactor();
        Vec3 mouth = this.mouthPoint();
        double range = 14.0D * s;
        this.playSound(ModSounds.LIVY_CLICK.get(), 5.0F, 0.55F);
        if (this.level() instanceof ServerLevel sl) {
            Vec3 dir = target.getBoundingBox().getCenter().subtract(mouth).normalize();
            for (int k = 1; k <= 4; k++) {
                Vec3 p = mouth.add(dir.scale(k * 2.2D * s));
                sl.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        int hit = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(mouth, mouth).inflate(range),
                e -> e != this && e.isAlive() && e.isInWater() && !(e instanceof Livyatan)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            Vec3 c = e.getBoundingBox().getCenter();
            if (c.distanceTo(mouth) > range || !this.isFacing(c.x, c.z, 35.0F)) continue;
            hit++;
            if (!(e instanceof Player) && !(e instanceof IndominusRex) && e.getBbWidth() <= 1.0F && e.getMaxHealth() <= 20.0F) {
                e.hurt(this.damageSources().mobAttack(this), e.getMaxHealth() <= 6.0F ? 100.0F : 6.0F);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 5), this);
            } else if (e instanceof Player) {
                e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0), this);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), this);
            } else {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            }
        }
        ModLog.info("{} fires a STUNNING CLICK at {} ({} creatures caught in it)", ModLog.who(this), ModLog.who(target), hit);
    }

    // =========================================================================== temperament & prey

    /** A natural predator: it hunts to eat and fights back (the lab hybrids attack everything). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * Prey (when it is hungry or hurt): anything in the water it can overpower - fish, squid, dolphins, turtles,
     * axolotls, drowned, guardians, animals swimming, the mod's smaller swimmers (the Dunkleosteus) and dinosaurs in the
     * water much smaller than it.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || e instanceof Player || e instanceof Livyatan || this.isBaby()) return false;
        if (!this.canReach(e)) return false;
        if (dangling(e)) return true;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof IndominusRex r) return r.isBaby() || dwarfs(this, r);
        return e.getBbWidth() < 3.5F && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.8F;
    }

    /** Livyatans tolerate each other (a pod); any other big hunter in its sea is a rival. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Livyatan) return false;
        return super.isRival(other);
    }

    /** Its pod: every other Livyatan (it hunts with them, and they defend each other's calves). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Livyatan && IndominusConfig.livyPods() || super.isAlly(other);
    }

    /**
     * What it goes for once it sees (or hears) it: players and villagers in the water or in boats (config: on sight);
     * prey ({@link #isPrey}); the Mosasaurus - its match, the other giant of the seas (config); a lab-made killer in
     * the water; whatever attacked it or its pod.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof IndominusRex other) {
            if (e == this || !other.isAlive() || !this.canAttack(other) || this.isRetreating() || this.isBaby()) return false;
            if (!this.canReach(other) || this.isAlly(other)) return false;
            if (other instanceof Mosasaurus) return IndominusConfig.livyFightsMosasaurus() && !other.isBaby() || this.provokedBy(other) || this.isPrey(other);
            return this.isPrey(other) || this.provokedBy(other) || other.killsOnSight() && !other.isBaby();
        }
        return super.isHuntable(e);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON)
                || stack.is(Items.CHICKEN) || stack.is(Items.RABBIT) || stack.is(Items.ROTTEN_FLESH);
    }

    /** When it goes for something, the pod comes too (config; speculative). */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target == null || target == old || this.rallying || this.level().isClientSide() || this.isBaby() || !IndominusConfig.livyPods()) return;
        this.rallying = true;
        try {
            for (Livyatan mate : this.level().getEntitiesOfClass(Livyatan.class, this.getBoundingBox().inflate(48.0D),
                    m -> m != this && !m.isBaby() && m.isAlive() && m.getTarget() == null && m.isInWater())) {
                if (mate.canAttack(target) && mate.canReach(target) && !(target instanceof Livyatan)) {
                    ModLog.info("{} joins its pod-mate {} against {}", ModLog.who(mate), ModLog.who(this), ModLog.who(target));
                    mate.rallying = true;
                    try {
                        mate.setTarget(target);
                    } finally {
                        mate.rallying = false;
                    }
                }
            }
        } finally {
            this.rallying = false;
        }
    }

    // =========================================================================== attacks

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.isBaby() || !this.isInWater() || this.chargeTicks > 0) return false;
        float s = this.sizeFactor();
        // something behind it, close: the flukes (lobtailing)
        if (this.tailCooldown <= 0 && this.inArc(target, 10.0D, 50.0F, true) && !this.inArc(target, 6.0D, 90.0F, false)) {
            this.tailCooldown = 80 + this.random.nextInt(40);
            this.startAttack(IndominusAction.TAIL_WHIP, target);
            return true;
        }
        if (!sees) return false;
        // the head-butt: a boat, a rival or anything big, a few lengths ahead
        Boat boat = target.getVehicle() instanceof Boat b ? b : null;
        boolean big = boat != null || target.getBbWidth() >= 1.4F || target instanceof IndominusRex r && !r.isBaby() && !dwarfs(this, r);
        if (IndominusConfig.livyHeadRam() && this.ramCooldown <= 0 && big && dist > 3.0D * s && dist < 16.0D * s
                && this.isFacing(target.getX(), target.getZ(), 25.0F) && this.strikeClear(this.headCenter(), target)) {
            this.startRam(target, boat);
            return true;
        }
        // the stunning click (speculative): close to its quarry, in front
        if (IndominusConfig.livyStunClick() && this.stunCooldown <= 0 && dist < 12.0D * s && dist > 2.0D * s
                && this.isFacing(target.getX(), target.getZ(), 30.0F)) {
            this.stunClick(target);
            return false;                                   // (the hunt goes on: the bite follows)
        }
        // seize it and drag it under
        if (this.seizeCooldown <= 0 && this.getHeldPrey() == null && target.isInWater() && this.canSeize(target)
                && this.canBiteMarine(target) && this.random.nextInt(2) == 0) {
            this.seizeCooldown = 200 + this.random.nextInt(100);
            this.startAttack(IndominusAction.GRAB, target);
            return true;
        }
        return false;
    }

    /** The charge: a burst of speed at it, jaws clamped, forehead first; the HEADBUTT lands as it arrives. */
    private void startRam(LivingEntity target, @Nullable Boat boat) {
        Vec3 aim = (boat != null ? boat.position() : target.getBoundingBox().getCenter()).subtract(this.headCenter());
        double len = aim.length();
        if (len < 1.0E-3D) return;
        Vec3 dir = aim.scale(1.0D / len);
        double burst = Mth.clamp(len * 0.08D, 0.5D, 1.0D);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.3D).add(dir.scale(burst)));
        this.hasImpulse = true;
        this.ramCooldown = 220 + this.random.nextInt(120);
        this.chargeTicks = Mth.clamp((int) (len / Math.max(0.3D, burst) * 0.5D), 6, 20);
        this.ramBoat = boat;
        this.setTarget(target);
        if (this.level() instanceof ServerLevel sl) {
            Vec3 tail = this.bodyPoint(-6.0F, 1.2F);
            sl.sendParticles(ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 30, 1.0D, 0.6D, 1.0D, 0.15D);
        }
        ModLog.info("{} CHARGES to ram {}{} ({} blocks)", ModLog.who(this), boat != null ? "the boat of " : "", ModLog.who(target), ModLog.num(len, 1));
    }

    private void tickRam() {
        if (this.chargeTicks <= 0) return;
        this.chargeTicks--;
        this.setMarinePhase(MarinePhase.RAM);                          // (jaws clamped, the forehead leading)
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            this.chargeTicks = 0;
            this.ramBoat = null;
            return;
        }
        float s = this.sizeFactor();
        Vec3 aimAt = this.ramBoat != null ? this.ramBoat.position() : t.getBoundingBox().getCenter();
        double d = this.mouthPoint().distanceTo(aimAt);
        // keep driving at it
        Vec3 dir = aimAt.subtract(this.headCenter()).normalize();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6D).add(dir.scale(0.45D)));
        this.turnBodyToward(aimAt.x, aimAt.z, 6.0F);
        if (d < (this.biteReach() + 1.5D) * s || this.chargeTicks == 0) {
            this.chargeTicks = 0;
            this.ramPhaseTicks = 12;
            this.startAttack(IndominusAction.HEADBUTT, t);
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeFactor();
        if (action == IndominusAction.HEADBUTT) {
            Boat boat = this.ramBoat;
            this.ramBoat = null;
            if (boat != null && boat.isAlive() && this.mouthPoint().distanceToSqr(boat.position()) < Mth.square(5.0D * s)) {
                this.smashBoat(boat);
                if (target != null && target.isAlive() && target.distanceToSqr(this) < Mth.square(10.0D * s)) this.hurtOne(target, 0.6F, 1.5F);
                return;
            }
            if (target != null && target.isAlive() && this.mouthPoint().distanceTo(target.getBoundingBox().getCenter())
                    < (this.biteReach() + 2.0D) * s + target.getBbWidth()) {
                // the battering ram: a crushing blow that hurls it aside and leaves it reeling
                this.strikeMul = (float) IndominusConfig.livyRamDamage();
                try {
                    this.hurtOne(target, 1.0F, 4.0F);
                } finally {
                    this.strikeMul = 1.0F;
                }
                Vec3 push = Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(1.2D).add(0.0D, 0.5D, 0.0D);
                target.setDeltaMovement(target.getDeltaMovement().add(push));
                target.hurtMarked = true;
                if (target.isAlive()) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
                SoundEvent thud = VanillaSounds.get("entity.zombie.attack_wooden_door");
                if (thud != null) this.playSound(thud, 2.0F, 0.5F);
                ModLog.info("{} RAMS {} with its head", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.TAIL_WHIP) {
            // lobtailing: the flukes come down on everything close behind it
            Vec3 tail = this.bodyPoint(-6.5F, 1.2F);
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(tail, tail).inflate(3.5D * s, 3.0D * s, 3.5D * s),
                    e -> e != this && e.isAlive() && !(e instanceof Livyatan) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                this.hurtOne(e, 0.7F, 3.0F);
                e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.6D, 0.0D));
                e.hurtMarked = true;
            }
            for (Boat b : this.boatsNear(tail, 4.0D * s)) {
                if (!b.getPassengers().isEmpty()) this.capsize(b);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, tail.x, tail.y + 1.0D, tail.z, 60, 2.0D * s, 0.5D, 2.0D * s, 0.3D);
            }
            SoundEvent splash = VanillaSounds.get("entity.generic.splash");
            if (splash != null) this.playSound(splash, 3.0F, 0.6F);
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Its blows: a player never takes more than a share of their max health from one (config: playerHitCap). */
    @Override
    protected void hurtOne(LivingEntity target, float damageMul, float knockback) {
        float mul = damageMul * this.strikeMul;
        if (target instanceof Player p && !this.isBaby()) {
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * mul;
            float cap = (float) (p.getMaxHealth() * IndominusConfig.livyPlayerHitCap());
            if (damage > cap && damage > 0.0F) mul *= cap / damage;
        }
        super.hurtOne(target, mul, knockback);
    }

    /**
     * Grip and tear: small prey is swallowed whole; anything else is clamped and torn - the wound bleeds (laceration),
     * and a big animal loses a chunk with it (a share of its max health).
     */
    @Override
    protected void marineBite(LivingEntity target) {
        if (!(target instanceof Player) && !(target instanceof IndominusRex) && target.getBbWidth() <= 1.0F && target.getMaxHealth() <= 30.0F) {
            ModLog.info("{} swallows {} whole", ModLog.who(this), ModLog.who(target));
            target.hurt(this.damageSources().mobAttack(this), target.getMaxHealth() * 10.0F);
            this.setLastHurtMob(target);
            if (!target.isAlive()) {
                this.onSwallowed(target);
                return;
            }
        }
        super.marineBite(target);
        if (!target.isAlive() || this.isBaby()) return;
        if (IndominusConfig.livyTearingBite()) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
            if (!(target instanceof Player) && target.getBbWidth() >= 1.4F) {
                float chunk = Math.min(40.0F, target.getMaxHealth() * 0.06F);
                target.hurt(this.damageSources().mobAttack(this), chunk);
                ModLog.debug("{} tears a chunk out of {} ({})", ModLog.who(this), ModLog.who(target), ModLog.num(chunk, 1));
            }
        }
    }

    /** Smashes into a boat: its riders are thrown into the water, and the boat may break apart (config). */
    public void smashBoat(Boat boat) {
        this.capsize(boat);
        boat.setDeltaMovement(boat.getDeltaMovement().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(0.8D)).add(0.0D, 0.7D, 0.0D));
        boat.hurtMarked = true;
        SoundEvent crack = VanillaSounds.get("entity.zombie.break_wooden_door");
        if (crack != null) this.level().playSound(null, boat.getX(), boat.getY(), boat.getZ(), crack, this.getSoundSource(), 1.8F, 0.55F);
        ModLog.info("{} RAMS a boat{}", ModLog.who(this), IndominusConfig.livyBreakBoats() ? " and smashes it" : "");
        if (IndominusConfig.livyBreakBoats()) boat.hurt(this.damageSources().mobAttack(this), 1000.0F);
    }

    /** Everyone in the boat is thrown out into the water. */
    private void capsize(Boat boat) {
        List<Entity> riders = new ArrayList<>(boat.getPassengers());
        boat.ejectPassengers();
        for (Entity e : riders) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            e.setDeltaMovement(Math.cos(ang) * 0.5D, 0.8D, Math.sin(ang) * 0.5D);
            e.hurtMarked = true;
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, boat.getX(), boat.getY() + 0.5D, boat.getZ(), 60, 1.2D, 0.4D, 1.2D, 0.3D);
        }
        ModLog.info("{} throws {} out of a boat", ModLog.who(this), riders.size());
    }

    @Override
    protected void onSwallowed(LivingEntity prey) {
        super.onSwallowed(prey);
        if (prey.getBbWidth() > 0.9F) this.heal(this.getMaxHealth() * 0.08F);
    }

    // =========================================================================== the blow & the breach

    /**
     * The blow: a bushy spout thrown forward and to the LEFT, as the sperm whale's from its one blowhole at the front of
     * the head, with the roar of the exhale.
     */
    @Override
    public void onBlow() {
        float s = this.sizeFactor();
        this.playSound(ModSounds.LIVY_BLOW.get(), this.isBaby() ? 0.8F : 2.5F, this.isBaby() ? 1.4F : 1.0F);
        SoundEvent hiss = VanillaSounds.get("block.fire.extinguish");     // (the spray: vanilla's hiss, pitched down)
        if (hiss != null) this.playSound(hiss, this.isBaby() ? 0.4F : 1.2F, this.isBaby() ? 1.2F : 0.55F);
        if (!(this.level() instanceof ServerLevel sl)) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        Vec3 left = new Vec3(Mth.cos(yaw), 0.0D, Mth.sin(yaw));
        Vec3 hole = this.bodyPoint(4.5F, 2.3F).add(left.scale(0.5D * s));
        double top = this.surfaceY(hole.x, hole.z, hole.y);
        if (hole.y < top - 0.6D) hole = new Vec3(hole.x, top, hole.z);       // (it only blows with the blowhole out)
        Vec3 slant = fwd.scale(0.55D).add(left.scale(0.35D)).add(0.0D, 1.0D, 0.0D).normalize();
        int steps = this.isBaby() ? 4 : 9;
        for (int k = 0; k < steps; k++) {
            Vec3 p = hole.add(slant.scale(k * 0.45D * s));
            double spread = 0.1D + k * 0.06D * s;
            sl.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 3 + k / 2, spread, spread * 0.6D, spread, 0.01D);
            sl.sendParticles(ParticleTypes.SPLASH, p.x, p.y, p.z, 6, spread, spread * 0.5D, spread, 0.05D);
        }
    }

    /** Now and then at the surface, not hunting: it breaches - a whole whale out of the water - and crashes down. */
    private void tickBreachDisplay() {
        if (--this.breachCooldown > 0) return;
        this.breachCooldown = 3600 + this.random.nextInt(3600);
        if (!IndominusConfig.livyBreaching() || this.isBaby() || !this.isInWater() || this.getTarget() != null || this.isBreaching()
                || this.getHeldPrey() != null || this.getBehaviourState() == IndominusState.SLEEP || this.isRetreating()) {
            return;
        }
        double surface = this.surfaceY(this.getX(), this.getZ(), this.getY());
        if (surface - this.getY() > 10.0D || this.waterDepthAt(this.getX(), this.getZ(), this.getY()) < 8) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(this.getX() - Mth.sin(yaw) * 6.0D, surface + 3.0D, this.getZ() + Mth.cos(yaw) * 6.0D);
        ModLog.info("{} breaches", ModLog.who(this));
        this.breachAt(ahead, null);
    }

    /** The crash of a breach: a wave that swamps boats close by and tumbles swimmers. */
    @Override
    protected void onSplashdown(double strength) {
        float s = this.sizeFactor();
        Vec3 c = this.position();
        for (Boat boat : this.boatsNear(c, 7.0D * s)) {
            if (!boat.getPassengers().isEmpty() && this.random.nextFloat() < 0.6F) this.capsize(boat);
            else boat.setDeltaMovement(boat.getDeltaMovement().add(boat.position().subtract(c).normalize().scale(0.6D)).add(0.0D, 0.3D, 0.0D));
        }
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(7.0D * s, 3.0D, 7.0D * s),
                e -> e != this && e.isInWater() && !(e instanceof Livyatan))) {
            Vec3 away = e.position().subtract(c);
            Vec3 push = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.4D, 0.0D) : away.normalize().scale(0.8D).add(0.0D, 0.3D, 0.0D);
            e.setDeltaMovement(e.getDeltaMovement().add(push));
            e.hurtMarked = true;
        }
    }

    // =========================================================================== young

    /** The pod defends its calves: whatever hurts one has every adult close by coming for it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isBaby() && source.getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof Livyatan)) {
            this.playSound(ModSounds.LIVY_CALF.get(), 1.2F, this.getVoicePitch());
            for (Livyatan adult : this.level().getEntitiesOfClass(Livyatan.class, this.getBoundingBox().inflate(48.0D),
                    m -> !m.isBaby() && m.isAlive() && m.getTarget() == null)) {
                if (adult.canAttack(attacker) && adult.canReach(attacker)) {
                    ModLog.info("{} defends a calf against {}", ModLog.who(adult), ModLog.who(attacker));
                    adult.setTarget(attacker);
                }
            }
        }
        return result;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Livyatan other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LIVYATAN_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Livyatan baby = ModEntities.LIVYATAN.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Livyatan other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Livyatan;            // (super checks the sexes)
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.stunCooldown > 0) this.stunCooldown--;
        if (this.ramCooldown > 0) this.ramCooldown--;
        if (this.seizeCooldown > 0) this.seizeCooldown--;
        if (this.tailCooldown > 0) this.tailCooldown--;
        if (this.getTarget() == null && this.chargeTicks <= 0) this.ramBoat = null;
        this.tickRam();
        if (this.ramPhaseTicks > 0) {
            this.ramPhaseTicks--;
            this.setMarinePhase(MarinePhase.RAM);
        }
        this.tickEcholocation();
        this.tickBreachDisplay();
        // its calls carry far through the sea: in love, or a calf calling for its mother
        if (--this.callCooldown <= 0) {
            this.callCooldown = 300 + this.random.nextInt(400);
            if (this.isInLove() && !this.isBaby()) this.playSound(ModSounds.LIVY_CALL.get(), 5.0F, this.getVoicePitch());
            else if (this.isBaby() && this.random.nextInt(3) == 0) this.playSound(ModSounds.LIVY_CALF.get(), 1.0F, this.getVoicePitch());
        }
        if (this.tickCount % 200 == 0 && !this.echoContacts.isEmpty()) {
            this.echoContacts.values().removeIf(until -> until <= this.tickCount);
        }
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.livyAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.livyAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.livyNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.livyMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.livyAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.livyArmor();
    }

    /** (No natural spawns: every Livyatan comes from the lab. Kept for the spawn placement registration.) */
    public static boolean checkLivyatanSpawnRules(EntityType<Livyatan> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(FluidTags.WATER) && random.nextInt(4) == 0;
    }

    // =========================================================================== sounds (the Livyatan recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, HISS, SNARL, STARTLE -> ModSounds.LIVY_THREAT.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP, SHAKE -> ModSounds.LIVY_ATTACK.get();
            case CHIRP -> this.isBaby() ? ModSounds.LIVY_CALF.get() : ModSounds.LIVY_AMBIENT.get();
            case RUMBLE, NUZZLE -> ModSounds.LIVY_CALL.get();
            case YAWN -> ModSounds.LIVY_BLOW.get();
            case STOMP, STAGGER, SCRATCH, GROOM, STRETCH_LEGS, EGG_NUDGE, LAP, CLAW_SWIPE -> null;
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null || this.isStranded()) return null;
        return this.isBaby() ? ModSounds.LIVY_CALF.get() : this.random.nextInt(4) == 0 ? ModSounds.LIVY_CLICK.get() : ModSounds.LIVY_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 440;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.LIVY_CALF.get() : ModSounds.LIVY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LIVY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.9F : 3.0F;
    }
}
