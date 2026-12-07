package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.PterodactylusConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Pterodactylus antiquus - the first pterosaur ever named (Cuvier, 1809), from the Solnhofen limestone of Bavaria (Late
 * Jurassic, ~150 million years ago): a small, short-tailed pterodactyloid with a wingspan of about a metre, a long, low
 * skull full of small conical teeth, a long neck and, in the adults, a low soft-tissue crest. Dozens of fossils, from
 * tiny "flaplings" to adults, show it could fly within days of hatching. Built on the Dimorphodon (its flight, climbing
 * and clinging, snapping up small prey and fish, the flock, the snatch), as a pet:
 * <ul>
 *   <li><b>Hatch-imprinted</b>: a hatchling bonds with the player who hatches it (a youngster is won over with a fish; a
 *       wild adult only with several).</li>
 *   <li><b>The shoulder pet</b>: sneak + right-click it and it perches on your shoulder - riding along wherever you go;
 *       it hops off to fly when you hold sneak a moment, go into water, sleep, glide - or when something hurts you.</li>
 *   <li><b>Flies alongside</b>: following, it takes to the air and circles over you, landing beside you to rest.</li>
 *   <li><b>The scout</b>: perched or flying, it spots monsters round you, cries a warning and marks them (they glow).</li>
 *   <li><b>Fishing</b>: near water it now and then flies off, snatches a fish from the surface and brings it back to
 *       you.</li>
 *   <li>It defends you: whatever hurts you, or what you attack, it dives at.</li>
 * </ul>
 */
public class Pterodactylus extends Dimorphodon implements OwnableEntity {

    /** Renderer scale: about a metre of wingspan (the Dimorphodon is 0.075). */
    public static final float PTERODAC_MODEL_SCALE = 0.065F;
    public static final String[] VARIANT_NAMES = {"solnhofen", "crested", "gull", "tern", "flapling"};
    /** The hatchlings' mottled coat (variant 4) is also worn by every chick. */
    public static final int FLAPLING = 4;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(Pterodactylus.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(Pterodactylus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LEFT = SynchedEntityData.defineId(Pterodactylus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pterodactylus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pterodactylus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- taming
    @Nullable
    private UUID trustOf;
    private int trust;
    // ---- the perch
    private int sneakTicks;
    private int perchCooldown;
    // ---- defending its owner
    @Nullable
    private LivingEntity defendTarget;
    private int defendTicks;
    // ---- the scout
    private int scoutCooldown = 40;
    private int warnCooldown;
    // ---- fishing
    private int fishingIn = 1200;
    @Nullable
    private Vec3 fishSpot;
    private int fishPhase;                  // 0 none, 1 going, 2 diving, 3 bringing it back
    private int fishTicks;
    private boolean caught;

    public Pterodactylus(EntityType<? extends Pterodactylus> type, Level level) {
        super(type, level);
        this.xpReward = 4;
        // the long head on the long neck, the stub of a tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.2F, 6.2F);
        this.placePart("neck", 2.4F, 5.6F);
        this.placePart("tail_base", -1.0F, 3.6F);
        this.placePart("tail_mid", -1.3F, 3.6F);
        this.placePart("tail_tip", -1.5F, 3.6F);
    }

    public static AttributeSupplier.Builder createPterodactylusAttributes() {
        return Dimorphodon.createDimorphodonAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 2.5D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_SITTING, false);
        builder.define(DATA_LEFT, true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new PetGoal(this));          // a tamed one: its owner's companion (above the wild flight)
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Pterodactylus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isPerched()) return name + " (on its owner's shoulder)";
        if (this.isTame()) return name + (this.isSitting() ? " (sitting)" : " (tamed)");
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(FLAPLING));
    }

