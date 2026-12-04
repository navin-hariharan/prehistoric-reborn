package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.GallimimusPaceGoal;
import com.prehistoricreborn.entity.ai.GallimimusSnapGoal;
import com.prehistoricreborn.entity.ai.GallimimusStampedeGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreFleeGoal;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Gallimimus bullatus, the "chicken mimic" of the Late Cretaceous Nemegt Formation (Mongolia): the biggest of the
 * ostrich dinosaurs, about 6 m long and 1.9 m at the hip, with a small toothless beak, big eyes on the sides of its
 * head and very long legs. Built on the shared herbivore brain ({@link HerbivoreDinosaur}: herds, keeping watch,
 * imprinting chicks...) - a timid {@link #smallSpecies() small species} that runs from every predator - on the shared
 * biped rig (its own model, like the Compsognathus). Its own:
 * <ul>
 *   <li><b>The flock that turns together</b> (Jurassic Park: "They're flocking this way!" - "uniform direction
 *       changes, just like a flock of birds evading a predator"): the one that spots a hunter honks the alarm and the
 *       whole flock bolts; it runs the way its leader runs, and every second or two the leader wheels and the whole
 *       flock swerves with it ({@link GallimimusStampedeGoal}).</li>
 *   <li><b>The stampede</b>: anything standing in its way is bowled over (knocked aside, hurt a little, winded);
 *       the flock <b>leaps</b> fallen logs, fences and walls up to two blocks high - hide behind a log, as Grant did.
 *       Explosions, a predator's roar, fire and lava (Fallen Kingdom's eruption) set the flock running too.</li>
 *   <li><b>The fastest runner</b> in the mod: well over a sprinting player's speed, a nimble turner.</li>
 *   <li><b>Prey</b> (Jurassic Park's T. rex): every big hunter takes Gallimimus when it is hungry; a big predator's
 *       bite snatches one up and shakes it, and the rest of the flock stampedes.</li>
 *   <li><b>Running with you</b> (Jurassic World's Gyrosphere valley and its Gallimimus herds): ride a horse, a
 *       minecart or a boat past a flock, or sprint, and it races alongside you for a while ({@link GallimimusPaceGoal}).</li>
 *   <li><b>An omnivore</b> (palaeontology: the beak, perhaps a filter-feeder's or a bird's): it grazes and browses
 *       low leaves, eats seeds, berries, crops and eggs lying about, and snaps up "insects" (silverfish, endermites)
 *       ({@link GallimimusSnapGoal}). It never hunts anything bigger and is no danger to players.</li>
 *   <li><b>A kick</b>: cornered or hit at close range, it lashes out with a long leg - then runs.</li>
 *   <li>Not tameable; a chick imprints on whoever hatches or feeds it (the herbivores' imprinting).</li>
 *   <li>Four skins: Nublar (the films), Nemegt and Ostrich (feathered, like the real animal) and Gobi.</li>
 * </ul>
 */
public class Gallimimus extends HerbivoreDinosaur {

    /** Renderer scale: hips ~1.7 blocks up, the head ~3.3 blocks up, ~6.7 blocks from beak to tail tip. */
    public static final float GALLI_MODEL_SCALE = 0.6F;
    /** The colour schemes, by variant id (textures/entity/gallimimus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"nublar", "nemegt", "ostrich", "gobi"};
    private static final boolean[] FEATHERED = {false, true, true, false};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/gallimimus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/gallimimus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this skin wear the feather coat (the model's feather tufts)? */
    public static boolean feathered(int variant) {
        return FEATHERED[Mth.clamp(variant, 0, FEATHERED.length - 1)];
    }

    // ---- the stampede
    /** Panic without a hunter to run from (an explosion, a roar, fire): the place it runs from, and for how long. */
    @Nullable
    private Vec3 panicFrom;
    private int panicTicks;
    /** The way it runs (the leader's is the flock's); re-chosen every second or two - the flock wheels with it. */
    @Nullable
    private Vec3 heading;
    private int headingTimer;
    private int veerSign = 1;
    private int leapCooldown;
    private int fireCheck;
    /** Running flat out right now (the stampede or racing a rider): it bowls things over and leaps obstacles. */
    private boolean running;
    private final Map<UUID, Long> trampled = new HashMap<>();
    // ---- the kick
    private int kickCooldown;
    @Nullable
    private LivingEntity kickTarget;

    public Gallimimus(EntityType<? extends Gallimimus> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        // the small head high on the long neck, the slender tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.6F, 4.7F);
        this.placePart("neck", 3.7F, 3.6F);
        this.placePart("tail_base", -1.8F, 2.4F);
        this.placePart("tail_mid", -4.0F, 2.3F);
        this.placePart("tail_tip", -6.3F, 2.2F);
    }

    public static AttributeSupplier.Builder createGallimimusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)          // the fastest runner (see IndominusRex SPEED_*)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // the flock's stampede replaces the herbivores' plain flight
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreFleeGoal);
        this.goalSelector.addGoal(2, new GallimimusStampedeGoal(this));
        this.goalSelector.addGoal(5, new GallimimusPaceGoal(this));
        this.goalSelector.addGoal(7, new GallimimusSnapGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Gallimimus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isStampeding()) return name + " (stampeding)";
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
        return GALLI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Light and long-legged: it wheels and jinks far better than a big theropod (IndominusMoveControl). */
    public float turnAgility() {
        return this.isBaby() ? 1.0F : 2.0F;
    }

    /** Weak, grasping hands: it never claws. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== the herbivore hooks

    /** A timid ostrich-dinosaur: it runs from every predator and is food for the big ones. */
    @Override
    public boolean smallSpecies() {
        return true;
    }

    @Override
    public boolean fleesFromPredators() {
        return true;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** Big flocks (Jurassic Park's valley; the Sinornithomimus bonebed of a whole herd). */
    @Override
    public int maxHerdSize() {
        return 16;
    }

    @Override
    public double herdRadius() {
        return 12.0D;
    }

    /** Big eyes on the sides of its head: it sees a hunter coming from far off. */
    @Override
    public double watchRange() {
        return 32.0D;
    }

    /** An omnivore: plant food, seeds, berries - and eggs and bugs. (Also what it breeds on.) */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS) || stack.is(Items.TORCHFLOWER_SEEDS) || stack.is(Items.GLOW_BERRIES)
                || stack.is(Items.EGG) || stack.is(Items.SPIDER_EYE) || stack.is(Items.POTATO);
    }

    // =========================================================================== the stampede

    /** Running for its life: from a hunter it saw (or was warned of), or in a panic (an explosion, fire, a roar). */
    public boolean isStampeding() {
        return this.isFleeing() || this.panicTicks > 0;
    }

    /** Where the danger is: the hunter, or what set off the panic. */
    @Nullable
    public Vec3 threatPos() {
        LivingEntity p = this.getRunningFrom();
        if (p != null && this.isFleeing()) return p.position();
        return this.panicTicks > 0 ? this.panicFrom : null;
    }

    /** A frightening sound (SoundFrightGoal): the flock stampedes from it - the one that heard it sets the flock off. */
    @Override
    public boolean startSoundFlight(Vec3 from, int ticks, boolean first) {
        if (!IndominusConfig.galliStampede()) return false;
        if (first) this.panic(from, ticks);
        else if (this.panicTicks < ticks / 2) this.startPanic(from, ticks);
        return true;
    }

    /** Stampeding (from a hunter or a panic): the flight from a sound waits (and then it turns and watches). */
    @Override
    public boolean busyFleeing() {
        return this.isStampeding();
    }

    /** Its alarm at a frightening sound: the flock call. */
    @Override
    public void soundAlarmCall() {
        if (!this.isActionLocked()) this.playAction(IndominusAction.ALERT_SNAP);
    }

    /** Bolts from a place (no hunter), and sets the flock about it bolting too. */
    public void panic(Vec3 from, int ticks) {
        if (this.level().isClientSide() || !IndominusConfig.galliStampede()) return;
        this.startPanic(from, ticks);
        for (Gallimimus g : this.level().getEntitiesOfClass(Gallimimus.class, this.getBoundingBox().inflate(24.0D),
                g -> g != this && g.isAlive())) {
            if (g.panicTicks < ticks / 2) g.startPanic(from, ticks);
        }
    }

    private void startPanic(Vec3 from, int ticks) {
        if (this.panicTicks <= 0) ModLog.info("{} PANICS - the flock bolts", ModLog.who(this));
        this.panicFrom = from;
        this.panicTicks = Math.max(this.panicTicks, ticks);
        if (this.isSleeping()) this.wakeUp();
        this.setTarget(null);
    }

    /** The way the flock runs: its leader's heading if the leader is running too, else its own. */
    @Nullable
    public Vec3 flockHeading() {
        if (this.getHerdLeader() instanceof Gallimimus lead && lead.isStampeding() && lead.heading != null
                && lead.distanceToSqr(this) < 32.0D * 32.0D) {
            return lead.heading;
        }
        return this.heading;
    }

    /** A fixed place in the flock's spread (blocks to the side of the line it runs), so the flock runs wide. */
    public double flockOffset() {
        return ((Math.abs(this.getUUID().getLeastSignificantBits()) % 7L) - 3L) * 1.7D;
    }

    /** Server: picks a new heading every second or two - away from the danger, swerving left and right in turn. */
    private void steerFlock() {
        if (!this.isStampeding()) {
            this.heading = null;
            this.headingTimer = 0;
            return;
        }
        Vec3 threat = this.threatPos();
        boolean blocked = this.horizontalCollision && !this.onGround() || this.isInWater();
        if (this.heading != null && --this.headingTimer > 0 && !blocked) return;
        Vec3 away = threat == null ? Vec3.directionFromRotation(0.0F, this.getYRot())
                : new Vec3(this.getX() - threat.x, 0.0D, this.getZ() - threat.z);
        away = away.horizontalDistanceSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : away.normalize();
        float veer;
        if (this.heading == null) {
            veer = (this.random.nextFloat() - 0.5F) * 30.0F;
        } else {
            this.veerSign = -this.veerSign;                            // the flock wheels one way, then the other
            veer = this.veerSign * this.veerDegrees();
            if (blocked) veer = this.veerSign * 80.0F;
        }
        this.heading = away.yRot(veer * Mth.DEG_TO_RAD).normalize();
        this.headingTimer = this.headingTicks();
        if (this.getHerdLeader() == null && this.random.nextInt(3) == 0 && !this.isActionLocked()) this.playAction(IndominusAction.CHIRP);
        if (this.heading != null && veer != 0.0F) this.onSwerve(veer);
    }

    /** How long the flock holds a heading before it wheels again (ticks; a smaller, nimbler runner jinks sooner). */
    protected int headingTicks() {
        return 25 + this.random.nextInt(25);
    }

    /** How hard it swerves when the flock wheels (degrees off the line straight away from the danger). */
    protected float veerDegrees() {
        return 20.0F + this.random.nextFloat() * 30.0F;
    }

    /** It has just swerved onto a new heading (veer: degrees, + = one way, - = the other): a hook for its kin. */
    protected void onSwerve(float veer) {
    }

    /** The heading it runs now (null when it is not stampeding): for its kin's own escape tricks. */
    @Nullable
    protected Vec3 currentHeading() {
        return this.heading;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    /** Flat out: bowls over whatever stands in its way, leaps what it can clear. */
    private void tickRun() {
        if (!this.running || this.isBaby()) return;
        Vec3 v = this.getDeltaMovement();
        double speed = v.horizontalDistance();
        if (this.leapCooldown > 0) this.leapCooldown--;
        // ---- the leap (Grant's log): clears up to two blocks
        if (this.horizontalCollision && this.onGround() && this.leapCooldown <= 0) {
            Vec3 dir = speed > 1.0E-3D ? new Vec3(v.x, 0.0D, v.z).normalize() : Vec3.directionFromRotation(0.0F, this.getYRot());
            int h = this.obstacleHeight(dir);
            if (h >= 1 && h <= 2) {
                this.leapCooldown = 15;
                this.setDeltaMovement(dir.x * 0.5D, h == 2 ? 0.72D : 0.55D, dir.z * 0.5D);
                this.hasImpulse = true;
                ModLog.debug("{} LEAPS a {}-block obstacle", ModLog.who(this), h);
            }
        }
        // ---- the trample: what stands in front of a running Gallimimus is bowled over
        if (speed < 0.25D || !IndominusConfig.galliTrample()) return;
        long now = this.level().getGameTime();
        if (now % 40 == 0) this.trampled.values().removeIf(t -> t < now);
        Vec3 dir = new Vec3(v.x, 0.0D, v.z).normalize();
        double myArea = this.getBbWidth() * this.getBbHeight();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().move(dir.scale(0.6D)).inflate(0.3D, 0.0D, 0.3D),
                e -> e != this && e.isAlive() && !(e instanceof Gallimimus) && !e.isPassengerOfSameVehicle(this))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (e.getBbWidth() * e.getBbHeight() > myArea * 1.5D) continue;     // (it can't bowl over a T. rex)
            if (e.getVehicle() != null) continue;                                 // (riders it runs beside, not into)
            Long until = this.trampled.get(e.getUUID());
            if (until != null && until > now) continue;
            this.trampled.put(e.getUUID(), now + 30L);
            Vec3 to = e.position().subtract(this.position());
            double side = Math.signum(dir.x * to.z - dir.z * to.x);
            if (side == 0.0D) side = this.random.nextBoolean() ? 1.0D : -1.0D;
            Vec3 shove = dir.scale(0.5D).add(new Vec3(-dir.z, 0.0D, dir.x).scale(side * 0.6D));
            if (e.hurt(this.damageSources().mobAttack(this), (float) IndominusConfig.galliTrampleDamage())) {
                e.push(shove.x, 0.35D, shove.z);
                e.hurtMarked = true;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
                ModLog.debug("{} bowls over {}", ModLog.who(this), ModLog.who(e));
            }
        }
    }

    /** How high the wall in front of it is (0 = none, 3 = too high to leap). */
    private int obstacleHeight(Vec3 dir) {
        BlockPos base = BlockPos.containing(this.getX() + dir.x * (this.getBbWidth() * 0.5D + 0.6D), this.getY() + 0.1D,
                this.getZ() + dir.z * (this.getBbWidth() * 0.5D + 0.6D));
        int h = 0;
        while (h < 3 && this.blocks(base.above(h))) h++;
        if (h == 0 || h >= 3) return h;
        for (int k = 0; k < 3; k++) {                                       // room to land on top of it
            if (this.blocks(base.above(h + k)) || this.blocks(this.blockPosition().above(h + k + 1))) return 3;
        }
        return h;
    }

    private boolean blocks(BlockPos pos) {
        BlockState s = this.level().getBlockState(pos);
        return !s.getCollisionShape(this.level(), pos).isEmpty() || s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS);
    }

    /** Fire and lava close by (Fallen Kingdom's eruption): the flock flees it. */
    private void checkFire() {
        if (--this.fireCheck > 0) return;
        this.fireCheck = 20;
        if (this.isOnFire()) {
            this.panic(this.position().subtract(Vec3.directionFromRotation(0.0F, this.getYRot())), 120);
            return;
        }
        BlockPos me = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(me.offset(-4, -1, -4), me.offset(4, 2, 4))) {
            BlockState s = this.level().getBlockState(pos);
            if (s.is(BlockTags.FIRE) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK) && pos.getY() >= me.getY() - 1) {
                this.panic(Vec3.atCenterOf(pos), 120);
                return;
            }
        }
    }

    // =========================================================================== reactions

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide()) return result;
        Entity src = source.getEntity();
        // snatched from the flock (Jurassic Park): a big hunter's bite lifts it and shakes it
        if (src instanceof IndominusRex hunter && !hunter.isHerbivore() && dwarfs(hunter, this)
                && (this.isDeadOrDying() || this.getHealth() < this.getMaxHealth() * 0.5F)) {
            ModLog.info("{} is SNATCHED by {}", ModLog.who(this), ModLog.who(hunter));
            if (!hunter.isActionLocked()) hunter.playAction(IndominusAction.SHAKE);
            this.push(0.0D, 0.45D, 0.0D);
            this.hurtMarked = true;
            this.panic(hunter.position(), 160);
        } else if (src == null && this.isAlive()) {
            this.panic(this.position().subtract(Vec3.directionFromRotation(0.0F, this.getYRot())), 100);   // a fall, a blast...
        }
        // the kick: hit up close, it lashes out with a long leg before it runs
        if (this.isAlive() && !this.isBaby() && src instanceof LivingEntity attacker && attacker != this && this.kickCooldown <= 0
                && this.distanceToSqr(attacker) < 3.5D * 3.5D && this.random.nextFloat() < 0.5F && !this.isActionLocked()) {
            this.kickCooldown = 60 + this.random.nextInt(40);
            this.kickTarget = attacker;
            this.turnBodyToward(attacker.getX(), attacker.getZ(), 60.0F);
            this.startAttack(IndominusAction.STOMP, attacker);
        }
        return result;
    }

    /** The kick (the STOMP animation): one long leg lashes forward - knocked back hard, winded. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.STOMP) {
            LivingEntity t = this.kickTarget != null ? this.kickTarget : target;
            this.kickTarget = null;
            if (t != null && t.isAlive() && !this.isDeadOrDying() && this.distanceTo(t) < 2.5D + t.getBbWidth() * 0.5D) {
                ModLog.info("{} KICKS {}", ModLog.who(this), ModLog.who(t));
                this.hurtOne(t, 1.0F, 1.6F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A blast, a lit fuse or a big predator's roar sets the whole flock running. */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide()) return;
        boolean roar = kind == SoundKind.DINOSAUR && source instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby()
                && volume >= 2.5F && this.distanceToSqr(pos) < 40.0D * 40.0D;
        if (kind == SoundKind.EXPLOSION || kind == SoundKind.FUSE && this.distanceToSqr(pos) < 16.0D * 16.0D || roar) {
            this.panic(pos, kind == SoundKind.EXPLOSION ? 160 : 100);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.panicTicks > 0 && --this.panicTicks <= 0) this.panicFrom = null;
        if (this.kickCooldown > 0) this.kickCooldown--;
        this.steerFlock();
        if (IndominusConfig.galliStampede()) this.checkFire();
        this.tickRun();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.galliNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.galliMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.galliAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.galliArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;                                          // any adult of the flock
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Gallimimus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Gallimimus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Gallimimus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.GALLIMIMUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Gallimimus baby = ModEntities.GALLIMIMUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Gallimimus g && this.random.nextBoolean() ? g.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkGallimimusSpawnRules(EntityType<Gallimimus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Gallimimus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP -> this.isBaby() ? ModSounds.GALLI_CHICK.get() : ModSounds.GALLI_CALL.get();
            case CHIRP -> this.isBaby() ? ModSounds.GALLI_CHICK.get() : ModSounds.GALLI_CALL.get();
            case BITE, HEADBUTT, STOMP, CLAW_SWIPE, TAIL_WHIP -> ModSounds.GALLI_ATTACK.get();
            case STAGGER -> ModSounds.GALLI_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.GALLI_CHICK.get() : ModSounds.GALLI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR, CHIRP -> 2.0F;
            case HISS, SNARL, STARTLE -> 1.2F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.GALLI_CHICK.get() : ModSounds.GALLI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GALLI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GALLI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.2F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.GALLI_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.GALLI_STEP_RUN.get() : ModSounds.GALLI_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.35F;
    }
}
