package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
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

/**
 * Deinotherium giganteum (and D. proavum / D. bozasi), the "terrible beast", the hoe-tusker - a PROBOSCIDEAN MAMMAL of
 * the Miocene to Early Pleistocene of Europe, Asia and Africa and one of the largest land mammals that ever lived:
 * bulls stood 3.6-4.0 m at the shoulder and weighed 9-12 t. Not an elephant or a mammoth: long, slender legs, a low
 * flat skull, a short thick trunk, no upper tusks - and two great tusks on the DOWNTURNED LOWER JAW, curving down and
 * back like hooks, used to pull down and strip branches and bark (Markov et al. 2001). A browser of the canopy (its teeth
 * and their microwear: dicot leaves) in open woodland. Walking with Beasts' "Next of Kin" shows it as the bully of the
 * African waterhole that drives the Australopithecus off and charges whoever is in its way - a bull in musth attacking
 * at random; ARK: Survival Ascended gives it a devastating charge and a call that rallies its allies.
 * On the shared herbivore brain ({@link HerbivoreDinosaur}: herds with a leader, keeping watch, standing its ground,
 * defending its calves, territory, imprinting) and the shared quadruped rig (QuadrupedModel + DeinotheriumPoser). Its own:
 * <ul>
 *   <li><b>A trunk browser</b>: it eats with its trunk, from the ground up into the trees (the feeding layer puts the
 *       trunk's tip on the plant); it <b>strips bark</b> from tree trunks with its tusks (the log turned into a stripped
 *       log) and <b>pulls branches down</b> from high in the canopy, out of its reach, with its trunk and tusks (the
 *       leaves torn down - saplings, sticks and apples fall). Block changes need mobGriefing.</li>
 *   <li><b>The tusk strike</b>: up close it rakes its hooked lower tusks DOWN and BACK through its enemy - HOOKING and
 *       PULLING it in and down (slowed, a raised shield torn aside); something its own size is SHOVED off its feet
 *       instead. Its charge is devastating: the tusk blow at its end throws the target down and dazes it.</li>
 *   <li><b>The warning</b>: ears spread wide, the head raised and SHAKEN, a trumpet, a mock step forward - then the
 *       charge. It stands its ground against predators and charges them; a herd RINGS its calves.</li>
 *   <li><b>The rallying trumpet</b> (ARK): when it takes on an enemy its trumpet calls the herd in - adults close by
 *       gain strength and resistance for a while.</li>
 *   <li><b>Matriarchal herds, solitary bulls</b>: cows and calves keep together behind the oldest cow; grown bulls
 *       wander alone (and spar with each other).</li>
 *   <li><b>Musth</b> (Walking with Beasts): now and then a grown bull comes into musth for about a day - the temporal
 *       glands stream (the renderer's streak), it carries its head high, rumbles, warns from much further off, charges
 *       sooner, bullies whatever is near and spars with other bulls.</li>
 *   <li><b>The waterhole bully</b> (Walking with Beasts): while it drinks it drives smaller animals away from the
 *       water and warns off - then charges - a player who crowds it.</li>
 *   <li><b>Mud and dust baths</b>: in the heat it wallows in mud or shallow water, or throws dust over its back with
 *       its trunk; the coat of mud shields it - fire and heat burn it less - for a few minutes.</li>
 *   <li>Four hides: Savanna, Red Dust, Mud-caked and Pale. Male and female; calves imprint. Never tamed or ridden.</li>
 * </ul>
 */
public class Deinotherium extends HerbivoreDinosaur implements CalfRing.Holder {

    /** Renderer scale: ~4.6 blocks at the shoulder, ~7.5 blocks from the trunk to the tail. */
    public static final float DEINO_MODEL_SCALE = 1.5F;
    /** The hides, by variant id (textures/entity/deinotherium/<name>.png). Saved to NBT and pods: never reorder. */
    public static final String[] VARIANT_NAMES = {"savanna", "red_dust", "mud_caked", "pale"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] MUSTH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/deinotherium/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            MUSTH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_musth.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation musthFor(int variant) {
        return MUSTH_TEXTURES[Mth.clamp(variant, 0, MUSTH_TEXTURES.length - 1)];
    }

