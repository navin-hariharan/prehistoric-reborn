package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.SmilodonAmbushGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Smilodon, the sabre-toothed cat - a MAMMAL of the Pleistocene Americas (S. fatalis of the Rancho La Brea tar pits,
 * S. populator of the South American pampas), as palaeontology, Ice Age (Diego), Walking with Beasts ("Sabre Tooth":
 * Half Tooth's pride) and Prehistoric Planet: Ice Age show it. It rides on the shared animal brain (senses, hunting,
 * hunger, breeding, eggs - here a lab-grown embryo in an artificial womb pod) like the dinosaurs, a natural predator
 * ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The ambush from cover</b>: hungry, it slips into tall grass, bushes or a forest edge - or any dark place at
 *       night, or a snowfield in its pale winter coat - crouches flat and waits; whatever passes gets a burst out of
 *       hiding and a pounce, the first bite harder. It hunts from a low stalk.</li>
 *   <li><b>The pounce</b>: it leaps at its quarry across open ground and up onto ledges.</li>
 *   <li><b>Pin, then stab</b>: its massive fore limbs wrestled big prey to the ground; then the sabres went in - a
 *       precise killing bite to the throat. A pounce or a bite on prey up to about twice its size pins it (the prey held
 *       still, wrestled with the claws); after a moment comes THE SABRE STAB: a huge bite and a deep bleeding wound
 *       (Laceration). Hit it hard to break free.</li>
 *   <li><b>Broken sabres</b>: the sabres were fragile (fossils show broken and worn ones): a stab into armour can
 *       snap one - a "Half Tooth" bites weaker from then on and gives in to challengers (Walking with Beasts).</li>
 *   <li><b>Prides</b> (the healed injuries at La Brea say they lived in groups that cared for their wounded): pridemates
 *       join each other's hunts and take on big game together (a horse, a camel, a herbivore bigger than any one of
 *       them), share the kill, defend and guard a wounded pridemate and let it feed first; they roar together at
 *       dusk. Strange adult males are rivals - the fight ends when one gives in.</li>
 *   <li><b>A big-game hunter</b>: horses, cows, camels, llamas, goats, the calves of the mod's plant-eaters - and,
 *       with the pride, an adult plant-eater.</li>
 *   <li><b>Cold-adapted</b>: it heals as it rests in the cold and its thick coat keeps it from freezing; the heat of a
 *       desert or savanna day tires it (it rests in the shade at midday, and running in the sun slows it).</li>
 *   <li>Ice Age: a Smilodon named "Diego" never hunts players.</li>
 *   <li>Four coats: Diego (Ice Age), La Brea, Pampas and Glacier; a cub takes a parent's. Male and female; never
 *       tamed. It roars - and purrs and rumbles when resting.</li>
 * </ul>
 */
public class Smilodon extends IndominusRex {

