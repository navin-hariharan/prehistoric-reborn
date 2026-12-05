package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusLeaveWaterGoal;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.ai.SuchomimusShallowsGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Suchomimus ("crocodile mimic"): the big fish-eating spinosaurid of the Early Cretaceous river deltas of Niger -
 * longer and heavier than the Baryonyx, smaller than the Spinosaurus. A very long, low crocodile snout full of some
 * hundred hooked teeth, powerful arms with a huge sickle thumb claw, a low ridge along its back (Jurassic World:
 * Chaos Theory, Jurassic World Evolution, Jurassic World: The Exhibition). Built on the shared senses and AI, with:
 * <ul>
 *   <li><b>Fishing</b> (the shared {@link RiverFishing}, its own style): hungry - or now and then just peckish - it wades
 *       in, stands motionless over the water like a heron, then snaps the fish out sideways with its long jaws, holds it
 *       up and swallows it. Feed one raw fish by hand, too.</li>
 *   <li><b>At the water's edge</b>: by day it stands in the shallows at the bank and watches. Whatever comes to the
 *       water - an animal on the bank, a player wading - gets the <b>crocodile snap</b>: a sudden surge and a sideways
 *       snap of the jaws from several blocks away, a harder bite that grips and <b>drags</b> the victim toward the
 *       water (and under, if it is already in it).</li>
 *   <li><b>A swimmer</b>: it swims and wades nearly as fast as it walks, holds its breath a long time, doesn't hurry out
 *       of the water like the others, and reaches what swims.</li>
 *   <li><b>The sickle thumb claws</b>: a claw swipe opens bleeding wounds (laceration).</li>
 *   <li><b>Food</b>: fish first; animals and the smaller dinosaurs when it is hungry.</li>
 *   <li><b>Rivals</b>: other big predators (the Baryonyx above all - they fish the same rivers) - but it <b>gives way to a
 *       Spinosaurus</b>: head low, it backs off and leaves the water to it, and only fights one when it is cornered.
 *       (The Ceratosaurus fears it in turn.)</li>
 *   <li>A natural predator: it hunts when hungry, fights back, and goes for people (config).</li>
 *   <li><b>Four colour schemes</b>: Chaos Theory (the series' orange, leopard-spotted animal with a lime-green belly and
 *       black feet), Tenere, Delta and Slate; a hatchling takes a parent's. Males and females.</li>
 * </ul>
 */
public class Suchomimus extends IndominusRex {

    /** Renderer scale: hips ~2.7 blocks up, ~12 blocks from snout to tail tip. */
    public static final float SUCHO_MODEL_SCALE = 0.92F;
    /** The colour schemes, by variant id (textures/entity/suchomimus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"chaos_theory", "tenere", "delta", "slate"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/suchomimus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/suchomimus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Fish it looks for this far away (blocks, horizontally). */
    public static final double FISH_RANGE = 24.0D;
    /** The crocodile snap: from this far (blocks, adult) ... */
    private static final double SNAP_MIN = 2.5D;
    private static final double SNAP_MAX = 8.0D;
    /** ... a bite this much harder than its usual one, which grips and drags. */
    private static final float SNAP_BITE = 1.35F;
    /** How close a Spinosaurus may come before it gives way (blocks). */
    private static final double GIVE_WAY_RANGE = 14.0D;

    @Nullable
    private RiverFishing fishing;
    private int snapCooldown;
    /** The bite in progress is the crocodile snap (resolveAttack grips and drags). */
    private boolean edgeSnap;
    /** Standing in the shallows at the bank, watching (SuchomimusShallowsGoal). */
    private boolean wading;
    private int giveWayCooldown;

