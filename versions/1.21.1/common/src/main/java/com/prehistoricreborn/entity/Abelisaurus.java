package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.AbelisaurusConfig;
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
 * Abelisaurus comahuensis, "Abel's lizard" (Bonaparte &amp; Novas 1985, named for Roberto Abel, who found it): the namesake
 * of the abelisaurids, from the Anacleto Formation of Patagonia (~80 million years ago) - known only from a big, deep
 * skull (~85 cm), its body drawn after its family's: ~9 m, tiny arms, stocky legs. Unlike its cousins the Carnotaurus
 * and the Majungasaurus it has no horns: the top of its skull is a crust of rough, pitted bone - the abelisaurids'
 * armoured heads are thought to have been used for butting. Jurassic World Evolution's abelisaurids (Carnotaurus,
 * Majungasaurus) give its look in the games' scheme. Built on the shared senses and AI, a natural predator
 * ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The head-slam combo</b>: it rams with its crusted head - a blow that staggers (slow and weakened) - and
 *       follows it at once with a bite that strikes harder.</li>
 *   <li><b>Rending bites</b>: every bite tears a bleeding wound ({@link com.prehistoricreborn.effect.LacerationEffect
 *       laceration}), deeper with each one.</li>
 *   <li><b>The armoured skull</b>: blows from in front of it glance off its rough crust (a third less damage).</li>
 * </ul>
 * Five colour schemes (Comahue, Evolution, Anacleto, Ember and Pampas); a hatchling takes a parent's. Male and female;
 * never tamed.
 */
public class Abelisaurus extends IndominusRex {

    /** Renderer scale: hips ~2 blocks up, ~10 blocks from snout to tail tip (the Majungasaurus is 0.60, ~8.5 blocks). */
    public static final float ABELI_MODEL_SCALE = 0.70F;
    /** The colour schemes, by variant id (textures/entity/abelisaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"comahue", "evolution", "anacleto", "ember", "pampas"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/abelisaurus/" + VARIANT_NAMES[i];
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

    private static final float SLAM_STAGGER_TICKS = 40;
    private static final float COMBO_BITE = 1.3F;
    /** The crust takes this much off blows from the front. */
    private static final float SKULL_ARMOUR = 0.66F;

    // ---- the head-slam combo
    private int slamCooldown = 60;
    private boolean pendingSlam;
    @Nullable
    private LivingEntity comboTarget;
    private int comboTicks;
    private boolean pendingComboBite;
    private int armourFlash;

