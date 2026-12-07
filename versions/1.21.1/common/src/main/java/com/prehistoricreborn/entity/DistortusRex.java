package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Distortus rex ("D-Rex", Jurassic World Rebirth): a failed InGen experiment - a huge, six-limbed mutant T. rex.
 * Built on the shared senses and AI, with everything the film shows:
 * <ul>
 *   <li><b>Six limbs:</b> two legs, two enormous gorilla-like arms it lumbers and knuckle-walks on (an ape-like gait)
 *       and a pair of small T. rex arms on its chest. A bulbous dome of a head that never finished forming, small
 *       beady eyes, "teeth galore".</li>
 *   <li><b>Super sensitive to light</b> (it went after Duncan's flare): flares - firework rockets - and lights
 *       thrown on the ground (a dropped torch, lantern, glowstone...) draw it away from whatever it was hunting, and it
 *       charges after them. Anyone carrying a light is seen from far away and picked out first. Its poor eyes see
 *       little else in the dark: in darkness, without a light, you can slip past it.</li>
 *   <li><b>Strong stimuli:</b> loud noises drag it off even a quarry it can see; blasts send it charging over.</li>
 *   <li><b>Grabs people</b> in its huge hand and holds them up to its face - and bites. Hit it hard enough while it
 *       holds you and it lets go.</li>
 *   <li><b>Jaws that crack steel, a ravenous appetite:</b> the strongest bite in the mod; it is always ready to eat; it
 *       smashes through wooden walls, doors, fences and glass when it hunts.</li>
 *   <li>Extremely aggressive and unpredictable: it goes for anything it sees, the Indominus, the T. rex and the
 *       Scorpios rex included; a strange D-Rex is a rival.</li>
 * </ul>
 */
public class DistortusRex extends IndominusRex {

    /** Renderer scale: about 6 blocks tall at the hump, ~17 blocks long - the biggest animal in the mod. */
    public static final float DISTORTUS_MODEL_SCALE = 1.4F;
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/distortus_rex/rebirth.png");
    public static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/distortus_rex/rebirth_glow.png");
    /** What it smashes through (much more than the Indominus): wooden walls, doors, fences, gates, glass, leaves. */
    public static final TagKey<Block> SMASHABLE_TAG = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "distortus_smashable"));
    /** How far a flare / a light on the ground draws it from. */
    private static final double LURE_RANGE = 96.0D;

    @Nullable
    private LivingEntity heldPrey;
    private int holdTicks;
    private float escapeDamage;
    private int grabCooldown = 60;
    private int distractCooldown;
    @Nullable
    private Entity lure;

    public DistortusRex(EntityType<? extends DistortusRex> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        // a short, low neck and the dome sitting right on the shoulders (adult offsets in blocks)
        this.placePart("head", 5.9F, 3.6F);
        this.placePart("neck", 3.7F, 3.4F);
    }

    public static AttributeSupplier.Builder createDistortusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.8D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "D-Rex";
    }

    @Override
    public String variantName() {
        return this.heldPrey != null ? "holding prey" : "rebirth";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return 0;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(0);
    }

    @Override
    public float modelScale() {
        return DISTORTUS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The ape-like lumber on its huge forelimbs. */
    @Override
    public boolean knuckleWalks() {
        return true;
    }

    @Override
    protected TagKey<Block> smashableTag() {
        return SMASHABLE_TAG;
    }

    /** Perennially hungry: it always eats what it kills and always hears prey. */
    @Override
    public boolean wantsFood() {
        return true;
    }

    // =========================================================================== light: eyesight, flares

    /** Carrying a light: a torch, lantern, glowstone... (or being on fire). */
    public static boolean carriesLight(LivingEntity e) {
        return e.isOnFire() || emitsLight(e.getMainHandItem()) || emitsLight(e.getOffhandItem());
    }

    private static boolean emitsLight(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem block
                && block.getBlock().defaultBlockState().getLightEmission() >= 10;
    }

    /**
     * Its poor, beady eyes: in the dark it sees little (a quarter of the range at night with no light around you),
     * but a light - one you carry, or you standing on fire - it sees from far away, day or night.
     */
    @Override
    public double sightRange(LivingEntity e) {
        if (IndominusConfig.distortusLightAttraction() && carriesLight(e)) return VISION_RANGE * 1.3D;
        double vis = e.getVisibilityPercent(this);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double range = VISION_RANGE * vis * (0.25D + 0.75D * light / 15.0D);
        if (e.isShiftKeyDown() || e.isSteppingCarefully()) range *= 0.6D;
        return range;
    }

    /** A light is what it notices first - and fast. */
    @Override
    public float visionGain(LivingEntity e) {
        float gain = super.visionGain(e);
        if (gain > 0.0F && IndominusConfig.distortusLightAttraction() && carriesLight(e)) gain *= 2.5F;
        return gain;
    }

    /** Strong stimuli: a loud noise can drag it off even a quarry it can see. */
    @Override
    protected boolean distractedBy(SoundKind kind, float intensity, @Nullable Entity source) {
        if (this.distractCooldown > 0 || this.heldPrey != null || intensity < 0.8F) return false;
        boolean loud = kind == SoundKind.EXPLOSION || kind == SoundKind.THREAT || kind == SoundKind.FUSE
                || kind == SoundKind.IMPACT || kind == SoundKind.MECHANISM;
        if (!loud || this.random.nextFloat() > 0.5F) return false;
        this.distractCooldown = 200;
        return true;
    }

    /**
     * A flare (a firework rocket) or a light on the ground (a dropped torch, lantern...) within 96 blocks: it breaks
     * off whatever it is doing - unless its quarry is right in front of its jaws - and charges after the light.
     */
    private void tickLures() {
        if (!IndominusConfig.distortusLightAttraction() || this.isBaby() || this.heldPrey != null || this.tickCount % 10 != 0) return;
        Entity found = this.findLure();
        if (found == null) {
            this.lure = null;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null) {
            if (this.distanceTo(target) < 8.0D * this.sizeScale() / MODEL_SCALE || target instanceof IndominusRex) return;   // busy
            ModLog.info("{} abandons {} - the LIGHT draws it away", ModLog.who(this), ModLog.who(target));
            this.ignoreTarget(target, 160);
            this.setTarget(null);
        }
        boolean fresh = found != this.lure;
        this.lure = found;
        this.rushTo(found.position(), 2.0F, found instanceof FireworkRocketEntity ? "is drawn to the FLARE" : "is drawn to the LIGHT", fresh);
        if (fresh && !this.isActionLocked() && this.random.nextBoolean()) this.playAction(IndominusAction.ROAR);
    }

    @Nullable
    private Entity findLure() {
        AABB box = this.getBoundingBox().inflate(LURE_RANGE, 48.0D, LURE_RANGE);
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        for (FireworkRocketEntity rocket : this.level().getEntitiesOfClass(FireworkRocketEntity.class, box)) {
            double d = this.distanceToSqr(rocket);
            if (d < bestD) {
                bestD = d;
                best = rocket;
            }
        }
        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, box, i -> emitsLight(i.getItem()))) {
            double d = this.distanceToSqr(item) * 1.5D;            // a flare in the air beats a torch on the ground
            if (d < bestD) {
                bestD = d;
                best = item;
            }
        }
        return best;
    }

    // =========================================================================== grab, hold, bite

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!IndominusConfig.distortusGrab() || this.isBaby() || this.heldPrey != null || this.grabCooldown > 0) return false;
        if (!this.grabbable(target) || !this.inArc(target, 7.0D, 50.0F, false) || !this.clearSight(target)) return false;
        if (this.random.nextInt(3) != 0) return false;
        ModLog.info("{} reaches for {} with its huge hand", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        this.startAttack(IndominusAction.GRAB, target);
        this.grabCooldown = 200 + this.random.nextInt(100);
        return true;
    }

    /** Small enough to pick up (people, villagers, animals up to a horse) - never another big dinosaur. */
    private boolean grabbable(LivingEntity e) {
        if (e instanceof IndominusRex || !e.isAlive() || e.isPassenger() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return e.getBbWidth() <= 1.5F && e.getBbHeight() <= 2.6F;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.GRAB) {
            if (target != null && this.grabbable(target) && this.inArc(target, 7.5D, 60.0F, false)) {
                this.heldPrey = target;
                this.holdTicks = 50 + this.random.nextInt(25);
                this.escapeDamage = 0.0F;
                this.setHoldingPrey(true);
                ModLog.info("{} GRABS {} and lifts it up", ModLog.who(this), ModLog.who(target));
            } else {
                ModLog.debug("{} grab missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Where its right hand holds the prey: raised beside its face (matches the model's hold pose). */
    private Vec3 handPoint() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);
        // where the model's right hand is in the hold pose: raised beside its face, by the corner of the mouth
        return this.position().add(fx * 5.9D * s + rx * 2.1D * s, 3.75D * s, fz * 5.9D * s + rz * 2.1D * s);
    }

    private void tickHold() {
        LivingEntity prey = this.heldPrey;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level()
                || prey instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.release(false);
            return;
        }
        this.getNavigation().stop();
        Vec3 hand = this.handPoint().subtract(0.0D, prey.getBbHeight() * 0.5D, 0.0D);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey instanceof ServerPlayer sp) {
            sp.teleportTo(hand.x, hand.y, hand.z);
        } else {
            prey.moveTo(hand.x, hand.y, hand.z, prey.getYRot(), prey.getXRot());
        }
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        if (--this.holdTicks % 12 == 0 && this.holdTicks > 12) this.hurtOne(prey, 0.2F, 0.0F);     // the crushing grip
        if (this.holdTicks == 12) this.playAction(IndominusAction.BITE);
        if (this.holdTicks <= 0) {
            ModLog.info("{} BITES {} in its hand", ModLog.who(this), ModLog.who(prey));
            this.hurtOne(prey, 1.6F, 0.0F);
            this.release(true);
        }
    }

    /** Lets go: dropped (it was hurt / the prey died) or flung away (thrown). */
    private void release(boolean fling) {
        LivingEntity prey = this.heldPrey;
        this.heldPrey = null;
        this.setHoldingPrey(false);
        if (prey == null) return;
        if (fling && prey.isAlive()) {
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            prey.setDeltaMovement(-Mth.sin(yaw) * 1.1D, 0.55D, Mth.cos(yaw) * 1.1D);
            prey.hurtMarked = true;
            ModLog.info("{} flings {} away", ModLog.who(this), ModLog.who(prey));
        } else if (prey.isAlive()) {
            ModLog.info("{} lets go of {}", ModLog.who(this), ModLog.who(prey));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && this.heldPrey != null && !this.level().isClientSide()) {
            // hit hard enough by whatever it holds (or a heavy blow from anything) and it drops it
            if (source.getEntity() == this.heldPrey) this.escapeDamage += amount;
            if (this.escapeDamage >= 8.0F || amount >= 20.0F) this.release(false);
        }
        return result;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.grabCooldown > 0) this.grabCooldown--;
        if (this.distractCooldown > 0) this.distractCooldown--;
        this.tickHold();
        this.tickLures();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.heldPrey != null) this.release(false);
        super.remove(reason);
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.distortusAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.distortusAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.distortusNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.distortusMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.distortusAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.distortusArmor();
    }

    // =========================================================================== breeding, spawning

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.DISTORTUS_EGG.get().defaultBlockState();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        DistortusRex baby = ModEntities.DISTORTUS_REX.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    public static boolean checkDistortusSpawnRules(EntityType<DistortusRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the D-Rex roar)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.DREX_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, GRAB -> ModSounds.DREX_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.DREX_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.DREX_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.DREX_CHIRP.get() : ModSounds.DREX_BREATH.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.DREX_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return action == IndominusAction.ROAR ? 5.0F : super.volumeFor(action);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.DREX_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 1.25F;
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.DREX_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.DREX_BREATH.get() : null;
        if (this.isBaby()) return ModSounds.DREX_CHIRP.get();
        return this.random.nextInt(3) == 0 ? ModSounds.DREX_AMBIENT.get() : ModSounds.DREX_BREATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.DREX_CHIRP.get() : ModSounds.DREX_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DREX_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 3.0F;
    }
}
