package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreMigrationGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Iguanodon bernissartensis - the second dinosaur ever named (Gideon Mantell, 1825, from a few teeth like an iguana's),
 * from the Early Cretaceous of Europe: ~10 m and ~3.5 t, on all fours or on two legs. Dozens of them were found
 * together in a Belgian coal mine at Bernissart. On the shared hadrosaur brain ({@link HadrosaurDinosaur}: grazing,
 * herds, keeping watch, the alarm call, the stampede on two legs, mixed herds) and the hadrosaur rig. Its own:
 * <ul>
 *   <li><b>The thumb spikes</b> (Mantell first put the spike on its nose): up close in front it rears up and STABS down
 *       with them - a deep, bleeding wound (Laceration) that also knocks a raised shield aside.</li>
 *   <li><b>Stand together</b> (Disney's "Dinosaur", 2000: the herd that faces the Carnotaurus down): a herd of three
 *       or more healthy adults doesn't run from a predator - they stand shoulder to shoulder, face it and bellow, and
 *       stab at whatever comes close. A calf or a lone one still runs.</li>
 *   <li><b>The trek to the nesting grounds</b> (the same film): every few days the herd sets off together on a long
 *       trek across country ({@link HerbivoreMigrationGoal}), and next time back the other way.</li>
 *   <li><b>The grasping little finger</b>: its fifth finger could curl round food - it eats fruit and berries as well
 *       as leaves and grass, and takes them from your hand.</li>
 * </ul>
 * Five colour schemes: Evolution (the park games), Bernissart, Wealden, Crystal Palace (after the 1854 statues) and
 * Isle of Wight; a calf takes a parent's.
 */
public class Iguanodon extends HadrosaurDinosaur implements HerbivoreMigrationGoal.Migrant {

    /** Renderer scale: ~11.5 blocks from the beak to the tail tip, ~2.7 blocks at the hip. */
    public static final float IGUANO_MODEL_SCALE = 0.9F;
    public static final String[] VARIANT_NAMES = {"evolution", "bernissart", "wealden", "crystal_palace", "isle_of_wight"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/iguanodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/iguanodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- stand together
    @Nullable
    private LivingEntity standingAgainst;
    private int standTicks;
    private int bellowCooldown;
    // ---- the trek
    @Nullable
    private BlockPos migrationTarget;
    private float migrationHeading;
    private int migrationCooldown = 24000;

    public Iguanodon(EntityType<? extends Iguanodon> type, Level level) {
        super(type, level);
        this.xpReward = 45;
        this.migrationHeading = level.getRandom().nextFloat() * 360.0F - 180.0F;
        // the long horse-like head, the neck, the long deep tail (adult offsets at the Indominus' scale)
        this.placePart("head", 5.4F, 3.6F);
        this.placePart("neck", 3.7F, 2.7F);
        this.placePart("tail_base", -2.1F, 2.6F);
        this.placePart("tail_mid", -4.1F, 2.6F);
        this.placePart("tail_tip", -6.4F, 2.6F);
    }

    public static AttributeSupplier.Builder createIguanodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(6, new HerbivoreMigrationGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Iguanodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.standingAgainst != null) return name + " (standing together)";
        if (this.migrationTarget != null) return name + " (trekking)";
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
        return IGUANO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Herds of up to 20 (the Bernissart mine). */
    @Override
    public int maxHerdSize() {
        return 20;
    }

    /** Leaves and grass - and fruit and berries, taken in its grasping little finger. */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.APPLE)
                || stack.is(Items.MELON_SLICE) || stack.is(Items.CARROT);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.iguanoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.iguanoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.iguanoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.iguanoArmor();
    }

    // =========================================================================== the thumb spikes

    /** The rearing strike (STOMP) lands thumb spikes first: a stab that bleeds and knocks a raised shield aside. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.STOMP && IndominusConfig.iguanoThumbSpike() && !this.isBaby() && !this.isDeadOrDying()) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 55.0F, false)
                    && this.distanceTo(target) < 2.0D + 3.0D * s + target.getBbWidth() * 0.5D) {
                this.stab(target);
                return;
            }
        }
        super.resolveAttack(action, target);
    }

    private void stab(LivingEntity t) {
        ModLog.info("{} STABS {} with its thumb spikes", ModLog.who(this), ModLog.who(t));
        this.playSound(this.stabSound(), 1.6F, this.getVoicePitch());
        if (t instanceof Player p && p.isBlocking()) {
            p.getCooldowns().addCooldown(Items.SHIELD, 80);
            p.stopUsingItem();
            this.level().broadcastEntityEvent(p, (byte) 30);
        }
        this.hurtOne(t, 1.4F, 1.2F);
        if (!t.isAlive()) return;
        MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6D, t.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.15D);
        }
    }

    // =========================================================================== stand together

    /** Healthy adults of its herd within reach (itself included). */
    private int standingAdults() {
        int n = 0;
        for (Iguanodon i : this.level().getEntitiesOfClass(Iguanodon.class, this.getBoundingBox().inflate(16.0D),
                i -> i.isAlive() && !i.isBaby() && this.isSameSpecies(i) && i.getHealth() >= i.getMaxHealth() * 0.4F)) {
            n++;
        }
        return n;
    }

    private boolean standsTogether(LivingEntity predator) {
        return IndominusConfig.iguanoStandTogether() && !this.isBaby() && predator.isAlive() && this.getHealth() >= this.getMaxHealth() * 0.4F
                && !(predator instanceof Player p && (p.isCreative() || p.isSpectator())) && this.standingAdults() >= 3;
    }

    /** Running from a predator - unless the herd is strong enough to stand together: then it faces it, and fights. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (!this.level().isClientSide() && this.standsTogether(predator)) {
            this.standAgainst(predator);
            return;
        }
        super.fleeFrom(predator, ticks);
    }

    private void standAgainst(LivingEntity predator) {
        boolean fresh = this.standingAgainst != predator;
        this.standingAgainst = predator;
        this.standTicks = 600;
        this.engage(predator, 600);
        if (fresh) {
            ModLog.info("{} STANDS TOGETHER with its herd against {}", ModLog.who(this), ModLog.who(predator));
            if (this.bellowCooldown <= 0) {
                this.bellowCooldown = 100;
                this.playSound(this.standSound(), 3.0F, this.getVoicePitch());
                if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            }
            // the others of the herd close by stand with it
            for (Iguanodon i : this.level().getEntitiesOfClass(Iguanodon.class, this.getBoundingBox().inflate(16.0D),
                    i -> i != this && i.isAlive() && !i.isBaby() && this.isSameSpecies(i) && i.standingAgainst == null
                            && i.getHealth() >= i.getMaxHealth() * 0.4F)) {
                i.standingAgainst = predator;
                i.standTicks = 600;
                i.engage(predator, 600);
            }
        }
    }

    /** The thumb-spike stab's sound (a cousin built on it brings its own). */
    protected SoundEvent stabSound() {
        return ModSounds.IGUANO_STAB.get();
    }

    /** The bellow as the herd stands together (a cousin built on it brings its own). */
    protected SoundEvent standSound() {
        return ModSounds.IGUANO_STAND.get();
    }

    public boolean isStandingTogether() {
        return this.standingAgainst != null;
    }

    private void tickStand() {
        if (this.bellowCooldown > 0) this.bellowCooldown--;
        LivingEntity p = this.standingAgainst;
        if (p == null) return;
        if (!p.isAlive() || --this.standTicks <= 0 || this.distanceToSqr(p) > 40.0D * 40.0D) {
            this.standingAgainst = null;
            return;
        }
        // the nerve fails when the herd thins out: then it runs after all
        if (this.standTicks % 40 == 0 && !this.standsTogether(p)) {
            this.standingAgainst = null;
            super.fleeFrom(p, 200);
        }
    }

    // =========================================================================== the trek (HerbivoreMigrationGoal)

    @Override
    @Nullable
    public BlockPos migrationTarget() {
        return this.migrationTarget;
    }

    @Override
    public void setMigrationTarget(@Nullable BlockPos target) {
        this.migrationTarget = target;
    }

    @Override
    public float migrationHeading() {
        return this.migrationHeading;
    }

    @Override
    public void setMigrationHeading(float yaw) {
        this.migrationHeading = yaw;
    }

    @Override
    public boolean migrates() {
        return IndominusConfig.iguanoMigration();
    }

    @Override
    public int migrationInterval() {
        return (int) (IndominusConfig.iguanoMigrationDays() * 24000.0D);
    }

    @Override
    public int migrationDistance() {
        return 160;
    }

    @Override
    public int migrationCooldown() {
        return this.migrationCooldown;
    }

    @Override
    public void setMigrationCooldown(int ticks) {
        this.migrationCooldown = ticks;
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.migrationCooldown > 0) this.migrationCooldown--;
        this.tickStand();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MigrationCooldown", this.migrationCooldown);
        tag.putFloat("MigrationHeading", this.migrationHeading);
        if (this.migrationTarget != null) tag.put("MigrationTarget", NbtUtils.writeBlockPos(this.migrationTarget));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MigrationCooldown")) this.migrationCooldown = tag.getInt("MigrationCooldown");
        if (tag.contains("MigrationHeading")) this.migrationHeading = tag.getFloat("MigrationHeading");
        this.migrationTarget = NbtUtils.readBlockPos(tag, "MigrationTarget").orElse(null);
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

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
        int colours = mate instanceof Iguanodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.IGUANODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Iguanodon baby = ModEntities.IGUANODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Iguanodon i && this.random.nextBoolean() ? i.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkIguanodonSpawnRules(EntityType<Iguanodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Edmontosaurus' and Maiasaura's recordings, crestless)

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.IGUANO_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.IGUANO_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.IGUANO_CALF.get() : this.isSoundingAlarm() ? this.alarmSound()
                    : this.standingAgainst != null ? ModSounds.IGUANO_STAND.get() : this.callSound();
            case RUMBLE -> this.isBaby() ? ModSounds.IGUANO_CALF.get() : this.callSound();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.IGUANO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.IGUANO_STEP.get();
            case HISS, SNARL, STARTLE, CHIRP -> this.isBaby() ? ModSounds.IGUANO_CALF.get() : ModSounds.IGUANO_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.IGUANO_CALF.get() : ModSounds.IGUANO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 7.0F : 3.0F;
            case RUMBLE -> 2.5F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.IGUANO_CALF.get() : ModSounds.IGUANO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.IGUANO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.IGUANO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.IGUANO_STEP.get();
    }
}
