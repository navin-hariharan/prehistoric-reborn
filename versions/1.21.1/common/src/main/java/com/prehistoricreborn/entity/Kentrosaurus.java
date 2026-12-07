package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.KentrosaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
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
 * Kentrosaurus aethiopicus - the "spiky lizard" (Hennig 1915) of the Late Jurassic Tendaguru Formation of Tanzania
 * (~152 million years ago): a stegosaur about 4.5 m long and a tonne, half a Stegosaurus, with pairs of narrow plates
 * along its neck and shoulders that turn into pairs of tall SPIKES over the hips and all down the tail, and a long
 * spike jutting from each SHOULDER. Studies of its tail (Mallison 2011) suggest it could whip the spikes round faster
 * than any other stegosaur's. It appears in Jurassic World Evolution and ARK: Survival Evolved. Built on the
 * Stegosaurus ({@link Stegosaurus}: the tail swing, the plates flushing red when alarmed, the easily startled small
 * brain, parents guarding their calves and the lilac sickness all come with it). Its own:
 * <ul>
 *   <li><b>The fastest tail</b>: its swing hits a quarter harder, its spikes go through to the bone (a broken bone,
 *       deepening with each hit), and a hit is followed by a second, quick lash the other way.</li>
 *   <li><b>Bristling with spikes</b>: whatever bites or strikes it from the side or from behind - its shoulder spikes,
 *       the spikes along its hips and tail - is stabbed in return and bleeds; only its head and front are safe.</li>
 *   <li><b>The tail stance</b>: an enemy coming at it is met with its back end - it turns away, spikes and tail toward
 *       the enemy.</li>
 *   <li><b>The warning rattle</b>: a predator prowling round it sees the spiked tail swished at it - an ordinary one
 *       often thinks better of it (not a starving one, never a lab hybrid).</li>
 *   <li>Five colour schemes: Evolution (the park game), ARK (the survival game), Tendaguru, Savanna and Ember; a calf
 *       takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches or feeds it.</li>
 * </ul>
 */
public class Kentrosaurus extends Stegosaurus {

    /** Renderer scale: half the Stegosaurus - ~1.7 blocks to the top of the hips, ~5 blocks from the beak to the tail tip. */
    public static final float KENTRO_MODEL_SCALE = 0.5F;
    public static final String[] VARIANT_NAMES = {"evolution", "ark", "tendaguru", "savanna", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/kentrosaurus/" + VARIANT_NAMES[i];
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

    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    // ---- the quick second lash
    @Nullable
    private LivingEntity lashTarget;
    private int lashDelay;
    private boolean secondLash;
    // ---- the spikes biting back
    private String partHit = "";
    private int partHitTick = -1;
    private int lastSpikedId = -1;
    private int lastSpikedTick = -100;
    // ---- the stance, the rattle
    private boolean squaring;
    private boolean rattleWarns;
    private int rattleCooldown;

    public Kentrosaurus(EntityType<? extends Kentrosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // half a Stegosaurus with a longer, thinner tail (the offsets are scaled with the model)
        this.placePart("tail_mid", -4.3F, 1.7F);
        this.placePart("tail_tip", -6.2F, 1.4F);
    }

    public static AttributeSupplier.Builder createKentrosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Kentrosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isSick()) return name + " (sick)";
        if (this.squaring) return name + " (tail to the enemy)";
        if (this.isPlatesFlushed()) return name + " (plates flushed)";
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
        return KENTRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** A low browser, smaller than the Stegosaurus: up to about 2 blocks. */
    @Override
    public int browseReach() {
        return 2;
    }

    @Override
    public int maxHerdSize() {
        return 8;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return KentrosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return KentrosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return KentrosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return KentrosaurusConfig.armor();
    }

    // =========================================================================== the fastest tail

