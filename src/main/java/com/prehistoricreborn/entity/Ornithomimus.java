package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.GallimimusPaceGoal;
import com.prehistoricreborn.entity.ai.GallimimusSnapGoal;
import com.prehistoricreborn.entity.ai.OrnithomimusForageGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ornithomimus edmontonicus / velox, the "bird mimic" of the Late Cretaceous of western North America (the Horseshoe
 * Canyon and Dinosaur Park formations of Alberta, the Denver Formation of Colorado): about 3.8 m long and 170 kg - a
 * smaller, lighter cousin of the Gallimimus - with a small, toothless, pointed beak, very big eyes, a long neck, long
 * arms with long hands, and long legs (the tibia a fifth longer than the femur: one of the fastest dinosaurs). Its
 * fossils keep the feathers: a shaggy coat at every age, and on the adults wing-like fans of vaned feathers on the
 * forearms (pennibrachia: Zelenitsky et al. 2012 - most likely for display, since the young had none), ostrich-like
 * tail plumes and bare legs from mid-thigh down (Van der Reest et al. 2016). It ate a bit of everything: plants, seeds,
 * fruit, insects, eggs and small animals.
 * <p>
 * Built on the Gallimimus (its flock, the stampede that turns together, the leaps, the alarm, the kick) and made its own:
 * <ul>
 *   <li><b>Small, skittish flocks</b> (Jurassic World Evolution 3: social groups of 6-7, "skittish"): up to 7 keep
 *       together; it sees a hunter coming from further off than any other plant-eater (its huge eyes) - and runs.</li>
 *   <li><b>The swerving escape</b>: faster still than the Gallimimus, and nimbler. Its flock wheels twice as often and
 *       harder, and with a hunter close behind each one jinks aside with a sideways hop.</li>
 *   <li><b>The wing display</b> (the adults' pennibrachia): a male courts a female by spreading and fluttering his
 *       arm fans and calling; cornered, it flings its wings open at the attacker - and then kicks.</li>
 *   <li><b>The cornered kick</b>: run down with nowhere to go, it turns on the hunter, wings spread, and lashes out with a
 *       long leg - then bolts again. It never picks a fight with a player otherwise.</li>
 *   <li><b>An omnivore with a beak</b> ({@link OrnithomimusForageGoal}): it runs down and pecks up chickens, rabbits,
 *       frogs and "bugs" (silverfish, endermites), snaps up dropped eggs, raids turtle nests and pecks the berries
 *       off sweet-berry bushes - as well as grazing like the Gallimimus.</li>
 *   <li>No racing riders (that's the Gallimimus' thing), not tameable, not a mount; a chick imprints on whoever
 *       hatches it. The chicks have only down - no arm fans.</li>
 *   <li>Four skins, all feathered as the fossils are: Alberta, Pied, Dusk and Badlands.</li>
 * </ul>
 */
public class Ornithomimus extends Gallimimus {

    /** Renderer scale: hips ~1.3 blocks up, the head ~2.5 blocks up, ~4.7 blocks from beak to tail tip. */
    public static final float ORNI_MODEL_SCALE = 0.45F;
    public static final String[] VARIANT_NAMES = {"alberta", "pied", "dusk", "badlands"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Ornithomimus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ornithomimus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ornithomimus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the display
    private int displayTicks;
    private int displayCooldown = 200;
    // ---- cornered
    private int corneredTicks;
    private int corneredCooldown;
    @Nullable
    private LivingEntity corneredBy;
    // ---- the jink
    private int jinkCooldown;

    public Ornithomimus(EntityType<? extends Ornithomimus> type, Level level) {
        super(type, level);
        this.xpReward = 6;
        // the small head high on the long neck, the plumed tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.0F, 4.4F);
        this.placePart("neck", 3.3F, 3.4F);
        this.placePart("tail_base", -1.7F, 2.4F);
        this.placePart("tail_mid", -3.6F, 2.3F);
        this.placePart("tail_tip", -5.5F, 2.2F);
    }

    public static AttributeSupplier.Builder createOrnithomimusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)          // faster still than the Gallimimus (0.40)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no racing riders (the Gallimimus'), and its own forager replaces the bug-snapping
        this.goalSelector.removeAllGoals(g -> g instanceof GallimimusPaceGoal || g instanceof GallimimusSnapGoal);
        this.goalSelector.addGoal(7, new OrnithomimusForageGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Ornithomimus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) return name + " (wing display)";
        if (this.isStampeding()) return name + " (fleeing)";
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
        return ORNI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Smaller and lighter than the Gallimimus: it turns and jinks harder still. */
    @Override
    public float turnAgility() {
        return this.isBaby() ? 1.2F : 2.6F;
    }

    // =========================================================================== the herbivore hooks

    /** Small, skittish flocks (JWE3: groups of 6-7). */
    @Override
    public int maxHerdSize() {
        return 7;
    }

    @Override
    public double herdRadius() {
        return 10.0D;
    }

    /** The biggest eyes of any plant-eater here: it sees a hunter coming from far off. */
    @Override
    public double watchRange() {
        return 36.0D;
    }

    /** An omnivore: plant food and seeds (the Gallimimus'), berries, eggs - and meat. (Also what it breeds on.) */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.CHICKEN) || stack.is(Items.RABBIT)
                || stack.is(Items.TURTLE_EGG) || stack.is(Items.COD);
    }

    // =========================================================================== the swerving escape

    /** The flock wheels twice as often as the Gallimimus'. */
    @Override
    protected int headingTicks() {
        return IndominusConfig.orniSwerve() ? 12 + this.random.nextInt(12) : super.headingTicks();
    }

    @Override
    protected float veerDegrees() {
        return IndominusConfig.orniSwerve() ? 30.0F + this.random.nextFloat() * 35.0F : super.veerDegrees();
    }

    /** With the hunter close behind, each swerve is a sideways hop - a jink it can't follow. */
    @Override
    protected void onSwerve(float veer) {
        if (!IndominusConfig.orniSwerve() || this.isBaby() || !this.onGround() || this.jinkCooldown > 0 || this.isInWater()) return;
        Vec3 threat = this.threatPos();
        if (threat == null || this.distanceToSqr(threat) > 9.0D * 9.0D) return;
        Vec3 h = this.currentHeading();
        if (h == null) return;
        Vec3 side = new Vec3(-h.z, 0.0D, h.x).scale(Math.signum(veer) * 0.32D);
        this.setDeltaMovement(this.getDeltaMovement().add(side.x, 0.18D, side.z));
        this.hasImpulse = true;
        this.jinkCooldown = 16;
        ModLog.debug("{} JINKS aside", ModLog.who(this));
    }

    // =========================================================================== the wing display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The arm fans spread (the model's arm fan and OrnithomimusPoser): its display, and the shared threat state. */
    @Override
    public boolean isFrillFlared() {
        return !this.isBaby() && (this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT);
    }

    /** The shared arm fan (as the Oviraptor's): only the adults have the wing feathers. */
    @Override
    public boolean fansArms() {
        return !this.isBaby();
    }

    /** Spreads and flutters its arm fans toward {@code toward}, calling. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby() || this.isInWater() || !IndominusConfig.orniWingDisplay()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 400 + this.random.nextInt(400);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 45.0F);
            ModLog.info("{} spreads its wings at {}", ModLog.who(this), ModLog.who(toward));
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater())) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
        // courtship: a male in the mood (fed, in love, or now and then in the breeding season of a calm day) dances for a female
        if (this.displayCooldown > 0 || this.displayTicks > 0 || this.isBaby() || this.isFemale() || this.isStampeding()
                || this.isSleeping() || this.getTarget() != null || !IndominusConfig.orniWingDisplay()) return;
        if (!this.isInLove() && this.random.nextInt(1200) != 0) return;
        Ornithomimus female = null;
        double best = 12.0D * 12.0D;
        for (Ornithomimus o : this.level().getEntitiesOfClass(Ornithomimus.class, this.getBoundingBox().inflate(12.0D),
                o -> o != this && o.isAlive() && !o.isBaby() && this.oppositeSex(o))) {
            double d = this.distanceToSqr(o);
            if (d < best) {
                best = d;
                female = o;
            }
        }
        if (female != null) {
            this.displayAt(female, 60 + this.random.nextInt(40));
            this.playSound(ModSounds.ORNI_CALL.get(), 1.4F, this.getVoicePitch());
        }
    }

    // =========================================================================== cornered

    /** Run down with nowhere to go: the hunter right behind it and it is not getting away. */
    private void tickCornered() {
        if (this.jinkCooldown > 0) this.jinkCooldown--;
        if (this.corneredCooldown > 0) {
            this.corneredCooldown--;
            return;
        }
        LivingEntity hunter = this.getRunningFrom();
        boolean close = this.isStampeding() && hunter != null && hunter.isAlive() && this.distanceToSqr(hunter) < 3.5D * 3.5D;
        boolean stuck = this.horizontalCollision || this.getDeltaMovement().horizontalDistanceSqr() < 0.01D || this.getNavigation().isDone();
        this.corneredTicks = close && stuck ? this.corneredTicks + 1 : Math.max(0, this.corneredTicks - 2);
        if (this.corneredTicks < 12 || this.isBaby() || !IndominusConfig.orniCorneredKick()) return;
        this.corneredTicks = 0;
        this.corneredCooldown = 80 + this.random.nextInt(40);
        this.corneredBy = hunter;
        ModLog.info("{} is CORNERED by {} - wings up, then the kick", ModLog.who(this), ModLog.who(hunter));
        this.displayAt(hunter, 14);
        this.playSound(ModSounds.ORNI_THREAT.get(), 1.4F, this.getVoicePitch());
        this.turnBodyToward(hunter.getX(), hunter.getZ(), 90.0F);
        this.startAttack(IndominusAction.STOMP, hunter);
    }

    /** The cornered kick (the STOMP animation): harder than the Gallimimus' flinch-kick, a big knockback - then it runs. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.STOMP && this.corneredBy != null) {
            LivingEntity t = this.corneredBy;
            this.corneredBy = null;
            if (t.isAlive() && !this.isDeadOrDying() && this.distanceTo(t) < 2.5D + t.getBbWidth() * 0.5D) {
                ModLog.info("{} KICKS {} and bolts", ModLog.who(this), ModLog.who(t));
                this.hurtOne(t, 1.4F, 2.0F);
            }
            this.panic(t.position(), 100);
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickDisplay();
        this.tickCornered();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isDisplaying() && this.displayTicks > 20) this.displayTicks = 20;
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("OrniDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.displayCooldown = tag.getInt("OrniDisplayCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.orniNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.orniMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.orniAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.orniArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Ornithomimus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ornithomimus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ornithomimus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ORNITHOMIMUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ornithomimus baby = ModEntities.ORNITHOMIMUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ornithomimus o && this.random.nextBoolean() ? o.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkOrnithomimusSpawnRules(EntityType<Ornithomimus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (its own recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        boolean chick = this.isBaby();
        return switch (action) {
            case ALERT_SNAP, STARTLE -> chick ? ModSounds.ORNI_CHICK.get() : ModSounds.ORNI_ALARM.get();
            case ROAR, CHIRP -> chick ? ModSounds.ORNI_CHICK.get() : this.isStampeding() ? ModSounds.ORNI_ALARM.get() : ModSounds.ORNI_CALL.get();
            case FRILL_DISPLAY -> chick ? ModSounds.ORNI_CHICK.get() : this.isStampeding() || this.corneredBy != null
                    ? ModSounds.ORNI_THREAT.get() : ModSounds.ORNI_CALL.get();
            case HISS, SNARL -> chick ? ModSounds.ORNI_CHICK.get() : ModSounds.ORNI_THREAT.get();
            case BITE, HEADBUTT, STOMP, CLAW_SWIPE, TAIL_WHIP -> ModSounds.ORNI_ATTACK.get();
            case STAGGER -> ModSounds.ORNI_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> chick ? ModSounds.ORNI_CHICK.get() : ModSounds.ORNI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ORNI_CHICK.get() : ModSounds.ORNI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ORNI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ORNI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.0F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.35F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ORNI_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.ORNI_STEP_RUN.get() : ModSounds.ORNI_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.28F;
    }
}
