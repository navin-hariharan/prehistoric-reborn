package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Carnotaurus sastrei, the horned "meat-eating bull" of Late Cretaceous Patagonia. Built on the shared senses and AI
 * (eyesight-only targeting, hearing, touch, retreat-heal-return, nests and eggs), a natural predator, with:
 * <ul>
 *   <li><b>The bull charge</b> (Fallen Kingdom, Camp Cretaceous' "Toro"): it squares up, snorts and charges head-down
 *       in a straight line at a terrific speed, smashing weak blocks in its way; the horns ram whatever they meet
 *       (big damage, the victim is thrown and dazed) and knock aside anything else in its path. Dodge it at the last
 *       moment and it thunders past, skids and has to swing round; charge it into a wall and it slams into it and
 *       staggers, dazed.</li>
 *   <li><b>A sprinter that can't turn</b> (real life): one of the fastest big theropods (long legs, a huge tail
 *       muscle), but its stiff body turns badly at speed - see {@link #turnAgility}.</li>
 *   <li><b>Chameleon skin</b> (Michael Crichton's <i>The Lost World</i>): it blends into its surroundings while it
 *       stalks and lies in wait, and at night it vanishes where it stands; only its breathing gives it away. The
 *       colour change lags, so a light shone on it (a torch or lantern in hand, at night) makes the skin flicker
 *       wildly: robbed of its stealth it breaks off and slinks away, as in the novel.</li>
 *   <li><b>Hunts in pairs</b> (the novel): a male and a female pair up; when one finds prey (or is attacked) its
 *       partner and their young come, and they share what each of them sees.</li>
 *   <li><b>Horn-to-horn contests</b> (palaeontology): rivals of its own kind fight with head-butts; the loser submits
 *       and accepts the winner's territory instead of fighting to the death.</li>
 *   <li><b>The T. rex</b> (Fallen Kingdom): they fight whenever they meet.</li>
 *   <li>Relentless (Toro): close behind its quarry it follows the scent even when it loses sight of it; it sees well in
 *       the dark, hunts at dusk and by night and sleeps through the middle of the day.</li>
 *   <li>Absurdly tiny arms (no claw swipe); four colour schemes (Toro - the film look - Pampas, Dusk and Marsh); a
 *       hatchling takes a parent's.</li>
 * </ul>
 */
public class Carnotaurus extends IndominusRex {

    /** Renderer scale: hips ~2 blocks up, ~10 blocks from snout to tail tip (a T. rex is 14.5). */
    public static final float CARNO_MODEL_SCALE = 0.72F;
    /** The colour schemes, by variant id (textures/entity/carnotaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"toro", "pampas", "dusk", "marsh"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/carnotaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/carnotaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How far the partner (and the grown young) come from when one of them finds prey or is attacked. */
    public static final double PAIR_RANGE = 48.0D;
    /** The charge: run-up / ram reach, its top speed (x the movement speed), how long it can keep it up. */
    private static final int WIND_UP = 12;
    private static final int RUSH_TICKS = 56;
    private static final double RUSH_SPEED = 1.7D;
    /** Degrees per tick it can still bend its line toward the quarry mid-charge (it barely can). */
    private static final float RUSH_STEER = 2.0F;
    /** How close (blocks) a player with a light in hand must be for the skin to give it away at night. */
    private static final double LIGHT_REVEAL_RANGE = 20.0D;

    // ---- the charge
    private int rushCooldown = 80;
    /** > 0 while squaring up and pawing before the charge (counts down). */
    private int windUp;
    /** > 0 while charging (counts down). */
    private int rushTicks;
    @Nullable
    private LivingEntity rushTarget;
    private Vec3 rushDir = Vec3.ZERO;
    // ---- the chameleon skin
    /** It switched the camouflage on itself (lying still at night), not the hunt / ambush. */
    private boolean restingCamo;
    private int revealCooldown;
    /** Slinking away from the light that gave it away: no searching, no lying in wait. */
    private int dazzledTicks;
    private int breathCooldown = 100;
    // ---- the pair
    @Nullable
    private UUID partner;
    /** How many checks in a row (every 10 s) its partner was nowhere to be found. */
    private int partnerMissing;
    private int callCooldown;
    private boolean answering;

    public Carnotaurus(EntityType<? extends Carnotaurus> type, Level level) {
        super(type, level);
        this.xpReward = 70;
        // the short deep head on its long neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.4F, 4.15F);
        this.placePart("neck", 3.6F, 3.45F);
        this.placePart("tail_base", -2.6F, 2.6F);
        this.placePart("tail_mid", -4.5F, 2.4F);
        this.placePart("tail_tip", -6.8F, 2.2F);
    }

    public static AttributeSupplier.Builder createCarnotaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Carnotaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.rushTicks > 0) return name + " (charging)";
        if (this.windUp > 0) return name + " (about to charge)";
        return this.isCamouflaged() ? name + " (camouflaged)" : name;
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
        return CARNO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Absurdly tiny arms: no claw swipe (it bites, rams with its horns, stomps and swings its tail). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /**
     * How well it turns at this speed (x the shared turn rate): fine at a walk, stiff at a run, and in a full charge
     * it barely bends its line at all.
     */
    public float turnAgility(double speedModifier) {
        if (this.rushTicks > 0 || this.isCharging()) return 0.55F;
        if (speedModifier >= SPEED_RUN - 0.01D) return 0.65F;
        if (speedModifier >= SPEED_TROT - 0.01D) return 0.85F;
        return 1.0F;
    }

    // =========================================================================== temperament

    /**
     * What it goes for once it SEES it: players and villagers (config), its rivals (the T. rex, strangers of its kind),
     * animals and small dinosaurs when it is hungry or needs to heal, and whatever attacks it. Its partner, its young
     * and its clan are never attacked.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof IndominusRex other) {
            if (this.isAlly(other)) return false;
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.provokedBy(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.4F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof net.minecraft.world.entity.Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        return this.provokedBy(e) && strongEnough;
    }

    /** Its partner and their young (the clan) are friends; the T. rex is always a rival (Fallen Kingdom). */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Carnotaurus && this.isAlly(other)) return false;
        if (other instanceof TyrannosaurusRex && !this.isBaby() && other.isAlive()) return true;
        return super.isRival(other);
    }

    /** It hunts at dusk and by night and sleeps through the middle of the day. */
    @Override
    public boolean isRestTime() {
        long t = this.level().getDayTime() % 24000L;
        return t > 3500L && t < 9500L;
    }

    /** Eyes made for the night: the dark hides a creature from it far less than from the others. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double dim = 0.55D + 0.45D * light / 15.0D;                 // (what the shared eyesight takes off in the dark)
        return range / dim * (0.85D + 0.15D * light / 15.0D);
    }

    /** Relentless (Toro): close behind the quarry it is hunting, it follows the scent where it can't see it. */
    @Override
    public boolean smells(LivingEntity target) {
        return target == this.getTarget() && target.isAlive() && this.distanceToSqr(target) < 14.0D * 14.0D
                || super.smells(target);
    }

    // =========================================================================== the bull charge

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.windUp > 0 || this.rushTicks > 0) return true;              // (busy charging: the hunt goal waits)
        if (!sees || this.isBaby() || this.isInWater() || !this.onGround() || this.rushCooldown > 0 || this.isExhausted()) return false;
        double h = Math.sqrt(this.horizontalDistSqr(target));
        double dy = target.getY() - this.getY();
        if (h < 6.0D || h > 24.0D || Math.abs(dy) > 2.5D || !this.clearSight(target)) return false;
        // a rival of its own kind: it squares up for the horn contest more often
        int odds = target instanceof Carnotaurus ? 1 : 2;
        if (this.random.nextInt(odds) != 0) return false;
        this.beginWindUp(target);
        return true;
    }

    private double horizontalDistSqr(LivingEntity e) {
        double dx = e.getX() - this.getX();
        double dz = e.getZ() - this.getZ();
        return dx * dx + dz * dz;
    }

    /** Squares up to the quarry, lowers its head, snorts and paws the ground - then charges. */
    private void beginWindUp(LivingEntity target) {
        ModLog.info("{} squares up to CHARGE {} ({} blocks)", ModLog.who(this), ModLog.who(target),
                ModLog.num(Math.sqrt(this.horizontalDistSqr(target)), 1));
        this.rushTarget = target;
        this.windUp = WIND_UP;
        this.getNavigation().stop();
        if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
    }

    private void tickCharge() {
        if (this.rushCooldown > 0) this.rushCooldown--;
        LivingEntity t = this.rushTarget;
        if (this.windUp <= 0 && this.rushTicks <= 0) return;
        if (t == null || !t.isAlive() || t != this.getTarget() || this.isInWater() || this.isRetreating()
                || this.getBehaviourState() == IndominusState.SUBMIT) {
            this.endRush(false, false);
            return;
        }
        if (this.windUp > 0) {
            // facing it squarely, head low, pawing the ground
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.turnBodyToward(t.getX(), t.getZ(), 14.0F);
            this.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (--this.windUp == 0) {
                Vec3 d = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
                this.rushDir = d.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : d.normalize();
                this.rushTicks = RUSH_TICKS;
                this.setCharging(true);
                ModLog.info("{} CHARGES {}", ModLog.who(this), ModLog.who(t));
            }
            return;
        }
        // ---- the charge: a straight line, bending only a little toward the quarry
        this.rushTicks--;
        this.setCharging(true);
        this.useStamina(1.5F);
        Vec3 to = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        double dist = to.length();
        if (dist > 1.0E-3D) {
            Vec3 want = to.scale(1.0D / dist);
            double cross = this.rushDir.x * want.z - this.rushDir.z * want.x;
            double dot = this.rushDir.dot(want);
            float angle = (float) Math.toDegrees(Math.atan2(cross, dot));
            float step = Mth.clamp(angle, -RUSH_STEER, RUSH_STEER);
            if (Math.abs(angle) < 60.0F) this.rushDir = this.rushDir.yRot((float) Math.toRadians(-step)).normalize();
        }
        this.getNavigation().stop();
        Vec3 aim = this.position().add(this.rushDir.scale(8.0D));
        this.getMoveControl().setWantedPosition(aim.x, this.getY(), aim.z, RUSH_SPEED);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        // anything else in its path is knocked aside
        if (this.rushTicks % 2 == 0) this.bowlOver(t);
        float s = this.sizeScale() / MODEL_SCALE;
        // the horns meet the quarry
        if (this.inArc(t, 5.0D, 50.0F, false) && this.distanceTo(t) < 2.2D + 4.0D * s + t.getBbWidth() * 0.5D) {
            this.ram(t);
            this.endRush(true, false);
            return;
        }
        // it side-stepped: the bull thunders past
        Vec3 heading = this.rushDir;
        if (dist > 2.0D && heading.dot(to.scale(1.0D / Math.max(dist, 1.0E-3D))) < -0.2D && this.rushTicks < RUSH_TICKS - 6) {
            ModLog.info("{} charge MISSES {} - thunders past and skids", ModLog.who(this), ModLog.who(t));
            this.endRush(false, true);
            return;
        }
        // slammed into a wall it couldn't smash: dazed
        if (this.horizontalCollision && this.rushTicks < RUSH_TICKS - 8 && this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) {
            ModLog.info("{} charges into a WALL - staggers, dazed", ModLog.who(this));
            this.endRush(false, false);
            this.playAction(IndominusAction.STAGGER);
            this.hurt(this.damageSources().flyIntoWall(), 2.0F);
            return;
        }
        if (this.rushTicks <= 0 || this.isExhausted()) this.endRush(false, false);
    }

    /** The ram on contact: the horns drive into it, it is thrown and dazed. */
    private void ram(LivingEntity t) {
        ModLog.info("{} RAMS {} with its horns", ModLog.who(this), ModLog.who(t));
        this.playAction(IndominusAction.HEADBUTT);           // (the animation only: the blow lands here, on contact)
        this.hurtOne(t, 1.8F, 4.0F);
        if (t.isAlive()) {
            t.push(this.rushDir.x * 0.6D, 0.55D, this.rushDir.z * 0.6D);
            t.hurtMarked = true;
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2), this);
            if (t instanceof Player) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0), this);
        }
    }

    /** Creatures in its way (not its partner, not its young) are knocked aside. */
    private void bowlOver(LivingEntity quarry) {
        Vec3 ahead = this.position().add(this.rushDir.scale(2.5D * this.sizeScale() / MODEL_SCALE + 1.0D));
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(ahead, ahead).inflate(1.6D, 1.5D, 1.6D).move(0.0D, 1.0D, 0.0D),
                e -> e != this && e != quarry && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (e instanceof IndominusRex r && (this.isAlly(r) || r.isBaby() && r.isSameSpecies(this))) continue;
            if (e.getBbWidth() > this.getBbWidth() * 1.4F) continue;                 // (it doesn't bowl over a giant)
            this.hurtOne(e, 0.7F, 2.5F);
            Vec3 side = new Vec3(-this.rushDir.z, 0.0D, this.rushDir.x);
            if (side.dot(e.position().subtract(this.position())) < 0.0D) side = side.scale(-1.0D);
            e.push(side.x * 0.6D, 0.35D, side.z * 0.6D);
            e.hurtMarked = true;
        }
    }

    private void endRush(boolean hit, boolean missed) {
        this.windUp = 0;
        this.rushTicks = 0;
        this.rushTarget = null;
        this.setCharging(false);
        this.rushCooldown = (hit ? 120 : 80) + this.random.nextInt(100);
        if (missed) {
            this.skidForward(0.55D);
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
        }
    }

    /** The horn ram (HEADBUTT): harder than the others' headbutt (the charge's ram, harder still, strikes on contact); the victim is dazed. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 50.0F, false)
                    && this.distanceTo(target) < 3.0D * s + 2.5D + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 1.3F, 3.5F);
                target.push(0.0D, 0.4D, 0.0D);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the chameleon skin (the novel)

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(camo && IndominusConfig.carnoCamouflage());
        if (!camo) this.restingCamo = false;
    }

    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return IndominusConfig.carnoCamouflage() && super.tryBeginAmbush(hidingSpot, quarry);
    }

    private boolean isDark() {
        return this.level().isNight() || this.level().getMaxLocalRawBrightness(this.blockPosition()) < 7;
    }

    /** At night, lying still with nothing to hunt, it fades into its surroundings where it stands. */
    private void tickSkin() {
        if (this.revealCooldown > 0) this.revealCooldown--;
        if (this.dazzledTicks > 0) {
            this.dazzledTicks--;
            if (this.isSearching()) this.endSearch();
            if (this.isAmbushing()) this.endAmbush();
        }
        if (!IndominusConfig.carnoCamouflage() || this.isBaby()) return;
        IndominusState s = this.getBehaviourState();
        boolean still = this.getDeltaMovement().horizontalDistanceSqr() < 0.0025D && this.getNavigation().isDone();
        boolean wants = this.isDark() && this.getTarget() == null && !this.isAmbushing() && !this.isRetreating()
                && (s == IndominusState.IDLE || s == IndominusState.REST || s == IndominusState.ALERT) && still
                && this.revealCooldown <= 0;
        if (wants && !this.isCamouflaged()) {
            this.setCamouflaged(true);
            this.restingCamo = true;
        } else if (!wants && this.restingCamo) {
            this.setCamouflaged(false);
        }
        if (!this.isCamouflaged()) return;
        // only its breathing gives it away
        if (--this.breathCooldown <= 0) {
            this.breathCooldown = 70 + this.random.nextInt(80);
            if (this.level().getNearestPlayer(this, 14.0D) != null) {
                this.playSound(ModSounds.CARNO_BREATH.get(), 0.5F, 0.9F + this.random.nextFloat() * 0.15F);
            }
        }
        // a light shone on it in the dark: the colour change lags, the skin flickers wildly - its stealth is gone
        if (this.tickCount % 5 == 0 && this.isDark()) {
            for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(LIGHT_REVEAL_RANGE),
                    p -> !p.isSpectator() && holdsLight(p))) {
                if (this.isWatchedBy(p)) {
                    this.dazzledBy(p);
                    break;
                }
            }
        }
    }

    /** A torch, a lantern, glowstone... anything in hand that gives off light. */
    private static boolean holdsLight(Player p) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = p.getItemInHand(hand);
            if (stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().getLightEmission() >= 10) return true;
        }
        return false;
    }

    /** Caught in the light: the camouflage fails, and without its stealth it breaks off and slinks away (the novel). */
    private void dazzledBy(Player p) {
        ModLog.info("{} caught in {}'s light - the skin flickers, it breaks off and slinks away", ModLog.who(this), p.getName().getString());
        this.revealCooldown = 400;
        this.dazzledTicks = 160;
        this.endAmbush();
        this.setCamouflaged(false);
        this.setStalking(false);
        if (this.getTarget() == p) this.setTarget(null);
        this.ignoreTarget(p, 400);
        this.playAction(IndominusAction.STARTLE);
        this.fleeFrom(p, 120);
    }

    // =========================================================================== the pair

    /** Its partner, their young and the rival that accepted its territory: the clan. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Carnotaurus && this.isClanmate(other);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target == null || target == old || this.level().isClientSide() || this.answering || this.isBaby()) return;
        if (IndominusConfig.carnoPairHunting() && !(target instanceof Carnotaurus)) this.callPartner(target, false);
    }

    /** Calls its partner (and its grown young) to the hunt or the fight: they come, and share what each of them sees. */
    private void callPartner(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Carnotaurus c && this.isAlly(c)) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Carnotaurus mate : this.level().getEntitiesOfClass(Carnotaurus.class, this.getBoundingBox().inflate(PAIR_RANGE),
                c -> c != this && c.isAlive() && !c.isBaby() && this.isAlly(c))) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            joined++;
            ModLog.info("{} joins its partner {} against {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && this.callCooldown <= 0) {
            this.callCooldown = 300;
            this.playSound(ModSounds.CARNO_CALL.get(), 3.0F, this.getVoicePitch());
        }
    }

    @Override
    public boolean packSees(LivingEntity target) {
        for (Carnotaurus mate : this.level().getEntitiesOfClass(Carnotaurus.class, this.getBoundingBox().inflate(PAIR_RANGE),
                c -> c != this && c.isAlive() && c.getTarget() == target && this.isAlly(c))) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        if (this.windUp > 0) this.endRush(false, false);
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        // the horn contest: a rival of its own kind that has it beaten - it submits and accepts the winner's territory
        if (attacker instanceof Carnotaurus rival && !this.isAlly(rival) && !this.isBaby()
                && this.getHealth() < this.getMaxHealth() * 0.45F) {
            this.yieldTo(rival);
            return true;
        }
        if (attacker != null && !(attacker instanceof Carnotaurus) && IndominusConfig.carnoPairHunting()) {
            this.callPartner(attacker, true);
        }
        return result;
    }

    private void yieldTo(Carnotaurus winner) {
        ModLog.info("{} YIELDS the horn contest to {} - accepts its territory", ModLog.who(this), ModLog.who(winner));
        if (this.partner == null) this.setClan(winner.getClan());     // (one with a partner keeps to its own pair)
        this.beginSubmit(winner, 240, true);
        this.ignoreTarget(winner, 2400);
        winner.ignoreTarget(this, 2400);
        if (winner.getTarget() == this) winner.setTarget(null);
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
    }

    /** A male and a female of its kind that meet, both unpaired, pair up for life: a hunting pair. */
    private void tickPairing() {
        if (this.partner != null) {
            // its partner died (or is gone for good): it may pair up again
            if ((this.tickCount + this.getId()) % 200 == 0 && this.level() instanceof ServerLevel sl) {
                net.minecraft.world.entity.Entity mate = sl.getEntity(this.partner);
                // (not found may only mean it is in a chunk that isn't loaded: give up on it after ~15 minutes apart)
                this.partnerMissing = mate == null ? this.partnerMissing + 1 : 0;
                if (mate != null && !mate.isAlive() || this.partnerMissing >= 90) {
                    ModLog.info("{} has lost its partner", ModLog.who(this));
                    this.partner = null;
                    this.partnerMissing = 0;
                }
            }
            return;
        }
        if (this.isBaby() || (this.tickCount + this.getId()) % 40 != 0) return;
        for (Carnotaurus other : this.level().getEntitiesOfClass(Carnotaurus.class, this.getBoundingBox().inflate(32.0D),
                c -> c != this && c.isAlive() && !c.isBaby() && c.partner == null && this.oppositeSex(c))) {
            if (other.getTarget() != null && !(other.getTarget() == this) || this.getTarget() != null && this.getTarget() != other) continue;
            this.partner = other.getUUID();
            other.partner = this.getUUID();
            IndominusRex.bond(this, other);
            if (this.getTarget() == other) this.setTarget(null);
            if (other.getTarget() == this) other.setTarget(null);
            ModLog.info("{} PAIRS UP with {} - a hunting pair", ModLog.who(this), ModLog.who(other));
            this.playAction(IndominusAction.RUMBLE);
            other.playSound(ModSounds.CARNO_CALL.get(), 2.0F, other.getVoicePitch());
            return;
        }
    }

    public boolean hasPartner() {
        return this.partner != null;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.getTarget() == null && (this.windUp > 0 || this.rushTicks > 0)) this.endRush(false, false);
        this.tickCharge();
        this.tickSkin();
        this.tickPairing();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.carnoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.carnoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.carnoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.carnoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.carnoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.carnoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Carnotaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Carnotaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Carnotaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CARNOTAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Carnotaurus baby = ModEntities.CARNOTAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Carnotaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkCarnotaurusSpawnRules(EntityType<Carnotaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.partner != null) tag.putUUID("Partner", this.partner);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.partner = tag.hasUUID("Partner") ? tag.getUUID("Partner") : null;
    }

    // =========================================================================== sounds (the Carnotaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.CARNO_ROAR.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.CARNO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.CARNO_SNARL.get();
            case STOMP, STAGGER -> ModSounds.CARNO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.CARNO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.4F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.CARNO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null || this.isCamouflaged()) return null;     // (hidden: only its breathing - see tickSkin)
        return ModSounds.CARNO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CARNO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CARNO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CARNO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
