package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Leptictidium - a little insect-eating MAMMAL of the Middle Eocene rainforest (about 47 million years ago), known from
 * the Messel pit near Darmstadt, Germany, where whole skeletons were found with their fur outlines and their last meals
 * still in their stomachs (insects, lizards, small mammals - and leaves and sand). 60-90 cm long, more than half of it a
 * very long, thin tail (42-43 vertebrae: more than almost any mammal), a kilogram or two; a long, narrow skull ending in
 * a long, mobile snout like a sengi's (elephant shrew's), big ears, short arms with small, almost human five-fingered
 * hands - and long, powerful hind legs: it moved on two legs, hopping like a little kangaroo or bounding like a sengi
 * (the Messel debate). No living relative. Walking with Beasts ("New Dawn") followed a mother and her young: always
 * nervous, always hungry ("it must eat constantly"), quick as a whip, prey for the Gastornis and Ambulocetus; one of the
 * few that lived through the volcanic gas. Built on the shared small-pet code ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>The hop</b>: running, it bounds on its two long hind legs with its tail out behind as a counterweight (the
 *       renderer's LeptictidiumPoser: both legs together, the body flying between the touch-downs); slow, it potters on
 *       all fours with its nose to the ground, its little hands touching down.</li>
 *   <li><b>Skittish prey for everything bigger</b>: something bigger coming near - a hunting dinosaur, a monster, a fox,
 *       a cat, a wolf, a player walking up - and it <i>freezes</i>, rears up on its hind legs with its ears up and its
 *       snout twitching (the nervous alert posture) and watches; closer, or coming for it, and it <i>bolts</i>: an alarm
 *       squeak, a drum of its hind feet (as sengis do), then zig-zag hops - and the others near it run too. A blow aimed
 *       at an alert or fleeing one may miss as it hops aside. Sneak, or hold out a spider eye, and it lets you close.</li>
 *   <li><b>Always hungry</b> (a high metabolism): whenever it is even a little peckish it snuffles through the leaf
 *       litter with its long snout - grass, dirt, podzol, moss, leaves, mud - and turns up beetles and grubs; it hunts
 *       silverfish, endermites and tadpoles (its nip kills them fast: x4) and snaps up dropped spider eyes and seeds.</li>
 *   <li><b>Never a danger to players</b>: it never hunts them; cornered, it nips.</li>
 *   <li><b>As a pet</b> (tame it with spider eyes, about 1 in 3; raw rabbit, chicken or fish, then berries, less often):
 *       the <b>Snuffler</b> - its twitching nose finds what you can't see. Near you it sniffs out <i>hidden dangers</i>:
 *       silverfish in infested stone, a tripwire or a block of TNT, a sculk sensor or shrieker, a monster spawner behind
 *       a wall - it squeaks, stands up and points its snout at it, the spot sparkles for a few seconds and you are told
 *       what it smelled, which way and how far. And <b>pest control</b>: it hunts the silverfish and endermites near you.
 *       (No other pet here warns of blocks: the others watch for monsters, dig, fetch or forage.) It never warns of, runs
 *       from or bites its owner (PetTrust), and it greets you with a happy chirp.</li>
 * </ul>
 * Four colour schemes: New Dawn (the Walking with Beasts coat: warm brown, a pale belly, pale lines along the flanks),
 * Messel (a russet sengi's grizzled coat), Checkered (the checkered sengi's chequered back and dark rump) and Agouti
 * (grizzled grey-brown, a white eye-ring, a dark tail tip); a hatchling takes a parent's.
 */
public class Leptictidium extends SmallPetDinosaur {

    /** Renderer scale: ~0.8 blocks from the nose to the tail tip, the hips ~0.14 blocks up - a real Leptictidium. */
    public static final float MODEL_SCALE = 0.048F;
    /** The colour schemes, by variant id (textures/entity/leptictidium/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"new_dawn", "messel", "checkered", "agouti"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/leptictidium/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/leptictidium/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: bugs (spider eyes) are its favourite - they tame it best (1 in 3), and a tamed pair fed them
     * breeds; small prey (raw rabbit, chicken, fish: its Messel stomachs held lizards and little mammals) less often;
     * fruit rarely; seeds it nibbles, but they won't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 2.0F, Items.SPIDER_EYE)
            .food(0.15F, 2.0F, Items.RABBIT, Items.CHICKEN, Items.COD, Items.SALMON)
            .food(0.07F, 1.5F, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.APPLE, Items.MELON_SLICE)
            .treat(1.0F, Items.WHEAT_SEEDS, Items.PUMPKIN_SEEDS, Items.MELON_SEEDS, Items.BEETROOT_SEEDS, Items.FERMENTED_SPIDER_EYE)
            .build();

    /** How far the alarm carries to the others (they bolt too). */
    public static final double ALARM_RANGE = 16.0D;
    /** A blow aimed at an alert or fleeing one misses this often (it hops aside). */
    private static final float DODGE_CHANCE = 0.35F;
    /** Synced pet flags: reared up on its hind legs (alert / pointing), nose down in the litter, drumming its feet. */
    private static final int FLAG_UPRIGHT = FLAG_SPECIES_1;
    private static final int FLAG_SNUFFLE = FLAG_SPECIES_2;
    private static final int FLAG_DRUM = FLAG_SPECIES_3;

    // ---- the wary prey
    @Nullable
    private LivingEntity watching;
    private int watchTicks;
    private int uprightTicks;
    private int drumTicks;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int dodgeCooldown;
    // ---- foraging
    private int snuffleTicks;
    private int forageCooldown = 100;
    private int snapChew;
    // ---- the Snuffler (tamed)
    private int sniffCooldown = 60;
    /** What it has already pointed out (position -> game time): each spot only once every few minutes. */
    private final Map<BlockPos, Long> reported = new HashMap<>();
    @Nullable
    private BlockPos markAt;
    private int markTicks;
    /** Playing CHIRP / ALERT_SNAP as a call (soundFor picks the happy chirp / the alarm). */
    private boolean calling;
    private boolean alarm;
    // ---- client: the poser's blends (eased toward the synced flags)
    private float upright, uprightO, snuffle, snuffleO, drum, drumO;
    /** Client: its own hop cycle (one per hop, counted off over the ground it covers) and its smoothed ground speed. */
    private float hopPhase, hopPhaseO, groundSpeed, groundSpeedO;

    public Leptictidium(EntityType<? extends Leptictidium> type, Level level) {
        super(type, level);
        this.xpReward = 1;
        // the head on its short neck, the long thin tail (adult offsets in blocks at the Indominus' scale: units / 16 * 1.2)
        this.placePart("head", 7.4F, 3.3F);
        this.placePart("neck", 5.0F, 3.4F);
        this.placePart("tail_base", -2.6F, 3.0F);
        this.placePart("tail_mid", -6.5F, 2.4F);
        this.placePart("tail_tip", -11.5F, 1.6F);
    }

    public static AttributeSupplier.Builder createLeptictidiumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);   // prey, not an ambusher
        this.addPetGoals();                                             // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 8.0D, 1));  // a wild one snaps up dropped spider eyes and seeds
        this.goalSelector.addGoal(9, new PetPackGoal(this, 10.0D));     // a mother and her young / a loose family keep together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Leptictidium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isTame() ? name + " (tamed)" : name;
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

    /** Tiny and quick: it turns on the spot. */
    @Override
    public float turnAgility() {
        return 2.5F;
    }

    @Override
    public double followStartDistance() {
        return 6.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.0D;
    }

    /** Prey for every hunter bigger than itself (and none of its own kind, no plant-eater, no hatchling hunts it). */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Leptictidium || this.isBaby() && this.isTame()) return false;
        return predator.getBbWidth() * predator.getBbHeight() > this.getBbWidth() * this.getBbHeight();
    }

    // ---- the poser's states (synced)

    public boolean isUpright() {
        return this.petFlag(FLAG_UPRIGHT);
    }

    public boolean isSnuffling() {
        return this.petFlag(FLAG_SNUFFLE);
    }

    public boolean isDrumming() {
        return this.petFlag(FLAG_DRUM);
    }

    /** Client: 0..1, reared up on its hind legs. */
    public float uprightBlend(float pt) {
        return Mth.lerp(pt, this.uprightO, this.upright);
    }

    /** Client: 0..1, nose down in the leaf litter. */
    public float snuffleBlend(float pt) {
        return Mth.lerp(pt, this.snuffleO, this.snuffle);
    }

    /** Client: its hop cycle (one per hop). */
    public float hopPhase(float pt) {
        return Mth.lerp(pt, this.hopPhaseO, this.hopPhase);
    }

    /** Client: its ground speed, blocks per tick (smoothed; a pup's in its own size). */
    public float groundSpeed(float pt) {
        return Mth.lerp(pt, this.groundSpeedO, this.groundSpeed);
    }

    /** Client: 0..1, drumming its hind feet. */
    public float drumBlend(float pt) {
        return Mth.lerp(pt, this.drumO, this.drum);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.uprightO = this.upright;
            this.snuffleO = this.snuffle;
            this.drumO = this.drum;
            this.upright = approach(this.upright, this.isUpright() && !this.isSleeping() ? 1.0F : 0.0F);
            this.snuffle = approach(this.snuffle, this.isSnuffling() ? 1.0F : 0.0F);
            this.drum = approach(this.drum, this.isDrumming() ? 1.0F : 0.0F);
            // the hop: counted off over the ground it covers (com.prehistoricreborn.entity.anim.LeptictidiumHop)
            double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
            float d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d > 2.0F) d = 0.0F;                                            // (a teleport)
            float scale = this.isBaby() ? BABY_SCALE : 1.0F;                   // (a pup's hops are its size)
            this.groundSpeedO = this.groundSpeed;
            this.groundSpeed += (d / scale - this.groundSpeed) * com.prehistoricreborn.entity.anim.LeptictidiumHop.EASE;
            this.hopPhaseO = this.hopPhase;
            this.hopPhase += d / scale / com.prehistoricreborn.entity.anim.LeptictidiumHop.length(this.groundSpeed);
            if (this.hopPhase > 1000.0F) {
                this.hopPhase -= 1000.0F;
                this.hopPhaseO -= 1000.0F;
            }
            if (this.isSnuffling() && this.random.nextInt(4) == 0) this.litterPuff();
        }
    }

    private static float approach(float v, float to) {
        return v + Mth.clamp(to - v, -0.12F, 0.12F);
    }

    /** A puff of whatever it noses through (client). */
    private void litterPuff() {
        BlockState under = this.level().getBlockState(this.getOnPos());
        if (under.isAir()) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double nx = this.getX() - Mth.sin(yaw) * 0.3D, nz = this.getZ() + Mth.cos(yaw) * 0.3D;
        this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under), nx + (this.random.nextDouble() - 0.5D) * 0.2D,
                this.getY() + 0.05D, nz + (this.random.nextDouble() - 0.5D) * 0.2D, 0.0D, 0.08D, 0.0D);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.leptiTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    /** Tamed: the happy chirp. */
    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.LEPTI_CHIRP.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.watching = null;
        this.watchTicks = 0;
        this.uprightTicks = 0;
        this.setPetFlag(FLAG_UPRIGHT, false);
        this.setPetFlag(FLAG_DRUM, false);
    }

    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (wasWild && !this.isTame()) this.peerAt(player, 60);
    }

    /** Tamed: nothing to fetch (it eats what it finds). */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    /** Wild and peckish: a spider eye or seeds lying about (it eats them where it picks them up). */
    @Override
    public boolean wildTakes(ItemEntity item) {
        if (!this.wantsFood() || this.getFleeFrom() != null) return false;
        ItemStack s = item.getItem();
        return s.is(Items.SPIDER_EYE) || s.is(Items.WHEAT_SEEDS) || s.is(Items.PUMPKIN_SEEDS) || s.is(Items.MELON_SEEDS)
                || s.is(Items.BEETROOT_SEEDS) || s.is(Items.SWEET_BERRIES);
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame()) this.eatHeld();
    }

    // =========================================================================== prey it takes

    /** Small things, whole: silverfish, endermites, tadpoles. */
    public static boolean isMorsel(LivingEntity e) {
        return e instanceof Silverfish || e instanceof Endermite || e instanceof Tadpole;
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !(this.wantsFood() || this.needsHealing())) return false;
        return isMorsel(entity);
    }

    /** Pest control (tamed): the silverfish and endermites near its owner, hungry or not. */
    @Override
    protected boolean extraHuntable(LivingEntity e) {
        if (this.isTame() && IndominusConfig.leptiPestControl() && (e instanceof Silverfish || e instanceof Endermite)) {
            LivingEntity owner = this.getOwner();
            return owner != null && owner.distanceToSqr(e) < 16.0D * 16.0D;
        }
        return this.isPrey(e);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE || action == IndominusAction.POUNCE) {
            if (target == null || !target.isAlive()) return;
            boolean reach = action == IndominusAction.BITE ? this.canBite(target) : this.distanceTo(target) < 0.8D + target.getBbWidth();
            if (!reach) return;
            this.hurtOne(target, isMorsel(target) ? 4.0F : 1.0F, 0.02F);   // an insect-eater's quick nip: bugs die fast
            if (!target.isAlive() && isMorsel(target)) this.snapChew = 6;   // swallowed whole
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A little hop onto a bug. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || !this.onGround() || this.isBaby() || !isMorsel(target) || dist < 0.6D || dist > 2.5D || this.random.nextInt(3) != 0) {
            return false;
        }
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        double h = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        this.setDeltaMovement(dx / h * 0.28D, 0.28D, dz / h * 0.28D);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        return true;
    }

    // =========================================================================== the wary prey: freeze, rear up, bolt

    /** Something bigger it is afraid of (never its owner's side; its owner never is). */
    public boolean isThreat(LivingEntity e) {
        if (e == this || !e.isAlive() || this.isFriend(e) || this.trusts(e) || isMorsel(e)) return false;
        if (e instanceof Leptictidium) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof IndominusRex r) {
            if (r.isBaby() || r.isHerbivore() && !(r.getBbWidth() * r.getBbHeight() > 2.0F)) return false;   // small plant-eaters
            return r.getBbWidth() * r.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.5F;
        }
        if (e instanceof Wolf w) return !w.isTame() || !this.isTame();
        if (e instanceof TamableAnimal t && t.isTame()) return false;                 // someone's cat
        return e instanceof Enemy || e instanceof Fox || e instanceof Ocelot || e instanceof PolarBear
                || e instanceof net.minecraft.world.entity.animal.Cat;
    }

    /** Is {@code e} coming for it (hunting it, or closing in fast)? */
    private boolean comingFor(LivingEntity e) {
        if (e instanceof Mob m && m.getTarget() == this) return true;
        Vec3 v = e.getDeltaMovement();
        Vec3 to = this.position().subtract(e.position());
        return v.horizontalDistanceSqr() > 0.01D && v.x * to.x + v.z * to.z > 0.0D;
    }

    /** Twice a second (wild adults): what's about? Rear up and watch, or bolt. */
    private void tickWary() {
        if (this.uprightTicks > 0 && --this.uprightTicks == 0 && this.markAt == null) this.setPetFlag(FLAG_UPRIGHT, false);
        if (this.drumTicks > 0 && --this.drumTicks == 0) this.setPetFlag(FLAG_DRUM, false);
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.isTame() || this.isBaby() || !IndominusConfig.leptiSkittish() || this.isSleeping()
                || (this.tickCount + this.getId()) % 10 != 0) return;
        if (this.getFleeFrom() != null) {
            this.watching = null;
            return;
        }
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14.0D, 5.0D, 14.0D), this::isThreat)) {
            double d = this.distanceToSqr(e);
            if (d < bestD && this.clearSight(e)) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) {
            if (this.watching != null && --this.watchTicks <= 0) this.watching = null;
            return;
        }
        double d = Math.sqrt(bestD);
        if (best instanceof Player p) {
            // sneaking up, or holding out a spider eye (and not running): it lets you close
            boolean lure = !p.isSprinting() && (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem()));
            double bolt = p.isCrouching() ? 2.0D : lure ? 0.0D : p.isSprinting() ? 9.0D : 5.5D;
            if (d < bolt) {
                this.bolt(p);
            } else if (lure && d < 8.0D) {
                if (!this.isPeering()) this.peerAt(p, 60 + this.random.nextInt(40));
            } else if (d < (p.isCrouching() ? 4.0D : 11.0D)) {
                this.watch(p);
            }
            return;
        }
        boolean hunting = this.comingFor(best);
        if (d < 6.0D || hunting && d < 11.0D || this.watching == best && this.watchTicks <= 0 && d < 9.0D) {
            this.bolt(best);
        } else {
            this.watch(best);
        }
    }

    /** The freeze: it stops, rears up on its hind legs, ears up, snout twitching, and stares at {@code e}. */
    private void watch(LivingEntity e) {
        if (this.watching != e) {
            this.watching = e;
            this.watchTicks = 3 + this.random.nextInt(4);           // (half-seconds) before it decides to go
            ModLog.debug("{} freezes and rears up at {}", ModLog.who(this), ModLog.who(e));
        } else if (this.watchTicks > 0) {
            this.watchTicks--;
        }
        if (this.getTarget() == null && (this.getBehaviourState() == IndominusState.IDLE || this.getBehaviourState() == IndominusState.ALERT)) {
            this.getNavigation().stop();
            this.setPetFlag(FLAG_UPRIGHT, true);
            this.uprightTicks = 30;
            this.stopSnuffling();
            this.getLookControl().setLookAt(e, 30.0F, 30.0F);
        }
    }

    /** It bolts: the alarm squeak, a drum of the hind feet, zig-zag hops away - and the others near it run too. */
    public void bolt(LivingEntity from) {
        this.watching = null;
        this.setPetFlag(FLAG_UPRIGHT, false);
        this.uprightTicks = 0;
        this.stopSnuffling();
        if (this.getTarget() != null) this.setTarget(null);
        if (this.alarmCooldown <= 0) {
            this.alarmCooldown = 100;
            this.call(true);
            this.setPetFlag(FLAG_DRUM, true);
            this.drumTicks = 8;
            this.playSound(SoundEvents.RABBIT_JUMP, 0.5F, 1.4F);
            int n = 0;
            for (Leptictidium o : this.level().getEntitiesOfClass(Leptictidium.class, this.getBoundingBox().inflate(ALARM_RANGE),
                    o -> o != this && o.isAlive() && !o.isTame() && this.isPackmate(o))) {
                o.alarmCooldown = Math.max(o.alarmCooldown, 80);
                if (o.isSleeping()) o.wakeUp();
                o.flee(from, 100);
                n++;
            }
            ModLog.debug("{} squeaks the alarm at {} and bolts - {} more run", ModLog.who(this), ModLog.who(from), n);
        }
        this.flee(from, 100);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        super.fleeFrom(predator, ticks);
        if (!this.isTame() && !this.isBaby() && this.alarmCooldown <= 0) this.bolt(predator);
    }

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (this.isTame() && !isBigPredator(attacker)) return;              // a pet nips back (it was provoked)
        if (!this.isTame() && isMorsel(attacker)) return;                    // a silverfish? it eats those
        if (!this.isTame() && this.getHealth() > this.getMaxHealth() * 0.5F && this.random.nextInt(3) == 0
                && attacker.getBbWidth() < 1.0F) {
            return;                                                         // cornered: it nips back
        }
        this.setTarget(null);
        if (!this.isTame()) this.bolt(attacker);
        else this.flee(attacker, 100);
    }

    // =========================================================================== the dodge

    /** Is it on its toes (alert, upright, fleeing or fighting) - ready to hop aside from a blow? */
    private boolean onItsToes() {
        return this.getFleeFrom() != null || this.isFleeing() || this.isRetreating() || this.isSoundFleeing() || this.isUpright()
                || this.getTarget() != null || this.getBehaviourState() == IndominusState.ALERT;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && IndominusConfig.leptiDodge() && this.dodgeCooldown <= 0 && !this.isBaby()
                && !this.isSleeping() && !this.isSitting() && this.onGround() && !this.isInWater()
                && source.getDirectEntity() instanceof LivingEntity attacker && source.getEntity() == attacker
                && !this.isOwnedBy(attacker) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.onItsToes()
                && this.random.nextFloat() < DODGE_CHANCE) {
            this.dodgeCooldown = 50;
            Vec3 away = this.position().subtract(attacker.position());
            away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
            Vec3 side = new Vec3(-away.z, 0.0D, away.x).scale(this.random.nextBoolean() ? 1.0D : -1.0D);
            Vec3 nv = side.scale(0.45D).add(away.scale(0.3D));
            this.setDeltaMovement(nv.x, 0.34D, nv.z);
            this.hasImpulse = true;
            this.playSound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.5F, 1.5F);
            if (!this.isTame()) this.flee(attacker, 100);
            ModLog.debug("{} hops aside - {}'s blow misses", ModLog.who(this), ModLog.who(attacker));
            return false;
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== always hungry: snuffling in the litter

    /** Leaf litter, soil, moss: where the beetles and grubs are. */
    public boolean onLitter() {
        BlockState under = this.level().getBlockState(this.getOnPos());
        BlockState at = this.level().getBlockState(this.blockPosition());
        return under.is(BlockTags.DIRT) || under.is(Blocks.MUD) || under.is(BlockTags.LEAVES) || under.is(Blocks.MOSS_BLOCK)
                || at.is(Blocks.MOSS_CARPET) || at.is(BlockTags.REPLACEABLE_BY_TREES);
    }

    private void stopSnuffling() {
        if (this.snuffleTicks > 0) {
            this.snuffleTicks = 0;
            this.setPetFlag(FLAG_SNUFFLE, false);
        }
    }

    /** Peckish and idle (a high metabolism: a minute after its last meal): it noses through the litter for a while. */
    private void tickForage() {
        if (this.forageCooldown > 0) this.forageCooldown--;
        if (this.snapChew > 0 && --this.snapChew == 0) {
            this.playAction(IndominusAction.CHEW);
            this.onAte();
        }
        if (this.snuffleTicks > 0) {
            boolean busy = this.getTarget() != null || this.getFleeFrom() != null || this.isUpright() || this.isSleeping()
                    || this.isSitting() || !this.onGround() || this.isFollowing() && this.getOwner() != null
                    && this.distanceToSqr(this.getOwner()) > this.followStartDistance() * this.followStartDistance();
            if (busy) {
                this.stopSnuffling();
                return;
            }
            this.getNavigation().stop();
            if (this.snuffleTicks % 12 == 0) {
                BlockState under = this.level().getBlockState(this.getOnPos());
                this.playSound(under.getSoundType().getHitSound(), 0.25F, 1.5F);
                if (this.random.nextInt(3) == 0) this.playSound(ModSounds.LEPTI_SNIFF.get(), 0.4F, this.getVoicePitch());
            }
            if (--this.snuffleTicks == 0) {
                this.setPetFlag(FLAG_SNUFFLE, false);
                if (this.random.nextInt(3) != 0) {                         // a beetle, a grub, an earthworm
                    this.playAction(IndominusAction.CHEW);
                    this.onAte();
                    ModLog.debug("{} snuffles up a grub", ModLog.who(this));
                }
            }
            return;
        }
        if (!IndominusConfig.leptiForaging() || this.forageCooldown > 0 || !this.wantsFood() || this.getTarget() != null
                || this.getFleeFrom() != null || this.isActionLocked() || this.isSitting() || this.isUpright()
                || this.getBehaviourState() != IndominusState.IDLE || !this.onGround() || this.isInWater() || !this.onLitter()
                || this.random.nextInt(4) != 0) return;
        this.forageCooldown = 60 + this.random.nextInt(120);
        this.snuffleTicks = 40 + this.random.nextInt(50);
        this.setPetFlag(FLAG_SNUFFLE, true);
        this.getNavigation().stop();
    }

    // =========================================================================== the Snuffler (tamed)

    /** What it smells (null: nothing it points out): a translation key suffix for the message. */
    @Nullable
    static String hiddenDanger(BlockState st) {
        if (st.getBlock() instanceof InfestedBlock) return "infested";
        if (st.is(Blocks.TRIPWIRE) || st.is(Blocks.TRIPWIRE_HOOK)) return "tripwire";
        if (st.is(Blocks.TNT)) return "tnt";
        if (st.is(Blocks.SCULK_SHRIEKER)) return "shrieker";
        if (st.is(Blocks.SCULK_SENSOR) || st.is(Blocks.CALIBRATED_SCULK_SENSOR)) return "sensor";
        if (st.is(Blocks.SPAWNER)) return "spawner";
        return null;
    }

    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.sniffCooldown > 0) this.sniffCooldown--;
        this.tickMark();
        if (!(owner instanceof Player p) || this.sniffCooldown > 0 || !IndominusConfig.leptiSnuffler() || this.isSleeping()
                || this.getTarget() != null || this.getFleeFrom() != null) return;
        if (this.isSitting() && this.distanceToSqr(owner) > 8.0D * 8.0D) return;
        this.sniffCooldown = 40;
        long now = this.level().getGameTime();
        for (Iterator<Map.Entry<BlockPos, Long>> it = this.reported.entrySet().iterator(); it.hasNext(); ) {
            if (now - it.next().getValue() > 6000L) it.remove();        // five minutes: it may point it out again
        }
        int r = IndominusConfig.leptiSnuffleRange();
        int ry = Math.max(2, r / 2);
        BlockPos c = owner.blockPosition();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        BlockPos found = null;
        String kind = null;
        double best = Double.MAX_VALUE;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -ry; dy <= ry; dy++) {
                    m.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    String k = hiddenDanger(this.level().getBlockState(m));
                    if (k == null || this.reported.containsKey(m)) continue;
                    double d = c.distSqr(m);
                    if (d < best) {
                        best = d;
                        found = m.immutable();
                        kind = k;
                    }
                }
            }
        }
        if (found == null) return;
        this.reported.put(found, now);
        // (the rest of a tripwire / a row of TNT: one report covers it)
        for (BlockPos q : BlockPos.betweenClosed(found.offset(-3, -1, -3), found.offset(3, 1, 3))) {
            if (kind.equals(hiddenDanger(this.level().getBlockState(q)))) this.reported.put(q.immutable(), now);
        }
        this.sniffCooldown = 120;
        this.markAt = found;
        this.markTicks = 120;
        Vec3 at = Vec3.atCenterOf(found);
        if (!this.isActionLocked()) this.turnBodyToward(at.x, at.z, 90.0F);
        this.getLookControl().setLookAt(at.x, at.y, at.z);
        this.setPetFlag(FLAG_UPRIGHT, true);                            // up on its hind legs, snout pointing at it
        this.uprightTicks = 40;
        this.stopSnuffling();
        this.playSound(ModSounds.LEPTI_SNIFF.get(), 0.9F, this.getVoicePitch());
        this.call(true);
        int blocks = Mth.floor(Math.sqrt(owner.distanceToSqr(at)));
        p.displayClientMessage(Component.translatable("message.prehistoricreborn.leptictidium.sniffed", this.getDisplayName(),
                Component.translatable("message.prehistoricreborn.leptictidium.danger." + kind),
                Component.translatable("message.prehistoricreborn.leptictidium.dir." + compass(owner.position(), at)), blocks), true);
        ModLog.info("{} sniffs out {} at {} for {}", ModLog.who(this), kind, found, owner.getName().getString());
    }

    /** The spot it pointed out sparkles for a few seconds (seen by everyone). */
    private void tickMark() {
        if (this.markAt == null) return;
        if (--this.markTicks <= 0) {
            this.markAt = null;
            if (this.isTame()) this.setPetFlag(FLAG_UPRIGHT, false);
            return;
        }
        if (this.markTicks > 80) {                                       // pointing for two seconds
            Vec3 at = Vec3.atCenterOf(this.markAt);
            this.getLookControl().setLookAt(at.x, at.y, at.z);
        } else if (this.markTicks == 80 && this.isTame()) {
            this.setPetFlag(FLAG_UPRIGHT, false);
        }
        if (this.markTicks % 8 == 0 && this.level() instanceof ServerLevel sl) {
            Vec3 at = Vec3.atCenterOf(this.markAt);
            sl.sendParticles(ParticleTypes.GLOW, at.x, at.y, at.z, 6, 0.45D, 0.45D, 0.45D, 0.0D);
            sl.sendParticles(ParticleTypes.WAX_OFF, at.x, at.y + 0.6D, at.z, 2, 0.3D, 0.1D, 0.3D, 0.0D);
        }
    }

    /** The eight compass points, from {@code from} to {@code to} (north = -z). */
    static String compass(Vec3 from, Vec3 to) {
        double deg = Math.toDegrees(Math.atan2(to.x - from.x, -(to.z - from.z)));      // 0 = north, 90 = east
        int i = Math.floorMod((int) Math.round(deg / 45.0D), 8);
        return new String[] {"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"}[i];
    }

    // =========================================================================== calls

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    /** No roar: a squeak. */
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

    /** A call: the happy chirp (to its owner, its family), or the alarm squeak. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 30 + this.random.nextInt(30);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.LEPTI_ALARM.get() : ModSounds.LEPTI_CHIRP.get(), 1.1F, this.getVoicePitch());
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
        if (this.dodgeCooldown > 0) this.dodgeCooldown--;
        this.tickWary();
        this.tickForage();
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
        return IndominusConfig.leptiNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.leptiMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.leptiAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.leptiArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Leptictidium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LEPTICTIDIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Leptictidium baby = ModEntities.LEPTICTIDIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Leptictidium l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkLeptictidiumSpawnRules(EntityType<Leptictidium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/leptictidium)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.LEPTI_CHIRP.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.LEPTI_ALARM.get() : null;
            case CHIRP -> this.calling || this.isTame() ? ModSounds.LEPTI_CHIRP.get() : this.isBaby() ? ModSounds.LEPTI_PUP.get() : ModSounds.LEPTI_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.LEPTI_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.LEPTI_THREAT.get();
            case SNIFF -> ModSounds.LEPTI_SNIFF.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.LEPTI_PUP.get() : ModSounds.LEPTI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.0F;
            case CHIRP, ALERT_SNAP -> this.calling ? 1.1F : 0.6F;
            case HISS, SNARL, STARTLE -> 0.8F;
            case SNIFF -> 0.5F;
            default -> super.volumeFor(action) * 0.25F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        if (this.getTarget() != null) return ModSounds.LEPTI_THREAT.get();
        if (this.isSnuffling()) return ModSounds.LEPTI_SNIFF.get();
        return this.isBaby() ? ModSounds.LEPTI_PUP.get() : ModSounds.LEPTI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LEPTI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LEPTI_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.35F : 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.35F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the patter of whatever it hops over, barely audible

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
        return this.stepType().getPitch() * (1.45F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.025F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.1F * this.stepType().getVolume();
    }
}