    /** What it is busy with (synced: DeinotheriumPoser's trunk-and-tusk work). */
    public static final byte TASK_NONE = 0, TASK_STRIP = 1, TASK_PULL = 2, TASK_BATHE = 3;
    private static final EntityDataAccessor<Byte> DATA_TASK = SynchedEntityData.defineId(Deinotherium.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_MUSTH = SynchedEntityData.defineId(Deinotherium.class, EntityDataSerializers.BOOLEAN);

    /** A Minecraft day. */
    private static final int DAY = 24000;

    /** (Made on first use: registerGoals runs inside the Mob constructor, before field initialisers.) */
    private CalfRing ring;
    // ---- musth (grown bulls)
    private int musthTicks;
    private int musthCooldown = -1;
    // ---- the coat of mud or dust
    private int coatTicks;
    private boolean dustCoat;
    private int batheCooldown = 1200;
    // ---- browsing the trees
    private int browseCooldown = 400;
    // ---- the rallying trumpet, the waterhole
    private int rallyCooldown;
    private int bullyTick;
    /** Client: the poser's weights (eased) - this tick and the last. */
    private float stripAnim, stripAnimO, pullAnim, pullAnimO, batheAnim, batheAnimO, musthAnim, musthAnimO;

    public Deinotherium(EntityType<? extends Deinotherium> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the head with its trunk and tusks, the short neck, the hanging tail (adult offsets in blocks at the Indominus'
        // scale: x0.8 for this model's 1.5)
        this.placePart("head", 3.0F, 2.1F);
        this.placePart("neck", 1.95F, 2.4F);
        this.placePart("tail_base", -1.85F, 2.0F);
        this.placePart("tail_mid", -1.95F, 1.4F);
        this.placePart("tail_tip", -2.0F, 0.95F);
    }

    public static AttributeSupplier.Builder createDeinotheriumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 220.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TASK, TASK_NONE);
        builder.define(DATA_MUSTH, false);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Deinotherium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isInMusth()) name += ", in musth";
        return switch (this.getTask()) {
            case TASK_STRIP -> name + " (stripping bark)";
            case TASK_PULL -> name + " (pulling down a branch)";
            case TASK_BATHE -> name + (this.dustCoat ? " (dust bath)" : " (mud bath)");
            default -> this.calfRing().isHolding() ? name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)")
                    : this.isCharging() ? name + " (charging)" : name;
        };
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The hide of its country: the red laterite dust in hot dry places, the pale hide in the cold, mud by the water. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        float t = biome.value().getBaseTemperature();
        int v = this.random.nextInt(VARIANT_NAMES.length);
        if (t >= 1.5F && this.random.nextBoolean()) v = 1;
        else if (t < 0.4F && this.random.nextBoolean()) v = 3;
        this.setVariantId(v);
    }

    @Override
    public float modelScale() {
        return DEINO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No claws: it fights with its tusks, its weight and its feet. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    public byte getTask() {
        return this.entityData.get(DATA_TASK);
    }

    void setTask(byte task) {
        if (this.getTask() != task) this.entityData.set(DATA_TASK, task);
    }

    public boolean isInMusth() {
        return this.entityData.get(DATA_MUSTH);
    }

    public boolean isCoated() {
        return this.coatTicks > 0;
    }

    public boolean hasDustCoat() {
        return this.dustCoat;
    }

    /** The ears spread in its warning (the threat display, a charge, a fight, a bull in musth facing someone). */
    @Override
    public boolean isFrillFlared() {
        return this.getBehaviourState() == IndominusState.THREAT || this.isCharging()
                || (this.getTarget() != null && !this.isBaby());
    }

    /** 0..1 the poser's weights (client, eased). */
    public float stripAnim(float pt) {
        return Mth.lerp(pt, this.stripAnimO, this.stripAnim);
    }

    public float pullAnim(float pt) {
        return Mth.lerp(pt, this.pullAnimO, this.pullAnim);
    }

    public float batheAnim(float pt) {
        return Mth.lerp(pt, this.batheAnimO, this.batheAnim);
    }

    public float musthAnim(float pt) {
        return Mth.lerp(pt, this.musthAnimO, this.musthAnim);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            byte task = this.getTask();
            this.stripAnimO = this.stripAnim;
            this.pullAnimO = this.pullAnim;
            this.batheAnimO = this.batheAnim;
            this.musthAnimO = this.musthAnim;
            this.stripAnim = ease(this.stripAnim, task == TASK_STRIP);
            this.pullAnim = ease(this.pullAnim, task == TASK_PULL);
            this.batheAnim = ease(this.batheAnim, task == TASK_BATHE);
            this.musthAnim = ease(this.musthAnim, this.isInMusth());
        }
    }

    private static float ease(float v, boolean on) {
        return on ? Math.min(1.0F, v + 0.08F) : Math.max(0.0F, v - 0.08F);
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(7, new BrowseTreeGoal(this));
        this.goalSelector.addGoal(8, new BatheGoal(this));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.deinoTerritorial();
    }

    /** A bull in musth warns from much further off. */
    @Override
    public double warnRadius() {
        return IndominusConfig.deinoWarnRadius() * (this.isInMusth() ? 1.6D : 1.0D);
    }

    @Override
    public double chargeRadius() {
        return Math.max(4.0D, this.warnRadius() * (this.isInMusth() ? 0.75D : 0.55D));
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    /** A browser of the canopy (the branches beyond its trunk it pulls down: BrowseTreeGoal). */
    @Override
    public int browseReach() {
        return 5;
    }

    /**
     * Its measured feeding envelope (the trunk's tip: the anim harness) is a thin shell - a single height row between two
     * rows it reaches is reached at one spot of the measuring grid, too fine a margin for the grid but not for the trunk:
     * those rows are bridged from the rows above and below.
     */
    @Nullable
    @Override
    public double[] feedReach(double height) {
        double[] r = super.feedReach(height);
        if (r != null || height > this.feedTop()) return r;
        double step = 0.4D * this.sizeScale() / DEINO_MODEL_SCALE;
        double[] below = super.feedReach(height - step), above = super.feedReach(height + step);
        if (below != null && above != null) return new double[] {Math.min(below[0], above[0]), Math.max(below[1], above[1])};
        return below != null ? below : above;
    }

    /** Leaves (its staple: by hand too), fruit, melons, cane and bamboo, as well as the herbivores' usual food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(ItemTags.LEAVES) || stack.is(Items.MELON_SLICE) || stack.is(Items.SUGAR_CANE)
                || stack.is(Items.BAMBOO) || stack.is(Items.GLOW_BERRIES);
    }

    /** Bulls have shoving contests, tusk to tusk (and fight in earnest in musth: see below). */
    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    /** Matriarchal herds of cows and calves. */
    @Override
    public int maxHerdSize() {
        return 10;
    }

    @Override
    public double herdRadius() {
        return 18.0D;
    }

    @Override
    public double watchRange() {
        return 32.0D;
    }

    /** The charge's tusk blow (x the attack damage). */
    @Override
    public float chargeDamage() {
        return 2.2F;
    }

    /**
     * The herd: cows and calves follow the oldest cow (the matriarch); a grown BULL lives alone (null: nobody to follow)
     * - unless solitary bulls are switched off.
     */
    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        if (this.isBaby() || !IndominusConfig.deinoSolitaryBulls()) return super.getHerdLeader();
        if (!this.isFemale()) return null;
        HerbivoreDinosaur best = null;
        for (Deinotherium d : this.level().getEntitiesOfClass(Deinotherium.class, this.getBoundingBox().inflate(48.0D),
                d -> d != this && d.isAlive() && !d.isBaby() && d.isFemale())) {
            if (d.getBornAt() < this.getBornAt() || d.getBornAt() == this.getBornAt() && d.getUUID().compareTo(this.getUUID()) < 0) {
                if (best == null || d.getBornAt() < best.getBornAt()) best = d;
            }
        }
        return best;
    }

    // =========================================================================== the tusks

    /**
     * The tusk strike (HEADBUTT): something smaller is HOOKED - raked down and pulled in under it, slowed, a raised shield
     * torn aside; something of its own size is SHOVED - driven back off its feet and staggered.
     */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isDeadOrDying()) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 9.0D, 55.0F, false)
                    && this.distanceTo(target) < 2.0D + 3.0D * s + target.getBbWidth() * 0.5D) {
                boolean big = target.getBbWidth() * target.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 0.45F;
                Vec3 to = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
                Vec3 dir = to.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : to.normalize();
                if (big || this.isBaby() || !IndominusConfig.deinoTuskHook()) {
                    ModLog.info("{} SHOVES {} with its head and tusks", ModLog.who(this), ModLog.who(target));
                    this.hurtOne(target, 1.1F, 3.5F);
                    if (target.isAlive()) {
                        target.push(dir.x * 0.9D, 0.25D, dir.z * 0.9D);
                        target.hurtMarked = true;
                        if (target instanceof IndominusRex r && !r.isActionLocked()) r.playAction(IndominusAction.STAGGER);
                    }
                } else {
                    ModLog.info("{} HOOKS {} with its tusks - raked down and pulled in", ModLog.who(this), ModLog.who(target));
                    if (target instanceof Player p && p.isBlocking()) {
                        p.getCooldowns().addCooldown(Items.SHIELD, 80);      // the hooked tusks wrench the shield aside
                        p.stopUsingItem();
                        this.level().broadcastEntityEvent(p, (byte) 30);
                    }
                    this.hurtOne(target, 1.35F, 0.0F);
                    if (target.isAlive()) {
                        target.setDeltaMovement(target.getDeltaMovement().multiply(0.2D, 1.0D, 0.2D).add(-dir.x * 0.35D, -0.3D, -dir.z * 0.35D));
                        target.hurtMarked = true;
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2), this);
                    }
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** The end of its charge: the tusk blow throws the target down and dazes it (a devastating charge). */
    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (t.isAlive() && !this.isBaby()) t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
    }

    // =========================================================================== the rallying trumpet, the ring

    /** Takes on an enemy: the first time in a while its trumpet rallies the herd (strength and resistance). */
    @Override
    public void engage(LivingEntity e, int memory) {
        boolean fresh = this.getTarget() == null;
        super.engage(e, memory);
        if (fresh && this.getTarget() == e && !this.isBaby() && this.rallyCooldown <= 0 && IndominusConfig.deinoRallyCall()) {
            this.rallyCooldown = 600;
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            int n = 0;
            for (Deinotherium d : this.level().getEntitiesOfClass(Deinotherium.class, this.getBoundingBox().inflate(24.0D),
                    d -> d.isAlive() && !d.isBaby())) {
                d.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0), this);
                d.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0), this);
                n++;
            }
            ModLog.info("{} TRUMPETS - rallies {} of the herd against {}", ModLog.who(this), n, ModLog.who(e));
            this.rallyHerd(e);
        }
    }

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.deinoCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
    }

    @Override
    public void watch(LivingEntity predator) {
        if (IndominusConfig.deinoCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    // =========================================================================== the mud coat

    /** Coated in mud or dust: fire and heat burn it less (and a coat of mud puts a fire out). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isCoated() && source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 0.5F;
            if (!this.dustCoat && this.isOnFire()) this.clearFire();
        }
        return super.hurt(source, amount);
    }

    /** Coats it (a wallow: mud; a dust bath: dust) for a few minutes. */
    void coat(boolean dust) {
        this.coatTicks = dust ? 3600 : 6000;
        this.dustCoat = dust;
        if (this.isOnFire() && !dust) this.clearFire();
    }

    // =========================================================================== musth and the waterhole

    private void tickMusth() {
        if (this.isBaby() || this.isFemale() || !IndominusConfig.deinoMusth()) {
            if (this.isInMusth()) this.endMusth();
            return;
        }
        if (this.musthCooldown < 0) this.musthCooldown = DAY * IndominusConfig.deinoMusthIntervalDays() / 2 + this.random.nextInt(DAY * 2);
        if (this.isInMusth()) {
            if (--this.musthTicks <= 0) this.endMusth();
            else if (this.tickCount % 200 == 0 && !this.isActionLocked() && this.getTarget() == null && this.random.nextInt(3) == 0) {
                this.playAction(IndominusAction.RUMBLE);          // the musth rumble
            }
            return;
        }
        if (--this.musthCooldown <= 0) {
            this.musthTicks = DAY + this.random.nextInt(DAY / 2);
            this.musthCooldown = DAY * IndominusConfig.deinoMusthIntervalDays() + this.random.nextInt(DAY * 2);
            this.entityData.set(DATA_MUSTH, true);
            ModLog.info("{} comes into MUSTH", ModLog.who(this));
        }
    }

    private void endMusth() {
        this.musthTicks = 0;
        this.entityData.set(DATA_MUSTH, false);
        ModLog.info("{} is out of musth", ModLog.who(this));
    }

    /**
     * The bully: while it drinks (and a bull in musth, anywhere) it drives off smaller animals that crowd it - and warns
     * off, then takes on, a player who comes too close (Walking with Beasts' waterhole).
     */
    private void bully() {
        boolean drinking = this.getBehaviourState() == IndominusState.DRINK;
        if (this.isBaby() || this.getTarget() != null || !(drinking || this.isInMusth()) || !IndominusConfig.deinoWaterholeDominance()) return;
        double r = this.isInMusth() ? 10.0D : 8.0D;
        float mine = this.getBbWidth() * this.getBbHeight();
        boolean warned = false;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 3.0D, r),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e) && !this.isFriend(e))) {
            if (e instanceof Player p) {
                if (p.isCreative() || p.isSpectator() || !this.territorial()) continue;
                double d = this.distanceTo(p);
                if (d < 4.0D + this.getBbWidth() * 0.5D) {
                    ModLog.info("{} won't share the water with {} - CHARGES", ModLog.who(this), ModLog.who(p));
                    this.engage(p, 600);
                    return;
                }
                warned = true;
                continue;
            }
            if (e instanceof Enemy || e.getBbWidth() * e.getBbHeight() > mine * 0.5F) continue;
            if (e instanceof IndominusRex rex && !rex.isHerbivore()) continue;    // (hunters: the herd's watch deals with those)
            Vec3 away = e.position().subtract(this.position());
            away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
            if (e instanceof HerbivoreDinosaur h) {
                h.fleeFrom(this, 80);
            } else if (e instanceof PathfinderMob m) {
                Vec3 to = e.position().add(away.scale(10.0D));
                m.getNavigation().moveTo(to.x, to.y, to.z, 1.4D);
            }
            if (this.distanceTo(e) < 3.0D + this.getBbWidth() * 0.5D) {
                e.push(away.x * 0.6D, 0.2D, away.z * 0.6D);           // shoved out of the way
                e.hurtMarked = true;
            }
            warned = true;
        }
        if (warned && !this.isActionLocked() && this.random.nextInt(3) == 0) {
            this.playAction(this.random.nextBoolean() ? IndominusAction.FRILL_DISPLAY : IndominusAction.SNARL);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.calfRing().tick();
        if (this.rallyCooldown > 0) this.rallyCooldown--;
        if (this.batheCooldown > 0) this.batheCooldown--;
        if (this.browseCooldown > 0) this.browseCooldown--;
        this.tickMusth();
        if (this.coatTicks > 0) {
            this.coatTicks--;
            // flakes of drying mud / a little dust falling off it
            if (this.tickCount % 30 == 0 && this.level() instanceof ServerLevel sl) {
                BlockState flake = this.dustCoat ? (this.getVariantId() == 1 ? Blocks.RED_SAND : Blocks.SAND).defaultBlockState()
                        : Blocks.MUD.defaultBlockState();
                sl.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, flake), this.getX(), this.getY() + this.getBbHeight() * 0.6D,
                        this.getZ(), 3, this.getBbWidth() * 0.4D, this.getBbHeight() * 0.2D, this.getBbWidth() * 0.4D, 0.0D);
            }
        }
        if (++this.bullyTick >= 20) {
            this.bullyTick = 0;
            this.bully();
        }
    }

    @Override
    public void die(DamageSource source) {
        this.setTask(TASK_NONE);
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.deinoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.deinoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.deinoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.deinoArmor();
    }

    // =========================================================================== breeding: a bull and a cow

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Deinotherium && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Deinotherium;
    }

    /** The embryo pod (a mammal: the lab's artificial womb; a breeding pair's calf comes the same way). */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int hide = mate instanceof Deinotherium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DEINOTHERIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, hide);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Deinotherium baby = ModEntities.DEINOTHERIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Deinotherium d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MusthTicks", this.musthTicks);
        tag.putInt("MusthCooldown", this.musthCooldown);
        tag.putInt("CoatTicks", this.coatTicks);
        tag.putBoolean("DustCoat", this.dustCoat);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.musthTicks = tag.getInt("MusthTicks");
        if (tag.contains("MusthCooldown")) this.musthCooldown = tag.getInt("MusthCooldown");
        this.coatTicks = tag.getInt("CoatTicks");
        this.dustCoat = tag.getBoolean("DustCoat");
        this.entityData.set(DATA_MUSTH, this.musthTicks > 0);
    }

    // =========================================================================== spawning

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkDeinotheriumSpawnRules(EntityType<Deinotherium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Deinotherium recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.DEINO_CALF.get() : ModSounds.DEINO_TRUMPET.get();
            case HEADBUTT, BITE, TAIL_WHIP -> ModSounds.DEINO_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.DEINO_CALF.get() : ModSounds.DEINO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.DEINO_STEP.get();
            case CHIRP -> ModSounds.DEINO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.DEINO_CALF.get()
                    : this.isInLove() || this.isInMusth() ? ModSounds.DEINO_MATE.get() : ModSounds.DEINO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.2F;
            case HISS, SNARL, FRILL_DISPLAY -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.DEINO_CALF.get();
        return this.isInLove() || this.isInMusth() && this.random.nextBoolean() ? ModSounds.DEINO_MATE.get() : ModSounds.DEINO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.DEINO_CALF.get() : ModSounds.DEINO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DEINO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.9F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.DEINO_STEP.get();
    }

    // =========================================================================== goals

    /** True if it may change blocks (mobGriefing). */
    boolean griefing() {
        return this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /**
     * Browsing the trees (between meals of the shared feeding, or hungry): it goes to a tree and either STRIPS ITS BARK
     * with the tusks - raking them down a log one to three blocks up, the log left a stripped log - or PULLS DOWN A
     * BRANCH it can't otherwise reach (leaves four to seven blocks up: hooked with the trunk and tusks and torn down -
     * the leaves fall, with what they drop). Either way it eats (and heals a little). Block changes need mobGriefing.
     */
    static final class BrowseTreeGoal extends Goal {
        private static final int STRIP_TICKS = 90, PULL_TICKS = 110;
        private final Deinotherium rex;
        @Nullable
        private BlockPos block;
        private byte task;
        private Vec3 stand = Vec3.ZERO;
        private int ticks;
        private int walk;

        BrowseTreeGoal(Deinotherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Deinotherium r = this.rex;
            if (r.isBaby() || r.browseCooldown > 0 || r.getTarget() != null || r.isFleeing() || r.isInWater()
                    || r.getBehaviourState() != IndominusState.IDLE || r.isActionLocked()) return false;
            boolean strip = IndominusConfig.deinoBarkStripping(), pull = IndominusConfig.deinoBranchPulling();
            if (!strip && !pull) return false;
            if (!r.isHungry() && r.getRandom().nextInt(500) != 0) return false;
            r.browseCooldown = 200 + r.getRandom().nextInt(200);
            return this.find(strip, pull);
        }

        /** The nearest log to strip or high branch to pull down, with somewhere to stand facing it. */
        private boolean find(boolean strip, boolean pull) {
            Level level = this.rex.level();
            BlockPos at = this.rex.blockPosition();
            float s = this.rex.sizeScale() / DEINO_MODEL_SCALE;
            double bestD = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-12, 0, -12), at.offset(12, 8, 12))) {
                int dy = p.getY() - at.getY();
                BlockState st = level.getBlockState(p);
                byte kind = TASK_NONE;
                if (strip && dy >= 1 && dy <= 3 && st.is(BlockTags.LOGS) && com.prehistoricreborn.util.Stripping.stripped(st) != null) kind = TASK_STRIP;
                else if (pull && dy >= Math.round(4 * s) && dy <= Math.round(7 * s) && st.is(BlockTags.LEAVES)) kind = TASK_PULL;
                if (kind == TASK_NONE) continue;
                double d = p.distSqr(at) + this.rex.getRandom().nextInt(6);
                if (d >= bestD) continue;
                // somewhere to stand: on the side nearer to it, a body's half-width plus a trunk's length away
                Vec3 c = Vec3.atBottomCenterOf(p);
                Vec3 from = new Vec3(this.rex.getX() - c.x, 0.0D, this.rex.getZ() - c.z);
                from = from.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : from.normalize();
                double off = this.rex.getBbWidth() * 0.5D + (kind == TASK_STRIP ? 1.6D : 2.2D) * s + 0.5D;
                Vec3 spot = new Vec3(c.x + from.x * off, at.getY(), c.z + from.z * off);
                if (!level.getBlockState(BlockPos.containing(spot)).getCollisionShape(level, BlockPos.containing(spot)).isEmpty()) continue;
                bestD = d;
                this.block = p.immutable();
                this.task = kind;
                this.stand = spot;
            }
            return this.block != null;
        }

        @Override
        public boolean canContinueToUse() {
            Deinotherium r = this.rex;
            return this.block != null && r.getTarget() == null && !r.isFleeing() && this.ticks < (this.task == TASK_STRIP ? STRIP_TICKS : PULL_TICKS)
                    && this.walk < 240 && r.getBehaviourState() != IndominusState.SLEEP && r.getBehaviourState() != IndominusState.SUBMIT;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.walk = 0;
            this.rex.getNavigation().moveTo(this.stand.x, this.stand.y, this.stand.z, SPEED_WALK);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            BlockPos p = this.block;
            if (p == null) return;
            Level level = this.rex.level();
            BlockState st = level.getBlockState(p);
            boolean still = this.task == TASK_STRIP ? st.is(BlockTags.LOGS) && com.prehistoricreborn.util.Stripping.stripped(st) != null : st.is(BlockTags.LEAVES);
            if (!still) {
                this.block = null;
                return;
            }
            Vec3 c = Vec3.atCenterOf(p);
            if (this.rex.getTask() == TASK_NONE) {
                // walking there
                this.walk++;
                if (this.rex.position().distanceToSqr(this.stand.x, this.rex.getY(), this.stand.z) > 1.5D * 1.5D) {
                    if (this.rex.getNavigation().isDone()) this.rex.getNavigation().moveTo(this.stand.x, this.stand.y, this.stand.z, SPEED_WALK);
                    return;
                }
                this.rex.getNavigation().stop();
                ModLog.info("{} {} at {}", ModLog.who(this.rex), this.task == TASK_STRIP ? "STRIPS BARK from the log" : "PULLS DOWN a branch", p.toShortString());
                this.rex.setTask(this.task);
            }
            this.ticks++;
            this.rex.claimState();
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(c.x, c.z, 6.0F);
            this.rex.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
            ServerLevel sl = level instanceof ServerLevel l ? l : null;
            if (sl == null) return;
            if (this.task == TASK_STRIP) {
                if (this.ticks % 15 == 7) {                   // each rake of the tusks down the trunk: bark flies
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y - 0.2D, c.z, 8, 0.3D, 0.4D, 0.3D, 0.05D);
                    sl.playSound(null, p, SoundEvents.AXE_STRIP, this.rex.getSoundSource(), 0.9F, 0.7F + this.rex.getRandom().nextFloat() * 0.2F);
                }
                if (this.ticks == STRIP_TICKS - 5) {
                    BlockState stripped = com.prehistoricreborn.util.Stripping.stripped(st);
                    if (stripped != null && this.rex.griefing()) sl.setBlock(p, stripped, 3);
                    this.eat(1.5F);
                }
            } else {
                if (this.ticks % 22 == 11) {                  // hooked and hauled: leaves shower down
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y, c.z, 12, 0.5D, 0.4D, 0.5D, 0.05D);
                    sl.playSound(null, p, SoundEvents.AZALEA_LEAVES_BREAK, this.rex.getSoundSource(), 1.0F, 0.8F);
                }
                if (this.ticks == 70) {
                    if (this.rex.griefing()) {
                        sl.destroyBlock(p, true, this.rex);   // the branch torn down: the leaves fall, with what they drop
                        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 0, 1))) {
                            if (this.rex.getRandom().nextInt(3) == 0 && sl.getBlockState(q).is(BlockTags.LEAVES)) sl.destroyBlock(q, true, this.rex);
                        }
                    }
                    this.eat(2.5F);
                }
            }
        }

        private void eat(float heal) {
            this.rex.onAte();
            this.rex.heal(heal);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.CHEW);
        }

        @Override
        public void stop() {
            this.rex.setTask(TASK_NONE);
            this.rex.getNavigation().stop();
            this.block = null;
            this.rex.browseCooldown = 300 + this.rex.getRandom().nextInt(600);
        }
    }

    /**
     * The bath: in the heat of the day (a warm biome, or any sunny day now and then) it goes to MUD, or shallow water at
     * the edge of a pond, and wallows - throwing mud over its back with its trunk - or, with no mud about, to dry sand or
     * dust and gives itself a DUST BATH. Afterwards it wears the coat (fire and heat burn it less) for a few minutes.
     */
    static final class BatheGoal extends Goal {
        private static final int BATHE_TICKS = 120;
        private final Deinotherium rex;
        @Nullable
        private BlockPos spot;
        private boolean dust;
        private int ticks;
        private int walk;

        BatheGoal(Deinotherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Deinotherium r = this.rex;
            if (!IndominusConfig.deinoBathing() || r.batheCooldown > 0 || r.isCoated() || r.getTarget() != null || r.isFleeing()
                    || r.getBehaviourState() != IndominusState.IDLE || r.isActionLocked() || r.getRandom().nextInt(200) != 0) return false;
            float temp = r.level().getBiome(r.blockPosition()).value().getBaseTemperature();
            boolean hot = temp >= 0.95F || r.level().isDay() && temp >= 0.6F && r.getRandom().nextInt(3) == 0;
            if (!hot) return false;
            r.batheCooldown = 1200 + r.getRandom().nextInt(1200);
            return this.find();
        }

        private boolean find() {
            Level level = this.rex.level();
            BlockPos at = this.rex.blockPosition();
            BlockPos mud = null, dirt = null;
            double bm = Double.MAX_VALUE, bd = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-14, -3, -14), at.offset(14, 2, 14))) {
                BlockState st = level.getBlockState(p);
                boolean open = level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
                if (!open) continue;
                double d = p.distSqr(at);
                // mud, or the shallow edge of water (a water block over ground, with ground next to it)
                boolean wet = st.is(Blocks.MUD) || st.getFluidState().isSource() && st.is(Blocks.WATER)
                        && !level.getBlockState(p.below()).getFluidState().isSource();
                if (wet && d < bm) {
                    bm = d;
                    mud = p.immutable();
                }
                boolean dry = st.is(Blocks.SAND) || st.is(Blocks.RED_SAND) || st.is(Blocks.COARSE_DIRT) || st.is(Blocks.DIRT)
                        || st.is(Blocks.ROOTED_DIRT) || st.is(Blocks.PODZOL) || st.is(Blocks.SUSPICIOUS_SAND);
                if (dry && d < bd) {
                    bd = d;
                    dirt = p.immutable();
                }
            }
            this.spot = mud != null ? mud : dirt;
            this.dust = mud == null;
            return this.spot != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && this.rex.getTarget() == null && !this.rex.isFleeing() && this.ticks < BATHE_TICKS && this.walk < 260
                    && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.walk = 0;
            BlockPos p = this.spot;
            if (p != null) this.rex.getNavigation().moveTo(p.getX() + 0.5D, p.getY() + 1.0D, p.getZ() + 0.5D, SPEED_WALK);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            BlockPos p = this.spot;
            if (p == null) return;
            if (this.rex.getTask() != TASK_BATHE) {
                this.walk++;
                if (this.rex.position().distanceToSqr(p.getX() + 0.5D, this.rex.getY(), p.getZ() + 0.5D) > Math.pow(1.0D + this.rex.getBbWidth() * 0.5D, 2)) {
                    if (this.rex.getNavigation().isDone()) this.rex.getNavigation().moveTo(p.getX() + 0.5D, p.getY() + 1.0D, p.getZ() + 0.5D, SPEED_WALK);
                    return;
                }
                this.rex.getNavigation().stop();
                ModLog.info("{} takes a {} at {}", ModLog.who(this.rex), this.dust ? "DUST BATH" : "MUD BATH", p.toShortString());
                this.rex.setTask(TASK_BATHE);
            }
            this.ticks++;
            this.rex.claimState();
            this.rex.getNavigation().stop();
            if (!(this.rex.level() instanceof ServerLevel sl)) return;
            BlockState st = sl.getBlockState(p);
            BlockState shown = st.is(Blocks.WATER) ? Blocks.MUD.defaultBlockState() : st;
            if (this.ticks % 20 == 10) {                      // each throw: up over the head and onto the back
                double h = this.rex.getBbHeight();
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, shown), this.rex.getX(), this.rex.getY() + h * 1.05D, this.rex.getZ(),
                        24, this.rex.getBbWidth() * 0.35D, 0.3D, this.rex.getBbWidth() * 0.35D, 0.12D);
                if (this.dust) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, shown), this.rex.getX(), this.rex.getY() + h, this.rex.getZ(),
                            16, this.rex.getBbWidth() * 0.5D, 0.4D, this.rex.getBbWidth() * 0.5D, 0.0D);
                } else if (st.is(Blocks.WATER)) {
                    sl.sendParticles(ParticleTypes.SPLASH, this.rex.getX(), this.rex.getY() + h, this.rex.getZ(), 20, 0.8D, 0.3D, 0.8D, 0.1D);
                }
                sl.playSound(null, this.rex.blockPosition(), this.dust ? SoundEvents.SAND_STEP : SoundEvents.MUD_STEP, this.rex.getSoundSource(), 1.2F, 0.6F);
            }
            if (this.ticks == BATHE_TICKS / 2 && !this.rex.isActionLocked()) this.rex.playAction(IndominusAction.SHAKE);
        }

        @Override
        public void stop() {
            if (this.ticks >= BATHE_TICKS - 1) {
                this.rex.coat(this.dust);
                ModLog.info("{} is coated in {}", ModLog.who(this.rex), this.dust ? "dust" : "mud");
            }
            this.rex.setTask(TASK_NONE);
            this.spot = null;
        }
    }
}
