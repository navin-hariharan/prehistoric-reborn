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
import com.prehistoricreborn.util.ModLog;
import net.minecraft.advancements.CriteriaTriggers;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Elasmotherium sibiricum, the "Siberian unicorn": a giant rhinoceros of the Pleistocene Eurasian steppe - about 4.5 m
 * long, over 2 m at the shoulder, ~3.5 t - that lived until at least 39,000 years ago. A MAMMAL (lab-made, from an egg
 * block like every animal in the mod). On the shared herbivore brain ({@link HerbivoreDinosaur}: grazing, a herd with a
 * leader, keeping watch, defending its calves, territory, imprinting) and the shared quadruped rig (QuadrupedModel +
 * ElasmotheriumPoser). Its own:
 * <ul>
 *   <li><b>The horn CHARGE</b> ({@link ElasmotheriumCharge}): it squares up, paws the ground twice and snorts, then
 *       thunders in a long, straight gallop - the faster it goes the harder the horn hits (momentum) and the less it can
 *       turn; the first big thing in its way is gored and thrown, small ones are tossed aside; dodge at the last moment
 *       and it overshoots and skids; a wall at full tilt staggers it.</li>
 *   <li><b>It gallops</b>: long legs for a rhino - it runs down, or away from, nearly anything on open ground (the
 *       head-pumping gallop: ElasmotheriumPoser).</li>
 *   <li><b>Territorial bulls, horn duels</b>: a bull warns off players who come too close (the snort, the pawing) and
 *       charges if they keep coming; rival bulls hold ritual HORN DUELS - heads down, horns crossed and fenced, shoving -
 *       the loser backs off. A bull's horn is far bigger than a cow's ({@link #hornScale}).</li>
 *   <li><b>Mothers defend their calves</b>: a cow with a calf at foot gives no warning - whoever comes near is charged.</li>
 *   <li><b>A cold-steppe grazer</b>: it crops grass low; in the snow it SWEEPS the snow aside with its head (and paws
 *       it) to get at the grass beneath. Cold-adapted: it never freezes; in hot places its woolly coat makes it
 *       OVERHEAT - running and charging tire it twice as fast.</li>
 *   <li><b>Taming</b>: a calf imprints on whoever hatches or first feeds it; that player - only that one - can win its
 *       trust by hand-feeding it (a few meals) until it is TAMED: it follows them, stays when told (sneak + empty hand),
 *       never warns or charges them and defends them.</li>
 *   <li><b>A mount</b> ({@link GroundMount} / {@link RiddenWalk}, like the Mammoth): a tamed adult takes a saddle and
 *       its owner rides it - one seat, a quick walk and a fast GALLOP (sprint: it bowls small mobs aside, on its riding
 *       stamina); the JUMP key launches its own HORN CHARGE where the rider looks ({@link #startRiderCharge}: a snort,
 *       the rush, momentum, the gore - never its rider, its owner or its owner's animals). Shears take the saddle off.</li>
 *   <li>Four woolly coats: Woolly (dark brown), Grey Steppe, Ginger and Frosted; a calf takes a parent's.</li>
 * </ul>
 */
public class Elasmotherium extends HerbivoreDinosaur implements GroundMount, PlayerRideableJumping, OwnableEntity {

    /** Renderer scale: ~2.8 blocks to the top of the hump, ~6.2 blocks from the lips to the rump (true scale: 2 m+ at
     *  the shoulder, 4.5 m long). */
    public static final float ELASMO_MODEL_SCALE = 0.75F;
    public static final String[] VARIANT_NAMES = {"woolly", "grey_steppe", "ginger", "frosted"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/elasmotherium/" + VARIANT_NAMES[i];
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
     * Riding: a quick walk, the GALLOP on the sprint key (PROFILE.sprint; ~20 s of it on a full stamina bar, bowling
     * aside mobs under a third of its size), steps up 1.5 blocks, no jump (the jump key is the HORN CHARGE:
     * {@link #onRiderAction}); one seat on the short saddle behind the hump (measured on the model:
     * geometry_elasmotherium.py prints it, x ELASMO_MODEL_SCALE); swims; a vanilla saddle. (Its taming is its own -
     * any food it eats, hand-fed by its imprinted friend: tamingFood / bondFeeds are only the profile's nominal values.)
     */
    public static final WalkMountProfile PROFILE = new WalkMountProfile(0.6D, IndominusRex.SPEED_RUN, 0.35D, 7.0F, 0.0D, 1.5D,
            400.0D, 0.6D, 2.0F, 0.3F, List.of(new WalkMountProfile.Seat(0.17D, 2.9D, 0.0D)), true, Items.WHEAT, 5, Items.SADDLE);

    /** Synced flags: squaring up for a charge; sweeping snow aside; in a horn duel; told to stay; saddled; galloping
     *  with its rider (the ride's sprint). */
    private static final int F_WINDUP = 1, F_DIG = 2, F_DUEL = 4, F_STAY = 8, F_SADDLED = 16, F_GALLOP = 32;
    private static final EntityDataAccessor<Byte> DATA_FLAGS = SynchedEntityData.defineId(Elasmotherium.class, EntityDataSerializers.BYTE);
    /** The player who tamed it (synced: Jade, and later the mount's saddle check on the client). */
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Elasmotherium.class, EntityDataSerializers.OPTIONAL_UUID);
    /** The riding stamina (synced: the rider's read-out). */
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Elasmotherium.class, EntityDataSerializers.FLOAT);

    /**
     * How long this animal's horn is (x the model's): a bull's long (1.15-1.45), a cow's short (0.6-0.8) - fixed for each
     * animal by its UUID, so every client draws it the same.
     */
    public static float hornScale(UUID id, boolean female) {
        long h = id.getLeastSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getMostSignificantBits();
        float u = ((h >>> 40) & 0xFFFF) / 65535.0F;
        return female ? 0.6F + 0.2F * u : 1.15F + 0.3F * u;
    }

    /** A word for Jade: "long" (a bull's) or "short" (a cow's). */
    public static String hornWord(UUID id, boolean female) {
        return hornScale(id, female) >= 1.0F ? "long" : "short";
    }

    // ---- the charge
    private ElasmotheriumCharge charge;
    // ---- riding (made on first use: registerGoals runs inside the Mob constructor, before field initialisers)
    private RiddenWalk ride;
    /** How far the saddle has sunk with the gait (blocks, eased; both sides): the riders sink with it. */
    private float seatDrop;
    /** Client (the rider's): ticks into a ridden horn charge's rush - its momentum, for the speed and the turning. */
    private int rushClientTicks;
    // ---- the horn duel (DuelGoal)
    @Nullable
    private Elasmotherium duelPartner;
    private int duelCooldown = 2400;
    // ---- taming (its imprinted friend wins its trust by hand-feeding it)
    private int trust;
    private int trustNeeded;
    // ---- the heat (its coat): checked every second
    private boolean overheated;
    private boolean wasDigging;
    // ---- client: eased animation weights (this tick and the last) for ElasmotheriumPoser
    private float windAnim, windAnimO, digAnim, digAnimO, duelAnim, duelAnimO;

    public Elasmotherium(EntityType<? extends Elasmotherium> type, Level level) {
        super(type, level);
        this.xpReward = 45;
        this.trustNeeded = 5 + this.random.nextInt(4);
        // the long, low head carried near the ground, the short neck under the hump, the short tail (adult offsets in
        // blocks at the Indominus' scale)
        this.placePart("head", 5.0F, 2.2F);
        this.placePart("neck", 3.5F, 3.6F);
        this.placePart("tail_base", -2.4F, 3.3F);
        this.placePart("tail_mid", -2.8F, 2.7F);
        this.placePart("tail_tip", -3.1F, 2.2F);
    }

    public static AttributeSupplier.Builder createElasmotheriumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS, (byte) 0);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_STAMINA, 1.0F);
    }

    /** The charge engine (made on first use: registerGoals runs inside the Mob constructor, before field initialisers). */
    public ElasmotheriumCharge charge() {
        if (this.charge == null) this.charge = new ElasmotheriumCharge(this);
        return this.charge;
    }

    private boolean flag(int f) {
        return (this.entityData.get(DATA_FLAGS) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_FLAGS);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_FLAGS, n);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Elasmotherium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.getControllingPassenger() != null) {
            if (this.isWindingUp()) return name + " (squaring up, ridden)";
            if (this.isCharging()) return name + " (charging, ridden)";
            return name + (this.isRiddenCharging() ? " (galloping, ridden)" : " (ridden)");
        }
        if (this.isWindingUp()) return name + " (squaring up)";
        if (this.isCharging()) return name + " (charging)";
        if (this.inDuel()) return name + " (horn duel)";
        if (this.isDiggingSnow()) return name + " (digging in the snow)";
        if (this.isTame()) return name + (this.isStaying() ? " (tamed, staying)" : " (tamed)");
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** A snowy place: the frosted, grey and dark coats; elsewhere any of the four. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        boolean cold = biome.value().coldEnoughToSnow(this.blockPosition());
        this.setVariantId(cold ? new int[] {0, 1, 3, 3}[this.random.nextInt(4)] : this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return ELASMO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its horn. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    public float hornScale() {
        return hornScale(this.getUUID(), this.isFemale());
    }

    public boolean isWindingUp() {
        return this.flag(F_WINDUP);
    }

    void setWindingUp(boolean on) {
        this.setFlag(F_WINDUP, on);
    }

    public boolean isDiggingSnow() {
        return this.flag(F_DIG);
    }

    public boolean inDuel() {
        return this.flag(F_DUEL);
    }

    public boolean isStaying() {
        return this.flag(F_STAY);
    }

    /** Client, eased 0..1: squaring up (head down, pawing, snorting); sweeping snow; horn-fencing. For the poser. */
    public float windAnim(float pt) {
        return Mth.lerp(pt, this.windAnimO, this.windAnim);
    }

    public float digAnim(float pt) {
        return Mth.lerp(pt, this.digAnimO, this.digAnim);
    }

    public float duelAnim(float pt) {
        return Mth.lerp(pt, this.duelAnimO, this.duelAnim);
    }

    @Override
    public void tick() {
        super.tick();
        this.riddenWalk().tick();
        this.seatDrop = this.isVehicle() ? SeatDrop.ease(this.seatDrop, SeatDrop.ELASMOTHERIUM, Math.sqrt((this.getX() - this.xo) * (this.getX() - this.xo)
                + (this.getZ() - this.zo) * (this.getZ() - this.zo)) / Math.max(0.1F, this.seatScale())) : 0.0F;
        if (this.level().isClientSide()) {
            this.rushClientTicks = this.isCharging() && this.getControllingPassenger() != null ? this.rushClientTicks + 1 : 0;
            this.windAnimO = this.windAnim;
            this.digAnimO = this.digAnim;
            this.duelAnimO = this.duelAnim;
            this.windAnim = approach(this.windAnim, this.isWindingUp() ? 1.0F : 0.0F, 0.12F);
            this.digAnim = approach(this.digAnim, this.isDiggingSnow() ? 1.0F : 0.0F, 0.08F);
            this.duelAnim = approach(this.duelAnim, this.inDuel() ? 1.0F : 0.0F, 0.06F);
        }
    }

    private static float approach(float v, float to, float step) {
        return v < to ? Math.min(to, v + step) : Math.max(to, v - step);
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new RiddenWalk.RiddenGoal<>(this));
        this.goalSelector.addGoal(1, new StayGoal(this));
        this.goalSelector.addGoal(4, new DuelGoal(this));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    /** Bulls hold a territory; so does a cow with a calf at foot (she skips the warning: {@link #guardCalfAsMother}). */
    @Override
    public boolean territorial() {
        return IndominusConfig.elasmoTerritorial() && (!this.isFemale() || !this.calvesNear(14.0D).isEmpty());
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.elasmoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(4.0D, this.warnRadius() * 0.6D);
    }

    /** A grazer: grass and low plants at the ground (its head hangs low; it can hardly lift it to browse). */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.GROUND;
    }

    @Override
    public int browseReach() {
        return 1;
    }

    /** (Its bulls hold horn duels instead - DuelGoal.) */
    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** Small groups (the Irgiz site: seven that died together). */
    @Override
    public int maxHerdSize() {
        return 7;
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    /** The huge horn at the end of a full gallop: x2.6 the attack damage (scaled by momentum - ElasmotheriumCharge). */
    @Override
    public float chargeDamage() {
        return (float) IndominusConfig.elasmoChargeMultiplier();
    }

    /** Snow lying on the ground (up to three layers): the grass under it - it sweeps the snow aside to get at it. */
    @Override
    public int extraPlantAppeal(BlockState state) {
        if (IndominusConfig.elasmoSnowDigging() && state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) <= 3) return 6;
        return 0;
    }

    /** Cold-adapted: powder snow and the cold never freeze it. */
    @Override
    public boolean canFreeze() {
        return !IndominusConfig.elasmoColdAdapted() && super.canFreeze();
    }

    /** In a hot biome (its woolly coat): running and charging tire it twice as fast. */
    public boolean overheated() {
        return this.overheated;
    }

    // =========================================================================== the horn charge (the shared hooks -> the engine)

    @Override
    public boolean isChargeBusy() {
        return this.charge().busy() && this.charge().target() != null;
    }

    @Override
    public boolean canStartCharge() {
        return this.charge().ready() && !this.isActionLocked();
    }

    @Override
    public void cancelCharge() {
        this.charge().stop("cancelled", false);
    }

    /** The defence goal (and the territory warning gone unheeded) start a charge: the full wind-up, then the rush. */
    @Override
    public void beginCharge(LivingEntity target, int windUpTicks) {
        Vec3 dir = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        this.charge().windUp(target, dir, ElasmotheriumCharge.WIND_UP, false);
    }

    /** The horn's blow (the charge engine calls it): damage x mul, knockback. */
    void goreHit(LivingEntity e, float damageMul, float knockback) {
        this.hurtOne(e, damageMul, knockback);
    }

    /** The bellow as the rush starts. */
    void playChargeBellow() {
        this.playSound(ModSounds.ELASMO_CHARGE.get(), 2.2F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    // =========================================================================== RIDING (GroundMount: the framework the Mammoth introduced)
    //
    //  - who rides: a tamed adult (canBeSaddled), saddled, ridden by its owner (RiddenWalk.controller); one seat;
    //  - the gait: walk, and the GALLOP on the sprint key (PROFILE.sprint; the riding stamina, twice as
    //    fast in the heat - staminaDrain); small mobs in the way are bowled aside (mayChargeInto);
    //  - the JUMP key: its own HORN CHARGE (onRiderAction -> startRiderCharge, aimed where the rider looks): a short
    //    wind-up (a snort, no pawing), then the rush - the rider's client drives it straight on at the charge's speed
    //    (getRiddenInput / getRiddenSpeed), turning only as far as its momentum allows (tickRidden), while the server's
    //    engine (customServerAiStep -> tickRiderCharge) gores what is in front - never the rider, its owner or its
    //    owner's animals - and ends the charge (a hit, a wall, spent); costs a fifth of the riding stamina;
    //  - its own goals stand down while ridden: RiddenGoal at 0; StayGoal / FollowOwnerGoal / DuelGoal check isVehicle().

    /** May a saddle go on it: a tamed adult. */
    public boolean canBeSaddled() {
        return this.isTame() && !this.isBaby() && IndominusConfig.elasmoTaming();
    }

    /** A rider asks for the charge (look = the rider's facing): true if it starts. */
    public boolean startRiderCharge(Vec3 look) {
        if (!this.charge().ready()) return false;
        this.charge().windUp(null, look, ElasmotheriumCharge.RIDER_WIND_UP, true);
        return true;
    }

    /** Every server tick of a ridden charge: the rider's facing steers it, as far as its momentum lets it turn. */
    public void tickRiderCharge(Vec3 look) {
        this.charge().tick(look);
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

    /** Client (the rider's): in a ridden horn charge's rush. */
    private boolean riderRushing() {
        return this.isCharging() && !this.isWindingUp();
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

    /** Steering: toward where the rider looks - in a charge only as fast as its momentum lets it turn. */
    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (this.riderRushing()) {
            float momentum = Math.min(1.0F, this.rushClientTicks / 14.0F);
            float lim = 4.0F - 2.9F * momentum;                                  // (as ElasmotheriumCharge#maxTurn)
            float yaw = this.getYRot() + Mth.clamp(Mth.wrapDegrees(player.getYRot() - this.getYRot()), -lim, lim);
            this.setYRot(yaw);
            this.yRotO = yaw;
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
            this.setXRot(0.0F);
        } else if (!this.isWindingUp()) {
            this.riddenWalk().steer(player);
        }
    }

    /** Squaring up it stands; in the rush it runs straight on whatever the rider presses; otherwise the ride's input. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        if (this.isWindingUp()) return Vec3.ZERO;
        if (this.riderRushing()) return new Vec3(0.0D, 0.0D, 1.0D);
        return this.riddenWalk().input(player);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        if (this.riderRushing()) {
            float momentum = Math.min(1.0F, this.rushClientTicks / 14.0F);
            return (float) (this.getAttributeValue(Attributes.MOVEMENT_SPEED) * IndominusRex.SPEED_CHARGE * (0.55D + 0.75D * momentum));
        }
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
        return IndominusConfig.elasmoRiding() && this.canBeSaddled();
    }

    @Override
    public float seatScale() {
        return this.modelScale() / ELASMO_MODEL_SCALE;
    }

    /** Overheated (its woolly coat in a hot biome): the gallop tires it twice as fast. */
    @Override
    public float staminaDrain() {
        return this.overheated ? 2.0F : 1.0F;
    }

    /** The gallop bowls small mobs aside - not its own kind, not its friend (config: chargeKnockAside). */
    @Override
    public boolean mayChargeInto(LivingEntity e) {
        return IndominusConfig.elasmoChargeKnock() && !(e instanceof Elasmotherium) && !this.isFriend(e);
    }

    /** The jump key (tap or hold): the HORN CHARGE, aimed where the rider looks - if it has the breath for it. */
    @Override
    public void onRiderAction(int power) {
        Player rider = this.riddenWalk().controller();
        if (rider == null || this.isActionLocked()) return;
        if (this.getRideStamina() < 0.2F) {
            rider.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.exhausted"), true);
            return;
        }
        Vec3 look = rider.getLookAngle();
        if (this.startRiderCharge(new Vec3(look.x, 0.0D, look.z))) {
            this.setRideStamina(this.getRideStamina() - 0.2F);
            ModLog.info("{} - its rider calls for the HORN CHARGE", ModLog.who(this));
        }
    }

    @Override
    public boolean isSaddled() {
        return this.flag(F_SADDLED);
    }

    @Override
    public void setSaddled(boolean saddled) {
        this.setFlag(F_SADDLED, saddled);
    }

    /** "Sitting" for the ride framework is its own STAY order. */
    @Override
    public boolean isSitting() {
        return this.isStaying();
    }

    @Override
    public void setSitting(boolean sitting) {
        this.setFlag(F_STAY, sitting);
        if (sitting) {
            this.getNavigation().stop();
            this.setTarget(null);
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

    /** Galloping with its rider (the ride's sprint) - not the horn charge (isCharging: the charge engine's). */
    @Override
    public boolean isRiddenCharging() {
        return this.flag(F_GALLOP);
    }

    @Override
    public void setRiddenCharging(boolean charging) {
        this.setFlag(F_GALLOP, charging);
    }

    /** No fights picked while it is steered, nor while it stays; never its owner. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.riddenWalk().blocksTarget() || this.isTame() && this.isOwnedBy(target))) return;
        super.setTarget(target);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.duelPartner != null && (this.tickCount + this.getId()) % 20 == 0
                && (this.duelPartner.isRemoved() || !this.duelPartner.isAlive() || this.duelPartner.duelPartner != this)) {
            this.duelPartner = null;                                                  // (the other one is gone: the contest is off)
        }
        this.riddenWalk().serverTick();
        ElasmotheriumCharge c = this.charge();
        if (c.target() != null || !c.busy()) {
            LivingEntity t = c.target();
            c.tick(t != null ? new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ()) : null);
            c.driveAi();
        } else if (this.getControllingPassenger() != null) {
            // a ridden charge: the rider's client moves it; the engine follows the way it faces, gores, ends it
            this.tickRiderCharge(Vec3.directionFromRotation(0.0F, this.getYRot()));
        } else {
            c.stop("rider gone", true);
        }
        if (this.isVehicle() && this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.THREAT) {
            this.setBehaviourState(IndominusState.IDLE);
        }
        if (this.duelCooldown > 0) this.duelCooldown--;
        this.tickSnowDig();
        if ((this.tickCount + this.getId()) % 20 == 0) {
            float temp = this.level().getBiome(this.blockPosition()).value().getBaseTemperature();
            this.overheated = IndominusConfig.elasmoOverheats() && temp > 1.0F;
            if (this.overheated && this.getDeltaMovement().horizontalDistanceSqr() > 0.04D) this.useStamina(8.0F);
            this.guardCalfAsMother();
        }
    }

    /** Sweeping snow aside: a meal at a snow layer - the head swept side to side, snow flying, pawed at first. */
    private void tickSnowDig() {
        boolean dig = false;
        if (this.getBehaviourState() == IndominusState.FEED) {
            Vec3 p = this.feedTarget().point();
            if (p != null) {
                BlockPos bp = BlockPos.containing(p);
                BlockState st = this.level().getBlockState(bp);
                dig = st.is(Blocks.SNOW);
                if (dig && this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), p.x, p.y + 0.1D, p.z, 4, 0.4D, 0.15D, 0.4D, 0.08D);
                }
            }
        }
        if (dig && !this.wasDigging) {
            ModLog.debug("{} sweeps the snow aside to graze", ModLog.who(this));
            if (!this.isActionLocked()) this.playAction(IndominusAction.STOMP);              // a paw at the snow first
        }
        this.wasDigging = dig;
        this.setFlag(F_DIG, dig);
    }

    /**
     * A cow with a calf at foot gives no warning: a player (not her friend) or a hunter that comes close to her or the
     * calf is charged at once.
     */
    private void guardCalfAsMother() {
        if (!this.isFemale() || this.isBaby() || this.getTarget() != null || this.isLethargic() || !IndominusConfig.elasmoMotherCharges()) return;
        var calves = this.calvesNear(14.0D);
        if (calves.isEmpty()) return;
        double r = this.warnRadius();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e.isAlive() && e != this && !this.isFriend(e) && !(e instanceof Elasmotherium))) {
            // (a hunter: the meat-eating dinosaurs, a monster going for the herd - not a creeper: she keeps clear of those)
            boolean intruder = e instanceof Player p ? !p.isCreative() && !p.isSpectator() : this.isPredator(e);
            if (!intruder || !this.hasLineOfSight(e)) continue;
            ModLog.info("{} guards her calf - CHARGES {} without warning", ModLog.who(this), ModLog.who(e));
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            this.engage(e, 1200);
            return;
        }
    }

    @Override
    public void die(DamageSource source) {
        this.charge().stop("died", false);
        super.die(source);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(new ItemStack(Items.SADDLE));
    }

    // =========================================================================== taming (the imprinted friend's trust)

    @Override
    public boolean isTame() {
        return this.entityData.get(DATA_OWNER).isPresent();
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    @Override
    public boolean isOwnedBy(@Nullable Entity e) {
        UUID o = this.getOwnerUUID();
        return e != null && o != null && o.equals(e.getUUID());
    }

    @Nullable
    @Override
    public Player getOwner() {
        UUID o = this.getOwnerUUID();
        return o == null ? null : this.level().getPlayerByUUID(o);
    }

    public int getTrust() {
        return this.trust;
    }

    public int getTrustNeeded() {
        return this.trustNeeded;
    }

    /** Tamed by this player (its imprinted friend): it follows them, stays when told, defends them - and, grown and
     *  saddled, carries them (GroundMount). */
    @Override
    public void tame(Player player) {
        this.entityData.set(DATA_OWNER, Optional.of(player.getUUID()));
        this.setPersistenceRequired();
        this.trust = this.trustNeeded;
        this.setTarget(null);
        this.cancelCharge();
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() + 0.4D, this.getZ(), 7, 0.6D, 0.3D, 0.6D, 0.0D);
        }
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.elasmotherium.tamed", this.getDisplayName()), true);
        ModLog.info("{} TAMED by {}", ModLog.who(this), player.getName().getString());
    }

    /**
     * Its friend (the player it imprinted on) hand-feeding it builds its TRUST - enough meals and it is tamed; their
     * sneak + empty hand on a tamed one tells it to stay / follow. Everyone else just feeds it (the shared reactions).
     * The riding part (RiddenWalk#interact: a saddle on a tamed adult, shears to take it off, the owner's click on a
     * saddled one to climb on) comes first; the owner's empty-handed click on an unsaddled one stays the shared one.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean owner = this.isTame() && this.isOwnedBy(player);
        if (!(owner && stack.isEmpty() && (player.isSecondaryUseActive() || !this.isSaddled()))) {
            InteractionResult riding = this.riddenWalk().interact(player, hand);
            if (riding != null) return riding;
        }
        boolean food = this.isFood(stack);
        if (!this.level().isClientSide() && food && IndominusConfig.elasmoTaming() && !this.isTame() && this.getTarget() == null) {
            boolean wasFriend = this.isFriend(player);
            if (!wasFriend && this.isBaby()) this.imprintOn(player);        // (a calf: the shared imprinting, first)
            if (this.isFriend(player)) {
                this.trust++;
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 4, 0.5D, 0.3D, 0.5D, 0.0D);
                }
                if (this.trust >= this.trustNeeded) {
                    this.tame(player);
                } else {
                    player.displayClientMessage(Component.translatable("message.prehistoricreborn.elasmotherium.trust", this.getDisplayName(),
                            this.trust, this.trustNeeded), true);
                }
            } else if (!this.isBaby()) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.elasmotherium.stranger", this.getDisplayName()), true);
            }
        }
        if (stack.isEmpty() && player.isSecondaryUseActive() && this.isTame() && this.isOwnedBy(player) && !this.isBaby()) {
            if (!this.level().isClientSide()) {
                boolean stay = !this.isStaying();
                this.setFlag(F_STAY, stay);
                this.getNavigation().stop();
                player.displayClientMessage(Component.translatable(stay ? "message.prehistoricreborn.elasmotherium.stay"
                        : "message.prehistoricreborn.elasmotherium.follow", this.getDisplayName()), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    /** Its owner's side is never taken on: the owner (its friend), what the owner rides, the owner's other tamed rhinos. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isTame()) {
            if (this.isOwnedBy(e) || e instanceof Elasmotherium o && o.isTame() && o.getOwnerUUID() != null && o.getOwnerUUID().equals(this.getOwnerUUID())) return false;
            Player owner = this.getOwner();
            if (owner != null && (owner.getVehicle() == e || e.getVehicle() == owner)) return false;
        }
        return super.isHuntable(e);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.elasmoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.elasmoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.elasmoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.elasmoArmor();
    }

    // =========================================================================== breeding: a bull and a cow

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Elasmotherium && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Elasmotherium;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int coat = mate instanceof Elasmotherium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ELASMOTHERIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, coat);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Elasmotherium baby = ModEntities.ELASMOTHERIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Elasmotherium s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DuelCooldown", this.duelCooldown);
        tag.putInt("Trust", this.trust);
        tag.putInt("TrustNeeded", this.trustNeeded);
        UUID owner = this.getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Staying", this.isStaying());
        tag.putBoolean("Saddled", this.isSaddled());
        tag.putFloat("RideStamina", this.getRideStamina());
        this.riddenWalk().save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DuelCooldown")) this.duelCooldown = tag.getInt("DuelCooldown");
        this.trust = tag.getInt("Trust");
        if (tag.contains("TrustNeeded")) this.trustNeeded = Math.max(1, tag.getInt("TrustNeeded"));
        this.entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        this.setFlag(F_STAY, tag.getBoolean("Staying"));
        this.setSaddled(tag.getBoolean("Saddled"));
        if (tag.contains("RideStamina")) this.setRideStamina(tag.getFloat("RideStamina"));
        this.riddenWalk().load(tag);
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkElasmotheriumSpawnRules(EntityType<Elasmotherium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Elasmotherium recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.ELASMO_CALF.get() : ModSounds.ELASMO_BELLOW.get();
            case HEADBUTT, BITE, TAIL_WHIP -> ModSounds.ELASMO_ATTACK.get();
            case SNARL, HISS, FRILL_DISPLAY, STARTLE -> this.isBaby() ? ModSounds.ELASMO_CALF.get() : ModSounds.ELASMO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.ELASMO_STEP.get();
            case CHIRP -> ModSounds.ELASMO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.ELASMO_CALF.get() : ModSounds.ELASMO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.6F;
            case SNARL, HISS, FRILL_DISPLAY -> 1.7F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ELASMO_CALF.get() : ModSounds.ELASMO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ELASMO_CALF.get() : ModSounds.ELASMO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ELASMO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ELASMO_STEP.get();
    }

    // =========================================================================== goals

    /** A ridden or busy animal: the companion goals stand down. */
    private boolean freeForOrders() {
        return this.isTame() && !this.isBaby() && !this.isVehicle() && this.getTarget() == null && !this.charge().busy()
                && !this.isFleeing() && this.getBehaviourState() != IndominusState.SLEEP;
    }

    /** Told to stay: it stands (or grazes) where it is. */
    static final class StayGoal extends Goal {
        private final Elasmotherium rhino;

        StayGoal(Elasmotherium rhino) {
            this.rhino = rhino;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.rhino.isStaying() && this.rhino.freeForOrders();
        }

        @Override
        public void start() {
            this.rhino.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.rhino.getNavigation().stop();
        }
    }

    /** A tamed adult keeps near its owner (walks, then gallops to catch up; never further than ~10 blocks behind). */
    static final class FollowOwnerGoal extends Goal {
        private final Elasmotherium rhino;
        @Nullable
        private Player owner;
        private int repath;

        FollowOwnerGoal(Elasmotherium rhino) {
            this.rhino = rhino;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.rhino.freeForOrders() || this.rhino.isStaying()) return false;
            this.owner = this.rhino.getOwner();
            return this.owner != null && !this.owner.isSpectator() && this.rhino.distanceToSqr(this.owner) > 10.0D * 10.0D
                    && this.rhino.distanceToSqr(this.owner) < 64.0D * 64.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && this.rhino.freeForOrders() && !this.rhino.isStaying()
                    && this.rhino.distanceToSqr(this.owner) > 5.0D * 5.0D && this.rhino.distanceToSqr(this.owner) < 64.0D * 64.0D;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            if (this.owner == null) return;
            this.rhino.getLookControl().setLookAt(this.owner, 20.0F, 20.0F);
            if (--this.repath > 0) return;
            this.repath = 10;
            double d = this.rhino.distanceToSqr(this.owner);
            this.rhino.getNavigation().moveTo(this.owner, d > 20.0D * 20.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_WALK);
        }

        @Override
        public void stop() {
            this.rhino.getNavigation().stop();
            this.owner = null;
        }
    }

    /**
     * Rival bulls: a HORN DUEL (ritual, largely bloodless - as the dome's role as a resonator and the rhinos' own sparring
     * suggest). They square up with snorts and pawing, then fence: heads down, the horns crossed and knocked side to
     * side, shoving - one gives ground, then the other - until one backs off. Nobody is killed: a duel that drags on, or
     * leaves either of them hurt, ends. The bigger horn, health and boldness win.
     */
    static final class DuelGoal extends Goal {
        private final Elasmotherium rhino;
        @Nullable
        private Elasmotherium rival;
        private int ticks;
        private int clashes;
        private boolean done;

        DuelGoal(Elasmotherium rhino) {
            this.rhino = rhino;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private static boolean fit(Elasmotherium h) {
            IndominusState s = h.getBehaviourState();
            return h.isAlive() && !h.isBaby() && !h.isFemale() && h.duelPartner == null && h.duelCooldown <= 0 && !h.isLethargic()
                    && !h.isVehicle() && h.getHealth() > h.getMaxHealth() * 0.75F && h.getTarget() == null && !h.charge().busy()
                    && !h.isInLove() && !h.isFleeing() && (s == IndominusState.IDLE || s == IndominusState.FEED || s == IndominusState.ALERT);
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.elasmoHornDuels() || !fit(this.rhino) || this.rhino.getRandom().nextInt(400) != 0) return false;
            for (Elasmotherium h : this.rhino.level().getEntitiesOfClass(Elasmotherium.class, this.rhino.getBoundingBox().inflate(16.0D),
                    h -> h != this.rhino && fit(h))) {
                this.rival = h;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Elasmotherium r = this.rival;
            return !this.done && r != null && r.isAlive() && r.duelPartner == this.rhino && this.ticks < 700 && this.rhino.getTarget() == null
                    && r.getTarget() == null && this.rhino.getHealth() > this.rhino.getMaxHealth() * 0.6F && r.getHealth() > r.getMaxHealth() * 0.6F
                    && !this.rhino.isFleeing() && !r.isFleeing() && !this.rhino.isVehicle() && !r.isVehicle()
                    && this.rhino.getBehaviourState() != IndominusState.SUBMIT;
        }

        @Override
        public void start() {
            Elasmotherium r = this.rival;
            if (r == null) return;
            ModLog.info("{} and {} square up - a HORN DUEL", ModLog.who(this.rhino), ModLog.who(r));
            this.ticks = 0;
            this.clashes = 0;
            this.done = false;
            this.rhino.duelPartner = r;
            r.duelPartner = this.rhino;
            this.rhino.setBehaviourState(IndominusState.THREAT);
            r.setBehaviourState(IndominusState.THREAT);
            this.rhino.playAction(IndominusAction.STOMP);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        /** Its strength in the duel: health, boldness and the horn. */
        private static float strength(Elasmotherium c) {
            return c.getHealth() / c.getMaxHealth() + c.getBoldness() * 0.3F + 0.35F * c.hornScale() + c.getRandom().nextFloat() * 0.25F;
        }

        @Override
        public void tick() {
            Elasmotherium r = this.rival;
            if (r == null) return;
            this.ticks++;
            this.rhino.claimState();
            r.setBehaviourState(IndominusState.THREAT);              // (it owns the rival's state for the duel)
            r.getNavigation().stop();
            r.turnBodyToward(this.rhino.getX(), this.rhino.getZ(), 8.0F);
            r.getLookControl().setLookAt(this.rhino, 30.0F, 30.0F);
            this.rhino.getLookControl().setLookAt(r, 30.0F, 30.0F);
            double gap = (this.rhino.getBbWidth() + r.getBbWidth()) * 0.5D + 3.2D * this.rhino.sizeScale() / IndominusRex.MODEL_SCALE;
            double d = Math.sqrt(this.rhino.distanceToSqr(r));
            if (this.ticks < 60) {
                // squaring up: a few lengths apart, snorting and pawing in turn
                if (d > gap + 5.0D) this.rhino.getNavigation().moveTo(r, 0.5D);
                else this.rhino.getNavigation().stop();
                if (this.ticks % 20 == 5) {
                    Elasmotherium who = (this.ticks / 20) % 2 == 0 ? this.rhino : r;
                    if (!who.isActionLocked()) who.playAction(this.ticks < 40 ? IndominusAction.STOMP : IndominusAction.SNARL);
                }
                return;
            }
            // the fencing: head to head, horns crossed, knocked side to side; a shove now and then
            this.rhino.setFlag(F_DUEL, true);
            r.setFlag(F_DUEL, true);
            if (d > gap + 0.5D) {
                this.rhino.getNavigation().moveTo(r, 0.6D);
                return;
            }
            this.rhino.getNavigation().stop();
            this.rhino.turnBodyToward(r.getX(), r.getZ(), 8.0F);
            if (this.ticks % 28 == 0) {
                Elasmotherium pusher = (this.clashes % 2 == 0) ? this.rhino : r;
                Elasmotherium pushed = pusher == this.rhino ? r : this.rhino;
                pusher.playAction(IndominusAction.HEADBUTT);
                Vec3 dir = pushed.position().subtract(pusher.position());
                dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(dir.x, 0.0D, dir.z).normalize();
                pushed.push(dir.x * 0.35D, 0.0D, dir.z * 0.35D);
                pushed.rawHurt(pushed.damageSources().mobAttack(pusher), 0.5F);
                this.clashes++;
            }
            if (this.clashes >= 6 + this.rhino.getRandom().nextInt(4)) {
                float mine = strength(this.rhino), theirs = strength(r);
                this.decide(mine >= theirs ? this.rhino : r);
            }
        }

        private void decide(Elasmotherium winner) {
            Elasmotherium r = this.rival;
            if (r == null) return;
            Elasmotherium loser = winner == this.rhino ? r : this.rhino;
            ModLog.info("{} wins the horn duel - {} backs off", ModLog.who(winner), ModLog.who(loser));
            loser.setBehaviourState(IndominusState.IDLE);
            winner.setBehaviourState(IndominusState.IDLE);
            loser.beginSubmit(winner, 140, true);
            winner.playAction(IndominusAction.ROAR);
            this.done = true;
        }

        @Override
        public void stop() {
            Elasmotherium r = this.rival;
            if (r != null) {
                r.duelPartner = null;
                r.setFlag(F_DUEL, false);
                r.duelCooldown = 3600 + r.getRandom().nextInt(3600);
                if (r.getBehaviourState() == IndominusState.THREAT) r.setBehaviourState(IndominusState.IDLE);
            }
            this.rhino.duelPartner = null;
            this.rhino.setFlag(F_DUEL, false);
            this.rhino.duelCooldown = 3600 + this.rhino.getRandom().nextInt(3600);
            if (this.rhino.getBehaviourState() == IndominusState.THREAT) this.rhino.setBehaviourState(IndominusState.IDLE);
            this.rival = null;
        }
    }
}
