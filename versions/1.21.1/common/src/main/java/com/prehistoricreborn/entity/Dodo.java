package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.DodoGoals;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The dodo (Raphus cucullatus) - the flightless giant pigeon of Mauritius, extinct by about 1662-1693: about 62-75 cm
 * tall, 10-18 kg, a plump grey (or brownish) bird with a bare face, a huge hooked beak (the upper bill nearly twice the
 * length of the skull), stubby wings, a tuft of curly tail feathers and stout yellow legs. It lived on fallen fruit,
 * seeds, nuts and roots and swallowed gizzard stones; with no predators on its island it was entirely fearless of
 * people - which is how it was caught. A small pet built on the shared small-pet code ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>Fearless</b> (real life): a wild one never runs from a player - it waddles up to look at you, cocks its head
 *       and pecks at what you hold; hit it and it squawks, flaps and pecks back. It does run from real predators (the
 *       hunting dinosaurs, monsters, wolves, foxes, cats) - clumsily: it <b>stumbles</b> and trips over its own feet now
 *       and then as it runs (Ice Age).</li>
 *   <li><b>Melon mad</b> (Ice Age, "the last three melons"): melon slices are its favourite food; a wild flock spots a
 *       melon from 20 blocks, rushes it and squabbles over it with wing-flapping displays and honks; it pecks a melon
 *       block to pieces (mobGriefing) - and then the whole flock fights for the slices.</li>
 *   <li><b>The wing-flap display</b>: its stubby wings beat, the plumage puffs up, the beak honks - greeting its owner,
 *       squabbling over food, and bluffing at whatever pesters it.</li>
 *   <li><b>A flock bird</b>, always pecking about for fallen fruit, berries and seeds in the grass.</li>
 *   <li><b>Easily tamed</b> (ARK: Survival Evolved): hand-feed it a melon slice (about 1 in 2) or other fruit and
 *       seeds; a tamed, well-fed female <b>lays an egg</b> now and then (ARK).</li>
 *   <li><b>As a pet - the dodo-tree gardener</b> (after the tambalacoque / dodo tree, Sideroxylon grandiflorum: Stanley
 *       Temple's 1973 idea that its seeds had to pass through a dodo's gizzard to sprout): near its owner it picks up
 *       the seeds, saplings, carrots and potatoes lying about and <b>plants</b> them - crops in empty farmland,
 *       saplings on open ground - and what it plants <b>sprouts at once</b> (a bone-meal boost, "gizzard-sown").</li>
 * </ul>
 * Four colour schemes: Savery (Roelant Savery's "Edwards's Dodo", the classic blue-grey), Mauritius (brown-grey),
 * Reunion (the legendary white dodo) and Ice Age; a chick takes a parent's.
 */
public class Dodo extends SmallPetDinosaur {

    /** Renderer scale: the hips ~0.34 blocks up, the crown ~0.7 blocks - a real dodo, 62-75 cm tall. */
    public static final float MODEL_SCALE = 0.12F;
    public static final String[] VARIANT_NAMES = {"savery", "mauritius", "reunion", "ice_age"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dodo/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dodo/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences (ARK: one of the easiest animals to tame): melon slices are its favourite (Ice Age) - about 1
     * in 2, and a tamed pair fed them breeds; apples and berries 1 in 4; seeds 1 in 6; carrots, beetroot and potatoes
     * now and then; short grass it nibbles for the seeds but it won't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.5F, 3.0F, Items.MELON_SLICE)
            .food(0.25F, 2.5F, Items.APPLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES)
            .food(0.16F, 1.5F, Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS, Items.TORCHFLOWER_SEEDS)
            .food(0.08F, 2.0F, Items.CARROT, Items.BEETROOT, Items.POTATO, Items.WHEAT)
            .treat(1.0F, Items.SHORT_GRASS)
            .build();

    public static final double FLOCK_RANGE = 16.0D;
    /** Synced pet flag: the wing-flap display (the model's arm fan reads it through isFrillFlared). */
    private static final int FLAG_DISPLAY = FLAG_SPECIES_1;
    /** Synced pet flag: it is carrying a seed or sapling to plant (Jade). */
    private static final int FLAG_PLANTING = FLAG_SPECIES_2;

    private int flockSize = 1;
    private int flockCheck;
    private int displayTicks;
    private int displayCooldown;
    private int stumbleCooldown = 40;
    private int alarmCooldown = 40;
    private int callCooldown;
    private boolean calling;
    private boolean alarm;
    /** Ticks it stays "well fed" after a meal from its owner's hand (a tamed female lays eggs while it lasts). */
    private int wellFed;
    private int eggCooldown = 2400;
    private int planted;

    public Dodo(EntityType<? extends Dodo> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        this.placePart("head", 4.1F, 6.2F);
        this.placePart("neck", 2.25F, 5.25F);
        this.placePart("tail_base", -2.3F, 3.4F);
        this.placePart("tail_mid", -2.6F, 4.2F);
        this.placePart("tail_tip", -2.9F, 5.0F);
    }

    public static AttributeSupplier.Builder createDodoAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 1.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.addPetGoals();                                                     // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(5, new DodoGoals.Sow(this));                  // the gardener: picks up seeds and saplings and plants them
        this.goalSelector.addGoal(6, new DodoGoals.MelonRush(this));            // a melon! (and the squabble over it)
        this.goalSelector.addGoal(7, new DodoGoals.Forage(this));               // fallen fruit, berries, seeds in the grass
        this.goalSelector.addGoal(7, new PetFetchGoal(this, 10.0D, 1) {         // (wild only: snaps up a fruit lying about;
            @Override                                                            //  a tamed one carries seeds to plant, not to you)
            public boolean canUse() {
                return !Dodo.this.isTame() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new DodoGoals.Curious(this));              // waddles up to look at a player (fearless)
        this.goalSelector.addGoal(9, new PetPackGoal(this, 7.0D));              // the flock keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Dodo";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (flock of " + this.flockSize + ")";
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
        return 1.6F;
    }

    @Override
    public double followStartDistance() {
        return 6.0D;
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
    public boolean fansArms() {
        return true;                                                         // the wing-flap display spreads the stubby wings
    }

    @Override
    public boolean isFrillFlared() {
        return this.petFlag(FLAG_DISPLAY);
    }

    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Dodo) return false;
        return super.isQuarryFor(predator);
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    public int getFlockSize() {
        return this.flockSize;
    }

    /** Carrying a seed or sapling to plant (synced: Jade). */
    public boolean isPlanting() {
        return this.petFlag(FLAG_PLANTING);
    }

    public void setPlanting(boolean on) {
        this.setPetFlag(FLAG_PLANTING, on);
    }

    public boolean isWellFed() {
        return this.wellFed > 0;
    }

    public int plantedCount() {
        return this.planted;
    }

    public void countPlanted() {
        this.planted++;
    }

    // =========================================================================== the wing-flap display

    /** Flaps its stubby wings, plumage puffed up, honking: {@code ticks} long. */
    public void wingDisplay(int ticks, boolean honk) {
        if (!IndominusConfig.dodoWingDisplay() || this.isBaby() && !honk || this.isSleeping() || this.displayCooldown > 0) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = ticks + 40;
        this.setPetFlag(FLAG_DISPLAY, true);
        if (honk) this.call(false);
    }

    public boolean isDisplaying() {
        return this.isFrillFlared();
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks == 0 || this.isSleeping() || this.getFleeFrom() != null)) {
            this.displayTicks = 0;
            this.setPetFlag(FLAG_DISPLAY, false);
        }
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.dodoTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.SWALLOW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.DODO_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.wingDisplay(40, false);
    }

    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (this.isTame()) this.wellFed = 6000;                                // five minutes "well fed"
        if (food.is(Items.MELON_SLICE)) this.wingDisplay(30, true);         // a melon!
        else if (wasWild && !this.isTame()) this.peerAt(player, 60);
    }

    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;                                                        // (the gardener's pickings: DodoGoals.Sow)
    }

    @Override
    public boolean wildTakes(ItemEntity item) {
        return this.isFood(item.getItem()) && !item.getItem().is(Items.SHORT_GRASS);
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (this.isTame() && isPlantable(stack)) return;                     // carried off to be planted
        if (this.isFood(stack)) {
            this.eatHeld();
            if (stack.is(Items.MELON_SLICE)) this.squabble();
        }
    }

    @Override
    public void greetOwner(LivingEntity owner) {
        super.greetOwner(owner);
        if (this.random.nextInt(3) == 0) this.wingDisplay(30, false);
    }

    /** What the gardener plants: seeds, crops that grow from themselves, saplings. */
    public static boolean isPlantable(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ItemTags.SAPLINGS)) return true;
        if (stack.getItem() instanceof BlockItem bi) {
            Block b = bi.getBlock();
            return b instanceof CropBlock || b instanceof StemBlock;
        }
        return false;
    }

    // =========================================================================== the companion (tamed): the gardener

    @Override
    protected void companionTick(LivingEntity owner) {
        // (the planting itself: DodoGoals.Sow)
    }

    /** The others in its flock see it gobble a melon and go for it too, flapping and honking (Ice Age). */
    public void squabble() {
        int n = 0;
        for (Dodo d : this.packmates(Dodo.class, 10.0D)) {
            if (d.isTame() || d.isSleeping()) continue;
            d.wingDisplay(30 + this.random.nextInt(20), this.random.nextInt(2) == 0);
            n++;
        }
        if (n > 0) ModLog.debug("{} gets the melon - {} more squabble over it", ModLog.who(this), n);
    }

    // =========================================================================== watching for danger

    /** What it runs from: the hunting dinosaurs, monsters, wolves, foxes, cats, polar bears - never a player. */
    public boolean isThreat(LivingEntity e) {
        if (!e.isAlive() || this.isFriend(e) || this.trusts(e) || e instanceof Player) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !(r instanceof SmallPetDinosaur) && !r.isBaby();
        if (e instanceof Wolf w) return !w.isTame();
        if (e instanceof Cat c) return !c.isTame();
        return e instanceof Enemy || e instanceof Fox || e instanceof Ocelot || e instanceof PolarBear;
    }

    @Nullable
    private LivingEntity spotThreat(double range) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(range, 5.0D, range), this::isThreat)) {
            double d = this.distanceToSqr(m);
            double r = m instanceof IndominusRex ? range : range * 0.6D;
            if (d > r * r || d >= bestD || !this.clearSight(m)) continue;
            bestD = d;
            best = m;
        }
        return best;
    }

    /** The alarm: a squawk, and the flock scatters (clumsily). */
    public void raiseAlarm(LivingEntity threat) {
        this.alarmCooldown = 120;
        this.call(true);
        if (!this.isTame()) this.flee(threat, 120);
        for (Dodo mate : this.packmates(Dodo.class, FLOCK_RANGE)) {
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 100);
            if (mate.isTame()) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.flee(threat, 120);
        }
        ModLog.debug("{} squawks the alarm at {}", ModLog.who(this), ModLog.who(threat));
    }

    private void tickFlock() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if ((this.tickCount + this.getId()) % 10 != 0) return;
        if (--this.flockCheck <= 0) {
            this.flockCheck = 4;
            this.flockSize = this.isTame() || this.isBaby() ? 1 : this.packmates(Dodo.class, FLOCK_RANGE).size() + 1;
        }
        if (this.isSleeping() || this.isTame() || this.alarmCooldown > 0 || this.getFleeFrom() != null) return;
        LivingEntity threat = this.spotThreat(14.0D);
        if (threat != null) this.raiseAlarm(threat);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (predator instanceof Player && IndominusConfig.dodoNaive()) return;    // it never learned to fear people
        super.fleeFrom(predator, ticks);
        if (!this.isTame() && this.alarmCooldown <= 0 && !this.isBaby()) this.raiseAlarm(predator);
    }

    @Override
    public void flee(Entity from, int ticks) {
        if (from instanceof Player && IndominusConfig.dodoNaive()) return;
        super.flee(from, ticks);
    }

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        boolean big = isBigPredator(attacker) || attacker instanceof IndominusRex;
        if (attacker instanceof Player && IndominusConfig.dodoNaive()) {
            this.wingDisplay(30, true);                                     // a squawk, a flap - and it pecks you back
            return;
        }
        if (this.isTame() && !big) return;
        if (!big && this.getHealth() > this.getMaxHealth() * 0.5F) {
            this.wingDisplay(30, true);
            return;
        }
        this.setTarget(null);
        if (this.alarmCooldown <= 0 && !this.isTame()) this.raiseAlarm(attacker);
        else this.flee(attacker, 120);
    }

    // =========================================================================== the clumsy runner

    /** Running for its life, it trips over its own feet now and then (Ice Age): a stumble, and up it gets. */
    private void tickStumble() {
        if (this.stumbleCooldown > 0) {
            this.stumbleCooldown--;
            return;
        }
        if (!IndominusConfig.dodoClumsy() || this.isBaby() || !this.onGround() || this.isInWater() || this.isActionLocked()) return;
        boolean running = this.getFleeFrom() != null || this.isFleeing() || this.isSoundFleeing();
        if (!running || this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) return;
        this.stumbleCooldown = 50 + this.random.nextInt(60);
        if (this.random.nextFloat() < 0.3F) {
            this.playAction(IndominusAction.STAGGER);
            this.call(true);
            ModLog.debug("{} trips over its own feet", ModLog.who(this));
        }
    }

    // =========================================================================== laying (ARK)

    /** A tamed, well-fed female lays an egg every few minutes (a plain egg: its owner's breakfast). */
    private void tickLaying() {
        if (this.wellFed > 0) this.wellFed--;
        if (this.eggCooldown > 0) {
            this.eggCooldown--;
            return;
        }
        if (!IndominusConfig.dodoLaysEggs() || !this.isTame() || !this.isFemale() || this.isBaby() || this.wellFed <= 0 || this.isInWater()) return;
        this.eggCooldown = 3600 + this.random.nextInt(3600);
        this.playAction(IndominusAction.EGG_NUDGE);
        SoundEvent plop = VanillaSounds.get(VanillaSounds.CHICKEN_EGG);
        if (plop != null) this.playSound(plop, 1.0F, 0.75F + this.random.nextFloat() * 0.1F);
        Vec3 back = Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(-0.35D);
        ItemEntity egg = new ItemEntity(this.level(), this.getX() + back.x, this.getY() + 0.1D, this.getZ() + back.z, new ItemStack(Items.EGG));
        egg.setDeltaMovement(Vec3.ZERO);
        this.level().addFreshEntity(egg);
        ModLog.info("{} lays an egg", ModLog.who(this));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DodoWellFed", this.wellFed);
        tag.putInt("DodoEggCooldown", this.eggCooldown);
        tag.putInt("DodoPlanted", this.planted);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.wellFed = tag.getInt("DodoWellFed");
        this.eggCooldown = tag.contains("DodoEggCooldown") ? tag.getInt("DodoEggCooldown") : 2400;
        this.planted = tag.getInt("DodoPlanted");
    }

    // =========================================================================== calls

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.wingDisplay(30, true);
            return;
        }
        super.playAction(action);
    }

    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the honking contact call, or the alarm squawk. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 25 + this.random.nextInt(25);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.DODO_ALARM.get() : ModSounds.DODO_CALL.get(), alarmCall ? 1.6F : 1.2F, this.getVoicePitch());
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
        this.tickDisplay();
        this.tickFlock();
        this.tickStumble();
        this.tickLaying();
    }

    /** Active by day; the flock roosts at night. */
    @Override
    public boolean isRestTime() {
        long time = this.level().getDayTime() % 24000L;
        return time > 6000L && time < 6800L || this.level().isNight();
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
        return IndominusConfig.dodoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dodoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dodoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dodoArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Dodo other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DODO_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dodo baby = ModEntities.DODO.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Dodo o && this.random.nextBoolean() ? o.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkDodoSpawnRules(EntityType<Dodo> type, net.minecraft.world.level.ServerLevelAccessor level,
                                              net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.DODO_THREAT.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.DODO_ALARM.get() : null;
            case CHIRP -> this.isBaby() ? ModSounds.DODO_CHICK.get() : this.calling || this.isDisplaying() ? ModSounds.DODO_CALL.get()
                    : ModSounds.DODO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.DODO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.DODO_THREAT.get();
            case STAGGER -> ModSounds.DODO_ALARM.get();
            case STOMP -> this.stepType().getStepSound();
            case SCRATCH -> this.stepType().getHitSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.DODO_CHICK.get() : ModSounds.DODO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.2F;
            case CHIRP -> this.calling ? 1.3F : 0.7F;
            case ALERT_SNAP -> this.calling ? 1.7F : 0.7F;
            case HISS, SNARL, STARTLE, STAGGER -> 0.9F;
            case SCRATCH -> 0.5F;
            default -> super.volumeFor(action) * 0.35F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        if (this.isBaby()) return ModSounds.DODO_CHICK.get();
        return this.getTarget() != null ? ModSounds.DODO_THREAT.get() : ModSounds.DODO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DODO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DODO_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.45F : 0.85F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.35F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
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
        return this.stepType().getPitch() * (1.1F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.08F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }
}