    /** The skin it wears: a chick the mottled flapling coat. */
    public int skin() {
        return this.isBaby() ? FLAPLING : Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1);
    }

    @Override
    public float modelScale() {
        return PTERODAC_MODEL_SCALE * (this.isBaby() ? BABY_SCALE * 1.6F : 1.0F);
    }

    /** A far better flier than the Dimorphodon: long, easy flights. */
    @Override
    protected float flightCostScale() {
        return 0.3F;
    }

    // =========================================================================== ownership

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public boolean isTame() {
        return this.getOwnerUUID() != null;
    }

    public boolean isOwner(@Nullable Entity e) {
        return e != null && e.getUUID().equals(this.getOwnerUUID());
    }

    @Nullable
    public Player ownerPlayer() {
        UUID id = this.getOwnerUUID();
        return id == null ? null : this.level().getPlayerByUUID(id);
    }

    public boolean isSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    public void setSitting(boolean sitting) {
        this.entityData.set(DATA_SITTING, sitting);
    }

    /** Riding on its owner's shoulder. */
    public boolean isPerched() {
        return this.getVehicle() instanceof Player;
    }

    public boolean perchedLeft() {
        return this.entityData.get(DATA_LEFT);
    }

    public void tame(Player player) {
        this.entityData.set(DATA_OWNER, Optional.of(player.getUUID()));
        this.setPersistenceRequired();
        this.setTarget(null);
        this.trust = 0;
        this.trustOf = null;
        this.playSound(ModSounds.PTERODAC_CALL.get(), 1.0F, this.getVoicePitch() * 1.1F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.4D, this.getZ(), 5, 0.25D, 0.2D, 0.25D, 0.02D);
        }
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.pterodactylus.tamed", this.getDisplayName()), true);
        // (the advancements' tame_animal trigger: vanilla fires it only for its own TamableAnimal)
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) net.minecraft.advancements.CriteriaTriggers.TAME_ANIMAL.trigger(sp, this);
        ModLog.info("{} is TAMED by {}", ModLog.who(this), player.getName().getString());
    }

    /** Hatched with this player close by: it bonds with them. */
    public void imprintOn(Player player) {
        if (!PterodactylusConfig.taming()) return;
        this.tame(player);
        com.prehistoricreborn.advancement.ModAdvancements.onImprint(player, false);
    }

    /** One of its owner's own (another of their pets, their tamed animals): never a target. */
    private boolean ownersOwn(@Nullable Entity e) {
        if (e == null || this.getOwnerUUID() == null) return false;
        if (this.isOwner(e)) return true;
        if (e instanceof OwnableEntity o && this.getOwnerUUID().equals(o.getOwnerUUID())) return true;
        return e instanceof net.minecraft.world.entity.TamableAnimal t && this.getOwnerUUID().equals(t.getOwnerUUID());
    }

    // =========================================================================== interaction

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean fish = com.prehistoricreborn.entity.Pteranodon.isFish(stack);
        if (!this.isTame()) {
            if (fish && PterodactylusConfig.taming() && this.getTarget() != player) {
                if (!this.level().isClientSide()) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    this.heal(2.0F);
                    this.playSound(VanillaSounds.get(VanillaSounds.EAT), 0.6F, 1.4F);
                    if (!player.getUUID().equals(this.trustOf)) {
                        this.trustOf = player.getUUID();
                        this.trust = 0;
                    }
                    this.trust++;
                    int needed = this.isBaby() ? 1 : 4 + (this.getId() & 3);
                    if (this.trust >= needed) {
                        this.tame(player);
                    } else if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.4D, this.getZ(), 4, 0.2D, 0.15D, 0.2D, 0.01D);
                    }
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide());
            }
            return super.mobInteract(player, hand);
        }
        if (!this.isOwner(player)) return super.mobInteract(player, hand);
        if (fish && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.heal(4.0F);
                this.playSound(VanillaSounds.get(VanillaSounds.EAT), 0.6F, 1.4F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (stack.isEmpty()) {
            if (!this.level().isClientSide()) {
                if (player.isShiftKeyDown() && PterodactylusConfig.shoulderPerch()) {
                    this.perchOn(player);
                } else {
                    this.setSitting(!this.isSitting());
                    player.displayClientMessage(Component.translatable(this.isSitting() ? "message.prehistoricreborn.pterodactylus.sit"
                            : "message.prehistoricreborn.pterodactylus.follow", this.getDisplayName()), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== the shoulder perch

    /** Up onto its owner's shoulder (the left, or the right if the left is taken... by another of them). */
    public void perchOn(Player owner) {
        if (this.isPassenger() || owner.isPassenger() && owner.getVehicle() == this || !owner.getPassengers().isEmpty()) return;
        this.land();
        this.stopCling();
        this.fishPhase = 0;
        this.setSitting(false);
        this.setTarget(null);
        this.getNavigation().stop();
        this.entityData.set(DATA_LEFT, true);
        if (this.startRiding(owner, true)) {
            syncPassengersToSelf(owner);
            this.sneakTicks = 0;
            this.playSound(ModSounds.PTERODAC_AMBIENT.get(), 0.8F, this.getVoicePitch());
            ModLog.info("{} PERCHES on {}'s shoulder", ModLog.who(this), owner.getName().getString());
        }
    }

    /**
     * A player's own client is never told who rides them (vanilla sends a player's passenger changes only to the OTHER
     * players tracking them - it doesn't let anything ride a player): tell the owner's client, or on its screen the bird
     * would hang in the air where it perched (the server sends no positions for a passenger) and never sit on its shoulder.
     */
    private static void syncPassengersToSelf(@Nullable Entity vehicle) {
        if (vehicle instanceof net.minecraft.server.level.ServerPlayer sp && sp.connection != null) {
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(sp));
        }
    }

    /** Off the shoulder by any way (hopOff, its owner logging out / dying / changing dimension): the owner's client hears of it too. */
    @Override
    public void removeVehicle() {
        Entity old = this.getVehicle();
        super.removeVehicle();
        if (old != null && this.getVehicle() != old && !this.level().isClientSide()) syncPassengersToSelf(old);
    }

    /** Off the shoulder and into the air. */
    public void hopOff(String why) {
        if (!this.isPassenger()) return;
        Entity v = this.getVehicle();
        this.stopRiding();
        this.perchCooldown = 60;
        if (v != null) {
            float yaw = v.getYRot() * Mth.DEG_TO_RAD;
            double side = this.perchedLeft() ? 1.0D : -1.0D;
            this.setPos(v.getX() + Mth.cos(yaw) * 0.6D * side, v.getY() + v.getBbHeight() * 0.8D, v.getZ() + Mth.sin(yaw) * 0.6D * side);
        }
        if (!this.isBaby()) this.takeOff();
        ModLog.info("{} hops off its owner's shoulder ({})", ModLog.who(this), why);
    }

    @Override
    public void takeOff() {
        if (this.isPassenger()) return;                                // (not off its owner's shoulder: hopOff does that)
        super.takeOff();
    }

    /** On the shoulder: placed beside its owner's head, facing the way they face. */
    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getVehicle() instanceof Player p) {
            float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
            double side = this.perchedLeft() ? 1.0D : -1.0D;
            double up = p.getBbHeight() - (p.isCrouching() ? 0.62D : 0.5D);
            this.setPos(p.getX() + Mth.cos(yaw) * 0.36D * side, p.getY() + up, p.getZ() + Mth.sin(yaw) * 0.36D * side);
            this.setYRot(p.yBodyRot);
            this.yBodyRot = p.yBodyRot;
            this.setDeltaMovement(Vec3.ZERO);
            this.resetFallDistance();
        }
    }

    private void tickPerch() {
        if (this.perchCooldown > 0) this.perchCooldown--;
        if (!(this.getVehicle() instanceof Player p)) return;
        if (!this.isOwner(p) || !PterodactylusConfig.shoulderPerch()) {
            this.hopOff("not its owner");
            return;
        }
        if (p.isShiftKeyDown()) {
            if (++this.sneakTicks > 40) {
                this.hopOff("its owner crouched");
                return;
            }
        } else {
            this.sneakTicks = 0;
        }
        if (p.isInWater() || p.isSleeping() || p.isFallFlying() || p.isDeadOrDying() || p.isSpectator()) {
            this.hopOff(p.isInWater() ? "water" : p.isSleeping() ? "its owner sleeps" : "its owner is gliding");
            return;
        }
        LivingEntity attacker = p.getLastHurtByMob();
        if (attacker != null && p.tickCount - p.getLastHurtByMobTimestamp() < 10 && !this.ownersOwn(attacker) && attacker.isAlive()) {
            this.hopOff("defending its owner");
            this.defend(attacker);
        }
        if (this.isFlying()) this.land();
        this.getNavigation().stop();
    }

    // =========================================================================== defending its owner

    private void defend(LivingEntity e) {
        if (this.isBaby() || this.ownersOwn(e) || e instanceof Player pl && (pl.isCreative() || pl.isSpectator())) return;
        this.defendTarget = e;
        this.defendTicks = 300;
        this.setTarget(e);
        this.playSound(ModSounds.PTERODAC_THREAT.get(), 1.4F, this.getVoicePitch());
    }

    private void tickDefend(Player owner) {
        if (this.defendTicks > 0 && --this.defendTicks == 0 || this.defendTarget != null && !this.defendTarget.isAlive()) {
            if (this.getTarget() == this.defendTarget) this.setTarget(null);
            this.defendTarget = null;
        }
        if (this.isPerched() || this.isBaby() || this.tickCount % 10 != 0 || this.distanceToSqr(owner) > 32.0D * 32.0D) return;
        LivingEntity a = owner.getLastHurtByMob();
        if (a != null && owner.tickCount - owner.getLastHurtByMobTimestamp() < 100 && a != this.defendTarget && a.isAlive() && !this.ownersOwn(a)) {
            this.defend(a);
            return;
        }
        LivingEntity v = owner.getLastHurtMob();
        if (v != null && owner.tickCount - owner.getLastHurtMobTimestamp() < 100 && v != this.defendTarget && v.isAlive() && !this.ownersOwn(v)) {
            this.defend(v);
        }
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isTame()) {
            if (this.ownersOwn(e) || this.isPerched() || this.isSitting()) return false;
            return e == this.defendTarget && e.isAlive();
        }
        return super.isHuntable(e);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && this.ownersOwn(target)) return;          // never its owner or their animals
        super.setTarget(target);
    }

    @Override
    public boolean snatchEnabled() {
        return !this.isTame() && super.snatchEnabled();
    }

    // =========================================================================== the scout

    private void tickScout(Player owner) {
        if (!PterodactylusConfig.scout() || this.isBaby() || this.isSleeping() || --this.scoutCooldown > 0) return;
        this.scoutCooldown = 40;
        if (this.warnCooldown > 0) this.warnCooldown -= 40;
        if (this.distanceToSqr(owner) > 32.0D * 32.0D) return;
        double r = PterodactylusConfig.scoutRange();
        List<Mob> seen = new ArrayList<>();
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(r, 12.0D, r),
                m -> m.isAlive() && m instanceof Enemy && !m.hasEffect(MobEffects.GLOWING) && !this.ownersOwn(m))) {
            if (!this.hasLineOfSight(m) && !owner.hasLineOfSight(m)) continue;
            seen.add(m);
        }
        if (seen.isEmpty()) return;
        seen.sort((a, b) -> Double.compare(a.distanceToSqr(owner), b.distanceToSqr(owner)));
        for (int i = 0; i < Math.min(4, seen.size()); i++) {
            seen.get(i).addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false), this);
        }
        Mob first = seen.get(0);
        this.getLookControl().setLookAt(first, 30.0F, 30.0F);
        if (this.warnCooldown <= 0) {
            this.warnCooldown = 200;
            this.playSound(ModSounds.PTERODAC_ALERT.get(), 1.6F, this.getVoicePitch());
            owner.displayClientMessage(Component.translatable("message.prehistoricreborn.pterodactylus.spots", this.getDisplayName(),
                    first.getDisplayName(), Mth.floor(first.distanceTo(owner)), seen.size()), true);
            ModLog.info("{} SPOTS {} monster(s) round {} - warns", ModLog.who(this), seen.size(), owner.getName().getString());
        }
    }

    // =========================================================================== fishing

    @Nullable
    private Vec3 findWater(Player owner) {
        BlockPos c = owner.blockPosition();
        for (int tries = 0; tries < 24; tries++) {
            int x = c.getX() + this.random.nextInt(25) - 12;
            int z = c.getZ() + this.random.nextInt(25) - 12;
            int y = this.level().getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            BlockPos p = new BlockPos(x, y, z);
            if (this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getBlockState(p.above()).isAir()
                    && this.level().getFluidState(p.below()).is(FluidTags.WATER)) {
                return Vec3.atBottomCenterOf(p).add(0.0D, 0.9D, 0.0D);
            }
        }
        return null;
    }

    public boolean isFishingTrip() {
        return this.fishPhase > 0;
    }

    /** One step of a fishing trip (the pet goal runs it). Returns false when the trip is over. */
    boolean tickFishing(Player owner) {
        if (++this.fishTicks > 600 || owner.distanceToSqr(this) > 48.0D * 48.0D) {
            this.fishPhase = 0;
            return false;
        }
        if (!this.isFlying()) this.takeOff();
        Vec3 spot = this.fishSpot;
        if (spot == null) {
            this.fishPhase = 0;
            return false;
        }
        switch (this.fishPhase) {
            case 1 -> {                                                 // out over the water, a few blocks up
                Vec3 over = spot.add(0.0D, 4.0D, 0.0D);
                this.setFlyTarget(over, 0.5D);
                if (this.position().distanceToSqr(over) < 2.5D * 2.5D) {
                    this.fishPhase = 2;
                    this.setDiving(true);
                }
            }
            case 2 -> {                                                 // the dive: down to the surface
                this.setFlyTarget(spot, 0.6D);
                if (this.getY() <= spot.y + 0.3D || this.isInWater()) {
                    this.setDiving(false);
                    this.caught = this.random.nextFloat() < 0.7F;
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SPLASH, this.getX(), spot.y, this.getZ(), 20, 0.3D, 0.1D, 0.3D, 0.2D);
                    }
                    this.playSound(VanillaSounds.get("entity.generic.splash"), 0.5F, 1.6F);
                    this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.5D, 0.0D));
                    ModLog.info("{} snatches at the water - {}", ModLog.who(this), this.caught ? "a fish!" : "missed");
                    this.fishPhase = this.caught ? 3 : 0;
                    if (!this.caught) {
                        this.fishingIn = 200;
                        return false;
                    }
                }
            }
            case 3 -> {                                                 // back to its owner with the fish
                Vec3 to = owner.position().add(0.0D, owner.getBbHeight() + 0.8D, 0.0D);
                this.setFlyTarget(to, 0.55D);
                if (this.position().distanceToSqr(to) < 2.2D * 2.2D) {
                    ItemStack fish = new ItemStack(this.random.nextInt(4) == 0 ? Items.SALMON : Items.COD);
                    this.spawnAtLocation(fish, 0.0F);
                    this.playSound(ModSounds.PTERODAC_CALL.get(), 1.0F, this.getVoicePitch() * 1.1F);
                    owner.displayClientMessage(Component.translatable("message.prehistoricreborn.pterodactylus.fish", this.getDisplayName(),
                            fish.getHoverName()), true);
                    ModLog.info("{} brings {} a fish", ModLog.who(this), owner.getName().getString());
                    this.fishPhase = 0;
                    return false;
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    boolean wantsToGoFishing(Player owner) {
        if (!PterodactylusConfig.fetchesFish() || this.isBaby() || this.isSitting() || this.isPerched() || this.getTarget() != null) return false;
        if (--this.fishingIn > 0) return false;
        this.fishingIn = PterodactylusConfig.fishingInterval() * 20 / 2 + this.random.nextInt(PterodactylusConfig.fishingInterval() * 20);
        if (this.getFlightStamina() < 0.4F) return false;
        Vec3 w = this.findWater(owner);
        if (w == null) return false;
        this.fishSpot = w;
        this.fishPhase = 1;
        this.fishTicks = 0;
        ModLog.info("{} goes FISHING", ModLog.who(this));
        return true;
    }

    // =========================================================================== the companion goal

    /** A tamed one's own flight and walk: on the shoulder, sitting, following its owner (flying alongside), fishing. */
    static final class PetGoal extends Goal {
        private final Pterodactylus bird;

        PetGoal(Pterodactylus bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.bird.isTame() && this.bird.ownerPlayer() != null && (this.bird.getTarget() == null || this.bird.isPerched());
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.bird.fishPhase = 0;
        }

        @Override
        public void tick() {
            Pterodactylus b = this.bird;
            Player owner = b.ownerPlayer();
            if (owner == null) return;
            if (b.isPerched()) return;
            if (b.isSitting()) {
                if (b.isFlying()) b.setFlyTarget(new Vec3(b.getX(), b.groundBelow(b.getX(), b.getZ()) + 0.2D, b.getZ()), 0.3D);
                if (b.isFlying() && b.getY() - b.groundBelow(b.getX(), b.getZ()) < 0.6D) b.land();
                b.getNavigation().stop();
                return;
            }
            if (b.isFishingTrip()) {
                if (b.tickFishing(owner)) return;
            } else if (b.wantsToGoFishing(owner)) {
                return;
            }
            double d = b.distanceTo(owner);
            if (d > 40.0D && !owner.isFallFlying() && owner.onGround()) {   // left far behind: it catches up
                b.land();
                b.moveTo(owner.getX(), owner.getY() + 0.5D, owner.getZ(), b.getYRot(), 0.0F);
                b.getNavigation().stop();
                return;
            }
            if (b.isBaby()) {                                           // a chick walks after its owner
                if (d > 3.0D) b.getNavigation().moveTo(owner, 1.2D);
                else b.getNavigation().stop();
                return;
            }
            if (b.isFlying()) {
                // circling over its owner's head; tired, or its owner standing still close by, it lands beside them
                double a = (b.tickCount + b.getId() * 13) * 0.06D;
                double radius = d > 10.0D ? 0.0D : 3.0D;
                Vec3 c = owner.position().add(Math.cos(a) * radius, 3.0D + Math.sin(a * 0.7D), Math.sin(a) * radius);
                b.setFlyTarget(c, d > 10.0D ? 0.65D : 0.4D);
                boolean rest = b.getFlightStamina() < 0.25F || owner.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D && b.random.nextInt(300) == 0;
                if (rest && d < 6.0D) {
                    b.setFlyTarget(owner.position().add(1.5D, 0.0D, 1.5D), 0.35D);
                    if (b.getY() - b.groundBelow(b.getX(), b.getZ()) < 1.0D) b.land();
                }
                b.getLookControl().setLookAt(owner, 30.0F, 30.0F);
                return;
            }
            if (d > 7.0D && b.getFlightStamina() > 0.35F) {
                b.takeOff();
            } else if (d > 3.0D) {
                b.getNavigation().moveTo(owner, 1.1D);
            } else {
                b.getNavigation().stop();
                b.getLookControl().setLookAt(owner, 30.0F, 30.0F);
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickPerch();
        Player owner = this.ownerPlayer();
        if (owner != null && this.isTame()) {
            this.tickDefend(owner);
            this.tickScout(owner);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isPerched() && source.getEntity() != null && this.isOwner(source.getEntity())) return false;   // (a swing past its own head)
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isPerched()) this.hopOff("hurt");
        return r;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return PterodactylusConfig.attackPlayers();
    }

    @Override
    protected boolean naturalBreeding() {
        return PterodactylusConfig.naturalBreeding() && !this.isPerched();
    }

    @Override
    protected double maxHealthConfig() {
        return PterodactylusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return PterodactylusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return PterodactylusConfig.armor();
    }

    // =========================================================================== breeding (its own kind)

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Pterodactylus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PTERODACTYLUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT,
                Mth.clamp(colours, 0, FLAPLING - 1));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Pterodactylus baby = ModEntities.PTERODACTYLUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(Mth.clamp(otherParent instanceof Pterodactylus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId(),
                    0, FLAPLING - 1));
            baby.setClan(this.getClan());
            if (this.getOwnerUUID() != null) baby.entityData.set(DATA_OWNER, Optional.of(this.getOwnerUUID()));   // a tamed pair's chick is theirs
        }
        return baby;
    }

    public static boolean checkPterodactylusSpawnRules(EntityType<Pterodactylus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random)
                && level.getEntitiesOfClass(Pterodactylus.class, new AABB(pos).inflate(64.0D)).size() < 10;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.getOwnerUUID() != null) tag.putUUID("Owner", this.getOwnerUUID());
        tag.putBoolean("Sitting", this.isSitting());
        tag.putInt("FishingIn", this.fishingIn);
        if (this.trustOf != null) {
            tag.putUUID("TrustOf", this.trustOf);
            tag.putInt("Trust", this.trust);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        this.setSitting(tag.getBoolean("Sitting"));
        if (tag.contains("FishingIn")) this.fishingIn = tag.getInt("FishingIn");
        this.trustOf = tag.hasUUID("TrustOf") ? tag.getUUID("TrustOf") : null;
        this.trust = tag.getInt("Trust");
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.PTERODAC_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.PTERODAC_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.PTERODAC_THREAT.get();
            case STOMP, STAGGER -> null;
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PTERODAC_CHICK.get() : ModSounds.PTERODAC_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent s = super.getAmbientSound();
        if (s == null) return null;
        return this.isBaby() ? ModSounds.PTERODAC_CHICK.get() : ModSounds.PTERODAC_AMBIENT.get();
    }

    /** Quieter on your shoulder. */
    @Override
    public float chattiness() {
        return this.isPerched() ? 0.6F : 1.0F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PTERODAC_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PTERODAC_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.1F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isTame()) {
            Player o = this.ownerPlayer();
            data.putString("PterodacOwner", o != null ? o.getName().getString() : "?");
        }
        if (this.isPerched()) data.putBoolean("PterodacPerched", true);
        if (this.isSitting()) data.putBoolean("PterodacSitting", true);
        if (this.isFishingTrip()) data.putBoolean("PterodacFishing", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        lines.add(Component.translatable("jade.prehistoricreborn.pterodactylus.colours",
                Component.translatable("variant.prehistoricreborn.pterodactylus." + VARIANT_NAMES[this.skin()])).withStyle(ChatFormatting.GRAY));
        if (data.contains("PterodacOwner")) lines.add(Component.translatable("jade.prehistoricreborn.pterodactylus.owner", data.getString("PterodacOwner")).withStyle(ChatFormatting.GREEN));
        if (data.getBoolean("PterodacPerched")) lines.add(Component.translatable("jade.prehistoricreborn.pterodactylus.perched").withStyle(ChatFormatting.AQUA));
        else if (data.getBoolean("PterodacSitting")) lines.add(Component.translatable("jade.prehistoricreborn.pterodactylus.sitting").withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("PterodacFishing")) lines.add(Component.translatable("jade.prehistoricreborn.pterodactylus.fishing").withStyle(ChatFormatting.BLUE));
    }
}
