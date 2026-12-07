package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.LiopleurodonConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Liopleurodon ferox - the pliosaur of the Middle-Late Jurassic seas of Europe (the Oxford Clay of England, the Callovian
 * of France and Germany, ~166-155 million years ago): a short-necked plesiosaur with a huge, long, triangular head and
 * four big hydrofoil flippers, ~6.4 m long (here ~7.5 blocks; Walking with Dinosaurs made it a 25 m giant - the config's
 * {@code walkingWithDinosaursGiant} switch gives you that one). Built on the Mosasaurus (the swimmer framework: it
 * never leaves the water, swims in 3-D, surfaces to breathe, is helpless when stranded), with its own:
 * <ul>
 *   <li><b>Directional smell</b> (Cruickshank et al. 1991: water flowed in through its palate and out through its
 *       nostrils - it "smelled" the water in stereo): it scents living prey in the water out of sight, not only blood,
 *       and follows the scent to it ({@link #tickScent}).</li>
 *   <li><b>From the deep</b>: prey at the surface is stalked from below, out of sight, and struck from beneath (the
 *       Mosasaurus' dive-charge, its own switches).</li>
 *   <li><b>The beach lunge</b> (Walking with Dinosaurs: the Eustreptospondylus snatched from the shore): it surges out
 *       onto the beach at prey at the water's edge and slides back in with it.</li>
 *   <li><b>Twist-feeding</b> (proposed for pliosaurs, as for crocodiles): what it seizes it drags down and rolls,
 *       tearing - the grip hurts more, and a big animal it can't carry loses a chunk (laceration) with each bite.</li>
 *   <li><b>Eats the other sea reptiles</b>: the Plesiosaurus and the Ichthyosaurus are its prey - tamed ones too - and
 *       they flee from it.</li>
 *   <li><b>The Magical Liopleurodon</b> (the "Charlie the Unicorn" meme, and ARK's magical, loot-blessing Liopleurodon):
 *       name one "Magical Liopleurodon" and it sparkles, never harms a player and now and then leaves a gift of sugar for
 *       you ("to Candy Mountain!").</li>
 *   <li>Five colour schemes: Sea Monsters (Walking with Dinosaurs), Oxford Clay, Orca, Leopard and Silt; live young
 *       (plesiosaurs bore live young - the Polycotylus mother and embryo, 2011); lab eggs hatch in the water.</li>
 * </ul>
 */
public class Liopleurodon extends Mosasaurus {

    /** Renderer scale (one block = 20 model units): ~7.5 blocks from snout to tail fin at its real size. */
    public static final float LIO_MODEL_SCALE = 0.8F;
    /** A newborn's size (of an adult's): ~1.9 blocks long. */
    public static final float LIO_BABY_SCALE = 0.25F;
    /** The colour schemes, by variant id (textures/entity/liopleurodon/<name>.png). Never reorder (saved, and on eggs). */
    public static final String[] VARIANT_NAMES = {"sea_monsters", "oxford_clay", "orca", "leopard", "silt"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Following a scent (for Jade). */
    private static final EntityDataAccessor<Boolean> DATA_SCENTING = SynchedEntityData.defineId(Liopleurodon.class, EntityDataSerializers.BOOLEAN);
    /** The name that makes it magical. */
    public static final String MAGICAL_NAME = "Magical Liopleurodon";

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/liopleurodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/liopleurodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private int scentCheck = 20;
    private int scentTicks;
    @Nullable
    private LivingEntity scentQuarry;
    private int sniffCooldown;
    private int giftCooldown = 1200;
    private boolean wasGiant;

    public Liopleurodon(EntityType<? extends Liopleurodon> type, Level level) {
        super(type, level);
        this.xpReward = 70;
        // the huge head out in front, a short neck, the short tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.9F, 0.0F);
        this.placePart("neck", 2.25F, 0.0F);
        this.placePart("tail_base", -3.0F, 0.05F);
        this.placePart("tail_mid", -4.1F, 0.15F);
        this.placePart("tail_tip", -5.2F, 0.2F);
        this.wasGiant = LiopleurodonConfig.giant();
    }

    public static AttributeSupplier.Builder createLiopleurodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 13.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Liopleurodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.getHeldPrey() != null ? name + " (prey in its jaws)" : this.isStranded() ? name + " (stranded)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    /** The real animal, or the Walking with Dinosaurs giant (config). */
    public float giantFactor() {
        return LiopleurodonConfig.giant() ? (float) LiopleurodonConfig.giantScale() : 1.0F;
    }

    @Override
    public float modelScale() {
        return LIO_MODEL_SCALE * this.giantFactor() * (this.isBaby() ? LIO_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? LIO_BABY_SCALE : 1.0F;
    }

    /** The hitbox grows with the giant (registered at the real size). */
    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).scale(this.giantFactor());
    }

    // =========================================================================== the swimmer's settings

    @Override
    public int airSeconds() {
        return 200;
    }

    @Override
    public int strandTolerance() {
        return LiopleurodonConfig.stranding() ? (this.isBaby() ? 600 : 900) : Integer.MAX_VALUE;
    }

    @Override
    public double swimSpeedFactor() {
        return 0.13D;                            // four flippers "flying" through the water: quick off the mark
    }

    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 20.0F : 9.0F;    // a short, stiff body - but four flippers turn it tighter than a Mosasaurus
    }

    @Override
    public float mouthAhead() {
        return 1.1F;
    }

    @Override
    public float biteReach() {
        return 1.8F;
    }

    @Override
    public boolean canBreach() {
        return this.leapChance() > 0.0D && !this.isBaby();
    }

    @Override
    public double breachHeight() {
        return 3.5D * this.sizeFactor();
    }

    @Override
    public boolean canLunge() {
        return LiopleurodonConfig.edgeLunge() && !this.isBaby();
    }

    @Override
    public double bloodScentRange() {
        return LiopleurodonConfig.bloodScent() ? 64.0D : 0.0D;
    }

    @Override
    public boolean canSeize(LivingEntity e) {
        if (!LiopleurodonConfig.dragUnder() || this.isBaby() || !e.isAlive() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator() || this.isMagical())) return false;
        if (e instanceof IndominusRex r && !(r.isBaby() || dwarfs(this, r))) return false;
        float s = this.giantFactor();
        return e.getBbWidth() <= 1.4F * s && e.getBbHeight() <= 2.2F * s;
    }

    @Override
    protected int holdDuration(LivingEntity prey) {
        if (prey instanceof Player) return Math.max(10, (int) Math.round(LiopleurodonConfig.dragSeconds() * 20.0D));
        return this.holdDuration();
    }

    /** Twist-feeding: it rolls with what it holds - the grip tears harder. */
    @Override
    protected float holdDamage(LivingEntity prey) {
        float base = prey instanceof Player ? 0.12F : 0.35F;
        if (LiopleurodonConfig.twistFeeding()) {
            base *= 1.5F;
            if (this.level() instanceof ServerLevel sl) {
                Vec3 m = this.mouthPoint();
                sl.sendParticles(ParticleTypes.BUBBLE, m.x, m.y, m.z, 14, 0.6D, 0.6D, 0.6D, 0.15D);
            }
        }
        return base;
    }

    @Override
    public boolean diveChargeOn() {
        return LiopleurodonConfig.diveCharge();
    }

    @Override
    public double leapChance() {
        return LiopleurodonConfig.leapChance();
    }

    @Override
    protected SoundEvent matingCall() {
        return ModSounds.LIO_CALL.get();
    }

    @Override
    public boolean boatsOn() {
        return LiopleurodonConfig.boats();
    }

    @Override
    protected boolean breakBoatsOn() {
        return LiopleurodonConfig.breakBoats();
    }

    @Override
    protected double ambushDamageMul() {
        return LiopleurodonConfig.ambushDamage();
    }

    @Override
    protected double playerHitCapShare() {
        return LiopleurodonConfig.playerHitCap();
    }

    // =========================================================================== temperament & prey

    /** Named "Magical Liopleurodon" (config): the meme's magical guide. */
    public boolean isMagical() {
        return LiopleurodonConfig.magical() && this.hasCustomName() && this.getCustomName() != null
                && MAGICAL_NAME.equalsIgnoreCase(this.getCustomName().getString().trim());
    }

    /** One of the sea mounts (the Plesiosaurus, the Ichthyosaurus): its favourite prey. */
    public static boolean isSeaReptilePrey(LivingEntity e) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        return id != null && PrehistoricReborn.MODID.equals(id.getNamespace())
                && (id.getPath().equals("plesiosaurus") || id.getPath().equals("ichthyosaurus"));
    }

    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || e instanceof Player || this.isSameSpecies(e)) return false;
        if (!this.canReach(e)) return false;
        if (dangling(e)) return true;
        boolean mount = isSeaReptilePrey(e);
        if (mount && !LiopleurodonConfig.huntsMounts()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (mount) return !this.isBaby();
        if (e instanceof IndominusRex r) return r.isBaby() || dwarfs(this, r);
        return e.getBbWidth() < 2.5F * this.giantFactor() && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 1.1F;
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isMagical() && e instanceof Player) return false;
        if (e instanceof IndominusRex other && this.isSameSpecies(other)) {
            return other != this && other.isAlive() && !this.isBaby() && (this.isRival(other) || this.provokedBy(other));
        }
        return super.isHuntable(e);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON)
                || stack.is(Items.CHICKEN) || stack.is(Items.ROTTEN_FLESH) || stack.is(Items.INK_SAC);
    }

    // =========================================================================== attacks

    /** A big animal it can't carry off loses a chunk to its bite (twist-feeding: laceration). */
    @Override
    protected void hurtOne(LivingEntity target, float damageMul, float knockback) {
        super.hurtOne(target, damageMul, knockback);
        if (LiopleurodonConfig.twistFeeding() && target.isAlive() && !this.canSeize(target) && damageMul >= 0.8F
                && !(target instanceof Player p && p.isCreative())) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100 + 40 * lvl, lvl), this);
        }
    }

    // =========================================================================== directional smell

    /**
     * Every second (hungry, in the water, nothing in sight): the nearest prey swimming within its scent range is smelled
     * - out of sight, round corners, through murky water - and it goes for it. The sniff is heard.
     */
    private void tickScent() {
        if (this.scentTicks > 0 && --this.scentTicks == 0) this.scentQuarry = null;
        if (this.scentQuarry != null && (!this.scentQuarry.isAlive() || this.getTarget() != this.scentQuarry)) {
            if (this.getTarget() != this.scentQuarry) this.scentTicks = 0;
            this.scentQuarry = null;
        }
        this.entityData.set(DATA_SCENTING, this.scentQuarry != null);
        if (--this.scentCheck > 0) return;
        this.scentCheck = 20;
        if (!LiopleurodonConfig.scentTracking() || this.isBaby() || !this.isInWater() || this.getTarget() != null
                || this.getHeldPrey() != null || !this.canHunt() || this.isMagical()) return;
        double r = LiopleurodonConfig.scentRange() * Math.max(1.0D, this.giantFactor() * 0.75D);
        List<LivingEntity> near = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, r * 0.5D, r),
                e -> e != this && e.isAlive() && e.isInWater() && this.isPrey(e));
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity e : near) {
            double d = e.distanceToSqr(this);
            if (d < bd && d < r * r) {
                bd = d;
                best = e;
            }
        }
        if (best == null) return;
        this.scentQuarry = best;
        this.scentTicks = 400;
        this.setTarget(best);
        if (this.sniffCooldown <= 0) {
            this.sniffCooldown = 160;
            this.playSound(ModSounds.LIO_SNIFF.get(), 1.4F, this.getVoicePitch());
        }
        ModLog.info("{} SCENTS {} through the water ({} blocks)", ModLog.who(this), ModLog.who(best), (int) Math.sqrt(bd));
    }

    public boolean isScenting() {
        return this.entityData.get(DATA_SCENTING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SCENTING, false);
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        boolean giant = LiopleurodonConfig.giant();
        if (giant != this.wasGiant) {                                // the config switch flipped: grow / shrink
            this.wasGiant = giant;
            this.refreshDimensions();
        }
        if (this.level().isClientSide() && this.isMagical() && this.tickCount % 3 == 0) {
            this.level().addParticle(ParticleTypes.END_ROD, this.getRandomX(1.2D), this.getRandomY(), this.getRandomZ(1.2D), 0.0D, 0.02D, 0.0D);
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.ENCHANT, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0.0D, 0.1D, 0.0D);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.sniffCooldown > 0) this.sniffCooldown--;
        this.tickScent();
        if (this.isMagical()) {
            if (this.getTarget() instanceof Player) this.setTarget(null);
            // a gift for the one it guides: sugar, now and then ("to Candy Mountain!")
            if (--this.giftCooldown <= 0) {
                this.giftCooldown = 2400 + this.random.nextInt(2400);
                Player p = this.level().getNearestPlayer(this, 12.0D);
                if (p != null && !p.isSpectator()) {
                    ItemEntity gift = new ItemEntity(this.level(), p.getX(), p.getY() + 0.5D, p.getZ(), new ItemStack(Items.SUGAR, 1 + this.random.nextInt(3)));
                    gift.setDefaultPickUpDelay();
                    this.level().addFreshEntity(gift);
                    this.playSound(ModSounds.LIO_CALL.get(), 1.5F, 1.6F);
                    p.displayClientMessage(Component.translatable("message.prehistoricreborn.liopleurodon.magical").withStyle(ChatFormatting.LIGHT_PURPLE), true);
                    ModLog.info("{} leaves a gift for {}", ModLog.who(this), p.getName().getString());
                }
            }
        }
    }

    /** A magical one never hurts a player. */
    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof Player && this.isMagical()) return false;
        return super.canAttack(target);
    }

    // =========================================================================== young

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Liopleurodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LIOPLEURODON_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Liopleurodon baby = ModEntities.LIOPLEURODON.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Liopleurodon other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Liopleurodon;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return LiopleurodonConfig.attackPlayers() && !this.isMagical();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return LiopleurodonConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return LiopleurodonConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return LiopleurodonConfig.maxHealth() * (LiopleurodonConfig.giant() ? 2.5D : 1.0D);
    }

    @Override
    protected double attackDamageConfig() {
        return LiopleurodonConfig.attackDamage() * (LiopleurodonConfig.giant() ? 1.6D : 1.0D);
    }

    @Override
    protected double armorConfig() {
        return LiopleurodonConfig.armor();
    }

    public static boolean checkLiopleurodonSpawnRules(EntityType<Liopleurodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) && random.nextInt(4) == 0;
    }

    // =========================================================================== sounds (derived from the Mosasaurus and the Livyatan)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.LIO_ROAR.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP, SHAKE, HISS, SNARL, STARTLE -> ModSounds.LIO_ATTACK.get();
            case CHIRP -> this.isBaby() ? ModSounds.LIO_CHIRP.get() : ModSounds.LIO_AMBIENT.get();
            case RUMBLE, NUZZLE, YAWN -> ModSounds.LIO_BREATH.get();
            case SNIFF -> ModSounds.LIO_SNIFF.get();
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.LIO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.LIO_CHIRP.get() : ModSounds.LIO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.LIO_CHIRP.get() : ModSounds.LIO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LIO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.6F * this.giantFactor();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() / (float) Math.sqrt(this.giantFactor());
    }

    @Override
    public void onBlow() {
        this.playSound(ModSounds.LIO_BREATH.get(), this.isBaby() ? 0.6F : 1.6F, this.isBaby() ? 1.5F : 1.05F);
    }

    // =========================================================================== saving & Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("LioGiftCooldown", this.giftCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LioGiftCooldown")) this.giftCooldown = tag.getInt("LioGiftCooldown");
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isScenting()) data.putBoolean("LioScent", true);
        if (this.isMagical()) data.putBoolean("LioMagical", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.liopleurodon.colours",
                Component.translatable("variant.prehistoricreborn.liopleurodon." + colours)).withStyle(ChatFormatting.GRAY));
        if (LiopleurodonConfig.giant()) lines.add(Component.translatable("jade.prehistoricreborn.liopleurodon.giant").withStyle(ChatFormatting.DARK_RED));
        if (data.getBoolean("LioScent")) lines.add(Component.translatable("jade.prehistoricreborn.liopleurodon.scenting").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("LioMagical")) lines.add(Component.translatable("jade.prehistoricreborn.liopleurodon.magical").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
