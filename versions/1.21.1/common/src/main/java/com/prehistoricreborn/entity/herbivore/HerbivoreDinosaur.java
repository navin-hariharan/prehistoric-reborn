package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.ai.IndominusActionLockGoal;
import com.prehistoricreborn.entity.ai.IndominusAlertGoal;
import com.prehistoricreborn.entity.ai.IndominusDrinkGoal;
import com.prehistoricreborn.entity.ai.IndominusIdleActionGoal;
import com.prehistoricreborn.entity.ai.IndominusLeaveWaterGoal;
import com.prehistoricreborn.entity.ai.IndominusRestGoal;
import com.prehistoricreborn.entity.ai.IndominusRetreatGoal;
import com.prehistoricreborn.entity.ai.IndominusSleepGoal;
import com.prehistoricreborn.entity.ai.IndominusSpotGoal;
import com.prehistoricreborn.entity.ai.IndominusStrollGoal;
import com.prehistoricreborn.entity.ai.IndominusSubmitGoal;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The shared HERBIVORE brain ("peaceful, fight back"). Every plant-eater extends this instead of IndominusRex directly
 * and keeps the shared senses (eyesight, hearing, touch), needs, nests, eggs, genes and the retreat-to-heal; the
 * predator parts (hunting, stalking, ambushes, eating meat) are replaced by:
 * <ul>
 *   <li><b>Feeding by height</b> ({@link HerbivoreGrazeGoal}, {@link PlantFood}): hungry, it eats what grows within
 *       its FEEDING ENVELOPE ({@link #feedReach}: where its real model's mouth reaches - measured by the anim harness,
 *       see {@link FeedingEnvelope}) - grass, ferns, flowers, crops (your farm!), berry bushes and hay at the ground,
 *       shrubs and low leaves, the tree tops, bamboo and cane, vines and glow berries, water plants - choosing by its
 *       diet ({@link #grazeHeight()}: grazer or browser) and the height; it walks to where its mouth reaches the plant
 *       and the FEEDING animation (client/model/FeedingAnimator, synced through {@link FeedTarget}) puts the mouth on
 *       it: bites, tugs, chews, swallows. It also eats plant food lying on the ground or fed by hand ({@link #isFood}).</li>
 *   <li><b>A herd</b> ({@link HerbivoreHerdGoal}): adults of a species keep together, following the oldest adult nearby
 *       (the herd leader); calves follow their mother, or the player they imprinted on ({@link HerbivoreFollowGoal}).</li>
 *   <li><b>Predators</b>: a herd keeps watch; the one that spots a hunter coming (or being hunted) gives the alarm. Species
 *       that {@link #fleesFromPredators() flee} stampede away ({@link HerbivoreFleeGoal}); the big ones that stand their
 *       ground face the predator in a threat display and go for it if it comes close or goes for the herd; calves
 *       always run to the adults.</li>
 *   <li><b>Fighting back</b> ({@link HerbivoreDefendGoal}): whatever hurts it, its calves, its herd or the player it
 *       imprinted on is chased off with its {@link #defenceStyle() weapon}: the horn CHARGE (ceratopsians), the HEADBUTT
 *       (pachycephalosaurs) or the TAIL_SWING (stegosaurs, ankylosaurs, sauropods). It doesn't chase far.</li>
 *   <li><b>Territory</b> ({@link HerbivoreWarnGoal}, {@link #territorial()}): a player who comes too close is warned off -
 *       a display, snorts, the ground pawed - and charged if they keep coming.</li>
 *   <li><b>Rivals</b> ({@link HerbivoreSparGoal}, {@link #sparsWithRivals()}): two males size each other up and push and
 *       butt until one gives way - a contest, not a fight to the death.</li>
 *   <li><b>Imprinting</b> (a Camp Cretaceous "Bumpy"): a calf imprints on the player who hatches or feeds it, follows them
 *       around, comes to be petted, never warns them off as an adult and defends them.</li>
 *   <li><b>Prey</b>: a hungry predator hunts its calves; a big adult only when it is alone or weak, or the hunter is
 *       starving and big enough to take it ({@link #isQuarryFor}).</li>
 * </ul>
 * To plug in a species: extend this, set its stats, sounds and variants as the predators do, and override the hooks
 * below ({@link #defenceStyle}, {@link #territorial}, {@link #grazeHeight}, {@link #browseReach}, {@link #maxHerdSize},
 * {@link #fleesFromPredators}, {@link #smallSpecies}, {@link #sparsWithRivals}, {@link #warnRadius}, {@link #onGrazed}...).
 */
public abstract class HerbivoreDinosaur extends IndominusRex implements FeedingPose {

    private static final EntityDataAccessor<BlockPos> DATA_FEED_POS = SynchedEntityData.defineId(HerbivoreDinosaur.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> DATA_FEED_SPEC = SynchedEntityData.defineId(HerbivoreDinosaur.class, EntityDataSerializers.INT);
    /** The plant it is eating (synced: the feeding animation puts its mouth on it). */
    private final FeedTarget feedTarget = new FeedTarget(this, DATA_FEED_POS, DATA_FEED_SPEC);

    /** How it fights. */
    public enum DefenceStyle {
        /** Squares up, paws the ground and charges head-down; the horns gore (ceratopsians). */
        CHARGE,
        /** Butts at close range with short rushes (pachycephalosaurs, small herbivores). */
        HEADBUTT,
        /** Turns side-on and swings its tail (stegosaurs, ankylosaurs, sauropods). */
        TAIL_SWING
    }

    /** Where it feeds. */
    public enum GrazeHeight {
        /** Grass, ferns, flowers, crops, berry bushes, hay. */
        GROUND,
        /** Also leaves and bushes up to a few blocks up. */
        LOW_BROWSE,
        /** Also tree tops: leaves up to {@link #browseReach()} blocks up (the sauropods). */
        HIGH_BROWSE
    }

    // ---- the herd
    /** Game time it was hatched / spawned (the oldest adult nearby leads the herd). Saved. */
    private long bornAt = Long.MIN_VALUE;
    @Nullable
    private HerbivoreDinosaur leader;
    private int leaderCheck;
    // ---- enemies it will fight (whatever attacked it, its calves, its herd or its friend; a warned intruder)
    private final Map<UUID, Long> enemies = new HashMap<>();
    // ---- flight
    @Nullable
    private LivingEntity runningFrom;
    private int runTicks;
    // ---- keeping watch
    @Nullable
    private LivingEntity watching;
    private int watchTicks;
    private int alarmCooldown;
    private int scanTimer;
    // ---- imprinting (a calf's bond with a player)
    @Nullable
    private UUID friend;
    private String friendName = "";
    // ---- the charge
    private int chargeCooldown = 60;
    private int windUp;
    private int rushTicks;
    @Nullable
    private LivingEntity rushTarget;
    private Vec3 rushDir = Vec3.ZERO;
    // ---- a sparring contest
    @Nullable
    HerbivoreDinosaur sparPartner;
    int sparCooldown = 1200;

    protected HerbivoreDinosaur(EntityType<? extends IndominusRex> type, Level level) {
        super(type, level);
    }

    // =========================================================================== species hooks

    /** Its weapon when it fights back. */
    public DefenceStyle defenceStyle() {
        return DefenceStyle.HEADBUTT;
    }

    /** Warns off, then charges, players who come too close (Triceratops, Pachycephalosaurus, Therizinosaurus...). */
    public boolean territorial() {
        return false;
    }

    /** How close a player may come before it warns them off (blocks); charged inside {@link #chargeRadius()}. */
    public double warnRadius() {
        return 12.0D;
    }

    public double chargeRadius() {
        return 6.5D;
    }

    public GrazeHeight grazeHeight() {
        return GrazeHeight.GROUND;
    }

    // =========================================================================== feeding by height

    /** The plant it is eating now (server: set by the feeding goals; client: the feeding animation reads it). */
    public FeedTarget feedTarget() {
        return this.feedTarget;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FEED_POS, BlockPos.ZERO);
        builder.define(DATA_FEED_SPEC, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) this.feedTarget.tickClient();
    }

    @Override
    public float feedAim(float pt) {
        return this.feedTarget.aim(pt);
    }

    @Override
    public boolean feedTarget(float pt, float[] out) {
        return this.feedTarget.modelPoint(pt, out);
    }

    @Override
    public float mealTime(float pt) {
        return this.feedTarget.mealTime(pt);
    }

    @Override
    public int feedStyle() {
        return this.feedTarget.style();
    }

    /** Its measured feeding envelope (null: none measured - a rough one from its size is used). */
    @Nullable
    protected FeedingEnvelope feedingEnvelope() {
        return FeedingEnvelope.of(EntityType.getKey(this.getType()).getPath());
    }

    /**
     * Where its mouth reaches a plant this high above its feet (blocks, at its present size): the band {near, far} of
     * distances from its centre, straight ahead, or null if it can't reach that high (or that low).
     */
    @Nullable
    public double[] feedReach(double height) {
        float k = this.sizeScale() / 16.0F;
        FeedingEnvelope env = this.feedingEnvelope();
        if (env == null) {                                   // (no measured envelope: from its size)
            double top = this.getBbHeight() * (this.grazeHeight() == GrazeHeight.GROUND ? 0.8D : 1.2D);
            if (height < -0.2D || height > top) return null;
            double near = this.getBbWidth() * 0.5D + 0.2D;
            return new double[] {near, near + Math.max(0.6D, this.getBbWidth() * 0.6D)};
        }
        float[] band = env.band((float) (height / k));
        return band == null ? null : new double[] {band[0] * k, band[1] * k};
    }

    /** The highest it reaches to feed (blocks above its feet). */
    public double feedTop() {
        FeedingEnvelope env = this.feedingEnvelope();
        if (env == null) return this.getBbHeight() * (this.grazeHeight() == GrazeHeight.GROUND ? 0.8D : 1.2D);
        return env.top() * this.sizeScale() / 16.0F;
    }

    /**
     * How high above its feet a browser reaches for leaves (blocks) - a rough figure: the feeding goal uses the measured
     * {@link #feedReach} envelope; a sauropod's override still says whether it rears up to browse (above its standing
     * reach) or not.
     */
    public int browseReach() {
        return this.grazeHeight() == GrazeHeight.HIGH_BROWSE ? 12 : this.grazeHeight() == GrazeHeight.LOW_BROWSE ? 4 : 1;
    }

    /** The most adults that keep together as one herd. */
    public int maxHerdSize() {
        return 8;
    }

    /** How far from the herd leader it may wander before it walks back (blocks). */
    public double herdRadius() {
        return 14.0D;
    }

    /** A small, timid species (Gallimimus, Hypsilophodon...): it runs from every predator and is food for the big ones. */
    public boolean smallSpecies() {
        return false;
    }

    /** Runs from predators (calves and small species) rather than standing its ground and fighting. */
    public boolean fleesFromPredators() {
        return this.isBaby() || this.smallSpecies();
    }

    /** Males of its kind have shoving / butting contests (ceratopsians, pachycephalosaurs). */
    public boolean sparsWithRivals() {
        return false;
    }

    /** How far it keeps watch for predators (blocks). */
    public double watchRange() {
        return 24.0D;
    }

    /** Damage multiplier of a full charge's gore (x the attack damage). */
    public float chargeDamage() {
        return 1.8F;
    }

    /** It just ate this plant (a species reacts: the Triceratops is poisoned by lilac). */
    protected void onGrazed(BlockState plant) {
    }

    /**
     * How much it wants a plant the shared grazing list doesn't rate (0 = not food; the list's own: crops 9, hay 8,
     * leaves 7, ferns 6, grass 5, flowers 4): a species with a tougher diet - the Camarasaurus' spoon teeth crop dead
     * bushes, cacti, bamboo, cane and vines - returns its own values here (HerbivoreGrazeGoal).
     */
    public int extraPlantAppeal(BlockState state) {
        return 0;
    }

    /** It is too sick / weak to keep watch, warn or charge right now. */
    public boolean isLethargic() {
        return false;
    }

    /** Hand-fed plant food (also what it breeds on). */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT) || stack.is(Items.HAY_BLOCK) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.APPLE)
                || stack.is(Items.CARROT) || stack.is(Items.BEETROOT) || stack.is(Items.MELON_SLICE) || stack.is(Items.FERN)
                || stack.is(Items.SHORT_GRASS) || stack.is(Items.LARGE_FERN) || stack.is(Items.KELP);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new com.prehistoricreborn.entity.swim.SwimFloatGoal(this));   // (a real swimmer floats itself)
        this.goalSelector.addGoal(2, new IndominusLeaveWaterGoal(this));
        this.goalSelector.addGoal(0, new IndominusRetreatGoal(this));
        this.goalSelector.addGoal(1, new IndominusActionLockGoal(this));
        this.goalSelector.addGoal(2, new HerbivoreFleeGoal(this));
        this.goalSelector.addGoal(2, new com.prehistoricreborn.entity.ai.SoundFrightGoal(this));   // prey: running from a sound
        this.goalSelector.addGoal(2, new IndominusSleepGoal(this));
        this.goalSelector.addGoal(3, new HerbivoreDefendGoal(this));
        this.goalSelector.addGoal(4, new HerbivoreWarnGoal(this));
        this.goalSelector.addGoal(4, new HerbivoreSparGoal(this));
        this.goalSelector.addGoal(4, new IndominusSubmitGoal(this));
        this.goalSelector.addGoal(5, new IndominusAlertGoal(this));
        this.goalSelector.addGoal(6, new BreedGoal(this, SPEED_WALK));
        this.goalSelector.addGoal(6, new HerbivoreFollowGoal(this));
        this.goalSelector.addGoal(7, new IndominusTendNestGoal(this));
        this.goalSelector.addGoal(7, new HerbivoreGrazeGoal(this));
        this.goalSelector.addGoal(8, new IndominusDrinkGoal(this));
        this.goalSelector.addGoal(8, new HerbivoreHerdGoal(this));
        this.goalSelector.addGoal(9, new IndominusRestGoal(this));
        this.goalSelector.addGoal(10, new IndominusStrollGoal(this));
        this.goalSelector.addGoal(11, new IndominusIdleActionGoal(this));
        this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
        // it only ever targets what it has reason to fight (isHuntable), and only once it sees it
        this.targetSelector.addGoal(1, new IndominusSpotGoal(this));
    }

    // =========================================================================== temperament: peaceful, fights back

    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** A plant-eater never kills on sight. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** "Prey class": it is never a predator's rival; whether a given hunter may take it is {@link #isQuarryFor}. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** No rivals to the death: rivals of its own kind have contests instead (HerbivoreSparGoal). */
    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other != this && this.isSameSpecies(other);
    }

    /** It eats plants: never hunts. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    @Override
    public boolean canHunt() {
        return false;
    }

    /**
     * Would a hungry predator take it? Calves, and small species well under its size, always; a big adult only when it is
     * alone (no adult of its herd within 20 blocks), old and weak (under half health), or the hunter is starving -
     * and only a hunter of comparable size takes on a big adult at all.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby() || this.smallSpecies()) return dwarfs(predator, this);
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        if (theirs < mine * 0.7F) return false;                                     // (a raptor doesn't take on a Triceratops)
        boolean weak = this.getHealth() < this.getMaxHealth() * 0.5F;
        return weak || predator.isHungry() || this.herdSize(20.0D) <= 1;
    }

    /**
     * Whom it fights: what attacked it, its calves, its herd or the player it imprinted on; a predator threatening the
     * herd; an intruder who ignored its warning. Never its friend, creative players or its own kind.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isFriend(e)) return false;
        if (e instanceof IndominusRex r && this.isSameSpecies(r)) return false;
        return this.isEnemy(e) || this.provokedBy(e);
    }

    public void addEnemy(LivingEntity e, int ticks) {
        if (e == this || this.isFriend(e) || e instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.enemies.put(e.getUUID(), this.level().getGameTime() + ticks);
    }

    public boolean isEnemy(LivingEntity e) {
        Long until = this.enemies.get(e.getUUID());
        return until != null && until > this.level().getGameTime();
    }

    /** Takes on this enemy now (if it is not already busy fighting something). */
    public void engage(LivingEntity e, int memory) {
        if (this.level().isClientSide() || this.isBaby() || !e.isAlive()) return;
        this.addEnemy(e, memory);
        if (this.isSleeping()) this.wakeUp();
        if (this.getTarget() == null && !this.isRetreating() && this.isHuntable(e)) {
            ModLog.info("{} takes on {}", ModLog.who(this), ModLog.who(e));
            this.setTarget(e);
        }
    }

    // =========================================================================== the herd

    public long getBornAt() {
        return this.bornAt;
    }

    /** Adults of its kind within this range (itself included). */
    public int herdSize(double range) {
        return this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(range),
                h -> h.isAlive() && !h.isBaby() && this.isSameSpecies(h)).size() + (this.isBaby() ? 1 : 0);
    }

    /** The herd leader: the oldest adult of its kind among the nearest few (null if it leads, or is alone). */
    @Nullable
    public HerbivoreDinosaur getHerdLeader() {
        if (this.leaderCheck > 0 && (this.leader == null || this.leader.isAlive())) return this.leader;
        this.leaderCheck = 100 + this.random.nextInt(20);
        List<HerbivoreDinosaur> herd = this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(48.0D),
                h -> h != this && h.isAlive() && !h.isBaby() && this.isSameSpecies(h));
        herd.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
        HerbivoreDinosaur best = null;
        int n = 0;
        for (HerbivoreDinosaur h : herd) {
            if (++n >= this.maxHerdSize()) break;
            if (h.seniorTo(this) && (best == null || h.seniorTo(best))) best = h;
        }
        this.leader = best;
        return best;
    }

    private boolean seniorTo(HerbivoreDinosaur other) {
        if (this.bornAt != other.bornAt) return this.bornAt < other.bornAt;
        return this.getUUID().compareTo(other.getUUID()) < 0;
    }

    /** The herd's calves near it (its own kind). */
    public List<HerbivoreDinosaur> calvesNear(double range) {
        return this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(range),
                h -> h.isAlive() && h.isBaby() && this.isSameSpecies(h));
    }

    /** Calls the herd's adults to the fight (the ones that stand their ground come; the timid ones run). */
    public void rallyHerd(LivingEntity enemy) {
        if (enemy instanceof IndominusRex r && this.isSameSpecies(r)) return;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(24.0D),
                h -> h != this && h.isAlive() && this.isSameSpecies(h))) {
            if (h.fleesFromPredators() || h.isLethargic()) {
                h.fleeFrom(enemy, 140);
            } else {
                h.engage(enemy, 1200);
            }
        }
    }

    // =========================================================================== keeping watch, flight

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.level().isClientSide() || !predator.isAlive()) return;
        if (!this.fleesFromPredators() && this.getHealth() > this.getMaxHealth() * 0.35F && !this.isLethargic()) {
            this.engage(predator, 1200);                                   // a big one stands its ground and fights
            return;
        }
        if (this.runningFrom != predator) ModLog.info("{} RUNS from {}", ModLog.who(this), ModLog.who(predator));
        this.runningFrom = predator;
        this.runTicks = Math.max(this.runTicks, ticks);
        if (this.getTarget() == predator) this.setTarget(null);
        if (this.isSleeping()) this.wakeUp();
    }

    @Override
    public boolean isFleeing() {
        return this.runTicks > 0 && this.runningFrom != null && this.runningFrom.isAlive();
    }

    @Nullable
    public LivingEntity getRunningFrom() {
        return this.runningFrom;
    }

    /** Is this a hunter it should be wary of? (a meat-eating dinosaur, or a monster / a wolf going for its kind) */
    public boolean isPredator(LivingEntity e) {
        if (!e.isAlive() || e == this) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !r.isBaby() && !r.isSleeping();
        if (e instanceof Mob m && m.getTarget() instanceof HerbivoreDinosaur h && this.isSameSpecies(h)) return true;
        // a monster right next to it (not creepers, the warden, bosses: it keeps away from those - ecology.DangerAvoidGoal)
        return com.prehistoricreborn.entity.ecology.FoodChain.herbivoreThreat(this, e);
    }

    /** Every half second: predators coming, calves or the friend in trouble. */
    private void keepWatch() {
        if (--this.scanTimer > 0) return;
        this.scanTimer = 10;
        if (this.isSleeping() && this.random.nextInt(4) != 0) return;     // (asleep it notices less)
        double range = this.watchRange();
        LivingEntity threat = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 8.0D, range),
                this::isPredator)) {
            double d = this.distanceToSqr(e);
            // a hunter stalking unseen (its quarry hasn't seen it) is noticed only by eye, right up close
            if (e instanceof IndominusRex r && r.isUnseenStalker() && (d > 6.0D * 6.0D || !this.hasLineOfSight(e))) continue;
            LivingEntity t = e instanceof Mob m ? m.getTarget() : null;
            boolean hunting = t instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            boolean close = d < 14.0D * 14.0D;
            if (!hunting && !close) continue;
            if (!close && !this.hasLineOfSight(e)) continue;
            if (hunting) d *= 0.25D;                                       // the one actually hunting comes first
            if (d < best) {
                best = d;
                threat = e;
            }
        }
        if (threat != null) this.onPredatorSpotted(threat);
        if (!this.isBaby() && !this.fleesFromPredators() && !this.isLethargic()) this.guardCalvesAndFriend();
    }

    /** A predator coming: give the alarm; flee, or face it - and go for it if it comes close or hunts the herd. */
    protected void onPredatorSpotted(LivingEntity predator) {
        if (this.alarmCooldown <= 0) {
            this.alarmCooldown = 200;
            ModLog.info("{} spots {} - ALARM", ModLog.who(this), ModLog.who(predator));
            if (!this.isActionLocked()) this.playAction(this.fleesFromPredators() ? IndominusAction.CHIRP : IndominusAction.ROAR, true);
            for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(32.0D),
                    h -> h != this && h.isAlive() && this.isSameSpecies(h))) {
                h.alarmCooldown = Math.max(h.alarmCooldown, 100);
                if (h.fleesFromPredators()) h.fleeFrom(predator, 140);
                else if (h.watching == null) h.watch(predator);
            }
        }
        if (this.fleesFromPredators() || this.isLethargic()) {
            this.fleeFrom(predator, 140);
            return;
        }
        LivingEntity t = predator instanceof Mob m ? m.getTarget() : null;
        boolean herdHunted = t instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
        boolean calfNear = !this.calvesNear(16.0D).isEmpty();
        if (herdHunted || this.distanceToSqr(predator) < 10.0D * 10.0D || calfNear && this.distanceToSqr(predator) < 18.0D * 18.0D) {
            this.engage(predator, 1200);
        } else {
            this.watch(predator);
        }
    }

    /** Faces a predator that keeps its distance, in a threat display. */
    public void watch(LivingEntity predator) {
        if (this.getTarget() != null || this.isBaby()) return;
        this.watching = predator;
        this.watchTicks = 80;
    }

    private void tickWatch() {
        if (this.watchTicks <= 0) return;
        LivingEntity p = this.watching;
        if (--this.watchTicks <= 0 || p == null || !p.isAlive() || this.getTarget() != null || this.isFleeing()
                || this.distanceToSqr(p) > 40.0D * 40.0D) {
            this.watchTicks = 0;
            this.watching = null;
            if (this.getBehaviourState() == IndominusState.THREAT && this.getTarget() == null) this.setBehaviourState(IndominusState.IDLE);
            return;
        }
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.IDLE || s == IndominusState.ALERT || s == IndominusState.FEED || s == IndominusState.THREAT) {
            this.setBehaviourState(IndominusState.THREAT);
            this.getNavigation().stop();
            this.turnBodyToward(p.getX(), p.getZ(), 8.0F);
            this.getLookControl().setLookAt(p, 30.0F, 30.0F);
            if (this.watchTicks % 40 == 0 && !this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
        }
    }

    /** Calves of its kind, and the player it imprinted on: whatever hurts them or goes for them is attacked. */
    private void guardCalvesAndFriend() {
        long now = this.level().getGameTime();
        for (HerbivoreDinosaur calf : this.calvesNear(20.0D)) {
            LivingEntity attacker = calf.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && calf.tickCount - calf.getLastHurtByMobTimestamp() < 200
                    && !(attacker instanceof IndominusRex r && this.isSameSpecies(r))) {
                this.defendCalf(calf, attacker);
                return;
            }
            for (Mob m : this.level().getEntitiesOfClass(Mob.class, calf.getBoundingBox().inflate(16.0D), m -> m.getTarget() == calf && m.isAlive())) {
                this.defendCalf(calf, m);
                return;
            }
        }
        Player friend = this.getFriend();
        if (friend != null && this.distanceToSqr(friend) < 24.0D * 24.0D) {
            LivingEntity attacker = friend.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker != this && friend.tickCount - friend.getLastHurtByMobTimestamp() < 100) {
                ModLog.info("{} defends its friend {} from {}", ModLog.who(this), this.friendName, ModLog.who(attacker));
                this.engage(attacker, 1200);
            }
        }
        if (now % 200 == 0) this.enemies.values().removeIf(t -> t < now);
    }

    private void defendCalf(HerbivoreDinosaur calf, LivingEntity attacker) {
        if (this.getTarget() == attacker) return;
        ModLog.info("{} DEFENDS its calf {} from {}", ModLog.who(this), ModLog.who(calf), ModLog.who(attacker));
        if (this.alarmCooldown <= 0 && !this.isActionLocked()) {
            this.alarmCooldown = 120;
            this.playAction(IndominusAction.ROAR);
        }
        this.engage(attacker, 2400);
        calf.fleeFrom(attacker, 140);
    }

    // =========================================================================== the charge (DefenceStyle.CHARGE / HEADBUTT)

    public boolean isChargeBusy() {
        return this.windUp > 0 || this.rushTicks > 0;
    }

    /** Calls off a charge being wound up or run (another behaviour takes over: the Pachycephalosaurus at a door). */
    public void cancelCharge() {
        if (this.isChargeBusy()) this.endCharge(false, false);
    }

    public boolean canStartCharge() {
        return this.chargeCooldown <= 0 && !this.isChargeBusy() && this.onGround() && !this.isInWater() && !this.isBaby()
                && !this.isExhausted() && !this.isActionLocked();
    }

    /** Squares up to it, head low, pawing and snorting - then charges in a straight line. */
    public void beginCharge(LivingEntity target, int windUpTicks) {
        ModLog.info("{} squares up to CHARGE {}", ModLog.who(this), ModLog.who(target));
        this.rushTarget = target;
        this.windUp = windUpTicks;
        this.getNavigation().stop();
        this.playAction(IndominusAction.STOMP);
    }

    private void tickCharge() {
        if (this.chargeCooldown > 0) this.chargeCooldown--;
        if (this.windUp <= 0 && this.rushTicks <= 0) return;
        LivingEntity t = this.rushTarget;
        if (t == null || !t.isAlive() || t != this.getTarget() || this.isInWater() || this.isRetreating()
                || this.getBehaviourState() == IndominusState.SUBMIT) {
            this.endCharge(false, false);
            return;
        }
        if (this.windUp > 0) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.turnBodyToward(t.getX(), t.getZ(), 15.0F);
            this.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (this.windUp == 6 && !this.isActionLocked()) this.playAction(IndominusAction.SNARL);
            if (--this.windUp == 0) {
                Vec3 d = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
                this.rushDir = d.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : d.normalize();
                this.rushTicks = 50;
                this.setCharging(true);
                ModLog.info("{} CHARGES {}", ModLog.who(this), ModLog.who(t));
            }
            return;
        }
        this.rushTicks--;
        this.setCharging(true);
        this.useStamina(1.2F);
        Vec3 to = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        double dist = to.length();
        if (dist > 1.0E-3D) {                                    // it can bend its line a little toward the target
            Vec3 want = to.scale(1.0D / dist);
            double cross = this.rushDir.x * want.z - this.rushDir.z * want.x;
            float angle = (float) Math.toDegrees(Math.atan2(cross, this.rushDir.dot(want)));
            if (Math.abs(angle) < 60.0F) this.rushDir = this.rushDir.yRot((float) Math.toRadians(-Mth.clamp(angle, -3.0F, 3.0F))).normalize();
        }
        this.getNavigation().stop();
        Vec3 aim = this.position().add(this.rushDir.scale(8.0D));
        this.getMoveControl().setWantedPosition(aim.x, this.getY(), aim.z, SPEED_CHARGE * 1.15D);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.inArc(t, 6.0D, 50.0F, false) && this.distanceTo(t) < 2.0D + 4.5D * s + t.getBbWidth() * 0.5D) {
            this.gore(t);
            this.endCharge(true, false);
            return;
        }
        if (dist > 2.0D && this.rushDir.dot(to.scale(1.0D / dist)) < -0.2D && this.rushTicks < 44) {
            ModLog.info("{} charge MISSES {} - thunders past", ModLog.who(this), ModLog.who(t));
            this.endCharge(false, true);
            return;
        }
        if (this.horizontalCollision && this.rushTicks < 42 && this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) {
            ModLog.info("{} charges into a WALL - staggers", ModLog.who(this));
            this.endCharge(false, false);
            this.playAction(IndominusAction.STAGGER);
            return;
        }
        if (this.rushTicks <= 0 || this.isExhausted()) this.endCharge(false, false);
    }

    /** The horns meet the target at the end of a charge: a heavy gore, thrown into the air and dazed. */
    protected void gore(LivingEntity t) {
        ModLog.info("{} GORES {}", ModLog.who(this), ModLog.who(t));
        this.playAction(IndominusAction.HEADBUTT);                // (the animation: the blow lands here, on contact)
        this.hurtOne(t, this.chargeDamage(), 4.0F);
        if (t.isAlive()) {
            t.push(this.rushDir.x * 0.7D, 0.6D, this.rushDir.z * 0.7D);
            t.hurtMarked = true;
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
            if (t instanceof Player) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0), this);
        }
    }

    private void endCharge(boolean hit, boolean missed) {
        this.windUp = 0;
        this.rushTicks = 0;
        this.rushTarget = null;
        this.setCharging(false);
        this.chargeCooldown = (hit ? 100 : 60) + this.random.nextInt(80);
        if (missed) this.skidForward(0.5D);
    }

    /** The close-range horn thrust: harder than the shared headbutt; the target is tossed. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 55.0F, false)
                    && this.distanceTo(target) < 3.5D * s + 2.0D + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 1.2F, 3.0F);
                target.push(0.0D, 0.4D, 0.0D);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A rival's shove in a contest: a little damage, none of the reactions to an attack. */
    void sparShove(HerbivoreDinosaur from, float amount) {
        this.rawHurt(this.damageSources().mobAttack(from), amount);
    }

    // =========================================================================== imprinting: the calf's friend

    /** A calf imprints on the player who hatched or fed it: it follows them around, never warns them off. */
    public void imprintOn(Player player) {
        if (this.friend != null) return;
        this.friend = player.getUUID();
        this.friendName = player.getName().getString();
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.herbivore.imprinted", this.getDisplayName()), true);
        ModLog.info("{} IMPRINTS on {}", ModLog.who(this), this.friendName);
    }

    public boolean isFriend(Entity e) {
        return this.friend != null && e instanceof Player p && p.getUUID().equals(this.friend);
    }

    @Override
    public boolean sparedBySplash(Entity e) {
        if (super.sparedBySplash(e)) return true;
        if (this.friend == null) return false;
        return e.getUUID().equals(this.friend) || e instanceof net.minecraft.world.entity.OwnableEntity o && this.friend.equals(o.getOwnerUUID());
    }

    @Nullable
    public Player getFriend() {
        return this.friend == null ? null : this.level().getPlayerByUUID(this.friend);
    }

    public boolean hasFriend() {
        return this.friend != null;
    }

    public String getFriendName() {
        return this.friendName;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack)) {
            if (!this.level().isClientSide()) {
                this.onAte();
                this.playAction(IndominusAction.CHEW);
                if (this.isBaby()) this.imprintOn(player);
                this.enemies.remove(player.getUUID());
            }
            InteractionResult r = super.mobInteract(player, hand);             // breeding mood, a calf grows faster
            if (r.consumesAction()) return r;
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (stack.isEmpty() && (this.isBaby() || this.isFriend(player)) && this.getTarget() == null) {
            // petting (the Gentle Giants petting zoo): it leans into your hand
            if (!this.level().isClientSide()) {
                this.playAction(IndominusAction.NUZZLE);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.3D, this.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.0D);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== reactions

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        if (attacker == null || attacker instanceof IndominusRex r && this.isSameSpecies(r)) return result;
        if (this.windUp > 0) this.endCharge(false, false);
        this.addEnemy(attacker, 1200);
        if (this.fleesFromPredators() || this.isLethargic()) {
            this.fleeFrom(attacker, 140);
        } else if (this.getTarget() == null && !this.isRetreating()) {
            this.setTarget(attacker);
        }
        if (this.isBaby() && !this.isActionLocked()) this.playAction(IndominusAction.CHIRP, true);    // the calf cries out
        this.rallyHerd(attacker);
        return result;
    }

    /** The species' response (SoundResponse), with the [prey] config. */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        return com.prehistoricreborn.entity.sound.SoundResponse.resolve(super.soundResponse(), false, false, false,
                com.prehistoricreborn.IndominusConfig.preyFleeFromSounds());
    }

    /**
     * A plant-eater hears something. Its herd, its friend, other animals' calls: nothing to react to. A hunter's roar or
     * footfalls: met as if it saw it (onPredatorSpotted: the alarm, flight or the threat display) - a hunter creeping up
     * unseen makes no sound. Any other frightening sound (PreyFright#frightens): prey (PREY_FLEE) runs from it with its
     * herd (SoundFrightGoal); a big one (STAND_GROUND) turns to face it in an alert display and its calves come in to
     * the adults (the calf ring, against a creature). A faint one: a look round. Never a walk over to look.
     */
    @Override
    protected boolean onHeardAsPrey(com.prehistoricreborn.entity.sound.SoundResponse response, Vec3 pos, @Nullable Entity source,
                                    float volume, SoundKind kind, float intensity, double dist) {
        if (super.onHeardAsPrey(response, pos, source, volume, kind, intensity, dist)) return true;
        if (this.getTarget() != null || this.isLethargic()) return false;          // in a fight / too sick: the shared reactions
        com.prehistoricreborn.entity.sound.PreyFright.Source who = this.soundSourceOf(source, kind);
        if (who == com.prehistoricreborn.entity.sound.PreyFright.Source.KIN || who == com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND) {
            return true;
        }
        boolean scary = com.prehistoricreborn.entity.sound.PreyFright.frightens(kind, volume, dist, who);
        // a player walking in plain sight is watched, not run from (sprinting, or unseen, is another matter)
        if (scary && kind == SoundKind.STEP && volume < 0.7F && source instanceof Player && this.hasLineOfSight(source)) scary = false;
        if (who == com.prehistoricreborn.entity.sound.PreyFright.Source.OTHER && !scary) return true;
        boolean prey = response == com.prehistoricreborn.entity.sound.SoundResponse.PREY_FLEE;
        if (who == com.prehistoricreborn.entity.sound.PreyFright.Source.PREDATOR && source instanceof LivingEntity hunter) {
            if (hunter instanceof IndominusRex r && r.isUnseenStalker()) return true;   // creeping up: it heard nothing
            if (!scary) {
                this.listenAt(pos, intensity);
                return true;
            }
            if (hunter instanceof IndominusRex r) r.revealTo(this);             // heard it: it knows the hunter is there
            LivingEntity t = hunter instanceof Mob m ? m.getTarget() : null;
            boolean herdHunted = t instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (prey || this.fleesFromPredators() || herdHunted) {
                this.onPredatorSpotted(hunter);                                   // as if seen: the alarm, run / face / charge
            } else {
                if (this.isSleeping()) this.wakeUp();
                this.watch(hunter);                                               // faces it (the ring, round its calves)
                this.listenTo(pos, 1.0F, 80);
            }
            return true;
        }
        if (!scary) {
            this.listenAt(pos, intensity);
            return true;
        }
        if (prey) {
            com.prehistoricreborn.entity.ai.SoundFrightGoal.frighten(this, pos, kind, volume, dist);
        } else {
            this.standGround(pos, source, intensity);
        }
        return true;
    }

    /** Who made a sound, for a plant-eater (a projectile: whoever threw / shot it). */
    protected com.prehistoricreborn.entity.sound.PreyFright.Source soundSourceOf(@Nullable Entity source, SoundKind kind) {
        Entity e = source instanceof net.minecraft.world.entity.projectile.Projectile p && p.getOwner() != null ? p.getOwner() : source;
        if (e == null) return com.prehistoricreborn.entity.sound.PreyFright.Source.NONE;
        if (e == this || e instanceof IndominusRex r && this.isSameSpecies(r)) return com.prehistoricreborn.entity.sound.PreyFright.Source.KIN;
        if (this.isFriend(e)) return com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND;
        if (e instanceof LivingEntity le && this.isPredator(le)) return com.prehistoricreborn.entity.sound.PreyFright.Source.PREDATOR;
        if (e instanceof Player p) {
            // someone walking up with its food in hand: it lets them come (sneaking up works too - that is silent)
            boolean food = this.isFood(p.getMainHandItem()) || this.isFood(p.getOffhandItem());
            return food && (kind == SoundKind.STEP || kind == SoundKind.PLAYER) ? com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND
                    : com.prehistoricreborn.entity.sound.PreyFright.Source.PLAYER;
        }
        if (com.prehistoricreborn.entity.sound.HearingRules.playerMade(e)) return com.prehistoricreborn.entity.sound.PreyFright.Source.PLAYER;
        return com.prehistoricreborn.entity.sound.PreyFright.Source.OTHER;
    }

    /** A sound that doesn't frighten it: head up and a look that way (on edge after a fright: it keeps watching). */
    private void listenAt(Vec3 pos, float intensity) {
        com.prehistoricreborn.entity.sound.PreyFright.State st = this.preyFright();
        if (st.isActive()) {
            st.heard(this.level().getGameTime());
            return;
        }
        IndominusState s = this.getBehaviourState();
        if (intensity < 0.12F || s != IndominusState.IDLE && s != IndominusState.ALERT && s != IndominusState.FEED) return;
        this.listenTo(pos, 0.4F, 40 + (int) (intensity * 60.0F));
    }

    /**
     * STAND_GROUND: it turns to face the sound, head up, in an alert display (its call; at most once per
     * [prey] alarmCallCooldownSeconds, the herd taking turns); the herd's calves come in to the adults; against a creature
     * the herd rings up round them (CalfRing). It does not go over to it.
     */
    private void standGround(Vec3 pos, @Nullable Entity source, float intensity) {
        long now = this.level().getGameTime();
        com.prehistoricreborn.entity.sound.PreyFright.State st = this.preyFright();
        if (this.isSleeping()) this.wakeUp();
        if (this.isBaby()) {                                                     // a calf: in to the adults
            st.fright(now, pos.x, pos.y, pos.z, 8.0D, 0);
            return;
        }
        this.listenTo(pos, Mth.clamp(intensity * 1.3F, 0.5F, 1.0F), 100 + (int) (intensity * 100.0F));
        if (!st.calls.mayListen(now, 40, false)) return;                         // (the herd's reaction once per burst)
        st.calls.listened(now);
        List<HerbivoreDinosaur> herd = this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                h -> h != this && h.isAlive() && this.isSameSpecies(h));
        long herdLast = com.prehistoricreborn.entity.sound.NoiseCallGate.never();
        for (HerbivoreDinosaur h : herd) herdLast = Math.max(herdLast, h.preyFright().calls.lastCall());
        if (st.calls.tryCall(now, com.prehistoricreborn.IndominusConfig.preyAlarmCooldownTicks(), herdLast) && !this.isActionLocked()) {
            this.playAction(IndominusAction.FRILL_DISPLAY);
        }
        int i = 0;
        for (HerbivoreDinosaur h : herd) {
            if (!h.isBaby() || h.isLethargic()) continue;
            if (h.preyFright().fright(now, pos.x, pos.y, pos.z, 8.0D,
                    com.prehistoricreborn.entity.sound.PreyFright.herdDelay(i++, Math.sqrt(h.distanceToSqr(this)))) && h.isSleeping()) {
                h.wakeUp();
            }
        }
        // a creature (a player, an animal) out there: the adults ring up round the calves
        if (source instanceof LivingEntity le && le.isAlive() && !(le instanceof Player p && (p.isCreative() || p.isSpectator()))
                && this instanceof CalfRing.Holder holder && holder.calfRing().wants(le)) {
            holder.calfRing().form(le, 200);
        }
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.bornAt == Long.MIN_VALUE) this.bornAt = this.level().getGameTime() - (this.isBaby() ? 0L : 24000L);
        if (this.leaderCheck > 0) this.leaderCheck--;
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.sparCooldown > 0) this.sparCooldown--;
        if (this.sparPartner != null && (this.tickCount + this.getId()) % 20 == 0
                && (this.sparPartner.isRemoved() || !this.sparPartner.isAlive() || this.sparPartner.sparPartner != this)) {
            this.sparPartner = null;                                              // (the other one is gone: the contest is off)
        }
        if (this.runTicks > 0 && (--this.runTicks <= 0 || this.runningFrom == null || !this.runningFrom.isAlive()
                || this.distanceToSqr(this.runningFrom) > 48.0D * 48.0D)) {
            this.runTicks = 0;
            this.runningFrom = null;
        }
        if (this.getTarget() == null && this.isChargeBusy()) this.endCharge(false, false);
        this.tickCharge();
        if (!this.isLethargic()) this.keepWatch();
        this.tickWatch();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("BornAt", this.bornAt);
        if (this.friend != null) {
            tag.putUUID("Friend", this.friend);
            tag.putString("FriendName", this.friendName);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BornAt")) this.bornAt = tag.getLong("BornAt");
        this.friend = tag.hasUUID("Friend") ? tag.getUUID("Friend") : null;
        this.friendName = tag.getString("FriendName");
    }

    /** Herbivore footfalls: a little quieter than the hunters' (no stalking either). */
    @Override
    protected float footstepVolume() {
        return 0.8F;
    }

    static boolean idle(IndominusRex rex) {
        return rex.getBehaviourState() == IndominusState.IDLE && rex.getTarget() == null && !rex.isActionLocked();
    }
}
