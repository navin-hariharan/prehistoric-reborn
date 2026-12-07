package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.ElaphrosaurusConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Elaphrosaurus bambergi, the "light-footed lizard" of the Tendaguru beds of Tanzania (Late Jurassic, ~154-150 million
 * years ago; Janensch 1920): a lightly built ceratosaur about 6 m long and only ~200 kg - a long, low body, a long neck,
 * long, slender legs and tiny, vestigial arms. Its close cousin Limusaurus lost its teeth as it grew up and turned from
 * small prey to plants: Elaphrosaurus may have done the same - an omnivore with a beak. Built on the Gallimimus (the
 * flock that turns together, the stampede and its leaps, racing riders, the kick, snapping up bugs; a chick imprints)
 * and its own:
 * <ul>
 *   <li><b>The fastest runner</b>: running flat out it sprints faster still - it outruns a horse, and racing a rider it
 *       pulls ahead and cuts across in front.</li>
 *   <li><b>The nimble dodge</b>: it may sidestep an arrow - or a lunge up close - with a quick hop.</li>
 *   <li><b>Opportunistic snatching</b>: it runs over to food lying on the ground and gobbles it up, and a wild one
 *       snatches food out of a player's hand - then bolts.</li>
 * </ul>
 */
public class Elaphrosaurus extends Gallimimus {

