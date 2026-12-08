package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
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

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Mammuthus primigenius, the WOOLLY MAMMOTH of the Pleistocene mammoth steppe - a MAMMAL, grown in the lab's embryo pod
 * like the Smilodon. Bulls ~3.3 m at the shoulder hump and ~6 t, cows ~2.7 m (Wikipedia: males 2.67-3.49 m, females
 * 2.3-2.6 m). On the shared herbivore brain ({@link HerbivoreDinosaur}: grazing, the herd, keeping watch, defending
 * its calves, imprinting) and the shared quadruped rig (QuadrupedModel + MammothPoser: the trunk, the tusks, the ears).
 * In Ice Age (Manny, Ellie, Peaches), Walking with Beasts ("Mammoth Journey"), ARK (the tusk swing, the stomp, the
 * trunk, the war-drum mount), Far Cry Primal (the rideable war mammoth). Its own:
 * <ul>
 *   <li><b>A mount</b> ({@link GroundMount} / {@link RiddenWalk}): a lab-hatched calf imprints on its friend; hand-fed
 *       APPLES by that friend it bonds (tamed); a tamed adult with a saddle is ridden by its owner, with a passenger
 *       behind. A steady walk, a sprint CHARGE that throws small mobs aside, the jump key a trumpet (a tap) or the
 *       rearing STOMP (held). It pushes through leaves and snow (mobGriefing only), swims with its riders.</li>
 *   <li><b>The tusks</b> (long, curved, spiralling; a bull's far bigger than a cow's): a sideways TUSK SWING that hits
 *       everything in front and throws it aside; up close the STOMP tramples what is under its feet. It sweeps SNOW
 *       off the grass with its tusks to graze (the polished wear on real tusks).</li>
 *   <li><b>The trunk</b>: raised high to TRUMPET; picks up items lying near its owner and brings them over (a tamed
 *       one); SPRAYS water or snow over itself, its rider and its owner when they burn, and over itself in the heat.</li>
 *   <li><b>The coat</b>: never freezes (it walks on powder snow); slow and soon tired in hot biomes.</li>
 *   <li><b>The herd</b>: MATRIARCHAL - led by the oldest cow; bulls roam on their own; the calves in the middle of a
 *       defensive RING when hunters come ({@link CalfRing}); low CONTACT RUMBLES between herd members, a lost calf's
 *       squeal brings an adult; the herd MOURNS where one of them died - gathering, touching the spot with their trunks,
 *       rumbling (elephant behaviour; Walking with Beasts' herd comforting their fallen sister).</li>
 *   <li>Four coats: Woolly (classic chestnut), Manny (Ice Age's dark umber), Ginger (the frozen carcasses' red-orange)
 *       and Steppe (a pale winter coat with frost on the back; likelier born in the cold).</li>
 * </ul>
 */
public class Mammoth extends HerbivoreDinosaur implements CalfRing.Holder, GroundMount, PlayerRideableJumping, OwnableEntity {

    /** Renderer scale: a bull ~3.3 m to the top of the hump, a cow ~2.7 m. */
    public static final float BULL_SCALE = 1.15F;
    public static final float COW_SCALE = 0.95F;
    public static final String[] VARIANT_NAMES = {"woolly", "manny", "ginger", "steppe"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/mammoth/" + VARIANT_NAMES[i];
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
     * Riding: a steady walk, the sprint charge, steps up 1.6 blocks, no jump (the jump key trumpets / stomps), ~25 s of
     * charging; it throws aside mobs up to a third of its size; two seats on the long saddle behind the hump (measured on
     * the model: geometry_mammoth.py prints them, x the bull's scale); swims; bonded with apples; a vanilla saddle.
     */
    public static final WalkMountProfile PROFILE = new WalkMountProfile(0.75D, 1.35D, 0.35D, 5.0F, 0.0D, 1.6D, 500.0D,
            1.1D, 4.0F, 0.33F, List.of(new WalkMountProfile.Seat(0.79D, 3.1D, 0.0D), new WalkMountProfile.Seat(0.18D, 3.1D, 0.0D)),
            true, Items.APPLE, 4, Items.SADDLE);

    private static final EntityDataAccessor<Byte> DATA_MAMMOTH = SynchedEntityData.defineId(Mammoth.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Mammoth.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_STAMINA = SynchedEntityData.defineId(Mammoth.class, EntityDataSerializers.FLOAT);
    private static final int F_SADDLED = 1, F_SITTING = 2, F_FEMALE = 4, F_HOLDING = 8, F_CHARGE = 16, F_SPRAY = 32, F_MOURN = 64, F_SWEEP = 128;
    private static final ResourceLocation HEAT_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "mammoth_heat");

    /** (Made on first use: registerGoals runs inside the Mob constructor, before field initialisers.) */
    private CalfRing ring;
    private RiddenWalk ride;
    // ---- the trunk: an item carried to the owner; the spray; the snow sweep
    private ItemStack carried = ItemStack.EMPTY;
    private int sprayTicks, sprayCooldown;
    private int sweepTicks, sweepCooldown = 200;
    @Nullable
    private BlockPos sweepAt;
    // ---- the herd: mourning, contact rumbles
    @Nullable
    private Vec3 mournAt;
    private int mournTicks;
    private int rumbleIn = 600;
    private int answerIn = -1;
    private int calfCallIn = 100;
    // ---- the heat
    private int heatCheck;
    private boolean hot;
    private int cooledTicks;
    /** How far the saddle has sunk below its standing height at the speed it goes (both sides; MammothHarness measures it). */
    private float seatDrop;

    public Mammoth(EntityType<? extends Mammoth> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the high domed head over the trunk, the short neck, the short hanging tail (adult offsets in blocks at the
        // Indominus' scale, for the bull)
        this.placePart("head", 2.85F, 2.6F);
        this.placePart("neck", 1.75F, 2.5F);
        this.placePart("tail_base", -1.6F, 2.3F);
        this.placePart("tail_mid", -1.75F, 1.9F);
        this.placePart("tail_tip", -1.85F, 1.6F);
    }

    public static AttributeSupplier.Builder createMammothAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 170.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MAMMOTH, (byte) 0);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_STAMINA, 1.0F);
    }

    private boolean flag(int f) {
        return (this.entityData.get(DATA_MAMMOTH) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_MAMMOTH);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_MAMMOTH, n);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    @Override
    public RiddenWalk riddenWalk() {
        if (this.ride == null) this.ride = new RiddenWalk(this);
        return this.ride;
    }

    @Override
    public WalkMountProfile walkProfile() {
        return PROFILE;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Mammoth";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isMourning()) return name + " (mourning)";
        if (this.getControllingPassenger() != null) return name + (this.isRiddenCharging() ? " (charging, ridden)" : " (ridden)");
        if (this.calfRing().isHolding()) return name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)");
        return this.isSitting() ? name + " (staying)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The pale Steppe coat likelier in the cold. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        if (biome.value().getBaseTemperature() < 0.3F && this.random.nextBoolean()) {
            this.setVariantId(3);
        } else {
            this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
        }
    }

    @Override
    public float modelScale() {
        return (this.isFemale() ? COW_SCALE : BULL_SCALE) * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public boolean isFemale() {
        return this.level().isClientSide() ? this.flag(F_FEMALE) : super.isFemale();
    }

    @Override
    public void setSexFromGenes(boolean male) {
        super.setSexFromGenes(male);
        this.setFlag(F_FEMALE, !male);
    }

    /**
     * How long and heavy this animal's tusks are (x the model's, which are a big bull's): a bull 0.85-1.1, a cow's
     * short and slender 0.5-0.62 - fixed per animal by its UUID, so every client draws it the same.
     */
    public static float tuskScale(UUID id, boolean female) {
        long h = id.getLeastSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getMostSignificantBits();
        float u = ((h >>> 36) & 0xFFFF) / 65535.0F;
        return female ? 0.5F + 0.12F * u : 0.85F + 0.25F * u;
    }

    /** A word for Jade: "small", "long" or "huge" tusks. */
    public static String tuskWord(UUID id, boolean female) {
        float s = tuskScale(id, female);
        return s < 0.7F ? "small" : s < 1.0F ? "long" : "huge";
    }

    /** It never freezes: the coat (and it walks on powder snow: #minecraft:powder_snow_walkable_mobs). */
    @Override
    public boolean canFreeze() {
        return false;
    }

    /** No arms: it fights with its tusks and its feet. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new RiddenWalk.RiddenGoal<>(this));
        this.goalSelector.addGoal(1, new RiddenWalk.SitGoal<>(this));
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(4, new MournGoal(this));
        this.goalSelector.addGoal(5, new RiddenWalk.FollowOwnerGoal<>(this, SPEED_WALK * 1.15D));
        this.goalSelector.addGoal(5, new FetchGoal(this));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    /** A wild herd with calves warns off players who come too close (never its friend or owner). */
    @Override
    public boolean territorial() {
        if (!IndominusConfig.mammothTerritorial() || this.isTame()) return false;
        if (this.tickCount >= this.calvesCheckAt) {                  // (a herd's calves about: looked up twice a second)
            this.calvesCheckAt = this.tickCount + 10;
            this.calvesAbout = !this.calvesNear(20.0D).isEmpty();
        }
        return this.calvesAbout;
    }

    private int calvesCheckAt;
    private boolean calvesAbout;

    @Override
    public double warnRadius() {
        return IndominusConfig.mammothWarnRadius();
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** Grass and herbs of the steppe, and leaves, bushes and willow shoots the trunk reaches up to. */
    @Override
    public int browseReach() {
        return 4;
    }

    @Override
    public int maxHerdSize() {
        return 12;
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    /** Bulls test each other: tusk-to-tusk shoving contests. */
    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    @Override
    public float chargeDamage() {
        return 2.0F;
    }

    /** Hay, wheat, apples (its favourite: the bonding food), carrots, beetroot, berries, ferns, grass, kelp. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.HAY_BLOCK) || stack.is(Items.APPLE);
    }

    /**
     * MATRIARCHAL: the herd follows its oldest cow. Adult bulls roam on their own (they come to the herd in the
     * breeding season: a bull in love follows the matriarch).
     */
    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        if (this.isTame()) return null;                                  // (a tamed one follows its owner)
        if (!this.isBaby() && !this.isFemale() && !this.isInLove()) return null;
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own == null || own instanceof Mammoth m && m.isFemale()) return own;
        Mammoth best = null;
        for (Mammoth m : this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(48.0D),
                m -> m != this && m.isAlive() && !m.isBaby() && m.isFemale() && !m.isTame())) {
            if (best == null || m.getBornAt() < best.getBornAt()) best = m;
        }
        if (best != null && this.isFemale() && !this.isBaby() && best.getBornAt() >= this.getBornAt()) return null;   // it is the matriarch
        return best;
    }

    public boolean isMatriarch() {
        return !this.isBaby() && this.isFemale() && !this.isTame() && this.getHerdLeader() == null && this.herdSize(32.0D) > 1;
    }

    // =========================================================================== the calf ring

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.mammothCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
    }

    @Override
    public void watch(LivingEntity predator) {
        if (IndominusConfig.mammothCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isTame() && (this.isOwnedBy(e) || e instanceof OwnableEntity o && this.getOwnerUUID() != null
                && this.getOwnerUUID().equals(o.getOwnerUUID()))) return false;
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    // =========================================================================== attacks: the tusk swing, the stomp

    /** Something small at its feet is trampled (the STOMP); otherwise the tusks swing (HEADBUTT is the tusk swing). */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isBaby() && target.getBbHeight() < 1.3F && this.distanceTo(target) < 3.5F
                && this.random.nextFloat() < 0.5F) {
            action = IndominusAction.STOMP;
        }
        super.startAttack(action, target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            this.tuskSwing(target);
            return;
        }
        if (action == IndominusAction.STOMP) {
            this.stomp(1.0F, target);
            return;
        }
        super.resolveAttack(action, target);
    }

    /** May its blows land on this one? (never its friend, its owner's side or its own kind) */
    private boolean mayHit(LivingEntity e, @Nullable LivingEntity target) {
        if (e == this || !e.isAlive() || this.hasPassenger(e) || this.isFriend(e) || this.isOwnedBy(e)) return false;
        if (e instanceof Mammoth m && (this.isSameSpecies(m) && e != target)) return false;
        if (e instanceof OwnableEntity o && this.getOwnerUUID() != null && this.getOwnerUUID().equals(o.getOwnerUUID())) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return e == target || this.isHuntable(e) || e instanceof Enemy;
    }

    /** The TUSK SWING: a sideways sweep of the head - everything in the arc in front is hit and thrown aside. */
    private void tuskSwing(@Nullable LivingEntity target) {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        int hits = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0D * s, 1.5D, 5.0D * s),
                e -> this.mayHit(e, target))) {
            if (!this.inArc(e, 5.5D, 65.0F, false)) continue;
            this.hurtOne(e, 1.0F, 1.6F);
            // swept off to the side the tusks swing toward (and up a little)
            double side = (this.tickCount / 40) % 2 == 0 ? 1.0D : -1.0D;
            e.push(Mth.cos(yaw) * 0.7D * side, 0.35D, Mth.sin(yaw) * 0.7D * side);
            e.hurtMarked = true;
            hits++;
        }
        if (hits > 0) ModLog.info("{} TUSK SWING hits {}", ModLog.who(this), hits);
    }

    /** The STOMP: a front foot brought down - what is under it is trampled, what is near knocked off its feet. */
    private void stomp(float power, @Nullable LivingEntity target) {
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 at = this.position().add(this.getLookAngle().multiply(2.4D * s, 0.0D, 2.4D * s));
        int hits = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.5D * s, 1.0D, 3.5D * s),
                e -> this.mayHit(e, target))) {
            double d = e.position().distanceTo(at);
            if (d > 3.2D * s * (0.6D + 0.4D * power)) continue;
            boolean under = d < 1.6D * s && e.getBbHeight() < this.getBbHeight() * 0.5F;
            this.hurtOne(e, (under ? 1.5F : 0.7F) * power, 1.2F * power);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), this);
            hits++;
        }
        this.playSound(ModSounds.MAMMOTH_STEP.get(), 3.0F, 0.6F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2D, at.z, 12, 0.8D, 0.1D, 0.8D, 0.02D);
        }
        if (hits > 0) ModLog.info("{} STOMPS - {} trampled", ModLog.who(this), hits);
    }

    // =========================================================================== riding (GroundMount)

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.riddenWalk().controller();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.riddenWalk().canAddPassenger(passenger);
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

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return this.riddenWalk().input(player);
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
        return IndominusConfig.mammothRiding();
    }

    @Override
    public float seatScale() {
        return this.modelScale() / BULL_SCALE;
    }

    /** In the heat its stamina runs out twice as fast. */
    @Override
    public float staminaDrain() {
        return this.hot ? 2.0F : 1.0F;
    }

    @Override
    public boolean mayChargeInto(LivingEntity e) {
        return IndominusConfig.mammothChargeKnock() && !(e instanceof Mammoth) && !this.isFriend(e);
    }

    /** The jump key: a tap TRUMPETS (small hostile mobs around are cowed: weakened and slowed); held, it rears and STOMPS. */
    @Override
    public void onRiderAction(int power) {
        if (this.isActionLocked()) return;
        if (power >= 60) {
            this.playAction(IndominusAction.STOMP);
            this.stomp(1.3F, null);
            this.setRideStamina(this.getRideStamina() - 0.12F);
            return;
        }
        this.playAction(IndominusAction.ROAR);
        int n = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14.0D),
                e -> e instanceof Enemy && e.isAlive() && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.5F)) {
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0), this);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0), this);
            n++;
        }
        ModLog.info("{} TRUMPETS for its rider ({} cowed)", ModLog.who(this), n);
    }

    @Override
    public boolean isSaddled() {
        return this.flag(F_SADDLED);
    }

    @Override
    public void setSaddled(boolean saddled) {
        this.setFlag(F_SADDLED, saddled);
    }

    @Override
    public boolean isSitting() {
        return this.flag(F_SITTING);
    }

    @Override
    public void setSitting(boolean sitting) {
        this.setFlag(F_SITTING, sitting);
        if (sitting) {
            this.getNavigation().stop();
            this.setTarget(null);
        } else if (this.getBehaviourState() == IndominusState.REST) {
            this.setBehaviourState(IndominusState.IDLE);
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
        return this.flag(F_CHARGE);
    }

    @Override
    public void setRiddenCharging(boolean charging) {
        this.setFlag(F_CHARGE, charging);
        this.setCharging(charging);                     // (the rig's charge pose: head down, tusks levelled)
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.riddenWalk().blocksTarget() || this.isSitting() || this.isTame() && this.isOwnedBy(target))) return;
        super.setTarget(target);
    }

    /** Riders get off beside it onto the ground, not from the top of its back. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return this.riddenWalk().dismountSpot(passenger);
    }

    // =========================================================================== taming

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
        this.setPersistenceRequired();
        this.setTarget(null);
        this.getNavigation().stop();
        if (!this.hasFriend()) this.imprintOn(player);
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        this.level().broadcastEntityEvent(this, (byte) 7);
        this.playAction(IndominusAction.RUMBLE, true);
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
        // its favourite food, from its friend: the bond grows (then it is tamed)
        if (stack.is(PROFILE.tamingFood()) && !this.isTame() && IndominusConfig.mammothTaming()) {
            if (this.level().isClientSide()) return InteractionResult.CONSUME;
            if (this.riddenWalk().feedToBond(player, stack, this.isFriend(player))) {
                stack.consume(1, player);
                this.onAte();
                this.playAction(IndominusAction.CHEW);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    /** Its owner's blows are taken for clumsiness (a stray swing while riding): no harm done. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && this.isTame() && source.getEntity() != null && this.isOwnedBy(source.getEntity())
                && !source.isCreativePlayer()) {
            return false;
        }
        if (this.isSitting() && source.getEntity() != null) this.setSitting(false);
        return super.hurt(source, amount);
    }

    // =========================================================================== the trunk: fetching, spraying, the snow sweep

    public boolean isHoldingItem() {
        return this.flag(F_HOLDING);
    }

    public boolean isSpraying() {
        return this.flag(F_SPRAY);
    }

    public boolean isSweepingSnow() {
        return this.flag(F_SWEEP);
    }

    public boolean isMourning() {
        return this.flag(F_MOURN);
    }

    public boolean isHot() {
        return this.hot;
    }

    /** The trunk SPRAY: water (in or by water) or snow (on snow) over itself, its rider and its owner close by - fire out. */
    private void tickSpray() {
        if (this.sprayCooldown > 0) this.sprayCooldown--;
        if (this.sprayTicks > 0 && --this.sprayTicks == 0) this.setFlag(F_SPRAY, false);
        if (!IndominusConfig.mammothTrunkSpray() || this.sprayCooldown > 0 || this.isBaby() || (this.tickCount + this.getId()) % 10 != 0) return;
        boolean water = this.isInWater() || this.waterNear(3);
        boolean snow = this.level().getBlockState(this.blockPosition()).is(Blocks.SNOW) || this.level().getBlockState(this.blockPosition().below()).is(Blocks.SNOW_BLOCK)
                || this.level().getBlockState(this.blockPosition().below()).is(Blocks.POWDER_SNOW);
        if (!water && !snow) return;
        Player owner = this.getOwnerUUID() == null ? null : this.level().getPlayerByUUID(this.getOwnerUUID());
        boolean burning = this.isOnFire() || this.getPassengers().stream().anyMatch(Entity::isOnFire)
                || owner != null && owner.isOnFire() && owner.distanceToSqr(this) < 6.0D * 6.0D;
        boolean cool = water && this.hot && this.cooledTicks <= 0 && this.random.nextInt(6) == 0;
        if (!burning && !cool) return;
        this.sprayTicks = 30;
        this.sprayCooldown = 80;
        this.setFlag(F_SPRAY, true);
        this.clearFire();
        for (Entity p : this.getPassengers()) p.clearFire();
        if (owner != null && owner.distanceToSqr(this) < 6.0D * 6.0D) owner.clearFire();
        if (cool) this.cooledTicks = 1200;
        this.playSound(ModSounds.MAMMOTH_SPRAY.get(), 1.2F, this.getVoicePitch());
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(water ? ParticleTypes.SPLASH : ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + this.getBbHeight() + 0.4D, this.getZ(),
                    40, this.getBbWidth() * 0.5D, 0.3D, this.getBbWidth() * 0.5D, 0.1D);
        }
        ModLog.info("{} SPRAYS {} from its trunk{}", ModLog.who(this), water ? "water" : "snow", burning ? " - the fire is out" : " to cool off");
    }

    private boolean waterNear(int r) {
        BlockPos c = this.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -1, -r), c.offset(r, 0, r))) {
            if (this.level().getFluidState(p).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** The SNOW SWEEP: hungry in the snow, it clears a snow layer off the grass in front with its tusks and grazes it. */
    private void tickSnowSweep() {
        if (this.sweepTicks > 0) {
            this.sweepTicks--;
            this.getNavigation().stop();
            if (this.sweepAt != null) this.getLookControl().setLookAt(Vec3.atCenterOf(this.sweepAt));
            if (this.sweepTicks == 12 && this.sweepAt != null && this.level().getBlockState(this.sweepAt).is(Blocks.SNOW)) {
                this.level().destroyBlock(this.sweepAt, false, this);
                if (this.level().getBlockState(this.sweepAt.below()).is(Blocks.GRASS_BLOCK)) this.onAte();
                ModLog.info("{} SWEEPS the snow off the grass with its tusks and grazes", ModLog.who(this));
            }
            if (this.sweepTicks == 0) {
                this.setFlag(F_SWEEP, false);
                this.sweepAt = null;
            }
            return;
        }
        if (--this.sweepCooldown > 0) return;
        this.sweepCooldown = 100 + this.random.nextInt(100);
        if (!IndominusConfig.mammothSnowSweep() || this.isBaby() || !this.wantsFood() || this.isVehicle() || this.getTarget() != null
                || this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.FEED || !this.onGround()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        Vec3 look = this.getLookAngle();
        float s = this.sizeScale() / MODEL_SCALE;
        for (int k = 0; k < 6; k++) {
            BlockPos p = BlockPos.containing(this.getX() + look.x * 2.6D * s + this.random.nextInt(3) - 1, this.getY(),
                    this.getZ() + look.z * 2.6D * s + this.random.nextInt(3) - 1);
            for (int dy = 1; dy >= -1; dy--) {
                BlockPos q = p.above(dy);
                if (this.level().getBlockState(q).is(Blocks.SNOW) && this.level().getBlockState(q.below()).is(Blocks.GRASS_BLOCK)) {
                    this.sweepAt = q.immutable();
                    this.sweepTicks = 36;
                    this.setFlag(F_SWEEP, true);
                    return;
                }
            }
        }
    }

    /** Called when the trunk has brought an item to its owner: dropped at their feet. */
    void giveCarried(Player owner) {
        if (this.carried.isEmpty()) return;
        ItemEntity drop = new ItemEntity(this.level(), owner.getX(), owner.getY() + 0.3D, owner.getZ(), this.carried);
        drop.setThrower(owner);                           // (so it isn't fetched again)
        drop.setNoPickUpDelay();
        this.level().addFreshEntity(drop);
        ModLog.info("{} gives {} to its owner", ModLog.who(this), this.carried);
        this.carried = ItemStack.EMPTY;
        this.setFlag(F_HOLDING, false);
        this.playAction(IndominusAction.RUMBLE);
    }

    void takeItem(ItemEntity item) {
        this.carried = item.getItem().copy();
        item.discard();
        this.setFlag(F_HOLDING, true);
        this.playAction(IndominusAction.SNIFF);
    }

    // =========================================================================== the herd's voice, mourning, the heat

    /** Low CONTACT RUMBLES: now and then an adult rumbles; the herd's adults out of sight answer; a lost calf squeals. */
    private void tickContactCalls() {
        if (!IndominusConfig.mammothContactRumbles() || this.isVehicle()) return;
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isActionLocked()) this.playAction(IndominusAction.RUMBLE, true);
        if (this.isBaby()) {
            if (--this.calfCallIn > 0) return;
            this.calfCallIn = 80 + this.random.nextInt(60);
            if (this.isTame() || this.getTarget() != null) return;
            List<Mammoth> adults = this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(14.0D), m -> !m.isBaby() && m.isAlive());
            if (!adults.isEmpty()) return;
            // lost: it squeals, and the nearest adult within earshot comes for it
            if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP);
            Mammoth nearest = null;
            for (Mammoth m : this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(48.0D),
                    m -> !m.isBaby() && m.isAlive() && !m.isTame() && m.getTarget() == null && !m.isVehicle())) {
                if (nearest == null || m.distanceToSqr(this) < nearest.distanceToSqr(this)) nearest = m;
            }
            if (nearest != null) {
                ModLog.info("{} squeals - {} comes for the lost calf", ModLog.who(this), ModLog.who(nearest));
                nearest.getNavigation().moveTo(this, SPEED_TROT);
            }
            return;
        }
        if (--this.rumbleIn > 0) return;
        this.rumbleIn = 1800 + this.random.nextInt(1800);                    // every 1.5-3 minutes (the VoiceGate hushes it under a herd-mate's)
        if (this.isTame() || this.getTarget() != null || this.isSleeping() || this.isActionLocked()) return;
        this.playAction(IndominusAction.RUMBLE);
        for (Mammoth m : this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(64.0D),
                m -> m != this && !m.isBaby() && m.isAlive() && !m.isTame())) {
            if (m.distanceToSqr(this) > 16.0D * 16.0D && m.answerIn < 0) m.answerIn = 20 + this.random.nextInt(60);
        }
    }

    /** One of the herd died here: the others come to mourn. */
    void mournAt(Vec3 where) {
        if (!IndominusConfig.mammothMourning() || this.isTame() && this.isVehicle()) return;
        this.mournAt = where;
        this.mournTicks = 400 + this.random.nextInt(200);
    }

    @Nullable
    Vec3 getMournSpot() {
        return this.mournTicks > 0 ? this.mournAt : null;
    }

    /** The HEAT: in a hot biome (or the Nether) out of the water its coat makes it slow and tire fast. */
    private void tickHeat() {
        if (this.cooledTicks > 0) this.cooledTicks--;
        if (--this.heatCheck > 0) return;
        this.heatCheck = 40;
        boolean hot = IndominusConfig.mammothHeatStress() && !this.isInWater() && this.cooledTicks <= 0
                && (this.level().dimensionType().ultraWarm() || this.level().getBiome(this.blockPosition()).value().getBaseTemperature() > 1.0F
                && this.level().isDay());
        if (hot != this.hot) ModLog.debug("{} {} the heat", ModLog.who(this), hot ? "suffers in" : "is out of");
        this.hot = hot;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (hot && !speed.hasModifier(HEAT_ID)) {
            speed.addTransientModifier(new AttributeModifier(HEAT_ID, -0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!hot && speed.hasModifier(HEAT_ID)) {
            speed.removeModifier(HEAT_ID);
        }
        if (hot) this.useStamina(4.0F);
    }

    // =========================================================================== ticking

    /** Client: the trunk's poses eased in and out (this tick and the last) - carrying, spraying, sweeping snow. */
    private float holdAnim, holdAnimO, sprayAnim, sprayAnimO, sweepAnim, sweepAnimO;

    public float holdAnim(float pt) {
        return Mth.lerp(pt, this.holdAnimO, this.holdAnim);
    }

    public float sprayAnim(float pt) {
        return Mth.lerp(pt, this.sprayAnimO, this.sprayAnim);
    }

    public float sweepAnim(float pt) {
        return Mth.lerp(pt, this.sweepAnimO, this.sweepAnim);
    }

    private static float ease(float v, boolean on, float rate) {
        return on ? Math.min(1.0F, v + rate) : Math.max(0.0F, v - rate);
    }

    @Override
    public void tick() {
        super.tick();
        this.riddenWalk().tick();
        this.seatDrop = this.isVehicle() ? SeatDrop.ease(this.seatDrop, SeatDrop.MAMMOTH, Math.sqrt((this.getX() - this.xo) * (this.getX() - this.xo)
                + (this.getZ() - this.zo) * (this.getZ() - this.zo)) / Math.max(0.1F, this.seatScale())) : 0.0F;
        if (this.level().isClientSide()) {
            this.holdAnimO = this.holdAnim;
            this.sprayAnimO = this.sprayAnim;
            this.sweepAnimO = this.sweepAnim;
            this.holdAnim = ease(this.holdAnim, this.isHoldingItem(), 0.1F);
            this.sprayAnim = ease(this.sprayAnim, this.isSpraying(), 0.12F);
            this.sweepAnim = ease(this.sweepAnim, this.isSweepingSnow(), 0.1F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.riddenWalk().serverTick();
        this.calfRing().tick();
        this.tickSpray();
        this.tickSnowSweep();
        this.tickContactCalls();
        this.tickHeat();
        if (this.mournTicks > 0 && --this.mournTicks == 0) this.mournAt = null;
        this.setFlag(F_MOURN, this.mournTicks > 0 && this.mournAt != null && this.distanceToSqr(this.mournAt) < 6.0D * 6.0D);
        if (this.isSitting() && !this.isVehicle() && this.getTarget() == null) {
            IndominusState st = this.getBehaviourState();
            if (st != IndominusState.REST && st != IndominusState.SLEEP) this.setBehaviourState(IndominusState.REST);
        }
        if (this.isVehicle() && this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.THREAT) {
            this.setBehaviourState(IndominusState.IDLE);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide()) return;
        if (this.isSaddled()) this.spawnAtLocation(new ItemStack(Items.SADDLE));
        if (!this.carried.isEmpty()) this.spawnAtLocation(this.carried);
        if (this.getOwner() instanceof ServerPlayer owner && this.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            owner.sendSystemMessage(this.getCombatTracker().getDeathMessage());
        }
        // the herd will come to the spot
        for (Mammoth m : this.level().getEntitiesOfClass(Mammoth.class, this.getBoundingBox().inflate(40.0D), m -> m != this && m.isAlive())) {
            m.mournAt(this.position());
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.mammothNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.mammothMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.mammothAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.mammothArmor();
    }

    // =========================================================================== breeding: a bull and a cow

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Mammoth && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Mammoth;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Mammoth other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MAMMOTH_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Mammoth baby = ModEntities.MAMMOTH.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Mammoth s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = this.getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Saddled", this.isSaddled());
        tag.putBoolean("Sitting", this.isSitting());
        tag.putFloat("RideStamina", this.getRideStamina());
        if (!this.carried.isEmpty()) tag.put("Carried", com.prehistoricreborn.platform.version.VersionCompat.saveItem(this.carried, this.registryAccess()));
        this.riddenWalk().save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setFlag(F_FEMALE, super.isFemale());
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.setSaddled(tag.getBoolean("Saddled"));
        this.setFlag(F_SITTING, tag.getBoolean("Sitting"));
        if (tag.contains("RideStamina")) this.setRideStamina(tag.getFloat("RideStamina"));
        this.carried = tag.contains("Carried") ? com.prehistoricreborn.platform.version.VersionCompat.loadItem(this.registryAccess(), tag.getCompound("Carried")) : ItemStack.EMPTY;
        this.setFlag(F_HOLDING, !this.carried.isEmpty());
        this.riddenWalk().load(tag);
    }

    // =========================================================================== spawning

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMammothSpawnRules(EntityType<Mammoth> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                 BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the mammoth recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.MAMMOTH_CALF.get() : ModSounds.MAMMOTH_TRUMPET.get();
            case HEADBUTT, BITE, TAIL_WHIP -> ModSounds.MAMMOTH_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL -> this.isBaby() ? ModSounds.MAMMOTH_CALF.get() : ModSounds.MAMMOTH_THREAT.get();
            case STARTLE -> this.isBaby() ? ModSounds.MAMMOTH_CALF.get() : ModSounds.MAMMOTH_ALARM.get();
            case STOMP, STAGGER -> ModSounds.MAMMOTH_STEP.get();
            case CHIRP -> ModSounds.MAMMOTH_CALF.get();
            case RUMBLE -> this.isBaby() ? ModSounds.MAMMOTH_CALF.get() : this.mournTicks > 0 ? ModSounds.MAMMOTH_MOURN.get()
                    : this.isInLove() ? ModSounds.MAMMOTH_MATE.get() : ModSounds.MAMMOTH_RUMBLE.get();
            case NUZZLE, EGG_NUDGE, YAWN, SNIFF -> this.isBaby() ? ModSounds.MAMMOTH_CALF.get()
                    : this.mournTicks > 0 ? ModSounds.MAMMOTH_MOURN.get() : ModSounds.MAMMOTH_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case RUMBLE -> 2.4F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.MAMMOTH_CALF.get();
        if (this.mournTicks > 0) return ModSounds.MAMMOTH_MOURN.get();
        if (this.isInLove()) return ModSounds.MAMMOTH_MATE.get();
        return this.random.nextInt(4) == 0 ? ModSounds.MAMMOTH_RUMBLE.get() : ModSounds.MAMMOTH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MAMMOTH_CALF.get() : ModSounds.MAMMOTH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAMMOTH_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MAMMOTH_STEP.get();
    }

    // =========================================================================== goals

    /** The herd comes to where one of them died: they stand round the spot, touching it with their trunks, rumbling. */
    static final class MournGoal extends Goal {
        private final Mammoth m;
        private int touchIn;

        MournGoal(Mammoth m) {
            this.m = m;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.m.getMournSpot() != null && this.m.getTarget() == null && !this.m.isVehicle() && !this.m.isSitting() && !this.m.isFleeing();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            ModLog.info("{} goes to MOURN where one of its herd died", ModLog.who(this.m));
            this.touchIn = 40;
        }

        @Override
        public void tick() {
            Vec3 at = this.m.getMournSpot();
            if (at == null) return;
            double reach = 2.0D + this.m.getBbWidth() * 0.6D;
            if (this.m.distanceToSqr(at) > reach * reach) {
                this.m.getNavigation().moveTo(at.x, at.y, at.z, SPEED_WALK * 0.8D);
                return;
            }
            this.m.getNavigation().stop();
            this.m.getLookControl().setLookAt(at.x, at.y, at.z);
            this.m.turnBodyToward(at.x, at.z, 4.0F);
            if (--this.touchIn <= 0 && !this.m.isActionLocked()) {
                this.touchIn = 80 + this.m.getRandom().nextInt(80);
                this.m.playAction(this.m.getRandom().nextBoolean() ? IndominusAction.NUZZLE : IndominusAction.RUMBLE);
            }
        }
    }

    /** A tamed one picks up items lying near its owner with its trunk and brings them over (not ones its owner dropped). */
    static final class FetchGoal extends Goal {
        private final Mammoth m;
        @Nullable
        private ItemEntity item;
        private int ticks;

        FetchGoal(Mammoth m) {
            this.m = m;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Nullable
        private Player owner() {
            UUID id = this.m.getOwnerUUID();
            return id == null ? null : this.m.level().getPlayerByUUID(id);
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.mammothTrunkFetch() || !this.m.isTame() || this.m.isSitting() || this.m.isVehicle() || this.m.getTarget() != null) return false;
            Player owner = this.owner();
            if (owner == null || owner.distanceToSqr(this.m) > 24.0D * 24.0D) return false;
            if (this.m.isHoldingItem()) return true;
            if ((this.m.tickCount + this.m.getId()) % 20 != 0) return false;
            this.item = null;
            double best = 12.0D * 12.0D;
            for (ItemEntity e : this.m.level().getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                    e -> e.isAlive() && !e.hasPickUpDelay() && e.getAge() > 40 && e.onGround() && e.getOwner() != owner)) {
                double d = e.distanceToSqr(owner);
                if (d < best) {
                    best = d;
                    this.item = e;
                }
            }
            return this.item != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < 400 && this.m.isTame() && !this.m.isVehicle() && !this.m.isSitting() && this.m.getTarget() == null
                    && (this.m.isHoldingItem() || this.item != null && this.item.isAlive());
        }

        @Override
        public void start() {
            this.ticks = 0;
        }

        @Override
        public void stop() {
            this.item = null;
            this.m.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.ticks++;
            float s = this.m.sizeScale() / MODEL_SCALE;
            double reach = 2.2D * s + 1.0D;
            if (this.m.isHoldingItem()) {
                Player owner = this.owner();
                if (owner == null) return;
                this.m.getLookControl().setLookAt(owner);
                if (this.m.distanceToSqr(owner) > (reach + 1.0D) * (reach + 1.0D)) {
                    if (this.ticks % 10 == 0) this.m.getNavigation().moveTo(owner, SPEED_WALK);
                } else {
                    this.m.giveCarried(owner);
                }
                return;
            }
            ItemEntity e = this.item;
            if (e == null) return;
            this.m.getLookControl().setLookAt(e);
            if (this.m.distanceToSqr(e) > reach * reach) {
                if (this.ticks % 10 == 1) this.m.getNavigation().moveTo(e, SPEED_WALK);
            } else {
                ModLog.info("{} picks up {} with its trunk", ModLog.who(this.m), e.getItem());
                this.m.takeItem(e);
                this.item = null;
            }
        }
    }
}
