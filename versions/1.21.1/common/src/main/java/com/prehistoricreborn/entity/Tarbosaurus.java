package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Tarbosaurus bataar, the "alarming lizard" of the Nemegt Formation (Late Cretaceous Mongolia, ~70 million years ago):
 * the T. rex's closest Asian cousin, ~10-12 m and ~5 t - the apex predator of the Gobi, hunter of hadrosaurs and
 * sauropods, rival of the Therizinosaurus (Planet Dinosaur; the 2012 film "Speckles"). Built on the T. rex - the same
 * temperament (players and villagers on sight, animals when hungry), males and females, the coats' system - and its
 * own:
 * <ul>
 *   <li><b>The locking bite</b> (Hurum &amp; Sabath 2003: unlike the T. rex's, its lower jaw locked stiff at the joint):
 *       a bite on anything up to a player's size LOCKS - held in its jaws, shaken, each shake breaking bone; hit it three
 *       times to break free. At the end it flings what it holds aside.</li>
 *   <li><b>The nose</b> (the biggest olfactory bulbs of any tyrannosaur; a narrow skull and poor binocular sight): its
 *       eyes are a little worse than the T. rex's, but it smells you out close by however dark it is and whatever
 *       potion you drank, and it follows the BLOOD TRAIL of anything badly wounded up to 64 blocks off.</li>
 *   <li><b>The tyrants' feud</b>: Tarbosaurus team up with each other, never with a T. rex - cousins, and rivals for the
 *       same prey: the two always fight when they meet.</li>
 *   <li><b>Feeding the young</b> ("Speckles" and his family): when it kills, its half-grown young of the family close
 *       by come and share the kill - fed, healed and growing faster.</li>
 * </ul>
 * Coats: Nemegt, Speckles (the film), Gobi (a feathered winter coat), Crimson (males) and Dune (females); every
 * hatchling wears the spotted juvenile coat.
 */
public class Tarbosaurus extends TyrannosaurusRex {

    /** Renderer scale: ~11 blocks long, the hips ~3.8 blocks up (the T. rex is 1.1). */
    public static final float TARBO_MODEL_SCALE = 0.92F;
    /** Coat names by variant id - the ids line up with TyrannosaurusVariant's (sex-specific 3 / 4, feathered 2). */
    public static final String[] VARIANT_NAMES = {"nemegt", "speckles", "gobi", "crimson", "dune"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    public static final ResourceLocation JUVENILE_TEXTURE = tex("juvenile");
    public static final ResourceLocation JUVENILE_GLOW = tex("juvenile_glow");
    /** Its nose: close by it smells you out, whatever its eyes make of you. */
    private static final double SMELL_RANGE = 16.0D;
    private static final double TRAIL_RANGE = 64.0D;
    private static final int GRIP_TICKS = 70;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = tex(VARIANT_NAMES[i]);
            GLOW_TEXTURES[i] = tex(VARIANT_NAMES[i] + "_glow");
        }
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/tarbosaurus/" + name + ".png");
    }

    public static ResourceLocation textureFor(int variant, boolean baby) {
        return baby ? JUVENILE_TEXTURE : TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant, boolean baby) {
        return baby ? JUVENILE_GLOW : GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private static final EntityDataAccessor<Boolean> DATA_GRIP = SynchedEntityData.defineId(Tarbosaurus.class, EntityDataSerializers.BOOLEAN);

    // ---- the locking bite
    @Nullable
    private LivingEntity gripped;
    private int gripTicks;
    private int gripHits;
    private int gripCooldown;
    // ---- the blood trail
    @Nullable
    private LivingEntity trail;
    private int trailTicks;
    private int sniffCheck = 40;

    public Tarbosaurus(EntityType<? extends Tarbosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 90;
    }

    public static AttributeSupplier.Builder createTarbosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 115.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Tarbosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)] + (this.isFemale() ? " F" : " M");
        if (this.gripped != null) return name + " (jaws locked)";
        if (this.trail != null) return name + " (on a blood trail)";
        return name;
    }

    @Override
    public float modelScale() {
        return TARBO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The gobi coat (id 2) is the feathered one. */
    public boolean hasFeathers() {
        return this.getVariantId() == 2;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.tarboAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.tarboAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.tarboNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.tarboMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.tarboAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.tarboArmor();
    }

    // =========================================================================== the tyrants' feud

    /** Its own kind is family; a T. rex is a rival (the feud), unless that is turned off - then they leave each other be. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof TyrannosaurusRex && !this.isSameSpecies(other) && !IndominusConfig.tarboTyrantFeud()) return false;
        return super.isRival(other);
    }

    // =========================================================================== the nose

    /**
     * Its eyes are a little worse than the T. rex's (a narrow skull: less overlap between the two eyes), but its nose
     * makes up for it: within {@link #SMELL_RANGE} it smells you out whatever the light and whatever you drank.
     */
    @Override
    public double sightRange(LivingEntity e) {
        double eyes = super.sightRange(e) * 0.9D;
        if (!IndominusConfig.tarboScentTracking()) return eyes;
        double smell = SMELL_RANGE * (e.isShiftKeyDown() || e.isSteppingCarefully() ? 0.6D : 1.0D);
        return Math.max(eyes, smell);
    }

    /** Every couple of seconds, with nothing to fight: is there a blood trail to follow? */
    private void tickTrail() {
        if (this.trail != null) {
            LivingEntity t = this.trail;
            if (this.getTarget() != null || !t.isAlive() || t.level() != this.level() || ++this.trailTicks > 900
                    || this.distanceToSqr(t) > TRAIL_RANGE * TRAIL_RANGE * 1.5D || t.getHealth() > t.getMaxHealth() * 0.75F) {
                this.trail = null;
                return;
            }
            if (this.trailTicks % 20 == 1) {
                this.getNavigation().moveTo(t.getX(), t.getY(), t.getZ(), 1.0D);
                this.getLookControl().setLookAt(t.getX(), t.getY() + 0.5D, t.getZ());
            }
            if (this.trailTicks % 60 == 1) this.playSound(ModSounds.TARBO_SNIFF.get(), 1.4F, this.getVoicePitch());
            if (this.canSee(t, true) || this.distanceToSqr(t) < 9.0D * 9.0D) {
                ModLog.info("{} reaches the end of the blood trail: {}", ModLog.who(this), ModLog.who(t));
                this.trail = null;
                this.setTarget(t);
            }
            return;
        }
        if (--this.sniffCheck > 0) return;
        this.sniffCheck = 40 + this.random.nextInt(20);
        if (!IndominusConfig.tarboScentTracking() || this.isBaby() || this.getTarget() != null || this.isSleeping() || this.isRetreating()
                || this.isInWater()) {
            return;
        }
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(TRAIL_RANGE, 16.0D, TRAIL_RANGE),
                e -> e != this && e.isAlive() && e.getHealth() < e.getMaxHealth() * 0.5F && !this.isSameSpecies(e))) {
            if (!this.isHuntable(e)) continue;
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return;
        this.trail = best;
        this.trailTicks = 0;
        ModLog.info("{} smells BLOOD - follows the trail to {} ({} blocks)", ModLog.who(this), ModLog.who(best), Math.round(Math.sqrt(bestD)));
        this.playSound(ModSounds.TARBO_SNIFF.get(), 1.6F, this.getVoicePitch());
    }

    // =========================================================================== the locking bite

    /** Following a blood trail (server). */
    public boolean isOnTrail() {
        return this.trail != null;
    }

    public boolean isGripping() {
        return this.entityData.get(DATA_GRIP);
    }

    /** Small enough to be held in its jaws: up to a player's size (and nothing it rides with, nothing flying big). */
    private boolean grippable(LivingEntity t) {
        if (this.isBaby() || t.isPassenger() || t.isVehicle() || this.isSameSpecies(t)) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        return t.getBbHeight() <= 2.0F * s && t.getBbWidth() <= 1.4F * s;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (action == IndominusAction.BITE && target != null && target.isAlive() && this.gripped == null && this.gripCooldown <= 0
                && IndominusConfig.tarboLockingBite() && this.grippable(target) && this.distanceTo(target) < 6.0D * this.sizeScale() / MODEL_SCALE) {
            this.startGrip(target);
        }
    }

    private void startGrip(LivingEntity t) {
        this.gripped = t;
        this.gripTicks = GRIP_TICKS;
        this.gripHits = 0;
        this.entityData.set(DATA_GRIP, true);
        ModLog.info("{} LOCKS ITS JAWS on {}", ModLog.who(this), ModLog.who(t));
        this.playSound(ModSounds.TARBO_GRIP.get(), 2.0F, this.getVoicePitch());
        this.crunch(t);
    }

    /** Where its jaws hold what it bit: in front of it, at the height of its lowered head. */
    private Vec3 jawPoint(LivingEntity t) {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double reach = this.getBbWidth() * 0.5D + 2.6D * s + t.getBbWidth() * 0.5D;
        return new Vec3(this.getX() - Mth.sin(yaw) * reach, this.getY() + 0.4D * s, this.getZ() + Mth.cos(yaw) * reach);
    }

    private void tickGrip() {
        if (this.gripCooldown > 0) this.gripCooldown--;
        LivingEntity t = this.gripped;
        if (t == null) return;
        if (!t.isAlive() || t.isRemoved() || this.isDeadOrDying() || this.isInWater() || t.isPassenger() || t.level() != this.level()
                || this.distanceToSqr(t) > 100.0D) {
            this.endGrip(false);
            return;
        }
        if (--this.gripTicks <= 0) {
            this.endGrip(true);
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        // held in the jaws, swung from side to side as it shakes
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double swing = Mth.sin(this.gripTicks * 0.45F) * 0.6D;
        Vec3 spot = this.jawPoint(t).add(-Mth.cos(yaw) * swing, 0.0D, -Mth.sin(yaw) * swing);
        Vec3 pull = spot.subtract(t.position());
        t.setDeltaMovement(pull.x * 0.6D, pull.y * 0.4D, pull.z * 0.6D);
        t.hurtMarked = true;
        t.fallDistance = 0.0F;
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 5, false, false), this);
        if (t instanceof Mob mob) mob.getNavigation().stop();
        // the shake: every few seconds a crushing bite
        if (this.gripTicks % 18 == 9) {
            if (!this.isActionLocked()) this.playAction(IndominusAction.TEAR);
            this.hurtOne(t, 0.45F, 0.0F);
            if (t.isAlive()) this.crunch(t);
        }
        if (this.gripTicks % 30 == 0) this.playSound(ModSounds.TARBO_GRIP.get(), 1.6F, this.getVoicePitch());
    }

    /** The bone-crushing bite: a crack of bone and a broken bone (deeper with each shake). */
    private void crunch(LivingEntity t) {
        this.level().playSound(null, t.getX(), t.getY() + t.getBbHeight() * 0.5D, t.getZ(), SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE,
                1.2F, 0.6F + this.random.nextFloat() * 0.2F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.5D, t.getZ(), 6, 0.3D, 0.3D, 0.3D, 0.1D);
        }
        MobEffectInstance old = t.getEffect(ModEffects.BROKEN_BONE.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        t.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 200 + 60 * lvl, lvl), this);
    }

    /** Lets go: at the end of the hold it flings what it held aside; broken free, it just drops it. */
    private void endGrip(boolean fling) {
        LivingEntity t = this.gripped;
        this.gripped = null;
        this.gripTicks = 0;
        this.gripCooldown = 160 + this.random.nextInt(80);
        this.entityData.set(DATA_GRIP, false);
        if (t != null && t.isAlive() && fling) {
            float yaw = (this.yBodyRot + (this.random.nextBoolean() ? 90.0F : -90.0F)) * Mth.DEG_TO_RAD;
            t.push(-Mth.sin(yaw) * 1.0D, 0.5D, Mth.cos(yaw) * 1.0D);
            t.hurtMarked = true;
            ModLog.info("{} flings {} aside", ModLog.who(this), ModLog.who(t));
        }
    }

    /** What it holds fights back: three hits and it is free (the jaws spring open). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && this.gripped != null && source.getEntity() == this.gripped && ++this.gripHits >= 3) {
            ModLog.info("{} breaks free of {}'s jaws", ModLog.who(this.gripped), ModLog.who(this));
            if (!this.isActionLocked()) this.playAction(IndominusAction.STAGGER);
            this.endGrip(false);
        }
        return r;
    }

    // =========================================================================== feeding the young

    /** A kill: the half-grown young of its family close by come and share it - fed, healed, growing. */
    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        boolean r = super.killedEntity(level, victim);
        if (this.isBaby() || victim instanceof Player) return r;
        for (Tarbosaurus young : level.getEntitiesOfClass(Tarbosaurus.class, this.getBoundingBox().inflate(24.0D),
                y -> y.isBaby() && y.isAlive() && y.getClan().equals(this.getClan()))) {
            young.heal(6.0F);
            young.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-young.getAge()), true);
            young.getNavigation().moveTo(victim.getX(), victim.getY(), victim.getZ(), 1.1D);
            young.playSound(ModSounds.TARBO_CHIRP.get(), 1.0F, young.getVoicePitch());
            ModLog.info("{} shares its kill with {}", ModLog.who(this), ModLog.who(young));
        }
        return r;
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GRIP, false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickGrip();
        this.tickTrail();
    }

    @Override
    public void die(DamageSource source) {
        if (this.gripped != null) this.endGrip(false);
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GripCooldown", this.gripCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.gripCooldown = tag.getInt("GripCooldown");
    }

    // =========================================================================== breeding (its own kind)

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Tarbosaurus baby = ModEntities.TARBOSAURUS.get().create(level);
        if (baby != null) {
            baby.setFemale(level.getRandom().nextBoolean());
            baby.setTrexVariant(TyrannosaurusVariant.byId(this.coatFrom(otherParent, level.getRandom())));
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    private int coatFrom(@Nullable Entity other, RandomSource random) {
        if (random.nextInt(10) == 0) return TyrannosaurusVariant.random(random, random.nextBoolean()).getId();
        if (other instanceof Tarbosaurus t && random.nextBoolean()) return t.getVariantId();
        return this.getVariantId();
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.TARBOSAURUS_EGG.get().defaultBlockState()
                .setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, this.coatFrom(mate, random));
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkTarbosaurusSpawnRules(EntityType<Tarbosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the T. rex recordings, a little higher)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.TARBO_CHIRP.get() : ModSounds.TARBO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.TARBO_ATTACK.get();
            case TEAR -> this.gripped != null ? ModSounds.TARBO_GRIP.get() : super.soundFor(action);
            case STOMP, STAGGER -> ModSounds.TARBO_STEP.get();
            case HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.TARBO_CHIRP.get() : ModSounds.TARBO_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.TARBO_CHIRP.get() : ModSounds.TARBO_RUMBLE.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.TARBO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TARBO_STEP.get();
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.TARBO_RUMBLE.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.TARBO_CHIRP.get() : ModSounds.TARBO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TARBO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TARBO_DEATH.get();
    }
}