    public Suchomimus(EntityType<? extends Suchomimus> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the very long, low head out on the long neck; the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 7.3F, 5.0F);
        this.placePart("neck", 4.2F, 4.5F);
        this.placePart("tail_base", -2.7F, 3.6F);
        this.placePart("tail_mid", -5.4F, 3.3F);
        this.placePart("tail_tip", -7.9F, 3.0F);
        // at home in rivers: water is no obstacle to it
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createSuchomimusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.85D)       // swims and wades nearly as fast as it walks
                .add(Attributes.OXYGEN_BONUS, 6.0D);                    // holds its breath a long time
    }

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    /** The heron's way: it stands motionless over the fish, then snaps it out sideways with its long jaws. */
    private static final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return IndominusConfig.suchoFishing();
        }

        @Override
        public float adultModelScale() {
            return SUCHO_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.SUCHO_ATTACK.get();
        }

        @Override
        public double range() {
            return FISH_RANGE;
        }

        @Override
        public double strikeAhead() {
            return 4.4D;                                                 // the long snout, not the claws
        }

        @Override
        public double reach() {
            return 2.2D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 24;
        }

        @Override
        public double mouthAhead() {
            return 6.2D;
        }

        @Override
        public double mouthUp() {
            return 4.7D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the water with its long jaws";
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it doesn't hurry out of the water like the others: only after a long swim with nothing to do in it
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusLeaveWaterGoal);
        this.goalSelector.addGoal(2, new IndominusLeaveWaterGoal(this) {
            @Override
            public boolean canUse() {
                return Suchomimus.this.swimTicks() >= 160 && !Suchomimus.this.isFishing() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
        this.goalSelector.addGoal(8, new SuchomimusShallowsGoal(this));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Suchomimus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.fishing().isHolding()) name += " (eating a fish)";
        else if (this.fishing().isFishing()) name += " (fishing)";
        else if (this.wading) name += " (watching from the shallows)";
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
        return SUCHO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** No chameleon skin to lie hidden with: having lost its quarry it searches for it instead. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** A fish (or anything it holds) is held in its jaws (the model's jaw-hold pose: head up, a shake, then a swallow). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    public boolean isFishing() {
        return this.fishing().isFishing();
    }

    public boolean isWading() {
        return this.wading;
    }

    public void setWading(boolean wading) {
        this.wading = wading;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** It gives way to a Spinosaurus (no rival of its own size: it backs off); the other big predators are rivals. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Spinosaurus) return !IndominusConfig.suchoGivesWay() && super.isRival(other);
        return super.isRival(other);
    }

    /** A pair can be any male and female (they don't fight strangers of their kind at the river: they share it). */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** Never fights its own kind: every other Suchomimus shares the river with it. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Suchomimus && other != this;
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        // a Spinosaurus: only when it is cornered - it attacked it and it is too hurt to get away
        if (e instanceof Spinosaurus && IndominusConfig.suchoGivesWay()) {
            return this.provokedBy(e) && this.getHealth() < this.getMaxHealth() * 0.35F && e.isAlive() && this.canAttack(e);
        }
        return super.isHuntable(e);
    }

    /** It hunts what swims: a player or a mob in the water is in reach (fish are caught by the fishing goal instead). */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e.isInWater() && !(e instanceof AbstractFish) && (this.isInWater() || e.getY() > this.getY() - 4.0D)
                && e.getY() <= this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE) {
            return true;
        }
        return super.canReach(e);
    }

    /** Raw fish by hand, as well as meat. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || super.isFood(stack);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        this.fishing().abandon();
        this.wading = false;
    }

    // =========================================================================== the water's edge: the crocodile snap

    /** Standing in the water, or at its very edge. */
    public boolean atWaterEdge() {
        return this.isInWater() || waterNear(this, 1);
    }

    /** Is there water at (or right beside) this creature's feet? */
    public static boolean waterNear(LivingEntity e, int radius) {
        if (e.isInWater()) return true;
        BlockPos feet = e.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(feet.offset(-radius, -1, -radius), feet.offset(radius, 0, radius))) {
            if (e.level().getFluidState(p).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Hunt goal: the crocodile snap at quarry that has come down to the water while it stands in it (or at the edge). */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || !IndominusConfig.suchoWaterSnap() || this.snapCooldown > 0 || this.isActionLocked()
                || this.isAttacking()) {
            return false;
        }
        if (!this.atWaterEdge() || !waterNear(target, 2) || target.isUnderWater()) return false;
        float s = this.sizeScale() / SUCHO_MODEL_SCALE;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (h < SNAP_MIN * s || h > SNAP_MAX * s || dy < -2.5D || dy > 3.0D || !this.isFacing(target.getX(), target.getZ(), 45.0F)
                || !this.clearSight(target)) {
            return false;
        }
        this.waterSnap(target, h);
        return true;
    }

    /** The snap: a sudden low surge out of the shallows and a sideways strike of the long jaws. */
    private void waterSnap(LivingEntity target, double h) {
        ModLog.info("{} SNAPS from the water's edge at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.wading = false;
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double surge = Mth.clamp((h - 3.0D) * 0.09D, 0.15D, 0.55D);
        Vec3 dir = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ()).normalize();
        this.setDeltaMovement(dir.x * surge, this.isInWater() ? 0.2D : 0.1D, dir.z * surge);
        this.hasImpulse = true;
        this.edgeSnap = true;
        this.startAttack(IndominusAction.BITE, target);
        this.snapCooldown = 90 + this.random.nextInt(50);
        if (this.isInWater() && this.level() instanceof ServerLevel sl) {
            float s = this.sizeScale() / SUCHO_MODEL_SCALE;
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0D * s, this.getZ(), 50, 1.2D * s, 0.4D, 1.2D * s, 0.25D);
            SoundEvent splash = VanillaSounds.get("entity.player.splash.high_speed");
            if (splash != null) this.playSound(splash, 2.0F, 0.75F);
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE && this.edgeSnap) {
            this.edgeSnap = false;
            float size = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 9.0D, 50.0F, false) && this.clearSight(target)
                    && this.distanceTo(target) < 6.5D * size + target.getBbWidth()) {
                this.hurtOne(target, SNAP_BITE, 0.0F);
                if (this.getLastHurtMob() == target && target.isAlive()) this.drag(target);
            }
            return;
        }
        super.resolveAttack(action, target);
        // the sickle thumb claws open bleeding wounds
        if (action == IndominusAction.CLAW_SWIPE && IndominusConfig.suchoThumbClaws() && target != null && target.isAlive()
                && this.getLastHurtMob() == target && this.inArc(target, 7.0D, 60.0F, false)) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 40 * level, level), this);
            ModLog.debug("{} lacerates {} with its thumb claws (level {})", ModLog.who(this), ModLog.who(target), level + 1);
        }
    }

    /** Gripped: dragged toward the water (and under it, if it is already in it) and held for a moment. */
    private void drag(LivingEntity victim) {
        Vec3 pull = this.position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D);
        if (pull.lengthSqr() > 1.0E-4D) {
            pull = pull.normalize().scale(0.7D);
            boolean under = victim.isInWater();
            victim.setDeltaMovement(victim.getDeltaMovement().add(pull.x, under ? -0.45D : 0.12D, pull.z));
            victim.hurtMarked = true;
            ModLog.info("{} DRAGS {} {}", ModLog.who(this), ModLog.who(victim), under ? "under the water" : "toward the water");
        }
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2), this);
    }

    // =========================================================================== giving way to a Spinosaurus

    /** A Spinosaurus close by (or coming at it): head low, it backs off and leaves the river to it. */
    private void tickGiveWay() {
        if (!IndominusConfig.suchoGivesWay() || this.isBaby() || this.giveWayCooldown > 0 || (this.tickCount + this.getId()) % 10 != 0) return;
        if (this.getBehaviourState() == IndominusState.SUBMIT || this.isRetreating()) return;
        Spinosaurus spino = null;
        double best = GIVE_WAY_RANGE * GIVE_WAY_RANGE;
        for (Spinosaurus other : this.level().getEntitiesOfClass(Spinosaurus.class, this.getBoundingBox().inflate(GIVE_WAY_RANGE),
                e -> e.isAlive() && !e.isBaby())) {
            double d = this.distanceToSqr(other);
            if (d < best && (this.hasLineOfSight(other) || d < 6.0D * 6.0D)) {
                best = d;
                spino = other;
            }
        }
        if (spino == null) return;
        if (this.getTarget() == spino && this.isHuntable(spino)) return;          // cornered: it fights
        ModLog.info("{} GIVES WAY to {} - backs off", ModLog.who(this), ModLog.who(spino));
        this.fishing().pause(600);
        this.wading = false;
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() == spino) this.setTarget(null);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
        this.beginSubmit(spino, 90, true);
        this.giveWayCooldown = 200;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (amount >= 4.0F) this.fishing().drop();                      // startled: the fish slips out
            this.wading = false;
            // bitten by a Spinosaurus: it gets out of its way (unless it is cornered and fights for its life)
            if (source.getEntity() instanceof Spinosaurus spino && IndominusConfig.suchoGivesWay() && !this.isHuntable(spino)) {
                this.fleeFrom(spino, 160);
            }
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.snapCooldown > 0) this.snapCooldown--;
        if (this.giveWayCooldown > 0) this.giveWayCooldown--;
        if (this.getTarget() == null) this.edgeSnap = false;
        this.fishing().tick();
        this.tickGiveWay();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.suchoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.suchoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.suchoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.suchoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.suchoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.suchoArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Suchomimus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Suchomimus;            // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Suchomimus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SUCHOMIMUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Suchomimus baby = ModEntities.SUCHOMIMUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Suchomimus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkSuchomimusSpawnRules(EntityType<Suchomimus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SnapCooldown", this.snapCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.snapCooldown = tag.getInt("SnapCooldown");
    }

    // =========================================================================== sounds (the Suchomimus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.SUCHO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.SUCHO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.SUCHO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.SUCHO_STEP.get();
            case NUZZLE, EGG_NUDGE -> ModSounds.SUCHO_CALL.get();               // the mate call, to its mate and eggs
            case CHIRP, RUMBLE, YAWN -> ModSounds.SUCHO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action) * 0.85F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.SUCHO_THREAT.get() : null;
        if (this.wading || this.isFishing()) return this.random.nextInt(3) == 0 ? ModSounds.SUCHO_AMBIENT.get() : null;   // quiet, watching
        return ModSounds.SUCHO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SUCHO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SUCHO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.2F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.6F : 0.96F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SUCHO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.85F;
    }
}
