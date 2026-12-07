package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Brachiosaurus altithorax - the "arm lizard", Jurassic Park's first dinosaur, and the first SAUROPOD (built on the
 * shared sauropod body, {@link SauropodDinosaur}, on top of the herbivore brain). At the true scale: ~13 blocks to the
 * top of its head, ~22 blocks from nose to tail; fore legs longer than the hind legs, the neck carried high like a
 * giraffe's. Its own:
 * <ul>
 *   <li><b>The reveal</b> (Jurassic Park): it browses the tree tops - and for the leaves out of reach it rears up on
 *       its hind legs, ~17 blocks up, and comes down with a ground-shaking thud.</li>
 *   <li><b>Hand-feeding from a height</b> and <b>the sneeze</b>: hold out leaves (or wheat, apples...) from a tree or a
 *       tower and it brings its head to you; feed it and it may sneeze all over you (Lex in the tree).</li>
 *   <li><b>The herd song</b>: "they're singing" - one calls and the herd answers; answer it yourself with a goat
 *       horn and it calls back and comes to see.</li>
 *   <li><b>Left behind</b> (Fallen Kingdom's dock): the one that imprinted on you follows you to the shore when you
 *       sail away, rears up and calls after you.</li>
 *   <li><b>Huge but gentle</b>: never territorial; it fights back with the tail swing and, up close, the rear-up stomp.
 *       Nothing hunts a healthy adult but the biggest lab hybrids; its calves are prey, and the herd defends them.</li>
 *   <li>Four colour schemes: Nublar (the films), Morrison, Tendaguru (giraffe patches) and Highland; a calf takes a
 *       parent's.</li>
 * </ul>
 */
public class Brachiosaurus extends SauropodDinosaur {

    /** Renderer scale: ~13 blocks to the top of the head, ~22 blocks from the nose to the tail tip. */
    public static final float BRACHIO_MODEL_SCALE = 1.85F;
    public static final String[] VARIANT_NAMES = {"nublar", "morrison", "tendaguru", "highland"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_brachiosaurus.py).
     */
    private static final SauropodBody BODY = new SauropodBody(2.9F, 6.1F, 9.1F, 12.3F, 9.5F, 6.6F, 14.0F,
            -2.4F, 4.0F, -3.6F, 4.5F, 8.6F, 1.5F, 2.0F, 1.5F, 2.0F, 0.62F);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/brachiosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/brachiosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Brachiosaurus(EntityType<? extends Brachiosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 120;
    }

    public static AttributeSupplier.Builder createBrachiosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.5D)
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
        return "Brachiosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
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
        return BRACHIO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** No arms to swipe with: it fights with its tail and its weight. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.2F;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.brachioNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.brachioMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.brachioAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.brachioArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Brachiosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Brachiosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Brachiosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.BRACHIOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Brachiosaurus baby = ModEntities.BRACHIOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Brachiosaurus b && this.random.nextBoolean() ? b.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkBrachiosaurusSpawnRules(EntityType<Brachiosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Brachiosaurus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.BRACHIO_CALF.get() : ModSounds.BRACHIO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.BRACHIO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.BRACHIO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.BRACHIO_CALF.get() : ModSounds.BRACHIO_CALL.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.BRACHIO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.BRACHIO_CALF.get() : ModSounds.BRACHIO_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.BRACHIO_STEP.get();
            case CHIRP -> ModSounds.BRACHIO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.BRACHIO_CALF.get() : ModSounds.BRACHIO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.5F;
            case HISS, SNARL, RUMBLE -> 2.2F;
            default -> super.volumeFor(action);
        };
    }

    /** A bellow, not a predator's roar: it doesn't freeze players. */
    @Override
    protected boolean roarShakesPlayers() {
        return false;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.BRACHIO_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.BRACHIO_CALF.get() : ModSounds.BRACHIO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BRACHIO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BRACHIO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 3.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.BRACHIO_STEP.get();
    }
}
