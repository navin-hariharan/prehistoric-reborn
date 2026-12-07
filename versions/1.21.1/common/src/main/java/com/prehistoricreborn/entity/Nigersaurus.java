package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.herbivore.HerbivoreWaterRefugeGoal;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Nigersaurus - the "Mesozoic cow", a small rebbachisaurid sauropod (~9 blocks long) of the Early Cretaceous river
 * plains of Niger (the Elrhaz Formation; Jurassic World Evolution). Built on the shared sauropod body
 * ({@link SauropodDinosaur}: neck/tail hitboxes, the herd song, hand-feeding, trampling...) and the herbivore brain. Its own:
 * <ul>
 *   <li><b>The ground mower</b> (its "vacuum-cleaner" head: a straight, flat muzzle wider than its skull, carried down at
 *       the ground): once it starts on a patch of grass, ferns or flowers it MOWS - it walks slowly on with its head
 *       sweeping from side to side, cropping a whole swath at every bite and leaving a mown path through the
 *       vegetation behind it. Its wide mouth also hoovers up the food lying on the ground in front of it.</li>
 *   <li><b>500 teeth</b>: its tooth batteries replaced each tooth every two weeks - while it mows it now and then sheds a
 *       worn row of teeth (they drop as bone meal).</li>
 *   <li><b>Head down</b>: a ground grazer that can't reach high at all (no leaves, no rearing); with its head down in
 *       the grass it keeps a poorer watch (a hunter can get much closer before it notices), and it snorts the dust out
 *       of its nostrils.</li>
 *   <li><b>Light, air-filled bones</b>: quick on its feet and a good swimmer - near rivers it escapes land hunters into
 *       deep water; but light, so it is knocked about and doesn't take much punishment.</li>
 *   <li><b>Prey</b>: a small sauropod - herds of up to 10 (in a herd the adults stand and fight with tail swings and a
 *       shove of the broad head; a lone or hurt one runs), but a big hungry theropod (a Spinosaurus, a Suchomimus, a
 *       T. rex...) takes an adult; calves are anyone's.</li>
 *   <li>It nests near water. Four colour schemes: Evolution (Jurassic World Evolution), Elrhaz, Gadoufaoua and Tenere; a
 *       calf takes a parent's.</li>
 * </ul>
 */
public class Nigersaurus extends SauropodDinosaur {

