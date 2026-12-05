package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.OthnieliaGoals;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Othnielia rex (now often Othnielosaurus consors; Marsh's "Nanosaurus rex" of 1877) - a small, light, fast plant-eater
 * of the Late Jurassic Morrison Formation, about 2-2.2 m long (most of it a long, thin tail), ~0.5 m at the hip, 20-30
 * kg: a small head, short arms with short broad hands, long runner's legs. Built on the shared small-pet code
 * ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>The giants' shadow</b> (Walking with Dinosaurs, Time of the Titans; The Ballad of Big Al): wild herds keep
 *       to the big plant-eaters - the sauropods and the Stegosaurus - feeding round their feet on the plants and seeds
 *       the giants knock loose (a sauropod's trampling and its crashing through the canopy drop them), and run in among
 *       them when a hunter comes.</li>
 *   <li><b>Never trodden on</b>: a giant walking over it and it hops aside; its feet (nearly) never catch it.</li>
 *   <li><b>The warning system for the sauropods</b>: one of the herd stands sentinel while the others feed (the duty goes
 *       round); whoever spots a hunter gives a shrill alarm and the herd bolts - and the giants near it hear it too: the
 *       sauropods and armoured plant-eaters turn to face the hunter, the timid ones run.</li>
 *   <li><b>The zig-zag dash</b>: running for its life it cuts sharply left and right; a blow in the middle of a cut may
 *       miss.</li>
 *   <li><b>As a pet</b> (tame it by hand with ferns or wheat seeds - also other seeds, wheat or carrots, less often):
 *       the <i>giants' lookout</i> - a monster or a hunting dinosaur coming within 24 blocks of you gets its alarm, a
 *       warning on your screen and a glow, and your own giants (the plant-eaters imprinted on you, within 32 blocks)
 *       answer it: the big ones turn on the threat, the timid ones run; and the <i>night watch</i> - while you sleep near
 *       it, it stays awake by your bed on guard and wakes you if a monster comes.</li>
 * </ul>
 * Four colour schemes: Time of the Titans (the Walking with Dinosaurs look), Fern Savanna, Gallery Forest, Garden Park;
 * a hatchling takes a parent's.
 */
public class Othnielia extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.48 blocks up, ~2.1 blocks from beak to tail tip - a real Othnielia. */
    public static final float MODEL_SCALE = 0.167F;
    public static final String[] VARIANT_NAMES = {"time_of_the_titans", "fern_savanna", "gallery_forest", "garden_park"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/othnielia/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/othnielia/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: ferns and wheat seeds are its favourites (low plants and the seeds the giants shake loose) -
     * they tame it best (1 in 3), and a tamed pair fed them breeds; other seeds, wheat and carrots less often; grass,
     * berries and roots it nibbles gladly but they won't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 2.5F, Items.FERN, Items.WHEAT_SEEDS)
            .food(0.15F, 2.0F, Items.LARGE_FERN, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.TORCHFLOWER_SEEDS,
                    Items.WHEAT, Items.CARROT)
            .food(0.07F, 2.0F, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.APPLE)
            .treat(1.5F, Items.SHORT_GRASS, Items.TALL_GRASS, Items.HANGING_ROOTS, Items.MOSS_CARPET, Items.OAK_SAPLING, Items.SPRUCE_SAPLING,
                    Items.BIRCH_SAPLING)
            .build();

    public static final double HERD_RANGE = 16.0D;
    /** Synced pet flag: this one is the herd's sentinel. */
    private static final int FLAG_SENTINEL = FLAG_SPECIES_1;
    /** Synced pet flag: keeping watch over its sleeping owner. */
    private static final int FLAG_NIGHT_WATCH = FLAG_SPECIES_2;
    private static final float DODGE_CHANCE = 0.4F;
    /** A giant's foot, a tail sweep: it gets out of the way this often. */
    private static final float FOOT_DODGE_CHANCE = 0.9F;

    private int herdSize = 1;
    private int herdCheck;
    private int jinkTicks;
    private int jinkCooldown;
    private int jinkSide = 1;
    private int hopCooldown;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int sentinelCooldown = 60;
    private boolean calling;
    private boolean alarm;
    // ---- the companion
    private int warnCooldown;
    private int wakeCooldown;

    public Othnielia(EntityType<? extends Othnielia> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        this.placePart("head", 3.0F, 4.6F);
        this.placePart("neck", 2.0F, 4.0F);
        this.placePart("tail_base", -1.4F, 3.4F);
        this.placePart("tail_mid", -3.8F, 3.25F);
        this.placePart("tail_tip", -6.6F, 3.1F);
    }

    public static AttributeSupplier.Builder createOthnieliaAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.addPetGoals();                                                     // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(4, new OthnieliaGoals.NightWatch(this));      // guarding its sleeping owner
        this.goalSelector.addGoal(5, new OthnieliaGoals.Sentinel(this));        // the herd's sentinel stands tall and watches
        this.goalSelector.addGoal(7, new OthnieliaGoals.Glean(this));           // ferns, grass, seeds - round the giants' feet
        this.goalSelector.addGoal(8, new OthnieliaGoals.FollowGiants(this));    // keeps to the sauropods
        this.goalSelector.addGoal(9, new PetPackGoal(this, 8.0D));              // the wild herd keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Othnielia";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (herd of " + this.herdSize + ")";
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
        return MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public float turnAgility() {
        return 2.6F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    @Override
    public boolean isHerbivore() {
        return true;
    }

    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Othnielia) return false;
        return super.isQuarryFor(predator);
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    public int getHerdSize() {
        return this.herdSize;
    }

    /** The herd's sentinel (synced: the model stands it tall, Jade shows it). */
    public boolean isSentinel() {
        return this.petFlag(FLAG_SENTINEL);
    }

    /** Keeping watch over its sleeping owner (synced). */
    public boolean isOnNightWatch() {
        return this.petFlag(FLAG_NIGHT_WATCH);
    }

    /** Is this one of the giants it keeps to (an adult sauropod or Stegosaurus)? */
    public static boolean isGiant(Entity e) {
        return e instanceof HerbivoreDinosaur h && h.isAlive() && !h.isBaby() && (h instanceof SauropodDinosaur || h instanceof Stegosaurus);
    }

    /** The nearest giant within {@code range} blocks (null: none). */
    @Nullable
    public HerbivoreDinosaur nearestGiant(double range) {
        HerbivoreDinosaur best = null;
        double bestD = range * range;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(range, 8.0D, range),
                Othnielia::isGiant)) {
            double d = this.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        return best;
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.othnTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.OTHN_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.setPetFlag(FLAG_SENTINEL, false);
    }

    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (wasWild && !this.isTame()) this.peerAt(player, 60);
    }

    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (this.isFood(stack)) this.eatHeld();
    }

    // =========================================================================== the companion (tamed)

    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.warnCooldown > 0) this.warnCooldown--;
        if (this.wakeCooldown > 0) this.wakeCooldown--;
        boolean watch = IndominusConfig.othnNightWatch() && owner instanceof Player p && p.isSleeping() && !this.isBaby()
                && this.distanceToSqr(owner) < 32.0D * 32.0D;
        if (watch != this.isOnNightWatch()) {
            this.setPetFlag(FLAG_NIGHT_WATCH, watch);
            if (watch && this.isSleeping()) this.wakeUp();
        }
        if ((this.tickCount + this.getId()) % 20 != 0 || this.isBaby()) return;
        if (watch) {
            this.nightWatch((Player) owner);
            return;
        }
        if (!IndominusConfig.othnLookout() || this.isSleeping() || this.warnCooldown > 0) return;
        Mob threat = this.threatTo(owner, 24.0D);
        if (threat != null) this.warnOwner(owner, threat);
    }

    /** Something hostile coming within {@code range} of its owner, that it or its owner can see (not yet marked). */
    @Nullable
    private Mob threatTo(LivingEntity owner, double range) {
        Mob best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(range, 8.0D, range),
                m -> m.isAlive() && !m.hasEffect(MobEffects.GLOWING) && this.isThreat(m))) {
            double d = m.distanceToSqr(owner);
            boolean coming = m.getTarget() == owner || m.getTarget() == this || d < 14.0D * 14.0D
                    || m.getDeltaMovement().dot(owner.position().subtract(m.position())) > 0.0D;
            if (!coming || d > range * range || d >= bestD || !this.hasLineOfSight(m) && !owner.hasLineOfSight(m)) continue;
            bestD = d;
            best = m;
        }
        return best;
    }

    /**
     * The lookout: an alarm call and a glow on the threat, a warning on its owner's screen - and the warning system for
     * the giants: the plant-eaters imprinted on its owner nearby hear it too, and the big ones turn on the threat (the
     * timid ones run). It bolts from a big hunter coming close.
     */
    private void warnOwner(LivingEntity owner, Mob threat) {
        this.warnCooldown = 100;
        threat.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, false), this);
        this.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        if (!this.isActionLocked()) this.turnBodyToward(threat.getX(), threat.getZ(), 90.0F);
        this.call(true);
        int giants = IndominusConfig.othnRallyGiants() && owner instanceof Player p ? this.rallyGiants(p, threat) : 0;
        if (owner instanceof Player p) {
            p.displayClientMessage(giants > 0
                    ? Component.translatable("message.prehistoricreborn.othnielia.rally", this.getDisplayName(), threat.getDisplayName(), giants)
                    : Component.translatable("message.prehistoricreborn.othnielia.lookout", this.getDisplayName(), threat.getDisplayName()), true);
        }
        ModLog.debug("{} warns {} of {} - {} of its giants answer", ModLog.who(this), owner.getName().getString(), ModLog.who(threat), giants);
        if (isBigPredator(threat) && (threat.getTarget() == this || this.distanceToSqr(threat) < 8.0D * 8.0D)) this.flee(threat, 100);
    }

    /** The owner's giants (the plant-eaters imprinted on them) within 32 blocks answer its alarm. */
    private int rallyGiants(Player owner, Mob threat) {
        int n = 0;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(32.0D, 10.0D, 32.0D),
                h -> h.isAlive() && !h.isBaby() && h.isFriend(owner) && h != threat)) {
            if (h.isSleeping()) h.wakeUp();
            if (h.fleesFromPredators() || h.isLethargic()) h.fleeFrom(threat, 140);
            else h.engage(threat, 1200);
            n++;
        }
        if (n > 0) ModLog.info("{}'s alarm rallies {} of {}'s plant-eaters against {}", ModLog.who(this), n, owner.getName().getString(), ModLog.who(threat));
        return n;
    }

    /** The night watch: a monster coming for its sleeping owner and it wakes them. */
    private void nightWatch(Player owner) {
        if (this.wakeCooldown > 0) return;
        Mob threat = null;
        double best = 16.0D * 16.0D;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                m -> m.isAlive() && this.isThreat(m))) {
            double d = m.distanceToSqr(owner);
            if (d < best) {
                best = d;
                threat = m;
            }
        }
        if (threat == null) return;
        this.wakeCooldown = 600;
        threat.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false), this);
        this.call(true);
        owner.stopSleepInBed(true, true);
        owner.displayClientMessage(Component.translatable("message.prehistoricreborn.othnielia.wake", this.getDisplayName(),
                threat.getDisplayName()), true);
        ModLog.info("{} wakes its owner {}: {} is coming", ModLog.who(this), owner.getName().getString(), ModLog.who(threat));
    }

    // =========================================================================== watching for danger

    /** What it runs from (and warns of): the hunting dinosaurs, monsters, wolves, foxes, polar bears. */
    public boolean isThreat(LivingEntity e) {
        if (!e.isAlive() || this.isFriend(e) || this.trusts(e)) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !(r instanceof SmallPetDinosaur) && !r.isBaby();
        if (e instanceof Wolf w) return !w.isTame();
        return e instanceof Enemy || e instanceof Fox || e instanceof PolarBear;
    }

    @Nullable
    private LivingEntity spotThreat(double range) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(range, 6.0D, range), this::isThreat)) {
            double d = this.distanceToSqr(m);
            double r = m instanceof IndominusRex ? range : range * 0.5D;
            if (d > r * r || d >= bestD || !this.clearSight(m)) continue;
            bestD = d;
            best = m;
        }
        return best;
    }

    private List<Othnielia> herd() {
        List<Othnielia> all = new ArrayList<>(this.packmates(Othnielia.class, HERD_RANGE));
        all.removeIf(Othnielia::isBaby);
        all.add(this);
        all.sort(Comparator.comparingInt(Othnielia::getId));
        return all;
    }

    /**
     * The alarm: a shrill call, and the herd bolts - and, the giants' warning system, the big plant-eaters near it
     * turn to face the hunter (the timid ones run).
     */
    public void raiseAlarm(LivingEntity threat) {
        this.alarmCooldown = 120;
        this.call(true);
        if (!this.isTame()) this.flee(threat, 120);
        int n = 0;
        for (Othnielia mate : this.packmates(Othnielia.class, HERD_RANGE + 8.0D)) {
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 100);
            if (mate.isTame()) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.flee(threat, 120);
            n++;
        }
        int giants = threat instanceof Player ? 0 : this.alertGiants(threat);
        ModLog.debug("{} sounds the alarm at {} - {} more bolt, {} big plant-eaters warned", ModLog.who(this), ModLog.who(threat), n, giants);
    }

    /** The sentinel's warning to the big plant-eaters round it. */
    private int alertGiants(LivingEntity threat) {
        if (!IndominusConfig.othnSentinel()) return 0;
        int n = 0;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                h -> h.isAlive() && !h.isBaby() && h.getTarget() == null)) {
            if (h.isSleeping()) h.wakeUp();
            if (h.fleesFromPredators()) h.fleeFrom(threat, 140);
            else h.watch(threat);
            n++;
        }
        return n;
    }

    private void tickHerd() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.sentinelCooldown > 0) this.sentinelCooldown--;
        if ((this.tickCount + this.getId()) % 10 != 0) return;
        if (--this.herdCheck <= 0) {
            this.herdCheck = 4;
            List<Othnielia> herd = this.isTame() || this.isBaby() ? List.of(this) : this.herd();
            this.herdSize = herd.size();
            boolean sentinel = !this.isTame() && !this.isBaby() && herd.size() > 1
                    && herd.get((int) ((this.level().getGameTime() / 600L) % herd.size())) == this;
            this.setPetFlag(FLAG_SENTINEL, sentinel);
        }
        if (this.isSleeping() || this.isTame()) return;
        if (this.alarmCooldown > 0 || this.getFleeFrom() != null) return;
        double range = this.isSentinel() ? 30.0D : this.getBehaviourState() == IndominusState.FEED ? 10.0D : 16.0D;
        LivingEntity threat = this.spotThreat(range);
        if (threat != null) {
            this.raiseAlarm(threat);
            return;
        }
        if (this.isBaby()) return;
        // shy: it runs from anyone walking up to it - not from someone creeping up, or holding out its favourite food
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 14.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        boolean lure = !p.isSprinting() && (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem()));
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = p.isSprinting() && v.x * to.x + v.z * to.z > 0.0D;
        double shy = p.isCrouching() ? 1.5D : lure ? 0.0D : 5.0D;
        if (rushing && d < (this.isSentinel() ? 14.0D : 10.0D) || d < shy) {
            if (this.herdSize > 1) {
                this.raiseAlarm(p);
            } else {
                this.playAction(IndominusAction.STARTLE);
                this.flee(p, 80);
            }
        } else if (lure && d < 9.0D && !this.isPeering()) {
            this.peerAt(p, 60 + this.random.nextInt(40));
        }
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        super.fleeFrom(predator, ticks);
        if (!this.isTame() && this.alarmCooldown <= 0 && !this.isBaby()) this.raiseAlarm(predator);
    }

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (isGiant(attacker)) return;                                       // (a giant's foot: no grudge, just keep clear)
        boolean big = isBigPredator(attacker) || attacker instanceof IndominusRex;
        if (this.isTame() && !big) return;
        if (!this.isTame() && !big && this.getHealth() > this.getMaxHealth() * 0.5F && this.herdSize <= 1 && this.random.nextBoolean()) {
            return;                                                          // cornered and alone: it kicks back
        }
        this.setTarget(null);
        if (this.alarmCooldown <= 0 && !this.isTame()) this.raiseAlarm(attacker);
        else this.flee(attacker, 120);
    }

    /** Running from a hunter with a giant near: in among the giants' legs, on the far side from the hunter. */
    @Override
    @Nullable
    public Vec3 fleePoint(Vec3 from, int radius) {
        if (IndominusConfig.othnGiantFollower() && !this.level().isClientSide()) {
            HerbivoreDinosaur g = this.nearestGiant(24.0D);
            if (g != null && g.position().distanceToSqr(from) > 6.0D * 6.0D) {
                Vec3 away = g.position().subtract(from);
                away = new Vec3(away.x, 0.0D, away.z).normalize();
                double off = g.getBbWidth() * 0.5D + 1.5D;
                return g.position().add(away.scale(off));
            }
        }
        return super.fleePoint(from, radius);
    }

    // =========================================================================== the giants' feet

    /** Every other tick: a giant walking at it? A hop sideways out of its path. */
    private void tickFootDodge() {
        if (this.hopCooldown > 0) {
            this.hopCooldown--;
            return;
        }
        if (!IndominusConfig.othnFootDodge() || (this.tickCount & 1) != 0 || !this.onGround() || this.isInWater() || this.isSitting()) return;
        for (SauropodDinosaur s : this.level().getEntitiesOfClass(SauropodDinosaur.class, this.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                s -> s.isAlive() && !s.isBaby())) {
            Vec3 v = s.getDeltaMovement();
            if (v.horizontalDistanceSqr() < 4.0E-4D) continue;
            // where its feet will be in a moment
            if (!s.getBoundingBox().expandTowards(v.x * 8.0D, 0.0D, v.z * 8.0D).inflate(0.6D, 0.5D, 0.6D).intersects(this.getBoundingBox())) continue;
            this.hopAside(s);
            return;
        }
    }

    /** A quick sideways hop out of a giant's path (away from its line of travel). */
    public void hopAside(Entity giant) {
        Vec3 v = giant.getDeltaMovement();
        Vec3 dir = v.horizontalDistanceSqr() > 1.0E-6D ? new Vec3(v.x, 0.0D, v.z).normalize()
                : Vec3.directionFromRotation(0.0F, giant.getYRot());
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);
        Vec3 rel = this.position().subtract(giant.position());
        if (side.dot(rel) < 0.0D) side = side.scale(-1.0D);                 // out the side it is already on
        double push = this.isBaby() ? 0.35D : 0.55D;
        this.setDeltaMovement(side.x * push + dir.x * 0.1D, this.isBaby() ? 0.25D : 0.32D, side.z * push + dir.z * 0.1D);
        this.hasImpulse = true;
        this.hopCooldown = 12;
        this.jinkTicks = 6;
        ModLog.debug("{} hops out from under {}", ModLog.who(this), ModLog.who(giant));
    }

    // =========================================================================== the zig-zag dash

    private void tickZigzag() {
        if (this.jinkTicks > 0) this.jinkTicks--;
        if (this.jinkCooldown > 0) {
            this.jinkCooldown--;
            return;
        }
        boolean running = this.getFleeFrom() != null || this.isFleeing() || this.isRetreating() || this.isSoundFleeing();
        if (!running || !IndominusConfig.othnZigzag() || !this.onGround() || this.isInWater() || this.isActionLocked()) return;
        Vec3 v = this.getDeltaMovement();
        double h = v.horizontalDistance();
        if (h < 0.06D) return;
        Vec3 dir = new Vec3(v.x / h, 0.0D, v.z / h);
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale(this.jinkSide);
        this.jinkSide = -this.jinkSide;
        double push = this.isBaby() ? 0.25D : 0.45D;
        Vec3 nv = new Vec3(v.x + side.x * push + dir.x * 0.1D, this.isBaby() ? 0.15D : 0.22D, v.z + side.z * push + dir.z * 0.1D);
        this.setDeltaMovement(nv);
        this.hasImpulse = true;
        float yaw = (float) (Mth.atan2(nv.z, nv.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.jinkTicks = 8;
        this.jinkCooldown = 6 + this.random.nextInt(7);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Entity by = source.getEntity();
            if (isGiant(by) && IndominusConfig.othnFootDodge() && this.random.nextFloat() < FOOT_DODGE_CHANCE) {
                this.hopAside(by);
                return false;                                               // out from under its foot in time
            }
            if (this.jinkTicks > 0 && IndominusConfig.othnZigzag() && source.getDirectEntity() instanceof LivingEntity
                    && this.random.nextFloat() < DODGE_CHANCE) {
                ModLog.debug("{} jinks - {}'s blow misses", ModLog.who(this), ModLog.who(source.getDirectEntity()));
                this.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.6F, 1.3F);
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== calls

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            return;
        }
        super.playAction(action);
    }

    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the contact call, or the shrill alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 30 + this.random.nextInt(30);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.OTHN_ALARM.get() : ModSounds.OTHN_CALL.get(), alarmCall ? 1.8F : 1.4F, this.getVoicePitch());
            return;
        }
        this.calling = true;
        this.alarm = alarmCall;
        try {
            this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
        } finally {
            this.calling = false;
            this.alarm = false;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        // the night watch ends when its owner is no longer asleep near it (gone off, logged out, out of range): companionTick
        // (which sets it) only runs while the owner is within COMPANION_RANGE
        if (this.isOnNightWatch() && this.tickCount % 20 == 0) {
            LivingEntity o = this.getOwner();
            if (!(o instanceof Player p) || !p.isSleeping() || p.level() != this.level() || this.distanceToSqr(p) >= 32.0D * 32.0D) {
                this.setPetFlag(FLAG_NIGHT_WATCH, false);
            }
        }
        this.tickHerd();
        this.tickFootDodge();
        this.tickZigzag();
    }

    public boolean wantsToLookAround() {
        if (this.sentinelCooldown > 0) return false;
        this.sentinelCooldown = 60 + this.random.nextInt(80);
        return true;
    }

    /** Active by day; it sleeps at night - all but the sentinel, and one on watch over its sleeping owner. */
    @Override
    public boolean isRestTime() {
        if (this.isSentinel() || this.isOnNightWatch()) return false;
        long time = this.level().getDayTime() % 24000L;
        return time > 6000L && time < 7000L || this.level().isNight();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.othnNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.othnMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.othnAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.othnArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Othnielia other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.OTHNIELIA_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Othnielia baby = ModEntities.OTHNIELIA.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Othnielia o && this.random.nextBoolean() ? o.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkOthnieliaSpawnRules(EntityType<Othnielia> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                   net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.OTHN_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.OTHN_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.OTHN_CALL.get() : this.isBaby() ? ModSounds.OTHN_CHIRP.get() : ModSounds.OTHN_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.OTHN_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.OTHN_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case SCRATCH -> this.stepType().getHitSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.OTHN_CHIRP.get() : ModSounds.OTHN_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.4F;
            case CHIRP -> this.calling ? 1.5F : 0.7F;
            case ALERT_SNAP -> this.calling ? 2.0F : 0.7F;                   // the sentinel's alarm carries
            case HISS, SNARL, STARTLE -> 0.9F;
            case SCRATCH -> 0.5F;
            default -> super.volumeFor(action) * 0.35F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        if (this.isBaby()) return ModSounds.OTHN_CHIRP.get();
        return this.getTarget() != null ? ModSounds.OTHN_THREAT.get() : ModSounds.OTHN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OTHN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OTHN_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 180;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.45F : 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.3F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.GRASS;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (1.25F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.05F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }
}