    /** Renderer scale: ~1.15 blocks at the shoulder, ~2.9 blocks from the nose to the tip of the bobbed tail. */
    public static final float SMILO_MODEL_SCALE = 0.6F;
    /** The coats, by variant id (textures/entity/smilodon/<name>.png). Saved to NBT and pods: never reorder. */
    public static final String[] VARIANT_NAMES = {"diego", "la_brea", "pampas", "glacier"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/smilodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/smilodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Big game it hunts (vanilla and other mods' big plant-eaters, by entity id path): too big for the generic size rule. */
    public static final Set<String> BIG_GAME = Set.of("horse", "donkey", "mule", "cow", "mooshroom", "camel", "llama",
            "trader_llama", "goat", "sheep", "pig", "skeleton_horse", "zombie_horse", "bison", "deer", "moose", "elk",
            "mammoth", "ground_sloth", "megatherium", "macrauchenia");
    /** Too big even for a pride (the sauropods, the giants). */
    private static final float MAX_PRIDE_PREY = 3.2F;
    private static final float MAX_LONE_PREY = 1.4F;

    public static final double COVER_SEARCH = 16.0D;
    public static final double STRIKE_RANGE = 12.0D;
    public static final double PRIDE_RANGE = 32.0D;
    private static final float AMBUSH_BITE = 1.5F;
    /** The sabre stab (x the bite) - and once a sabre is broken. */
    private static final float STAB_DAMAGE = 2.6F;
    private static final float HALF_TOOTH_STAB = 1.6F;
    /** Damage the pinned prey must deal it to break free. */
    private static final float ESCAPE_DAMAGE = 8.0F;

    private static final EntityDataAccessor<Boolean> DATA_HALF_TOOTH = SynchedEntityData.defineId(Smilodon.class, EntityDataSerializers.BOOLEAN);

    // ---- the pounce
    private int pounceCooldown;
    // ---- the pin and the stab
    @Nullable
    private LivingEntity pinned;
    private int pinTicks;
    private float escapeDamage;
    private int pinCooldown;
    // ---- the ambush from cover
    @Nullable
    private BlockPos coverSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean ambushBite;
    // ---- the pride
    private int prideTick;
    private boolean answering;
    private int callCooldown;
    private long lastDuskRoar = -1L;
    private int answerRoarIn = -1;
    private int climateTick;

    public Smilodon(EntityType<? extends Smilodon> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        // the head on its thick neck, the stubby tail at the rump (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.1F, 2.4F);
        this.placePart("neck", 1.9F, 1.8F);
        this.placePart("tail_base", -1.8F, 1.6F);
        this.placePart("tail_mid", -2.0F, 1.6F);
        this.placePart("tail_tip", -2.1F, 1.4F);
    }

    public static AttributeSupplier.Builder createSmilodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.JUMP_STRENGTH, 0.62D)                   // a cat: up onto ledges
                .add(Attributes.SAFE_FALL_DISTANCE, 7.0D);              // and lands on its feet
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new SmilodonAmbushGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HALF_TOOTH, false);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Smilodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isHalfTooth()) name += ", half tooth";
        if (this.pinned != null) return name + " (pinning its prey)";
        if (this.isLurking()) return name + " (lying in wait)";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The pale winter coat is likelier in the cold. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        if (biome.value().getBaseTemperature() < 0.3F && this.random.nextInt(3) != 0) this.setVariantId(3);
        else this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return SMILO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** It hunts from a low stalk, belly to the ground. */
    @Override
    public boolean stalksLow() {
        return true;
    }

    /** It holds its prey down with its fore limbs (the model's pin pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** A bobbed tail: no tail swipe. */
    @Override
    public boolean canWhip(LivingEntity target) {
        return false;
    }

    /** A sabre snapped off (Walking with Beasts' Half Tooth): one sabre is a stump; its stab is weaker. */
    public boolean isHalfTooth() {
        return this.entityData.get(DATA_HALF_TOOTH);
    }

    public void setHalfTooth(boolean broken) {
        this.entityData.set(DATA_HALF_TOOTH, broken);
    }

    // =========================================================================== temperament

    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Mid-sized: a meal (or a rival) for the big predators, not a match for them. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** "Diego" (Ice Age): the sabre-tooth who joined the herd never hunts players. */
    public boolean isDiego() {
        return this.hasCustomName() && this.getCustomName() != null && "diego".equalsIgnoreCase(this.getCustomName().getString().trim());
    }

    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        return !this.isDiego() && super.canHuntPlayer(entity);
    }

    /** Two adult males of different prides (the Half Tooth fights): rivals, unless the pride config is off. */
    private boolean rivalMales(Smilodon other) {
        return IndominusConfig.smiloPrides() && !this.isBaby() && !other.isBaby() && !this.isFemale() && !other.isFemale()
                && !this.getClan().equals(other.getClan());
    }

    /** The pride: every other Smilodon - except a strange adult male while it is one itself. */
    @Override
    public boolean isAlly(IndominusRex other) {
        if (other instanceof Smilodon s && s != this) return !this.rivalMales(s);
        return super.isAlly(other);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Smilodon s) return s != this && s.isAlive() && this.rivalMales(s);
        return super.isRival(other);
    }

    /**
     * A big-game hunter: besides vanilla animals and the small dinosaurs, a hungry one takes horses, cows, camels,
     * llamas and the like on its own, the calves of the mod's plant-eaters, and - with its pride, or when the quarry is
     * weak or bleeding - an adult plant-eater up to about three times its size.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (super.isPrey(e)) return true;
        if (!this.canHunt() || this.isBaby() || !(this.wantsFood() || this.needsHealing()) || !HearingRules.isFoodAnimal(e)) return false;
        if (e instanceof FlyingAnimal || !this.canReach(e) || e instanceof Smilodon) return false;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = e.getBbWidth() * e.getBbHeight();
        boolean weak = e.getHealth() < e.getMaxHealth() * 0.4F || e.hasEffect(ModEffects.LACERATION.delegate());
        int pride = IndominusConfig.smiloPrideHunting() ? this.prideNearbyCached() : 0;
        if (e instanceof HerbivoreDinosaur h) {
            if (h.isBaby()) return theirs <= mine * MAX_PRIDE_PREY;
            if (theirs <= mine * MAX_LONE_PREY && (h.smallSpecies() || weak)) return true;
            return theirs <= mine * MAX_PRIDE_PREY && (pride > 0 || weak);
        }
        if (e instanceof IndominusRex) return false;
        if (!(e instanceof Animal)) return false;
        if (BIG_GAME.contains(net.minecraft.world.entity.EntityType.getKey(e.getType()).getPath())) {
            return theirs <= mine * MAX_LONE_PREY * 1.6F || pride > 0 || weak;
        }
        return theirs <= mine * MAX_LONE_PREY;
    }

    /** Adult pridemates near by. */
    public int prideNearby(double range) {
        return this.level().getEntitiesOfClass(Smilodon.class, this.getBoundingBox().inflate(range),
                s -> s != this && s.isAlive() && !s.isBaby() && this.isAlly(s) && !s.isRetreating()).size();
    }

    private int prideCache, prideCacheTick = Integer.MIN_VALUE;

    /** prideNearby(24) looked up at most once a second (isPrey asks it for every candidate the target scan weighs). */
    private int prideNearbyCached() {
        if (this.tickCount - this.prideCacheTick >= 20 || this.tickCount < this.prideCacheTick) {
            this.prideCacheTick = this.tickCount;
            this.prideCache = this.prideNearby(24.0D);
        }
        return this.prideCache;
    }

    /** Its pride (every pridemate in range, cubs included): Jade. */
    public int prideSize() {
        return this.level().getEntitiesOfClass(Smilodon.class, this.getBoundingBox().inflate(PRIDE_RANGE),
                s -> s != this && s.isAlive() && this.isAlly(s)).size() + 1;
    }

    /** A night and dusk hunter: it rests through the middle of the day - longer where it is hot. */
    @Override
    public boolean isRestTime() {
        long t = this.level().getDayTime() % 24000L;
        if (IndominusConfig.smiloColdAdapted() && this.hotHere()) return t > 3000L && t < 10500L;
        return t > 4500L && t < 8500L;
    }

    private boolean hotHere() {
        return this.level().getBiome(this.blockPosition()).value().getBaseTemperature() >= 1.5F;
    }

    private boolean coldHere() {
        return this.level().getBiome(this.blockPosition()).value().getBaseTemperature() < 0.3F;
    }

    // =========================================================================== the pounce

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.pinned != null || !IndominusConfig.smiloPounce()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (this.pounceCooldown <= 0 && this.onGround() && h > 2.5D && h < 8.0D && dy < 3.2D && dy > -3.0D
                && this.clearSight(target) && (dy > 1.2D || this.random.nextInt(3) == 0)) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, fore paws spread and jaws open (lands on tick 10). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.endLurk(false);
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.85D, 5.0D, 11.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.85D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 60 + this.random.nextInt(60);
    }

    // =========================================================================== attacks: the pin, the stab, the claws

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushBite && (action == IndominusAction.BITE || action == IndominusAction.POUNCE);
        if (ambush) this.ambushBite = false;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.0D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, ambush ? 1.2F * AMBUSH_BITE : 1.2F, 0.5F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);    // bowled over
                if (target.isAlive()) this.tryPin(target);
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (target == null || this.getLastHurtMob() != target || target.getHealth() >= before || !target.isAlive()) return;
        if (action == IndominusAction.BITE) {
            if (ambush) {
                ModLog.info("{} AMBUSH BITE on {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.2F);
            }
            if (target.isAlive() && this.random.nextInt(3) == 0) this.bleed(target, 0, 100);   // the sabres cut deep
            if (target.isAlive()) this.tryPin(target);
        } else if (action == IndominusAction.CLAW_SWIPE && this.random.nextInt(3) == 0) {
            this.bleed(target, 0, 80);                                                      // the dewclaw rakes
        }
    }

    private void bleed(LivingEntity target, int level, int ticks) {
        if (!IndominusConfig.smiloSabreBleeding() || target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? level : Math.min(2, Math.max(level, old.getAmplifier() + 1));
        target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), ticks + 40 * lvl, lvl), this);
    }

    /** What it can wrestle down: anything up to about twice its size (a horse, a bison, a Gallimimus) - never a giant. */
    private boolean pinnable(LivingEntity e) {
        if (!e.isAlive() || e.isPassenger() || e.isVehicle() || e instanceof Smilodon) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof FlyingAnimal) return false;
        return e.getBbWidth() * e.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 2.2F && e.getBbWidth() <= 2.0F;
    }

    /** The massive fore limbs wrestle the prey down and hold it there. */
    private void tryPin(LivingEntity target) {
        if (!IndominusConfig.smiloPinAndStab() || this.isBaby() || this.pinned != null || this.pinCooldown > 0 || !this.pinnable(target)) return;
        this.pinned = target;
        this.pinTicks = 30 + this.random.nextInt(20);
        this.escapeDamage = 0.0F;
        this.setHoldingPrey(true);
        this.getNavigation().stop();
        ModLog.info("{} WRESTLES {} down and pins it", ModLog.who(this), ModLog.who(target));
    }

    /** Where the pinned prey is held: under its fore paws, in front of the jaws. */
    private Vec3 pinPoint(LivingEntity prey) {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double reach = 2.6D * s + prey.getBbWidth() * 0.5D;
        return this.position().add(-Mth.sin(yaw) * reach, 0.0D, Mth.cos(yaw) * reach);
    }

    private void tickPin() {
        LivingEntity prey = this.pinned;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator()) || this.distanceTo(prey) > 6.0F) {
            this.releasePin(false);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        boolean big = prey.getBbWidth() * prey.getBbHeight() > this.getBbWidth() * this.getBbHeight();
        if (big) {
            // too heavy to drag: it hangs on, clinging to the quarry's side (the cat moves, the prey is held still)
            this.turnBodyToward(prey.getX(), prey.getZ(), 30.0F);
            double gap = this.distanceTo(prey) - (prey.getBbWidth() * 0.5D + 1.2D);
            if (gap > 0.3D) this.setDeltaMovement(this.getDeltaMovement().add(prey.position().subtract(this.position()).normalize().scale(0.08D)));
        } else {
            Vec3 at = this.pinPoint(prey);
            at = new Vec3(at.x, prey.getY(), at.z);
            if (prey.position().distanceToSqr(at) > 0.04D) {
                if (prey instanceof ServerPlayer sp) sp.teleportTo(at.x, at.y, at.z);
                else prey.moveTo(at.x, at.y, at.z, prey.getYRot(), prey.getXRot());
            }
        }
        prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 5, false, false), this);
        if (--this.pinTicks % 12 == 0 && this.pinTicks > 0) {          // the wrestle: the claws dig in
            this.hurtOne(prey, 0.25F, 0.0F);
        }
        if (this.pinTicks <= 0) this.sabreStab(prey);
    }

    /** THE SABRE STAB: the killing bite to the throat - a huge wound that bleeds. Armour may snap a sabre. */
    private void sabreStab(LivingEntity prey) {
        boolean half = this.isHalfTooth();
        ModLog.info("{} drives its sabres into {}{}", ModLog.who(this), ModLog.who(prey), half ? " (half tooth)" : "");
        if (!this.isActionLocked()) this.playAction(IndominusAction.BITE);
        this.hurtOne(prey, half ? HALF_TOOTH_STAB : STAB_DAMAGE, 0.1F);
        if (prey.isAlive()) this.bleed(prey, half ? 1 : 2, 200);
        // the sabres were fragile: a stab into armour (an armoured player, an Ankylosaurus...) can snap one
        if (!half && IndominusConfig.smiloBrokenSabres() && prey.getArmorValue() >= 10 && this.random.nextInt(4) == 0) {
            this.setHalfTooth(true);
            ModLog.info("{} SNAPS A SABRE on {} - a Half Tooth now", ModLog.who(this), ModLog.who(prey));
            this.playSound(ModSounds.SMILO_HURT.get(), 1.5F, 1.2F);
        }
        this.releasePin(true);
    }

    private void releasePin(boolean finished) {
        LivingEntity prey = this.pinned;
        this.pinned = null;
        this.pinTicks = 0;
        this.setHoldingPrey(false);
        this.pinCooldown = finished ? 80 : 140;
        if (prey != null && prey.isAlive() && !finished) ModLog.info("{} loses its hold on {}", ModLog.who(this), ModLog.who(prey));
    }

    public boolean isPinning() {
        return this.pinned != null;
    }

    // =========================================================================== damage: breaking free, rival males, defending the wounded

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endLurk(false);
        Entity attacker = source.getEntity();
        if (this.pinned != null) {
            if (attacker == this.pinned) this.escapeDamage += amount;
            if (this.escapeDamage >= ESCAPE_DAMAGE || attacker != this.pinned && amount >= 5.0F) this.releasePin(false);
        }
        // a fight between rival males ends when one gives in (a Half Tooth gives in sooner)
        if (attacker instanceof Smilodon rival && this.isRival(rival) && !this.isBaby()
                && this.getHealth() < this.getMaxHealth() * (this.isHalfTooth() ? 0.7F : 0.45F)) {
            ModLog.info("{} GIVES IN to {} and slinks off", ModLog.who(this), ModLog.who(rival));
            this.setTarget(null);
            this.ignoreTarget(rival, 1200);
            this.beginSubmit(rival, 120, true);
            if (rival.getTarget() == this) {
                rival.setTarget(null);
                rival.ignoreTarget(this, 1200);
                if (!rival.isActionLocked()) rival.playAction(IndominusAction.ROAR);
            }
        }
        // the pride defends a hurt pridemate
        if (attacker instanceof LivingEntity le && !(attacker instanceof Smilodon s && this.isAlly(s)) && IndominusConfig.smiloPrideCare()) {
            this.callPride(le, true);
        }
        return result;
    }

    // =========================================================================== the pride

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target == null || target == old || this.level().isClientSide() || this.answering || this.isBaby()) return;
        if (IndominusConfig.smiloPrideHunting() && !(target instanceof Smilodon)) this.callPride(target, false);
    }

    /**
     * A hunt or a fight: pridemates near by join in - a big meal draws the hungry ones (and most others), a small one
     * only the hungry; a fight (one of them was attacked) the healthy ones, at once.
     */
    private void callPride(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        boolean bigMeal = !attacked && enemy.getBbWidth() * enemy.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.8F;
        int joined = 0;
        for (Smilodon other : this.level().getEntitiesOfClass(Smilodon.class, this.getBoundingBox().inflate(PRIDE_RANGE),
                s -> s != this && s.isAlive() && !s.isBaby() && this.isAlly(s))) {
            if (other.getTarget() != null || other.isRetreating() || other.pinned != null) continue;
            if (!other.canAttack(enemy) || !other.canReach(enemy)) continue;
            if (enemy instanceof Player p && !other.canHuntPlayer(p)) continue;
            boolean joins;
            if (attacked) joins = other.getHealth() > other.getMaxHealth() * 0.4F;
            else if (bigMeal) joins = other.wantsFood() || other.getRandom().nextInt(3) != 0;
            else joins = other.wantsFood() && other.isHuntable(enemy);
            if (!joins) continue;
            if (other.isSleeping()) other.wakeUp();
            other.endLurk(false);
            other.answering = true;
            try {
                other.setTarget(enemy);
            } finally {
                other.answering = false;
            }
            joined++;
            ModLog.info("{} joins {} against {}", ModLog.who(other), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && this.callCooldown <= 0) {
            this.callCooldown = 300;
            this.playSound(ModSounds.SMILO_CALL.get(), 2.5F, this.getVoicePitch());
        }
    }

    /** Pridemates chasing the same quarry share what they see. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Smilodon other : this.level().getEntitiesOfClass(Smilodon.class, this.getBoundingBox().inflate(24.0D),
                s -> s != this && s.isAlive() && s.getTarget() == target && this.isAlly(s))) {
            if (other.isTargetVisible()) return true;
        }
        return false;
    }

    /**
     * Every two seconds: share a kill (hungry or wounded pridemates are called to it, the wounded first), care for the
     * wounded (a hurt pridemate near healthy ones heals as it rests, and they groom it), and the dusk roar.
     */
    private void tickPride() {
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.answerRoarIn > 0 && --this.answerRoarIn == 0 && !this.isActionLocked() && !this.isSleeping()) {
            this.playAction(IndominusAction.ROAR);
        }
        if (++this.prideTick < 40) return;
        this.prideTick = 0;
        if (this.isBaby() || !IndominusConfig.smiloPrideCare()) return;
        List<Smilodon> pride = this.level().getEntitiesOfClass(Smilodon.class, this.getBoundingBox().inflate(PRIDE_RANGE),
                s -> s != this && s.isAlive() && this.isAlly(s));
        if (pride.isEmpty()) return;
        // sharing the kill: the pride comes to feed, the wounded too (they can't hunt)
        Vec3 kill = this.getKillSpot();
        if (kill != null && this.pinned == null) {
            for (Smilodon s : pride) {
                if (s.getKillSpot() != null || s.getTarget() != null || s.isFleeing()) continue;
                if (s.wantsFood() || s.needsHealing() || s.isBaby()) {
                    s.scavengeAt(kill);
                    ModLog.debug("{} shares its kill with {}", ModLog.who(this), ModLog.who(s));
                }
            }
        }
        // caring for the wounded: a badly hurt pridemate near by heals while it rests; now and then one grooms it
        if (this.getHealth() > this.getMaxHealth() * 0.6F && this.getTarget() == null) {
            for (Smilodon s : pride) {
                if (s.getHealth() >= s.getMaxHealth() * 0.5F || s.getTarget() != null || this.distanceToSqr(s) > 10.0D * 10.0D) continue;
                s.heal(1.0F);
                if (this.random.nextInt(6) == 0 && !this.isActionLocked() && this.distanceToSqr(s) < 4.0D * 4.0D) {
                    this.turnBodyToward(s.getX(), s.getZ(), 60.0F);
                    this.playAction(IndominusAction.NUZZLE);                 // grooming its wounded pridemate
                    ModLog.debug("{} grooms its wounded pridemate {}", ModLog.who(this), ModLog.who(s));
                }
                LivingEntity foe = s.getLastHurtByMob();
                if (foe != null && foe.isAlive() && !(foe instanceof Smilodon) && s.tickCount - s.getLastHurtByMobTimestamp() < 200
                        && this.distanceToSqr(foe) < 24.0D * 24.0D && this.canAttack(foe)) {
                    ModLog.info("{} defends its wounded pridemate {} from {}", ModLog.who(this), ModLog.who(s), ModLog.who(foe));
                    this.setTarget(foe);
                }
                break;
            }
        }
        // the dusk chorus: one roars as night falls, the others answer
        long day = this.level().getDayTime() / 24000L;
        long t = this.level().getDayTime() % 24000L;
        if (t > 12300L && t < 13200L && this.lastDuskRoar != day && !this.isSleeping() && this.getTarget() == null
                && this.random.nextInt(4) == 0) {
            this.lastDuskRoar = day;
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            ModLog.info("{} ROARS at dusk - its pride answers", ModLog.who(this));
            for (Smilodon s : pride) {
                if (s.isBaby() || s.lastDuskRoar == day) continue;
                s.lastDuskRoar = day;
                s.answerRoarIn = 20 + this.random.nextInt(60);
            }
        }
    }

    // =========================================================================== the climate: cold-adapted

    private void tickClimate() {
        if (++this.climateTick < 40) return;
        this.climateTick = 0;
        if (!IndominusConfig.smiloColdAdapted()) return;
        if (this.coldHere()) {
            // at home in the cold: it recovers as it rests, and its thick coat keeps the frost out
            if (this.getTarget() == null && this.getHealth() < this.getMaxHealth()) this.heal(1.0F);
            if (this.getTicksFrozen() > 0) this.setTicksFrozen(0);
        } else if (this.hotHere() && this.level().isDay() && this.level().canSeeSky(this.blockPosition()) && !this.isInWater()
                && (this.isCharging() || this.getTarget() != null)) {
            // the heat of the day: a long run in the sun wears it out
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false));
            this.useStamina(4.0F);
        }
    }

    // =========================================================================== the ambush from cover

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    /** Ambush goal: hungry, not busy - a hiding place in tall grass, bushes, snow (or the dark at night) near by? */
    public boolean wantsToLurk() {
        if (!IndominusConfig.smiloCoverAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.pinned != null
                || this.getBehaviourState() != IndominusState.IDLE || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos spot = this.findCover();
        if (spot == null) return false;
        this.coverSpot = spot;
        this.lurkTicks = 1200 + this.random.nextInt(1200);
        ModLog.info("{} slips into cover at {} to lie in wait", ModLog.who(this), ModLog.pos(Vec3.atBottomCenterOf(spot)));
        return true;
    }

    @Nullable
    private BlockPos findCover() {
        BlockPos home = this.blockPosition();
        boolean night = this.level().isNight();
        boolean pale = this.getVariantId() == 3;
        int r = (int) COVER_SEARCH;
        BlockPos best = null;
        double bestScore = night ? 0.5D : 2.0D;
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r);
            p = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (Math.abs(p.getY() - home.getY()) > 4 || !this.bodyFits(stand)) continue;
            double score = this.coverAround(stand, 2, 2);
            if (night) score += (15 - this.level().getMaxLocalRawBrightness(p)) / 5.0D;
            // the pale winter coat: a snowfield is as good as a thicket
            if (pale && (this.level().getBlockState(p).is(net.minecraft.world.level.block.Blocks.SNOW)
                    || this.level().getBlockState(p.below()).is(net.minecraft.tags.BlockTags.SNOW))) score += 2.5D;
            score -= stand.distanceTo(this.position()) * 0.05D;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Ambush goal, each tick: slip to the spot, crouch flat and wait; a quarry passing near gets the burst. */
    public void tickLurk() {
        if (this.coverSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.coverSpot);
        if (this.position().distanceToSqr(spot) > 2.0D * 2.0D) {
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK * 0.7D);
            return;
        }
        this.getNavigation().stop();
        if (!this.isCrouchedLow()) this.setCrouchedLow(true);
        if (this.lurkTicks % 5 != 0) return;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(STRIKE_RANGE, 4.0D, STRIKE_RANGE),
                        e -> e != this && e.isAlive() && !(e instanceof Smilodon) && this.isHuntable(e) && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.burstOut(quarry);
    }

    private void burstOut(LivingEntity quarry) {
        ModLog.info("{} BURSTS out of cover at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 800;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        double d = this.distanceTo(quarry);
        if (IndominusConfig.smiloPounce() && this.onGround() && d > 2.5D && d < 8.0D) {
            this.pounceCooldown = 0;
            this.pounceAt(quarry);
        } else {
            this.getNavigation().moveTo(quarry, SPEED_RUN);
        }
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkTicks > 0 && timedOut) ModLog.debug("{} gives up waiting in cover", ModLog.who(this));
        if (this.lurkTicks > 0 || this.coverSpot != null) this.setCrouchedLow(false);
        this.lurkTicks = 0;
        this.coverSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.pinCooldown > 0) this.pinCooldown--;
        if (this.getTarget() == null && !this.isLurking()) this.ambushBite = false;
        this.tickPin();
        this.tickPride();
        this.tickClimate();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.smiloAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.smiloAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.smiloNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.smiloMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.smiloAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.smiloArmor();
    }

    // =========================================================================== breeding: a male and a female

    /** The pride: it pairs with any adult of the other sex that is not a rival. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Smilodon && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Smilodon;
    }

    /** No egg: the embryo pod (the lab's artificial womb) - a "pod" a breeding pair leaves at the den, for the mod's hatching. */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int coat = mate instanceof Smilodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SMILODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, coat);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Smilodon cub = ModEntities.SMILODON.get().create(level);
        if (cub != null) {
            cub.markVariantDecided();
            cub.setVariantId(otherParent instanceof Smilodon s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            cub.setClan(this.getClan());
        }
        return cub;
    }

    // =========================================================================== spawning & saving

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkSmilodonSpawnRules(EntityType<Smilodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SmiloLurkCooldown", this.lurkCooldown);
        tag.putBoolean("SmiloHalfTooth", this.isHalfTooth());
        tag.putLong("SmiloDuskRoar", this.lastDuskRoar);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("SmiloLurkCooldown");
        this.setHalfTooth(tag.getBoolean("SmiloHalfTooth"));
        if (tag.contains("SmiloDuskRoar")) this.lastDuskRoar = tag.getLong("SmiloDuskRoar");
    }

    // =========================================================================== sounds (the Smilodon recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.SMILO_ROAR.get();
            case BITE, CLAW_SWIPE, POUNCE, SHAKE, TAIL_WHIP -> ModSounds.SMILO_ATTACK.get();
            case HEADBUTT, HISS, SNARL, STARTLE -> ModSounds.SMILO_GROWL.get();
            case STOMP, STAGGER -> ModSounds.SMILO_STEP.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.SMILO_CALL.get();
            case RUMBLE, YAWN -> ModSounds.SMILO_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HEADBUTT, HISS, SNARL -> 1.5F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.SMILO_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking() || this.pinned != null) return null;           // silent in cover
        if (this.isBaby()) return this.getTarget() == null ? ModSounds.SMILO_CUB.get() : null;
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.REST || s == IndominusState.SLEEP || s == IndominusState.NEST) {
            return this.random.nextInt(3) == 0 ? ModSounds.SMILO_BREATH.get() : null;   // a rumbling purr at rest
        }
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        return base == null ? null : ModSounds.SMILO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SMILO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SMILO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.45F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SMILO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.SMILO_STEP_RUN.get() : ModSounds.SMILO_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.25F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    /** Soft padded paws: it is very quiet on its feet. */
    @Override
    protected float footstepVolume() {
        return 0.12F;
    }
}