    /** Renderer scale: hips ~1.5 blocks up, ~6 blocks from beak to tail tip (the Gallimimus is 0.6). */
    public static final float ELAPHRO_MODEL_SCALE = 0.5F;
    public static final String[] VARIANT_NAMES = {"tendaguru", "cheetah", "dune", "plumed"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/elaphrosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/elaphrosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Only the plumed skin wears the fuzzy coat. */
    public static boolean featheredSkin(int variant) {
        return variant == 3;
    }

    private boolean sprinting;
    private int dodgeCooldown;
    private int scavengeCheck;
    @Nullable
    private ItemEntity scavenging;
    private int snatchCooldown = 200;
    private int snatched;

    public Elaphrosaurus(EntityType<? extends Elaphrosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 7;
        // the small head on the long neck, the long thin tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.8F, 4.4F);
        this.placePart("neck", 3.8F, 3.4F);
        this.placePart("tail_base", -1.8F, 2.3F);
        this.placePart("tail_mid", -4.2F, 2.2F);
        this.placePart("tail_tip", -6.6F, 2.1F);
    }

    public static AttributeSupplier.Builder createElaphrosaurusAttributes() {
        return Gallimimus.createGallimimusAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.43D)          // faster than the Gallimimus (0.40) and the Ornithomimus (0.42)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Elaphrosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isStampeding()) return name + " (sprinting)";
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
        return ELAPHRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The nimblest runner of all. */
    @Override
    public float turnAgility() {
        return this.isBaby() ? 1.2F : 2.3F;
    }

    /** Smaller flocks than the Gallimimus'. */
    @Override
    public int maxHerdSize() {
        return 10;
    }

    /** An omnivore that eats almost anything it can swallow. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || snatchable(stack);
    }

    private static boolean snatchable(ItemStack s) {
        return s.is(Items.BEEF) || s.is(Items.PORKCHOP) || s.is(Items.MUTTON) || s.is(Items.CHICKEN) || s.is(Items.RABBIT)
                || s.is(Items.COD) || s.is(Items.SALMON) || s.is(Items.COOKED_BEEF) || s.is(Items.COOKED_PORKCHOP)
                || s.is(Items.COOKED_CHICKEN) || s.is(Items.COOKED_MUTTON) || s.is(Items.COOKED_COD) || s.is(Items.BREAD)
                || s.is(Items.SWEET_BERRIES) || s.is(Items.GLOW_BERRIES) || s.is(Items.APPLE) || s.is(Items.EGG)
                || s.is(Items.WHEAT_SEEDS) || s.is(Items.MELON_SLICE) || s.is(Items.CARROT) || s.is(Items.SPIDER_EYE);
    }

    // =========================================================================== the fastest runner

    @Override
    public void setRunning(boolean running) {
        super.setRunning(running);
        this.sprinting = running;
    }

    private void tickSprint() {
        if (!ElaphrosaurusConfig.sprinter() || this.isBaby() || this.tickCount % 20 != 0) return;
        if (this.sprinting || this.isStampeding()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, false, false));
        }
    }

    // =========================================================================== the nimble dodge

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && this.tryDodge(source)) return false;
        return super.hurt(source, amount);
    }

    private boolean tryDodge(DamageSource source) {
        if (!ElaphrosaurusConfig.dodge() || this.isBaby() || this.dodgeCooldown > 0 || !this.onGround() || this.isSleeping()
                || this.isDeadOrDying() || this.isInWater() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Entity direct = source.getDirectEntity();
        boolean projectile = source.is(DamageTypeTags.IS_PROJECTILE);
        boolean lunge = !projectile && direct instanceof LivingEntity && direct.distanceToSqr(this) < 4.0D * 4.0D;
        if (!projectile && !lunge) return false;
        double chance = ElaphrosaurusConfig.dodgeChance() * (projectile ? 1.0D : 0.5D);
        if (this.random.nextDouble() >= chance) return false;
        Vec3 from = direct != null ? direct.position() : this.position().add(this.getLookAngle());
        Vec3 away = this.position().subtract(from).multiply(1.0D, 0.0D, 1.0D);
        if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 side = new Vec3(-away.z, 0.0D, away.x).normalize().scale(this.random.nextBoolean() ? 0.55D : -0.55D);
        this.setDeltaMovement(side.x, 0.32D, side.z);
        this.hasImpulse = true;
        this.dodgeCooldown = 30 + this.random.nextInt(30);
        this.playSound(ModSounds.ELAPHRO_CALL.get(), 0.8F, this.getVoicePitch() * 1.2F);
        ModLog.info("{} DODGES {} with a sideways hop", ModLog.who(this), projectile ? "a projectile" : ModLog.who((LivingEntity) direct));
        if (direct != null) this.panic(from, 80);
        return true;
    }

    // =========================================================================== opportunistic snatching

    private void tickScavenge() {
        if (!ElaphrosaurusConfig.scavengesItems() || this.isStampeding() || this.isSleeping()) {
            this.scavenging = null;
            return;
        }
        if (this.scavenging != null) {
            ItemEntity it = this.scavenging;
            if (!it.isAlive() || it.getItem().isEmpty() || this.distanceToSqr(it) > 20.0D * 20.0D) {
                this.scavenging = null;
                return;
            }
            if (this.distanceToSqr(it) < 2.2D * 2.2D) {
                ItemStack s = it.getItem();
                this.gobble(s.copyWithCount(1));
                s.shrink(1);
                if (s.isEmpty()) it.discard();
                else it.setItem(s);
                this.scavenging = null;
                return;
            }
            if (this.tickCount % 10 == 0) this.getNavigation().moveTo(it, SPEED_RUN);
            return;
        }
        if (++this.scavengeCheck < 40) return;
        this.scavengeCheck = 0;
        List<ItemEntity> items = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                i -> i.isAlive() && snatchable(i.getItem()) && !i.hasPickUpDelay());
        if (items.isEmpty()) return;
        ItemEntity best = null;
        double bd = Double.MAX_VALUE;
        for (ItemEntity i : items) {
            double d = this.distanceToSqr(i);
            if (d < bd) {
                bd = d;
                best = i;
            }
        }
        this.scavenging = best;
        ModLog.info("{} darts over to snatch {} lying on the ground", ModLog.who(this), best.getItem().getHoverName().getString());
    }

    /** It gulps the food down: fed, a little healed. */
    private void gobble(ItemStack s) {
        this.playSound(VanillaSounds.get(VanillaSounds.EAT), 0.8F, 1.2F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s), this.getX(), this.getEyeY(), this.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.05D);
        }
        this.heal(2.0F);
        this.onAte();
        this.snatched++;
    }

    /** A wild one snatches food out of a player's hand when it gets the chance - then bolts. */
    private void tickSnatchFromHand() {
        if (this.snatchCooldown > 0) {
            this.snatchCooldown--;
            return;
        }
        if (!ElaphrosaurusConfig.snatchesFromHand() || this.isBaby() || this.isStampeding() || this.isSleeping() || this.random.nextInt(10) != 0) return;
        Player p = this.level().getNearestPlayer(this, 3.0D);
        if (p == null || p.isSpectator() || p.isCreative() || this.isFriend(p)) return;   // (not from the one it imprinted on)
        ItemStack held = p.getMainHandItem();
        if (held.isEmpty() || !snatchable(held)) return;
        if (this.distanceTo(p) > 2.75D) {
            this.getNavigation().moveTo(p, SPEED_TROT);
            return;
        }
        this.getLookControl().setLookAt(p, 30.0F, 30.0F);
        ItemStack bite = held.split(1);
        this.gobble(bite);
        if (!this.isActionLocked()) this.playAction(IndominusAction.BITE);
        p.displayClientMessage(Component.translatable("message.prehistoricreborn.elaphrosaurus.snatched", this.getDisplayName(),
                bite.getHoverName()), true);
        ModLog.info("{} SNATCHES {} out of {}'s hand - and bolts", ModLog.who(this), bite.getHoverName().getString(), p.getName().getString());
        this.snatchCooldown = 600 + this.random.nextInt(600);
        this.panic(p.position(), 60);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.dodgeCooldown > 0) this.dodgeCooldown--;
        this.tickSprint();
        this.tickScavenge();
        this.tickSnatchFromHand();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return ElaphrosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return ElaphrosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return ElaphrosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return ElaphrosaurusConfig.armor();
    }

    // =========================================================================== breeding (its own kind only)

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
        int colours = mate instanceof Elaphrosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ELAPHROSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Elaphrosaurus baby = ModEntities.ELAPHROSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Elaphrosaurus e && this.random.nextBoolean() ? e.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    public static boolean checkElaphrosaurusSpawnRules(EntityType<Elaphrosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Elaphrosaurus.class, new AABB(pos).inflate(64.0D)).size() < 10;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP, CHIRP -> this.isBaby() ? ModSounds.ELAPHRO_CHICK.get() : ModSounds.ELAPHRO_CALL.get();
            case BITE, HEADBUTT, STOMP, CLAW_SWIPE, TAIL_WHIP -> ModSounds.ELAPHRO_ATTACK.get();
            case STAGGER -> ModSounds.ELAPHRO_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.ELAPHRO_CHICK.get() : ModSounds.ELAPHRO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ELAPHRO_CHICK.get() : ModSounds.ELAPHRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ELAPHRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ELAPHRO_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : 1.05F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ELAPHRO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.ELAPHRO_STEP_RUN.get() : ModSounds.ELAPHRO_STEP.get();
    }

    // =========================================================================== save / Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ElaphroSnatched", this.snatched);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.snatched = tag.getInt("ElaphroSnatched");
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isStampeding()) data.putBoolean("ElaphroSprint", true);
        if (this.scavenging != null) data.putBoolean("ElaphroScavenge", true);
        data.putInt("ElaphroSnatched", this.snatched);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        lines.add(Component.translatable("jade.prehistoricreborn.elaphrosaurus.colours",
                Component.translatable("variant.prehistoricreborn.elaphrosaurus." + VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0,
                        VARIANT_NAMES.length - 1)])).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("ElaphroSprint")) lines.add(Component.translatable("jade.prehistoricreborn.elaphrosaurus.sprinting").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("ElaphroScavenge")) lines.add(Component.translatable("jade.prehistoricreborn.elaphrosaurus.scavenging").withStyle(ChatFormatting.GOLD));
        int n = data.getInt("ElaphroSnatched");
        if (n > 0) lines.add(Component.translatable("jade.prehistoricreborn.elaphrosaurus.snatched", n).withStyle(ChatFormatting.GRAY));
    }
}
