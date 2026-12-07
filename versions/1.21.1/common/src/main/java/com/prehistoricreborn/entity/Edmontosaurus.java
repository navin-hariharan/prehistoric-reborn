package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreMigrationGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreWaterRefugeGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

/**
 * Edmontosaurus (E. annectens of Hell Creek, E. regalis of Alberta) - the big CRESTLESS duck-bill of the end of the
 * Cretaceous, ~12 m long, one of the largest hadrosaurs, and the Tyrannosaurus' staple prey. On the shared hadrosaur
 * brain ({@link HadrosaurDinosaur}: grazing, herds, keeping watch, the far-carrying alarm call, the stampede on two
 * legs, mixed herds, fighting back with tail, kick and rearing strike) and the hadrosaur rig. Its own:
 * <ul>
 *   <li><b>The male's fleshy comb</b> (E. regalis' "rooster comb", found in 2013): only grown males have it (the
 *       renderer hides it on females and calves). It flushes bright in the breeding season (the three days around
 *       each full moon) or in love, and in a stand-off; a flushed male shows it off to the females - half up, head
 *       side-on, then a bellow - and a well-fed one may be won over.</li>
 *   <li><b>The bellow</b>: the long hollow round each nostril (the circumnarial depression) - perhaps an inflatable
 *       sac of skin: the renderer swells it as it calls.</li>
 *   <li><b>The stand-off</b> (Walking with Dinosaurs, 2025): a healthy herd of three or more adults doesn't bolt the
 *       moment a big hunter shows itself - the adults bunch up and FACE it, the males bellowing with their combs
 *       flushed, the females rearing up and flailing. But if the hunter comes on, attacks, or the nerve breaks (it
 *       never lasts long), ONE breaks ranks and the whole herd stampedes after it.</li>
 *   <li><b>The tail that survived a T. rex</b> (healed bite marks on fossil Edmontosaurus tails): a bite from behind
 *       often lands on the thick, tendon-stiffened tail - it takes half the damage, the animal lurches forward out of
 *       the jaws and runs, and once healed it carries the scars (a texture overlay; Jade counts them).</li>
 *   <li><b>Enormous migrating herds</b> (the bonebeds; WWD's "Journey North", Prehistoric Planet's Arctic herds): herds
 *       of up to 30; every few days the leader takes the herd ~160 blocks across country, waiting for stragglers
 *       ({@link HerbivoreMigrationGoal}), and the next time back the other way.</li>
 *   <li><b>The grinder</b>: hundreds of teeth in its dental batteries - it eats tough plants too: conifer needles and
 *       twigs (spruce, sticks, dead bushes) heal it more than soft food.</li>
 *   <li>It swims, and takes to deep water to escape land predators ({@link HerbivoreWaterRefugeGoal}).</li>
 *   <li><b>Favourite T. rex prey</b>: a T. rex takes an adult as soon as it is peckish.</li>
 *   <li>Four colour schemes: Evolution (Jurassic World Evolution), Regalis, Hell Creek and Arctic; a calf takes a
 *       parent's.</li>
 * </ul>
 */
public class Edmontosaurus extends HadrosaurDinosaur implements HerbivoreMigrationGoal.Migrant {

