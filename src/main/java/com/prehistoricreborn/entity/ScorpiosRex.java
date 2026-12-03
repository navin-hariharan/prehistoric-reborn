package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.effect.ScorpiosVenom;
import com.prehistoricreborn.entity.ai.ScorpiosFireGoal;
import com.prehistoricreborn.entity.ai.ScorpiosPerchGoal;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Scorpios rex (E750) - Dr. Wu's first hybrid, from Jurassic World: Camp Cretaceous. Built on the shared rig and
 * senses (infrared eyesight, hearing, touch, hunting phases, retreat-heal-return, swimming), with everything the
 * series shows:
 * <ul>
 *   <li><b>Feral:</b> attacks anything it sees - players, villagers, animals, monsters, the Indominus, the T. rex -
 *       and other adult Scorpios too (mother and grown offspring fight). Only its own hatchlings are spared.</li>
 *   <li><b>Venomous quills</b> on the tail, the neck and the forearms: the SPINE STRIKE arches the tail over the back
 *       and flicks a volley of quills ({@link ScorpiosQuill}); each one stacks scorpionfish venom
 *       ({@link com.prehistoricreborn.effect.ScorpiosVenomEffect}): lethargy, weakness, disorientation, and from three
 *       quills it can kill. Cure: drink milk. Raised quills hurt whatever touches it.</li>
 *   <li><b>Climbs</b> walls and tree trunks (tree-frog DNA, semi-prehensile tail), perches in trees and
 *       <b>pounces</b> from above or across open ground; clears gates and fences by climbing them.</li>
 *   <li><b>Night hunter:</b> sees as well in the dark as in daylight (better, in fact), red eyes glowing; sleeps by day.</li>
 *   <li><b>Fragmented, unpredictable mind:</b> swings between calm and frenzy; easily distracted by noises (even
 *       off a quarry it can see); mesmerised by fire; drawn to lightning strikes.</li>
 *   <li>Its roar starts stampedes. It kills more than it eats.</li>
 *   <li><b>Parthenogenesis:</b> a well-fed Scorpios lays eggs on its own; the young grow up twice as fast.</li>
 *   <li>Immune to its own venom. No camouflage.</li>
 * </ul>
 */
public class ScorpiosRex extends IndominusRex {

