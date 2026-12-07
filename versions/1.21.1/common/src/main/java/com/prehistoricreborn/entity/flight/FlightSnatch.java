package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.ecology.FoodChain;
import com.prehistoricreborn.entity.ecology.FoodChainRules;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The snatch: one per flying hunter ({@link SnatchingFlier}), run by {@link FlightSnatchGoal}. The phases
 * ({@link SnatchPhase}, synced for the animation):
 * <ol>
 *   <li><b>STALK</b> - it picks its quarry (hungry: a farm animal or other small animal it can lift, out in the open;
 *       the three big ones also a player they are hunting) and climbs into position above it;</li>
 *   <li><b>DIVE</b> - wings tucked, it falls on it, leading it, the grip point (talons or beak tip) aimed at its back;
 *       a miss pulls up and tries once more;</li>
 *   <li><b>GRAB</b> - contact: the prey rides it from now on (so it follows the talons / beak smoothly on every client,
 *       see {@link #positionVictim}); a braking flare and hard wingbeats lift it off;</li>
 *   <li><b>CARRY</b> - a laden climb in wide circles (slower and harder the heavier the load) to the drop height - for
 *       a player one that leaves them hurt but alive (and {@link SnatchEvents} caps the fall anyway: never fatal), for
 *       an animal one that should kill it - over dry ground. The prey struggles: a player breaks free by hitting it or
 *       pressing sneak again and again; it also lets go if it is hurt badly, comes down in water or runs out of breath;</li>
 *   <li><b>DROP</b> / <b>WATCH</b> - it lets go and circles, watching the fall;</li>
 *   <li><b>DESCEND</b> / <b>FINISH</b> / <b>FEED</b> - a dead animal: it lands at the carcass and feeds - pulling and
 *       tearing, swallowing - eating the meat that dropped (the wool, leather and feathers are left), and it heals; an
 *       animal that survived: it lands and finishes it, or grabs it again for a higher drop; a player: it flies off and
 *       leaves them alone for a while.</li>
 * </ol>
 * Multiplayer-safe: the grip is vanilla riding (no position packets of our own), every tick re-checks that the prey is
 * still there, alive, in this world and riding it - a victim that logs off, dies, teleports or changes dimension simply
 * ends the snatch; nothing is held inside blocks (it climbs, or lets go onto free space).
 */
public final class FlightSnatch {
    private static final int SCAN_INTERVAL = 20;
    private static final double SCAN_RANGE = 32.0D;

    private final IndominusRex mob;
    private final SnatchingFlier flier;
    // ---------------------------------------------------------------- server state
    private SnatchPhase phase = SnatchPhase.NONE;
    private int phaseTicks;
    private int cooldown = 200;
    private int scanIn;
    @Nullable
    private LivingEntity quarry;
    private int attempts;
    private float circle;
    @Nullable
    private Vec3 centre;
    private float struggle;
    private float healthAtGrab;
    private float preyHealthAtDrop;
    private double dropHeight;
    private int stuckTicks;
    private int overWaterTicks;
    @Nullable
    private Vec3 killSpot;
    /** The kill was a player: what lies there is their dropped belongings, not the carcass's meat - it leaves them. */
    private boolean playerKill;
    private int feedTicks;
    private int feedLength;
    private boolean releasing;
    /** Players it has dropped lately: left alone until this game time. */
    private final Map<UUID, Long> spared = new HashMap<>();
    /** The last player it decided not to snatch, and when it may roll again. */
    @Nullable
    private UUID rolledFor;
    private long rollAgainAt;
    // ---------------------------------------------------------------- both sides: easing the prey into the grip
    @Nullable
    private Vec3 attachFrom;
    private int attachAge = 99;
    // ---------------------------------------------------------------- client: the animation
    @Nullable
    private SnatchPose pose;

    public <T extends IndominusRex & SnatchingFlier> FlightSnatch(T flier) {
        this.mob = flier;
        this.flier = flier;
    }

    // =========================================================================== state

    /** Busy snatching (the goal runs). */
    public boolean active() {
        return this.phase != SnatchPhase.NONE;
    }

    /** It has this entity in its grip (and isn't letting it go). */
    public boolean holds(Entity e) {
        return !this.releasing && e != null && e.getVehicle() == this.mob && this.flier.getSnatchPhase().holding();
    }

    private void setPhase(SnatchPhase p) {
        if (p != this.phase) ModLog.debug("{} snatch: {} -> {}", ModLog.who(this.mob), this.phase, p);
        this.phase = p;
        this.phaseTicks = 0;
        this.flier.setSnatchPhase(p);
    }

    // =========================================================================== who it can carry

    /** The prey's weight: width x width x height of its hitbox (a player 0.65, a sheep 1.05, a cow 1.13...). */
    public static float weightOf(Entity e) {
        return e.getBbWidth() * e.getBbWidth() * e.getBbHeight();
    }

    /** What this animal can lift now (bigger animals more). */
    public float capacity() {
        SnatchProfile p = this.flier.snatchProfile();
        float size = this.mob.sizeScale() / p.refScale();
        return p.capacity() * Mth.clamp(size * size, 0.5F, 1.5F);
    }

    /** How heavy {@code e} is for it, 0..1+. */
    public float loadOf(Entity e) {
        return weightOf(e) / Math.max(0.01F, this.capacity());
    }

    /** Whether it holds {@code e} in its beak (else its feet). */
    public boolean beakGrip(Entity e) {
        float max = this.flier.snatchProfile().beakMaxLoad();
        return max >= 1.0F || max >= 0.0F && this.loadOf(e) <= max;
    }

    /**
     * What it may take by kind - the size rule ({@link FoodChain#flierMayCarry}: strictly smaller than itself, within its
     * lift) comes on top in {@link #canCarry}: an animal in the {@code flier_snatchable} tag (chickens, rabbits, frogs, cats,
     * foxes, farm stock, wolves, turtles, armadillos...) or any young animal; this mod's small dinosaurs and hatchlings
     * (never another flier's kind, never its own); monsters it is fighting (zombies, skeletons, small slimes...: carried up
     * and dropped, never eaten; {@code fliersSnatchMonsters}); villagers it hunts ({@code villagersArePrey}). Never anyone's
     * pet, nothing leashed, nothing that flies or floats, nothing in the {@code flier_unsnatchable} tag (golems, bosses,
     * ravagers, shulkers, creepers...). A small-prey-only flier (the Dimorphodon) takes no farm stock at all.
     */
    public boolean isCarriableAnimal(LivingEntity e) {
        if (!(e instanceof Mob m)) return false;
        if (e instanceof OwnableEntity pet && pet.getOwnerUUID() != null) return false;
        if (m.isLeashed() || e.isNoGravity() || e instanceof FlyingAnimal) return false;
        if (e instanceof IndominusRex r) {
            if (r instanceof SnatchingFlier) return false;                                     // other fliers
            if (r.getClass() == this.mob.getClass() || r.isAlly(this.mob) || this.mob.isAlly(r)) return false;
            return r.isBaby() || r.isSmallDinosaur();
        }
        if (!FoodChain.isFlierSnatchable(e)) return false;
        // (fish only by the tag, and only out of the water - canCarry: one flapping on the bank, a stranded tadpole)
        if (e instanceof AbstractVillager) return FoodChain.villagersArePrey() && !this.flier.snatchProfile().smallOnly();
        // a monster (not food): only the big fliers, and only one they are fighting (pickQuarry) - carried up and dropped
        if (!FoodChain.isEdible(e)) return FoodChain.fliersSnatchMonsters() && !this.flier.snatchProfile().smallOnly();
        if (this.flier.snatchProfile().smallOnly()) {
            return m.isBaby() || FoodChain.preyTier(e) == FoodChainRules.PreyTier.SMALL;
        }
        return true;
    }

    /** Can it snatch this, here and now: something it may take, light enough, out in the open, not riding anything. */
    public boolean canCarry(LivingEntity e) {
        if (e == this.mob || !e.isAlive() || e.isRemoved() || e.isPassenger() || e.isVehicle() || e.isSpectator()) return false;
        if (e.level() != this.mob.level() || e.isInWater() || e.isUnderWater()) return false;
        if (e instanceof Player p) {
            if (!this.flier.snatchesPlayers() || p.isCreative() || p.isSpectator() || p.isFallFlying() || p.isSleeping()) return false;
            Long until = this.spared.get(p.getUUID());
            if (until != null && until > this.mob.level().getGameTime()) return false;
            if (p instanceof ServerPlayer sp && SnatchEvents.recentlyDropped(sp)) return false;   // (no flier takes them again at once)
        } else if (!this.isCarriableAnimal(e)) {
            return false;
        }
        // never anything as big as itself (players, animals and dinosaurs alike), and only what its wings can lift
        return FoodChain.flierMayCarry(this.mob, e, this.capacity()) && this.loadOf(e) <= 1.0F && this.flier.prefersToSnatch(e);
    }

    /** Open sky above it: room to come down on it and to carry it off. */
    private boolean inTheOpen(LivingEntity e) {
        BlockPos top = BlockPos.containing(e.getX(), e.getBoundingBox().maxY + 0.5D, e.getZ());
        return this.mob.level().canSeeSky(top);
    }

    // =========================================================================== starting (the goal's canUse)

    /** Whether it should go for a snatch now (checked every tick by the goal; it scans for quarry now and then). */
    public boolean wantsToStart() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.mob.level().isClientSide() || !this.flier.snatchEnabled() || !this.flier.canSnatchNow()) return false;
        IndominusRex m = this.mob;
        if (m.isBaby() || m.isPassenger() || m.isVehicle() || m.isSleeping() || m.isRetreating() || m.isActionLocked()
                || m.isInWater() || this.flier.getFlightStamina() < 0.45F || m.getHealth() < m.getMaxHealth() * 0.4F) {
            return false;
        }
        if (--this.scanIn > 0) return false;
        this.scanIn = SCAN_INTERVAL + m.getRandom().nextInt(10);
        LivingEntity pick = this.pickQuarry();
        if (pick == null) return false;
        this.quarry = pick;
        this.attempts = 0;
        return true;
    }

    /** Its quarry: the player (or animal) it is hunting, if it can carry it - else, hungry, the nearest animal it can. */
    @Nullable
    private LivingEntity pickQuarry() {
        IndominusRex m = this.mob;
        LivingEntity target = m.getTarget();
        if (target != null && this.canCarry(target) && this.inTheOpen(target) && m.distanceTo(target) < 40.0D && m.hasLineOfSight(target)) {
            if (target instanceof Player p) {
                long now = m.level().getGameTime();
                if (p.getUUID().equals(this.rolledFor) && now < this.rollAgainAt) return null;
                this.rolledFor = p.getUUID();
                this.rollAgainAt = now + 40;
                if (m.getRandom().nextFloat() >= this.flier.snatchProfile().playerChance()) return null;
                return p;
            }
            if (m.wantsFood() || m.needsHealing()) return target;
            if (!FoodChain.isEdible(target)) return target;                  // a monster it is fighting: up and dropped
        }
        if (!m.wantsFood() && !m.needsHealing()) return null;
        List<LivingEntity> near = m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(SCAN_RANGE, 16.0D, SCAN_RANGE),
                e -> !(e instanceof Player) && !(e instanceof AbstractVillager) && FoodChain.isEdible(e) && this.canCarry(e));
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : near) {
            double d = m.distanceToSqr(e);
            if (d < bestD && this.inTheOpen(e) && m.hasLineOfSight(e)) {
                bestD = d;
                best = e;
            }
        }
        if (best != null && m.getRandom().nextInt(3) != 0) return null;       // (not every animal it sees, at once)
        return best;
    }

    // =========================================================================== the goal

    public void start() {
        if (this.quarry == null) return;
        ModLog.info("{} goes to SNATCH {}", ModLog.who(this.mob), ModLog.who(this.quarry));
        this.mob.getNavigation().stop();
        if (!this.flier.isFlying()) this.flier.takeOff();
        this.circle = this.mob.getRandom().nextFloat() * Mth.PI * 2.0F;
        this.setPhase(SnatchPhase.STALK);
    }

    /** The goal was stopped from outside (another goal took over, the animal was removed...). */
    public void onGoalStop() {
        if (this.active()) this.end("interrupted", 200);
    }

    public void tick() {
        this.phaseTicks++;
        this.pruneSpared();
        // knocked out of the air (stunned, its flight switched off, landed in water): the snatch is over - it lets go
        if (this.phase.airborne() && this.phase != SnatchPhase.DESCEND && !this.flier.isFlying() && this.phaseTicks > 2) {
            this.flier.setDiving(false);
            this.end("came down out of the air", 300);
            return;
        }
        switch (this.phase) {
            case STALK -> this.stalk();
            case DIVE -> this.dive();
            case GRAB -> this.grab();
            case CARRY -> this.carry();
            case DROP -> this.dropping();
            case WATCH -> this.watch();
            case DESCEND -> this.descend();
            case FINISH -> this.finish();
            case FEED -> this.feed();
            default -> { }
        }
    }

    /** Ends the snatch (letting go of anything still held) and rests a while before the next. */
    private void end(String why, int rest) {
        if (this.flier.getCarried() != null) this.release(why);
        ModLog.info("{} snatch over: {}", ModLog.who(this.mob), why);
        this.flier.setDiving(false);
        this.flier.setFlightLoad(0.0F);
        if (this.mob.getBehaviourState() == IndominusState.FEED) this.mob.setBehaviourState(IndominusState.IDLE);
        this.mob.getNavigation().stop();
        this.quarry = null;
        this.killSpot = null;
        this.playerKill = false;
        this.cooldown = rest + this.mob.getRandom().nextInt(rest / 2 + 1);
        this.setPhase(SnatchPhase.NONE);
    }

    // =========================================================================== STALK: up into position

    private boolean quarryStillGood() {
        LivingEntity q = this.quarry;
        return q != null && q.isAlive() && !q.isRemoved() && q.level() == this.mob.level() && this.canCarry(q) && this.inTheOpen(q);
    }

    private void stalk() {
        IndominusRex m = this.mob;
        if (!this.quarryStillGood()) {
            this.end("lost its quarry", 200);
            return;
        }
        LivingEntity q = this.quarry;
        SnatchProfile p = this.flier.snatchProfile();
        double alt = Math.max(q.getY(), this.flier.groundBelow(q.getX(), q.getZ())) + p.stalkHeight();
        this.circle += 0.07F;
        double r = 5.0D + 2.0D * this.size();
        Vec3 at = new Vec3(q.getX() + Mth.cos(this.circle) * r, alt, q.getZ() + Mth.sin(this.circle) * r);
        this.flier.setFlyTarget(at, 0.75D);
        m.getLookControl().setLookAt(q, 30.0F, 30.0F);
        double flat = Math.sqrt(Mth.square(q.getX() - m.getX()) + Mth.square(q.getZ() - m.getZ()));
        if (this.phaseTicks > 20 && m.getY() > q.getY() + p.stalkHeight() * 0.6D && flat < 16.0D && m.hasLineOfSight(q)) {
            ModLog.info("{} folds its wings and STOOPS on {}", ModLog.who(m), ModLog.who(q));
            this.flier.setDiving(true);
            this.flier.playSnatchCry();
            this.setPhase(SnatchPhase.DIVE);
        } else if (this.phaseTicks > 300 || this.flier.getFlightStamina() < 0.15F) {
            this.end("couldn't get above its quarry", 200);
        }
    }

    // =========================================================================== DIVE: the stoop

    private void dive() {
        IndominusRex m = this.mob;
        if (!this.quarryStillGood()) {
            this.flier.setDiving(false);
            this.end("its quarry got away", 160);
            return;
        }
        LivingEntity q = this.quarry;
        SnatchProfile p = this.flier.snatchProfile();
        boolean beak = this.beakGrip(q);
        // aim the talons / beak tip at its back, leading it
        Vec3 back = new Vec3(q.getX(), q.getBoundingBox().maxY, q.getZ()).add(q.getDeltaMovement().multiply(3.0D, 0.0D, 3.0D));
        Vec3 aim = back.subtract(this.gripOffset(beak, m.yBodyRot));
        this.flier.setFlyTarget(aim, p.diveSpeed());
        m.getLookControl().setLookAt(q, 60.0F, 60.0F);
        Vec3 grip = m.position().add(this.gripOffset(beak, m.yBodyRot));
        double reach = p.reach() * Math.max(0.5D, this.size());
        if (q.getBoundingBox().inflate(0.2D).distanceToSqr(grip) < reach * reach) {
            this.seize(q, beak);
            return;
        }
        if (this.phaseTicks > 70 || m.onGround() || m.horizontalCollision && this.phaseTicks > 10) {
            this.flier.setDiving(false);
            Vec3 v = m.getDeltaMovement();
            m.setDeltaMovement(v.x, 0.5D, v.z);                             // pulls out of the stoop
            if (++this.attempts >= 2) {
                this.end("missed its quarry", 300);
            } else {
                ModLog.debug("{} misses {} - comes round again", ModLog.who(m), ModLog.who(q));
                this.setPhase(SnatchPhase.STALK);
            }
        }
    }

    /** Contact: the talons (or the jaws) close on it and it rides the flier from now on. */
    private void seize(LivingEntity q, boolean beak) {
        IndominusRex m = this.mob;
        this.flier.setDiving(false);
        this.attachFrom = q.position().subtract(this.victimSpot(q, beak));
        this.attachAge = 0;
        if (!q.startRiding(m, true)) {
            this.end("couldn't get a grip on " + ModLog.who(q), 200);
            return;
        }
        ModLog.info("{} SNATCHES {} in its {}", ModLog.who(m), ModLog.who(q), beak ? "beak" : "talons");
        this.struggle = 0.0F;
        this.healthAtGrab = m.getHealth();
        this.stuckTicks = 0;
        this.overWaterTicks = 0;
        this.centre = m.position();
        this.dropHeight = this.dropHeightFor(q);
        this.flier.playSnatchCry();
        // the talons / teeth go in - never enough to kill a player
        float damage = (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) * this.flier.snatchProfile().grabDamage();
        if (!(q instanceof Player) || q.getHealth() + q.getAbsorptionAmount() > damage + 2.0F) {
            this.flier.snatchHurt(q, this.flier.snatchProfile().grabDamage());
        }
        if (q instanceof ServerPlayer sp) {
            SnatchEvents.protect(sp, 1200);
            sp.displayClientMessage(Component.translatable(beak ? "message.prehistoricreborn.snatch.grabbed_beak"
                    : "message.prehistoricreborn.snatch.grabbed_feet", m.getName()).withStyle(ChatFormatting.RED), true);
        }
        // the braking flare: hard wingbeats lift it off
        Vec3 v = m.getDeltaMovement();
        m.setDeltaMovement(v.x * 0.4D, 0.45D, v.z * 0.4D);
        this.setPhase(SnatchPhase.GRAB);
    }

    // =========================================================================== GRAB / CARRY: the laden climb

    private void grab() {
        LivingEntity held = this.flier.getCarried();
        if (held == null) {
            this.lostGrip();
            return;
        }
        this.flier.setFlightLoad(Mth.clamp(this.loadOf(held), 0.0F, 1.0F));
        Vec3 ahead = this.mob.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.flier.setFlyTarget(this.mob.position().add(ahead.scale(4.0D)).add(0.0D, 4.0D, 0.0D), 0.5D);
        if (this.phaseTicks >= SnatchPose.GRAB_TICKS) this.setPhase(SnatchPhase.CARRY);
    }

    private void carry() {
        IndominusRex m = this.mob;
        LivingEntity held = this.flier.getCarried();
        if (held == null) {
            this.lostGrip();
            return;
        }
        float load = Mth.clamp(this.loadOf(held), 0.0F, 1.0F);
        this.flier.setFlightLoad(load);
        // the prey: dead, or struggling
        if (!held.isAlive()) {
            this.release("its prey died in its grip");
            return;
        }
        if (!(held instanceof Player)) {
            if (m.getRandom().nextInt(30) == 0) this.struggle += 0.04F;
            if (this.phaseTicks % 40 == 20) this.flier.snatchHurt(held, 0.15F);          // the talons dig in
            if (!held.isAlive()) {
                this.release("its prey died in its grip");
                return;
            }
        }
        float grip = this.flier.snatchProfile().gripStrength();
        if (this.struggle >= grip) {
            if (held instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.prehistoricreborn.snatch.escaped").withStyle(ChatFormatting.GREEN), true);
            }
            this.release("its prey struggled free");
            return;
        }
        if (m.getHealth() <= this.healthAtGrab - m.getMaxHealth() * 0.25F) {
            this.release("too badly hurt to hold on");
            return;
        }
        if (m.isInWater() || held.isInWater() || held.isInLava()) {
            this.release("came down in the water");
            return;
        }
        if (this.flier.getFlightStamina() < 0.06F || this.phaseTicks > 600) {
            this.release("worn out");
            return;
        }
        // never hold it inside a block: up and clear - or, stuck, let go onto free space
        if (!m.level().noCollision(held, held.getBoundingBox().deflate(0.05D))) {
            m.setDeltaMovement(m.getDeltaMovement().add(0.0D, 0.25D, 0.0D));
            if (++this.stuckTicks > 10) {
                this.release("its prey caught on the terrain");
                return;
            }
        } else {
            this.stuckTicks = 0;
        }
        // a wide climbing circle round where it grabbed it, drifting over dry ground; up to the drop height
        if (this.centre == null) this.centre = m.position();
        int ground = this.flier.groundBelow(held.getX(), held.getZ());
        boolean overWater = !m.level().getFluidState(BlockPos.containing(held.getX(), ground - 1, held.getZ())).isEmpty();
        if (overWater) {
            this.overWaterTicks++;
            if (this.phaseTicks % 20 == 0) this.centre = this.dryLandNear(this.centre);
        }
        double above = held.getY() - ground;
        this.circle += 0.05F;
        double r = 6.0D + 2.0D * this.size();
        double flierAboveFeet = m.getY() - held.getY();
        double wantY = Math.max(this.flier.groundBelow(this.centre.x, this.centre.z), ground) + this.dropHeight + flierAboveFeet + 1.5D;
        this.flier.setFlyTarget(new Vec3(this.centre.x + Mth.cos(this.circle) * r, wantY, this.centre.z + Mth.sin(this.circle) * r),
                this.flier.snatchProfile().carrySpeed());
        if (held instanceof ServerPlayer sp) SnatchEvents.protect(sp, 1200);
        if (above >= this.dropHeight - 0.5D && (!overWater || this.overWaterTicks > 200)) {
            this.release("lets it fall from " + Mth.floor(above) + " blocks");
        }
    }

    /** Somewhere near over dry ground (it won't drop its prey into water). */
    private Vec3 dryLandNear(Vec3 from) {
        for (int i = 0; i < 12; i++) {
            double a = this.mob.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 8.0D + this.mob.getRandom().nextDouble() * 24.0D;
            double x = from.x + Math.cos(a) * d, z = from.z + Math.sin(a) * d;
            int y = this.flier.groundBelow(x, z);
            if (this.mob.level().getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty()) return new Vec3(x, y, z);
        }
        return from;
    }

    /** The prey left its grip without being let go (teleported, logged off, dimension change...). */
    private void lostGrip() {
        LivingEntity q = this.quarry;
        this.flier.setFlightLoad(0.0F);
        if (q != null && q.isAlive() && !q.isRemoved() && q.level() == this.mob.level() && !(q instanceof Player)) {
            this.preyHealthAtDrop = q.getHealth();
            this.setPhase(SnatchPhase.WATCH);
        } else {
            this.end("lost its prey", 300);
        }
    }

    /**
     * Lets go of what it holds - where the prey hangs, at the flier's speed (it falls from here). A player keeps its
     * fall protection ({@link SnatchEvents}) until it lands.
     */
    public void release(String why) {
        LivingEntity held = this.flier.getCarried();
        this.flier.setFlightLoad(0.0F);
        if (held == null) return;
        ModLog.info("{} DROPS {} ({})", ModLog.who(this.mob), ModLog.who(held), why);
        Vec3 v = this.mob.getDeltaMovement();
        this.releasing = true;
        try {
            held.stopRiding();
        } finally {
            this.releasing = false;
        }
        if (held.getVehicle() == this.mob) return;                          // (something refused it: try again next tick)
        held.setDeltaMovement(v.x * 0.5D, Math.min(0.0D, v.y), v.z * 0.5D);
        held.hurtMarked = true;
        held.resetFallDistance();
        if (held instanceof ServerPlayer sp) {
            SnatchEvents.protect(sp, 400);
            SnatchEvents.dropped(sp, 1200);
        }
        this.quarry = held;
        this.preyHealthAtDrop = held.getHealth();
        if (this.phase.holding()) {
            Vec3 mv = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(mv.x, mv.y + 0.25D, mv.z);           // relieved of the weight it bobs up
            this.setPhase(SnatchPhase.DROP);
        }
    }

    // =========================================================================== DROP / WATCH: the fall

    private void dropping() {
        Vec3 ahead = this.mob.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        this.flier.setFlyTarget(this.mob.position().add(ahead.scale(5.0D)).add(0.0D, 2.0D, 0.0D), 0.6D);
        if (this.phaseTicks >= SnatchPose.DROP_TICKS) this.setPhase(SnatchPhase.WATCH);
    }

    private void watch() {
        IndominusRex m = this.mob;
        LivingEntity q = this.quarry;
        if (q == null || q.isRemoved() && !q.isDeadOrDying() || q.level() != m.level()) {
            this.end("lost sight of its prey", 300);
            return;
        }
        if (q.isDeadOrDying() && !(q instanceof Player) && !FoodChain.isEdible(q)) {
            this.end("dropped " + ModLog.who(q) + " - not something it eats", 300);   // (a zombie, a skeleton, a villager)
            return;
        }
        if (q.isDeadOrDying()) {
            this.killSpot = new Vec3(q.getX(), this.flier.groundBelow(q.getX(), q.getZ()), q.getZ());   // (where it lies)
            this.playerKill = q instanceof Player;
            ModLog.info("{}'s prey {} died in the fall - it comes down to feed", ModLog.who(m), ModLog.who(q));
            this.setPhase(SnatchPhase.DESCEND);
            return;
        }
        // circle above it as it falls
        this.circle += 0.08F;
        double alt = Math.max(q.getY() + 8.0D, this.flier.groundBelow(q.getX(), q.getZ()) + 6.0D);
        this.flier.setFlyTarget(new Vec3(q.getX() + Mth.cos(this.circle) * 6.0D, alt, q.getZ() + Mth.sin(this.circle) * 6.0D), 0.6D);
        m.getLookControl().setLookAt(q, 30.0F, 40.0F);
        boolean landed = q.onGround() || q.isInWater() || q.isPassenger();
        if (landed && this.phaseTicks > 4) {
            if (q instanceof Player p) {
                this.spare(p);
                this.end("dropped " + ModLog.who(p) + " - leaves them be", 600);
            } else if (!FoodChain.isEdible(q)) {
                this.end("dropped " + ModLog.who(q) + " - not something it eats", 300);
            } else if (q.isInWater() || q.isPassenger()) {
                this.end("its prey got away", 300);
            } else if (this.attempts < 1 && q.getHealth() < this.preyHealthAtDrop && this.canCarry(q) && this.inTheOpen(q)) {
                this.attempts++;
                ModLog.info("{}'s prey {} survived the fall - it goes for it again", ModLog.who(m), ModLog.who(q));
                this.setPhase(SnatchPhase.STALK);
            } else {
                ModLog.info("{}'s prey {} survived the fall - it comes down to finish it", ModLog.who(m), ModLog.who(q));
                this.setPhase(SnatchPhase.DESCEND);
            }
        } else if (this.phaseTicks > 200) {
            this.end("lost its prey", 300);
        }
    }

    /** Leaves this player alone for a few minutes after dropping them. */
    private void spare(Player p) {
        this.spared.put(p.getUUID(), this.mob.level().getGameTime() + 2400L);
        if (this.mob.getTarget() == p) this.mob.setTarget(null);
        this.mob.ignoreTarget(p, 1200);
    }

    private void pruneSpared() {
        if (this.spared.isEmpty() || this.phaseTicks % 200 != 0) return;
        long now = this.mob.level().getGameTime();
        for (Iterator<Map.Entry<UUID, Long>> it = this.spared.entrySet().iterator(); it.hasNext(); ) {
            if (it.next().getValue() < now) it.remove();
        }
    }

    // =========================================================================== DESCEND / FINISH / FEED: the kill

    private void descend() {
        IndominusRex m = this.mob;
        LivingEntity q = this.quarry;
        Vec3 spot = this.killSpot != null ? this.killSpot : q != null && q.isAlive() ? q.position() : null;
        if (spot == null) {
            this.end("lost its prey", 300);
            return;
        }
        if (!m.level().getFluidState(BlockPos.containing(spot.x, spot.y - 0.5D, spot.z)).isEmpty()) {
            this.end("its prey fell into the water", 300);
            return;
        }
        // land beside it, facing it
        Vec3 from = new Vec3(m.getX() - spot.x, 0.0D, m.getZ() - spot.z);
        from = from.lengthSqr() > 1.0E-4D ? from.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 beside = spot.add(from.scale(this.standOff()));
        int ground = this.flier.groundBelow(beside.x, beside.z);
        double flat = Math.sqrt(Mth.square(beside.x - m.getX()) + Mth.square(beside.z - m.getZ()));
        this.flier.setFlyTarget(new Vec3(beside.x, flat > 6.0D ? ground + 4.0D : ground + 0.2D, beside.z), flat > 6.0D ? 0.6D : 0.35D);
        m.getLookControl().setLookAt(spot.x, spot.y, spot.z, 30.0F, 40.0F);
        if (!this.flier.isFlying() || m.onGround() && flat < 4.0D || m.getY() - ground < 0.6D && flat < 2.0D) {
            this.flier.land();
            this.setPhase(SnatchPhase.FINISH);                                // (on foot: up to the carcass, or the prey)
        } else if (this.phaseTicks > 300) {
            this.end("couldn't get down to its prey", 300);
        }
    }

    /** How far from the carcass it stands to feed: its jaws reach the ground there. */
    private double standOff() {
        return this.flier.snatchProfile().feedReach() * this.size();
    }

    /** On foot: walks up to the carcass and starts feeding - or, the prey still alive, finishes it. */
    private void finish() {
        IndominusRex m = this.mob;
        if (this.flier.isFlying()) this.flier.land();
        if (this.killSpot != null) {
            this.approachCarcass(this.killSpot);
            return;
        }
        LivingEntity q = this.quarry;
        if (q == null || q.isRemoved() && !q.isDeadOrDying()) {
            this.end("lost its prey", 300);
            return;
        }
        if (q.isDeadOrDying()) {
            this.killSpot = q.position();
            this.playerKill = q instanceof Player;
            this.phaseTicks = 0;
            return;
        }
        if (q instanceof Player || m.distanceTo(q) > 16.0D || this.phaseTicks > 240 || q.isInWater()) {
            this.end("its prey got away", 300);
            return;
        }
        m.getLookControl().setLookAt(q, 30.0F, 40.0F);
        double reach = q.getBbWidth() * 0.5D + this.standOff() + 0.4D;
        if (Math.sqrt(Mth.square(q.getX() - m.getX()) + Mth.square(q.getZ() - m.getZ())) > reach) {
            if (this.phaseTicks % 10 == 1) m.getNavigation().moveTo(q, IndominusRex.SPEED_TROT);
        } else {
            m.getNavigation().stop();
            m.turnBodyToward(q.getX(), q.getZ(), 20.0F);
            if (this.phaseTicks % 16 == 0 && !m.isActionLocked()) {
                m.playAction(com.prehistoricreborn.entity.IndominusAction.BITE);
                this.flier.snatchHurt(q, 1.0F);
            }
        }
    }

    private void approachCarcass(Vec3 spot) {
        IndominusRex m = this.mob;
        double d = Math.sqrt(Mth.square(spot.x - m.getX()) + Mth.square(spot.z - m.getZ()));
        m.getLookControl().setLookAt(spot.x, spot.y, spot.z, 30.0F, 40.0F);
        double want = this.standOff();
        if (d > want + 0.6D || d < want * 0.5D - 0.4D && this.phaseTicks < 60) {
            // up to it - or, landed right on top of it, back off a step so the jaws (not the feet) are over it
            Vec3 away = new Vec3(m.getX() - spot.x, 0.0D, m.getZ() - spot.z);
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 stand = spot.add(away.scale(want));
            if (this.phaseTicks % 15 == 1) m.getNavigation().moveTo(stand.x, stand.y, stand.z, IndominusRex.SPEED_WALK);
            if (this.phaseTicks > 200) this.end("couldn't reach the carcass", 300);
            return;
        }
        m.getNavigation().stop();
        if (!m.isFacing(spot.x, spot.z, 25.0F)) {
            m.turnBodyToward(spot.x, spot.z, 8.0F);
            return;
        }
        int meat = this.meatAt(spot).size();
        int cycles = this.flier.snatchProfile().feedCycles() + 2 * Math.min(meat, 3);
        this.feedLength = cycles * SnatchPose.TEAR_TICKS;
        this.feedTicks = 0;
        ModLog.info("{} FEEDS on its kill ({} pieces of meat)", ModLog.who(m), meat);
        this.setPhase(SnatchPhase.FEED);
    }

    /** Pull, tear, swallow - in step with the client's feeding animation (SnatchPose: both count from the FEED phase). */
    private void feed() {
        IndominusRex m = this.mob;
        Vec3 spot = this.killSpot;
        if (spot == null || this.feedLength <= 0) {
            this.end("nothing to feed on", 300);
            return;
        }
        if (this.flier.isFlying()) this.flier.land();
        m.getLookControl().setLookAt(spot.x, spot.y, spot.z, 30.0F, 40.0F);
        m.getNavigation().stop();
        m.setBehaviourState(IndominusState.FEED);
        m.claimState();
        this.feedTicks++;
        int inCycle = this.feedTicks % SnatchPose.TEAR_TICKS;
        boolean swallow = this.feedTicks / SnatchPose.TEAR_TICKS % 3 == 2;
        if (inCycle == 11) {                                                   // the pull: a strip torn away
            if (swallow) {
                this.playVanilla(VanillaSounds.EAT, 0.9F, 0.6F);
            } else {
                this.playVanilla(VanillaSounds.EAT, 1.0F, 0.85F + m.getRandom().nextFloat() * 0.3F);
                if (!this.playerKill) this.tearMeat(spot);
            }
        }
        if (this.feedTicks >= this.feedLength) {
            if (!this.playerKill) this.eatAllMeat(spot);
            m.onAteCarcass();
            this.playVanilla(VanillaSounds.BURP, 0.6F, 0.7F);
            this.feedLength = 0;
            this.end("fed on its kill", 1200);
        } else if (m.getLastHurtByMob() != null && m.getLastHurtByMob().isAlive() && m.tickCount - m.getLastHurtByMobTimestamp() < 5) {
            this.feedLength = 0;
            this.end("driven off its kill", 300);
        }
    }

    /** Raw (or cooked) meat lying at the carcass: what the kill dropped. */
    private List<ItemEntity> meatAt(Vec3 spot) {
        return this.mob.level().getEntitiesOfClass(ItemEntity.class, new AABB(spot, spot).inflate(2.5D, 1.5D, 2.5D),
                e -> e.isAlive() && isMeat(e.getItem()));
    }

    public static boolean isMeat(ItemStack s) {
        return s.is(Items.BEEF) || s.is(Items.PORKCHOP) || s.is(Items.MUTTON) || s.is(Items.CHICKEN) || s.is(Items.RABBIT)
                || s.is(Items.COOKED_BEEF) || s.is(Items.COOKED_PORKCHOP) || s.is(Items.COOKED_MUTTON) || s.is(Items.COOKED_CHICKEN)
                || s.is(Items.COOKED_RABBIT);
    }

    /** One piece of the meat torn and eaten (bits fly). */
    private void tearMeat(Vec3 spot) {
        List<ItemEntity> meat = this.meatAt(spot);
        if (meat.isEmpty()) return;
        ItemEntity e = meat.get(0);
        ItemStack stack = e.getItem();
        if (this.mob.level() instanceof ServerLevel sl) {
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copyWithCount(1)), e.getX(), e.getY() + 0.2D, e.getZ(),
                    8, 0.15D, 0.1D, 0.15D, 0.08D);
        }
        ItemStack rest = stack.copy();
        rest.shrink(1);
        if (rest.isEmpty()) {
            e.discard();
        } else {
            e.setItem(rest);                                                   // (setItem: clients see the new count)
        }
    }

    /** It leaves nothing edible behind (the wool, the leather, the feathers stay). */
    private void eatAllMeat(Vec3 spot) {
        for (ItemEntity e : this.meatAt(spot)) e.discard();
    }

    private void playVanilla(String id, float volume, float pitch) {
        SoundEvent sound = VanillaSounds.get(id);
        if (sound != null) this.mob.playSound(sound, volume, pitch);
    }

    // =========================================================================== drop height

    /**
     * How far above the ground it lets go. A player: a fall that should cost about half their health (they are never
     * killed: {@link SnatchEvents} caps it); an animal: enough to kill it. From the real fall-damage rule: damage =
     * (distance - safe fall distance) x the fall damage multiplier (both attributes of the victim).
     */
    private double dropHeightFor(LivingEntity v) {
        double safe = v.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        double mult = Math.max(0.1D, v.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
        double max = this.flier.snatchProfile().maxDrop();
        if (v instanceof Player) {
            float hp = v.getHealth() + v.getAbsorptionAmount();
            double want = Mth.clamp(hp * 0.5F, 3.0F, Math.max(3.0F, hp - 2.0F));
            return Mth.clamp(safe + want / mult + 1.0D, 8.0D, max);
        }
        return Mth.clamp(safe + (v.getHealth() + 2.0D) / mult + 1.0D, 10.0D, max);
    }

    // =========================================================================== the grip: where the prey hangs (both sides)

    /** Model-size factor: 1 for an animal at the profile's reference scale. */
    private double size() {
        return this.mob.sizeScale() / this.flier.snatchProfile().refScale();
    }

    /** The talons / beak tip relative to the animal's origin, for a body yaw (degrees). */
    public Vec3 gripOffset(boolean beak, float yaw) {
        SnatchProfile p = this.flier.snatchProfile();
        double s = this.mob.sizeScale() / 16.0D;
        double fwd = (beak ? p.beakFwd() : p.feetFwd()) * s;
        double up = (beak ? p.beakUp() : p.feetUp()) * s;
        float r = yaw * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(r) * fwd, up, Mth.cos(r) * fwd);
    }

    /** Where the prey's feet go: hanging from the grip point (held across the back / by the scruff). */
    private Vec3 victimSpot(Entity v, boolean beak) {
        Vec3 grip = this.mob.position().add(this.gripOffset(beak, this.mob.yBodyRot));
        return grip.subtract(0.0D, v.getBbHeight() * (beak ? 0.95D : 0.88D), 0.0D);
    }

    /**
     * Positions the carried prey (call from the flier's positionRider, which runs every tick on the server and on
     * every client): under the talons / from the beak, eased in over the first few ticks after the grab, swinging back
     * a little with the flier's speed. Animals face the way it flies; a player keeps their own view.
     */
    public void positionVictim(Entity v, Entity.MoveFunction callback) {
        boolean beak = this.beakGrip(v);
        Vec3 at = this.victimSpot(v, beak);
        // the pendulum: it trails a little behind and swings with the turns
        Vec3 vel = new Vec3(this.mob.getX() - this.mob.xo, 0.0D, this.mob.getZ() - this.mob.zo);
        double sw = Math.min(vel.length() * 0.9D, 0.35D * Math.max(0.5D, this.size()));
        if (vel.lengthSqr() > 1.0E-6D) at = at.subtract(vel.normalize().scale(sw));
        if (this.attachFrom != null && this.attachAge < 6) {
            float t = (this.attachAge + 1) / 6.0F;
            at = at.add(this.attachFrom.scale(1.0F - t * t * (3.0F - 2.0F * t)));
        }
        if (this.attachAge < 99) this.attachAge++;
        callback.accept(v, at.x, at.y, at.z);
        if (!(v instanceof Player) && v instanceof LivingEntity le) {
            float yaw = this.mob.yBodyRot;
            v.setYRot(yaw);
            le.setYBodyRot(yaw);
            le.setYHeadRot(yaw);
        }
    }

    /** Called when the prey is added as a passenger on either side: start easing it in from where it was. */
    public void onVictimAttached(Entity v) {
        if (v instanceof net.minecraft.world.entity.player.Player) com.prehistoricreborn.advancement.ModAdvancements.onSnatched(v);
        Vec3 spot = this.victimSpot(v, this.beakGrip(v));
        Vec3 from = v.position().subtract(spot);
        this.attachFrom = from.lengthSqr() < 36.0D ? from : Vec3.ZERO;
        this.attachAge = 0;
    }

    /** Where the prey is let go: where it hangs, if that is free space - else just above, else at the flier. */
    public Vec3 dismountSpot(LivingEntity v) {
        Vec3 at = v.position();
        for (int i = 0; i < 4; i++) {
            AABB box = v.getDimensions(v.getPose()).makeBoundingBox(at.add(0.0D, i * 0.5D, 0.0D));
            if (this.mob.level().noCollision(v, box)) return at.add(0.0D, i * 0.5D, 0.0D);
        }
        return this.mob.position();
    }

    // =========================================================================== hooks

    /** The flier was hurt: a blow from its prey makes it loosen its grip (a player breaks free with a few). */
    public void onHurt(DamageSource source, float amount) {
        LivingEntity held = this.flier.getCarried();
        if (held == null || source.getEntity() != held) return;
        this.struggle += Mth.clamp(amount / Math.max(1.0F, this.mob.getMaxHealth() * 0.12F), 0.2F, 0.9F);
        this.showStruggle(held);
    }

    /** A player in its grip pressed sneak: they struggle. */
    public void onStruggle(Player p) {
        this.struggle += 0.12F;
        this.showStruggle(p);
    }

    private void showStruggle(LivingEntity held) {
        if (held instanceof ServerPlayer sp) {
            int pct = Math.min(99, Math.round(100.0F * this.struggle / this.flier.snatchProfile().gripStrength()));
            sp.displayClientMessage(Component.translatable("message.prehistoricreborn.snatch.struggle", pct).withStyle(ChatFormatting.YELLOW), true);
        }
    }

    /** It died: whatever it held falls (a player is still protected from the fall). */
    public void onDeath() {
        if (this.mob.level().isClientSide()) return;
        if (this.flier.getCarried() != null) this.release("it was killed");
        this.flier.setSnatchPhase(SnatchPhase.NONE);
        this.phase = SnatchPhase.NONE;
    }

    /**
     * Server, every tick (from the animal's customServerAiStep): a prey riding it outside a snatch (loaded from a save
     * with it, a player logging back in in its grip) - it carries on with the carry; on the ground it lets go.
     */
    public void serverTick() {
        LivingEntity held = this.flier.getCarried();
        if (held != null && !this.phase.holding() && this.phase != SnatchPhase.NONE) return;
        if (held != null && this.phase == SnatchPhase.NONE) {
            if (this.flier.isFlying() && this.flier.snatchEnabled() && (!(held instanceof Player) || this.flier.snatchesPlayers())) {
                ModLog.info("{} still holds {} - carries on", ModLog.who(this.mob), ModLog.who(held));
                this.quarry = held;
                this.healthAtGrab = this.mob.getHealth();
                this.dropHeight = this.dropHeightFor(held);
                this.centre = this.mob.position();
                this.setPhase(SnatchPhase.CARRY);
            } else {
                this.release("set down");
            }
        }
    }

    // =========================================================================== client

    /** Client animation state (lazily made). */
    public SnatchPose pose() {
        if (this.pose == null) this.pose = new SnatchPose();
        return this.pose;
    }

    /** Client, every tick: feeds the synced phase and what it holds into the animation state. */
    public void clientTick() {
        LivingEntity held = this.flier.getCarried();
        float load = held != null ? Mth.clamp(this.loadOf(held), 0.0F, 1.0F) : 0.0F;
        boolean beak = held != null ? this.beakGrip(held) : this.quarryGripGuess();
        double ground = this.flier.groundBelow(this.mob.getX(), this.mob.getZ());
        boolean near = this.mob.getY() - ground < 3.0D * Math.max(0.5D, this.size());
        boolean struck = this.mob.hurtTime == 9 || held != null && held.hurtTime == 9;
        this.pose().tick(this.flier.getSnatchPhase(), held != null, load, beak, near, struck);
    }

    /** Before the grab (the dive) the client doesn't know the quarry: the species' usual grip. */
    private boolean quarryGripGuess() {
        return this.flier.snatchProfile().beakMaxLoad() >= 1.0F;
    }
}