    /** Renderer scale: ~14 blocks from the bill to the tail tip, ~3.2 blocks at the hip, the head ~4.5 blocks up. */
    public static final float EDMONTO_MODEL_SCALE = 1.08F;
    public static final String[] VARIANT_NAMES = {"evolution", "regalis", "hell_creek", "arctic"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] DISPLAY_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** The healed bite scars on the tail (the same overlay for every colour scheme). */
    public static final ResourceLocation SCARS_TEXTURE = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID,
            "textures/entity/edmontosaurus/scars.png");
    /** A grown male with his comb flushed (synced: the renderer fades the comb's display overlay in and out). */
    private static final EntityDataAccessor<Boolean> DATA_COMB = SynchedEntityData.defineId(Edmontosaurus.class, EntityDataSerializers.BOOLEAN);
    /** How many T. rex bites to the tail it has survived (synced: the renderer draws the scars). */
    private static final EntityDataAccessor<Integer> DATA_SCARS = SynchedEntityData.defineId(Edmontosaurus.class, EntityDataSerializers.INT);
    private static final int MAX_SCARS = 9;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/edmontosaurus/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            DISPLAY_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_display.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation displayFor(int variant) {
        return DISPLAY_TEXTURES[Mth.clamp(variant, 0, DISPLAY_TEXTURES.length - 1)];
    }

    // the stand-off
    @Nullable
    private LivingEntity standoffWith;
    private int standoffTicks;
    private int standoffCooldown;
    // courtship
    private int courtCooldown = 600;
    private int answerIn;
    // migration
    @Nullable
    private BlockPos migrationTarget;
    private float migrationHeading;
    private int migrationCooldown = 24000;

    public Edmontosaurus(EntityType<? extends Edmontosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.migrationHeading = level.getRandom().nextFloat() * 360.0F - 180.0F;
        // the long low head on a long neck, the long deep tail (adult offsets at the Indominus' scale)
        this.placePart("head", 5.3F, 3.4F);
        this.placePart("neck", 3.6F, 2.4F);
        this.placePart("tail_base", -2.4F, 3.0F);
        this.placePart("tail_mid", -4.8F, 3.0F);
        this.placePart("tail_tip", -7.6F, 3.0F);
        // it swims: water is no obstacle to it
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createEdmontosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.6D)        // a good swimmer
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COMB, false);
        builder.define(DATA_SCARS, 0);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Edmontosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.inStandoff()) return name + " (stand-off)";
        if (this.isFleeing()) return name + (this.isExhausted() ? " (exhausted)" : " (stampeding)");
        if (this.isMigrating()) return name + " (migrating)";
        if (this.combFlushed()) return name + " (comb flushed)";
        if (this.inMixedHerd()) return name + " (mixed herd)";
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
        return EDMONTO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Only a grown male has the fleshy comb (the renderer hides it otherwise). */
    public boolean hasComb() {
        return !this.isBaby() && !this.isFemale();
    }

    // =========================================================================== herds: enormous ones

    @Override
    public int maxHerdSize() {
        return 30;
    }

    @Override
    public double herdRadius() {
        return 20.0D;
    }

    /** Big and heavy: the herd's stampede bowls over more. */
    @Override
    public float trampleDamage() {
        return 4.0F;
    }

    // =========================================================================== food: the grinder

    /** Hand-fed (and bred on): the usual plant food and the tough stuff its dental batteries grind - conifer, twigs. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SPRUCE_LEAVES) || stack.is(Items.SPRUCE_SAPLING) || stack.is(Items.STICK)
                || stack.is(Items.DEAD_BUSH);
    }

    /** Leaves - conifer needles above all - and dry scrub are ground to pulp: they do it more good than soft food. */
    @Override
    protected void onGrazed(BlockState plant) {
        super.onGrazed(plant);
        if (plant.is(BlockTags.LEAVES) || plant.is(Blocks.DEAD_BUSH)) {
            boolean conifer = plant.is(Blocks.SPRUCE_LEAVES) || plant.is(Blocks.DARK_OAK_LEAVES);
            this.heal(this.getMaxHealth() * (conifer ? 0.1F : 0.05F));
            ModLog.debug("{} grinds {} with its dental batteries", ModLog.who(this), plant.getBlock());
        }
    }

    // =========================================================================== prey: the T. rex' favourite

    /** The Tyrannosaurus' staple: a T. rex takes an adult as soon as it is peckish; anything else as for any duck-bill. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator instanceof TyrannosaurusRex && !predator.isBaby() && !this.isBaby() && predator.wantsFood()) return true;
        return super.isQuarryFor(predator);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.edmontoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.edmontoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.edmontoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.edmontoArmor();
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this) {
            @Override
            public boolean canUse() {
                return IndominusConfig.edmontoWaterRefuge() && Edmontosaurus.this.standoffWith == null && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new HerbivoreMigrationGoal(this));
    }

    // =========================================================================== the stand-off

    public boolean inStandoff() {
        return this.standoffWith != null && this.standoffTicks > 0;
    }

    /** A healthy adult in a herd of three or more faces a big hunter that is still some way off. */
    private boolean canStandOff(LivingEntity predator) {
        if (!IndominusConfig.edmontoStandoff() || this.isBaby() || this.isFleeing() || this.standoffCooldown > 0 || this.isLethargic()
                || this.getHealth() < this.getMaxHealth() * 0.6F || this.isInWater() || this.getTarget() != null) return false;
        if (this.getLastHurtByMob() == predator && this.tickCount - this.getLastHurtByMobTimestamp() < 200) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        return this.distanceToSqr(predator) > (8.0D * s) * (8.0D * s) && this.herdSize(20.0D) >= 3;
    }

    private void beginStandoff(LivingEntity predator, int ticks) {
        this.standoffWith = predator;
        this.standoffTicks = ticks;
        this.standoffCooldown = 900;
        this.getNavigation().stop();
        this.watch(predator);
    }

    /** Runs - or, with the herd round it, first stands and faces the hunter (Walking with Dinosaurs). */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.level().isClientSide() || !predator.isAlive()) return;
        if (this.inStandoff() && this.standoffWith == predator) return;            // holding the line
        if (!(this.isEnemy(predator) && this.standsAgainst(predator)) && this.canStandOff(predator)) {
            int hold = 100 + this.random.nextInt(80);
            ModLog.info("{} and its herd STAND OFF against {}", ModLog.who(this), ModLog.who(predator));
            this.beginStandoff(predator, hold);
            for (Edmontosaurus e : this.level().getEntitiesOfClass(Edmontosaurus.class, this.getBoundingBox().inflate(20.0D, 8.0D, 20.0D),
                    e -> e != this && e.isAlive() && !e.isBaby() && !e.inStandoff() && e.canStandOff(predator))) {
                e.beginStandoff(predator, hold + e.random.nextInt(20));
            }
            return;
        }
        super.fleeFrom(predator, ticks);
    }

    /** It bolts (the stand-off is over for it). */
    private void bolt(LivingEntity predator) {
        this.standoffWith = null;
        this.standoffTicks = 0;
        this.standoffCooldown = Math.max(this.standoffCooldown, 600);
        super.fleeFrom(predator, 180);
    }

    /** One breaks ranks - and the whole herd stampedes after it. */
    private void breakRanks(LivingEntity predator, String why) {
        ModLog.info("{} BREAKS RANKS ({}) - the herd stampedes from {}", ModLog.who(this), why, ModLog.who(predator));
        for (Edmontosaurus e : this.level().getEntitiesOfClass(Edmontosaurus.class, this.getBoundingBox().inflate(28.0D, 10.0D, 28.0D),
                e -> e.isAlive() && (e.standoffWith == predator || e == this))) {
            e.bolt(predator);
        }
        for (Edmontosaurus calf : this.level().getEntitiesOfClass(Edmontosaurus.class, this.getBoundingBox().inflate(28.0D, 10.0D, 28.0D),
                e -> e.isAlive() && e.isBaby())) {
            calf.fleeFrom(predator, 180);
        }
    }

    private void tickStandoff() {
        if (this.standoffCooldown > 0) this.standoffCooldown--;
        LivingEntity p = this.standoffWith;
        if (p == null) return;
        if (!p.isAlive() || this.distanceToSqr(p) > 48.0D * 48.0D || this.isBaby()) {
            this.standoffWith = null;
            this.standoffTicks = 0;
            return;
        }
        float s = this.sizeScale() / MODEL_SCALE;
        double close = 7.0D * s;
        boolean comesOn = this.distanceToSqr(p) < close * close;
        boolean goesForUs = p instanceof net.minecraft.world.entity.Mob m && m.getTarget() instanceof Edmontosaurus
                && this.distanceToSqr(p) < (11.0D * s) * (11.0D * s);
        if (comesOn || goesForUs) {
            this.breakRanks(p, comesOn ? "the hunter came on" : "the hunter went for the herd");
            return;
        }
        if (--this.standoffTicks <= 0) {
            this.breakRanks(p, "its nerve broke");
            return;
        }
        // face it: the threat display (watch) - the females rear up and flail, the males bellow, combs flushed
        if (this.standoffTicks % 30 == 0) this.watch(p);
        if (!this.isActionLocked() && this.standoffTicks % 50 == 25 && this.random.nextInt(2) == 0) {
            this.playAction(this.isFemale() ? IndominusAction.FRILL_DISPLAY : IndominusAction.ROAR);
        }
    }

    // =========================================================================== the tail that survived a T. rex

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        if (attacker != null && this.inStandoff() && this.standoffWith != null) this.breakRanks(this.standoffWith, "it was attacked");
        boolean bite = attacker != null && !this.isBaby() && this.isAlive() && IndominusConfig.edmontoTailBite() > 0.0D
                && attacker instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby()
                && attacker.getBbWidth() * attacker.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.3F
                && !this.isFacing(attacker.getX(), attacker.getZ(), 110.0F)
                && this.random.nextDouble() < IndominusConfig.edmontoTailBite();
        if (bite) amount *= 0.5F;                                          // the jaws close on the tail, not the body
        boolean result = super.hurt(source, amount);
        if (bite && result && this.isAlive()) {
            int scars = Math.min(MAX_SCARS, this.getTailScars() + 1);
            this.entityData.set(DATA_SCARS, scars);
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;                    // it lurches forward out of the jaws
            this.push(-Mth.sin(yaw) * 0.7D, 0.15D, Mth.cos(yaw) * 0.7D);
            this.hurtMarked = true;
            if (attacker != null) this.bolt(attacker);
            ModLog.info("{} takes {}'s bite on its TAIL and tears free (scars: {})", ModLog.who(this), ModLog.who(attacker), scars);
        }
        return result;
    }

    /** How many bites to the tail it has survived (each leaves healed scars). */
    public int getTailScars() {
        return this.entityData.get(DATA_SCARS);
    }

    // =========================================================================== the comb & the breeding display

    /** The breeding season: the three days around each full moon (Minecraft's month is the eight-day moon cycle). */
    public boolean isBreedingSeason() {
        long day = Math.floorMod(this.level().getDayTime() / 24000L, 8L);
        return day == 7L || day == 0L || day == 1L;
    }

    public boolean combFlushed() {
        return this.entityData.get(DATA_COMB);
    }

    /** (Drives the shared animation state's flare value, which the renderer uses for the comb's display overlay.) */
    @Override
    public boolean isFrillFlared() {
        return this.combFlushed();
    }

    private boolean wantsComb() {
        return IndominusConfig.edmontoCombDisplay() && this.isAlive() && this.hasComb() && this.getHealth() >= this.getMaxHealth() * 0.4F
                && (this.isBreedingSeason() || this.isInLove() || this.inStandoff());
    }

    /** A flushed male shows his comb to the nearest female and bellows; a well-fed one may be won over. */
    private void tickCourtship() {
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isActionLocked()) this.playAction(IndominusAction.RUMBLE, true);
        if (this.courtCooldown > 0) {
            this.courtCooldown--;
            return;
        }
        if (!this.combFlushed() || this.inStandoff() || this.isFleeing() || this.isHungry() || this.getTarget() != null
                || this.isActionLocked() || !this.onGround() || this.getBehaviourState() != IndominusState.IDLE || this.random.nextInt(20) != 0) {
            return;
        }
        Edmontosaurus her = null;
        double best = 20.0D * 20.0D;
        for (Edmontosaurus e : this.level().getEntitiesOfClass(Edmontosaurus.class, this.getBoundingBox().inflate(20.0D, 6.0D, 20.0D),
                e -> e != this && e.isAlive() && !e.isBaby() && e.isFemale())) {
            double d = this.distanceToSqr(e);
            if (d < best && this.hasLineOfSight(e)) {
                best = d;
                her = e;
            }
        }
        if (her == null) {
            this.courtCooldown = 200;
            return;
        }
        this.courtCooldown = 1600 + this.random.nextInt(1400);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(her, 30.0F, 30.0F);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        her.getLookControl().setLookAt(this, 30.0F, 30.0F);
        if (her.answerIn <= 0) her.answerIn = IndominusAction.FRILL_DISPLAY.duration + 10 + this.random.nextInt(20);
        ModLog.info("{} shows his comb to {} (breeding display)", ModLog.who(this), ModLog.who(her));
        if (this.naturalBreeding() && this.random.nextInt(3) == 0 && this.getAge() == 0 && her.getAge() == 0
                && this.canFallInLove() && her.canFallInLove() && !this.isInLove() && !her.isInLove() && !her.isHungry()
                && this.herdSize(48.0D) < this.maxHerdSize() + 4) {
            this.setInLove(null);
            her.setInLove(null);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HEART, her.getX(), her.getY() + her.getBbHeight() + 0.5D, her.getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
            }
            ModLog.info("{} won {} over with his comb", ModLog.who(this), ModLog.who(her));
        }
    }

    // =========================================================================== migration (HerbivoreMigrationGoal)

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
        return IndominusConfig.edmontoMigration();
    }

    @Override
    public int migrationInterval() {
        return IndominusConfig.edmontoMigrationDays() * 24000;
    }

    @Override
    public int migrationDistance() {
        return IndominusConfig.edmontoMigrationDistance();
    }

    @Override
    public int migrationCooldown() {
        return this.migrationCooldown;
    }

    @Override
    public void setMigrationCooldown(int ticks) {
        this.migrationCooldown = ticks;
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Edmontosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Edmontosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Edmontosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.EDMONTOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Edmontosaurus baby = ModEntities.EDMONTOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Edmontosaurus e && this.random.nextBoolean() ? e.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkEdmontosaurusSpawnRules(EntityType<Edmontosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.migrationCooldown > 0) this.migrationCooldown--;
        this.tickStandoff();
        boolean comb = this.wantsComb();
        if (comb != this.combFlushed()) this.entityData.set(DATA_COMB, comb);
        this.tickCourtship();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CourtCooldown", this.courtCooldown);
        tag.putInt("TailScars", this.getTailScars());
        tag.putInt("MigrationCooldown", this.migrationCooldown);
        tag.putFloat("MigrationHeading", this.migrationHeading);
        if (this.migrationTarget != null) tag.put("MigrationTarget", NbtUtils.writeBlockPos(this.migrationTarget));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.courtCooldown = tag.getInt("CourtCooldown");
        this.entityData.set(DATA_SCARS, Mth.clamp(tag.getInt("TailScars"), 0, MAX_SCARS));
        if (tag.contains("MigrationCooldown")) this.migrationCooldown = tag.getInt("MigrationCooldown");
        if (tag.contains("MigrationHeading")) this.migrationHeading = tag.getFloat("MigrationHeading");
        this.migrationTarget = NbtUtils.readBlockPos(tag, "MigrationTarget").orElse(null);
    }

    // =========================================================================== sounds (the Edmontosaurus recordings)

    /** A big animal's deep voice; every one its own; a calf's high, deepening as it grows. */
    @Override
    public float getVoicePitch() {
        long bits = this.getUUID().getMostSignificantBits();
        float voice = 0.88F + ((bits >>> 40) & 0xFF) / 255.0F * 0.16F;
        float jitter = (this.random.nextFloat() - this.random.nextFloat()) * 0.04F;
        if (this.isBaby()) {
            float youth = Mth.clamp(-this.getAge() / 24000.0F, 0.0F, 1.0F);
            return voice * (1.1F + 0.3F * youth) + jitter;
        }
        return voice * (this.isFemale() ? 1.04F : 0.95F) + jitter;
    }

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.EDMONTO_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.EDMONTO_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.EDMONTO_CALF.get() : this.isSoundingAlarm() ? this.alarmSound()
                    : this.inStandoff() || this.combFlushed() ? ModSounds.EDMONTO_BELLOW.get() : this.callSound();
            case RUMBLE -> this.isBaby() ? ModSounds.EDMONTO_CALF.get() : this.callSound();
            case FRILL_DISPLAY -> this.isBaby() ? ModSounds.EDMONTO_CALF.get() : ModSounds.EDMONTO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.EDMONTO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.EDMONTO_STEP.get();
            case HISS, SNARL, STARTLE, CHIRP -> this.isBaby() ? ModSounds.EDMONTO_CALF.get() : ModSounds.EDMONTO_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.EDMONTO_CALF.get() : ModSounds.EDMONTO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 8.0F : 5.0F;
            case RUMBLE -> 4.0F;
            case FRILL_DISPLAY -> 4.5F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.EDMONTO_CALF.get() : ModSounds.EDMONTO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.EDMONTO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.EDMONTO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.EDMONTO_STEP.get();
    }
}
