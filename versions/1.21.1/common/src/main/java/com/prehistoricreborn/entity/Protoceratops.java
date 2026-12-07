package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.ProtoceratopsGoals;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Protoceratops andrewsi - the small, sheep-sized ceratopsian of the Late Cretaceous Gobi (the Djadokhta Formation:
 * the Flaming Cliffs of Bayanzag and Tugrikin Shireh, ~75 million years ago): about 2 m long, ~80 kg, a big head with a
 * hooked parrot beak, cheek flares and a broad frill - bigger and more upright in males (a display) - and a deep tail.
 * One of the best known dinosaurs (hundreds of skeletons, hatchlings to old adults), and the half of the
 * <i>Fighting Dinosaurs</i> fossil: a Protoceratops with a Velociraptor's arm clamped in its beak, the raptor's sickle
 * claw in its throat, buried together by a collapsing dune. It is not in the films; this one is modelled on the fossils.
 * Built on the shared small-pet code ({@link SmallPetDinosaur}) - see the note on the quadruped model below.
 * <ul>
 *   <li><b>The beak lock</b> (the Fighting Dinosaurs): a Velociraptor (or Microraptor) that fights it gets its arm
 *       caught in that beak - it clamps on and holds, the raptor pinned and slowed, bitten again every second, until it
 *       tears free with a broken bone and backs off. Its bite is strong (x1.75 against raptors).</li>
 *   <li><b>Fierce against raptors</b>: it does not run from them (it runs from the big predators). Raptors that come for
 *       it, its colony, its young or its owner get the frill display - and they back off, or it charges.</li>
 *   <li><b>Nesting colonies</b>: wild ones keep together in a loose colony; a pair buries its clutch of soft eggs in a
 *       mound of sand (they hatch faster in sand); the colony's adults defend the young.</li>
 *   <li><b>The frill display</b>: squaring up to something, it lowers its head and turns the frill to face it; a male's
 *       frill is bigger (Jade shows the sex).</li>
 *   <li><b>Tough desert plants</b>: it crops dead bushes, cactus tops, grass, ferns, berry bushes and ripe crops; it
 *       takes dead bushes, cactus and beetroot from your hand.</li>
 *   <li><b>As a pet</b> (tame it with dead bushes, cactus or beetroot, about 1 in 3): a sturdy little GUARD - it squares
 *       up to monsters and raptors coming for its owner and charges them; a DIGGER - following its owner over sand,
 *       red sand or gravel, it now and then digs with its shovel-clawed hands and brings up what it found (bones,
 *       flint, gold nuggets, now and then a gem, an old pot sherd or a buried "griffin's" treasure); and an EXCAVATOR -
 *       it digs out suspicious sand and gravel near its owner as a brush would and brings the find over.</li>
 * </ul>
 * Four colour schemes: Flaming Cliffs (red ochre, the frill with pale eye-spots), Gobi (pale dune sand), Tugrik (dusky
 * grey-brown, a crimson-flushed frill) and Saxaul (olive-khaki); a hatchling takes a parent's.
 * <p>
 * <b>The quadruped model</b>: the pet framework does not assume a biped - it only drives the shared IndominusAnimState
 * (gait, states, one-shot actions, {@link #isFrillFlared}, {@link #isCharging}) which the QUADRUPED rig's template
 * (QuadrupedModel.java.tpl, the Triceratops' rig) animates like any other quadruped. Its pet-only extras: the
 * bird-like head cocking ({@link #peeringAt}) is a biped-rig layer the quadruped template ignores; the renderer
 * (ProtoceratopsRenderer.Posed) adds the male / female frill size and the clamped, shaking beak of the beak lock.
 */
public class Protoceratops extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.6 blocks up, ~2 blocks from beak to tail tip - the real animal (sheep-sized). */
    public static final float PROTO_MODEL_SCALE = 0.27F;
    /** The colour schemes, by variant id (textures/entity/protoceratops/<name>.png). */
    public static final String[] VARIANT_NAMES = {"flaming_cliffs", "gobi", "tugrik", "saxaul"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/protoceratops/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/protoceratops/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: tough, dry desert plants. Dead bushes, cactus and beetroot are its favourites (tame it best,
     * 1 in 3, and get a tamed pair breeding); grass, ferns, berries, wheat and carrots less often; fruit rarely; seeds
     * are a snack that never wins it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.DEAD_BUSH, Items.CACTUS, Items.BEETROOT)
            .food(0.15F, 2.5F, Items.SHORT_GRASS, Items.FERN, Items.SWEET_BERRIES, Items.WHEAT, Items.CARROT)
            .food(0.06F, 2.0F, Items.APPLE, Items.MELON_SLICE, Items.POTATO)
            .treat(1.0F, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS)
            .build();

    /** Synced pet flags: the frill display; digging; a raptor locked in its beak. */
    private static final int FLAG_DISPLAY = FLAG_SPECIES_1;
    private static final int FLAG_DIGGING = FLAG_SPECIES_2;
    private static final int FLAG_LOCKED = FLAG_SPECIES_3;
    /** Its sex (synced: the renderer draws a male's frill bigger). */
    private static final EntityDataAccessor<Boolean> DATA_FEMALE = SynchedEntityData.defineId(Protoceratops.class, EntityDataSerializers.BOOLEAN);

    /** How long the beak lock holds (ticks), and how often it bites again while it holds. */
    private static final int LOCK_TICKS = 100, LOCK_BITE_EVERY = 20;
    /** How far it watches for raptors coming for it, its colony, its young or its owner. */
    private static final double RAPTOR_WATCH = 14.0D;

    // ---- the display, the beak lock, the guard
    private int displayTicks;
    private int displayCooldown = 40;
    @Nullable
    private LivingEntity locked;
    private int lockTicks;
    private int lockCooldown;
    private int raptorsRepelled;
    private int guardCooldown = 20;
    private int alarmCooldown = 40;
    private int callCooldown;
    // ---- digging
    private int digCooldown = 1200;
    private int excavateCooldown = 200;
    /** Items it dug up (or brushed out) that it should bring to its owner. */
    private final List<UUID> finds = new ArrayList<>();

    public Protoceratops(EntityType<? extends Protoceratops> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        // the big head and frill, the short neck, the deep tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.75F, 2.7F);
        this.placePart("neck", 2.1F, 2.55F);
        this.placePart("tail_base", -1.65F, 2.85F);
        this.placePart("tail_mid", -2.7F, 2.4F);
        this.placePart("tail_tip", -4.1F, 1.95F);
        if (!level.isClientSide()) this.entityData.set(DATA_FEMALE, this.random.nextBoolean());
    }

    public static AttributeSupplier.Builder createProtoceratopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FEMALE, false);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.addPetGoals();                                                      // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new ProtoceratopsGoals.Dig(this));          // digging up finds in sand and gravel (tamed)
        this.goalSelector.addGoal(3, new ProtoceratopsGoals.Excavate(this));     // digging out suspicious sand / gravel (tamed)
        this.goalSelector.addGoal(5, new ProtoceratopsGoals.Graze(this));        // cropping tough desert plants
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 12.0D, 1));          // bringing its finds to its owner
        this.goalSelector.addGoal(9, new PetPackGoal(this, 12.0D));              // the wild colony keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Protoceratops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)] + (this.isFemale() ? " female" : " male");
        if (this.isBeakLocked()) return name + " (beak locked on a raptor)";
        if (this.isDigging()) return name + " (digging)";
        return this.isTame() ? name + " (tamed)" : name;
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
    public boolean ownSexSystem() {
        return true;
    }

    @Override
    public boolean isFemale() {
        return this.entityData.get(DATA_FEMALE);
    }

    @Override
    public void setSexFromGenes(boolean male) {
        this.entityData.set(DATA_FEMALE, !male);
    }

    @Override
    public float modelScale() {
        return PROTO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** A plant-eater: never a predator's rival, only ever its quarry (see {@link #isQuarryFor}). */
    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** Its hatchlings are prey to any predator; an adult only to one far bigger than it - never to a raptor. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isBaby()) return !predator.isHerbivore() && !(predator instanceof Protoceratops) && dwarfs(predator, this);
        if (isRaptor(predator) && this.fightsRaptors()) return false;
        return super.isQuarryFor(predator);
    }

    @Override
    public float turnAgility() {
        return 1.6F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    // =========================================================================== raptors

    /** Does it stand up to raptors (the Fighting Dinosaurs)? A smaller cousin built on it runs from them instead. */
    protected boolean fightsRaptors() {
        return true;
    }

    /** A raptor: what it fears least and fights hardest (the Fighting Dinosaurs). */
    public static boolean isRaptor(@Nullable Entity e) {
        return e instanceof Velociraptor || e instanceof Microraptor;
    }

    /** A raptor that is no friend of it or its owner (a raptor imprinted on its owner is left alone). */
    private boolean hostileRaptor(Entity e) {
        if (!isRaptor(e) || !e.isAlive() || this.isFriend(e) || this.trusts(e)) return false;
        return !(e instanceof Velociraptor v && this.isTame() && v.isTrainer(this.getOwner()));
    }

    /** Raptors and big predators that hunt it make the others run - not this one: it stands and fights a raptor. */
    @Override
    public void flee(Entity from, int ticks) {
        if (this.fightsRaptors() && this.hostileRaptor(from) && !this.isBaby() && this.getHealth() > this.getMaxHealth() * 0.25F && from instanceof LivingEntity raptor) {
            this.provoke(raptor);
            return;
        }
        super.flee(from, ticks);
    }

    /** What it goes for on sight: a raptor coming for it, its colony, its young (or, tamed, its owner). */
    @Override
    protected boolean extraHuntable(LivingEntity e) {
        if (!this.fightsRaptors() || !this.hostileRaptor(e) || this.isBaby() || !(e instanceof Mob raptor)) return false;
        LivingEntity t = raptor.getTarget();
        return t == this || t instanceof Protoceratops p && this.sameSide(p) || this.isTame() && this.isOwnedBy(t);
    }

    /** It hunts nothing. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    public int getRaptorsRepelled() {
        return this.raptorsRepelled;
    }

    /**
     * Every second: raptors coming for it, a colony-mate, a hatchling of its colony or its owner get the frill display -
     * and then they back off, or it goes for them. A big predator close by: the alarm, and it runs.
     */
    private void watchForTrouble() {
        if (this.isBaby() || this.isSleeping() || this.isSitting()) return;
        LivingEntity owner = this.isTame() ? this.getOwner() : null;
        if (this.guardCooldown <= 0 && this.fightsRaptors()) {
            for (Mob raptor : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(RAPTOR_WATCH, 4.0D, RAPTOR_WATCH),
                    m -> this.hostileRaptor(m) && m.getTarget() != null)) {
                LivingEntity t = raptor.getTarget();
                boolean threat = t == this || t instanceof Protoceratops p && this.sameSide(p) || owner != null && t == owner;
                if (!threat || !this.clearSight(raptor)) continue;
                this.guardCooldown = 100;
                this.turnBodyToward(raptor.getX(), raptor.getZ(), 60.0F);
                this.getLookControl().setLookAt(raptor, 30.0F, 30.0F);
                this.frillDisplay();
                // most back off from a squared-up Protoceratops; the rest get charged
                if (this.random.nextFloat() < 0.6F && !(raptor.getTarget() == this && raptor.getLastHurtByMob() == this)) {
                    this.repel(raptor, "backs off from the frill display");
                } else {
                    if (owner != null) this.defend(raptor);
                    else this.provoke(raptor);
                }
                return;
            }
        }
        if (this.alarmCooldown > 0 || this.tickCount % 20 != 0) return;
        IndominusRex big = this.bigPredatorInSight(14.0D);
        if (big == null || isRaptor(big) && this.fightsRaptors() || big instanceof Protoceratops || big.isHerbivore()) return;
        if (big.getTarget() != this && this.distanceToSqr(big) > 9.0D * 9.0D) return;
        this.alarmCooldown = 240;
        this.call(true);
        if (!this.isTame()) this.flee(big, 140);
        for (Protoceratops mate : this.packmates(Protoceratops.class, 20.0D)) {
            if (!mate.isTame()) mate.flee(big, 140);
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
        }
    }

    /** A raptor gives up on it (and whoever it was after) and keeps away for a while. */
    private void repel(Mob raptor, String why) {
        this.raptorsRepelled++;
        raptor.setTarget(null);
        if (raptor instanceof IndominusRex r) r.fleeFrom(this, 160);
        raptor.getNavigation().stop();
        ModLog.info("{} {} ({})", ModLog.who(raptor), why, ModLog.who(this));
        if (this.isTame() && this.getOwner() instanceof Player p && this.distanceToSqr(p) < 32.0D * 32.0D) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.protoceratops.repelled", this.getDisplayName(),
                    raptor.getDisplayName()), true);
        }
    }

    // =========================================================================== the frill display

    @Override
    public boolean isFrillFlared() {
        return this.petFlag(FLAG_DISPLAY);
    }

    /** Head lowered, frill turned to face it, beak open: a hiss. */
    public void frillDisplay() {
        if (this.displayCooldown > 0 || this.isActionLocked() || this.isBaby()) return;
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 10;
        this.displayCooldown = 80 + this.random.nextInt(60);
        this.setPetFlag(FLAG_DISPLAY, true);
        this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.isBeakLocked()) return true;                                        // busy holding on
        // squaring up: now and then the frill display before it charges in
        if (sees && !this.trusts(target) && this.displayCooldown <= 0 && !this.isActionLocked() && !this.isBaby() && dist > 2.5D && dist < 8.0D
                && this.random.nextInt(4) == 0) {
            this.getNavigation().stop();
            this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
            this.frillDisplay();
            return true;
        }
        return false;
    }

    // =========================================================================== the beak lock (the Fighting Dinosaurs)

    public boolean isBeakLocked() {
        return this.petFlag(FLAG_LOCKED);
    }

    private void startLock(LivingEntity raptor) {
        ModLog.info("{} CLAMPS its beak on {} - the Fighting Dinosaurs", ModLog.who(this), ModLog.who(raptor));
        this.locked = raptor;
        this.lockTicks = LOCK_TICKS;
        this.lockCooldown = 400;
        this.setPetFlag(FLAG_LOCKED, true);
        this.getNavigation().stop();
        this.playSound(ModSounds.PROTO_THREAT.get(), 1.0F, this.getVoicePitch());
        if (this.isTame() && this.getOwner() instanceof Player p && this.distanceToSqr(p) < 32.0D * 32.0D) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.protoceratops.locked", this.getDisplayName(),
                    raptor.getDisplayName()), true);
        }
    }

    /** Server, every tick of the lock: hold the raptor at the beak, pinned and slowed, and bite again every second. */
    private void tickLock() {
        LivingEntity r = this.locked;
        if (r == null || !r.isAlive() || !this.isAlive() || r.level() != this.level() || this.distanceToSqr(r) > 4.0D * 4.0D
                || this.isInWater()) {
            this.releaseLock(false);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(r, 30.0F, 30.0F);
        this.turnBodyToward(r.getX(), r.getZ(), 20.0F);
        // the raptor is held at the beak: dragged back toward it, its own legs going nowhere
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double reach = this.getBbWidth() * 0.5D + r.getBbWidth() * 0.5D + 0.25D;
        Vec3 hold = this.position().add(-Mth.sin(yaw) * reach, 0.0D, Mth.cos(yaw) * reach);
        Vec3 d = hold.subtract(r.position());
        r.setDeltaMovement(d.x * 0.35D, r.getDeltaMovement().y, d.z * 0.35D);
        r.hurtMarked = true;
        if (r instanceof Mob m) m.getNavigation().stop();
        r.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 4, false, false), this);
        if (--this.lockTicks % LOCK_BITE_EVERY == 0 && this.lockTicks > 0) {
            this.hurtOne(r, 0.6F, 0.0F);
            this.playSound(ModSounds.PROTO_ATTACK.get(), 0.9F, this.getVoicePitch());
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, r.getX(), r.getY() + r.getBbHeight() * 0.6D, r.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.1D);
            }
        }
        if (this.lockTicks <= 0) this.releaseLock(true);
    }

    /** Lets go: held to the end, the raptor tears free with a broken bone and backs off. */
    private void releaseLock(boolean heldOn) {
        LivingEntity r = this.locked;
        this.locked = null;
        this.lockTicks = 0;
        this.setPetFlag(FLAG_LOCKED, false);
        if (r == null) return;
        if (heldOn && r.isAlive()) {
            r.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 400, 0), this);
            if (r instanceof Mob m) this.repel(m, "tears free of the beak with a broken bone and backs off");
            this.playAction(IndominusAction.SHAKE);
        }
        ModLog.debug("{} lets go of {} ({})", ModLog.who(this), ModLog.who(r), heldOn ? "held on" : "broken off");
    }

    /** The parrot-beak bite: strong (x1.75 against a raptor) - and a raptor's arm can get caught in it. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE || action == IndominusAction.HEADBUTT) {
            if (target == null || !target.isAlive() || this.distanceTo(target) > 1.3D + target.getBbWidth()) return;
            boolean raptor = this.fightsRaptors() && this.hostileRaptor(target);
            float mul = (action == IndominusAction.HEADBUTT ? 0.8F : 1.0F) * (raptor ? 1.75F : 1.0F);
            this.hurtOne(target, mul, action == IndominusAction.HEADBUTT ? 0.4F : 0.1F);
            if (raptor && action == IndominusAction.BITE && IndominusConfig.protoBeakLock() && !this.isBaby() && this.lockCooldown <= 0
                    && !this.isBeakLocked() && target.isAlive() && this.random.nextFloat() < 0.5F) {
                this.startLock(target);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.protoTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.PROTO_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.digCooldown = 600;
    }

    /** The guard: monsters coming for its owner get squared up to and charged (raptors in watchForTrouble). */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (!IndominusConfig.protoGuard() || this.isSitting() || this.getTarget() != null || (this.tickCount + this.getId()) % 20 != 0) return;
        Mob threat = null;
        double best = 12.0D * 12.0D;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                m -> m.isAlive() && m.getTarget() == owner && !this.isFriend(m) && (m instanceof Enemy || this.hostileRaptor(m)))) {
            double d = m.distanceToSqr(owner);
            if (d < best) {
                best = d;
                threat = m;
            }
        }
        if (threat == null) return;
        ModLog.debug("{} guards {} against {}", ModLog.who(this), owner.getName().getString(), ModLog.who(threat));
        this.turnBodyToward(threat.getX(), threat.getZ(), 60.0F);
        this.frillDisplay();
        this.defend(threat);
    }

    /** Tamed: the things it dug up or brushed out (to bring to its owner). */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return this.isTame() && !this.isSitting() && this.finds.contains(item.getUUID());
    }

    /** Remembers dropped items as finds to bring over. */
    public void markFound(ItemEntity item) {
        this.finds.add(item.getUUID());
        while (this.finds.size() > 8) this.finds.remove(0);
    }

    // =========================================================================== digging (the companion ability)

    public boolean isDigging() {
        return this.petFlag(FLAG_DIGGING);
    }

    public void setDigging(boolean digging) {
        this.setPetFlag(FLAG_DIGGING, digging);
    }

    /** Sand, red sand, gravel: what it digs in. */
    public static boolean isDiggable(BlockState s) {
        return s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.SUSPICIOUS_GRAVEL);
    }

    /** Ready to dig here: a tamed adult with its owner close by, idle, standing on sand or gravel. */
    public boolean readyToDig() {
        if (!IndominusConfig.protoDigging() || this.digCooldown > 0 || !this.isTame() || this.isBaby() || this.isSitting() || this.isCarrying()
                || this.getTarget() != null || this.getFleeFrom() != null || this.isBeakLocked() || !this.onGround() || this.isInWater()
                || this.getBehaviourState() != IndominusState.IDLE || this.isActionLocked()) return false;
        if (!(this.getOwner() instanceof Player owner) || owner.level() != this.level() || this.distanceToSqr(owner) > 12.0D * 12.0D) return false;
        return isDiggable(this.level().getBlockState(this.blockPosition().below()));
    }

    public void resetDigCooldown() {
        this.digCooldown = 2400 + this.random.nextInt(3600);
    }

    /** One stroke of the dig: sand flies from under its hands. */
    public void digStroke(BlockPos ground) {
        BlockState s = this.level().getBlockState(ground);
        this.playAction(this.random.nextBoolean() ? IndominusAction.CLAW_SWIPE : IndominusAction.EGG_NUDGE);
        this.playSound(com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(s, this.level(), ground, this).getHitSound(), 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        if (this.level() instanceof ServerLevel sl) {
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), this.getX() - Mth.sin(yaw) * 0.6D, this.getY() + 0.1D,
                    this.getZ() + Mth.cos(yaw) * 0.6D, 10, 0.25D, 0.1D, 0.25D, 0.15D);
        }
    }

    /** The dig is done: something comes up (or nothing much), and it carries it to its owner. */
    public void finishDig(BlockPos ground) {
        this.resetDigCooldown();
        ItemStack found = this.digUp(this.level().getBlockState(ground), this.random);
        if (found.isEmpty()) {
            ModLog.debug("{} digs and finds nothing", ModLog.who(this));
            return;
        }
        ModLog.info("{} digs up {}", ModLog.who(this), found);
        this.setHeldItem(found);
        this.playAction(IndominusAction.CHIRP, true);
        if (this.getOwner() instanceof Player p && (found.is(Items.EMERALD) || found.is(Items.DIAMOND) || found.is(Items.GOLD_INGOT)
                || found.is(Items.HEART_OF_THE_SEA) || found.is(Items.GOLDEN_APPLE))) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.protoceratops.treasure", this.getDisplayName(),
                    found.getHoverName()), true);
        }
    }

    /** What a dig in this ground turns up: bones and flint mostly, gold in red sand, now and then a treasure. */
    private ItemStack digUp(BlockState ground, RandomSource r) {
        boolean red = ground.is(Blocks.RED_SAND);
        boolean gravel = ground.is(Blocks.GRAVEL) || ground.is(Blocks.SUSPICIOUS_GRAVEL);
        int roll = r.nextInt(100);
        if (roll < 18) return ItemStack.EMPTY;                                         // nothing but sand
        if (roll < 40) return new ItemStack(Items.BONE, 1 + r.nextInt(2));            // old bones (the Gobi is full of them)
        if (roll < 52) return new ItemStack(gravel ? Items.FLINT : Items.BONE_MEAL, 1 + r.nextInt(3));
        if (roll < 62) return new ItemStack(red ? Items.GOLD_NUGGET : Items.CLAY_BALL, 1 + r.nextInt(red ? 4 : 2));
        if (roll < 70) return new ItemStack(Items.GOLD_NUGGET, 1 + r.nextInt(3));
        if (roll < 76) return new ItemStack(gravel ? Items.IRON_NUGGET : Items.STICK, 1 + r.nextInt(3));
        if (roll < 82) return new ItemStack(Items.DEAD_BUSH);                         // a root to chew on
        if (roll < 87) return new ItemStack(randomSherd(r));                          // a pottery sherd (an old camp)
        if (roll < 91) return new ItemStack(Items.RAW_GOLD);
        if (roll < 95) return new ItemStack(Items.EMERALD);
        if (roll < 97) return new ItemStack(Items.GOLD_INGOT);                        // the griffin's gold (the legend)
        if (roll < 99) return new ItemStack(Items.DIAMOND);
        return new ItemStack(r.nextBoolean() ? Items.HEART_OF_THE_SEA : Items.GOLDEN_APPLE);
    }

    private static Item randomSherd(RandomSource r) {
        Item[] sherds = {Items.ARCHER_POTTERY_SHERD, Items.PRIZE_POTTERY_SHERD, Items.SKULL_POTTERY_SHERD, Items.MINER_POTTERY_SHERD,
                Items.ANGLER_POTTERY_SHERD, Items.ARMS_UP_POTTERY_SHERD, Items.BREWER_POTTERY_SHERD, Items.HEART_POTTERY_SHERD};
        return sherds[r.nextInt(sherds.length)];
    }

    /** Ready to dig out a suspicious block near its owner. */
    public boolean readyToExcavate() {
        if (!IndominusConfig.protoExcavating() || this.excavateCooldown > 0 || !this.isTame() || this.isBaby() || this.isSitting()
                || this.isCarrying() || this.getTarget() != null || this.getFleeFrom() != null || this.isBeakLocked()
                || this.getBehaviourState() != IndominusState.IDLE) return false;
        return this.getOwner() instanceof Player owner && owner.level() == this.level() && this.distanceToSqr(owner) < 16.0D * 16.0D;
    }

    public void excavateCooldown(int ticks) {
        this.excavateCooldown = ticks;
    }

    // =========================================================================== the colony

    /** Something hurt it: its colony's adults come to help - against a raptor or anything their size - or run from a big predator. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        boolean predator = isBigPredator(attacker) && !(isRaptor(attacker) && this.fightsRaptors());
        this.call(predator);
        int joined = 0;
        for (Protoceratops mate : this.packmates(Protoceratops.class, 16.0D)) {
            if (mate.isBaby() || mate.isSitting()) continue;
            if (predator) {
                if (!mate.isTame()) mate.flee(attacker, 120);
            } else if (!mate.trusts(attacker)) {
                mate.provoke(attacker);
                joined++;
            }
        }
        if (predator && !this.isTame() && !this.isBeakLocked()) this.flee(attacker, 120);
        ModLog.debug("{} hurt by {} - {} of its colony join in", ModLog.who(this), ModLog.who(attacker), joined);
    }

    /** Its alarm at a frightening sound (SoundFrightGoal): the alarm call. */
    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the contact call, or the alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 60 + this.random.nextInt(60);
        this.playSound(alarmCall ? ModSounds.PROTO_ALARM.get() : ModSounds.PROTO_CALL.get(), 1.2F, this.getVoicePitch());
        if (!this.isActionLocked()) this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
    }

    /** No long roar from it: a call (a bellowing contact call through the nasal passages). */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            this.afterRoar();
            return;
        }
        super.playAction(action);
    }

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.lockCooldown > 0) this.lockCooldown--;
        if (this.guardCooldown > 0) this.guardCooldown--;
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.digCooldown > 0) this.digCooldown--;
        if (this.excavateCooldown > 0) this.excavateCooldown--;
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setPetFlag(FLAG_DISPLAY, false);
        if (this.isBeakLocked()) this.tickLock();
        if ((this.tickCount + this.getId()) % 20 == 0) this.watchForTrouble();
        // charging home: head down at whatever it is going for (the shared hunt goal moves it; the rig levels the frill)
        LivingEntity t = this.getTarget();
        boolean charge = t != null && t.isAlive() && !this.isBeakLocked() && !this.isBaby() && this.distanceToSqr(t) > 2.5D * 2.5D
                && this.distanceToSqr(t) < 10.0D * 10.0D && this.getNavigation().isInProgress();
        if (charge != this.isCharging()) this.setCharging(charge);
        // a wild one doesn't carry things about: whatever it holds it eats or drops
        if (!this.isTame() && this.isCarrying() && this.tickCount % 40 == 0) {
            if (this.isFood(this.getHeldItem())) this.eatHeld();
            else {
                this.spawnAtLocation(this.getHeldItem());
                this.setHeldItem(ItemStack.EMPTY);
            }
        }
    }

    /** Active by day (big eyes: it also wakes in the night now and then), resting through the midday heat. */
    @Override
    public boolean isRestTime() {
        long time = this.level().getDayTime() % 24000L;
        return time > 13500L && time < 22500L || time > 5500L && time < 6800L;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.protoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.protoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.protoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.protoArmor();
    }

    // =========================================================================== breeding & saving

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Protoceratops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PROTOCERATOPS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Protoceratops baby = ModEntities.PROTOCERATOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Protoceratops p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setSexFromGenes(this.random.nextBoolean());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkProtoceratopsSpawnRules(EntityType<Protoceratops> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                       net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ProtoFemale", this.isFemale());
        tag.putInt("RaptorsRepelled", this.raptorsRepelled);
        tag.putInt("DigCooldown", this.digCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ProtoFemale")) this.entityData.set(DATA_FEMALE, tag.getBoolean("ProtoFemale"));
        this.raptorsRepelled = tag.getInt("RaptorsRepelled");
        this.digCooldown = tag.contains("DigCooldown") ? tag.getInt("DigCooldown") : 1200;
        this.setPetFlag(FLAG_LOCKED, false);
        this.setPetFlag(FLAG_DIGGING, false);
    }

    @Override
    public void die(DamageSource source) {
        if (this.isBeakLocked()) this.releaseLock(false);
        super.die(source);
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.PROTO_CALL.get();
            case ALERT_SNAP -> ModSounds.PROTO_ALARM.get();
            case CHIRP -> this.isBaby() ? ModSounds.PROTO_CHICK.get() : ModSounds.PROTO_AMBIENT.get();
            case BITE, HEADBUTT, POUNCE -> ModSounds.PROTO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.PROTO_THREAT.get();
            case STOMP, STAGGER, CLAW_SWIPE, TAIL_WHIP -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PROTO_CHICK.get() : ModSounds.PROTO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.2F;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE -> 0.7F;
            case ALERT_SNAP -> 1.0F;
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> 1.0F;
            case BITE, HEADBUTT -> 0.9F;
            default -> super.volumeFor(action) * 0.3F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        if (this.isBaby()) return ModSounds.PROTO_CHICK.get();
        return this.getTarget() != null ? ModSounds.PROTO_THREAT.get() : ModSounds.PROTO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.PROTO_CHICK.get() : ModSounds.PROTO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PROTO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.45F : 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : this.isFemale() ? 1.06F : 0.96F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the step sound of whatever it walks on, quiet (a sheep-sized animal)

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.SAND;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (1.1F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.06F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.1F * this.stepType().getVolume();
    }
}
