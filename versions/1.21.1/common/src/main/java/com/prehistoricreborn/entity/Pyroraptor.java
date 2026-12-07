package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.PyroraptorConfig;
import com.prehistoricreborn.entity.swim.SwimProfile;
import com.prehistoricreborn.entity.swim.SwimStyle;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Pyroraptor olympius, the "fire thief from Olympus" (Allain &amp; Taquet 2000): a lightly built, feathered dromaeosaurid
 * of the Late Cretaceous of Provence, southern France (~70 million years ago), found after a forest fire - hence the
 * name. In Jurassic World Dominion (2022) a fiery red-and-orange feathered raptor that swims and hunts under the ice of a
 * frozen lake in the Dolomites, bursting up through it at Claire and Kayla. Built on the Velociraptor (the pack's bark
 * and the flank, the pounce, opening doors, imprinting on its trainer and the Raptor Clicker), and its own:
 * <ul>
 *   <li><b>A diver</b>: it swims as fast as it runs, goes under freely and holds its breath for minutes.</li>
 *   <li><b>Under the ice</b>: in the water it hears footsteps on the ice above, swims under its quarry and bursts up
 *       through the ice at it - the thin ice shatters and the hole fills with water (mobGriefing).</li>
 *   <li><b>The strike from below</b>: it comes up under a swimming quarry and drags what it bites under for a moment;
 *       from the water it lunges at prey on the bank.</li>
 *   <li><b>The feather display</b>: before it goes for a player or a bigger animal on land it spreads its feathered
 *       arms and tail fan and bristles its coat.</li>
 *   <li><b>Cold-hardy</b>: its thick plumage - it never freezes in powder snow, and in snowy country it is quicker.</li>
 * </ul>
 */
public class Pyroraptor extends Velociraptor {

    /** Renderer scale: a little bigger than the Velociraptor (0.42) - about 4.8 blocks with its tail fan. */
    public static final float PYRO_MODEL_SCALE = 0.44F;
    /** The colour schemes, by variant id (textures/entity/pyroraptor/<name>.png). */
    public static final String[] VARIANT_NAMES = {"dominion", "provence", "frostfire", "cormorant", "olympus"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Its swimming: as fast in the water as on land, a free diver (the fish-eaters' speed multiplier). */
    public static final SwimProfile SWIM = new SwimProfile(SwimStyle.THEROPOD, 1.0F, 0.85F, 50.0F, SwimProfile.Dive.FREE, 0.0F, 300,
            SwimProfile.Group.FISH_EATERS);
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Pyroraptor.class, EntityDataSerializers.BOOLEAN);
    /** How far it hears footsteps on the ice. */
    private static final double ICE_HEARING = 16.0D;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pyroraptor/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pyroraptor/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- under the ice
    @Nullable
    private LivingEntity iceQuarry;
    private int iceCheck;
    private int iceStalkTicks;
    private int lungeCooldown;
    /** A swimming quarry it holds and drags under (ticks left). */
    @Nullable
    private LivingEntity dragged;
    private int dragTicks;
    // ---- the display
    private int displayTicks;
    private int displayCooldown = 100;
    // ---- wet: it shakes off when it comes out
    private int wetTicks;

    public Pyroraptor(EntityType<? extends Pyroraptor> type, Level level) {
        super(type, level);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createPyroraptorAttributes() {
        return Velociraptor.createVelociraptorAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.9D);   // a swimmer: nearly its land speed
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Pyroraptor";
    }

    @Override
    protected String colourName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
    }

    @Override
    protected String colourLangKey() {
        return "variant.prehistoricreborn.pyroraptor." + this.colourName();
    }

