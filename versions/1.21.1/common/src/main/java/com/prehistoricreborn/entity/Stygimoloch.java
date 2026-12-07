package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Stygimoloch spinifer ("horned devil from the river Styx"): a small dome-head of the latest Cretaceous of Montana -
 * about 3 m long and 80 kg - with a tall, narrow dome ringed by a crown of long horns and knobs. Some palaeontologists
 * think it is a half-grown Pachycephalosaurus (Dracorex - Stygimoloch - Pachycephalosaurus as one growth series).
 * <p>
 * It is a dome-head through and through: it has everything of the Pachycephalosaurus (the ram, the grudge against
 * whoever taunts it, ramming down the door they hide behind, listening for bells and horns, the thick skull that blows
 * from the front glance off), smaller and quicker - and its own:
 * <ul>
 *   <li><b>The spiked ram</b>: the crown of horns rakes whatever it rams (Laceration: bleeding).</li>
 *   <li><b>The bowling charge</b>: a charge bowls over everything smaller in its path, not only what it is after -
 *       knocked aside and off its feet (Stiggy bowling the guards over in Fallen Kingdom).</li>
 *   <li><b>The restless captive</b>: shut in a small pen it grows restless and rams the walls now and then - a weak
 *       wall (planks, fences, bars, hay) gives way after a few rams (Stiggy rammed his way out of the cells).</li>
 *   <li><b>The crown display</b>: head low and side-on, swung from side to side to show off the horns, with a rattling
 *       snort - its warning, and its display to a rival.</li>
 * </ul>
 * Small enough to be a pet of a sort, like its relative: a calf hatched in the lab imprints on the player who hatched it.
 */
public class Stygimoloch extends Pachycephalosaurus {

    /** Renderer scale: ~3.2 blocks from beak to tail tip, the top of the crown ~1.5 blocks up. */
    public static final float STYGI_MODEL_SCALE = 0.34F;
    /** The colour schemes, by variant id (textures/entity/stygimoloch/<name>.png). */
    public static final String[] VARIANT_NAMES = {"fallen_kingdom", "styx", "dracorex", "prairie"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/stygimoloch/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/stygimoloch/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Stygimoloch.class, EntityDataSerializers.BOOLEAN);

    // ---- the crown display
    private int displayTicks;
    private int displayCooldown = 200;
    private float displayAmount;
    private float displayAmountO;
    // ---- the bowling charge: what this charge has already bowled over
    private final Set<Integer> bowled = new HashSet<>();
    // ---- the restless captive
    private int penCheck = 100;
    private int restless;
    private int penCooldown;
    @Nullable private BlockPos penWall;
    @Nullable private BlockPos penStand;
    private int penHits;
    private int penTicks;

    public Stygimoloch(EntityType<? extends Stygimoloch> type, Level level) {
        super(type, level);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createStygimolochAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)          // small and quick
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Stygimoloch";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.penWall != null) return name + " (restless: ramming the pen)";
        if (this.isDisplaying()) return name + " (crown display)";
        String base = super.variantName();
        int brk = base.indexOf(" (");
        return brk < 0 ? name : name + base.substring(brk);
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
        return STYGI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Smaller groups than its big relative. */
    @Override
    public int maxHerdSize() {
        return 5;
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.pachyWarnRadius() * 0.8D;
    }

    @Override
    public double chargeRadius() {
        return this.warnRadius() * 0.55D;
    }

    // =========================================================================== the spiked ram

