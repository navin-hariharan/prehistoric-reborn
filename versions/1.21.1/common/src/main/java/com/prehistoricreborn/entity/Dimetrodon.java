package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.UUID;

/**
 * Dimetrodon grandis - NOT a dinosaur: a sail-backed SYNAPSID of the Early Permian (295-272 million years ago), closer
 * to mammals than to any reptile, the top predator of the Texas red beds - as the skeletons, Walking with Monsters,
 * Jurassic World Dominion (the amber mine), Jurassic World Evolution 2 and Prehistoric Kingdom show it. It still runs
 * on the shared animal base (IndominusRex: senses, hunting, eggs, genes, Jade) and the shared quadruped rig, laid out
 * SPRAWLING (DimetrodonPoser). A natural predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The sail warms it</b> (the classic thermoregulation idea): its body WARMTH (0 cold .. 1 warm, synced,
 *       saved) rises in the sun and falls at night, in the rain, in the water and in cold biomes (hot ones keep it
 *       warm; a cave holds an even, middling warmth). Cold it is SLUGGISH - slow, weak, it starts no hunts and sleeps
 *       through cold spells; warm it is FAST and its bite harder. In the morning it BASKS: it lies down in the open,
 *       turned side-on to the sun so the whole sail catches the light, and the sail FLUSHES glowing orange-red as the
 *       blood in it warms (the renderer fades in &lt;variant&gt;_flush.png with its warmth).</li>
 *   <li><b>Two kinds of teeth</b> ("two-measure teeth", its name): the big caniniform FANGS grip - a bite slows what it
 *       holds - and the serrated cheek teeth slice: a bleeding wound (Laceration). A strong bite.</li>
 *   <li><b>The ambush at the water's edge</b>: hungry and warm, it lies flat on a river or lake bank, still as a log,
 *       and lunges at whatever comes down to drink (its first bite harder). It also catches FISH in the shallows (the
 *       shared RiverFishing) and eats amphibians and small animals.</li>
 *   <li><b>The amber mine</b> (Jurassic World Dominion): in a dark place without sky it lies in wait the same way,
 *       out of the shadows like a cave monster, and now and then gives an eerie, almost human call.</li>
 *   <li><b>The territorial sail display</b>: warm, it turns side-on to a player who comes into its territory and shows
 *       the whole sail - up on straight legs, gaping, hissing. Come closer and it attacks. Two of its kind that meet hold
 *       a display contest, broadside to broadside: the smaller sail gives way and leaves.</li>
 *   <li><b>Walking with Monsters</b>: hungry adults eat hatchlings that aren't their own - and hatchlings run from
 *       strange adults.</li>
 *   <li><b>Huddling</b> (Jurassic World Evolution 2's Dimetrodon snuggle up to others resting): at night it lies down
 *       next to another of its kind, and they keep each other warm (they cool more slowly).</li>
 *   <li>Four colour schemes: Dominion (the film look), Red Beds, Bromacker and Ember; a hatchling takes a parent's, its
 *       sail still low. Male and female; never tamed. Hunted itself by the big predators.</li>
 * </ul>
 */
public class Dimetrodon extends IndominusRex {

    /** Renderer scale: hips ~0.45 blocks up, the top of the sail ~1.65, ~3.3 blocks from snout to tail tip. */
    public static final float DIMETRO_MODEL_SCALE = 0.5F;
    /** The colour schemes, by variant id (textures/entity/dimetrodon/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"dominion", "red_beds", "bromacker", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Float> DATA_WARMTH = SynchedEntityData.defineId(Dimetrodon.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_BASKING = SynchedEntityData.defineId(Dimetrodon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Dimetrodon.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "dimetrodon_warmth_speed");
    private static final ResourceLocation DAMAGE_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "dimetrodon_warmth_damage");

    /** Below this warmth it is too cold to hunt (it still fights back). */
    public static final float COLD = 0.3F;
    /** Above this it is warmed up: fast, and its bite harder. */
    public static final float HOT = 0.8F;
    /** How far it looks for water to lie in wait by, and how close a quarry must come for the lunge. */
    public static final double LURK_SEARCH = 16.0D;
    public static final double LUNGE_RANGE = 7.0D;
    private static final float AMBUSH_BITE = 1.5F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/dimetrodon/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            FLUSH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_flush.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    // ---- client-side smoothing for the renderer (basking pose, sail flush)
    public float baskAnim, baskAnimO, warmthAnim = 0.6F, warmthAnimO = 0.6F;

