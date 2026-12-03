package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HadrosaurSentinel;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreGrazeGoal;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Lambeosaurus lambei, "Lambe's lizard" of the Dinosaur Park Formation - the third hadrosaur and the biggest of the
 * crested ones, on the shared hadrosaur brain ({@link HadrosaurDinosaur}: grazing, herds, the alarm call, the stampede,
 * mixed herds, fighting back with tail, kick and rearing strike) and the hadrosaur rig (HadrosaurModel: on four legs to
 * graze, on two to run). Its own:
 * <ul>
 *   <li><b>Sentinels</b> (the herd watch of the Jurassic Park novels' and games' duck-bills, and of herding animals
 *       today): a herd of {@link IndominusConfig#lambeoSentinelHerdSize() three or more} grown animals posts a SENTINEL -
 *       one (two in a herd of eight or more) stands up on its hind legs, head held high, turning to scan the country
 *       while the others feed. A sentinel sees a predator {@link IndominusConfig#lambeoSentinelRange() much further off}
 *       (any hunter it can see, not just one already coming for the herd) and gives the alarm early. The watch is shared:
 *       after a while, or once it gets hungry, the sentinel calls and hands over to the herd mate that has gone longest
 *       without a turn, and goes to feed. At night the herd sleeps and the sentinel stays awake - at the change of watch
 *       it wakes the next. The model rises through {@link HadrosaurSentinel}.</li>
 *   <li><b>Two alarm calls</b> (the hatchet crest's hollow passages: a distinctive voice of its own): for a big hunter,
 *       the crest's long note - the whole herd (and every plant-eater about) runs, the hadrosaur alarm; for a SMALL
 *       hunter (a lone raptor, a wolf, a Dilophosaurus), the honking threat call - the herd MOBS it: the grown animals
 *       turn on it with kicks, tail and rearing strikes while the calves run. A pack of small hunters, or a herd too
 *       small to stand together, still runs.</li>
 *   <li><b>Coasts and river deltas</b>: it swims well, and running from a LAND predator with deep water near takes to
 *       the water ({@link HerbivoreWaterRefugeGoal}).</li>
 *   <li><b>Flowering plants and berries</b>: it picks out berry bushes, flowers and leaves before grass, and can be
 *       hand-fed berries and flowers.</li>
 *   <li>Mixed herds with the other duck-bills (Parasaurolophus, Corythosaurus) first; four colour schemes - Isla Sorna
 *       (the films' islands), Lambei, Magnicristatus and Estuary; a calf takes a parent's and has only a bump of a crest.</li>
 * </ul>
 */
public class Lambeosaurus extends HadrosaurDinosaur implements HadrosaurSentinel {

    /** Renderer scale: ~11 blocks from the bill to the tail tip, ~2.9 blocks at the hip, the hatchet ~4.3 blocks up. */
    public static final float LAMBEO_MODEL_SCALE = 1.0F;
    public static final String[] VARIANT_NAMES = {"isla_sorna", "lambei", "magnicristatus", "estuary"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Standing sentinel (synced: the client raises the model onto its hind legs). */
    private static final EntityDataAccessor<Boolean> DATA_SENTINEL = SynchedEntityData.defineId(Lambeosaurus.class, EntityDataSerializers.BOOLEAN);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/lambeosaurus/" + VARIANT_NAMES[i];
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

    // ---- the watch (server)
    private int watchLeft;
    /** Game time its last watch ended (the rota: the one that has gone longest without a turn takes the next). */
    private long lastWatch;
    private int rotaCheck = 40;
    private int sentinelScan;
    // ---- mobbing a small hunter (server)
    @Nullable
    private LivingEntity mobbing;
    private long mobUntil;
    private boolean soundingThreat;
    // ---- the stand (client)
    private float standO, stand;

    public Lambeosaurus(EntityType<? extends Lambeosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 45;
        // the long low head under its hatchet, the S-necked reach, the long deep tail (adult offsets at the Indominus' scale)
        this.placePart("head", 5.6F, 3.6F);
        this.placePart("neck", 3.8F, 2.4F);
        this.placePart("tail_base", -2.5F, 3.3F);
        this.placePart("tail_mid", -5.0F, 3.4F);
        this.placePart("tail_tip", -7.9F, 3.5F);
        // a coast and river-delta animal: water is no obstacle to it
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createLambeosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 95.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.65D)       // a strong swimmer (outswims the land hunters)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SENTINEL, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Lambeosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFleeing()) return name + (this.isExhausted() ? " (exhausted)" : " (stampeding)");
        if (this.isSentinel()) return name + " (sentinel)";
        if (this.isMobbing()) return name + " (mobbing)";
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
        return LAMBEO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Hand-fed (and bred on): the usual plant food, and what it likes best - berries and flowering plants. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.GLOW_BERRIES) || stack.is(ItemTags.SMALL_FLOWERS) || stack.is(Items.SPORE_BLOSSOM)
                || stack.is(Items.FLOWERING_AZALEA) || stack.is(Items.FLOWERING_AZALEA_LEAVES);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.lambeoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.lambeoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.lambeoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.lambeoArmor();
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it picks out berries and flowering plants before grass
        this.goalSelector.removeAllGoals(g -> g.getClass() == HerbivoreGrazeGoal.class);
        this.goalSelector.addGoal(7, new HerbivoreGrazeGoal(this) {
            @Override
            protected int appeal(BlockState state) {
                if (state.getBlock() instanceof SweetBerryBushBlock) return state.getValue(SweetBerryBushBlock.AGE) >= 2 ? 10 : 0;
                if (state.is(BlockTags.FLOWERS) || state.is(Blocks.FLOWERING_AZALEA) || state.is(Blocks.FLOWERING_AZALEA_LEAVES)) return 9;
                return super.appeal(state);
            }
        });
        this.goalSelector.addGoal(0, new HerbivoreWaterRefugeGoal(this) {
            @Override
            public boolean canUse() {
                return IndominusConfig.lambeoWaterRefuge() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new SentinelGoal(this));
    }

    // =========================================================================== sentinels

    /** Standing watch for the herd (synced). */
    public boolean isSentinel() {
        return this.entityData.get(DATA_SENTINEL);
    }

    @Override
    public float sentinelStand(float partialTick) {
        return Mth.lerp(partialTick, this.standO, this.stand);
    }

    /** The sentinel stays awake while the herd sleeps. */
    @Override
    public boolean isRestTime() {
        return super.isRestTime() && !this.isSentinel();
    }

    /** It can take a turn on watch now (asleep counts, if it is woken for the change of watch). */
    private boolean canWatch(boolean evenAsleep) {
        if (!this.isAlive() || this.isBaby() || this.isFleeing() || this.getTarget() != null || this.isInWater() || this.isHungry()
                || this.isLethargic() || this.isInLove() || this.getHealth() < this.getMaxHealth() * 0.5F) return false;
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.NEST) return false;
        return evenAsleep || s != IndominusState.SLEEP && s != IndominusState.REST;
    }

    /** Its grown herd mates (its own kind) close by, itself included. */
    private List<Lambeosaurus> herdMates() {
        double r = this.herdRadius() * 1.5D;
        return this.level().getEntitiesOfClass(Lambeosaurus.class, this.getBoundingBox().inflate(r, 8.0D, r),
                l -> l.isAlive() && !l.isBaby());
    }

    private void startWatch() {
        this.entityData.set(DATA_SENTINEL, true);
        this.watchLeft = IndominusConfig.lambeoWatchSeconds() * 20 + this.random.nextInt(200);
        if (this.isSleeping()) this.wakeUp();
        if (this.getBehaviourState() == IndominusState.REST || this.getBehaviourState() == IndominusState.FEED
                || this.getBehaviourState() == IndominusState.DRINK) this.setBehaviourState(IndominusState.IDLE);
        this.getNavigation().stop();
        ModLog.info("{} stands SENTINEL for its herd", ModLog.who(this));
    }

    /** Off watch: with a handover it calls and the herd mate that has gone longest without a turn takes over. */
    private void endWatch(boolean handOver) {
        this.entityData.set(DATA_SENTINEL, false);
        this.watchLeft = 0;
        this.lastWatch = this.level().getGameTime();
        if (!handOver) return;
        Lambeosaurus next = null;
        for (Lambeosaurus l : this.herdMates()) {
            if (l == this || l.isSentinel() || !l.canWatch(true)) continue;
            if (next == null || l.lastWatch < next.lastWatch) next = l;
        }
        if (next != null) {
            if (!this.isActionLocked()) this.playAction(IndominusAction.RUMBLE);   // the change of watch: a low call
            next.startWatch();
            next.getLookControl().setLookAt(this, 30.0F, 30.0F);
            ModLog.info("{} hands the watch over to {}", ModLog.who(this), ModLog.who(next));
        }
    }

    private void tickWatch() {
        if (this.isSentinel()) {
            if (!IndominusConfig.lambeoSentinels() || !this.isAlive() || this.isFleeing() || this.getTarget() != null || this.isInWater()
                    || this.isLethargic() || this.getHealth() < this.getMaxHealth() * 0.5F) {
                this.endWatch(false);                                  // (running, fighting, hurt: the watch is broken off)
                return;
            }
            if (--this.watchLeft <= 0 || this.isHungry()) {
                this.endWatch(true);                                   // its turn is over, or it must eat: the next one takes over
                return;
            }
            if (this.isSleeping()) this.wakeUp();                     // (a sentinel does not doze off)
            if (this.tickCount % 20 == 0 && this.herdMates().size() < IndominusConfig.lambeoSentinelHerdSize()) {
                this.endWatch(false);                                  // the herd has moved off
                return;
            }
            if (--this.sentinelScan <= 0) {
                this.sentinelScan = 10;
                this.scanFromWatch();
            }
            return;
        }
        if (--this.rotaCheck > 0) return;
        this.rotaCheck = 40 + this.random.nextInt(20);
        if (!IndominusConfig.lambeoSentinels() || !this.canWatch(false) || this.isActionLocked()) return;
        List<Lambeosaurus> herd = this.herdMates();
        if (herd.size() < IndominusConfig.lambeoSentinelHerdSize()) return;
        int wanted = herd.size() >= 8 ? 2 : 1;
        int posted = 0;
        Lambeosaurus best = null;
        for (Lambeosaurus l : herd) {
            if (l.isSentinel()) {
                posted++;
            } else if (l.canWatch(false) && (best == null || l.lastWatch < best.lastWatch
                    || l.lastWatch == best.lastWatch && l.getId() < best.getId())) {
                best = l;
            }
        }
        if (posted < wanted && best == this) this.startWatch();
    }

    /** From up on its hind legs it spots any hunter it can see, far further off than the feeding herd. */
    private void scanFromWatch() {
        double r = IndominusConfig.lambeoSentinelRange();
        LivingEntity threat = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 16.0D, r), this::isPredator)) {
            double d = this.distanceToSqr(e);
            if (d < best && d < r * r && this.hasLineOfSight(e)) {
                best = d;
                threat = e;
            }
        }
        if (threat != null) {
            ModLog.debug("{} (sentinel) spots {} at {} blocks", ModLog.who(this), ModLog.who(threat), (int) Math.sqrt(best));
            this.onPredatorSpotted(threat);
        }
    }

    /** The sentinel's stance: it stands still up on its hind legs, the head turning to scan the country. */
    static final class SentinelGoal extends Goal {
        private final Lambeosaurus rex;
        private int lookIn;
        private double lookX, lookY, lookZ;

        SentinelGoal(Lambeosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.isSentinel() && this.rex.getTarget() == null && !this.rex.isFleeing();
        }

        @Override
        public void start() {
            this.rex.getNavigation().stop();
            this.lookIn = 0;
        }

        @Override
        public void tick() {
            this.rex.getNavigation().stop();
            if (--this.lookIn <= 0) {
                this.lookIn = 30 + this.rex.getRandom().nextInt(40);
                float yaw = this.rex.yBodyRot + (this.rex.getRandom().nextFloat() - 0.5F) * 150.0F;
                double rad = Math.toRadians(yaw);
                this.lookX = this.rex.getX() - Math.sin(rad) * 24.0D;
                this.lookZ = this.rex.getZ() + Math.cos(rad) * 24.0D;
                this.lookY = this.rex.getEyeY() + 1.0D + this.rex.getRandom().nextDouble() * 2.0D;
                // now and then it turns its whole body to watch another side
                if (this.rex.getRandom().nextInt(4) == 0) this.rex.turnBodyToward(this.lookX, this.lookZ, 40.0F);
            }
            this.rex.getLookControl().setLookAt(this.lookX, this.lookY, this.lookZ, 8.0F, 30.0F);
        }
    }

    // =========================================================================== two alarm calls: run, or mob it

    public boolean isMobbing() {
        return this.mobbing != null && this.mobbing.isAlive() && this.level().getGameTime() < this.mobUntil;
    }

    /** A hunter well under its size that a herd can stand up to (a lone raptor, a wolf, a Dilophosaurus). */
    private boolean isSmallHunter(LivingEntity e) {
        return e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.3F;
    }

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (this.isMobbing() && predator == this.mobbing) {
            this.pressMob(predator);
            return;
        }
        if (IndominusConfig.lambeoMobbing() && !this.isBaby() && this.isSmallHunter(predator)) {
            if (this.distanceToSqr(predator) > 32.0D * 32.0D) {                // a small hunter far off: keep an eye on it
                this.watch(predator);
                return;
            }
            if (this.mob(predator)) return;
        }
        super.onPredatorSpotted(predator);
    }

    /**
     * The honking threat call: the grown animals of the herd turn on a small hunter (the near ones go for it, the rest
     * face it), the calves run. Not against a pack, nor with too few to stand together (then it is the usual alarm).
     */
    private boolean mob(LivingEntity hunter) {
        if (this.getHealth() < this.getMaxHealth() * 0.4F) return false;
        int hunters = this.level().getEntitiesOfClass(LivingEntity.class, hunter.getBoundingBox().inflate(16.0D),
                e -> e.isAlive() && this.isPredator(e) && this.isSmallHunter(e)).size();
        if (hunters >= 4) return false;
        List<Lambeosaurus> herd = this.level().getEntitiesOfClass(Lambeosaurus.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                l -> l.isAlive() && !l.isBaby() && l.getHealth() >= l.getMaxHealth() * 0.4F && !l.isFleeing());
        if (herd.size() < 3 || herd.size() < hunters * 2) return false;
        long until = this.level().getGameTime() + 400;
        ModLog.info("{} honks the THREAT call: the herd mobs {} ({} against {})", ModLog.who(this), ModLog.who(hunter), herd.size(), hunters);
        if (!this.isActionLocked() && this.onGround()) {
            this.soundingThreat = true;
            this.playAction(IndominusAction.ROAR);
            this.soundingThreat = false;
        } else {
            this.playSound(ModSounds.LAMBEO_THREAT.get(), 4.0F, this.getVoicePitch());
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() + 0.5D, this.getZ(), 2, 0.4D, 0.2D, 0.4D, 0.0D);
        }
        for (Lambeosaurus l : herd) {
            l.mobbing = hunter;
            l.mobUntil = until;
            if (l.isSentinel()) l.endWatch(false);
            l.pressMob(hunter);
        }
        for (HerbivoreDinosaur calf : this.calvesNear(24.0D)) calf.fleeFrom(hunter, 120);
        return true;
    }

    /** Close to the hunter, it goes for it (kicks, tail, rearing strike); further off it faces it in a threat display. */
    private void pressMob(LivingEntity hunter) {
        if (this.getTarget() != null) return;
        if (this.distanceToSqr(hunter) < 16.0D * 16.0D) {
            this.engage(hunter, 400);
        } else {
            this.watch(hunter);
        }
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Lambeosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Lambeosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Lambeosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LAMBEOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Lambeosaurus baby = ModEntities.LAMBEOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Lambeosaurus l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkLambeosaurusSpawnRules(EntityType<Lambeosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== ticking & saving

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.standO = this.stand;
            float target = this.isSentinel() && this.isAlive() ? 1.0F : 0.0F;
            this.stand += Mth.clamp(target - this.stand, -0.06F, 0.06F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickWatch();
        if (this.mobbing != null && !this.isMobbing()) this.mobbing = null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("LastWatch", this.lastWatch);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lastWatch = tag.getLong("LastWatch");
    }

    // =========================================================================== sounds (the Lambeosaurus recordings)

    /** Every animal has its own voice; a calf's is high and deepens as it grows. */
    @Override
    public float getVoicePitch() {
        long bits = this.getUUID().getMostSignificantBits();
        float voice = 0.92F + ((bits >>> 40) & 0xFF) / 255.0F * 0.16F;
        float jitter = (this.random.nextFloat() - this.random.nextFloat()) * 0.04F;
        if (this.isBaby()) {
            float youth = Mth.clamp(-this.getAge() / 24000.0F, 0.0F, 1.0F);
            return voice * (1.1F + 0.3F * youth) + jitter;
        }
        return voice + jitter;
    }

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.LAMBEO_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.LAMBEO_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.LAMBEO_CALF.get()
                    : this.soundingThreat ? ModSounds.LAMBEO_THREAT.get() : this.isSoundingAlarm() ? this.alarmSound() : this.callSound();
            case RUMBLE -> this.isBaby() ? ModSounds.LAMBEO_CALF.get() : this.callSound();
            case FRILL_DISPLAY, SNARL, HISS -> this.isBaby() ? ModSounds.LAMBEO_CALF.get() : ModSounds.LAMBEO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.LAMBEO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.LAMBEO_STEP.get();
            case STARTLE, CHIRP, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.LAMBEO_CALF.get() : ModSounds.LAMBEO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 8.0F : this.soundingThreat ? 4.0F : 5.0F;   // the alarm carries ~130 blocks
            case RUMBLE -> 4.0F;
            case FRILL_DISPLAY, SNARL -> 3.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.LAMBEO_CALF.get() : ModSounds.LAMBEO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LAMBEO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LAMBEO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.9F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.LAMBEO_STEP.get();
    }
}
