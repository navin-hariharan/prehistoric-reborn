package com.prehistoricreborn.entity.sauropod;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusPart;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.prehistoricreborn.platform.PartEntityBase;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * The shared SAUROPOD body (the long-necked giants: Brachiosaurus first; Apatosaurus, Diplodocus, Camarasaurus,
 * Mamenchisaurus, Dreadnoughtus, Nigersaurus reuse it). Extends the herbivore brain ({@link HerbivoreDinosaur}: grazing,
 * herds, flight of the calves, fighting back, imprinting) with what a 20-block animal needs:
 * <ul>
 *   <li><b>True scale with a body plan</b> ({@link #body()}, a {@link SauropodBody} in real blocks): the long neck and
 *       tail get extra hitboxes ({@link SauropodPart}) - you can hit, shoot and right-click the head 13 blocks up; every
 *       part follows the neck as it lowers to graze, stretches up to browse and rears.</li>
 *   <li><b>Browsing from the tree tops</b> ({@link GrazeHeight#HIGH_BROWSE}): the neck reaches up to the leaves it eats
 *       (synced as {@link #neckReach}); leaves above its standing reach - it REARS UP on its hind legs to get them and
 *       comes down with a ground-shaking thud (Jurassic Park's first dinosaur).</li>
 *   <li><b>Rearing</b> ({@link #beginRear}): to browse, to call, or to fight - the rear-up STOMP brings both fore feet
 *       down on whatever is in front of it ({@link #canRearStrike}); the defence is that and the tail swing
 *       (HerbivoreDefendGoal's TAIL_SWING: a HEADBUTT up close becomes the rear-up stomp).</li>
 *   <li><b>The thud</b> ({@link #thud}): coming down, a ground-shaking landing - dust, the sound, things nearby jolted,
 *       players' cameras shaken (client: {@link #thudListener}).</li>
 *   <li><b>Feet that crush</b>: walking, it tramples flowers, grass, saplings and crops, and treads on chicken-sized
 *       animals that don't get out of the way (config); it pushes through the canopy, breaking the leaves its body and
 *       neck meet (mobGriefing).</li>
 *   <li><b>Being hand-fed from a height</b>: hold out food and it brings its head to you (the neck reaches to your
 *       height); feed it - and get sneezed on now and then ({@link #sneeze}; Jurassic Park).</li>
 *   <li><b>The herd song</b> ({@link #sing}): one calls and the herd answers in turn; a player blowing a goat horn
 *       nearby is answered too (Grant's imitation in Jurassic Park).</li>
 *   <li><b>Pathfinding for a huge body</b> ({@link SauropodNavigation}) and a culling box that covers the whole animal
 *       (the head is not culled when the body is off-screen).</li>
 *   <li><b>Prey</b>: nothing hunts a healthy adult except the biggest lab hybrids; calves are fair game.</li>
 * </ul>
 * To plug in a species: extend this, give {@link #body()} (measured from the model: neck base, head, hips, tail, in
 * blocks at the true scale), stats / sounds / variants as the other dinosaurs do, and the sound hooks
 * {@link #callSound()}, {@link #sneezeSound()}, {@link #thudSound()}. Its model uses QuadrupedModel (the rig adds the
 * sauropod layer by itself when the entity implements {@link SauropodPose}).
 */
public abstract class SauropodDinosaur extends HerbivoreDinosaur implements SauropodPose {

    /** Client: a thud near the player (strength 0..1 at the animal) - the camera shake (set by the client). */
    public static BiConsumer<SauropodDinosaur, Float> thudListener = (s, f) -> {
    };

    private static final EntityDataAccessor<Byte> DATA_REAR = SynchedEntityData.defineId(SauropodDinosaur.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_REACH = SynchedEntityData.defineId(SauropodDinosaur.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SNEEZE = SynchedEntityData.defineId(SauropodDinosaur.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SONG = SynchedEntityData.defineId(SauropodDinosaur.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_THUD = SynchedEntityData.defineId(SauropodDinosaur.class, EntityDataSerializers.INT);

    /** Why it rears. */
    public enum RearMode {
        NONE, BROWSE, CALL, STRIKE
    }

    private static final int REAR_RISE = 26;
    private static final int SNEEZE_TICKS = 30;
    private static final int SONG_TICKS = 70;

    // ---- extra hitboxes along the neck and the tail
    private final SauropodPart[] neckParts;
    private final SauropodPart[] tailParts;
    @Nullable
    private PartEntityBase<?>[] allParts;
    // ---- rearing (server)
    private RearMode rearMode = RearMode.NONE;
    private int rearTicks;
    private int rearHold;
    @Nullable
    private LivingEntity rearTarget;
    private int rearCooldown = 100;
    /** Server copy of the smoothed rear amount (where the hitboxes are). */
    private float rearNow;
    private float reachNow;
    // ---- feeding, begging, sneezing, singing
    @Nullable
    private Player begging;
    private int begTicks;
    private int sneezeDelay = -1;
    @Nullable
    private Player sneezeAt;
    private int songDelay = -1;
    private float songPitch = 1.0F;
    private int songCooldown = 600;
    /** Game time it last sang (a horn is answered 30 s after its own call at the soonest). */
    private long lastSang = -100000L;
    /** At most this many of the herd answer a call (a few voices in turn, not the whole herd). */
    private static final int MAX_ANSWERS = 4;
    /** After a round the whole herd waits at least this long (ticks) before the next one: a song every few minutes. */
    private static final int HERD_SONG_GAP = 2400;
    private int hornCheck;
    private int trampleTimer;
    private int canopyTimer;
    private int leftBehindCooldown = 400;
    private int leftBehindTicks;
    // ---- client smoothing
    private float cRear, cRearO, cReach, cReachO;
    private int cSneezeSeq, cSongSeq, cThudSeq;
    private int cSneezeT = -1, cSongT = -1;

    protected SauropodDinosaur(EntityType<? extends IndominusRex> type, Level level) {
        super(type, level);
        SauropodBody b = this.body();
        this.neckParts = new SauropodPart[3];
        for (int i = 0; i < this.neckParts.length; i++) {
            float w = Mth.lerp((i + 1) / 4.0F, b.neckWidth, b.headSize);
            this.neckParts[i] = new SauropodPart(this, "neck" + (i + 2), w, w * 1.1F, 1.0F);
        }
        this.tailParts = new SauropodPart[2];
        for (int i = 0; i < this.tailParts.length; i++) {
            float w = b.tailWidth * (i == 0 ? 0.8F : 0.45F);
            this.tailParts[i] = new SauropodPart(this, "tail_extra" + i, w, w, 0.75F);
        }
        // more consecutive entity ids for the extra parts (the base ones took id+1..id+5)
        this.setId(PartEntityBase.reserveIds(level, super.partEntities().length + this.neckParts.length + this.tailParts.length + 1) + 1);
        this.placeParts(0.0F, 0.0F);
    }

    /** The body plan, in blocks at the true (adult) scale - measured from the model's rest pose. */
    protected abstract SauropodBody body();

    /**
     * Body plan in blocks for an adult: forward of the hitbox centre / up from the feet.
     *
     * @param neckF    neckU    the base of the neck (top of the chest)
     * @param headF    headU    the head (centre) in its normal high carriage
     * @param lowF     the head's forward reach when it is down at the ground (grazing / drinking)
     * @param highF    highU    the head stretched up as high as it reaches standing
     * @param hipF     hipU     the hip joint (it rears about this)
     * @param tailF    tailU    the base of the tail; tailLength, tailTipU: where the tail ends
     * @param neckWidth  headSize  tailWidth  hitbox sizes (blocks)
     * @param maxRear  how far it rears (radians)
     */
    public record SauropodBody(float neckF, float neckU, float headF, float headU, float lowF, float highF, float highU,
                               float hipF, float hipU, float tailF, float tailU, float tailLength, float tailTipU,
                               float neckWidth, float headSize, float tailWidth, float maxRear) {
    }

    // =========================================================================== herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    /** Leaves up to its standing reach - and higher, rearing. */
    @Override
    public int browseReach() {
        SauropodBody b = this.body();
        float s = this.ageFactor();
        return Math.max(1, Mth.floor((b.highU + (IndominusConfig.sauropodRearing() ? this.rearGain() : 0.0F)) * s));
    }

    /**
     * Where its mouth reaches a plant this high (blocks above its feet, at its present size): from its body plan - the
     * head at the ground (lowF), carried (headF, headU), stretched up (highF, highU) and, for a species that rears to
     * browse ({@link #browseReach()} above its standing reach), reared up about the hips.
     */
    @Override
    @Nullable
    public double[] feedReach(double height) {
        SauropodBody b = this.body();
        float s = this.ageFactor();
        double h = height / s;
        double f;
        if (h < -0.3D) return null;
        if (h <= b.headU()) {
            f = Mth.lerp(Mth.clamp(h / Math.max(0.5F, b.headU()), 0.0D, 1.0D), b.lowF(), b.headF());
        } else if (h <= b.highU()) {
            f = Mth.lerp((h - b.headU()) / Math.max(0.5F, b.highU() - b.headU()), b.headF(), b.highF());
        } else {
            float gain = this.rearGain();
            if (this.browseReach() < b.highU() * s + 0.5F || gain <= 0.0F || h > b.highU() + gain) return null;
            float frac = (float) ((h - b.highU()) / gain);
            f = this.rotateAboutHip(b.highF(), b.highU(), b.maxRear() * frac).x;
        }
        double slack = Math.max(0.6D, 0.08D * b.headF());
        return new double[] {(f - slack) * s, (f + slack) * s};
    }

    @Override
    public double feedTop() {
        SauropodBody b = this.body();
        return Math.max(b.highU() * this.ageFactor(), Math.min(this.browseReach(), (b.highU() + this.rearGain()) * this.ageFactor()));
    }

    /** How much higher its head gets when it rears right up (blocks, adult). */
    protected float rearGain() {
        SauropodBody b = this.body();
        Vec3 up = this.rotateAboutHip(b.highF, b.highU, b.maxRear);
        return (float) up.y - b.highU;
    }

    @Override
    public int maxHerdSize() {
        return 8;
    }

    @Override
    public double herdRadius() {
        return 24.0D;
    }

    @Override
    public double watchRange() {
        return 40.0D;                                         // (it sees a long way from up there)
    }

    /** Leaves (any), and the usual plant food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.LEAVES) || super.isFood(stack);
    }

    /** Calves are prey; a healthy adult is too big for anything but the biggest lab hybrids, and then only if it is weak or alone. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return dwarfs(predator, this);
        if (!predator.killsOnSight() || predator.getBbWidth() < 2.4F) return false;
        boolean weak = this.getHealth() < this.getMaxHealth() * 0.5F;
        return weak && predator.isHungry() || this.herdSize(24.0D) <= 1 && predator.isHungry();
    }

    /** A huge animal: hatchlings are tiny next to an adult (a sauropod hatchling is the size of a goose). */
    @Override
    public float getAgeScale() {
        return this.isBaby() ? babyFactor() : 1.0F;
    }

    /** Hatchling size relative to the adult (model and hitbox). */
    protected float babyFactor() {
        return 0.16F;
    }

    private float ageFactor() {
        return this.isBaby() ? this.babyFactor() : 1.0F;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new SauropodNavigation(this, level);
    }

    /**
     * The head can't be pushed into walls - except while it reaches into a tree to feed, rears, or takes food from a
     * hand (the neck goes where the food is; the leaves it eats are not broken out of its way).
     */
    @Override
    protected boolean usesHeadCollision() {
        return this.getBehaviourState() != IndominusState.FEED && this.rearMode == RearMode.NONE && this.begging == null;
    }

    /** It can't swing a giant body round fast: a slow turn. */
    @Override
    public int getHeadRotSpeed() {
        return 6;
    }

    @Override
    public int getMaxHeadYRot() {
        return 50;
    }

    // =========================================================================== sounds (species hooks)

    /** Its long call (the herd song). */
    protected abstract SoundEvent callSound();

    @Nullable
    protected abstract SoundEvent sneezeSound();

    /** The landing thud after rearing. */
    protected abstract SoundEvent thudSound();

    // =========================================================================== synced data / SauropodPose

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REAR, (byte) 0);
        builder.define(DATA_REACH, 0.0F);
        builder.define(DATA_SNEEZE, 0);
        builder.define(DATA_SONG, 0);
        builder.define(DATA_THUD, 0);
    }

    public boolean isRearing() {
        return this.entityData.get(DATA_REAR) != 0;
    }

    @Override
    public float rearAmount(float pt) {
        return Mth.lerp(pt, this.cRearO, this.cRear);
    }

    @Override
    public float neckReach(float pt) {
        return Mth.lerp(pt, this.cReachO, this.cReach);
    }

    @Override
    public float maxRearAngle() {
        return this.body().maxRear;
    }

    @Override
    public float sneezeProgress(float pt) {
        return this.cSneezeT < 0 ? -1.0F : Mth.clamp((this.cSneezeT + pt) / SNEEZE_TICKS, 0.0F, 1.0F);
    }

    @Override
    public float songProgress(float pt) {
        return this.cSongT < 0 ? -1.0F : Mth.clamp((this.cSongT + pt) / SONG_TICKS, 0.0F, 1.0F);
    }

    // =========================================================================== hitboxes along the neck and tail

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.neckParts == null) return;               // (the super constructor sets an id before our fields exist)
        int n = super.partEntities().length;
        for (int i = 0; i < this.neckParts.length; i++) this.neckParts[i].setId(id + n + 1 + i);
        for (int i = 0; i < this.tailParts.length; i++) this.tailParts[i].setId(id + n + 1 + this.neckParts.length + i);
    }

    @Override
    public PartEntityBase<?>[] partEntities() {
        PartEntityBase<?>[] base = super.partEntities();
        if (this.neckParts == null) return base;
        if (this.allParts == null) {
            this.allParts = new PartEntityBase<?>[base.length + this.neckParts.length + this.tailParts.length];
            System.arraycopy(base, 0, this.allParts, 0, base.length);
            System.arraycopy(this.neckParts, 0, this.allParts, base.length, this.neckParts.length);
            System.arraycopy(this.tailParts, 0, this.allParts, base.length + this.neckParts.length, this.tailParts.length);
        }
        return this.allParts;
    }

    /** (forward, up) rotated about the hip joint by the rear angle (radians), adult blocks. */
    private Vec3 rotateAboutHip(float f, float u, float angle) {
        SauropodBody b = this.body();
        double dx = f - b.hipF;
        double dy = u - b.hipU;
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        return new Vec3(b.hipF + dx * c - dy * s, b.hipU + dx * s + dy * c, 0.0D);
    }

    /** Where the head is (adult blocks: x = forward, y = up) for this neck reach and rear amount. */
    public Vec3 headPoint(float reach, float rear) {
        SauropodBody b = this.body();
        float f;
        float u;
        if (reach < 0.0F) {
            float k = -reach;
            f = Mth.lerp(k, b.headF, b.lowF);
            u = Mth.lerp(k, b.headU, b.headSize * 0.6F);
        } else {
            f = Mth.lerp(reach, b.headF, b.highF);
            u = Mth.lerp(reach, b.headU, b.highU);
        }
        return this.rotateAboutHip(f, u, rear * b.maxRear);
    }

    /** Positions every hitbox along the neck curve and the tail for the current pose (both sides, every tick). */
    private void placeParts(float reach, float rear) {
        SauropodBody b = this.body();
        float s = this.ageFactor();
        float toPart = 1.0F / Math.max(0.01F, this.sizeScale() / MODEL_SCALE);   // part offsets are scaled by size / MODEL_SCALE
        Vec3 base = this.rotateAboutHip(b.neckF, b.neckU, rear * b.maxRear);
        Vec3 head = this.headPoint(reach, rear);
        // the neck: a quadratic curve from its base, rising first, to the head
        double rise = Math.max(0.0D, head.y - base.y);
        Vec3 ctrl = new Vec3(base.x + (head.x - base.x) * 0.25D, base.y + rise * 0.7D + (head.y < base.y ? 0.0D : 0.5D), 0.0D);
        IndominusPart[] baseParts = (IndominusPart[]) super.partEntities();
        float headHalf = b.headSize * 0.5F;
        for (IndominusPart p : baseParts) {
            switch (p.name) {
                case "head" -> {
                    p.forward = (float) head.x * s * toPart;
                    p.up = (float) (head.y - headHalf) * s * toPart;
                }
                case "neck" -> {
                    Vec3 q = bez(base, ctrl, head, 0.18D);
                    p.forward = (float) q.x * s * toPart;
                    p.up = (float) (q.y - b.neckWidth * 0.5D) * s * toPart;
                }
                case "tail_base", "tail_mid", "tail_tip" -> {
                    float t = p.name.equals("tail_base") ? 0.12F : p.name.equals("tail_mid") ? 0.5F : 0.95F;
                    Vec3 q = this.tailPoint(t, rear);
                    p.forward = (float) q.x * s * toPart;
                    p.up = (float) q.y * s * toPart;
                }
                default -> {
                }
            }
        }
        for (int i = 0; i < this.neckParts.length; i++) {
            Vec3 q = bez(base, ctrl, head, 0.4D + 0.19D * i);
            this.neckParts[i].forward = (float) q.x * s * toPart;
            this.neckParts[i].up = (float) (q.y - this.neckParts[i].getBbHeight() * 0.5D / Math.max(0.01F, s)) * s * toPart;
        }
        for (int i = 0; i < this.tailParts.length; i++) {
            Vec3 q = this.tailPoint(i == 0 ? 0.3F : 0.72F, rear);
            this.tailParts[i].forward = (float) q.x * s * toPart;
            this.tailParts[i].up = (float) q.y * s * toPart;
        }
    }

    private Vec3 tailPoint(float t, float rear) {
        SauropodBody b = this.body();
        float f = b.tailF - b.tailLength * t;
        float u = Mth.lerp(t * t, b.tailU, b.tailTipU) - 0.4F;
        Vec3 r = this.rotateAboutHip(f, u, rear * b.maxRear);
        return new Vec3(r.x, Math.max(0.0D, r.y), 0.0D);
    }

    private static Vec3 bez(Vec3 a, Vec3 c, Vec3 b, double t) {
        double u = 1.0D - t;
        return new Vec3(u * u * a.x + 2 * u * t * c.x + t * t * b.x, u * u * a.y + 2 * u * t * c.y + t * t * b.y, 0.0D);
    }

    /** The extra parts follow the body (the base ones are moved by IndominusRex.tick). */
    private void tickExtraParts() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        for (SauropodPart p : this.neckParts) this.movePart(p, s, yaw);
        for (SauropodPart p : this.tailParts) this.movePart(p, s, yaw);
    }

    private void movePart(SauropodPart p, float s, float yaw) {
        p.setPartScale(this.ageFactor() * this.getScale());
        double ox = p.getX();
        double oy = p.getY();
        double oz = p.getZ();
        p.setPos(this.getX() - Mth.sin(yaw) * p.forward * s, this.getY() + p.up * s, this.getZ() + Mth.cos(yaw) * p.forward * s);
        p.xo = ox;
        p.yo = oy;
        p.zo = oz;
        p.xOld = ox;
        p.yOld = oy;
        p.zOld = oz;
    }

    /** The whole animal, neck and tail included: so its head is drawn even when the body is off-screen. */
    //#if MC < 12102
    @Override
    //#endif
    public AABB getBoundingBoxForCulling() {
        SauropodBody b = this.body();
        float s = this.ageFactor() * this.getScale();
        double reach = Math.max(b.headF + 2.0F, b.tailLength - b.tailF) * s;
        double up = (b.headU + this.rearGain() + 2.0F) * s;
        return new AABB(this.getX() - reach, this.getY(), this.getZ() - reach, this.getX() + reach, this.getY() + up, this.getZ() + reach);
    }

    // =========================================================================== rearing up

    /** Rears up on its hind legs: to browse (holds while it eats), to call, or to stomp what is in front of it. */
    public boolean beginRear(RearMode mode, @Nullable LivingEntity target, int hold) {
        if (this.level().isClientSide() || this.isBaby() || !IndominusConfig.sauropodRearing() || this.isInWater() || !this.onGround()) return false;
        if (this.rearMode != RearMode.NONE) {
            if (mode == RearMode.BROWSE && this.rearMode == RearMode.BROWSE) this.rearHold = Math.max(this.rearHold, hold);
            return false;
        }
        if (mode == RearMode.STRIKE && this.rearCooldown > 0) return false;
        ModLog.info("{} REARS UP ({})", ModLog.who(this), mode);
        this.rearMode = mode;
        this.rearTicks = 0;
        this.rearHold = hold;
        this.rearTarget = target;
        this.entityData.set(DATA_REAR, (byte) 1);
        this.getNavigation().stop();
        if (mode == RearMode.STRIKE && !this.isActionLocked()) this.playAction(IndominusAction.ROAR);   // the bellow before the stomp
        return true;
    }

    /** Would a rear-up stomp come down on it (in front, within the fore feet's reach when they land)? */
    public boolean canRearStrike(LivingEntity t) {
        float s = this.sizeScale() / MODEL_SCALE;
        return this.inArc(t, 7.5D, 50.0F, false) && this.distanceTo(t) < 4.5D * s + t.getBbWidth() * 0.5D;
    }

    /** Up close in front, the "headbutt" of the shared defence becomes the rear-up stomp. */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isBaby() && this.rearMode == RearMode.NONE && this.rearCooldown <= 0
                && IndominusConfig.sauropodRearing() && this.beginRear(RearMode.STRIKE, target, 4)) {
            return;
        }
        if (this.rearMode != RearMode.NONE) return;                 // (no other attack while reared)
        super.startAttack(action, target);
    }

    private void tickRear() {
        if (this.rearCooldown > 0) this.rearCooldown--;
        if (this.rearMode == RearMode.NONE) return;
        this.rearTicks++;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        this.claimState();
        LivingEntity t = this.rearTarget;
        if (t != null && t.isAlive()) {
            this.turnBodyToward(t.getX(), t.getZ(), 4.0F);
            this.getLookControl().setLookAt(t, 20.0F, 20.0F);
        }
        boolean up = this.rearTicks <= REAR_RISE + this.rearHold;
        if (this.rearMode == RearMode.BROWSE && this.getBehaviourState() == IndominusState.FEED && this.rearTicks > REAR_RISE) {
            up = true;                                                // (keeps reaching while it eats)
        }
        if (this.isInWater() || this.isDeadOrDying() || this.rearTicks > 400) up = false;
        if (!up && this.entityData.get(DATA_REAR) != 0) this.entityData.set(DATA_REAR, (byte) 0);
        // it lands when the (server copy of the) rear amount is nearly back down
        if (!up && this.rearNow < 0.08F) {
            RearMode mode = this.rearMode;
            this.rearMode = RearMode.NONE;
            this.rearTarget = null;
            this.rearCooldown = mode == RearMode.STRIKE ? 70 + this.random.nextInt(40) : 40;
            this.thud(mode == RearMode.STRIKE ? 1.0F : 0.7F, mode == RearMode.STRIKE ? t : null);
        }
    }

    /**
     * Coming down: the ground shakes. Dust, the thud, everything standing close jolted (slowed, players' cameras shaken);
     * a stomp aimed at something lands on it with both fore feet.
     */
    protected void thud(float strength, @Nullable LivingEntity aimed) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        float s = this.sizeScale() / MODEL_SCALE;
        SauropodBody b = this.body();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = this.getX() - Mth.sin(yaw) * b.neckF * 0.8D * this.ageFactor();
        double fz = this.getZ() + Mth.cos(yaw) * b.neckF * 0.8D * this.ageFactor();
        BlockState ground = this.level().getBlockState(BlockPos.containing(fx, this.getY() - 0.5D, fz));
        if (!ground.isAir()) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), fx, this.getY() + 0.1D, fz, (int) (50 * strength), 2.0D * s, 0.1D, 2.0D * s, 0.15D);
        }
        sl.sendParticles(ParticleTypes.CLOUD, fx, this.getY() + 0.2D, fz, (int) (14 * strength), 1.8D * s, 0.1D, 1.8D * s, 0.02D);
        this.playSound(this.thudSound(), 3.0F * strength, 0.55F + this.random.nextFloat() * 0.1F);
        this.entityData.set(DATA_THUD, this.entityData.get(DATA_THUD) + 1);
        ModLog.info("{} comes down - THUD", ModLog.who(this));
        AABB area = new AABB(fx, this.getY(), fz, fx, this.getY(), fz).inflate(6.0D * s * strength, 1.5D, 6.0D * s * strength);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive() && e.onGround())) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (e instanceof IndominusRex r && this.isSameSpecies(r)) continue;
            e.push(0.0D, 0.25D * strength, 0.0D);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
        }
        if (aimed != null && aimed.isAlive() && this.canRearStrike(aimed) && this.strikeClear(new Vec3(fx, this.getY() + 1.0D, fz), aimed)) {
            ModLog.info("{} STOMPS {}", ModLog.who(this), ModLog.who(aimed));
            this.hurtOne(aimed, 1.6F, 2.5F);
            aimed.push(0.0D, 0.35D, 0.0D);
        }
    }

    // =========================================================================== the neck: where the head goes

    /** Server: where it wants its head (synced; the model and the hitboxes follow). */
    private float wantedReach() {
        IndominusState st = this.getBehaviourState();
        float s = this.ageFactor();
        if (st == IndominusState.DRINK) return -1.0F;
        if (st == IndominusState.FEED) {
            // the neck carries the head to the plant's height (the feeding layer then puts the mouth on it exactly)
            Vec3 plant = this.feedTarget().point();
            double y = plant != null ? plant.y : this.getLookControl().getWantedY();
            return this.reachFor((float) (y - this.getY()) / s, true);
        }
        if (this.begging != null) return this.reachFor((float) (this.begging.getEyeY() - this.getY()) / s, false);
        if (st == IndominusState.SLEEP || st == IndominusState.REST || st == IndominusState.NEST) return -0.55F;
        if (st == IndominusState.THREAT) return 0.35F;
        return 0.0F;
    }

    /** The neck reach that brings the head to this height (adult blocks above its feet); rears for a feed out of reach. */
    private float reachFor(float height, boolean feeding) {
        SauropodBody b = this.body();
        float h = height + (feeding ? 0.3F : -0.2F);
        if (h <= b.headU) {
            float low = b.headSize * 0.6F;
            return -1.0F + Mth.clamp((h - low) / Math.max(0.5F, b.headU - low), 0.0F, 1.0F);
        }
        if (h > b.highU + 0.75F && feeding && !this.isBaby()) this.beginRear(RearMode.BROWSE, null, 30);
        return Mth.clamp((h - b.headU) / Math.max(0.5F, b.highU - b.headU), 0.0F, 1.0F);
    }

    // =========================================================================== hand-feeding, the sneeze

    /** A player holding out food it likes: it brings its head to them (and is fed by right-clicking its head). */
    private void tickBegging() {
        if (this.begTicks > 0) this.begTicks--;
        if (this.tickCount % 10 != 0) return;
        this.begging = null;
        if (this.isBaby() || this.getTarget() != null || this.isFleeing() || this.isSleeping() || this.rearMode != RearMode.NONE) return;
        IndominusState st = this.getBehaviourState();
        if (st != IndominusState.IDLE && st != IndominusState.ALERT) return;
        Vec3 head = this.headCenter();
        Player best = null;
        double bestD = 12.0D * 12.0D * this.ageFactor() + 4.0D;
        for (Player p : this.level().players()) {
            if (p.isSpectator() || !p.isAlive() || this.isEnemy(p)) continue;
            if (!this.isFood(p.getMainHandItem()) && !this.isFood(p.getOffhandItem())) continue;
            double d = p.getEyePosition().distanceToSqr(head);
            if (d < bestD && this.hasLineOfSight(p)) {
                bestD = d;
                best = p;
            }
        }
        if (best != null) {
            this.begging = best;
            this.begTicks = 20;
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.tickExtraParts();
        if (this.level().isClientSide()) this.tickClient();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.begging != null && this.begging.isAlive() && !this.level().isClientSide()) {
            this.getLookControl().setLookAt(this.begging, 10.0F, 30.0F);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean food = this.isFood(stack);
        InteractionResult r = super.mobInteract(player, hand);
        if (food && r.consumesAction() && !this.level().isClientSide() && !this.isBaby()) {
            this.begTicks = 40;
            // up close to its face: a fair chance it sneezes on you (Jurassic Park)
            if (player.getEyePosition().distanceToSqr(this.headCenter()) < 7.0D * 7.0D && this.sneezeDelay < 0
                    && IndominusConfig.sauropodSneeze() && this.random.nextInt(3) == 0) {
                this.sneezeDelay = 18 + this.random.nextInt(14);
                this.sneezeAt = player;
            }
        }
        return r;
    }

    /** Sneezes - over whoever is in front of its face. */
    public void sneeze(@Nullable Player at) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        ModLog.info("{} SNEEZES{}", ModLog.who(this), at != null ? " on " + at.getName().getString() : "");
        this.entityData.set(DATA_SNEEZE, this.entityData.get(DATA_SNEEZE) + 1);
        SoundEvent snd = this.sneezeSound();
        if (snd != null) this.playSound(snd, 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
        Vec3 h = this.headCenter();
        Vec3 dir = at != null ? at.getEyePosition().subtract(h).normalize() : Vec3.directionFromRotation(10.0F, this.yHeadRot);
        for (int i = 0; i < 26; i++) {
            Vec3 v = dir.scale(0.3D + this.random.nextDouble() * 0.5D).add(this.random.nextGaussian() * 0.08D, this.random.nextGaussian() * 0.08D,
                    this.random.nextGaussian() * 0.08D);
            sl.sendParticles(i % 3 == 0 ? ParticleTypes.ITEM_SLIME : ParticleTypes.SNEEZE, h.x, h.y, h.z, 0, v.x, v.y, v.z, 1.0D);
        }
        if (at != null && at.isAlive() && at.getEyePosition().distanceToSqr(h) < 8.0D * 8.0D) {
            sl.sendParticles(ParticleTypes.ITEM_SLIME, at.getX(), at.getEyeY() - 0.3D, at.getZ(), 14, 0.3D, 0.4D, 0.3D, 0.05D);
            at.push(dir.x * 0.5D, 0.1D, dir.z * 0.5D);
            at.hurtMarked = true;
            at.displayClientMessage(Component.translatable("message.prehistoricreborn.sauropod.sneeze", this.getDisplayName()), true);
        }
    }

    // =========================================================================== the herd song

    /** Calls - the long, singing call; the herd answers in turn (answer = false starts a round). */
    public void sing(boolean answer, float pitch) {
        if (this.level().isClientSide() || this.isDeadOrDying()) return;
        this.songCooldown = 2400 + this.random.nextInt(2400);
        this.lastSang = this.level().getGameTime();
        this.entityData.set(DATA_SONG, this.entityData.get(DATA_SONG) + 1);
        this.playSound(this.callSound(), this.isBaby() ? 1.2F : 4.0F, pitch * (this.isBaby() ? 1.5F : 1.0F));
        if (answer) return;
        ModLog.info("{} calls - the herd answers", ModLog.who(this));
        int delay = 30;
        int answers = 0;
        for (SauropodDinosaur h : this.level().getEntitiesOfClass(SauropodDinosaur.class, this.getBoundingBox().inflate(64.0D),
                h -> h != this && h.isAlive() && this.isSameSpecies(h))) {
            h.songCooldown = Math.max(h.songCooldown, HERD_SONG_GAP);      // the whole herd has sung: quiet a while
            if (h.songDelay < 0 && h.getTarget() == null && answers < MAX_ANSWERS) {
                answers++;
                h.songDelay = delay + this.random.nextInt(20);
                h.songPitch = 0.85F + this.random.nextFloat() * 0.3F;
                delay += 25 + this.random.nextInt(25);
            }
        }
    }

    private void tickSong() {
        if (this.songCooldown > 0) this.songCooldown--;
        if (this.songDelay >= 0 && --this.songDelay < 0) {
            this.sing(true, this.songPitch);
            if (this.getTarget() == null && this.getBehaviourState() == IndominusState.IDLE) this.getNavigation().stop();
        }
        // a round of calls now and then - at dawn and dusk most of all
        if (this.songCooldown <= 0 && !this.isBaby() && this.getTarget() == null && this.getBehaviourState() == IndominusState.IDLE
                && this.songDelay < 0) {
            long day = this.level().getDayTime() % 24000L;
            boolean twilight = day > 22500L || day < 1000L || day > 11500L && day < 13000L;
            if (this.random.nextInt(twilight ? 300 : 3000) == 0) this.sing(false, 0.95F + this.random.nextFloat() * 0.1F);
        }
        // someone blowing a goat horn nearby: it answers, turns to look and comes over to see (Grant's call)
        if (--this.hornCheck <= 0) {
            this.hornCheck = 10;
            for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0D))) {
                if (p.isUsingItem() && p.getUseItem().is(Items.GOAT_HORN) && this.songDelay < 0
                        && this.level().getGameTime() - this.lastSang > 600L) {
                    ModLog.info("{} hears {}'s horn - answers", ModLog.who(this), p.getName().getString());
                    this.songDelay = 20 + this.random.nextInt(20);
                    this.songPitch = 0.9F + this.random.nextFloat() * 0.2F;
                    this.songCooldown = 1200;
                    this.getLookControl().setLookAt(p, 20.0F, 20.0F);
                    if (this.getTarget() == null && !this.isEnemy(p) && this.distanceTo(p) > 14.0D) {
                        this.getNavigation().moveTo(p, SPEED_WALK);
                    }
                    break;
                }
            }
        }
    }

    /**
     * Left behind (Fallen Kingdom's dock): the player it imprinted on rides away (a boat, a mount) - it follows to the
     * water's edge, rears up and calls after them.
     */
    private void tickLeftBehind() {
        if (this.leftBehindCooldown > 0) {
            this.leftBehindCooldown--;
            return;
        }
        Player friend = this.getFriend();
        if (friend == null || friend.getVehicle() == null || this.getTarget() != null || this.isBaby()) {
            this.leftBehindTicks = 0;
            return;
        }
        double d = this.distanceTo(friend);
        if (d < 20.0D || d > 96.0D) {
            this.leftBehindTicks = 0;
            return;
        }
        if (++this.leftBehindTicks % 20 == 1) this.getNavigation().moveTo(friend, SPEED_WALK);
        if (this.isInWater() || this.leftBehindTicks > 200 || this.getNavigation().isDone() && this.leftBehindTicks > 40) {
            ModLog.info("{} is LEFT BEHIND by {} - calls after them", ModLog.who(this), this.getFriendName());
            this.getNavigation().stop();
            this.getLookControl().setLookAt(friend, 20.0F, 20.0F);
            if (!this.beginRear(RearMode.CALL, null, 40)) this.sing(true, 0.8F);
            else this.songDelay = 22;
            this.songPitch = 0.78F;
            this.leftBehindTicks = 0;
            this.leftBehindCooldown = 1200;
        }
    }

    // =========================================================================== feet, the canopy

    /** Walking, it tramples small plants and treads on small animals that don't get out of the way. */
    private void tickTrample() {
        if (this.isBaby() || ++this.trampleTimer < 4) return;
        this.trampleTimer = 0;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 4.0E-4D || !this.onGround()) return;
        AABB feet = this.getBoundingBox().deflate(0.3D, 0.0D, 0.3D);
        boolean grief = IndominusConfig.sauropodTrample() && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        if (grief) {
            int y = Mth.floor(this.getY() + 0.1D);
            int crushed = 0;
            for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(feet.minX), y, Mth.floor(feet.minZ), Mth.floor(feet.maxX), y, Mth.floor(feet.maxZ))) {
                if (this.random.nextInt(3) != 0) continue;
                BlockState st = this.level().getBlockState(pos);
                if (st.isAir() || !st.getFluidState().isEmpty()) continue;
                boolean plant = st.getBlock() instanceof BushBlock || st.getBlock() instanceof CropBlock || st.is(BlockTags.FLOWERS)
                        || st.is(BlockTags.SAPLINGS) || st.is(BlockTags.SNOW) && st.canBeReplaced();
                if (plant && this.level().destroyBlock(pos.immutable(), true, this) && ++crushed >= 6) break;
            }
        }
        if (!IndominusConfig.sauropodTrample()) return;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, feet.inflate(0.0D, 0.5D, 0.0D),
                e -> e != this && e.isAlive() && e.getBbWidth() < 0.9F && e.getBbHeight() < 1.3F)) {
            if (e instanceof Player || e instanceof IndominusRex r && (this.isSameSpecies(r) || r.isBaby() && r instanceof HerbivoreDinosaur)) continue;
            if (e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null) continue;   // (someone's pet: it steps round)
            if (e.hurt(this.damageSources().mobAttack(this), 4.0F)) {
                ModLog.debug("{} treads on {}", ModLog.who(this), ModLog.who(e));
                e.push(0.0D, 0.2D, 0.0D);
            }
        }
    }

    /** Pushes through the canopy: the leaves its body and neck walk into are broken (mobGriefing, breakLeaves). */
    private void tickCanopy() {
        if (this.isBaby() || ++this.canopyTimer < 5) return;
        this.canopyTimer = 0;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D && !((SauropodNavigation) this.getNavigation()).isSteeringDirect()) return;
        if (!this.locomotion().crashAllowed()) return;            // (breakLeaves, crashThroughPlants, mobGriefing)
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw)).scale(1.2D);
        AABB box = this.getBoundingBox().move(ahead).deflate(0.2D, 0.0D, 0.2D);
        int broken = this.breakLeavesIn(box.setMinY(this.getY() + 1.5D), 0);
        for (SauropodPart p : this.neckParts) broken = this.breakLeavesIn(p.getBoundingBox().move(ahead), broken);
    }

    private int breakLeavesIn(AABB box, int broken) {
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX),
                Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (broken >= 16) return broken;
            if (this.level().getBlockState(pos).is(BlockTags.LEAVES) && this.level().destroyBlock(pos.immutable(), this.random.nextInt(4) == 0, this)) {
                broken++;
            }
        }
        return broken;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickRear();
        this.tickBegging();
        this.tickSong();
        this.tickLeftBehind();
        this.tickTrample();
        this.tickCanopy();
        if (this.sneezeDelay >= 0 && --this.sneezeDelay < 0) {
            this.sneeze(this.sneezeAt);
            this.sneezeAt = null;
        }
        if (this.isSleeping() && this.random.nextInt(4000) == 0 && IndominusConfig.sauropodSneeze()) this.sneeze(null);
        float reach = this.wantedReach();
        if (Math.abs(reach - this.entityData.get(DATA_REACH)) > 0.02F) this.entityData.set(DATA_REACH, reach);
        // the server keeps the same smoothed pose the client draws, for the hitboxes
        this.rearNow = approachRear(this.rearNow, this.isRearing());
        this.reachNow += (this.entityData.get(DATA_REACH) - this.reachNow) * 0.1F;
        this.placeParts(this.reachNow, this.rearNow);
    }

    private static float approachRear(float now, boolean up) {
        return up ? Math.min(1.0F, now + (1.0F - now) * 0.09F + 0.008F) : Math.max(0.0F, now - (0.03F + now * 0.12F));
    }

    private void tickClient() {
        this.cRearO = this.cRear;
        this.cReachO = this.cReach;
        this.cRear = approachRear(this.cRear, this.isRearing());
        this.cReach += (this.entityData.get(DATA_REACH) - this.cReach) * 0.1F;
        this.placeParts(this.cReach, this.cRear);
        int sn = this.entityData.get(DATA_SNEEZE);
        if (sn != this.cSneezeSeq) {
            if (this.tickCount > 5) this.cSneezeT = 0;
            this.cSneezeSeq = sn;
        } else if (this.cSneezeT >= 0 && ++this.cSneezeT > SNEEZE_TICKS) {
            this.cSneezeT = -1;
        }
        int so = this.entityData.get(DATA_SONG);
        if (so != this.cSongSeq) {
            if (this.tickCount > 5) this.cSongT = 0;
            this.cSongSeq = so;
        } else if (this.cSongT >= 0 && ++this.cSongT > SONG_TICKS) {
            this.cSongT = -1;
        }
        int th = this.entityData.get(DATA_THUD);
        if (th != this.cThudSeq) {
            if (this.tickCount > 5) thudListener.accept(this, this.isRearing() ? 0.6F : 1.0F);
            this.cThudSeq = th;
        }
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SongCooldown", this.songCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SongCooldown")) this.songCooldown = tag.getInt("SongCooldown");
    }

    /** Heavy footfalls for a heavy animal. */
    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 1.6F;
    }
}
