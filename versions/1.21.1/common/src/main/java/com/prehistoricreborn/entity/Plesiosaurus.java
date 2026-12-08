package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.PlesiosaurusConfig;
import com.prehistoricreborn.entity.ecology.FoodChain;
import com.prehistoricreborn.entity.mount.SeaMountAnimal;
import com.prehistoricreborn.entity.mount.SeaTaming;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Plesiosaurus dolichodeirus - the first plesiosaur ever described (1821; Mary Anning's complete skeleton from Lyme
 * Regis, 1823), Early Jurassic England: "a snake threaded through a turtle" - a small head on a long neck, a broad flat
 * body, four big flippers. ~3.5 m (here ~4.8 blocks). On the swimmer framework (MarineAnimal) as a GENTLE SEA MOUNT
 * ({@link SeaMountAnimal}, SeaTaming): tame it with fish by hand, saddle it, ride it through the sea. Its own:
 * <ul>
 *   <li><b>Gentle and agile</b>: slower than the Ichthyosaurus, but it turns on the spot (four flippers); it never goes
 *       for people; ridden, it carries you up to breathe as soon as you run short of breath.</li>
 *   <li><b>The neck strike</b>: the long neck darts at fish - a long reach, small fish and squid swallowed whole; ridden,
 *       it catches the fish swimming past its head and passes them back to its rider.</li>
 *   <li><b>Stomach stones</b> (gastroliths are found in plesiosaur bellies - ballast): feed it gravel and for three
 *       minutes it dives deeper and holds its depth; ridden, it sinks unless you swim up.</li>
 *   <li><b>The Loch Ness pose</b>: at the surface at dusk and at night it raises its long neck high out of the water and
 *       looks about - the 1934 "surgeon's photo" of Nessie was a plesiosaur's neck.</li>
 *   <li>Live young (the Polycotylus mother with her unborn young, 2011): a pair gives birth in the water; lab eggs
 *       hatch in the water and the hatchling imprints on whoever hatches it. It flees the Liopleurodon and the other big
 *       sea hunters. Four colour schemes: Lyme Regis, Nessie (the legend), Blue Lias and Dappled.</li>
 * </ul>
 */
public class Plesiosaurus extends SeaMountAnimal {