    /** Renderer scale: the model is built at the true scale (~9.5 blocks from the muzzle to the tail tip). */
    public static final float NIGER_MODEL_SCALE = 1.0F;
    public static final String[] VARIANT_NAMES = {"evolution", "elrhaz", "gadoufaoua", "tenere"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale, measured from the model (geometry_nigersaurus.py / NigerHarness). */
    private static final SauropodBody BODY = new SauropodBody(1.4F, 2.0F, 4.0F, 0.75F, 3.8F, 3.9F, 1.7F,
            -0.8F, 1.9F, -1.4F, 2.1F, 4.0F, 1.55F, 0.6F, 0.8F, 0.6F, 0.3F);
    private static final EntityDataAccessor<Float> DATA_MOW = SynchedEntityData.defineId(Nigersaurus.class, EntityDataSerializers.FLOAT);
    private static final int MOW_TICKS = 240;

    // ---- mowing (server)
    private int mowTicks;
    private float mowYaw;
    private int mowMisses;
    private int mowCropped;
    private int mowCooldown;
    private int teethWorn;
    private int teethShed;
    // ---- client
    public float mowAnim, mowAnimO;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/nigersaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/nigersaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Nigersaurus(EntityType<? extends Nigersaurus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.setPathfindingMalus(PathType.WATER, 0.0F);              // (air-filled bones: it swims well)
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createNigersaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.6D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** The head is carried down near the ground already: a little bend takes the muzzle to the grass. */
    @Override
    public float neckDownBend() {
        return 0.12F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this) {
            @Override
            public boolean canUse() {
                return IndominusConfig.nigerWaterRefuge() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MOW, 0.0F);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Nigersaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isMowing() ? name + " (mowing)" : name;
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
        return NIGER_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is about a block and a half long. */
    @Override
    protected float babyFactor() {
        return 0.16F;
    }

    /** No arms to swipe with: the tail, and a shove of the broad head. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.0F;
    }

    @Override
    public int maxHerdSize() {
        return 10;
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    /** It eats at the ground - and only at the ground: it can't raise its head into the trees. */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.GROUND;
    }

    @Override
    public int browseReach() {
        return 1;
    }

    /** Light fore limbs and a neck built to hang down: it never rears up (not to browse, not to stomp, not to call). */
    @Override
    public boolean beginRear(RearMode mode, @Nullable LivingEntity target, int hold) {
        return false;
    }

    /** Head down in the grass, it keeps a poor watch; head up, a fair one (it never sees as far as the tall sauropods). */
    @Override
    public double watchRange() {
        return this.isMowing() || this.getBehaviourState() == IndominusState.FEED ? 12.0D : 26.0D;
    }

    /** In a herd the adults stand and fight; a lone or badly hurt one - and every calf - runs (it is quick on its feet). */
    @Override
    public boolean fleesFromPredators() {
        return this.isBaby() || this.herdSize(18.0D) <= 1 || this.getHealth() < this.getMaxHealth() * 0.35F;
    }

    /** Ground plants it loves (and the seeds and crops it hoovers up off the ground). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.TALL_GRASS)
                || stack.is(Items.MOSS_CARPET) || stack.is(Items.SEAGRASS);
    }

    /** Low, soft plants the shared grazing list doesn't rate: moss, the water's-edge plants. */
    @Override
    public int extraPlantAppeal(BlockState state) {
        if (state.is(Blocks.MOSS_CARPET) || state.is(Blocks.SEAGRASS)) return 5;
        if (state.is(Blocks.DEAD_BUSH)) return 2;
        return 0;
    }

    /** Prey: its calves (to anything big enough), and an adult to a big hungry theropod - or a smaller one when it is alone or hurt. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return dwarfs(predator, this);
        if (!predator.isHungry() && !predator.needsHealing()) return false;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        boolean weak = this.getHealth() < this.getMaxHealth() * 0.5F || this.herdSize(18.0D) <= 1;
        if (predator.getBbWidth() >= 1.7F && theirs >= mine) return true;        // a Spinosaurus, a Suchomimus, a T. rex...
        return weak && theirs >= mine * 0.75F;
    }

    // =========================================================================== the ground mower

    public boolean isMowing() {
        return this.level().isClientSide() ? Math.abs(this.entityData.get(DATA_MOW)) > 0.0F : this.mowTicks > 0;
    }

    /** Client: the side-to-side sweep of the head while it mows (-1 .. 1, smoothed; 0 when not mowing). */
    public float mowSweep(float pt) {
        return Mth.lerp(pt, this.mowAnimO, this.mowAnim);
    }

    /** It just cropped a plant: on a patch of grass / ferns / flowers, it starts to mow. */
    @Override
    protected void onGrazed(BlockState plant) {
        if (!IndominusConfig.nigerMowing() || this.mowTicks > 0 || this.mowCooldown > 0 || this.isInWater()) return;
        if (!isMowable(plant)) return;
        this.mowTicks = MOW_TICKS;
        this.mowYaw = this.yBodyRot;
        this.mowMisses = 0;
        this.mowCropped = 0;
        ModLog.info("{} starts MOWING the ground", ModLog.who(this));
    }

    private static boolean isMowable(BlockState s) {
        return s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN) || s.is(BlockTags.FLOWERS)
                || s.is(Blocks.MOSS_CARPET) || s.is(Blocks.DEAD_BUSH) || s.is(Blocks.SEAGRASS) || s.is(Blocks.TALL_SEAGRASS);
    }

    /** True blocks per adult block for this animal now (hatchlings are small; the SCALE attribute). */
    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    private void stopMowing(String why) {
        if (this.mowTicks <= 0) return;
        ModLog.debug("{} stops mowing ({}, {} plants)", ModLog.who(this), why, this.mowCropped);
        this.mowTicks = 0;
        this.mowCooldown = 200 + this.random.nextInt(400);
        this.entityData.set(DATA_MOW, 0.0F);
        if (this.getBehaviourState() == IndominusState.FEED) this.setBehaviourState(IndominusState.IDLE);
        if (this.mowCropped > 0 && !this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
    }

    /** Server: walks slowly on, the head sweeping from side to side, cropping a swath at every bite. */
    private void tickMow() {
        if (this.mowCooldown > 0) this.mowCooldown--;
        if (this.mowTicks <= 0) return;
        if (this.getTarget() != null || this.isFleeing() || this.hurtTime > 0 || this.isInWater() || this.isSleeping()) {
            this.stopMowing("disturbed");
            return;
        }
        IndominusState st = this.getBehaviourState();
        if (st != IndominusState.FEED && st != IndominusState.IDLE) {
            this.stopMowing("busy");
            return;
        }
        if (this.mowTicks <= 1 || this.mowMisses >= 4) {                     // (stopMowing needs mowTicks > 0 to clean up)
            this.stopMowing(this.mowMisses >= 4 ? "nothing left here" : "done");
            return;
        }
        this.mowTicks--;
        if (st != IndominusState.FEED) this.setBehaviourState(IndominusState.FEED);
        this.claimState();
        // the sweep: the head swings across a wide arc every ~1.5 seconds
        float sweep = Mth.sin((MOW_TICKS - this.mowTicks) * 0.21F);
        this.entityData.set(DATA_MOW, Math.abs(sweep) < 0.01F ? 0.01F : sweep);
        // drifts slowly on, its course wandering a little
        if (this.mowTicks % 40 == 0) this.mowYaw += (this.random.nextFloat() - 0.5F) * 40.0F;
        this.getNavigation().stop();
        float y = this.mowYaw * Mth.DEG_TO_RAD;
        double ahead = 3.0D * this.k() + 1.0D;
        this.getMoveControl().setWantedPosition(this.getX() - Mth.sin(y) * ahead, this.getY(), this.getZ() + Mth.cos(y) * ahead, 0.45D);
        // where the muzzle is
        float aimYaw = (this.yBodyRot + sweep * 35.0F) * Mth.DEG_TO_RAD;
        double reach = BODY.lowF() * this.k();
        Vec3 muzzle = new Vec3(this.getX() - Mth.sin(aimYaw) * reach, this.getY(), this.getZ() + Mth.cos(aimYaw) * reach);
        this.getLookControl().setLookAt(muzzle.x, muzzle.y, muzzle.z, 30.0F, 40.0F);
        if (this.mowTicks % 8 == 4) this.bite(muzzle);
        if (this.mowTicks % 10 == 0) this.hoover(muzzle);
        if (this.random.nextInt(500) == 0 && IndominusConfig.sauropodSneeze()) this.sneeze(null);    // dust up its nose
    }

    /** One bite of the wide muzzle: every low plant across its width goes at once. */
    private void bite(Vec3 muzzle) {
        boolean grief = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        int r = this.isBaby() ? 0 : 1;
        int cropped = 0;
        BlockPos c = BlockPos.containing(muzzle);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int x = c.getX() + dx;
                int z = c.getZ() + dz;
                int top = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int yy = top; yy >= top - 1; yy--) {
                    if (Math.abs(yy - this.getBlockY()) > 2) continue;
                    BlockPos p = new BlockPos(x, yy, z);
                    BlockState s = this.level().getBlockState(p);
                    if (!isMowable(s)) continue;
                    if (grief) {
                        this.level().destroyBlock(p, false, this);
                    } else if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), x + 0.5D, yy + 0.3D, z + 0.5D, 6, 0.3D, 0.1D, 0.3D, 0.05D);
                    }
                    cropped++;
                    break;
                }
            }
        }
        if (cropped == 0) {
            this.mowMisses++;
            return;
        }
        this.mowMisses = 0;
        if (!this.isActionLocked()) this.playAction(IndominusAction.TEAR);
        int before = this.mowCropped;
        this.mowCropped += cropped;
        if (before / 6 != this.mowCropped / 6) this.onAte();                     // a mouthful's worth
        this.heal(0.25F * cropped);
        // its teeth wear fast and are replaced as fast: now and then a worn row is shed
        this.teethWorn += cropped;
        if (this.teethWorn >= 40) {
            this.teethWorn = 0;
            if (IndominusConfig.nigerShedsTeeth() && !this.isBaby() && this.random.nextInt(2) == 0) {
                this.teethShed++;
                ModLog.debug("{} sheds a worn row of teeth", ModLog.who(this));
                ItemEntity e = new ItemEntity(this.level(), muzzle.x, muzzle.y + 0.3D, muzzle.z, new ItemStack(Items.BONE_MEAL));
                e.setDefaultPickUpDelay();
                this.level().addFreshEntity(e);
            }
        }
        if (this.mowCropped >= 60 && !this.isHungry()) this.mowTicks = Math.min(this.mowTicks, 2);   // full
    }

    /** The vacuum cleaner: food lying on the ground in front of the muzzle is sucked up. */
    private void hoover(Vec3 muzzle) {
        AABB box = new AABB(muzzle, muzzle).inflate(1.5D * this.k() + 0.5D, 1.0D, 1.5D * this.k() + 0.5D);
        for (ItemEntity e : this.level().getEntitiesOfClass(ItemEntity.class, box, e -> e.isAlive() && this.isFood(e.getItem()))) {
            ItemStack rest = e.getItem().copy();
            rest.shrink(1);
            if (rest.isEmpty()) e.discard();
            else e.setItem(rest);
            ModLog.debug("{} hoovers up {}", ModLog.who(this), e.getItem().getItem());
            this.heal(1.0F);
            this.mowCropped += 2;
            break;
        }
    }

    public int teethShed() {
        return this.teethShed;
    }

    // =========================================================================== nesting: near the river

    /** A nest by the water (the river plains of the Elrhaz). */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos o = this.blockPosition();
        for (int i = 0; i < 40; i++) {
            BlockPos p = o.offset(this.random.nextInt(17) - 8, this.random.nextInt(3) - 1, this.random.nextInt(17) - 8);
            if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-5, -2, -5), p.offset(5, 0, 5))) {
                if (level.getFluidState(q).is(FluidTags.WATER)) return p;
            }
        }
        return super.findNestSpot(level);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickMow();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.mowAnimO = this.mowAnim;
            float want = this.entityData.get(DATA_MOW);
            this.mowAnim += (want - this.mowAnim) * 0.25F;
            // the dust kicked up at the muzzle as it mows
            if (Math.abs(want) > 0.0F && !this.isBaby() && this.random.nextInt(3) == 0) {
                float aimYaw = (this.yBodyRot + want * 35.0F) * Mth.DEG_TO_RAD;
                double reach = BODY.lowF() * this.k();
                double mx = this.getX() - Mth.sin(aimYaw) * reach;
                double mz = this.getZ() + Mth.cos(aimYaw) * reach;
                BlockState ground = this.level().getBlockState(BlockPos.containing(mx, this.getY() - 0.5D, mz));
                if (!ground.isAir()) {
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), mx, this.getY() + 0.1D, mz, 0.0D, 0.05D, 0.0D);
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TeethShed", this.teethShed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("TeethShed")) this.teethShed = tag.getInt("TeethShed");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.nigerNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.nigerMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.nigerAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.nigerArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Nigersaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Nigersaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Nigersaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.NIGERSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Nigersaurus baby = ModEntities.NIGERSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Nigersaurus d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkNigersaurusSpawnRules(EntityType<Nigersaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Nigersaurus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.NIGER_CALF.get() : ModSounds.NIGER_CALL.get();
    }

    /** The snort: the dust blown out of its nostrils. */
    @Override
    @Nullable
    protected SoundEvent sneezeSound() {
        return ModSounds.NIGER_SNORT.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.NIGER_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.NIGER_CALF.get() : ModSounds.NIGER_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.NIGER_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.NIGER_CALF.get() : ModSounds.NIGER_THREAT.get();
            case STOMP, STAGGER -> ModSounds.NIGER_STEP.get();
            case CHIRP -> ModSounds.NIGER_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.NIGER_CALF.get() : ModSounds.NIGER_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.5F;
            case HISS, SNARL, RUMBLE -> 1.5F;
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
        return ModSounds.NIGER_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.NIGER_CALF.get() : ModSounds.NIGER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.NIGER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NIGER_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.NIGER_STEP.get();
    }

    /** A light sauropod: lighter footfalls than the giants. */
    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.3F : 0.9F;
    }
}
