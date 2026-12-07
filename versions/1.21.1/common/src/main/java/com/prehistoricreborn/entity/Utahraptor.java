package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.mount.GroundMount;
import com.prehistoricreborn.entity.mount.RiddenWalk;
import com.prehistoricreborn.entity.mount.WalkMountProfile;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Utahraptor ostrommaysi: the largest dromaeosaurid known - Early Cretaceous Cedar Mountain Formation of eastern Utah
 * (~135-130 million years ago; Kirkland, Gaston &amp; Burge, 1993; named for John Ostrom and Chris Mays), ~6-7 m long and
 * ~300-500 kg, with a sickle claw ~22-24 cm along its curve. The Stikes Quarry "megablock" holds at least a dozen of
 * them - adults, juveniles and hatchlings - mired in quicksand together with an iguanodont: a family that came to a
 * trapped meal and was trapped in turn. Survival games made it the archetypal tameable "raptor" (ARK: Survival
 * Evolved's Raptor is "Utahraptor prikosis"): a pinning pounce, ridden on a saddle. Built on the shared senses and AI:
 * <ul>
 *   <li><b>The look</b>: the raptor frame at its largest - a long, deep skull with a gently convex snout, a crest of
 *       long plumes over the crown, a heavy feather ruff, powerful arms with big hooked claws and flight-feather fans,
 *       short, very thick feet carrying the giant sickle claws, a broad fan of plumes on the tail.</li>
 *   <li><b>Five colour schemes</b>: Cedar, Moab, Prikosis, Ostrom and Snowfield (a pale winter coat, mostly in cold
 *       biomes). A hatchling takes a parent's.</li>
 *   <li><b>A wild carnivore</b>: it attacks players on sight, hunts animals and smaller dinosaurs when hungry, and fights
 *       back.</li>
 *   <li><b>The family pack</b>: Utahraptors never fight in earnest; the one that finds prey barks and every other one
 *       within 48 blocks barks back and joins - adults and the half-grown young together (the megablock).</li>
 *   <li><b>The pin</b>: from 4 to 10 blocks it leaps, sickle claws first, and prey no bigger than itself is PINNED under
 *       its feet for a few seconds - it stands on it, tearing at it, its feathered arms spread and beating for balance
 *       (the "raptor prey restraint" model of Fowler et al. 2011; the survival games' raptor pin). A pinned player breaks
 *       free by hitting it twice. Bigger prey it knocks down instead. The sickle claws leave a bleeding wound.</li>
 *   <li><b>The talon kick</b>: close in, a hop and a kick with both sickle claws.</li>
 *   <li><b>The trap</b>: wild Utahraptors are drawn from 64 blocks to an animal that is stuck - in cobwebs, powder snow,
 *       on honey, slowed to a crawl - and gather on it as a family.</li>
 *   <li><b>The display</b>: the crest raised, the arms and tail fans spread, a hiss - before it goes for a player or a
 *       bigger animal; and with its mate call when it is ready to breed. <b>Dominance fights</b>: a ritual fight now and
 *       then; the winner leads the pack.</li>
 *   <li><b>Tameable and rideable</b> (as in the survival games): a lab-hatched chick imprints on the player who hatched
 *       it; hand-fed raw beef by that friend it bonds and is tamed. A tamed one follows (sneak + right-click: stay /
 *       follow), guards its owner - it goes for what hurts them and what they attack - and never attacks players,
 *       villagers or its owner's pets. A tamed adult takes a saddle and is ridden: fast, nimble, sprinting on its
 *       stamina; the jump key makes it POUNCE at what its rider looks at (and pin it) or leap ahead.</li>
 *   <li>Active by day, it sleeps at night. Male and female.</li>
 * </ul>
 */
public class Utahraptor extends IndominusRex implements GroundMount, PlayerRideableJumping, OwnableEntity {

    /** Renderer scale: hips ~1.6 blocks up, ~6.9 blocks from snout to tail tip. */
    public static final float UTAH_MODEL_SCALE = 0.55F;
    /** The colour schemes, by variant id (textures/entity/utahraptor/&lt;name&gt;.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"cedar", "moab", "prikosis", "ostrom", "snowfield"};
    private static final int SNOWFIELD = 4;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/utahraptor/" + VARIANT_NAMES[i];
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

    /**
     * Riding: quick and nimble (it turns fast), a sprint on its stamina, a light shove through small mobs; one seat over
     * the chest (the model's saddle: 2.18 blocks up, 0.53 forward on the full-grown adult); raw beef bonds it; a vanilla
     * saddle. The jump key is its pounce (jump 0: {@link #onRiderAction}).
     */
    public static final WalkMountProfile PROFILE = new WalkMountProfile(1.0D, 1.75D, 0.35D, 10.0F, 0.0D, 1.1D, 360.0D,
            0.5D, 2.0F, 0.3F, List.of(new WalkMountProfile.Seat(0.53D, 2.18D, 0.0D)), false, Items.BEEF, 6, Items.SADDLE);

    /** Showing off (synced: the model raises its crest, spreads its arm and tail feathers, bristles). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.BOOLEAN);
    /** Won its last dominance fight: leads the pack (synced: Jade). */
    private static final EntityDataAccessor<Boolean> DATA_LEADER = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.BOOLEAN);
    /** In a dominance fight right now (synced: Jade). */
    private static final EntityDataAccessor<Boolean> DATA_FIGHTING = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.BOOLEAN);
    /** Standing on pinned prey (synced: the model's pin pose, Jade). */
    private static final EntityDataAccessor<Boolean> DATA_PINNING = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.BOOLEAN);
    /** Riding flags: saddled, sitting (staying), charging with its rider. */
    private static final EntityDataAccessor<Byte> DATA_RIDE = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Utahraptor.class, EntityDataSerializers.FLOAT);
    private static final int R_SADDLED = 1, R_SITTING = 2, R_CHARGING = 4;

    /** How far the bark carries: every other Utahraptor in this range comes to join the hunt. */
    public static final double PACK_RANGE = 48.0D;
    /** Prey up to this many times its own hitbox (width x height) is pinned (bigger: knocked down, up to KNOCKDOWN_RATIO). */
    public static final float PIN_RATIO = 1.0F;
    public static final float KNOCKDOWN_RATIO = 2.2F;
    /** How far it smells / hears a trapped animal. */
    public static final double TRAP_RANGE = 64.0D;
    /** Length of a dominance fight (ticks). */
    public static final int FIGHT_TICKS = 140;
    /** A half-grown juvenile (this close to adulthood, in ticks of age) already joins the family's hunts. */
    private static final int JOINS_HUNTS_AGE = -9000;

    private int callCooldown;
    private int answerIn;
    private boolean answering;
    /** Playing the ROAR action as the pack's bark (soundFor picks the bark). */
    private boolean calling;
    /** The current POUNCE action is the talon kick (not the leap). */
    private boolean kicking;
    @Nullable
    private LivingEntity lastCalledFor;
    private int pounceCooldown = 60;
    private int kickCooldown = 40;
    // ---- the pin
    @Nullable
    private LivingEntity pinned;
    private int pinTicks;
    private int pinCooldown;
    private int pinStruggle;
    // ---- the trap
    private int trapCheck = 100;
    // ---- the display (threat / courtship)
    private int displayTicks;
    private int displayCooldown = 100;
    private int mateCallCooldown = 400;
    // ---- the pack and its dominance fights
    @Nullable
    private Utahraptor rival;
    private int fightTicks;
    private int fightCooldown;
    private int followCooldown = 200;
    // ---- taming: the player it imprinted on (its friend), the one whose attacker / quarry it goes for
    @Nullable
    private UUID friend;
    @Nullable
    private LivingEntity guardTarget;
    private int guardCheck;
    private RiddenWalk ride;
    // ---- client: the pin pose eased in and out
    private float pinAnim, pinAnimO;

    public Utahraptor(EntityType<? extends Utahraptor> type, Level level) {
        super(type, level);
        this.xpReward = 55;
        // the long head at the end of the thick neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.8F, 3.8F);
        this.placePart("neck", 2.8F, 3.4F);
        this.placePart("tail_base", -2.3F, 2.6F);
        this.placePart("tail_mid", -4.2F, 2.4F);
        this.placePart("tail_tip", -6.4F, 2.2F);
        this.fightCooldown = 1200 + this.random.nextInt(2400);
    }

    public static AttributeSupplier.Builder createUtahraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 75.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)                  // a grappler, not a sprinter - but a big one
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 7.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
        builder.define(DATA_LEADER, false);
        builder.define(DATA_FIGHTING, false);
        builder.define(DATA_PINNING, false);
        builder.define(DATA_RIDE, (byte) 0);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_STAMINA, 1.0F);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new RiddenWalk.RiddenGoal<>(this));
        this.goalSelector.addGoal(1, new RiddenWalk.SitGoal<>(this));
        this.goalSelector.addGoal(5, new RiddenWalk.FollowOwnerGoal<>(this, SPEED_TROT));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Utahraptor";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) name += " (display)";
        if (this.isFighting()) name += " (dominance fight)";
        if (this.isLeader()) name += " (pack leader)";
        if (this.isPinning()) name += " (pinning prey)";
        if (this.isTame()) name += this.isSitting() ? " (tamed, staying)" : " (tamed)";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The pale winter coat mostly in the cold; the other four anywhere. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        boolean cold = biome.value().getBaseTemperature() < 0.2F;
        this.setVariantId(cold && this.random.nextInt(10) < 7 ? SNOWFIELD : this.random.nextInt(SNOWFIELD));
    }

    @Override
    public float modelScale() {
        return UTAH_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** A raptor: prey for the big theropods (a fraction of their size), not their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts for food and fights back (players it attacks on sight: attackPlayers). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** The feathered arms spread in its display (the shared rig's arm fan). */
    @Override
    public boolean fansArms() {
        return true;
    }

    // =========================================================================== temperament: the family pack

    /** Every Utahraptor is family: they never fight in earnest (their dominance fights are ritual). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Utahraptor && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Utahraptor) return false;
        return super.isRival(other);
    }

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /**
     * A tamed one never goes for players, livestock or villagers by itself: only for what threatens it or its owner
     * (the monsters the food chain makes it fight: provokedBy) and what its owner sets it on (guardTarget).
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isTame()) {
            if (e == this.getOwner()) return false;
            if (e == this.guardTarget && e.isAlive()) return this.canAttack(e);
            if (e instanceof Player) return false;
            return super.isHuntable(e) && this.provokedBy(e);
        }
        return super.isHuntable(e);
    }

    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (this.isTame()) return entity == this.guardTarget && !this.isOwnedBy(entity) && this.canHunt();
        return super.canHuntPlayer(entity);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.riddenWalk().blocksTarget() || this.isSitting() || this.isTame() && this.isOwnedBy(target))) return;
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        if (this.rival != null) this.endFight(null);
        if (target instanceof Utahraptor) return;
        if (!this.answering && !this.isTame() && this.wantsDisplayAt(target)) this.displayAt(target, 32);
        if (this.answering || this.isTame()) return;
        if (IndominusConfig.utahPackCalls() && target != this.lastCalledFor && this.callCooldown <= 0) {
            this.callPack(target, false);
        }
    }

    /** A wild adult or half-grown juvenile (the young join the family's hunts before they are full grown). */
    private boolean huntsWithPack() {
        return !this.isTame() && (!this.isBaby() || this.getAge() > JOINS_HUNTS_AGE);
    }

    /** Barks for the family: every other wild Utahraptor close by - adults and the half-grown young - joins in. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Utahraptor || this.isTame()) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Utahraptor mate : this.level().getEntitiesOfClass(Utahraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && r.huntsWithPack())) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy) && !mate.isTrapped(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            mate.lastCalledFor = enemy;
            mate.callCooldown = 200;
            mate.answerIn = 6 + mate.random.nextInt(14);
            joined++;
            ModLog.info("{} answers the bark of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            this.bark();
            ModLog.info("{} BARKS for its family against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private void bark() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.UTAH_CALL.get(), 2.8F, this.getVoicePitch());
        }
    }

    /** The family shares what it sees. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Utahraptor mate : this.level().getEntitiesOfClass(Utahraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && r.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== the trap (the megablock)

    /** Stuck where it stands: in cobwebs or powder snow, on honey, or slowed to a crawl (a pin, a wound, a snare). */
    public boolean isTrapped(LivingEntity e) {
        if (!e.isAlive() || e instanceof FlyingAnimal) return false;
        BlockState at = e.level().getBlockState(e.blockPosition());
        if (at.is(Blocks.COBWEB) || at.is(Blocks.POWDER_SNOW) || e.isInPowderSnow || e.wasInPowderSnow) return true;
        if (e.getBlockStateOn().is(Blocks.HONEY_BLOCK)) return true;
        MobEffectInstance slow = e.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 2;
    }

    /** Now and then a wild adult listens for a trapped animal far off and brings its family to it. */
    private void tickTrap() {
        if (--this.trapCheck > 0) return;
        this.trapCheck = 60 + this.random.nextInt(40);
        if (!IndominusConfig.utahTrapOpportunist() || this.isTame() || this.isBaby() || this.getTarget() != null || this.isSleeping()
                || this.isRetreating() || this.rival != null || !this.canHunt()) return;
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(TRAP_RANGE, 16.0D, TRAP_RANGE),
                e -> e != this && !(e instanceof Utahraptor) && this.isTrapped(e))) {
            if (!this.canAttack(e) || !this.canReach(e)) continue;
            boolean food = HearingRules.isFoodAnimal(e) && (!(e instanceof IndominusRex r) || r.getBbWidth() <= this.getBbWidth() * 2.5F);
            boolean ok = e instanceof Player p ? !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) : food;
            if (!ok) continue;
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return;
        ModLog.info("{} is drawn to {} - stuck {} blocks away", ModLog.who(this), ModLog.who(best), ModLog.num(Math.sqrt(bestD), 0));
        this.setTarget(best);
        if (IndominusConfig.utahPackCalls()) this.callPack(best, false);
    }

    // =========================================================================== attacks: the pin, the talon kick

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !this.onGround() || this.rival != null || this.pinned != null) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        double dy = target.getY() - this.getY();
        // the talon kick: close in, a hop and both sickle claws
        if (this.kickCooldown <= 0 && h > 1.3D && h < 4.0D && Math.abs(dy) < 1.5D && this.isFacing(target.getX(), target.getZ(), 40.0F)
                && this.random.nextInt(3) == 0) {
            this.kickAt(target);
            return true;
        }
        // the pouncing leap across open ground
        if (this.pounceCooldown <= 0 && h > 4.0D && h < 10.0D && dy < 1.5D && dy > -3.5D && this.clearSight(target)
                && this.random.nextInt(3) == 0) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, both sickle claws thrown forward; it lands on it on tick 10. */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 5.0D, 13.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.75D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.kicking = false;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 80 + this.random.nextInt(60);
    }

    /** The talon kick: a short hop in, both feet up, the sickle claws raking down (hit on tick 10). */
    public void kickAt(LivingEntity target) {
        ModLog.info("{} TALON KICK at {}", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.lengthSqr() > 1.0E-4D) to = to.normalize().scale(0.22D);
        this.setDeltaMovement(this.getDeltaMovement().add(to.x, 0.28D, to.z));
        this.hasImpulse = true;
        this.kicking = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.kickCooldown = 50 + this.random.nextInt(40);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (action == IndominusAction.POUNCE) {
            boolean kick = this.kicking;
            this.kicking = false;
            double reach = (kick ? 3.2D : 3.6D) * s + (target == null ? 0.0D : target.getBbWidth()) + 1.0D;
            if (target != null && target.isAlive() && this.distanceTo(target) < reach) {
                this.hurtOne(target, kick ? 1.15F : 1.5F, kick ? 0.8F : 0.0F);
                if (target.isAlive()) {
                    this.sickleWound(target);
                    if (!kick && !this.startPin(target)) this.knockDown(target);
                }
            } else {
                ModLog.debug("{} {} missed {}", ModLog.who(this), kick ? "kick" : "pounce", ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Prey too big to pin but up to KNOCKDOWN_RATIO its size: knocked down (a stagger) and slowed. */
    private void knockDown(LivingEntity target) {
        float ratio = this.sizeRatio(target);
        if (ratio > KNOCKDOWN_RATIO) {
            ModLog.debug("{} pounce: {} too big to knock down", ModLog.who(this), ModLog.who(target));
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, target instanceof Player ? 40 : 60, 3), this);
        if (target instanceof IndominusRex rex && !rex.isActionLocked()) rex.playAction(IndominusAction.STAGGER);
        if (target instanceof Mob mob) mob.getNavigation().stop();
        ModLog.info("{} KNOCKS DOWN {} ({}x its size)", ModLog.who(this), ModLog.who(target), ModLog.num(ratio, 1));
    }

    private float sizeRatio(LivingEntity target) {
        return target.getBbWidth() * target.getBbHeight() / Math.max(0.01F, this.getBbWidth() * this.getBbHeight());
    }

    /** The sickle claws' wound: a bleeding cut (Laceration) that deepens with each strike; milk cures it. */
    private void sickleWound(LivingEntity target) {
        if (!IndominusConfig.utahSickleClaws() || target instanceof IndominusRex big && big.getBbWidth() > this.getBbWidth() * 2.0F) return;
        MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
    }

    // =========================================================================== the pin

    public boolean isPinning() {
        return this.entityData.get(DATA_PINNING);
    }

    /** Client: the pin pose, eased in and out (0..1). */
    public float getPinAmount(float partialTick) {
        return Mth.lerp(partialTick, this.pinAnimO, this.pinAnim);
    }

    @Nullable
    public LivingEntity getPinned() {
        return this.pinned;
    }

    /** It lands on prey no bigger than itself: pinned under its feet. Returns false if it can't be pinned. */
    private boolean startPin(LivingEntity target) {
        if (!IndominusConfig.utahPinPrey() || this.pinCooldown > 0 || this.isBaby() || this.sizeRatio(target) > PIN_RATIO
                || target.isPassenger() || target.isVehicle() || target instanceof FlyingAnimal || target.isInWater()) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        this.pinned = target;
        this.pinTicks = target instanceof Player ? 50 : 80;
        this.pinStruggle = 0;
        this.entityData.set(DATA_PINNING, true);
        if (target instanceof Mob mob) mob.getNavigation().stop();
        this.playSound(ModSounds.UTAH_PIN.get(), 1.8F, this.getVoicePitch());
        ModLog.info("{} PINS {} under its sickle claws", ModLog.who(this), ModLog.who(target));
        return true;
    }

    private void endPin(String why) {
        if (this.pinned != null) ModLog.info("{} lets go of {} ({})", ModLog.who(this), ModLog.who(this.pinned), why);
        this.pinned = null;
        this.pinTicks = 0;
        this.pinCooldown = 140 + this.random.nextInt(80);
        this.entityData.set(DATA_PINNING, false);
    }

    /** Holding the quarry down under its feet, tearing at it; it can't get up or away until let go. */
    private void tickPin() {
        if (this.pinCooldown > 0) this.pinCooldown--;
        LivingEntity t = this.pinned;
        if (t == null) return;
        if (!t.isAlive() || t.isRemoved() || this.isDeadOrDying() || this.isInWater() || t.isPassenger()
                || this.distanceToSqr(t) > 25.0D || t.level() != this.level()) {
            this.endPin(t.isAlive() ? "lost it" : "it is dead");
            return;
        }
        if (--this.pinTicks <= 0) {
            this.endPin("time");
            return;
        }
        // the raptor stands still over it, facing it
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        this.turnBodyToward(t.getX(), t.getZ(), 20.0F);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        // the quarry is held at its feet
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double reach = (this.getBbWidth() + t.getBbWidth()) * 0.45D;
        Vec3 spot = new Vec3(this.getX() - Mth.sin(yaw) * reach, t.getY(), this.getZ() + Mth.cos(yaw) * reach);
        Vec3 pull = spot.subtract(t.position());
        t.setDeltaMovement(pull.x * 0.5D, Math.min(0.0D, t.getDeltaMovement().y), pull.z * 0.5D);
        t.hurtMarked = true;
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 5, false, false), this);
        if (t instanceof Mob mob) mob.getNavigation().stop();
        // tearing at it with its jaws (the claws hold it)
        if (this.pinTicks % 20 == 10) {
            if (!this.isActionLocked()) this.playAction(IndominusAction.TEAR);
            this.hurtOne(t, 0.6F, 0.0F);
            if (t.isAlive()) this.sickleWound(t);
        }
        if (this.pinTicks % 30 == 0) this.playSound(ModSounds.UTAH_PIN.get(), 1.6F, this.getVoicePitch());
    }

    // =========================================================================== the display (threat, courtship)

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The feathered arms and tail spread, the coat bristled: its display, and the shared threat display. */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    private boolean wantsDisplayAt(LivingEntity target) {
        if (this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()) return false;
        double d = this.distanceTo(target);
        if (d < 6.0D || d > 24.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight();
    }

    /** Spreads its feathered arms and tail toward {@code toward}, bristling and hissing. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 500 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 40.0F);
            ModLog.info("{} spreads its feathers at {}", ModLog.who(this), ModLog.who(toward));
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.mateCallCooldown > 0) this.mateCallCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater())) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
        if (!IndominusConfig.utahMateDisplay() || this.isBaby() || this.mateCallCooldown > 0 || this.getTarget() != null
                || this.isSleeping() || this.rival != null || this.isVehicle() || this.isSitting()) {
            return;
        }
        // courtship: ready to breed, it spreads its feathers and gives its mate call; others ready to breed come
        boolean dawn = this.level().getDayTime() % 24000L < 1500L && this.random.nextInt(600) == 0;
        if (this.isInLove() || dawn) {
            this.mateCallCooldown = this.isInLove() ? 160 + this.random.nextInt(80) : 2400;
            if (!this.isActionLocked()) this.displayAt(null, 50);
            this.playSound(ModSounds.UTAH_MATE_CALL.get(), 3.2F, this.getVoicePitch());
            ModLog.info("{} gives its MATE CALL{}", ModLog.who(this), this.isInLove() ? " (ready to breed)" : " (at dawn)");
            if (!this.isInLove()) return;
            for (Utahraptor other : this.level().getEntitiesOfClass(Utahraptor.class, this.getBoundingBox().inflate(48.0D),
                    r -> r != this && r.isAlive() && r.isInLove() && r.getTarget() == null && this.oppositeSex(r))) {
                if (other.distanceTo(this) > 4.0D) other.rushTo(this.position(), 0.5F, "answers the mate call of " + ModLog.who(this), false);
            }
        }
    }

    // =========================================================================== the pack: leader, dominance fights

    public boolean isLeader() {
        return this.entityData.get(DATA_LEADER);
    }

    public boolean isFighting() {
        return this.entityData.get(DATA_FIGHTING);
    }

    private boolean freeForFight() {
        return this.isAlive() && !this.isBaby() && this.getTarget() == null && this.rival == null && this.fightCooldown <= 0
                && !this.isSleeping() && !this.isRetreating() && !this.isInWater() && !this.isInLove()
                && this.getHealth() > this.getMaxHealth() * 0.7F && this.getBehaviourState() != IndominusState.SUBMIT;
    }

    private void tickPack() {
        if (this.fightCooldown > 0) this.fightCooldown--;
        if (this.followCooldown > 0) this.followCooldown--;
        if (this.isBaby()) return;
        if (this.rival != null) {
            this.tickFight();
            return;
        }
        // a challenge: two free adults close together
        if (IndominusConfig.utahDominanceFights() && (this.tickCount + this.getId()) % 40 == 0 && this.freeForFight() && !this.isTame()) {
            Utahraptor other = this.level().getEntitiesOfClass(Utahraptor.class, this.getBoundingBox().inflate(14.0D),
                            r -> r != this && r.freeForFight() && !r.isTame()).stream()
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (other != null && this.random.nextInt(4) == 0) this.startFight(other);
        }
        // the pack keeps near its leader
        if (this.followCooldown <= 0 && !this.isLeader() && !this.isTame() && this.getTarget() == null && !this.isSleeping() && !this.isActionLocked()) {
            this.followCooldown = 200 + this.random.nextInt(200);
            Utahraptor leader = this.level().getEntitiesOfClass(Utahraptor.class, this.getBoundingBox().inflate(48.0D),
                    r -> r != this && r.isAlive() && r.isLeader() && !r.isTame()).stream().findFirst().orElse(null);
            if (leader != null && leader.distanceTo(this) > 16.0D) {
                Vec3 near = leader.position().add((this.random.nextDouble() - 0.5D) * 8.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 8.0D);
                this.rushTo(near, 0.35F, "keeps near its pack leader " + ModLog.who(leader), false);
            }
        }
    }

    private void startFight(Utahraptor other) {
        this.rival = other;
        other.rival = this;
        this.fightTicks = FIGHT_TICKS;
        other.fightTicks = FIGHT_TICKS;
        this.entityData.set(DATA_FIGHTING, true);
        other.entityData.set(DATA_FIGHTING, true);
        this.playSound(ModSounds.UTAH_FIGHT.get(), 2.4F, this.getVoicePitch());
        ModLog.info("{} CHALLENGES {} - a dominance fight", ModLog.who(this), ModLog.who(other));
    }

    /** One fight: the one with the lower id runs it (both sides), so it is ticked once. */
    private void tickFight() {
        Utahraptor other = this.rival;
        if (other == null) return;
        if (!other.isAlive() || other.rival != this || !this.isAlive() || this.getTarget() != null || other.getTarget() != null
                || this.distanceTo(other) > 20.0D) {
            this.endFight(null);
            return;
        }
        if (this.getId() > other.getId()) return;
        int t = --this.fightTicks;
        other.fightTicks = t;
        for (Utahraptor a : new Utahraptor[]{this, other}) {
            Utahraptor b = a == this ? other : this;
            a.getLookControl().setLookAt(b, 30.0F, 30.0F);
            a.turnBodyToward(b.getX(), b.getZ(), 10.0F);
            if (a.distanceTo(b) > 3.5D) a.getNavigation().moveTo(b, 1.0D);
            else a.getNavigation().stop();
        }
        if (t % 50 == 25) this.playSound(ModSounds.UTAH_FIGHT.get(), 2.2F, this.getVoicePitch());
        // the exchanges: hiss, claw swipes, chest shoves - a push, no wounds
        if (t % 18 == 0 && t > 0) {
            Utahraptor a = this.random.nextBoolean() ? this : other;
            Utahraptor b = a == this ? other : this;
            if (!a.isActionLocked()) {
                IndominusAction move = switch (this.random.nextInt(4)) {
                    case 0 -> IndominusAction.HISS;
                    case 1 -> IndominusAction.HEADBUTT;
                    default -> IndominusAction.CLAW_SWIPE;
                };
                a.playAction(move);
                if (move != IndominusAction.HISS && a.distanceTo(b) < 4.5D) {
                    double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ();
                    double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
                    b.knockback(0.45D, -dx / len, -dz / len);
                    b.playAction(IndominusAction.FLINCH);
                }
            }
        }
        if (t <= 0) {
            // the winner: the bigger and stronger (genes: size, health), with luck in it
            double sa = this.sizeScale() * this.getHealth() * (0.75D + this.random.nextDouble() * 0.5D);
            double sb = other.sizeScale() * other.getHealth() * (0.75D + this.random.nextDouble() * 0.5D);
            this.endFight(sa >= sb ? this : other);
        }
    }

    private void endFight(@Nullable Utahraptor winner) {
        Utahraptor other = this.rival;
        this.rival = null;
        this.entityData.set(DATA_FIGHTING, false);
        this.fightCooldown = 3000 + this.random.nextInt(3000);
        if (other != null && other.rival == this) {
            other.rival = null;
            other.entityData.set(DATA_FIGHTING, false);
            other.fightCooldown = 3000 + other.random.nextInt(3000);
        }
        if (winner == null || other == null) return;
        Utahraptor loser = winner == this ? other : this;
        loser.beginSubmit(winner, 100, false);
        loser.entityData.set(DATA_LEADER, false);
        winner.entityData.set(DATA_LEADER, true);
        for (Utahraptor r : this.level().getEntitiesOfClass(Utahraptor.class, winner.getBoundingBox().inflate(PACK_RANGE),
                r -> r != winner && r.isLeader())) {
            r.entityData.set(DATA_LEADER, false);                    // one leader per pack
        }
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        ModLog.info("{} WINS the dominance fight against {} - it leads the pack", ModLog.who(winner), ModLog.who(loser));
    }

    // =========================================================================== taming: imprinting, the bond, the owner

    /** Just hatched near this player: it imprints on them (its friend - the one who can bond with it). */
    public void imprintOn(Player player) {
        if (!IndominusConfig.utahTaming()) return;
        this.friend = player.getUUID();
        this.setPersistenceRequired();
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.utahraptor.imprinted", this.getDisplayName()), true);
        ModLog.info("{} imprints on {}", ModLog.who(this), player.getName().getString());
    }

    /** Server: the name of the player it imprinted on, if they are online (Jade). */
    @Nullable
    public String getFriendName() {
        if (this.friend == null) return null;
        Player p = this.level().getPlayerByUUID(this.friend);
        return p == null ? null : p.getName().getString();
    }

    public boolean isFriend(@Nullable Entity e) {
        return e != null && this.friend != null && this.friend.equals(e.getUUID());
    }

    @Override
    public boolean isTame() {
        return this.entityData.get(DATA_OWNER).isPresent();
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER, Optional.ofNullable(uuid));
    }

    @Override
    public void tame(Player player) {
        this.setOwnerUUID(player.getUUID());
        if (this.friend == null) this.friend = player.getUUID();
        this.setPersistenceRequired();
        this.setTarget(null);
        this.getNavigation().stop();
        this.entityData.set(DATA_LEADER, false);
        if (this.rival != null) this.endFight(null);
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        this.level().broadcastEntityEvent(this, (byte) 7);
        if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP, true);
        ModLog.info("{} TAMED by {}", ModLog.who(this), player.getName().getString());
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7) {
            for (int i = 0; i < 7; i++) {
                this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D),
                        this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.isTame()) {
            if (this.isOwnedBy(entity)) return true;
            if (entity instanceof OwnableEntity pet && this.getOwnerUUID() != null && this.getOwnerUUID().equals(pet.getOwnerUUID())) return true;
        }
        return super.isAlliedTo(entity);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult riding = this.riddenWalk().interact(player, hand);
        if (riding != null) return riding;
        ItemStack stack = player.getItemInHand(hand);
        // raw beef from its friend: the bond grows (then it is tamed)
        if (stack.is(PROFILE.tamingFood()) && !this.isTame() && IndominusConfig.utahTaming()) {
            if (this.level().isClientSide()) return InteractionResult.CONSUME;
            if (this.riddenWalk().feedToBond(player, stack, this.isFriend(player))) {
                stack.consume(1, player);
                this.onAte();
                this.playAction(IndominusAction.TEAR);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }
        // a tamed one is fed by hand (meat heals it; a chick grows up faster)
        if (this.isTame() && this.isOwnedBy(player) && this.isFood(stack)) {
            if (this.level().isClientSide()) return InteractionResult.CONSUME;
            if (this.getHealth() >= this.getMaxHealth() && !this.isBaby() && !this.wantsFood()) return InteractionResult.PASS;
            stack.consume(1, player);
            this.onAte();
            this.heal(8.0F);
            if (this.isBaby()) this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
            this.playAction(IndominusAction.TEAR);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /** A tamed one guards its owner: whatever hurts them, and whatever they attack, it goes for (never their pets). */
    private void tickGuard() {
        if (this.guardTarget != null && (!this.guardTarget.isAlive() || this.guardTarget.isRemoved()
                || this.guardTarget.distanceToSqr(this) > 48.0D * 48.0D)) {
            this.guardTarget = null;
        }
        if (!this.isTame() || this.isBaby() || this.isSitting() || this.isVehicle() || --this.guardCheck > 0) return;
        this.guardCheck = 10;
        if (!(this.getOwner() instanceof Player owner) || owner.distanceToSqr(this) > 32.0D * 32.0D) return;
        LivingEntity foe = owner.getLastHurtByMob();
        if (foe == null || owner.tickCount - owner.getLastHurtByMobTimestamp() > 100) {
            foe = owner.getLastHurtMob();
            if (foe != null && owner.tickCount - owner.getLastHurtMobTimestamp() > 100) foe = null;
        }
        if (foe == null || foe == this || !foe.isAlive() || this.isOwnedBy(foe) || foe instanceof Utahraptor u && u.isOwnedBy(owner)
                || foe instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID()) || !this.canAttack(foe)) return;
        if (this.getTarget() == foe) return;
        this.guardTarget = foe;
        ModLog.info("{} guards its owner - goes for {}", ModLog.who(this), ModLog.who(foe));
        this.setTarget(foe);
    }

    // =========================================================================== riding

    @Override
    public RiddenWalk riddenWalk() {
        if (this.ride == null) this.ride = new RiddenWalk(this);
        return this.ride;
    }

    @Override
    public WalkMountProfile walkProfile() {
        return PROFILE;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.riddenWalk().controller();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.riddenWalk().canAddPassenger(passenger);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        this.riddenWalk().positionRider(passenger, callback);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (this.pinned == null) this.riddenWalk().steer(player);
    }

    /** Standing on pinned prey it holds still, whatever its rider does. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return this.isPinning() ? Vec3.ZERO : this.riddenWalk().input(player);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return this.riddenWalk().speed(player);
    }

    @Override
    public boolean canSprint() {
        return true;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.getControllingPassenger() != null) this.riddenWalk().beforeTravel();
        super.travel(input);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        this.riddenWalk().jumpClient(jumpPower);
    }

    @Override
    public boolean canJump() {
        return this.riddenWalk().canJump();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        this.riddenWalk().jumpServer(jumpPower);
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public boolean canBeRidden() {
        return IndominusConfig.utahRiding() && !this.isBaby();
    }

    @Override
    public float seatScale() {
        return this.modelScale() / UTAH_MODEL_SCALE * this.sizeScale() / MODEL_SCALE;
    }

    @Override
    public boolean mayChargeInto(LivingEntity e) {
        return !(e instanceof Utahraptor) && !this.isAlliedTo(e);
    }

    /**
     * The jump key: it POUNCES at the creature its rider is looking at (up to 12 blocks ahead) - and pins it if it is
     * small enough; with nothing there it leaps ahead (over a gap, up a ledge). Costs stamina.
     */
    @Override
    public void onRiderAction(int power) {
        if (this.isActionLocked() || this.pounceCooldown > 0 || !this.onGround() || this.isPinning() || this.getRideStamina() < 0.1F) return;
        Player rider = this.riddenWalk().controller();
        if (rider == null) return;
        Vec3 eye = rider.getEyePosition();
        Vec3 look = rider.getViewVector(1.0F);
        LivingEntity aim = null;
        double best = 0.0D;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                e -> e != this && e != rider && e.isAlive() && !this.hasPassenger(e) && !this.isAlliedTo(e) && this.canAttack(e))) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d < 2.0D || d > 13.0D) continue;
            double dot = to.normalize().dot(look);
            if (dot > 0.94D && dot > best && this.hasLineOfSight(e)) {
                best = dot;
                aim = e;
            }
        }
        this.setRideStamina(this.getRideStamina() - 0.15F);
        if (aim != null) {
            ModLog.info("{} pounces at {} for its rider", ModLog.who(this), ModLog.who(aim));
            this.pounceAt(aim);
            return;
        }
        // nothing to pounce on: a leap ahead
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double f = 0.55D + 0.45D * Mth.clamp(power / 100.0D, 0.0D, 1.0D);
        this.setDeltaMovement(-Mth.sin(yaw) * f, 0.55D + 0.15D * f, Mth.cos(yaw) * f);
        this.hasImpulse = true;
        this.pounceCooldown = 30;
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
    }

    @Override
    public boolean isSaddled() {
        return (this.entityData.get(DATA_RIDE) & R_SADDLED) != 0;
    }

    @Override
    public void setSaddled(boolean saddled) {
        this.setRideFlag(R_SADDLED, saddled);
    }

    @Override
    public boolean isSitting() {
        return (this.entityData.get(DATA_RIDE) & R_SITTING) != 0;
    }

    @Override
    public void setSitting(boolean sitting) {
        this.setRideFlag(R_SITTING, sitting);
        if (sitting) {
            this.setTarget(null);
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean isRiddenCharging() {
        return (this.entityData.get(DATA_RIDE) & R_CHARGING) != 0;
    }

    @Override
    public void setRiddenCharging(boolean charging) {
        this.setRideFlag(R_CHARGING, charging);
    }

    private void setRideFlag(int flag, boolean on) {
        byte b = this.entityData.get(DATA_RIDE);
        this.entityData.set(DATA_RIDE, (byte) (on ? b | flag : b & ~flag));
    }

    @Override
    public float getRideStamina() {
        return this.entityData.get(DATA_STAMINA);
    }

    @Override
    public void setRideStamina(float stamina) {
        this.entityData.set(DATA_STAMINA, Mth.clamp(stamina, 0.0F, 1.0F));
    }

    /** Riders get off beside it onto the ground, not from the top of its back. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.riddenWalk().dismountSpot(passenger);
    }

    // =========================================================================== hurt, death

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        // its owner's blows are taken for clumsiness (a stray swing while riding): no harm done
        if (!this.level().isClientSide() && this.isTame() && attacker != null && this.isOwnedBy(attacker) && !source.isCreativePlayer()) {
            return false;
        }
        if (this.isSitting() && attacker != null) this.setSitting(false);
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (this.rival != null) this.endFight(null);
            // a pinned player fights it off: two blows (or a hard one) and it lets go
            if (this.pinned != null && (attacker == this.pinned || amount >= this.getMaxHealth() * 0.2F)) {
                if (++this.pinStruggle >= 2 || amount >= this.getMaxHealth() * 0.2F) this.endPin("fought off");
            }
            if (attacker instanceof LivingEntity a && a != this && !(a instanceof Utahraptor) && this.callCooldown <= 0
                    && IndominusConfig.utahPackCalls() && !this.isTame()) {
                this.callPack(a, true);
            }
        }
        return result;
    }

    @Override
    public void die(DamageSource source) {
        if (this.pinned != null) this.endPin("died");
        super.die(source);
        if (this.level().isClientSide()) return;
        if (this.isSaddled()) this.spawnAtLocation(new ItemStack(Items.SADDLE));
        if (this.getOwner() instanceof ServerPlayer owner && this.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            owner.sendSystemMessage(this.getCombatTracker().getDeathMessage());
        }
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.riddenWalk().tick();
        if (this.level().isClientSide()) {
            this.pinAnimO = this.pinAnim;
            this.pinAnim = this.isPinning() ? Math.min(1.0F, this.pinAnim + 0.2F) : Math.max(0.0F, this.pinAnim - 0.12F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.riddenWalk().serverTick();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.kickCooldown > 0) this.kickCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive()) this.bark();     // the bark back
        this.tickPin();
        this.tickDisplay();
        this.tickPack();
        this.tickTrap();
        this.tickGuard();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.utahAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return !this.isTame() && IndominusConfig.utahAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.utahNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.utahMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.utahAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.utahArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Utahraptor && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Utahraptor;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Utahraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.UTAHRAPTOR_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Utahraptor baby = ModEntities.UTAHRAPTOR.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Utahraptor other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
            if (this.isTame()) baby.setOwnerUUID(this.getOwnerUUID());       // a tamed pair's young are their owner's
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched in the lab (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkUtahraptorSpawnRules(EntityType<Utahraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PackLeader", this.isLeader());
        tag.putInt("FightCooldown", this.fightCooldown);
        if (this.getOwnerUUID() != null) tag.putUUID("Owner", this.getOwnerUUID());
        if (this.friend != null) tag.putUUID("Friend", this.friend);
        tag.putBoolean("Saddled", this.isSaddled());
        tag.putBoolean("Sitting", this.isSitting());
        tag.putFloat("RideStamina", this.getRideStamina());
        this.riddenWalk().save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_LEADER, tag.getBoolean("PackLeader"));
        if (tag.contains("FightCooldown")) this.fightCooldown = tag.getInt("FightCooldown");
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.friend = tag.hasUUID("Friend") ? tag.getUUID("Friend") : null;
        this.setSaddled(tag.getBoolean("Saddled"));
        this.setRideFlag(R_SITTING, tag.getBoolean("Sitting"));
        if (tag.contains("RideStamina")) this.setRideStamina(tag.getFloat("RideStamina"));
        this.riddenWalk().load(tag);
    }

    // =========================================================================== sounds (made from the Achillobator's recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, BITE, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY, POUNCE, TEAR -> ModSounds.UTAH_CHIRP.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.UTAH_CALL.get() : ModSounds.UTAH_ROAR.get();
            case TEAR -> this.isPinning() ? ModSounds.UTAH_PIN.get() : super.soundFor(action);
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> this.isFighting() ? null : ModSounds.UTAH_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isFighting() ? null : ModSounds.UTAH_THREAT.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.UTAH_AMBIENT.get();
            case RUMBLE, YAWN -> ModSounds.UTAH_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.8F : 3.2F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.7F;
            default -> super.volumeFor(action) * 0.85F;
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.UTAH_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) return this.random.nextInt(3) == 0 ? ModSounds.UTAH_BREATH.get() : null;
        if (this.isFighting() || this.isPinning()) return null;
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.UTAH_THREAT.get() : null;
        if (this.isBaby()) return ModSounds.UTAH_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.UTAH_BREATH.get() : ModSounds.UTAH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.UTAH_CHIRP.get() : ModSounds.UTAH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.UTAH_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.7F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.UTAH_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.UTAH_STEP_RUN.get() : ModSounds.UTAH_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.4F;
    }
}
