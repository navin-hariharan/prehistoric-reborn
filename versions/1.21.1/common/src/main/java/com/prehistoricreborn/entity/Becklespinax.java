package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.BecklespinaxConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
 * Becklespinax altispinax, "Beckles' spine" (named by Olshevsky in 1991 after Samuel Beckles, who found it in the
 * 1850s): an allosauroid from the Early Cretaceous Wealden of East Sussex, England (~140 million years ago), known only
 * from three back vertebrae with very tall neural spines - a short, tall sail or hump over the middle of its back. For a
 * century and a half the books called it "Megalosaurus dunkeri" or "Altispinax" (the "high spine") and drew it with
 * that sail. Built on the shared senses and AI (the Metriacanthosaurus' allosauroid frame and ridge display), a natural
 * predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The sail display</b>: side-on, the sail raised and flushed with blood, a hiss - small creatures scatter and a
 *       smaller predator squaring up to it backs down.</li>
 *   <li><b>The sun-warmed sail</b> (the sail as a radiator, the old idea): on a sunny day it basks side-on to the sun
 *       and, warmed, is faster and bites harder for a while; cold - at night, in the rain or the snow - and not warmed,
 *       it is sluggish.</li>
 *   <li><b>Sail duels</b>: two strange adults of its kind don't fight - they display, sail against sail, and the lesser
 *       one (smaller, weaker, colder) gives way and leaves.</li>
 * </ul>
 * Five colour schemes (Wealden, Altispinax - the old books' look -, Sunback, Battle and Weald Clay); a hatchling takes
 * a parent's. Male and female; never tamed.
 */
public class Becklespinax extends IndominusRex {

    /** Renderer scale: hips ~2 blocks up, ~10 blocks from snout to tail tip (the Metriacanthosaurus is 0.72). */
    public static final float BECKLE_MODEL_SCALE = 0.70F;
    /** The colour schemes, by variant id (textures/entity/becklespinax/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"wealden", "altispinax", "sunback", "battle", "weald_clay"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/becklespinax/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            FLUSH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_flush.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The sail's display flush (drawn translucent over the hide while the sail is raised; basking, a little of it). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** The sail raised (display / duel): synced for the model (the ridge stands up) and the flush layer. */
    private static final EntityDataAccessor<Boolean> DATA_SAIL = SynchedEntityData.defineId(Becklespinax.class, EntityDataSerializers.BOOLEAN);
    /** Basking (synced: the renderer flushes the sail a little as it warms). */
    private static final EntityDataAccessor<Boolean> DATA_BASK = SynchedEntityData.defineId(Becklespinax.class, EntityDataSerializers.BOOLEAN);
    private static final double DISPLAY_RANGE = 16.0D;
    private static final ResourceLocation WARM_SPEED = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "becklespinax_warm_speed");
    private static final ResourceLocation WARM_DAMAGE = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "becklespinax_warm_damage");
    /** How long the sun's warmth lasts after a bask (ticks: two in-game hours), and how long a bask takes. */
    private static final int WARM_TICKS = 2400;
    private static final int BASK_TICKS = 240;

    // ---- the sail display
    private int displayTicks;
    private int displayCooldown = 100;
    @Nullable
    private LivingEntity displayedAt;
    // ---- basking
    private int warmTicks;
    private int baskTicks;
    private int baskCheck = 200;
    // ---- sail duels
    @Nullable
    private Becklespinax duelFoe;
    private int duelTicks;
    private int duelCheck = 100;

    public Becklespinax(EntityType<? extends Becklespinax> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the deep head on its S-curved neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.6F, 4.6F);
        this.placePart("neck", 3.7F, 3.9F);
        this.placePart("tail_base", -2.8F, 2.6F);
        this.placePart("tail_mid", -4.6F, 2.3F);
        this.placePart("tail_tip", -7.0F, 2.1F);
    }

    public static AttributeSupplier.Builder createBecklespinaxAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Becklespinax";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.duelFoe != null) return name + " (sail duel)";
        if (this.isFrillFlared()) return name + " (sail display)";
        if (this.isBasking()) return name + " (basking)";
        if (this.warmTicks > 0) return name + " (sun-warmed)";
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SAIL, false);
        builder.define(DATA_BASK, false);
    }

    /** The sail raised (the model reads it as the "frill" channel: the ridge stands up and flushes). */
    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_SAIL);
    }

    public boolean isBasking() {
        return this.entityData.get(DATA_BASK);
    }

    @Override
    public float modelScale() {
        return BECKLE_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }




    // =========================================================================== the sail display

    public void sailDisplay(@Nullable LivingEntity at) {
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 10;
        this.displayCooldown = 400 + this.random.nextInt(300);
        this.displayedAt = at;
        this.playAction(IndominusAction.FRILL_DISPLAY);
        if (at != null) this.revealTo(at);
        ModLog.info("{} RAISES ITS SAIL{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        double r = DISPLAY_RANGE * this.sizeScale() / MODEL_SCALE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e))) {
            if (e instanceof IndominusRex d) {
                if (d.isAlly(this)) continue;
                if (d.isBaby() || d.isSmallDinosaur()) {
                    d.fleeFrom(this, 120);
                } else if (!d.isHerbivore() && d.getTarget() == this
                        && d.getBbWidth() * d.getBbHeight() * d.getMaxHealth() < this.getBbWidth() * this.getBbHeight() * this.getMaxHealth()) {
                    ModLog.info("{} backs down from {}'s sail display", ModLog.who(d), ModLog.who(this));
                    d.beginSubmit(this, 80, true);
                    d.ignoreTarget(this, 400);
                }
            } else if (e instanceof Animal a && a.getBbWidth() < 1.2F
                    && !(a instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 16, 7, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.8D);
            }
        }
    }

    /** Turns side-on to something (the sail shows broadside): to what it displays at, or to the sun when basking. */
    private void sideOnTo(double x, double z) {
        double yaw = Mth.atan2(z - this.getZ(), x - this.getX()) * Mth.RAD_TO_DEG - 90.0D;
        float side = (this.getId() & 1) == 0 ? 75.0F : -75.0F;
        this.setYBodyRot(Mth.approachDegrees(this.yBodyRot, (float) yaw + side, 6.0F));
        this.setYRot(this.yBodyRot);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.getBehaviourState() == IndominusState.THREAT) this.displayTicks = Math.max(this.displayTicks, 10);
        if (this.duelFoe != null) this.displayTicks = Math.max(this.displayTicks, 6);
        if (this.displayTicks > 0) {
            this.displayTicks--;
            LivingEntity at = this.duelFoe != null ? this.duelFoe : this.displayedAt;
            if (at != null && at.isAlive() && (this.isActionLocked() || this.duelFoe != null)) {
                this.sideOnTo(at.getX(), at.getZ());
                this.getLookControl().setLookAt(at, 30.0F, 30.0F);
            }
        }
        boolean on = this.displayTicks > 0 && this.isAlive() && !this.isBaby() && BecklespinaxConfig.sailDisplay();
        if (on != this.isFrillFlared()) this.entityData.set(DATA_SAIL, on);
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isAttacking() || this.isActionLocked() || this.isInWater()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        if (BecklespinaxConfig.sailDisplay() && this.displayCooldown <= 0 && target != this.displayedAt
                && dist > 8.0D * s && dist < 24.0D * s && this.quarryAware(target) && this.random.nextInt(3) == 0) {
            this.getNavigation().stop();
            this.sailDisplay(target);
            return true;
        }
        return false;
    }

    // =========================================================================== the sun-warmed sail

    /** Bright sun on it: day, no rain, open sky. */
    private boolean inSun() {
        return this.level().isDay() && !this.level().isRaining() && this.level().canSeeSky(this.blockPosition().above(2));
    }

    /** Cold: night, rain or snow, or a cold biome. */
    private boolean cold() {
        BlockPos p = this.blockPosition();
        return !this.level().isDay() || this.level().isRainingAt(p.above(2)) || this.level().getBiome(p).value().coldEnoughToSnow(p);
    }

    public boolean isWarmed() {
        return this.warmTicks > 0;
    }

    private void tickBask() {
        if (this.warmTicks > 0) this.warmTicks--;
        boolean enabled = BecklespinaxConfig.sunBasking() && !this.isBaby();
        if (this.baskTicks > 0) {
            if (!enabled || this.getTarget() != null || !this.inSun() || this.isInWater() || this.isRetreating()) {
                this.endBask(false);
            } else {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
                // broadside to the sun (east in the morning, west in the afternoon)
                long t = this.level().getDayTime() % 24000L;
                this.sideOnTo(this.getX() + (t < 6000L ? 10.0D : -10.0D), this.getZ());
                if (--this.baskTicks <= 0) this.endBask(true);
            }
        } else if (enabled && --this.baskCheck <= 0) {
            this.baskCheck = 200 + this.random.nextInt(200);
            if (this.warmTicks < WARM_TICKS / 3 && this.getTarget() == null && !this.isSleeping() && !this.isInWater() && this.inSun()
                    && this.random.nextInt(2) == 0) {
                this.baskTicks = BASK_TICKS;
                this.entityData.set(DATA_BASK, true);
                ModLog.info("{} BASKS side-on to the sun, warming its sail", ModLog.who(this));
            }
        }
        // warmed: quicker and stronger; cold and not warmed: sluggish
        if (this.tickCount % 20 != 0) return;
        double speed = !enabled ? 0.0D : this.isWarmed() ? 0.15D : this.cold() ? -0.15D : 0.0D;
        this.setModifier(Attributes.MOVEMENT_SPEED, WARM_SPEED, speed);
        this.setModifier(Attributes.ATTACK_DAMAGE, WARM_DAMAGE, enabled && this.isWarmed() ? 0.2D : 0.0D);
    }

    private void endBask(boolean warmed) {
        this.baskTicks = 0;
        this.entityData.set(DATA_BASK, false);
        if (warmed) {
            this.warmTicks = WARM_TICKS;
            ModLog.info("{} is WARMED by the sun (quicker, stronger)", ModLog.who(this));
            if (!this.isActionLocked()) this.playAction(IndominusAction.STRETCH_NECK);
        }
    }

    private void setModifier(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, ResourceLocation id, double amount) {
        AttributeInstance inst = this.getAttribute(attr);
        if (inst == null) return;
        AttributeModifier old = inst.getModifier(id);
        if (old != null && old.amount() == amount) return;
        inst.removeModifier(id);
        if (amount != 0.0D) inst.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    // =========================================================================== sail duels

    /** How impressive its sail is now: size and health, and a warm sail flushes brighter. */
    private double sailScore() {
        return this.getScale() * (this.getHealth() / this.getMaxHealth()) * (this.isWarmed() ? 1.25D : 1.0D)
                * (0.85D + 0.3D * this.random.nextDouble());
    }

    private void tickDuel() {
        Becklespinax foe = this.duelFoe;
        if (foe != null) {
            if (!foe.isAlive() || foe.duelFoe != this || this.distanceToSqr(foe) > 32.0D * 32.0D || this.getTarget() != null && this.getTarget() != foe) {
                this.duelFoe = null;
                return;
            }
            this.getNavigation().stop();
            if (--this.duelTicks > 0) return;
            // the display bout is over: the lesser sail gives way
            this.duelFoe = null;
            foe.duelFoe = null;
            Becklespinax winner = this.sailScore() >= foe.sailScore() ? this : foe;
            Becklespinax loser = winner == this ? foe : this;
            ModLog.info("{} WINS the sail duel - {} gives way", ModLog.who(winner), ModLog.who(loser));
            if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
            loser.beginSubmit(winner, 100, true);
            loser.fleeFrom(winner, 160);
            return;
        }
        if (--this.duelCheck > 0) return;
        this.duelCheck = 100 + this.random.nextInt(60);
        if (!BecklespinaxConfig.sailDuels() || this.isBaby() || this.getTarget() != null || this.isSleeping() || this.isRetreating()) return;
        for (Becklespinax other : this.level().getEntitiesOfClass(Becklespinax.class, this.getBoundingBox().inflate(20.0D, 6.0D, 20.0D),
                o -> o != this && o.isAlive() && !o.isBaby() && this.isSameSpecies(o) && !o.isClanmate(this) && o.duelFoe == null
                        && o.getTarget() == null)) {
            if (!this.hasLineOfSight(other)) continue;
            if (this.tryCourt(other)) return;
            ModLog.info("{} challenges {} to a SAIL DUEL", ModLog.who(this), ModLog.who(other));
            for (Becklespinax b : new Becklespinax[]{this, other}) {
                b.duelFoe = b == this ? other : this;
                b.duelTicks = 70;
                if (b.isSleeping()) b.wakeUp();
                b.endBask(false);
                b.sailDisplay(b.duelFoe);
            }
            this.playSound(ModSounds.BECKLE_THREAT.get(), 2.5F, this.getVoicePitch());
            return;
        }
    }

    /** Strangers of its kind are met with the sail duel, not fought. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.baskTicks > 0) this.endBask(false);
        return r;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickBask();
        this.tickDuel();
        this.tickDisplay();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BeckleWarm", this.warmTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.warmTicks = tag.getInt("BeckleWarm");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isWarmed()) data.putBoolean("BeckleWarm", true);
        else if (!this.isBaby() && BecklespinaxConfig.sunBasking() && this.cold()) data.putBoolean("BeckleCold", true);
        if (this.duelFoe != null) data.putBoolean("BeckleDuel", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.colours",
                Component.translatable("variant.prehistoricreborn.becklespinax." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("BeckleDuel")) lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.duel").withStyle(ChatFormatting.YELLOW));
        else if (this.isFrillFlared()) lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.display").withStyle(ChatFormatting.RED));
        if (this.isBasking()) lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.basking").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("BeckleWarm")) lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.warm").withStyle(ChatFormatting.GOLD));
        else if (data.getBoolean("BeckleCold")) lines.add(Component.translatable("jade.prehistoricreborn.becklespinax.cold").withStyle(ChatFormatting.AQUA));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return BecklespinaxConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return BecklespinaxConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return BecklespinaxConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return BecklespinaxConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return BecklespinaxConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return BecklespinaxConfig.armor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Becklespinax other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.BECKLESPINAX_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Becklespinax baby = ModEntities.BECKLESPINAX.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Becklespinax m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkBecklespinaxSpawnRules(EntityType<Becklespinax> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Metriacanthosaurus' and Allosaurus' recordings, its own pitch)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.BECKLE_CHIRP.get() : ModSounds.BECKLE_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP, POUNCE, TEAR -> ModSounds.BECKLE_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.BECKLE_CHIRP.get() : ModSounds.BECKLE_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.BECKLE_CHIRP.get() : ModSounds.BECKLE_AMBIENT.get();
            case RUMBLE, SNIFF -> ModSounds.BECKLE_GROWL.get();
            case STOMP, STAGGER -> ModSounds.BECKLE_STEP.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.BECKLE_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.BECKLE_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.BECKLE_CHIRP.get();
        return this.isBasking() ? ModSounds.BECKLE_GROWL.get() : ModSounds.BECKLE_AMBIENT.get();   // a contented rumble in the sun
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.BECKLE_CHIRP.get() : ModSounds.BECKLE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BECKLE_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.BECKLE_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