    /** Renderer scale: about 3.1 blocks tall to the back (smaller than the Indominus, bigger than a raptor). */
    public static final float SCORPIOS_MODEL_SCALE = 0.78F;
    private static final ResourceLocation FRENZY_SPEED = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "scorpios_frenzy");

    private boolean frenzy;
    private int nextMoodSwing = 1200;
    private int spineCooldown = 60;
    private int pounceCooldown = 40;
    private int distractCooldown;
    private int mealsAlone;
    private boolean perched;
    private int thornsCooldown;

    public ScorpiosRex(EntityType<? extends ScorpiosRex> type, Level level) {
        super(type, level);
        this.xpReward = 90;
        this.placePart("head", 5.7F, 3.85F);
        this.placePart("neck", 3.6F, 3.05F);
        // it climbs through trees instead of smashing through the canopy
        this.setPathfindingMalus(PathType.LEAVES, -1.0F);
    }

    public static AttributeSupplier.Builder createScorpiosAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.7D)
                .add(Attributes.SAFE_FALL_DISTANCE, 14.0D)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(5, new ScorpiosFireGoal(this));
        this.goalSelector.addGoal(9, new ScorpiosPerchGoal(this));
    }

    /** Climbs: its paths may go up walls and trunks (like a spider's). */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    // =========================================================================== identity & size

    @Override
    public String speciesLabel() {
        return "Scorpios";
    }

    @Override
    public String variantName() {
        return this.getScorpiosVariant().getName() + (this.frenzy ? " FRENZY" : "");
    }

    public ScorpiosVariant getScorpiosVariant() {
        return ScorpiosVariant.byId(this.getVariantId());
    }

    public void setScorpiosVariant(ScorpiosVariant variant) {
        this.setVariantId(variant.getId());
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return ScorpiosVariant.byId(id).getId();
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setScorpiosVariant(this.random.nextInt(10) == 0 ? ScorpiosVariant.OFFSPRING : ScorpiosVariant.E750);
    }

    @Override
    public float modelScale() {
        return SCORPIOS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== feral

    /** Another adult Scorpios is always an enemy (even its own grown young); only hatchlings are spared. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof ScorpiosRex s) {
            return other != this && other.isAlive() && !this.isBaby() && !s.isBaby();
        }
        return super.isRival(other);
    }

    /** No Scorpios is anyone's friend. Its own hatchlings are family. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof ScorpiosRex && other.isBaby() && this.isClanmate(other);
    }

    /**
     * Eyesight: unstable moods. Calm, it is slow to pick things out; in a frenzy it notices everything fast. Perched
     * in a tree it has the view of the whole forest floor.
     */
    @Override
    public float visionGain(LivingEntity e) {
        float gain = super.visionGain(e);
        if (gain <= 0.0F) return gain;
        float mood = this.frenzy ? 1.6F : 0.75F;
        return gain * mood * (this.perched ? 1.4F : 1.0F);
    }

    /** Night hunter with infrared eyes: the dark doesn't hide you at all; bright daylight dazzles it a little. */
    @Override
    public double sightRange(LivingEntity e) {
        double vis = e.getVisibilityPercent(this);
        if (e.isInvisible()) vis = Math.max(vis, 0.6D);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double range = VISION_RANGE * vis * (1.0D - 0.15D * light / 15.0D);
        if (e.isShiftKeyDown() || e.isSteppingCarefully()) range *= 0.6D;
        return range;
    }

    /** Nocturnal: it sleeps by day and hunts by night. */
    @Override
    public boolean isRestTime() {
        return !this.level().isNight();
    }

    /** "Easily distracted by noise": another animal's call or a loud noise can pull it right off its quarry. */
    @Override
    protected boolean distractedBy(SoundKind kind, float intensity, @Nullable Entity source) {
        if (this.distractCooldown > 0 || intensity < 0.45F) return false;
        boolean loud = kind == SoundKind.CONSPECIFIC || kind == SoundKind.DINOSAUR || kind == SoundKind.EXPLOSION
                || kind == SoundKind.THREAT || kind == SoundKind.MECHANISM || kind == SoundKind.IMPACT;
        if (!loud || this.random.nextFloat() > (this.frenzy ? 0.15F : 0.4F)) return false;
        this.distractCooldown = 200;
        return true;
    }

    // =========================================================================== no camouflage; the tree perch instead

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    @Override
    public boolean opensWithPounce() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        if (perched != this.perched && !this.level().isClientSide()) {
            ModLog.info("{} {}", ModLog.who(this), perched ? "PERCHED in a tree - waiting to drop on prey" : "leaves its perch");
        }
        this.perched = perched;
    }

    // =========================================================================== climbing

    @Override
    public boolean onClimbable() {
        return this.isWallClimbing() || super.onClimbable();
    }

    /** It goes up walls and trunks, not around them: no head-in-the-wall check. */
    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    // =========================================================================== attacks: spine strike, pounce

    @Override
    public boolean canClaw(LivingEntity target) {
        return super.canClaw(target);                      // long arms and big hooked claws
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isWallClimbing()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // POUNCE: dropping from a perch onto what passes below, or springing on it across open ground
        if (this.pounceCooldown <= 0 && (this.onGround() || this.perched) && h > 3.0D * s + 1.0D && h < 13.0D
                && dy < 2.0D && dy > -18.0D && this.clearSight(target)
                && (this.perched || dy < -2.5D || this.random.nextInt(this.frenzy ? 3 : 6) == 0)) {
            this.pounce(target, dx, dy, dz, h);
            return true;
        }
        // SPINE STRIKE: a volley of venomous quills from the tail
        if (IndominusConfig.scorpSpineStrike() && this.spineCooldown <= 0 && h > 6.0D * s && h < 24.0D && this.clearSight(target)
                && this.random.nextInt(this.frenzy ? 5 : 9) == 0) {
            ModLog.info("{} SPINE STRIKE at {}", ModLog.who(this), ModLog.who(target));
            this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
            this.startAttack(IndominusAction.SPINE_STRIKE, target);
            this.spineCooldown = 160 + this.random.nextInt(100) - (this.frenzy ? 60 : 0);
            return true;
        }
        return false;
    }

    private void pounce(LivingEntity target, double dx, double dy, double dz, double h) {
        ModLog.info("{} POUNCES on {} ({} blocks{})", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1),
                this.perched ? ", from its perch" : "");
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        // ballistic leap: air drag 0.91 / tick horizontally, gravity 0.08 / tick
        double t = Mth.clamp(h / 0.9D, 6.0D, 16.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, -0.2D, 1.4D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.setPerched(false);
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 80 + this.random.nextInt(60);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.SPINE_STRIKE) {
            this.fireQuills(target);
            return;
        }
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.5D * s + target.getBbWidth()) {
                ModLog.debug("{} lands on {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, 1.4F, 1.2F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);   // pinned down
                if (this.random.nextFloat() < 0.35F) ScorpiosVenom.inject(target, this, 1);            // the forearm spines
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
        // claw swipes rake with the venomous forearm spines
        if (action == IndominusAction.CLAW_SWIPE && target != null && target.isAlive() && this.distanceTo(target) < 6.0D
                && this.random.nextFloat() < 0.3F) {
            ScorpiosVenom.inject(target, this, 1);
        }
    }

    /** The flick: 3-5 quills (more in a frenzy) from the arched tail tip, above its back, at the target. */
    private void fireQuills(@Nullable LivingEntity target) {
        if (target == null || !target.isAlive()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 origin = this.position().add(Mth.sin(yaw) * 0.8D * s, 3.4D * s, -Mth.cos(yaw) * 0.8D * s);
        int count = 3 + this.random.nextInt(3) + (this.frenzy ? 2 : 0);
        for (int i = 0; i < count; i++) {
            ScorpiosQuill quill = new ScorpiosQuill(this.level(), this);
            quill.setPos(origin.x, origin.y, origin.z);
            double dx = target.getX() - origin.x;
            double dy = target.getY(0.5D) - origin.y;
            double dz = target.getZ() - origin.z;
            double d = Math.sqrt(dx * dx + dz * dz);
            quill.shoot(dx, dy + d * 0.12D, dz, 1.8F, 5.0F + i * 1.5F);
            this.level().addFreshEntity(quill);
        }
        this.playSound(ModSounds.SCORPIOS_SPINE.get(), 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    // =========================================================================== immune to its own venom

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().is(ModEffects.SCORPIOS_VENOM.getKey())) return false;
        return super.canBeAffected(effect);
    }

    // =========================================================================== the roar starts stampedes

    @Override
    protected void afterRoar() {
        if (this.isBaby()) return;
        int scattered = 0;
        for (Animal animal : this.level().getEntitiesOfClass(Animal.class, this.getBoundingBox().inflate(32.0D),
                a -> !(a instanceof IndominusRex) && a.isAlive())) {
            animal.setLastHurtByMob(this);                     // vanilla PanicGoal: they bolt
            scattered++;
        }
        if (scattered > 0) ModLog.debug("{} roar sends {} animals stampeding", ModLog.who(this), scattered);
    }

    // =========================================================================== tick: climbing, moods, raised quills

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.spineCooldown > 0) this.spineCooldown--;
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.distractCooldown > 0) this.distractCooldown--;
        if (this.thornsCooldown > 0) this.thornsCooldown--;
        // climb whatever it walks into: walls, trunks, fences and gates (like a spider)
        boolean climb = IndominusConfig.scorpClimbing() && this.isAlive() && this.horizontalCollision && !this.isInWater()
                && this.getBehaviourState() != IndominusState.SLEEP;
        if (climb != this.isWallClimbing()) {
            this.setWallClimbing(climb);
            if (climb && ModLog.tracing()) ModLog.debugThrottled(this, "climb", 100, "{} climbs", ModLog.who(this));
        }
        if (this.perched && (this.getTarget() != null && !this.onGround() || this.isInWater())) this.setPerched(false);
        this.tickMood();
        this.tickRaisedQuills();
    }

    /** Fragmented mind: long calm spells broken by frenzies (faster, sharper-eyed, quicker to strike). */
    private void tickMood() {
        if (this.isBaby() || this.tickCount < this.nextMoodSwing) return;
        this.frenzy = !this.frenzy;
        this.nextMoodSwing = this.tickCount + (this.frenzy ? 600 + this.random.nextInt(900) : 2400 + this.random.nextInt(4800));
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(FRENZY_SPEED);
            if (this.frenzy) speed.addTransientModifier(new AttributeModifier(FRENZY_SPEED, 0.12D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        ModLog.info("{} {}", ModLog.who(this), this.frenzy ? "goes into a FRENZY" : "calms down");
        if (this.frenzy && !this.isSleeping() && !this.isActionLocked()) {
            this.playAction(this.random.nextBoolean() ? IndominusAction.SNARL : IndominusAction.SHAKE);
        }
    }

    /** Quills raised (angry, hunting, charging): whatever presses against it is spiked - and may be envenomed. */
    private void tickRaisedQuills() {
        if (this.thornsCooldown > 0 || this.tickCount % 5 != 0) return;
        boolean raised = this.getTarget() != null || this.isCharging() || this.getBehaviourState() == IndominusState.THREAT;
        if (!raised || this.isBaby()) return;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.5D),
                e -> e != this && e.isAlive() && !(e instanceof ScorpiosRex s && s.isBaby()) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (!this.touching(e)) continue;
            if (e.hurt(this.damageSources().thorns(this), 2.0F)) {
                ModLog.debug("{} raised quills spike {}", ModLog.who(this), ModLog.who(e));
                if (this.random.nextFloat() < 0.25F) ScorpiosVenom.inject(e, this, 1);
                this.thornsCooldown = 20;
            }
        }
    }

    // =========================================================================== parthenogenesis

    /** No mate needed (and none wanted). */
    @Override
    protected boolean canPairWith(IndominusRex other) {
        return false;
    }

    @Override
    public boolean canMate(Animal other) {
        return false;
    }

    @Override
    public void onAte() {
        super.onAte();
        this.mealsAlone++;
        if (this.mealsAlone >= 3 && IndominusConfig.scorpParthenogenesis() && !this.isBaby() && this.getAge() == 0
                && this.level() instanceof ServerLevel server) {
            this.layEggAlone(server);
        }
    }

    /** Fed by a player: it lays an egg on its own straight away. */
    @Override
    public void setInLove(@Nullable Player player) {
        super.setInLove(player);
        if (this.level() instanceof ServerLevel server && !this.isBaby() && this.getAge() == 0) {
            this.layEggAlone(server);
            this.resetLove();
        }
    }

    private void layEggAlone(ServerLevel level) {
        BlockPos nest = this.findNestSpot(level);
        this.mealsAlone = 0;
        this.setAge(6000);
        if (nest == null) return;
        BlockState egg = ModBlocks.SCORPIOS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, ScorpiosVariant.OFFSPRING.getId());
        level.setBlock(nest, egg, 3);
        if (this.getGenes() != null) com.prehistoricreborn.genetics.NestGenes.get(level).put(nest, this.getGenes(), this.getGenes());
        this.setNestPos(nest);
        ModLog.info("{} LAYS AN EGG ALONE at {} (parthenogenesis)", ModLog.who(this), nest.toShortString());
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.SCORPIOS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, ScorpiosVariant.OFFSPRING.getId());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        ScorpiosRex baby = ModEntities.SCORPIOS_REX.get().create(level);
        if (baby != null) {
            baby.setScorpiosVariant(ScorpiosVariant.OFFSPRING);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.scorpAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.scorpAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.scorpParthenogenesis();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.scorpMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.scorpAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.scorpArmor();
    }

    // =========================================================================== spawning & saving

    public static boolean checkScorpiosSpawnRules(EntityType<ScorpiosRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MealsAlone", this.mealsAlone);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.mealsAlone = tag.getInt("MealsAlone");
    }

    // =========================================================================== sounds (reworked Indominus recordings, as in the series)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.SCORPIOS_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.SCORPIOS_ATTACK.get();
            case SPINE_STRIKE -> ModSounds.SCORPIOS_HISS.get();
            case STOMP, STAGGER -> ModSounds.SCORPIOS_STEP.get();
            case HISS, STARTLE -> ModSounds.SCORPIOS_HISS.get();
            case SNARL -> ModSounds.SCORPIOS_SNARL.get();
            case CHIRP -> ModSounds.SCORPIOS_CHIRP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.SCORPIOS_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SCORPIOS_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.55F;
    }

    /** Ambient: mostly its laboured, pug-like breathing; now and then a growl. */
    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.SCORPIOS_BREATH.get() : null;
        if (this.isBaby()) return ModSounds.SCORPIOS_CHIRP.get();
        return this.random.nextInt(3) == 0 ? ModSounds.SCORPIOS_AMBIENT.get() : ModSounds.SCORPIOS_BREATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.SCORPIOS_CHIRP.get() : ModSounds.SCORPIOS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SCORPIOS_DEATH.get();
    }
}
