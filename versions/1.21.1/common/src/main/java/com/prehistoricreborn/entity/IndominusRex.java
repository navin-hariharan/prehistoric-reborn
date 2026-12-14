package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.ai.HidingSpotAnalyzer;
import com.prehistoricreborn.entity.ai.IndominusActionLockGoal;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusRetreatGoal;
import com.prehistoricreborn.entity.ai.IndominusAlertGoal;
import com.prehistoricreborn.entity.ai.IndominusDrinkGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.IndominusHuntGoal;
import com.prehistoricreborn.entity.ai.IndominusIdleActionGoal;
import com.prehistoricreborn.entity.ai.IndominusLeaveWaterGoal;
import com.prehistoricreborn.entity.ai.IndominusMoveControl;
import com.prehistoricreborn.entity.locomotion.DinoNavigation;
import com.prehistoricreborn.entity.locomotion.Locomotion;
import com.prehistoricreborn.entity.ai.IndominusRestGoal;
import com.prehistoricreborn.entity.ai.IndominusSleepGoal;
import com.prehistoricreborn.entity.ai.IndominusSpotGoal;
import com.prehistoricreborn.entity.ai.IndominusSocialGoal;
import com.prehistoricreborn.entity.ai.IndominusStrollGoal;
import com.prehistoricreborn.entity.ai.IndominusSubmitGoal;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.swim.SwimController;
import com.prehistoricreborn.entity.swim.SwimFloatGoal;
import com.prehistoricreborn.entity.swim.SwimProfile;
import com.prehistoricreborn.entity.swim.SwimState;
import com.prehistoricreborn.entity.swim.SwimStyle;
import com.prehistoricreborn.entity.sound.IndominusHearing;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.entity.sound.IndominusSoundBus;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.entity.sound.VoiceGate;
import com.prehistoricreborn.lib.citadel.animation.Animation;
import com.prehistoricreborn.lib.citadel.animation.AnimationHandler;
import com.prehistoricreborn.lib.citadel.animation.IAnimatedEntity;
import com.prehistoricreborn.lib.citadel.animation.LegSolverBiped;
import com.prehistoricreborn.lib.citadel.entity.EntityDataTag;
import com.prehistoricreborn.lib.citadel.entity.IEntityDataTagHolder;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import com.prehistoricreborn.platform.MultipartAnimal;
import com.prehistoricreborn.platform.PartEntityBase;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * The Indominus rex. Uses code adapted from Citadel (LGPL-3.0, see lib/citadel) for its synced body animations
 * (IAnimatedEntity / AnimationHandler), terrain leg IK (LegSolver) and its synced property tag (EntityDataTag).
 */
public class IndominusRex extends MultipartAnimal implements IAnimatedEntity, IEntityDataTagHolder {

    /** Renderer scale of the model (adult ~6.5 blocks tall to the spike tips, ~16 blocks long). */
    public static final float MODEL_SCALE = 1.2F;

    // ---------------------------------------------------------------- client hooks (set by PrehistoricRebornClient;
    // the defaults do nothing, so this common class never touches a client-only class)
    /** Colour (RGB) of whatever surrounds the animal - foliage, bark, stone - for the chromatophore camouflage. */
    public static ToIntFunction<IndominusRex> camoSampler = rex -> 0x59AE30;
    /** Starts the looping heartbeat for this animal; returns "is it still playing?". */
    public static Function<IndominusRex, BooleanSupplier> heartbeatStarter = rex -> () -> false;
    /**
     * Client: plays a footfall (client/FootstepFX: the near step, the ground's own sound under it, the far layer that
     * carries a big animal's steps a long way, the giants' tremor). Without the client hook: just the near step.
     */
    public static FootstepPlayer footstepPlayer = (rex, x, y, z, strength, sound, volume, pitch) ->
            rex.level().playLocalSound(x, y, z, sound, rex.getSoundSource(), volume, pitch, false);

