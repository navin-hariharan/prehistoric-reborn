package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The ridden walk of a {@link GroundMount}: controls, stamina, the sprint charge, the seats, the saddle / sit / climb-on
 * interaction, and the bond with the friend who hand-feeds it. One per animal; see {@link GroundMount} for how a species
 * wires it in.
 *
 * <h2>Controls</h2>
 * <ul>
 *   <li><b>Forward / back</b>: it walks (backs up slowly); <b>look</b> to steer - it turns toward where you look at its own
 *       pace ({@link WalkMountProfile#turnRate}: a heavy animal swings round slowly); strafing barely moves it.</li>
 *   <li><b>Sprint</b>: the CHARGE - much faster while it has stamina; what it runs into that is small enough
 *       ({@link WalkMountProfile#chargeMaxSize}) is thrown aside and hurt (never its rider, the owner's side or its own
 *       kind). Out of stamina it can only walk; it gets its breath back walking or standing.</li>
 *   <li><b>Jump</b>: a jump if the profile has one, otherwise the species' {@link GroundMount#onRiderAction} (hold the
 *       key to charge it: the bar fills).</li>
 *   <li><b>Sneak</b>: get off (vanilla).</li>
 * </ul>
 * It steps up {@link WalkMountProfile#stepHeight} blocks while ridden, pushes through leaves and tramples snow layers
 * aside (only with mobGriefing on: otherwise it breaks nothing), swims with its riders if the profile says so (their
 * heads kept above the water) and otherwise won't walk into deep water.
 * <h2>Who runs what</h2>
 * The steering player's client moves it (vanilla sends the moves to the server, as for a horse); the server owns the
 * stamina, the charge flag, the knock-asides and the block changes.
 */
public class RiddenWalk {
    private static final ResourceLocation STEP_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "ridden_step_height");

    private final Mob mount;
    private final GroundMount ground;

    // ---- server
    @Nullable
    private Vec3 lastPos;
    private int readoutIn;
    private boolean warnedTired;
    private final Map<UUID, Long> knocked = new HashMap<>();
    // ---- the bond (saved)
    @Nullable
    private UUID bondOf;
    private int bond;
    private int bondNeeded = -1;

    public <T extends Mob & GroundMount> RiddenWalk(T mount) {
        this.mount = mount;
        this.ground = mount;
    }

    private WalkMountProfile profile() {
        return this.ground.walkProfile();
    }

    // =========================================================================== seats

    /** The steering rider: the first passenger, if it is the saddled, tamed adult's owner. */
    @Nullable
    public Player controller() {
        if (this.ground.isSaddled() && this.ground.isTame() && !this.mount.isBaby() && this.ground.canBeRidden()
                && this.mount.getFirstPassenger() instanceof Player p && this.ground.isOwnedBy(p)) {
            return p;
        }
        return null;
    }

    public boolean canAddPassenger(Entity passenger) {
        return this.mount.getPassengers().size() < this.profile().seatCount();
    }

    /** Each passenger in its seat (front: the one who steers), following the body's yaw. */
    public void positionRider(Entity passenger, Entity.MoveFunction callback) {
        int i = this.mount.getPassengers().indexOf(passenger);
        List<WalkMountProfile.Seat> seats = this.profile().seats();
        if (i < 0) return;
        WalkMountProfile.Seat seat = seats.get(Math.min(i, seats.size() - 1));
        float s = this.ground.seatScale();
        float yaw = this.mount.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double f = seat.forward() * s, side = seat.side() * s;
        Vec3 attach = passenger.getVehicleAttachmentPoint(this.mount);
        double bob = this.mount.isInWater() ? 0.0D : Math.sin(this.mount.walkAnimation.position() * 0.6D) * 0.04D
                * Math.min(1.0D, this.mount.walkAnimation.speed() * 2.0D);
        callback.accept(passenger, this.mount.getX() + fx * f + fz * side - attach.x,
                this.mount.getY() + seat.up() * s + bob - attach.y, this.mount.getZ() + fz * f - fx * side - attach.z);
    }

    /**
     * getDismountLocationForPassenger: off to its side onto the ground (as a horse lets its rider down: the rider's
     * side first, then the other, then behind and in front) - never dropped from the top of a 3-5 block tall back.
     * Falls back to its own feet (inside its hitbox: mobs don't collide with players) if there is no room around it.
     */
    public Vec3 dismountSpot(LivingEntity passenger) {
        float yaw = this.mount.getYRot();
        float first = passenger.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 90.0F : -90.0F;
        for (float turn : new float[] {first, -first, 180.0F, 0.0F}) {
            Vec3 at = this.dismountToward(yaw + turn, passenger);
            if (at != null) return at;
        }
        return this.mount.position();
    }

    @Nullable
    private Vec3 dismountToward(float yRot, LivingEntity passenger) {
        double d = (this.mount.getBbWidth() + passenger.getBbWidth() + 1.0E-5D) / 2.0D;
        float fx = -Mth.sin(yRot * Mth.DEG_TO_RAD), fz = Mth.cos(yRot * Mth.DEG_TO_RAD);
        float f = Math.max(Math.abs(fx), Math.abs(fz));
        double x = this.mount.getX() + fx * d / f, z = this.mount.getZ() + fz * d / f;
        double top = this.mount.getBoundingBox().maxY + 0.75D;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (net.minecraft.world.entity.Pose pose : passenger.getDismountPoses()) {
            // from a little below its feet (it may stand on a slope) up to above its back
            pos.set(x, this.mount.getBoundingBox().minY - 1.0D, z);
            while (pos.getY() < top) {
                double floor = this.mount.level().getBlockFloorHeight(pos);
                if (pos.getY() + floor > top) break;
                if (net.minecraft.world.entity.vehicle.DismountHelper.isBlockFloorValid(floor)) {
                    Vec3 at = new Vec3(x, pos.getY() + floor, z);
                    if (net.minecraft.world.entity.vehicle.DismountHelper.canDismountTo(this.mount.level(), passenger,
                            passenger.getLocalBoundsForPose(pose).move(at))) {
                        passenger.setPose(pose);
                        return at;
                    }
                }
                pos.move(net.minecraft.core.Direction.UP);
            }
        }
        return null;
    }

    // =========================================================================== steering (the rider's client)

    /** tickRidden: the body turns toward where the rider looks, at most turnRate degrees a tick. */
    public void steer(Player rider) {
        float want = rider.getYRot();
        float now = this.mount.getYRot();
        float d = Mth.wrapDegrees(want - now);
        float yaw = now + Mth.clamp(d, -this.profile().turnRate(), this.profile().turnRate());
        this.mount.setYRot(yaw);
        this.mount.setXRot(0.0F);
        this.mount.yRotO = yaw;
        this.mount.yBodyRot = yaw;
        this.mount.yHeadRot = yaw + Mth.clamp(Mth.wrapDegrees(want - yaw), -40.0F, 40.0F);
    }

    /** getRiddenInput: forward and back (strafing barely moves a big animal). */
    public Vec3 input(Player rider) {
        float strafe = rider.xxa * 0.15F;
        float forward = rider.zza;
        if (forward < 0.0F) forward *= (float) this.profile().backward();
        if (forward > 0.0F && !this.profile().swims()) {
            // it won't walk its riders into deep water
            BlockPos ahead = BlockPos.containing(this.mount.position().add(this.mount.getLookAngle().multiply(2.0D, 0.0D, 2.0D)));
            if (!this.mount.level().getFluidState(ahead).isEmpty() && !this.mount.level().getFluidState(ahead.below()).isEmpty()) forward = 0.0F;
        }
        return new Vec3(strafe, 0.0D, forward);
    }

    /** True while the rider sprints and it has the stamina (the charge). */
    public boolean charging(Player rider) {
        return rider.isSprinting() && rider.zza > 0.0F && this.ground.getRideStamina() > 0.05F && !this.mount.isInWater();
    }

    /** getRiddenSpeed: walk, or the sprint charge. */
    public float speed(Player rider) {
        double base = this.mount.getAttributeValue(Attributes.MOVEMENT_SPEED);
        return (float) (base * (this.charging(rider) ? this.profile().sprint() : this.profile().walk()));
    }

    /** travel(): before the vanilla move - a swimming mount keeps its riders' heads above the water. */
    public void beforeTravel() {
        if (this.controller() == null || !this.profile().swims() || !this.mount.isInWater()) return;
        double depth = this.mount.getFluidHeight(net.minecraft.tags.FluidTags.WATER);
        double want = this.mount.getBbHeight() * 0.62D;
        if (depth > want) {
            Vec3 v = this.mount.getDeltaMovement();
            this.mount.setDeltaMovement(v.x, Math.max(v.y, Math.min(0.12D, (depth - want) * 0.25D)), v.z);
        }
    }

    // =========================================================================== the jump key

    public boolean canJump() {
        return this.controller() != null && (this.profile().jump() <= 0.0D || this.mount.onGround());
    }

    /** The rider's client, on releasing jump. */
    public void jumpClient(int power) {
        if (this.controller() == null || this.profile().jump() <= 0.0D || !this.mount.onGround()) return;
        float p = Mth.clamp(power, 0, 100) / 100.0F;
        Vec3 v = this.mount.getDeltaMovement();
        this.mount.setDeltaMovement(v.x, this.profile().jump() * (0.4D + 0.6D * p), v.z);
        this.mount.hasImpulse = true;
    }

    /** The server, on releasing jump: no jump in the profile - the species' own move. */
    public void jumpServer(int power) {
        if (this.controller() == null) return;
        if (this.profile().jump() <= 0.0D) {
            this.ground.onRiderAction(Mth.clamp(power, 0, 100));
        } else {
            this.ground.setRideStamina(this.ground.getRideStamina() - 0.03F);
        }
    }

    // =========================================================================== ticking

    /** Every tick on both sides: the ridden step height. */
    public void tick() {
        AttributeInstance step = this.mount.getAttribute(Attributes.STEP_HEIGHT);
        if (step == null) return;
        boolean ridden = this.controller() != null;
        if (ridden && !step.hasModifier(STEP_ID)) {
            double add = this.profile().stepHeight() - step.getBaseValue();
            if (add > 0.0D) step.addTransientModifier(new AttributeModifier(STEP_ID, add, AttributeModifier.Operation.ADD_VALUE));
        } else if (!ridden && step.hasModifier(STEP_ID)) {
            step.removeModifier(STEP_ID);
        }
    }

    /** Server, every tick: stamina, the charge flag and what it ploughs aside, leaves and snow, the read-out. */
    public void serverTick() {
        Player rider = this.controller();
        Vec3 pos = this.mount.position();
        Vec3 delta = this.lastPos == null ? Vec3.ZERO : pos.subtract(this.lastPos);
        this.lastPos = pos;
        float stamina = this.ground.getRideStamina();
        double hs = delta.horizontalDistance();
        boolean charge = rider != null && this.charging(rider) && hs > 0.12D;
        if (charge) {
            stamina -= (float) (this.ground.staminaDrain() / this.profile().staminaTicks());
        } else {
            stamina += (float) (1.0D / (this.profile().staminaTicks() * (hs > 0.05D ? 1.6D : 0.8D)));
            if (stamina > 0.35F) this.warnedTired = false;
        }
        stamina = Mth.clamp(stamina, 0.0F, 1.0F);
        this.ground.setRideStamina(stamina);
        if (charge != this.ground.isRiddenCharging()) this.ground.setRiddenCharging(charge);
        if (rider == null) return;
        if (charge) this.plough(rider, delta);
        if (hs > 0.03D && this.mount.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) this.pushThrough(delta);
        if (stamina <= 0.02F && !this.warnedTired) {
            this.warnedTired = true;
            rider.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.exhausted").withStyle(ChatFormatting.RED), true);
        }
        if (--this.readoutIn <= 0 && rider instanceof ServerPlayer sp && stamina < 0.999F) {
            this.readoutIn = 10;
            sp.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.stamina", RiddenFlight.staminaBar(stamina)), true);
        }
        if (this.mount.tickCount % 200 == 0) {
            long now = this.mount.level().getGameTime();
            this.knocked.values().removeIf(t -> now - t > 40);
        }
    }

    /** The charge: what it runs into, small enough, is thrown aside and hurt (once a second each). */
    private void plough(Player rider, Vec3 delta) {
        Vec3 dir = new Vec3(delta.x, 0.0D, delta.z).normalize();
        AABB box = this.mount.getBoundingBox().move(dir.scale(this.mount.getBbWidth() * 0.6D)).inflate(0.4D, 0.0D, 0.4D);
        float mine = this.mount.getBbWidth() * this.mount.getBbHeight();
        long now = this.mount.level().getGameTime();
        for (LivingEntity e : this.mount.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mount && e.isAlive()
                && !this.mount.hasPassenger(e) && e != rider && !this.ground.isOwnedBy(e)
                && !(e instanceof OwnableEntity o && o.getOwnerUUID() != null && o.getOwnerUUID().equals(this.ground.getOwnerUUID()))
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && !e.isPassengerOfSameVehicle(this.mount))) {
            if (e.getBbWidth() * e.getBbHeight() > mine * this.profile().chargeMaxSize() || !this.ground.mayChargeInto(e)) continue;
            Long last = this.knocked.get(e.getUUID());
            if (last != null && now - last < 20) continue;
            this.knocked.put(e.getUUID(), now);
            // thrown aside: off to whichever side of its path it was, and a little forward and up
            Vec3 to = e.position().subtract(this.mount.position());
            double side = dir.x * to.z - dir.z * to.x >= 0.0D ? 1.0D : -1.0D;
            Vec3 aside = new Vec3(-dir.z * side, 0.0D, dir.x * side);
            double k = this.profile().chargeKnock();
            e.push(aside.x * k + dir.x * k * 0.5D, 0.35D * k, aside.z * k + dir.z * k * 0.5D);
            e.hurtMarked = true;
            e.hurt(this.mount.damageSources().mobAttack(this.mount), this.profile().chargeDamage());
            ModLog.debug("{} (ridden) ploughs {} aside", ModLog.who(this.mount), ModLog.who(e));
            this.ground.onChargeHit(e);
        }
    }

    /** Leaves in its way are pushed through (broken), snow layers at its feet trampled aside (mobGriefing only). */
    private void pushThrough(Vec3 delta) {
        Vec3 dir = new Vec3(delta.x, 0.0D, delta.z).normalize();
        AABB box = this.mount.getBoundingBox().move(dir.scale(0.6D)).inflate(0.2D, 0.0D, 0.2D);
        int broken = 0;
        int minY = Mth.floor(this.mount.getY());
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), minY, Mth.floor(box.minZ), Mth.floor(box.maxX),
                Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState st = this.mount.level().getBlockState(p);
            if (st.isAir()) continue;
            boolean leaves = st.is(BlockTags.LEAVES) && p.getY() > minY;
            boolean snow = st.is(Blocks.SNOW) && p.getY() <= minY + 1;
            if ((leaves || snow) && this.mount.level().destroyBlock(p.immutable(), leaves, this.mount) && ++broken >= 8) return;
        }
    }

    // =========================================================================== interaction

    /**
     * The riding part of mobInteract (server and client): the saddle, shears, climbing on, the passenger seats, sit /
     * follow. Returns null when it isn't a riding matter (the species handles it: food, petting...).
     */
    @Nullable
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean client = this.mount.level().isClientSide();
        Player steer = this.controller();
        // a second player climbs on behind the owner
        if (steer != null && steer != player && stack.isEmpty() && !player.isSecondaryUseActive()) {
            if (!this.canAddPassenger(player)) {
                if (!client) player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.seat_taken"), true);
                return InteractionResult.sidedSuccess(client);
            }
            if (!client) player.startRiding(this.mount);
            return InteractionResult.sidedSuccess(client);
        }
        if (!this.ground.isTame() || !this.ground.isOwnedBy(player)) return null;
        if (stack.is(this.profile().saddle()) && !this.ground.isSaddled()) {
            if (this.mount.isBaby()) {
                if (!client) player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.too_young"), true);
                return InteractionResult.sidedSuccess(client);
            }
            if (!client) {
                stack.consume(1, player);
                this.ground.setSaddled(true);
                this.mount.level().playSound(null, this.mount, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 0.8F);
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.saddled"), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (stack.is(Items.SHEARS) && this.ground.isSaddled() && !this.mount.isVehicle()) {
            if (!client) {
                this.ground.setSaddled(false);
                this.mount.spawnAtLocation(new ItemStack(this.profile().saddle()));
                this.mount.level().playSound(null, this.mount, SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (!stack.isEmpty() && !player.isSecondaryUseActive()) return null;       // (food etc.: the species' own)
        if (player.isSecondaryUseActive() || !this.ground.isSaddled() || this.mount.isBaby()) {
            if (!stack.isEmpty()) return null;
            // sneak + right-click (or not saddled): sit / follow
            if (!client) {
                boolean sit = !this.ground.isSitting();
                this.ground.setSitting(sit);
                player.displayClientMessage(Component.translatable(sit ? "message.prehistoricreborn.ride.sit"
                        : "message.prehistoricreborn.ride.follow", this.mount.getDisplayName()), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (!this.ground.canBeRidden() || this.mount.isVehicle()) return null;
        if (!client) {
            this.ground.setSitting(false);
            this.mount.setTarget(null);
            this.mount.getNavigation().stop();
            player.setYRot(this.mount.getYRot());
            player.setXRot(this.mount.getXRot());
            player.startRiding(this.mount);
        }
        return InteractionResult.sidedSuccess(client);
    }

    /**
     * Its favourite food, hand-fed by its friend (the player it imprinted on): the bond grows - enough and it is tamed.
     * Returns true if it counted (the caller eats the food and plays its reaction).
     */
    public boolean feedToBond(Player player, ItemStack stack, boolean friend) {
        if (this.mount.level().isClientSide() || this.ground.isTame() || !stack.is(this.profile().tamingFood())) return false;
        if (!friend) {
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.not_friend", this.mount.getDisplayName()), true);
            return false;
        }
        if (this.bondNeeded < 0) this.bondNeeded = this.profile().bondFeeds() + this.mount.getRandom().nextInt(4);
        if (this.bondOf == null || !this.bondOf.equals(player.getUUID())) {
            this.bondOf = player.getUUID();
            this.bond = 0;
        }
        this.bond++;
        if (this.mount.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.mount.getX(), this.mount.getY() + this.mount.getBbHeight() + 0.3D, this.mount.getZ(),
                    1, 0.3D, 0.2D, 0.3D, 0.0D);
        }
        if (this.bond >= this.bondNeeded) {
            if (!(this.mount instanceof net.minecraft.world.entity.animal.Animal animal
                    && com.prehistoricreborn.platform.Services.PLATFORM.onAnimalTame(animal, player))) {
                this.ground.tame(player);
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.tamed", this.mount.getDisplayName())
                        .withStyle(ChatFormatting.GREEN), true);
                ModLog.info("{} BONDS with {} - tamed", ModLog.who(this.mount), player.getName().getString());
            }
        } else {
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.ride.bond", this.mount.getDisplayName(),
                    this.bond, this.bondNeeded), true);
        }
        return true;
    }

    /** No fighting while it is steered. */
    public boolean blocksTarget() {
        return this.controller() != null;
    }

    public void save(CompoundTag tag) {
        if (this.bondOf != null) {
            tag.putUUID("BondOf", this.bondOf);
            tag.putInt("Bond", this.bond);
        }
        tag.putInt("BondNeeded", this.bondNeeded);
    }

    public void load(CompoundTag tag) {
        this.bondOf = tag.hasUUID("BondOf") ? tag.getUUID("BondOf") : null;
        this.bond = tag.getInt("Bond");
        if (tag.contains("BondNeeded")) this.bondNeeded = tag.getInt("BondNeeded");
    }

    // =========================================================================== goals

    /** While it is steered the AI keeps still: nothing else moves it, turns it or makes it jump. */
    public static final class RiddenGoal<T extends Mob & GroundMount> extends Goal {
        private final T mount;

        public RiddenGoal(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return this.mount.riddenWalk().controller() != null;
        }

        @Override
        public void start() {
            this.mount.getNavigation().stop();
            this.mount.setTarget(null);
        }

        @Override
        public void tick() {
            this.mount.getNavigation().stop();
        }
    }

    /** Told to stay: it stays put (lying down, if the species lies) until its owner calls it on. */
    public static final class SitGoal<T extends Mob & GroundMount> extends Goal {
        private final T mount;

        public SitGoal(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.mount.isSitting() && this.mount.isTame() && !this.mount.isVehicle() && this.mount.onGround();
        }

        @Override
        public boolean canContinueToUse() {
            return this.mount.isSitting() && !this.mount.isVehicle();
        }

        @Override
        public void start() {
            this.mount.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.mount.getNavigation().stop();
        }
    }

    /** A tamed one, not told to stay, keeps near its owner (and, far behind, catches up). */
    public static final class FollowOwnerGoal<T extends Mob & GroundMount> extends Goal {
        private final T mount;
        private final double speed;
        @Nullable
        private Player owner;
        private int repath;

        public FollowOwnerGoal(T mount, double speed) {
            this.mount = mount;
            this.speed = speed;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Nullable
        private Player owner() {
            UUID id = this.mount.getOwnerUUID();
            return id == null ? null : this.mount.level().getPlayerByUUID(id);
        }

        @Override
        public boolean canUse() {
            if (!this.mount.isTame() || this.mount.isSitting() || this.mount.isVehicle() || this.mount.getTarget() != null) return false;
            Player p = this.owner();
            if (p == null || p.isSpectator() || p.level() != this.mount.level()) return false;
            double start = 10.0D + this.mount.getBbWidth() * 2.0D;
            if (this.mount.distanceToSqr(p) < start * start) return false;
            this.owner = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            Player p = this.owner;
            double stop = 5.0D + this.mount.getBbWidth();
            return p != null && p.isAlive() && !p.isRemoved() && p.level() == this.mount.level() && !this.mount.isSitting()
                    && !this.mount.isVehicle() && this.mount.getTarget() == null && this.mount.distanceToSqr(p) > stop * stop;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.mount.getNavigation().stop();
        }

        @Override
        public void tick() {
            Player p = this.owner;
            if (p == null || p.level() != this.mount.level()) return;   // (a background tick after the owner left the world)
            this.mount.getLookControl().setLookAt(p, 10.0F, this.mount.getMaxHeadXRot());
            if (--this.repath > 0) return;
            this.repath = 10;
            if (this.mount.distanceToSqr(p) > 64.0D * 64.0D && p.onGround() && !p.isPassenger()) {
                // left far behind: it catches up (as a vanilla pet would) - only onto open ground beside the owner
                for (int i = 0; i < 10; i++) {
                    BlockPos at = p.blockPosition().offset(this.mount.getRandom().nextInt(9) - 4, 0, this.mount.getRandom().nextInt(9) - 4);
                    if (this.mount.level().noCollision(this.mount, this.mount.getType().getSpawnAABB(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D))
                            && !this.mount.level().getBlockState(at.below()).isAir()) {
                        this.mount.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, this.mount.getYRot(), this.mount.getXRot());
                        this.mount.getNavigation().stop();
                        return;
                    }
                }
            }
            this.mount.getNavigation().moveTo(p, this.speed);
        }
    }
}
