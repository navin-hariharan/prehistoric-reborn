package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Coelurus fragilis - "hollow tail" - a small, light coelurosaur of the Late Jurassic Morrison Formation (Como Bluff,
 * Wyoming; Marsh 1879): about 2.4 m long, most of it a long thin tail, ~15-20 kg, its hips ~0.7 m up on long slender
 * legs with a very long metatarsus (faster than its stockier neighbour Ornitholestes), long arms with long slender
 * fingers, and thin-walled, hollow vertebrae. It ate what it could catch - lizards, small mammals, insects - and lived
 * among Allosaurus, Ceratosaurus and Torvosaurus. Jurassic World knows it as a Dino Rivals toy (white, striped dark
 * blue, a red head). Built on the shared senses and AI, a natural predator ({@link #killsOnSight()} is false):
 * <ul>
 *   <li><b>A sprinter</b>: the fastest small hunter, light-footed, leaping gaps and dropping off ledges unhurt; light
 *       bones: a blow sends it flying.</li>
 *   <li><b>The running snatch</b>: it runs small prey down - rabbits, chickens, frogs, silverfish, the smallest
 *       dinosaurs and hatchlings - and takes it with a darting lunge on the run; small enough prey is gulped down.</li>
 *   <li><b>The insect picker</b>: hungry with nothing to hunt, it stalks the grass and the leaf litter, scratching
 *       and snapping up insects.</li>
 *   <li><b>The kill-skulker</b>: it shadows the big predators and waits at the edge of their kills; once the big one
 *       moves off it darts in to scavenge.</li>
 *   <li><b>Flighty</b>: anything much bigger that comes for it - or comes close - sends it off in a darting
 *       <b>zig-zag</b>, jinking aside with a sideways hop when the pursuer closes in (cornered and hurt, it bites).</li>
 *   <li><b>Small-hunter rules</b> with players ([aggression] carnivoresAttackPlayers): a healthy player is only
 *       attacked by a group of them, a lone one only goes for a badly hurt or sleeping player; otherwise it keeps its
 *       distance and runs when you rush it.</li>
 *   <li>Tolerant of its own kind (no rivals); a male and a female pair and lay a clutch of elongated eggs.</li>
 *   <li>Four colour schemes: Dino Rivals (the toy's scaly look) and three feathered (Morrison, Conifer, Como Bluff).</li>
 * </ul>
 */
public class Coelurus extends IndominusRex {

    /** Renderer scale: hips ~0.67 blocks up, ~2.4 blocks from snout to tail tip, the head ~1.1 blocks up. */
    public static final float COEL_MODEL_SCALE = 0.235F;
    /** The colour schemes, by variant id (textures/entity/coelurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"dino_rivals", "morrison", "conifer", "como_bluff"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/coelurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/coelurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The film skin (Dino Rivals) is scaly: no feather coat on the model. */
    public static boolean feathered(int variant) {
        return variant != 0;
    }

    /** How far it notices a big animal coming for it, and how close one may come before it runs anyway. */
    public static final double WARY_RANGE = 16.0D;
    public static final double TOO_CLOSE = 7.0D;
    /** How far it looks for a big predator's kill to wait at, and how far from the kill it waits. */
    public static final double KILL_SEARCH = 40.0D;
    public static final double KILL_WAIT = 11.0D;
    /** Prey this small (max health) is gulped down whole by a snatch that lands. */
    public static final float GULP_HEALTH = 10.0F;
    /** Its own kind within this range count as its group (the small-hunter rule). */
    public static final double GROUP_RANGE = 16.0D;

    // ---- the zig-zag escape
    @Nullable
    private LivingEntity dartFrom;
    private int jinkSide = 1;
    private int jinkTicks;
    @Nullable
    private Vec3 zigTo;
    private int hopCooldown;
    // ---- the running snatch
    private int snatchCooldown = 40;
    // ---- insects
    private int forageCooldown = 200;
    private int forageChew;
    // ---- the kill-skulker
    @Nullable
    private IndominusRex waitingOn;
    @Nullable
    private Vec3 waitKill;
    private int waitTicks;
    private int skulkCooldown = 100;
    // ---- wariness
    private int waryCooldown;
    private int groupNear = 1;

    public Coelurus(EntityType<? extends Coelurus> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        // the small head on the long neck, the very long thin tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.4F, 2.55F);
        this.placePart("neck", 2.05F, 2.35F);
        this.placePart("tail_base", -2.05F, 2.1F);
        this.placePart("tail_mid", -3.6F, 2.0F);
        this.placePart("tail_tip", -5.2F, 1.85F);
    }

    public static AttributeSupplier.Builder createCoelurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)                  // the fastest small hunter (the Gallimimus' pace)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)              // hollow bones: a blow sends it flying
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 7.0D);               // light: it drops off ledges unhurt
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a runner, not a lurker: it never lies in wait for big game
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Coelurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDarting()) return name + " (darting away)";
        if (this.isWaitingAtKill()) return name + " (waiting at a kill)";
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
        return COEL_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** It slips under branches - far too light to crash through anything. */
    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** It carries prey in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** It hunts small things from a low, creeping crouch. */
    @Override
    public boolean stalksLow() {
        return true;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Small: a meal for the big predators, never their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** Tolerant of its own kind: loose groups gather at a kill, never fight over territory. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Coelurus && other != this || super.isAlly(other);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Coelurus) return false;
        return super.isRival(other);
    }

    /**
     * Players: the small hunters' rule ([aggression] carnivoresAttackPlayers, smallCarnivorePackSize /
     * smallCarnivoreHurtFraction) - a group of them takes on a healthy player; a lone one only a hurt or sleeping one.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (!(entity instanceof Player p)) return true;
        return IndominusRex.smallHunterMayAttack(p, this.groupNear);
    }

    /** How many of its kind are about (itself included): the small-hunter rule's group size (counted every second). */
    public int groupSize() {
        return this.groupNear;
    }

    /** Anything much bigger than it that could hurt it: a big animal, a player, a villager's golem... */
    public boolean isBigThreat(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof Coelurus) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof SmallPetDinosaur pet && !pet.isBaby() && !dwarfsMe(pet)) return false;
        if (e instanceof IndominusRex r) return !r.isBaby() && dwarfsMe(r);
        return e.getBbWidth() * e.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 2.0F
                && com.prehistoricreborn.entity.ecology.FoodChain.isHostileFoe(e);
    }

    private boolean dwarfsMe(LivingEntity e) {
        return this.getBbWidth() * this.getBbHeight() < e.getBbWidth() * e.getBbHeight() * 0.6F;
    }

    // =========================================================================== flighty: the zig-zag escape

    public boolean isDarting() {
        return this.isFleeing() && IndominusConfig.coelDartEscape();
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        boolean was = this.isFleeing();
        super.fleeFrom(predator, ticks);
        this.dartFrom = predator;
        if (!was && this.isFleeing()) {
            this.endWait();
            this.jinkTicks = 0;
            if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.STARTLE);
        }
    }

    /**
     * While it runs: a darting zig-zag instead of a straight line - every half second or so it cuts to the other side
     * of the line away from the pursuer; when the pursuer is right on its tail it jinks aside with a sideways hop.
     */
    private void tickDart() {
        if (this.hopCooldown > 0) this.hopCooldown--;
        if (!this.isDarting()) {
            this.zigTo = null;
            return;
        }
        LivingEntity p = this.dartFrom;
        if (p == null || !p.isAlive()) return;
        Vec3 away = this.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D);
        if (away.lengthSqr() < 1.0E-4D) away = new Vec3(this.random.nextDouble() - 0.5D, 0.0D, this.random.nextDouble() - 0.5D);
        away = away.normalize();
        Vec3 side = new Vec3(-away.z, 0.0D, away.x);
        double dist = this.distanceTo(p);
        // the jink: the pursuer is right behind it - a hop to the side, out of its jaws
        if (this.hopCooldown <= 0 && this.onGround() && dist < 3.5D + p.getBbWidth() * 0.5D && !this.isInWater()) {
            this.jinkSide = -this.jinkSide;
            Vec3 hop = side.scale(this.jinkSide * 0.55D).add(away.scale(0.25D));
            this.setDeltaMovement(hop.x, 0.42D, hop.z);
            this.hasImpulse = true;
            this.hopCooldown = 25 + this.random.nextInt(15);
            this.jinkTicks = 0;
            ModLog.debug("{} JINKS aside from {}", ModLog.who(this), ModLog.who(p));
        }
        // the zig-zag: a run to a point ahead and off to one side, then the other (re-issued whenever the shared flight
        // code re-plans its straight line, every half second)
        boolean replan = --this.jinkTicks <= 0 || this.zigTo == null || this.zigTo.distanceToSqr(this.position()) < 2.25D;
        if (replan) {
            this.jinkTicks = 8 + this.random.nextInt(8);
            this.jinkSide = -this.jinkSide;
            double ahead = 7.0D + this.random.nextDouble() * 3.0D;
            double off = 3.0D + this.random.nextDouble() * 2.5D;
            this.zigTo = this.position().add(away.scale(ahead)).add(side.scale(this.jinkSide * off));
        }
        if ((replan || this.tickCount % 10 == 0) && !this.getNavigation().moveTo(this.zigTo.x, this.zigTo.y, this.zigTo.z, SPEED_RUN)) {
            Vec3 alt = this.fleePoint(p.position(), 12);                    // walled in that way: the planner's way out
            if (alt != null) {
                this.zigTo = alt;
                this.getNavigation().moveTo(alt.x, alt.y, alt.z, SPEED_RUN);
            }
        }
    }

    /** Every second: count its group; anything big coming for it (or coming close) - it runs. */
    private void tickWary() {
        if (this.waryCooldown > 0) {
            this.waryCooldown--;
            return;
        }
        this.waryCooldown = 20;
        this.groupNear = 1 + this.level().getEntitiesOfClass(Coelurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                c -> c != this && c.isAlive() && !c.isBaby()).size();
        if (this.isFleeing() || this.isSleeping() && this.random.nextInt(3) != 0) return;
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(WARY_RANGE, 6.0D, WARY_RANGE),
                this::isBigThreat);
        LivingEntity worst = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : near) {
            boolean huntingMe = e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == this;
            double d = this.distanceTo(e);
            boolean player = e instanceof Player;
            // a player it isn't hunting: only when they rush it or walk right up to it
            if (player && this.getTarget() == e) continue;
            if (player && !(d < 5.0D || d < 9.0D && e.getDeltaMovement().horizontalDistanceSqr() > 0.03D && movingAt(e))) continue;
            if (!player && !huntingMe && d > TOO_CLOSE + e.getBbWidth()) continue;
            if (!player && !huntingMe && !this.canSee(e, false) && d > 4.0D) continue;
            if (d < best) {
                best = d;
                worst = e;
            }
        }
        if (worst == null) return;
        ModLog.info("{} bolts from {}", ModLog.who(this), ModLog.who(worst));
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() != null) this.setTarget(null);
        this.fleeFrom(worst, 100 + this.random.nextInt(60));
    }

    private boolean movingAt(LivingEntity e) {
        Vec3 v = e.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
        Vec3 to = this.position().subtract(e.position()).multiply(1.0D, 0.0D, 1.0D);
        return v.lengthSqr() > 1.0E-4D && to.lengthSqr() > 1.0E-4D && v.normalize().dot(to.normalize()) > 0.7D;
    }

    // =========================================================================== hunting: small prey, the running snatch

    /** Small prey only (the food chain's size rule: rabbits, chickens, frogs, silverfish...), the smallest dinosaurs. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!super.isPrey(entity)) return false;
        return entity.getBbWidth() * entity.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 1.05F;
    }

    /** The running snatch: a darting, low lunge at small prey from a few blocks off, on the run. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.snatchCooldown > 0 || !this.onGround() || !IndominusConfig.coelSnatch()) return false;
        if (dist < 1.6D || dist > 5.0D || Math.abs(target.getY() - this.getY()) > 1.5D || !this.clearSight(target)) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        ModLog.info("{} SNATCHES at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double k = Mth.clamp(h, 2.0D, 5.0D) * 0.16D / Math.max(h, 0.1D);
        this.setDeltaMovement(dx * k, 0.28D, dz * k);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.snatchCooldown = 30 + this.random.nextInt(30);
        return true;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            if (target == null || !target.isAlive() || this.distanceTo(target) > 1.6D + target.getBbWidth()) {
                ModLog.debug("{} snatch missed {}", ModLog.who(this), ModLog.who(target));
                return;
            }
            this.hurtOne(target, 1.4F, 0.1F);
            // small prey is caught and gulped down there and then
            if (target.isAlive() && !(target instanceof Player) && target.getMaxHealth() <= GULP_HEALTH && this.isPrey(target)) {
                ModLog.info("{} gulps down {}", ModLog.who(this), ModLog.who(target));
                target.invulnerableTime = 0;                              // (the bite a moment ago: its hurt cooldown)
                target.hurt(this.damageSources().mobAttack(this), target.getHealth() + 1.0F);
            }
            if (!target.isAlive()) {
                this.playAction(IndominusAction.SWALLOW);
                this.onAte();
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== insects

    /** Hungry, idle, nothing to hunt, in grass or leaf litter: it scratches and snaps up insects (a snack). */
    private void tickForage() {
        if (this.forageCooldown > 0) this.forageCooldown--;
        if (this.forageChew > 0 && --this.forageChew == 0) {
            this.playAction(IndominusAction.CHEW);
            if (this.random.nextInt(3) == 0) this.onAte();                // a few beetles: a third of a meal
        }
        if (!IndominusConfig.coelForaging() || this.forageCooldown > 0 || this.isBaby() && this.random.nextInt(2) == 0
                || !this.isHungry() || this.getTarget() != null || this.isFleeing() || this.isActionLocked() || this.isWaitingAtKill()
                || this.getBehaviourState() != IndominusState.IDLE || !this.onGround() || this.random.nextInt(4) != 0) return;
        BlockState under = this.level().getBlockState(this.blockPosition().below());
        BlockState at = this.level().getBlockState(this.blockPosition());
        if (!under.is(BlockTags.DIRT) && !under.is(BlockTags.LEAVES) && !at.is(BlockTags.REPLACEABLE_BY_TREES)) return;
        this.forageCooldown = 120 + this.random.nextInt(160);
        this.getNavigation().stop();
        if (this.random.nextInt(3) == 0) {
            this.playAction(IndominusAction.SCRATCH);                    // turning over the litter
            this.forageChew = 0;
            return;
        }
        float yaw = (this.yBodyRot + (this.random.nextFloat() - 0.5F) * 60.0F) * Mth.DEG_TO_RAD;
        this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(yaw) * 0.12D, 0.22D, Mth.cos(yaw) * 0.12D));
        this.hasImpulse = true;
        this.playAction(IndominusAction.BITE);
        this.forageChew = 10;
        ModLog.debug("{} snaps at an insect", ModLog.who(this));
    }

    // =========================================================================== the kill-skulker

    public boolean isWaitingAtKill() {
        return this.waitKill != null && this.waitTicks > 0;
    }

    /**
     * Every second: a big predator's kill near by and it is hungry - it skulks round to the far side of it and waits at
     * the edge, watching; once the big one has moved off it darts in to feed (IndominusEatGoal).
     */
    private void tickSkulk() {
        if (this.skulkCooldown > 0) this.skulkCooldown--;
        if (this.isWaitingAtKill()) {
            this.tickWait();
            return;
        }
        if (!IndominusConfig.coelScavenging() || this.skulkCooldown > 0 || this.isBaby() || this.getKillSpot() != null
                || !(this.wantsFood() || this.needsHealing()) || this.getTarget() != null || this.isFleeing() || this.isSleeping()) return;
        this.skulkCooldown = 100;
        IndominusRex best = null;
        double bestD = Double.MAX_VALUE;
        for (IndominusRex rex : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(KILL_SEARCH, 10.0D, KILL_SEARCH),
                r -> !(r instanceof Coelurus) && !(r instanceof SmallPetDinosaur) && r.getKillSpot() != null && dwarfsMe(r))) {
            double d = this.position().distanceToSqr(rex.getKillSpot());
            if (d < bestD) {
                bestD = d;
                best = rex;
            }
        }
        if (best == null) return;
        Vec3 kill = best.getKillSpot();
        if (best.position().distanceToSqr(kill) > 7.0D * 7.0D) {          // the big one has already left it
            ModLog.info("{} darts in to scavenge {}'s kill", ModLog.who(this), ModLog.who(best));
            this.scavengeAt(kill);
            return;
        }
        ModLog.info("{} skulks round {}'s kill and waits", ModLog.who(this), ModLog.who(best));
        this.waitingOn = best;
        this.waitKill = kill;
        this.waitTicks = 1800;
    }

    private void tickWait() {
        IndominusRex rex = this.waitingOn;
        Vec3 kill = this.waitKill;
        if (--this.waitTicks <= 0 || rex == null || kill == null || !(this.wantsFood() || this.needsHealing())) {
            this.endWait();
            return;
        }
        if (!rex.isAlive() || rex.level() != this.level() || rex.position().distanceToSqr(kill) > 7.0D * 7.0D) {
            ModLog.info("{} darts in to the kill ({} has gone)", ModLog.who(this), ModLog.who(rex));
            this.endWait();
            this.scavengeAt(kill);
            this.skulkCooldown = 300;
            return;
        }
        // the edge: on the far side of the kill from the big one, just out of reach; watching it
        Vec3 away = kill.subtract(rex.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        double keep = KILL_WAIT + rex.getBbWidth();
        Vec3 spot = kill.add(away.scale(keep));
        if (this.position().distanceToSqr(spot) > 3.0D * 3.0D) {
            if (this.waitTicks % 20 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
        } else {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(rex, 30.0F, 30.0F);
            if (this.waitTicks % 90 == 0 && !this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.LOOK_AROUND);
        }
        // the big one turns on it: off it goes
        if (rex.getTarget() == this || this.distanceTo(rex) < TOO_CLOSE * 0.6D + rex.getBbWidth() * 0.5D) this.fleeFrom(rex, 120);
    }

    private void endWait() {
        this.waitingOn = null;
        this.waitKill = null;
        this.waitTicks = 0;
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endWait();
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity la && la != this && this.isBigThreat(la)) {
            // cornered and already hurt it bites back; otherwise it runs, darting
            boolean cornered = this.getHealth() < this.getMaxHealth() * 0.35F && this.distanceTo(la) < 2.0D && this.random.nextInt(3) == 0;
            boolean mayFight = la instanceof Player p ? this.canHuntPlayer(p) : la instanceof IndominusRex r && !dwarfsMe(r);
            if (!cornered && !mayFight) {
                if (this.getTarget() == la) this.setTarget(null);
                this.fleeFrom(la, 160);
            }
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.snatchCooldown > 0) this.snatchCooldown--;
        this.tickWary();
        this.tickDart();
        this.tickForage();
        this.tickSkulk();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.coelAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.coelAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.coelNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.coelMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.coelAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.coelArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Coelurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Coelurus;               // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Coelurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.COELURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Coelurus baby = ModEntities.COELURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Coelurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkCoelurusSpawnRules(EntityType<Coelurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CoelSkulkCooldown", this.skulkCooldown);
        tag.putInt("CoelForageCooldown", this.forageCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.skulkCooldown = tag.getInt("CoelSkulkCooldown");
        this.forageCooldown = tag.getInt("CoelForageCooldown");
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/coelurus)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.COEL_CHIRP.get() : ModSounds.COEL_CALL.get();
            case BITE, CLAW_SWIPE, TAIL_WHIP, POUNCE, GRAB -> ModSounds.COEL_ATTACK.get();
            case HEADBUTT, HISS, SNARL, FRILL_DISPLAY -> ModSounds.COEL_THREAT.get();
            case STARTLE -> ModSounds.COEL_ALARM.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> this.isBaby() ? ModSounds.COEL_CHIRP.get() : ModSounds.COEL_CALL.get();
            case RUMBLE, YAWN -> ModSounds.COEL_AMBIENT.get();
            case STOMP, STAGGER -> ModSounds.COEL_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.4F;
            case HISS, SNARL, HEADBUTT, FRILL_DISPLAY, STARTLE -> 1.0F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isDarting()) return this.random.nextInt(3) == 0 ? ModSounds.COEL_ALARM.get() : null;
        if (this.isWaitingAtKill()) return null;                              // silent at the edge of a kill
        SoundEvent base = super.getAmbientSound();                           // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.COEL_CHIRP.get();
        return this.random.nextInt(5) == 0 ? ModSounds.COEL_CALL.get() : ModSounds.COEL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.COEL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.COEL_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 0.9F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.4F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.COEL_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.COEL_STEP_RUN.get() : ModSounds.COEL_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.25F * speed + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected float footstepVolume() {
        return 0.16F;
    }
}
