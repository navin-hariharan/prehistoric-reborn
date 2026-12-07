package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreWaterRefugeGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Corythosaurus casuarius, the "helmet lizard" of the Dinosaur Park Formation - the second hadrosaur, on the shared
 * hadrosaur brain ({@link HadrosaurDinosaur}: grazing, herds, keeping watch, the far-carrying alarm call, the stampede,
 * mixed herds, fighting back with tail, kick and rearing strike) and the hadrosaur rig (HadrosaurModel: on four legs
 * to graze, on two to run). Its own:
 * <ul>
 *   <li><b>The booming call</b> (palaeontology: the looping nasal passages inside the hollow helmet are a resonating
 *       chamber - a deep, low call that carries for kilometres, and the inner ear was tuned to hear it): its herd's
 *       contact call carries {@link IndominusConfig#coryBoomRadius() ~72 blocks}; herd mates that have strayed head
 *       back to the caller. Every animal has its own voice (the crests differ), a calf's is high and deepens as it
 *       grows.</li>
 *   <li><b>The breeding display</b> (the crest as a visual display, bigger in males): in the breeding season (the three
 *       days around each full moon) or when in love, a grown male's crest flushes in bright breeding colours (the
 *       renderer fades in textures/entity/corythosaurus/&lt;variant&gt;_display.png); he shows it off side-on to the
 *       females - half up on his hind legs, the head turned and nodding, a boom at the end - and a well-fed female may
 *       be won over (both fall in love and breed). A rival male in colours answers with his own display; the weaker
 *       backs down and walks off. No blood is spilt.</li>
 *   <li><b>Rivers and coasts</b> (it lived on the coastal plain's river deltas; the early "aquatic hadrosaur"):
 *       it swims well, and running from a LAND predator with deep water near it takes to the water and swims out,
 *       keeping the water between them ({@link HerbivoreWaterRefugeGoal}) - never from the swimmers (Baryonyx,
 *       Spinosaurus, Ceratosaurus, Mosasaurus).</li>
 *   <li><b>Jurassic Park III's herds</b>: big herds that run with the Parasaurolophus - alone it joins another
 *       duck-bill's herd first; the stampede that Alan Grant ran into to lose the raptors.</li>
 *   <li>Browses conifers, fruit and seeds (the gut contents of a Corythosaurus "mummy") as well as grazing.</li>
 *   <li>Four colour schemes: Isla Sorna (the films), Casuarius, Delta and Red Deer; a calf takes a parent's (and has
 *       only a small bump of a crest).</li>
 * </ul>
 */
public class Corythosaurus extends HadrosaurDinosaur {