    /** Renderer scale (one block = ~26 model units): ~4.8 blocks from snout to tail fin. */
    public static final float PLESIO_MODEL_SCALE = 0.62F;
    /** A newborn's size (of an adult's): ~1.3 blocks. */
    public static final float PLESIO_BABY_SCALE = 0.28F;
    public static final String[] VARIANT_NAMES = {"lyme_regis", "nessie", "blue_lias", "dappled"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_PERISCOPE = SynchedEntityData.defineId(Plesiosaurus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_BALLAST = SynchedEntityData.defineId(Plesiosaurus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/plesiosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/plesiosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Client: the Loch Ness pose (0..1). */
    public float periscopeAnim, periscopeAnimO;
    private int ballastTicks;
    private int fishCooldown;

    public Plesiosaurus(EntityType<? extends Plesiosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        // the small head far out on the long neck, the short tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.5F, 0.0F);
        this.placePart("neck", 3.0F, 0.0F);
        this.placePart("tail_base", -2.25F, 0.0F);
        this.placePart("tail_mid", -3.0F, 0.1F);
        this.placePart("tail_tip", -3.75F, 0.15F);
    }

    public static AttributeSupplier.Builder createPlesiosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected SeaTaming.Settings seaSettings() {
        double cruise = PlesiosaurusConfig.rideSpeed();
        return new SeaTaming.Settings(this::isFood, PlesiosaurusConfig::taming, PlesiosaurusConfig::riding, 4, 7, 0.45F, 1.76F,
                new SeaTaming.RideProfile(cruise, cruise * 1.5D, 0.35D, 0.0D, 220.0D, 15.0F, false, PlesiosaurusConfig.surfaceAssist()));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Plesiosaurus";
    }

    @Override
    public String variantName() {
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
        return PLESIO_MODEL_SCALE * (this.isBaby() ? PLESIO_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? PLESIO_BABY_SCALE : 1.0F;
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    // =========================================================================== the swimmer's settings

    @Override
    public int airSeconds() {
        return 150;
    }

    @Override
    public int strandTolerance() {
        return PlesiosaurusConfig.stranding() ? 900 : Integer.MAX_VALUE;
    }

    @Override
    public double swimSpeedFactor() {
        return 0.11D;
    }

    /** Four flippers: it turns tightly, even on the spot. */
    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 22.0F : 14.0F;
    }

    @Override
    public float mouthAhead() {
        return 0.6F;
    }

    /** The neck strike: a long reach. */
    @Override
    public float biteReach() {
        return PlesiosaurusConfig.neckFishing() ? 3.2F : 2.0F;
    }

    /** A long neck: it looks about without turning its body. */
    @Override
    public int getMaxHeadYRot() {
        return 70;
    }

    /** Plesiosaurs bore live young (the Polycotylus mother, 2011): born in the water. */
    @Override
    public boolean givesLiveBirth() {
        return true;
    }

    @Override
    public double riddenBallast() {
        return this.hasBallast() ? 0.025D : 0.0D;
    }

    // =========================================================================== temperament & prey

    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Gentle: never hunts people. */
    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** Fish and squid (it was a fish-eater: the needle teeth). */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || this.isSameSpecies(e) || !e.isInWater()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        return e.getType().is(FoodChain.FISH_PREY);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || stack.is(Items.INK_SAC);
    }

    /** Small fish and squid are swallowed whole. */
    @Override
    protected void marineBite(LivingEntity target) {
        if (!(target instanceof Player) && target.getType().is(FoodChain.FISH_PREY)) {
            target.hurt(this.damageSources().mobAttack(this), target.getMaxHealth() * 10.0F);
            this.setLastHurtMob(target);
            if (!target.isAlive()) {
                this.onSwallowed(target);
                return;
            }
        }
        super.marineBite(target);
    }

    // =========================================================================== stomach stones

    public boolean hasBallast() {
        return this.entityData.get(DATA_BALLAST);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(5, new PeriscopeGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.GRAVEL) && PlesiosaurusConfig.gastroliths() && !this.isBaby()
                && (this.seaTaming().isOwnedBy(player) || !this.isTame())) {
            if (!this.level().isClientSide()) {
                stack.consume(1, player);
                this.ballastTicks = 3600;
                this.entityData.set(DATA_BALLAST, true);
                this.playAction(IndominusAction.SWALLOW);
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.plesiosaurus.ballast", this.getDisplayName()), true);
                ModLog.info("{} swallows stones (ballast)", ModLog.who(this));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    /** Ballast: it roams deeper (just above the floor). */
    @Nullable
    @Override
    public Vec3 findSwimTarget(int radius, @Nullable Vec3 awayFrom) {
        Vec3 p = super.findSwimTarget(radius, awayFrom);
        if (p == null || !this.hasBallast() || this.needsAir()) return p;
        int depth = this.waterDepthAt(p.x, p.z, p.y);
        double top = this.surfaceY(p.x, p.z, p.y);
        return new Vec3(p.x, Math.max(top - depth + 0.4D, p.y - 3.0D), p.z);
    }

    // =========================================================================== the Loch Ness pose

    public boolean isPeriscoping() {
        return this.entityData.get(DATA_PERISCOPE);
    }

    /**
     * The Loch Ness pose: at dusk and at night, idle in water deep enough, it comes up to the surface and holds there with
     * its neck raised high out of the water, looking slowly about (the poser), for 10-20 s; then it sinks back.
     */
    static final class PeriscopeGoal extends Goal {
        private final Plesiosaurus p;
        private int ticks, duration, cooldown = 400;

        PeriscopeGoal(Plesiosaurus p) {
            this.p = p;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        private boolean ok() {
            Plesiosaurus a = this.p;
            return PlesiosaurusConfig.lochNess() && !a.isBaby() && a.isInWater() && a.getTarget() == null && !a.isVehicle()
                    && a.getHeldPrey() == null && !a.seaTaming().isSitting() && a.getBehaviourState() == IndominusState.IDLE;
        }

        @Override
        public boolean canUse() {
            if (--this.cooldown > 0 || !this.ok()) return false;
            this.cooldown = 600 + this.p.getRandom().nextInt(900);
            long time = this.p.level().getDayTime() % 24000L;
            return time > 12000L && time < 23500L && this.p.waterDepthAt(this.p.getX(), this.p.getZ(), this.p.getY()) >= 3;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ok() && this.ticks < this.duration;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.duration = 200 + this.p.getRandom().nextInt(200);
            this.p.getNavigation().stop();
            ModLog.debug("{} raises its neck out of the water (the Loch Ness pose)", ModLog.who(this.p));
        }

        @Override
        public void stop() {
            this.p.entityData.set(DATA_PERISCOPE, false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            Plesiosaurus a = this.p;
            double top = a.surfaceY(a.getX(), a.getZ(), a.getY()) - a.getBbHeight() * 0.5D;
            a.getMoveControl().setWantedPosition(a.getX(), top, a.getZ(), IndominusRex.SPEED_WALK);
            boolean up = a.getY() > top - 0.6D;
            if (up != a.isPeriscoping()) a.entityData.set(DATA_PERISCOPE, up);
            if (up && this.ticks % 60 == 0) a.playAction(IndominusAction.LOOK_AROUND);
            if (up && this.ticks % 600 == 300 && a.getRandom().nextInt(3) == 0) a.playSound(ModSounds.PLESIO_CALL.get(), 1.6F, a.getVoicePitch());
        }
    }

    /** In the Loch Ness pose it stays up at the surface (its back and neck out). */
    @Override
    public double maxFeetY() {
        return this.isPeriscoping() ? this.surfaceY(this.getX(), this.getZ(), this.getY()) - this.getBbHeight() * 0.5D : super.maxFeetY();
    }

    // =========================================================================== the ridden neck strike

    /** Ridden: the fish that swim past its head are caught and passed back to the rider (raw, as caught). */
    private void tickRiddenFishing() {
        if (!PlesiosaurusConfig.neckFishing() || --this.fishCooldown > 0) return;
        this.fishCooldown = 20;
        Player rider = this.seaTaming().controller();
        if (rider == null || !this.isInWater()) return;
        Vec3 mouth = this.mouthPoint();
        List<AbstractFish> fish = this.level().getEntitiesOfClass(AbstractFish.class,
                new net.minecraft.world.phys.AABB(mouth, mouth).inflate(3.5D), f -> f.isAlive() && !f.isPersistenceRequired());
        if (fish.isEmpty()) return;
        AbstractFish f = fish.get(0);
        ItemStack catchStack = new ItemStack(f instanceof Salmon ? Items.SALMON : f instanceof TropicalFish ? Items.TROPICAL_FISH : Items.COD);
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.BUBBLE, f.getX(), f.getY(), f.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.1D);
        f.discard();
        this.playAction(IndominusAction.BITE);
        this.fishCooldown = 60;
        if (!rider.getInventory().add(catchStack)) {
            ItemEntity drop = new ItemEntity(this.level(), rider.getX(), rider.getY(), rider.getZ(), catchStack);
            this.level().addFreshEntity(drop);
        }
        ModLog.info("{} snaps a fish for its rider {}", ModLog.who(this), rider.getName().getString());
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PERISCOPE, false);
        builder.define(DATA_BALLAST, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.periscopeAnimO = this.periscopeAnim;
            this.periscopeAnim = Mth.approach(this.periscopeAnim, this.isPeriscoping() ? 1.0F : 0.0F, 0.04F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickRiddenFishing();
        if (this.ballastTicks > 0 && --this.ballastTicks == 0) this.entityData.set(DATA_BALLAST, false);
    }

    // =========================================================================== young

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Plesiosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PLESIOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Plesiosaurus baby = ModEntities.PLESIOSAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Plesiosaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
            // the young of tamed parents belong to their owner
            if (this.isTame() && this.seaTaming().owner() != null) baby.seaTaming().tame(this.seaTaming().owner());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Plesiosaurus;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return PlesiosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return PlesiosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return PlesiosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return PlesiosaurusConfig.armor();
    }

    public static boolean checkPlesiosaurusSpawnRules(EntityType<Plesiosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(FluidTags.WATER) && random.nextInt(3) == 0;
    }

    // =========================================================================== sounds (derived from the Livyatan, Mosasaurus and Kairuku)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.PLESIO_CALL.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP, SHAKE, HISS, SNARL, STARTLE -> ModSounds.PLESIO_ATTACK.get();
            case CHIRP, LOOK_AROUND -> this.isBaby() ? ModSounds.PLESIO_CHIRP.get() : ModSounds.PLESIO_AMBIENT.get();
            case RUMBLE, NUZZLE, YAWN -> ModSounds.PLESIO_BREATH.get();
            case STOMP, STAGGER, SCRATCH, GROOM, STRETCH_LEGS, EGG_NUDGE, LAP, CLAW_SWIPE -> null;
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.PLESIO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null || this.isStranded()) return null;
        return this.isBaby() ? ModSounds.PLESIO_CHIRP.get() : this.isPeriscoping() ? ModSounds.PLESIO_CALL.get() : ModSounds.PLESIO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.PLESIO_CHIRP.get() : ModSounds.PLESIO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PLESIO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.3F;
    }

    @Override
    public void onBlow() {
        this.playSound(ModSounds.PLESIO_BREATH.get(), this.isBaby() ? 0.5F : 1.2F, this.isBaby() ? 1.5F : 1.0F);
    }

    // =========================================================================== saving & Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Ballast", this.ballastTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ballastTicks = tag.getInt("Ballast");
        this.entityData.set(DATA_BALLAST, this.ballastTicks > 0);
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        super.jadeServerData(data);
        if (this.isPeriscoping()) data.putBoolean("PlesioNessie", true);
        if (this.hasBallast()) data.putBoolean("PlesioBallast", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.plesiosaurus.colours",
                Component.translatable("variant.prehistoricreborn.plesiosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        super.jadeLines(data, lines);
        if (data.getBoolean("PlesioNessie")) lines.add(Component.translatable("jade.prehistoricreborn.plesiosaurus.nessie").withStyle(ChatFormatting.DARK_AQUA));
        if (data.getBoolean("PlesioBallast")) lines.add(Component.translatable("jade.prehistoricreborn.plesiosaurus.ballast").withStyle(ChatFormatting.GRAY));
    }
}
