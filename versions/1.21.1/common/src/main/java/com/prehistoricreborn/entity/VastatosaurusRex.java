package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.ai.VRexLurkGoal;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Vastatosaurus rex ("V-Rex", King Kong 2005): the descendant of Tyrannosaurus on Skull Island - the biggest land
 * predator there. Built on the shared senses and AI, with what the film and "The World of Kong" show:
 * <ul>
 *   <li><b>Bigger and bulkier than a T. rex</b> (~17 blocks long), a massive rugged skull with heavy brows, big
 *       peg-shaped teeth jutting from the gums, pebbly grey-green crocodilian skin with rows of bony scutes, three
 *       fingers on arms longer than a T. rex's (it rakes with them, and pins what it holds), and a narrow waist that
 *       makes it surprisingly agile on broken ground.</li>
 *   <li><b>A family:</b> an adult male, a female (the matriarch, the biggest) and a juvenile male - they appear
 *       together, never fight each other and fight as a team: when one goes into a fight the others join it.</li>
 *   <li><b>The juvenile</b> is smaller, faster and reckless: it picks fights it can't win.</li>
 *   <li><b>Lies in wait</b> in dense foliage, still and silent (the well-camouflaged V-Rex that nearly got Ann), and
 *       bursts out in a charge at whatever passes.</li>
 *   <li><b>Crushes prey in its jaws</b> (as it did the Foetodon): it seizes something up to a horse's size, lifts it,
 *       shakes it side to side and crunches down - and holds on like it held Kong's foot.</li>
 *   <li><b>Tracks by scent</b> (it followed Kong's scent on Ann): it keeps after a quarry it can no longer see; a
 *       bleeding quarry, or one carrying raw meat, it smells from twice as far. A fresh kill nearby draws it in to
 *       scavenge (an opportunistic scavenger as well as a predator).</li>
 *   <li><b>Relentless:</b> it fights almost to the death instead of retreating, and shrugs off falls (they fought on
 *       after tumbling into the vine-filled ravine).</li>
 *   <li>Players and villagers are attacked on sight; animals when it wants food (it eats whenever it can); every
 *       other dinosaur in the mod is an enemy.</li>
 * </ul>
 */
public class VastatosaurusRex extends IndominusRex {

    /** Renderer scale of the model: ~17 blocks from snout to tail tip, ~5.5 blocks to the top of the head. */
    public static final float VREX_MODEL_SCALE = 1.2F;
    public static final int MALE = 0, FEMALE = 1, JUVENILE = 2;
    private static final String[] VARIANT_NAMES = {"male", "female", "juvenile"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[3];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[3];
    static {
        for (int i = 0; i < 3; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/vastatosaurus_rex/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID,
                    "textures/entity/vastatosaurus_rex/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }
    private static final ResourceLocation SIZE_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "vrex_size");
    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "vrex_juvenile_speed");
    /** The matriarch is the biggest; the juvenile male about four fifths of an adult. */
    private static final double FEMALE_SIZE = 0.06D, JUVENILE_SIZE = -0.2D, JUVENILE_SPEED = 0.15D;
    /** How far a V-Rex in a fight (or under attack) brings its family. */
    private static final double TEAM_RANGE = 48.0D;
    /** How far it smells a quarry it can't see (twice that for a bleeding one, or one carrying raw meat). */
    private static final double SCENT_RANGE = 20.0D;

    @Nullable
    private LivingEntity heldPrey;
    private int holdTicks;
    private float escapeDamage;
    private int jawGrabCooldown = 80;
    private boolean pendingJawGrab;
    private boolean lurking;
    private int lurkBurstTicks;
    private int scentCooldown;
    private boolean answeringCall;
    private int lastCallForHelp = -1000;
    private boolean sizeApplied;
    /** Spawned by its family's first member (so it doesn't spawn a family of its own). */
    private boolean familyMember;

    public VastatosaurusRex(EntityType<? extends VastatosaurusRex> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        // the head on the short thick S-neck (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.9F, 4.0F);
        this.placePart("neck", 3.8F, 3.4F);
    }

    public static AttributeSupplier.Builder createVastatosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 170.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 17.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 9.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.5D)
                .add(Attributes.STEP_HEIGHT, 1.8D)
                // they tumbled into a ravine and fought on: falls barely hurt it
                .add(Attributes.SAFE_FALL_DISTANCE, 12.0D)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.4D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(9, new VRexLurkGoal(this));
    }

    // =========================================================================== identity: male, female, juvenile

    @Override
    public String speciesLabel() {
        return "V-Rex";
    }

    @Override
    public String variantName() {
        return VARIANT_NAMES[this.getVariantId()] + (this.heldPrey != null ? " (prey in its jaws)" : this.lurking ? " (lurking)" : "");
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return id >= 0 && id < 3 ? id : MALE;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        int roll = this.random.nextInt(10);
        this.setVrexVariant(roll < 4 ? MALE : roll < 8 ? FEMALE : JUVENILE);
    }

    public void setVrexVariant(int id) {
        this.setVariantId(this.sanitizeVariantId(id));
        this.applySize();
    }

    public boolean isFemale() {
        return this.getVariantId() == FEMALE;
    }

    @Override
    public boolean ownSexSystem() {
        return true;
    }

    @Override
    public void setSexFromGenes(boolean male) {
        this.setVrexVariant(male ? MALE : FEMALE);
    }

    public boolean isJuvenile() {
        return this.getVariantId() == JUVENILE;
    }

    public static ResourceLocation texture(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, 2)];
    }

    public static ResourceLocation glowTexture(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, 2)];
    }

    /** The matriarch is bigger; the juvenile smaller and faster (attribute modifiers, saved with the attributes). */
    private void applySize() {
        this.sizeApplied = true;
        AttributeInstance scale = this.getAttribute(Attributes.SCALE);
        if (scale != null) {
            scale.removeModifier(SIZE_ID);
            double bonus = this.isFemale() ? FEMALE_SIZE : this.isJuvenile() ? JUVENILE_SIZE : 0.0D;
            if (bonus != 0.0D) scale.addPermanentModifier(new AttributeModifier(SIZE_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_ID);
            if (this.isJuvenile()) {
                speed.addPermanentModifier(new AttributeModifier(SPEED_ID, JUVENILE_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
        this.refreshDimensions();
    }

    @Override
    public float modelScale() {
        return VREX_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** What it holds, it holds in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    // =========================================================================== temperament

    /**
     * What it goes for once it SEES it: players and villagers on sight (config); every other dinosaur (enemies); animals
     * whenever it wants food (it eats whenever it can); anything else only if it attacked first. The juvenile doesn't
     * size up its opponents - it picks fights even when hurt.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof IndominusRex other) {
            // every dinosaur that isn't family (it attacks everything on sight); a family's own young are spared
            if (this.killsOnSight() && !this.isAlly(other) && !(other.isBaby() && this.isSameSpecies(other))) return true;
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.provokedBy(other) && !this.isAlly(other);
        }
        boolean strongEnough = this.isJuvenile() || this.getHealth() >= this.getMaxHealth() * 0.3F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        return strongEnough && (this.killsOnSight() || this.provokedBy(e));    // monsters, golems, other mods' mobs: on sight
    }

    /** An opportunist: any food animal is a meal as soon as it wants food at all, not only when it is starving. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !HearingRules.isFoodAnimal(entity)) return false;
        // of this mod's animals, only a small dinosaur well under its size is food
        if (entity instanceof IndominusRex r && (!r.isSmallDinosaur() || r.isBaby() || !dwarfs(this, r))) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (!entity.onGround() && entity.getY() > this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE) return false;
        return entity.getBbWidth() < 2.5F && entity.getBbWidth() * entity.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.6F;
    }


    /** Relentless: it only breaks off a fight when it is nearly dead (others retreat at 30 %). */
    @Override
    public void beginRetreat(@Nullable net.minecraft.world.entity.Entity threat) {
        if (this.getHealth() > this.getMaxHealth() * 0.12F) return;
        super.beginRetreat(threat);
    }

    // =========================================================================== the family: they fight together

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof VastatosaurusRex) return false;
        return super.isRival(other);
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof VastatosaurusRex && other != this;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != null && target != old && !this.level().isClientSide() && !this.answeringCall && !this.isBaby()) {
            this.rally(target, false);
        }
    }

    /** Brings the other V-Rexes within range into this fight (a meal is only shared by the hungry). */
    private void rally(LivingEntity enemy, boolean attacked) {
        if (enemy instanceof VastatosaurusRex || !enemy.isAlive()) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (VastatosaurusRex ally : this.level().getEntitiesOfClass(VastatosaurusRex.class, this.getBoundingBox().inflate(TEAM_RANGE),
                a -> a != this && a.isAlive() && !a.isBaby())) {
            if (ally.getTarget() != null || ally.isRetreating() || ally.heldPrey != null || !ally.canAttack(enemy) || !ally.canReach(enemy)) continue;
            if (meal && !ally.isHuntable(enemy)) continue;
            if (ally.isSleeping()) ally.wakeUp();
            ally.answeringCall = true;
            try {
                ally.setTarget(enemy);
            } finally {
                ally.answeringCall = false;
            }
            joined++;
            ModLog.info("{} JOINS its family ({}) against {}", ModLog.who(ally), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && !this.isActionLocked() && attacked) this.playAction(IndominusAction.ROAR);
    }

    @Override
    public boolean packSees(LivingEntity target) {
        for (VastatosaurusRex ally : this.level().getEntitiesOfClass(VastatosaurusRex.class, this.getBoundingBox().inflate(TEAM_RANGE),
                a -> a != this && a.isAlive() && a.getTarget() == target)) {
            if (ally.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== no camouflage; it lurks in foliage instead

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

    public boolean isLurking() {
        return this.lurking;
    }

    /** Lying in wait in dense foliage (VRexLurkGoal): crouched low, still and silent. */
    public void setLurking(boolean lurking) {
        if (lurking == this.lurking) return;
        this.lurking = lurking;
        this.setStalking(lurking);
        ModLog.info("{} {}", ModLog.who(this), lurking ? "LIES IN WAIT in the foliage" : "stops lurking");
    }

    /** Something came by while it lay in wait: it bursts out in a charge (the hunt opens with the chase). */
    public void burstFromCover() {
        this.lurkBurstTicks = 40;
        this.lurking = false;
        ModLog.info("{} BURSTS from cover at {}", ModLog.who(this), ModLog.who(this.getTarget()));
    }

    @Override
    public boolean opensWithPounce() {
        return this.lurking || this.lurkBurstTicks > 0;
    }

    // =========================================================================== scent

    /** Carrying raw meat - or bleeding (below half health): it smells it from twice as far. */
    private static boolean smellsStrongly(LivingEntity e) {
        if (e.getHealth() < e.getMaxHealth() * 0.5F) return true;
        if (isRawMeat(e.getMainHandItem()) || isRawMeat(e.getOffhandItem())) return true;
        if (e instanceof Player p) {
            for (ItemStack stack : p.getInventory().items) {
                if (isRawMeat(stack)) return true;
            }
        }
        return false;
    }

    private static boolean isRawMeat(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(net.minecraft.world.item.Items.BEEF) || stack.is(net.minecraft.world.item.Items.PORKCHOP)
                || stack.is(net.minecraft.world.item.Items.MUTTON) || stack.is(net.minecraft.world.item.Items.CHICKEN)
                || stack.is(net.minecraft.world.item.Items.RABBIT) || stack.is(net.minecraft.world.item.Items.ROTTEN_FLESH));
    }

    private double scentRange(LivingEntity e) {
        double range = SCENT_RANGE * (smellsStrongly(e) ? 2.0D : 1.0D);
        if (this.level().isRainingAt(e.blockPosition())) range *= 0.6D;           // rain washes the scent away
        return range * this.sizeScale() / VREX_MODEL_SCALE;
    }

    /** Tracking by scent: it can follow a quarry it can no longer see - unless it took to the water. */
    @Override
    public boolean smells(LivingEntity target) {
        if (!IndominusConfig.vrexScentTracking() || target.isInWater() || this.isInWater()) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return this.distanceTo(target) <= this.scentRange(target);
    }

    /**
     * Idle and wanting food: it picks up the scent of a quarry it hasn't seen (one carrying raw meat or bleeding, or
     * anything very close) and of meat lying around, and goes to investigate.
     */
    private void tickScent() {
        if (--this.scentCooldown > 0) return;
        this.scentCooldown = 40;
        if (!IndominusConfig.vrexScentTracking() || this.isBaby() || this.getTarget() != null || this.isRetreating() || this.lurking
                || this.heldPrey != null || this.isSleeping() || !this.wantsFood() || this.shouldInvestigate()) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(SCENT_RANGE * 2.0D, 12.0D, SCENT_RANGE * 2.0D);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this && this.isHuntable(e))) {
            double d = this.distanceTo(e);
            if (d > this.scentRange(e) || e.isInWater() || this.canSee(e, false)) continue;
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best != null) {
            ModLog.info("{} picks up the SCENT of {} ({} blocks)", ModLog.who(this), ModLog.who(best), ModLog.num(bestD, 0));
            this.onGlimpse(best.position());
            return;
        }
        ItemEntity meat = null;
        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(48.0D, 12.0D, 48.0D),
                i -> i.isAlive() && this.isFood(i.getItem()))) {
            double d = this.distanceToSqr(item);
            if (d < bestD) {
                bestD = d;
                meat = item;
            }
        }
        if (meat != null && bestD > 18.0D * 18.0D) {          // (closer, the eat goal already goes for it)
            ModLog.info("{} smells MEAT on the ground and goes for it", ModLog.who(this));
            this.onGlimpse(meat.position());
        }
    }

    /** Something died nearby (VastatosaurusEvents): the smell of a fresh kill draws it in to scavenge. */
    public void smellKill(LivingEntity victim) {
        if (!IndominusConfig.vrexScentTracking() || this.isBaby() || this.getTarget() != null || this.isRetreating()
                || this.heldPrey != null || !this.wantsFood() && !this.needsHealing()) {
            return;
        }
        if (this.distanceTo(victim) > SCENT_RANGE * 2.4D * this.sizeScale() / VREX_MODEL_SCALE) return;
        ModLog.info("{} smells a fresh KILL ({}) and comes to scavenge", ModLog.who(this), ModLog.who(victim));
        if (this.isSleeping()) this.wakeUp();
        if (HearingRules.isFoodAnimal(victim)) this.scavengeAt(victim.position());
        else this.onGlimpse(victim.position());
    }

    // =========================================================================== the jaw grab: seize, shake, crush

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!IndominusConfig.vrexJawGrab() || this.isBaby() || this.heldPrey != null || this.jawGrabCooldown > 0) return false;
        if (!this.grabbable(target) || !this.inArc(target, 6.5D, 35.0F, false) || !this.clearSight(target)) return false;
        if (this.random.nextInt(3) != 0) return false;
        ModLog.info("{} lunges to seize {} in its jaws", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 45.0F);
        this.pendingJawGrab = true;
        this.startAttack(IndominusAction.BITE, target);
        this.jawGrabCooldown = 220 + this.random.nextInt(120);
        return true;
    }

    /** Small enough to carry in its jaws (people, villagers, animals up to a horse) - never another big dinosaur. */
    private boolean grabbable(LivingEntity e) {
        if (e instanceof IndominusRex || !e.isAlive() || e.isPassenger() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return e.getBbWidth() <= 1.5F && e.getBbHeight() <= 2.4F;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE && this.pendingJawGrab) {
            this.pendingJawGrab = false;
            if (target != null && this.grabbable(target) && this.inArc(target, 7.0D, 45.0F, false)) {
                this.heldPrey = target;
                this.holdTicks = 50 + this.random.nextInt(30);
                this.escapeDamage = 0.0F;
                this.setHoldingPrey(true);
                this.hurtOne(target, 0.5F, 0.0F);                         // the jaws close on it
                ModLog.info("{} SEIZES {} in its jaws", ModLog.who(this), ModLog.who(target));
                return;
            }
            ModLog.debug("{} jaw grab missed {} - a plain bite", ModLog.who(this), ModLog.who(target));
        }
        super.resolveAttack(action, target);
    }

    /** Where the prey hangs from its jaws (matches the model's jaw-hold pose, swinging with each shake). */
    private Vec3 mouthPoint() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);
        double side = Mth.sin(this.tickCount * 0.9F + 0.7F) * 0.55D;              // the head shakes it side to side
        return this.position().add(fx * 6.3D * s + rx * side * s, 5.4D * s, fz * 6.3D * s + rz * side * s);
    }

    private void tickHold() {
        LivingEntity prey = this.heldPrey;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.release(false);
            return;
        }
        this.getNavigation().stop();
        Vec3 mouth = this.mouthPoint().subtract(0.0D, prey.getBbHeight() * 0.5D, 0.0D);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey instanceof ServerPlayer sp) {
            sp.teleportTo(mouth.x, mouth.y, mouth.z);
        } else {
            prey.moveTo(mouth.x, mouth.y, mouth.z, prey.getYRot(), prey.getXRot());
        }
        if (--this.holdTicks % 10 == 0 && this.holdTicks > 0) {
            this.hurtOne(prey, 0.3F, 0.0F);                                        // shaken and crushed
            this.playSound(ModSounds.VREX_CRUNCH.get(), 1.6F, 0.85F + this.random.nextFloat() * 0.3F);
        }
        if (this.holdTicks <= 0) {
            ModLog.info("{} CRUSHES {} in its jaws", ModLog.who(this), ModLog.who(prey));
            this.hurtOne(prey, 1.4F, 0.0F);
            this.release(true);
        }
    }

    /** Lets go: dropped (it was hurt badly enough / the prey died) or tossed aside with a flick of the head. */
    private void release(boolean toss) {
        LivingEntity prey = this.heldPrey;
        this.heldPrey = null;
        this.setHoldingPrey(false);
        if (prey == null) return;
        if (toss && prey.isAlive()) {
            float yaw = (this.yBodyRot + (this.random.nextBoolean() ? 70.0F : -70.0F)) * Mth.DEG_TO_RAD;
            prey.setDeltaMovement(-Mth.sin(yaw) * 1.0D, 0.5D, Mth.cos(yaw) * 1.0D);
            prey.hurtMarked = true;
            ModLog.info("{} tosses {} aside", ModLog.who(this), ModLog.who(prey));
        } else if (prey.isAlive()) {
            ModLog.info("{} drops {}", ModLog.who(this), ModLog.who(prey));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide()) return result;
        // it holds on like a bulldog: the prey has to hurt it a lot (or something has to land a huge blow) to get free
        if (this.heldPrey != null) {
            if (source.getEntity() == this.heldPrey) this.escapeDamage += amount;
            if (this.escapeDamage >= 12.0F || amount >= 22.0F) this.release(false);
        }
        if (this.isAlive() && source.getEntity() instanceof LivingEntity attacker && attacker != this
                && !(attacker instanceof VastatosaurusRex) && this.tickCount - this.lastCallForHelp > 60) {
            this.lastCallForHelp = this.tickCount;
            this.rally(attacker, true);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        if (!this.level().isClientSide() && !this.sizeApplied) this.applySize();
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.jawGrabCooldown > 0) this.jawGrabCooldown--;
        if (this.lurkBurstTicks > 0 && --this.lurkBurstTicks == 0) this.setStalking(false);
        if (this.lurking && (this.getTarget() != null || this.isInWater())) this.burstFromCover();
        this.tickHold();
        this.tickScent();
        // family members meeting: an unbonded male and female sometimes court and pair up
        if (this.isAlive() && !this.isBaby() && !this.isJuvenile() && this.getTarget() == null && (this.tickCount + this.getId()) % 100 == 0) {
            for (VastatosaurusRex other : this.level().getEntitiesOfClass(VastatosaurusRex.class, this.getBoundingBox().inflate(24.0D),
                    o -> o != this && o.isAlive() && !o.isBaby() && !o.isJuvenile() && o.getTarget() == null)) {
                if (this.tryCourt(other)) break;
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.heldPrey != null) this.release(false);
        super.remove(reason);
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.vrexAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.vrexAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.vrexNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.vrexMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.vrexAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.vrexArmor();
    }

    // =========================================================================== breeding: an adult male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof VastatosaurusRex v && !v.isJuvenile() && !this.isJuvenile() && v.isFemale() != this.isFemale();
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof VastatosaurusRex v && this.canPairWith(v);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        VastatosaurusRex baby = ModEntities.VASTATOSAURUS_REX.get().create(level);
        if (baby != null) {
            baby.setVrexVariant(level.getRandom().nextBoolean() ? MALE : FEMALE);
            baby.markVariantDecided();
            baby.setClan(this.getClan());                          // family: never fights its parents
        }
        return baby;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.VASTATOSAURUS_EGG.get().defaultBlockState()
                .setValue(IndominusEggBlock.VARIANT, random.nextBoolean() ? MALE : FEMALE);
    }

    // =========================================================================== spawning: a family of three

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        this.applySize();
        if (!this.familyMember && !this.isBaby() && (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION)) {
            // like the film: an adult male, the matriarch and (usually) their juvenile son roam together
            this.setVrexVariant(MALE);
            this.spawnRelative(level, difficulty, spawnType, FEMALE);
            if (this.random.nextInt(10) < 7) this.spawnRelative(level, difficulty, spawnType, JUVENILE);
        }
        return data;
    }

    private void spawnRelative(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, int variant) {
        VastatosaurusRex kin = ModEntities.VASTATOSAURUS_REX.get().create(level.getLevel());
        if (kin == null) return;
        for (int attempt = 0; attempt < 8; attempt++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 6.0D + this.random.nextDouble() * 6.0D;
            int x = Mth.floor(this.getX() + Math.cos(a) * r), z = Mth.floor(this.getZ() + Math.sin(a) * r);
            if (spawnType == MobSpawnType.CHUNK_GENERATION) {
                // world generation may only touch the chunk being generated: keep the family inside it
                int cx = this.blockPosition().getX() & ~15, cz = this.blockPosition().getZ() & ~15;
                x = Mth.clamp(x, cx + 2, cx + 13);
                z = Mth.clamp(z, cz + 2, cz + 13);
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getFluidState(pos.below()).isEmpty() || Math.abs(y - this.getY()) > 6.0D) continue;
            kin.moveTo(x + 0.5D, y, z + 0.5D, this.random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(kin)) continue;
            kin.familyMember = true;
            kin.setVrexVariant(variant);
            kin.markVariantDecided();
            kin.setClan(this.getClan());
            kin.finalizeSpawn(level, difficulty, spawnType, null);
            level.addFreshEntityWithPassengers(kin);
            ModLog.info("{} spawned with its family: {}", ModLog.who(this), ModLog.who(kin));
            return;
        }
    }

    public static boolean checkVastatosaurusSpawnRules(EntityType<VastatosaurusRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FamilyMember", this.familyMember);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.familyMember = tag.getBoolean("FamilyMember");
        this.sizeApplied = false;                                  // re-applied on the next tick for the loaded variant
    }

    // =========================================================================== sounds (reworked from the T. rex recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.VREX_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.VREX_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.VREX_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.VREX_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.VREX_CHIRP.get() : ModSounds.VREX_RUMBLE.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.VREX_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return action == IndominusAction.ROAR ? 4.5F : super.volumeFor(action);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.VREX_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return this.isJuvenile() ? 0.9F : 1.15F;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.VREX_RUMBLE.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.lurking) return null;                             // lying in wait: not a sound
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.VREX_CHIRP.get();
        return this.random.nextInt(3) == 0 ? ModSounds.VREX_RUMBLE.get() : ModSounds.VREX_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.VREX_CHIRP.get() : ModSounds.VREX_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VREX_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.5F;
    }
}
