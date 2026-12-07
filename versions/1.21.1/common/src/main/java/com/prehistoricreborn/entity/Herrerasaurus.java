package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.HerrerasaurusAmbushGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Herrerasaurus, one of the earliest dinosaurs (the Late Triassic Ischigualasto Formation of Argentina, ~231 million
 * years ago), as palaeontology, Jurassic Park: The Game and the Jurassic World Evolution games show it: a lean, agile
 * hunter between a raptor and an Allosaurus in size. Built on the shared senses and AI, a natural predator
 * ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The pounce</b>: fast and agile, it leaps at its quarry across open ground (and up onto ledges after it),
 *       landing on it hands and jaws first.</li>
 *   <li><b>The jaw grip</b> (real life: a flexible joint half way along the lower jaw let it flex round struggling
 *       prey, and its grasping three-fingered hands held it): a bite or a pounce that lands on something its size or
 *       smaller clamps on - the prey is pinned and bitten again and again until it breaks free (hurting it enough) or
 *       dies. Small animals don't get away.</li>
 *   <li><b>The hooked hand claws</b>: its claw rakes often leave a bleeding
 *       {@link com.prehistoricreborn.effect.LacerationEffect laceration}.</li>
 *   <li><b>The ambush from cover</b>: hungry, it slips into thick cover (a forest, tall undergrowth) - or, at night,
 *       any dark place - crouches low and waits; whatever wanders past gets a burst out of hiding and a pounce, the
 *       first bite harder.</li>
 *   <li><b>A night hunter</b>: big eyes that see well in the dark (darkness hides you much less from it); it rests in
 *       the heat of the day and is silent while it hunts at night.</li>
 *   <li><b>Tough on prey of all kinds</b>: vanilla animals, the small dinosaurs, and plant-eaters up to its own size
 *       (a Gallimimus) when it is hungry.</li>
 *   <li><b>A loner</b>: it hunts alone and never shares; a stranger of its kind is a rival - the fight is over when one
 *       gives in (a famous Herrerasaurus skull carries the bite marks of another), and the loser slinks off. The big
 *       predators are a danger to it: one that comes for it sends it running.</li>
 *   <li>Four colour schemes: Telltale (Jurassic Park: The Game's red-striped animal), Ischigualasto, Woodland and
 *       Nightstalker; a hatchling takes a parent's. Male and female; never tamed.</li>
 * </ul>
 */
public class Herrerasaurus extends IndominusRex {

    /** Renderer scale: hips ~1.4 blocks up, ~7 blocks from snout to tail tip (between the raptor and the Ceratosaurus). */
    public static final float HERRERA_MODEL_SCALE = 0.48F;
    /** The colour schemes, by variant id (textures/entity/herrerasaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"telltale", "ischigualasto", "woodland", "nightstalker"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/herrerasaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/herrerasaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How far it looks for cover to lie in wait in, and how close a quarry must pass for the burst. */
    public static final double COVER_SEARCH = 16.0D;
    public static final double STRIKE_RANGE = 12.0D;
    private static final float AMBUSH_BITE = 1.5F;
    /** Damage the gripped prey must deal it to break free. */
    private static final float ESCAPE_DAMAGE = 6.0F;

    // ---- the pounce
    private int pounceCooldown;
    // ---- the jaw grip
    @Nullable
    private LivingEntity gripped;
    private int gripTicks;
    private float escapeDamage;
    private int gripCooldown;
    // ---- the ambush from cover
    @Nullable
    private BlockPos coverSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean ambushBite;
    // ---- fear of the big predators
    private int fearCooldown;

    public Herrerasaurus(EntityType<? extends Herrerasaurus> type, Level level) {
        super(type, level);
        this.xpReward = 35;
        // the long low head on its slim S-neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.6F, 3.4F);
        this.placePart("neck", 3.0F, 3.0F);
        this.placePart("tail_base", -2.3F, 2.2F);
        this.placePart("tail_mid", -3.9F, 2.1F);
        this.placePart("tail_tip", -6.0F, 1.9F);
    }

    public static AttributeSupplier.Builder createHerrerasaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.37D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.JUMP_STRENGTH, 0.6D)                    // agile: hops up onto ledges
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new HerrerasaurusAmbushGoal(this));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Herrerasaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.gripped != null) return name + " (gripping its prey)";
        if (this.isLurking()) return name + " (lying in wait in cover)";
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
        return HERRERA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** It ducks under branches rather than smashing through the forest it hunts in. */
    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** It holds its prey in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** It hunts from a crouch, low to the ground. */
    @Override
    public boolean stalksLow() {
        return true;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Medium-sized: a meal for the big predators, not a rival of theirs. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A loner: no pack-mates (only its mate and its own young are its clan). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return IndominusConfig.herreraSolitary() ? super.isAlly(other) : other instanceof Herrerasaurus && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Herrerasaurus && !IndominusConfig.herreraSolitary()) return false;
        return super.isRival(other);
    }

    /**
     * Tough on prey of all kinds: besides vanilla animals and the small dinosaurs, a hungry one takes on a plant-eater
     * up to its own size (a Gallimimus, the calves of the big ones).
     */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (super.isPrey(entity)) return true;
        if (!(entity instanceof HerbivoreDinosaur h) || !this.canHunt() || this.isBaby()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (!h.isBaby() && !h.smallSpecies()) return false;
        return h.getBbWidth() * h.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 1.15F;
    }

    /** Big eyes for the dark: night hides you much less from it than from the other hunters. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        if (!IndominusConfig.herreraNightHunter()) return range;
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double normal = 0.55D + 0.45D * light / 15.0D;
        double night = 0.9D + 0.1D * light / 15.0D;
        return range * night / normal;
    }

    /** Crepuscular / nocturnal: it rests through the heat of the day and hunts from dusk to dawn. */
    @Override
    public boolean isRestTime() {
        if (!IndominusConfig.herreraNightHunter()) return super.isRestTime();
        long t = this.level().getDayTime() % 24000L;
        return t > 3000L && t < 9500L;
    }

    // =========================================================================== the pounce

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.gripped != null || !IndominusConfig.herreraPounce()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // a leap across open ground - or up onto the ledge its quarry has climbed to
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.0D && h < 9.0D && dy < 3.2D && dy > -3.0D
                && this.clearSight(target) && (dy > 1.2D || this.random.nextInt(3) == 0)) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, hands and claws thrown forward, jaws open (lands on tick 10). */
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
        this.pounceCooldown = 50 + this.random.nextInt(50);
    }

    // =========================================================================== attacks: grip, claws, ambush bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushBite && (action == IndominusAction.BITE || action == IndominusAction.POUNCE);
        if (ambush) this.ambushBite = false;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.4D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, ambush ? 1.3F * AMBUSH_BITE : 1.3F, 0.4F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);    // bowled over, pinned
                if (target.isAlive()) this.tryGrip(target);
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
                target.invulnerableTime = 0;                                 // (the same blow: past the hurt cooldown)
                this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.2F);
            }
            if (target.isAlive()) this.tryGrip(target);
        } else if (action == IndominusAction.CLAW_SWIPE && IndominusConfig.herreraHandClaws() && this.random.nextBoolean()
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            // the hooked hand claws rake: a bleeding wound
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(1, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120 + 40 * lvl, lvl), this);
        }
    }

    /** Small enough to hold in its jaws and hands: anything up to about its own size - never a bigger dinosaur. */
    private boolean grippable(LivingEntity e) {
        if (!e.isAlive() || e.isPassenger() || e.isVehicle() || e instanceof Herrerasaurus) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r && !(r.getBbWidth() * r.getBbHeight() <= this.getBbWidth() * this.getBbHeight())) return false;
        return e.getBbWidth() <= this.getBbWidth() + 0.1F && e.getBbHeight() <= this.getBbHeight() + 0.2F;
    }

    /** The flexible lower jaw clamps on and the hands clutch the struggling prey. */
    private void tryGrip(LivingEntity target) {
        if (!IndominusConfig.herreraJawGrip() || this.isBaby() || this.gripped != null || this.gripCooldown > 0 || !this.grippable(target)) return;
        this.gripped = target;
        this.gripTicks = 50 + this.random.nextInt(30);
        this.escapeDamage = 0.0F;
        this.setHoldingPrey(true);
        this.getNavigation().stop();
        ModLog.info("{} GRIPS {} in its jaws", ModLog.who(this), ModLog.who(target));
    }

    /** Where the prey is held: in front of the jaws, on the ground (matches the model's jaw-hold pose, low). */
    private Vec3 jawPoint() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return this.position().add(-Mth.sin(yaw) * 4.4D * s, 0.0D, Mth.cos(yaw) * 4.4D * s);
    }

    private void tickGrip() {
        LivingEntity prey = this.gripped;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator()) || this.distanceTo(prey) > 8.0F) {
            this.releaseGrip(false);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        Vec3 jaw = this.jawPoint();
        Vec3 at = new Vec3(jaw.x, prey.getY(), jaw.z);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey.position().distanceToSqr(at) > 0.04D) {
            if (prey instanceof ServerPlayer sp) sp.teleportTo(at.x, at.y, at.z);
            else prey.moveTo(at.x, at.y, at.z, prey.getYRot(), prey.getXRot());
        }
        prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 4, false, false), this);
        if (--this.gripTicks % 12 == 0 && this.gripTicks > 0) {           // it worries at the prey, again and again
            this.hurtOne(prey, 0.35F, 0.0F);
            if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.SHAKE);
        }
        if (this.gripTicks <= 0) {
            ModLog.info("{} tears at {} and lets go", ModLog.who(this), ModLog.who(prey));
            this.hurtOne(prey, 1.2F, 0.3F);
            this.releaseGrip(true);
        }
    }

    private void releaseGrip(boolean finished) {
        LivingEntity prey = this.gripped;
        this.gripped = null;
        this.gripTicks = 0;
        this.setHoldingPrey(false);
        this.gripCooldown = finished ? 60 : 120;
        if (prey != null && prey.isAlive() && !finished) ModLog.info("{} loses its grip on {}", ModLog.who(this), ModLog.who(prey));
    }

    public boolean isGripping() {
        return this.gripped != null;
    }

    // =========================================================================== damage: breaking free, rivals, stampede of fear

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endLurk(false);
        Entity attacker = source.getEntity();
        if (this.gripped != null) {
            // the prey fights back (or something else hits it hard): it lets go
            if (attacker == this.gripped) this.escapeDamage += amount;
            if (this.escapeDamage >= ESCAPE_DAMAGE || attacker != this.gripped && amount >= 4.0F) this.releaseGrip(false);
        }
        // a fight with a rival of its kind ends when one gives in (the bitten Herrerasaurus skull)
        if (attacker instanceof Herrerasaurus rival && this.getHealth() < this.getMaxHealth() * 0.5F && !this.isBaby()) {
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
        return result;
    }

    /** A big predator coming for it: it runs (cornered and attacked, it fights). */
    private void tickFear() {
        if (this.fearCooldown > 0) {
            this.fearCooldown--;
            return;
        }
        this.fearCooldown = 20;
        if (this.isFleeing() || this.isBaby() && this.getTarget() != null) return;
        List<IndominusRex> hunters = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(20.0D),
                r -> r.isAlive() && !r.isBaby() && !r.isHerbivore() && r.getTarget() == this && dwarfs(r, this));
        for (IndominusRex r : hunters) {
            if (this.provokedBy(r) && this.getHealth() > this.getMaxHealth() * 0.6F && this.distanceTo(r) < 6.0F) continue;
            ModLog.info("{} runs from {}", ModLog.who(this), ModLog.who(r));
            if (this.gripped != null) this.releaseGrip(false);
            this.endLurk(false);
            if (this.getTarget() != null) this.setTarget(null);
            this.fleeFrom(r, 160);
            return;
        }
    }

    // =========================================================================== the ambush from cover

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    /** Ambush goal: hungry, not busy - a hiding place in thick cover (or, at night, any dark place) near by? */
    public boolean wantsToLurk() {
        if (!IndominusConfig.herreraCoverAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.gripped != null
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

    /** The best-hidden reachable spot near by: thick foliage round it, or darkness at night. */
    @Nullable
    private BlockPos findCover() {
        BlockPos home = this.blockPosition();
        boolean night = this.level().isNight();
        int r = (int) COVER_SEARCH;
        BlockPos best = null;
        double bestScore = night ? 0.5D : 2.0D;                        // a bare field is no hiding place by day
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r);
            p = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (Math.abs(p.getY() - home.getY()) > 4 || !this.bodyFits(stand)) continue;
            double score = this.coverAround(stand, 2, 3);
            if (night) score += (15 - this.level().getMaxLocalRawBrightness(p)) / 5.0D;
            score -= stand.distanceTo(this.position()) * 0.05D;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Ambush goal, each tick: slip to the spot, crouch low and wait; a quarry passing near gets the burst. */
    public void tickLurk() {
        if (this.coverSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.coverSpot);
        if (this.position().distanceToSqr(spot) > 2.0D * 2.0D) {
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        if (!this.isCrouchedLow()) this.setCrouchedLow(true);
        if (this.lurkTicks % 5 != 0) return;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(STRIKE_RANGE, 4.0D, STRIKE_RANGE),
                        e -> e != this && e.isAlive() && !(e instanceof Herrerasaurus) && this.isHuntable(e) && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.burstOut(quarry);
    }

    /** Out of hiding: a burst at the quarry - a pounce if it is in range - the first bite harder. */
    private void burstOut(LivingEntity quarry) {
        ModLog.info("{} BURSTS out of cover at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 800;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        double d = this.distanceTo(quarry);
        if (IndominusConfig.herreraPounce() && this.onGround() && d > 3.0D && d < 9.0D) {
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
        if (this.gripCooldown > 0) this.gripCooldown--;
        if (this.getTarget() == null && !this.isLurking()) this.ambushBite = false;
        this.tickGrip();
        this.tickFear();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.herreraAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.herreraAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.herreraNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.herreraMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.herreraAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.herreraArmor();
    }

    // =========================================================================== breeding: a male and a female

    /** Loners: it pairs with any adult of the other sex that it isn't fighting. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Herrerasaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Herrerasaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Herrerasaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.HERRERASAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Herrerasaurus baby = ModEntities.HERRERASAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Herrerasaurus h && this.random.nextBoolean() ? h.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkHerrerasaurusSpawnRules(EntityType<Herrerasaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HerreraLurkCooldown", this.lurkCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("HerreraLurkCooldown");
    }

    // =========================================================================== sounds (the Herrerasaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.HERRERA_ROAR.get();
            case BITE, CLAW_SWIPE, TAIL_WHIP, POUNCE, SHAKE -> ModSounds.HERRERA_ATTACK.get();
            case HEADBUTT, HISS, SNARL, STARTLE -> ModSounds.HERRERA_THREAT.get();
            case STOMP, STAGGER -> ModSounds.HERRERA_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.HERRERA_CALL.get();
            case YAWN -> ModSounds.HERRERA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.4F;
            case HEADBUTT, HISS, SNARL -> 1.5F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking() || this.gripped != null) return null;                // silent in cover
        if (this.getTarget() != null && IndominusConfig.herreraNightHunter() && this.level().isNight()) return null;   // a silent night hunter
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        // now and then its call carries through the forest at dusk and at night
        return this.level().isNight() && this.random.nextInt(6) == 0 ? ModSounds.HERRERA_CALL.get() : ModSounds.HERRERA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HERRERA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HERRERA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.5F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.5F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.HERRERA_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.HERRERA_STEP_RUN.get() : ModSounds.HERRERA_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 0.95F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.3F;
    }
}
