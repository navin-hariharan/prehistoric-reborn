package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Brontosaurus excelsus, the "thunder lizard" (Marsh, 1879): for a century a mistake - folded into Apatosaurus in 1903 -
 * and brought back as a genus of its own in 2015 (Tschopp, Mateus &amp; Benson). The Apatosaurus' closest cousin: a
 * longer, higher, slimmer neck, taller shoulders, a slimmer barrel. It has everything of the Apatosaurus (the whip crack,
 * the herd that mourns its dead, comforting the wounded, the stampede, the calves in the middle) and its own:
 * <ul>
 *   <li><b>The thunder stomp</b>: its rear-up stomp lands like thunder - a boom heard far off and a shockwave that throws
 *       everything around it back, hurts and slows it.</li>
 *   <li><b>The neck slam</b> (Taylor, Wedel, Naish &amp; Engh 2015: the apatosaurine neck as a weapon): an attacker
 *       beside it gets the neck swung sideways into it - knocked far aside.</li>
 *   <li><b>Neck sparring</b>: rival adult males now and then stand side by side and slam their necks together, in
 *       turn, until one gives up and walks off (no real wounds).</li>
 *   <li><b>The infrasound rumble</b>: it keeps in touch with its herd by a deep, far-carrying rumble - a lone one walks to
 *       the call; an alarm rumble when a predator comes puts every Brontosaurus within 96 blocks on guard.</li>
 * </ul>
 * Five colour schemes: Evolution (the park games), Excelsus, Thunderhead, Parvus and Peabody (the classic museum
 * restoration); a calf takes a parent's.
 */
public class Brontosaurus extends Apatosaurus {

    /** Renderer scale (the sauropods' true scale): ~22 blocks from the nose to the tip of the whip. */
    public static final float BRONTO_MODEL_SCALE = 1.85F;
    public static final String[] VARIANT_NAMES = {"evolution", "excelsus", "thunderhead", "parvus", "peabody"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale (from the model: tools/model_generator/geometry_brontosaurus.py): the head
     * carried ~1.7 blocks higher than the Apatosaurus', on a longer, slimmer neck.
     */
    private static final SauropodBody BODY = new SauropodBody(3.5F, 4.85F, 9.4F, 8.9F, 7.0F, 8.0F, 10.7F,
            -2.7F, 4.45F, -3.9F, 5.1F, 8.0F, 1.7F, 2.0F, 1.5F, 2.2F, 0.55F);
    private static final int SLAM_TICKS = 24;
    /** The slam lands this many ticks in (the neck at the end of its swing). */
    private static final int SLAM_HIT = 13;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/brontosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/brontosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The neck slam: -1 (swung to the left) .. 1 (to the right); 0 at rest. */
    private static final EntityDataAccessor<Float> DATA_SLAM = SynchedEntityData.defineId(Brontosaurus.class, EntityDataSerializers.FLOAT);

    // ---- the neck slam
    private int slamTicks;
    private int slamSide = 1;
    private int slamCooldown;
    private boolean slamSpar;
    public float slamAnim, slamAnimO;
    // ---- neck sparring
    @Nullable
    private Brontosaurus sparPartner;
    private int sparTicks;
    private int sparCooldown = 2400;
    private int sparHits;
    // ---- the infrasound rumble
    private int rumbleCooldown = 1200;
    private int alarmCooldown;

    public Brontosaurus(EntityType<? extends Brontosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 120;
    }

    public static AttributeSupplier.Builder createBrontosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Brontosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.sparPartner != null) return name + " (neck sparring)";
        if (this.slamTicks > 0) return name + " (neck slam)";
        return this.isRearing() ? name + " (reared up)" : name;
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
        return BRONTO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** Its head carried higher: it browses a little higher than the Apatosaurus (still not the tree tops). */
    @Override
    public int browseReach() {
        return Math.max(1, Mth.floor(BODY.highU() * (this.isBaby() ? this.babyFactor() : 1.0F)));
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.brontoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.brontoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.brontoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.brontoArmor();
    }

    // =========================================================================== the thunder stomp