    @Override
    protected String imprintMessageKey() {
        return "message.prehistoricreborn.pyroraptor.imprinted";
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
        return PYRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Holds its breath for minutes. */
    @Override
    public int getMaxAirSupply() {
        return 4800;
    }

    @Override
    public boolean canFreeze() {
        return !PyroraptorConfig.coldHardy() && super.canFreeze();
    }

    // =========================================================================== the display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The feathered arms and tail fan spread, the coat bristled. */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    /** The feathered arms spread in its display (the shared rig's arm fan). */
    @Override
    public boolean fansArms() {
        return true;
    }

    private void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 500 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 40.0F);
            ModLog.info("{} spreads its feathers at {}", ModLog.who(this), ModLog.who(toward));
        }
        this.playSound(ModSounds.PYRO_TRILL.get(), 1.6F, this.getVoicePitch());
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || !PyroraptorConfig.featherDisplay()) return;
        if (this.displayCooldown > 0 || this.isInWater() || this.isActionLocked() || this.isBaby()) return;
        double d = this.distanceTo(target);
        if (d > 5.0D && d < 24.0D && (target instanceof Player
                || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight())) {
            this.displayAt(target, 30);
        }
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater())) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
    }

    // =========================================================================== the strike from below / from the water

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.isInWater() && !this.isBaby() && PyroraptorConfig.strikeFromBelow() && this.lungeCooldown <= 0) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            double dy = target.getY() - this.getY();
            // prey on the bank or in the shallows: a lunge out of the water
            if (!target.isInWater() && h > 2.0D && h < 7.0D && dy > -2.0D && dy < 3.0D && this.hasLineOfSight(target)) {
                this.lungeAt(target, false);
                return true;
            }
            // a swimming quarry above it: up from below
            if (target.isInWater() && dy > 0.8D && h < 4.0D) {
                this.lungeAt(target, true);
                return true;
            }
        }
        return super.specialAttack(target, sees, dist);
    }

    /** A surge at its quarry from the water, jaws first (the POUNCE lands on tick 10). */
    private void lungeAt(LivingEntity target, boolean fromBelow) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} STRIKES {} {} ({} blocks)", ModLog.who(this), fromBelow ? "UP FROM BELOW at" : "out of the water at",
                ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.85D, 4.0D, 10.0D);
        double horizontal = 0.1D / (1.0D - Math.pow(0.91D, t));
        double vy = fromBelow ? Mth.clamp(dy * 0.35D + 0.3D, 0.3D, 0.9D) : Mth.clamp((dy + 1.0D + 0.04D * t * t) / t * 1.1D, 0.3D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.lungeCooldown = 70 + this.random.nextInt(50);
        this.splash(this.position().add(0.0D, 0.6D, 0.0D), 30);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        // what it bites in the water is dragged under for a moment
        if (PyroraptorConfig.strikeFromBelow() && target != null && target.isAlive() && target.isInWater()
                && (action == IndominusAction.POUNCE || action == IndominusAction.BITE) && this.distanceTo(target) < 3.5D
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.dragged = target;
            this.dragTicks = 20;
            ModLog.info("{} DRAGS {} under", ModLog.who(this), ModLog.who(target));
        }
    }

    private void tickDrag() {
        if (this.dragged == null) return;
        LivingEntity d = this.dragged;
        if (--this.dragTicks <= 0 || !d.isAlive() || !d.isInWater() || this.distanceTo(d) > 4.0D || !this.isAlive()) {
            this.dragged = null;
            return;
        }
        Vec3 v = d.getDeltaMovement();
        d.setDeltaMovement(v.x * 0.5D, Math.min(v.y, -0.12D), v.z * 0.5D);
        d.hurtMarked = true;
    }

    // =========================================================================== under the ice

    /** Thin ice it can break: plain and frosted ice (packed and blue ice hold). */
    private static boolean thinIce(BlockState s) {
        return s.is(Blocks.ICE) || s.is(Blocks.FROSTED_ICE);
    }

    /** Standing on ice with water under it (the footsteps it hears from below). */
    private boolean onIceOverWater(LivingEntity e) {
        BlockPos below = BlockPos.containing(e.getX(), e.getY() - 0.2D, e.getZ());
        BlockState ice = this.level().getBlockState(below);
        if (!(thinIce(ice) || ice.is(Blocks.PACKED_ICE) || ice.is(Blocks.BLUE_ICE))) return false;
        return this.level().getFluidState(below.below()).is(FluidTags.WATER);
    }

    public boolean isStalkingUnderIce() {
        return this.iceQuarry != null;
    }

    private void tickIceAmbush() {
        if (!PyroraptorConfig.iceAmbush() || this.isBaby() || !this.isInWater()) {
            this.iceQuarry = null;
            return;
        }
        if (this.iceQuarry == null) {
            if (++this.iceCheck < 10) return;
            this.iceCheck = 0;
            if (this.getTarget() != null && this.onIceOverWater(this.getTarget())) {
                this.iceQuarry = this.getTarget();
            } else if (this.getTarget() == null && (this.isHungry() || this.isImprinted() && this.orderedTarget() != null)) {
                AABB box = this.getBoundingBox().inflate(ICE_HEARING, 6.0D, ICE_HEARING);
                List<LivingEntity> heard = this.level().getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != this && e.isAlive() && !this.isSameSpecies(e) && this.isHuntable(e) && this.canAttack(e)
                                && e.getY() > this.getY() && this.onIceOverWater(e)
                                && !(e instanceof Player p && (p.isCreative() || p.isSpectator() || !this.canHuntPlayer(p))));
                double best = Double.MAX_VALUE;
                for (LivingEntity e : heard) {
                    double d = this.distanceToSqr(e);
                    if (d < best) {
                        best = d;
                        this.iceQuarry = e;
                    }
                }
            }
            if (this.iceQuarry != null) {
                this.iceStalkTicks = 400;
                ModLog.info("{} hears footsteps on the ice: stalks {} from below", ModLog.who(this), ModLog.who(this.iceQuarry));
            }
            return;
        }
        LivingEntity q = this.iceQuarry;
        if (!q.isAlive() || q.isRemoved() || --this.iceStalkTicks <= 0 || this.distanceTo(q) > ICE_HEARING * 1.5D) {
            this.iceQuarry = null;
            return;
        }
        if (!this.onIceOverWater(q)) {                       // off the ice (or fell in): an ordinary hunt now
            this.iceQuarry = null;
            if (this.canAttack(q) && this.getTarget() == null) this.setTarget(q);
            return;
        }
        // swim in under it, keeping below the ice
        BlockPos icePos = BlockPos.containing(q.getX(), q.getY() - 0.2D, q.getZ());
        Vec3 under = new Vec3(q.getX(), icePos.getY() - this.getBbHeight() - 0.3D, q.getZ());
        Vec3 to = under.subtract(this.position());
        double h = Math.sqrt(to.x * to.x + to.z * to.z);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(q, 30.0F, 30.0F);
        this.turnBodyToward(q.getX(), q.getZ(), 15.0F);
        if (h > 1.2D || Math.abs(to.y) > 1.0D) {
            Vec3 dir = to.normalize().scale(0.07D);
            Vec3 v = this.getDeltaMovement().add(dir);
            double max = 0.28D;
            if (v.length() > max) v = v.normalize().scale(max);
            this.setDeltaMovement(v);
            this.hasImpulse = true;
            return;
        }
        this.breachIce(q, icePos);
    }

    /** Up through the ice at its quarry. */
    private void breachIce(LivingEntity q, BlockPos icePos) {
        this.iceQuarry = null;
        ModLog.info("{} BURSTS UP THROUGH THE ICE at {}", ModLog.who(this), ModLog.who(q));
        boolean broke = false;
        if (PyroraptorConfig.breaksIce() && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            for (BlockPos p : BlockPos.betweenClosed(icePos.offset(-1, 0, -1), icePos.offset(1, 0, 1))) {
                BlockState s = this.level().getBlockState(p);
                if (!thinIce(s)) continue;
                if (p.equals(icePos) || this.random.nextInt(3) != 0) {
                    this.level().levelEvent(2001, p, Block.getId(s));          // the shatter (sound and shards)
                    this.level().setBlockAndUpdate(p.immutable(), Blocks.WATER.defaultBlockState());
                    broke = true;
                }
            }
        }
        if (!broke) this.level().playSound(null, icePos, VanillaSounds.get("block.glass.break"), SoundSource.NEUTRAL, 1.2F, 0.7F);
        this.splash(Vec3.atCenterOf(icePos), 40);
        this.setDeltaMovement(this.getDeltaMovement().x * 0.3D, 0.75D, this.getDeltaMovement().z * 0.3D);
        this.hasImpulse = true;
        this.playSound(ModSounds.PYRO_ROAR.get(), 2.2F, this.getVoicePitch());
        this.setTarget(q);
        this.startAttack(IndominusAction.POUNCE, q);
        if (broke) q.setDeltaMovement(q.getDeltaMovement().add(0.0D, -0.2D, 0.0D));       // the ice gives way under it
        this.lungeCooldown = 60;
    }

    private void splash(Vec3 at, int n) {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.5D, at.z, n, 0.8D, 0.3D, 0.8D, 0.3D);
            sl.sendParticles(ParticleTypes.BUBBLE, at.x, at.y, at.z, n / 2, 0.6D, 0.3D, 0.6D, 0.1D);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        this.tickDisplay();
        this.tickIceAmbush();
        this.tickDrag();
        // cold-hardy: quicker in snowy country
        if (PyroraptorConfig.coldHardy() && this.tickCount % 40 == 0 && !this.isBaby()
                && this.level().getBiome(this.blockPosition()).value().coldEnoughToSnow(this.blockPosition())) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
        }
        // wet from a swim: on land again it shakes the water out of its feathers
        if (this.isInWater()) {
            this.wetTicks = 100;
        } else if (this.wetTicks > 0 && --this.wetTicks == 80 && this.onGround() && this.getTarget() == null && !this.isActionLocked()) {
            this.wetTicks = 0;
            this.playAction(IndominusAction.SHAKE);
            this.playSound(VanillaSounds.get(VanillaSounds.WOLF_SHAKE), 0.8F, 1.1F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(), 30, 0.5D, 0.3D, 0.5D, 0.2D);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide()) this.iceQuarry = null;
        return r;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return PyroraptorConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return PyroraptorConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return PyroraptorConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return PyroraptorConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return PyroraptorConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return PyroraptorConfig.armor();
    }

    // =========================================================================== breeding

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Pyroraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PYRORAPTOR_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Pyroraptor baby = ModEntities.PYRORAPTOR.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    public static boolean checkPyroraptorSpawnRules(EntityType<Pyroraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Pyroraptor.class, new AABB(pos).inflate(96.0D)).size() < 4;
    }

    // =========================================================================== sounds

    @Override
    protected SoundEvent callSound() {
        return ModSounds.PYRO_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isCalling() ? ModSounds.PYRO_CALL.get() : ModSounds.PYRO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.PYRO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.PYRO_HISS.get();
            case STOMP, STAGGER -> ModSounds.PYRO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.PYRO_AMBIENT.get();
            case FRILL_DISPLAY, SHAKE -> null;                    // (the trill / the shake play with them)
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isStalkingUnderIce() || this.isUnderWater()) return null;
        SoundEvent s = super.getAmbientSound();
        if (s == null) return null;
        return this.getTarget() != null ? ModSounds.PYRO_HISS.get() : ModSounds.PYRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PYRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PYRO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PYRO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.PYRO_STEP_RUN.get() : ModSounds.PYRO_STEP.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.04F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    // =========================================================================== save / Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PyroDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("PyroDisplayCooldown")) this.displayCooldown = tag.getInt("PyroDisplayCooldown");
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isStalkingUnderIce()) data.putBoolean("PyroIce", true);
        if (this.isDisplaying()) data.putBoolean("PyroDisplay", true);
        if (this.isUnderWater()) data.putBoolean("PyroDiving", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        lines.add(Component.translatable("jade.prehistoricreborn.pyroraptor.colours",
                Component.translatable(this.colourLangKey())).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("PyroIce")) lines.add(Component.translatable("jade.prehistoricreborn.pyroraptor.ice").withStyle(ChatFormatting.AQUA));
        else if (data.getBoolean("PyroDiving")) lines.add(Component.translatable("jade.prehistoricreborn.pyroraptor.diving").withStyle(ChatFormatting.BLUE));
        if (data.getBoolean("PyroDisplay")) lines.add(Component.translatable("jade.prehistoricreborn.pyroraptor.display").withStyle(ChatFormatting.GOLD));
    }
}