    /** Renderer scale: ~10 blocks from the bill to the tail tip, ~2.6 blocks at the hip, the helmet ~3.9 blocks up. */
    public static final float CORY_MODEL_SCALE = 0.9F;
    public static final String[] VARIANT_NAMES = {"isla_sorna", "casuarius", "delta", "red_deer"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] DISPLAY_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** A grown male in his breeding colours (synced: the client fades the crest display overlay in and out). */
    private static final EntityDataAccessor<Boolean> DATA_COLOURS = SynchedEntityData.defineId(Corythosaurus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/corythosaurus/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            DISPLAY_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_display.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation displayFor(int variant) {
        return DISPLAY_TEXTURES[Mth.clamp(variant, 0, DISPLAY_TEXTURES.length - 1)];
    }

    /** Ticks until it may display again (a male) / until it answers a male's display (a female). */
    private int courtCooldown = 600;
    private int answerIn;
    /** A male that lost a display duel walks away from the winner once his own display is over. */
    private int yieldIn;
    @Nullable
    private Corythosaurus yieldTo;

    public Corythosaurus(EntityType<? extends Corythosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the short head under its tall helmet, the S-necked reach, the long deep tail (adult offsets at the Indominus' scale)
        this.placePart("head", 5.0F, 3.3F);
        this.placePart("neck", 3.4F, 2.2F);
        this.placePart("tail_base", -2.3F, 3.0F);
        this.placePart("tail_mid", -4.5F, 3.1F);
        this.placePart("tail_tip", -7.15F, 3.2F);
        // a river animal: water is no obstacle to it
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createCorythosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 85.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.7D)        // a strong swimmer (outswims the land hunters)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOURS, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Corythosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFleeing()) return name + (this.isExhausted() ? " (exhausted)" : " (stampeding)");
        if (this.inBreedingColours()) return name + " (breeding colours)";
        if (this.inMixedHerd()) return name + " (mixed herd)";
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
        return CORY_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Hand-fed (and bred on): the usual plant food, and what was in a Corythosaurus' gut - conifer, fruit and seeds. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SPRUCE_LEAVES) || stack.is(Items.SPRUCE_SAPLING) || stack.is(Items.GLOW_BERRIES)
                || stack.is(Items.WHEAT_SEEDS);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.coryNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.coryMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.coryAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.coryArmor();
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this) {
            @Override
            public boolean canUse() {
                return IndominusConfig.coryWaterRefuge() && super.canUse();
            }
        });
    }

    // =========================================================================== the booming call

    /** Its own voice (the crests - and so the voices - differ); a calf's is high and deepens as it grows, a female's
     *  (a smaller crest) is a little higher than a male's. */
    @Override
    public float getVoicePitch() {
        long bits = this.getUUID().getMostSignificantBits();
        float voice = 0.9F + ((bits >>> 40) & 0xFF) / 255.0F * 0.2F;
        float jitter = (this.random.nextFloat() - this.random.nextFloat()) * 0.04F;
        if (this.isBaby()) {
            float youth = Mth.clamp(-this.getAge() / 24000.0F, 0.0F, 1.0F);
            return voice * (1.1F + 0.3F * youth) + jitter;
        }
        return voice * (this.isFemale() ? 1.05F : 0.96F) + jitter;
    }

    @Override
    public void playAction(IndominusAction action) {
        super.playAction(action);
        if (!this.level().isClientSide() && !this.isBaby() && (action == IndominusAction.RUMBLE || action == IndominusAction.FRILL_DISPLAY)) {
            this.boom();
        }
    }

    /** The contact call carries a long way: herd mates (and calves) that have strayed head back towards the caller. */
    private void boom() {
        double r = IndominusConfig.coryBoomRadius();
        if (r <= 0.0D || !(this.level() instanceof ServerLevel sl)) return;
        double near = this.herdRadius() * 1.5D;
        int called = 0;
        for (Corythosaurus c : sl.getEntitiesOfClass(Corythosaurus.class, this.getBoundingBox().inflate(r, 24.0D, r),
                c -> c != this && c.isAlive() && !c.isFleeing() && c.getTarget() == null && !c.isInLove()
                        && c.getBehaviourState() != IndominusState.SLEEP && !c.isActionLocked())) {
            double d = c.distanceToSqr(this);
            if (d < near * near || d > r * r) continue;
            Vec3 to = this.position().add(c.position().subtract(this.position()).normalize().scale(this.herdRadius() * 0.6D));
            c.getNavigation().moveTo(to.x, this.getY(), to.z, c.isBaby() ? SPEED_TROT : SPEED_WALK);
            c.getLookControl().setLookAt(this, 30.0F, 30.0F);
            if (!c.isBaby() && c.random.nextInt(3) == 0) c.answerIn = Math.max(c.answerIn, 20 + c.random.nextInt(30));
            called++;
        }
        if (called > 0) ModLog.debug("{} BOOMS: {} strayed herd mates head back to it", ModLog.who(this), called);
    }

    // =========================================================================== the breeding display

    /** The breeding season: the three days around each full moon (Minecraft's month is the eight-day moon cycle). */
    public boolean isBreedingSeason() {
        long day = Math.floorMod(this.level().getDayTime() / 24000L, 8L);
        return day == 7L || day == 0L || day == 1L;
    }

    /** A grown, healthy male in the breeding season (or in love) wears his breeding colours (synced). */
    public boolean inBreedingColours() {
        return this.entityData.get(DATA_COLOURS);
    }

    /** (Drives the shared animation state's flare value, which the renderer uses for the crest display overlay.) */
    @Override
    public boolean isFrillFlared() {
        return this.inBreedingColours();
    }

    private boolean wantsColours() {
        return IndominusConfig.coryCrestDisplay() && this.isAlive() && !this.isBaby() && !this.isFemale()
                && this.getHealth() >= this.getMaxHealth() * 0.5F && (this.isBreedingSeason() || this.isInLove());
    }

    private static boolean free(IndominusRex r) {
        return r.getBehaviourState() == IndominusState.IDLE && r.getTarget() == null && !r.isActionLocked() && r.onGround()
                && !r.isInWater();
    }

    @Nullable
    private Corythosaurus nearest(double range, Predicate<Corythosaurus> which) {
        Corythosaurus best = null;
        double bestD = range * range;
        for (Corythosaurus c : this.level().getEntitiesOfClass(Corythosaurus.class, this.getBoundingBox().inflate(range, 6.0D, range),
                c -> c != this && c.isAlive() && !c.isBaby() && which.test(c))) {
            double d = this.distanceToSqr(c);
            if (d < bestD && this.hasLineOfSight(c)) {
                bestD = d;
                best = c;
            }
        }
        return best;
    }

    /** A male in colours shows off to the nearest female; she answers; she may be won over; a rival answers in kind. */
    private void tickCourtship() {
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isActionLocked()) this.playAction(IndominusAction.RUMBLE, true);
        if (this.yieldIn > 0 && --this.yieldIn == 0 && this.yieldTo != null && this.yieldTo.isAlive()) {
            Vec3 to = this.fleePoint(this.yieldTo.position(), 14);           // the loser walks off
            if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_WALK);
            this.yieldTo = null;
        }
        if (this.courtCooldown > 0) {
            this.courtCooldown--;
            return;
        }
        if (!this.inBreedingColours() || !free(this) || this.isFleeing() || this.isHungry() || this.random.nextInt(20) != 0) return;
        Corythosaurus her = this.nearest(20.0D, Corythosaurus::isFemale);
        if (her == null) {
            this.courtCooldown = 200;
            return;
        }
        this.courtCooldown = 1600 + this.random.nextInt(1400);
        this.getNavigation().stop();
        this.getLookControl().setLookAt(her, 30.0F, 30.0F);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        ModLog.info("{} shows his crest to {} (breeding display)", ModLog.who(this), ModLog.who(her));
        her.getLookControl().setLookAt(this, 30.0F, 30.0F);
        if (her.answerIn <= 0) her.answerIn = IndominusAction.FRILL_DISPLAY.duration + 10 + this.random.nextInt(20);
        // won over? (a well-fed pair that may breed, the herd not over-crowded)
        if (this.naturalBreeding() && this.random.nextInt(3) == 0 && this.getAge() == 0 && her.getAge() == 0
                && this.canFallInLove() && her.canFallInLove() && !this.isInLove() && !her.isInLove() && !her.isHungry()
                && this.herdSize(48.0D) < this.maxHerdSize() + 4) {
            this.setInLove(null);
            her.setInLove(null);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HEART, her.getX(), her.getY() + her.getBbHeight() + 0.5D, her.getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
            }
            ModLog.info("{} won {} over with his display", ModLog.who(this), ModLog.who(her));
        }
        // a rival male in his colours answers the challenge with his own display: the weaker backs down
        Corythosaurus rival = this.nearest(16.0D, c -> !c.isFemale() && c.inBreedingColours() && free(c));
        if (rival != null) {
            rival.courtCooldown = Math.max(rival.courtCooldown, 600);
            rival.getNavigation().stop();
            rival.getLookControl().setLookAt(this, 30.0F, 30.0F);
            rival.playAction(IndominusAction.FRILL_DISPLAY);
            Corythosaurus loser = this.outranks(rival) ? rival : this;
            loser.yieldTo = loser == this ? rival : this;
            loser.yieldIn = IndominusAction.FRILL_DISPLAY.duration + 6;
            ModLog.info("Display duel: {} vs {} - {} backs down", ModLog.who(this), ModLog.who(rival), ModLog.who(loser));
        }
    }

    /** Who wins a display duel: the healthier one, then the older (the bigger crest). */
    private boolean outranks(Corythosaurus other) {
        float mine = this.getHealth() / this.getMaxHealth();
        float theirs = other.getHealth() / other.getMaxHealth();
        if (Math.abs(mine - theirs) > 0.1F) return mine > theirs;
        return this.getBornAt() <= other.getBornAt();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Corythosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Corythosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Corythosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CORYTHOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Corythosaurus baby = ModEntities.CORYTHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Corythosaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkCorythosaurusSpawnRules(EntityType<Corythosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        boolean colours = this.wantsColours();
        if (colours != this.inBreedingColours()) this.entityData.set(DATA_COLOURS, colours);
        this.tickCourtship();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CourtCooldown", this.courtCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.courtCooldown = tag.getInt("CourtCooldown");
    }

    // =========================================================================== sounds (the Corythosaurus recordings)

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.CORY_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.CORY_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.CORY_CALF.get() : this.isSoundingAlarm() ? this.alarmSound() : this.callSound();
            case RUMBLE -> this.isBaby() ? ModSounds.CORY_CALF.get() : this.callSound();
            case FRILL_DISPLAY -> ModSounds.CORY_DISPLAY.get();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.CORY_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.CORY_STEP.get();
            case HISS, SNARL, STARTLE, CHIRP -> this.isBaby() ? ModSounds.CORY_CALF.get() : ModSounds.CORY_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.CORY_CALF.get() : ModSounds.CORY_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 8.0F : 5.0F;        // the alarm carries ~130 blocks, the boom ~80
            case RUMBLE -> 5.0F;                                        // the booming contact call
            case FRILL_DISPLAY -> 4.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.CORY_CALF.get() : ModSounds.CORY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CORY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CORY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CORY_STEP.get();
    }
}