    /** Coming down from the rear-up stomp: the shared thud - and, on a real stomp, the thunder and its shockwave. */
    @Override
    protected void thud(float strength, @Nullable LivingEntity aimed) {
        super.thud(strength, aimed);
        if (strength < 0.95F || this.isBaby() || !IndominusConfig.brontoThunderStomp() || !(this.level() instanceof ServerLevel sl)) return;
        float s = this.sizeScale() / MODEL_SCALE;
        double r = 9.0D * s;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.BRONTO_THUNDER.get(), SoundSource.NEUTRAL, 8.0F,
                0.9F + this.random.nextFloat() * 0.15F);
        sl.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3D, this.getZ(), 6, r * 0.35D, 0.1D, r * 0.35D, 0.0D);
        ModLog.info("{} THUNDER STOMP (shockwave {} blocks)", ModLog.who(this), Math.round(r));
        AABB area = this.getBoundingBox().inflate(r, 2.0D, r);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive() && e.onGround())) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator() || this.isFriend(p))) continue;
            if (e instanceof Apatosaurus || e instanceof IndominusRex x && this.isAlly(x)) continue;
            Vec3 d = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
            double dist = d.length();
            if (dist > r) continue;
            double f = 1.0D - dist / r;
            d = dist < 1.0E-3D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : d.scale(1.0D / dist);
            if (e != aimed) e.hurt(this.damageSources().mobAttack(this), (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.35D * f + 1.0D));
            e.push(d.x * (0.4D + 1.1D * f), 0.3D + 0.35D * f, d.z * (0.4D + 1.1D * f));
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
        }
    }

    // =========================================================================== the neck slam

    /** The swing of the neck, for the model: -1 .. 1 (smoothed). */
    public float neckSlam(float pt) {
        return Mth.lerp(pt, this.slamAnimO, this.slamAnim);
    }

    public boolean isSparring() {
        return this.sparPartner != null;
    }

    /** Side of {@code t} relative to its facing: +1 its right, -1 its left. */
    private int sideOf(LivingEntity t) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);      // its right-hand side
        return (t.getX() - this.getX()) * rx + (t.getZ() - this.getZ()) * rz >= 0.0D ? 1 : -1;
    }

    /** Can the neck reach it with a sideways swing: beside it, out along the neck, not straight ahead or behind? */
    private boolean inSlamReach(LivingEntity t) {
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 look = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 d = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        double fwd = d.dot(look);
        double side = Math.sqrt(Math.max(0.0D, d.lengthSqr() - fwd * fwd));
        return fwd > -1.0D * s && fwd < BODY.headF() * s && side > 0.8D * s && side < 6.0D * s + t.getBbWidth() * 0.5D
                && Math.abs(t.getY() - this.getY()) < 4.0D * s;
    }

    /** Swings the neck sideways toward this side. */
    private void startSlam(int side, boolean spar) {
        if (this.slamTicks > 0 || this.isRearing() || this.isBaby()) return;
        this.slamTicks = SLAM_TICKS;
        this.slamSide = side;
        this.slamSpar = spar;
        this.slamCooldown = spar ? 50 : 70 + this.random.nextInt(30);
        this.getNavigation().stop();
        this.playSound(ModSounds.BRONTO_SPAR.get(), 3.0F, 0.9F + this.random.nextFloat() * 0.15F);
    }

    private void tickSlam() {
        if (this.slamCooldown > 0) this.slamCooldown--;
        if (this.slamTicks <= 0) {
            if (this.entityData.get(DATA_SLAM) != 0.0F) this.entityData.set(DATA_SLAM, 0.0F);
            LivingEntity t = this.getTarget();
            if (t != null && t.isAlive() && this.slamCooldown <= 0 && IndominusConfig.brontoNeckSlam() && !this.isBaby()
                    && !this.isRearing() && this.inSlamReach(t) && this.hasLineOfSight(t)) {
                ModLog.info("{} swings its neck at {}", ModLog.who(this), ModLog.who(t));
                this.startSlam(this.sideOf(t), false);
            }
            return;
        }
        this.slamTicks--;
        int done = SLAM_TICKS - this.slamTicks;
        float u = done / (float) SLAM_TICKS;
        // wound back away from the side (a third of the way), then swung hard over to it, and back to the middle
        float swing = u < 0.35F ? -0.35F * Mth.sin(u / 0.35F * Mth.HALF_PI)
                : u < 0.55F ? Mth.lerp((u - 0.35F) / 0.2F, -0.35F, 1.0F) : Mth.cos((u - 0.55F) / 0.45F * Mth.HALF_PI);
        this.entityData.set(DATA_SLAM, this.slamSide * swing);
        if (done == SLAM_HIT) this.slamHit();
    }

    /** The neck lands: what is beside it on that side is knocked far aside (a sparring rival just shoved). */
    private void slamHit() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0D, -Mth.sin(yaw)).scale(this.slamSide);
        Vec3 look = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        Vec3 at = this.position().add(look.scale(BODY.neckF() * 1.4D * s)).add(right.scale(3.0D * s));
        AABB box = new AABB(at, at).inflate(4.0D * s, 3.0D * s, 4.0D * s).expandTowards(0.0D, BODY.headU() * s, 0.0D);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, this.getY() + BODY.neckU() * s, at.z, 3, 1.5D, 0.5D, 1.5D, 0.0D);
        }
        this.playSound(ModSounds.BRONTO_ATTACK.get(), 3.0F, 0.85F);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator() || this.isFriend(p))) continue;
            if (this.slamSpar) {
                if (e != this.sparPartner) continue;
                e.push(right.x * 0.35D, 0.05D, right.z * 0.35D);
                e.hurtMarked = true;
                this.sparHits++;
                continue;
            }
            if (e instanceof Apatosaurus || e instanceof IndominusRex x && this.isAlly(x)) continue;
            ModLog.info("{} NECK SLAMS {}", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 1.3F, 0.0F);
            e.push(right.x * 1.6D, 0.45D, right.z * 1.6D);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
        }
    }

    // =========================================================================== neck sparring

    private void tickSparring() {
        if (this.sparCooldown > 0) this.sparCooldown--;
        Brontosaurus rival = this.sparPartner;
        if (rival == null) {
            if (this.sparCooldown > 0 || this.isBaby() || this.isFemale() || this.getTarget() != null || !IndominusConfig.brontoNeckSparring()
                    || this.getBehaviourState() != IndominusState.IDLE || this.isRearing() || this.random.nextInt(600) != 0
                    || this.getHealth() < this.getMaxHealth() * 0.7F) {
                return;
            }
            for (Brontosaurus o : this.level().getEntitiesOfClass(Brontosaurus.class, this.getBoundingBox().inflate(20.0D),
                    o -> o != this && o.isAlive() && !o.isBaby() && !o.isFemale() && o.sparPartner == null && o.sparCooldown <= 0
                            && o.getTarget() == null && o.getBehaviourState() == IndominusState.IDLE)) {
                ModLog.info("{} and {} spar with their necks", ModLog.who(this), ModLog.who(o));
                this.sparPartner = o;
                o.sparPartner = this;
                this.sparTicks = o.sparTicks = 0;
                this.sparHits = o.sparHits = 0;
                return;
            }
            return;
        }
        if (!rival.isAlive() || rival.sparPartner != this || this.getTarget() != null || this.hurtTime > 0 && this.getLastHurtByMob() != rival
                || ++this.sparTicks > 900 || this.isInWater()) {
            this.endSpar(null);
            return;
        }
        this.claimState();
        // side by side, a neck's length apart, facing the same way
        float s = this.sizeScale() / MODEL_SCALE;
        double d = this.distanceTo(rival);
        if (d > 7.0D * s) {
            this.getNavigation().moveTo(rival, 0.9D);
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(this.getX() - Mth.sin(rival.yBodyRot * Mth.DEG_TO_RAD), this.getZ() + Mth.cos(rival.yBodyRot * Mth.DEG_TO_RAD), 3.0F);
        this.getLookControl().setLookAt(rival, 10.0F, 10.0F);
        // in turn: the one with the lower id swings first, then they alternate
        boolean myTurn = (this.sparTicks / 40) % 2 == (this.getId() < rival.getId() ? 0 : 1);
        if (myTurn && this.sparTicks % 40 == 5 && this.slamTicks <= 0) this.startSlam(this.sideOf(rival), true);
        if (this.sparHits >= 4 + this.random.nextInt(3) && this.getId() < rival.getId()) {
            // the one shoved more gives up: the stronger (more health) wins a draw
            boolean iWin = rival.sparHits < this.sparHits || rival.sparHits == this.sparHits && this.getHealth() >= rival.getHealth();
            this.endSpar(iWin ? this : rival);
        }
    }

    private void endSpar(@Nullable Brontosaurus winner) {
        Brontosaurus rival = this.sparPartner;
        this.sparPartner = null;
        this.sparCooldown = 3600 + this.random.nextInt(2400);
        if (rival != null && rival.sparPartner == this) {
            rival.sparPartner = null;
            rival.sparCooldown = 3600 + rival.random.nextInt(2400);
        }
        if (winner == null) return;
        Brontosaurus loser = winner == this ? rival : this;
        ModLog.info("{} wins the neck sparring{}", ModLog.who(winner), loser != null ? " against " + ModLog.who(loser) : "");
        winner.playAction(IndominusAction.ROAR);
        if (loser != null) {
            float yaw = loser.yBodyRot * Mth.DEG_TO_RAD;
            loser.getNavigation().moveTo(loser.getX() - Mth.sin(yaw) * 14.0D, loser.getY(), loser.getZ() + Mth.cos(yaw) * 14.0D, 0.8D);
        }
    }

    // =========================================================================== the infrasound rumble

    private void tickRumble() {
        if (this.rumbleCooldown > 0) this.rumbleCooldown--;
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.rumbleCooldown > 0 || this.isBaby() || !IndominusConfig.brontoInfrasoundCall() || this.getTarget() != null
                || this.isSleeping() || this.random.nextInt(400) != 0) {
            return;
        }
        this.rumbleCooldown = 2400 + this.random.nextInt(2400);
        this.infrasound();
        // a lone one far from its herd comes to the call
        for (Brontosaurus o : this.level().getEntitiesOfClass(Brontosaurus.class, this.getBoundingBox().inflate(160.0D, 32.0D, 160.0D),
                o -> o != this && o.isAlive() && o.getTarget() == null && o.distanceToSqr(this) > 32.0D * 32.0D && o.herdSize(32.0D) <= 1)) {
            ModLog.info("{} hears {}'s rumble and walks to it", ModLog.who(o), ModLog.who(this));
            o.getNavigation().moveTo(this.getX(), this.getY(), this.getZ(), 0.9D);
        }
    }

    private void infrasound() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.BRONTO_INFRASOUND.get(), SoundSource.NEUTRAL, 12.0F,
                0.95F + this.random.nextFloat() * 0.1F);
    }

    /** A predator: the alarm rumble - every Brontosaurus within 96 blocks turns to face it. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.alarmCooldown > 0 || this.isBaby() || !IndominusConfig.brontoInfrasoundCall()) return;
        this.alarmCooldown = 400;
        this.infrasound();
        ModLog.info("{} gives the ALARM rumble at {}", ModLog.who(this), ModLog.who(predator));
        for (Brontosaurus o : this.level().getEntitiesOfClass(Brontosaurus.class, this.getBoundingBox().inflate(96.0D, 24.0D, 96.0D),
                o -> o != this && o.isAlive() && o.getTarget() == null)) {
            o.alarmCooldown = Math.max(o.alarmCooldown, 200);
            if (o.distanceToSqr(predator) < 48.0D * 48.0D) o.watch(predator);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SLAM, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.slamAnimO = this.slamAnim;
            this.slamAnim += (this.entityData.get(DATA_SLAM) - this.slamAnim) * 0.45F;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        this.tickSlam();
        this.tickSparring();
        this.tickRumble();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.sparPartner != null && source.getEntity() != this.sparPartner && source.getEntity() != null) this.endSpar(null);
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SparCooldown", this.sparCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SparCooldown")) this.sparCooldown = tag.getInt("SparCooldown");
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Brontosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.BRONTOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Brontosaurus baby = ModEntities.BRONTOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Brontosaurus b && this.random.nextBoolean() ? b.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkBrontosaurusSpawnRules(EntityType<Brontosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Apatosaurus' recordings, its own)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.BRONTO_CALF.get() : ModSounds.BRONTO_CALL.get();
    }

    @Override
    protected SoundEvent rumbleSound() {
        return ModSounds.BRONTO_RUMBLE.get();
    }

    @Override
    protected SoundEvent mournSound() {
        return ModSounds.BRONTO_MOURN.get();
    }

    @Override
    protected SoundEvent calfSound() {
        return ModSounds.BRONTO_CALF.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.BRONTO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.BRONTO_CALF.get() : ModSounds.BRONTO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.BRONTO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.BRONTO_CALF.get() : ModSounds.BRONTO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.BRONTO_STEP.get();
            case CHIRP -> ModSounds.BRONTO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.BRONTO_CALF.get() : ModSounds.BRONTO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.BRONTO_RUMBLE.get();
    }

    @Override
    protected float softAmbientShare() {
        return 0.5F;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.BRONTO_CALF.get() : ModSounds.BRONTO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BRONTO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BRONTO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.BRONTO_STEP.get();
    }
}