    /** The horns of the crown rake what it rams: a bleeding wound (deeper with each ram). */
    @Override
    protected void afterRam(LivingEntity t, boolean full) {
        if (!IndominusConfig.stygiSpikedRam()) return;
        MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(full ? 2 : 1, old.getAmplifier() + 1);
        t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), (full ? 120 : 80) + 40 * lvl, lvl), this);
        ModLog.debug("{} rakes {} with its horns (laceration {})", ModLog.who(this), ModLog.who(t), lvl + 1);
    }

    // =========================================================================== the bowling charge

    private void tickBowling() {
        if (!this.isCharging() || this.isBaby() || !IndominusConfig.stygiBowlingCharge()) {
            this.bowled.clear();
            return;
        }
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        Vec3 front = this.position().add(look.scale(this.getBbWidth() * 0.5D + 0.8D));
        AABB box = new AABB(front.x - 0.9D, this.getY(), front.z - 0.9D, front.x + 0.9D, this.getY() + 1.6D, front.z + 0.9D);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, this::bowlable)) {
            if (!this.bowled.add(e.getId())) continue;
            ModLog.info("{} BOWLS OVER {}", ModLog.who(this), ModLog.who(e));
            this.crack(e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D), 0.8F);
            this.hurtOne(e, 0.5F, 0.0F);
            // thrown aside: off to whichever side it was on, and off its feet
            Vec3 side = new Vec3(-look.z, 0.0D, look.x);
            double s = side.dot(e.position().subtract(this.position())) >= 0.0D ? 1.0D : -1.0D;
            e.push(side.x * s * 0.55D + look.x * 0.35D, 0.45D, side.z * s * 0.55D + look.z * 0.35D);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);
            if (e.isAlive()) this.afterRam(e, false);
        }
    }

    /** Anything smaller than itself in its way (not what it is after: that gets the ram; not its own kind or friends). */
    private boolean bowlable(LivingEntity e) {
        if (e == this || !e.isAlive() || e == this.getTarget() || e.isSpectator() || this.isSameSpecies(e)) return false;
        if (e instanceof Player p && (p.isCreative() || this.isFriend(p))) return false;
        if (e instanceof IndominusRex r && (this.isAlly(r) || this.isFriend(r))) return false;
        if (e.isPassengerOfSameVehicle(this) || e == this.getControllingPassenger()) return false;
        return e.getBbHeight() <= this.getBbHeight() * 1.3F && e.getBbWidth() <= 1.5F;
    }

    // =========================================================================== the crown display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** 0..1, smoothed (client: the pose). */
    public float getDisplayAmount(float pt) {
        return Mth.lerp(pt, this.displayAmountO, this.displayAmount);
    }

    /** The crown display raises the frill (the shared threat display reads this). */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || super.isFrillFlared();
    }

    /** Shows off its crown at {@code toward}: head low and side-on, swung from side to side, the rattling snort. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby() || !IndominusConfig.stygiCrownDisplay()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 300 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 30.0F);
            ModLog.info("{} shows its crown of horns to {}", ModLog.who(this), ModLog.who(toward));
        }
        this.playSound(ModSounds.STYGI_DISPLAY.get(), 1.6F, this.getVoicePitch());
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater() || this.isCharging())) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
        if (this.displayTicks > 0 || this.displayCooldown > 0 || this.isBaby() || !IndominusConfig.stygiCrownDisplay()) return;
        // warning something off (the herbivores' threat): the crown first
        if (this.getBehaviourState() == IndominusState.THREAT) {
            LivingEntity t = this.getTarget();
            Player near = t == null ? this.level().getNearestPlayer(this, this.warnRadius() * 1.5D) : null;
            this.displayAt(t != null ? t : near, 50 + this.random.nextInt(30));
            return;
        }
        // a rival nearby (another adult male of its kind), now and then: the display to it
        if (!this.isFemale() && this.getBehaviourState() == IndominusState.IDLE && this.getTarget() == null && this.random.nextInt(900) == 0) {
            for (Stygimoloch s : this.level().getEntitiesOfClass(Stygimoloch.class, this.getBoundingBox().inflate(12.0D),
                    o -> o != this && o.isAlive() && !o.isBaby() && !o.isFemale())) {
                this.displayAt(s, 60);
                if (s.displayCooldown <= 0 && s.getTarget() == null) s.displayAt(this, 50);
                break;
            }
        }
    }

    // =========================================================================== the restless captive

    /** Ramming the walls of its pen. */
    public boolean isRestless() {
        return this.penWall != null;
    }

    private void tickRestless() {
        if (this.penCooldown > 0) this.penCooldown--;
        if (this.penWall != null) {
            this.tickPenRam();
            return;
        }
        if (--this.penCheck > 0) return;
        this.penCheck = 100 + this.random.nextInt(40);
        if (!IndominusConfig.stygiRestlessCaptive() || this.isBaby() || this.penCooldown > 0 || this.getTarget() != null
                || this.isLeashed() || this.isSleeping() || this.isInWater() || this.getBehaviourState() != IndominusState.IDLE
                || !(this.level() instanceof ServerLevel sl) || !sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            this.restless = Math.max(0, this.restless - 1);
            return;
        }
        List<BlockPos[]> walls = this.penWalls(sl);
        if (walls == null) {
            this.restless = 0;                                          // free to roam: calm
            return;
        }
        // shut in: restless after a while (~half a minute), then a wall rammed
        if (++this.restless < 6) return;
        BlockPos[] pick = walls.get(this.random.nextInt(walls.size()));
        this.penStand = pick[0];
        this.penWall = pick[1];
        this.penHits = 0;
        this.penTicks = 0;
        ModLog.info("{} is RESTLESS in its pen: rams the wall at {}", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(this.penWall)));
    }

    /** Off to the wall it picked, and ram it (a weak wall gives way after a few rams). */
    private void tickPenRam() {
        BlockPos wall = this.penWall, stand = this.penStand;
        if (wall == null || stand == null) return;
        if (++this.penTicks > 400 || this.getTarget() != null || this.isInWater() || this.level().getBlockState(wall).isAir()) {
            this.endPenRam();
            return;
        }
        Vec3 at = Vec3.atBottomCenterOf(stand);
        if (this.distanceToSqr(at) > 1.7D * 1.7D) {
            if (this.penTicks % 20 == 1) this.getNavigation().moveTo(at.x, at.y, at.z, 1.25D);
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(wall.getX() + 0.5D, wall.getZ() + 0.5D, 30.0F);
        this.getLookControl().setLookAt(wall.getX() + 0.5D, wall.getY() + 0.8D, wall.getZ() + 0.5D);
        if (this.penTicks % 30 != 0 || this.isActionLocked()) return;
        this.playAction(IndominusAction.HEADBUTT);
        Vec3 face = Vec3.atCenterOf(wall).add(Vec3.atCenterOf(stand)).scale(0.5D).add(0.0D, 0.3D, 0.0D);
        BlockState state = this.level().getBlockState(wall);
        boolean weak = state.is(RAMMABLE) && !state.is(BARRIERS);
        this.crack(face, weak ? 1.2F : 0.9F);
        this.penHits++;
        if (weak) {
            this.level().destroyBlockProgress(this.getId(), wall, Math.min(9, this.penHits * 3));
            if (this.penHits >= 3) {
                ModLog.info("{} RAMS ITS WAY OUT through {}", ModLog.who(this), state.getBlock().getName().getString());
                this.level().destroyBlock(wall, true, this);
                BlockPos up = wall.above();
                if (this.level().getBlockState(up).is(RAMMABLE) && !this.level().getBlockState(up).is(BARRIERS)) {
                    this.level().destroyBlock(up, true, this);
                }
                this.endPenRam();
            }
        } else if (this.penHits >= 4) {
            this.endPenRam();                                          // stone: it gives up, dazed, for now
        }
    }

    private void endPenRam() {
        if (this.penWall != null) this.level().destroyBlockProgress(this.getId(), this.penWall, -1);
        this.penWall = null;
        this.penStand = null;
        this.penHits = 0;
        this.restless = 0;
        this.penCooldown = 1200 + this.random.nextInt(1200);
    }

    /**
     * Is it shut in a small pen? Walks the ground it can reach (flat, 2 high, a step up or down) from where it stands:
     * if that runs out within {@link #PEN_MAX_CELLS} cells, it is penned, and the wall cells around it (each with the
     * cell to stand in to ram it) are returned. Null: it can get out (or the pen is big enough to roam in).
     */
    @Nullable
    private List<BlockPos[]> penWalls(ServerLevel level) {
        BlockPos start = this.blockPosition();
        if (!this.standable(level, start)) return null;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos[]> walls = new ArrayList<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (seen.size() > PEN_MAX_CELLS || Math.abs(p.getX() - start.getX()) > 16 || Math.abs(p.getZ() - start.getZ()) > 16) return null;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(d);
                BlockPos next = null;
                for (int dy : new int[]{0, 1, -1}) {
                    BlockPos c = n.above(dy);
                    if (this.standable(level, c) && (dy != 1 || level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty())) {
                        next = c;
                        break;
                    }
                }
                if (next == null) {
                    // a drop of more than a block is a way out too (it can jump down); a wall is a wall
                    if (!level.getBlockState(n).getCollisionShape(level, n).isEmpty() || !level.getBlockState(n.above()).getCollisionShape(level, n.above()).isEmpty()) {
                        BlockPos w = level.getBlockState(n).getCollisionShape(level, n).isEmpty() ? n.above() : n;
                        walls.add(new BlockPos[]{p, w});
                    } else {
                        return null;
                    }
                    continue;
                }
                if (seen.add(next)) queue.add(next);
            }
        }
        return walls.isEmpty() ? null : walls;
    }

    private static final int PEN_MAX_CELLS = 120;

    private boolean standable(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()
                && level.getFluidState(p).isEmpty();
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.displayAmountO = this.displayAmount;
            float goal = this.isDisplaying() && this.isAlive() ? 1.0F : 0.0F;
            this.displayAmount += Mth.clamp(goal - this.displayAmount, -0.1F, 0.12F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickDisplay();
        this.tickBowling();
        this.tickRestless();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.penWall != null) this.endPenRam();
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Restless", this.restless);
        tag.putInt("PenCooldown", this.penCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.restless = tag.getInt("Restless");
        this.penCooldown = tag.getInt("PenCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.stygiNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.stygiMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.stygiAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.stygiArmor();
    }

    // =========================================================================== breeding (a male and a female of its own kind)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Stygimoloch other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.STYGIMOLOCH_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Stygimoloch baby = ModEntities.STYGIMOLOCH.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Stygimoloch p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkStygimolochSpawnRules(EntityType<Stygimoloch> type, ServerLevelAccessor level,
                                                     MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Pachycephalosaurus' recordings, higher)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, CHIRP -> this.isBaby() ? ModSounds.STYGI_CALF.get() : ModSounds.STYGI_CALL.get();
            case FRILL_DISPLAY -> this.isBaby() ? ModSounds.STYGI_CALF.get() : ModSounds.STYGI_DISPLAY.get();
            case HISS, SNARL, STARTLE, ALERT_SNAP -> this.isBaby() ? ModSounds.STYGI_CALF.get() : ModSounds.STYGI_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.STYGI_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.STYGI_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.STYGI_CALF.get() : ModSounds.STYGI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.STYGI_CALF.get() : ModSounds.STYGI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STYGI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STYGI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.2F;
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.STYGI_STEP_RUN.get() : ModSounds.STYGI_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.STYGI_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.35F;
    }
}
