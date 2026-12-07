package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Postosuchus kirkpatricki - NOT a dinosaur: a RAUISUCHIAN, a "croc-line" archosaur (closer to crocodiles than to
 * dinosaurs), ~4.5-5 m long, the top predator of the Late Triassic of Texas and Arizona (the Dockum Group, the Chinle;
 * ~225-205 million years ago) - as the skeletons (Chatterjee 1985; Long & Murry 1995; Peyer et al. 2008; Weinbaum 2013;
 * the P. alisonae gut contents: an aetosaur, a dicynodont, a cynodont), Walking with Dinosaurs ("New Blood": the female
 * that hunts the Placerias herd, drives off the Coelophysis and dies in the dry season) and the games (Jurassic World
 * Evolution's ambush predator that walks on two legs; Jurassic World's Savage Strike figure) show it. It rides on the
 * shared animal brain (senses, hunting, hunger, thirst, eggs, genes, Jade) and the shared quadruped rig, laid out
 * PILLAR-ERECT (PostosuchusPoser). A natural predator ({@link #killsOnSight()} is false) that attacks players on sight,
 * with:
 * <ul>
 *   <li><b>Rearing up on its hind legs</b> (a facultative biped): in the threat display, in dominance fights and to look
 *       over cover at a noise (synced; the poser bakes it into the rest pose).</li>
 *   <li><b>The ambush from cover</b>: hungry, it slips into thick foliage (or the dark), sinks low and waits; whatever
 *       passes gets the burst - a driving lunge, the first bite harder (x1.5).</li>
 *   <li><b>Bite, grab and shake</b>: its serrated dagger teeth leave a bleeding wound; prey up to about its own size is
 *       seized in the jaws, worried and shaken, then flung aside; a player is shaken (extra damage, a gash) and thrown.</li>
 *   <li><b>Herd stragglers</b> (the Placerias herd): hunting a herd it switches to the member furthest from the others,
 *       or the weakest.</li>
 *   <li><b>It scatters small predator packs</b> (the Coelophysis): a pack of small hunters (Compsognathus, Coelurus,
 *       Segisaurus... wolves, foxes) that comes near it or its kill is roared at and rushed - and scatters.</li>
 *   <li><b>Dominance fights</b>: two adults of different families that meet fight for dominance - roaring, rearing,
 *       shoving and biting at half strength - until one gives way and leaves; never to the death. Mates don't fight.</li>
 *   <li><b>Territorial scent marking</b>: it marks trees, logs and rocks round its range (up to 8 marks, saved); a
 *       stranger that smells them sniffs and either keeps out or overmarks them - and the owner comes to challenge it.
 *       A player inside the territory first gets the rearing threat display, then the attack.</li>
 *   <li><b>The drought</b>: parched in the open sun of a hot, dry land, it pants and searches far and wide for water; if
 *       it finds none it weakens and in the end dies of thirst and heat (Walking with Dinosaurs).</li>
 *   <li>Four skins: New Blood (Walking with Dinosaurs), Chinle (the red beds), Shadow and Savage Strike (Jurassic World);
 *       male and female; it lays eggs; never tamed, never a mount.</li>
 * </ul>
 */
public class Postosuchus extends IndominusRex {

    /** Renderer scale: ~1.15 blocks at the hips, ~4.5 blocks from the snout to the tail tip. */
    public static final float POSTO_MODEL_SCALE = 0.5F;
    /** The skins, by variant id (textures/entity/postosuchus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"new_blood", "chinle", "shadow", "savage_strike"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/postosuchus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/postosuchus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- rearing (synced: the poser raises it on its hind legs)
    public static final byte REAR_NONE = 0, REAR_THREAT = 1, REAR_FIGHT = 2, REAR_LOOK = 3;
    private static final EntityDataAccessor<Byte> DATA_REAR = SynchedEntityData.defineId(Postosuchus.class, EntityDataSerializers.BYTE);
    /** Panting in the drought heat (synced: the poser works the jaws). */
    private static final EntityDataAccessor<Boolean> DATA_PANT = SynchedEntityData.defineId(Postosuchus.class, EntityDataSerializers.BOOLEAN);

    /** The ambush: how far it searches for cover, and how near a passer-by must come. */
    public static final double COVER_SEARCH = 14.0D;
    public static final double STRIKE_RANGE = 7.0D;
    private static final float AMBUSH_BITE = 1.5F;
    /** Grab and shake: prey up to this times its own hitbox area is seized in the jaws. */
    private static final float GRAB_MAX_AREA = 1.1F;
    /** How long (ticks) the threat display lasts before it goes for a player in its territory. */
    private static final long DISPLAY_BEFORE_ATTACK = 50L;
    /** The marks it keeps (oldest first; a new one pushes the oldest out). */
    private static final int MAX_MARKS = 8;
    /** Drought: ticks parched in the heat before it searches far for water / weakens / takes damage. */
    private static final int PARCHED_SEARCH = 1200, PARCHED_WEAK = 3600, PARCHED_DYING = 7200;

    // ---- client: the rearing and the panting, eased
    private float rearAnim, rearAnimO, pantAnim, pantAnimO;
    // ---- rearing
    private int displayRearTicks, fightRearTicks, lookTicks, lookCooldown;
    // ---- the ambush from cover
    @Nullable
    private BlockPos coverSpot;
    private int lurkTicks;
    private int lurkCooldown = 300;
    private boolean ambushBite;
    // ---- grab and shake
    @Nullable
    private LivingEntity gripped;
    private int gripTicks, gripCooldown;
    private float gripEscape;
    // ---- the threat display at a player in its territory
    @Nullable
    private UUID warned;
    private long warnedAt;
    private int territoryCheck;
    // ---- dominance fights
    @Nullable
    private Postosuchus rival;
    private int fightTicks, fightCooldown = 400, shoveCooldown;
    private float fightStartHealth;
    // ---- scent marking
    private final List<BlockPos> marks = new ArrayList<>();
    @Nullable
    private BlockPos markTarget;
    private int markTicks, markCooldown = 1200, smellCheck;
    // ---- scattering small hunters, herd stragglers
    private int scatterCheck, scatterCooldown, stragglerCheck;
    // ---- the drought
    private int parched, droughtCheck, waterSearchCooldown;
    @Nullable
    private BlockPos farWater;

    public Postosuchus(EntityType<? extends Postosuchus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the big head held out in front on the S-curved neck, the long tail held clear of the ground (adult offsets in
        // blocks at the Indominus' scale)
        this.placePart("head", 3.8F, 2.4F);
        this.placePart("neck", 2.2F, 2.4F);
        this.placePart("tail_base", -2.7F, 2.3F);
        this.placePart("tail_mid", -4.2F, 2.2F);
        this.placePart("tail_tip", -5.6F, 2.1F);
    }

    public static AttributeSupplier.Builder createPostosuchusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 75.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REAR, REAR_NONE);
        builder.define(DATA_PANT, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new MarkGoal(this));
        this.goalSelector.addGoal(4, new CoverAmbushGoal(this));
        this.goalSelector.addGoal(4, new FarWaterGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Postosuchus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.gripped != null) return name + " (shaking its prey)";
        if (this.rival != null) return name + " (fighting for dominance)";
        if (this.isLurking()) return name + " (lying in wait in cover)";
        if (this.parched >= PARCHED_WEAK) return name + " (dying of thirst)";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The red Chinle skin is likelier in dry badlands and deserts, the dark Shadow one in dark forests. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        if ((biome.is(BiomeTags.IS_BADLANDS) || biome.value().getBaseTemperature() >= 1.5F) && this.random.nextInt(3) != 0) this.setVariantId(1);
        else if (biome.is(BiomeTags.IS_TAIGA) && this.random.nextInt(3) == 0) this.setVariantId(2);
        else this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return POSTO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** Four legs and a deep head: it bites (and shoves its rivals); no claw swipe, stomp or tail whip. */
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

    @Override
    public boolean holdsInJaws() {
        return this.gripped != null;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food (players on sight), guards its territory and fights back. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** ~4.6 m and half a tonne: the big theropods' prey or rival-in-passing, not their equal. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** Its own kind settle it with the dominance fight (see tickDominance); other hunters only when they start it. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Postosuchus) return false;
        return super.isRival(other);
    }

    /** Pairs with any adult of the other sex. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /**
     * People: when they attack it. With [aggression] carnivoresAttackPlayers (the default) on sight - inside its marked
     * territory after a brief rearing threat display (the warning, then the attack), beyond it at once. With it off:
     * only when it is hungry or hurt, or when they trespass after its warning.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!this.attackPlayersConfig() || this.isBaby()) return false;
        if (this.provokedBy(entity) || entity == this.getTarget()) return true;
        if (!super.canHuntPlayer(entity)) return false;
        boolean inside = this.inTerritory(entity.position());
        if (IndominusConfig.carnivoresAttackPlayers()) {
            return !inside || !IndominusConfig.postoRearing() || this.warnedFor(entity, DISPLAY_BEFORE_ATTACK);
        }
        return this.wantsFood() || this.needsHealing() || inside && this.warnedFor(entity, DISPLAY_BEFORE_ATTACK);
    }

    /** It gave this player the threat display at least {@code ticks} ago (and not over a minute ago). */
    private boolean warnedFor(LivingEntity e, long ticks) {
        long since = this.level().getGameTime() - this.warnedAt;
        return this.warned != null && this.warned.equals(e.getUUID()) && since >= ticks && since < 1200L;
    }

    /** Raw and cooked meat by hand (and raw fish, as every meat-eater). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON) || stack.is(Items.BEEF);
    }

    // =========================================================================== rearing up

    /** Why it is reared up now (REAR_*; synced). */
    public byte getRear() {
        return this.entityData.get(DATA_REAR);
    }

    public boolean isRearing() {
        return this.getRear() != REAR_NONE;
    }

    /** 0..1 how far it is reared up on its hind legs (client, eased; PostosuchusPoser). */
    public float rearAnim(float pt) {
        return Mth.lerp(pt, this.rearAnimO, this.rearAnim);
    }

    /** 0..1 panting in the drought heat (client, eased). */
    public float pantAnim(float pt) {
        return Mth.lerp(pt, this.pantAnimO, this.pantAnim);
    }

    public boolean isPanting() {
        return this.entityData.get(DATA_PANT);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.rearAnimO = this.rearAnim;
            this.pantAnimO = this.pantAnim;
            boolean up = this.isRearing() && !this.isBaby() && this.isAlive() && !this.isInWater();
            // a quick heave up onto the hind legs, a quicker drop back down
            this.rearAnim = up ? Math.min(1.0F, this.rearAnim + 0.09F) : Math.max(0.0F, this.rearAnim - 0.11F);
            this.pantAnim = this.isPanting() && this.isAlive() ? Math.min(1.0F, this.pantAnim + 0.05F) : Math.max(0.0F, this.pantAnim - 0.05F);
        }
    }

    private void updateRear() {
        byte r = REAR_NONE;
        if (IndominusConfig.postoRearing() && this.isAlive() && !this.isBaby() && !this.isInWater() && this.onGround()
                && this.gripped == null && !this.isLurking()) {
            IndominusState s = this.getBehaviourState();
            boolean down = s == IndominusState.SLEEP || s == IndominusState.REST || s == IndominusState.NEST || s == IndominusState.SUBMIT;
            if (!down) {
                if (this.fightRearTicks > 0) r = REAR_FIGHT;
                else if (this.displayRearTicks > 0) r = REAR_THREAT;
                else if (this.lookTicks > 0) r = REAR_LOOK;
            }
        }
        if (r != this.getRear()) this.entityData.set(DATA_REAR, r);
    }

    /** The threat display: reared up on its hind legs, jaws agape, the scutes up (at a player or a rival). */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (toward != null) this.turnBodyToward(toward.getX(), toward.getZ(), 60.0F);
        this.displayRearTicks = Math.max(this.displayRearTicks, ticks);
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    // =========================================================================== the territory: scent marks

    /** Its marks (oldest first; Jade shows how many). */
    public int markCount() {
        return this.marks.size();
    }

    /** The middle of its territory: its first mark (null: it has not marked one yet). */
    @Nullable
    public BlockPos territoryCentre() {
        return this.marks.isEmpty() ? null : this.marks.get(0);
    }

    /** Inside its marked territory (or, with no marks yet, near it)? */
    public boolean inTerritory(Vec3 p) {
        BlockPos c = this.territoryCentre();
        double r = IndominusConfig.postoTerritoryRadius();
        if (c == null) return p.distanceToSqr(this.position()) < 12.0D * 12.0D;
        return p.distanceToSqr(Vec3.atCenterOf(c)) < r * r;
    }

    /** The mark goal: time to mark, and a tree, a log or a rock near by to mark? */
    boolean wantsToMark() {
        if (!IndominusConfig.postoScentMarking() || this.markCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.isLurking() || this.gripped != null
                || this.getBehaviourState() != IndominusState.IDLE || this.isHungry() || this.isInWater()) {
            return false;
        }
        if (this.markTarget != null && this.markTicks > 0) return true;     // (an overmark already picked: go and do that one)
        this.markCooldown = 200;
        BlockPos spot = this.findMarkable();
        if (spot == null) return false;
        this.markTarget = spot;
        this.markTicks = 400;
        return true;
    }

    /** A tree trunk, a log or a rock at the foot of which it can stand, not too near one of its own marks. */
    @Nullable
    private BlockPos findMarkable() {
        BlockPos home = this.blockPosition();
        for (int i = 0; i < 32; i++) {
            BlockPos p = home.offset(this.random.nextInt(21) - 10, this.random.nextInt(5) - 2, this.random.nextInt(21) - 10);
            BlockState st = this.level().getBlockState(p);
            if (!st.is(BlockTags.LOGS) && !st.is(BlockTags.BASE_STONE_OVERWORLD) && !st.is(BlockTags.TERRACOTTA)) continue;
            if (!this.level().isEmptyBlock(p.above()) && !this.level().getBlockState(p.above()).is(BlockTags.LOGS)) continue;
            boolean close = false;
            for (BlockPos m : this.marks) close |= m.distSqr(p) < 6 * 6;
            if (close) continue;
            return p.immutable();
        }
        return null;
    }

    /** The mark goal, each tick: walk to the spot, turn its tail to it and mark it. */
    void tickMark() {
        if (this.markTarget == null || --this.markTicks <= 0) {
            this.endMark();
            return;
        }
        Vec3 spot = Vec3.atCenterOf(this.markTarget);
        double d = this.position().distanceToSqr(spot.x, this.getY(), spot.z);
        float s = this.sizeScale() / MODEL_SCALE;
        double reach = 1.6D + 2.0D * s;
        if (d > reach * reach) {
            if (this.markTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        // the rump to the mark: it faces away from it
        this.turnBodyToward(this.getX() * 2.0D - spot.x, this.getZ() * 2.0D - spot.z, 30.0F);
        if (this.isActionLocked()) return;
        this.playAction(IndominusAction.SCRATCH);
        this.addMark(this.markTarget);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FALLING_HONEY, spot.x, spot.y + 0.4D, spot.z, 6, 0.3D, 0.3D, 0.3D, 0.0D);
            sl.sendParticles(ParticleTypes.EFFECT, spot.x, spot.y + 0.6D, spot.z, 4, 0.4D, 0.3D, 0.4D, 0.0D);
        }
        ModLog.info("{} scent-marks its territory at {} ({} marks)", ModLog.who(this), ModLog.pos(spot), this.marks.size());
        this.markTarget = null;
        this.markCooldown = 2400 + this.random.nextInt(2400);
    }

    private void addMark(BlockPos p) {
        this.marks.add(p.immutable());
        while (this.marks.size() > MAX_MARKS) this.marks.remove(0);
    }

    void endMark() {
        this.markTarget = null;
        this.markTicks = 0;
    }

    boolean isMarking() {
        return this.markTarget != null;
    }

    /** Whose territory (a stranger's marks) is it standing in? Sniffed every few seconds. */
    private void tickSmell() {
        if (--this.smellCheck > 0) return;
        this.smellCheck = 100;
        if (!IndominusConfig.postoScentMarking() || this.isBaby() || this.getTarget() != null || this.rival != null) return;
        for (Postosuchus owner : this.level().getEntitiesOfClass(Postosuchus.class, this.getBoundingBox().inflate(64.0D),
                o -> o != this && o.isAlive() && !o.isBaby() && !this.isClanmate(o) && !o.marks.isEmpty())) {
            BlockPos near = null;
            for (BlockPos m : owner.marks) if (m.distSqr(this.blockPosition()) < 6 * 6) near = m;
            if (near == null) continue;
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNIFF);
            boolean weaker = this.getHealth() / this.getMaxHealth() < owner.getHealth() / owner.getMaxHealth() - 0.1F
                    || this.getBbWidth() * this.getBbHeight() < owner.getBbWidth() * owner.getBbHeight() * 0.85F;
            if (weaker) {
                // it keeps out: back the way it came, away from the mark
                Vec3 away = this.position().subtract(Vec3.atCenterOf(near)).normalize().scale(14.0D).add(this.position());
                this.getNavigation().moveTo(away.x, away.y, away.z, SPEED_WALK);
                ModLog.info("{} smells the marks of {} and keeps out of its territory", ModLog.who(this), ModLog.who(owner));
            } else {
                // it overmarks the stranger's mark - and the owner, if it is near, comes to challenge it
                this.markTarget = near;
                this.markTicks = 300;
                this.markCooldown = 0;
                ModLog.info("{} smells the marks of {} and OVERMARKS them", ModLog.who(this), ModLog.who(owner));
                if (owner.distanceToSqr(this) < 40.0D * 40.0D) owner.challenge(this);
            }
            return;
        }
    }

    // =========================================================================== the threat display at players in its territory

    private void tickTerritory() {
        if (--this.territoryCheck > 0) return;
        this.territoryCheck = 10;
        if (!IndominusConfig.postoRearing() || this.isBaby() || this.getTarget() != null || this.isSleeping() || this.isLurking()
                || this.rival != null || this.isInWater()) {
            return;
        }
        Player p = this.level().getNearestPlayer(this, 20.0D);
        if (p == null || p.isCreative() || p.isSpectator() || !this.inTerritory(p.position()) || !this.canSee(p, true)) return;
        if (this.warned != null && this.warned.equals(p.getUUID()) && this.level().getGameTime() - this.warnedAt < 1200L) return;
        this.warned = p.getUUID();
        this.warnedAt = this.level().getGameTime();
        this.displayAt(p, (int) DISPLAY_BEFORE_ATTACK + 10);
        ModLog.info("{} rears up in a threat display at {} in its territory", ModLog.who(this), ModLog.who(p));
    }

    // =========================================================================== dominance fights

    /** The rival it is fighting for dominance with (Jade). */
    @Nullable
    public Postosuchus getRival() {
        return this.rival;
    }

    /** Can these two fight for dominance? Two healthy adults of different families that aren't courting each other. */
    private boolean fightsWith(Postosuchus o) {
        return o != this && o.isAlive() && !o.isBaby() && !this.isBaby() && !this.isClanmate(o) && o.rival == null
                && o.fightCooldown <= 0 && !(this.isInLove() || o.isInLove())
                && o.getHealth() > o.getMaxHealth() * 0.6F && this.getHealth() > this.getMaxHealth() * 0.6F;
    }

    /** The owner of a territory goes for a stranger: the dominance fight starts. */
    void challenge(Postosuchus stranger) {
        if (!IndominusConfig.postoDominanceFights() || this.rival != null || this.fightCooldown > 0 || !this.fightsWith(stranger)) return;
        this.beginFight(stranger);
    }

    private void beginFight(Postosuchus other) {
        ModLog.info("{} and {} FIGHT FOR DOMINANCE", ModLog.who(this), ModLog.who(other));
        for (Postosuchus p : new Postosuchus[] {this, other}) {
            Postosuchus o = p == this ? other : this;
            p.rival = o;
            p.fightTicks = 600;
            p.fightStartHealth = p.getHealth();
            p.fightRearTicks = 40;
            p.endLurk(false);
            p.endMark();
            p.setTarget(o);
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
    }

    private void tickDominance() {
        if (this.fightCooldown > 0) this.fightCooldown--;
        if (this.shoveCooldown > 0) this.shoveCooldown--;
        Postosuchus o = this.rival;
        if (o != null) {
            if (!o.isAlive() || o.rival != this || --this.fightTicks <= 0 || this.distanceToSqr(o) > 32.0D * 32.0D) {
                this.endFight();
                return;
            }
            if (this.getTarget() != o) this.setTarget(o);
            // now and then up on the hind legs, roaring at each other
            if (this.tickCount % 60 == 0 && this.random.nextInt(3) == 0) {
                this.fightRearTicks = 30;
                if (!this.isActionLocked()) this.playAction(this.random.nextBoolean() ? IndominusAction.ROAR : IndominusAction.HISS);
            }
            // the one that has taken the worse of it gives way
            float lost = (this.fightStartHealth - this.getHealth()) / this.getMaxHealth();
            if (lost > 0.3F || this.getHealth() < this.getMaxHealth() * 0.4F) this.giveWay(o);
            return;
        }
        if (!IndominusConfig.postoDominanceFights() || this.isBaby() || this.fightCooldown > 0 || this.tickCount % 40 != 0
                || this.getTarget() != null || this.isSleeping()) {
            return;
        }
        // a stranger close by, or one inside its marked territory: a challenge
        double reach = this.marks.isEmpty() ? 14.0D : IndominusConfig.postoTerritoryRadius();
        Postosuchus stranger = this.level().getEntitiesOfClass(Postosuchus.class, this.getBoundingBox().inflate(reach, 6.0D, reach),
                        p -> this.fightsWith(p) && (p.distanceToSqr(this) < 14.0D * 14.0D || this.inTerritory(p.position())) && this.canSee(p, true))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (stranger != null && this.random.nextInt(2) == 0) this.beginFight(stranger);
    }

    /** It has had enough: it gives way and slinks off; the winner roars and keeps the ground. */
    private void giveWay(Postosuchus winner) {
        ModLog.info("{} GIVES WAY to {} and leaves its ground", ModLog.who(this), ModLog.who(winner));
        this.endFight();
        winner.endFight();
        this.beginSubmit(winner, 160, true);
        this.ignoreTarget(winner, 2400);
        winner.ignoreTarget(this, 2400);
        this.fightCooldown = 2400;
        winner.fightCooldown = 1200;
        winner.fightRearTicks = 40;
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        // the loser's marks near the winner's ground are no longer its
        this.marks.removeIf(m -> winner.inTerritory(Vec3.atCenterOf(m)));
    }

    private void endFight() {
        if (this.rival == null) return;
        Postosuchus o = this.rival;
        this.rival = null;
        this.fightTicks = 0;
        if (this.getTarget() == o) this.setTarget(null);
        if (this.fightCooldown < 600) this.fightCooldown = 600;
    }

    /** A dominance fight: it shoves and bites at half strength instead of the killing bite. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.gripped != null) return true;                              // (holding prey: the hunt goal waits)
        if (this.displayRearTicks > 0 && target instanceof Player) return true;   // (the threat display: it holds its ground)
        if (!sees || this.isBaby() || this.isActionLocked() || this.isAttacking()) return false;
        if (target == this.rival && this.shoveCooldown <= 0 && this.inArc(target, 7.0D, 55.0F, false)) {
            this.shoveCooldown = 25 + this.random.nextInt(20);
            this.startAttack(this.random.nextInt(3) == 0 ? IndominusAction.BITE : IndominusAction.HEADBUTT, target);
            return true;
        }
        return false;
    }

    // =========================================================================== scattering the small hunters (the Coelophysis)

    /** A small hunter it chases off (not prey to it right now): a little meat-eater it dwarfs, or a wolf or a fox. */
    private boolean smallHunter(LivingEntity e) {
        if (e instanceof Postosuchus || !e.isAlive()) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && r.isSmallDinosaur() && !r.isBaby() && dwarfs(this, r) && !r.isAlly(this);
        if (e instanceof Wolf w) return !w.isTame();
        return e instanceof Fox;
    }

    private void tickScatter() {
        if (this.scatterCooldown > 0) this.scatterCooldown--;
        if (--this.scatterCheck > 0) return;
        this.scatterCheck = 40;
        if (!IndominusConfig.postoScattersPacks() || this.isBaby() || this.scatterCooldown > 0 || this.isSleeping() || this.gripped != null
                || this.rival != null || this.isLurking()) {
            return;
        }
        Vec3 kill = this.getKillSpot();
        List<LivingEntity> pack = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14.0D, 5.0D, 14.0D),
                e -> this.smallHunter(e) && this.canSee(e, true));
        if (pack.isEmpty()) return;
        boolean atKill = kill != null && pack.stream().anyMatch(e -> e.position().distanceToSqr(kill) < 8.0D * 8.0D);
        if (pack.size() < 2 && !atKill) return;                               // one alone is no pack: it ignores it
        if (this.getTarget() != null && !pack.contains(this.getTarget())) return;   // (busy with its own quarry)
        LivingEntity lead = pack.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        ModLog.info("{} DRIVES OFF a pack of {} small hunters{}", ModLog.who(this), pack.size(), atKill ? " from its kill" : "");
        this.scatterCooldown = 300;
        this.turnBodyToward(lead.getX(), lead.getZ(), 90.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
        this.displayRearTicks = Math.max(this.displayRearTicks, 25);
        // the rush: a few strides at the nearest
        this.getNavigation().moveTo(lead, SPEED_RUN);
        for (LivingEntity e : pack) {
            if (e instanceof IndominusRex r) {
                if (r.getTarget() == this) r.setTarget(null);
                r.fleeFrom(this, 160);
            } else if (e instanceof Mob m) {
                if (m.getTarget() == this) m.setTarget(null);
                Vec3 away = m.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
                away = m.position().add(away.normalize().scale(16.0D));
                m.getNavigation().moveTo(away.x, away.y, away.z, 1.5D);
            }
        }
    }

    // =========================================================================== hunting: herd stragglers

    /**
     * The Placerias herd: hunting a herd animal, it switches (early in the chase) to the member furthest from the others
     * - or a weak one.
     */
    private void tickStraggler() {
        if (--this.stragglerCheck > 0) return;
        this.stragglerCheck = 30;
        LivingEntity t = this.getTarget();
        if (!IndominusConfig.postoHerdStragglers() || t == null || t instanceof Player || t == this.rival || this.gripped != null
                || this.distanceToSqr(t) < 7.0D * 7.0D) {
            return;
        }
        List<LivingEntity> herd = this.level().getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                e -> e.isAlive() && e.getType() == t.getType());
        if (herd.size() < 3) return;                                          // no herd
        LivingEntity best = null;
        double bestScore = -1.0D;
        for (LivingEntity e : herd) {
            if (!this.isHuntable(e) || !this.canSee(e, true)) continue;
            double nearest = Double.MAX_VALUE;
            for (LivingEntity o : herd) if (o != e) nearest = Math.min(nearest, o.distanceToSqr(e));
            double score = Math.sqrt(nearest) + (1.0D - e.getHealth() / e.getMaxHealth()) * 10.0D - this.distanceTo(e) * 0.15D
                    + (e.isBaby() ? 3.0D : 0.0D);
            if (score > bestScore) {
                bestScore = score;
                best = e;
            }
        }
        if (best != null && best != t) {
            ModLog.info("{} picks out {} - the straggler of the herd", ModLog.who(this), ModLog.who(best));
            this.setTarget(best);
        }
    }

    // =========================================================================== the ambush from cover

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    /** Ambush goal: hungry, not busy - a hiding place in thick cover (or the dark) near by? */
    boolean wantsToLurk() {
        if (!IndominusConfig.postoCoverAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.gripped != null || this.rival != null
                || this.parched >= PARCHED_SEARCH || this.getBehaviourState() != IndominusState.IDLE || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos spot = this.findCover();
        if (spot == null) return false;
        this.coverSpot = spot;
        this.lurkTicks = 1200 + this.random.nextInt(1200);
        ModLog.info("{} slips into cover at {} to lie in wait", ModLog.who(this), ModLog.pos(Vec3.atBottomCenterOf(spot)));
        return true;
    }

    /** The best-hidden reachable spot near by: thick foliage round it (darkness helps at night). */
    @Nullable
    private BlockPos findCover() {
        BlockPos home = this.blockPosition();
        boolean night = this.level().isNight();
        int r = (int) COVER_SEARCH;
        BlockPos best = null;
        double bestScore = night ? 1.0D : 2.0D;                        // a bare field is no hiding place
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, 0, this.random.nextInt(2 * r + 1) - r);
            p = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (Math.abs(p.getY() - home.getY()) > 4 || !this.bodyFits(stand)) continue;
            double score = this.coverAround(stand, 2, 3);
            if (night) score += (15 - this.level().getMaxLocalRawBrightness(p)) / 8.0D;
            score -= stand.distanceTo(this.position()) * 0.05D;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Ambush goal, each tick: settle into the spot, sink low and wait; a quarry passing near gets the burst. */
    void tickLurk() {
        if (this.coverSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.coverSpot);
        if (this.position().distanceToSqr(spot) > 2.0D * 2.0D) {
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        this.getNavigation().stop();
        if (!this.isCrouchedLow()) this.setCrouchedLow(true);
        if (this.lurkTicks % 120 == 0) this.playSound(ModSounds.POSTO_BREATH.get(), 0.4F, this.getVoicePitch());
        if (this.lurkTicks % 5 != 0) return;
        double reach = STRIKE_RANGE * this.sizeScale() / POSTO_MODEL_SCALE;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 4.0D, reach),
                        e -> e != this && e.isAlive() && !(e instanceof Postosuchus p && this.isClanmate(p)) && this.isHuntable(e)
                                && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.burstOut(quarry);
    }

    /** Out of hiding: the driving lunge at the quarry - the first bite harder. */
    private void burstOut(LivingEntity quarry) {
        ModLog.info("{} BURSTS out of cover at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 800;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        this.turnBodyToward(quarry.getX(), quarry.getZ(), 180.0F);
        Vec3 dir = quarry.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() > 1.0E-4D) {
            dir = dir.normalize().scale(0.65D);
            this.setDeltaMovement(this.getDeltaMovement().add(dir.x, 0.2D, dir.z));
            this.hasImpulse = true;
        }
        this.playAction(IndominusAction.POUNCE);
        this.getNavigation().moveTo(quarry, SPEED_RUN);
        this.playSound(ModSounds.POSTO_ATTACK.get(), 2.0F, this.getVoicePitch());
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkTicks > 0 && timedOut) ModLog.debug("{} gives up waiting in cover", ModLog.who(this));
        if (this.lurkTicks > 0 || this.coverSpot != null) this.setCrouchedLow(false);
        this.lurkTicks = 0;
        this.coverSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== attacks: the bite, grab and shake

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            // the dominance shove: the head swung into the rival - more bruise than wound
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.5D * s + 2.0D + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 0.4F, 1.5F);
                if (target instanceof Postosuchus p) p.fightRearTicks = Math.max(p.fightRearTicks, 20);
            }
            return;
        }
        if (action == IndominusAction.GRAB) return;                            // (the shake on a player: dealt when it starts)
        boolean ambush = this.ambushBite && action == IndominusAction.BITE;
        if (ambush) this.ambushBite = false;
        boolean contest = target == this.rival && target != null;
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || this.getLastHurtMob() != target || target.getHealth() >= before
                || !target.isAlive()) {
            return;
        }
        if (contest) {
            // a dominance bite: half of it is given back (it isn't meant to kill)
            target.heal((before - target.getHealth()) * 0.5F);
            return;
        }
        if (ambush) {
            ModLog.info("{} AMBUSH BITE on {}", ModLog.who(this), ModLog.who(target));
            this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.2F);
        }
        // the serrated teeth: a bleeding wound now and then
        if (target.isAlive() && this.random.nextInt(3) == 0 && !(target instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            if (old == null) target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100, 0), this);
        }
        if (target.isAlive()) this.tryGrab(target);
    }

    /** Small enough to seize in the jaws and shake: about its own size or smaller. */
    private boolean grabbable(LivingEntity e) {
        return e.getBbWidth() * e.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * GRAB_MAX_AREA && e.getBbWidth() <= this.getBbWidth() + 0.3F;
    }

    private void tryGrab(LivingEntity target) {
        if (!IndominusConfig.postoGrabAndShake() || this.isBaby() || this.gripped != null || this.gripCooldown > 0) return;
        if (target.isPassenger() || target.isVehicle() || target instanceof FlyingAnimal || target.isInWater() || !this.grabbable(target)) return;
        if (target instanceof Postosuchus p && (p == this.rival || this.isClanmate(p))) return;
        if (target instanceof Player p) {
            if (p.isCreative() || p.isSpectator()) return;
            // a player is seized, shaken - and thrown
            this.gripCooldown = 120;
            this.playAction(IndominusAction.GRAB);
            this.hurtOne(p, 0.5F, 0.0F);
            if (p.isAlive()) {
                p.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120, 0), this);
                Vec3 fling = p.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                fling = fling.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : fling.normalize();
                p.push(fling.x * 0.9D, 0.45D, fling.z * 0.9D);
                p.hurtMarked = true;
            }
            ModLog.info("{} SEIZES {} and SHAKES and throws them", ModLog.who(this), ModLog.who(p));
            return;
        }
        this.gripped = target;
        this.gripTicks = 40 + this.random.nextInt(20);
        this.gripEscape = 0.0F;
        this.setHoldingPrey(true);
        this.getNavigation().stop();
        this.playAction(IndominusAction.GRAB);
        this.playSound(ModSounds.POSTO_GROWL.get(), 1.5F, this.getVoicePitch());
        ModLog.info("{} SEIZES {} in its jaws", ModLog.who(this), ModLog.who(target));
    }

    /** Where seized prey is held: in front of the jaws. */
    private Vec3 jawPoint() {
        float s = this.sizeScale() / MODEL_SCALE;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return this.position().add(-Mth.sin(yaw) * 4.3D * s, 0.0D, Mth.cos(yaw) * 4.3D * s);
    }

    private void tickGrip() {
        if (this.gripCooldown > 0) this.gripCooldown--;
        LivingEntity prey = this.gripped;
        if (prey == null) return;
        if (!prey.isAlive() || prey.isRemoved() || this.isDeadOrDying() || prey.level() != this.level() || prey.isInWater()
                || this.distanceTo(prey) > 8.0D) {
            this.releaseGrip(false);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        Vec3 jaw = this.jawPoint();
        Vec3 at = new Vec3(jaw.x, prey.getY(), jaw.z);
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0.0F;
        if (prey.position().distanceToSqr(at) > 0.04D) {
            if (prey instanceof ServerPlayer sp) sp.teleportTo(at.x, at.y, at.z);
            else prey.moveTo(at.x, at.y, at.z, prey.getYRot(), prey.getXRot());
        }
        prey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 4, false, false), this);
        if (--this.gripTicks % 12 == 0 && this.gripTicks > 0) {
            this.hurtOne(prey, 0.35F, 0.0F);
            if (!this.isActionLocked()) this.playAction(IndominusAction.SHAKE);
        }
        if (this.gripTicks <= 0) {
            // flung aside, torn
            ModLog.info("{} shakes {} and flings it aside", ModLog.who(this), ModLog.who(prey));
            this.releaseGrip(true);
            if (prey.isAlive()) {
                this.hurtOne(prey, 0.6F, 0.0F);
                float yaw = (this.yBodyRot + (this.random.nextBoolean() ? 90.0F : -90.0F)) * Mth.DEG_TO_RAD;
                prey.push(-Mth.sin(yaw) * 0.8D, 0.35D, Mth.cos(yaw) * 0.8D);
                prey.hurtMarked = true;
            }
        }
    }

    private void releaseGrip(boolean finished) {
        LivingEntity prey = this.gripped;
        this.gripped = null;
        this.gripTicks = 0;
        this.setHoldingPrey(false);
        this.gripCooldown = finished ? 80 : 160;
        if (prey != null && prey.isAlive() && !finished) ModLog.info("{} loses its hold on {}", ModLog.who(this), ModLog.who(prey));
    }

    public boolean isGripping() {
        return this.gripped != null;
    }

    // =========================================================================== the drought

    /** A hot, dry land in the open sun at midday: deserts, badlands, savanna (no rain falls there). */
    private boolean inDroughtHeat() {
        if (this.isInWater() || this.level().isRaining() || !this.level().isDay()) return false;
        Holder<Biome> biome = this.level().getBiome(this.blockPosition());
        if (biome.value().hasPrecipitation() || biome.value().getBaseTemperature() < 1.0F) return false;
        return this.level().canSeeSky(this.blockPosition().above(2));
    }

    /** How parched it is (0 fine; Jade). */
    public int getParched() {
        return this.parched;
    }

    private void tickDrought() {
        if (this.waterSearchCooldown > 0) this.waterSearchCooldown--;
        if (--this.droughtCheck > 0) return;
        this.droughtCheck = 20;
        if (!IndominusConfig.postoDrought() || this.isBaby()) {
            this.parched = 0;
        } else if (this.isThirsty() && this.inDroughtHeat()) {
            this.parched += 20;
        } else if (!this.isThirsty() || this.isInWater()) {
            this.parched = Math.max(0, this.parched - 200);              // drinking (or lying in the water) brings it back
        } else {
            this.parched = Math.max(0, this.parched - 10);               // in the shade it recovers a little
        }
        boolean pant = this.parched >= PARCHED_SEARCH && this.isAlive();
        if (pant != this.entityData.get(DATA_PANT)) this.entityData.set(DATA_PANT, pant);
        if (this.parched >= PARCHED_WEAK) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false));
            this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false));
        }
        if (this.parched >= PARCHED_DYING && this.tickCount % 100 < 20) {
            ModLog.info("{} is dying of thirst and heat", ModLog.who(this));
            this.hurt(this.damageSources().dryOut(), 1.0F);
        }
    }

    /** Far-water goal: parched, it searches far and wide (40 blocks) for water - the drink goal takes over near it. */
    boolean wantsFarWater() {
        if (this.parched < PARCHED_SEARCH || this.waterSearchCooldown > 0 || this.getTarget() != null || this.isInWater()
                || this.getBehaviourState() != IndominusState.IDLE) {
            return false;
        }
        this.waterSearchCooldown = 200;
        this.farWater = this.findFarWater();
        if (this.farWater != null) ModLog.info("{} is parched and heads for water at {}", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(this.farWater)));
        return this.farWater != null;
    }

    @Nullable
    private BlockPos findFarWater() {
        BlockPos home = this.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -40; dx <= 40; dx += 4) {
            for (int dz = -40; dz <= 40; dz += 4) {
                BlockPos top = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, home.offset(dx, 0, dz)).below();
                if (!this.level().getFluidState(top).is(FluidTags.WATER) || Math.abs(top.getY() - home.getY()) > 12) continue;
                double d = top.distSqr(home);
                if (d < bestD) {
                    bestD = d;
                    best = top.immutable();
                }
            }
        }
        return best;
    }

    void tickFarWater() {
        if (this.farWater == null) return;
        if (this.getNavigation().isDone() || this.tickCount % 20 == 0) {
            this.getNavigation().moveTo(this.farWater.getX() + 0.5D, this.farWater.getY() + 1.0D, this.farWater.getZ() + 0.5D, SPEED_WALK);
        }
    }

    boolean farWaterDone() {
        return this.farWater == null || this.position().distanceToSqr(Vec3.atCenterOf(this.farWater)) < 6.0D * 6.0D
                || !this.isThirsty() || this.getTarget() != null;
    }

    void endFarWater() {
        this.farWater = null;
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endLurk(false);
        this.endMark();
        Entity attacker = source.getEntity();
        if (this.gripped != null) {
            if (attacker == this.gripped) this.gripEscape += amount;
            if (this.gripEscape >= 8.0F || attacker != this.gripped && amount >= 6.0F) this.releaseGrip(false);
        }
        // a stranger of its kind that bites it outside a fight: the dominance fight starts
        if (attacker instanceof Postosuchus other && this.rival == null && IndominusConfig.postoDominanceFights() && this.fightsWith(other)
                && other.rival == null) {
            this.beginFight(other);
        }
        return result;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        if (this.isLurking()) this.endLurk(false);
        this.endMark();
        this.farWater = null;
    }

    @Override
    public void die(DamageSource source) {
        if (this.rival != null) {
            this.rival.rival = null;
            this.rival = null;
        }
        if (this.gripped != null) this.releaseGrip(false);
        super.die(source);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.markCooldown > 0) this.markCooldown--;
        if (this.displayRearTicks > 0) this.displayRearTicks--;
        if (this.fightRearTicks > 0) this.fightRearTicks--;
        if (this.lookTicks > 0) this.lookTicks--;
        if (this.lookCooldown > 0) this.lookCooldown--;
        if (this.getTarget() == null && !this.isLurking()) this.ambushBite = false;
        // something heard: now and then it rears up to look over the cover
        if (this.getBehaviourState() == IndominusState.ALERT && this.lookCooldown <= 0 && this.random.nextInt(4) == 0) {
            this.lookTicks = 40;
            this.lookCooldown = 400;
        }
        this.tickGrip();
        this.tickTerritory();
        this.tickDominance();
        this.tickSmell();
        this.tickScatter();
        this.tickStraggler();
        this.tickDrought();
        this.updateRear();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.postoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.postoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.postoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.postoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.postoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.postoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Postosuchus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Postosuchus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int skin = mate instanceof Postosuchus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.POSTOSUCHUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, skin);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Postosuchus baby = ModEntities.POSTOSUCHUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Postosuchus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from a lab egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkPostosuchusSpawnRules(EntityType<Postosuchus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PostoLurkCooldown", this.lurkCooldown);
        tag.putInt("PostoMarkCooldown", this.markCooldown);
        tag.putInt("PostoFightCooldown", this.fightCooldown);
        tag.putInt("PostoParched", this.parched);
        ListTag list = new ListTag();
        for (BlockPos m : this.marks) list.add(NbtUtils.writeBlockPos(m));
        tag.put("PostoMarks", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("PostoLurkCooldown");
        this.markCooldown = tag.getInt("PostoMarkCooldown");
        this.fightCooldown = tag.getInt("PostoFightCooldown");
        this.parched = tag.getInt("PostoParched");
        this.marks.clear();
        ListTag list = tag.getList("PostoMarks", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size() && i < MAX_MARKS; i++) {
            int[] a = list.getIntArray(i);
            if (a.length == 3) this.marks.add(new BlockPos(a[0], a[1], a[2]));
        }
    }

    // =========================================================================== sounds (the Postosuchus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case BITE, ROAR, FRILL_DISPLAY, HISS, SNARL, CHIRP, STARTLE, GRAB -> ModSounds.POSTO_YOUNG.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.POSTO_CALL.get();
            case BITE, GRAB, POUNCE, SHAKE -> ModSounds.POSTO_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> ModSounds.POSTO_THREAT.get();
            case HEADBUTT, RUMBLE -> ModSounds.POSTO_GROWL.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.POSTO_AMBIENT.get();
            case SCRATCH, SNIFF, YAWN -> ModSounds.POSTO_BREATH.get();
            case STOMP, STAGGER -> ModSounds.POSTO_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.4F;
            case FRILL_DISPLAY, HISS, SNARL, HEADBUTT -> 1.5F;
            case SCRATCH, SNIFF, YAWN -> 0.6F;
            default -> super.volumeFor(action) * 0.75F;
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.POSTO_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking()) return null;                         // silent while it lies in wait
        if (this.isBaby()) return this.getTarget() == null ? ModSounds.POSTO_YOUNG.get() : null;
        if (this.gripped != null || this.rival != null) return ModSounds.POSTO_GROWL.get();
        if (this.isPanting()) return ModSounds.POSTO_BREATH.get();
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.REST || s == IndominusState.SLEEP || s == IndominusState.NEST) {
            return this.random.nextInt(3) == 0 ? ModSounds.POSTO_BREATH.get() : null;
        }
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        return base == null ? null : ModSounds.POSTO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.POSTO_YOUNG.get() : ModSounds.POSTO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.POSTO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.3F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.1F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.POSTO_STEP_RUN.get() : ModSounds.POSTO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.4F;
    }

    // =========================================================================== goals

    /** Scent marking: now and then, idle in its range, it walks to a tree, a log or a rock and marks it. */
    static final class MarkGoal extends Goal {
        private final Postosuchus rex;
        private int check;

        MarkGoal(Postosuchus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 60;
            return this.rex.isAlive() && this.rex.wantsToMark();
        }

        @Override
        public boolean canContinueToUse() {
            return this.rex.isAlive() && this.rex.isMarking() && this.rex.getTarget() == null && !this.rex.isRetreating();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.rex.tickMark();
        }

        @Override
        public void stop() {
            this.rex.endMark();
        }
    }

    /** The ambush from cover: the work is done by {@link #tickLurk}; this goal only holds the legs meanwhile. */
    static final class CoverAmbushGoal extends Goal {
        private final Postosuchus rex;
        private int check;

        CoverAmbushGoal(Postosuchus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 20;
            return this.rex.isAlive() && this.rex.wantsToLurk();
        }

        @Override
        public boolean canContinueToUse() {
            return this.rex.isAlive() && this.rex.isLurking() && this.rex.getTarget() == null && !this.rex.isRetreating()
                    && !this.rex.isFleeing();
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
            this.rex.endLurk(this.rex.getTarget() == null);
            this.rex.getNavigation().stop();
        }
    }

    /** The drought: parched, it walks to water it found far off (the drink goal takes over when it gets near). */
    static final class FarWaterGoal extends Goal {
        private final Postosuchus rex;
        private int check;

        FarWaterGoal(Postosuchus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0) return false;
            this.check = 40;
            return this.rex.isAlive() && this.rex.wantsFarWater();
        }

        @Override
        public boolean canContinueToUse() {
            return this.rex.isAlive() && !this.rex.farWaterDone();
        }

        @Override
        public void tick() {
            this.rex.tickFarWater();
        }

        @Override
        public void stop() {
            this.rex.endFarWater();
            this.rex.getNavigation().stop();
        }
    }
}