    @FunctionalInterface
    public interface FootstepPlayer {
        void play(IndominusRex rex, double x, double y, double z, float strength, SoundEvent sound, float volume, float pitch);
    }
    public static final float BABY_SCALE = 0.3F;
    public static final int DEATH_TICKS = 60;

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_STATE = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_FLAGS = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_ALERT = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.FLOAT);
    //#if MC >= 12109
    //$$ // 1.21.9 dropped the compound tag data serializer: the tag is server-side data (saved), and the personality in it
    //$$ // (boldness, curiosity: body language, head tilts, Jade) goes to the client as two floats
    //$$ private CompoundTag entityDataTag = new CompoundTag();
    //$$ private static final EntityDataAccessor<Float> DATA_BOLDNESS = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.FLOAT);
    //$$ private static final EntityDataAccessor<Float> DATA_CURIOSITY = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.FLOAT);
    //#else
    private static final EntityDataAccessor<CompoundTag> DATA_PROPERTIES = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.COMPOUND_TAG);
    //#endif
    /** Leap phase for the animation (Locomotion.Phase#sync: 0 none, 1 crouch, 2 airborne, 3 landing, 4 a stride). */
    private static final EntityDataAccessor<Byte> DATA_LEAP = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.BYTE);
    /** The sex (isFemale) for the client: renderers, models and the Jade tooltip read it there (the field is server-side). */
    private static final EntityDataAccessor<Boolean> DATA_FEMALE = SynchedEntityData.defineId(IndominusRex.class, EntityDataSerializers.BOOLEAN);
    public static final String PROP_BOLDNESS = "Boldness";
    public static final String PROP_CURIOSITY = "Curiosity";
    private static final int FLAG_CHARGING = 1;
    private static final int FLAG_STALKING = 2;
    private static final int FLAG_CAMO = 4;
    /** Camouflaged and seen: the skin slowly comes back (the movie reveal) before it attacks. */
    private static final int FLAG_REVEAL = 8;
    /** Climbing a wall / tree trunk (Scorpios rex): drives the climbing pose on the client. */
    private static final int FLAG_CLIMB = 16;
    /** Holding prey up in its hand (Distortus rex): drives the holding pose on the client. */
    private static final int FLAG_HOLD = 32;
    /** Crouched low to fit under a low ceiling / through a doorway (Indoraptor indoors): the deep stalking crouch. */
    private static final int FLAG_LOW = 64;
    /** Playing dead (Indoraptor): collapsed, eyes shut, still - until it springs. */
    private static final int FLAG_FEIGN = 128;

    /** Blocks it can smash through when charging / hunting (data-driven, mobGriefing + config permitting). */
    public static final TagKey<Block> SMASHABLE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("prehistoricreborn", "indominus_smashable"));

    /*
     * Navigation speed modifiers on MOVEMENT_SPEED 0.32. Vanilla mobs move ~2.2 x (attribute x modifier)^2 blocks
     * per tick on flat ground, so these give (adult): stalk ~0.07, walk ~0.13, trot ~0.22, run ~0.33 (a little faster
     * than a sprinting player, 0.28) and charge ~0.42 blocks/tick. The animation picks its gait from the real speed.
     */
    public static final double SPEED_STALK = 0.56D;
    public static final double SPEED_WALK = 0.77D;
    public static final double SPEED_TROT = 1.0D;
    public static final double SPEED_RUN = 1.22D;
    public static final double SPEED_CHARGE = 1.38D;

    // ---------------------------------------------------------------- client
    @Nullable
    private IndominusAnimState animState;
    /** Citadel leg solver: feet 0.5 blocks behind centre, 0.66 to each side, up to 1 block of terrain drop (x model scale). */
    private final LegSolverBiped legSolver = new LegSolverBiped(-0.5F, 0.66F, 1.4F);

    // ---------------------------------------------------------------- Citadel animation channel (both sides)
    private Animation animation = IAnimatedEntity.NO_ANIMATION;
    private int animationTick;

    // ---------------------------------------------------------------- server
    private final DynamicGameEventListener<IndominusHearing> hearing;
    private boolean variantFromData;
    private float alertValue;
    private int actionLock;
    // hearing / alert
    @Nullable
    private Vec3 soundPos;
    private int alertTicks;
    private boolean investigate;
    private int snapCooldown;
    private int startleCooldown;
    private int snarlCooldown;
    private final long[] heardCells = new long[8];
    private final int[] heardCounts = new int[8];
    private final long[] heardTimes = new long[8];
    @Nullable
    private Vec3 lastHeardPos;
    private long lastHeardTime;
    private float lastHeardIntensity;
    /** Prey only ({@link com.prehistoricreborn.entity.sound.SoundResponse#PREY_FLEE}): running from a sound, then watching it. */
    private final com.prehistoricreborn.entity.sound.PreyFright.State preyFright = new com.prehistoricreborn.entity.sound.PreyFright.State();
    /** A blast (or other huge noise) it is rushing to: smaller sounds can't pull it away until it has been there. */
    @Nullable
    private Vec3 blastPos;
    private int blastUntil;
    private float blastIntensity;
    // hunting / searching
    @Nullable
    private Vec3 heardTargetPos;
    @Nullable
    private LivingEntity searchQuarry;
    private int searchTicks;
    private int searchPoints;
    @Nullable
    private Vec3 searchCenter;
    private float stamina = -1.0F;
    private boolean exhausted;
    private boolean usedStamina;
    private int victoryRoarTicks;
    @Nullable
    private Vec3 killSpot;
    private int killSpotTicks;
    private int lastStateClaim;
    // territory
    private UUID clan = UUID.randomUUID();
    private boolean bonded;
    // retreat & healing
    private boolean retreating;
    @Nullable
    private Vec3 retreatFrom;
    private boolean sheltered;
    // ambush at a hiding spot
    @Nullable
    private Player ambushQuarry;
    private final List<Vec3> ambushExits = new ArrayList<>();
    @Nullable
    private Vec3 ambushSpot;
    private int ambushMax;
    @Nullable
    private Vec3 ambushHidingSpot;
    private boolean ambushRequireWatch;
    private int ambushRepicks;
    private boolean ambushWaiting;
    private boolean ambushStrike;
    private boolean ambushRevealed;
    @Nullable
    private Vec3 glancePos;
    private int glanceTicks;
    /** Ticks spent swimming (feet off the bottom in deep water); drives IndominusLeaveWaterGoal. */
    private int swimTicks;
    /** Ticks spent standing about in water over its knees with nothing to do (the shallows of a river, a pond): it
     *  heads for the bank too (IndominusLeaveWaterGoal) - it used to stand there for good. */
    private int wadeIdleTicks;
    @Nullable
    private LivingEntity ignoredTarget;
    private int ignoreUntil;
    // needs & social
    private int hunger;
    private int thirst;
    private int mealsSinceBreeding;
    private int huntCooldown;
    private int threatCooldown;
    private int reactionCooldown;
    @Nullable
    private Entity submitTo;
    private int submitTicks;
    private boolean submitRetreat;
    @Nullable
    private BlockPos nestPos;
    // combat
    @Nullable
    private IndominusAction pendingAttack;
    @Nullable
    private LivingEntity pendingTarget;
    private boolean personalityReady;
    /** Listening on the hearing bus (IndominusSoundBus) - joined once, when it is alive in a server level. */
    private boolean hearingTracked;
    private boolean statsApplied;
    private int wetTicks;

    // ---------------------------------------------------------------- multipart hitboxes (like the Ender Dragon)
    /** Adult offsets in blocks (forward of the hitbox centre, up from the feet) measured from the model's rest pose. */
    private final IndominusPart head = new IndominusPart(this, "head", 6.0F, 4.3F, 2.2F, 1.9F, 1.25F);
    private final IndominusPart neck = new IndominusPart(this, "neck", 3.6F, 3.4F, 2.0F, 2.1F, 1.0F);
    private final IndominusPart tailBase = new IndominusPart(this, "tail_base", -2.9F, 2.7F, 1.9F, 1.7F, 0.75F);
    private final IndominusPart tailMid = new IndominusPart(this, "tail_mid", -5.2F, 2.4F, 1.4F, 1.3F, 0.75F);
    private final IndominusPart tailTip = new IndominusPart(this, "tail_tip", -7.4F, 2.3F, 1.0F, 1.0F, 0.75F);
    private final IndominusPart[] parts = {this.head, this.neck, this.tailBase, this.tailMid, this.tailTip};
    private float lastGoodYaw = Float.NaN;
    /** Turns undone because the head would swing into a wall (a wedge in a corner / against a house). */
    private int headBlockedTicks;
    private int camoSince;
    /** Client: the looping heartbeat sound (null = not playing) and when the health last went up. */
    @Nullable
    private BooleanSupplier heartbeatPlaying;
    private float lastClientHealth = -1.0F;
    private int lastHealTick = -10000;
    /** Server: game time of its last voice sound (a call, grunt, roar...) - VoiceGate's herd rule reads it. */
    private long lastVoiceTime = -100000L;
    /** Set while {@link #playAction(IndominusAction, boolean)} runs an urgent call. */
    private boolean urgentAction;
    /** Backing up a step to free its head (it can't turn and it can't go forward). */
    private int backUpTicks;

    // ---------------------------------------------------------------- touch (it FEELS what brushes against it)
    @Nullable
    private LivingEntity felt;
    private int feltTicks;
    /** Badly hurt but trapped: fights whatever corners it instead of running. */
    private boolean cornered;
    private int retreatHits;
    /** Whatever drove it into retreat: once healed it goes back for it (and picks it out 4x faster). */
    @Nullable
    private LivingEntity grudge;
    private int grudgeUntil;
    private boolean retreatRelocate;

    public IndominusRex(EntityType<? extends IndominusRex> type, Level level) {
        super(type, level);
        // reserve consecutive entity ids for the parts (same scheme as EnderDragon)
        this.setId(PartEntityBase.reserveIds(level, this.parts.length + 1) + 1);
        this.xpReward = 120;
        this.setPathfindingMalus(PathType.LEAVES, 0.0F);   // pushes through foliage (leaves are broken in aiStep)
        this.hearing = new DynamicGameEventListener<>(new IndominusHearing(this));
        this.moveControl = new IndominusMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return
                //#if MC >= 12005
                Mob.createMobAttributes()
                //#else
                //$$ com.prehistoricreborn.platform.version.LegacyAttributes.addAll(Mob.createMobAttributes())
                //#endif
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, SAFE_FALL);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimFloatGoal(this));        // (vanilla's float, except while a real swimmer floats itself)
        this.goalSelector.addGoal(2, new IndominusLeaveWaterGoal(this));
        this.goalSelector.addGoal(0, new IndominusRetreatGoal(this));
        this.goalSelector.addGoal(1, new IndominusActionLockGoal(this));
        this.goalSelector.addGoal(2, new IndominusSleepGoal(this));
        this.goalSelector.addGoal(3, new IndominusHuntGoal(this));
        this.goalSelector.addGoal(4, new IndominusSubmitGoal(this));
        this.goalSelector.addGoal(4, new IndominusAmbushGoal(this));
        this.goalSelector.addGoal(5, new IndominusAlertGoal(this));
        this.goalSelector.addGoal(6, new BreedGoal(this, SPEED_WALK));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, SPEED_TROT));
        this.goalSelector.addGoal(7, new IndominusTendNestGoal(this));
        this.goalSelector.addGoal(7, new IndominusEatGoal(this));
        this.goalSelector.addGoal(8, new IndominusDrinkGoal(this));
        this.goalSelector.addGoal(8, new IndominusSocialGoal(this));
        this.goalSelector.addGoal(9, new IndominusRestGoal(this));
        this.goalSelector.addGoal(10, new IndominusStrollGoal(this));
        this.goalSelector.addGoal(11, new IndominusIdleActionGoal(this));
        // (no LookAtPlayerGoal: it must not "know" where an unseen player is - it only looks where it heard or saw something)
        this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));

        // EYESIGHT IS THE ONLY WAY TO GET A TARGET: no vanilla nearest-target / hurt-by-target goals, no proximity sense,
        // no targeting by sound. Being hurt or heard only makes it turn round and investigate.
        this.targetSelector.addGoal(1, new IndominusSpotGoal(this));
    }

    // =========================================================================== eyesight

    /** Sight range in good light for a normally visible, non-sneaking creature. */
    /** How far it sees in full daylight (less in the dark, sneaking, invisible). */
    public static final double VISION_RANGE = 72.0D;
    /** The farthest any animal's {@link #sightRange} can reach (a Mutadon on the wing, a light seen by the Distortus). */
    protected static final double MAX_SIGHT = VISION_RANGE * 1.3D;
    /** While hunting it watches its quarry harder (x1.5), up to this far. */
    public static final double HUNTING_VISION_MAX = 96.0D;
    /** A 16-block animal walks down a 5-block bank without hurting itself (vanilla mobs: 3). */
    public static final double SAFE_FALL = 6.0D;
    /** Path-finding range (navigation can plan routes this long). */
    public static final double FOLLOW_RANGE = 64.0D;
    /** Half-angle of its view cone (centred on the head) while calm / while hunting. */
    public static final float VIEW_HALF_ANGLE = 65.0F;
    public static final float VIEW_HALF_ANGLE_HUNTING = 100.0F;

    private boolean targetVisible;

    /** Can this creature be hunted right now (players: config / game mode; villagers; prey when hungry)? */
    /**
     * Would it go for this creature once it SEES it? An apex predator: EVERYTHING it can reach - players, villagers,
     * animals (hungry or not), monsters, golems, other mods' mobs, bosses on the ground - except:
     * <ul>
     *   <li>its family: its bonded mate, its own young and its clanmates (strangers of its kind are rivals)</li>
     *   <li>creative / spectator players</li>
     *   <li>what it could never catch: flying creatures (bees, parrots, bats, phantoms, ghasts, vexes, allays, the
     *       dragon, the wither), fish and other swimmers in the water, anything perched far above its jaws</li>
     * </ul>
     * Badly hurt (below 40%) it only goes for food it needs to heal: it retreats, heals, then comes back.
     */
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.retreating) return false;
        if (e instanceof IndominusRex other) {
            // a lab-made killer: every dinosaur that isn't its own pack / family, whatever its size or its own hunger
            if (this.killsOnSight() && !this.isBaby() && !this.isAlly(other) && !(other.isBaby() && this.isSameSpecies(other))) return true;
            // territory: strangers fight to the death; a small dinosaur is a meal when it wants food; and whatever
            // dinosaur goes for it gets a fight back
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.foughtBy(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.4F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;    // (armor stands are not prey)
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;                                      // a meal it needs: even when hurt
        // anything else: a lab-made killer picks the fight; a natural predator only fights back
        return strongEnough && (this.killsOnSight() || this.provokedBy(e));
    }

    /**
     * A lab-made killer (Indominus rex, Indoraptor, Scorpios rex, Distortus rex, Mutadon, V-Rex): it attacks everything
     * it sees - players, villagers, animals, monsters, every other dinosaur - hungry or not, sparing only its own pack
     * and family. Natural predators (T. rex, Dilophosaurus, Velociraptor) and the Oviraptor override this: they hunt
     * for food and fight back.
     */
    public boolean killsOnSight() {
        return true;
    }

    /**
     * Did this creature attack it recently (or is it the one that drove it off to heal)? Or is it a monster close by /
     * coming for it, its family or its owner, that it is big enough to take on (the food chain: FoodChain#menaces)?
     */
    protected boolean provokedBy(LivingEntity e) {
        return e == this.getLastHurtByMob() && this.tickCount - this.getLastHurtByMobTimestamp() < 600 || e == this.getGrudge()
                || com.prehistoricreborn.entity.ecology.FoodChain.menaces(this, e);
    }

    /** Could it ever get its jaws / feet / tail on this creature? (not if it flies, swims or perches out of reach) */
    public boolean canReach(LivingEntity e) {
        if (e instanceof FlyingAnimal || e instanceof FlyingMob || e instanceof AmbientCreature || e instanceof Vex
                || e instanceof Allay || e instanceof EnderDragon || e instanceof WitherBoss) {
            return false;
        }
        if (e instanceof WaterAnimal && e.isInWater()) return false;          // fish, squid, dolphins
        if (e.isUnderWater() && !this.isInWater() && e.getY() < this.getY() - 2.0D) return false;   // deep under water
        return e.onGround() || e.getY() <= this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE;      // not perched high up
    }

    /** Where its eyes actually are: the head is ~4.5 blocks ahead of the hitbox centre on this long animal. */
    public Vec3 eyePoint() {
        return this.headCenter();
    }

    /** Is the entity inside the view cone around the direction its head points? */
    public boolean inViewCone(Entity e, float halfAngle) {
        Vec3 eye = this.eyePoint();
        double dx = e.getX() - eye.x;
        double dz = e.getZ() - eye.z;
        if (dx * dx + dz * dz < 1.0D) return true;                    // right at its snout
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        return Math.abs(Mth.wrapDegrees(angle - this.yHeadRot)) <= halfAngle;
    }

    /**
     * The part of {@code box} its eyes can take in at all: the bounds of its view cone ({@link #VIEW_HALF_ANGLE} round
     * where its head points, out to {@link #MAX_SIGHT}, and the snout zone of {@link #inViewCone}), cut out of the box.
     * Anything it could see in the box is in here (an eyesight scan with it finds the same creatures it would with the
     * whole box - those left out are behind or beside it, which it can't see), and it is about half the box.
     */
    public AABB viewConeBounds(AABB box) {
        Vec3 eye = this.eyePoint();
        double r = MAX_SIGHT + 1.0D;
        double half = VIEW_HALF_ANGLE + 2.0D;                         // (Mth.atan2 is approximate: a little slack)
        double centre = this.yHeadRot + 90.0D;                        // the heading, as inViewCone's atan2 angle
        double minX = -1.0D, maxX = 1.0D, minZ = -1.0D, maxZ = 1.0D;  // the snout zone
        for (int i = -1; i <= 5; i++) {
            // the cone's two edges, and each axis direction inside the cone (the arc's extremes)
            double a = i == -1 ? centre - half : i == 0 ? centre + half : 90.0D * (i - 1);
            if (i > 0 && Math.abs(Mth.wrapDegrees(a - centre)) > half) continue;
            double dx = r * Math.cos(Math.toRadians(a)), dz = r * Math.sin(Math.toRadians(a));
            minX = Math.min(minX, dx);
            maxX = Math.max(maxX, dx);
            minZ = Math.min(minZ, dz);
            maxZ = Math.max(maxZ, dz);
        }
        double x0 = Math.max(box.minX, eye.x + minX), x1 = Math.min(box.maxX, eye.x + maxX);
        double z0 = Math.max(box.minZ, eye.z + minZ), z1 = Math.min(box.maxZ, eye.z + maxZ);
        if (x0 > x1 || z0 > z1) return box;
        return new AABB(x0, box.minY, z0, x1, box.maxY, z1);
    }

    /** Clear line of sight from its eyes to the entity's eyes or chest (blocks and foliage hide you). */
    public boolean clearSight(Entity e) {
        Vec3 eye = this.eyePoint();
        return this.rayClear(eye, e.getEyePosition()) || this.rayClear(eye, e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D));
    }

    private boolean rayClear(Vec3 from, Vec3 to) {
        return this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType()
                == HitResult.Type.MISS;
    }

    /** How far it can see this entity: shrinks in the dark, for sneaking players and for invisibility. */
    public double sightRange(LivingEntity e) {
        double vis = e.getVisibilityPercent(this);                     // sneaking 0.8, invisibility, mob heads...
        // pit-viper genes: it sees body heat. An invisibility potion hides you from eyes, not from infrared,
        // and the dark hides a warm body much less than it would from normal eyes
        if (e.isInvisible()) vis = Math.max(vis, 0.6D);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double range = VISION_RANGE * vis * (0.55D + 0.45D * light / 15.0D);
        if (e.isShiftKeyDown() || e.isSteppingCarefully()) range *= 0.6D;
        return range;
    }

    /** Does it SEE the entity right now, with its eyes? (wider cone while hunting: it is watching its quarry) */
    public boolean canSee(LivingEntity e, boolean hunting) {
        return this.seenSightRange(e, hunting) > 0.0D;
    }

    /**
     * Its sight range for this entity if it SEES it right now, else 0. The cheap tests go first (as far as any eyes in
     * the mod reach, the view cone), then the light level, and the ray casts only for what is left.
     */
    private double seenSightRange(LivingEntity e, boolean hunting) {
        if (!e.isAlive() || e.isSpectator()) return 0.0D;
        double d2 = this.eyePoint().distanceToSqr(e.getEyePosition());
        double most = hunting ? Math.min(HUNTING_VISION_MAX, MAX_SIGHT * 1.5D) : MAX_SIGHT;
        if (d2 > most * most || !this.inViewCone(e, hunting ? VIEW_HALF_ANGLE_HUNTING : VIEW_HALF_ANGLE)) return 0.0D;
        double sight = this.sightRange(e);
        double range = hunting ? Math.min(HUNTING_VISION_MAX, sight * 1.5D) : sight;
        if (d2 > range * range || !this.clearSight(e)) return 0.0D;
        return Math.max(sight, 1.0E-3D);
    }

    /**
     * Detection-meter gain for one look (every other tick) at a creature it can see; 0 if it can't.
     * Close / moving / sprinting = fast; far / still / sneaking = slow. Near its nest it is extra vigilant.
     */
    public float visionGain(LivingEntity e) {
        double sight = this.seenSightRange(e, false);
        if (sight <= 0.0D) return 0.0F;
        float s = this.sizeScale() / MODEL_SCALE;
        double dist = Math.sqrt(this.eyePoint().distanceToSqr(e.getEyePosition()));
        if (dist < 5.0D * s) return 1.0F;                              // point blank in front of its face
        double t = Mth.clamp(dist / Math.max(1.0D, sight), 0.0D, 1.0D);
        double speed = Math.sqrt(Mth.square(e.getX() - e.xo) + Mth.square(e.getZ() - e.zo));
        double move = speed > 0.2D ? 1.6D : speed > 0.03D ? 1.0D : 0.45D;
        double sneak = e.isShiftKeyDown() || e.isSteppingCarefully() ? 0.5D : 1.0D;
        double nest = this.nestPos != null && e.distanceToSqr(Vec3.atCenterOf(this.nestPos)) < 12.0D * 12.0D ? 3.0D : 1.0D;
        double alert = this.getBehaviourState() == IndominusState.ALERT ? 1.5D : 1.0D;
        return (float) ((0.16D * (1.0D - t) * (1.0D - t) + 0.012D) * move * sneak * nest * alert);
    }

    /** Hunt goal: whether the quarry is currently in sight (sounds can only distract it when it is not). */
    /** Hunt goal: does it have its quarry in its eyes (or under its feet) right now? */
    public boolean isTargetVisible() {
        return this.targetVisible;
    }

    /** Does a pack-mate fighting the same enemy see it right now? (T. rex teamwork; the Indominus hunts alone) */
    public boolean packSees(LivingEntity target) {
        return false;
    }

    /** Can it smell where this quarry is without seeing or hearing it? (the V-Rex tracks by scent) */
    public boolean smells(LivingEntity target) {
        return false;
    }

    public void setTargetVisible(boolean visible) {
        this.targetVisible = visible;
    }

    /** Spot goal: half-noticed movement - look over there and go and check, without knowing what it was. */
    public void onGlimpse(Vec3 pos) {
        if (this.getTarget() != null || this.isDeadOrDying() || this.isAmbushing() || this.retreating) return;
        ModLog.debugThrottled(this, "glimpse", 40, "{} glimpsed movement at {}", ModLog.who(this), ModLog.pos(pos));
        IndominusState state = this.getBehaviourState();
        if (state == IndominusState.SLEEP || state == IndominusState.SUBMIT) return;
        this.alertTo(pos, 0.7F, 120);
    }

    /** Become alert to a position and go to investigate it. */
    private void alertTo(Vec3 pos, float level, int ticks) {
        ModLog.debug("{} ALERT -> investigating {} (alert {}, {} ticks)", ModLog.who(this), ModLog.pos(pos), ModLog.num(level, 2), ticks);
        boolean wasAlert = this.getBehaviourState() == IndominusState.ALERT;
        this.soundPos = this.standablePos(pos);
        // only the hunters walk over to look: prey and the big plant-eaters freeze, turn and listen (SoundResponse)
        this.investigate = this.soundResponse().investigates();
        this.alertTicks = Math.max(this.alertTicks, ticks);
        this.setAlertLevel(Math.max(this.getAlertLevel(), level));
        if (!wasAlert) {
            this.setBehaviourState(IndominusState.ALERT);
            this.playAction(IndominusAction.ALERT_SNAP);
            this.snapCooldown = 25;
        } else if (this.snapCooldown <= 0) {
            this.playAction(IndominusAction.ALERT_SNAP);
            this.snapCooldown = 25;
        }
    }

    /** A sound inside a block (an arrow in a wall, a snowball on the ground) -> the open spot it can walk to. */
    public Vec3 standablePos(Vec3 pos) {
        BlockPos p = BlockPos.containing(pos);
        for (int i = 0; i < 4 && !this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty(); i++) {
            p = p.above();
        }
        return new Vec3(pos.x, p.getY(), pos.z);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        // the target itself is never sent to clients: vanilla's synced "aggressive" flag tells renderers it has one
        if (!this.level().isClientSide()) this.setAggressive(target != null);
        if (old != target && !this.level().isClientSide()) {
            if (target != null) {
                ModLog.info("{} TARGET -> {}", ModLog.who(this), ModLog.who(target));
            } else {
                ModLog.info("{} target cleared (was {})", ModLog.who(this), ModLog.who(old));
            }
        }
    }

    /** Stop treating this entity as attackable for a while (lost it / can't reach it). */
    public void ignoreTarget(LivingEntity entity, int ticks) {
        ModLog.debug("{} ignores {} for {} ticks", ModLog.who(this), ModLog.who(entity), ticks);
        this.ignoredTarget = entity;
        this.ignoreUntil = this.tickCount + ticks;
    }

    // =========================================================================== genetics (ported from the original)

    /** Inherited size / damage / health / speed, genetic code and DNA quality (null until spawned or loaded). */
    @Nullable
    private com.prehistoricreborn.genetics.DinosaurGenes genes;
    @Nullable
    public com.prehistoricreborn.genetics.DinosaurGenes getGenes() {
        return this.genes;
    }

    public void setGenes(com.prehistoricreborn.genetics.DinosaurGenes genes) {
        this.genes = genes;
        genes.apply(this);
    }



    // ---- sexes (see genetics.Reproduction): T. rex, V-Rex and Oviraptor keep their own sex (and coats); the others here
    private boolean female;
    private boolean sexSet;
    /** Days left before an asexual animal can lay alone again. */
    private int daysToLayAlone = 5;

    public com.prehistoricreborn.genetics.Reproduction reproduction() {
        return com.prehistoricreborn.genetics.Reproduction.of(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()));
    }

    /** Species that store their sex themselves (with a sex-specific coat or size) override this, isFemale and setSexFromGenes. */
    public boolean ownSexSystem() {
        return false;
    }

    public boolean isFemale() {
        return this.level().isClientSide() ? this.entityData.get(DATA_FEMALE) : this.female;
    }

    /** Sets the sex (the incubator's choice, a random one at birth, or a sex change). Asexual animals have none. */
    public void setSexFromGenes(boolean male) {
        this.female = !male;
        this.sexSet = true;
        this.entityData.set(DATA_FEMALE, this.female);
    }

    /** Could these two breed as a pair? Opposite sexes of the same species; never for asexual animals. */
    public boolean oppositeSex(IndominusRex other) {
        return this.reproduction().hasSexes() && this.isSameSpecies(other) && this.isFemale() != other.isFemale();
    }

    /** Once a Minecraft day (spread over the animals): sex changes and egg-laying alone. */
    private void dailyReproduction(ServerLevel level) {
        if ((this.tickCount + this.getId() * 97L) % 24000L != 0L || this.isBaby() || !this.isAlive()) return;
        com.prehistoricreborn.genetics.Reproduction r = this.reproduction();
        if (r == com.prehistoricreborn.genetics.Reproduction.SEX_CHANGING && !this.ownSexSystem()) {
            List<IndominusRex> group = level.getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(64.0D),
                    o -> o != this && o.isAlive() && !o.isBaby() && o.isSameSpecies(this));
            boolean otherSexNear = group.stream().anyMatch(o -> o.isFemale() != this.isFemale());
            if (!group.isEmpty() && !otherSexNear && this.random.nextInt(3) == 0) {
                this.setSexFromGenes(this.isFemale());                      // female -> male, male -> female
                ModLog.info("{} CHANGED SEX: now {}", ModLog.who(this), this.isFemale() ? "female" : "male");
            }
        } else if (r == com.prehistoricreborn.genetics.Reproduction.ASEXUAL && this.naturalBreeding()) {
            if (this.daysToLayAlone > 0) {
                this.daysToLayAlone--;
                return;
            }
            if (this.random.nextInt(7) != 0) return;
            int kin = level.getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(64.0D), o -> o.isSameSpecies(this)).size();
            if (kin >= 4) return;
            this.reproduceAlone(level);
            this.daysToLayAlone = 5;
        }
    }

    /** An asexual animal lays an egg on its own; the hatchling clones its genes (with the usual chance of mutation). */
    protected void reproduceAlone(ServerLevel level) {
        BlockPos nest = this.findNestSpot(level);
        if (nest == null) return;
        level.setBlock(nest, this.eggFor(this, level.getRandom()), 3);
        if (this.genes != null) com.prehistoricreborn.genetics.NestGenes.get(level).put(nest, this.genes, this.genes);
        SoundEvent lay = VanillaSounds.get(VanillaSounds.TURTLE_LAY_EGG);
        if (lay != null) level.playSound(null, nest, lay, this.getSoundSource(), 1.0F, 0.7F);
        this.nestPos = nest;
        ModLog.info("{} LAID AN EGG ALONE at {} (asexual)", ModLog.who(this), nest.toShortString());
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target == this.ignoredTarget) {
            if (this.tickCount < this.ignoreUntil) return false;
            this.ignoredTarget = null;
        }
        // the food chain: creepers, the warden, bosses, an owner's pets, villagers for a tamed animal... (FoodChain#mayTarget)
        if (!com.prehistoricreborn.entity.ecology.FoodChain.mayTarget(this, target)) return false;
        return super.canAttack(target);
    }

    public void setHuntCooldown(int ticks) {
        this.huntCooldown = Math.max(this.huntCooldown, ticks);
    }

    public boolean canHunt() {
        return !this.isBaby() && this.huntCooldown <= 0 && this.getBehaviourState() != IndominusState.SLEEP
                && this.getBehaviourState() != IndominusState.SUBMIT;
    }

    public boolean canHuntPlayer(LivingEntity entity) {
        return this.canHunt() && this.attackPlayersConfig();
    }

    /**
     * Food: vanilla animals and this mod's smaller dinosaurs - hunted only when it is hungry OR hurt and needs to
     * heal (eating heals it). Other mods' creatures and villagers are never food.
     */
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !HearingRules.isFoodAnimal(entity)) return false;
        // of this mod's animals, only a small dinosaur well under its own size is food (a Dilophosaurus will take an
        // Oviraptor; the big predators take both) - the quarry decides (isQuarryFor: a herbivore's calves, a lone or
        // weak adult when the predator is starving...)
        if (entity instanceof IndominusRex r && !r.isQuarryFor(this)) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;          // a minute after its last meal it hunts again
        // it can't catch what flies (bees, parrots...) or anything perched far above its jaws
        if (entity instanceof FlyingAnimal) return false;
        if (!entity.onGround() && entity.getY() > this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE) return false;
        if (entity instanceof IndominusRex) return true;                     // (its size was judged by isQuarryFor)
        // its size class (the food chain's prey tags: a raptor takes a sheep, a Carnotaurus a horse; FoodChain#preyFits)
        return com.prehistoricreborn.entity.ecology.FoodChain.preyFits(this, entity);
    }

    // config, per species (the T. rex has its own section)
    protected boolean attackPlayersConfig() {
        return IndominusConfig.attackPlayers();
    }

    protected boolean attackVillagersConfig() {
        return IndominusConfig.attackVillagers();
    }

    protected boolean naturalBreeding() {
        return IndominusConfig.naturalBreeding();
    }

    protected double maxHealthConfig() {
        return IndominusConfig.maxHealth();
    }

    protected double attackDamageConfig() {
        return IndominusConfig.attackDamage();
    }

    protected double armorConfig() {
        return IndominusConfig.armor();
    }

    /** Below 60 % health: it goes hunting so it can eat and heal. */
    public boolean needsHealing() {
        return this.getHealth() < this.getMaxHealth() * 0.6F;
    }

    // =========================================================================== synced data

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, IndominusVariant.CLASSIC_WHITE.getId());
        builder.define(DATA_STATE, (byte) IndominusState.IDLE.ordinal());
        builder.define(DATA_FLAGS, (byte) 0);
        builder.define(DATA_ALERT, 0.0F);
        //#if MC >= 12109
        //$$ builder.define(DATA_BOLDNESS, 0.5F);
        //$$ builder.define(DATA_CURIOSITY, 0.5F);
        //#else
        builder.define(DATA_PROPERTIES, new CompoundTag());
        //#endif
        builder.define(DATA_LEAP, (byte) 0);
        builder.define(DATA_FEMALE, false);
    }

    public IndominusVariant getVariant() {
        return IndominusVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    /** Raw synced variant id (each species reads it with its own variant enum). */
    public int getVariantId() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariantId(int id) {
        this.entityData.set(DATA_VARIANT, id);
    }

    /** The variant was decided by its parents / saved data - don't re-roll it for the biome on spawn. */
    protected void markVariantDecided() {
        this.variantFromData = true;
    }

    /** Variant for an animal appearing in this biome (natural spawn / spawn egg). */
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariant(IndominusVariant.forBiome(biome, this.random));
    }

    public void setVariant(IndominusVariant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    public IndominusState getBehaviourState() {
        return IndominusState.byId(this.entityData.get(DATA_STATE));
    }

    public void setBehaviourState(IndominusState state) {
        if (state != this.getBehaviourState()) {
            if (!this.level().isClientSide() && ModLog.tracing()) ModLog.debug("{} state {} -> {}", ModLog.who(this), this.getBehaviourState(), state);
            this.entityData.set(DATA_STATE, (byte) state.ordinal());
        }
        // whoever sets a state owns it this tick (the watchdog below only clears states no goal has claimed lately)
        this.lastStateClaim = this.tickCount;
    }

    private boolean getFlag(int flag) {
        return (this.entityData.get(DATA_FLAGS) & flag) != 0;
    }

    private void setFlag(int flag, boolean on) {
        byte b = this.entityData.get(DATA_FLAGS);
        byte n = (byte) (on ? b | flag : b & ~flag);
        if (n != b) this.entityData.set(DATA_FLAGS, n);
    }

    public boolean isCharging() {
        return this.getFlag(FLAG_CHARGING);
    }

    public void setCharging(boolean charging) {
        this.setFlag(FLAG_CHARGING, charging);
    }

    public boolean isStalking() {
        return this.getFlag(FLAG_STALKING);
    }

    public void setStalking(boolean stalking) {
        this.setFlag(FLAG_STALKING, stalking);
    }

    /** Movie-style active camouflage while lying in ambush (client fades the skin toward the surroundings). */
    public boolean isCamouflaged() {
        return this.getFlag(FLAG_CAMO);
    }

    public void setCamouflaged(boolean camo) {
        if (camo != this.getFlag(FLAG_CAMO) && !this.level().isClientSide()) {
            ModLog.info("{} camouflage {}", ModLog.who(this), camo ? "ON (skin takes on its surroundings)" : "OFF");
            if (camo) this.camoSince = this.tickCount;
        }
        this.setFlag(FLAG_CAMO, camo);
    }

    /** Server: has the camouflage had time to spread over the whole body (~4 s)? */
    public boolean isFullyCamouflaged() {
        return this.isCamouflaged() && this.tickCount - this.camoSince > 80;
    }

    /** Climbing a wall or a tree trunk right now (only the Scorpios rex climbs). */
    public boolean isWallClimbing() {
        return this.getFlag(FLAG_CLIMB);
    }

    protected void setWallClimbing(boolean climbing) {
        this.setFlag(FLAG_CLIMB, climbing);
    }

    /** Holding something in its hand right now (only the Distortus rex grabs). */
    public boolean isHoldingPrey() {
        return this.getFlag(FLAG_HOLD);
    }

    protected void setHoldingPrey(boolean holding) {
        this.setFlag(FLAG_HOLD, holding);
    }

    /** Crouched low under a low ceiling / in a doorway (Indoraptor indoors): drives the deep stalking crouch. */
    public boolean isCrouchedLow() {
        return this.getFlag(FLAG_LOW);
    }

    protected void setCrouchedLow(boolean low) {
        this.setFlag(FLAG_LOW, low);
    }

    /** In the air on its wings (only the Mutadon flies). */
    public boolean isFlying() {
        return false;
    }

    /** Flying with the wings held still. */
    public boolean isGliding() {
        return false;
    }

    /** Diving at its prey from the air, wings swept back, claws forward. */
    public boolean isDiving() {
        return false;
    }

    /** The neck frill fanned out (only the Dilophosaurus has one). */
    public boolean isFrillFlared() {
        return false;
    }

    /** Playing dead right now (only the Indoraptor fakes it): collapsed and still, eyes shut. */
    public boolean isFeigning() {
        return this.getFlag(FLAG_FEIGN);
    }

    protected void setFeigning(boolean feigning) {
        this.setFlag(FLAG_FEIGN, feigning);
    }

    /** Stalks in a deep, low crouch with its long arms held out (Indoraptor) - the model's low stalking pose. */
    public boolean stalksLow() {
        return false;
    }

    /** Follows its quarry into buildings through the doors (Indoraptor): never "holed up" while it has a path. */
    public boolean entersBuildings() {
        return false;
    }

    /** Working its way in (Indoraptor: a door it is opening, the button of an iron door): not "holed up". */
    public boolean busyGettingIn() {
        return false;
    }

    /** Walks on its big forelimbs too (the Distortus rex's ape-like lumber): the model's arms walk with the legs. */
    /** Fans its feathered arms out while the frill flag is up (the Oviraptor's threat display). */
    public boolean fansArms() {
        return false;
    }

    /** Size of the head crest in the model (1 = as modelled; the female Oviraptor's is smaller). */
    public float crestScale() {
        return 1.0F;
    }

    /** 0..1: peering at something with the head cocked to one side, bird-like (small pets: see pet.SmallPetDinosaur). */
    public float peeringAt() {
        return 0.0F;
    }

    public boolean knuckleWalks() {
        return false;
    }

    /** Holds what it grabs in its jaws (the V-Rex's crushing, shaking bite) rather than in a hand (the D-Rex). */
    public boolean holdsInJaws() {
        return false;
    }

    /** What it smashes through while charging / hunting (the Distortus breaks far more). */
    protected TagKey<Block> smashableTag() {
        return SMASHABLE;
    }

    /** Being seen while camouflaged: the camouflage fades out slowly (client) before the attack. */
    public boolean isRevealing() {
        return this.getFlag(FLAG_REVEAL);
    }

    public void setRevealing(boolean revealing) {
        this.setFlag(FLAG_REVEAL, revealing);
    }

    /** Server: precise value. Client: last synced value (synced in 0.02 steps to keep network traffic low). */
    public float getAlertLevel() {
        return this.level().isClientSide() ? this.entityData.get(DATA_ALERT) : this.alertValue;
    }

    public void setAlertLevel(float level) {
        this.alertValue = Mth.clamp(level, 0.0F, 1.0F);
        float synced = this.entityData.get(DATA_ALERT);
        if (Math.abs(this.alertValue - synced) >= 0.02F || this.alertValue == 0.0F && synced != 0.0F
                || this.alertValue == 1.0F && synced != 1.0F) {
            this.entityData.set(DATA_ALERT, this.alertValue);
        }
    }

    public boolean isSleeping() {
        return this.getBehaviourState() == IndominusState.SLEEP;
    }

    /** Model scale applied by the renderer (adult / hatchling). */
    public float modelScale() {
        return MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** World-size factor: model scale x the generic SCALE attribute (which the vanilla renderer already applies). */
    public float sizeScale() {
        return this.modelScale() * this.getScale();
    }

    /** Hatchlings get a hitbox matching their much smaller model (vanilla babies are half size). */
    //#if MC >= 12005
    @Override
    //#endif
    public float getAgeScale() {
        return this.isBaby() ? BABY_SCALE : 1.0F;
    }

    //#if MC < 12005
    //$$ // ---- Minecraft before 1.20.5: what vanilla later does for every LivingEntity (the SCALE / STEP_HEIGHT /
    //$$ // SAFE_FALL_DISTANCE / FALL_DAMAGE_MULTIPLIER attributes, EntityType.Builder#eyeHeight, getDefaultDimensions)
    //$$ /** The SCALE attribute (1.20.5+: LivingEntity#getScale); the age part is getAgeScale(). */
    //$$ @Override
    //$$ public float getScale() {
    //$$     return (float) com.prehistoricreborn.platform.version.LegacyAttributes.value(this, com.prehistoricreborn.platform.version.LegacyAttributes.SCALE);
    //$$ }
    //$$
    //$$ /** The hitbox before the SCALE attribute: the type's size at this age (1.20.5+: LivingEntity#getDefaultDimensions). */
    //$$ public net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
    //$$     return this.getType().getDimensions().scale(this.getAgeScale());
    //$$ }
    //$$
    //$$ @Override
    //$$ public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
    //$$     return this.getDefaultDimensions(pose).scale(this.getScale());
    //$$ }
    //$$
    //$$ /** The eye height ModEntities gives the type (EntityType.Builder#eyeHeight from 1.20.5), scaled with the hitbox. */
    //$$ @Override
    //$$ protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
    //$$     float eye = com.prehistoricreborn.platform.version.EntityTypeBuilder.eyeHeight(this.getType());
    //$$     float h = this.getType().getDimensions().height;
    //$$     return eye >= 0.0F && h > 0.0F ? eye * dimensions.height / h : dimensions.height * 0.85F;
    //$$ }
    //$$
    //$$ @Override
    //$$ public float maxUpStep() {
    //$$     return (float) com.prehistoricreborn.platform.version.LegacyAttributes.value(this, com.prehistoricreborn.platform.version.LegacyAttributes.STEP_HEIGHT);
    //$$ }
    //$$
    //$$ /** 1.20.5+: every living entity jumps by its JUMP_STRENGTH attribute (the agile ones have more). */
    //$$ @Override
    //$$ protected float getJumpPower() {
    //$$     net.minecraft.world.entity.ai.attributes.AttributeInstance jump = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
    //$$     return jump != null ? (float) jump.getValue() * this.getBlockJumpFactor() : super.getJumpPower();
    //$$ }
    //$$
    //$$ @Override
    //$$ protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
    //$$     net.minecraft.world.effect.MobEffectInstance jump = this.getEffect(net.minecraft.world.effect.MobEffects.JUMP);
    //$$     float safe = (float) com.prehistoricreborn.platform.version.LegacyAttributes.value(this, com.prehistoricreborn.platform.version.LegacyAttributes.SAFE_FALL_DISTANCE)
    //$$             + (jump == null ? 0.0F : jump.getAmplifier() + 1.0F);
    //$$     float mult = (float) com.prehistoricreborn.platform.version.LegacyAttributes.value(this, com.prehistoricreborn.platform.version.LegacyAttributes.FALL_DAMAGE_MULTIPLIER);
    //$$     return net.minecraft.util.Mth.ceil((fallDistance - safe) * damageMultiplier * mult);
    //$$ }
    //#endif

    // =========================================================================== animation / actions

    /** Client-side animation state (null on the server). */
    @Nullable
    public IndominusAnimState getAnimState() {
        if (this.animState == null && this.level().isClientSide()) {
            this.animState = new IndominusAnimState(this);
        }
        return this.animState;
    }

    /**
     * As {@link #playAction(IndominusAction)}; urgent = a call that must not be rationed by the {@link VoiceGate}
     * (an answer to a herd-mate, an alarm, a reply to its owner). Idle actions stay voiceless either way.
     * (Goes through the species' own playAction override.)
     */
    public final void playAction(IndominusAction action, boolean urgent) {
        boolean was = this.urgentAction;
        this.urgentAction = urgent;
        try {
            this.playAction(action);
        } finally {
            this.urgentAction = was;
        }
    }

    /** Server: start a one-shot animation on all clients, play its sound and hold the entity still if required. */
    public void playAction(IndominusAction action) {
        boolean urgent = this.urgentAction;
        if (this.level().isClientSide() || this.isDeadOrDying()) return;
        if (ModLog.tracing()) {
            if (action == IndominusAction.CHEW || action == IndominusAction.LAP) {
                ModLog.debugThrottled(this, "action-" + action, 60, "{} action {}", ModLog.who(this), action);
            } else {
                ModLog.debug("{} action {}", ModLog.who(this), action);
            }
        }
        if (action.keyframed) {
            AnimationHandler.INSTANCE.sendAnimationMessage(this, action.animation);   // -> broadcastAnimation
        } else {
            this.level().broadcastEntityEvent(this, action.eventId());
        }
        this.actionLock = Math.max(this.actionLock, action.lock);
        // a roar carries: the quarry (and whatever else is close) knows where it is now - no more sneaking up on it
        if (action == IndominusAction.ROAR && this.getTarget() != null) this.revealTo(this.getTarget());
        SoundEvent sound = this.soundFor(action);
        if (sound != null) {
            // idle actions make no voice sound, calm chirps and rumbles are rationed (VoiceGate)
            float volume = VoiceGate.actionVolume(this, action, sound, this.volumeFor(action), urgent);
            if (volume > 0.0F) this.playSound(sound, volume, this.getVoicePitch() * (this.isBaby() ? 1.5F : 1.0F));
        }
        if (action == IndominusAction.ROAR) this.onRoar();
    }

    public boolean isActionLocked() {
        return this.actionLock > 0;
    }

    @Override
    public void handleEntityEvent(byte id) {
        IndominusAction action = IndominusAction.fromEvent(id);
        if (action != null) {
            IndominusAnimState state = this.getAnimState();
            if (state != null) state.start(action);
            if (action.keyframed) {
                this.setAnimation(action.animation);
                this.setAnimationTick(0);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.INDOMINUS_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.INDOMINUS_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.INDOMINUS_STEP.get();
            case HISS -> ModSounds.INDOMINUS_HISS.get();
            case SNARL -> ModSounds.INDOMINUS_SNARL.get();
            case CHIRP -> ModSounds.INDOMINUS_CHIRP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.INDOMINUS_RUMBLE.get();
            case SNIFF -> VanillaSounds.get(VanillaSounds.SNIFFER_SNIFFING);
            case SHAKE -> VanillaSounds.get(VanillaSounds.WOLF_SHAKE);
            case CHEW, TEAR -> VanillaSounds.get(VanillaSounds.EAT);
            case LAP -> VanillaSounds.get(VanillaSounds.DRINK);
            case SWALLOW -> VanillaSounds.get(VanillaSounds.BURP);
            case STARTLE -> ModSounds.INDOMINUS_SNARL.get();
            case YAWN -> ModSounds.INDOMINUS_RUMBLE.get();
            default -> null;
        };
    }

    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case STOMP, STAGGER -> 1.6F;
            case SHAKE, CHEW, TEAR, LAP, SWALLOW, SNIFF -> 0.9F;
            default -> 2.0F;
        };
    }

    /** A roar makes nearby players flinch (slowness) and nearby hatchlings submit. */
    private void onRoar() {
        ModLog.debug("{} ROARS", ModLog.who(this));
        float size = this.sizeScale();
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0D * size))) {
            if (!player.isCreative() && !player.isSpectator() && !this.isBaby() && this.roarShakesPlayers()) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), this);
            }
        }
        if (!this.isBaby()) {
            for (IndominusRex other : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(12.0D))) {
                if (other != this && other.isBaby() && this.isSameSpecies(other)) other.beginSubmit(this, 60, false);
            }
        }
        this.afterRoar();
    }

    /** Does its roar make nearby players flinch (slowness)? Not a small animal's call (the Oviraptor). */
    protected boolean roarShakesPlayers() {
        return true;
    }

    /** After a roar (the Scorpios' sends herds stampeding). */
    protected void afterRoar() {
    }

    /** Pushes through foliage by breaking it (the Scorpios climbs through trees instead). */
    protected boolean breaksLeaves() {
        return IndominusConfig.breakLeaves();
    }

    /** Head-against-wall collision (off while the Scorpios climbs: its head goes up the wall first). */
    protected boolean usesHeadCollision() {
        return true;
    }

    // =========================================================================================== movement layer

    @Nullable
    private Locomotion locomotion;

    /**
     * The movement layer: its gait, leaps ({@code canLeap / canLeapTo / leapAt}), stuck recovery, crashing through
     * plants. See {@link Locomotion} for the API.
     */
    public Locomotion locomotion() {
        if (this.locomotion == null) this.locomotion = new Locomotion(this);
        return this.locomotion;
    }

    /** Ground navigation on the dinosaurs' own planner (leaps, squeezing between trees, string-pulled straight runs). */
    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new DinoNavigation(this, level);
    }

    /** Leap phase (synced; for the animation): 0 none, 1 crouch, 2 airborne, 3 landing, 4 a stride's hop. */
    public int leapPhase() {
        return this.entityData.get(DATA_LEAP);
    }

    public void setLeapPhase(byte phase) {
        if (this.entityData.get(DATA_LEAP) != phase) this.entityData.set(DATA_LEAP, phase);
    }

    /** How far above its feet the top of its head rides (0 if its head has no collision of its own). */
    public double headTopAboveFeet() {
        if (this.isBaby() || !this.usesHeadCollision()) return 0.0D;
        float s = this.sizeScale() / MODEL_SCALE;
        return (this.head.up + 1.8D) * s;
    }

    /** Its head is up against a wall it can't turn / push into right now. */
    public boolean isHeadBlocked() {
        return this.headBlockedTicks > 0 || this.backUpTicks > 0;
    }

    /** The box its head occupies now (null if the head has no collision of its own). */
    @Nullable
    public AABB headBox() {
        if (this.isBaby() || !this.usesHeadCollision()) return null;
        return this.headBoxAt(this.getX(), this.getY(), this.getZ(), this.yBodyRot);
    }

    /**
     * Hunt goal, every tick of a chase: a species' own move (the Scorpios' spine strike from range, its pounce).
     * Returns true if it started one.
     */
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        return false;
    }

    /** When it may lunge again ({@link #tryPounce}). */
    private int lungeReadyAt;
    /** What the hunt is doing right now (Jade, the [hunting] trace): "intercepting", "flanking_left"... Server side. */
    private String huntTactic = "";

    public String getHuntTactic() {
        return this.huntTactic;
    }

    public void setHuntTactic(String tactic) {
        this.huntTactic = tactic == null ? "" : tactic;
    }

    /**
     * NAV HOOK - the lunge / pounce that closes the last gap of a chase. The hunt goal (IndominusHuntGoal#chase) calls
     * this when its quarry is just beyond its jaws and pulling away, with {@code landing} = where the quarry will be a
     * moment later. Returns true if it launched.
     * <p>
     * This default is a simple vanilla-style lunge (as Fox / Ocelot leap at their target): a burst of speed toward the
     * landing point, with a small hop for the small agile hunters; at most every 2.5-4 seconds. Species with their own
     * pounce (Velociraptor, Herrerasaurus, Smilodon, Compsognathus) still do it from {@link #specialAttack}. The
     * navigation layer's real leap (fox-style gap jumps, the leap animation) is meant to replace the body of this
     * method: keep the signature and the cooldown contract.
     */
    public boolean tryPounce(LivingEntity target, Vec3 landing) {
        if (this.tickCount < this.lungeReadyAt || !this.onGround() || this.isInWater() || this.isActionLocked() || this.isBaby()
                || this.isHerbivore()) {
            return false;
        }
        // agile leapers pounce with the movement layer's real leap (crouch, launch on a solved arc, land on the spot)
        if (this.locomotion().pounce(target, landing)) {
            this.lungeReadyAt = this.tickCount + 50 + this.random.nextInt(30);
            ModLog.debug("{} POUNCES at {}", ModLog.who(this), ModLog.who(target));
            return true;
        }
        double dx = landing.x - this.getX();
        double dz = landing.z - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        if (h < 0.5D) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        boolean agile = this.isSmallDinosaur();
        double burst = Math.min(agile ? 0.5D : 0.25D + 0.1D * s, h * 0.3D);
        this.turnBodyToward(landing.x, landing.z, 30.0F);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x + dx / h * burst, agile ? Math.max(v.y, 0.3D) : v.y, v.z + dz / h * burst);
        this.hasImpulse = true;
        this.lungeReadyAt = this.tickCount + 50 + this.random.nextInt(30);
        ModLog.debug("{} LUNGES at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        return true;
    }

    /** Hunt start: CHARGE straight at it, no stalk or display (the Indoraptor answering a Targeting Laser). */
    public boolean opensWithCharge(LivingEntity target) {
        return false;
    }

    /** Hunt start: skip the stalk / display and go straight in (the Scorpios dropping from its perch). */
    public boolean opensWithPounce() {
        return false;
    }

    /** Sleeps at night (the Scorpios, a night hunter, sleeps by day). */
    public boolean isRestTime() {
        return this.level().isNight();
    }

    /** A noise that pulls it off a quarry it can see (the Scorpios' fragmented mind; the others never are). */
    protected boolean distractedBy(SoundKind kind, float intensity, @Nullable Entity source) {
        return false;
    }

    /** Footstep loudness (lighter animals step softer). */
    protected float footstepVolume() {
        return 1.0F;
    }

    /**
     * Charge over to something huge it noticed (a blast, a lightning strike): small sounds can't pull it away until
     * it has been there.
     */
    public void rushTo(Vec3 pos, float intensity, String why) {
        this.rushTo(pos, intensity, why, true);
    }

    /** As above; {@code announce} false just moves the destination (a lure that keeps moving, like a flare). */
    public void rushTo(Vec3 pos, float intensity, String why, boolean announce) {
        if (this.isDeadOrDying() || this.getTarget() != null || this.isRetreating()) return;
        if (this.isSleeping()) this.wakeUp();
        if (announce) ModLog.info("{} {} at {} - CHARGES toward it", ModLog.who(this), why, ModLog.pos(pos));
        Vec3 spot = this.standablePos(pos);
        this.blastPos = spot;
        this.blastUntil = this.tickCount + 200 + (int) (Math.sqrt(this.distanceToSqr(pos)) * 12.0D);
        this.blastIntensity = intensity;
        this.alertTo(spot, 1.0F, 300);
    }

    // =========================================================================== tick

    @Override
    public void tick() {
        super.tick();
        this.tickParts();
        if (!this.level().isClientSide()) {
            if (!this.personalityReady) this.ensurePersonality();
            if (!this.statsApplied) this.applyConfigStats();
            if (this.isAlive() != this.hearingTracked) {          // (joins / leaves the hearing bus once, not every tick)
                this.hearingTracked = this.isAlive();
                if (this.hearingTracked) IndominusSoundBus.track(this);
                else IndominusSoundBus.untrack(this);
            }
        }
        AnimationHandler.INSTANCE.updateAnimations(this);
        if (this.level().isClientSide()) {
            IndominusAnimState state = this.getAnimState();
            if (state != null) {
                if (this.isAlive()) {
                    // each foot reads the ground where it is in its stride; the body pitches to the slope
                    this.legSolver.left.strideOffset = state.footForward(true);
                    this.legSolver.right.strideOffset = state.footForward(false);
                    this.legSolver.update(this, this.yBodyRot, this.sizeScale());
                    state.setLegHeights(this.legSolver.left.getHeight(1.0F), this.legSolver.right.getHeight(1.0F));
                    if (this.tickCount % 2 == 0 && !this.isBaby()) {
                        float s = this.sizeScale() / MODEL_SCALE;
                        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
                        double fx = -Mth.sin(yaw) * 3.2D * s;
                        double fz = Mth.cos(yaw) * 3.2D * s;
                        state.setTerrain(this.groundAt(this.getX() + fx, this.getZ() + fz), this.groundAt(this.getX() - fx, this.getZ() - fz),
                                6.4F * s);
                    }
                } else {
                    state.setLegHeights(0.0F, 0.0F);
                }
                state.tick();
                float step = state.consumeFootfall();
                if (step > 0.0F && !this.isStalking() && !this.isSilent()) this.playFootstep(step, state.footfallLeft());
                if (step > 0.0F && this.isInWater()) SwimController.wadeSplash(this, step, state.footfallLeft());
                float stroke = state.consumeStroke();
                if (stroke > 0.0F) SwimController.strokeEffects(this, stroke, state.strokeLeft());
                // chromatophores: keep reading the colours around it while it is (or is becoming) camouflaged
                if ((this.isCamouflaged() || state.camo.value > 0.01F) && (this.tickCount + this.getId()) % 10 == 0) {
                    state.setCamoTarget(camoSampler.applyAsInt(this));
                }
                this.tickHeartbeat(state);
            }
        }
    }

    /**
     * Client: a slow, heavy heartbeat - only while it sleeps, or while it lies down to heal (wounded, resting, and its
     * health is coming back). Not for an animal just standing about, an ordinary rest, or the slow natural healing as
     * it goes about its day. Faster after exertion.
     */
    private void tickHeartbeat(IndominusAnimState state) {
        float hp = this.getHealth();
        if (this.lastClientHealth >= 0.0F && hp > this.lastClientHealth + 0.01F) this.lastHealTick = this.tickCount;
        this.lastClientHealth = hp;
        if (!this.wantsHeartbeat(state)) return;
        if (this.heartbeatPlaying == null || !this.heartbeatPlaying.getAsBoolean()) this.heartbeatPlaying = heartbeatStarter.apply(this);
    }

    /** Client: asleep, or lying down to heal (wounded and resting, health rising in the last 6 seconds). */
    public boolean wantsHeartbeat(@Nullable IndominusAnimState state) {
        if (!this.isAlive() || this.isSilent()) return false;
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.SLEEP) return true;
        boolean healing = this.getHealth() < this.getMaxHealth() && this.tickCount - this.lastHealTick < 120;
        return s == IndominusState.REST && healing;
    }

    /** Client: heartbeat rate (sound pitch): slow asleep, a little quicker healing, racing after exertion. */
    public float heartbeatPitch(@Nullable IndominusAnimState state) {
        float base = this.getBehaviourState() == IndominusState.SLEEP ? 0.85F : this.getBehaviourState() == IndominusState.REST ? 0.95F : 1.1F;
        float exertion = state == null ? 0.0F : state.exertion.value;
        return (base + 0.35F * exertion) * (this.isBaby() ? 1.5F : 1.0F);
    }

    /** Thermal masking (tree-frog genes): while camouflaged its body heat doesn't show - no glowing outline either. */
    @Override
    public boolean isCurrentlyGlowing() {
        return !this.isCamouflaged() && super.isCurrentlyGlowing();
    }

    /**
     * Client: the heavy footfall, on the very tick a foot plants in the animation (so walking, trotting and running
     * all sound in step with the legs). Louder and deeper the faster it goes; small and light for hatchlings.
     */
    private void playFootstep(float strength, boolean left) {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double side = (left ? 0.8D : -0.8D) * s;
        double x = this.getX() + Mth.cos(yaw) * side;
        double z = this.getZ() + Mth.sin(yaw) * side;
        float volume;
        float pitch;
        if (this.isBaby()) {
            volume = (0.35F + 0.25F * strength) * this.babyFootstepVolume();
            pitch = 1.7F + this.random.nextFloat() * 0.2F;
        } else {
            // (volume above 1 can't get louder at the source - OpenAL clamps it - but it carries further: with the
            // linear fall-off that also makes it louder at any given distance)
            volume = (1.8F + 1.8F * strength + (this.isCharging() ? 0.8F : 0.0F)) * this.footstepVolume();
            pitch = this.footstepPitch(strength);
        }
        footstepPlayer.play(this, x, this.getY(), z, strength, this.footstepSound(strength), volume, pitch);
    }

    /**
     * How heavy its footfalls are: the adult hitbox's width x width x height (a Velociraptor ~0.7, a T. rex ~30, a
     * Patagotitan ~150) - the footstep layers (client/FootstepFX) go by this; a hatchling's are light whatever it is.
     */
    public float footstepWeight() {
        if (this.isBaby()) return 0.2F;
        net.minecraft.world.entity.EntityDimensions d = this.getType().getDimensions();
        //#if MC >= 12005
        return d.width() * d.width() * d.height();
        //#else
        //$$ return d.width * d.width * d.height;
        //#endif
    }

    /** Hatchling footfall loudness (1 = the default; a species with quiet, vanilla-style steps turns it down). */
    protected float babyFootstepVolume() {
        return 1.0F;
    }

    /** Adult footfall pitch for a step of this strength (0.4 walk, ~0.65 trot, ~1 run): the big ones go deeper with speed. */
    protected float footstepPitch(float strength) {
        return 1.04F - 0.12F * strength + (this.random.nextFloat() - 0.5F) * 0.08F;
    }

    /** The footfall sound for a step of this strength (a species can use a different set when it runs). */
    protected SoundEvent footstepSound(float strength) {
        return this.footstepSound();
    }

    protected SoundEvent footstepSound() {
        return ModSounds.INDOMINUS_STEP.get();
    }

    // =========================================================================== species (the T. rex is built on this class)

    /** Same kind of animal (an Indominus and a T. rex share this class hierarchy but are different species). */
    public boolean isSameSpecies(@Nullable Entity e) {
        return e != null && e.getClass() == this.getClass();
    }

    /** Short species name for the logs. */
    public String speciesLabel() {
        return "Indominus";
    }

    /** Colour variant name (logs). */
    public String variantName() {
        return this.getVariant().getName();
    }

    // =========================================================================== territory (clans)

    /**
     * Strangers are rivals: two adult Indominus from different clans fight to the death on sight. A bonded breeding
     * pair shares a clan, and so do their young (hatchlings are never attacked). Two that are both "in love"
     * (fed by a player) tolerate each other long enough to breed - and are bonded by it.
     */
    public boolean isRival(IndominusRex other) {
        if (other == this || !other.isAlive() || this.isBaby()) return false;
        // a plant-eater is never a predator's rival (it is food, or left alone)
        if (other.isHerbivore() != this.isHerbivore() || other.isHerbivore() && !this.isSameSpecies(other)) return false;
        // a small dinosaur is prey for a much bigger one, not a rival - and it doesn't pick fights with it either
        if (other.isSmallDinosaur() && dwarfs(this, other) || this.isSmallDinosaur() && dwarfs(other, this)) return false;
        // Indominus vs T. rex: arch-rivals - they fight whenever they meet (the film's finale)
        if (!this.isSameSpecies(other)) return true;
        if (other.isBaby()) return false;
        if (this.clan.equals(other.clan)) return false;
        return !(this.isInLove() && other.isInLove());
    }

    /** A small dinosaur (Oviraptor, Dilophosaurus): prey for the much bigger ones rather than a rival. */
    public boolean isSmallDinosaur() {
        return false;
    }

    /**
     * A plant-eater (entity.herbivore.HerbivoreDinosaur): never a predator's territorial rival, only ever its quarry -
     * and only when {@link #isQuarryFor} says so.
     */
    public boolean isHerbivore() {
        return false;
    }

    /**
     * Would this predator take this animal as food when it is hungry (see {@link #isPrey})? By default a small adult
     * dinosaur well under the predator's size (hatchlings of the hunters are spared); a herbivore decides for itself
     * (its calves; a big adult only when it is alone or weak, or the predator is starving and big enough).
     */
    public boolean isQuarryFor(IndominusRex predator) {
        return this.isSmallDinosaur() && !this.isBaby() && dwarfs(predator, this);
    }

    /** Is {@code b} so much smaller than {@code a} that it is prey, not a rival? (under 60 % of its hitbox area) */
    protected static boolean dwarfs(IndominusRex a, IndominusRex b) {
        return b.getBbWidth() * b.getBbHeight() < a.getBbWidth() * a.getBbHeight() * 0.6F;
    }

    /** Another dinosaur (not an ally) that hurt it in the last 20 seconds: it fights back, whatever their sizes. */
    private boolean foughtBy(IndominusRex other) {
        return other == this.getLastHurtByMob() && this.tickCount - this.getLastHurtByMobTimestamp() < 400 && !this.isAlly(other)
                && !this.isBaby();
    }

    /**
     * Breeds only with clanmates (strangers of its kind are rivals until they court). Pack animals that never fight
     * their own kind (Dilophosaurus, Mutadon, Oviraptor) pair with any adult of their kind instead.
     */
    protected boolean breedsWithinClan() {
        return true;
    }

    public boolean isClanmate(IndominusRex other) {
        return other != this && this.isSameSpecies(other) && this.clan.equals(other.clan);
    }

    /** Friend, not foe: its clan for the Indominus (strangers are rivals); every other T. rex for a T. rex. */
    public boolean isAlly(IndominusRex other) {
        return this.isClanmate(other);
    }

    public UUID getClan() {
        return this.clan;
    }

    public void setClan(UUID clan) {
        this.clan = clan;
    }

    /**
     * First meeting of two unbonded adults: sometimes they court and pair up instead of fighting. The roll comes
     * from both UUIDs (symmetric), so both animals reach the same decision.
     */
    public boolean tryCourt(IndominusRex other) {
        if (this.bonded || other.bonded || !this.naturalBreeding() || !this.isSameSpecies(other) || !this.canPairWith(other)) return false;
        long h = this.getUUID().getLeastSignificantBits() ^ other.getUUID().getLeastSignificantBits();
        if (Math.floorMod(h * 0x9E3779B97F4A7C15L >>> 33, 100L) >= 35L) return false;
        bond(this, other);
        ModLog.info("{} COURTSHIP with {} - bonded pair, shared territory", ModLog.who(this), ModLog.who(other));
        this.playAction(IndominusAction.CHIRP);
        other.playAction(IndominusAction.RUMBLE);
        return true;
    }

    /** Could these two form a breeding pair? A male and a female of the same species (see Reproduction). */
    protected boolean canPairWith(IndominusRex other) {
        return this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof IndominusRex r && this.oppositeSex(r);
    }

    static void bond(IndominusRex a, IndominusRex b) {
        UUID shared = a.clan.compareTo(b.clan) <= 0 ? a.clan : b.clan;
        a.clan = shared;
        b.clan = shared;
        a.bonded = true;
        b.bonded = true;
        ModLog.info("Bonded pair: {} + {} (clan {})", ModLog.who(a), ModLog.who(b), shared.toString().substring(0, 4));
    }

    // =========================================================================== retreat, shelter & healing

    public boolean isRetreating() {
        return this.retreating;
    }

    @Nullable
    public Vec3 getRetreatFrom() {
        return this.retreatFrom;
    }

    /** Badly hurt by anything but a rival: break off, find shelter, rest and heal (food helps), then come back. */
    public void beginRetreat(@Nullable Entity threat) {
        if (this.retreating || this.isBaby()) return;
        ModLog.info("{} RETREATS badly hurt (from {}) - seeking shelter to heal", ModLog.who(this), ModLog.who(threat));
        this.retreating = true;
        this.retreatHits = 0;
        if (threat instanceof LivingEntity living && !(living instanceof IndominusRex)) {
            this.grudge = living;
            this.grudgeUntil = this.tickCount + 12000;
        }
        this.retreatRelocate = false;
        this.retreatFrom = threat != null ? threat.position() : this.position();
        if (threat instanceof LivingEntity living) this.ignoreTarget(living, 1200);
        this.setTarget(null);
        this.setCharging(false);
        this.endAmbush();
        this.endSearch();
        if (this.getBehaviourState() != IndominusState.SUBMIT) this.setBehaviourState(IndominusState.IDLE);
        this.playAction(IndominusAction.HISS);
    }

    /** Attacked while lying low: the shelter is no good - move on, away from the attacker. */
    private void relocateRetreat(Entity threat) {
        this.retreatFrom = threat.position();
        if (this.sheltered && !this.retreatRelocate) {
            ModLog.info("{} attacked in its shelter by {} - moves on", ModLog.who(this), ModLog.who(threat));
            this.retreatRelocate = true;
        }
    }

    /** Retreat goal: should it leave this shelter for another one? (consumed) */
    public boolean consumeRetreatRelocate() {
        boolean r = this.retreatRelocate;
        this.retreatRelocate = false;
        return r;
    }

    // ---- predator and prey: what it hunts runs for its life

    @Nullable
    private LivingEntity fleeingFrom;
    private int fleeTicks;

    /** Hunted by a much bigger predator: run from it (for this long, re-planning the way out as it closes in). */
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.getTarget() == predator && !this.isSmallDinosaur()) return;  // (a big one stands and fights)
        if (this.fleeingFrom != predator) ModLog.info("{} RUNS from {}", ModLog.who(this), ModLog.who(predator));
        this.fleeingFrom = predator;
        this.fleeTicks = Math.max(this.fleeTicks, ticks);
        if (this.getTarget() == predator) this.setTarget(null);
        if (this.getBehaviourState() == IndominusState.SLEEP) this.wakeUp();
    }

    public boolean isFleeing() {
        return this.fleeTicks > 0 && this.fleeingFrom != null;
    }

    private void tickFlight() {
        if (this.fleeTicks <= 0) return;
        LivingEntity p = this.fleeingFrom;
        if (p == null || !p.isAlive() || p.level() != this.level() || this.distanceTo(p) > 40.0F) {
            this.fleeTicks = 0;
            this.fleeingFrom = null;
            return;
        }
        this.fleeTicks--;
        if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            Vec3 to = this.fleePoint(p.position(), 16);
            if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_RUN);
        }
    }

    /**
     * Once its quarry knows it is hunted (it SAW the hunter, or was attacked / roared at - {@link #quarryAware}): an
     * animal bolts away from it (as when it is hurt), a much smaller dinosaur runs for its life. (Players run on their own.)
     */
    private void tickPreyFlight() {
        if (this.tickCount % 5 != 0) return;
        LivingEntity t = this.getTarget();
        // (a stalker still creeping up hasn't been noticed yet: the quarry bolts once the chase is on, or it's close)
        if (t == null || !t.isAlive() || this.isBaby() || this.distanceToSqr(t) > 28.0D * 28.0D) return;
        // unaware prey keeps grazing: it bolts only once it has seen the hunter (or been attacked, roared at, charged -
        // the stealth memory, see tickStealth), for as long as it remembers it
        if (!this.quarryAware(t)) return;
        if (t instanceof IndominusRex r) {
            if (!r.isAlly(this) && (r.isBaby() || r.isSmallDinosaur() && dwarfs(this, r))) r.fleeFrom(this, 100);
            return;
        }
        if (t instanceof Animal prey && !(t instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())
                && (this.tickCount % 20 == 0 || prey.getNavigation().isDone())) {
            Vec3 to = IndominusConfig.huntSmartPrey()
                    ? com.prehistoricreborn.entity.ai.HuntSupport.escape(prey, this.position(), this, 16, 1.9D) : null;
            if (to == null) to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(prey, 16, 7, this.position());
            if (to != null) prey.getNavigation().moveTo(to.x, to.y, to.z, 1.9D);
        }
    }

    // ---- stealth: does its quarry know it is there? (StealthRules; the hunt goals stalk only an unaware quarry)

    /** Per quarry: when it last saw this hunter. */
    private final com.prehistoricreborn.entity.ai.StealthRules.Memory seenBy = new com.prehistoricreborn.entity.ai.StealthRules.Memory();

    private static long stealthForgetTicks() {
        return com.prehistoricreborn.entity.ai.StealthRules.forgetTicks(IndominusConfig.stealthForgetSeconds());
    }

    /**
     * Does this creature know the hunter is there - it saw it (or was attacked by it, roared at, charged) within the
     * last {@code stealthForgetSeconds}? An aware quarry is chased at full speed; an unaware one is stalked.
     */
    public boolean quarryAware(@Nullable LivingEntity t) {
        return t != null && this.seenBy.aware(t.getId(), this.level().getGameTime(), stealthForgetTicks());
    }

    /** {@code t} knows where it is now (it roared, struck, charged, was hit by it...). */
    public void revealTo(@Nullable LivingEntity t) {
        if (t != null && !this.level().isClientSide()) this.seenBy.saw(t.getId(), this.level().getGameTime());
    }

    /**
     * The small hunters' rule for players ([aggression]: Compsognathus, Microraptor, Dimorphodon): only with enough of
     * its kind about ({@code smallCarnivorePackSize}), or a player hurt to {@code smallCarnivoreHurtFraction} or asleep.
     */
    public static boolean smallHunterMayAttack(Player p, int groupSize) {
        return IndominusConfig.carnivoresAttackPlayers() && !p.isCreative() && !p.isSpectator()
                && com.prehistoricreborn.entity.ai.StealthRules.smallHunterAttacks(groupSize, IndominusConfig.smallCarnivorePackSize(),
                p.getHealth(), p.getMaxHealth(), IndominusConfig.smallCarnivoreHurtFraction(), p.isSleeping());
    }

    /** Hunting, unseen: creeping up on a quarry that doesn't know it is there (Jade: "stalking"). */
    public boolean isUnseenStalker() {
        LivingEntity t = this.getTarget();
        return this.isStalking() && t != null && !this.quarryAware(t);
    }

    /** Every few ticks while it has a quarry: does the quarry see it right now (or otherwise know of it)? */
    private void tickStealth() {
        if ((this.tickCount + this.getId()) % 4 != 0 || this.isHerbivore()) return;
        long now = this.level().getGameTime();
        if ((this.tickCount + this.getId()) % 200 == 0) this.seenBy.prune(now, stealthForgetTicks());
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || t.level() != this.level()) return;
        if (this.knownTo(t)) this.seenBy.saw(t.getId(), now);
    }

    /**
     * Does {@code t} know the hunter is there right now? It sees it; or it is fighting / fleeing from it; or the hunter
     * is right beside it (heard, felt); or the hunter comes on at a run, loud and in the open, close enough to be heard.
     */
    public boolean knownTo(LivingEntity t) {
        if (t.getLastHurtByMob() == this && t.tickCount - t.getLastHurtByMobTimestamp() < 200) return true;
        if (this.getLastHurtByMob() == t && this.tickCount - this.getLastHurtByMobTimestamp() < 200) return true;
        if (t instanceof Mob m && m.getTarget() == this) return true;
        if (t instanceof IndominusRex r && r.fleeingFrom == this && r.fleeTicks > 0) return true;
        double close = com.prehistoricreborn.entity.ai.StealthRules.CLOSE_SENSE + this.getBbWidth() * 0.5D;
        double d2 = this.distanceToSqr(t);
        if (d2 < close * close) return true;
        // a charge / sprint is loud (footfalls; a crouched stalker's are silent)
        if ((this.isCharging() || !this.isStalking() && this.getDeltaMovement().horizontalDistanceSqr() > 0.04D)
                && !this.isSilent() && d2 < Mth.square(10.0D + 3.0D * this.getBbWidth())) {
            return true;
        }
        return this.isSeenBy(t);
    }

    /**
     * Does {@code t} SEE the hunter right now? A player: inside their field of view (~60 degrees round where they look),
     * within a range that grows with the hunter's size and shrinks in the dark (night vision helps), with a clear line
     * from their eyes to its head, body or back. A mob: the same with its own eyes (prey animals see almost all round,
     * people ~60 degrees). A fully camouflaged hunter is only made out looked at straight on from under 40 blocks;
     * an invisible one not at all. Asleep, nothing is seen.
     */
    public boolean isSeenBy(LivingEntity t) {
        if (t.isSleeping() || t.isSpectator() || t.isDeadOrDying()) return false;
        if (t.hasEffect(MobEffects.BLINDNESS) || t.hasEffect(MobEffects.DARKNESS)) return false;
        if (this.isInvisible()) return false;
        boolean player = t instanceof Player;
        boolean person = player || t instanceof AbstractVillager;
        double half = person ? com.prehistoricreborn.entity.ai.StealthRules.PLAYER_VIEW_HALF_ANGLE
                : com.prehistoricreborn.entity.ai.StealthRules.ANIMAL_VIEW_HALF_ANGLE;
        int light = this.level().getMaxLocalRawBrightness(this.blockPosition());
        boolean dark = t.hasEffect(MobEffects.NIGHT_VISION) || !person;           // (animals see well enough at night)
        double range = player
                ? com.prehistoricreborn.entity.ai.StealthRules.sightRange(16.0D, 16.0D, 112.0D, this.getBbHeight(), light, dark)
                : com.prehistoricreborn.entity.ai.StealthRules.sightRange(12.0D, 8.0D, 48.0D, this.getBbHeight(), light, dark);
        if (this.isFullyCamouflaged()) {
            half = Math.min(half, com.prehistoricreborn.entity.ai.StealthRules.CAMO_VIEW_HALF_ANGLE);
            range = Math.min(range, com.prehistoricreborn.entity.ai.StealthRules.CAMO_MAX_RANGE);
        }
        if (this.isUnderWater() && !t.isUnderWater()) range *= 0.5D;             // a shape under the surface
        Vec3 eye = t instanceof IndominusRex r ? r.eyePoint() : t.getEyePosition();   // (a long animal's eyes are on its head)
        if (eye.distanceToSqr(this.position()) > Mth.square(range + this.getBbWidth())) return false;  // cheap first
        Vec3 look = t.getViewVector(1.0F);
        Vec3 head = this.headCenter();
        AABB box = this.getBoundingBox();
        Vec3 body = box.getCenter();
        double[] points = {head.x, head.y, head.z, body.x, body.y, body.z, body.x, box.maxY - 0.1D, body.z};
        return com.prehistoricreborn.entity.ai.StealthRules.seesAny(eye.x, eye.y, eye.z, look.x, look.y, look.z, points, range, half,
                (fx, fy, fz, tx, ty, tz) -> this.level().clip(new ClipContext(new Vec3(fx, fy, fz), new Vec3(tx, ty, tz),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, t)).getType() == HitResult.Type.MISS);
    }

    /** Somewhere away from {@code from} that it can run to when there is no real shelter nearby. */
    @Nullable
    public Vec3 fleePoint(Vec3 from, int radius) {
        // [hunting] smartPrey: away from the danger, somewhere it gets to first, with room to keep running (no dead
        // ends), toward its herd / into the water if it swims (EscapePlanner via HuntSupport#escape)
        if (IndominusConfig.huntSmartPrey() && !this.level().isClientSide()) {
            LivingEntity from0 = this.fleeingFrom != null && this.fleeingFrom.isAlive()
                    && this.fleeingFrom.position().distanceToSqr(from) < 4.0D ? this.fleeingFrom : null;
            Vec3 smart = com.prehistoricreborn.entity.ai.HuntSupport.escape(this, from, from0, radius, SPEED_RUN);
            if (smart != null) return smart;
        }
        Vec3 p = LandRandomPos.getPosAway(this, radius, 8, from);
        if (p != null) return p;
        Vec3 away = this.position().subtract(from);
        away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
        int x = Mth.floor(this.getX() + away.x * radius);
        int z = Mth.floor(this.getZ() + away.z * radius);
        return new Vec3(x + 0.5D, this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5D);
    }

    public void setSheltered(boolean sheltered) {
        if (sheltered && !this.sheltered) ModLog.info("{} reached shelter, resting and healing", ModLog.who(this));
        this.sheltered = sheltered;
    }

    /** Healed enough in its shelter: back on its feet - and back after whatever drove it off (it means to win). */
    public void recoverFromRetreat() {
        this.endRetreat();
        LivingEntity g = this.getGrudge();
        if (g == null || g.level() != this.level() || this.distanceToSqr(g) > 96.0D * 96.0D) return;
        if (this.ignoredTarget == g) this.ignoredTarget = null;
        ModLog.info("{} healed - goes back after {} to finish the fight", ModLog.who(this), ModLog.who(g));
        this.playAction(IndominusAction.SNARL);
        this.beginSearch(g.position(), g);                    // follows the scent to where it is; it attacks on sight
    }

    /** The creature it holds a grudge against (drove it off, hurt it badly), or null. */
    @Nullable
    public LivingEntity getGrudge() {
        if (this.grudge != null && (!this.grudge.isAlive() || this.grudge.isRemoved() || this.tickCount > this.grudgeUntil
                || this.grudge instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.grudge = null;
        }
        return this.grudge;
    }

    public void endRetreat() {
        if (this.retreating) ModLog.info("{} retreat over - back on its feet", ModLog.who(this));
        this.retreating = false;
        this.sheltered = false;
        this.retreatFrom = null;
        this.retreatRelocate = false;
    }

    /** Somewhere covered to lick its wounds: dense foliage or an overhang, away from the threat. */
    @Nullable
    public Vec3 findShelter(Vec3 awayFrom) {
        Vec3 best = null;
        double bestScore = -1.0E9D;
        for (int i = 0; i < 48; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 12.0D + this.random.nextDouble() * 18.0D;
            double x = this.getX() + Math.cos(angle) * r;
            double z = this.getZ() + Math.sin(angle) * r;
            int gx = Mth.floor(x);
            int gz = Mth.floor(z);
            int gy = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
            if (Math.abs(gy - this.getY()) > 10.0D) continue;
            Vec3 stand = new Vec3(gx + 0.5D, gy, gz + 0.5D);
            if (!this.bodyFits(stand)) continue;
            double cover = this.coverAround(stand, 3, 7);
            double away = stand.subtract(awayFrom).horizontalDistance() - this.position().subtract(awayFrom).horizontalDistance();
            double score = cover + away * 0.4D;
            if (score > bestScore) {
                bestScore = score;
                best = stand;
            }
        }
        return best;
    }

    /** Leaves / logs / solid blocks around and above a spot: how well hidden and sheltered it is. */
    public double coverAround(Vec3 stand, int radius, int height) {
        BlockPos base = BlockPos.containing(stand);
        double cover = 0.0D;
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-radius, 1, -radius), base.offset(radius, height, radius))) {
            BlockState st = this.level().getBlockState(p);
            if (st.isAir()) continue;
            if (st.is(BlockTags.LEAVES)) cover += 1.0D;
            else if (st.is(BlockTags.LOGS)) cover += 0.6D;
            else if (!st.getCollisionShape(this.level(), p).isEmpty()) cover += 0.4D;
        }
        if (this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ()) > base.getY() + 1) {
            cover += 12.0D;                                  // overhang / roof right above
        }
        return cover;
    }

    // =========================================================================== water

    /**
     * Depth at which it starts treading water instead of wading: about hip-deep (vanilla floats every mob at 0.4
     * blocks, which made this 5-block-tall animal hop and bob in knee-deep water).
     */
    @Override
    public double getFluidJumpThreshold() {
        return 0.45D * this.getBbHeight();
    }

    /** Swimming: in water deeper than it can wade through (feet off the bottom; a real swimmer: see SwimController). */
    public boolean isSwimmingDeep() {
        return this.isInWater() && SwimController.isSwimming(this, this.getFluidHeight(FluidTags.WATER), this.getFluidJumpThreshold());
    }

    // ---------------------------------------------------------------- real swimmers (entity/swim)
    private final SwimState swimState = new SwimState();
    @Nullable
    private SwimProfile swimProfile;
    @Nullable
    private SwimStyle swimStyle;

    /** A real swimmer's settings (null: it only keeps afloat) - see SwimProfile#of. */
    @Nullable
    public SwimProfile swimProfile() {
        if (this.swimStyle == null) {
            this.swimProfile = SwimProfile.of(this);
            this.swimStyle = SwimProfile.styleOf(this);
        }
        return this.swimProfile;
    }

    /** The stroke pattern of its body plan (the swimming animation). */
    public SwimStyle swimStyle() {
        this.swimProfile();
        return this.swimStyle;
    }

    public SwimState swimState() {
        return this.swimState;
    }

    /** Water depth at its feet as a fraction of the depth it swims at (the animation: wading deeper and deeper). */
    public float waterDepthRatio() {
        return this.isInWater() ? SwimController.depthRatio(this, this.getFluidHeight(FluidTags.WATER), this.getFluidJumpThreshold()) : 0.0F;
    }

    /** Client: how far the model sinks into the water while it swims (its back awash; the hitbox floats higher so
     *  that its eyes - which breathe - stay out). */
    public float swimSinkPx() {
        SwimProfile p = SwimController.active(this);
        return p == null ? 0.0F : p.sinkPx(this);
    }

    /** May the leave-water goal start? (a real swimmer stays in while it has a reason to be there) */
    public boolean readyToLeaveWater() {
        return SwimController.readyToLeave(this);
    }

    @Override
    public void travel(Vec3 input) {
        boolean server = !this.level().isClientSide();
        if (server) SwimController.beforeTravel(this, input);
        super.travel(input);
        if (server) SwimController.afterTravel(this);
    }

    public int swimTicks() {
        return this.swimTicks;
    }

    /** Ticks standing idle in the shallows (see wadeIdleTicks). */
    public int wadeIdleTicks() {
        return this.wadeIdleTicks;
    }

    /** Is this a dry spot to stand on (no water at the feet or under them)? */
    public boolean isDryFooting(Vec3 stand) {
        BlockPos p = BlockPos.containing(stand);
        return this.level().getFluidState(p).isEmpty() && this.level().getFluidState(p.below()).isEmpty()
                && !this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty();
    }

    /** The nearest dry bank it can climb out onto, searching outward in rings; null if there's none in reach. */
    @Nullable
    public Vec3 findShore(int maxRadius) {
        // a bank it can climb out onto (SwimController hauls up ~1.6 blocks above the water) wins over a nearer high one
        double water = com.prehistoricreborn.entity.swim.SwimController.surfaceY(this.level(), this.position(), this.getBbHeight() + 2.0D);
        double ref = Double.isNaN(water) ? this.getY() : water;
        Vec3 high = null;
        for (int r = 3; r <= maxRadius; r += 2) {
            Vec3 best = null;
            double bestD = Double.MAX_VALUE;
            int samples = 12 + r * 2;
            for (int i = 0; i < samples; i++) {
                double angle = (i + this.random.nextDouble() * 0.5D) * Math.PI * 2.0D / samples;
                int gx = Mth.floor(this.getX() + Math.cos(angle) * r);
                int gz = Mth.floor(this.getZ() + Math.sin(angle) * r);
                int gy = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
                if (gy - this.getY() > 4.0D || this.getY() - gy > 12.0D) continue;   // a cliff it can't climb / a drop
                Vec3 stand = new Vec3(gx + 0.5D, gy, gz + 0.5D);
                if (!this.isDryFooting(stand) || !this.bodyFits(stand)) continue;
                if (gy - ref > 1.7D) {                                           // a ledge too high to haul onto: only if nothing else
                    if (high == null) high = stand;
                    continue;
                }
                double d = stand.distanceToSqr(this.position());
                if (d < bestD) {
                    bestD = d;
                    best = stand;
                }
            }
            if (best != null) return best;
        }
        return high;
    }

    /** Would its body fit standing here, on dry ground (foliage is fine - it pushes into it)? */
    public boolean bodyFits(Vec3 stand) {
        BlockPos feet = BlockPos.containing(stand);
        if (!this.level().getFluidState(feet).isEmpty() || !this.level().getFluidState(feet.below()).isEmpty()) return false;
        AABB box = this.getDimensions(Pose.STANDING).makeBoundingBox(stand).deflate(0.15D);
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState st = this.level().getBlockState(p);
            if (!st.getCollisionShape(this.level(), p).isEmpty() && !st.is(BlockTags.LEAVES)) return false;
        }
        return true;
    }

    // =========================================================================== ambush at a hiding spot

    /** Is the entity out in the open (not under a roof / inside)? */
    public boolean isOutdoors(Entity e) {
        BlockPos p = BlockPos.containing(e.getX(), e.getY() + 0.5D, e.getZ());
        return this.cells.sky(p.getX(), p.getY(), p.getZ());
    }

    /** World view for HidingSpotAnalyzer: doors / gates / trapdoors are walkable (they can be opened). */
    private final HidingSpotAnalyzer.Cells cells = new HidingSpotAnalyzer.Cells() {
        @Override
        public boolean walkable(int x, int y, int z) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState st = IndominusRex.this.level().getBlockState(p);
            if (st.getBlock() instanceof DoorBlock || st.getBlock() instanceof FenceGateBlock || st.getBlock() instanceof TrapDoorBlock) {
                return true;
            }
            return st.getCollisionShape(IndominusRex.this.level(), p).isEmpty() && st.getFluidState().isEmpty();
        }

        @Override
        public boolean sky(int x, int y, int z) {
            return IndominusRex.this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) <= y;
        }

        @Override
        public boolean floor(int x, int y, int z) {
            BlockPos p = new BlockPos(x, y - 1, z);
            return !IndominusRex.this.level().getBlockState(p).getCollisionShape(IndominusRex.this.level(), p).isEmpty();
        }
    };

    /**
     * Lost the player at {@code hidingSpot}. If that is inside a small enclosure with only one or two ways out, it
     * doesn't search - it slinks off to a concealed spot with a view of the way(s) out, camouflages and waits.
     */
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        if (this.isBaby() || this.retreating) return false;
        ModLog.debug("{} considering an ambush: {} hiding at {}", ModLog.who(this), ModLog.who(quarry), ModLog.pos(hidingSpot));
        List<HidingSpotAnalyzer.Exit> exits = HidingSpotAnalyzer.findExits(this.cells, Mth.floor(hidingSpot.x),
                Mth.floor(hidingSpot.y), Mth.floor(hidingSpot.z), 16, 1800);
        List<Vec3> points = new ArrayList<>();
        boolean knownExits = exits != null && !exits.isEmpty() && exits.size() <= 2;
        if (knownExits) {
            for (HidingSpotAnalyzer.Exit e : exits) points.add(new Vec3(e.x(), e.y(), e.z()));
        } else if (!this.cells.sky(Mth.floor(hidingSpot.x), Mth.floor(hidingSpot.y) + 1, Mth.floor(hidingSpot.z))) {
            // indoors, but too big / too many doors to work out: still lie in wait, watching the building itself
            points.add(hidingSpot);
        } else {
            ModLog.debug("{} no ambush: {} is not inside an enclosure (exits: {})", ModLog.who(this), ModLog.who(quarry),
                    exits == null ? "none / open area" : exits.size());
            return false;
        }
        Vec3 spot = this.findAmbushSpot(points, hidingSpot, quarry.getEyePosition(), knownExits, null);
        if (spot == null) {
            ModLog.debug("{} no ambush: found no place to lie in wait", ModLog.who(this));
            return false;
        }
        this.ambushQuarry = quarry;
        this.ambushExits.clear();
        this.ambushExits.addAll(points);
        this.ambushSpot = spot;
        this.ambushHidingSpot = hidingSpot;
        this.ambushRequireWatch = knownExits;
        this.ambushRepicks = 0;
        this.ambushMax = 1800 + this.random.nextInt(4200);          // waits 1.5 - 5 minutes, then gives up
        ModLog.info("{} AMBUSH set for {}: exits {} ({}), hiding spot {} ({} blocks away), will wait up to {} s", ModLog.who(this),
                ModLog.who(quarry), points.size(), knownExits ? "analysed" : "whole building", ModLog.pos(spot),
                ModLog.num(spot.distanceTo(hidingSpot), 0), this.ambushMax / 20);
        this.ambushStrike = false;
        this.endSearch();
        this.setBehaviourState(IndominusState.IDLE);
        this.investigate = false;
        return true;
    }

    /**
     * Where to lie in wait, like the film: ~32 blocks (26-40) from where the quarry is holed up, somewhere the quarry
     * CAN'T see it - out of the line of sight from where it is now and, ideally, from the doorway(s) too (solid blocks
     * and foliage hide it) - yet with a view of the way(s) out (it peers out through leaves). Best tier available wins:
     * hidden from quarry + doorways > hidden from quarry > merely watching the exits from a distance.
     */
    @Nullable
    private Vec3 findAmbushSpot(List<Vec3> exits, Vec3 hidingSpot, Vec3 quarryEye, boolean requireWatch, @Nullable Vec3 avoid) {
        float s = this.sizeScale() / MODEL_SCALE;
        List<Vec3> spots = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        for (int i = 0; i < 140; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 26.0D + this.random.nextDouble() * 14.0D;
            int gx = Mth.floor(hidingSpot.x + Math.cos(angle) * r);
            int gz = Mth.floor(hidingSpot.z + Math.sin(angle) * r);
            int gy = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, gx, gz);
            if (Math.abs(gy - hidingSpot.y) > 8.0D) continue;
            Vec3 stand = new Vec3(gx + 0.5D, gy, gz + 0.5D);
            if (avoid != null && stand.distanceToSqr(avoid) < 8.0D * 8.0D) continue;   // the spot it couldn't get to
            if (!this.bodyFits(stand)) continue;
            Vec3 eye = stand.add(0.0D, 5.2D * s, 0.0D);
            Vec3 chest = stand.add(0.0D, 2.6D * s, 0.0D);
            int watched = 0;
            boolean hiddenFromDoors = true;
            for (Vec3 e : exits) {
                if (this.losIgnoringFoliage(eye, e.add(0.0D, 1.0D, 0.0D))) watched++;
                Vec3 doorEye = e.add(0.0D, 1.6D, 0.0D);
                if (this.rayClear(doorEye, chest) || this.rayClear(doorEye, eye)) hiddenFromDoors = false;
            }
            if (watched == 0 && requireWatch) continue;                  // must be able to watch a way out
            boolean hiddenFromQuarry = !this.rayClear(quarryEye, chest) && !this.rayClear(quarryEye, eye);
            double tier = (hiddenFromQuarry ? 100.0D : 0.0D) + (hiddenFromQuarry && hiddenFromDoors ? 100.0D : 0.0D);
            double score = tier + watched * 20.0D + this.coverAround(stand, 3, 6) - Math.abs(r - 32.0D) * 0.8D
                    - stand.distanceTo(this.position()) * 0.15D + this.random.nextDouble();
            spots.add(stand);
            scores.add(score);
        }
        // best first - but only somewhere it can actually WALK to (a ledge, a ravine or water in the way: next best)
        for (int tries = 0; tries < 6 && !spots.isEmpty(); tries++) {
            int bi = 0;
            for (int i = 1; i < scores.size(); i++) if (scores.get(i) > scores.get(bi)) bi = i;
            Vec3 stand = spots.remove(bi);
            scores.remove(bi);
            if (this.canWalkTo(stand)) return stand;
            ModLog.debug("{} ambush spot {} rejected: no path there", ModLog.who(this), ModLog.pos(stand));
        }
        return null;
    }

    /** Is there a complete path from here to {@code pos} (within its follow range)? */
    public boolean canWalkTo(Vec3 pos) {
        Path path = this.getNavigation().createPath(BlockPos.containing(pos), 1);
        return path != null && path.canReach();
    }

    /**
     * Couldn't get to its hiding spot (no path / stuck): choose another one, away from the failed one.
     * Returns false once it has tried a few times.
     */
    public boolean repickAmbushSpot() {
        if (this.ambushSpot == null || this.ambushQuarry == null || this.ambushHidingSpot == null || ++this.ambushRepicks > 3) return false;
        Vec3 failed = this.ambushSpot;
        Vec3 spot = this.findAmbushSpot(this.ambushExits, this.ambushHidingSpot, this.ambushQuarry.getEyePosition(),
                this.ambushRequireWatch, failed);
        if (spot == null) return false;
        ModLog.info("{} can't get to its hiding spot {} - picks another: {}", ModLog.who(this), ModLog.pos(failed), ModLog.pos(spot));
        this.ambushSpot = spot;
        return true;
    }

    /** Can this player see its body from where they are (no matter where they look)? */
    public boolean inSightOf(Player player) {
        Vec3 body = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
        return this.rayClear(player.getEyePosition(), body) || this.rayClear(player.getEyePosition(), this.headCenter());
    }

    /**
     * Does this player make it out despite the camouflage? Fully blended in, only by looking straight at it
     * (within ~20 degrees) from closer than 40 blocks; while the skin is still changing, a glance its way is enough.
     */
    public boolean isSpottedThroughCamo(Player player) {
        if (!this.isFullyCamouflaged()) return this.isWatchedBy(player);
        Vec3 body = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = body.subtract(player.getEyePosition());
        if (to.lengthSqr() > 40.0D * 40.0D || to.lengthSqr() < 1.0E-4D) return false;
        if (player.getViewVector(1.0F).normalize().dot(to.normalize()) < 0.94D) return false;
        return this.rayClear(player.getEyePosition(), body) || this.rayClear(player.getEyePosition(), this.headCenter());
    }

    /** Is this player looking at it right now (in their field of view, with a clear line of sight)? */
    public boolean isWatchedBy(Player player) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 body = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = body.subtract(player.getEyePosition());
        if (to.lengthSqr() < 1.0E-4D || view.dot(to.normalize()) < 0.5D) return false;     // ~60 degrees around their gaze
        return this.rayClear(player.getEyePosition(), body) || this.rayClear(player.getEyePosition(), this.headCenter());
    }

    /**
     * Watching the exit from its hiding place it KNOWS where to look: it spots the quarry stepping out whatever the
     * light (peering through leaves), within 64 blocks (32 if sneaking), inside a wide cone.
     */
    public boolean spotsFromAmbush(Player quarry) {
        if (!this.isOutdoors(quarry)) return false;
        double range = HearingRules.sneaking(quarry) ? 32.0D : 64.0D;
        Vec3 eye = this.eyePoint();
        if (eye.distanceToSqr(quarry.getEyePosition()) > range * range) return false;
        if (!this.inViewCone(quarry, 85.0F)) return false;
        return this.losIgnoringFoliage(eye, quarry.getEyePosition())
                || this.losIgnoringFoliage(eye, quarry.position().add(0.0D, quarry.getBbHeight() * 0.5D, 0.0D));
    }

    /** Line of sight that looks through leaves (it peers out of the foliage) but not through solid blocks. */
    public boolean losIgnoringFoliage(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        int steps = Math.max(1, (int) (len / 0.3D));
        BlockPos last = null;
        for (int i = 1; i < steps; i++) {
            BlockPos p = BlockPos.containing(from.add(d.scale(i / (double) steps)));
            if (p.equals(last)) continue;
            last = p;
            BlockState st = this.level().getBlockState(p);
            if (!st.getCollisionShape(this.level(), p).isEmpty() && !st.is(BlockTags.LEAVES)) return false;
        }
        return true;
    }

    public boolean isAmbushing() {
        return this.ambushSpot != null;
    }

    /** In position and lying in wait (it pushes through foliage on the way there, but never once it is hiding). */
    public void setAmbushWaiting(boolean waiting) {
        if (waiting && !this.ambushWaiting) ModLog.info("{} in position, lying in wait (silent)", ModLog.who(this));
        this.ambushWaiting = waiting;
    }

    @Nullable
    public Player getAmbushQuarry() {
        return this.ambushQuarry;
    }

    @Nullable
    public Vec3 getAmbushSpot() {
        return this.ambushSpot;
    }

    public List<Vec3> getAmbushExits() {
        return this.ambushExits;
    }

    public int getAmbushMax() {
        return this.ambushMax;
    }

    /** Quarry stepped out: strike (the hunt goal opens with an explosive ambush charge). */
    public void strikeFromAmbush(LivingEntity victim) {
        this.strikeFromAmbush(victim, STRIKE_BURST);
    }

    /** It burst out of cover: snarl and charge (the hunt opens with the ambush charge). */
    public static final int STRIKE_BURST = 0;
    /** It was seen and revealed itself: it roars, then charges. */
    public static final int STRIKE_REVEALED = 1;
    /** The quarry came out but never looked its way: the camouflage drops and it stalks it like any hunt. */
    public static final int STRIKE_STALK = 2;

    public void strikeFromAmbush(LivingEntity victim, int mode) {
        ModLog.info("{} STRIKES FROM AMBUSH at {} ({})", ModLog.who(this), ModLog.who(victim),
                mode == STRIKE_REVEALED ? "revealed itself - roars and charges" : mode == STRIKE_STALK ? "stalks" : "bursts out");
        this.ambushStrike = mode != STRIKE_STALK;
        this.ambushRevealed = mode == STRIKE_REVEALED;
        this.setRevealing(false);
        this.ambushWaiting = false;
        if (this.ignoredTarget == victim) this.ignoredTarget = null;
        this.setCamouflaged(false);
        this.setStalking(false);
        this.ambushSpot = null;
        this.ambushQuarry = null;
        this.ambushHidingSpot = null;
        this.ambushExits.clear();
        this.setTarget(victim);
    }

    public boolean consumeAmbushStrike() {
        boolean strike = this.ambushStrike;
        this.ambushStrike = false;
        return strike;
    }

    /** Hunt goal: did the ambush end with the reveal (so the hunt opens with a roar)? (consumed) */
    public boolean consumeAmbushRevealed() {
        boolean r = this.ambushRevealed;
        this.ambushRevealed = false;
        return r;
    }

    public void endAmbush() {
        this.ambushWaiting = false;
        if (this.ambushSpot == null) return;     // not lying in ambush (a stalk's camouflage is the hunt goal's business)
        ModLog.info("{} ambush ended", ModLog.who(this));
        this.ambushSpot = null;
        this.ambushQuarry = null;
        this.ambushHidingSpot = null;
        this.ambushExits.clear();
        this.glanceTicks = 0;
        this.setRevealing(false);
        this.setCamouflaged(false);
        this.setStalking(false);
    }

    /** Ambusher heard something elsewhere: just a glance (head turn) - which can be your chance to slip out. */
    @Nullable
    public Vec3 getGlance() {
        return this.glanceTicks > 0 ? this.glancePos : null;
    }

    // =========================================================================== multipart hitboxes & body collision

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
    }

    /** Moves a hitbox part (adult offsets in blocks) - for a species with a differently proportioned body. */
    protected void placePart(String name, float forward, float up) {
        for (IndominusPart part : this.parts) {
            if (part.name.equals(name)) {
                part.forward = forward;
                part.up = up;
            }
        }
    }

    /**
     * Does a rider sit on it (the riding pose)? Fliers that carry their prey in their talons say no. No @Override: on
     * NeoForge / Forge this also overrides their entity extension's shouldRiderSit (same name and default); on Fabric a
     * small client mixin asks it (fabric module, LivingEntityRendererMixin).
     */
    public boolean shouldRiderSit() {
        return true;
    }

    /** Can the rider hit / use it (NeoForge / Forge picking; a snatched player struggling). Same pattern as shouldRiderSit. */
    public boolean canRiderInteract() {
        return false;
    }

    @Override
    public PartEntityBase<?>[] partEntities() {
        return this.parts;
    }

    /** Position of a body point (adult offsets, scaled), following the body yaw; the head also follows the head yaw. */
    private Vec3 bodyPoint(double x, double y, double z, float bodyYaw, float forward, float up, float headTurn) {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = (bodyYaw + headTurn) * Mth.DEG_TO_RAD;
        return new Vec3(x - Mth.sin(yaw) * forward * s, y + up * s, z + Mth.cos(yaw) * forward * s);
    }

    private float headTurn() {
        return Mth.clamp(Mth.wrapDegrees(this.yHeadRot - this.yBodyRot), -60.0F, 60.0F) * 0.35F;
    }

    /** Box the head occupies if the body stood at (x, y, z) facing bodyYaw. */
    private AABB headBoxAt(double x, double y, double z, float bodyYaw) {
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 c = this.bodyPoint(x, y, z, bodyYaw, this.head.forward, this.head.up, this.headTurn());
        double hw = 1.0D * s;
        return new AABB(c.x - hw, c.y, c.z - hw, c.x + hw, c.y + 1.8D * s, c.z + hw);
    }

    /**
     * Where the jaws can get to for a target: the neck arcs down so the snout drops to the target's height (down to
     * the ground for small prey like a cat or a chicken), coming back toward the body a little as it dips.
     */
    public Vec3 snoutToward(LivingEntity target) {
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 h = this.headCenter();
        double low = this.getY() + 0.4D * s;
        double y = Mth.clamp(target.getY() + target.getBbHeight() * 0.5D, low, h.y);
        double dip = (h.y - y) / Math.max(0.01D, h.y - low);
        float yaw = (this.yBodyRot + this.headTurn()) * Mth.DEG_TO_RAD;
        double pull = 1.5D * s * dip;
        return new Vec3(h.x + Mth.sin(yaw) * pull, y, h.z - Mth.cos(yaw) * pull);
    }

    /** Would a bite started now land? (same test the hit frame uses) */
    public boolean canBite(LivingEntity target) {
        return this.inArc(target, 7.5D, 45.0F, false) && this.jawsReach(target, 3.2D);
    }

    /** Would a claw swipe land? (in the arc, and the hands have a clear path) */
    public boolean canClaw(LivingEntity target) {
        return this.inArc(target, 6.5D, 60.0F, false) && this.clawsReachDown(target) && this.strikeClear(this.clawPoint(), target);
    }

    /** The arms are short: they can't rake something lying flat on the ground (that gets bitten or stomped). */
    private boolean clawsReachDown(LivingEntity target) {
        return target.getBoundingBox().maxY >= this.clawPoint().y - 2.2D * this.sizeScale() / MODEL_SCALE;
    }

    /** Would a stomp land (something right under it, with a clear path from its feet)? */
    public boolean canStomp(LivingEntity target) {
        return target.getBoundingBox().intersects(this.stompArea()) && this.inArc(target, 4.5D, 180.0F, false)
                && this.strikeClear(this.position().add(0.0D, 0.6D, 0.0D), target);
    }

    /** Where the hit frames look for victims - attack checks use the same boxes, so an attack never starts in vain. */
    private AABB stompArea() {
        double size = this.sizeScale() / MODEL_SCALE;
        return this.getBoundingBox().inflate(4.0D * size, 1.0D, 4.0D * size);
    }

    private AABB whipArea() {
        double size = this.sizeScale() / MODEL_SCALE;
        // the tail sweeps from about knee to hip height: a little below the feet up to above the back
        return this.getBoundingBox().inflate(10.0D * size, 0.0D, 10.0D * size).expandTowards(0.0D, -2.0D * size, 0.0D);
    }

    /** Would a tail whip land on something behind it? */
    public boolean canWhip(LivingEntity target) {
        return target.getBoundingBox().intersects(this.whipArea()) && this.inArc(target, 10.0D, 75.0F, true)
                && this.strikeClear(this.bodyPoint(this.getX(), this.getY(), this.getZ(), this.yBodyRot, -4.5F, 3.0F, 0.0F), target);
    }

    private Vec3 clawPoint() {
        return this.bodyPoint(this.getX(), this.getY(), this.getZ(), this.yBodyRot, 3.2F, 2.6F, 0.0F);
    }

    /** Can the jaws (or the head, for a headbutt) physically reach the target, with nothing solid in the way? */
    private boolean jawsReach(LivingEntity target, double reach) {
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 head = this.headCenter();
        Vec3 snout = this.snoutToward(target);
        return distToBox(snout, target.getBoundingBox()) < reach * s
                && (snout.distanceToSqr(head) < 0.01D || this.rayClear(head, snout))   // the head can dip down there
                && this.strikeClear(snout, target);
    }

    /** Head (snout) centre - where bites and headbutts strike from, and where its eyes are. */
    public Vec3 headCenter() {
        return this.bodyPoint(this.getX(), this.getY(), this.getZ(), this.yBodyRot, this.head.forward, this.head.up + 0.9F, this.headTurn());
    }

    private void tickParts() {
        float s = this.sizeScale() / MODEL_SCALE;
        float turn = this.headTurn();
        for (IndominusPart part : this.parts) {
            part.setScale(s);
            double ox = part.getX();
            double oy = part.getY();
            double oz = part.getZ();
            boolean headish = part == this.head;
            Vec3 p = this.bodyPoint(this.getX(), this.getY(), this.getZ(), this.yBodyRot, part.forward, part.up, headish ? turn : 0.0F);
            part.setPos(p.x, p.y, p.z);
            part.xo = ox;
            part.yo = oy;
            part.zo = oz;
            part.xOld = ox;
            part.yOld = oy;
            part.zOld = oz;
        }
    }

    /**
     * Body collision for a 16-block animal with a 2.6-block hitbox: the HEAD cannot be pushed into walls. Moves that
     * would put it inside blocks are cancelled (leaves / smashable blocks are broken first where allowed), so it
     * can't poke its head through the wall of your house.
     */
    @Override
    public void move(MoverType type, Vec3 delta) {
        if (type == MoverType.SELF && !this.level().isClientSide() && this.isAlive() && !this.isBaby() && this.usesHeadCollision() && this.backUpTicks > 0) {
            // wedged (head against a wall, no room to turn): take a step back first, whatever the legs wanted
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            delta = new Vec3(Mth.sin(yaw) * 0.12D, delta.y, -Mth.cos(yaw) * 0.12D);
        } else if (type == MoverType.SELF && !this.level().isClientSide() && this.isAlive() && !this.isBaby()
                && this.usesHeadCollision() && delta.horizontalDistanceSqr() > 1.0E-7D && !this.locomotion().isLeaping()) {
            AABB now = this.headBoxAt(this.getX(), this.getY(), this.getZ(), this.yBodyRot);
            AABB next = this.headBoxAt(this.getX() + delta.x, this.getY() + Math.max(0.0D, delta.y), this.getZ() + delta.z, this.yBodyRot);
            if (this.headClear(now) && !this.headClear(next)) {
                this.clearHeadSpace(next);
                if (!this.headClear(next)) delta = new Vec3(0.0D, delta.y, 0.0D);
            }
        }
        super.move(type, delta);
    }

    /** Turning would swing the head into a wall: undo the turn (server, once per tick). */
    /**
     * Room for the head here - or just above (it lifts its neck to climb a hillside or look over a low wall).
     * Solid blocks at head height (house walls, cliffs) still stop it.
     */
    private boolean headClear(AABB box) {
        if (this.level().noCollision(this, box)) return true;
        float s = this.sizeScale() / MODEL_SCALE;
        return this.level().noCollision(this, box.move(0.0D, 1.5D * s, 0.0D));
    }

    private void keepHeadOutOfWalls() {
        if (this.backUpTicks > 0) this.backUpTicks--;
        if (this.isBaby() || !this.isAlive() || !this.usesHeadCollision()) {
            this.lastGoodYaw = this.yBodyRot;
            return;
        }
        AABB box = this.headBoxAt(this.getX(), this.getY(), this.getZ(), this.yBodyRot);
        if (this.headClear(box)) {
            this.lastGoodYaw = this.yBodyRot;
            if (this.headBlockedTicks > 0) this.headBlockedTicks--;
            return;
        }
        this.clearHeadSpace(box);
        if (this.headClear(box) || Float.isNaN(this.lastGoodYaw)) {
            this.lastGoodYaw = this.yBodyRot;
            return;
        }
        AABB back = this.headBoxAt(this.getX(), this.getY(), this.getZ(), this.lastGoodYaw);
        if (this.headClear(back)) {
            this.yBodyRot = this.lastGoodYaw;
            this.setYRot(this.lastGoodYaw);
            this.yHeadRot = Mth.clamp(this.yHeadRot, this.lastGoodYaw - 60.0F, this.lastGoodYaw + 60.0F);
            // it keeps wanting to turn and can't (nose in a corner / against a house): back off a step
            if (++this.headBlockedTicks >= 8 && this.backUpTicks <= 0) {
                ModLog.debugThrottled(this, "backup", 100, "{} head wedged against a wall - backs up to turn", ModLog.who(this));
                this.backUpTicks = 10;
                this.headBlockedTicks = 0;
                // and its next path keeps its head off whatever it hit
                this.locomotion().markObstacleAhead();
                if (this.getNavigation() instanceof DinoNavigation nav) nav.forceRepath();
            }
        }
    }

    /** Leaves (breakLeaves) and, while hunting / charging, weak smashable blocks in the head's way are broken. */
    private void clearHeadSpace(AABB box) {
        if (this.ambushWaiting || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        boolean leaves = this.breaksLeaves() && this.locomotion().crashAllowed();
        boolean smash = IndominusConfig.smashBlocks() && (this.isCharging() || this.getTarget() != null);
        if (!leaves && !smash) return;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.isAir()) continue;
            boolean isLeaves = state.is(BlockTags.LEAVES) || state.is(com.prehistoricreborn.entity.locomotion.McTerrain.CRASHABLE);
            if (isLeaves && leaves || !isLeaves && smash && state.is(this.smashableTag())) this.level().destroyBlock(pos, true, this);
        }
    }

    /** A hit on one of the part hitboxes: head x1.25 (weak spot), tail x0.75. */
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        return this.hurt(source, amount * part.damageScale);
    }

    /**
     * Can a blow from {@code origin} actually reach the entity? Needs a clear, wall-free path to its eyes or chest:
     * nothing is ever hit through a wall, floor or closed door.
     */
    public boolean strikeClear(Vec3 origin, Entity e) {
        return this.rayClear(origin, e.getEyePosition()) || this.rayClear(origin, e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D));
    }

    // =========================================================================== Citadel: IAnimatedEntity

    @Override
    public int getAnimationTick() {
        return this.animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return this.animation;
    }

    @Override
    public void setAnimation(Animation animation) {
        this.animation = animation == null ? IAnimatedEntity.NO_ANIMATION : animation;
    }

    @Override
    public Animation[] getAnimations() {
        return IndominusAction.BODY_ANIMATIONS;
    }

    /** Sync through the matching action's vanilla entity event (replaces Citadel's AnimationMessage packet). */
    @Override
    public void broadcastAnimation(int index) {
        IndominusAction action = IndominusAction.fromAnimation(IndominusAction.BODY_ANIMATIONS[index]);
        if (action != null) this.level().broadcastEntityEvent(this, action.eventId());
    }

    /** Progress 0..1 of a keyframed action on this entity's animation channel, or -1 if it is not playing. */
    public float keyframeProgress(IndominusAction action, float partialTick) {
        if (this.animation != action.animation) return -1.0F;
        return Mth.clamp((this.animationTick + partialTick) / action.duration, 0.0F, 1.0F);
    }

    // =========================================================================== Citadel: entity properties

    @Override
    public CompoundTag getEntityDataTag() {
        //#if MC >= 12109
        //$$ if (this.level().isClientSide()) {          // (the client has the personality only)
        //$$     CompoundTag t = new CompoundTag();
        //$$     t.putFloat(PROP_BOLDNESS, this.entityData.get(DATA_BOLDNESS));
        //$$     t.putFloat(PROP_CURIOSITY, this.entityData.get(DATA_CURIOSITY));
        //$$     return t;
        //$$ }
        //$$ return this.entityDataTag;
        //#else
        return this.entityData.get(DATA_PROPERTIES);
        //#endif
    }

    @Override
    public void setEntityDataTag(CompoundTag nbt) {
        //#if MC >= 12109
        //$$ this.entityDataTag = nbt.copy();
        //$$ if (nbt.contains(PROP_BOLDNESS)) this.entityData.set(DATA_BOLDNESS, nbt.getFloatOr(PROP_BOLDNESS, 0.5F));
        //$$ if (nbt.contains(PROP_CURIOSITY)) this.entityData.set(DATA_CURIOSITY, nbt.getFloatOr(PROP_CURIOSITY, 0.5F));
        //#else
        this.entityData.set(DATA_PROPERTIES, nbt.copy());
        //#endif
    }

    /** 0 = timid (startles easily, prefers threat displays), 1 = bold. Synced; shapes behaviour and body language. */
    public float getBoldness() {
        return EntityDataTag.getFloat(this, PROP_BOLDNESS, 0.5F);
    }

    /** 0 = incurious, 1 = very curious (investigates sounds, tilts its head more). Synced. */
    public float getCuriosity() {
        return EntityDataTag.getFloat(this, PROP_CURIOSITY, 0.5F);
    }

    /** Health / damage / armor from the config (so they can be tuned without a rebuild); applied once per load. */
    private void applyConfigStats() {
        this.statsApplied = true;
        ModLog.debug("{} stats from config: maxHealth={} attackDamage={} armor={}", ModLog.who(this), this.maxHealthConfig(),
                this.attackDamageConfig(), this.armorConfig());
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getBaseValue() != this.maxHealthConfig()) {
            float fraction = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
            health.setBaseValue(this.maxHealthConfig());
            // (an animal saved mid-death stays dead: never "heal" a 0-health one back to 1)
            if (!this.isDeadOrDying()) this.setHealth(Math.max(1.0F, fraction * this.getMaxHealth()));
        }
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) damage.setBaseValue(this.attackDamageConfig());
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        if (armor != null) armor.setBaseValue(this.armorConfig());
        // saved animals keep their old base values: bring the path-finding range up to date
        AttributeInstance follow = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null && follow.getBaseValue() < FOLLOW_RANGE) follow.setBaseValue(FOLLOW_RANGE);
        AttributeInstance fall = this.getAttribute(Attributes.SAFE_FALL_DISTANCE);
        if (fall != null && fall.getBaseValue() < SAFE_FALL) fall.setBaseValue(SAFE_FALL);
    }

    private void ensurePersonality() {
        CompoundTag tag = this.getEntityDataTag();
        if (!tag.contains(PROP_BOLDNESS) || !tag.contains(PROP_CURIOSITY)) {
            CompoundTag copy = tag.copy();
            if (!copy.contains(PROP_BOLDNESS)) copy.putFloat(PROP_BOLDNESS, this.random.nextFloat());
            if (!copy.contains(PROP_CURIOSITY)) copy.putFloat(PROP_CURIOSITY, this.random.nextFloat());
            this.setEntityDataTag(copy);
        }
        this.personalityReady = true;
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) this.keepHeadOutOfWalls();
        super.aiStep();
        if (!this.level().isClientSide() && this.isAlive() && this.horizontalCollision && !this.isBaby()
                && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            this.smashThrough();
        }
    }

    /**
     * Pushes through foliage (always, if breakLeaves) and - while charging or chasing - smashes weak blocks in the
     * #prehistoricreborn:indominus_smashable tag (glass, panes, wooden fences, gates and doors by default).
     * Only blocks from knee height up are touched, never the ground it stands on.
     */
    private void smashThrough() {
        if (this.ambushWaiting) return;                     // lying in wait: never give itself away
        boolean leaves = this.breaksLeaves() && this.locomotion().crashAllowed();
        boolean smash = IndominusConfig.smashBlocks() && (this.isCharging() || this.getTarget() != null);
        if (!leaves && !smash) return;
        AABB box = this.getBoundingBox().inflate(0.4D, 0.0D, 0.4D);
        int minY = Mth.floor(this.getY() + 0.5D);
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), minY, Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.isAir()) continue;
            boolean isLeaves = state.is(BlockTags.LEAVES) || state.is(com.prehistoricreborn.entity.locomotion.McTerrain.CRASHABLE);
            if (isLeaves && leaves || !isLeaves && smash && state.is(this.smashableTag())) {
                if (this.level().destroyBlock(pos, true, this) && ++broken >= 12) break;
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        if (this.level() instanceof ServerLevel sl) this.dailyReproduction(sl);
        super.customServerAiStep();
        this.locomotion().tick();                 // leaps, getting unstuck, crashing through plants (before the move control)
        if (this.actionLock > 0) this.actionLock--;
        if (this.snapCooldown > 0) this.snapCooldown--;
        if (this.startleCooldown > 0) this.startleCooldown--;
        if (this.snarlCooldown > 0) this.snarlCooldown--;
        if (this.huntCooldown > 0) this.huntCooldown--;
        if (this.threatCooldown > 0) this.threatCooldown--;
        if (this.reactionCooldown > 0) this.reactionCooldown--;
        this.hunger++;
        this.thirst++;
        this.tickStealth();
        this.tickPreyFlight();
        this.tickFlight();
        this.tickStamina();
        this.tickSearch();
        this.tickTouch();
        if (this.killSpot != null && --this.killSpotTicks <= 0) this.killSpot = null;   // scavengers got it
        if (this.glanceTicks > 0) this.glanceTicks--;
        this.swimTicks = this.isSwimmingDeep() ? this.swimTicks + 1 : 0;
        boolean wading = this.swimTicks == 0 && this.isInWater() && this.getFluidHeight(FluidTags.WATER) > Math.min(0.5D, this.getBbHeight() * 0.25D);
        this.wadeIdleTicks = wading && this.getTarget() == null && this.getNavigation().isDone() && !this.isActionLocked()
                ? this.wadeIdleTicks + 1 : 0;
        if (this.isInWater() && ModLog.tracing()) {
            ModLog.debugThrottled(this, "inwater", 100, "{} in water: fluid {} swim {} wadeIdle {} nav {} wanted {} zza {} ground {} target {} locked {} hcol {} vcol {} boxY {} haul {} yaw {} want {} next {}",
                    ModLog.who(this), String.format("%.2f", this.getFluidHeight(FluidTags.WATER)), this.swimTicks, this.wadeIdleTicks,
                    this.getNavigation().isInProgress(), this.getMoveControl().hasWanted(), String.format("%.2f", this.zza), this.onGround(),
                    this.getTarget() != null, this.isActionLocked(), this.horizontalCollision, this.verticalCollision,
                    String.format("%.2f", this.getBoundingBox().minY - this.getY()), this.swimState().haulActive(),
                    String.format("%.0f", this.getYRot()),
                    String.format("%.1f,%.1f,%.1f", this.getMoveControl().getWantedX(), this.getMoveControl().getWantedY(), this.getMoveControl().getWantedZ()),
                    this.getNavigation().getPath() == null || this.getNavigation().getPath().isDone() ? "-" : this.getNavigation().getPath().getNextNodePos().toShortString());
        }
        SwimController.serverTick(this);

        // ---- slow natural healing; much faster resting in shelter. Starving animals don't heal.
        if (this.getHealth() < this.getMaxHealth() && this.hunger < 12000 && this.getTarget() == null) {
            int every = this.sheltered ? 20 : 100;
            if (this.tickCount % every == 0) this.heal(1.0F);
        }

        // ---- never keep a dead / removed / creative target (it would leave it deaf: onHeard ignores sounds while hunting)
        LivingEntity current = this.getTarget();
        if (current != null && (!current.isAlive() || current.isRemoved()
                || current instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
        }

        // ---- triumphant roar after a kill
        if (this.victoryRoarTicks > 0 && --this.victoryRoarTicks == 0 && this.getTarget() == null && !this.isActionLocked()) {
            this.playAction(IndominusAction.ROAR);
        }

        // ---- state watchdog: a goal-owned state whose goal stopped (reload, interrupted goal) never sticks
        IndominusState owned = this.getBehaviourState();
        if (owned != IndominusState.IDLE && owned != IndominusState.ALERT && owned != IndominusState.SUBMIT
                && this.tickCount - this.lastStateClaim > (owned == IndominusState.SLEEP ? 100 : 60)) {
            if (owned == IndominusState.SLEEP) {
                this.wakeUp();
            } else {
                this.setBehaviourState(IndominusState.IDLE);
                if (owned == IndominusState.REST || owned == IndominusState.NEST) this.playAction(IndominusAction.GET_UP);
            }
        }

        // ---- attack hit frame, timed by the Citadel animation tick
        if (this.pendingAttack != null) {
            if (this.animation != this.pendingAttack.animation) {
                this.pendingAttack = null;            // interrupted by another body animation
                this.pendingTarget = null;
            } else if (this.animationTick >= this.pendingAttack.hitTick) {
                this.resolveAttack(this.pendingAttack, this.pendingTarget);
                this.pendingAttack = null;
                this.pendingTarget = null;
            }
        }

        // ---- alert decays into a calm settle
        IndominusState state = this.getBehaviourState();
        if (state == IndominusState.ALERT) {
            if (this.getTarget() != null) {
                this.setBehaviourState(IndominusState.IDLE);
            } else if (--this.alertTicks <= 0) {
                this.setBehaviourState(IndominusState.IDLE);
                this.setAlertLevel(0.0F);
                this.investigate = false;
                this.endSearch();
                this.playAction(IndominusAction.CALM_SETTLE);
            } else {
                this.setAlertLevel(this.getAlertLevel() - 0.004F);
            }
        } else if (this.getAlertLevel() > 0.0F && this.getTarget() == null) {
            this.setAlertLevel(this.getAlertLevel() - 0.02F);
        }
        if (this.getTarget() != null && this.getAlertLevel() < 0.6F) this.setAlertLevel(0.6F);

        // ---- shake water off after leaving it
        if (this.isInWater()) {
            this.wetTicks = 40;
        } else if (this.wetTicks > 0 && --this.wetTicks == 1 && this.onGround() && this.getTarget() == null
                && !this.isActionLocked() && this.getBehaviourState() == IndominusState.IDLE) {
            this.playAction(IndominusAction.SHAKE);
        }

        // ---- submission timer
        if (this.submitTicks > 0 && --this.submitTicks <= 0 && state == IndominusState.SUBMIT) {
            this.endSubmit();
        }

        // ---- defend the nest
        if (this.nestPos != null && this.tickCount % 20 == 0) this.guardNest();
    }

    // =========================================================================== combat

    /** Start an attack animation; damage is dealt on its hit frame if the target is still in reach. */
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (!action.isAttack() || this.pendingAttack != null) return;
        ModLog.debug("{} attack {} at {} (dist {})", ModLog.who(this), action, ModLog.who(target), ModLog.num(this.distanceTo(target), 1));
        this.playAction(action);
        this.pendingAttack = action;
        this.pendingTarget = target;
    }

    public boolean isAttacking() {
        return this.pendingAttack != null;
    }

    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        ModLog.debug("{} {} hit frame (target {})", ModLog.who(this), action, ModLog.who(target));
        float size = this.sizeScale() / MODEL_SCALE;
        switch (action) {
            case BITE -> {
                // the jaws must actually reach it, with nothing solid in between
                if (target != null && target.isAlive() && this.inArc(target, 7.5D, 45.0F, false)
                        && this.jawsReach(target, 3.2D) && this.doHurtTarget(target)) {
                    this.checkKill(target);
                }
            }
            case CLAW_SWIPE -> this.hurtAll(this.getBoundingBox().inflate(6.5D * size, 2.0D, 6.5D * size), 6.5D, 60.0F, false, 0.75F, 1.0F,
                    this.clawPoint());
            case TAIL_WHIP -> this.hurtAll(this.whipArea(), 10.0D, 75.0F, true, 0.8F, 2.2F,
                    this.bodyPoint(this.getX(), this.getY(), this.getZ(), this.yBodyRot, -4.5F, 3.0F, 0.0F));
            case STOMP -> {
                this.hurtAll(this.stompArea(), 4.5D, 180.0F, false, 1.0F, 0.6F,
                        this.position().add(0.0D, 0.6D, 0.0D));
                // the slam: the heavy footfall, loud and deep, with a ravager-stomp crunch under it
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.INDOMINUS_STEP.get(), this.getSoundSource(), 3.0F, 0.7F);
                SoundEvent thud = VanillaSounds.get(VanillaSounds.RAVAGER_STEP);
                if (thud != null) {
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), thud, this.getSoundSource(), 1.5F, 0.45F);
                }
            }
            case HEADBUTT -> {
                if (target != null && target.isAlive() && this.inArc(target, 8.0D, 50.0F, false) && this.jawsReach(target, 3.5D)) {
                    this.hurtOne(target, 1.2F, 3.0F);
                    target.push(0.0D, 0.45D, 0.0D);
                }
            }
            default -> { }
        }
    }

    private static double distToBox(Vec3 p, AABB b) {
        double dx = Math.max(0.0D, Math.max(b.minX - p.x, p.x - b.maxX));
        double dy = Math.max(0.0D, Math.max(b.minY - p.y, p.y - b.maxY));
        double dz = Math.max(0.0D, Math.max(b.minZ - p.z, p.z - b.maxZ));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private void checkKill(LivingEntity victim) {
        if (!victim.isDeadOrDying()) return;
        ModLog.info("{} KILLED {}", ModLog.who(this), ModLog.who(victim));
        if (victim instanceof Player || victim instanceof AbstractVillager || victim.getBbWidth() > 1.2F) this.victoryRoarTicks = 30;
        if (HearingRules.isFoodAnimal(victim)) {
            this.killSpot = victim.position();                   // goes back to feed on the carcass (IndominusEatGoal)
            this.killSpotTicks = 2400;
            this.shareKillWithYoung(victim.position());
        }
    }

    /**
     * A hatchling can't hunt ({@link #canHunt}): the wild young of its kind nearby come to feed at the kill
     * (IndominusEatGoal, as on their own kill) - as well as on the meat the prey dropped.
     */
    private void shareKillWithYoung(Vec3 carcass) {
        if (this.isBaby() || this.isHerbivore()) return;
        for (IndominusRex young : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(24.0D),
                r -> r.isBaby() && r.isAlive() && this.isSameSpecies(r) && r.getKillSpot() == null
                        && !com.prehistoricreborn.entity.ecology.FoodChain.isOwned(r))) {
            young.scavengeAt(carcass);
            ModLog.debug("{} comes to feed at {}'s kill", ModLog.who(young), ModLog.who(this));
        }
    }

    @Nullable
    public Vec3 getKillSpot() {
        return this.killSpot;
    }

    /** Scavenging (the V-Rex): treat another animal's carcass as a kill to go and feed on (IndominusEatGoal). */
    public void scavengeAt(Vec3 carcass) {
        this.killSpot = carcass;
        this.killSpotTicks = 1800;
    }

    /** Driven off its kill (a Hyaenodon pack's mobbing): it gives the carcass up and stops going back to it. */
    public void abandonKill() {
        this.killSpot = null;
        this.killSpotTicks = 0;
    }

    /** Fed on a kill: hunger gone, and a big heal (a hurt Indominus hunts for exactly this). */
    public void onAteCarcass() {
        ModLog.info("{} fed on its kill (heals)", ModLog.who(this));
        this.killSpot = null;
        this.onAte();
        this.heal(this.getMaxHealth() * 0.25F);
    }

    /** End of a missed charge: momentum carries it on a little (skid). */
    public void skidForward(double strength) {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(yaw) * strength, 0.0D, Mth.cos(yaw) * strength));
    }

    // ---------------------------------------------------------------- stamina (sprinting / charging)

    private float maxStamina() {
        return 180.0F + 100.0F * this.getBoldness();
    }

    public void useStamina(float amount) {
        if (this.stamina < 0.0F) this.stamina = this.maxStamina();
        this.stamina = Math.max(0.0F, this.stamina - amount);
        this.usedStamina = true;
        if (this.stamina <= 0.0F && !this.exhausted) {
            this.exhausted = true;
            this.setCharging(false);
        }
    }

    public boolean isExhausted() {
        return this.exhausted;
    }

    private void tickStamina() {
        float max = this.maxStamina();
        if (this.stamina < 0.0F) this.stamina = max;
        if (!this.usedStamina) this.stamina = Math.min(max, this.stamina + (this.getTarget() == null ? 1.0F : 0.5F));
        this.usedStamina = false;
        if (this.exhausted && this.stamina >= max * 0.4F) this.exhausted = false;
    }

    /** How fast its wings beat (1 = the Mutadon's; a big pterosaur's long wings beat slower, a small one's faster). */
    public float wingbeatRate() {
        return 1.0F;
    }

    /**
     * A sweeping blow (a tail whip, a stomp, a shockwave, trampling) spares this animal's own people: the player who
     * tamed it (or, for a plant-eater, the one it imprinted on) and that player's tamed animals.
     */
    public boolean sparedBySplash(Entity e) {
        java.util.UUID owner = this instanceof net.minecraft.world.entity.OwnableEntity me ? me.getOwnerUUID() : null;
        if (owner == null) return false;
        if (e.getUUID().equals(owner)) return true;
        return e instanceof net.minecraft.world.entity.OwnableEntity o && owner.equals(o.getOwnerUUID());
    }

    /** Area blow (claws, tail, stomp): hits everything in the arc that the striking body part can physically reach. */
    protected void hurtAll(AABB area, double reach, float halfAngle, boolean behind, float damageMul, float knockback, Vec3 origin) {
        LivingEntity target = this.getTarget();
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && e.isAlive() && (!(e instanceof IndominusRex) || e == target) && (e == target || !this.sparedBySplash(e))
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        boolean claws = origin.equals(this.clawPoint());
        for (LivingEntity e : hits) {
            if (claws && !this.clawsReachDown(e)) continue;
            if (this.inArc(e, reach, halfAngle, behind) && this.strikeClear(origin, e)) this.hurtOne(e, damageMul, knockback);
        }
    }

    protected void hurtOne(LivingEntity target, float damageMul, float knockback) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * damageMul * (this.isBaby() ? 0.15F : 1.0F);
        boolean landed = target.hurt(this.damageSources().mobAttack(this), damage);
        ModLog.debug("{} hits {} for {} ({})", ModLog.who(this), ModLog.who(target), ModLog.num(damage, 1), landed ? "landed" : "blocked / no effect");
        if (landed) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
            target.knockback(knockback, -dx / len, -dz / len);
            this.setLastHurtMob(target);
            this.checkKill(target);
        }
    }

    /** Is the entity within {@code reach} blocks (model-scaled) inside a horizontal arc in front of / behind the body? */
    public boolean inArc(Entity e, double reach, float halfAngleDeg, boolean behind) {
        double size = this.sizeScale() / MODEL_SCALE;
        double dx = e.getX() - this.getX();
        double dz = e.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - e.getBbWidth() * 0.5D;
        if (dist > reach * size) return false;
        if (Math.abs(e.getY() - this.getY()) > 6.0D * size) return false;
        if (dist < 1.5D * size) return true;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + (behind ? 180.0F : 0.0F));
        return Math.abs(diff) <= halfAngleDeg;
    }

    /** Rotate the body toward a point by at most {@code maxStep} degrees (turn-in-place). */
    public void turnBodyToward(double x, double z, float maxStep) {
        float desired = (float) (Mth.atan2(z - this.getZ(), x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = Mth.approachDegrees(this.getYRot(), desired, maxStep);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
    }

    public boolean isFacing(double x, double z, float halfAngle) {
        float desired = (float) (Mth.atan2(z - this.getZ(), x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        return Math.abs(Mth.wrapDegrees(desired - this.yBodyRot)) <= halfAngle;
    }

    public boolean canStartThreatDisplay() {
        return this.threatCooldown <= 0;
    }

    public void markThreatDisplayed() {
        this.threatCooldown = 600;
    }

    /** Damage straight through to the vanilla mob logic, without any of this animal's reactions. */
    protected final boolean rawHurt(DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    /** Hurt while it plays dead (Indoraptor): no flinch, no alarm - the species decides whether it gives itself away. */
    protected boolean hurtWhileFeigning(DamageSource source, float amount) {
        return this.rawHurt(source, amount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isFeigning() && !this.level().isClientSide()) return this.hurtWhileFeigning(source, amount);
        boolean wasSleeping = this.isSleeping();
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide()) {
            ModLog.debug("{} hurt {} by {} ({})", ModLog.who(this), ModLog.num(amount, 1), ModLog.who(source.getEntity()),
                    source.getMsgId());
        }
        // stepping down a ledge too fast: a twinge, not an attack - no flinch, no alarm, stealth and camouflage stay
        boolean trivial = source.is(DamageTypeTags.IS_FALL) && amount < 4.0F && source.getEntity() == null;
        if (result && !this.level().isClientSide() && !this.isDeadOrDying() && !trivial) {
            if (wasSleeping) {
                this.wakeUp();
                this.playAction(IndominusAction.STARTLE);
            } else if (this.reactionCooldown <= 0) {
                IndominusAction reaction = amount >= 30.0F || source.is(DamageTypeTags.IS_EXPLOSION) ? IndominusAction.STAGGER
                        : source.is(DamageTypeTags.IS_PROJECTILE) ? IndominusAction.RECOIL : IndominusAction.FLINCH;
                this.playAction(reaction);
                this.reactionCooldown = reaction == IndominusAction.STAGGER ? 30 : 10;
            }
            IndominusState s = this.getBehaviourState();
            if (s == IndominusState.REST || s == IndominusState.FEED || s == IndominusState.DRINK || s == IndominusState.NEST
                    || s == IndominusState.ALERT) {
                this.setBehaviourState(IndominusState.IDLE);
            }
            // shot from somewhere it can't see: turn toward where it came from
            // hit by something it didn't see: whirl round toward where it came from and look - it only hunts
            // the attacker if it then actually SEES it (IndominusSpotGoal, which is extra quick while alert)
            Entity attacker = source.getEntity();
            if (attacker == null && this.getLastHurtByMob() != null && this.getLastHurtByMob().isAlive()
                    && this.tickCount - this.getLastHurtByMobTimestamp() < 40) {
                // damage with no attacker attached (a harming potion / tipped arrow's magic, a fire it was set on):
                // it was just being attacked - that is who did it
                attacker = this.getLastHurtByMob();
            }
            Vec3 from = attacker != null ? attacker.position() : source.getSourcePosition();
            // a blow at point blank (a sword, an arrow from right beside / under it): it FEELS where it came from
            LivingEntity close = attacker instanceof LivingEntity la && la != this && this.pointBlank(la) ? la : null;
            if (from != null && this.getTarget() == null && this.getBehaviourState() != IndominusState.SUBMIT) {
                this.alertTo(from, 1.0F, 200);
                this.turnBodyToward(from.x, from.z, close != null ? 90.0F : 45.0F);
                this.yHeadRot = this.getYRot();
            }
            this.endAmbush();
            if (this.isCamouflaged()) this.setCamouflaged(false);      // hurt while stalking: the skin flashes back
            boolean badlyHurt = !this.isBaby() && this.getHealth() < this.getMaxHealth() * 0.3F;
            if (attacker instanceof IndominusRex rival && this.isRival(rival)) {
                // a rival's teeth in its hide: it knows exactly where the rival is - fight back, to the death
                if (this.retreating) this.endRetreat();
                if (this.getTarget() != rival) this.setTarget(rival);
            } else if (badlyHurt && this.retreating) {
                this.retreatHits++;
                if (close != null && this.retreatHits >= 3 && !(close instanceof Player p && (p.isCreative() || p.isSpectator())) && !this.sparedBySplash(close)) {
                    // it ran, it hid and it is still being hurt from right beside it: cornered - it turns and fights
                    ModLog.info("{} is CORNERED by {} - turns and fights", ModLog.who(this), ModLog.who(close));
                    if (this.ignoredTarget == close) this.ignoredTarget = null;   // (it had been avoiding this one)
                    this.endRetreat();
                    this.cornered = true;
                    this.felt = close;
                    this.feltTicks = 40;
                    this.setTarget(close);
                } else if (attacker != null) {
                    this.relocateRetreat(attacker);
                }
            } else if (badlyHurt && !this.cornered && !(this.getTarget() instanceof IndominusRex)) {
                this.beginRetreat(attacker);                       // badly hurt: seek shelter and heal
            } else if (close != null) {
                this.feel(close, true);
            } else if (attacker instanceof LivingEntity la && la != this && this.getTarget() != null && this.getTarget() != la
                    && !(this.getTarget() instanceof IndominusRex) && (HearingRules.isFoodAnimal(this.getTarget()) || !this.targetVisible)
                    && this.isHuntable(la)) {
                // attacked while chasing a meal (or something it lost sight of): the attacker is the real fight
                ModLog.info("{} hurt by {} while hunting {} - turns on the attacker", ModLog.who(this), ModLog.who(la),
                        ModLog.who(this.getTarget()));
                LivingEntity prey = this.getTarget();
                if (this.canSee(la, true)) {
                    this.setTarget(la);
                } else {
                    this.setTarget(null);
                    this.alertTo(la.position(), 1.0F, 200);
                    this.turnBodyToward(la.getX(), la.getZ(), 60.0F);
                    this.yHeadRot = this.getYRot();
                }
                this.ignoreTarget(prey, 200);
            }
        }
        return result;
    }

    /**
     * Height of the ground in the column at x/z relative to its feet (blocks, -3..+2): the top of the highest solid,
     * non-leaf block in that window (anything taller is a wall or a trunk, not ground). For the body pitching to
     * slopes (client animation).
     */
    private float groundAt(double px, double pz) {
        int x = Mth.floor(px);
        int z = Mth.floor(pz);
        int baseY = Mth.floor(this.getY());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 2; dy >= -3; dy--) {
            pos.set(x, baseY + dy, z);
            BlockState state = this.level().getBlockState(pos);
            if (state.is(BlockTags.LEAVES)) continue;
            VoxelShape shape = state.getCollisionShape(this.level(), pos);
            if (!shape.isEmpty()) return (float) (baseY + dy + shape.max(Direction.Axis.Y) - this.getY());
        }
        return -3.0F;
    }

    // =========================================================================== touch

    /**
     * Something touching its body - standing under its belly, between its legs, against its flank or tail - or hitting
     * it from right beside it. Eyes aren't everything: a player hiding UNDER it can't stay invisible to it.
     */
    public boolean touching(Entity e) {
        AABB box = e.getBoundingBox();
        float s = this.sizeScale() / MODEL_SCALE;
        // the body box, plus the space under the belly down to a short drop below its feet
        AABB body = this.getBoundingBox().inflate(0.45D * s, 0.0D, 0.45D * s).expandTowards(0.0D, -1.2D * s, 0.0D);
        if (body.intersects(box)) return true;
        if (this.isBaby()) return false;
        for (IndominusPart part : this.parts) {
            if (part.getBoundingBox().inflate(0.3D * s).intersects(box)) return true;
        }
        return false;
    }

    /** Is this point on / right against its own body (main box or any body part)? */
    public boolean onOwnBody(Vec3 p) {
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.getBoundingBox().inflate(1.0D * s).contains(p)) return true;
        if (this.isBaby()) return false;
        for (IndominusPart part : this.parts) {
            if (part.getBoundingBox().inflate(1.0D * s).contains(p)) return true;
        }
        return false;
    }

    /** Close enough that a blow from it is felt, not just heard: within ~8 blocks of its body or its head. */
    public boolean pointBlank(Entity e) {
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.touching(e)) return true;
        if (Math.abs(e.getY() - this.getY()) > 7.0D * s) return false;
        double reach = 8.0D * s;
        return this.distanceToSqr(e) < reach * reach || this.headCenter().distanceToSqr(e.position()) < 4.0D * s * 4.0D * s;
    }

    /** Hunt goal: is the quarry touching it / did it just hit it from point blank (so it knows exactly where it is)? */
    public boolean feels(@Nullable LivingEntity e) {
        return e != null && e == this.felt && this.feltTicks > 0 && e.isAlive();
    }

    /**
     * It felt {@code e} ({@code hit}: e just hurt it from point blank; otherwise e is touching it): whirl round on it
     * and go for it, if it is something it would attack. Being hurt overrides "giving up on" that creature.
     */
    public void feel(LivingEntity e, boolean hit) {
        if (this.level().isClientSide() || this.isDeadOrDying() || this.isFeigning()) return;
        if (hit && this.ignoredTarget == e) this.ignoredTarget = null;
        String how = hit ? "hit at point blank" : "touching it";
        boolean fresh = this.felt != e || this.feltTicks <= 0;
        this.felt = e;
        this.feltTicks = 40;
        LivingEntity current = this.getTarget();
        if (current == e || this.retreating || this.getBehaviourState() == IndominusState.SUBMIT) return;
        if (!this.isHuntable(e)) return;
        // busy with a rival (to the death), or brushed by something while it has its quarry in its eyes: no switch
        if (current != null && (current instanceof IndominusRex || !hit && this.targetVisible)) return;
        if (this.isAmbushing() && e == this.ambushQuarry) {
            this.strikeFromAmbush(e);                               // the quarry walked right into it
            return;
        }
        if (fresh) ModLog.info("{} FEELS {} ({}) - whirls round on it", ModLog.who(this), ModLog.who(e), how);
        if (this.isSleeping()) this.wakeUp();
        this.endAmbush();
        this.endSearch();
        this.playAction(IndominusAction.STARTLE);
        this.turnBodyToward(e.getX(), e.getZ(), 60.0F);
        this.yHeadRot = this.getYRot();
        this.getLookControl().setLookAt(e, 60.0F, 60.0F);
        this.setTarget(e);
    }

    /** Every few ticks: anything brushing against it / under it? */
    private void tickTouch() {
        if (this.feltTicks > 0 && --this.feltTicks == 0) this.felt = null;
        if (this.cornered && this.getTarget() == null) this.cornered = false;
        if (this.tickCount % 4 != 0 || this.isBaby() || this.retreating) return;
        float s = this.sizeScale() / MODEL_SCALE;
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(9.0D * s, 3.0D * s, 9.0D * s),
                c -> c != this && c.isAlive() && !c.isSpectator() && !(c instanceof Player p && p.isCreative()))) {
            if (!this.touching(e)) continue;
            double d = this.distanceToSqr(e);
            if (e == this.getTarget()) {
                best = e;                                            // the quarry under it: keep feeling it
                break;
            }
            if (d < bestDist && this.isHuntable(e)) {
                best = e;
                bestDist = d;
            }
        }
        if (best != null) this.feel(best, false);
    }

    /** Longer death so the collapse animation can play out. */
    @Override
    protected void tickDeath() {
        if (this.deathTime == 0) this.setAnimation(IAnimatedEntity.NO_ANIMATION);
        this.deathTime++;
        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            // a harming arrow's magic carries no attacker: credit whoever was hurting it
            Entity killer = source.getEntity() != null ? source.getEntity() : this.getKillCredit();
            ModLog.info("{} DIED: {} (killer {})", ModLog.who(this), source.getMsgId(), ModLog.who(killer));
        }
        super.die(source);
    }

    // =========================================================================== submission

    public void beginSubmit(Entity dominant, int ticks, boolean retreat) {
        if (this.level().isClientSide() || this.isDeadOrDying()) return;
        ModLog.debug("{} submits to {}", ModLog.who(this), ModLog.who(dominant));
        this.submitTo = dominant;
        this.submitTicks = ticks;
        this.submitRetreat = retreat;
        this.setCharging(false);
        this.setStalking(false);
        this.setBehaviourState(IndominusState.SUBMIT);
        if (retreat) {
            this.setTarget(null);
            this.huntCooldown = 400;
        }
    }

    private void endSubmit() {
        this.setBehaviourState(IndominusState.IDLE);
        this.submitTo = null;
        this.playAction(IndominusAction.CALM_SETTLE);
    }

    @Nullable
    public Entity getSubmitTo() {
        return this.submitTo;
    }

    public boolean isSubmitRetreat() {
        return this.submitRetreat;
    }

    // =========================================================================== hearing (Warden-style, silent)

    @Override
    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> listenerConsumer) {
        if (this.level() instanceof ServerLevel serverLevel) {
            listenerConsumer.accept(this.hearing, serverLevel);
        }
    }

    /** Ticks after it appears (a spawn egg, a summon, its chunk loading) before it reacts to sounds. */
    public static final int ARRIVAL_DEAF_TICKS = 20;

    /** Kept awake by something it is doing (the Kairuku dancing to a jukebox): it doesn't drop off to sleep meanwhile. */
    public boolean staysAwake() {
        return false;
    }

    /**
     * Something was heard: by {@link IndominusHearing} (vibrations: footsteps, a snowball thudding into the ground...)
     * or {@link IndominusSoundBus} (every sound the server plays: doors, levers, buttons, pressure plates, arrows,
     * voices...). No particles or visuals: the reaction is behaviour, body language and the animal's own calls.
     *
     * @param pos    where the sound came from
     * @param source what made it (the entity, a projectile, or null for blocks)
     * @param volume vanilla sound volume (1 = normal block sound; audible range scales with it)
     * @param kind   what kind of sound it is
     */
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        if (this.isDeadOrDying() || this.isNoAi() || this.level().isClientSide() || this.isFeigning()) return;
        // its own arrival (the thump of the spawn egg it came out of, the block it was set down on) is no noise to run
        // from: a newly spawned (or newly loaded) animal hears nothing for its first second
        if (this.tickCount < ARRIVAL_DEAF_TICKS) return;
        double dist = Math.sqrt(this.distanceToSqr(pos));
        // prey calls only matter when it needs food or healing
        if (kind == SoundKind.CREATURE && !this.wantsFood() && !this.needsHealing()) return;
        float range = hearingDistance(kind, volume);
        if (dist > range) return;
        float base = Math.min(1.6F, 0.6F + 0.6F * volume) * kind.interest;
        float intensity = base * (float) (1.0D - dist / range);
        if (intensity < 0.02F) return;                              // at the very edge of earshot

        // one noise often arrives twice (as a sound AND a vibration): react once
        long now = this.level().getGameTime();
        if (this.lastHeardPos != null && now - this.lastHeardTime <= 3 && this.lastHeardPos.distanceToSqr(pos) < 9.0D) {
            this.lastHeardIntensity = Math.max(this.lastHeardIntensity, intensity);
            return;
        }
        // an arrow / snowball hitting ITSELF: that is a hit (hurt() whirls it toward the shooter), not a noise to go and see
        if (kind == SoundKind.IMPACT && this.onOwnBody(pos)) return;
        this.lastHeardPos = pos;
        this.lastHeardTime = now;
        this.lastHeardIntensity = intensity;
        if (!ModLog.tracing()) {
            // nothing to log
        } else if (kind == SoundKind.STEP) {
            ModLog.debugThrottled(this, "heard-step", 40, "{} heard STEP from {} at {} (dist {}, intensity {})", ModLog.who(this),
                    ModLog.who(source), ModLog.pos(pos), ModLog.num(dist, 1), ModLog.num(intensity, 2));
        } else {
            ModLog.debug("{} heard {} (vol {}) from {} at {} (dist {}, intensity {})", ModLog.who(this), kind, ModLog.num(volume, 2),
                    ModLog.who(source), ModLog.pos(pos), ModLog.num(dist, 1), ModLog.num(intensity, 2));
        }

        // a clanmate (or, for the T. rex, any T. rex) is familiar; a STRANGER Indominus is a rival worth finding
        boolean familiar = kind == SoundKind.CONSPECIFIC && (!(source instanceof IndominusRex r) || this.isAlly(r));

        // not a hunter (prey, the big plant-eaters, a pet by its owner): its own reactions - it never goes to look
        com.prehistoricreborn.entity.sound.SoundResponse response = this.soundResponse();
        if (!response.investigates() && this.onHeardAsPrey(response, pos, source, volume, kind, intensity, dist)) return;

        // a blast or another huge noise: it CHARGES over there, and nothing small (a cow mooing, a door, footsteps)
        // distracts it until it has been to the spot - only an equally big noise can send it somewhere else
        boolean huge = kind == SoundKind.EXPLOSION || kind == SoundKind.THREAT && intensity >= 1.5F;
        if (!huge && this.isRushingToBlast() && intensity < this.blastIntensity) {
            ModLog.debugThrottled(this, "blast-ignores", 40, "{} ignores {} at {} - rushing to the blast at {}", ModLog.who(this), kind,
                    ModLog.pos(pos), ModLog.pos(this.blastPos));
            return;
        }

        // lying in ambush: it doesn't leave its post for noises - it only glances over (a close blast ends it)
        if (this.isAmbushing()) {
            if (huge) {
                this.endAmbush();                                   // a blast: even an ambush is abandoned
            } else if (source != null && source == this.ambushQuarry && this.isOutdoors(this.ambushQuarry) && !this.isCamouflaged()) {
                this.strikeFromAmbush(this.ambushQuarry);              // it heard you come out: here it comes
                return;
            } else if (source != null && source == this.ambushQuarry && this.isOutdoors(this.ambushQuarry)) {
                // camouflaged: it heard you come out - its eyes go to you; it waits for you to look its way (the reveal)
                this.glancePos = this.ambushQuarry.getEyePosition();
                this.glanceTicks = 60;
                return;
            } else {
                if (!familiar) {
                    ModLog.debug("{} (in ambush) glances toward {}", ModLog.who(this), ModLog.pos(pos));
                    this.glancePos = pos;
                    this.glanceTicks = 50 + this.random.nextInt(30);
                }
                return;
            }
        }
        // repeats from the same spot stop being startling, but it still goes to look every time
        float startle = intensity * this.habituation(pos);
        Vec3 spot = this.standablePos(pos);
        if (huge) {
            ModLog.info("{} heard a {} at {} ({} blocks away) - CHARGES toward it", ModLog.who(this),
                    kind == SoundKind.EXPLOSION ? "BLAST" : "huge noise", ModLog.pos(pos), ModLog.num(dist, 0));
            this.blastPos = spot;
            this.blastUntil = this.tickCount + 200 + (int) (dist * 12.0D);   // time enough to get there
            this.blastIntensity = intensity;
        }

        // ---- hunting
        LivingEntity target = this.getTarget();
        if (target != null) {
            if (this.targetVisible && !familiar && source != target && this.distractedBy(kind, intensity, source)) {
                // (Scorpios) its fragmented mind: a noise elsewhere pulls it right off the quarry it was chasing
                ModLog.info("{} is DISTRACTED from {} by {} at {}", ModLog.who(this), ModLog.who(target), kind, ModLog.pos(pos));
                this.ignoreTarget(target, 160);
                this.setTarget(null);
                this.alertTo(spot, Mth.clamp(intensity * 1.3F, 0.5F, 1.0F), 120 + (int) (intensity * 140.0F));
                return;
            } else if (this.targetVisible) {
                // it has the quarry in its eyes: nothing distracts it (but a blast right beside it still makes it flinch)
                if (kind.alarming && startle > 0.55F && this.startleCooldown <= 0 && dist > 4.0D) {
                    this.playAction(IndominusAction.STARTLE);
                    this.startleCooldown = 100;
                }
            } else if (kind == SoundKind.CREATURE && !HearingRules.isFoodAnimal(target) && source != target) {
                // hunting a player / villager: a sheep bleating over there is not the quarry - ignored
                return;
            } else if (!familiar) {
                ModLog.debug("{} hunting blind: goes for the sound at {}", ModLog.who(this), ModLog.pos(spot));
                // it has lost sight of the quarry: it goes for the NEWEST noise - whatever made it (a thrown snowball
                // works as a decoy). The hunt goal runs there, sniffs and searches; it only re-engages on sight.
                this.heardTargetPos = spot;
            }
            return;
        }

        IndominusState state = this.getBehaviourState();
        if (state == IndominusState.SLEEP) {
            float wakeAt = kind.alarming || kind == SoundKind.MECHANISM || kind == SoundKind.IMPACT ? 0.08F : 0.15F;
            if (intensity < wakeAt) return;                         // sleeps through only the faintest noises
            this.wakeUp();
        } else if (state == IndominusState.SUBMIT) {
            return;                                                 // busy backing away from a dominant animal
        }
        if (state == IndominusState.THREAT) this.setBehaviourState(IndominusState.IDLE);   // social display broken off

        float startleThreshold = 0.4F + 0.35F * this.getBoldness();          // timid animals startle sooner
        if (!familiar && startle > startleThreshold && (dist < 10.0D * this.sizeScale() || kind.alarming && dist < 48.0D)
                && this.startleCooldown <= 0) {
            this.playAction(IndominusAction.STARTLE);
            this.startleCooldown = 100;
            if (this.onGround()) this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.22D, 0.0D));
        }
        if (!familiar && (kind.alarming || startle > 0.6F) && dist < 14.0D && this.snarlCooldown <= 0) {
            this.playAction(dist < 8.0D ? IndominusAction.HISS : IndominusAction.SNARL);
            this.snarlCooldown = 80;
        }

        if (familiar) {
            // another Indominus: a glance, no investigation
            if (this.getBehaviourState() != IndominusState.ALERT) {
                this.soundPos = spot;
                this.alertTicks = Math.max(this.alertTicks, 30);
                this.setBehaviourState(IndominusState.ALERT);
                this.playAction(IndominusAction.ALERT_SNAP);
                this.snapCooldown = 25;
            }
            return;
        }
        // EVERY other sound: freeze, turn toward it, walk over, sniff and look around. The newest sound wins.
        this.alertTo(spot, Mth.clamp(intensity * 1.3F, 0.3F, 1.0F), 80 + (int) (intensity * 140.0F));
        if (this.isSearching()) this.searchCenter = spot;
    }

    /**
     * What it does about sounds (SoundResponse): the hunters INVESTIGATE; the species table in SoundResponse makes the small
     * and mid-sized prey run (PREY_FLEE) and the big plant-eaters face the sound (STAND_GROUND). Pets override it (CALM
     * by their owner).
     */
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        return com.prehistoricreborn.entity.sound.SoundResponse.forSpecies(EntityType.getKey(this.getType()).getPath(), this.isHerbivore());
    }

    /**
     * Hearing for an animal that does not investigate ({@link #soundResponse()} not INVESTIGATE). True: dealt with;
     * false: the shared reactions run on (they only turn it to listen - {@link #alertTo} never sends it over). Here: a
     * CALM pet just glances round; HerbivoreDinosaur and SmallPetDinosaur add the prey's flight and the big ones' stand.
     */
    protected boolean onHeardAsPrey(com.prehistoricreborn.entity.sound.SoundResponse response, Vec3 pos, @Nullable Entity source,
                                    float volume, SoundKind kind, float intensity, double dist) {
        if (response != com.prehistoricreborn.entity.sound.SoundResponse.CALM) return false;
        // by its owner: a glance toward it, no startle, no hiss, no going over (and a sleeping one sleeps on)
        IndominusState s = this.getBehaviourState();
        if ((s == IndominusState.IDLE || s == IndominusState.ALERT) && intensity > 0.1F && this.getTarget() == null) {
            this.soundPos = this.standablePos(pos);
            this.investigate = false;
            this.alertTicks = Math.max(this.alertTicks, 20);
            if (s != IndominusState.ALERT) this.setBehaviourState(IndominusState.ALERT);
        }
        return true;
    }

    /** Turn toward a sound and listen (head up, the body swung round) for a while - without going over to it. */
    public void listenTo(Vec3 pos, float level, int ticks) {
        this.alertTo(pos, level, ticks);
        this.investigate = false;
    }

    /** Prey: its flight from a sound and the watch afterwards (PreyFright; SoundFrightGoal runs it). */
    public com.prehistoricreborn.entity.sound.PreyFright.State preyFright() {
        return this.preyFright;
    }

    /** Running from a sound right now (the Hypsilophodon zig-zags as it does from a hunter). */
    public boolean isSoundFleeing() {
        return this.preyFright.phase(this.level().getGameTime()) == com.prehistoricreborn.entity.sound.PreyFright.State.Phase.RUN;
    }

    /** Busy running from a hunter (its own flight goal has it): the flight from a sound waits. */
    public boolean busyFleeing() {
        return this.isFleeing();
    }

    /** Its alarm call at a frightening sound (rate-limited by the caller). Species give their own voice. */
    public void soundAlarmCall() {
        if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP, true);
    }

    /**
     * A species that runs its own way from a place (the Gallimimus stampede): start it and return true ({@code first}:
     * the one that heard it - it may set off its flock itself). False: SoundFrightGoal runs it away.
     */
    public boolean startSoundFlight(Vec3 from, int ticks, boolean first) {
        return false;
    }

    /** How far a sound of this volume carries: hearingRange at volume 1, further when louder, less when quieter. */
    public static float earshot(float volume) {
        float v = Math.max(0.05F, volume);
        return IndominusConfig.hearingRange() * (v >= 1.0F ? v : (float) Math.sqrt(v));
    }

    /** Hearing distance for a kind of sound: explosions 250, fuses 32, everything else by volume. */
    public static float hearingDistance(SoundKind kind, float volume) {
        if (kind == SoundKind.EXPLOSION) return IndominusConfig.explosionHearingRange();
        if (kind.fixedRange > 0) return kind.fixedRange;
        return earshot(volume);
    }

    /** Hunt goal: last position the quarry gave away by sound while out of sight (consumed once). */
    @Nullable
    public Vec3 consumeHeardTargetPos() {
        Vec3 p = this.heardTargetPos;
        this.heardTargetPos = null;
        return p;
    }

    // ---------------------------------------------------------------- searching for lost prey

    /** The search plan ([hunting]: SearchPlanner) and the spot it was made for (a new sound moves the search: replanned). */
    @Nullable
    private List<Vec3> searchPlan;
    @Nullable
    private Vec3 searchPlanCenter;
    private int searchPlanIdx;

    /**
     * Lost contact with its quarry that was running along {@code velocity} (blocks / tick) {@code lostTicks} ago: the
     * search follows the line it took and checks the likely hiding places there first (SearchPlanner), then a widening
     * circle; it gives up after [hunting] searchSeconds with a frustrated roar.
     */
    public void beginSearch(Vec3 lastKnown, LivingEntity quarry, Vec3 velocity, int lostTicks) {
        this.beginSearch(lastKnown, quarry);
        if (!this.isSearching()) return;
        this.searchTicks = (int) Math.round(IndominusConfig.huntSearchSeconds() * 20.0D);
        if (!IndominusConfig.huntInterception()) return;
        Level level = this.level();
        int baseY = Mth.floor(lastKnown.y);
        com.prehistoricreborn.entity.ai.HuntSupport.TerrainView view = new com.prehistoricreborn.entity.ai.HuntSupport.TerrainView(level, baseY);
        List<double[]> pts = com.prehistoricreborn.entity.ai.SearchPlanner.plan(lastKnown.x, lastKnown.z, velocity.x, velocity.z, lostTicks,
                (x, z) -> {
                    if (view.cell(x, z) != com.prehistoricreborn.entity.ai.EscapePlanner.OPEN) return Double.NaN;
                    // something to hide behind / in: trunks, rocks, walls, leaves, an overhang (a doorway counts)
                    int n = 0;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if ((dx != 0 || dz != 0) && view.cell(x + dx, z + dz) == com.prehistoricreborn.entity.ai.EscapePlanner.BLOCKED) n++;
                        }
                    }
                    double c = n / 3.0D;
                    if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) > baseY + 2) c += 0.8D;   // under a roof / leaves
                    return Math.min(1.5D, c);
                }, 7, new java.util.Random(this.random.nextLong()));
        List<Vec3> plan = new ArrayList<>();
        for (int i = 1; i < pts.size(); i++) {                       // (the first is lastKnown itself: the alert goal starts there)
            Vec3 st = view.stand(pts.get(i)[0], pts.get(i)[1]);
            if (st != null) plan.add(st);
        }
        this.searchPlan = plan;
        this.searchPlanCenter = lastKnown;
        this.searchPlanIdx = 0;
        this.searchPoints = Math.max(this.searchPoints, plan.size());
        com.prehistoricreborn.entity.ai.HuntSupport.log(this, "search", "{} searches for {}: {} spots along its line and in cover", ModLog.who(this),
                ModLog.who(quarry), plan.size());
    }

    /** Whom it is searching for (Jade), or null. */
    @Nullable
    public LivingEntity getSearchQuarry() {
        return this.isSearching() ? this.searchQuarry : null;
    }

    /** The search ran out without finding it: a frustrated roar (it may still be close enough to hear it...). */
    private void searchFailed() {
        LivingEntity q = this.searchQuarry;
        if (q != null && q.isAlive() && !this.isActionLocked() && !this.isSleeping() && !this.isBaby() && !this.isHerbivore()) {
            ModLog.debug("{} gives up the search for {} - a frustrated roar", ModLog.who(this), ModLog.who(q));
            this.playAction(IndominusAction.ROAR);
        }
    }

    /** Lost contact with its quarry: search where it was last seen / heard, then a few spots around it. */
    public void beginSearch(Vec3 lastKnown, LivingEntity quarry) {
        if (this.level().isClientSide() || this.isDeadOrDying()) return;
        // prey never goes looking for what drove it off
        if (this.soundResponse() == com.prehistoricreborn.entity.sound.SoundResponse.PREY_FLEE) return;
        ModLog.info("{} lost {} - SEARCHING around {}", ModLog.who(this), ModLog.who(quarry), ModLog.pos(lastKnown));
        this.searchQuarry = quarry;
        this.searchCenter = lastKnown;
        this.searchPoints = 2 + this.random.nextInt(2) + Math.round(2.0F * this.getCuriosity());
        this.searchTicks = 900;
        this.soundPos = lastKnown;
        this.investigate = true;
        this.alertTicks = Math.max(this.alertTicks, 400);
        this.setAlertLevel(1.0F);
        this.setBehaviourState(IndominusState.ALERT);
        this.playAction(IndominusAction.SNIFF);
    }

    public boolean isSearching() {
        return this.searchTicks > 0;
    }

    /** Alert goal: pick the next spot to check. False when the search is over. */
    public boolean nextSearchPoint() {
        if (!this.isSearching() || this.searchPoints <= 0 || this.searchCenter == null) {
            if (this.isSearching() && this.searchPoints <= 0) this.searchFailed();
            this.endSearch();
            return false;
        }
        this.searchPoints--;
        Vec3 c = this.searchCenter;
        LivingEntity q = this.searchQuarry;
        Vec3 next;
        // the plan (the line it took, the cover there) - unless a new sound has moved the search elsewhere
        if (this.searchPlan != null && this.searchPlanCenter != c) this.searchPlan = null;
        if (this.searchPlan != null && this.searchPlanIdx < this.searchPlan.size() && this.random.nextFloat() >= 0.3F) {
            this.soundPos = this.searchPlan.get(this.searchPlanIdx++);
            this.investigate = true;
            this.alertTicks = Math.max(this.alertTicks, 300);
            ModLog.debug("{} searching planned spot {} ({} left)", ModLog.who(this), ModLog.pos(this.soundPos), this.searchPoints);
            return true;
        }
        if (q != null && q.isAlive() && q.distanceToSqr(c) < 20.0D * 20.0D && this.random.nextFloat() < 0.45F) {
            // picks up the scent: drifts toward where the quarry actually went
            Vec3 toward = q.position().subtract(c);
            double len = Math.min(toward.length(), 10.0D);
            next = c.add(toward.normalize().scale(len)).add(this.random.nextGaussian() * 2.0D, 0.0D, this.random.nextGaussian() * 2.0D);
        } else {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 6.0D + this.random.nextDouble() * 8.0D;
            next = c.add(Math.cos(angle) * r, 0.0D, Math.sin(angle) * r);
        }
        BlockPos ground = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlockPos.containing(next));
        if (Math.abs(ground.getY() - c.y) > 8.0D) ground = BlockPos.containing(next.x, c.y, next.z);
        this.soundPos = Vec3.atBottomCenterOf(ground);
        this.investigate = true;
        this.alertTicks = Math.max(this.alertTicks, 300);
        ModLog.debug("{} searching next spot {} ({} left)", ModLog.who(this), ModLog.pos(this.soundPos), this.searchPoints);
        return true;
    }

    public void endSearch() {
        if (this.searchTicks > 0) ModLog.debug("{} search over", ModLog.who(this));
        this.searchPlan = null;
        this.searchPlanCenter = null;
        this.searchTicks = 0;
        this.searchQuarry = null;
        this.searchCenter = null;
        this.searchPoints = 0;
    }

    private void tickSearch() {
        if (this.searchTicks > 0) {
            if (--this.searchTicks == 0 || this.searchQuarry != null && !this.searchQuarry.isAlive()) {
                if (this.searchTicks == 0) this.searchFailed();
                this.endSearch();
            }
        }
    }

    /** Goals that own a behaviour state call this every tick so the watchdog knows the state is still in use. */
    public void claimState() {
        this.lastStateClaim = this.tickCount;
    }

    /** Repeated sounds from the same spot become familiar (habituation). */
    private float habituation(Vec3 pos) {
        long cell = BlockPos.asLong(Mth.floor(pos.x) >> 2, Mth.floor(pos.y) >> 2, Mth.floor(pos.z) >> 2);
        long now = this.level().getGameTime();
        int free = -1;
        int oldest = 0;
        for (int i = 0; i < this.heardCells.length; i++) {
            if (this.heardTimes[i] != 0 && now - this.heardTimes[i] > 400) this.heardTimes[i] = 0;
            if (this.heardTimes[i] != 0 && this.heardCells[i] == cell) {
                this.heardCounts[i]++;
                this.heardTimes[i] = now;
                return 1.0F / (1.0F + 0.35F * (this.heardCounts[i] - 1));
            }
            if (this.heardTimes[i] == 0 && free < 0) free = i;
            if (this.heardTimes[i] < this.heardTimes[oldest]) oldest = i;
        }
        int slot = free >= 0 ? free : oldest;
        this.heardCells[slot] = cell;
        this.heardCounts[slot] = 1;
        this.heardTimes[slot] = now;
        return 1.0F;
    }

    public void wakeUp() {
        if (this.getBehaviourState() == IndominusState.SLEEP) ModLog.debug("{} wakes up", ModLog.who(this));
        if (this.getBehaviourState() != IndominusState.SLEEP) return;
        this.setBehaviourState(IndominusState.IDLE);
        this.playAction(IndominusAction.GET_UP);
    }

    @Nullable
    public Vec3 getSoundPos() {
        return this.soundPos;
    }

    public boolean shouldInvestigate() {
        return this.investigate;
    }

    /** Rushing to a blast it heard (until it has been to the spot, or the time it needs to get there runs out). */
    public boolean isRushingToBlast() {
        if (this.blastPos != null && this.tickCount > this.blastUntil) this.blastPos = null;
        return this.blastPos != null;
    }

    public void finishInvestigation() {
        this.blastPos = null;                                       // been there: ordinary sounds count again
        this.investigate = false;
        this.alertTicks = Math.min(this.alertTicks, 40);
    }

    public void extendAlert(int ticks) {
        this.alertTicks = Math.max(this.alertTicks, ticks);
    }

    @Override
    public int getHeadRotSpeed() {
        return this.getBehaviourState() == IndominusState.ALERT ? 30 : 12;
    }

    @Override
    public int getMaxHeadYRot() {
        return 70;
    }

    // =========================================================================== needs, nest, breeding

    public boolean isHungry() {
        return this.hunger > 6000;
    }

    public boolean wantsFood() {
        return this.hunger > 1200;
    }

    public boolean isThirsty() {
        return this.thirst > 4800;
    }

    public void onAte() {
        ModLog.debug("{} ate (hunger reset)", ModLog.who(this));
        this.hunger = 0;
        this.heal(this.getMaxHealth() * 0.15F);
        this.mealsSinceBreeding++;
        if (this.naturalBreeding() && this.mealsSinceBreeding >= 3 && !this.isBaby() && this.getAge() == 0
                && this.canFallInLove()) {
            List<IndominusRex> mates = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(24.0D),
                    r -> r != this && !r.isBaby() && (this.breedsWithinClan() ? this.isClanmate(r) : this.isSameSpecies(r))
                            && this.canPairWith(r));
            int crowd = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(48.0D), this::isSameSpecies).size();
            IndominusRex mate = null;
            for (IndominusRex r : mates) {
                if (r.getAge() == 0 && r.canFallInLove() && !r.isInLove()) {
                    mate = r;
                    break;
                }
            }
            if (mate != null && crowd < 6) {
                this.setInLove(null);
                mate.setInLove(null);
                this.mealsSinceBreeding = 0;
            }
        }
    }

    public void onDrank() {
        this.thirst = 0;
    }

    @Nullable
    public BlockPos getNestPos() {
        return this.nestPos;
    }

    public void setNestPos(@Nullable BlockPos pos) {
        this.nestPos = pos;
    }

    private void guardNest() {
        if (this.nestPos == null || this.isBaby()) return;
        if (!(this.level().getBlockState(this.nestPos).getBlock() instanceof IndominusEggBlock)) {
            this.nestPos = null;
            return;
        }
        // no proximity sense: intruders near the nest are only noticed by sight (3x faster - see visionGain)
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON) || stack.is(Items.CHICKEN)
                || stack.is(Items.RABBIT) || stack.is(Items.COOKED_BEEF) || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.COOKED_MUTTON) || stack.is(Items.COOKED_CHICKEN) || stack.is(Items.ROTTEN_FLESH);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        IndominusRex baby = ModEntities.INDOMINUS_REX.get().create(level);
        if (baby != null) {
            baby.setVariant(this.inheritVariant(otherParent, level.getRandom()));
            baby.variantFromData = true;
            baby.clan = this.clan;                               // family: never fights its parents
        }
        return baby;
    }

    /** The egg this pair lays (block + inherited colour). */
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.INDOMINUS_EGG.get().defaultBlockState()
                .setValue(IndominusEggBlock.VARIANT, this.inheritVariant(mate, random).getId());
    }

    private IndominusVariant inheritVariant(AgeableMob other, RandomSource random) {
        if (random.nextInt(10) == 0) return IndominusVariant.random(random);
        if (other instanceof IndominusRex rex && this.isSameSpecies(rex) && random.nextBoolean()) return rex.getVariant();
        return this.getVariant();
    }

    /** Breeding lays an egg in a nest instead of spawning a baby directly. */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        net.minecraft.server.level.ServerPlayer breeder = this.breeder(mate);
        this.setAge(6000);
        mate.setAge(6000);
        this.resetLove();
        mate.resetLove();
        if (mate instanceof IndominusRex other) bond(this, other);  // a breeding pair shares its territory
        level.broadcastEntityEvent(this, (byte) 18);
        BlockPos nest = this.findNestSpot(level);
        if (nest != null) {
            BlockState egg = this.eggFor(mate, level.getRandom());
            level.setBlock(nest, egg, 3);
            if (mate instanceof IndominusRex other2 && this.genes != null && other2.genes != null) {
                com.prehistoricreborn.genetics.NestGenes.get(level).put(nest, this.genes, other2.genes);
            }
            SoundEvent lay = VanillaSounds.get(VanillaSounds.TURTLE_LAY_EGG);
            if (lay != null) level.playSound(null, nest, lay, this.getSoundSource(), 1.0F, 0.7F);
            this.nestPos = nest;
            if (mate instanceof IndominusRex rex) rex.setNestPos(nest);
            ModLog.info("{} LAID AN EGG at {} (with {})", ModLog.who(this), nest.toShortString(), ModLog.who(mate));
            this.awardBreeding(level, breeder, mate, null);
        }
    }

    /** The player who fed either parent into love (vanilla's love cause), read before resetLove clears it. */
    @Nullable
    protected net.minecraft.server.level.ServerPlayer breeder(Animal mate) {
        net.minecraft.server.level.ServerPlayer p = this.getLoveCause();
        return p != null ? p : mate.getLoveCause();
    }

    /**
     * What vanilla's spawnChildFromBreeding does for the player who bred the pair (the Animals Bred stat and the
     * bred_animals advancement trigger), which laying an egg instead skips. Without a hatchling yet, the trigger is given
     * a young one of its species (made only for the check: never added to the world).
     */
    protected void awardBreeding(ServerLevel level, @Nullable net.minecraft.server.level.ServerPlayer breeder, Animal mate, @Nullable AgeableMob child) {
        if (breeder == null) return;
        if (child == null && this.getType().create(level) instanceof AgeableMob young) child = young;
        breeder.awardStat(net.minecraft.stats.Stats.ANIMALS_BRED);
        net.minecraft.advancements.CriteriaTriggers.BRED_ANIMALS.trigger(breeder, this, mate, child);
    }

    @Nullable
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        RandomSource random = this.getRandom();
        for (int i = 0; i < 24; i++) {
            BlockPos p = origin.offset(random.nextInt(9) - 4, random.nextInt(3) - 1, random.nextInt(9) - 4);
            if (level.isEmptyBlock(p) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) {
                return p;
            }
        }
        return null;
    }

    // =========================================================================== spawning & saving

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData spawnGroupData) {
        // colour fits the biome it appears in (natural spawn or the spawn egg)
        if (!this.variantFromData) this.chooseSpawnVariant(level.getBiome(this.blockPosition()));
        this.hunger = this.random.nextInt(4000);
        this.thirst = this.random.nextInt(3000);
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        if (this.genes == null) this.setGenes(com.prehistoricreborn.genetics.DinosaurGenes.create(this.random));
        if (!this.sexSet && !this.ownSexSystem() && this.reproduction().hasSexes()) this.setSexFromGenes(this.random.nextBoolean());
        ModLog.info("{} SPAWNED ({}) in biome {}", ModLog.who(this), spawnType,
                level.getBiome(this.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
        return data;
    }

    public static boolean checkIndominusSpawnRules(EntityType<? extends IndominusRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(3) != 0) return false;
        // any solid ground under open sky (sand, snow, grass...) - the vanilla animal rule only allows grass; the cheap
        // ground and sky tests first, the entity count (a wide search) last
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random) || !level.canSeeSky(pos)) return false;
        return level.getEntitiesOfClass(IndominusRex.class, new AABB(pos).inflate(96.0D), e -> e.getType() == type).isEmpty();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getVariantId());
        tag.putInt("State", this.getBehaviourState().ordinal());
        tag.putInt("Hunger", this.hunger);
        tag.putInt("Thirst", this.thirst);
        tag.putInt("Meals", this.mealsSinceBreeding);
        tag.put("IndominusData", this.getEntityDataTag().copy());
        tag.putUUID("Clan", this.clan);
        tag.putBoolean("Bonded", this.bonded);
        if (this.genes != null) tag.put("Genes", this.genes.save());
        if (this.sexSet) tag.putBoolean("Female", this.female);
        tag.putInt("DaysToLayAlone", this.daysToLayAlone);
        if (this.nestPos != null) {
            tag.putInt("NestX", this.nestPos.getX());
            tag.putInt("NestY", this.nestPos.getY());
            tag.putInt("NestZ", this.nestPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Variant")) {
            this.setVariantId(this.sanitizeVariantId(tag.getInt("Variant")));
            this.variantFromData = true;
        }
        if (tag.contains("State")) {
            IndominusState s = IndominusState.byId(tag.getInt("State"));
            // only restful states survive a reload; transient ones restart from idle
            this.setBehaviourState(s == IndominusState.SLEEP || s == IndominusState.REST ? s : IndominusState.IDLE);
        }
        this.hunger = tag.getInt("Hunger");
        this.thirst = tag.getInt("Thirst");
        this.mealsSinceBreeding = tag.getInt("Meals");
        if (tag.contains("IndominusData")) this.setEntityDataTag(tag.getCompound("IndominusData"));
        if (tag.hasUUID("Clan")) this.clan = tag.getUUID("Clan");
        this.bonded = tag.getBoolean("Bonded");
        // older animals get genes on first load (their stats were never rolled)
        this.setGenes(tag.contains("Genes") ? com.prehistoricreborn.genetics.DinosaurGenes.load(tag.getCompound("Genes"))
                : com.prehistoricreborn.genetics.DinosaurGenes.create(this.random));
        if (tag.contains("Female")) {
            this.female = tag.getBoolean("Female");
            this.sexSet = true;
            this.entityData.set(DATA_FEMALE, this.female);
        } else if (!this.ownSexSystem() && this.reproduction().hasSexes()) {
            this.setSexFromGenes(this.random.nextBoolean());          // animals from before sexes existed
        }
        if (tag.contains("DaysToLayAlone")) this.daysToLayAlone = tag.getInt("DaysToLayAlone");
        this.nestPos = tag.contains("NestX") ? new BlockPos(tag.getInt("NestX"), tag.getInt("NestY"), tag.getInt("NestZ")) : null;
    }

    /** A saved variant id, checked against this species' variants. */
    protected int sanitizeVariantId(int id) {
        return IndominusVariant.byId(id).getId();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || s == IndominusState.ALERT || this.isStalking()
                || this.getTarget() != null) {
            return null;                                         // silent while listening, stalking or hunting
        }
        return this.isBaby() ? ModSounds.INDOMINUS_CHIRP.get() : ModSounds.INDOMINUS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.INDOMINUS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.INDOMINUS_DEATH.get();
    }

    /** Realistic quiet: by size and diet (VoiceGate) - every ~25 s for a small pet, ~47 s for a hunter, ~54 s for a sauropod. */
    @Override
    public final int getAmbientSoundInterval() {
        return VoiceGate.ambientInterval(this);
    }

    /** How talkative the species is (the ambient interval is divided by it): 1 = the size class' usual. */
    public float chattiness() {
        return 1.0F;
    }

    /**
     * The ambient (idle) sound: at a modest volume for its size, and kept to the herd rule (VoiceGate.mayAmbient):
     * rarer when many of its kind are near, never right over a herd-mate's call.
     */
    @Override
    public void playAmbientSound() {
        if (this.level().isClientSide()) return;
        SoundEvent sound = this.getAmbientSound();
        if (sound == null) return;
        SoundEvent soft = this.softAmbientSound();
        if (soft != null && !this.isBaby() && this.getTarget() == null && VoiceGate.calm(this)
                && this.random.nextFloat() < this.softAmbientShare()) {
            sound = soft;                                        // most times just a breath, a low growl or rumble
        }
        if (VoiceGate.isVoice(sound) && !VoiceGate.mayAmbient(this)) return;
        this.playSound(sound, Math.min(this.getSoundVolume(), VoiceGate.ambientVolume(this)), this.getVoicePitch());
    }

    /**
     * A softer everyday sound for its idle moments (its breathing, a low growl or rumble), played instead of the ambient
     * call {@link #softAmbientShare()} of the time - or null (the ambient call only). Hunters and the giants have one.
     */
    @Nullable
    protected SoundEvent softAmbientSound() {
        return this.getClass() == IndominusRex.class ? ModSounds.INDOMINUS_RUMBLE.get() : null;
    }

    /** How often the soft sound replaces the ambient call (0..1). */
    protected float softAmbientShare() {
        return 0.6F;
    }

    /** Server: notes the time of every voice sound (for the herd rule). */
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        super.playSound(sound, volume, pitch);
        if (!this.level().isClientSide() && !this.isSilent() && VoiceGate.isVoice(sound)) this.lastVoiceTime = this.level().getGameTime();
    }

    /** Game time of its last voice sound (server). */
    public long lastVoiceTime() {
        return this.lastVoiceTime;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.5F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.6F : 1.0F);
    }

    /**
     * No distance-based vanilla step sound: every client plays the heavy footfall itself on each foot plant of the
     * animation (see #playFootstep), so the sound matches the legs at every gait. The STEP game event (for hearing,
     * sculk sensors...) is still emitted by vanilla movement.
     */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    /** Jade (server side): put what {@link #jadeLines} needs into the tooltip data. Nothing by default. */
    public void jadeServerData(net.minecraft.nbt.CompoundTag data) {}

    /** Jade (client side): this animal's own tooltip lines (its colours, what it is doing). Nothing by default. */
    public void jadeLines(net.minecraft.nbt.CompoundTag data, java.util.List<net.minecraft.network.chat.Component> lines) {}
}