    /** The swing lands (the Stegosaurus' thagomizer sweep) - then the spikes go through to the bone, and it lashes again. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action != IndominusAction.TAIL_WHIP || this.isDeadOrDying()) {
            super.resolveAttack(action, target);
            return;
        }
        boolean second = this.secondLash;
        this.secondLash = false;
        if (this.rattleWarns) {                                    // the warning rattle: a swish in the air
            this.rattleWarns = false;
            this.deter();
        }
        List<LivingEntity> before = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0D, 3.0D, 8.0D),
                e -> e != this && e.isAlive() && this.canWhip(e));
        float[] hp = new float[before.size()];
        for (int i = 0; i < hp.length; i++) hp[i] = before.get(i).getHealth();
        super.resolveAttack(action, target);
        if (this.isBaby() || !KentrosaurusConfig.fastTail()) return;
        LivingEntity hitOne = null;
        for (int i = 0; i < hp.length; i++) {
            LivingEntity e = before.get(i);
            if (e.getHealth() >= hp[i]) continue;                 // (not struck by the sweep)
            hitOne = e;
            if (!e.isAlive()) continue;
            e.invulnerableTime = 0;                               // the extra speed of the spikes: a second, deeper wound
            e.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.35F);
            MobEffectInstance old = e.getEffect(ModEffects.BROKEN_BONE.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            e.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 200 + 60 * lvl, lvl), this);
            ModLog.info("{} SPIKES go through to the bone of {}", ModLog.who(this), ModLog.who(e));
        }
        if (hitOne != null) {
            this.level().playSound(null, hitOne.getX(), hitOne.getY() + hitOne.getBbHeight() * 0.5D, hitOne.getZ(), ModSounds.KENTRO_LASH.get(),
                    SoundSource.NEUTRAL, 1.6F, 0.95F + this.random.nextFloat() * 0.2F);
            if (!second && hitOne.isAlive()) {                     // and the quick lash back the other way
                this.lashTarget = hitOne;
                this.lashDelay = 6;
            }
        }
    }

    private void tickSecondLash() {
        if (this.lashDelay <= 0) return;
        if (--this.lashDelay > 0) return;
        LivingEntity t = this.lashTarget;
        this.lashTarget = null;
        if (t == null || !t.isAlive() || !this.canWhip(t) || this.isActionLocked() || this.isAttacking()) return;
        ModLog.info("{} LASHES BACK at {}", ModLog.who(this), ModLog.who(t));
        this.secondLash = true;
        this.startAttack(IndominusAction.TAIL_WHIP, t);
    }

    // =========================================================================== bristling with spikes

    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        this.partHit = part.name;
        this.partHitTick = this.tickCount;
        return super.hurtFromPart(part, source, amount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && KentrosaurusConfig.spikedBody()) this.spikesBiteBack(source, amount);
        return result;
    }

    /** A melee blow or a bite from the side or behind: the shoulder spikes, the hip and tail spikes stab back. */
    private void spikesBiteBack(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof LivingEntity a) || source.getDirectEntity() != a || a == this || source.is(DamageTypes.THORNS)
                || source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }
        if (a instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (this.distanceTo(a) > 3.0D + this.getBbWidth() + a.getBbWidth()) return;              // (melee reach only)
        boolean headHit = this.partHitTick == this.tickCount && "head".equals(this.partHit);
        if (headHit || this.inArc(a, 6.0D, 45.0F, false)) return;                                // its face: no spikes there
        if (a.getId() == this.lastSpikedId && this.tickCount - this.lastSpikedTick < 10) return;
        this.lastSpikedId = a.getId();
        this.lastSpikedTick = this.tickCount;
        float dmg = (float) KentrosaurusConfig.spikeDamage() + Math.min(4.0F, amount * 0.15F);
        if (this.isBaby()) dmg *= 0.3F;
        if (dmg <= 0.0F) return;
        ModLog.info("{} - {} is STABBED by its spikes ({})", ModLog.who(this), ModLog.who(a), ModLog.num(dmg, 1));
        a.hurt(this.damageSources().thorns(this), dmg);
        if (a.isAlive() && !this.isBaby()) a.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);
    }

    // =========================================================================== the tail stance

    /** Facing an enemy close by, out of the tail's reach: it turns its back end to it, the spikes toward it. */
    private void tickStance() {
        this.squaring = false;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || this.isBaby() || !KentrosaurusConfig.tailStance() || this.isActionLocked() || this.isSick()) return;
        double d = this.distanceTo(t);
        double reach = 6.5D * this.sizeScale() / MODEL_SCALE;
        if (d > reach + 5.0D || this.canWhip(t)) return;
        this.squaring = true;
        Vec3 away = new Vec3(this.getX() - t.getX(), 0.0D, this.getZ() - t.getZ());
        if (away.lengthSqr() < 1.0E-4D) return;
        away = away.normalize();
        this.turnBodyToward(this.getX() + away.x, this.getZ() + away.z, 14.0F);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
    }

    // =========================================================================== the warning rattle

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isBaby() || this.rattleCooldown > 0 || this.getTarget() != null || this.isFleeing() || this.isActionLocked()
                || !KentrosaurusConfig.warningRattle() || this.isSick()) {
            return;
        }
        this.rattleCooldown = 300 + this.random.nextInt(200);
        this.rattleWarns = true;
        ModLog.info("{} rattles its spiked tail at {} - a WARNING", ModLog.who(this), ModLog.who(predator));
        this.playSound(ModSounds.KENTRO_RATTLE.get(), 1.6F, 0.95F + this.random.nextFloat() * 0.1F);
        this.playAction(IndominusAction.TAIL_WHIP);
    }

    /** The predators round about think again. */
    private void deter() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                p -> p.isAlive() && !p.isHerbivore() && !p.isBaby() && !p.killsOnSight())) {
            LivingEntity quarry = p.getTarget();
            boolean herd = quarry == this || quarry instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (quarry != null && !herd) continue;
            if (this.random.nextFloat() < (p.isHungry() ? 0.25F : 0.65F)) {
                ModLog.info("{} is DETERRED by {}'s rattling spikes", ModLog.who(p), ModLog.who(this));
                if (quarry != null) {
                    p.setTarget(null);
                    p.ignoreTarget(quarry, 600);
                }
                p.ignoreTarget(this, 600);
            }
        }
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.rattleCooldown > 0) this.rattleCooldown--;
        this.tickSecondLash();
        this.tickStance();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RattleCooldown", this.rattleCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.rattleCooldown = tag.getInt("RattleCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.squaring) data.putBoolean("KentroStance", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.kentrosaurus.colours",
                Component.translatable("variant.prehistoricreborn.kentrosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("Flushed")) lines.add(Component.translatable("jade.prehistoricreborn.kentrosaurus.flushed").withStyle(ChatFormatting.RED));
        if (data.getBoolean("Sick")) lines.add(Component.translatable("jade.prehistoricreborn.kentrosaurus.sick").withStyle(ChatFormatting.DARK_GREEN));
        if (data.getBoolean("KentroStance")) lines.add(Component.translatable("jade.prehistoricreborn.kentrosaurus.stance").withStyle(ChatFormatting.RED));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Kentrosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.KENTROSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Kentrosaurus baby = ModEntities.KENTROSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Kentrosaurus k && this.random.nextBoolean() ? k.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkKentrosaurusSpawnRules(EntityType<Kentrosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Stegosaurus' recordings, higher and quicker)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.KENTRO_CALF.get() : ModSounds.KENTRO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.KENTRO_ATTACK.get();
            case STARTLE, HISS, SNARL, FRILL_DISPLAY -> this.isBaby() ? ModSounds.KENTRO_CALF.get() : ModSounds.KENTRO_ALARM.get();
            case STOMP, STAGGER -> ModSounds.KENTRO_STEP.get();
            case CHIRP -> ModSounds.KENTRO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.KENTRO_CALF.get() : ModSounds.KENTRO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.KENTRO_CALF.get() : ModSounds.KENTRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.KENTRO_CALF.get() : ModSounds.KENTRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.KENTRO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.4F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.KENTRO_STEP.get();
    }
}
