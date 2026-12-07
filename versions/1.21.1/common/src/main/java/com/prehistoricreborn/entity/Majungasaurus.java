package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.MajungasaurusAmbushGoal;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * Majungasaurus crenatissimus, the abelisaurid of Late Cretaceous Madagascar (the Maevarano Formation, 70-66 million
 * years ago), as palaeontology, Planet Dinosaur, Jurassic Fight Club and the Jurassic World Evolution games show it: a
 * stocky, short-legged 6-7 m hunter with a short, broad skull, a single rounded horn on its forehead and absurdly tiny
 * arms - the top predator of its island. Built on the shared senses and AI, a natural predator
 * ({@link #killsOnSight()} is false: with {@code carnivoresAttackPlayers} on - the default - it hunts players on sight
 * like every meat-eater), with:
 * <ul>
 *   <li><b>Bite and hold</b> (the short, broad skull, the robust teeth and the strong neck: a big cat's way of killing,
 *       as proposed for the abelisaurids): a bite clamps on and it doesn't let go. Prey its size or smaller (a player,
 *       a sheep, a raptor) is pinned in its jaws and worried; bigger prey (a young sauropod, a duck-bill) is held on to
 *       - it hangs on at its flank, slowing it and making it bleed, until it weakens. Hurting it enough breaks the
 *       hold.</li>
 *   <li><b>Cannibalism</b> (the only dinosaur with direct evidence: its tooth marks on the bones of its own kind;
 *       Planet Dinosaur's female and young that eat the male; Jurassic Fight Club's male that kills a juvenile): a
 *       hungry one hunts the hatchlings and the wounded of other families of its kind, and when it is starving any
 *       stranger of its kind is food; it scavenges the dead of its kind. Parents defend their young against it, and
 *       the young keep away from strange adults.</li>
 *   <li><b>The horn display</b>: it lowers its head to show the rounded horn on its forehead, nodding and shoving with
 *       it at a rival (the hollow horn was for show and shoving, not goring). Two of its kind that aren't hungry settle
 *       it this way - the weaker gives way; a hungry one fights to the death.</li>
 *   <li><b>The ambush</b>: built for strength, not speed (short, thick legs), it lies in wait in thick cover and bursts
 *       out at whatever passes - a short, explosive rush; the first bite is harder and holds on. It gives up a chase it
 *       isn't winning.</li>
 *   <li><b>A sauropod hunter</b> (its bite marks on Rapetosaurus bones): hungry, it takes on the young and the smaller
 *       sauropods, holding on until they weaken.</li>
 *   <li>Tiny, immobile-fingered arms (no claw swipe) that it waggles when roused; four colour schemes: Evolution (the
 *       games' grey-brown with a white scute row), Maevarano (with the red display flush on its face and horn), Tsingy
 *       and Mahajanga; a hatchling takes a parent's. Male and female; never tamed, never ridden.</li>
 * </ul>
 */
public class Majungasaurus extends IndominusRex {

    /** Renderer scale: hips ~1.7 blocks up, ~8.5 blocks from snout to tail tip (a Carnotaurus is ~10). */
    public static final float MAJUNGA_MODEL_SCALE = 0.60F;
    /** The colour schemes, by variant id (textures/entity/majungasaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"evolution", "maevarano", "tsingy", "mahajanga"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/majungasaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/majungasaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Majungasaurus.class, EntityDataSerializers.BOOLEAN);

    /** How far it looks for cover to lie in wait in, and how close a quarry must pass for the burst. */
    public static final double COVER_SEARCH = 16.0D;
    public static final double STRIKE_RANGE = 10.0D;
    /** How far the parents notice a cannibal going for their young, and the dead of its kind are smelled. */
    public static final double KIN_RANGE = 32.0D;
    public static final double CARRION_RANGE = 48.0D;
    private static final float AMBUSH_BITE = 1.5F;
    /** Damage the held prey must deal it to break free: pinned / held on to at the flank. */
    private static final float ESCAPE_PIN = 8.0F;
    private static final float ESCAPE_LATCH = 14.0F;
    /** Biggest prey it holds on to (x its own side-on area): a young sauropod, a duck-bill. */
    private static final float LATCH_MAX_AREA = 3.5F;
    private static final int DISPLAY_TICKS = 40;

    // ---- bite and hold
    @Nullable
    private LivingEntity gripped;
    private boolean latched;
    private int gripTicks;
    private float escapeDamage;
    private int gripCooldown;
    // ---- the ambush from cover
    @Nullable
    private BlockPos coverSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean ambushBite;
    // ---- the horn display, the contest, the shove
    private int displayTicks;
    private int displayCooldown;
    @Nullable
    private LivingEntity displayedAt;
    private int shoveCooldown;
    // ---- kin: the young, the parents' defence
    private int kinCooldown;

    public Majungasaurus(EntityType<? extends Majungasaurus> type, Level level) {
        super(type, level);
        this.xpReward = 65;
        // the short, deep head on its thick neck, the shortish tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.3F, 3.95F);
        this.placePart("neck", 3.4F, 3.3F);
        this.placePart("tail_base", -2.6F, 2.5F);
        this.placePart("tail_mid", -4.3F, 2.3F);
        this.placePart("tail_tip", -6.4F, 2.1F);
    }

    public static AttributeSupplier.Builder createMajungasaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 85.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)                   // short, thick legs: strength, not speed
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)              // stocky and low-slung: hard to shove
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new MajungasaurusAmbushGoal(this));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Majungasaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.gripped != null) return name + (this.latched ? " (holding on to its prey)" : " (pinning its prey)");
        if (this.isLurking()) return name + " (lying in wait in cover)";
        if (this.isDisplaying()) return name + " (horn display)";
        if (this.isHuntingKin()) return name + " (hunting its own kind)";
        return name;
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
        return MAJUNGA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** It waits in its own cover ambush (see below), not the shared one. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** Vestigial arms, the fingers fused and immobile: no claw swipe (it bites, shoves with its head, stomps, swings its tail). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** It holds its prey in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** The horn display (and the shared threat display) lowers the head and shows the horn: the model's display pose. */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Pairs with any adult of the other sex that it isn't fighting (strangers court, or fight). */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /**
     * Cannibalism: the hatchlings and the wounded of other families of its kind are food when it is hungry - and, when
     * it is starving, any stranger of its kind. Never its mate or its own young (its clan).
     */
    public boolean isCannibalPrey(Majungasaurus other) {
        if (!IndominusConfig.majungaCannibalism() || other == this || !other.isAlive() || this.isBaby() || !this.canHunt()) return false;
        if (this.isAlly(other)) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (other.isBaby() || other.getHealth() < other.getMaxHealth() * 0.5F) return true;
        return this.isHungry();
    }

    /** Hunting one of its own kind right now (Jade). */
    public boolean isHuntingKin() {
        return this.getTarget() instanceof Majungasaurus m && this.isCannibalPrey(m);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof Majungasaurus m && m != this && !this.isRetreating() && this.canAttack(m) && this.isCannibalPrey(m)) return true;
        return super.isHuntable(e);
    }

    /**
     * A sauropod hunter (its bite marks on Rapetosaurus bones): besides the usual prey, a hungry one takes on a young
     * sauropod or a small one (up to 2.5x its own size) - and holds on until it weakens.
     */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (super.isPrey(entity)) return true;
        if (!(entity instanceof SauropodDinosaur s) || !IndominusConfig.majungaSauropodHunter() || this.isBaby() || !this.canHunt()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        return s.isBaby() || s.getBbWidth() * s.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 2.5F;
    }

    // =========================================================================== the horn display, the contest, the shove

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        this.endLurk(false);
        // a rival - another of its kind, or a big hunter - gets the horn display first
        if (target instanceof IndominusRex r && !this.isBaby() && !r.isBaby() && !r.isHerbivore()
                && (r instanceof Majungasaurus m ? !this.isCannibalPrey(m) : this.isRival(r))) {
            this.displayAt(r);
        }
    }

    /** Lowers its head, shows the horn on its forehead and nods it at the rival, rumbling. */
    public void displayAt(LivingEntity rival) {
        if (!IndominusConfig.majungaHornDisplay() || this.displayCooldown > 0 || this.isInWater() || this.gripped != null) return;
        ModLog.info("{} lowers its head and shows its HORN to {}", ModLog.who(this), ModLog.who(rival));
        this.displayTicks = DISPLAY_TICKS;
        this.displayCooldown = 300 + this.random.nextInt(200);
        this.displayedAt = rival;
        this.entityData.set(DATA_DISPLAY, true);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(rival, 30.0F, 30.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HEADBUTT);           // (the nod: the animation only)
        this.playSound(ModSounds.MAJUNGA_THREAT.get(), 2.0F, this.getVoicePitch());
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        LivingEntity rival = this.displayedAt;
        if (--this.displayTicks <= 0 || rival == null || !rival.isAlive() || this.isDeadOrDying() || this.gripped != null) {
            this.endDisplay();
            if (rival != null && rival.isAlive() && this.isAlive()) this.settleContest(rival);
            return;
        }
        // squared up, head low, the horn shown: it holds its ground and nods
        this.getNavigation().stop();
        this.turnBodyToward(rival.getX(), rival.getZ(), 8.0F);
        this.getLookControl().setLookAt(rival, 30.0F, 30.0F);
        if (this.displayTicks == DISPLAY_TICKS / 2) this.playSound(ModSounds.MAJUNGA_GROWL.get(), 1.4F, this.getVoicePitch() * 0.9F);
    }

    private void endDisplay() {
        this.displayTicks = 0;
        this.displayedAt = null;
        this.entityData.set(DATA_DISPLAY, false);
    }

    /**
     * After the display: two of its kind that aren't hungry settle it here - the weaker (health and size) gives way and
     * slinks off; a hungry one doesn't stop at a display.
     */
    private void settleContest(LivingEntity rival) {
        if (!(rival instanceof Majungasaurus other) || this.isAlly(other) || other.isBaby()) return;
        if (this.wantsFood() || other.wantsFood()) {
            ModLog.info("{} vs {}: no backing down - one of them is hungry", ModLog.who(this), ModLog.who(other));
            return;
        }
        float mine = this.getHealth() * this.sizeScale();
        float theirs = other.getHealth() * other.sizeScale();
        Majungasaurus loser = mine >= theirs ? other : this;
        Majungasaurus winner = loser == this ? other : this;
        loser.giveWay(winner);
    }

    /** It gives way to a rival of its kind: submits, slinks off; the two leave each other alone a while. */
    public void giveWay(Majungasaurus winner) {
        ModLog.info("{} GIVES WAY to {} and slinks off", ModLog.who(this), ModLog.who(winner));
        this.setTarget(null);
        this.beginSubmit(winner, 160, true);
        this.ignoreTarget(winner, 2400);
        winner.ignoreTarget(this, 2400);
        if (winner.getTarget() == this) winner.setTarget(null);
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
    }

    /** A contest with one of its kind (not a meal): it shoves with its horn instead of biting. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.gripped != null) return true;                                   // (holding on: the hunt goal waits)
        if (this.displayTicks > 0) return true;                                  // (displaying: it holds its ground)
        if (!sees || this.isBaby() || this.shoveCooldown > 0 || this.isActionLocked() || this.isAttacking()) return false;
        if (!(target instanceof Majungasaurus other) || this.isCannibalPrey(other)) return false;
        if (!this.inArc(target, 6.5D, 50.0F, false)) return false;
        this.shoveCooldown = 30 + this.random.nextInt(20);
        this.startAttack(IndominusAction.HEADBUTT, target);
        return true;
    }

    // =========================================================================== attacks: the shove, the ambush bite, bite and hold

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            // the horn shove: the stocky head driven into it - a blow that knocks it back, more bruise than wound
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 50.0F, false)
                    && this.distanceTo(target) < 3.0D * s + 2.5D + target.getBbWidth() * 0.5D) {
                boolean contest = target instanceof Majungasaurus m && !this.isCannibalPrey(m);
                this.hurtOne(target, contest ? 0.5F : 1.0F, 3.0F);
                target.push(0.0D, 0.35D, 0.0D);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
            }
            return;
        }
        boolean ambush = this.ambushBite && action == IndominusAction.BITE;
        if (ambush) this.ambushBite = false;
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || this.getLastHurtMob() != target || target.getHealth() >= before
                || !target.isAlive()) {
            return;
        }
        if (ambush) {
            ModLog.info("{} AMBUSH BITE on {}", ModLog.who(this), ModLog.who(target));
            this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.2F);
        }
        if (target.isAlive()) this.tryGrip(target);
    }

    private float area(LivingEntity e) {
        return e.getBbWidth() * e.getBbHeight();
    }

    /** Small enough to pin in its jaws: about its own size or smaller. */
    private boolean pinnable(LivingEntity e) {
        return this.area(e) <= this.area(this) * 1.05F && e.getBbWidth() <= this.getBbWidth() + 0.2F;
    }

    /** Big enough that it holds on at its flank instead (a young sauropod, a duck-bill): up to 3.5x its own size. */
    private boolean latchable(LivingEntity e) {
        return this.area(e) <= this.area(this) * LATCH_MAX_AREA;
    }

    /** The bite that holds on. */
    private void tryGrip(LivingEntity target) {
        if (!IndominusConfig.majungaBiteAndHold() || this.isBaby() || this.gripped != null || this.gripCooldown > 0) return;
        if (!target.isAlive() || target.isPassenger() || target.isVehicle() || target instanceof FlyingAnimal || target.isInWater()) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (target instanceof Majungasaurus m && this.isAlly(m)) return;
        boolean pin = this.pinnable(target);
        if (!pin && !this.latchable(target)) return;
        this.gripped = target;
        this.latched = !pin;
        this.gripTicks = pin ? 60 + this.random.nextInt(30) : 100 + this.random.nextInt(40);
        this.escapeDamage = 0.0F;
        this.setHoldingPrey(true);
        this.getNavigation().stop();
        this.playSound(ModSounds.MAJUNGA_GROWL.get(), 1.5F, this.getVoicePitch());
        ModLog.info("{} BITES AND HOLDS {} ({})", ModLog.who(this), ModLog.who(target), pin ? "pinned" : "holding on at its flank");
    }

    /** Where pinned prey is held: in front of the jaws, on the ground (matches the model's jaw-hold pose). */
    private Vec3 jawPoint() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return this.position().add(-Mth.sin(yaw) * 6.0D * s, 0.0D, Mth.cos(yaw) * 6.0D * s);
    }

    private void tickGrip() {
        LivingEntity prey = this.gripped;
        if (prey == null) return;
        double reach = 3.6D * this.sizeScale() / MODEL_SCALE + prey.getBbWidth() * 0.5D;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator()) || prey.isInWater()
                || this.distanceTo(prey) > (this.latched ? reach + 4.0D : 8.0D)) {
            this.releaseGrip(false);
            return;
        }
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        --this.gripTicks;
        if (this.latched) {
            // hanging on at its flank: it keeps up with it, the prey slowed and bleeding
            if (this.distanceTo(prey) > reach) {
                if (this.gripTicks % 5 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(prey, SPEED_RUN);
            } else {
                this.getNavigation().stop();
                this.turnBodyToward(prey.getX(), prey.getZ(), 10.0F);
            }
            prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 1, false, false), this);
            if (this.gripTicks % 15 == 0 && this.gripTicks > 0) {
                this.hurtOne(prey, 0.3F, 0.0F);
                if (prey.isAlive() && !(prey instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
                    MobEffectInstance old = prey.getEffect(ModEffects.LACERATION.delegate());
                    int lvl = old == null ? 0 : Math.min(1, old.getAmplifier() + 1);
                    prey.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100 + 40 * lvl, lvl), this);
                }
                if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.SHAKE);
            }
        } else {
            // pinned in its jaws: held still and worried, again and again
            this.getNavigation().stop();
            Vec3 jaw = this.jawPoint();
            Vec3 at = new Vec3(jaw.x, prey.getY(), jaw.z);
            prey.setDeltaMovement(Vec3.ZERO);
            prey.fallDistance = 0.0F;
            if (prey.position().distanceToSqr(at) > 0.04D) {
                if (prey instanceof ServerPlayer sp) sp.teleportTo(at.x, at.y, at.z);
                else prey.moveTo(at.x, at.y, at.z, prey.getYRot(), prey.getXRot());
            }
            prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 4, false, false), this);
            if (this.gripTicks % 12 == 0 && this.gripTicks > 0) {
                this.hurtOne(prey, 0.35F, 0.0F);
                if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.SHAKE);
            }
        }
        if (this.gripTicks % 40 == 0) this.playSound(ModSounds.MAJUNGA_GROWL.get(), 1.0F, this.getVoicePitch());
        if (this.gripTicks <= 0 && this.gripped != null) {
            ModLog.info("{} tears at {} and lets go", ModLog.who(this), ModLog.who(prey));
            if (prey.isAlive()) this.hurtOne(prey, 1.2F, 0.3F);
            this.releaseGrip(true);
        }
    }

    private void releaseGrip(boolean finished) {
        LivingEntity prey = this.gripped;
        this.gripped = null;
        this.gripTicks = 0;
        this.latched = false;
        this.setHoldingPrey(false);
        this.gripCooldown = finished ? 60 : 140;
        if (prey != null && prey.isAlive() && !finished) ModLog.info("{} loses its hold on {}", ModLog.who(this), ModLog.who(prey));
    }

    public boolean isGripping() {
        return this.gripped != null;
    }

    public boolean isLatched() {
        return this.gripped != null && this.latched;
    }

    // =========================================================================== damage: breaking free, contests, cannibals

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endLurk(false);
        if (this.displayTicks > 0) this.endDisplay();                     // (attacked: the display is over, it fights)
        Entity attacker = source.getEntity();
        if (this.gripped != null) {
            // the prey fights back (or something else hits it hard): it lets go
            if (attacker == this.gripped) this.escapeDamage += amount;
            if (this.escapeDamage >= (this.latched ? ESCAPE_LATCH : ESCAPE_PIN) || attacker != this.gripped && amount >= 5.0F) {
                this.releaseGrip(false);
            }
        }
        if (attacker instanceof Majungasaurus other && !this.isAlly(other)) {
            if (other.isCannibalPrey(this) || other.getTarget() == this && other.wantsFood()) {
                // a cannibal: the young and the badly hurt run for their lives
                if (this.isBaby() || this.getHealth() < this.getMaxHealth() * 0.3F) {
                    ModLog.info("{} runs from the cannibal {}", ModLog.who(this), ModLog.who(other));
                    if (this.gripped != null) this.releaseGrip(false);
                    this.setTarget(null);
                    this.fleeFrom(other, 200);
                }
            } else if (!this.isBaby() && this.getHealth() < this.getMaxHealth() * 0.45F) {
                this.giveWay(other);                     // a contest it is losing: it gives way
            }
        }
        return result;
    }

    // =========================================================================== kin: the young, the parents, the dead

    /** Parents defend their young against a cannibal; the young keep away from strange adults of their kind. */
    private void tickKin() {
        if (this.kinCooldown > 0) {
            this.kinCooldown--;
            return;
        }
        this.kinCooldown = 20;
        if (!IndominusConfig.majungaCannibalism()) return;
        if (this.isBaby()) {
            if (this.isFleeing()) return;
            Majungasaurus stranger = this.level().getEntitiesOfClass(Majungasaurus.class, this.getBoundingBox().inflate(14.0D),
                            m -> m != this && m.isAlive() && !m.isBaby() && !m.isAlly(this) && !this.isAlly(m))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (stranger != null && (stranger.getTarget() == this || stranger.wantsFood() || this.distanceTo(stranger) < 8.0F)) {
                ModLog.info("{} (young) keeps away from the strange adult {}", ModLog.who(this), ModLog.who(stranger));
                this.fleeFrom(stranger, 140);
            }
            return;
        }
        if (this.getTarget() != null && !(this.getTarget() instanceof Player)) return;
        for (Majungasaurus young : this.level().getEntitiesOfClass(Majungasaurus.class, this.getBoundingBox().inflate(KIN_RANGE),
                m -> m != this && m.isAlive() && m.isBaby() && this.isAlly(m))) {
            Majungasaurus cannibal = this.level().getEntitiesOfClass(Majungasaurus.class, young.getBoundingBox().inflate(16.0D),
                            m -> m != this && m.isAlive() && !m.isBaby() && !this.isAlly(m) && m.getTarget() == young)
                    .stream().findFirst().orElse(null);
            if (cannibal == null) continue;
            ModLog.info("{} DEFENDS its young {} against the cannibal {}", ModLog.who(this), ModLog.who(young), ModLog.who(cannibal));
            if (this.isSleeping()) this.wakeUp();
            this.setTarget(cannibal);
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            return;
        }
    }

    /** The dead of its kind are food: every hungry adult that smells it comes to feed (Planet Dinosaur). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide() || !IndominusConfig.majungaCannibalism()) return;
        Vec3 at = this.position();
        for (Majungasaurus m : this.level().getEntitiesOfClass(Majungasaurus.class, this.getBoundingBox().inflate(CARRION_RANGE),
                m -> m != this && m.isAlive() && !m.isBaby() && (m.wantsFood() || m.needsHealing()) && m.getTarget() == null
                        && m.getKillSpot() == null)) {
            ModLog.info("{} smells the dead {} - comes to feed on its own kind", ModLog.who(m), ModLog.who(this));
            m.scavengeAt(at);
        }
    }

    // =========================================================================== the ambush from cover

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    /** Ambush goal: hungry, not busy - a hiding place in thick cover near by? */
    public boolean wantsToLurk() {
        if (!IndominusConfig.majungaCoverAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.gripped != null
                || this.getBehaviourState() != IndominusState.IDLE || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos spot = this.findCover();
        if (spot == null) return false;
        this.coverSpot = spot;
        this.lurkTicks = 1200 + this.random.nextInt(1200);
        ModLog.info("{} settles into cover at {} to lie in wait", ModLog.who(this), ModLog.pos(Vec3.atBottomCenterOf(spot)));
        return true;
    }

    /** The best-hidden reachable spot near by: thick foliage round it (darkness helps at night). */
    @Nullable
    private BlockPos findCover() {
        BlockPos home = this.blockPosition();
        boolean night = this.level().isNight();
        int r = (int) COVER_SEARCH;
        BlockPos best = null;
        double bestScore = night ? 1.0D : 2.0D;                        // a bare field is no hiding place
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r);
            p = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (Math.abs(p.getY() - home.getY()) > 4 || !this.bodyFits(stand)) continue;
            double score = this.coverAround(stand, 2, 3);
            if (night) score += (15 - this.level().getMaxLocalRawBrightness(p)) / 8.0D;
            score -= stand.distanceTo(this.position()) * 0.05D;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Ambush goal, each tick: settle into the spot, sink low and wait; a quarry passing near gets the burst. */
    public void tickLurk() {
        if (this.coverSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.coverSpot);
        if (this.position().distanceToSqr(spot) > 2.0D * 2.0D) {
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        if (!this.isCrouchedLow()) this.setCrouchedLow(true);
        if (this.lurkTicks % 100 == 0) this.playSound(ModSounds.MAJUNGA_BREATH.get(), 0.4F, this.getVoicePitch());
        if (this.lurkTicks % 5 != 0) return;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(STRIKE_RANGE, 4.0D, STRIKE_RANGE),
                        e -> e != this && e.isAlive() && !(e instanceof Majungasaurus m && this.isAlly(m)) && this.isHuntable(e)
                                && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.burstOut(quarry);
    }

    /** Out of hiding: a short, explosive rush at the quarry - the first bite harder, and it holds on. */
    private void burstOut(LivingEntity quarry) {
        ModLog.info("{} BURSTS out of cover at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 800;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        this.getNavigation().moveTo(quarry, SPEED_RUN);
        this.playSound(ModSounds.MAJUNGA_ATTACK.get(), 2.0F, this.getVoicePitch());
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkTicks > 0 && timedOut) ModLog.debug("{} gives up waiting in cover", ModLog.who(this));
        if (this.lurkTicks > 0 || this.coverSpot != null) this.setCrouchedLow(false);
        this.lurkTicks = 0;
        this.coverSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.gripCooldown > 0) this.gripCooldown--;
        if (this.shoveCooldown > 0) this.shoveCooldown--;
        if (this.getTarget() == null && !this.isLurking()) this.ambushBite = false;
        this.tickGrip();
        this.tickDisplay();
        this.tickKin();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.majungaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.majungaAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.majungaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.majungaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.majungaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.majungaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Majungasaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Majungasaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Majungasaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MAJUNGASAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Majungasaurus baby = ModEntities.MAJUNGASAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Majungasaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMajungasaurusSpawnRules(EntityType<Majungasaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MajungaLurkCooldown", this.lurkCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("MajungaLurkCooldown");
    }

    // =========================================================================== sounds (the Majungasaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.MAJUNGA_ROAR.get();
            case BITE, TAIL_WHIP, HEADBUTT, POUNCE -> ModSounds.MAJUNGA_ATTACK.get();
            case SHAKE -> ModSounds.MAJUNGA_GROWL.get();
            case HISS, SNARL, STARTLE -> ModSounds.MAJUNGA_THREAT.get();
            case STOMP, STAGGER -> ModSounds.MAJUNGA_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.MAJUNGA_CALL.get();
            case YAWN, SNIFF -> ModSounds.MAJUNGA_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HEADBUTT, HISS, SNARL -> 1.8F;
            case SNIFF, YAWN -> 0.8F;
            default -> super.volumeFor(action) * 0.85F;
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.MAJUNGA_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking() || this.gripped != null) return null;                  // silent in cover
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        return this.random.nextInt(8) == 0 ? ModSounds.MAJUNGA_CALL.get() : ModSounds.MAJUNGA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MAJUNGA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAJUNGA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.6F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MAJUNGA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.65F;
    }
}
