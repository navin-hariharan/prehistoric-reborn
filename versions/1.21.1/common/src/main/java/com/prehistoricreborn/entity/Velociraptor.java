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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Velociraptor: the agile pack hunter (an original look for this mod: a sandy-khaki hide with dark tiger bands, a
 * cream belly, a dark slate band from the eye down the flank, a low crest and neck ruff of short quills). Built on
 * the shared senses and AI, with:
 * <ul>
 *   <li><b>The pack</b>: one that finds prey barks; every other Velociraptor within 48 blocks barks back and joins the
 *       hunt, and the pack shares what each of them sees. Attacked, it calls for help too. They never fight each
 *       other.</li>
 *   <li><b>The flank</b>: with two or more on the same quarry, the first comes straight at it while the others run
 *       wide to its sides - then they all close in at once ("clever girl").</li>
 *   <li><b>The pounce</b>: from 3.5 to 8 blocks it leaps, sickle claws first, and pins what it lands on.</li>
 *   <li><b>Doors</b>: it opens wooden doors with its claws and follows you in.</li>
 *   <li>Active by day, it rests in the noon heat and sleeps at night.</li>
 *   <li><b>Four colour schemes</b> (Slate, Fern, Dune, Ember); a hatchling takes a parent's.</li>
 *   <li><b>Partly tameable, as in the films</b>: a hatchling <b>imprints</b> on the player close by when it hatches
 *       (its trainer). It never belongs to anyone and stays dangerous: it does not attack its trainer while watched,
 *       but <b>turn your back</b> on it close by for a few seconds and it may test you and attack. The trainer's
 *       <b>Raptor Clicker</b> calls it (it comes, watches the trainer and calms down - a raptor that has turned on its
 *       trainer only calms if the trainer clicks while facing it) and, sneak-clicked at a creature, sends it after
 *       it. It goes for whatever hurts its trainer and whatever its trainer attacks.</li>
 * </ul>
 * Male and female, but (frog DNA) a group with no animal of the other sex can see one of them change sex.
 */
public class Velociraptor extends IndominusRex {

    /** Renderer scale: hips ~1.2 blocks up, ~4.5 blocks from snout to tail tip. */
    public static final float RAPTOR_MODEL_SCALE = 0.42F;
    /** The colour schemes, by variant id (textures/entity/velociraptor/<name>.png). */
    public static final String[] VARIANT_NAMES = {"slate", "fern", "dune", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/velociraptor/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/velociraptor/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How close its trainer must be for the clicker to reach it. */
    public static final double CLICKER_RANGE = 32.0D;
    /** Looked away from this long (ticks, close by), it may test its trainer. */
    private static final int TEMPTATION_LIMIT = 120;
    /** How far the bark carries: every other Velociraptor in this range comes to join the hunt. */
    public static final double PACK_RANGE = 48.0D;
    /** How far out to the quarry's side the flankers run before closing in. */
    private static final double FLANK_RADIUS = 4.5D;
    /** Ticks into DOOR_OPEN when the claws have hooked the door and it swings open. */
    private static final int DOOR_OPEN_TICK = 22;

    private int callCooldown;
    private int answerIn;
    private int pounceCooldown = 40;
    /** Ticks spent running wide on this quarry (the flank ends after a while: then it closes in). */
    private int flankTicks;
    @Nullable
    private LivingEntity flankQuarry;
    /** Playing the ROAR action as the pack's bark (soundFor picks the bark). */
    private boolean calling;
    private boolean answering;
    @Nullable
    private LivingEntity lastCalledFor;
    // ---- doors
    @Nullable
    private BlockPos doorPos;
    private int doorTicks;
    private int doorCooldown;
    @Nullable
    private Path pausedPath;
    // ---- the bond (imprinting, the clicker)
    @Nullable
    private java.util.UUID trainer;
    private String trainerName = "";
    /** Grows while its trainer is close and looking away; past TEMPTATION_LIMIT it may turn on them. */
    private int temptation;
    /** It has turned on its trainer (until a click while facing it, or it gives up). */
    private boolean turned;
    private int turnedTicks;
    /** Called by the clicker: comes to its trainer and watches them. */
    private int attentionTicks;
    private int lastClickTick = -100000;
    /** A creature its trainer sent it after (or that hurt / was attacked by its trainer). */
    @Nullable
    private LivingEntity ordered;
    private int orderedUntil;

    public Velociraptor(EntityType<? extends Velociraptor> type, Level level) {
        super(type, level);
        this.xpReward = 25;
        // the head at the end of the S-neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.0F, 3.3F);
        this.placePart("neck", 2.3F, 2.9F);
        this.placePart("tail_base", -1.9F, 2.2F);
        this.placePart("tail_mid", -3.5F, 2.1F);
        this.placePart("tail_tip", -5.3F, 1.9F);
        if (this.getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);                   // its paths may go through closed wooden doors (it opens them)
        }
    }