    public Abelisaurus(EntityType<? extends Abelisaurus> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the long, tall head on its short, thick neck, the thick tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.2F, 4.3F);
        this.placePart("neck", 3.5F, 3.8F);
        this.placePart("tail_base", -2.7F, 2.6F);
        this.placePart("tail_mid", -4.5F, 2.3F);
        this.placePart("tail_tip", -6.8F, 2.1F);
    }

    public static AttributeSupplier.Builder createAbelisaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.5D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Abelisaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.comboTarget != null) return name + " (head-slam combo)";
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
        return ABELI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** Its own kind is not fought on sight. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    /** Tiny, useless arms (the abelisaurids'): no claw swipe - it butts, bites, stomps and swings its tail. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== the head-slam combo

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isAttacking() || this.isActionLocked() || this.isInWater()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        if (AbelisaurusConfig.headSlam() && this.slamCooldown <= 0 && dist < 6.0D * s && this.inArc(target, 7.0D * s, 40.0F, false)
                && this.random.nextInt(2) == 0) {
            this.slamCooldown = 120 + this.random.nextInt(60);
            this.pendingSlam = true;
            ModLog.info("{} lowers its crusted head to SLAM {}", ModLog.who(this), ModLog.who(target));
            this.startAttack(IndominusAction.HEADBUTT, target);
            return true;
        }
        return false;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float before = target == null ? 0.0F : target.getHealth();
        boolean combo = action == IndominusAction.BITE && this.pendingComboBite;
        if (combo) this.pendingComboBite = false;
        super.resolveAttack(action, target);
        if (target == null || !target.isAlive()) {
            if (action == IndominusAction.HEADBUTT) this.pendingSlam = false;
            return;
        }
        boolean landed = target.getHealth() < before;
        boolean immune = target instanceof Player p && (p.isCreative() || p.isSpectator());
        if (action == IndominusAction.HEADBUTT && this.pendingSlam) {
            this.pendingSlam = false;
            if (landed && !immune) {
                // the crusted skull lands: the quarry reels (slow, weak) - and the jaws come straight after
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (int) SLAM_STAGGER_TICKS, 2), this);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, (int) SLAM_STAGGER_TICKS + 20, 0), this);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.7D, target.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.15D);
                }
                this.comboTarget = target;
                this.comboTicks = 12;
                ModLog.info("{} HEAD-SLAMS {} - the bite follows", ModLog.who(this), ModLog.who(target));
            }
        }
        if (action == IndominusAction.BITE && landed && !immune) {
            if (combo) {
                this.hurtOne(target, COMBO_BITE - 1.0F, 0.2F);
                ModLog.info("{} lands the COMBO BITE on {}", ModLog.who(this), ModLog.who(target));
            }
            if (AbelisaurusConfig.rendingBite() && target.isAlive()) {
                MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
                int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
                target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 60 * level, level), this);
            }
        }
    }

    private void tickCombo() {
        if (this.slamCooldown > 0) this.slamCooldown--;
        if (this.pendingSlam && !this.isAttacking()) this.pendingSlam = false;
        LivingEntity t = this.comboTarget;
        if (t == null) return;
        if (!t.isAlive() || --this.comboTicks <= 0) {
            this.comboTarget = null;
            return;
        }
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (this.isAttacking() || this.isActionLocked()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.distanceTo(t) < 7.5D * s + t.getBbWidth()) {
            this.pendingComboBite = true;
            this.startAttack(IndominusAction.BITE, t);
        }
        this.comboTarget = null;
    }

    // =========================================================================== the armoured skull

    /** Is the source of this blow in front of it (within ~65 degrees of where it faces)? */
    private boolean fromTheFront(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        if (from == null) return false;
        Vec3 to = from.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.lengthSqr() < 1.0E-4D) return false;
        Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        return to.normalize().dot(facing) > 0.42D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && AbelisaurusConfig.armouredSkull() && !this.isBaby() && source.getEntity() != null
                && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR) && this.fromTheFront(source)) {
            amount *= SKULL_ARMOUR;
            if (this.armourFlash <= 0) {
                this.armourFlash = 10;
                this.playSound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, 0.8F, 0.6F + this.random.nextFloat() * 0.2F);
            }
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.armourFlash > 0) this.armourFlash--;
        this.tickCombo();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AbeliSlamCooldown", this.slamCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.slamCooldown = tag.getInt("AbeliSlamCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.comboTarget != null || this.pendingSlam) data.putBoolean("AbeliSlam", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.abelisaurus.colours",
                Component.translatable("variant.prehistoricreborn.abelisaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("AbeliSlam")) lines.add(Component.translatable("jade.prehistoricreborn.abelisaurus.slam").withStyle(ChatFormatting.RED));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return AbelisaurusConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return AbelisaurusConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return AbelisaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return AbelisaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return AbelisaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return AbelisaurusConfig.armor();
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
        int colours = mate instanceof Abelisaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ABELISAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Abelisaurus baby = ModEntities.ABELISAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Abelisaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAbelisaurusSpawnRules(EntityType<Abelisaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Carnotaurus' and Majungasaurus' recordings, deeper)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.ABELI_CHIRP.get() : ModSounds.ABELI_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP, POUNCE, TEAR -> ModSounds.ABELI_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.ABELI_CHIRP.get() : ModSounds.ABELI_THREAT.get();
            case RUMBLE, SNIFF -> ModSounds.ABELI_GROWL.get();
            case STOMP, STAGGER -> ModSounds.ABELI_STEP.get();
            case CHIRP -> this.isBaby() ? ModSounds.ABELI_CHIRP.get() : ModSounds.ABELI_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.ABELI_AMBIENT.get();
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
        return ModSounds.ABELI_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ABELI_CHIRP.get() : ModSounds.ABELI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ABELI_CHIRP.get() : ModSounds.ABELI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ABELI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ABELI_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
