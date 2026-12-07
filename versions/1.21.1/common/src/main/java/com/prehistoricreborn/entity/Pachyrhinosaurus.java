package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.PachyrhinosaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreMigrationGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Pachyrhinosaurus canadensis / lakustai - the "thick-nosed lizard" of the Late Cretaceous (~73-69 million years ago)
 * of Alberta (the Pipestone Creek bonebed: thousands of bones of a herd that died together) and the Alaskan North Slope
 * (the Prince Creek Formation: a herd that lived through dark, snowy polar winters). A centrosaurine 6-8 m long with NO
 * nasal horn: a huge, flat, knobbly BOSS of bone over its nose (for shoving matches, like a musk ox's), smaller pads over
 * the eyes, two big curved spikes on its frill (and the "unicorn" midline spike of P. lakustai). The star of Walking with
 * Dinosaurs 3D (2013: Patchi, the runt with the hole in his frill, Scowler, Juniper - the migration between Alaska and the
 * south), the Alaskan herds of Prehistoric Planet's "Ice Worlds", and Jurassic World Evolution 2. Built on the
 * Styracosaurus ({@link Styracosaurus}: the calf ring, the frill display that bluffs hunters, the spiked frill,
 * territory, mixed herds all come with it). Its own:
 * <ul>
 *   <li><b>The boss ram</b>: its charge does not pierce (no bleeding) - it hits like a battering ram: hurled back much
 *       further, dazed and weakened.</li>
 *   <li><b>Breaking the ice</b>: charging, or walking into it, it smashes through ice with its boss.</li>
 *   <li><b>Cold-hardy</b>: it never freezes in powder snow and is not slowed by it.</li>
 *   <li><b>Snow grazing</b>: in winter it scrapes the snow off the grass to graze.</li>
 *   <li><b>The migration</b> ({@link HerbivoreMigrationGoal}): every few days the herd's leader sets off on a long trek and
 *       the herd follows; the next time back the other way.</li>
 *   <li><b>Herd leader contests</b> (Patchi and Scowler): two males shove boss to boss; the winner leads the herd (and its
 *       migrations) for the next few days.</li>
 *   <li>Five colour schemes: Patchi (the film), Ice Worlds (the series), Evolution (the park game), Pipestone and Prince
 *       Creek; a calf takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches or feeds it.</li>
 * </ul>
 */
public class Pachyrhinosaurus extends Styracosaurus implements HerbivoreMigrationGoal.Migrant {

    /** Renderer scale: ~2.4 blocks to the top of the hips, ~8 blocks from beak to tail tip. */
    public static final float PACHY_RHINO_MODEL_SCALE = 0.75F;
    public static final String[] VARIANT_NAMES = {"patchi", "ice_worlds", "evolution", "pipestone", "prince_creek"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** How long a contest's winner leads the herd (ticks: three days). */
    private static final int CHAMPION_TICKS = 72000;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/pachyrhinosaurus/" + VARIANT_NAMES[i];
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

    // ---- the migration
    @Nullable
    private BlockPos migrationTarget;
    private float migrationHeading;
    private int migrationCooldown = 24000;
    // ---- the herd leader contest: ticks left as the herd's champion
    private int championTicks;
    // ---- snow grazing
    @Nullable
    private BlockPos snowPatch;
    private int snowScan = 100;
    private int snowTicks;
    private int iceCooldown;

    public Pachyrhinosaurus(EntityType<? extends Pachyrhinosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.placePart("head", 5.35F, 0.85F);
    }

    public static AttributeSupplier.Builder createPachyrhinosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 9.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Pachyrhinosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.calfRing().isHolding()) return name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)");
        if (this.isCharging()) return name + " (ramming)";
        if (this.isMigrating()) return name + " (migrating)";
        if (this.isChampion()) return name + " (herd leader)";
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
        return PACHY_RHINO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(6, new HerbivoreMigrationGoal(this));
    }

    /** The bonebeds: the biggest herds of any ceratopsian. */
    @Override
    public int maxHerdSize() {
        return 14;
    }

    /** The boss: a ram, not a horn - the charge hits hard. */
    @Override
    public float chargeDamage() {
        return 1.6F;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return PachyrhinosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return PachyrhinosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return PachyrhinosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return PachyrhinosaurusConfig.armor();
    }

    // =========================================================================== the boss ram

    /** No horn on its nose: the charge does not pierce. */
    @Override
    protected boolean goreBleeds() {
        return !PachyrhinosaurusConfig.bossRam() && super.goreBleeds();
    }

    /** The boss lands like a battering ram: hurled back, dazed and weakened. */
    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (!t.isAlive() || this.isBaby() || !PachyrhinosaurusConfig.bossRam()) return;
        Vec3 dir = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        dir = dir.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : dir.normalize();
        float size = Math.min(1.5F, (this.getBbWidth() * this.getBbHeight()) / Math.max(0.1F, t.getBbWidth() * t.getBbHeight()));
        t.push(dir.x * 0.6D * size, 0.2D, dir.z * 0.6D * size);
        t.hurtMarked = true;
        t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3), this);
        if (t instanceof IndominusRex r && !r.isActionLocked()) r.playAction(IndominusAction.STAGGER);
        this.level().playSound(null, t.getX(), t.getY() + t.getBbHeight() * 0.5D, t.getZ(), ModSounds.PACHYRHINO_SHOVE.get(), SoundSource.NEUTRAL,
                2.0F, 0.85F + this.random.nextFloat() * 0.2F);
        ModLog.info("{} RAMS {} with its boss", ModLog.who(this), ModLog.who(t));
    }

    // =========================================================================== breaking the ice

    /** Charging, or walking into it: the ice in front of its head is smashed. */
    private void tickIceBreaker() {
        if (this.iceCooldown > 0) {
            this.iceCooldown--;
            return;
        }
        if (this.isBaby() || !PachyrhinosaurusConfig.iceBreaker() || !(this.level() instanceof ServerLevel sl)
                || !sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return;
        if (!this.isCharging() && !(this.horizontalCollision && this.getNavigation().isInProgress())) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double reach = this.getBbWidth() * 0.5D + 1.2D;
        int broke = 0;
        for (int up = 0; up <= 2; up++) {
            for (int side = -1; side <= 1; side++) {
                BlockPos p = BlockPos.containing(this.getX() - Mth.sin(yaw) * reach + Mth.cos(yaw) * side, this.getY() + up,
                        this.getZ() + Mth.cos(yaw) * reach + Mth.sin(yaw) * side);
                BlockState s = sl.getBlockState(p);
                if (s.is(Blocks.ICE) || s.is(Blocks.FROSTED_ICE) || s.is(Blocks.PACKED_ICE)) {
                    sl.destroyBlock(p, false, this);
                    broke++;
                }
            }
        }
        if (broke > 0) {
            this.iceCooldown = 8;
            ModLog.info("{} SMASHES through {} ice blocks", ModLog.who(this), broke);
            this.level().playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(), ModSounds.PACHYRHINO_SHOVE.get(), SoundSource.NEUTRAL,
                    1.6F, 1.1F);
        }
    }

    // =========================================================================== cold-hardy

    @Override
    public boolean canFreeze() {
        return !PachyrhinosaurusConfig.coldHardy() && super.canFreeze();
    }

    /** Powder snow does not slow it (it pushes through drifts). */
    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.POWDER_SNOW) && PachyrhinosaurusConfig.coldHardy()) return;
        super.makeStuckInBlock(state, motionMultiplier);
    }

    // =========================================================================== snow grazing

    private boolean snowyGrass(BlockPos p) {
        return this.level().getBlockState(p).is(Blocks.SNOW) && this.level().getBlockState(p.below()).is(Blocks.GRASS_BLOCK);
    }

    /** Snow over the grass close by: it walks over and scrapes it away with its feet and boss, then grazes. */
    private void tickSnowGrazing() {
        if (!PachyrhinosaurusConfig.snowGrazing() || this.isBaby() && this.random.nextInt(3) != 0
                || !this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) return;
        if (this.snowPatch != null) {
            if (!this.snowyGrass(this.snowPatch) || this.getTarget() != null || this.isFleeing() || ++this.snowTicks > 300
                    || this.getBehaviourState() != IndominusState.IDLE) {
                this.snowPatch = null;
                return;
            }
            Vec3 c = Vec3.atBottomCenterOf(this.snowPatch);
            double reach = this.getBbWidth() * 0.5D + 1.6D;
            if (this.distanceToSqr(c.x, this.getY(), c.z) > reach * reach) {
                if (this.snowTicks % 20 == 1) this.getNavigation().moveTo(c.x, c.y, c.z, 0.9D);
                return;
            }
            this.getNavigation().stop();
            this.getLookControl().setLookAt(c.x, c.y, c.z);
            if (this.snowTicks % 25 != 0 || this.isActionLocked()) return;
            this.playAction(IndominusAction.SCRATCH);
            int cleared = 0;
            for (BlockPos p : BlockPos.betweenClosed(this.snowPatch.offset(-1, 0, -1), this.snowPatch.offset(1, 0, 1))) {
                if (this.snowyGrass(p)) {
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW.defaultBlockState()), p.getX() + 0.5D, p.getY() + 0.2D,
                                p.getZ() + 0.5D, 8, 0.3D, 0.1D, 0.3D, 0.05D);
                    }
                    this.level().removeBlock(p, false);
                    cleared++;
                }
            }
            this.playSound(ModSounds.PACHYRHINO_SCRAPE.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
            ModLog.debug("{} scrapes the snow off {} patches of grass", ModLog.who(this), cleared);
            this.snowPatch = null;
            return;
        }
        if (--this.snowScan > 0) return;
        this.snowScan = 160 + this.random.nextInt(120);
        if (this.getTarget() != null || this.isFleeing() || this.getBehaviourState() != IndominusState.IDLE || this.isMigrating()
                || this.getHealth() >= this.getMaxHealth() && this.random.nextInt(3) != 0) {
            return;
        }
        BlockPos me = this.blockPosition();
        for (int i = 0; i < 24; i++) {
            BlockPos p = me.offset(this.random.nextInt(17) - 8, this.random.nextInt(5) - 2, this.random.nextInt(17) - 8);
            if (this.snowyGrass(p)) {
                this.snowPatch = p.immutable();
                this.snowTicks = 0;
                return;
            }
        }
    }

    // =========================================================================== the herd leader contest

    public boolean isChampion() {
        return this.championTicks > 0;
    }

    /** Lost a boss-shoving contest: the winner leads the herd for the next few days. */
    @Override
    public void beginSubmit(Entity dominant, int ticks, boolean retreat) {
        super.beginSubmit(dominant, ticks, retreat);
        if (dominant instanceof Pachyrhinosaurus w && this.isSameSpecies(w) && !w.isBaby() && PachyrhinosaurusConfig.leaderContests()) {
            if (!w.isChampion()) ModLog.info("{} wins the boss-shoving - it LEADS the herd now", ModLog.who(w));
            w.championTicks = CHAMPION_TICKS;
            this.championTicks = 0;
        }
    }

    /** A champion close by leads (the winner of the last contest); otherwise the oldest, as usual. */
    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        if (!this.isBaby() && PachyrhinosaurusConfig.leaderContests()) {
            if (this.isChampion()) return null;
            Pachyrhinosaurus best = null;
            double bestD = 48.0D * 48.0D;
            for (Pachyrhinosaurus p : this.level().getEntitiesOfClass(Pachyrhinosaurus.class, this.getBoundingBox().inflate(48.0D),
                    p -> p != this && this.isSameSpecies(p) && p.isAlive() && p.isChampion())) {
                double d = p.distanceToSqr(this);
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            if (best != null) return best;
        }
        return super.getHerdLeader();
    }

    // =========================================================================== the migration (HerbivoreMigrationGoal)

    public boolean isMigrating() {
        return this.migrationTarget != null;
    }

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
        return PachyrhinosaurusConfig.migration();
    }

    @Override
    public int migrationInterval() {
        return PachyrhinosaurusConfig.migrationDays() * 24000;
    }

    @Override
    public int migrationDistance() {
        return PachyrhinosaurusConfig.migrationDistance();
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
        if (this.isDeadOrDying()) return;
        if (this.migrationCooldown > 0) this.migrationCooldown--;
        if (this.championTicks > 0) this.championTicks--;
        this.tickIceBreaker();
        this.tickSnowGrazing();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.snowPatch != null && source.getEntity() != null) this.snowPatch = null;
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MigrationCooldown", this.migrationCooldown);
        tag.putFloat("MigrationHeading", this.migrationHeading);
        if (this.migrationTarget != null) tag.put("MigrationTarget", NbtUtils.writeBlockPos(this.migrationTarget));
        tag.putInt("Champion", this.championTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MigrationCooldown")) this.migrationCooldown = tag.getInt("MigrationCooldown");
        if (tag.contains("MigrationHeading")) this.migrationHeading = tag.getFloat("MigrationHeading");
        this.migrationTarget = NbtUtils.readBlockPos(tag, "MigrationTarget").orElse(null);
        this.championTicks = tag.getInt("Champion");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isMigrating()) data.putBoolean("PachyRhinoTrek", true);
        if (this.isChampion()) data.putBoolean("PachyRhinoLeader", true);
        if (this.snowPatch != null) data.putBoolean("PachyRhinoSnow", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.pachyrhinosaurus.colours",
                Component.translatable("variant.prehistoricreborn.pachyrhinosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("Ring")) {
            lines.add(Component.translatable(this.isBaby() ? "jade.prehistoricreborn.pachyrhinosaurus.ring_calf"
                    : "jade.prehistoricreborn.pachyrhinosaurus.ring").withStyle(ChatFormatting.RED));
        }
        if (data.getBoolean("PachyRhinoLeader")) lines.add(Component.translatable("jade.prehistoricreborn.pachyrhinosaurus.leader").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("PachyRhinoTrek")) lines.add(Component.translatable("jade.prehistoricreborn.pachyrhinosaurus.migrating").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("PachyRhinoSnow")) lines.add(Component.translatable("jade.prehistoricreborn.pachyrhinosaurus.snow").withStyle(ChatFormatting.WHITE));
        if (data.getBoolean("StyracoMixed")) lines.add(Component.translatable("jade.prehistoricreborn.pachyrhinosaurus.mixed_herd").withStyle(ChatFormatting.GRAY));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Pachyrhinosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PACHYRHINOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Pachyrhinosaurus baby = ModEntities.PACHYRHINOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Pachyrhinosaurus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkPachyrhinosaurusSpawnRules(EntityType<Pachyrhinosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                          BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Styracosaurus' and Sinoceratops' recordings, lower)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.PACHYRHINO_CALF.get() : ModSounds.PACHYRHINO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.PACHYRHINO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.PACHYRHINO_CALF.get() : ModSounds.PACHYRHINO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.PACHYRHINO_STEP.get();
            case SCRATCH -> ModSounds.PACHYRHINO_SCRAPE.get();
            case CHIRP -> ModSounds.PACHYRHINO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PACHYRHINO_CALF.get() : ModSounds.PACHYRHINO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.PACHYRHINO_CALF.get() : ModSounds.PACHYRHINO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.PACHYRHINO_CALF.get() : ModSounds.PACHYRHINO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PACHYRHINO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PACHYRHINO_STEP.get();
    }
}
