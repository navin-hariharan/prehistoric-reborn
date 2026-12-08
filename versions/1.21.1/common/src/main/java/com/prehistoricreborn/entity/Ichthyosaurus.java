package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.IchthyosaurusConfig;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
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
 * Ichthyosaurus communis - the "fish lizard" of the Early Jurassic seas of England (the Blue Lias of Lyme Regis; the
 * Annings' first skeleton, 1811): the dolphin's double 150 million years earlier - a deep, fusiform body, a fleshy dorsal
 * fin, a crescent tail fin, a long toothed rostrum and HUGE eyes. ~2-3.3 m (here ~4.3 blocks). On the swimmer framework
 * (MarineAnimal) as the FAST SEA MOUNT ({@link SeaMountAnimal}, SeaTaming): tame it with fish by hand, saddle it, ride.
 * Its own:
 * <ul>
 *   <li><b>The fastest mount in the water</b>: quick, but it turns in wider arcs than the Plesiosaurus.</li>
 *   <li><b>Porpoising</b>: swimming fast near the surface it leaps clear of the water like a dolphin; ridden, the jump
 *       key at the surface is a LEAP (out of the water and back in, ahead).</li>
 *   <li><b>Bow-riding</b>: like dolphins, it swims alongside a moving boat and leaps beside it.</li>
 *   <li><b>The huge eyes</b> (up to 26 cm across in Temnodontosaurus; the sclerotic ring): it hunted deep and in the
 *       dark - it holds its breath for four minutes, hunts squid deep down, and its rider sees in the dark under water.</li>
 *   <li><b>Live birth, tail first</b> (the famous Holzmaden fossils of mothers giving birth): a pair has its young in the
 *       water; lab eggs hatch in the water and the hatchling imprints on whoever hatches it.</li>
 *   <li>It flees the Liopleurodon and the other big sea hunters. Five colour schemes: Jet (the fossil melanin: dark),
 *       Dolphin, Spotted, Blue Lias and Sunset.</li>
 * </ul>
 */
public class Ichthyosaurus extends SeaMountAnimal {

    /** Renderer scale (one block = ~26 model units): ~4.3 blocks from the rostrum to the tail fin. */
    public static final float ICHTHY_MODEL_SCALE = 0.62F;
    /** A newborn's size (of an adult's): ~1.2 blocks. */
    public static final float ICHTHY_BABY_SCALE = 0.28F;
    public static final String[] VARIANT_NAMES = {"jet", "dolphin", "spotted", "blue_lias", "sunset"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_BOW_RIDING = SynchedEntityData.defineId(Ichthyosaurus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ichthyosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ichthyosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private int leapCooldown = 100;

    public Ichthyosaurus(EntityType<? extends Ichthyosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        this.placePart("head", 3.0F, 0.0F);
        this.placePart("neck", 1.8F, 0.0F);
        this.placePart("tail_base", -1.8F, 0.0F);
        this.placePart("tail_mid", -2.4F, 0.05F);
        this.placePart("tail_tip", -3.1F, 0.05F);
    }

    public static AttributeSupplier.Builder createIchthyosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 1.0D);
    }

    @Override
    protected SeaTaming.Settings seaSettings() {
        double cruise = IchthyosaurusConfig.rideSpeed();
        return new SeaTaming.Settings(this::isFood, IchthyosaurusConfig::taming, IchthyosaurusConfig::riding, 3, 5, 0.67F, 1.82F,
                new SeaTaming.RideProfile(cruise, cruise * 1.6D, 0.5D, IchthyosaurusConfig.porpoising() ? 0.85D : 0.0D, 160.0D, 9.0F,
                        IchthyosaurusConfig.nightVision(), false));
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new BowRideGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Ichthyosaurus";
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
        return ICHTHY_MODEL_SCALE * (this.isBaby() ? ICHTHY_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? ICHTHY_BABY_SCALE : 1.0F;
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
        return IchthyosaurusConfig.deepDiver() ? 240 : 120;
    }

    @Override
    public int strandTolerance() {
        return IchthyosaurusConfig.stranding() ? 600 : Integer.MAX_VALUE;
    }

    @Override
    public double swimSpeedFactor() {
        return 0.15D;                            // the fastest swimmer of them: a tuna's tail
    }

    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 20.0F : 10.0F;
    }

    @Override
    public float mouthAhead() {
        return 0.9F;
    }

    @Override
    public float biteReach() {
        return 1.6F;
    }

    @Override
    public boolean canBreach() {
        return IchthyosaurusConfig.porpoising() && !this.isBaby();
    }

    @Override
    public double breachHeight() {
        return 2.5D;
    }

    @Override
    public boolean givesLiveBirth() {
        return true;
    }

    // =========================================================================== temperament & prey

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** Fish and squid - squid most of all (the hooklets of belemnites fill its fossil stomachs). */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || this.isSameSpecies(e) || !e.isInWater()) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        return e.getType().is(FoodChain.FISH_PREY) || e instanceof Squid;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || stack.is(Items.INK_SAC) || stack.is(Items.GLOW_INK_SAC);
    }

    @Override
    protected void marineBite(LivingEntity target) {
        if (!(target instanceof Player) && (target.getType().is(FoodChain.FISH_PREY) || target instanceof Squid)) {
            target.hurt(this.damageSources().mobAttack(this), target.getMaxHealth() * 10.0F);
            this.setLastHurtMob(target);
            if (!target.isAlive()) {
                this.onSwallowed(target);
                return;
            }
        }
        super.marineBite(target);
    }

    /** A deep diver: it roams deep (its huge eyes), unless it needs air. */
    @Nullable
    @Override
    public Vec3 findSwimTarget(int radius, @Nullable Vec3 awayFrom) {
        Vec3 p = super.findSwimTarget(radius, awayFrom);
        if (p == null || !IchthyosaurusConfig.deepDiver() || this.isBaby() || this.needsAir() || this.random.nextInt(3) != 0) return p;
        int depth = this.waterDepthAt(p.x, p.z, p.y);
        double top = this.surfaceY(p.x, p.z, p.y);
        return new Vec3(p.x, Math.max(top - depth + 0.6D, p.y - 6.0D), p.z);
    }

    // =========================================================================== porpoising

    /** Swimming fast just under the surface: now and then it leaps clear of the water, like a dolphin. */
    private void tickPorpoise() {
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
            return;
        }
        if (!this.canBreach() || this.isVehicle() || this.isBreaching() || !this.isInWater() || this.getTarget() != null) return;
        Vec3 v = this.getDeltaMovement();
        double surface = this.surfaceY(this.getX(), this.getZ(), this.getY());
        boolean near = surface - (this.getY() + this.getBbHeight()) < 1.2D;
        if (!near || v.horizontalDistanceSqr() < 0.12D * 0.12D || this.waterDepthAt(this.getX(), this.getZ(), this.getY()) < 3) return;
        if (this.random.nextInt(this.isBowRiding() ? 30 : 120) != 0) return;
        Vec3 fwd = new Vec3(v.x, 0.0D, v.z).normalize();
        Vec3 aim = this.position().add(fwd.scale(6.0D)).add(0.0D, surface - this.getY() + 1.5D, 0.0D);
        this.leapCooldown = 60 + this.random.nextInt(100);
        this.breachAt(aim, null);
        ModLog.debug("{} porpoises", ModLog.who(this));
    }

    public boolean isBowRiding() {
        return this.entityData.get(DATA_BOW_RIDING);
    }

    /**
     * Bow-riding: a boat under way close by - it swims alongside, just off its bow, matching its speed (and porpoising
     * beside it). Not when sitting, ridden or after something.
     */
    static final class BowRideGoal extends Goal {
        private final Ichthyosaurus ichthy;
        @Nullable
        private Boat boat;
        private float side;
        private int ticks;
        private int check;

        BowRideGoal(Ichthyosaurus ichthy) {
            this.ichthy = ichthy;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        private boolean free() {
            Ichthyosaurus a = this.ichthy;
            return IchthyosaurusConfig.bowRiding() && a.isInWater() && !a.isVehicle() && !a.seaTaming().isSitting() && a.getTarget() == null
                    && !a.needsAir() && !a.isBaby();
        }

        @Override
        public boolean canUse() {
            if (--this.check > 0 || !this.free()) return false;
            this.check = 20;
            List<Boat> boats = this.ichthy.level().getEntitiesOfClass(Boat.class, this.ichthy.getBoundingBox().inflate(20.0D, 6.0D, 20.0D),
                    b -> b.isAlive() && b.isInWater() && b.getFirstPassenger() instanceof Player && b.getDeltaMovement().horizontalDistanceSqr() > 0.08D * 0.08D);
            if (boats.isEmpty()) return false;
            this.boat = boats.get(0);
            this.side = this.ichthy.getRandom().nextBoolean() ? 1.0F : -1.0F;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.boat != null && this.boat.isAlive() && this.free() && this.ticks < 1200 && this.boat.distanceToSqr(this.ichthy) < 32.0D * 32.0D
                    && this.boat.getDeltaMovement().horizontalDistanceSqr() > 0.04D * 0.04D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            ModLog.debug("{} bow-rides a boat", ModLog.who(this.ichthy));
        }

        @Override
        public void stop() {
            this.boat = null;
            this.ichthy.entityData.set(DATA_BOW_RIDING, false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Boat b = this.boat;
            if (b == null) return;
            this.ticks++;
            Vec3 v = b.getDeltaMovement();
            Vec3 fwd = v.horizontalDistanceSqr() > 1.0E-4D ? new Vec3(v.x, 0.0D, v.z).normalize() : Vec3.directionFromRotation(0.0F, b.getYRot());
            Vec3 right = new Vec3(-fwd.z, 0.0D, fwd.x);
            Vec3 at = b.position().add(fwd.scale(3.0D + v.horizontalDistance() * 10.0D)).add(right.scale(2.5D * this.side));
            double top = this.ichthy.surfaceY(at.x, at.z, b.getY() - 1.0D) - this.ichthy.getBbHeight() - 0.4D;
            boolean close = this.ichthy.distanceToSqr(at.x, top, at.z) < 36.0D;
            this.ichthy.entityData.set(DATA_BOW_RIDING, close);
            this.ichthy.getMoveControl().setWantedPosition(at.x, top, at.z, close ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_RUN);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BOW_RIDING, false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickPorpoise();
    }

    @Override
    public void onBlow() {
        this.playSound(ModSounds.ICHTHY_BREATH.get(), this.isBaby() ? 0.5F : 1.0F, this.isBaby() ? 1.6F : 1.0F);
    }

    // =========================================================================== young

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ichthyosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ICHTHYOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ichthyosaurus baby = ModEntities.ICHTHYOSAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Ichthyosaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
            if (this.isTame() && this.seaTaming().owner() != null) baby.seaTaming().tame(this.seaTaming().owner());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ichthyosaurus;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IchthyosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IchthyosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IchthyosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return IchthyosaurusConfig.armor();
    }

    public static boolean checkIchthyosaurusSpawnRules(EntityType<Ichthyosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(FluidTags.WATER) && random.nextInt(3) == 0;
    }

    // =========================================================================== sounds (derived from the Livyatan's clicks and the Kairuku's calls)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.ICHTHY_CALL.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP, SHAKE, HISS, SNARL, STARTLE -> ModSounds.ICHTHY_ATTACK.get();
            case CHIRP -> this.isBaby() ? ModSounds.ICHTHY_CHIRP.get() : ModSounds.ICHTHY_AMBIENT.get();
            case RUMBLE, NUZZLE, YAWN -> ModSounds.ICHTHY_BREATH.get();
            case STOMP, STAGGER, SCRATCH, GROOM, STRETCH_LEGS, EGG_NUDGE, LAP, CLAW_SWIPE -> null;
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.ICHTHY_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null || this.isStranded()) return null;
        return this.isBaby() ? ModSounds.ICHTHY_CHIRP.get() : this.random.nextInt(3) == 0 ? ModSounds.ICHTHY_CLICK.get() : ModSounds.ICHTHY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ICHTHY_CHIRP.get() : ModSounds.ICHTHY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ICHTHY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.1F;
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        super.jadeServerData(data);
        if (this.isBowRiding()) data.putBoolean("IchthyBow", true);
        if (this.seaTaming().isLeaping() || this.isBreaching()) data.putBoolean("IchthyLeap", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.ichthyosaurus.colours",
                Component.translatable("variant.prehistoricreborn.ichthyosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        super.jadeLines(data, lines);
        if (data.getBoolean("IchthyBow")) lines.add(Component.translatable("jade.prehistoricreborn.ichthyosaurus.bow_riding").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("IchthyLeap")) lines.add(Component.translatable("jade.prehistoricreborn.ichthyosaurus.leaping").withStyle(ChatFormatting.AQUA));
    }
}
