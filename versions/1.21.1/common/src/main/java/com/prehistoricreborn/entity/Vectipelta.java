package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Vectipelta barretti, the spiky armoured dinosaur of the Early Cretaceous Wessex Formation of the Isle of Wight (named
 * in 2023 by Pond et al., after the palaeontologist Paul Barrett; "Vectis" + "pelta": the Wight shield) - on the shared
 * herbivore brain ({@link HerbivoreDinosaur}: grazing, keeping watch, defending its calves, imprinting) and the shared
 * quadruped rig (QuadrupedModel). A small ankylosaur (~4 m, about half the length of the mod's Ankylosaurus) with the
 * build of the Wealden armoured dinosaurs: long hind legs, the back sloping to the shoulders, tall blade-like spikes
 * over the shoulders and down the flanks, a sacral shield over the hips and a long spiked tail WITHOUT a club. Its own:
 * <ul>
 *   <li><b>Blade spikes that cut back</b> (its spikes are "more blade-like and recurved" than Polacanthus'): whatever
 *       bites or claws at it up close is cut by them - it is hurt, and a creature bleeds (laceration) - and more so when
 *       it is crouched with the spikes turned out.</li>
 *   <li><b>The sacral shield</b> (a single sheet of fused armour over the hips, as in Polacanthus and its closest relative
 *       Dongyangopelta): blows that land on the hips from behind or above are blunted most; arrows glance off the
 *       armour; the soft belly is its weak spot.</li>
 *   <li><b>The defensive crouch</b> (modern ankylosaur reconstructions: it drops and clamps down rather than run): with a
 *       predator close, threatening it or fighting it - or a blast nearby - it presses its belly to the ground with the
 *       spikes out: slow, hard to hurt, no belly to get at, and impossible to flip.</li>
 *   <li><b>Flipped</b>: standing, a big predator (twice its size) can roll it onto its back - helpless for a few
 *       seconds, legs in the air, its belly taking double damage - until it heaves itself upright.</li>
 *   <li><b>No tail club - a spiked tail and a spiked flank</b>: the long tail, edged with flat blades, SWIPES what is
 *       behind and beside its hindquarters (a cut that bleeds, deepening with each hit); something right beside it gets
 *       the FLANK SWING ({@link VectipeltaSwing}): the whole body thrown sideways, the shoulder and flank blades driven
 *       into it.</li>
 *   <li>A low browser of the Wessex floodplain's ferns and shrubs (ground plants and low leaves, about 2 blocks up);
 *       lives alone or in a small group (up to 3 adults); it stands its ground against noises (STAND_GROUND), it does
 *       not run; it isn't territorial. Not a pet, not a mount.</li>
 *   <li>Four colour schemes from its world: Wessex, Chilton (Chilton Chine, where it was found), Fernbrake and Ashbed;
 *       a calf takes a parent's.</li>
 * </ul>
 * The voice: the library's vectipelta recordings are byte-for-byte the Ankylosaurus', so every sound is varied from
 * them (pitched up, EQ'd brighter, layered: tools/sound_tools/library_sounds.py) to sound like a smaller animal.
 */
public class Vectipelta extends HerbivoreDinosaur {

    /** Renderer scale: ~4.2 blocks from the beak to the tail tip, ~1.25 blocks to the top of the back, ~1.6 to the spike tips. */
    public static final float VECTI_MODEL_SCALE = 0.5F;
    public static final String[] VARIANT_NAMES = {"wessex", "chilton", "fernbrake", "ashbed"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_CROUCH = SynchedEntityData.defineId(Vectipelta.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FLIPPED = SynchedEntityData.defineId(Vectipelta.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation CROUCH_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "vectipelta_crouch");
    /** Entity events (vanilla's are all >= 0): a flank swing to its left or right. */
    private static final byte EVENT_SWING_LEFT = -44, EVENT_SWING_RIGHT = -45;
    /** The tail's reach (blocks from its centre in model-scale units: x sizeScale / MODEL_SCALE) and the arc behind it. */
    private static final double SWING_REACH = 7.2D;
    private static final float SWING_ARC = 110.0F;
    /** The flank swing's reach out to the side (blocks, adult) and the arc either side it covers. */
    private static final double FLANK_REACH = 1.9D;
    /** How high under it a blow counts as striking the belly (blocks, adult). */
    private static final double BELLY_HEIGHT = 0.45D;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/vectipelta/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the defensive crouch
    private int crouchTicks;
    private int predatorScan;
    private boolean predatorClose;
    // ---- on its back
    private int flippedTicks;
    private int flipCooldown;
    // ---- the spikes cutting back
    private int lastSpikedId = -1;
    private int lastSpikedTick = -100;
    // ---- the flank swing (ticked on the server and, for the animation, on the client)
    private int swingTicks = -1;
    private int swingSide = 1;
    private int swingCooldown;
    private float swingYaw;
    @Nullable
    private LivingEntity swingTarget;
    // ---- client: eased amounts for the renderer (the crouch, the roll onto its back)
    public float crouchAnim, crouchAnimO, flipAnim, flipAnimO;

    public Vectipelta(EntityType<? extends Vectipelta> type, Level level) {
        super(type, level);
        this.xpReward = 25;
        // the small head held low, the short neck, the long spiked tail (adult offsets, x0.42 in game)
        this.placePart("head", 3.4F, 1.1F);
        this.placePart("neck", 2.3F, 1.8F);
        this.placePart("tail_base", -2.4F, 1.95F);
        this.placePart("tail_mid", -3.8F, 1.65F);
        this.placePart("tail_tip", -5.3F, 1.5F);
    }

    public static AttributeSupplier.Builder createVectipeltaAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CROUCH, false);
        builder.define(DATA_FLIPPED, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FlippedGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Vectipelta";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFlipped()) return name + " (on its back)";
        if (this.isCrouched()) return name + " (crouched)";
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
        return VECTI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Adult-relative size (1 for a grown animal). */
    private float k() {
        return this.sizeScale() / VECTI_MODEL_SCALE;
    }

    /** No arms to swipe with: it fights with its tail and its spiked flank. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** Crouched over its belly, the spikes out (synced: the renderer presses the body to the ground). */
    public boolean isCrouched() {
        return this.entityData.get(DATA_CROUCH);
    }

    /** Rolled onto its back by a predator (synced: the renderer rolls the model over). */
    public boolean isFlipped() {
        return this.entityData.get(DATA_FLIPPED);
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    /** Not territorial: it ignores players who leave it alone. */
    @Override
    public boolean territorial() {
        return false;
    }

    /** A low browser of ferns and shrubs: ground plants and low leaves (the measured feeding envelope does the rest). */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    @Override
    public int browseReach() {
        return 2;
    }

    /** Alone or in a small group. */
    @Override
    public int maxHerdSize() {
        return IndominusConfig.vectiGroupSize();
    }

    @Override
    public double herdRadius() {
        return 10.0D;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.MOSS_BLOCK) || stack.is(Items.OAK_LEAVES)
                || stack.is(Items.SPRUCE_LEAVES) || stack.is(Items.AZALEA_LEAVES);
    }

    /**
     * Would a hungry predator take it? A calf, yes. An adult in its spikes hardly ever: only on its back, badly hurt, or
     * alone with a starving hunter well over twice its size - and never while it is crouched (nothing to get hold of).
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isFlipped()) return true;
        if (this.isBaby()) return super.isQuarryFor(predator);
        if (this.getHealth() < this.getMaxHealth() * 0.35F) return true;
        if (this.isCrouched()) return false;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        return theirs >= mine * 2.5F && predator.isHungry() && this.herdSize(20.0D) <= 1;
    }

    // =========================================================================== the armour, the shield, the spikes

    /**
     * Where the blow landed: the belly (struck from underneath while it stands, or anywhere while it is on its back), the
     * sacral shield (from behind or above the hips) or the armour. Damage that ignores armour is unaffected.
     */
    private float armourFactor(DamageSource source) {
        if (this.isFlipped()) return 2.0F;
        Vec3 from = source.getSourcePosition();
        if (from == null || source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_FALL)) return 1.0F;
        double dx = from.x - this.getX();
        double dz = from.z - this.getZ();
        boolean under = from.y < this.getY() + BELLY_HEIGHT * this.k() && dx * dx + dz * dz < Mth.square(this.getBbWidth() * 0.6D);
        if (under && !this.isCrouched()) return 1.6F;                         // the soft belly
        if (this.isBaby()) return 0.9F;                                       // (a calf's armour has not grown)
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return 0.35F;            // arrows glance off the armour
        float f = this.isCrouched() ? 0.55F : 0.75F;
        // the sacral shield: from behind the hips (and from above)
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double back = dx * Mth.sin(yaw) - dz * Mth.cos(yaw);                // + behind the animal
        boolean above = from.y > this.getY() + this.getBbHeight() * 1.1D;
        if (back > this.getBbWidth() * 0.3D || above) f *= 0.7F;
        return f;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        float factor = this.armourFactor(source);
        boolean deflected = factor <= 0.35F && source.is(DamageTypeTags.IS_PROJECTILE);
        if (factor > 1.0F) ModLog.debug("{} struck on the BELLY ({}x)", ModLog.who(this), ModLog.num(factor, 1));
        boolean result = super.hurt(source, amount * factor);
        if (deflected) {
            this.level().playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.8D, this.getZ(), SoundEvents.SHIELD_BLOCK,
                    SoundSource.NEUTRAL, 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        if (!result || !this.isAlive()) return result;
        if (this.isFlipped()) this.flippedTicks = Math.max(20, this.flippedTicks - 4);     // it struggles harder
        if (factor <= 1.0F && IndominusConfig.vectiSpikes()) this.spikesCutBack(source, amount);
        Entity attacker = source.getEntity();
        if (attacker instanceof IndominusRex predator && this.canBeFlippedBy(predator)) {
            float chance = 0.12F;
            if (predator.killsOnSight()) chance += 0.15F;                    // the lab hybrids work out the weak spot
            if (this.isExhausted() || this.getHealth() < this.getMaxHealth() * 0.4F) chance += 0.15F;
            if (this.random.nextFloat() < chance) this.flip(predator);
        }
        if (attacker instanceof LivingEntity l && (!(l instanceof IndominusRex r) || !r.isHerbivore()) && !this.isFriend(l)
                && IndominusConfig.vectiCrouch()) {
            this.crouchTicks = Math.max(this.crouchTicks, 80);
        }
        return result;
    }

    /** A bite or a blow up close (not at the belly): the blade spikes cut the attacker back - deeper when it is crouched. */
    private void spikesCutBack(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof LivingEntity a) || source.getDirectEntity() != a || a == this || source.is(DamageTypes.THORNS)) return;
        if (a instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (this.distanceTo(a) > 3.0D + this.getBbWidth() + a.getBbWidth()) return;               // (melee reach only)
        if (a.getId() == this.lastSpikedId && this.tickCount - this.lastSpikedTick < 10) return;
        this.lastSpikedId = a.getId();
        this.lastSpikedTick = this.tickCount;
        float dmg = (float) IndominusConfig.vectiSpikeDamage() + Math.min(5.0F, amount * 0.2F);
        if (this.isCrouched()) dmg *= 1.4F;
        if (this.isBaby()) dmg *= 0.25F;
        if (dmg <= 0.0F) return;
        ModLog.info("{} - {} is cut on the BLADE SPIKES ({})", ModLog.who(this), ModLog.who(a), ModLog.num(dmg, 1));
        a.hurt(this.damageSources().thorns(this), dmg);
        if (a.isAlive() && !(a instanceof Player) && !this.isBaby() && IndominusConfig.vectiSpikesBleed()) {
            a.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);       // torn on the blades: it bleeds
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, a.getX(), a.getY() + a.getBbHeight() * 0.5D, a.getZ(), 4, 0.2D, 0.2D, 0.2D, 0.1D);
        }
    }

    // =========================================================================== on its back

    private boolean canBeFlippedBy(IndominusRex predator) {
        if (!IndominusConfig.vectiCanBeFlipped() || this.isBaby() || this.isFlipped() || this.flipCooldown > 0) return false;
        if (predator.isHerbivore() || predator.isBaby() || this.isSameSpecies(predator)) return false;
        if (this.isCrouched() && !this.isExhausted()) return false;           // pressed to the ground: nothing to get under
        float mine = this.getBbWidth() * this.getBbHeight();
        return predator.getBbWidth() * predator.getBbHeight() >= mine * 2.0F;
    }

    /** Rolled onto its back: helpless for a few seconds, legs in the air, its soft belly exposed. */
    public void flip(@Nullable LivingEntity by) {
        if (this.isFlipped()) return;
        ModLog.info("{} is FLIPPED onto its back{}", ModLog.who(this), by == null ? "" : " by " + ModLog.who(by));
        this.flippedTicks = 70 + this.random.nextInt(40);
        this.entityData.set(DATA_FLIPPED, true);
        this.crouchTicks = 0;
        this.endSwing();
        this.getNavigation().stop();
        this.playAction(IndominusAction.STAGGER);
    }

    private void tickFlipped() {
        if (this.flipCooldown > 0) this.flipCooldown--;
        if (!this.isFlipped()) return;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (this.flippedTicks % 30 == 0 && !this.isActionLocked()) this.playAction(IndominusAction.HISS);
        if (--this.flippedTicks <= 0 || this.isInWater()) {
            ModLog.info("{} heaves itself back onto its feet", ModLog.who(this));
            this.entityData.set(DATA_FLIPPED, false);
            this.flipCooldown = 300;
            this.playAction(IndominusAction.GET_UP);
        }
    }

    // =========================================================================== the defensive crouch

    private void tickCrouch() {
        if (--this.predatorScan <= 0) {
            this.predatorScan = 10;
            this.predatorClose = !this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(8.0D, 3.0D, 8.0D),
                    this::isPredator).isEmpty();
        }
        boolean wanted = IndominusConfig.vectiCrouch() && !this.isBaby() && !this.isFlipped() && !this.isSleeping() && !this.isInWater()
                && (this.predatorClose || this.getBehaviourState() == IndominusState.THREAT
                || this.getTarget() instanceof IndominusRex t && !t.isHerbivore());
        if (wanted) this.crouchTicks = Math.max(this.crouchTicks, 40);
        if (this.crouchTicks > 0) this.crouchTicks--;
        boolean crouched = this.crouchTicks > 0 && !this.isFlipped() && !this.isInWater();
        if (crouched != this.isCrouched()) {
            if (crouched) ModLog.info("{} CROUCHES - belly to the ground, spikes out", ModLog.who(this));
            this.entityData.set(DATA_CROUCH, crouched);
        }
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean slowed = speed.hasModifier(CROUCH_ID);
            if (crouched && !slowed) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(CROUCH_ID, -0.65D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!crouched && slowed) {
                speed.removeModifier(CROUCH_ID);
            }
        }
    }

    // =========================================================================== the spiked tail

    /** Is it within the sweep of the tail: round the hind quarters and the sides (the tail swipes sideways)? */
    @Override
    public boolean canWhip(LivingEntity target) {
        double reach = SWING_REACH * this.sizeScale() / MODEL_SCALE;
        return target.isAlive() && !this.isFlipped() && this.inArc(target, SWING_REACH, SWING_ARC, true)
                && this.distanceTo(target) < reach + target.getBbWidth() * 0.5D
                && Math.abs(target.getY() - this.getY()) < 3.0D * this.k();
    }

    /**
     * The tail swipe lands: the blades along its edges rake everything in the sweep - cut, thrown aside, bleeding. The
     * head shove (the shared HEADBUTT up close) is only a shove: it has a small head and no horns.
     */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying() || this.isFlipped()) return;
        if (action == IndominusAction.TAIL_WHIP) {
            double reach = SWING_REACH * this.sizeScale() / MODEL_SCALE + 1.0D;
            AABB area = this.getBoundingBox().inflate(reach, 1.5D, reach);
            List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != this && e.isAlive() && (e == target || this.isHuntable(e)) && !(e instanceof Vectipelta)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
            for (LivingEntity e : hits) {
                if (!this.canWhip(e)) continue;
                ModLog.info("{} SPIKED TAIL hits {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 1.3F, 1.6F);
                if (e.isAlive() && !this.isBaby()) {
                    Vec3 side = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
                    if (side.lengthSqr() > 1.0E-4D) side = side.normalize();
                    e.push(side.x * 0.4D, 0.25D, side.z * 0.4D);
                    e.hurtMarked = true;
                    this.bleed(e);
                }
            }
            return;
        }
        if (action == IndominusAction.HEADBUTT) {
            if (target != null && target.isAlive() && this.inArc(target, 4.0D, 55.0F, false)
                    && this.distanceTo(target) < 1.6D * this.k() + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 0.6F, 1.0F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    private void bleed(LivingEntity e) {
        if (!IndominusConfig.vectiSpikesBleed()) return;
        MobEffectInstance old = e.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120 + 40 * lvl, lvl), this);
    }

    // =========================================================================== the flank swing

    /** Which side of it the target is on, if it is beside the flank within the swing's reach: +1 left, -1 right, 0 not. */
    public int flankSideOf(LivingEntity target) {
        if (!target.isAlive() || this.isFlipped()) return 0;
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = dx * Mth.cos(yaw) + dz * Mth.sin(yaw);                 // + its left
        double fwd = -dx * Mth.sin(yaw) + dz * Mth.cos(yaw);                 // + ahead
        double reach = this.getBbWidth() * 0.5D + FLANK_REACH * this.k() + target.getBbWidth() * 0.5D;
        if (Math.abs(left) > reach || Math.abs(fwd) > 1.4D * this.k() + target.getBbWidth() * 0.5D) return 0;
        if (Math.abs(left) < this.getBbWidth() * 0.25D) return 0;           // (under it / ahead / behind: not beside)
        if (Math.abs(target.getY() - this.getY()) > 2.0D * this.k()) return 0;
        return left > 0.0D ? 1 : -1;
    }

    /** Throws its body sideways into what is beside it (server): {@link VectipeltaSwing#DURATION} ticks, planted. */
    public void flankSwing(@Nullable LivingEntity target, int side) {
        if (this.level().isClientSide() || this.swingTicks >= 0 || this.isFlipped() || this.isDeadOrDying()
                || !IndominusConfig.vectiFlankSwing()) return;
        this.swingTicks = 0;
        this.swingSide = side >= 0 ? 1 : -1;
        this.swingTarget = target;
        this.swingYaw = this.getYRot();
        this.yBodyRot = this.swingYaw;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, this.swingSide > 0 ? EVENT_SWING_LEFT : EVENT_SWING_RIGHT);
        SoundEvent grunt = this.soundFor(IndominusAction.TAIL_WHIP);
        if (grunt != null) this.playSound(grunt, this.volumeFor(IndominusAction.TAIL_WHIP), this.getVoicePitch());
        ModLog.info("{} FLANK SWING to the {}{}", ModLog.who(this), this.swingSide > 0 ? "left" : "right",
                target == null ? "" : " at " + ModLog.who(target));
        this.useStamina(6.0F);
        this.swingCooldown = VectipeltaSwing.DURATION + 14 + this.random.nextInt(12) + (this.isExhausted() ? 30 : 0);
    }

    public boolean isFlankSwinging() {
        return this.swingTicks >= 0;
    }

    /** Client: progress 0..1 of the swing being drawn (-1: none), and its side. */
    public float swingProgress(float partialTick) {
        return this.swingTicks < 0 ? -1.0F : Math.min(1.0F, (this.swingTicks + partialTick) / VectipeltaSwing.DURATION);
    }

    public int swingSide() {
        return this.swingSide;
    }

    private void tickFlankSwing() {
        if (this.swingCooldown > 0) this.swingCooldown--;
        if (this.swingTicks < 0) return;
        if (this.isFlipped() || this.isDeadOrDying()) {
            this.endSwing();
            return;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        this.setYRot(this.swingYaw);
        this.yBodyRot = this.swingYaw;
        float t0 = (float) this.swingTicks / VectipeltaSwing.DURATION;
        float t1 = (this.swingTicks + 1.0F) / VectipeltaSwing.DURATION;
        if (VectipeltaSwing.strikesBetween(t0, t1)) this.strikeFlank();
        if (++this.swingTicks > VectipeltaSwing.DURATION) this.endSwing();
    }

    private void endSwing() {
        this.swingTicks = -1;
        this.swingTarget = null;
    }

    /** The blow: everything beside it on that side (its target, its enemies) gets the shoulder and flank blades. */
    private void strikeFlank() {
        double reach = FLANK_REACH * this.k() + this.getBbWidth();
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 1.0D, reach),
                e -> e != this && e.isAlive() && !(e instanceof Vectipelta) && !this.isFriend(e)
                        && (e == this.swingTarget || e == this.getTarget() || this.isHuntable(e))
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, this.isBaby() ? 0.4F : 0.9F, this.isBaby() ? 1.5F : 1.05F);
        for (LivingEntity e : near) {
            if (this.flankSideOf(e) != this.swingSide) continue;
            ModLog.info("{} FLANK SPIKES hit {}", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 1.1F, 0.0F);
            if (!e.isAlive() || this.isBaby()) continue;
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            double lx = Mth.cos(yaw) * this.swingSide, lz = Mth.sin(yaw) * this.swingSide;      // out to that side
            e.knockback(1.2F, -lx, -lz);
            e.hurtMarked = true;
            this.bleed(e);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.15D);
            }
        }
    }

    @Override
    public boolean isAttacking() {
        return super.isAttacking() || this.swingTicks >= 0;
    }

    @Override
    public boolean isActionLocked() {
        return super.isActionLocked() || this.swingTicks >= 0 && !this.level().isClientSide();
    }

    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (this.isFlipped()) return;
        super.startAttack(action, target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SWING_LEFT || id == EVENT_SWING_RIGHT) {
            this.swingTicks = 0;
            this.swingSide = id == EVENT_SWING_LEFT ? 1 : -1;
            return;
        }
        super.handleEntityEvent(id);
    }

    /** In a fight: something beside it gets the flank swing (the shared fight goal does the tail and the rest). */
    private void tickFight() {
        LivingEntity t = this.getTarget();
        if (t == null || this.isBaby() || this.isFlipped() || this.swingCooldown > 0 || this.isAttacking() || this.isActionLocked()
                || !IndominusConfig.vectiFlankSwing()) return;
        int side = this.flankSideOf(t);
        if (side != 0 && this.hasLineOfSight(t)) this.flankSwing(t, side);
    }

    // =========================================================================== sounds it hears

    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || this.isBaby() || !IndominusConfig.vectiCrouch()) return;
        double d = this.position().distanceTo(pos);
        if (kind == SoundKind.EXPLOSION && d < 24.0D) this.crouchTicks = Math.max(this.crouchTicks, 100);   // it clamps down
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.crouchAnimO = this.crouchAnim;
        this.flipAnimO = this.flipAnim;
        this.crouchAnim = Mth.approach(this.crouchAnim, this.isCrouched() ? 1.0F : 0.0F, 0.1F);
        this.flipAnim = Mth.approach(this.flipAnim, this.isFlipped() ? 1.0F : 0.0F, this.isFlipped() ? 0.12F : 0.06F);
        if (this.level().isClientSide() && this.swingTicks >= 0 && ++this.swingTicks > VectipeltaSwing.DURATION) this.swingTicks = -1;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickFlipped();
        this.tickCrouch();
        this.tickFlankSwing();
        this.tickFight();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.vectiNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.vectiMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.vectiAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.vectiArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Vectipelta && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Vectipelta;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Vectipelta other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.VECTIPELTA_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Vectipelta baby = ModEntities.VECTIPELTA.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Vectipelta v && this.random.nextBoolean() ? v.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkVectipeltaSpawnRules(EntityType<Vectipelta> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Flipped", this.isFlipped() ? this.flippedTicks : 0);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.flippedTicks = tag.getInt("Flipped");
        if (this.flippedTicks > 0) this.entityData.set(DATA_FLIPPED, true);
    }

    // =========================================================================== sounds (varied from the shared recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        boolean calf = this.isBaby();
        return switch (action) {
            case ROAR -> calf ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> calf ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_ATTACK.get();
            case STARTLE, HISS, SNARL, FRILL_DISPLAY -> calf ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_THREAT.get();
            case STOMP, STAGGER, GET_UP -> ModSounds.VECTI_STEP.get();
            case CHIRP -> ModSounds.VECTI_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> calf ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.2F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 1.4F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.VECTI_CALF.get() : ModSounds.VECTI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VECTI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.4F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.VECTI_STEP.get();
    }

    // =========================================================================== goals

    /** On its back: nothing else moves it (no walking, no turning, no swinging) until it heaves itself over. */
    static final class FlippedGoal extends Goal {
        private final Vectipelta rex;

        FlippedGoal(Vectipelta rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.rex.isFlipped();
        }

        @Override
        public void start() {
            this.rex.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.rex.getNavigation().stop();
        }
    }
}
