package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.ai.MosasaurusHuntGoal;
import com.prehistoricreborn.registry.ModBlocks;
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
import net.minecraft.world.entity.ai.goal.Goal;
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
 * Mosasaurus: the giant marine reptile of the Jurassic World lagoon (Mosasaurus hoffmannii of the Late Cretaceous
 * seas, scaled up the film's way: ~19 blocks from snout to fluke). Built on the swimmer framework (MarineAnimal): it
 * never leaves the water, swims in three dimensions, surfaces to breathe and lies helpless if stranded. Its own:
 * <ul>
 *   <li><b>The breach</b> (the lagoon show, Fallen Kingdom's helicopter, Zara and the Pteranodon): it leaps out of the
 *       water at prey above the surface - a creature hanging over the water, someone on a dock or a boat, a player at
 *       the water's edge, a low-flying animal - jaws first, and drags what it catches back under. A creature dangling
 *       on a lead over the water is the hanging shark of the feeding show: it always goes for it. Fish and meat thrown
 *       to it are snapped up, from the air too.</li>
 *   <li><b>Dragged under</b>: anything it can carry, seized in the water or caught in a breach, is held in its jaws and
 *       taken down, shaken, until it drowns or breaks free (hit it hard enough). Small prey is swallowed whole.</li>
 *   <li><b>Boats</b> (Dominion's crab trawler, Camp Cretaceous, Rebirth): it rams a boat from below and capsizes it -
 *       everyone on it goes into the water, and the boat may break - and a breach coming down next to boats swamps
 *       them.</li>
 *   <li><b>From below</b> (the surfers at the end of Fallen Kingdom): prey at the surface is stalked deep, out of sight,
 *       and struck from beneath.</li>
 *   <li><b>Eats anything that swims</b>: fish, squid, dolphins, turtles, axolotls, drowned, guardians, sharks... and
 *       dinosaurs in the water (the Indominus rex); a lab-made killer that comes to the water's edge is taken.</li>
 *   <li><b>Blood in the water</b>: it smells anything wounded in the water from 48 blocks.</li>
 *   <li><b>The double-hinged jaw</b> and the palate teeth: it swallows prey whole, walking it down its throat.</li>
 *   <li>Real life: it breathes air (surfacing every few minutes with a blow), gives <b>live birth</b> in the water
 *       (lab eggs hatch in the water too), the young stay near the surface; a parent defends its young.</li>
 *   <li><b>Four colour schemes</b>: Lagoon (Jurassic World), Maastricht, Abyssal and Tiger; the young take a parent's.</li>
 * </ul>
 */
public class Mosasaurus extends MarineAnimal {

    /** Renderer scale (one block = 10 model units): ~19 blocks from snout to fluke, 2.4 blocks deep. */
    public static final float MOSA_MODEL_SCALE = 1.6F;
    /** A newborn's size (of an adult's): ~5 blocks long. */
    public static final float MOSA_BABY_SCALE = 0.25F;
    /** The colour schemes, by variant id (textures/entity/mosasaurus/<name>.png). Never reorder (saved, and on eggs). */
    public static final String[] VARIANT_NAMES = {"lagoon", "maastricht", "abyssal", "tiger"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mosasaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/mosasaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private int breachCooldown = 60;
    private int ramCooldown;
    private int seizeCooldown;
    @Nullable
    private Boat ramBoat;
    private int callCooldown = 200;
    /** The next strike is from ambush (from below / the lunge): it hits harder and knocks the victim up. */
    private int ambushStrikeTicks;
    /** Damage multiplier of the strike being resolved right now. */
    private float strikeMul = 1.0F;

    public Mosasaurus(EntityType<? extends Mosasaurus> type, Level level) {
        super(type, level);
        this.xpReward = 140;
        // the long head out in front, the short neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.3F, 0.0F);
        this.placePart("neck", 2.85F, 0.05F);
        this.placePart("tail_base", -3.75F, 0.05F);
        this.placePart("tail_mid", -6.0F, 0.25F);
        this.placePart("tail_tip", -8.0F, 0.4F);
    }

    public static AttributeSupplier.Builder createMosasaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Mosasaurus";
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
        return MOSA_MODEL_SCALE * (this.isBaby() ? MOSA_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? MOSA_BABY_SCALE : 1.0F;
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

    @Override
    public int airSeconds() {
        return 240;                              // about four minutes under, then it surfaces to blow
    }

    @Override
    public int strandTolerance() {
        return IndominusConfig.mosaStranding() ? (this.isBaby() ? 600 : 900) : Integer.MAX_VALUE;
    }

    @Override
    public double swimSpeedFactor() {
        return 0.12D;                            // cruising ~0.2 blocks a tick, a full chase ~0.45: faster than you swim
    }

    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 18.0F : 6.5F;
    }

    @Override
    public float mouthAhead() {
        return 1.0F;
    }

    @Override
    public float biteReach() {
        return 2.0F;
    }

    @Override
    public boolean canBreach() {
        return IndominusConfig.mosaBreach() && !this.isBaby();
    }

    /** Up to ~8 blocks above the surface (a little less than its length, as in the lagoon show). */
    @Override
    public double breachHeight() {
        return 6.0D * this.sizeFactor();
    }

    /** It surges half out of the water onto a low bank at prey at the water's edge (config). */
    @Override
    public boolean canLunge() {
        return IndominusConfig.mosaEdgeLunge() && !this.isBaby();
    }

    @Override
    public boolean ambushesFromBelow() {
        return true;
    }

    @Override
    public double bloodScentRange() {
        return IndominusConfig.mosaBloodScent() ? 48.0D : 0.0D;
    }

    /** Mosasaurs bore live young (fossil embryos inside their mothers): no eggs from a pair, a baby in the water. */
    @Override
    public boolean givesLiveBirth() {
        return true;
    }

    /** Anything it can carry off in its jaws: people, villagers, animals up to a horse, fish, small dinosaurs. */
    @Override
    public boolean canSeize(LivingEntity e) {
        if (!IndominusConfig.mosaDragUnder() || this.isBaby() || !e.isAlive() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r && !(r.isBaby() || dwarfs(this, r))) return false;
        return e.getBbWidth() <= 1.6F && e.getBbHeight() <= 2.6F;
    }

    @Override
    protected int holdDuration() {
        return 120 + this.random.nextInt(40);
    }

    /** A player is held for a few seconds (config) - dangerous, not a certain death. */
    @Override
    protected int holdDuration(LivingEntity prey) {
        if (prey instanceof Player) return Math.max(10, (int) Math.round(IndominusConfig.mosaDragSecondsPlayers() * 20.0D));
        return this.holdDuration();
    }

    /** The grip on a player is lighter (the jaws hold you under; the drowning and the shaking do the rest). */
    @Override
    protected float holdDamage(LivingEntity prey) {
        return prey instanceof Player ? 0.12F : this.holdDamage();
    }

    /** A player held to the end is let go (no last crunch); anything else is bitten through. */
    @Override
    protected float releaseBite(LivingEntity prey) {
        return prey instanceof Player ? 0.0F : 1.2F;
    }

    /** A player breaks free with a few good hits (6 damage); a mob must hurt it more. */
    @Override
    protected float escapeThreshold(LivingEntity prey) {
        return prey instanceof Player ? 6.0F : super.escapeThreshold(prey);
    }

    /** Its own hunt: the dive-charge from below, the lunge at the water's edge, the ram (MosasaurusHuntGoal). */
    @Override
    protected Goal createHuntGoal() {
        return new MosasaurusHuntGoal(this);
    }

    /** The next strike comes from ambush (from below, out of the water at the edge, the leap): harder, it knocks up. */
    public void markAmbushStrike() {
        this.ambushStrikeTicks = 40;
    }

    // =========================================================================== temperament & prey

    /** A natural predator: it hunts to eat and fights back (the lab hybrids attack everything). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * Prey: anything that swims (fish, squid, dolphins, turtles, axolotls, drowned, guardians...), animals at the
     * water's edge, low-flying creatures over the water, and dinosaurs in the water smaller than it - when it is hungry
     * or hurt. Whatever dangles on a lead over the water (the lagoon show) it always goes for.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || e instanceof Player || e instanceof Mosasaurus) return false;
        if (!this.canReach(e)) return false;
        if (dangling(e)) return true;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof IndominusRex r) return r.isBaby() || dwarfs(this, r);
        return e.getBbWidth() < 3.0F && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.8F;
    }

    /**
     * What it goes for once it sees it: players and villagers in its reach (config); prey ({@link #isPrey}); a strange
     * Mosasaurus in its waters (a rival: they fought and ate each other); a dinosaur that attacked it; and any lab-made
     * killer that comes into the water or to its edge (the Indominus rex in the lagoon).
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof IndominusRex other) {
            if (e == this || !other.isAlive() || !this.canAttack(other) || this.isRetreating() || this.isBaby()) return false;
            if (!this.canReach(other) || this.isAlly(other)) return false;
            if (other instanceof Mosasaurus) return this.isRival(other) || this.provokedBy(other);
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

    // =========================================================================== attacks

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isBreaching()) return false;
        float s = this.sizeFactor();
        // a boat: ram it from below and capsize it (Dominion's trawler, Camp Cretaceous, Rebirth)
        if (target.getVehicle() instanceof Boat boat) {
            if (!this.boatsOn() || this.ramCooldown > 0) return false;
            double dx = boat.getX() - this.getX();
            double dz = boat.getZ() - this.getZ();
            if (dx * dx + dz * dz < Mth.square(5.0D * s) && this.getY() < boat.getY() - 0.5D) {
                this.ramBoat(boat, target);
                return true;
            }
            return false;
        }
        // the breach: prey above the surface (on the bank, hanging over the water, a dock, low over the water)
        if (this.canBreach() && this.breachCooldown <= 0 && !target.isInWater() && this.isInWater()) {
            double surface = this.surfaceY(this.getX(), this.getZ(), this.getY());
            double above = target.getY() - surface;
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            if (above > -1.5D && above < this.breachHeight() && h < 10.0D * s && this.isFacing(target.getX(), target.getZ(), 55.0F)) {
                this.breachCooldown = 140 + this.random.nextInt(60);
                this.breachAt(target.getBoundingBox().getCenter(), target);
                return true;
            }
        }
        // seize it and drag it under: something it can carry, in the water, within reach of its jaws
        if (this.seizeCooldown <= 0 && this.getHeldPrey() == null && target.isInWater() && this.canSeize(target)
                && this.canBiteMarine(target) && this.random.nextInt(2) == 0) {
            this.seizeCooldown = 200 + this.random.nextInt(100);
            this.startAttack(IndominusAction.GRAB, target);
            return true;
        }
        return false;
    }

    /** Rams a boat from below (the hit frame capsizes it: {@link #capsize}). */
    public void ramBoat(Boat boat, LivingEntity rider) {
        ModLog.info("{} RAMS the boat of {} from below", ModLog.who(this), ModLog.who(rider));
        this.ramBoat = boat;
        this.ramCooldown = 80;
        this.setMarinePhase(com.prehistoricreborn.entity.marine.MarinePhase.RAM);
        this.startAttack(IndominusAction.HEADBUTT, rider);
    }

    /** A strike from ambush hits harder (config) and throws the victim up out of the water. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushStrikeTicks > 0
                && (action == IndominusAction.BITE || action == IndominusAction.GRAB || action == IndominusAction.POUNCE);
        if (ambush) this.ambushStrikeTicks = 0;
        this.strikeMul = ambush ? (float) this.ambushDamageMul() : 1.0F;
        try {
            this.resolveStrike(action, target);
        } finally {
            this.strikeMul = 1.0F;
        }
        if (ambush && target != null && target.isAlive() && target != this.getHeldPrey()) {
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.65D, 0.0D));
            target.hurtMarked = true;
            ModLog.info("{} strikes {} from ambush", ModLog.who(this), ModLog.who(target));
        }
    }

    /** Its blows: a player never takes more than a share of their max health from one (config: playerHitCap). */
    @Override
    protected void hurtOne(LivingEntity target, float damageMul, float knockback) {
        float mul = damageMul * this.strikeMul;
        if (target instanceof Player p && !this.isBaby()) {
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * mul;
            float cap = (float) (p.getMaxHealth() * this.playerHitCapShare());
            if (damage > cap && damage > 0.0F) mul *= cap / damage;
        }
        super.hurtOne(target, mul, knockback);
    }

    private void resolveStrike(IndominusAction action, @Nullable LivingEntity target) {
        float s = this.sizeFactor();
        if (action == IndominusAction.HEADBUTT) {
            Boat boat = this.ramBoat;
            this.ramBoat = null;
            if (boat != null && boat.isAlive() && this.distanceToSqr(boat) < Mth.square(8.0D * s)) {
                this.capsize(boat, true);
                if (target != null && target.isAlive() && this.distanceToSqr(target) < Mth.square(9.0D * s)) this.hurtOne(target, 0.5F, 1.0F);
                return;
            }
            if (target != null && target.isAlive() && this.canBiteMarine(target)) {
                this.hurtOne(target, 1.1F, 3.0F);
                target.push(0.0D, 0.6D, 0.0D);
            }
            return;
        }
        if (action == IndominusAction.POUNCE) {
            // the breach strike: the jaws close at the top of the leap
            if (target != null && target.isAlive()) {
                Vec3 mouth = this.mouthPoint();
                double reach = (this.biteReach() + 2.0D) * s + target.getBbWidth();
                if (mouth.distanceToSqr(target.getBoundingBox().getCenter()) < reach * reach) {
                    ModLog.info("{} catches {} in its breach", ModLog.who(this), ModLog.who(target));
                    if (this.canSeize(target)) {
                        this.seize(target);
                        this.hurtOne(target, 0.6F, 0.0F);
                    } else {
                        this.hurtOne(target, 1.4F, 1.0F);
                        if (!target.isAlive()) this.onSwallowed(target);
                    }
                    return;
                }
                ModLog.debug("{} breach missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Small prey is swallowed whole (fish, squid, a dolphin...): the bite kills it outright. */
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
    }

    /** Flips a boat: everyone in it is thrown into the water; a hard ram may break it apart (config). */
    public void capsize(Boat boat, boolean rammed) {
        if (!this.boatsOn()) return;
        List<Entity> riders = new ArrayList<>(boat.getPassengers());
        boat.ejectPassengers();
        for (Entity e : riders) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            e.setDeltaMovement(Math.cos(ang) * 0.4D, 0.7D, Math.sin(ang) * 0.4D);
            e.hurtMarked = true;
        }
        boat.setDeltaMovement(boat.getDeltaMovement().add(0.0D, rammed ? 0.9D : 0.5D, 0.0D));
        boat.hurtMarked = true;
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, boat.getX(), boat.getY() + 0.5D, boat.getZ(), 60, 1.2D, 0.4D, 1.2D, 0.3D);
        }
        SoundEvent crack = VanillaSounds.get("entity.zombie.break_wooden_door");
        if (rammed && crack != null) this.level().playSound(null, boat.getX(), boat.getY(), boat.getZ(), crack, this.getSoundSource(), 1.5F, 0.6F);
        ModLog.info("{} CAPSIZES a boat ({} thrown into the water){}", ModLog.who(this), riders.size(),
                rammed && this.breakBoatsOn() ? " and smashes it" : "");
        if (rammed && this.breakBoatsOn()) boat.hurt(this.damageSources().mobAttack(this), 1000.0F);
    }

    /** A breach coming down: the wave swamps boats close by and knocks swimmers about. */
    @Override
    protected void onSplashdown(double strength) {
        float s = this.sizeFactor();
        Vec3 c = this.position();
        if (this.boatsOn() && strength > 0.6D) {
            for (Boat boat : this.boatsNear(c, 6.0D * s)) {
                if (!boat.getPassengers().isEmpty() && this.random.nextFloat() < 0.6F) this.capsize(boat, false);
                else boat.setDeltaMovement(boat.getDeltaMovement().add(boat.position().subtract(c).normalize().scale(0.6D)).add(0.0D, 0.3D, 0.0D));
            }
        }
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(6.0D * s, 3.0D, 6.0D * s),
                e -> e != this && e.isInWater() && e != this.getHeldPrey() && !(e instanceof Mosasaurus))) {
            Vec3 away = e.position().subtract(c);
            Vec3 push = away.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.4D, 0.0D) : away.normalize().scale(0.8D).add(0.0D, 0.3D, 0.0D);
            e.setDeltaMovement(e.getDeltaMovement().add(push));
            e.hurtMarked = true;
            if (e instanceof Player p && !p.isCreative()) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
        }
    }

    @Override
    protected void onSwallowed(LivingEntity prey) {
        super.onSwallowed(prey);
        if (prey.getBbWidth() > 0.9F) this.heal(this.getMaxHealth() * 0.1F);
    }

    // =========================================================================== young

    /** A parent defends its young: whatever hurts a baby has every adult close by coming for it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isBaby() && source.getEntity() instanceof LivingEntity attacker
                && !this.isSameSpecies(attacker)) {
            for (Mosasaurus adult : this.level().getEntitiesOfClass(Mosasaurus.class, this.getBoundingBox().inflate(40.0D),
                    m -> m.isSameSpecies(this) && !m.isBaby() && m.isAlive() && m.getTarget() == null)) {
                if (adult.canAttack(attacker) && adult.canReach(attacker)) {
                    ModLog.info("{} defends its young against {}", ModLog.who(adult), ModLog.who(attacker));
                    adult.setTarget(attacker);
                }
            }
        }
        return result;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Mosasaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MOSASAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Mosasaurus baby = ModEntities.MOSASAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Mosasaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Mosasaurus;          // (super checks the sexes)
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.breachCooldown > 0) this.breachCooldown--;
        if (this.ramCooldown > 0) this.ramCooldown--;
        if (this.seizeCooldown > 0) this.seizeCooldown--;
        if (this.ambushStrikeTicks > 0) this.ambushStrikeTicks--;
        if (this.getTarget() == null) this.ramBoat = null;
        // in love: the mating call rolls through the water
        if (--this.callCooldown <= 0) {
            this.callCooldown = 240 + this.random.nextInt(200);
            if (this.isInLove() && !this.isBaby()) this.playSound(this.matingCall(), 4.0F, this.getVoicePitch());
        }
    }

    @Override
    public void onBlow() {
        this.playSound(ModSounds.MOSA_BREATH.get(), this.isBaby() ? 0.8F : 2.5F, this.isBaby() ? 1.5F : 1.0F);
    }

    // =========================================================================== config

    /** Config hooks for its hunt (a cousin built on the Mosasaurus - the Liopleurodon - reads its own switches). */
    public boolean diveChargeOn() {
        return IndominusConfig.mosaDiveCharge();
    }

    public double leapChance() {
        return IndominusConfig.mosaLeapChance();
    }

    /** The call it gives in love (rolling through the water). */
    protected SoundEvent matingCall() {
        return ModSounds.MOSA_CALL.get();
    }

    public boolean boatsOn() {
        return IndominusConfig.mosaBoats();
    }

    protected boolean breakBoatsOn() {
        return IndominusConfig.mosaBreakBoats();
    }

    protected double ambushDamageMul() {
        return IndominusConfig.mosaAmbushDamage();
    }

    protected double playerHitCapShare() {
        return IndominusConfig.mosaPlayerHitCap();
    }

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.mosaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.mosaAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.mosaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.mosaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.mosaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.mosaArmor();
    }

    /** (No natural spawns: every Mosasaurus comes from the lab. Kept for the spawn placement registration.) */
    public static boolean checkMosasaurusSpawnRules(EntityType<Mosasaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) && random.nextInt(4) == 0;
    }

    // =========================================================================== sounds (the Mosasaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.MOSA_ROAR.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP, SHAKE, HISS, SNARL, STARTLE -> ModSounds.MOSA_ATTACK.get();
            case CHIRP -> this.isBaby() ? ModSounds.MOSA_CHIRP.get() : ModSounds.MOSA_AMBIENT.get();
            case RUMBLE, NUZZLE, YAWN -> ModSounds.MOSA_BREATH.get();
            case STOMP, STAGGER, SCRATCH, GROOM, STRETCH_LEGS, EGG_NUDGE, LAP, CLAW_SWIPE -> null;
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.MOSA_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null || this.isStranded()) return null;
        return this.isBaby() ? ModSounds.MOSA_CHIRP.get() : ModSounds.MOSA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MOSA_CHIRP.get() : ModSounds.MOSA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MOSA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 3.0F;
    }
}
