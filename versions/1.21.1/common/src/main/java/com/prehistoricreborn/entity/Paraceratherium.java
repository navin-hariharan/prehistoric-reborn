package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.mount.GroundMount;
import com.prehistoricreborn.entity.mount.RiddenWalk;
import com.prehistoricreborn.entity.mount.SeatDrop;
import com.prehistoricreborn.entity.mount.WalkMountProfile;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Paraceratherium transouralicum ("Indricotherium", "Baluchitherium") - the LARGEST LAND MAMMAL that ever lived: a giant
 * hornless rhinoceros of the Oligocene of Asia, ~4.8 m at the shoulder (the revised figure), ~7.4 m long, 11-20 t, its
 * head carried ~6.5-7 m up on a long neck. A mammal - in this mod it comes from the lab's embryo pod. On the shared
 * herbivore brain ({@link HerbivoreDinosaur}: feeding by height, herds, keeping watch, imprinting) and the shared
 * quadruped rig (QuadrupedModel + ParaceratheriumPoser). From the fossils, Walking with Beasts' "Land of Giants" (the
 * mother and her calf in the Mongolian desert), ARK: Survival Evolved (the docile giant that turns deadly when
 * attacked, its stomp, the biggest saddle) and the other games:
 * <ul>
 *   <li><b>The treetop browser</b>: it feeds HIGH - the tree tops ~6-8 blocks up that nothing else reaches (its feeding
 *       envelope, like the sauropods'), sweeping its head down the branches - and plucks the leaves with its
 *       PREHENSILE UPPER LIP, curled round the twigs (ParaceratheriumPoser). Big, mobile ears; the conical tusk-like
 *       incisors.</li>
 *   <li><b>Built for heat and drought</b> (the arid basins of Mongolia and China): it drinks half as often, browses
 *       cactus and dead bushes when it must, fans its big ears in the heat, and takes DUST BATHS - lying down and
 *       rolling in sand, red sand or the badlands' dust - which shake off harmful effects.</li>
 *   <li><b>Mother and calf</b> (Walking with Beasts): a calf keeps close to its mother and, when danger comes, runs in
 *       UNDER her, between her long legs; the mother STANDS OVER IT facing the hunter, warns off whatever comes close
 *       and goes for whatever hurts it - harder, and further, than she would for herself (her fury).</li>
 *   <li><b>Necking</b>: rival males fight for dominance like giraffes - side by side, swinging their long necks and
 *       heavy heads into each other and shoving, until one gives way.</li>
 *   <li><b>Its weapons</b> (a docile giant, deadly when attacked): the REARING STOMP - up on its hind legs, the fore
 *       feet brought down on what is in front of it (crushing to anything small: ARK's stomp) - the hind-leg KICK at
 *       what is behind it, and the swing of its long neck and heavy head.</li>
 *   <li><b>Slow and long-lived</b>: a calf takes days to grow; the herds are small (females and their calves).</li>
 *   <li><b>Taming</b>: a calf imprints on whoever hatches or first feeds it; when that player has hand-fed it enough
 *       it is theirs ({@link OwnableEntity}: it follows, waits when told, defends its owner).</li>
 *   <li><b>The biggest MOUNT in the mod</b> ({@link GroundMount} / {@link RiddenWalk}, like the Mammoth): a grown, tamed
 *       one takes a saddle and carries its owner and a passenger behind, ~5 blocks up - a slow, powerful walk, a heavy
 *       TROT on the sprint key that shoulders small mobs aside, stepping straight up 2 blocks; the JUMP key rears it for
 *       the STOMP (a tap) or, held, KICKS at what is behind it (or, with nothing there, swings its NECK) -
 *       {@link #onRiderAction}.</li>
 *   <li>Four coats: Land of Giants (Walking with Beasts' grey), Gobi (sandy desert), Bugti (reddish brown, caked in red
 *       dust) and Charcoal (a dark bull); a calf takes a parent's.</li>
 * </ul>
 */
public class Paraceratherium extends HerbivoreDinosaur implements OwnableEntity, GroundMount, PlayerRideableJumping,
        com.prehistoricreborn.entity.sauropod.SauropodPose {

    /** Renderer scale: ~4.8 blocks to the withers, the head carried ~6.5 up, ~8 blocks from the lip to the rump. */
    public static final float PARACER_MODEL_SCALE = 1.65F;
    public static final String[] VARIANT_NAMES = {"land_of_giants", "gobi", "bugti", "charcoal"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    /** What it is doing that the poser shows (synced): */
    public static final byte DISPLAY_NONE = 0, DISPLAY_NECK_L = 1, DISPLAY_NECK_R = 2, DISPLAY_GUARD = 3, DISPLAY_DUST = 4;
    /** A tamed one's orders (synced: Jade, the handbook). */
    public static final byte COMMAND_FOLLOW = 0, COMMAND_STAY = 1, COMMAND_WANDER = 2;

    private static final EntityDataAccessor<Byte> DATA_DISPLAY = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Byte> DATA_COMMAND = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.BYTE);
    /** The STOMP playing now is the rearing stomp (not the pawing of a warning): the poser rears it up on its hind legs. */
    private static final EntityDataAccessor<Boolean> DATA_REARING = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.BOOLEAN);
    /** Where its long neck carries the head (-1 down to the ground .. 0 its carriage .. 1 stretched up): the sauropod layer. */
    private static final EntityDataAccessor<Float> DATA_REACH = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.FLOAT);
    /** Riding (synced): saddled; trotting hard with its rider (the ride's sprint). */
    private static final EntityDataAccessor<Byte> DATA_MOUNT = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Paraceratherium.class, EntityDataSerializers.FLOAT);
    private static final int M_SADDLED = 1, M_TROT = 2;
    /**
     * Riding: a slow, powerful walk, a heavy TROT on the sprint key (~25 s of it on a full stamina bar; it shoulders aside
     * mobs under a quarter of its size), turns slowly, steps straight up 2.1 blocks, no jump (the jump key is the rearing
     * stomp / the kick / the neck swing: {@link #onRiderAction}); two seats on the long saddle behind the withers
     * (measured on the model: geometry_paraceratherium.py prints them, x PARACER_MODEL_SCALE); it wades and swims with
     * its riders; a vanilla saddle. (Its taming is its own - any food it eats, hand-fed by its imprinted friend,
     * [paraceratherium] tameFeedings times: tamingFood / bondFeeds are only the profile's nominal values.)
     */
    public static final WalkMountProfile PROFILE = new WalkMountProfile(0.6D, 1.0D, 0.3D, 3.5F, 0.0D, 2.1D, 500.0D,
            1.2D, 4.0F, 0.25F, List.of(new WalkMountProfile.Seat(-0.22D, 5.24D, 0.0D), new WalkMountProfile.Seat(-0.71D, 5.05D, 0.0D)),
            true, Items.OAK_LEAVES, 8, Items.SADDLE);
    /** Its mouth's height at its normal carriage, and stretched right up (adult blocks above its feet; the anim harness). */
    private static final float HEAD_UP = 6.4F, HEAD_HIGH = 7.6F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/paraceratherium/" + VARIANT_NAMES[i];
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
     * How big this animal's tusk-like incisors are (x the model's): from small (0.75) to big (1.45) - the fossils vary
     * (bigger, perhaps, in males) - fixed for each animal by its UUID, so every client draws it the same.
     */
    public static float tuskScale(UUID id) {
        long h = id.getMostSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getLeastSignificantBits();
        float u = ((h >>> 36) & 0xFFFF) / 65535.0F;
        return 0.75F + 0.7F * u * u;
    }

    // ---- mother and calf
    /** A calf's mother (the nearest adult female when it is first a calf; saved). */
    @Nullable
    private UUID motherId;
    @Nullable
    private Paraceratherium mother;
    private int motherCheck;
    /** A mother: the hunter she is standing over her calf against, and for how long (GuardCalfGoal). */
    @Nullable
    private LivingEntity guardThreat;
    private int guardTicks;
    /** A mother whose calf was hurt: her fury (harder blows, a longer chase). */
    private int furyTicks;
    /** The last alarm (the ROAR plays the alarm blast, not the contact call, for a while). */
    private int alarmTicks;
    // ---- the fight
    private int strikeCooldown;
    /** A rider's strike waiting for its hit frame (riderStomp / riderKick / riderNeckSwing). */
    @Nullable
    private IndominusAction riderStrike;
    private int riderStrikeAt;
    // ---- necking (NeckFightGoal)
    @Nullable
    private Paraceratherium neckRival;
    private int neckCooldown = 2400;
    // ---- the dust bath
    private int dustCooldown = 1200;
    // ---- drought
    private int dryTicks;
    // ---- slow growth
    private float growthDebt;
    private int rearTicks;
    // ---- client: the poser's weights, eased (this tick and the last)
    private float cReach, cReachO, heatAnim = -1.0F;
    private float neckAnim, neckAnimO, dustAnim, dustAnimO, guardAnim, guardAnimO, rearAnim, rearAnimO;
    private float neckSideAnim = 1.0F;
    // ---- taming
    private int bond;
    private long lastBondFeed = Long.MIN_VALUE;
    // ---- riding (made on first use: registerGoals runs inside the Mob constructor, before field initialisers)
    private RiddenWalk ride;
    /** How far the saddle has sunk with the gait (blocks, eased; both sides): the riders sink with it. */
    private float seatDrop;

    public Paraceratherium(EntityType<? extends Paraceratherium> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        // the long neck carried up and forward, the head high, the short tail (adult offsets in blocks at the Indominus'
        // scale - x1.375 for this animal: measured from the model, tools/model_generator/geometry_paraceratherium.py)
        this.placePart("head", 3.4F, 3.85F);
        this.placePart("neck", 2.2F, 2.9F);
        this.placePart("tail_base", -1.9F, 2.1F);
        this.placePart("tail_mid", -2.0F, 1.95F);
        this.placePart("tail_tip", -2.05F, 1.7F);
    }

    public static AttributeSupplier.Builder createParaceratheriumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, DISPLAY_NONE);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_COMMAND, COMMAND_FOLLOW);
        builder.define(DATA_REARING, false);
        builder.define(DATA_REACH, 0.0F);
        builder.define(DATA_MOUNT, (byte) 0);
        builder.define(DATA_STAMINA, 1.0F);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Paraceratherium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getControllingPassenger() != null) return name + (this.isRiddenCharging() ? " (trotting, ridden)" : " (ridden)");
        if (this.isTame()) name += " (tamed)";
        return switch (this.getDisplay()) {
            case DISPLAY_NECK_L, DISPLAY_NECK_R -> name + " (necking)";
            case DISPLAY_GUARD -> name + (this.isBaby() ? " (under its mother)" : " (guarding its calf)");
            case DISPLAY_DUST -> name + " (dust bath)";
            default -> name;
        };
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        //#if MC >= 12005
        float temperature = biome.value().getBaseTemperature();
        //#else
        //$$ float temperature = biome.value().hasPrecipitation() ? 0.8F : 2.0F;   // (no temperature getter: dry = the hot biomes)
        //#endif
        if (temperature >= 1.5F && this.random.nextBoolean()) {
            this.setVariantId(this.random.nextBoolean() ? 1 : 2);   // the desert coats
        } else {
            this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
        }
    }

    @Override
    public float modelScale() {
        return PARACER_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: the stomp, the kick, the neck. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** What the poser shows (DISPLAY_*; synced). */
    public byte getDisplay() {
        return this.entityData.get(DATA_DISPLAY);
    }

    public boolean isNecking() {
        byte d = this.getDisplay();
        return d == DISPLAY_NECK_L || d == DISPLAY_NECK_R;
    }

    /** -1 / 1: the side its rival stands on while necking (the neck swings that way); 0 not necking. */
    public int neckSide() {
        byte d = this.getDisplay();
        return d == DISPLAY_NECK_L ? 1 : d == DISPLAY_NECK_R ? -1 : 0;
    }

    public boolean isGuarding() {
        return this.getDisplay() == DISPLAY_GUARD;
    }

    public boolean isDustBathing() {
        return this.getDisplay() == DISPLAY_DUST;
    }

    public boolean isRearing() {
        return this.entityData.get(DATA_REARING);
    }

    /** Client, eased 0..1: necking (the neck held up, swung at the rival), with the rival's side (neckSideAnim). */
    public float neckAnim(float pt) {
        return Mth.lerp(pt, this.neckAnimO, this.neckAnim);
    }

    public float neckSideAnim() {
        return this.neckSideAnim;
    }

    public float dustAnim(float pt) {
        return Mth.lerp(pt, this.dustAnimO, this.dustAnim);
    }

    public float guardAnim(float pt) {
        return Mth.lerp(pt, this.guardAnimO, this.guardAnim);
    }

    public float rearAnim(float pt) {
        return Mth.lerp(pt, this.rearAnimO, this.rearAnim);
    }

    private static float ease(float v, boolean on, float rate) {
        return on ? Math.min(1.0F, v + rate) : Math.max(0.0F, v - rate);
    }

    @Override
    public void tick() {
        super.tick();
        this.riddenWalk().tick();
        this.seatDrop = this.isVehicle() ? SeatDrop.ease(this.seatDrop, SeatDrop.PARACERATHERIUM, Math.sqrt((this.getX() - this.xo) * (this.getX() - this.xo)
                + (this.getZ() - this.zo) * (this.getZ() - this.zo)) / Math.max(0.1F, this.seatScale())) : 0.0F;
        if (this.level().isClientSide()) {
            this.cReachO = this.cReach;
            this.cReach += (this.entityData.get(DATA_REACH) - this.cReach) * 0.1F;
            this.neckAnimO = this.neckAnim;
            this.dustAnimO = this.dustAnim;
            this.guardAnimO = this.guardAnim;
            this.rearAnimO = this.rearAnim;
            int side = this.neckSide();
            if (side != 0) this.neckSideAnim = Mth.clamp(this.neckSideAnim + 0.1F * side, -1.0F, 1.0F);
            this.neckAnim = ease(this.neckAnim, side != 0, 0.06F);
            this.dustAnim = ease(this.dustAnim, this.isDustBathing(), 0.04F);
            this.guardAnim = ease(this.guardAnim, this.isGuarding(), 0.07F);
            this.rearAnim = ease(this.rearAnim, this.isRearing(), 0.25F);
            float heat = this.heatLevel();
            this.heatAnim = this.heatAnim < 0.0F ? heat : this.heatAnim + Mth.clamp(heat - this.heatAnim, -0.02F, 0.02F);
        }
    }

    // ---- the long neck (the shared sauropod layer: SauropodPose - the neck's reach to the ground and the tree tops)

    /** (It rears for its stomp in its own poser, not the sauropods' browsing rear.) */
    @Override
    public float rearAmount(float pt) {
        return 0.0F;
    }

    @Override
    public float neckReach(float pt) {
        return Mth.lerp(pt, this.cReachO, this.cReach);
    }

    @Override
    public float sneezeProgress(float pt) {
        return -1.0F;
    }

    @Override
    public float songProgress(float pt) {
        return -1.0F;
    }

    /**
     * Its neck is carried steeply up from shoulders ~4.5 blocks high: to crop the grass or drink it bends right down
     * (a giraffe's reach; ParacerHarness checks the mouth gets to the ground).
     */
    @Override
    public float neckDownBend() {
        return NECK_DOWN_BEND;
    }

    public static final float NECK_DOWN_BEND = 2.4F;

    /** The neck's reach it wants now: to the plant it eats, down to drink, down to rest, up to face a threat. */
    private float wantedReach() {
        IndominusState st = this.getBehaviourState();
        if (st == IndominusState.DRINK) return -1.0F;
        float s = this.sizeScale() / PARACER_MODEL_SCALE;
        if (st == IndominusState.FEED) {
            Vec3 plant = this.feedTarget().point();
            double y = plant != null ? plant.y : this.getLookControl().getWantedY();
            float h = (float) (y - this.getY()) / Math.max(0.1F, s) + 0.3F;
            if (h <= HEAD_UP) {
                float low = 0.4F;
                return -1.0F + Mth.clamp((h - low) / (HEAD_UP - low), 0.0F, 1.0F);
            }
            return Mth.clamp((h - HEAD_UP) / (HEAD_HIGH - HEAD_UP), 0.0F, 1.0F);
        }
        if (st == IndominusState.SLEEP || st == IndominusState.REST || st == IndominusState.NEST) return -0.45F;
        if (st == IndominusState.THREAT || this.guardTicks > 0) return 0.3F;
        return 0.0F;
    }

    /** Client: the heat it feels (eased as it walks from biome to biome): the ear fanning. */
    public float heatAnim() {
        return Math.max(0.0F, this.heatAnim);
    }

    /** 0..1 how hot it is where it stands (the biome): it fans its ears to shed the heat (client and server). */
    public float heatLevel() {
        float t = this.level().getBiome(this.blockPosition()).value().getBaseTemperature();
        return Mth.clamp((t - 0.8F) / 1.2F, 0.0F, 1.0F);
    }

    private void updateDisplay() {
        byte d = DISPLAY_NONE;
        if (this.isAlive()) {
            if (this.neckRival != null && this.neckRival.isAlive()) {
                Vec3 to = this.neckRival.position().subtract(this.position());
                float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
                double right = -to.x * Mth.cos(yaw) - to.z * Mth.sin(yaw);       // > 0: the rival is on its left
                d = right > 0.0D ? DISPLAY_NECK_L : DISPLAY_NECK_R;
            } else if (this.getBehaviourState() == IndominusState.REST && this.dustBathing) {
                d = DISPLAY_DUST;
            } else if (this.guardTicks > 0 || this.isBaby() && this.sheltering) {
                d = DISPLAY_GUARD;
            }
        }
        if (d != this.getDisplay()) this.entityData.set(DATA_DISPLAY, d);
    }

    /** (Set by the goals: the poser's dust-bath roll, a calf under its mother.) */
    boolean dustBathing;
    boolean sheltering;

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new RiddenWalk.RiddenGoal<>(this));
        this.goalSelector.addGoal(1, new CalfShelterGoal(this));
        this.goalSelector.addGoal(2, new FightGoal(this));
        this.goalSelector.addGoal(3, new GuardCalfGoal(this));
        this.goalSelector.addGoal(4, new NeckFightGoal(this));
        this.goalSelector.addGoal(5, new StayGoal(this));
        this.goalSelector.addGoal(5, new CalfFollowMotherGoal(this));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(9, new DustBathGoal(this));
    }

    /** (Its own FightGoal replaces the shared charge: a giant rhino stomps, kicks and swings its neck.) */
    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.HEADBUTT;
    }

    /** A placid giant - but a mother warns off whatever comes too near her calf. */
    @Override
    public boolean territorial() {
        return IndominusConfig.paracerProtectiveMothers() && this.hasOwnCalf();
    }

    /** (The shared warning widens the circle x1.5 with calves about: a mother's is the config's radius.) */
    @Override
    public double warnRadius() {
        return IndominusConfig.paracerWarnRadius() / 1.5D;
    }

    @Override
    public double chargeRadius() {
        return Math.max(4.0D, IndominusConfig.paracerWarnRadius() * 0.45D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    /** The tree tops: leaves up to ~8 blocks up (the measured envelope: the lip reaches higher than its head). */
    @Override
    public int browseReach() {
        return 8;
    }

    /** Females and their calves in small herds. */
    @Override
    public int maxHerdSize() {
        return 5;
    }

    @Override
    public double herdRadius() {
        return 20.0D;
    }

    /** (Its own necking contests: NeckFightGoal.) */
    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** Its head is 7 blocks up: it sees far. */
    @Override
    public double watchRange() {
        return 36.0D;
    }

    /** A calf runs - to its mother (CalfShelterGoal), not away over the plain. */
    @Override
    public boolean fleesFromPredators() {
        return this.isBaby();
    }

    /** Drought-hardy: it browses cactus and dead bushes when it must (a camel's diet). */
    @Override
    public int extraPlantAppeal(BlockState state) {
        if (!IndominusConfig.paracerDroughtHardy()) return 0;
        if (state.is(Blocks.CACTUS)) return 4;
        if (state.is(Blocks.DEAD_BUSH)) return 3;
        return 0;
    }

    /** Hand-fed: the herbivores' foods, leaves, cactus and apples (its favourites). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(ItemTags.LEAVES) || stack.is(Items.CACTUS) || stack.is(Items.GLOW_BERRIES);
    }

    /** Drinks half as often as other animals (it holds out through the drought). */
    @Override
    public boolean isThirsty() {
        if (!super.isThirsty()) {
            this.dryTicks = 0;
            return false;
        }
        return !IndominusConfig.paracerDroughtHardy() || this.dryTicks > 4800;
    }

    @Override
    public void onDrank() {
        super.onDrank();
        this.dryTicks = 0;
    }

    // =========================================================================== mother and calf

    /** A calf's mother, if she is still alive and near (within 64 blocks). */
    @Nullable
    public Paraceratherium getMother() {
        if (!this.isBaby()) return null;
        if (this.mother != null && (!this.mother.isAlive() || this.mother.isBaby() || this.distanceToSqr(this.mother) > 64.0D * 64.0D)) {
            this.mother = null;
        }
        if (this.mother == null && --this.motherCheck <= 0) {
            this.motherCheck = 40 + this.random.nextInt(20);
            List<Paraceratherium> adults = this.level().getEntitiesOfClass(Paraceratherium.class, this.getBoundingBox().inflate(32.0D),
                    p -> p.isAlive() && !p.isBaby() && p.isFemale());
            Paraceratherium best = null;
            double bestD = Double.MAX_VALUE;
            for (Paraceratherium p : adults) {
                if (this.motherId != null && p.getUUID().equals(this.motherId)) {
                    best = p;
                    break;
                }
                double d = this.distanceToSqr(p);
                if (this.motherId == null && d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            if (best != null) {
                if (this.motherId == null) ModLog.info("{} takes {} as its MOTHER", ModLog.who(this), ModLog.who(best));
                this.motherId = best.getUUID();
                this.mother = best;
            }
        }
        return this.mother;
    }

    /** Her own calf is near (she is its mother). */
    public boolean hasOwnCalf() {
        return !this.ownCalves(20.0D).isEmpty();
    }

    public List<Paraceratherium> ownCalves(double range) {
        if (this.isBaby() || !this.isFemale()) return List.of();
        return this.level().getEntitiesOfClass(Paraceratherium.class, this.getBoundingBox().inflate(range),
                p -> p.isAlive() && p.isBaby() && p.getMother() == this);
    }

    /** A calf in danger: something hunts it, it is running from something, or its mother is fighting. */
    boolean calfInDanger() {
        if (!this.isBaby()) return false;
        Paraceratherium m = this.getMother();
        if (this.isFleeing() || this.isSoundFleeing()) return true;
        if (this.getLastHurtByMob() != null && this.tickCount - this.getLastHurtByMobTimestamp() < 200) return true;
        return m != null && (m.getTarget() != null || m.guardTicks > 0);
    }

    /** A predator spotted: the alarm; a mother stands over her calf against it (and goes for it if it comes on). */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        this.alarmTicks = 60;
        if (!this.isBaby() && IndominusConfig.paracerProtectiveMothers() && this.hasOwnCalf() && !this.isTame()) {
            if (this.guardThreat != predator) ModLog.info("{} stands over her calf against {}", ModLog.who(this), ModLog.who(predator));
            this.guardThreat = predator;
            this.guardTicks = 200;
        }
        super.onPredatorSpotted(predator);
    }

    /** A calf that is hurt (or hunted): its mother's FURY - harder blows, a longer chase. */
    @Override
    public void engage(LivingEntity e, int memory) {
        if (!this.level().isClientSide() && !this.isBaby() && IndominusConfig.paracerProtectiveMothers()) {
            for (Paraceratherium calf : this.ownCalves(24.0D)) {
                boolean hurtIt = calf.getLastHurtByMob() == e && calf.tickCount - calf.getLastHurtByMobTimestamp() < 200;
                boolean huntsIt = e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == calf;
                if (hurtIt || huntsIt) {
                    if (this.furyTicks <= 0) ModLog.info("{} - her calf attacked - goes for {} in FURY", ModLog.who(this), ModLog.who(e));
                    this.furyTicks = 900;
                    memory = Math.max(memory, 3600);
                    break;
                }
            }
        }
        super.engage(e, memory);
    }

    public boolean inFury() {
        return this.furyTicks > 0;
    }

    /** A calf and its mother don't shove each other apart: the calf can stand under her, between her legs. */
    @Override
    protected void doPush(Entity e) {
        if (e instanceof Paraceratherium p && p.isBaby() != this.isBaby()) return;
        super.doPush(e);
    }

    // =========================================================================== the fight: stomp, kick, neck

    /** How big it is next to the Indominus (the shared reach constants are at its scale). */
    private float size() {
        return this.sizeScale() / MODEL_SCALE;
    }

    private Vec3 forward() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.size();
        float fury = this.inFury() ? 1.35F : 1.0F;
        switch (action) {
            case STOMP -> {
                if (!IndominusConfig.paracerStompAndKick() && target != null) {          // (stomp off: only the pawing)
                    return;
                }
                // the rearing stomp: both fore feet brought down on what is in front of it
                Vec3 at = this.position().add(this.forward().scale(2.4D * s));
                AABB area = new AABB(at, at).inflate(2.0D * s, 1.5D, 2.0D * s).expandTowards(0.0D, 1.5D * s, 0.0D);
                for (LivingEntity e : this.strikeVictims(area, target)) {
                    if (!this.inArc(e, 3.6D, 70.0F, false) || !this.strikeClear(at.add(0.0D, 1.0D, 0.0D), e)) continue;
                    boolean small = e.getBbHeight() < 1.6F * Math.max(0.5F, s * 0.73F);
                    this.hurtOne(e, (small ? 2.0F : 1.6F) * fury, 1.4F);
                    if (e.isAlive()) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, small ? 3 : 1), this);
                }
                this.stompEffects(at);
            }
            case TAIL_WHIP -> {
                if (!IndominusConfig.paracerStompAndKick()) return;
                // the hind-leg kick at what is behind it: a heavy blow, thrown far
                Vec3 at = this.position().subtract(this.forward().scale(2.2D * s));
                AABB area = new AABB(at, at).inflate(2.0D * s, 1.0D, 2.0D * s).expandTowards(0.0D, 1.5D * s, 0.0D);
                for (LivingEntity e : this.strikeVictims(area, target)) {
                    if (!this.inArc(e, 3.6D, 70.0F, true) || !this.strikeClear(at.add(0.0D, 1.0D, 0.0D), e)) continue;
                    ModLog.info("{} KICKS {}", ModLog.who(this), ModLog.who(e));
                    this.hurtOne(e, 1.4F * fury, 2.8F);
                    e.push(0.0D, 0.35D, 0.0D);
                    e.hurtMarked = true;
                }
            }
            case HEADBUTT -> {
                // the neck swing: the heavy head clubbed sideways into whatever is in front of it
                Vec3 head = this.headCenter();
                List<LivingEntity> hits = target != null ? List.of(target)
                        : this.strikeVictims(new AABB(head, head).inflate(2.5D * s, 3.0D * s, 2.5D * s), null);
                for (LivingEntity e : hits) {
                    if (!e.isAlive() || !this.inArc(e, 4.8D, 65.0F, false) || e.distanceToSqr(head) > 4.5D * s * 4.5D * s) continue;
                    ModLog.info("{} swings its neck into {}", ModLog.who(this), ModLog.who(e));
                    this.hurtOne(e, 1.0F * fury, 1.8F);
                    Vec3 side = new Vec3(this.forward().z, 0.0D, -this.forward().x).scale(this.random.nextBoolean() ? 0.5D : -0.5D);
                    e.push(side.x, 0.2D, side.z);
                    e.hurtMarked = true;
                }
            }
            default -> super.resolveAttack(action, target);
        }
    }

    /** What a blow can hit: living things, not its own kind, not its owner (nor creative players). */
    private List<LivingEntity> strikeVictims(AABB area, @Nullable LivingEntity target) {
        return this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive() && !this.isFriend(e)
                && !this.hasPassenger(e) && !this.isOwnedBy(e) && !e.isPassengerOfSameVehicle(this)
                && !(e instanceof Paraceratherium p && (p.isSameSpecies(this) && e != target))
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                && !(e instanceof IndominusRex r && e != target && !this.isEnemy(r))
                && !(this.isTame() && e instanceof OwnableEntity o && this.getOwnerUUID().equals(o.getOwnerUUID())));
    }

    /** The ground shakes: a deep thud, dust thrown up round the fore feet. */
    private void stompEffects(Vec3 at) {
        float s = this.size();
        this.level().playSound(null, at.x, at.y, at.z, ModSounds.PARACER_STEP.get(), this.getSoundSource(), 3.0F, 0.75F);
        SoundEvent thud = VanillaSounds.get(VanillaSounds.RAVAGER_STEP);
        if (thud != null) this.level().playSound(null, at.x, at.y, at.z, thud, this.getSoundSource(), 1.5F, 0.4F);
        if (this.level() instanceof ServerLevel sl) {
            BlockState ground = this.level().getBlockState(BlockPos.containing(at.x, at.y - 0.5D, at.z));
            if (!ground.isAir()) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.2D, at.z, (int) (30 * s),
                        1.2D * s, 0.2D, 1.2D * s, 0.15D);
            }
        }
    }

    /** Can it strike now (AI or rider)? */
    private boolean canStrike() {
        return !this.isBaby() && this.onGround() && !this.isInWater() && !this.isActionLocked() && !this.isAttacking()
                && this.riderStrike == null && this.strikeCooldown <= 0 && !this.isDeadOrDying();
    }

    /** Starts a blow (the hit lands on the animation's hit frame, through resolveAttack). */
    boolean strike(IndominusAction action, @Nullable LivingEntity target, int cooldown) {
        if (!this.canStrike()) return false;
        if ((action == IndominusAction.STOMP || action == IndominusAction.TAIL_WHIP) && !IndominusConfig.paracerStompAndKick()) {
            action = IndominusAction.HEADBUTT;
        }
        this.strikeCooldown = cooldown;
        if (action == IndominusAction.STOMP) {                          // (the rearing stomp, not the pawing)
            this.rearTicks = action.duration;
            this.entityData.set(DATA_REARING, true);
        }
        if (target != null) {
            this.startAttack(action, target);
        } else {
            this.playAction(action);
            this.riderStrike = action;
            this.riderStrikeAt = this.tickCount + Math.max(1, action.hitTick);
        }
        return true;
    }

    // =========================================================================== taming (and the hooks for riding)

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
    public boolean isOwnedBy(@Nullable Entity e) {
        UUID owner = this.getOwnerUUID();
        return e != null && owner != null && owner.equals(e.getUUID());
    }

    /** It is this player's now (its imprinted friend, who hand-fed it enough). */
    @Override
    public void tame(Player player) {
        this.setOwnerUUID(player.getUUID());
        this.setPersistenceRequired();
        this.setTarget(null);
        this.getNavigation().stop();
        this.entityData.set(DATA_COMMAND, COMMAND_FOLLOW);
        this.guardThreat = null;
        this.guardTicks = 0;
        ModLog.info("{} is TAMED by {}", ModLog.who(this), player.getName().getString());
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) net.minecraft.advancements.CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.paraceratherium.tamed", this.getDisplayName()), true);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.5D, this.getZ(), 8, 0.8D, 0.4D, 0.8D, 0.0D);
        }
        this.playAction(IndominusAction.NUZZLE);
    }

    public byte getCommand() {
        return this.entityData.get(DATA_COMMAND);
    }

    /** The bond with its imprinted player (hand-feedings so far; tamed at [paraceratherium] tameFeedings). */
    public int getBond() {
        return this.bond;
    }

    /** The owner's player, if online. */
    @Nullable
    public Player getOwnerPlayer() {
        UUID id = this.getOwnerUUID();
        return id == null ? null : this.level().getPlayerByUUID(id);
    }

    /**
     * Hand-feeding: its imprinted player's feedings build the bond (one every 5 s counts) until it is TAMED. The owner,
     * sneaking with an empty hand, gives it its orders: follow - stay - wander. Then the riding part (RiddenWalk#interact:
     * a saddle on a grown, tamed one, shears to take it off, the owner's click on a saddled one to climb on, a second
     * player's click to climb on behind the owner); the owner's empty-handed click on an unsaddled one pets it.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean owner = this.isTame() && this.isOwnedBy(player);
        if (!(owner && stack.isEmpty() && (player.isShiftKeyDown() || !this.isSaddled()))) {
            InteractionResult riding = this.riddenWalk().interact(player, hand);
            if (riding != null) return riding;
        }
        if (this.isTame() && this.isOwnedBy(player) && stack.isEmpty() && player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
                byte next = (byte) ((this.getCommand() + 1) % 3);
                this.entityData.set(DATA_COMMAND, next);
                String key = next == COMMAND_FOLLOW ? "follow" : next == COMMAND_STAY ? "stay" : "wander";
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.paraceratherium." + key, this.getDisplayName()), true);
                this.getNavigation().stop();
                if (!this.isActionLocked()) this.playAction(IndominusAction.ALERT_SNAP);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        boolean food = this.isFood(stack);
        InteractionResult r = super.mobInteract(player, hand);
        if (food && r.consumesAction() && !this.level().isClientSide() && IndominusConfig.paracerTaming() && !this.isTame() && this.isFriend(player)) {
            long now = this.level().getGameTime();
            if (now - this.lastBondFeed >= 100L) {
                this.lastBondFeed = now;
                this.bond++;
                int need = IndominusConfig.paracerTameFeedings();
                ModLog.info("{} hand-fed by {} - bond {}/{}", ModLog.who(this), player.getName().getString(), this.bond, need);
                if (this.bond >= need) {
                    this.tame(player);
                } else if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() + 0.3D, this.getZ(), 4,
                            0.5D, 0.3D, 0.5D, 0.0D);
                }
            }
        }
        return r;
    }

    // =========================================================================== RIDING (GroundMount: the framework the Mammoth introduced)
    //
    //  - who rides: a grown, tamed one, saddled, ridden by its owner (RiddenWalk.controller) - not while dust-bathing or
    //    necking; a second player may climb on behind (two seats);
    //  - the gait: a slow walk; the sprint key a heavy TROT (the riding stamina) that shoulders small mobs aside;
    //  - the JUMP key (onRiderAction): a tap - the REARING STOMP in front; held over half way - the hind-leg KICK if
    //    anything is behind it, otherwise the NECK SWING in front. The blows never touch its riders or its owner.
    //  - its own goals stand down while ridden: RiddenGoal at 0; CalfShelter, Guard, Neck fights, Stay / Follow, the dust
    //    bath and the fight goal all check isVehicle().

    /** The rearing stomp on whatever is in front of it. */
    public boolean riderStomp() {
        return this.strike(IndominusAction.STOMP, null, 40);
    }

    /** The hind-leg kick at whatever is behind it. */
    public boolean riderKick() {
        return this.strike(IndominusAction.TAIL_WHIP, null, 30);
    }

    /** The neck swing at whatever is in front of it. */
    public boolean riderNeckSwing() {
        return this.strike(IndominusAction.HEADBUTT, null, 24);
    }

    @Override
    public WalkMountProfile walkProfile() {
        return PROFILE;
    }

    @Override
    public RiddenWalk riddenWalk() {
        if (this.ride == null) this.ride = new RiddenWalk(this);
        return this.ride;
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

    /** Riders get off beside it onto the ground, not from the top of its back. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.riddenWalk().dismountSpot(passenger);
    }

    /** Each rider in their seat - sunk with the saddle as the gait carries the body lower ({@link SeatDrop}). */
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        double drop = this.seatDrop * this.seatScale();
        this.riddenWalk().positionRider(passenger, (e, x, y, z) -> callback.accept(e, x, y - drop, z));
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.riddenWalk().steer(player);
    }

    /** Reared up for the stomp it doesn't walk on. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return this.isRearing() ? Vec3.ZERO : this.riddenWalk().input(player);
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

    /** Ridden only with [paraceratherium] riding on, and not in the middle of a dust bath or a necking bout. */
    @Override
    public boolean canBeRidden() {
        return IndominusConfig.paracerRiding() && !this.isDustBathing() && !this.isNecking();
    }

    @Override
    public float seatScale() {
        return this.modelScale() / PARACER_MODEL_SCALE;
    }

    /** The trot shoulders small mobs aside - not its own kind, not its friend (config: chargeKnockAside). */
    @Override
    public boolean mayChargeInto(LivingEntity e) {
        return IndominusConfig.paracerChargeKnock() && !(e instanceof Paraceratherium) && !this.isFriend(e);
    }

    /**
     * The jump key: a tap (the bar under half) - it REARS and STOMPS on what is in front of it; held over half - the
     * hind-leg KICK if anything is behind it, otherwise the NECK SWING in front. Each costs a little riding stamina.
     */
    @Override
    public void onRiderAction(int power) {
        if (this.getRideStamina() < 0.08F) return;
        boolean done;
        String what;
        if (power < 50) {
            done = this.riderStomp();
            what = "REARS and STOMPS";
        } else {
            Vec3 at = this.position().subtract(this.forward().scale(2.2D * this.size()));
            AABB behind = new AABB(at, at).inflate(2.0D * this.size(), 1.0D, 2.0D * this.size()).expandTowards(0.0D, 1.5D * this.size(), 0.0D);
            boolean anything = this.strikeVictims(behind, null).stream().anyMatch(e -> this.inArc(e, 3.6D, 70.0F, true));
            done = anything ? this.riderKick() : this.riderNeckSwing();
            what = anything ? "KICKS behind" : "swings its NECK";
        }
        if (done) {
            this.setRideStamina(this.getRideStamina() - (power < 50 ? 0.08F : 0.05F));
            ModLog.info("{} {} for its rider", ModLog.who(this), what);
        }
    }

    @Override
    public boolean isSaddled() {
        return (this.entityData.get(DATA_MOUNT) & M_SADDLED) != 0;
    }

    @Override
    public void setSaddled(boolean saddled) {
        this.setMountFlag(M_SADDLED, saddled);
    }

    private void setMountFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_MOUNT);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_MOUNT, n);
    }

    /** "Sitting" for the ride framework is its own STAY order (not sitting: back to FOLLOW from STAY; WANDER kept). */
    @Override
    public boolean isSitting() {
        return this.getCommand() == COMMAND_STAY;
    }

    @Override
    public void setSitting(boolean sitting) {
        if (sitting) {
            this.entityData.set(DATA_COMMAND, COMMAND_STAY);
            this.getNavigation().stop();
        } else if (this.getCommand() == COMMAND_STAY) {
            this.entityData.set(DATA_COMMAND, COMMAND_FOLLOW);
        }
    }

    @Override
    public float getRideStamina() {
        return this.entityData.get(DATA_STAMINA);
    }

    @Override
    public void setRideStamina(float stamina) {
        this.entityData.set(DATA_STAMINA, Mth.clamp(stamina, 0.0F, 1.0F));
    }

    @Override
    public boolean isRiddenCharging() {
        return (this.entityData.get(DATA_MOUNT) & M_TROT) != 0;
    }

    @Override
    public void setRiddenCharging(boolean charging) {
        this.setMountFlag(M_TROT, charging);
    }

    /** No fights picked while it is steered; never its owner. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.riddenWalk().blocksTarget() || this.isTame() && this.isOwnedBy(target))) return;
        super.setTarget(target);
    }

    /** A tamed one with its owner near (or told to stay) is CALM at a sound; away from its owner it reacts as its kind does. */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        com.prehistoricreborn.entity.sound.SoundResponse own = super.soundResponse();
        if (!this.isTame()) return own;
        Player owner = this.getOwnerPlayer();
        boolean near = owner != null && this.distanceToSqr(owner) < 24.0D * 24.0D;
        return com.prehistoricreborn.entity.sound.SoundResponse.resolve(own, true, this.getCommand() == COMMAND_STAY, near,
                IndominusConfig.preyFleeFromSounds());
    }

    /** Never against its owner or its owner's pets. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isTame()) {
            if (this.isOwnedBy(e)) return false;
            if (e instanceof OwnableEntity o && this.getOwnerUUID().equals(o.getOwnerUUID())) return false;
        }
        return super.isHuntable(e);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.neckRival != null && (this.tickCount + this.getId()) % 20 == 0
                && (this.neckRival.isRemoved() || !this.neckRival.isAlive() || this.neckRival.neckRival != this)) {
            this.neckRival = null;                                                // (the other one is gone: the contest is off)
        }
        this.riddenWalk().serverTick();
        if (this.isVehicle() && this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.THREAT) {
            this.setBehaviourState(IndominusState.IDLE);
        }
        if (this.strikeCooldown > 0) this.strikeCooldown--;
        if (this.rearTicks > 0 && --this.rearTicks <= 0) this.entityData.set(DATA_REARING, false);
        float reach = this.wantedReach();
        if (Math.abs(reach - this.entityData.get(DATA_REACH)) > 0.02F) this.entityData.set(DATA_REACH, reach);
        if (this.alarmTicks > 0) this.alarmTicks--;
        if (this.furyTicks > 0) this.furyTicks--;
        if (this.neckCooldown > 0) this.neckCooldown--;
        if (this.dustCooldown > 0) this.dustCooldown--;
        if (super.isThirsty()) this.dryTicks++;
        // the guard over the calf ends when the hunter has gone, or the calf has
        if (this.guardTicks > 0 && (--this.guardTicks <= 0 || this.guardThreat == null || !this.guardThreat.isAlive()
                || this.distanceToSqr(this.guardThreat) > 40.0D * 40.0D || !this.hasOwnCalf())) {
            this.guardTicks = 0;
            this.guardThreat = null;
        }
        // a rider's strike lands on its hit frame
        if (this.riderStrike != null && this.tickCount >= this.riderStrikeAt) {
            IndominusAction a = this.riderStrike;
            this.riderStrike = null;
            this.resolveAttack(a, null);
        }
        // slow growth: a calf takes [paraceratherium] calfGrowthDays to grow up (vanilla: one day)
        if (this.isBaby() && this.getAge() < -2) {
            double days = Math.max(1.0D, IndominusConfig.paracerCalfGrowthDays());
            this.growthDebt += (float) (1.0D - 1.0D / days);
            if (this.growthDebt >= 1.0F) {
                int n = (int) this.growthDebt;
                this.growthDebt -= n;
                this.setAge(this.getAge() - n);
            }
        }
        this.updateDisplay();
    }

    @Override
    public void die(DamageSource source) {
        if (this.neckRival != null) this.neckRival.neckRival = null;
        this.neckRival = null;
        super.die(source);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(new ItemStack(Items.SADDLE));
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.paracerNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.paracerMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.paracerAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.paracerArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Paraceratherium && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Paraceratherium;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int coat = mate instanceof Paraceratherium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PARACERATHERIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, coat);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Paraceratherium baby = ModEntities.PARACERATHERIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Paraceratherium p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            if (this.isFemale()) baby.motherId = this.getUUID();
            else if (otherParent instanceof Paraceratherium p && p.isFemale()) baby.motherId = p.getUUID();
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.motherId != null) tag.putUUID("Mother", this.motherId);
        UUID owner = this.getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putByte("Command", this.getCommand());
        tag.putInt("Bond", this.bond);
        tag.putInt("NeckCooldown", this.neckCooldown);
        tag.putInt("DryTicks", this.dryTicks);
        tag.putBoolean("Saddled", this.isSaddled());
        tag.putFloat("RideStamina", this.getRideStamina());
        this.riddenWalk().save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.motherId = tag.hasUUID("Mother") ? tag.getUUID("Mother") : null;
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.entityData.set(DATA_COMMAND, (byte) Mth.clamp(tag.getByte("Command"), 0, 2));
        this.bond = tag.getInt("Bond");
        if (tag.contains("NeckCooldown")) this.neckCooldown = tag.getInt("NeckCooldown");
        this.dryTicks = tag.getInt("DryTicks");
        this.setSaddled(tag.getBoolean("Saddled"));
        if (tag.contains("RideStamina")) this.setRideStamina(tag.getFloat("RideStamina"));
        this.riddenWalk().load(tag);
    }

    /** A tamed one stays put when you leave. */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isTame() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    // =========================================================================== spawning

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkParaceratheriumSpawnRules(EntityType<Paraceratherium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                         BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Paraceratherium recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.PARACER_CALF.get()
                    : this.alarmTicks > 0 || this.getTarget() != null || this.guardTicks > 0 ? ModSounds.PARACER_ALARM.get()
                    : ModSounds.PARACER_CALL.get();
            case HEADBUTT, STOMP, TAIL_WHIP, BITE -> this.isBaby() ? ModSounds.PARACER_CALF.get() : ModSounds.PARACER_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.PARACER_CALF.get() : ModSounds.PARACER_THREAT.get();
            case STAGGER -> ModSounds.PARACER_STEP.get();
            case CHIRP -> ModSounds.PARACER_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN, SNIFF -> this.isBaby() ? ModSounds.PARACER_CALF.get() : ModSounds.PARACER_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? 1.2F : 4.0F;               // the contact call carries far over the plain
            case HISS, SNARL, FRILL_DISPLAY -> 2.2F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.PARACER_CALF.get() : ModSounds.PARACER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.PARACER_CALF.get() : ModSounds.PARACER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PARACER_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.9F : 2.0F;
    }

    /** (The calf's calls are already pitched up from the recordings: only a little variation.) */
    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.08F : 0.96F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PARACER_STEP.get();
    }

    // =========================================================================== goals

    /**
     * The fight (the shared HerbivoreDefendGoal's place): it closes in on its enemy at a heavy trot and fights with
     * what it has - the REARING STOMP on something small in front of it, the NECK SWING into something big, the hind
     * KICK at whatever gets behind it - and drives it off rather than hunting it down (a mother in her fury chases
     * further).
     */
    static final class FightGoal extends Goal {
        private final Paraceratherium rex;
        private Vec3 home = Vec3.ZERO;
        private int unseen;
        private int repath;

        FightGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.rex.getTarget();
            return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isRetreating() && !this.rex.isFleeing() && !this.rex.isVehicle()
                    && this.rex.getBehaviourState() != IndominusState.SUBMIT && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public void start() {
            this.home = this.rex.position();
            this.unseen = 0;
            this.repath = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
            LivingEntity t = this.rex.getTarget();
            if (t != null && !this.rex.isActionLocked()) {
                this.rex.turnBodyToward(t.getX(), t.getZ(), 30.0F);
                this.rex.playAction(IndominusAction.SNARL);            // the snort and the head tossed up: here it comes
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.rex.getTarget();
            if (t == null) return;
            boolean sees = this.rex.hasLineOfSight(t);
            this.unseen = sees ? 0 : this.unseen + 1;
            double chase = (22.0D + 8.0D * this.rex.sizeScale()) * (this.rex.inFury() ? 1.8D : 1.0D);
            if (this.unseen > 140 || t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 12.0D * 12.0D
                    || this.rex.distanceToSqr(t) > 56.0D * 56.0D) {
                ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
                this.rex.setTarget(null);
                if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
                return;
            }
            if (this.rex.isAttacking() || this.rex.isActionLocked()) return;
            this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
            boolean small = t.getBbHeight() < 2.6F;
            // behind it: the hind-leg kick
            if (this.rex.inArc(t, 3.4D, 65.0F, true) && !this.rex.inArc(t, 3.4D, 100.0F, false)) {
                this.rex.getNavigation().stop();
                if (this.rex.strike(IndominusAction.TAIL_WHIP, t, 34)) ModLog.info("{} lashes out behind at {}", ModLog.who(this.rex), ModLog.who(t));
                return;
            }
            // in front, in reach: the stomp on something small, the neck swing into something big
            boolean stompReach = this.rex.inArc(t, 3.4D, 40.0F, false);
            boolean neckReach = this.rex.inArc(t, 4.6D, 40.0F, false) && t.distanceToSqr(this.rex.headCenter()) < Math.pow(4.6D * this.rex.size(), 2);
            if (stompReach && small || neckReach) {
                this.rex.getNavigation().stop();
                if (small && stompReach) this.rex.strike(IndominusAction.STOMP, t, 44);
                else this.rex.strike(IndominusAction.HEADBUTT, t, 26);
                return;
            }
            // close beside it: turn to face it (or to kick)
            if (this.rex.inArc(t, 4.0D, 180.0F, false)) {
                this.rex.getNavigation().stop();
                this.rex.turnBodyToward(t.getX(), t.getZ(), 7.0F);
                return;
            }
            if (--this.repath <= 0) {
                this.repath = 10;
                this.rex.getNavigation().moveTo(t, this.rex.inFury() ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT * 1.1D);
            }
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    /**
     * A calf keeps close to its mother: never more than a few blocks from her side, and when danger comes it runs in
     * UNDER her - between her long legs - and stays there until the danger has gone (Walking with Beasts).
     */
    static final class CalfShelterGoal extends Goal {
        private final Paraceratherium calf;
        @Nullable
        private Paraceratherium mother;
        private int calm;

        CalfShelterGoal(Paraceratherium calf) {
            this.calf = calf;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (!this.calf.isBaby() || !IndominusConfig.paracerCalfShelter() || this.calf.isVehicle() || this.calf.isPassenger()
                    || (this.calf.tickCount + this.calf.getId()) % 4 != 0) return false;
            if (!this.calf.calfInDanger()) return false;
            this.mother = this.calf.getMother();
            return this.mother != null && this.calf.distanceToSqr(this.mother) < 40.0D * 40.0D;
        }

        @Override
        public boolean canContinueToUse() {
            Paraceratherium m = this.mother;
            return m != null && m.isAlive() && this.calf.isBaby() && this.calm < 100 && this.calf.distanceToSqr(m) < 48.0D * 48.0D;
        }

        @Override
        public void start() {
            this.calm = 0;
            this.calf.sheltering = true;
            ModLog.info("{} runs in UNDER its mother {}", ModLog.who(this.calf), ModLog.who(this.mother));
            if (!this.calf.isActionLocked()) this.calf.playAction(IndominusAction.CHIRP);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Paraceratherium m = this.mother;
            if (m == null) return;
            this.calm = this.calf.calfInDanger() ? 0 : this.calm + 1;
            this.calf.claimState();
            // the spot under her belly, between her fore and hind legs (a little behind her centre)
            Vec3 under = m.position().subtract(m.forward().scale(0.3D * m.size()));
            double d = this.calf.position().distanceToSqr(under);
            if (d > 6.0D * 6.0D) {
                if (this.calf.getNavigation().isDone() || this.calf.tickCount % 10 == 0) this.calf.getNavigation().moveTo(under.x, under.y, under.z, IndominusRex.SPEED_RUN);
            } else if (d > 0.35D * 0.35D) {
                this.calf.getNavigation().stop();
                this.calf.getMoveControl().setWantedPosition(under.x, under.y, under.z, IndominusRex.SPEED_TROT);
            } else {
                this.calf.getNavigation().stop();
                this.calf.turnBodyToward(this.calf.getX() + m.forward().x, this.calf.getZ() + m.forward().z, 10.0F);   // facing as she faces
            }
        }

        @Override
        public void stop() {
            this.calf.sheltering = false;
            this.calf.getNavigation().stop();
            this.mother = null;
        }
    }

    /** A calf (with no player it imprinted on) follows its mother closely - a few blocks off her flank. */
    static final class CalfFollowMotherGoal extends Goal {
        private final Paraceratherium calf;
        @Nullable
        private Paraceratherium mother;
        private int repath;

        CalfFollowMotherGoal(Paraceratherium calf) {
            this.calf = calf;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        private double keep() {
            return 2.5D + (this.mother == null ? 0.0D : this.mother.getBbWidth() * 0.6D);
        }

        @Override
        public boolean canUse() {
            if (!this.calf.isBaby() || this.calf.hasFriend() || !IndominusConfig.paracerCalfShelter() || this.calf.getTarget() != null
                    || this.calf.isActionLocked() || (this.calf.tickCount + this.calf.getId()) % 10 != 0) return false;
            this.mother = this.calf.getMother();
            return this.mother != null && this.calf.distanceToSqr(this.mother) > this.keep() * this.keep() * 1.6D;
        }

        @Override
        public boolean canContinueToUse() {
            Paraceratherium m = this.mother;
            return m != null && m.isAlive() && this.calf.isBaby() && this.calf.getTarget() == null
                    && this.calf.distanceToSqr(m) > this.keep() * this.keep() && this.calf.distanceToSqr(m) < 64.0D * 64.0D;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            Paraceratherium m = this.mother;
            if (m == null) return;
            this.calf.getLookControl().setLookAt(m, 20.0F, 20.0F);
            if (--this.repath > 0) return;
            this.repath = 10;
            double d = this.calf.distanceToSqr(m);
            this.calf.getNavigation().moveTo(m, d > 10.0D * 10.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
            if (d > 20.0D * 20.0D && !this.calf.isActionLocked() && this.calf.random.nextInt(4) == 0) this.calf.playAction(IndominusAction.CHIRP);
        }

        @Override
        public void stop() {
            this.calf.getNavigation().stop();
            this.mother = null;
        }
    }

    /**
     * A mother with a hunter about: she goes to stand OVER her calf (it runs in under her) and faces the hunter in her
     * threat display - head up, ears back, snorting - and goes for it if it comes on (HerbivoreDinosaur keeps watch).
     */
    static final class GuardCalfGoal extends Goal {
        private final Paraceratherium rex;
        private int ticks;

        GuardCalfGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.guardTicks > 0 && this.rex.guardThreat != null && this.rex.getTarget() == null && !this.rex.isVehicle()
                    && !this.rex.isBaby() && !this.rex.isFleeing();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.rex.setBehaviourState(IndominusState.THREAT);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity threat = this.rex.guardThreat;
            if (threat == null) return;
            this.ticks++;
            this.rex.claimState();
            this.rex.setBehaviourState(IndominusState.THREAT);
            List<Paraceratherium> calves = this.rex.ownCalves(20.0D);
            Paraceratherium calf = calves.isEmpty() ? null : calves.get(0);
            if (calf != null && this.rex.distanceToSqr(calf) > 2.0D * 2.0D) {
                // over the calf, a little on the hunter's side of it
                Vec3 to = threat.position().subtract(calf.position());
                Vec3 spot = calf.position().add(to.lengthSqr() < 1.0E-4D ? Vec3.ZERO : to.normalize().scale(0.6D));
                this.rex.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, IndominusRex.SPEED_WALK);
            } else {
                this.rex.getNavigation().stop();
                this.rex.turnBodyToward(threat.getX(), threat.getZ(), 6.0F);
            }
            this.rex.getLookControl().setLookAt(threat, 30.0F, 30.0F);
            if (!this.rex.isActionLocked() && this.ticks % 50 == 25) this.rex.playAction(IndominusAction.FRILL_DISPLAY);
            if (this.rex.distanceToSqr(threat) < 11.0D * 11.0D) this.rex.engage(threat, 2400);   // it came on: she goes for it
        }

        @Override
        public void stop() {
            if (this.rex.getBehaviourState() == IndominusState.THREAT && this.rex.getTarget() == null) this.rex.setBehaviourState(IndominusState.IDLE);
        }
    }

    /**
     * Rival males NECKING, like giraffes: side by side, they swing their long necks and heavy heads into each other in
     * turn, shoving, until one gives way (the weaker - health, boldness, a little luck - backs off and submits). Nobody
     * is killed: a fight that drags on, or leaves either of them badly hurt, ends.
     */
    static final class NeckFightGoal extends Goal {
        private final Paraceratherium rex;
        @Nullable
        private Paraceratherium rival;
        private int ticks;
        private int blows;
        private boolean done;

        NeckFightGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private static boolean fit(Paraceratherium h) {
            IndominusState s = h.getBehaviourState();
            return h.isAlive() && !h.isBaby() && !h.isFemale() && h.neckRival == null && h.neckCooldown <= 0 && !h.isLethargic() && !h.isTame()
                    && h.getHealth() > h.getMaxHealth() * 0.75F && h.getTarget() == null && !h.isInLove() && !h.isFleeing() && !h.isVehicle()
                    && (s == IndominusState.IDLE || s == IndominusState.FEED || s == IndominusState.ALERT);
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.paracerNeckFights() || !fit(this.rex) || this.rex.getRandom().nextInt(400) != 0) return false;
            for (Paraceratherium h : this.rex.level().getEntitiesOfClass(Paraceratherium.class, this.rex.getBoundingBox().inflate(16.0D),
                    h -> h != this.rex && fit(h))) {
                this.rival = h;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Paraceratherium r = this.rival;
            return !this.done && r != null && r.isAlive() && r.neckRival == this.rex && this.ticks < 700 && this.rex.getTarget() == null
                    && r.getTarget() == null && this.rex.getHealth() > this.rex.getMaxHealth() * 0.55F && r.getHealth() > r.getMaxHealth() * 0.55F
                    && !this.rex.isFleeing() && !r.isFleeing() && this.rex.getBehaviourState() != IndominusState.SUBMIT;
        }

        @Override
        public void start() {
            Paraceratherium r = this.rival;
            if (r == null) return;
            ModLog.info("{} and {} square up - NECKING", ModLog.who(this.rex), ModLog.who(r));
            this.ticks = 0;
            this.blows = 0;
            this.done = false;
            this.rex.neckRival = r;
            r.neckRival = this.rex;
            this.rex.playAction(IndominusAction.SNARL);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private static float strength(Paraceratherium p) {
            return p.getHealth() / p.getMaxHealth() + p.getBoldness() * 0.3F + p.getRandom().nextFloat() * 0.25F;
        }

        @Override
        public void tick() {
            Paraceratherium r = this.rival;
            if (r == null) return;
            this.ticks++;
            this.rex.claimState();
            r.claimState();
            // side by side, facing the same way, a body-width apart
            double gap = (this.rex.getBbWidth() + r.getBbWidth()) * 0.5D + 0.6D;
            double d = Math.sqrt(this.rex.distanceToSqr(r));
            r.getNavigation().stop();
            if (d > gap + 2.5D) {
                this.rex.getNavigation().moveTo(r, IndominusRex.SPEED_WALK);
                r.getLookControl().setLookAt(this.rex, 20.0F, 20.0F);
                return;
            }
            this.rex.getNavigation().stop();
            float lineYaw = (float) (Mth.atan2(r.getZ() - this.rex.getZ(), r.getX() - this.rex.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            float along = lineYaw + 90.0F;                       // (perpendicular to the line between them: side by side)
            if (Math.abs(Mth.wrapDegrees(along - this.rex.yBodyRot)) > 90.0F) along += 180.0F;
            this.rex.setYRot(Mth.approachDegrees(this.rex.getYRot(), along, 4.0F));
            this.rex.yBodyRot = this.rex.getYRot();
            r.setYRot(Mth.approachDegrees(r.getYRot(), along, 4.0F));
            r.yBodyRot = r.getYRot();
            this.rex.getLookControl().setLookAt(r, 20.0F, 20.0F);
            r.getLookControl().setLookAt(this.rex, 20.0F, 20.0F);
            if (d < gap - 0.5D) {                               // (shoved too close: step apart)
                Vec3 away = this.rex.position().subtract(r.position());
                if (away.horizontalDistanceSqr() > 1.0E-4D) {
                    away = new Vec3(away.x, 0.0D, away.z).normalize().scale(0.05D);
                    this.rex.push(away.x, 0.0D, away.z);
                }
            }
            if (this.ticks > 30 && this.ticks % 32 == 0) {
                Paraceratherium swinger = this.blows % 2 == 0 ? this.rex : r;
                Paraceratherium hit = swinger == this.rex ? r : this.rex;
                if (!swinger.isActionLocked()) swinger.playAction(IndominusAction.HEADBUTT);
                Vec3 dir = hit.position().subtract(swinger.position());
                dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(dir.x, 0.0D, dir.z).normalize();
                hit.push(dir.x * 0.25D, 0.0D, dir.z * 0.25D);
                hit.rawHurt(hit.damageSources().mobAttack(swinger), 2.0F);
                this.blows++;
            }
            if (this.blows >= 6 + this.rex.getRandom().nextInt(5)) {
                float mine = strength(this.rex), theirs = strength(r);
                Paraceratherium winner = mine >= theirs ? this.rex : r;
                Paraceratherium loser = winner == this.rex ? r : this.rex;
                ModLog.info("{} wins the necking - {} gives way", ModLog.who(winner), ModLog.who(loser));
                loser.beginSubmit(winner, 140, true);
                winner.playAction(IndominusAction.ROAR);
                this.done = true;
            }
        }

        @Override
        public void stop() {
            Paraceratherium r = this.rival;
            if (r != null) {
                r.neckRival = null;
                r.neckCooldown = 3000 + r.getRandom().nextInt(3000);
            }
            this.rex.neckRival = null;
            this.rex.neckCooldown = 3000 + this.rex.getRandom().nextInt(3000);
            this.rival = null;
        }
    }

    /**
     * The DUST BATH: on sand, red sand, coarse dirt or the badlands' terracotta (more often in the heat, or when it has a
     * harmful effect), it lies down and rolls, raising clouds of dust, to coat its hide against the sun and the flies;
     * then gets up and shakes - the dust takes harmful effects with it, and it heals a little.
     */
    static final class DustBathGoal extends Goal {
        private final Paraceratherium rex;
        private int ticks;
        private int length;
        private BlockState ground = Blocks.SAND.defaultBlockState();

        DustBathGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean dusty() {
            BlockState s = this.rex.level().getBlockState(this.rex.blockPosition().below());
            if (s.is(BlockTags.SAND) || s.is(Blocks.COARSE_DIRT) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.SUSPICIOUS_SAND)) {
                this.ground = s;
                return true;
            }
            return false;
        }

        private boolean harmed() {
            return this.rex.getActiveEffects().stream().anyMatch(e -> !e.getEffect().value().isBeneficial());
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.paracerDustBaths() || this.rex.dustCooldown > 0 || this.rex.isVehicle()) return false;
            if (this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null || this.rex.isFleeing()
                    || !this.rex.onGround() || this.rex.isInWater() || this.rex.isActionLocked() || this.rex.isInLove()) return false;
            if (this.rex.isTame() && this.rex.getCommand() == COMMAND_FOLLOW) return false;
            int chance = this.harmed() ? 20 : this.rex.heatLevel() > 0.5F ? 150 : 400;
            return this.rex.random.nextInt(chance) == 0 && this.dusty();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.length = 120 + this.rex.random.nextInt(80);
            this.rex.getNavigation().stop();
            this.rex.setBehaviourState(IndominusState.REST);
            this.rex.dustBathing = true;
            ModLog.debug("{} takes a dust bath", ModLog.who(this.rex));
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < this.length && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isVehicle()
                    && this.rex.getBehaviourState() == IndominusState.REST;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.rex.getNavigation().stop();
            this.rex.claimState();
            if (this.ticks > 25 && this.ticks % 6 == 0 && this.rex.level() instanceof ServerLevel sl) {
                float s = this.rex.size();
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.ground), this.rex.getX(), this.rex.getY() + 0.6D * s,
                        this.rex.getZ(), 10, 1.4D * s, 0.5D * s, 1.4D * s, 0.05D);
                if (this.ticks % 18 == 0) this.rex.playSound(this.ground.getSoundType().getStepSound(), 0.9F, 0.6F);
            }
        }

        @Override
        public void stop() {
            boolean done = this.ticks >= this.length;
            this.rex.dustBathing = false;
            this.rex.dustCooldown = 2400 + this.rex.random.nextInt(2400);
            if (this.rex.getBehaviourState() == IndominusState.REST) this.rex.setBehaviourState(IndominusState.IDLE);
            if (done) {
                this.rex.playAction(IndominusAction.SHAKE);           // the dust shaken out of its folds
                List<Holder<net.minecraft.world.effect.MobEffect>> bad = this.rex.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                        .filter(e -> !e.value().isBeneficial()).toList();
                bad.forEach(this.rex::removeEffect);
                this.rex.heal(this.rex.getMaxHealth() * 0.05F);
            }
        }
    }

    /** A tamed one told to STAY waits where it is (it still eats what it can reach, and fights back). */
    static final class StayGoal extends Goal {
        private final Paraceratherium rex;

        StayGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.rex.isTame() && this.rex.getCommand() == COMMAND_STAY && this.rex.getTarget() == null && !this.rex.isVehicle();
        }

        @Override
        public void start() {
            this.rex.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.rex.getNavigation().stop();
        }
    }

    /** A tamed one told to FOLLOW keeps near its owner (it does not wander off with the herd). */
    static final class FollowOwnerGoal extends Goal {
        private final Paraceratherium rex;
        @Nullable
        private Player owner;
        private int repath;

        FollowOwnerGoal(Paraceratherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isTame() || this.rex.getCommand() != COMMAND_FOLLOW || this.rex.getTarget() != null || this.rex.isVehicle()
                    || this.rex.isActionLocked()) return false;
            this.owner = this.rex.getOwnerPlayer();
            return this.owner != null && !this.owner.isSpectator() && this.rex.distanceToSqr(this.owner) > 10.0D * 10.0D
                    && this.rex.distanceToSqr(this.owner) < 96.0D * 96.0D;
        }

        @Override
        public boolean canContinueToUse() {
            Player o = this.owner;
            return o != null && o.isAlive() && this.rex.isTame() && this.rex.getCommand() == COMMAND_FOLLOW && this.rex.getTarget() == null
                    && this.rex.distanceToSqr(o) > 6.0D * 6.0D && this.rex.distanceToSqr(o) < 96.0D * 96.0D && !this.rex.isVehicle();
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            Player o = this.owner;
            if (o == null) return;
            this.rex.getLookControl().setLookAt(o, 20.0F, 20.0F);
            if (--this.repath > 0) return;
            this.repath = 10;
            this.rex.getNavigation().moveTo(o, this.rex.distanceToSqr(o) > 20.0D * 20.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
            this.owner = null;
        }
    }
}
