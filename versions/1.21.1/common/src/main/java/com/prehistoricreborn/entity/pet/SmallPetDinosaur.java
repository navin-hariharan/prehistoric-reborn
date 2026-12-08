package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The shared base of the small dinosaurs that can be pets and companions (Oviraptor, Compsognathus - and the
 * Microceratus, Microraptor, Protoceratops, Hypsilophodon to come). Generalised from the Oviraptor's pet code.
 * <p>
 * <b>What every pet gets</b> (nothing to write):
 * <ul>
 *   <li><b>Taming by hand</b>: feed a wild one a food from its {@link #diet()} - each has its own chance to tame it
 *       (twice the chance for a hatchling); hearts when it works, smoke when it doesn't. Tamed: it never attacks its
 *       owner (the owner's blows do nothing at all), and other pets of the same owner are its friends.</li>
 *   <li><b>Orders</b> ({@link PetMode}): right-click = sit / stand up, sneak + right-click = follow / wander (it stays
 *       within {@link #wanderRange()} of where it was told). The owner sees the order on the action bar.</li>
 *   <li><b>Feeding</b>: its foods heal it; its favourite foods get a tamed male and female breeding (eggs in a nest,
 *       and the chicks belong to the parents' owner - see {@link #adoptFromNest}); a hatchling fed grows up faster.</li>
 *   <li><b>Defends its owner</b> (PetDefendOwnerGoal): it goes for whatever hurts the owner and whatever the owner
 *       attacks; whatever hurts the pet itself gets fought back for a while ({@link #provoke}). Badly hurt, it runs.</li>
 *   <li><b>Flees</b> from big predators ({@link #flee}, PetFleeGoal; a predator hunting it makes it run too).</li>
 *   <li><b>Fetching</b> (PetFetchGoal, optional): it picks up the items {@link #wantsToFetch} accepts and brings them
 *       to its owner; a wild one picks up what {@link #wildTakes} accepts ({@link #onPickedUp} decides what then).</li>
 *   <li><b>Peering</b>: an idle, curious one cocks its head at a player or an item nearby, one side then the other,
 *       like a bird (the model reads {@link #peeringAt}).</li>
 *   <li>Name tags and leads work as on any animal (and none of them despawn); its owner is told when it dies;
 *       Jade shows who tamed it, its orders, what it carries and what it likes to eat.</li>
 * </ul>
 * <b>To add a species</b>: extend this class, give it a {@link #diet()} (a static {@link PetDiet}), its sounds, and in
 * {@code registerGoals()} call {@code super.registerGoals()} then {@link #addPetGoals} (or add the goals you want);
 * optional hooks: {@link #companionTick} (its companion ability: called every tick for a tamed adult whose owner is
 * within 48 blocks), {@link #extraHuntable} (prey, wild aggression), {@link #onHurtBy} (a flock / pack reacting),
 * {@link #onFedByHand}, {@link #onTamed}, {@link #wantsToFetch} / {@link #wildTakes} / {@link #onPickedUp},
 * {@link #tamingEnabled}, {@link #feedAction}, {@link #tamedSound}. Species flags: {@link #petFlag} with
 * {@link #FLAG_SPECIES_1} .. {@link #FLAG_SPECIES_3}.
 */
public abstract class SmallPetDinosaur extends IndominusRex implements OwnableEntity, com.prehistoricreborn.entity.herbivore.FeedingPose {

    private static final EntityDataAccessor<Optional<UUID>> DATA_PET_OWNER = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Byte> DATA_PET_FLAGS = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_PET_MODE = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<ItemStack> DATA_PET_HELD = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<net.minecraft.core.BlockPos> DATA_FEED_POS = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> DATA_FEED_SPEC = SynchedEntityData.defineId(SmallPetDinosaur.class, EntityDataSerializers.INT);
    /** The plant a plant-eating pet is eating (synced: the feeding animation puts its mouth on it; see HerbivoreDinosaur). */
    private final com.prehistoricreborn.entity.herbivore.FeedTarget feedTarget =
            new com.prehistoricreborn.entity.herbivore.FeedTarget(this, DATA_FEED_POS, DATA_FEED_SPEC);
    private static final int FLAG_PEERING = 1;
    /** Free bits of the synced flag byte for the species' own use (the Oviraptor's threat display...). */
    public static final int FLAG_SPECIES_1 = 16, FLAG_SPECIES_2 = 32, FLAG_SPECIES_3 = 64;

    /** How long it stays angry at whatever hurt it, and goes on defending its owner (ticks). */
    protected static final int ANGER_TICKS = 600;
    protected static final int DEFEND_TICKS = 400;
    /** How far from its owner the companion ability works. */
    public static final double COMPANION_RANGE = 48.0D;

    @Nullable
    private UUID angerAt;
    private int angerTicks;
    @Nullable
    private LivingEntity defendTarget;
    private int defendTicks;
    @Nullable
    private Entity fleeFrom;
    private int fleeTicks;
    /** The owner's name, kept for Jade and the death message while the owner is offline. */
    private String ownerName = "";
    /** Where it was told to wander (it stays within wanderRange of it). */
    @Nullable
    private BlockPos home;
    @Nullable
    private Entity peerAt;
    private int peerTicks;
    private int peerCooldown = 100;
    /** Client: how far the head is cocked over (eased toward the synced flag). */
    private float peer;

    protected SmallPetDinosaur(EntityType<? extends SmallPetDinosaur> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PET_OWNER, Optional.empty());
        builder.define(DATA_PET_FLAGS, (byte) 0);
        builder.define(DATA_PET_MODE, (byte) PetMode.FOLLOW.ordinal());
        builder.define(DATA_PET_HELD, ItemStack.EMPTY);
        builder.define(DATA_FEED_POS, net.minecraft.core.BlockPos.ZERO);
        builder.define(DATA_FEED_SPEC, 0);
    }

    // =========================================================================== feeding (the plant-eating pets)

    /** The plant it is eating now: its grazing goal sets it for the meal (client: the feeding animation). */
    public com.prehistoricreborn.entity.herbivore.FeedTarget feedTarget() {
        return this.feedTarget;
    }

    @Override
    public float feedAim(float pt) {
        return this.feedTarget.aim(pt);
    }

    @Override
    public boolean feedTarget(float pt, float[] out) {
        return this.feedTarget.modelPoint(pt, out);
    }

    @Override
    public float mealTime(float pt) {
        return this.feedTarget.mealTime(pt);
    }

    @Override
    public int feedStyle() {
        return this.feedTarget.style();
    }

    /** The goals every pet uses: sitting, running away, following its owner, wandering, defending its owner. */
    protected void addPetGoals() {
        this.goalSelector.addGoal(1, new PetSitGoal(this));
        this.goalSelector.addGoal(1, new PetFleeGoal(this));
        this.goalSelector.addGoal(2, new com.prehistoricreborn.entity.ai.SoundFrightGoal(this));   // wild prey: running from a sound
        this.goalSelector.addGoal(4, new PetFollowOwnerGoal(this));
        this.goalSelector.addGoal(9, new PetWanderGoal(this));
        this.targetSelector.addGoal(0, new PetDefendOwnerGoal(this));
    }

    // =========================================================================== species hooks

    /** What it eats from your hand, what tames it, what heals it and what gets a pair breeding. */
    public abstract PetDiet diet();

    /** The config switch for taming this species. */
    protected boolean tamingEnabled() {
        return true;
    }

    /** The animation when it takes food from your hand. */
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    /** Played when it is tamed (null: none). */
    @Nullable
    protected SoundEvent tamedSound() {
        return null;
    }

    protected void onTamed(Player player) {
    }

    /** Fed by hand ({@code food} is a copy of what it ate); {@code wasWild}: it wasn't tamed before this. */
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
    }

    /** Its companion ability: every tick, for a tamed adult whose owner is within {@link #COMPANION_RANGE} blocks. */
    protected void companionTick(LivingEntity owner) {
    }

    /** More it goes for on sight, on top of what it is angry at or defends its owner from (prey, wild aggression). */
    protected boolean extraHuntable(LivingEntity e) {
        return false;
    }

    /** Something hurt it (after it decided to fight back): a flock or pack can react here. */
    protected void onHurtBy(LivingEntity attacker) {
    }

    /** Tamed: does it pick this item up and bring it to its owner? (PetFetchGoal) */
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    /** Wild: does it pick this item up? (PetFetchGoal; see onPickedUp) */
    public boolean wildTakes(ItemEntity item) {
        return false;
    }

    /** It just picked up {@link #getHeldItem()} (a wild one usually eats it here). */
    protected void onPickedUp(ItemStack stack) {
    }

    /** How far from the spot where it was told to wander it goes. */
    public double wanderRange() {
        return 16.0D;
    }

    /** How much faster than the shared turn rate it turns (IndominusMoveControl): small, nimble animals > 1. */
    public float turnAgility() {
        return 1.0F;
    }

    /** It follows its owner once they are this far away (and runs to catch up at 1.6x it). */
    public double followStartDistance() {
        return 10.0D;
    }

    /** ...and stops this far short of them. */
    public double followStopDistance() {
        return 3.0D;
    }

    // =========================================================================== flags, orders & the held item

    protected boolean petFlag(int f) {
        return (this.entityData.get(DATA_PET_FLAGS) & f) != 0;
    }

    protected void setPetFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_PET_FLAGS);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_PET_FLAGS, n);
    }

    public PetMode getMode() {
        return PetMode.byId(this.entityData.get(DATA_PET_MODE));
    }

    public void setMode(PetMode mode) {
        this.entityData.set(DATA_PET_MODE, (byte) mode.ordinal());
        if (mode == PetMode.SIT) {
            this.getNavigation().stop();
            this.setTarget(null);
        }
        if (mode == PetMode.WANDER) this.home = this.blockPosition();
    }

    /** Only a tamed one obeys orders (a wild one is never "sitting" or "wandering"). */
    public boolean isSitting() {
        return this.isTame() && this.getMode() == PetMode.SIT;
    }

    public boolean isWandering() {
        return this.isTame() && this.getMode() == PetMode.WANDER;
    }

    public boolean isFollowing() {
        return this.isTame() && this.getMode() == PetMode.FOLLOW;
    }

    @Nullable
    public BlockPos getHome() {
        return this.home;
    }

    /** The item it carries in its mouth / beak. */
    public ItemStack getHeldItem() {
        return this.entityData.get(DATA_PET_HELD);
    }

    public void setHeldItem(ItemStack stack) {
        this.entityData.set(DATA_PET_HELD, stack.copy());
    }

    public boolean isCarrying() {
        return !this.getHeldItem().isEmpty();
    }

    /** Takes (part of) a dropped stack into its mouth: {@code max} items at most. */
    public void pickUp(ItemEntity item, int max) {
        ItemStack stack = item.getItem();
        int n = Math.max(1, Math.min(max, stack.getCount()));
        this.setHeldItem(stack.copyWithCount(n));
        stack.shrink(n);
        if (stack.isEmpty()) item.discard();
        else item.setItem(stack);
        this.onPickedUp(this.getHeldItem());
    }

    /** Puts what it carries down at its owner's feet, ready to pick up. */
    public void deliverHeld(LivingEntity owner) {
        ItemStack held = this.getHeldItem();
        if (held.isEmpty()) return;
        this.setHeldItem(ItemStack.EMPTY);
        Vec3 off = this.position().subtract(owner.position());
        off = off.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : off.normalize().scale(0.6D);
        ItemEntity drop = new ItemEntity(this.level(), owner.getX() + off.x, owner.getY() + 0.2D, owner.getZ() + off.z, held);
        drop.setDeltaMovement(Vec3.ZERO);
        drop.setNoPickUpDelay();
        this.level().addFreshEntity(drop);
        this.playAction(IndominusAction.CHIRP, true);
        ModLog.debug("{} brings {} {}", ModLog.who(this), owner.getName().getString(), held);
    }

    /** Eats what it carries: hunger gone, a little health back. */
    public void eatHeld() {
        if (!this.isCarrying()) return;
        this.setHeldItem(ItemStack.EMPTY);
        this.playAction(IndominusAction.CHEW);
        this.onAte();
    }

    // =========================================================================== peering (the head cocked to one side)

    @Override
    public float peeringAt() {
        return this.peer;
    }

    public boolean isPeering() {
        return this.petFlag(FLAG_PEERING);
    }

    /** Server: cock its head at {@code what} for a while. */
    public void peerAt(Entity what, int ticks) {
        this.peerAt = what;
        this.peerTicks = ticks;
        this.setPetFlag(FLAG_PEERING, true);
    }

    private void tickPeering() {
        if (this.peerCooldown > 0) this.peerCooldown--;
        if (this.peerTicks > 0) {
            boolean busy = this.getTarget() != null || this.isActionLocked() || this.getBehaviourState() != IndominusState.IDLE
                    || this.peerAt == null || !this.peerAt.isAlive() || this.distanceToSqr(this.peerAt) > 10.0D * 10.0D;
            if (busy || --this.peerTicks <= 0) {
                this.peerTicks = 0;
                this.peerAt = null;
                this.setPetFlag(FLAG_PEERING, false);
                this.peerCooldown = 80 + this.random.nextInt(120);
            } else {
                this.getLookControl().setLookAt(this.peerAt, 20.0F, 40.0F);
            }
            return;
        }
        if (this.peerCooldown > 0 || this.tickCount % 20 != 0 || this.getTarget() != null || this.isActionLocked()
                || this.getBehaviourState() != IndominusState.IDLE || this.getNavigation().isInProgress()) return;
        if (this.random.nextFloat() > 0.2F + 0.5F * this.getCuriosity()) {
            this.peerCooldown = 40;
            return;
        }
        Entity best = null;
        double bestD = 7.0D * 7.0D;
        for (Entity e : this.level().getEntities(this, this.getBoundingBox().inflate(7.0D, 3.0D, 7.0D),
                e -> e instanceof Player p && !p.isSpectator() || e instanceof ItemEntity)) {
            double d = this.distanceToSqr(e);
            if (d < bestD && this.hasLineOfSight(e)) {
                bestD = d;
                best = e;
            }
        }
        if (best != null) this.peerAt(best, 40 + this.random.nextInt(50));
        else this.peerCooldown = 60;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.feedTarget.tickClient();
            float goal = this.isPeering() ? 1.0F : 0.0F;
            this.peer += Mth.clamp(goal - this.peer, -0.1F, 0.1F);
        }
    }

    // =========================================================================== taming & the owner

    public boolean isTame() {
        return this.entityData.get(DATA_PET_OWNER).isPresent();
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_PET_OWNER).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_PET_OWNER, Optional.ofNullable(uuid));
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public void setOwnerName(String name) {
        this.ownerName = name == null ? "" : name;
    }

    public boolean isOwnedBy(@Nullable Entity e) {
        UUID owner = this.getOwnerUUID();
        return e != null && owner != null && owner.equals(e.getUUID());
    }

    /** Same owner, or both wild: they never fight each other. */
    public boolean sameSide(SmallPetDinosaur other) {
        UUID a = this.getOwnerUUID(), b = other.getOwnerUUID();
        return a == null && b == null || a != null && a.equals(b);
    }

    /** One of its own flock / pack: the same species, the same side. */
    public boolean isPackmate(@Nullable Entity e) {
        return e instanceof SmallPetDinosaur p && p != this && p.getClass() == this.getClass() && this.sameSide(p);
    }

    /** A friend: one of its pack, or (tamed) its owner and its owner's other pets. */
    public boolean isFriend(@Nullable Entity e) {
        if (e == null) return false;
        if (this.isPackmate(e) || this.isOwnedBy(e)) return true;
        UUID owner = this.getOwnerUUID();
        return owner != null && e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID());
    }

    /**
     * Who {@code e} is to it ({@link PetTrust}): its owner; the owner's side (what the owner threw or shot, the animal the
     * owner rides or that rides the owner, the owner's other tamed / imprinted / leashed animals, the players on the
     * owner's team); another player; another creature. A wild one has no owner's side.
     */
    public PetTrust.Relation relationTo(@Nullable Entity e) {
        if (e == null) return PetTrust.Relation.NONE;
        if (this.isTame()) {
            if (this.isOwnedBy(e)) return PetTrust.Relation.OWNER;
            if (this.ownersSide(e, 0)) return PetTrust.Relation.OWNERS_SIDE;
        }
        return e instanceof Player ? PetTrust.Relation.STRANGER : PetTrust.Relation.CREATURE;
    }

    /** Tamed, and {@code e} is its owner or on its owner's side: never a threat to it (no warning, hiss, startle or flight). */
    public boolean trusts(@Nullable Entity e) {
        return PetTrust.trusted(this.isTame(), this.relationTo(e));
    }

    private boolean ownersSide(Entity e, int depth) {
        UUID owner = this.getOwnerUUID();
        if (owner == null || depth > 3) return false;
        if (owner.equals(e.getUUID())) return true;
        LivingEntity o = this.getOwner();
        if (o != null && e instanceof Mob m && m.getTarget() == o) return false;             // turned on the owner: no friend
        if (e instanceof net.minecraft.world.entity.projectile.Projectile p) {
            Entity shooter = p.getOwner();
            return shooter != null && shooter != e && this.ownersSide(shooter, depth + 1);    // the owner's egg, snowball, arrow
        }
        if (e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID())) return true;  // the owner's pets, horses, Pteranodon
        if (o == null) return false;
        if (e.hasIndirectPassenger(o) || o.hasIndirectPassenger(e)) return true;              // the owner's mount; one on the owner's shoulder
        if (e instanceof com.prehistoricreborn.entity.Velociraptor v && v.isTrainer(o)) return true;
        if (e instanceof com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur h && h.isFriend(o)) return true;
        if (e instanceof Mob m && m.getLeashHolder() == o) return true;
        return e instanceof Player && e != o && o.isAlliedTo(e);                               // the owner's team (scoreboard)
    }

    /** Every other one of its pack (same species, same side) within {@code range} blocks. */
    public <T extends SmallPetDinosaur> List<T> packmates(Class<T> kind, double range) {
        return this.level().getEntitiesOfClass(kind, this.getBoundingBox().inflate(range), o -> o != this && o.isAlive() && this.isPackmate(o));
    }

    public void tame(Player player) {
        this.setOwnerUUID(player.getUUID());
        this.setOwnerName(player.getName().getString());
        this.setMode(PetMode.FOLLOW);
        this.setPersistenceRequired();
        this.setTarget(null);
        this.angerAt = null;
        this.angerTicks = 0;
        this.fleeTicks = 0;
        this.fleeFrom = null;
        this.getNavigation().stop();
        this.endRetreat();
        if (player instanceof ServerPlayer sp) CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        this.level().broadcastEntityEvent(this, (byte) 7);
        SoundEvent sound = this.tamedSound();
        if (sound != null) this.playSound(sound, 1.2F, this.getVoicePitch());
        this.onTamed(player);
        ModLog.info("{} TAMED by {}", ModLog.who(this), player.getName().getString());
    }

    /** Its foods: what it eats off the ground too, and (as far as Minecraft's breeding code is concerned) its food. */
    @Override
    public boolean isFood(ItemStack stack) {
        return this.diet().eats(stack);
    }

    /** Eats a food: heals, hunger gone, the feeding animation. */
    protected void eat(PetDiet.Food food) {
        this.heal(food.heal());
        this.onAte();
        this.playAction(this.feedAction());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // name tags (and the like) work as on any animal
        if (stack.is(Items.NAME_TAG) || stack.is(Items.LEAD)) return super.mobInteract(player, hand);
        PetDiet.Food food = this.diet().of(stack);
        if (this.level().isClientSide()) {
            return food != null && !this.isTame() || this.isOwnedBy(player) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!this.isTame()) {
            if (food == null) return super.mobInteract(player, hand);
            if (this.isAngryAt(player)) return InteractionResult.PASS;          // not while it's still angry with you
            ItemStack eaten = stack.copyWithCount(1);
            stack.consume(1, player);
            this.eat(food);
            float chance = food.tameChance() * (this.isBaby() ? 2.0F : 1.0F);
            if (this.tamingEnabled() && chance > 0.0F) {
                if (this.random.nextFloat() < chance && !com.prehistoricreborn.platform.Services.PLATFORM.onAnimalTame(this, player)) {
                    this.tame(player);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            this.onFedByHand(player, eaten, food, true);
            return InteractionResult.SUCCESS;
        }
        if (!this.isOwnedBy(player)) return InteractionResult.PASS;
        if (food != null) {
            boolean hurt = this.getHealth() < this.getMaxHealth();
            if (!hurt && (food.breeds() || this.isBaby())) {
                return super.mobInteract(player, hand);                       // breeding / growing up, as for any animal
            }
            ItemStack eaten = stack.copyWithCount(1);
            stack.consume(1, player);
            this.eat(food);
            this.onFedByHand(player, eaten, food, false);
            return InteractionResult.SUCCESS;
        }
        // orders: right-click sit / stand up; sneak + right-click follow / wander
        PetMode mode = this.getMode();
        PetMode next = player.isSecondaryUseActive() ? (mode == PetMode.WANDER ? PetMode.FOLLOW : PetMode.WANDER)
                : (mode == PetMode.SIT ? PetMode.FOLLOW : PetMode.SIT);
        this.setMode(next);
        this.playAction(IndominusAction.CHIRP, true);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.pet." + next.key(), this.getDisplayName()), true);
        ModLog.debug("{} -> {} (owner's order)", ModLog.who(this), next);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 6 || id == 7) {
            ParticleOptions p = id == 7 ? ParticleTypes.HEART : ParticleTypes.SMOKE;
            for (int i = 0; i < 7; i++) {
                this.level().addParticle(p, this.getRandomX(1.0D), this.getRandomY() + 0.4D, this.getRandomZ(1.0D),
                        this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.isTame() && this.isFriend(entity)) return true;
        return super.isAlliedTo(entity);
    }

    /** Defend the owner: go for {@code target} for a while (PetDefendOwnerGoal). */
    public void defend(LivingEntity target) {
        if (target == this || this.isFriend(target) || !target.isAlive()) return;
        this.defendTarget = target;
        this.defendTicks = DEFEND_TICKS;
        if (this.isSitting() || this.isBaby()) return;                    // sitting pets stay put
        ModLog.debug("{} defends its owner against {}", ModLog.who(this), ModLog.who(target));
        this.setTarget(target);
    }

    @Nullable
    public LivingEntity getDefendTarget() {
        return this.defendTicks > 0 ? this.defendTarget : null;
    }

    // =========================================================================== peaceful: it fights back

    public boolean isAngryAt(@Nullable Entity e) {
        return e != null && this.angerTicks > 0 && e.getUUID().equals(this.angerAt);
    }

    /** Hurt by (or mobbing) {@code attacker}: it fights back for a while. */
    public void provoke(LivingEntity attacker) {
        if (attacker == this || !attacker.isAlive() || this.isFriend(attacker)) return;
        if (attacker instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.angerAt = attacker.getUUID();
        this.angerTicks = ANGER_TICKS;
        if (this.isSitting()) this.setMode(PetMode.FOLLOW);
        if (this.isRetreating() || this.isBaby()) return;
        if (this.getTarget() != attacker && this.distanceToSqr(attacker) < 32.0D * 32.0D) {
            if (this.isSleeping()) this.wakeUp();
            this.setTarget(attacker);
        }
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e)) return false;
        if (this.isFriend(e)) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.isAngryAt(e)) return true;
        if (this.isSitting()) return false;                               // a sitting pet stays put
        return e == this.defendTarget && this.defendTicks > 0 || this.extraHuntable(e);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isOwnedBy(target)) return false;
        return super.canAttack(target);
    }

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A pack animal that never fights its own kind: any adult of its kind is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** Hunted by a predator: it runs. A pet sitting tight stays put. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        this.flee(predator, ticks);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        return false;                                                 // it never starts a fight with another dinosaur
    }

    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof SmallPetDinosaur p && p != this && this.sameSide(p)
                && (p.getClass() == this.getClass() || this.isTame());
    }

    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    @Override
    public void beginSearch(Vec3 lastKnown, LivingEntity quarry) {
        // a quarrel is over when it's over: no searching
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
    protected boolean roarShakesPlayers() {
        return false;
    }

    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /**
     * A tamed one isn't spooked by its owner's side ({@link PetTrust#startledBySound}): the owner's footsteps and noises,
     * what the owner throws or shoots, the owner's mount, a noise with no maker right beside the owner - no startle, no
     * hiss, no going over to look. A sitting one stays put.
     */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        boolean nearOwner = source == null && this.isTame() && this.ownerNear(pos, PetTrust.OWNER_NOISE_RADIUS);
        if (!PetTrust.startledBySound(this.isTame(), this.isSitting(), this.relationTo(source), nearOwner)) return;
        super.onHeard(pos, source, volume, kind);
    }

    /**
     * The species' response (SoundResponse) for it now: a tamed one sitting, or within 16 blocks of its owner, is CALM - a
     * glance round, no startle, no flight, no going over to look; otherwise as its kind (the wild prey run).
     */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        boolean ownerNear = false;
        if (this.isTame()) {
            LivingEntity owner = this.getOwner();
            ownerNear = owner != null && owner.level() == this.level() && owner.distanceToSqr(this) < 16.0D * 16.0D;
        }
        return com.prehistoricreborn.entity.sound.SoundResponse.resolve(super.soundResponse(), this.isTame(), this.isSitting(), ownerNear,
                com.prehistoricreborn.IndominusConfig.preyFleeFromSounds());
    }

    /**
     * Wild prey (PREY_FLEE) hears something: its pack, its owner's side and other animals' calls are nothing; a hunter's
     * roar or footfalls set it (and its pack) running from the hunter (flee - PetFleeGoal); any other frightening sound
     * (PreyFright#frightens) from the place it came from (SoundFrightGoal), with its pack and an alarm call. A faint one:
     * a look round. It keeps hunting small things: while it has a quarry only a blast or a hunter breaks it off.
     */
    @Override
    protected boolean onHeardAsPrey(com.prehistoricreborn.entity.sound.SoundResponse response, Vec3 pos, @Nullable Entity source,
                                    float volume, SoundKind kind, float intensity, double dist) {
        if (super.onHeardAsPrey(response, pos, source, volume, kind, intensity, dist)) return true;
        if (response != com.prehistoricreborn.entity.sound.SoundResponse.PREY_FLEE) return false;
        com.prehistoricreborn.entity.sound.PreyFright.Source who = this.soundSourceOf(source, kind);
        if (who == com.prehistoricreborn.entity.sound.PreyFright.Source.KIN || who == com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND) {
            return true;
        }
        boolean scary = com.prehistoricreborn.entity.sound.PreyFright.frightens(kind, volume, dist, who);
        if (scary && kind == SoundKind.STEP && volume < 0.7F && source instanceof Player && this.hasLineOfSight(source)) scary = false;
        boolean hunterHeard = who == com.prehistoricreborn.entity.sound.PreyFright.Source.PREDATOR && source instanceof LivingEntity;
        if (this.getTarget() != null && !(scary && (hunterHeard || kind == SoundKind.EXPLOSION))) return false;   // busy hunting / fighting
        if (who == com.prehistoricreborn.entity.sound.PreyFright.Source.OTHER && !scary) return true;
        if (hunterHeard) {
            LivingEntity hunter = (LivingEntity) source;
            if (hunter instanceof IndominusRex r && r.isUnseenStalker()) return true;   // creeping up: it heard nothing
            if (!scary) {
                this.listenAt(pos, intensity);
                return true;
            }
            if (hunter instanceof IndominusRex r) r.revealTo(this);
            if (this.getFleeFrom() == hunter) {                                  // already running from it: keep running
                this.flee(hunter, 120);
                return true;
            }
            long now = this.level().getGameTime();
            List<IndominusRex> pack = com.prehistoricreborn.entity.ai.SoundFrightGoal.herdOf(this);
            long packLast = com.prehistoricreborn.entity.sound.NoiseCallGate.never();
            for (IndominusRex p : pack) packLast = Math.max(packLast, p.preyFright().calls.lastCall());
            if (this.preyFright().calls.tryCall(now, com.prehistoricreborn.IndominusConfig.preyAlarmCooldownTicks(), packLast)) this.soundAlarmCall();
            if (this.getTarget() != null) this.setTarget(null);                   // (a small quarry is dropped)
            this.flee(hunter, 120);
            for (IndominusRex p : pack) p.fleeFrom(hunter, 120);
            return true;
        }
        if (!scary) {
            this.listenAt(pos, intensity);
            return true;
        }
        if (this.getTarget() != null) this.setTarget(null);
        com.prehistoricreborn.entity.ai.SoundFrightGoal.frighten(this, pos, kind, volume, dist);
        return true;
    }

    /** Who made a sound, for a small pet (a projectile: whoever threw / shot it). */
    protected com.prehistoricreborn.entity.sound.PreyFright.Source soundSourceOf(@Nullable Entity source, SoundKind kind) {
        Entity e = source instanceof net.minecraft.world.entity.projectile.Projectile p && p.getOwner() != null ? p.getOwner() : source;
        if (e == null) return com.prehistoricreborn.entity.sound.PreyFright.Source.NONE;
        if (e == this || e.getClass() == this.getClass() || this.isPackmate(e)) return com.prehistoricreborn.entity.sound.PreyFright.Source.KIN;
        if (this.trusts(e)) return com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND;
        if (e instanceof Player p) {
            boolean food = this.isFood(p.getMainHandItem()) || this.isFood(p.getOffhandItem());
            return food && (kind == SoundKind.STEP || kind == SoundKind.PLAYER) ? com.prehistoricreborn.entity.sound.PreyFright.Source.FRIEND
                    : com.prehistoricreborn.entity.sound.PreyFright.Source.PLAYER;
        }
        if (e instanceof IndominusRex r) {
            return !r.isHerbivore() && !(r instanceof SmallPetDinosaur) && !r.isBaby() && !r.isSleeping()
                    ? com.prehistoricreborn.entity.sound.PreyFright.Source.PREDATOR : com.prehistoricreborn.entity.sound.PreyFright.Source.OTHER;
        }
        if (e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof net.minecraft.world.entity.animal.Fox
                || e instanceof net.minecraft.world.entity.animal.Wolf w && !w.isTame()) {
            return com.prehistoricreborn.entity.sound.PreyFright.Source.PREDATOR;
        }
        if (com.prehistoricreborn.entity.sound.HearingRules.playerMade(e)) return com.prehistoricreborn.entity.sound.PreyFright.Source.PLAYER;
        return com.prehistoricreborn.entity.sound.PreyFright.Source.OTHER;
    }

    /** A sound that doesn't frighten it: a look that way (on edge after a fright: it keeps watching). */
    private void listenAt(Vec3 pos, float intensity) {
        com.prehistoricreborn.entity.sound.PreyFright.State st = this.preyFright();
        if (st.isActive()) {
            st.heard(this.level().getGameTime());
            return;
        }
        if (intensity < 0.12F || this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.ALERT) return;
        this.listenTo(pos, 0.4F, 30 + (int) (intensity * 50.0F));
    }

    /** Running from a hunter (PetFleeGoal has it): a flight from a sound waits. */
    @Override
    public boolean busyFleeing() {
        return this.getFleeFrom() != null || super.busyFleeing();
    }

    private boolean ownerNear(Vec3 pos, double r) {
        LivingEntity owner = this.getOwner();
        return owner != null && owner.position().distanceToSqr(pos) < r * r;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity src = source.getEntity();
        if (!this.level().isClientSide() && this.isTame() && this.isOwnedBy(src)) {
            return false;                                             // its owner's blows: nothing happens
        }
        LivingEntity attacker = src instanceof LivingEntity le && le != this ? le : null;
        boolean wasAngry = attacker != null && this.isAngryAt(attacker);
        UUID oldAnger = this.angerAt;
        int oldTicks = this.angerTicks;
        if (!this.level().isClientSide() && attacker != null && this.isAlive() && !this.isFriend(attacker)) {
            // angry first, so the base reaction (whirl round and go for it) treats it as fair game
            this.angerAt = attacker.getUUID();
            this.angerTicks = ANGER_TICKS;
        }
        boolean result = super.hurt(source, amount);
        if (this.level().isClientSide()) return result;
        if (!result) {
            if (attacker != null && !wasAngry) {
                this.angerAt = oldAnger;
                this.angerTicks = oldTicks;
            }
            return false;
        }
        if (attacker != null && this.isAlive() && !this.isFriend(attacker)) {
            this.provoke(attacker);
            this.onHurtBy(attacker);
        }
        return true;
    }

    /**
     * A small animal's blows are light: the big predators' area attacks (the stomp that shakes the ground, the tail
     * whip that throws you, the headbutt that tosses you up) become a single light strike on what it is fighting.
     */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        switch (action) {
            case CLAW_SWIPE, HEADBUTT, STOMP, TAIL_WHIP -> {
                if (this.isDeadOrDying() || target == null || !target.isAlive()) return;
                boolean behind = action == IndominusAction.TAIL_WHIP;
                if (this.inArc(target, behind ? 9.0D : 7.5D, behind ? 70.0F : 60.0F, behind)) {
                    this.hurtOne(target, behind ? 0.5F : 0.8F, 0.1F);
                }
            }
            default -> super.resolveAttack(action, target);
        }
    }

    // =========================================================================== running away

    public void flee(Entity from, int ticks) {
        if (this.isSitting() || this.isBaby() && this.isTame()) return;
        if (this.trusts(from)) return;                                // never from its owner, the owner's mount or pets
        this.fleeFrom = from;
        this.fleeTicks = Math.max(this.fleeTicks, ticks);
        if (this.getTarget() == from) this.setTarget(null);
    }

    @Nullable
    public Entity getFleeFrom() {
        return this.fleeTicks > 0 && this.fleeFrom != null && this.fleeFrom.isAlive() ? this.fleeFrom : null;
    }

    /** A dinosaur far bigger than it (any other species of this mod but the small pets) or anything large: run. */
    public static boolean isBigPredator(Entity e) {
        if (e instanceof SmallPetDinosaur) return false;
        if (e instanceof IndominusRex rex) return !rex.isBaby();
        return e instanceof Mob && e.getBbWidth() * e.getBbHeight() > 2.6F;
    }

    /**
     * The nearest adult big dinosaur it can see within {@code range} blocks (null: none) - never one on its owner's side
     * (the Pteranodon or the imprinted raptor / Triceratops its owner rides or keeps: no alarm, no running from those).
     */
    @Nullable
    public IndominusRex bigPredatorInSight(double range) {
        IndominusRex best = null;
        double bestD = Double.MAX_VALUE;
        for (IndominusRex rex : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(range, 6.0D, range),
                r -> !(r instanceof SmallPetDinosaur) && r.isAlive() && !r.isBaby() && !this.trusts(r))) {
            double d = this.distanceToSqr(rex);
            if (d < bestD && this.clearSight(rex)) {
                bestD = d;
                best = rex;
            }
        }
        return best;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.fleeTicks > 0 && --this.fleeTicks == 0) this.fleeFrom = null;
        if (this.angerTicks > 0 && --this.angerTicks == 0) {
            if (this.getTarget() != null && this.getTarget().getUUID().equals(this.angerAt) && this.getTarget() != this.defendTarget) {
                ModLog.debug("{} calms down", ModLog.who(this));
                this.setTarget(null);
            }
            this.angerAt = null;
        }
        if (this.defendTicks > 0 && --this.defendTicks == 0) {
            if (this.getTarget() == this.defendTarget && !this.isAngryAt(this.defendTarget)) this.setTarget(null);
            this.defendTarget = null;
        }
        LivingEntity t = this.getTarget();
        if (t != null && (this.isOwnedBy(t) || !this.isHuntable(t))) this.setTarget(null);
        this.tickPeering();
        if (this.isTame()) {
            LivingEntity owner = this.getOwner();
            if (owner != null && this.tickCount % 200 == 0) this.setOwnerName(owner.getName().getString());
            // a follower asleep wakes when its owner moves off
            if (owner != null && this.isFollowing() && this.isSleeping() && this.tickCount % 20 == 0 && owner.level() == this.level()
                    && this.distanceToSqr(owner) > this.followStartDistance() * this.followStartDistance()) {
                this.wakeUp();
            }
            if (owner != null && owner.isAlive() && owner.level() == this.level() && !this.isBaby()
                    && this.distanceToSqr(owner) < COMPANION_RANGE * COMPANION_RANGE) {
                this.companionTick(owner);
            }
            if (this.greetCooldown > 0) this.greetCooldown--;
            if (owner != null && this.tickCount % 10 == 0) this.tickGreeting(owner);
        }
    }

    // =========================================================================== greeting its owner

    /** Its owner has been away (more than 12 blocks off): it greets them when they come back. */
    private boolean ownerAway;
    private int greetCooldown;

    /** The owner coming back up to it: a chirp, a look and the head cocked - never the warning it gives a stranger. */
    private void tickGreeting(LivingEntity owner) {
        if (!owner.isAlive() || owner.level() != this.level() || owner.isSpectator()) {
            this.ownerAway = true;
            return;
        }
        double d2 = this.distanceToSqr(owner);
        if (d2 > 12.0D * 12.0D) {
            this.ownerAway = true;
        } else if (this.ownerAway && d2 < 5.0D * 5.0D && this.canGreet()) {
            this.ownerAway = false;
            this.greetOwner(owner);
        }
    }

    /** Free to greet its owner (not fighting, running, asleep or busy with an animation)? */
    public boolean canGreet() {
        return this.greetCooldown <= 0 && this.getTarget() == null && this.getFleeFrom() == null && !this.isSleeping()
                && !this.isActionLocked() && !this.isRetreating();
    }

    /** Greets its owner: turns its head to them, chirps, and cocks its head (the friendly reaction). */
    public void greetOwner(LivingEntity owner) {
        this.greetCooldown = 200 + this.random.nextInt(100);
        this.getLookControl().setLookAt(owner, 30.0F, 30.0F);
        this.playAction(IndominusAction.CHIRP, true);
        if (this.getBehaviourState() == IndominusState.IDLE) this.peerAt(owner, 30 + this.random.nextInt(30));
        ModLog.debug("{} greets its owner {}", ModLog.who(this), owner.getName().getString());
    }

    // =========================================================================== breeding & the nest

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other.getClass() == this.getClass() && other instanceof SmallPetDinosaur p && this.sameSide(p);
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return super.canPairWith(other) && other.getClass() == this.getClass() && other instanceof SmallPetDinosaur p && this.sameSide(p);
    }

    /** A baby of a tamed pair belongs to their owner. */
    protected void raiseAsOwn(SmallPetDinosaur baby) {
        if (!this.isTame()) return;
        baby.setOwnerUUID(this.getOwnerUUID());
        baby.setOwnerName(this.getOwnerName());
        baby.setPersistenceRequired();
    }

    /** An egg block hatching: a chick from a tamed pair's nest at {@code pos} belongs to their owner. */
    public static void adoptFromNest(SmallPetDinosaur chick, ServerLevel level, BlockPos pos) {
        for (SmallPetDinosaur parent : level.getEntitiesOfClass(SmallPetDinosaur.class, new AABB(pos).inflate(48.0D),
                p -> p.getClass() == chick.getClass() && p.isTame() && pos.equals(p.getNestPos()))) {
            parent.raiseAsOwn(chick);
            return;
        }
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = this.getOwnerUUID();
        if (owner != null) tag.putUUID("Owner", owner);
        if (!this.ownerName.isEmpty()) tag.putString("OwnerName", this.ownerName);
        tag.putInt("PetMode", this.getMode().ordinal());
        tag.putBoolean("Sitting", this.getMode() == PetMode.SIT);
        if (this.home != null) tag.putLong("PetHome", this.home.asLong());
        if (this.isCarrying()) tag.put("Held", com.prehistoricreborn.platform.version.VersionCompat.saveItem(this.getHeldItem(), this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.setOwnerName(tag.getString("OwnerName"));
        // (an Oviraptor saved before the pet framework only has "Sitting")
        PetMode mode = tag.contains("PetMode") ? PetMode.byId(tag.getInt("PetMode")) : tag.getBoolean("Sitting") ? PetMode.SIT : PetMode.FOLLOW;
        this.entityData.set(DATA_PET_MODE, (byte) mode.ordinal());
        this.home = tag.contains("PetHome") ? BlockPos.of(tag.getLong("PetHome")) : null;
        if (mode == PetMode.WANDER && this.home == null) this.home = this.blockPosition();
        this.setHeldItem(tag.contains("Held") ? com.prehistoricreborn.platform.version.VersionCompat.loadItem(this.registryAccess(), tag.getCompound("Held")) : ItemStack.EMPTY);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide() && this.isCarrying()) {
            this.spawnAtLocation(this.getHeldItem());
            this.setHeldItem(ItemStack.EMPTY);
        }
        if (!this.level().isClientSide() && this.getOwner() instanceof ServerPlayer owner
                && this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SHOWDEATHMESSAGES)) {
            owner.sendSystemMessage(this.getCombatTracker().getDeathMessage());
        }
        super.die(source);
    }
}
