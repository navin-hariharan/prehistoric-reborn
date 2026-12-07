package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.ai.TitanisPlanGoal;
import com.prehistoricreborn.entity.sound.HearingRules;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * Titanis walleri, the North American "terror bird" (Phorusrhacidae): a flightless predatory bird of the Pliocene and
 * early Pleistocene of Florida and Texas (~5-1.8 million years ago; Brodkorb 1963, Baskin 1995, Gould &amp; Quitmyer
 * 2005), the only phorusrhacid known to have crossed into North America in the Great American Interchange - about 2 m
 * tall and ~150 kg, with one of the largest skulls of any bird (~36-56 cm): a tall, narrow, rigid skull and a huge
 * hooked beak. Studies of its relatives (Andalgalornis: Degrange et al. 2010) read the beak as a HATCHET - a rigid skull
 * built for repeated, well-aimed downward strikes in an attack-and-retreat pattern, small prey swallowed whole or shaken
 * and battered against the ground (as its living relatives, the seriemas, do with lizards and snakes); long, slender
 * running legs, small but stout wings with a clawed digit (Chandler 1994). On screen: Walking with Beasts ("Sabre Tooth":
 * the terror birds of South America giving way to the Smilodon), Prehistoric Park ("Saving the Sabretooth": a terror
 * bird driven off its kill by a Smilodon, its dust baths), ARK (the Terror Bird: a fast, aggressive pack runner) and
 * Carnivores: Ice Age (Titanis snapping its beak in warning, screeching, leaping at the hunter). Built on the shared
 * senses and AI, with:
 * <ul>
 *   <li><b>The hatchet strikes</b>: in reach it brings the beak down again and again - 2 to 4 chopping blows in quick
 *       succession, each harder than the last; a blow on a raised shield knocks it aside (an axe's effect); then, from a
 *       big quarry, it skips back out of reach and circles before going back in (attack and retreat).</li>
 *   <li><b>Grab and slam</b>: small prey (a chicken, a rabbit, a fox, a cat, the smallest dinosaurs, hatchlings) is
 *       seized in the beak, lifted and slammed against the ground twice, then swallowed whole.</li>
 *   <li><b>The talon kick</b>: close in, a hop and a raking kick with the hooked toe claws that knocks the target back.</li>
 *   <li><b>A runner</b>: one of the fastest animals in the mod (the Gallimimus' pace), it runs prey down.</li>
 *   <li><b>The ambush from long grass</b>: hungry, it slips into tall grass or ferns, crouches and waits; a quarry passing
 *       close gets the burst and an ambush strike (harder).</li>
 *   <li><b>Pairs hunt together</b>: when one goes for a quarry it whistles; its partner (the nearest other adult) whistles
 *       back and runs wide round to the far side of the quarry and lies low there, while the first drives the quarry
 *       toward it - the flusher and the ambusher.</li>
 *   <li><b>Whistles</b>: shrill whistling contact calls - a pair apart calls to each other, and answers.</li>
 *   <li><b>The display</b>: before it goes for a player or a bigger animal (and at a rival or a kill it is stealing) it
 *       raises its crest, spreads its small clawed wings, fans its tail and clacks its beak, screeching.</li>
 *   <li><b>A kill thief</b>: hungry, it marches up to a smaller predator on its kill, displays and drives it off - and
 *       eats the kill itself.</li>
 *   <li>Dust baths in sand and dirt (Prehistoric Park); active by day, sleeps at night; male and female; lays eggs.</li>
 * </ul>
 * A wild carnivore of its size attacks players on sight. Never tamed, never a mount.
 */
public class Titanis extends IndominusRex {

    /** Renderer scale: hips ~1.06 blocks up, crown ~1.95 blocks up, ~2 blocks from the hook of the beak to the tail plumes. */
    public static final float TITANIS_MODEL_SCALE = 0.37F;
    /** The colour schemes, by variant id (textures/entity/titanis/&lt;name&gt;.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"seriema", "flecked", "sabre_tooth", "display"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/titanis/" + VARIANT_NAMES[i];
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

    /** The display (synced: the model raises the crest, spreads the wings, fans the tail). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Titanis.class, EntityDataSerializers.BOOLEAN);
    /** Its part in the hunt (synced: Jade): 0 none, 1 the flusher, 2 the ambusher (a pair's), 3 lying in wait in the grass. */
    private static final EntityDataAccessor<Integer> DATA_ROLE = SynchedEntityData.defineId(Titanis.class, EntityDataSerializers.INT);

    public static final int ROLE_NONE = 0;
    public static final int ROLE_FLUSHER = 1;
    public static final int ROLE_AMBUSHER = 2;
    public static final int ROLE_LURKING = 3;

    /** How far a whistle carries: its partner within this range answers and joins the hunt. */
    public static final double PAIR_RANGE = 48.0D;
    /** Prey this light (max health) and small is seized in the beak and slammed against the ground. */
    public static final float GRAB_HEALTH = 12.0F;
    /** The ambusher waits this far beyond the quarry, on the far side from the flusher. */
    public static final double AMBUSH_OFFSET = 7.0D;
    /** Lying in wait in the grass, it bursts out at a quarry this close. */
    public static final double STRIKE_RANGE = 9.0D;
    /** It looks for long grass to wait in this far round. */
    public static final double COVER_SEARCH = 14.0D;
    /** A kill it smells (hungry) this far off; and how near it marches up to the owner before its display. */
    public static final double THIEF_RANGE = 40.0D;
    /** One slam of the grab: the HEADBUTT played out in full, and a breath (ticks). */
    private static final int SLAM_TICKS = 20;

    // ---- the hatchet strikes, attack and retreat, the kick
    private int strikesLeft;
    private int strikeIndex;
    /** Ticks until the next blow of a flurry may start (each chop plays out in full: BITE's duration). */
    private int strikeWait;
    private int comboCooldown = 20;
    private int kickCooldown = 40;
    private boolean kicking;
    private boolean ambushStrike;
    @Nullable
    private LivingEntity retreatFrom;
    private int retreatTicks;
    // ---- grab and slam
    @Nullable
    private LivingEntity heldPrey;
    private int holdTicks;
    private int slams;
    // ---- the pair, the whistles
    @Nullable
    private Titanis partner;
    private int partnerCheck;
    private int callCooldown = 200;
    private int answerIn;
    private boolean whistling;
    // ---- the ambusher's and the lurker's plan
    @Nullable
    private LivingEntity ambushQuarry;
    @Nullable
    private Vec3 ambushSpot;
    private int ambushTicks;
    private int lurkCooldown = 400;
    // ---- the display, the kill thief, the dust bath
    private int displayTicks;
    private int displayCooldown = 100;
    @Nullable
    private IndominusRex thiefVictim;
    private int thiefTicks;
    private int thiefCooldown = 300;
    private int dustCooldown = 600;

    public Titanis(EntityType<? extends Titanis> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        // the head high on the long neck, no bony tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.25F, 5.0F);
        this.placePart("neck", 1.8F, 3.7F);
        this.placePart("tail_base", -1.45F, 2.75F);
        this.placePart("tail_mid", -1.0F, 3.0F);
        this.placePart("tail_tip", -1.9F, 2.85F);
    }

    public static AttributeSupplier.Builder createTitanisAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)                  // one of the fastest runners (the Gallimimus' pace)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new TitanisPlanGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
        builder.define(DATA_ROLE, ROLE_NONE);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Titanis";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) name += " (display)";
        switch (this.getRole()) {
            case ROLE_FLUSHER -> name += " (flushing the quarry)";
            case ROLE_AMBUSHER -> name += " (waiting in ambush)";
            case ROLE_LURKING -> name += " (lying in the grass)";
            default -> { }
        }
        if (this.heldPrey != null) name += " (slamming its prey)";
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
        return TITANIS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** ~150 kg: a meal for the big theropods, not their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts for food and fights back (players it attacks on sight: attackPlayers). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** The small wings spread in its display (the shared rig's arm fan). */
    @Override
    public boolean fansArms() {
        return true;
    }

    /** Small prey is carried and slammed in the beak (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** It creeps up on a quarry low through the grass. */
    @Override
    public boolean stalksLow() {
        return true;
    }

    /** A bird of ~150 kg slips under branches: it never crashes through leaves. */
    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    public int getRole() {
        return this.entityData.get(DATA_ROLE);
    }

    private void setRole(int role) {
        if (this.getRole() != role) this.entityData.set(DATA_ROLE, role);
    }

    /** Is it backing off after a flurry of strikes (Jade)? */
    public boolean isRetreatingFromQuarry() {
        return this.retreatTicks > 0 && this.retreatFrom != null;
    }

    @Nullable
    public Titanis getPartner() {
        return this.partner != null && this.partner.isAlive() ? this.partner : null;
    }

    /** The crest up and the wings spread: its display, and the shared threat display. */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    // =========================================================================== temperament: the pair

    /** Titanis never fight in earnest (a pair hunts together; strangers squabble at worst). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Titanis && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Titanis) return false;
        return super.isRival(other);
    }

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** Backing off between flurries it leaves its quarry be for a moment (it circles, then goes back in). */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this.retreatFrom && this.retreatTicks > 0) return false;
        if (e instanceof Titanis) return false;
        // lying in wait (in the grass, or in its partner's ambush) it keeps still until the quarry is close
        int role = this.getRole();
        if ((role == ROLE_LURKING || role == ROLE_AMBUSHER) && !this.provokedBy(e)
                && this.distanceTo(e) > (role == ROLE_AMBUSHER ? 5.5D : STRIKE_RANGE) + e.getBbWidth() * 0.5D) {
            return false;
        }
        return super.isHuntable(e);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        if (this.getRole() == ROLE_LURKING || this.getRole() == ROLE_AMBUSHER) this.endPlan(false);
        if (!this.whistling && this.wantsDisplayAt(target)) this.displayAt(target, 30);
        if (IndominusConfig.titanisPairHunting() && !this.whistling && this.callCooldown <= 0 && !(target instanceof Titanis)) {
            this.callPartner(target);
        }
    }

    /** The nearest other adult Titanis about (re-found every few seconds): its hunting partner. */
    @Nullable
    private Titanis findPartner() {
        return this.level().getEntitiesOfClass(Titanis.class, this.getBoundingBox().inflate(PAIR_RANGE),
                        t -> t != this && t.isAlive() && !t.isBaby()).stream()
                .min(Comparator.comparingDouble((Titanis t) -> (this.oppositeSex(t) ? 0.0D : 400.0D) + this.distanceToSqr(t)))
                .orElse(null);
    }

    /**
     * The hunting whistle: the partner answers and takes the ambusher's part - it runs wide round to the far side of
     * the quarry and lies low there while this one (the flusher) drives the quarry toward it.
     */
    private void callPartner(LivingEntity quarry) {
        Titanis mate = this.getPartner() != null ? this.partner : this.findPartner();
        this.callCooldown = 200 + this.random.nextInt(100);
        this.whistle();
        if (mate == null || mate.getTarget() != null || mate.isRetreating() || mate.isSleeping() || mate.heldPrey != null
                || !mate.canAttack(quarry) || !mate.isHuntable(quarry)) {
            return;
        }
        this.partner = mate;
        mate.partner = this;
        Vec3 spot = this.ambushSpotFor(quarry);
        if (spot == null) {
            // no room for an ambush there: it just joins the hunt
            mate.whistling = true;
            try {
                mate.setTarget(quarry);
            } finally {
                mate.whistling = false;
            }
            mate.answerIn = 8 + mate.random.nextInt(10);
            return;
        }
        this.setRole(ROLE_FLUSHER);
        mate.beginAmbush(quarry, spot);
        ModLog.info("{} WHISTLES - {} answers and runs wide to ambush {} at {}", ModLog.who(this), ModLog.who(mate),
                ModLog.who(quarry), ModLog.pos(spot));
    }

    /** Beyond the quarry, on the far side from this one (where a driven quarry runs to). */
    @Nullable
    private Vec3 ambushSpotFor(LivingEntity quarry) {
        Vec3 dir = quarry.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() < 1.0E-4D) return null;
        dir = dir.normalize();
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale((this.random.nextDouble() - 0.5D) * 4.0D);
        Vec3 p = quarry.position().add(dir.scale(AMBUSH_OFFSET)).add(side);
        Vec3 stand = com.prehistoricreborn.entity.ai.HuntSupport.standable(this.level(), p.x, quarry.getY(), p.z);
        return stand != null && this.bodyFits(stand) ? stand : null;
    }

    private void whistle() {
        this.calling(true);
    }

    /** The shrill, whistling contact call (with a head toss), or its answer. */
    private void calling(boolean hunt) {
        if (!this.isActionLocked()) {
            this.whistling = true;
            try {
                this.playAction(IndominusAction.CHIRP);
            } finally {
                this.whistling = false;
            }
        } else {
            this.playSound(ModSounds.TITANIS_CALL.get(), 3.0F, this.getVoicePitch());
        }
        ModLog.debug("{} whistles{}", ModLog.who(this), hunt ? " (the hunt)" : "");
    }

    /** Twice a second: keep in touch with its partner - a pair apart whistles to each other. */
    private void tickPair() {
        // (runs every 10 ticks: the counters are in ticks, so they count down by 10)
        if (this.callCooldown > 0) this.callCooldown = Math.max(0, this.callCooldown - 10);
        if (this.answerIn > 0) {
            this.answerIn = Math.max(0, this.answerIn - 10);
            if (this.answerIn == 0 && this.isAlive()) this.calling(true);
        }
        if (this.isBaby()) return;
        this.partnerCheck -= 10;
        if (this.partnerCheck > 0) return;
        this.partnerCheck = 100;
        if (this.partner != null && (!this.partner.isAlive() || this.partner.level() != this.level()
                || this.distanceToSqr(this.partner) > PAIR_RANGE * PAIR_RANGE * 4.0D)) {
            this.partner = null;
        }
        if (this.partner == null) this.partner = this.findPartner();
        if (this.getRole() == ROLE_FLUSHER && this.getTarget() == null) this.setRole(ROLE_NONE);
        Titanis mate = this.partner;
        if (mate != null && this.getTarget() == null && !this.isSleeping() && this.callCooldown <= 0
                && this.distanceTo(mate) > 20.0D && this.random.nextInt(4) == 0) {
            this.callCooldown = 600 + this.random.nextInt(400);
            this.calling(false);
            mate.answerIn = 15 + mate.random.nextInt(20);
            mate.callCooldown = Math.max(mate.callCooldown, 300);
            ModLog.debug("{} whistles to its partner {} - it answers", ModLog.who(this), ModLog.who(mate));
        }
    }

    // =========================================================================== the plans: the pair's ambush, the grass

    /** Is it busy with a plan of its own (the ambush, waiting in the grass, stealing a kill)? TitanisPlanGoal runs it. */
    public boolean hasPlan() {
        return this.ambushSpot != null || this.thiefVictim != null;
    }

    /** TitanisPlanGoal: a plan to start (hungry: long grass to lie in, a kill to steal)? */
    public boolean wantsPlan() {
        if (this.hasPlan()) return true;
        if (this.isBaby() || this.getTarget() != null || this.isRetreating() || this.isFleeing() || this.isSleeping()
                || this.heldPrey != null || this.getBehaviourState() != IndominusState.IDLE || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        if (IndominusConfig.titanisKillThief() && this.thiefCooldown <= 0 && this.findKillToSteal()) return true;
        if (IndominusConfig.titanisGrassAmbush() && this.lurkCooldown <= 0) {
            this.lurkCooldown = 200;
            Vec3 spot = this.findLongGrass();
            if (spot != null) {
                this.ambushSpot = spot;
                this.ambushQuarry = null;
                this.ambushTicks = 1000 + this.random.nextInt(800);
                this.setRole(ROLE_LURKING);
                ModLog.info("{} slips into the long grass at {} to lie in wait", ModLog.who(this), ModLog.pos(spot));
                return true;
            }
        }
        return false;
    }

    /** The partner's part: off to the spot beyond the quarry, then low and still until the quarry comes. */
    private void beginAmbush(LivingEntity quarry, Vec3 spot) {
        if (this.isSleeping()) this.wakeUp();
        this.endThief();
        this.ambushQuarry = quarry;
        this.ambushSpot = spot;
        this.ambushTicks = 300 + this.random.nextInt(100);
        this.setRole(ROLE_AMBUSHER);
        this.answerIn = 6 + this.random.nextInt(10);
    }

    /** A spot in tall grass or ferns (or other low cover) near by, or null. */
    @Nullable
    private Vec3 findLongGrass() {
        BlockPos home = this.blockPosition();
        int r = (int) COVER_SEARCH;
        Vec3 best = null;
        double bestScore = 1.5D;
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r);
            p = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (Math.abs(p.getY() - home.getY()) > 4 || !this.bodyFits(stand)) continue;
            double score = this.coverAround(stand, 2, 2) + 1.5D * this.longGrassAround(p);
            score -= stand.distanceTo(this.position()) * 0.05D;
            if (score > bestScore) {
                bestScore = score;
                best = stand;
            }
        }
        return best;
    }

    /** How much tall grass / ferns / bushes stand round {@code p} (0..1). */
    private double longGrassAround(BlockPos p) {
        int n = 0;
        int tall = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                n++;
                BlockState s = this.level().getBlockState(p.offset(dx, 0, dz));
                if (isLongGrass(s)) tall++;
            }
        }
        return (double) tall / n;
    }

    private static boolean isLongGrass(BlockState s) {
        return s.is(Blocks.TALL_GRASS) || s.is(Blocks.LARGE_FERN) || s.is(Blocks.FERN) || s.is(Blocks.SHORT_GRASS)
                || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.DEAD_BUSH) || s.is(BlockTags.SAPLINGS);
    }

    /** TitanisPlanGoal, each tick. */
    public void tickPlan() {
        if (this.thiefVictim != null) {
            this.tickThief();
            return;
        }
        Vec3 spot = this.ambushSpot;
        if (spot == null) return;
        if (--this.ambushTicks <= 0) {
            ModLog.debug("{} gives up waiting in ambush", ModLog.who(this));
            this.endPlan(true);
            return;
        }
        LivingEntity q = this.ambushQuarry;
        if (q != null && (!q.isAlive() || q.level() != this.level() || this.distanceToSqr(q) > 48.0D * 48.0D
                || q instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.endPlan(true);
            return;
        }
        if (this.position().distanceToSqr(spot) > 2.0D * 2.0D) {
            // the ambusher runs wide round (fast); the lurker slips into the grass
            double speed = q != null ? SPEED_RUN : SPEED_WALK * 0.8D;
            if (this.ambushTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, speed);
            if (q != null && this.distanceTo(q) < 4.0D) this.burstAt(q);          // it ran into it on the way
            return;
        }
        this.getNavigation().stop();
        if (!this.isCrouchedLow()) this.setCrouchedLow(true);
        if (q != null) this.getLookControl().setLookAt(q, 20.0F, 20.0F);
        if (this.ambushTicks % 5 != 0) return;
        if (q != null) {
            if (this.distanceTo(q) < 5.5D + q.getBbWidth() * 0.5D) this.burstAt(q);
            return;
        }
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(STRIKE_RANGE, 4.0D, STRIKE_RANGE),
                        e -> e != this && e.isAlive() && !(e instanceof Titanis) && this.isHuntable(e) && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.burstAt(quarry);
    }

    /** Out of the grass: the burst and the ambush strike (the first blow harder). */
    private void burstAt(LivingEntity quarry) {
        ModLog.info("{} BURSTS out of {} at {}", ModLog.who(this), this.getRole() == ROLE_AMBUSHER ? "ambush" : "the long grass",
                ModLog.who(quarry));
        this.endPlan(false);
        this.lurkCooldown = 900;
        this.ambushStrike = true;
        this.whistling = true;            // (no display: it is already on it)
        try {
            this.setTarget(quarry);
        } finally {
            this.whistling = false;
        }
        this.setCharging(true);
        this.getNavigation().moveTo(quarry, SPEED_RUN);
    }

    public void endPlan(boolean timedOut) {
        if (this.ambushSpot != null) this.setCrouchedLow(false);
        this.ambushSpot = null;
        this.ambushQuarry = null;
        this.ambushTicks = 0;
        if (this.getRole() == ROLE_LURKING || this.getRole() == ROLE_AMBUSHER) this.setRole(ROLE_NONE);
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
        this.endThief();
    }

    // =========================================================================== the kill thief

    /** A smaller predator on a kill near by: off to take it. */
    private boolean findKillToSteal() {
        this.thiefCooldown = 100;
        float mine = this.getBbWidth() * this.getBbHeight();
        IndominusRex best = null;
        double bestD = Double.MAX_VALUE;
        for (IndominusRex rex : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(THIEF_RANGE, 10.0D, THIEF_RANGE),
                r -> !(r instanceof Titanis) && r.isAlive() && !r.isBaby() && r.getKillSpot() != null && !r.killsOnSight()
                        && r.getBbWidth() * r.getBbHeight() < mine * 0.9F && !(r instanceof com.prehistoricreborn.entity.pet.SmallPetDinosaur pet && pet.isTame()))) {
            double d = this.position().distanceToSqr(rex.getKillSpot());
            if (d < bestD) {
                bestD = d;
                best = rex;
            }
        }
        if (best == null) return false;
        this.thiefVictim = best;
        this.thiefTicks = 600;
        ModLog.info("{} spots {} on its kill - goes to take it", ModLog.who(this), ModLog.who(best));
        return true;
    }

    private void tickThief() {
        IndominusRex v = this.thiefVictim;
        if (v == null) return;
        Vec3 kill = v.getKillSpot();
        if (--this.thiefTicks <= 0 || !v.isAlive() || v.level() != this.level()) {
            this.endThief();
            return;
        }
        if (kill == null) {                                                    // eaten, or given up: nothing to take
            this.endThief();
            return;
        }
        if (v.position().distanceToSqr(kill) > 8.0D * 8.0D) {                  // it has left the kill: just eat
            ModLog.info("{} takes the kill {} left", ModLog.who(this), ModLog.who(v));
            this.scavengeAt(kill);
            this.endThief();
            return;
        }
        double d = this.distanceTo(v);
        if (d > 7.0D) {
            if (this.thiefTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(v, SPEED_TROT);
            return;
        }
        // the display: crest up, wings out, beak clacking - the smaller hunter gives up its kill
        this.getNavigation().stop();
        this.getLookControl().setLookAt(v, 30.0F, 30.0F);
        this.turnBodyToward(v.getX(), v.getZ(), 20.0F);
        this.displayCooldown = 0;
        this.displayAt(v, 40);
        this.playSound(ModSounds.TITANIS_CLACK.get(), 1.6F, this.getVoicePitch());
        v.abandonKill();
        v.fleeFrom(this, 120);
        this.scavengeAt(kill);
        this.thiefCooldown = 1200;
        ModLog.info("{} DRIVES {} off its kill and takes it", ModLog.who(this), ModLog.who(v));
        this.endThief();
    }

    private void endThief() {
        this.thiefVictim = null;
        this.thiefTicks = 0;
    }

    // =========================================================================== the display

    private boolean wantsDisplayAt(LivingEntity target) {
        if (!IndominusConfig.titanisDisplay() || this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()) return false;
        double d = this.distanceTo(target);
        if (d < 5.0D || d > 22.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.8F;
    }

    /** Crest raised, wings spread, tail fanned, beak clacking, a screech - toward {@code toward}. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 400 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 40.0F);
            ModLog.info("{} raises its crest and spreads its wings at {}", ModLog.who(this), ModLog.who(toward));
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0) {
            if (this.displayTicks % 12 == 6) this.playSound(ModSounds.TITANIS_CLACK.get(), 1.4F, this.getVoicePitch());
            if (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater()) {
                this.displayTicks = 0;
                this.entityData.set(DATA_DISPLAY, false);
            }
        }
    }

    // =========================================================================== attacks: hatchet strikes, the kick

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.heldPrey != null) return true;                                  // (busy with what it holds)
        if (!sees || this.isBaby() || this.isInWater()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        double dy = target.getY() - this.getY();
        // the talon kick: close in, a hop and a raking kick
        if (IndominusConfig.titanisTalonKick() && this.kickCooldown <= 0 && this.onGround() && h > 0.6D && h < 2.6D && Math.abs(dy) < 1.2D
                && !this.grabbable(target) && this.isFacing(target.getX(), target.getZ(), 40.0F) && this.random.nextInt(4) == 0) {
            this.kickAt(target);
            return true;
        }
        // the hatchet: a flurry of downward strikes
        if (this.comboCooldown <= 0 && this.canBite(target)) {
            this.strikesLeft = IndominusConfig.titanisHatchetStrikes() && !this.grabbable(target) ? 1 + this.random.nextInt(3) : 0;
            this.strikeIndex = 0;
            this.strikeWait = IndominusAction.BITE.duration;
            this.turnBodyToward(target.getX(), target.getZ(), 40.0F);
            this.startAttack(IndominusAction.BITE, target);
            if (this.strikesLeft > 0) ModLog.debug("{} HATCHET STRIKES at {} ({} blows)", ModLog.who(this), ModLog.who(target), this.strikesLeft + 1);
            return true;
        }
        return false;
    }

    /** The talon kick: a short hop in, a leg thrown forward, the hooked claws raking down (hit on tick 10). */
    public void kickAt(LivingEntity target) {
        ModLog.info("{} TALON KICK at {}", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.lengthSqr() > 1.0E-4D) to = to.normalize().scale(0.2D);
        this.setDeltaMovement(this.getDeltaMovement().add(to.x, 0.3D, to.z));
        this.hasImpulse = true;
        this.kicking = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.kickCooldown = 60 + this.random.nextInt(40);
    }

    /** Small enough to seize in the beak and slam: light, small, never a player, never a big dinosaur. */
    private boolean grabbable(LivingEntity e) {
        if (!IndominusConfig.titanisGrabAndSlam() || e instanceof Player || e.isPassenger() || e.isVehicle() || !e.isAlive()) return false;
        if (e instanceof IndominusRex r && !r.isBaby() && !r.isSmallDinosaur()) return false;
        return e.getMaxHealth() <= GRAB_HEALTH && e.getBbWidth() * e.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 0.45F;
    }

    /** Can its beak get there right now (a body length's reach, the neck dipping to the ground)? */
    private boolean beakReaches(LivingEntity target) {
        float s = this.sizeScale() / TITANIS_MODEL_SCALE;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        double dy = target.getY() - this.getY();
        return h < 2.1D * s + 0.4D && dy > -1.5D && dy < 2.2D * s && this.isFacing(target.getX(), target.getZ(), 70.0F);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            boolean kick = this.kicking;
            this.kicking = false;
            if (kick && target != null && target.isAlive() && this.beakReaches(target)) {
                this.hurtOne(target, 1.1F, 1.1F);
                target.push(0.0D, 0.25D, 0.0D);
                target.hurtMarked = true;
            } else {
                ModLog.debug("{} kick missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.BITE) {
            if (target == null || !target.isAlive() || !this.beakReaches(target)) {
                ModLog.debug("{} strike missed {}", ModLog.who(this), ModLog.who(target));
                this.strikesLeft = 0;
                return;
            }
            if (this.grabbable(target)) {
                this.grab(target);
                return;
            }
            this.hatchetBlow(target);
            return;
        }
        if (action == IndominusAction.HEADBUTT && this.heldPrey != null) return;     // (the slam: tickHold)
        super.resolveAttack(action, target);
    }

    /** One chop of the hatchet: harder with every blow of the flurry; the ambush strike harder still; a shield knocked aside. */
    private void hatchetBlow(LivingEntity target) {
        float mul = 1.0F + 0.15F * this.strikeIndex;
        if (this.ambushStrike) {
            mul *= 1.6F;
            this.ambushStrike = false;
            ModLog.info("{} AMBUSH STRIKE on {}", ModLog.who(this), ModLog.who(target));
        }
        this.knockShieldAside(target);
        this.hurtOne(target, mul, 0.15F);
        this.playSound(ModSounds.TITANIS_CLACK.get(), 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
        this.strikeIndex++;
    }

    /** The hatchet on a raised shield: knocked aside (down for 4 s), as by an axe. */
    private void knockShieldAside(LivingEntity target) {
        if (!IndominusConfig.titanisHatchetStrikes() || this.isBaby() || !(target instanceof Player p) || !p.isBlocking() || p.isCreative()) return;
        ItemStack shield = p.getUseItem();
        if (!shield.isEmpty() && shield.isDamageableItem()) shield.hurtAndBreak(6, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
        p.getCooldowns().addCooldown(Items.SHIELD, 80);
        p.stopUsingItem();
        this.level().broadcastEntityEvent(p, (byte) 30);
        ModLog.info("{} knocks the shield of {} aside with its beak", ModLog.who(this), ModLog.who(p));
    }

    /** Between blows: the next chop of the flurry; at its end, from a big quarry, attack and retreat. */
    private void tickStrikes() {
        if (this.comboCooldown > 0) this.comboCooldown--;
        if (this.kickCooldown > 0) this.kickCooldown--;
        if (this.strikeWait > 0) this.strikeWait--;
        if (this.isAttacking() || this.isActionLocked() || this.strikeWait > 0) return;
        LivingEntity t = this.getTarget();
        if (this.strikesLeft > 0) {
            if (t != null && t.isAlive() && this.beakReaches(t) && this.heldPrey == null) {
                this.strikesLeft--;
                this.strikeWait = IndominusAction.BITE.duration;
                this.turnBodyToward(t.getX(), t.getZ(), 40.0F);
                this.startAttack(IndominusAction.BITE, t);
                return;
            }
            this.strikesLeft = 0;
        }
        if (this.strikeIndex > 0) {
            int blows = this.strikeIndex;
            this.strikeIndex = 0;
            this.comboCooldown = 30 + this.random.nextInt(30);
            if (t != null && t.isAlive() && blows >= 2 && IndominusConfig.titanisHatchetStrikes() && !this.grabbable(t)
                    && this.random.nextInt(3) != 0) {
                this.backOff(t);
            }
        }
    }

    /** Attack and retreat: out of reach after the flurry, circling while the quarry reels, then back in. */
    private void backOff(LivingEntity target) {
        this.retreatFrom = target;
        this.retreatTicks = 25 + this.random.nextInt(20);
        if (this.getTarget() == target) this.setTarget(null);
        Vec3 away = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        if (this.onGround()) {
            this.setDeltaMovement(away.x * 0.4D, 0.28D, away.z * 0.4D);
            this.hasImpulse = true;
        }
        ModLog.debug("{} skips back from {} after its flurry", ModLog.who(this), ModLog.who(target));
    }

    private void tickRetreat() {
        LivingEntity q = this.retreatFrom;
        if (q == null) return;
        if (!q.isAlive() || q.level() != this.level() || this.distanceToSqr(q) > 32.0D * 32.0D
                || q instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.retreatFrom = null;
            this.retreatTicks = 0;
            return;
        }
        if (this.retreatTicks > 0) {
            this.retreatTicks--;
            if (this.retreatTicks % 10 == 0) {                                // circle out of reach, round to the side
                Vec3 off = this.position().subtract(q.position()).multiply(1.0D, 0.0D, 1.0D);
                off = off.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : off.normalize();
                Vec3 side = new Vec3(-off.z, 0.0D, off.x);
                Vec3 spot = q.position().add(off.scale(5.5D)).add(side.scale(3.0D));
                this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_TROT);
            }
            this.getLookControl().setLookAt(q, 30.0F, 30.0F);
            if (this.retreatTicks == 0) {
                ModLog.debug("{} goes back in on {}", ModLog.who(this), ModLog.who(q));
                this.retreatFrom = null;
                if (this.isHuntable(q)) this.setTarget(q);
            }
        }
    }

    // =========================================================================== grab and slam

    /** Seized in the beak: lifted, then slammed against the ground twice (HEADBUTT), then swallowed. */
    private void grab(LivingEntity prey) {
        this.heldPrey = prey;
        this.holdTicks = 0;
        this.slams = 0;
        this.strikesLeft = 0;
        this.strikeIndex = 0;
        this.setHoldingPrey(true);
        this.hurtOne(prey, 0.5F, 0.0F);
        ModLog.info("{} SEIZES {} in its beak", ModLog.who(this), ModLog.who(prey));
    }

    /** Where the tip of the beak is (the model's jaw-hold pose: the head low and forward). */
    private Vec3 beakPoint() {
        float s = this.sizeScale() / TITANIS_MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        int ph = this.holdTicks % SLAM_TICKS;
        double up = this.slams < 2 && ph >= 8 && ph <= 13 ? 0.55D : 1.25D;   // (low for the slam, raised between)
        return this.position().add(-Mth.sin(yaw) * 1.3D * s, up * s, Mth.cos(yaw) * 1.3D * s);
    }

    private void tickHold() {
        LivingEntity prey = this.heldPrey;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level() || this.isInWater()) {
            this.release(prey.isAlive() ? null : prey);
            return;
        }
        this.getNavigation().stop();
        this.holdTicks++;
        Vec3 at = this.beakPoint().subtract(0.0D, prey.getBbHeight() * 0.5D, 0.0D);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey instanceof ServerPlayer sp) {
            sp.teleportTo(at.x, at.y, at.z);
        } else {
            prey.moveTo(at.x, at.y, at.z, prey.getYRot(), prey.getXRot());
        }
        if (prey instanceof Mob m) m.getNavigation().stop();
        // the slam: the head swung up and brought down hard, twice
        if (this.holdTicks % SLAM_TICKS == 2 && this.slams < 2) this.playAction(IndominusAction.HEADBUTT);
        if (this.holdTicks % SLAM_TICKS == 2 + IndominusAction.HEADBUTT.hitTick && this.slams < 2) {
            this.slams++;
            this.hurtOne(prey, 1.1F, 0.0F);
            this.playSound(ModSounds.TITANIS_STEP_RUN.get(), 1.2F, 0.7F);
            if (this.level() instanceof ServerLevel sl) {
                BlockState ground = this.level().getBlockState(BlockPos.containing(at.x, this.getY() - 0.2D, at.z));
                if (!ground.isAir()) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, this.getY() + 0.1D, at.z, 10, 0.2D, 0.05D, 0.2D, 0.1D);
                }
            }
            ModLog.debug("{} SLAMS {} against the ground", ModLog.who(this), ModLog.who(prey));
        }
        if (this.holdTicks > 2 * SLAM_TICKS + 6) {
            // still alive after the slams: a final bite, then it lets go
            if (prey.isAlive()) this.hurtOne(prey, 1.0F, 0.2F);
            this.release(prey.isAlive() ? null : prey);
        }
    }

    /** Lets go: dropped, or - dead - swallowed whole. */
    private void release(@Nullable LivingEntity eaten) {
        LivingEntity prey = this.heldPrey;
        this.heldPrey = null;
        this.setHoldingPrey(false);
        this.holdTicks = 0;
        this.slams = 0;
        if (prey == null) return;
        if (eaten != null && HearingRules.isFoodAnimal(eaten)) {
            ModLog.info("{} swallows {} whole", ModLog.who(this), ModLog.who(eaten));
            this.playAction(IndominusAction.SWALLOW);
            this.onAte();
        } else if (prey.isAlive()) {
            ModLog.info("{} drops {}", ModLog.who(this), ModLog.who(prey));
        }
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (this.heldPrey != null && amount > 4.0F) this.release(null);       // a hard blow: it drops what it holds
            if (this.hasPlan()) this.endPlan(false);
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Titanis)) {
                this.retreatFrom = null;
                this.retreatTicks = 0;
                Titanis mate = this.getPartner();
                if (mate != null && mate.getTarget() == null && mate.distanceTo(this) < PAIR_RANGE && mate.isHuntable(attacker)
                        && IndominusConfig.titanisPairHunting()) {
                    mate.endPlan(false);
                    mate.whistling = true;
                    try {
                        mate.setTarget(attacker);
                    } finally {
                        mate.whistling = false;
                    }
                    ModLog.info("{} comes to the aid of its partner {} against {}", ModLog.who(mate), ModLog.who(this), ModLog.who(attacker));
                }
            }
        }
        return result;
    }

    @Override
    public void die(DamageSource source) {
        if (this.heldPrey != null) this.release(null);
        super.die(source);
    }

    // =========================================================================== dust baths

    /** Now and then, idle on sand, dirt or gravel by day: a dust bath - a crouch, a shake, a cloud of dust. */
    private void tickDustBath() {
        if (this.dustCooldown > 0) {
            this.dustCooldown--;
            return;
        }
        if (!IndominusConfig.titanisDustBath() || this.isBaby() || this.getTarget() != null || this.hasPlan() || this.isActionLocked()
                || this.isSleeping() || this.getBehaviourState() != IndominusState.IDLE || !this.onGround() || !this.level().isDay()
                || this.random.nextInt(200) != 0) {
            return;
        }
        BlockState under = this.level().getBlockState(this.blockPosition().below());
        if (!under.is(BlockTags.SAND) && !under.is(BlockTags.DIRT) && !under.is(Blocks.GRAVEL) && !under.is(Blocks.COARSE_DIRT)) return;
        this.dustCooldown = 2400 + this.random.nextInt(2400);
        this.getNavigation().stop();
        this.playAction(IndominusAction.SHAKE);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.3D, this.getZ(), 40,
                    0.6D, 0.3D, 0.6D, 0.15D);
        }
        ModLog.debug("{} takes a dust bath", ModLog.who(this));
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.thiefCooldown > 0) this.thiefCooldown--;
        if (this.getTarget() == null && !this.hasPlan()) this.ambushStrike = false;
        if (this.getTarget() == null && this.getRole() == ROLE_FLUSHER) this.setRole(ROLE_NONE);
        this.tickStrikes();
        this.tickRetreat();
        this.tickHold();
        this.tickDisplay();
        if ((this.tickCount + this.getId()) % 10 == 0) this.tickPair();
        this.tickDustBath();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.titanisAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.titanisAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.titanisNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.titanisMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.titanisAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.titanisArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Titanis && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Titanis;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Titanis other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TITANIS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Titanis baby = ModEntities.TITANIS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Titanis other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched in the lab (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkTitanisSpawnRules(EntityType<Titanis> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                 BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TitanisLurkCooldown", this.lurkCooldown);
        tag.putInt("TitanisDustCooldown", this.dustCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("TitanisLurkCooldown")) this.lurkCooldown = tag.getInt("TitanisLurkCooldown");
        if (tag.contains("TitanisDustCooldown")) this.dustCooldown = tag.getInt("TitanisDustCooldown");
    }

    // =========================================================================== sounds (the Titanis recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, BITE, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY, POUNCE, HEADBUTT -> ModSounds.TITANIS_CHICK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.TITANIS_THREAT.get();
            case CHIRP -> this.whistling ? ModSounds.TITANIS_CALL.get() : ModSounds.TITANIS_AMBIENT.get();
            case BITE, POUNCE, CLAW_SWIPE, TAIL_WHIP -> ModSounds.TITANIS_ATTACK.get();
            case HEADBUTT -> ModSounds.TITANIS_CLACK.get();
            case FRILL_DISPLAY -> ModSounds.TITANIS_DISPLAY.get();
            case HISS, SNARL, STARTLE -> ModSounds.TITANIS_THREAT.get();
            case NUZZLE, EGG_NUDGE -> ModSounds.TITANIS_AMBIENT.get();
            case SHAKE -> null;
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case CHIRP -> this.whistling ? 3.0F : 1.2F;
            case ROAR, FRILL_DISPLAY -> 2.0F;
            case HISS, SNARL -> 1.6F;
            default -> super.volumeFor(action) * 0.8F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) return null;
        if (this.getRole() == ROLE_LURKING || this.getRole() == ROLE_AMBUSHER) return null;          // silent in ambush
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.TITANIS_CLACK.get() : null;
        if (this.isBaby()) return ModSounds.TITANIS_CHICK.get();
        return ModSounds.TITANIS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.TITANIS_CHICK.get() : ModSounds.TITANIS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TITANIS_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TITANIS_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.TITANIS_STEP_RUN.get() : ModSounds.TITANIS_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.25F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.3F;
    }
}
