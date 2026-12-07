package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.ai.IndominusLeaveWaterGoal;
import com.prehistoricreborn.entity.ai.SpinosaurusWaterGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Spinosaurus: the great sail-backed river hunter (Jurassic Park III; the Kem Kem beds of North Africa). Longer than
 * the T. rex, a little lighter, built on the shared senses and AI, with:
 * <ul>
 *   <li><b>Semi-aquatic</b>: it swims fast and holds its breath a long time, never hurries out of the water like the
 *       others, and walks to rivers and lakes to <b>stalk the banks</b>.</li>
 *   <li><b>The ambush from the water</b>: it sinks low in deep water - only the sail showing - and waits. When prey
 *       comes to the bank it creeps closer along the bottom and <b>bursts out of the water</b> in a lunge.</li>
 *   <li><b>Fishing</b>: hungry, it snaps up fish and squid and eats them on the spot.</li>
 *   <li><b>The rivalry with the T. rex</b> (the film's fight): a natural predator that leaves most things alone, but
 *       it seeks out every T. rex it hears or sees nearby and fights it; a beaten rex (a quarter of its health left)
 *       is finished with a <b>neck-snapping bite</b>.</li>
 *   <li>Crocodile jaws and <b>big hand claws</b>: a claw swipe pins smaller prey.</li>
 *   <li><b>Four colour schemes</b> (Isla Sorna - the film's look -, Kem Kem, Nile, Crimson); a hatchling takes a
 *       parent's.</li>
 * </ul>
 */
public class Spinosaurus extends IndominusRex {

    /** Renderer scale: ~5.7 blocks to the top of the sail, ~16 blocks from snout to tail tip. */
    public static final float SPINO_MODEL_SCALE = 1.05F;
    /** The colour schemes, by variant id (textures/entity/spinosaurus/<name>.png). Never reorder (saved, and on eggs). */
    public static final String[] VARIANT_NAMES = {"isla_sorna", "kem_kem", "nile", "crimson"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/spinosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/spinosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Lying in wait submerged (synced: the low crouch, and Jade). */
    private static final EntityDataAccessor<Boolean> DATA_LURKING = SynchedEntityData.defineId(Spinosaurus.class, EntityDataSerializers.BOOLEAN);

    /** How far it hears / scents a T. rex and goes to find it. */
    public static final double RIVAL_RANGE = 48.0D;
    /** A T. rex this weak (fraction of its health) gets the neck-snapping bite. */
    private static final float NECK_SNAP_HEALTH = 0.25F;

    private int rivalCheckCooldown = 40;
    private int rivalRushCooldown;
    private int lungeCooldown = 40;
    /** The bite under way is the neck-snap finisher. */
    private boolean neckSnap;
    /** Ticks lurking without its water goal running (on the hunt from the water, or listening): it surfaces after a while. */
    private int lurkHold;
    /** Running its water goal (going to the water, patrolling, lying in wait). */
    private boolean waterGoalActive;

    public Spinosaurus(EntityType<? extends Spinosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 115;
        // the long, low crocodile head out on the long neck; the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 7.4F, 4.1F);
        this.placePart("neck", 4.8F, 3.45F);
        this.placePart("tail_base", -2.75F, 2.65F);
        this.placePart("tail_mid", -5.45F, 2.4F);
        this.placePart("tail_tip", -8.1F, 2.25F);
    }

    public static AttributeSupplier.Builder createSpinosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.9D)        // a strong swimmer: nearly its land speed in water
                .add(Attributes.OXYGEN_BONUS, 8.0D);                    // holds its breath ~2 minutes
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LURKING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it doesn't hurry out of the water like the others: only when it has no reason to be in it
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusLeaveWaterGoal);
        this.goalSelector.addGoal(2, new IndominusLeaveWaterGoal(this) {
            @Override
            public boolean canUse() {
                return !Spinosaurus.this.prefersWater() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new SpinosaurusWaterGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Spinosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isLurking() ? name + " (lurking)" : name;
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
        return SPINO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** It hides in the water, not at a player's hiding place: having lost its quarry it searches for it. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back - but it always goes for a T. rex. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * What it goes for once it SEES it: players and villagers (config); every adult T. rex (its rival); animals, fish
     * and squid only when it is hungry or needs to heal ({@link #isPrey}); anything else only if it attacked it.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof IndominusRex other) {
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.provokedBy(other) && !this.isAlly(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.4F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        return this.provokedBy(e) && strongEnough;
    }

    /** A fish-eater: raw fish lying about - or held out to it - is food too (and what its hatchlings can eat). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return Pteranodon.isFish(stack) || super.isFood(stack);
    }

    /** Fish and squid are food too (when it is hungry); everything else as for the other big predators. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (isFish(entity)) {
            return IndominusConfig.spinoFishing() && this.canHunt() && (this.wantsFood() || this.needsHealing());
        }
        return super.isPrey(entity);
    }

    /** It can catch fish and squid: in the water with them, or close to them from the bank. */
    @Override
    public boolean canReach(LivingEntity e) {
        if (isFish(e) && e.isInWater()) {
            return IndominusConfig.spinoFishing() && (this.isInWater() || this.distanceToSqr(e) < 12.0D * 12.0D);
        }
        return super.canReach(e);
    }

    public static boolean isFish(LivingEntity e) {
        return e instanceof AbstractFish || e instanceof Squid;
    }

    /**
     * The T. rex is its rival (the film's fight): it always goes for an adult one. Strangers of its own kind are rivals
     * as for the others (clans); any other big dinosaur is left alone unless it starts the fight.
     */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other == this || !other.isAlive() || this.isBaby()) return false;
        if (other instanceof TyrannosaurusRex) return IndominusConfig.spinoRexRivalry() && !other.isBaby();
        if (!this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != null && target != old && !this.level().isClientSide()) {
            this.lurkHold = 0;
            if (target instanceof TyrannosaurusRex) ModLog.info("{} CHALLENGES its rival {}", ModLog.who(this), ModLog.who(target));
        }
    }

    // =========================================================================== the rivalry: it seeks out the T. rex

    /** Every 2 s: an adult T. rex within 48 blocks? Seen: the fight is on. Not seen: it goes to find it (heard, scented). */
    private void seekRival() {
        if (--this.rivalCheckCooldown > 0) return;
        this.rivalCheckCooldown = 40;
        if (!IndominusConfig.spinoRexRivalry() || this.isBaby() || this.getTarget() != null || this.isRetreating() || !this.canHunt()
                || this.getHealth() < this.getMaxHealth() * 0.5F) {
            return;
        }
        TyrannosaurusRex nearest = null;
        double best = RIVAL_RANGE * RIVAL_RANGE;
        for (TyrannosaurusRex rex : this.level().getEntitiesOfClass(TyrannosaurusRex.class, this.getBoundingBox().inflate(RIVAL_RANGE),
                r -> r.isAlive() && !r.isBaby())) {
            double d = this.distanceToSqr(rex);
            if (d < best) {
                best = d;
                nearest = rex;
            }
        }
        if (nearest == null) return;
        if (this.canSee(nearest, false) && this.isHuntable(nearest)) {
            this.setTarget(nearest);
        } else if (this.rivalRushCooldown <= 0) {
            this.rivalRushCooldown = 300;
            if (this.isLurking()) this.setLurking(false);
            this.rushTo(nearest.position(), 1.0F, "scents its rival " + ModLog.who(nearest));
        }
    }

    // =========================================================================== attacks

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby()) return false;
        // the finisher: a beaten T. rex, within reach of its jaws - the neck-snapping bite
        if (target instanceof TyrannosaurusRex rex && rex.getHealth() <= rex.getMaxHealth() * NECK_SNAP_HEALTH && this.canBite(rex)
                && !this.isAttacking()) {
            ModLog.info("{} goes for the NECK of {}", ModLog.who(this), ModLog.who(rex));
            this.neckSnap = true;
            this.startAttack(IndominusAction.BITE, rex);
            return true;
        }
        // the ambush from the water: it bursts out at prey on the bank (or wading in the shallows)
        if (IndominusConfig.spinoWaterAmbush() && this.lungeCooldown <= 0 && this.isInWater() && !target.isUnderWater()) {
            float s = this.sizeScale() / MODEL_SCALE;
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            double dy = target.getY() - this.getY();
            if (h > 3.0D * s && h < 11.0D * s && dy > -2.0D && dy < 4.5D && this.isFacing(target.getX(), target.getZ(), 50.0F)) {
                this.lungeFromWater(target);
                return true;
            }
        }
        return false;
    }

    /** Bursts out of the water at its quarry: a great surge forward and up, jaws first (lands on tick 10). */
    public void lungeFromWater(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} BURSTS OUT OF THE WATER at {} ({} blocks{})", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1),
                this.isLurking() ? ", from its ambush" : "");
        boolean ambush = this.isLurking();
        this.setLurking(false);
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.9D, 6.0D, 12.0D);
        double horizontal = 0.11D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 1.2D + 0.04D * t * t) / t * 1.1D, 0.35D, 0.9D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.lungeCooldown = ambush ? 160 : 100 + this.random.nextInt(60);
        if (this.level() instanceof ServerLevel sl) {
            float s = this.sizeScale() / MODEL_SCALE;
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.5D * s, this.getZ(), 80, 1.6D * s, 0.6D, 1.6D * s, 0.3D);
            sl.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.5D, this.getZ(), 30, 1.2D * s, 0.6D, 1.2D * s, 0.1D);
        }
        SoundEvent splash = VanillaSounds.get("entity.player.splash.high_speed");
        if (splash != null) this.playSound(splash, 2.5F, 0.6F);
        this.playSound(ModSounds.SPINO_ROAR.get(), 3.0F, this.getVoicePitch());
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 4.5D * s + target.getBbWidth() + 1.5D) {
                this.hurtOne(target, 1.3F, 1.2F);
                if (!(target instanceof IndominusRex)) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);
                this.eatIfFish(target);
            } else {
                ModLog.debug("{} lunge missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.BITE && this.neckSnap) {
            this.neckSnap = false;
            if (target instanceof TyrannosaurusRex && target.isAlive() && this.inArc(target, 9.0D, 55.0F, false)
                    && this.headCenter().distanceTo(target.getBoundingBox().getCenter()) < 7.0D * s + target.getBbWidth()) {
                this.snapNeck(target);
                return;
            }
        }
        super.resolveAttack(action, target);
        if (target == null) return;
        if (action == IndominusAction.CLAW_SWIPE && target.isAlive() && !(target instanceof IndominusRex) && target.getBbWidth() < 1.6F
                && this.inArc(target, 6.5D, 60.0F, false)) {
            // the big thumb claws hook it and pin it down
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3), this);
            ModLog.debug("{} pins {} with its claws", ModLog.who(this), ModLog.who(target));
        }
        if (action == IndominusAction.BITE || action == IndominusAction.CLAW_SWIPE) this.eatIfFish(target);
    }

    /** The film's finisher: the jaws close on the beaten rex's neck and it is wrenched round with a crack. */
    private void snapNeck(LivingEntity rex) {
        ModLog.info("{} SNAPS THE NECK of {}", ModLog.who(this), ModLog.who(rex));
        rex.hurt(this.damageSources().mobAttack(this), rex.getMaxHealth() * 6.0F);
        SoundEvent crack = VanillaSounds.get("block.bone_block.break");
        if (crack != null) this.level().playSound(null, rex.getX(), rex.getY() + rex.getBbHeight() * 0.8D, rex.getZ(), crack,
                this.getSoundSource(), 3.0F, 0.55F);
        this.setLastHurtMob(rex);
        this.playAction(IndominusAction.TEAR);
    }

    /** A fish or squid it caught is swallowed on the spot. */
    private void eatIfFish(LivingEntity target) {
        if (!isFish(target) || target.isAlive()) return;
        ModLog.info("{} catches and swallows {}", ModLog.who(this), ModLog.who(target));
        this.onAte();
        if (!this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
    }

    // =========================================================================== the water

    public boolean isLurking() {
        return this.entityData.get(DATA_LURKING);
    }

    /** Sinks low in the water and lies in wait (only the sail shows), or comes up again. */
    public void setLurking(boolean lurking) {
        if (lurking == this.isLurking()) return;
        this.entityData.set(DATA_LURKING, lurking);
        this.setCrouchedLow(lurking);
        this.lurkHold = 0;
        ModLog.info("{} {}", ModLog.who(this), lurking ? "SINKS LOW in the water and lies in wait" : "comes up out of its ambush");
    }

    public void setWaterGoalActive(boolean active) {
        this.waterGoalActive = active;
    }

    /** Has it a reason to be in the water now (lying in wait, patrolling the river, hunting there)? Not at night. */
    public boolean prefersWater() {
        return this.isLurking() || this.waterGoalActive && !this.isRestTime();
    }

    /** Can it lie in wait here (adult, awake, nothing to do, the ambush allowed)? */
    public boolean canLurk() {
        return IndominusConfig.spinoWaterAmbush() && this.isAlive() && !this.isBaby() && !this.isRetreating() && !this.isRestTime()
                && this.getTarget() == null && !this.isInLove();
    }

    /** Lying in wait it doesn't float up: it sinks to the bottom (vanilla floats a mob over this depth). */
    @Override
    public double getFluidJumpThreshold() {
        return this.isLurking() ? 1000.0D : super.getFluidJumpThreshold();
    }

    private void tickWater() {
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        if (this.isInWater() && this.isThirsty()) this.onDrank();             // it drinks as it swims
        if (!this.isLurking()) return;
        if (!this.waterGoalActive) this.lurkHold++;
        boolean outOfBreath = this.getAirSupply() < this.getMaxAirSupply() * 0.35F;
        if (!this.isInWater() || outOfBreath || this.lurkHold > 240 || this.isRetreating() || this.isBaby()) {
            this.setLurking(false);
            return;
        }
        if (this.tickCount % 25 == 0 && this.level() instanceof ServerLevel sl) {
            Vec3 head = this.headCenter();
            sl.sendParticles(ParticleTypes.BUBBLE, head.x, head.y, head.z, 2, 0.3D, 0.2D, 0.3D, 0.02D);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.rivalRushCooldown > 0) this.rivalRushCooldown--;
        if (this.getTarget() == null || !this.isAttacking()) this.neckSnap = false;
        this.tickWater();
        this.seekRival();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isLurking() && source.getEntity() != null) this.setLurking(false);
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Lurking", this.isLurking());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Lurking")) {
            this.entityData.set(DATA_LURKING, true);
            this.setCrouchedLow(true);
        }
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.spinoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.spinoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.spinoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.spinoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.spinoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.spinoArmor();
    }

    // =========================================================================== breeding

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Spinosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SPINOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Spinosaurus baby = ModEntities.SPINOSAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Spinosaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Spinosaurus;          // (super checks the sexes)
    }

    /** (No natural spawns: every Spinosaurus is hatched from the lab. Kept for the spawn placement registration.) */
    public static boolean checkSpinosaurusSpawnRules(EntityType<Spinosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Spinosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.getTarget() instanceof TyrannosaurusRex ? ModSounds.SPINO_CALL.get() : ModSounds.SPINO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.SPINO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.SPINO_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.SPINO_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.SPINO_CHIRP.get() : ModSounds.SPINO_AMBIENT.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.SPINO_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SPINO_STEP.get();
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.SPINO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking()) return this.random.nextInt(3) == 0 ? ModSounds.SPINO_BREATH.get() : null;   // a low breath, no calls
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.SPINO_CHIRP.get() : ModSounds.SPINO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.SPINO_CHIRP.get() : ModSounds.SPINO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SPINO_DEATH.get();
    }
}
