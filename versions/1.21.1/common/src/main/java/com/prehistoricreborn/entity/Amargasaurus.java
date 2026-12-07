package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.AmargasaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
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
 * Amargasaurus cazaui - the spiny-necked sauropod of the Early Cretaceous La Amarga Formation (Neuquen, Argentina, ~129-122
 * million years ago): a small dicraeosaurid, ~10 m and ~2.6 t, with a short neck and a DOUBLE ROW of tall spines along
 * it - the forked neural spines of its neck vertebrae, up to ~65 cm, sheathed in keratin (once restored as two skin
 * sails). In games: Jurassic World Evolution 2, Jurassic World: The Game and Alive, ARK-likes. A diplodocoid, built on its
 * cousin ({@link Diplodocus}): the whip crack and the warning crack, the tripod, the neck sweep and raking branches,
 * the hatchlings that hide in the forest all come with it (and follow the Diplodocus' config switches). Its own:
 * <ul>
 *   <li><b>The spine rattle</b>: a predator coming, it turns side-on, raises the two rows of spines and rattles them with
 *       a dry clatter - an ordinary predator often thinks better of it and leaves the herd alone (not a starving one,
 *       never a lab hybrid).</li>
 *   <li><b>The spine guard</b>: whatever bites or strikes at its neck and head from the front is stabbed by the spines -
 *       hurt and left bleeding.</li>
 *   <li><b>The spine thrust</b>: an enemy close in front gets the neck ducked and the spines driven up and forward into
 *       it - hurt, bleeding, thrown up and back.</li>
 *   <li><b>The courtship display</b>: a male in the mood raises his spines and rattles them at a female of his kind.</li>
 *   <li>Five colour schemes: Evolution (the park game), La Amarga, Spinebacker, Neuquen and Alive (the mobile park game);
 *       a calf takes a parent's. Not tameable, not a mount (as its cousins) - a calf imprints on whoever hatches it.</li>
 * </ul>
 */
public class Amargasaurus extends Diplodocus {

    /** Renderer scale: ~10.7 blocks from the nose to the tip of the tail, the hips ~1.9 blocks up, the spines ~3 up. */
    public static final float AMARGA_MODEL_SCALE = 0.9F;
    public static final String[] VARIANT_NAMES = {"evolution", "la_amarga", "spinebacker", "neuquen", "alive"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale (tools/model_generator/geometry_amargasaurus.py): a short neck, a low head. */
    private static final SauropodBody BODY = new SauropodBody(1.5F, 1.9F, 3.6F, 2.3F, 3.4F, 3.2F, 3.2F,
            -0.8F, 1.9F, -1.35F, 2.05F, 5.1F, 0.9F, 0.75F, 0.5F, 0.75F, 0.9F);
    /** How long a rattle lasts (ticks). */
    public static final int RATTLE_TICKS = 50;
    /** The spine thrust: its length and the tick it lands. */
    public static final int THRUST_TICKS = 22, THRUST_HIT = 11;

    private static final EntityDataAccessor<Integer> DATA_RATTLE = SynchedEntityData.defineId(Amargasaurus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_THRUST = SynchedEntityData.defineId(Amargasaurus.class, EntityDataSerializers.INT);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/amargasaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/amargasaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the rattle
    private int rattleTicks;
    private int rattleCooldown;
    private boolean rattleWarns;
    // ---- the thrust
    private int thrustTicks;
    private int thrustCooldown;
    @Nullable
    private LivingEntity thrustAt;
    // ---- the spine guard, courtship
    private int guardCooldown;
    private int courtCooldown = 200;
    // ---- client
    public float raiseAnim, raiseAnimO;

    public Amargasaurus(EntityType<? extends Amargasaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAmargasaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RATTLE, 0);
        builder.define(DATA_THRUST, 0);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Amargasaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.rattleTicks > 0) return name + " (rattling its spines)";
        if (this.thrustTicks > 0) return name + " (spine thrust)";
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
        return AMARGA_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling: a sauropod egg's calf - bigger next to its small parent than a Diplodocus calf. */
    @Override
    protected float babyFactor() {
        return 0.2F;
    }

    /** Small herds (dicraeosaurids: a few together). */
    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    /** Its neck is short and carried low: little bend takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 0.9F;
    }

    /** It stands its ground: not a runner. */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        return com.prehistoricreborn.entity.sound.SoundResponse.STAND_GROUND;
    }

    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return AmargasaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return AmargasaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return AmargasaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return AmargasaurusConfig.armor();
    }

    // =========================================================================== the spines (client: how far raised / rattling)

    /** Client: how far the spines are raised (0 at rest .. 1 raised for a display or a thrust), smoothed. */
    public float spineRaise(float pt) {
        return Mth.lerp(pt, this.raiseAnimO, this.raiseAnim);
    }

    public boolean isRattling() {
        return this.entityData.get(DATA_RATTLE) > 0;
    }

    /** Client: the spine thrust's progress (0..1), or -1. */
    public float thrustProgress(float pt) {
        int t = this.entityData.get(DATA_THRUST);
        if (t <= 0) return -1.0F;
        return Mth.clamp((THRUST_TICKS - t + pt) / THRUST_TICKS, 0.0F, 1.0F);
    }

    // =========================================================================== the spine rattle

    /** Rattles its spines (side-on to whatever it rattles at); a warning deters predators prowling round its herd. */
    public void rattle(@Nullable LivingEntity at, boolean warning) {
        if (this.isBaby() || this.rattleTicks > 0 || this.rattleCooldown > 0 || this.thrustTicks > 0 || this.isRearing()) return;
        this.rattleTicks = RATTLE_TICKS;
        this.rattleCooldown = warning ? 260 + this.random.nextInt(200) : 400;
        this.rattleWarns = warning;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.AMARGA_RATTLE.get(), SoundSource.NEUTRAL, 2.2F,
                0.9F + this.random.nextFloat() * 0.2F);
        if (at != null) {
            // side-on: the full height of the spines toward it
            Vec3 d = new Vec3(at.getX() - this.getX(), 0.0D, at.getZ() - this.getZ());
            int side = (this.getId() & 1) == 0 ? 1 : -1;
            this.turnBodyToward(this.getX() - d.z * side, this.getZ() + d.x * side, 30.0F);
            this.getLookControl().setLookAt(at, 30.0F, 30.0F);
        }
        ModLog.info("{} RATTLES its spines{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
    }

    private void tickRattle() {
        if (this.rattleCooldown > 0) this.rattleCooldown--;
        if (this.rattleTicks <= 0) return;
        this.rattleTicks--;
        if (this.rattleTicks % 12 == 6 && this.rattleTicks > 10) {
            this.playSound(ModSounds.AMARGA_RATTLE.get(), 1.4F, 1.0F + this.random.nextFloat() * 0.2F);
        }
        if (this.rattleTicks == RATTLE_TICKS / 2 && this.rattleWarns) this.deter();
    }

    /** After the rattle: an ordinary predator prowling round the herd usually gives up (not a starving one, never a hybrid). */
    private void deter() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(28.0D, 8.0D, 28.0D),
                p -> p.isAlive() && !p.isHerbivore() && !p.isBaby() && !p.killsOnSight())) {
            LivingEntity quarry = p.getTarget();
            boolean herd = quarry instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (quarry != null && !herd) continue;
            if (this.random.nextFloat() < (p.isHungry() ? 0.3F : 0.7F)) {
                ModLog.info("{} is DETERRED by {}'s rattling spines", ModLog.who(p), ModLog.who(this));
                if (quarry != null) {
                    p.setTarget(null);
                    p.ignoreTarget(quarry, 600);
                }
                p.ignoreTarget(this, 600);
            }
        }
    }

    /** A predator coming: the herd brain and the Diplodocus' warnings - and the rattle, side-on. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (!this.isBaby() && AmargasaurusConfig.spineRattle() && this.getTarget() == null && !this.isFleeing()) this.rattle(predator, true);
    }

    // =========================================================================== the spine guard

    /** Is the attacker striking at its neck and head from the front (within the reach of the spines)? */
    private boolean atTheNeck(Entity attacker) {
        if (!this.isFacing(attacker.getX(), attacker.getZ(), 70.0F)) return false;
        double d = Math.sqrt(attacker.distanceToSqr(this.getX(), attacker.getY(), this.getZ())) - attacker.getBbWidth() * 0.5D;
        return d < (BODY.headF() + 1.5F) * this.k() + 1.0D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && !this.isBaby() && AmargasaurusConfig.spineGuard()
                && this.guardCooldown <= 0 && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity a
                && a == source.getEntity() && a != this && !this.isSameSpecies(a) && this.atTheNeck(a)
                && !(a instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.guardCooldown = 10;
            if (a.hurt(this.damageSources().thorns(this), (float) AmargasaurusConfig.spineGuardDamage())) {
                a.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100, 0), this);
                ModLog.info("{} is STABBED by {}'s neck spines", ModLog.who(a), ModLog.who(this));
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, a.getX(), a.getY() + a.getBbHeight() * 0.6D, a.getZ(), 4, 0.3D, 0.3D, 0.3D, 0.1D);
                }
            }
        }
        return result;
    }

    // =========================================================================== the spine thrust

    private boolean thrustReach(LivingEntity t) {
        return t.isAlive() && this.isFacing(t.getX(), t.getZ(), 40.0F) && this.distanceTo(t) - t.getBbWidth() * 0.5D < (BODY.headF() + 1.0F) * this.k() + 1.0D
                && Math.abs(t.getY() - this.getY()) < 3.0D * this.k() + 1.0D;
    }

    private void tickThrust() {
        if (this.thrustCooldown > 0) this.thrustCooldown--;
        if (this.thrustTicks <= 0) {
            if (this.entityData.get(DATA_THRUST) != 0) this.entityData.set(DATA_THRUST, 0);
            LivingEntity t = this.getTarget();
            if (t != null && this.thrustCooldown <= 0 && !this.isBaby() && AmargasaurusConfig.spineThrust() && !this.isRearing()
                    && !this.isActionLocked() && this.rattleTicks <= 0 && this.thrustReach(t) && this.hasLineOfSight(t)) {
                this.thrustTicks = THRUST_TICKS;
                this.thrustAt = t;
                this.thrustCooldown = 60 + this.random.nextInt(30);
                this.getNavigation().stop();
                this.playSound(ModSounds.AMARGA_RATTLE.get(), 1.8F, 0.8F);
                ModLog.info("{} ducks its neck for a SPINE THRUST at {}", ModLog.who(this), ModLog.who(t));
            }
            return;
        }
        this.thrustTicks--;
        this.entityData.set(DATA_THRUST, this.thrustTicks);
        LivingEntity t = this.thrustAt;
        if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (THRUST_TICKS - this.thrustTicks == THRUST_HIT) {
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 fwd = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
            this.playSound(ModSounds.AMARGA_ATTACK.get(), 2.0F, 1.0F);
            List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0D * this.k() + 1.0D, 2.0D, 4.0D * this.k() + 1.0D),
                    e -> e != this && e.isAlive() && (e == t || this.isHuntable(e)) && !this.isSameSpecies(e) && this.thrustReach(e)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator() || this.isFriend(p))));
            for (LivingEntity e : hits) {
                ModLog.info("{} SPINE THRUST hits {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 1.2F, 0.0F);
                if (!e.isAlive()) continue;
                e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140, 0), this);
                e.push(fwd.x * 0.9D, 0.45D, fwd.z * 0.9D);
                e.hurtMarked = true;
            }
        }
        if (this.thrustTicks <= 0) this.thrustAt = null;
    }

    // =========================================================================== the courtship display

    private void tickCourtship() {
        if (this.courtCooldown > 0) {
            this.courtCooldown--;
            return;
        }
        this.courtCooldown = 160 + this.random.nextInt(160);
        if (!AmargasaurusConfig.courtshipDisplay() || this.isBaby() || this.isFemale() || !this.isInLove() || this.getTarget() != null) return;
        Amargasaurus her = null;
        for (Amargasaurus o : this.level().getEntitiesOfClass(Amargasaurus.class, this.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                o -> o != this && this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && o.isFemale())) {
            her = o;
            break;
        }
        if (her == null) return;
        ModLog.info("{} DISPLAYS his spines to {}", ModLog.who(this), ModLog.who(her));
        this.rattle(her, false);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.4D, this.getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
        }
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.raiseAnimO = this.raiseAnim;
            float want = this.entityData.get(DATA_RATTLE) > 0 || this.entityData.get(DATA_THRUST) > 0 ? 1.0F : 0.0F;
            this.raiseAnim += (want - this.raiseAnim) * 0.25F;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.guardCooldown > 0) this.guardCooldown--;
        if (this.isDeadOrDying()) return;
        this.tickRattle();
        this.tickThrust();
        this.tickCourtship();
        if (this.entityData.get(DATA_RATTLE) != this.rattleTicks) this.entityData.set(DATA_RATTLE, this.rattleTicks);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RattleCooldown", this.rattleCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RattleCooldown")) this.rattleCooldown = tag.getInt("RattleCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isHidden()) data.putBoolean("AmargaHidden", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.amargasaurus.colours",
                Component.translatable("variant.prehistoricreborn.amargasaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isRattling()) lines.add(Component.translatable("jade.prehistoricreborn.amargasaurus.rattling").withStyle(ChatFormatting.GOLD));
        if (this.entityData.get(DATA_THRUST) > 0) lines.add(Component.translatable("jade.prehistoricreborn.amargasaurus.thrust").withStyle(ChatFormatting.RED));
        if (data.getBoolean("AmargaHidden")) lines.add(Component.translatable("jade.prehistoricreborn.amargasaurus.hiding").withStyle(ChatFormatting.DARK_GREEN));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Amargasaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.AMARGASAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Amargasaurus baby = ModEntities.AMARGASAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Amargasaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAmargasaurusSpawnRules(EntityType<Amargasaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (from the Diplodocus' and Camarasaurus' recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.AMARGA_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.AMARGA_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.AMARGA_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_THREAT.get();
            case STOMP, STAGGER -> ModSounds.AMARGA_STEP.get();
            case CHIRP -> ModSounds.AMARGA_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    /** (No low rumble of its own: its ambient call, rationed.) */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return null;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.AMARGA_CALF.get() : ModSounds.AMARGA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.AMARGA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.AMARGA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.3F : 0.9F;
    }
}