    public static AttributeSupplier.Builder createVelociraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.05D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0D);
    }

    // =========================================================================== identity & body

    /** Small: prey for the big predators, not a rival of theirs. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** A pack animal that never fights its own kind: any adult of its kind is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Velociraptor";
    }

    @Override
    public String variantName() {
        String name = this.colourName();
        if (this.trainer != null) name += this.turned ? " (TURNED on " + this.trainerName + ")" : " (imprinted on " + this.trainerName + ")";
        return this.doorTicks > 0 ? name + " (opening a door)" : name;
    }

    /** Its colour scheme's name (a raptor built on this class has its own). */
    protected String colourName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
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
        return RAPTOR_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** It goes through doorways after its quarry: no head-against-the-wall checks. */
    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    @Override
    public boolean entersBuildings() {
        return IndominusConfig.raptorOpensDoors() && !this.isBaby();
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

    // =========================================================================== attacks: the pounce and the flank

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.doorTicks > 0) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // the pounce: a leap across open ground, sickle claws first
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.5D && h < 8.0D && dy < 1.5D && dy > -3.0D
                && this.clearSight(target) && this.random.nextInt(3) == 0) {
            this.pounceAt(target);
            return true;
        }
        return this.flank(target, h);
    }

    /** A leap at the quarry, legs and sickle claws thrown forward (lands on it on tick 10). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 5.0D, 11.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.75D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 60 + this.random.nextInt(60);
    }

    /**
     * The flank: the pack's hunters on this quarry, oldest first; the first comes straight in, the others run out to
     * its sides (alternately left and right, further round for each one) before they close in. Returns true while it
     * is running wide.
     */
    private boolean flank(LivingEntity target, double h) {
        if (IndominusConfig.huntPackTactics()) return false;     // the pack's shared plan does it now (PackBlackboard)
        if (target != this.flankQuarry) {
            this.flankQuarry = target;
            this.flankTicks = 0;
        }
        if (this.flankTicks > 100 || h < 4.0D || h > 18.0D) return false;
        List<Velociraptor> pack = this.level().getEntitiesOfClass(Velociraptor.class, target.getBoundingBox().inflate(24.0D),
                r -> r.isAlive() && !r.isBaby() && r.getTarget() == target && this.isSameSpecies(r));
        if (pack.size() < 2) return false;
        pack.sort(Comparator.comparingInt(Velociraptor::getId));
        int index = pack.indexOf(this);
        if (index <= 0) return false;                         // the lead: straight in
        Velociraptor lead = pack.get(0);
        Vec3 from = new Vec3(lead.getX() - target.getX(), 0.0D, lead.getZ() - target.getZ());
        from = from.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : from.normalize();
        int side = index % 2 == 1 ? 1 : -1;
        double angle = side * Math.toRadians(70.0D + 25.0D * ((index - 1) / 2));
        Vec3 dir = from.yRot((float) angle);
        Vec3 spot = target.position().add(dir.scale(FLANK_RADIUS));
        if (this.position().distanceToSqr(spot.x, this.getY(), spot.z) < 2.0D * 2.0D) {
            this.flankTicks = 999;                            // in position: now close in
            return false;
        }
        if (this.flankTicks == 0) ModLog.info("{} runs WIDE to flank {} ({} of the pack)", ModLog.who(this), ModLog.who(target), pack.size());
        this.flankTicks += 24;                                 // (the hunt goal asks again in 24 ticks)
        this.getNavigation().moveTo(spot.x, target.getY(), spot.z, SPEED_RUN);
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        return true;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, 1.4F, 0.8F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);    // pinned down
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the pack

    /** Every Velociraptor is pack: they never fight each other (a raptor built on this class: its own kind). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return this.isSameSpecies(other) && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        if (other instanceof Velociraptor r && this.trainer != null && this.trainer.equals(r.trainer)) return false;   // one trainer's raptors
        return super.isRival(other);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering) return;
        // found something to hunt: the bark - the others come
        if (IndominusConfig.raptorPackCalls() && !this.isBaby() && target != this.lastCalledFor && this.callCooldown <= 0
                && !this.isSameSpecies(target)) {
            this.callPack(target, false);
        }
    }

    /** Barks for the pack: every other Velociraptor within {@link #PACK_RANGE} that isn't busy answers and joins the hunt. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || this.isSameSpecies(enemy)) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Velociraptor mate : this.level().getEntitiesOfClass(Velociraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && !r.isBaby() && this.isSameSpecies(r))) {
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
            mate.lastCalledFor = enemy;
            mate.callCooldown = 200;
            mate.answerIn = 6 + mate.random.nextInt(14);
            joined++;
            ModLog.info("{} answers the bark of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            this.bark();
            ModLog.info("{} BARKS for the pack against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private void bark() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(this.callSound(), 2.6F, this.getVoicePitch());
        }
    }

    /** The pack's bark (a raptor built on this class has its own). */
    protected SoundEvent callSound() {
        return ModSounds.RAPTOR_CALL.get();
    }

    /** Playing the ROAR action as the pack's bark (soundFor picks the bark). */
    protected boolean isCalling() {
        return this.calling;
    }

    /** The pack shares what it sees: another one hunting the same quarry has it in sight - this one knows where it is. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Velociraptor mate : this.level().getEntitiesOfClass(Velociraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && r.getTarget() == target && this.isSameSpecies(r))) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (this.doorTicks > 0) {                          // interrupted at the door
                this.doorTicks = 0;
                this.doorPos = null;
            }
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !this.isSameSpecies(attacker)
                    && this.callCooldown <= 0 && IndominusConfig.raptorPackCalls()) {
                this.callPack(attacker, true);
            }
        }
        return result;
    }

    // =========================================================================== doors

    private boolean closedWoodenDoor(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return state.getBlock() instanceof DoorBlock door && DoorBlock.isWoodenDoor(this.level(), pos) && !door.isOpen(state);
    }

    private BlockPos lowerHalf(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return pos.below();
        }
        return pos;
    }

    /** A closed wooden door on its path, within arm's reach - or right in front of it while it pushes against one. */
    @Nullable
    private BlockPos doorAhead() {
        Path path = this.getNavigation().getPath();
        double reach = 2.0D;
        if (path != null && !path.isDone()) {
            int end = Math.min(path.getNodeCount(), path.getNextNodeIndex() + 3);
            for (int i = Math.max(0, path.getNextNodeIndex() - 1); i < end; i++) {
                BlockPos node = path.getNodePos(i);
                for (BlockPos p : new BlockPos[]{node, node.above()}) {
                    if (this.closedWoodenDoor(p) && this.distanceToSqr(Vec3.atBottomCenterOf(p)) < reach * reach) return this.lowerHalf(p);
                }
            }
        }
        if (this.horizontalCollision) {
            float yaw = this.getYRot() * Mth.DEG_TO_RAD;
            Vec3 ahead = this.position().add(-Mth.sin(yaw) * 0.8D, 0.2D, Mth.cos(yaw) * 0.8D);
            BlockPos p = BlockPos.containing(ahead);
            if (this.closedWoodenDoor(p)) return this.lowerHalf(p);
            if (this.closedWoodenDoor(p.above())) return this.lowerHalf(p.above());
        }
        return null;
    }

    private void tickDoors() {
        if (this.doorCooldown > 0) this.doorCooldown--;
        if (this.doorTicks > 0) {
            this.continueDoor();
            return;
        }
        if (!this.entersBuildings() || this.doorCooldown > 0 || !this.onGround() || this.isActionLocked()
                || this.getBehaviourState() == IndominusState.SLEEP) {
            return;
        }
        BlockPos door = this.doorAhead();
        if (door != null) {
            ModLog.info("{} OPENS a door with its claws at {}", ModLog.who(this), door.toShortString());
            this.doorPos = door;
            this.doorTicks = IndominusAction.DOOR_OPEN.duration;
            this.pausedPath = this.getNavigation().getPath();
            this.getNavigation().stop();
            this.setCharging(false);
            this.playAction(IndominusAction.DOOR_OPEN);
        }
    }

    private void continueDoor() {
        BlockPos door = this.doorPos;
        int t = IndominusAction.DOOR_OPEN.duration - this.doorTicks;
        this.doorTicks--;
        if (door == null) {
            this.doorTicks = 0;
            return;
        }
        // hold still at the door, facing it, eyes on the handle
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        Vec3 c = Vec3.atCenterOf(door);
        this.turnBodyToward(c.x, c.z, 10.0F);
        this.getLookControl().setLookAt(c.x, c.y + 0.4D, c.z, 30.0F, 30.0F);
        if (t == DOOR_OPEN_TICK) {                            // (the door makes its own sound)
            BlockState state = this.level().getBlockState(door);
            if (state.getBlock() instanceof DoorBlock block && DoorBlock.isWoodenDoor(this.level(), door) && !block.isOpen(state)) {
                block.setOpen(this, this.level(), state, door, true);
            }
        }
        if (this.doorTicks <= 0) {
            this.doorCooldown = 25;
            this.doorPos = null;
            Path path = this.pausedPath;
            this.pausedPath = null;
            if (path != null && !path.isDone()) {
                this.getNavigation().moveTo(path, this.getTarget() != null ? SPEED_RUN : SPEED_WALK);
            }
        }
    }

    /** Working on a door in the way of its quarry (the hunt doesn't call it holed up). */
    @Override
    public boolean busyGettingIn() {
        return this.doorTicks > 0;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.getTarget() == null) this.flankQuarry = null;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive()) this.bark();   // the bark back
        this.tickDoors();
        this.tickBond();
    }

    // =========================================================================== the bond: imprinting and the clicker

    /** Just hatched near this player: it imprints on them - its trainer. */
    public void imprintOn(Player player) {
        this.trainer = player.getUUID();
        this.trainerName = player.getName().getString();
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, true);
        this.setPersistenceRequired();
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(this.imprintMessageKey(),
                net.minecraft.network.chat.Component.translatable(this.colourLangKey())), true);
        ModLog.info("{} IMPRINTS on {}", ModLog.who(this), player.getName().getString());
    }

    /** The message its trainer sees when it imprints. */
    protected String imprintMessageKey() {
        return "message.prehistoricreborn.raptor.imprinted";
    }

    /** The lang key of its colour scheme's name. */
    protected String colourLangKey() {
        return "variant.prehistoricreborn.velociraptor." + this.colourName();
    }

    public boolean isImprinted() {
        return this.trainer != null;
    }

    public boolean isTrainer(@Nullable net.minecraft.world.entity.Entity e) {
        return e != null && this.trainer != null && this.trainer.equals(e.getUUID());
    }

    public String trainerName() {
        return this.trainerName;
    }

    public boolean isTurned() {
        return this.turned;
    }

    /** Its trainer has been looking away a while: about to test them. */
    public boolean isRestless() {
        return this.temptation > TEMPTATION_LIMIT / 2;
    }

    @Nullable
    private Player trainerPlayer() {
        return this.trainer == null ? null : this.level().getPlayerByUUID(this.trainer);
    }

    /**
     * Its trainer's clicker: it stops, comes to them and watches them, calm (a raptor that has turned on its trainer
     * only listens if the trainer clicks while facing it). Returns whether it answered.
     */
    public boolean hearClicker(Player player) {
        if (!this.isTrainer(player) || !this.isAlive()) return false;
        if (this.turned && !this.isWatchedBy(player)) {
            ModLog.info("{} ignores the clicker: its trainer isn't facing it", ModLog.who(this));
            return false;
        }
        if (this.turned) ModLog.info("{} is CALMED by the clicker", ModLog.who(this));
        this.calmDown();
        this.temptation = 0;
        this.attentionTicks = 100;
        this.lastClickTick = this.tickCount;
        if (this.getTarget() != null && this.getTarget() != this.ordered) this.setTarget(null);
        if (this.getBehaviourState() == IndominusState.SLEEP) this.wakeUp();
        this.getLookControl().setLookAt(player, 30.0F, 30.0F);
        return true;
    }

    /** Sent after this creature by its trainer (the clicker), or after one that hurt / was attacked by its trainer. */
    public boolean order(LivingEntity target, int ticks) {
        if (this.isBaby() || target == this || !target.isAlive() || this.isTrainer(target)) return false;
        if (target instanceof Velociraptor other && other.trainer != null && other.trainer.equals(this.trainer)) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        this.calmDown();
        this.attentionTicks = 0;
        this.ordered = target;
        this.orderedUntil = this.tickCount + ticks;
        if (this.getBehaviourState() == IndominusState.SLEEP) this.wakeUp();
        if (this.getTarget() != target) {
            ModLog.info("{} goes after {} for its trainer {}", ModLog.who(this), ModLog.who(target), this.trainerName);
            this.setTarget(target);
        }
        return true;
    }

    /** The creature it was sent after, if any. */
    @Nullable
    protected LivingEntity orderedTarget() {
        return this.ordered;
    }

    /** Forget the creature it was sent after. */
    protected void clearOrder() {
        this.ordered = null;
    }

    private void calmDown() {
        if (this.turned) {
            this.turned = false;
            Player p = this.trainerPlayer();
            if (p != null && this.getTarget() == p) this.setTarget(null);
        }
        this.turnedTicks = 0;
    }

    private void turnOn(Player p) {
        ModLog.info("{} TESTS its trainer {} (looked away too long) - attacks", ModLog.who(this), p.getName().getString());
        this.turned = true;
        this.turnedTicks = 0;
        this.temptation = 0;
        if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
        this.setTarget(p);
    }

    private boolean defendable(LivingEntity e, Player p) {
        if (e == this || e == p || !e.isAlive() || e.level() != this.level()) return false;
        if (e instanceof Velociraptor other && other.trainer != null && other.trainer.equals(this.trainer)) return false;
        return !(e instanceof Player pl && (pl.isCreative() || pl.isSpectator()));
    }

    private void tickBond() {
        if (this.trainer == null) return;
        // the creature it was sent after
        if (this.ordered != null) {
            LivingEntity o = this.ordered;
            if (!o.isAlive() || o.isRemoved() || o.level() != this.level() || this.tickCount > this.orderedUntil) {
                this.ordered = null;
            } else if (this.getTarget() != o && this.canAttack(o)) {
                this.setTarget(o);
            }
        }
        Player p = this.trainerPlayer();
        if (p == null || !p.isAlive() || p.isSpectator()) {
            this.calmDown();
            this.temptation = 0;
            return;
        }
        double d = this.distanceTo(p);
        if (this.turned) {
            if (++this.turnedTicks > 400 || d > 24.0D || p.isCreative()) {
                ModLog.info("{} gives up on its trainer and calms down", ModLog.who(this));
                this.calmDown();
            } else if (this.getTarget() != p) {
                this.setTarget(p);
            }
            return;
        }
        // it goes for what hurts its trainer, and for what its trainer attacks
        if (this.tickCount % 10 == 0 && d < CLICKER_RANGE && !this.isBaby()) {
            LivingEntity attacker = p.getLastHurtByMob();
            if (attacker != null && p.tickCount - p.getLastHurtByMobTimestamp() < 100 && this.defendable(attacker, p) && attacker != this.ordered) {
                this.order(attacker, 600);
            } else {
                LivingEntity victim = p.getLastHurtMob();
                if (victim != null && p.tickCount - p.getLastHurtMobTimestamp() < 100 && this.defendable(victim, p) && victim != this.ordered) {
                    this.order(victim, 600);
                }
            }
        }
        // called by the clicker: it comes and watches its trainer; for a while after, it keeps near them
        if (this.attentionTicks > 0) {
            this.attentionTicks--;
            if (this.getTarget() == null) {
                if (d > 3.5D) this.getNavigation().moveTo(p, SPEED_TROT);
                else this.getNavigation().stop();
                this.getLookControl().setLookAt(p, 30.0F, 30.0F);
            }
        } else if (this.getTarget() == null && this.tickCount - this.lastClickTick < 2400 && d > 10.0D && d < 64.0D) {
            this.getNavigation().moveTo(p, SPEED_TROT);
        }
        // never take your eyes off it: close by and not watched, it grows tempted - and may test its trainer
        boolean awake = this.getBehaviourState() != IndominusState.SLEEP;
        if (!this.isBaby() && awake && d < 8.0D && !p.isCreative() && this.getTarget() == null && this.attentionTicks <= 0) {
            boolean watched = this.isWatchedBy(p) || this.tickCount - this.lastClickTick < 100;
            this.temptation = watched ? Math.max(0, this.temptation - 3) : this.temptation + (this.isHungry() ? 2 : 1);
            if (this.temptation > TEMPTATION_LIMIT && this.random.nextInt(30) == 0) this.turnOn(p);
        } else {
            this.temptation = Math.max(0, this.temptation - 1);
        }
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this.ordered && e.isAlive() && this.canAttack(e) && !this.isBaby()) return true;
        if (this.isTrainer(e)) return this.turned && e.isAlive();
        return super.isHuntable(e);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isTrainer(target) && !this.turned) return false;
        return super.canAttack(target);
    }

    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (this.isTrainer(entity)) return this.turned && this.canHunt();
        return super.canHuntPlayer(entity);
    }

    /** It knows where the creature it was sent after is, seen or not. */
    @Override
    public boolean smells(LivingEntity target) {
        return target == this.ordered && target.isAlive() || super.smells(target);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.trainer != null) {
            tag.putUUID("Trainer", this.trainer);
            tag.putString("TrainerName", this.trainerName);
        }
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.trainer = tag.hasUUID("Trainer") ? tag.getUUID("Trainer") : null;
        this.trainerName = tag.getString("TrainerName");
    }

    /** Hunts by day, rests in the noon heat and sleeps at night. */
    @Override
    public boolean isRestTime() {
        long t = this.level().getDayTime() % 24000L;
        return t > 5000L && t < 7500L;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.raptorAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.raptorAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.raptorNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.raptorMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.raptorAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.raptorArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);              // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Velociraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.VELOCIRAPTOR_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Velociraptor baby = ModEntities.VELOCIRAPTOR.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** In packs of three or four in savannas and badlands, now and then. */
    public static boolean checkVelociraptorSpawnRules(EntityType<Velociraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        // (the cheap ground test first: the entity count searches a wide area)
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Velociraptor.class, new AABB(pos).inflate(96.0D)).size() < 5;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.RAPTOR_CALL.get() : ModSounds.RAPTOR_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.RAPTOR_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.RAPTOR_HISS.get();
            case STOMP, STAGGER -> ModSounds.RAPTOR_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.RAPTOR_AMBIENT.get();
            case DOOR_OPEN -> null;                               // (the door makes the sound)
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.8F : 2.4F;
            case HISS, SNARL -> 1.6F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isStalking() || this.doorTicks > 0) return null;
        return this.getTarget() != null ? ModSounds.RAPTOR_HISS.get() : ModSounds.RAPTOR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.RAPTOR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RAPTOR_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.5F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.RAPTOR_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.RAPTOR_STEP_RUN.get() : ModSounds.RAPTOR_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.05F + 0.35F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.22F;
    }
}