    // ---- warmth
    private int warmthTick;
    private boolean huddling;
    // ---- display: territory and rivals
    private int displayTicks;
    private float displayYaw;
    private int territoryCooldown = 100;
    private int contestCooldown = 200;
    @Nullable
    private UUID warned;
    private long warnedAt;
    // ---- the ambush (water's edge / dark den)
    @Nullable
    private BlockPos lurkSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean lurkInDark;
    private boolean ambushBite;
    // ---- fishing, hatchlings, huddling
    private RiverFishing fishing;
    private int youngCheck;
    private int huddleCheck = 100;

    public Dimetrodon(EntityType<? extends Dimetrodon> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        // the head low in front, the short neck, the long low tail (adult offsets, at the Indominus' scale)
        this.placePart("head", 3.4F, 0.6F);
        this.placePart("neck", 2.4F, 0.8F);
        this.placePart("tail_base", -2.3F, 0.9F);
        this.placePart("tail_mid", -3.7F, 0.6F);
        this.placePart("tail_tip", -5.4F, 0.3F);
    }

    public static AttributeSupplier.Builder createDimetrodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.5D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WARMTH, 0.6F);
        builder.define(DATA_BASKING, false);
        builder.define(DATA_DISPLAY, false);
    }

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    /** It snaps fish out of the shallows with a sideways bite, low to the water. */
    private static final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return IndominusConfig.dimetroFishing();
        }

        @Override
        public float adultModelScale() {
            return DIMETRO_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.DIMETRO_ATTACK.get();
        }

        @Override
        public double range() {
            return 12.0D;
        }

        @Override
        public double strikeAhead() {
            return 1.4D;
        }

        @Override
        public double reach() {
            return 1.3D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 16;
        }

        @Override
        public double mouthAhead() {
            return 3.1D;                                                 // (x sizeScale: ~1.55 blocks ahead, ~0.35 up)
        }

        @Override
        public double mouthUp() {
            return 0.7D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the shallows";
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
        this.goalSelector.addGoal(4, new LurkGoal(this));
        this.goalSelector.addGoal(5, new BaskGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Dimetrodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isBasking()) return name + " (basking)";
        if (this.isLurking()) return name + (this.lurkInDark ? " (lying in wait in the dark)" : " (lying in wait by the water)");
        if (this.fishing().isFishing()) return name + " (fishing)";
        if (this.isDisplaying()) return name + " (sail display)";
        if (this.getWarmth() < COLD) return name + " (cold, sluggish)";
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
        return DIMETRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** It doesn't stalk players through the undergrowth: it lies in wait by the water or in the dark instead. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** Four sprawling legs: it bites; no claw swipe, stomp or tail whip. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canStomp(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canWhip(LivingEntity target) {
        return false;
    }

    /** Holding a fish it has caught (the shared fishing's jaw hold). */
    @Override
    public boolean holdsInJaws() {
        return this.fishing().isHolding();
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food, guards its territory and fights back - it doesn't attack all it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** About the size of a big dog-to-bear: the big hunters' prey, never their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** Its own kind settle it with the sail display (see tickContest); other hunters it leaves alone unless they start it. */
    @Override
    public boolean isRival(IndominusRex other) {
        return false;
    }

    /** Pairs with any adult of the other sex. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** Walking with Monsters: a hungry adult eats hatchlings of its kind that aren't its own. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator instanceof Dimetrodon d && this.isBaby() && !d.isBaby() && IndominusConfig.dimetroCannibalism()
                && !d.isClanmate(this) && d.getClan() != null && !d.getClan().equals(this.getClan())) {
            return true;
        }
        return super.isQuarryFor(predator);
    }

    /** Too cold to hunt: it only fights back. */
    @Override
    public boolean canHunt() {
        return super.canHunt() && this.getWarmth() >= COLD;
    }

    /**
     * People: when they attack it (cold or not). Warm enough to hunt, with [aggression] carnivoresAttackPlayers (the
     * default): on sight - inside its territory after a brief sail display (the warning, then the attack), beyond it at
     * once. With it off: only when it is hungry, or when they trespass after its warning.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!this.attackPlayersConfig() || this.isBaby()) return false;
        if (this.provokedBy(entity) || entity == this.getTarget()) return true;
        if (!super.canHuntPlayer(entity)) return false;
        if (IndominusConfig.carnivoresAttackPlayers()) {
            return !IndominusConfig.dimetroSailDisplay() || this.warnedFor(entity, DISPLAY_BEFORE_ATTACK)
                    || this.distanceTo(entity) > IndominusConfig.dimetroTerritoryRadius();
        }
        return this.wantsFood() || this.needsHealing() || this.trespassing(entity);
    }

    /** How long (ticks) the sail display lasts before it goes for a player who doesn't back off. */
    private static final long DISPLAY_BEFORE_ATTACK = 50L;

    /** It gave this player the sail display at least {@code ticks} ago (and not over a minute ago). */
    private boolean warnedFor(LivingEntity e, long ticks) {
        long since = this.level().getGameTime() - this.warnedAt;
        return this.warned != null && this.warned.equals(e.getUUID()) && since >= ticks && since < 1200L;
    }

    /** Raw fish and meat by hand. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.RABBIT)
                || stack.is(Items.CHICKEN) || stack.is(Items.MUTTON) || stack.is(Items.PORKCHOP) || stack.is(Items.BEEF)
                || super.isFood(stack);
    }

    /** Night, or a cold spell out of the sun: it lies up. */
    @Override
    public boolean isRestTime() {
        return super.isRestTime() || this.getWarmth() < 0.15F && !this.inSun();
    }

    // =========================================================================== warmth

    public float getWarmth() {
        return this.entityData.get(DATA_WARMTH);
    }

    public void setWarmth(float warmth) {
        this.entityData.set(DATA_WARMTH, Mth.clamp(warmth, 0.0F, 1.0F));
    }

    public boolean isBasking() {
        return this.entityData.get(DATA_BASKING);
    }

    void setBasking(boolean basking) {
        this.entityData.set(DATA_BASKING, basking);
    }

    /** In direct sunshine: day, open sky above, no rain, out of the water. */
    public boolean inSun() {
        BlockPos up = BlockPos.containing(this.getX(), this.getBoundingBox().maxY + 0.5D, this.getZ());
        return this.level().isDay() && this.level().canSeeSky(up) && !this.level().isRainingAt(up) && !this.isInWater();
    }

    /** Every second: the sun (and basking in it), the night, rain, water, the biome's warmth, huddling with its kind. */
    private void tickWarmth() {
        if (++this.warmthTick < 20) return;
        this.warmthTick = 0;
        if (!IndominusConfig.dimetroSunWarmth()) {
            if (this.getWarmth() != 0.75F) this.setWarmth(0.75F);
            this.applyWarmth();
            return;
        }
        BlockPos pos = this.blockPosition();
        float temp = this.level().getBiome(pos).value().getBaseTemperature();
        boolean sky = this.level().canSeeSky(BlockPos.containing(this.getX(), this.getBoundingBox().maxY + 0.5D, this.getZ()));
        float w = this.getWarmth();
        float gain = 0.0F, loss = 0.0F;
        if (this.inSun()) gain += this.isBasking() ? 0.036F : 0.012F;
        else if (sky || this.isInWater()) loss += 0.004F;                      // night, or shade
        if (this.isInWater()) loss += 0.01F;
        if (sky && this.level().isRainingAt(pos.above())) loss += 0.008F;
        if (temp >= 1.0F) gain += 0.004F;                                     // deserts, savannas, the Nether
        if (this.level().dimensionType().ultraWarm()) gain += 0.01F;
        if (temp < 0.3F) loss += temp < 0.15F ? 0.012F : 0.008F;              // cold and snowy biomes
        if (!sky && temp >= 0.3F) gain += (0.55F - w) * 0.01F;                // a cave: an even, middling warmth
        this.huddling = this.findHuddleMate() != null;
        if (this.huddling) loss *= 0.5F;
        this.setWarmth(w + gain - loss);
        this.applyWarmth();
    }

    /** Cold: up to 45 % slower and 30 % weaker; warmed up: up to 15 % faster and harder-biting. */
    private void applyWarmth() {
        float w = this.getWarmth();
        double speed = w < 0.5F ? -0.45D * (0.5F - w) / 0.5F : w > HOT ? 0.15D * (w - HOT) / (1.0F - HOT) : 0.0D;
        double damage = w < 0.5F ? -0.3D * (0.5F - w) / 0.5F : w > HOT ? 0.15D * (w - HOT) / (1.0F - HOT) : 0.0D;
        setModifier(this.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID, speed);
        setModifier(this.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_ID, damage);
    }

    private static void setModifier(@Nullable AttributeInstance inst, ResourceLocation id, double amount) {
        if (inst == null) return;
        AttributeModifier old = inst.getModifier(id);
        if (old != null && Math.abs(old.amount() - amount) < 0.01D) return;
        inst.removeModifier(id);
        if (Math.abs(amount) > 1.0E-3D) {
            inst.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    /** Another of its kind lying down (resting, asleep, basking) right beside it. */
    @Nullable
    private Dimetrodon findHuddleMate() {
        if (!IndominusConfig.dimetroHuddle()) return null;
        IndominusState s = this.getBehaviourState();
        if (s != IndominusState.SLEEP && s != IndominusState.REST) return null;
        return this.level().getEntitiesOfClass(Dimetrodon.class, this.getBoundingBox().inflate(2.5D),
                d -> d != this && d.isAlive() && (d.getBehaviourState() == IndominusState.SLEEP || d.getBehaviourState() == IndominusState.REST))
                .stream().findFirst().orElse(null);
    }

    public boolean isHuddling() {
        return this.huddling;
    }

    /** At night it goes to lie down beside another of its kind that is asleep (Jurassic World Evolution 2). */
    private void tickHuddle() {
        if (--this.huddleCheck > 0) return;
        this.huddleCheck = 100;
        if (!IndominusConfig.dimetroHuddle() || !this.isRestTime() || this.getTarget() != null || this.isSleeping()
                || this.getBehaviourState() != IndominusState.IDLE || this.isActionLocked() || this.isLurking()) {
            return;
        }
        Dimetrodon mate = this.level().getEntitiesOfClass(Dimetrodon.class, this.getBoundingBox().inflate(16.0D),
                        d -> d != this && d.isAlive() && d.isSleeping()).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (mate == null || this.distanceTo(mate) < 2.5F) return;
        ModLog.debug("{} goes to lie down beside {}", ModLog.who(this), ModLog.who(mate));
        Vec3 to = mate.position().add(mate.getX() > this.getX() ? -1.5D : 1.5D, 0.0D, 0.0D);
        this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_WALK);
    }

    // =========================================================================== the sail display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** (Drives the shared animation state's flare value: the poser's sail display, the renderer's flush.) */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying();
    }

    /** Turns side-on to `toward` and shows the whole sail for a few seconds: up tall, gaping, hissing. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            float to = (float) (Mth.atan2(toward.getZ() - this.getZ(), toward.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            // broadside: the body at right angles to the line to it, whichever way round is the smaller turn
            float a = to + 90.0F, b = to - 90.0F;
            this.displayYaw = Math.abs(Mth.wrapDegrees(a - this.yBodyRot)) < Math.abs(Mth.wrapDegrees(b - this.yBodyRot)) ? a : b;
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
        } else {
            this.displayYaw = this.yBodyRot;
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayTicks <= 0) return;
        if (--this.displayTicks <= 0 || this.isDeadOrDying()) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
            return;
        }
        if (this.getTarget() == null) {
            this.getNavigation().stop();
            this.turnBodyToward(this.getX() - Mth.sin(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D,
                    this.getZ() + Mth.cos(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D, 12.0F);
        }
    }

    /** Has this player been warned off recently - and come back? */
    private boolean trespassing(LivingEntity e) {
        return this.warned != null && this.warned.equals(e.getUUID()) && this.level().getGameTime() - this.warnedAt < 1200L
                && this.distanceTo(e) < 5.0F * this.sizeScale() / DIMETRO_MODEL_SCALE;
    }

    /** Warm, it warns off a player who comes into its territory with the sail display; one who comes closer is attacked. */
    private void tickTerritory() {
        if (--this.territoryCooldown > 0) return;
        this.territoryCooldown = 10;
        if (!IndominusConfig.dimetroSailDisplay() || this.isBaby() || this.getTarget() != null || this.getWarmth() < 0.45F
                || this.isSleeping() || this.isBasking() || this.isLurking() || this.isRetreating() || this.isFleeing()) {
            return;
        }
        double r = IndominusConfig.dimetroTerritoryRadius();
        Player p = this.level().getNearestPlayer(this, r);
        if (p == null || p.isCreative() || p.isSpectator() || !this.canSee(p, false)) return;
        long now = this.level().getGameTime();
        boolean known = this.warned != null && this.warned.equals(p.getUUID()) && now - this.warnedAt < 1200L;
        boolean goesFor = this.trespassing(p) || IndominusConfig.carnivoresAttackPlayers() && this.warnedFor(p, DISPLAY_BEFORE_ATTACK);
        if (known && goesFor && this.canHuntPlayer(p) && this.isHuntable(p)) {
            ModLog.info("{} attacks {} - it ignored the sail display", ModLog.who(this), ModLog.who(p));
            this.revealTo(p);                                     // (it was shown the sail: it knows - a straight attack)
            this.setTarget(p);
            return;
        }
        if (known && now - this.warnedAt < 200L) return;
        ModLog.info("{} SAIL DISPLAY at {} in its territory", ModLog.who(this), ModLog.who(p));
        this.warned = p.getUUID();
        this.warnedAt = now;
        this.displayAt(p, 70);
        this.revealTo(p);                                         // a warning is meant to be seen (and heard)
        this.territoryCooldown = 40;
    }

    /** Two of its kind meet: a display contest, broadside to broadside - the smaller sail gives way and leaves. */
    private void tickContest() {
        if (--this.contestCooldown > 0) return;
        this.contestCooldown = 40;
        if (!IndominusConfig.dimetroSailDisplay() || this.isBaby() || this.getTarget() != null || this.getWarmth() < COLD
                || this.isSleeping() || this.isBasking() || this.isInLove()) {
            return;
        }
        double r = IndominusConfig.dimetroTerritoryRadius();
        Dimetrodon other = this.level().getEntitiesOfClass(Dimetrodon.class, this.getBoundingBox().inflate(r),
                        d -> d != this && d.isAlive() && !d.isBaby() && !d.isClanmate(this) && !this.oppositeSex(d) && !d.isSleeping()
                                && d.contestCooldown <= 40 && this.canSee(d, false)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (other == null) return;
        this.contestCooldown = 1200 + this.random.nextInt(600);
        other.contestCooldown = this.contestCooldown;
        this.displayAt(other, 80);
        other.displayAt(this, 80);
        // the bigger, warmer sail wins (a bit of luck too)
        float mine = this.getMaxHealth() * this.getScale() * (0.6F + 0.4F * this.getWarmth()) * (0.85F + 0.3F * this.random.nextFloat());
        float theirs = other.getMaxHealth() * other.getScale() * (0.6F + 0.4F * other.getWarmth()) * (0.85F + 0.3F * this.random.nextFloat());
        Dimetrodon loser = mine >= theirs ? other : this;
        Dimetrodon winner = loser == this ? other : this;
        ModLog.info("{} and {} hold a SAIL CONTEST - {} gives way", ModLog.who(this), ModLog.who(other), ModLog.who(loser));
        loser.beginSubmit(winner, 160, true);
    }

    // =========================================================================== two kinds of teeth, the ambush bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushBite && action == IndominusAction.BITE;
        if (ambush) this.ambushBite = false;
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || this.getLastHurtMob() != target || target.getHealth() >= before) return;
        if (ambush && target.isAlive()) {                                    // the lunge from cover: a second, deeper bite
            ModLog.info("{} AMBUSH BITE on {}", ModLog.who(this), ModLog.who(target));
            target.invulnerableTime = 0;                                     // (the same blow: past the hurt cooldown)
            this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.2F);
        }
        if (!IndominusConfig.dimetroTwoKindsOfTeeth() || !target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return;
        }
        // the caniniform fangs grip: what it bites is held back for a moment
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
        // the serrated cheek teeth slice: a bleeding wound, now and then
        if (ambush || this.random.nextInt(2) == 0) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(1, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100 + 40 * level, level), this);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        if (this.isLurking()) this.endLurk(false);
        if (amount >= 3.0F) this.fishing().drop();
        this.fishing().abandon();
        return result;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        this.fishing().abandon();
        if (this.isLurking()) this.endLurk(false);
        if (this.isBasking()) this.setBasking(false);
    }

    // =========================================================================== the ambush: the water's edge, the dark

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    public boolean isLurkingInDark() {
        return this.isLurking() && this.lurkInDark;
    }

    /** Lurk goal: hungry and warm enough - a bank to lie on by the water, or a dark place without sky right here? */
    boolean wantsToLurk() {
        if (!IndominusConfig.dimetroAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.isBasking() || this.fishing().isFishing()
                || this.getBehaviourState() != IndominusState.IDLE || this.getWarmth() < COLD
                || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos here = this.blockPosition();
        boolean dark = !this.level().canSeeSky(here.above(2)) && this.level().getMaxLocalRawBrightness(here) < 6;
        BlockPos spot = dark ? here : this.findBankSpot();
        if (spot == null) return false;
        this.lurkSpot = spot;
        this.lurkInDark = dark;
        this.lurkTicks = 1200 + this.random.nextInt(800);
        ModLog.info("{} lies in wait {} at {}", ModLog.who(this), dark ? "in the dark" : "by the water", ModLog.pos(Vec3.atCenterOf(spot)));
        return true;
    }

    /** Dry ground right at the water's edge (water beside it), within reach. */
    @Nullable
    private BlockPos findBankSpot() {
        BlockPos home = this.blockPosition();
        int r = (int) LURK_SEARCH;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, this.random.nextInt(5) - 2, this.random.nextInt(2 * r + 1) - r);
            if (!this.level().getFluidState(p).isEmpty() || !this.level().getBlockState(p.below()).isSolid()) continue;
            if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) continue;
            boolean water = false;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 0, 1))) {
                if (this.level().getFluidState(q).is(FluidTags.WATER)) {
                    water = true;
                    break;
                }
            }
            if (!water) continue;
            double d = p.distSqr(home);
            if (d < bestD) {
                bestD = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Lurk goal, each tick: go to the spot, lie flat and still; whatever comes near gets the lunge. */
    void tickLurk() {
        if (this.lurkSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.lurkSpot);
        if (this.position().distanceToSqr(spot) > 1.5D * 1.5D) {
            if (this.getBehaviourState() == IndominusState.REST) this.setBehaviourState(IndominusState.IDLE);
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        // in place: flat on its belly, still as a log
        this.getNavigation().stop();
        if (this.getBehaviourState() != IndominusState.REST) this.setBehaviourState(IndominusState.REST);
        this.claimState();
        if (this.lurkInDark && this.lurkTicks % 1200 == 0 && this.random.nextInt(2) == 0) {   // rare: a lurker keeps quiet
            this.playSound(ModSounds.DIMETRO_CALL.get(), 1.4F, this.getVoicePitch());          // an eerie, almost human call
        }
        if (this.lurkTicks % 5 != 0) return;
        double reach = LUNGE_RANGE * this.sizeScale() / DIMETRO_MODEL_SCALE;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 3.0D, reach),
                        e -> e != this && e.isAlive() && !(e instanceof Dimetrodon d && !d.isQuarryFor(this))
                                && (this.lurkInDark || this.byTheWater(e)) && this.isHuntable(e) && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.lunge(quarry);
    }

    private boolean byTheWater(LivingEntity e) {
        if (e.isInWater()) return true;
        BlockPos p = e.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -2, -2), p.offset(2, 0, 2))) {
            if (this.level().getFluidState(q).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Up off its belly in a burst at the quarry; the first bite harder. */
    private void lunge(LivingEntity quarry) {
        ModLog.info("{} LUNGES from {} at {}", ModLog.who(this), this.lurkInDark ? "the dark" : "the bank", ModLog.who(quarry));
        boolean dark = this.lurkInDark;
        this.endLurk(false);
        this.lurkCooldown = 600;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        Vec3 dir = quarry.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() > 1.0E-4D) {
            dir = dir.normalize().scale(0.7D);
            this.setDeltaMovement(this.getDeltaMovement().add(dir.x, 0.25D, dir.z));
            this.hurtMarked = true;
        }
        if (!dark && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 16, 0.5D, 0.2D, 0.5D, 0.1D);
        }
        this.playSound(ModSounds.DIMETRO_ATTACK.get(), 1.6F, this.getVoicePitch());
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkTicks > 0 && timedOut) ModLog.debug("{} gives up lying in wait", ModLog.who(this));
        if (this.lurkTicks > 0 && this.getBehaviourState() == IndominusState.REST) this.setBehaviourState(IndominusState.IDLE);
        this.lurkTicks = 0;
        this.lurkSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== hatchlings

    /** Walking with Monsters: a hatchling runs from a hungry adult of its kind that isn't family. */
    private void tickYoung() {
        if (!this.isBaby() || --this.youngCheck > 0) return;
        this.youngCheck = 20;
        if (!IndominusConfig.dimetroCannibalism() || this.isFleeing()) return;
        Dimetrodon adult = this.level().getEntitiesOfClass(Dimetrodon.class, this.getBoundingBox().inflate(10.0D),
                        d -> d.isAlive() && !d.isBaby() && this.isQuarryFor(d) && (d.wantsFood() || d.getTarget() == this)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (adult == null) return;
        ModLog.debug("{} runs from {}", ModLog.who(this), ModLog.who(adult));
        this.fleeFrom(adult, 100);
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.baskAnimO = this.baskAnim;
            this.warmthAnimO = this.warmthAnim;
            this.baskAnim = Mth.approach(this.baskAnim, this.isBasking() ? 1.0F : 0.0F, 0.05F);
            this.warmthAnim = Mth.approach(this.warmthAnim, this.getWarmth(), 0.01F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.getTarget() == null) this.ambushBite = false;
        this.tickWarmth();
        this.fishing().tick();
        this.tickDisplay();
        this.tickTerritory();
        this.tickContest();
        this.tickYoung();
        this.tickHuddle();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.dimetroAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.dimetroAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.dimetroNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dimetroMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dimetroAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dimetroArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Dimetrodon && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Dimetrodon;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Dimetrodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DIMETRODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dimetrodon baby = ModEntities.DIMETRODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Dimetrodon d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkDimetrodonSpawnRules(EntityType<Dimetrodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("DimetroWarmth", this.getWarmth());
        tag.putInt("DimetroLurkCooldown", this.lurkCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DimetroWarmth")) this.setWarmth(tag.getFloat("DimetroWarmth"));
        this.lurkCooldown = tag.getInt("DimetroLurkCooldown");
    }

    // =========================================================================== sounds (the Dimetrodon recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case BITE, ROAR, FRILL_DISPLAY, HISS, SNARL, CHIRP, STARTLE -> ModSounds.DIMETRO_BABY.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.DIMETRO_ROAR.get();
            case BITE, HEADBUTT -> ModSounds.DIMETRO_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> ModSounds.DIMETRO_THREAT.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.DIMETRO_CALL.get();
            case YAWN, RUMBLE -> ModSounds.DIMETRO_BASK.get();
            case STOMP, STAGGER -> ModSounds.DIMETRO_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.0F;
            case FRILL_DISPLAY, HISS, SNARL -> 1.4F;
            case YAWN, RUMBLE -> 0.6F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking()) return null;                         // silent while it lies in wait
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.DIMETRO_BABY.get();
        return this.isBasking() ? ModSounds.DIMETRO_BASK.get() : ModSounds.DIMETRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.DIMETRO_BABY.get() : ModSounds.DIMETRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DIMETRO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.2F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.5F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.DIMETRO_STEP_RUN.get() : ModSounds.DIMETRO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.45F;
    }

    // =========================================================================== goals

    /**
     * Basking (the sail warms it): cold in the daytime, it goes to a spot in the open, lies down side-on to the sun -
     * the sun crosses the sky east to west, so it lies north-south - and stays until it is warm (or is disturbed).
     */
    static final class BaskGoal extends Goal {
        private final Dimetrodon rex;
        @Nullable
        private Vec3 spot;
        private int ticks;
        private int check;
        private float yaw;

        BaskGoal(Dimetrodon rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 40;
            Dimetrodon r = this.rex;
            if (!IndominusConfig.dimetroSunWarmth() || r.getWarmth() > 0.65F || !r.level().isDay() || r.level().isRaining()
                    || r.getTarget() != null || r.isLurking() || r.isFleeing() || r.isRetreating() || r.isActionLocked() || r.isInLove()
                    || r.getBehaviourState() != IndominusState.IDLE || r.fishing().isFishing() || !r.onGround() || r.isInWater()) {
                return false;
            }
            this.spot = r.inSun() ? r.position() : this.findSunnySpot();
            return this.spot != null;
        }

        @Nullable
        private Vec3 findSunnySpot() {
            Dimetrodon r = this.rex;
            for (int i = 0; i < 16; i++) {
                BlockPos p = r.blockPosition().offset(r.getRandom().nextInt(25) - 12, r.getRandom().nextInt(5) - 2, r.getRandom().nextInt(25) - 12);
                if (r.level().canSeeSky(p.above(2)) && r.level().getFluidState(p).isEmpty() && r.level().getBlockState(p.below()).isSolid()
                        && r.level().getBlockState(p).getCollisionShape(r.level(), p).isEmpty()) {
                    return Vec3.atBottomCenterOf(p);
                }
            }
            return null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            // side-on to the sun: lying north-south (facing whichever of the two is the smaller turn)
            this.yaw = Math.abs(Mth.wrapDegrees(this.rex.yBodyRot)) < 90.0F ? 0.0F : 180.0F;
            ModLog.debug("{} goes to bask (warmth {})", ModLog.who(this.rex), String.format("%.2f", this.rex.getWarmth()));
        }

        @Override
        public boolean canContinueToUse() {
            Dimetrodon r = this.rex;
            return r.getTarget() == null && !r.isFleeing() && !r.isRetreating() && r.level().isDay() && !r.level().isRaining()
                    && r.getWarmth() < 0.97F && this.ticks < 3600 && r.getLastHurtByMob() == null
                    && (r.getBehaviourState() == IndominusState.IDLE || r.getBehaviourState() == IndominusState.REST);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Dimetrodon r = this.rex;
            this.ticks++;
            if (this.spot != null && !r.isBasking() && r.position().distanceToSqr(this.spot) > 1.0D) {
                if (this.ticks > 400) {                               // couldn't get there: bask where it is if the sun's on it
                    this.spot = r.inSun() ? r.position() : null;
                    if (this.spot == null) this.ticks = 3600;
                    return;
                }
                if (this.ticks % 20 == 1 || r.getNavigation().isDone()) r.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, SPEED_WALK);
                return;
            }
            r.getNavigation().stop();
            if (!r.isBasking()) {
                float diff = Mth.wrapDegrees(this.yaw - r.yBodyRot);
                if (Math.abs(diff) > 8.0F) {                          // turning side-on to the sun first
                    r.turnBodyToward(r.getX() - Mth.sin(this.yaw * Mth.DEG_TO_RAD) * 4.0D, r.getZ() + Mth.cos(this.yaw * Mth.DEG_TO_RAD) * 4.0D, 6.0F);
                    return;
                }
                ModLog.info("{} BASKS in the sun, its sail side-on to it", ModLog.who(r));
                r.setBasking(true);
                r.setBehaviourState(IndominusState.REST);
            }
            r.claimState();
            if (this.ticks % 200 == 100 && r.getRandom().nextInt(6) == 0) r.playAction(IndominusAction.RUMBLE);   // a contented rumble, now and then
        }

        @Override
        public void stop() {
            Dimetrodon r = this.rex;
            if (r.isBasking()) {
                r.setBasking(false);
                if (r.getBehaviourState() == IndominusState.REST) {
                    r.setBehaviourState(IndominusState.IDLE);
                    r.playAction(IndominusAction.GET_UP);
                }
                ModLog.debug("{} stops basking (warmth {})", ModLog.who(r), String.format("%.2f", r.getWarmth()));
            }
            this.spot = null;
            this.check = 200;
        }
    }

    /** The ambush: lying in wait by the water (or in the dark), then the lunge (see tickLurk). */
    static final class LurkGoal extends Goal {
        private final Dimetrodon rex;
        private int check;

        LurkGoal(Dimetrodon rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 40;
            return this.rex.isAlive() && this.rex.wantsToLurk();
        }

        @Override
        public boolean canContinueToUse() {
            return this.rex.isAlive() && this.rex.isLurking() && this.rex.getTarget() == null && !this.rex.isRetreating();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.rex.tickLurk();
        }

        @Override
        public void stop() {
            if (this.rex.isLurking()) this.rex.endLurk(false);
        }
    }
}
