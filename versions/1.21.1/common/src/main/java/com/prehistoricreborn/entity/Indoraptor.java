package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndoraptorFeignGoal;
import com.prehistoricreborn.entity.ai.IndoraptorStalkGoal;
import com.prehistoricreborn.entity.ai.IndoraptorLaserGoal;
import com.prehistoricreborn.entity.ai.IndoraptorSwitchGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Indoraptor (Jurassic World: Fallen Kingdom): Dr. Henry Wu's prototype weapon - Indominus rex genes on a
 * Velociraptor frame. Built on the shared senses and AI, with what the film shows:
 * <ul>
 *   <li><b>Lean, black and long-limbed</b> (~6.5 blocks from snout to tail tip): glossy black scales, a broken golden
 *       stripe from the jaw along the neck and flank onto the tail, amber eyes under a heavy brow, a mane of long thin
 *       quills down the neck (they bristle when it is roused), long arms with long hooked claws, a raised sickle claw
 *       on each foot and a whip of a tail.</li>
 *   <li><b>A night hunter</b> that sees well in the dark and creeps in a deep, low, silent crouch with its arms held
 *       out - low enough to fit through a doorway.</li>
 *   <li><b>Opens doors with its claws</b> (the Lockwood Manor): it crouches to the door, its claws hook round the
 *       edge and draw it open - then it ducks through the doorway after you, still crouched. It opens wooden doors only;
 *       an <b>iron door</b> it gets through by working the <b>button or lever beside it</b> (on its side), it is that
 *       clever. Glass panes and windows it crashes through when it is after you (mobGriefing permitting).</li>
 *   <li><b>Plays with its prey</b>: while you look at it, it pretends not to be looking at you - it freezes, looks
 *       away, sniffs the floor, even smiles - and every time you look away it creeps closer. It taps its claws to make
 *       you turn round, and circles round to come at you from another side. Then it strikes.</li>
 *   <li><b>Plays dead</b> (how it escaped its cage and took Wheatley's arm): badly hurt, it collapses as if dead -
 *       and springs on whoever comes close or tries to finish it off.</li>
 *   <li><b>The slow reach</b> (Maisie's bedroom): a victim that is asleep or hasn't seen it gets the long arm
 *       reaching slowly toward it, fingers spread - then the claws.</li>
 *   <li><b>The laser and the signal</b>: whatever a Targeting Laser marks, it attacks (the trait Mills wanted to sell)
 *       - but it can't be controlled: once that is dead, it is a hunter again.</li>
 *   <li>Players and villagers are hunted on sight; it kills for sport (anything it can take); every other dinosaur
 *       in the mod is an enemy.</li>
 * </ul>
 */
public class Indoraptor extends IndominusRex {

    /** Renderer scale: hips ~1.6 blocks up, ~6.5 blocks from snout to tail tip; it crouches under 2 blocks. */
    public static final float INDO_MODEL_SCALE = 0.55F;
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/indoraptor/prototype.png");
    public static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/indoraptor/prototype_glow.png");
    /** What it crashes through when it is after something: glass and panes (it opens doors instead). */
    public static final TagKey<Block> SMASHABLE_TAG = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "indoraptor_smashable"));
    /** Ticks into DOOR_OPEN when the claws have hooked the door and it swings open. */
    private static final int DOOR_OPEN_TICK = 22;

    // ---- doors
    @Nullable
    private BlockPos doorPos;
    private int doorTicks;
    private int doorCooldown;
    @Nullable
    private Path pausedPath;
    // ---- playing dead
    private int feignTicks;
    private int feignCooldown;
    private float feignDamage;
    @Nullable
    private LivingEntity feignVictim;
    private boolean springBite;
    private boolean quietRetreat;
    // ---- hunting tricks
    /** The game is over for this hunt: it means to kill (no more pretending). */
    private boolean committed;
    private int trickCooldown = 200;
    private int pounceCooldown = 40;
    private int reachCooldown;
    private int lastHuntTick = -10000;
    private int targetSince = -10000;
    // ---- the laser
    @Nullable
    private LivingEntity designated;
    private int designatedUntil;
    /** Fresh off a laser lock: the hunt opens with a CHARGE. */
    private boolean laserCharge;
    /** The laser being aimed: who holds it, where the dot is, when it last heard the signal (it watches, then charges). */
    @Nullable
    private Player laserHolder;
    @Nullable
    private Vec3 laserDot;
    private int laserHeardAt = -10000;
    private int laserRoarAt = -10000;
    private int laserHolderSafeUntil;
    /** A laser target that isn't a creature (a boat, a minecart, an armour stand...): it goes and smashes it. */
    @Nullable
    private Entity laserObject;
    private int laserObjectUntil;
    // ---- crouching low indoors
    private int lowCeilingTicks;
    /** Crouched low its body is slim (0.6 wide, like a villager): it fits past the panel of an open door (13/16 free). */
    private static final float SLIM = 0.6F / 0.9F;
    private boolean slim;
    // ---- iron doors: the button / lever beside them
    @Nullable
    private BlockPos switchPos;
    @Nullable
    private BlockPos ironDoorPos;
    private int switchScan;
    private int switchCooldown;
    private int lastSwitchUse = -10000;

    public Indoraptor(EntityType<? extends Indoraptor> type, Level level) {
        super(type, level);
        this.xpReward = 100;
        // the head at the end of the long S-neck, the long thin tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.3F, 4.3F);
        this.placePart("neck", 3.0F, 3.7F);
        this.placePart("tail_base", -2.5F, 2.9F);
        this.placePart("tail_mid", -4.6F, 2.7F);
        this.placePart("tail_tip", -7.0F, 2.4F);
        if (this.getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);                   // its paths may go through closed wooden doors (it opens them)
        }
    }

    public static AttributeSupplier.Builder createIndoraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new IndoraptorFeignGoal(this));
        this.goalSelector.addGoal(1, new IndoraptorLaserGoal(this));
        this.goalSelector.addGoal(2, new IndoraptorStalkGoal(this));
        this.goalSelector.addGoal(2, new IndoraptorSwitchGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Indoraptor";
    }

    @Override
    public String variantName() {
        if (this.isFeigning()) return "prototype (playing dead)";
        if (this.doorTicks > 0) return "prototype (opening a door)";
        return this.designated != null ? "prototype (laser target: " + ModLog.who(this.designated) + ")" : "prototype";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return 0;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(0);
    }

    @Override
    public float modelScale() {
        return INDO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public boolean stalksLow() {
        return true;
    }

    @Override
    public boolean entersBuildings() {
        return IndominusConfig.indoOpensDoors() && !this.isBaby();
    }

    /** It ducks through doorways and creeps along corridors: no head-against-the-wall checks. */
    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    @Override
    protected TagKey<Block> smashableTag() {
        return SMASHABLE_TAG;
    }

    /** No chromatophores: it hides in the dark instead. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** A night hunter: it rests by day. */
    @Override
    public boolean isRestTime() {
        return !this.level().isNight();
    }

    /** It sees almost as well in the dark as by day (it hunted the manor at night). */
    @Override
    public double sightRange(LivingEntity e) {
        double vis = e.getVisibilityPercent(this);
        if (e.isInvisible()) vis = Math.max(vis, 0.45D);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double range = VISION_RANGE * vis * (0.85D + 0.15D * light / 15.0D);
        if (e.isShiftKeyDown() || e.isSteppingCarefully()) range *= 0.6D;
        return range;
    }

    // =========================================================================== temperament

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isWatchingLaser() || this.laserObject != null) return false;       // waiting for the signal / on the job
        if (e == this.designated && e.isAlive() && this.canAttack(e) && !this.isBaby()) return true;   // the laser dot
        if (e == this.laserHolder && this.tickCount < this.laserHolderSafeUntil) return false;     // the one with the laser
        return super.isHuntable(e);
    }

    /** The marked target: it "knows" where the laser dot is, seen or not. */
    @Override
    public boolean smells(LivingEntity target) {
        return target == this.designated && target.isAlive();
    }

    /** Once the game is over (it means to kill) it goes straight in - no roar, no display, no more stalking. */
    @Override
    public boolean opensWithPounce() {
        return this.committed || this.tickCount - this.lastHuntTick < 100;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide()) return;
        if (target != null) {
            if (target != old) this.targetSince = this.tickCount;
            this.lastHuntTick = this.tickCount;
        } else if (old != null) {
            this.committed = false;                         // the next quarry gets the full game again
        }
    }

    /** When it got its current target (the game only starts as a hunt opens). */
    public int getTargetSince() {
        return this.targetSince;
    }

    public boolean isCommitted() {
        return this.committed;
    }

    /** The game is over: it strikes / chases for real from now on (the hunt goal takes over). */
    public void commit() {
        if (!this.committed) ModLog.debug("{} stops playing - it means to kill {}", ModLog.who(this), ModLog.who(this.getTarget()));
        this.committed = true;
        this.lastHuntTick = this.tickCount;
    }

    /** Ready to play its games with this quarry (not every hunt: it plays when it has the time and the patience). */
    public boolean trickReady() {
        return IndominusConfig.indoTricks() && !this.committed && this.trickCooldown <= 0 && !this.isBaby() && this.designated == null;
    }

    public void markTrickUsed() {
        this.trickCooldown = 900 + this.random.nextInt(600);
    }

    public boolean reachReady() {
        return this.reachCooldown <= 0 && !this.isBaby();
    }

    // =========================================================================== attacks: pounce, slow reach, the spring

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.doorTicks > 0) return false;
        // the slow reach: at a victim that is asleep, or close and not looking at it
        if (this.reachReady() && dist < 3.3D && this.canReachClaws(target) && (target.isSleeping()
                || target instanceof Player p && unaware(this, p) && this.random.nextInt(3) == 0)) {
            this.slowReach(target);
            return true;
        }
        // the pounce: across open ground, claws and jaws first
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.5D && h < 9.0D && dy < 1.5D && dy > -4.0D
                && this.clearSight(target) && this.random.nextInt(4) == 0) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** Asleep, or not looking at it and keeping still / crouched in hiding: the one that gets the slow reach. */
    public static boolean unaware(Indoraptor raptor, Player p) {
        if (p.isSleeping()) return true;
        double speed = Math.sqrt(Mth.square(p.getX() - p.xo) + Mth.square(p.getZ() - p.zo));
        return !raptor.isWatchedBy(p) && (p.isShiftKeyDown() || speed < 0.03D);
    }

    private boolean canReachClaws(LivingEntity target) {
        return this.inArc(target, 7.0D, 55.0F, false) && this.strikeClear(this.position().add(0.0D, 1.0D, 0.0D), target);
    }

    /** The long arm reaching slowly for its victim (hit on tick 32: the claws close). */
    public void slowReach(LivingEntity target) {
        ModLog.info("{} REACHES slowly for {}{}", ModLog.who(this), ModLog.who(target), target.isSleeping() ? " (asleep)" : "");
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        this.yHeadRot = this.yBodyRot;
        this.getNavigation().stop();
        this.startAttack(IndominusAction.REACH, target);
        this.reachCooldown = 400 + this.random.nextInt(200);
    }

    /** A leap at the quarry, arms and claws thrown forward (lands on it on tick 10). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 5.0D, 12.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 70 + this.random.nextInt(60);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (action == IndominusAction.BITE && this.springBite) {
            // up from the dead: the lunge that took Wheatley's arm
            this.springBite = false;
            if (target != null && target.isAlive() && this.distanceTo(target) < 4.2D + target.getBbWidth() && this.clearSight(target)) {
                ModLog.info("{} springs up and BITES {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, 1.7F, 0.8F);
                return;
            }
        }
        if (action == IndominusAction.REACH) {
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 60.0F, false)
                    && this.strikeClear(this.position().add(0.0D, 1.0D, 0.0D), target)) {
                this.hurtOne(target, 1.3F, 0.4F);              // (a sleeper wakes: being hurt gets you out of bed)
            } else {
                ModLog.debug("{} reach missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, 1.3F, 0.9F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);    // pinned down
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the laser and the acoustic signal

    /** A Targeting Laser marked this entity: attack it (whatever else it was doing). */
    public void designate(LivingEntity target, @Nullable Player by) {
        if (!IndominusConfig.indoLaserTargeting() || this.isBaby() || target == this || !target.isAlive()) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (this.designated == target) {
            this.designatedUntil = this.tickCount + 1200;
            return;
        }
        ModLog.info("{} answers the LASER (signal from {}) - CHARGES {}", ModLog.who(this), ModLog.who(by), ModLog.who(target));
        if (this.isFeigning()) this.setFeigning(false);
        if (this.isSleeping()) this.wakeUp();
        this.laserDot = null;
        this.laserObject = null;
        if (by != null) {
            this.laserHolder = by;
            this.laserHolderSafeUntil = this.tickCount + 200;
        }
        this.designated = target;
        this.designatedUntil = this.tickCount + 1200;
        this.laserCharge = true;
        this.endAmbush();
        this.endSearch();
        this.commit();
        this.setTarget(target);
    }

    @Override
    public boolean opensWithCharge(LivingEntity target) {
        if (target != this.designated || !this.laserCharge) return false;
        this.laserCharge = false;
        return true;
    }

    /**
     * The laser is being aimed (called while the player picks a target, by every Indoraptor within 64 blocks): the first
     * time it hears the signal it ROARS, then it stands and watches the red dot, waiting for the lock. It doesn't hunt
     * the one holding the laser.
     */
    public void hearLaser(Player holder, Vec3 dot) {
        if (!IndominusConfig.indoLaserTargeting() || this.isBaby() || this.isFeigning() || !this.isAlive()) return;
        boolean fresh = this.tickCount - this.laserHeardAt > 60;
        this.laserHolder = holder;
        this.laserDot = dot;
        this.laserHeardAt = this.tickCount;
        this.laserHolderSafeUntil = Math.max(this.laserHolderSafeUntil, this.tickCount + 200);
        if (!fresh) return;
        if (this.designated != null || this.laserObject != null) {
            ModLog.info("{} hears the laser again - drops {} and waits for the new target", ModLog.who(this),
                    ModLog.who(this.designated != null ? this.designated : this.laserObject));
            this.designated = null;
            this.laserObject = null;
            this.laserCharge = false;
        }
        if (this.isSleeping()) this.wakeUp();
        this.endAmbush();
        this.endSearch();
        this.setTarget(null);
        boolean roar = this.tickCount - this.laserRoarAt > 200;
        ModLog.info("{} hears the LASER being aimed by {}{} - watches the dot", ModLog.who(this), ModLog.who(holder), roar ? " - ROARS" : "");
        if (roar) {
            this.laserRoarAt = this.tickCount;
            this.getNavigation().stop();
            this.playAction(IndominusAction.ROAR);
        }
    }

    /** Standing still, eyes on the red dot, waiting for the lock. */
    public boolean isWatchingLaser() {
        return this.laserDot != null && this.tickCount - this.laserHeardAt <= 12 && this.designated == null && this.laserObject == null;
    }

    @Nullable
    public Vec3 getLaserDot() {
        return this.laserDot;
    }

    /** The laser locked onto something that isn't a creature: it charges over and smashes it. */
    public void designateObject(Entity target, @Nullable Player by) {
        if (!IndominusConfig.indoLaserTargeting() || this.isBaby() || target == this || target.isRemoved()) return;
        ModLog.info("{} answers the LASER (signal from {}) - CHARGES {}", ModLog.who(this), ModLog.who(by), target.getType().toShortString());
        if (this.isFeigning()) this.setFeigning(false);
        if (this.isSleeping()) this.wakeUp();
        this.laserDot = null;
        this.designated = null;
        this.laserObject = target;
        this.laserObjectUntil = this.tickCount + 600;
        if (by != null) {
            this.laserHolder = by;
            this.laserHolderSafeUntil = this.tickCount + 200;
        }
        this.setTarget(null);
    }

    @Nullable
    public Entity getLaserObject() {
        if (this.laserObject != null && (this.laserObject.isRemoved() || !this.laserObject.isAlive() || this.tickCount > this.laserObjectUntil
                || this.laserObject.level() != this.level())) {
            ModLog.info("{} laser target {} {} - it hunts for itself again", ModLog.who(this), this.laserObject.getType().toShortString(),
                    this.laserObject.isRemoved() ? "destroyed" : "lost");
            this.laserObject = null;
            this.laserHolderSafeUntil = Math.max(this.laserHolderSafeUntil, this.tickCount + 100);
        }
        return this.laserObject;
    }

    /** Its claws and jaws on a laser-marked object. */
    public void smashLaserObject() {
        Entity e = this.laserObject;
        if (e == null || e.isRemoved()) return;
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = e.hurt(this.damageSources().mobAttack(this), dmg);
        ModLog.debug("{} smashes {} ({})", ModLog.who(this), e.getType().toShortString(), hit ? "hit" : "no effect");
    }

    private void tickDesignation() {
        if (this.designated == null) return;
        LivingEntity d = this.designated;
        if (!d.isAlive() || d.isRemoved() || d.level() != this.level() || this.tickCount > this.designatedUntil
                || d instanceof Player p && (p.isCreative() || p.isSpectator())) {
            ModLog.info("{} laser target {} {} - it hunts for itself again", ModLog.who(this), ModLog.who(d), d.isAlive() ? "lost" : "dead");
            this.designated = null;
            this.laserCharge = false;
            this.laserHolderSafeUntil = Math.max(this.laserHolderSafeUntil, this.tickCount + 100);
            return;
        }
        this.laserHolderSafeUntil = Math.max(this.laserHolderSafeUntil, this.tickCount + 100);
        if (this.getTarget() != d && !this.isFeigning() && this.canAttack(d)) this.setTarget(d);
    }

    // =========================================================================== playing dead

    /** Badly hurt by something it could fool: it plays dead instead of running (most of the time). */
    @Override
    public void beginRetreat(@Nullable Entity threat) {
        if (!this.quietRetreat && this.canFeign(threat) && this.random.nextInt(10) < 8) {
            this.startFeign((LivingEntity) threat);
            return;
        }
        super.beginRetreat(threat);
    }

    private boolean canFeign(@Nullable Entity threat) {
        return IndominusConfig.indoFeignDeath() && !this.isBaby() && this.feignCooldown <= 0 && !this.isFeigning() && this.isAlive()
                && this.onGround() && !this.isInWater() && threat instanceof LivingEntity le && !(threat instanceof IndominusRex)
                && le.isAlive() && this.distanceTo(threat) < 24.0D;
    }

    public void startFeign(LivingEntity threat) {
        ModLog.info("{} PLAYS DEAD ({} hurt it badly)", ModLog.who(this), ModLog.who(threat));
        this.feignVictim = threat;
        this.feignTicks = 0;
        this.feignDamage = 0.0F;
        this.doorTicks = 0;
        this.setTarget(null);
        this.getNavigation().stop();
        this.setCharging(false);
        this.setStalking(false);
        this.setCrouchedLow(false);
        this.setBehaviourState(IndominusState.IDLE);
        this.endAmbush();
        this.endSearch();
        this.setFeigning(true);
        // the fake death cry
        this.playSound(this.getDeathSound(), this.getSoundVolume(), this.getVoicePitch());
    }

    public int getFeignTicks() {
        return this.feignTicks;
    }

    /** Can it go for this one when it springs (anything it would attack, hurt or not)? */
    public boolean feignPrey(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof IndominusRex || !this.canAttack(e)) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && IndominusConfig.indoAttackPlayers();
        if (e instanceof AbstractVillager) return IndominusConfig.indoAttackVillagers();
        return e instanceof Mob && e.getBbHeight() > 0.6F;
    }

    /** Up from the dead and onto its victim (a bite if it is right there, otherwise the hunt opens with the chase). */
    public void spring(@Nullable LivingEntity victim, String why) {
        ModLog.info("{} SPRINGS UP ({}) at {}", ModLog.who(this), why, ModLog.who(victim));
        this.setFeigning(false);
        this.feignCooldown = 2400;
        this.feignTicks = 0;
        if (victim != null && victim.isAlive() && this.canAttack(victim)) {
            this.commit();
            this.setTarget(victim);
            this.turnBodyToward(victim.getX(), victim.getZ(), 180.0F);
            this.yHeadRot = this.yBodyRot;
            if (this.distanceTo(victim) < 4.5D && !this.isAttacking()) {
                this.springBite = true;
                this.startAttack(IndominusAction.BITE, victim);
            } else {
                this.playAction(IndominusAction.SNARL);
            }
        } else {
            this.playAction(IndominusAction.GET_UP);
        }
    }

    /** Nobody came: it gets up quietly and slinks off to heal. */
    public void giveUpFeign() {
        ModLog.info("{} stops playing dead (nobody came) and slinks off to heal", ModLog.who(this));
        this.setFeigning(false);
        this.feignCooldown = 1200;
        this.playAction(IndominusAction.GET_UP);
        this.quietRetreat = true;
        try {
            super.beginRetreat(this.feignVictim);
        } finally {
            this.quietRetreat = false;
        }
    }

    /** Hit while it plays dead: it takes it - unless the blow comes from close by, or it is being finished off. */
    @Override
    protected boolean hurtWhileFeigning(DamageSource source, float amount) {
        boolean result = this.rawHurt(source, amount);
        if (!result || this.isDeadOrDying()) return result;
        this.feignDamage += amount;
        LivingEntity attacker = source.getEntity() instanceof LivingEntity le && le != this ? le : null;
        if (attacker != null && this.distanceTo(attacker) < 8.0D && this.feignPrey(attacker)) {
            this.spring(attacker, "hit from close by");
        } else if (this.feignDamage > 10.0F) {
            this.spring(attacker != null ? attacker : this.feignVictim, "the act is up");
        }
        return result;
    }

    /** Server, every tick while it plays dead (IndoraptorFeignGoal keeps it still). */
    public void tickFeign() {
        this.feignTicks++;
        if (this.feignTicks <= 2) {                           // the hunt it broke off: no search, no ambush - it lies there
            this.endSearch();
            this.endAmbush();
            if (this.getBehaviourState() != IndominusState.IDLE) this.setBehaviourState(IndominusState.IDLE);
        }
        if (this.feignTicks % 30 == 0) this.heal(1.0F);                       // quietly getting its strength back
    }

    @Override
    public void die(DamageSource source) {
        this.setFeigning(false);
        super.die(source);
    }

    // =========================================================================== doors: it opens them with its claws

    private boolean closedWoodenDoor(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return state.getBlock() instanceof DoorBlock door && DoorBlock.isWoodenDoor(this.level(), pos) && !door.isOpen(state);
    }

    private BlockPos lowerHalf(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return pos.below();
        }
        return pos;
    }

    /** A closed wooden door on its path, within arm's reach - or right in front of it while it pushes against one. */
    @Nullable
    private BlockPos doorAhead() {
        Path path = this.getNavigation().getPath();
        double reach = 2.3D;
        if (path != null && !path.isDone()) {
            int end = Math.min(path.getNodeCount(), path.getNextNodeIndex() + 3);
            for (int i = Math.max(0, path.getNextNodeIndex() - 1); i < end; i++) {
                BlockPos node = path.getNodePos(i);
                for (BlockPos p : new BlockPos[]{node, node.above()}) {
                    if (this.closedWoodenDoor(p) && this.distanceToSqr(Vec3.atBottomCenterOf(p)) < reach * reach) return this.lowerHalf(p);
                }
            }
        }
        if (this.horizontalCollision) {
            float yaw = this.getYRot() * Mth.DEG_TO_RAD;
            Vec3 ahead = this.position().add(-Mth.sin(yaw) * 0.9D, 0.2D, Mth.cos(yaw) * 0.9D);
            BlockPos p = BlockPos.containing(ahead);
            if (this.closedWoodenDoor(p)) return this.lowerHalf(p);
            if (this.closedWoodenDoor(p.above())) return this.lowerHalf(p.above());
        }
        return null;
    }

    private void tickDoors() {
        if (this.doorCooldown > 0) this.doorCooldown--;
        if (this.doorTicks > 0) {
            this.continueDoor();
            return;
        }
        if (!this.entersBuildings() || this.doorCooldown > 0 || this.isFeigning() || !this.onGround() || this.isActionLocked()
                || this.getBehaviourState() == IndominusState.SLEEP) {
            return;
        }
        BlockPos door = this.doorAhead();
        if (door != null) this.startDoor(door);
    }

    private void startDoor(BlockPos door) {
        ModLog.info("{} OPENS a door with its claws at {}", ModLog.who(this), door.toShortString());
        this.doorPos = door;
        this.doorTicks = IndominusAction.DOOR_OPEN.duration;
        this.pausedPath = this.getNavigation().getPath();
        this.getNavigation().stop();
        this.setCharging(false);
        this.playAction(IndominusAction.DOOR_OPEN);
    }

    private void continueDoor() {
        BlockPos door = this.doorPos;
        int t = IndominusAction.DOOR_OPEN.duration - this.doorTicks;
        this.doorTicks--;
        if (door == null) {
            this.doorTicks = 0;
            return;
        }
        // hold still at the door, facing it, eyes on the handle
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        Vec3 c = Vec3.atCenterOf(door);
        this.turnBodyToward(c.x, c.z, 10.0F);
        this.getLookControl().setLookAt(c.x, c.y + 0.4D, c.z, 30.0F, 30.0F);
        if (t == DOOR_OPEN_TICK) {                            // (the door makes its own sound)
            BlockState state = this.level().getBlockState(door);
            if (state.getBlock() instanceof DoorBlock block && DoorBlock.isWoodenDoor(this.level(), door) && !block.isOpen(state)) {
                block.setOpen(this, this.level(), state, door, true);
            }
        }
        this.lowCeilingTicks = 50;                            // ... and it stays ducked low going through the doorway
        if (this.doorTicks <= 0) {
            this.doorCooldown = 25;
            this.doorPos = null;
            Path path = this.pausedPath;
            this.pausedPath = null;
            if (path != null && !path.isDone()) {
                this.getNavigation().moveTo(path, this.getTarget() != null ? SPEED_TROT : SPEED_WALK);
            }
        }
    }

    // =========================================================================== iron doors: it works the button / lever

    /** Something is in the way of its quarry and it is working on it (the hunt doesn't call it holed up). */
    @Override
    public boolean busyGettingIn() {
        return this.switchPos != null || this.doorTicks > 0 || this.tickCount - this.lastSwitchUse < 120;
    }

    @Nullable
    public BlockPos getSwitchPos() {
        return this.switchPos;
    }

    public void clearSwitchPlan(int cooldown) {
        this.switchPos = null;
        this.ironDoorPos = null;
        this.switchCooldown = Math.max(this.switchCooldown, cooldown);
    }

    private static boolean isSwitch(BlockState state) {
        return (state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock)
                && state.hasProperty(BlockStateProperties.POWERED) && !state.getValue(BlockStateProperties.POWERED);
    }

    private boolean closedIronDoor(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return state.getBlock() instanceof DoorBlock door && !DoorBlock.isWoodenDoor(this.level(), pos) && !door.isOpen(state);
    }

    /** Still worth it: the switch is there and unused, the iron door still shut. */
    public boolean switchStillValid() {
        return this.switchPos != null && this.ironDoorPos != null && isSwitch(this.level().getBlockState(this.switchPos))
                && this.closedIronDoor(this.ironDoorPos);
    }

    /** Hunting, and its quarry is somewhere it has no path to: an iron door in the way, with a button / lever by it? */
    private void tickSwitchPlan() {
        if (this.switchCooldown > 0) this.switchCooldown--;
        LivingEntity target = this.getTarget();
        if (this.switchPos != null) {
            if (target == null || !this.switchStillValid()) this.clearSwitchPlan(40);
            return;
        }
        if (target == null || !this.entersBuildings() || this.switchCooldown > 0 || this.doorTicks > 0 || ++this.switchScan % 20 != 0
                || this.distanceTo(target) > 32.0D) {
            return;
        }
        Path path = this.getNavigation().getPath();
        if (path != null && path.canReach()) return;                     // it can get there without one
        BlockPos base = this.blockPosition();
        double toTarget = this.distanceToSqr(target);
        BlockPos bestDoor = null;
        BlockPos bestSwitch = null;
        double best = Double.MAX_VALUE;
        int checked = 0;
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-10, -3, -10), base.offset(10, 3, 10))) {
            BlockState state = this.level().getBlockState(p);
            if (!(state.getBlock() instanceof DoorBlock) || !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                    || state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER || !this.closedIronDoor(p)) {
                continue;
            }
            // the door must lead toward the quarry
            if (Vec3.atCenterOf(p).distanceToSqr(target.position()) >= toTarget) continue;
            BlockPos door = p.immutable();
            for (BlockPos q : BlockPos.betweenClosed(door.offset(-2, -1, -2), door.offset(2, 2, 2))) {
                if (!isSwitch(this.level().getBlockState(q)) || checked >= 6) continue;
                checked++;
                BlockPos sw = q.immutable();
                // on ITS side: somewhere it can actually walk to
                Path to = this.getNavigation().createPath(sw, 1);
                if (to == null || !to.canReach()) continue;
                double d = this.distanceToSqr(Vec3.atCenterOf(sw));
                if (d < best) {
                    best = d;
                    bestDoor = door;
                    bestSwitch = sw;
                }
            }
        }
        if (bestSwitch != null) {
            ModLog.info("{} sees an iron door at {} between it and {} - goes for the {} beside it at {}", ModLog.who(this),
                    bestDoor.toShortString(), ModLog.who(target),
                    this.level().getBlockState(bestSwitch).getBlock() instanceof LeverBlock ? "lever" : "button", bestSwitch.toShortString());
            this.switchPos = bestSwitch;
            this.ironDoorPos = bestDoor;
        } else {
            this.switchCooldown = 60;
        }
    }

    /** The claws on the button / lever (the press animation's hit frame): the iron door opens, and it goes through. */
    public void pressSwitch() {
        BlockPos sw = this.switchPos;
        if (sw == null) return;
        BlockState state = this.level().getBlockState(sw);
        if (isSwitch(state)) {
            ModLog.info("{} {} the {} at {} - the iron door opens", ModLog.who(this),
                    state.getBlock() instanceof LeverBlock ? "pulls" : "presses", state.getBlock() instanceof LeverBlock ? "lever" : "button",
                    sw.toShortString());
            this.level().setBlock(sw, state.setValue(BlockStateProperties.POWERED, true), 3);
            this.updateAttached(state, sw);
            if (state.getBlock() instanceof ButtonBlock) {
                this.level().scheduleTick(sw, state.getBlock(), 30);         // it springs back like any button
                this.level().playSound(null, sw, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.4F, 0.6F);
            } else {
                this.level().playSound(null, sw, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.6F);
            }
            this.level().gameEvent(this, GameEvent.BLOCK_ACTIVATE, sw);
        }
        this.lastSwitchUse = this.tickCount;
        this.lowCeilingTicks = 60;                                         // ducked, ready for the doorway
        this.clearSwitchPlan(60);
        LivingEntity target = this.getTarget();
        if (target != null) this.getNavigation().moveTo(target, SPEED_RUN);
    }

    /** Redstone update for a wall / floor / ceiling switch: itself and the block it is fixed to (like the vanilla switches). */
    private void updateAttached(BlockState state, BlockPos pos) {
        Direction connected = Direction.UP;
        if (state.hasProperty(BlockStateProperties.ATTACH_FACE) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
            connected = face == AttachFace.CEILING ? Direction.DOWN : face == AttachFace.FLOOR ? Direction.UP
                    : state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        Block block = this.level().getBlockState(pos).getBlock();
        this.level().updateNeighborsAt(pos, block);
        this.level().updateNeighborsAt(pos.relative(connected.getOpposite()), block);
    }

    // =========================================================================== crouching low indoors

    /** A ceiling (or a door lintel) low over its head, here or a step ahead: it ducks into the deep crouch. */
    private boolean lowCeiling() {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        BlockPos here = this.blockPosition();
        BlockPos ahead = BlockPos.containing(this.getX() - Mth.sin(yaw) * 1.3D, this.getY(), this.getZ() + Mth.cos(yaw) * 1.3D);
        BlockPos further = BlockPos.containing(this.getX() - Mth.sin(yaw) * 2.6D, this.getY(), this.getZ() + Mth.cos(yaw) * 2.6D);
        for (BlockPos base : new BlockPos[]{here, ahead, further}) {
            for (int dy = 2; dy <= 3; dy++) {
                BlockPos p = base.above(dy);
                if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) return true;
            }
        }
        return false;
    }

    private void tickCrouch() {
        if (this.isBaby()) {
            if (this.isCrouchedLow()) this.setCrouchedLow(false);
            return;
        }
        if (this.doorTicks > 0 || (this.tickCount + this.getId()) % 3 == 0 && this.lowCeiling()) this.lowCeilingTicks = Math.max(this.lowCeilingTicks, 30);
        else if (this.lowCeilingTicks > 0) this.lowCeilingTicks--;
        boolean low = this.lowCeilingTicks > 0 && !this.isFeigning() && this.getBehaviourState() != IndominusState.SLEEP
                && this.getBehaviourState() != IndominusState.REST;
        if (low != this.isCrouchedLow()) this.setCrouchedLow(low);
    }

    /** Both sides: slim while crouched low; back to full width only once there is room for it (never inside a wall). */
    private void tickSlim() {
        boolean want = this.isCrouchedLow() && !this.isBaby();
        if (want == this.slim) return;
        if (!want) {
            double grow = (this.getBbWidth() / SLIM - this.getBbWidth()) / 2.0D;
            if (!this.level().noCollision(this, this.getBoundingBox().inflate(grow, 0.0D, grow))) return;
        }
        this.slim = want;
        this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions d = super.getDefaultDimensions(pose);
        return this.slim ? d.scale(SLIM, 1.0F) : d;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.tickSlim();                                      // (client and server, from the synced crouch flag)
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.reachCooldown > 0) this.reachCooldown--;
        if (this.trickCooldown > 0) this.trickCooldown--;
        if (this.feignCooldown > 0) this.feignCooldown--;
        if (this.isFeigning()) return;
        this.tickDesignation();
        this.tickDoors();
        this.tickCrouch();
        this.tickSwitchPlan();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.doorTicks > 0 && !this.isFeigning()) {
            this.doorTicks = 0;                               // interrupted at the door
            this.doorPos = null;
            this.pausedPath = null;
        }
        if (result && !this.level().isClientSide() && source.getEntity() instanceof LivingEntity attacker && attacker == this.getTarget()) {
            this.commit();                                     // you fought back: no more games
        }
        return result;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.indoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.indoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.indoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.indoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.indoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.indoArmor();
    }

    // =========================================================================== breeding (off by default: a prototype)

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Indoraptor && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Indoraptor;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.INDORAPTOR_EGG.get().defaultBlockState();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Indoraptor baby = ModEntities.INDORAPTOR.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Rare: one in an area, at night or in deep shade, in dark forests and the old-growth taigas (the redwoods round the manor). */
    public static boolean checkIndoraptorSpawnRules(EntityType<Indoraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(3) != 0) return false;
        // (the cheap ground test first: the entity count searches a wide area)
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Indoraptor.class, new AABB(pos).inflate(128.0D)).isEmpty();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FeignCooldown", this.feignCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.feignCooldown = tag.getInt("FeignCooldown");
        this.setFeigning(false);                               // (a reload ends the act)
    }

    // =========================================================================== sounds (shrill, raptor-like calls)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.INDO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE, REACH -> ModSounds.INDO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.INDO_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.INDO_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.INDO_CHIRP.get() : ModSounds.INDO_AMBIENT.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN, SMILE -> ModSounds.INDO_AMBIENT.get();
            case CLAW_TAP -> ModSounds.INDO_CLAW_TAP.get();
            case DOOR_OPEN, PRESS -> null;                        // (the door / the button makes the sound)
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.5F;
            case CLAW_TAP -> 0.9F;
            case SMILE -> 0.6F;
            default -> super.volumeFor(action) * 0.8F;
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.INDO_STEP.get();
    }

    /** Light and quick: the faster it goes, the quicker and higher the footfalls (walk 1.0, trot ~1.2, run ~1.45). */
    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.38F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    /** Running: short, snappy footfalls so the quick steps don't blur into each other. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.INDO_STEP_RUN.get() : ModSounds.INDO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.3F;                                      // light, soft footfalls, not the big rexes' thuds
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isFeigning() || this.doorTicks > 0) return null;
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.INDO_CHIRP.get() : ModSounds.INDO_AMBIENT.get();
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        if (this.isFeigning()) return null;                   // (playing dead: not a sound)
        return this.isBaby() ? ModSounds.INDO_CHIRP.get() : ModSounds.INDO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.INDO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.05F;
    }
}
