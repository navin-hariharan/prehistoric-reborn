package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Camarasaurus supremus / lentus - the "chambered lizard", the commonest sauropod of the Late Jurassic Morrison
 * Formation (Jurassic World Evolution; the original Jurassic Park novel's lagoon sauropod, trumpeting "like an
 * elephant"), built on the shared sauropod body ({@link SauropodDinosaur}) and the herbivore brain. At the true scale:
 * ~18 blocks from nose to tail tip - shorter, boxier and more compact than the diplodocids - the hips ~4 blocks up, the
 * head carried ~9 blocks up on a short, thick neck held up at ~45 degrees. Its own:
 * <ul>
 *   <li><b>Spoon teeth, a tough diet</b> (real life: its broad, spoon-shaped teeth wore down fast and were replaced every
 *       couple of months - it cropped coarser plants than the peg-toothed diplodocids): besides leaves, ferns and
 *       grass it crops what the others leave - dead bushes, cacti, bamboo, sugar cane, vines, azaleas, saplings - and
 *       chews twigs (hand-feed it sticks). A mid-height browser: it reaches the middle of the trees standing (between
 *       the Diplodocus and the Brachiosaurus) and doesn't rear up to browse.</li>
 *   <li><b>The migration</b> (real life: the isotopes in its teeth show Morrison herds trekked hundreds of kilometres
 *       to the uplands and back each year): every day or two the herd leader trumpets and sets off on a long trek, and
 *       the herd follows in a COLUMN - single file, each behind the one in front, the calves in the middle - keeping
 *       in touch with soft contact calls; the leader waits for stragglers.</li>
 *   <li><b>A vocal herd</b>: the trumpeting herd call (answered round the herd), contact calls on the march, and a calf
 *       separated from the adults bleats until one of them answers and comes for it.</li>
 *   <li><b>Hatchlings hide</b>: a calf in danger runs into the undergrowth (tall grass, ferns, bushes) and freezes
 *       there - a hunter's eyes slide over it until it comes very close.</li>
 *   <li><b>Closing ranks</b> (Allosaurus packs hunted it - its bones bear their bite marks): when hunters come, the
 *       adults ring the calves ({@link CalfRing}).</li>
 *   <li>Peaceful, fights back: the sweeping tail, and up close in front the <b>heavy rear-up stomp</b> - its fore feet
 *       come down with the weight of an elephant herd: crushing damage and broken bones. Four colour schemes: Evolution
 *       (Jurassic World Evolution), Supremus, Lentus and Uplands; a calf takes a parent's.</li>
 * </ul>
 */
public class Camarasaurus extends SauropodDinosaur implements CalfRing.Holder {

    /** Renderer scale (the sauropods' true scale): ~18 blocks from nose to tail tip. */
    public static final float CAMARA_MODEL_SCALE = 1.85F;
    public static final String[] VARIANT_NAMES = {"evolution", "supremus", "lentus", "uplands"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_camarasaurus.py and
     * CamaraHarness's head positions).
     */
    private static final SauropodBody BODY = new SauropodBody(2.4F, 5.6F, 6.8F, 8.9F, 5.6F, 5.3F, 10.0F,
            -1.85F, 4.0F, -3.0F, 4.4F, 6.6F, 2.4F, 2.0F, 1.5F, 1.8F, 0.58F);
    /** How long a migration may last (ticks) before the herd gives up and settles where it is. */
    private static final int MIGRATION_TICKS = 6000;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/camarasaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/camarasaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private CalfRing ring;
    // ---- the migration
    private int migrateCooldown;
    @Nullable
    private Vec3 migrateTo;
    @Nullable
    private Camarasaurus migrateLeader;
    @Nullable
    private Camarasaurus ahead;
    private int migrateTicks;
    private int migrateAge;
    private int contactCooldown = 200;
    // ---- a lost calf's bleat
    private int bleatCooldown = 200;

    public Camarasaurus(EntityType<? extends Camarasaurus> type, Level level) {
        super(type, level);
        this.xpReward = 90;
        this.migrateCooldown = 6000 + this.random.nextInt(18000);
    }

    public static AttributeSupplier.Builder createCamarasaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 240.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 13.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Camarasaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isRearing() ? name + " (reared up)" : name;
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
        return CAMARA_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** Its neck is carried up at ~45 degrees: a little less bend than a Brachiosaurus' takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 2.4F;
    }

    /** No arms to swipe with: it fights with its tail and its weight. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.1F;
    }

    /** Big herds. */
    @Override
    public int maxHerdSize() {
        return 12;
    }

    // =========================================================================== feeding: spoon teeth, a tough diet

    /** A mid-height browser: the leaves up to its head's highest reach standing - it doesn't rear up to browse. */
    @Override
    public int browseReach() {
        return Math.max(1, Mth.floor(this.body().highU() * (this.isBaby() ? this.babyFactor() : 1.0F)));
    }

    /** Hand food: leaves and the usual plants - and the tough fare only it eats (twigs, cacti, dead bushes, cane...). */
    @Override
    public boolean isFood(ItemStack stack) {
        if (super.isFood(stack)) return true;
        return IndominusConfig.camaraToughDiet() && (stack.is(Items.STICK) || stack.is(Items.CACTUS) || stack.is(Items.DEAD_BUSH)
                || stack.is(Items.BAMBOO) || stack.is(Items.SUGAR_CANE) || stack.is(Items.VINE) || stack.is(Items.AZALEA)
                || stack.is(Items.FLOWERING_AZALEA) || stack.is(ItemTags.SAPLINGS));
    }

    /** The coarse plants the other plant-eaters leave: its spoon teeth crop them. */
    @Override
    public int extraPlantAppeal(BlockState state) {
        if (!IndominusConfig.camaraToughDiet()) return 0;
        if (state.is(Blocks.FLOWERING_AZALEA) || state.is(Blocks.AZALEA)) return 7;
        if (state.is(Blocks.BAMBOO) || state.is(Blocks.SUGAR_CANE) || state.is(Blocks.DEAD_BUSH)) return 6;
        if (state.is(Blocks.CACTUS) || state.is(Blocks.VINE)) return 5;
        if (state.is(BlockTags.SAPLINGS)) return 4;
        if (state.getBlock() instanceof SweetBerryBushBlock) return 4;                     // (unripe: the thorny bush itself)
        return 0;
    }

    /** Something tough just went down: its teeth grind it and it does it good (a little more healing). */
    @Override
    protected void onGrazed(BlockState plant) {
        if (this.extraPlantAppeal(plant) > 0 || plant.is(BlockTags.LEAVES)) {
            ModLog.debug("{} crops {} with its spoon teeth", ModLog.who(this), plant.getBlock());
            this.heal(2.0F);
        }
    }

    // =========================================================================== predators: closing ranks, the stomp

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new HideGoal(this));
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(5, new MigrateGoal(this));
    }

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.camaraCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
    }

    /** Facing a predator that keeps its distance: in the ring if there are calves. */
    @Override
    public void watch(LivingEntity predator) {
        if (IndominusConfig.camaraCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    /** In the ring it holds its place until the hunter breaches it. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    /** A calf in the ring stays in the middle instead of running. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    /**
     * Prey: its calves (unless hidden in the undergrowth); an adult only to the big hunters (a T. rex, an Allosaurus
     * pack - see Allosaurus#isPrey) when it is alone or badly hurt and the hunter is hungry.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isHidden() && predator.distanceTo(this) > 4.0D) return false;
        if (super.isQuarryFor(predator)) return true;
        if (this.isBaby() || predator.isHerbivore() || predator.isBaby() || !predator.isHungry()) return false;
        boolean weak = this.getHealth() < this.getMaxHealth() * 0.4F;
        return predator.getBbWidth() >= 2.0F && (weak || this.herdSize(24.0D) <= 1);
    }

    /** The heavy rear-up stomp: what its fore feet come down on is crushed - broken bones. */
    @Override
    protected void thud(float strength, @Nullable LivingEntity aimed) {
        float before = aimed != null ? aimed.getHealth() : 0.0F;
        super.thud(strength, aimed);
        if (aimed != null && aimed.isAlive() && aimed.getHealth() < before && IndominusConfig.camaraStompBreaksBones()) {
            ModLog.info("{} CRUSHES {} under its fore feet - broken bones", ModLog.who(this), ModLog.who(aimed));
            MobEffectInstance old = aimed.getEffect(ModEffects.BROKEN_BONE.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            aimed.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 300 + 100 * lvl, lvl), this);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, aimed.getX(), aimed.getY() + aimed.getBbHeight() * 0.5D, aimed.getZ(), 12, 0.4D, 0.3D, 0.4D, 0.1D);
            }
        }
    }

    // =========================================================================== hatchlings: hidden in the undergrowth

    /** Undergrowth here: tall grass, ferns, bushes, leaves round a hatchling's body. */
    public boolean coverAt(BlockPos pos) {
        BlockState at = this.level().getBlockState(pos);
        BlockState up = this.level().getBlockState(pos.above());
        return at.getBlock() instanceof BushBlock || at.is(BlockTags.LEAVES) || up.getBlock() instanceof BushBlock || up.is(BlockTags.LEAVES);
    }

    /** A hatchling keeping still in the undergrowth. */
    public boolean isHidden() {
        return this.isBaby() && IndominusConfig.camaraHatchlingsHide() && this.isAlive()
                && this.getDeltaMovement().horizontalDistanceSqr() < 0.003D && this.coverAt(this.blockPosition());
    }

    /** Hidden in the undergrowth, it is very hard to see (every hunter's eyes in the mod use this). */
    @Override
    public double getVisibilityPercent(@Nullable Entity looker) {
        double v = super.getVisibilityPercent(looker);
        return this.isHidden() ? v * 0.12D : v;
    }

    /** Frozen in cover it makes no more movement than a sneaking player. */
    @Override
    public boolean isSteppingCarefully() {
        return this.isHidden() || super.isSteppingCarefully();
    }

    /** A hunter near it (cheap scan): the moment to hide. */
    @Nullable
    private LivingEntity hunterNear(double range) {
        for (IndominusRex r : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(range, 6.0D, range),
                r -> r.isAlive() && !r.isHerbivore() && !r.isBaby())) {
            return r;
        }
        return null;
    }

    private boolean adultsNear(double range) {
        return !this.level().getEntitiesOfClass(Camarasaurus.class, this.getBoundingBox().inflate(range), c -> this.isSameSpecies(c) && c.isAlive() && !c.isBaby()).isEmpty();
    }

    /** A calf alone: it bleats; the nearest adult that can answers with a contact call and comes for it. */
    private void tickBleat() {
        if (!this.isBaby() || --this.bleatCooldown > 0) return;
        this.bleatCooldown = 160 + this.random.nextInt(120);
        if (this.isHidden() || this.isFleeing() || this.adultsNear(20.0D)) return;
        this.playSound(this.calfSound(), 1.0F, 1.0F + this.random.nextFloat() * 0.1F);
        Camarasaurus best = null;
        double bestD = 64.0D * 64.0D;
        for (Camarasaurus c : this.level().getEntitiesOfClass(Camarasaurus.class, this.getBoundingBox().inflate(64.0D, 16.0D, 64.0D),
                c -> this.isSameSpecies(c) && c.isAlive() && !c.isBaby() && c.getTarget() == null && !c.isMigrating() && !c.isSleeping())) {
            double d = c.distanceToSqr(this);
            if (d < bestD) {
                bestD = d;
                best = c;
            }
        }
        if (best != null) {
            ModLog.info("{} bleats for the herd - {} answers and comes", ModLog.who(this), ModLog.who(best));
            best.playSound(best.contactSound(), 3.0F, 0.95F + best.random.nextFloat() * 0.1F);
            best.getNavigation().moveTo(this, SPEED_WALK);
        }
    }

    /** A calf in danger runs into the undergrowth (tall grass, ferns, bushes) and freezes there until the danger is gone. */
    static final class HideGoal extends Goal {
        private final Camarasaurus rex;
        @Nullable
        private BlockPos cover;
        private int ticks;
        private int cooldown;
        private int check;

        HideGoal(Camarasaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || !IndominusConfig.camaraHatchlingsHide() || this.rex.isSleeping()) return false;
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (--this.check > 0) return false;
            this.check = 10;
            if (!this.rex.isFleeing() && this.rex.hunterNear(20.0D) == null) return false;
            if (IndominusConfig.camaraCalfRing() && this.rex.adultsNear(12.0D)) return false;   // (the herd rings it instead)
            this.cover = this.rex.coverAt(this.rex.blockPosition()) ? this.rex.blockPosition() : this.findCover();
            if (this.cover == null) this.cooldown = 60;
            return this.cover != null;
        }

        @Nullable
        private BlockPos findCover() {
            BlockPos o = this.rex.blockPosition();
            LivingEntity from = this.rex.getRunningFrom() != null ? this.rex.getRunningFrom() : this.rex.hunterNear(20.0D);
            BlockPos best = null;
            double bestScore = Double.MAX_VALUE;
            for (int i = 0; i < 40; i++) {
                int x = o.getX() + this.rex.getRandom().nextInt(21) - 10;
                int z = o.getZ() + this.rex.getRandom().nextInt(21) - 10;
                int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(y - o.getY()) > 3) continue;
                BlockPos p = new BlockPos(x, y, z);
                if (!this.rex.coverAt(p) || this.rex.level().getBlockState(p).isSuffocating(this.rex.level(), p)) continue;
                double score = p.distSqr(o);
                if (from != null && from.distanceToSqr(Vec3.atCenterOf(p)) < from.distanceToSqr(this.rex)) score += 400.0D;   // not toward it
                if (score < bestScore) {
                    bestScore = score;
                    best = p;
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            BlockPos c = this.cover;
            if (c != null && !c.equals(this.rex.blockPosition())) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, SPEED_RUN);
                ModLog.info("{} runs into the undergrowth to hide", ModLog.who(this.rex));
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.cover != null && this.ticks < 600 && this.rex.isAlive() && this.rex.isBaby()
                    && (this.ticks < 80 || this.rex.isFleeing() || this.rex.hunterNear(24.0D) != null);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos c = this.cover;
            if (c == null) return;
            if (this.rex.blockPosition().distSqr(c) <= 1.0D || this.rex.coverAt(this.rex.blockPosition()) && this.ticks > 10) {
                this.rex.getNavigation().stop();                          // in cover: freeze
                this.rex.setDeltaMovement(this.rex.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
            } else if (this.ticks % 20 == 0) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, SPEED_RUN);
            }
        }

        @Override
        public void stop() {
            this.cover = null;
            this.cooldown = 100;
        }
    }

    // =========================================================================== the migration (a column on the march)

    public boolean isMigrating() {
        return this.migrateTicks > 0 && this.migrateTo != null;
    }

    /** Joins the herd's trek: where to, behind whom. */
    void joinMigration(Camarasaurus leader, @Nullable Camarasaurus inFront, Vec3 to) {
        this.migrateLeader = leader;
        this.ahead = inFront;
        this.migrateTo = to;
        this.migrateTicks = MIGRATION_TICKS;
        this.migrateAge = 0;
        this.contactCooldown = 60 + this.random.nextInt(200);
        if (this.getBehaviourState() == IndominusState.FEED || this.getBehaviourState() == IndominusState.DRINK) {
            this.setBehaviourState(IndominusState.IDLE);
        }
    }

    void endMigration() {
        if (this.migrateTo != null) ModLog.debug("{} ends its migration", ModLog.who(this));
        this.migrateTo = null;
        this.migrateLeader = null;
        this.ahead = null;
        this.migrateTicks = 0;
        this.migrateCooldown = Math.max(this.migrateCooldown, 24000 + this.random.nextInt(24000));
    }

    /** The leader sets off: a far point in a random direction; the herd falls in behind it, the calves in the middle. */
    private void startMigration() {
        Vec3 dir = null;
        for (int i = 0; i < 8 && dir == null; i++) {
            double a = this.random.nextDouble() * Mth.TWO_PI;
            Vec3 d = new Vec3(Math.cos(a), 0.0D, Math.sin(a));
            Vec3 first = this.position().add(d.scale(20.0D));
            if (this.level().hasChunkAt(BlockPos.containing(first))) dir = d;
        }
        if (dir == null) {
            this.migrateCooldown = 2400;
            return;
        }
        Vec3 to = this.position().add(dir.scale(96.0D + this.random.nextInt(96)));
        List<Camarasaurus> herd = this.level().getEntitiesOfClass(Camarasaurus.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                h -> h != this && this.isSameSpecies(h) && h.isAlive() && !h.isMigrating() && h.getTarget() == null && !h.isFleeing());
        herd.sort((p, q) -> Double.compare(p.distanceToSqr(this), q.distanceToSqr(this)));
        List<Camarasaurus> adults = new ArrayList<>();
        List<Camarasaurus> calves = new ArrayList<>();
        for (Camarasaurus h : herd) (h.isBaby() ? calves : adults).add(h);
        if (adults.isEmpty()) {                                                   // (a herd, not a lone wanderer)
            this.migrateCooldown = 6000;
            return;
        }
        List<Camarasaurus> column = new ArrayList<>(adults.subList(0, (adults.size() + 1) / 2));
        column.addAll(calves);                                                    // the calves in the middle
        column.addAll(adults.subList((adults.size() + 1) / 2, adults.size()));
        this.joinMigration(this, null, to);
        Camarasaurus prev = this;
        for (Camarasaurus h : column) {
            h.joinMigration(this, prev, to);
            prev = h;
        }
        ModLog.info("{} trumpets and leads the herd off on a MIGRATION toward {} - a column of {}", ModLog.who(this), ModLog.pos(to), column.size() + 1);
        this.sing(false, 0.95F);                                                  // (the herd answers)
    }

    private void tickMigration() {
        if (this.migrateCooldown > 0) this.migrateCooldown--;
        if (this.isMigrating()) {
            if (++this.migrateAge > MIGRATION_TICKS * 3) {
                this.endMigration();
                return;
            }
            Camarasaurus lead = this.migrateLeader;
            if (lead != this && (lead == null || !lead.isAlive() || !lead.isMigrating())) {
                this.endMigration();
                return;
            }
            // contact calls along the column (a calf peeps)
            if (--this.contactCooldown <= 0 && !this.isActionLocked()) {
                this.contactCooldown = 600 + this.random.nextInt(600);             // (one at a time along the column: VoiceGate's herd hush)
                if (!com.prehistoricreborn.entity.sound.VoiceGate.herdHushed(this)) {
                    this.playSound(this.isBaby() ? this.calfSound() : this.contactSound(),
                            this.isBaby() ? 0.9F : 1.6F, 0.92F + this.random.nextFloat() * 0.16F);
                }
            }
            return;
        }
        if (this.migrateCooldown > 0 || this.isBaby() || !IndominusConfig.camaraMigration() || this.getTarget() != null || this.isFleeing()
                || this.isSleeping() || this.getBehaviourState() != IndominusState.IDLE || this.getNestPos() != null || this.isRearing()
                || this.getHerdLeader() != null) {
            return;
        }
        this.startMigration();
    }

    /** Is a member of its column far behind (the leader waits for it)? */
    private boolean straggler() {
        for (Camarasaurus c : this.level().getEntitiesOfClass(Camarasaurus.class, this.getBoundingBox().inflate(72.0D, 24.0D, 72.0D),
                c -> c != this && c.isAlive() && c.migrateLeader == this)) {
            if (c.distanceToSqr(this) > 40.0D * 40.0D) return true;
        }
        return false;
    }

    /**
     * The march. The leader walks toward the far point in steps of ~20 blocks (waiting for stragglers, turning aside if
     * it gets stuck, giving up when it can't go on); every other one follows the one in front of it, a few blocks behind
     * its tail - a single-file column across the land.
     */
    static final class MigrateGoal extends Goal {
        private final Camarasaurus rex;
        private int repath;
        private int progressCheck;
        private double lastDist;
        private int stuck;
        private int waited;

        MigrateGoal(Camarasaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.rex.isMigrating() && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isRearing()
                    && !this.rex.isSleeping() && !this.rex.isActionLocked()
                    && (this.rex.getBehaviourState() == IndominusState.IDLE || this.rex.getBehaviourState() == IndominusState.ALERT);
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.repath = 0;
            this.progressCheck = 200;
            this.lastDist = Double.MAX_VALUE;
            this.stuck = 0;
            this.waited = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (--this.rex.migrateTicks <= 0) {
                this.rex.endMigration();
                return;
            }
            if (this.rex.migrateLeader == this.rex) this.lead();
            else this.follow();
        }

        private void lead() {
            Vec3 to = this.rex.migrateTo;
            if (to == null) return;
            Vec3 here = this.rex.position();
            Vec3 flat = new Vec3(to.x - here.x, 0.0D, to.z - here.z);
            double dist = flat.length();
            if (dist < 10.0D) {
                ModLog.info("{} reaches the end of the migration - the herd settles", ModLog.who(this.rex));
                this.rex.sing(false, 1.0F);
                this.rex.endMigration();
                return;
            }
            // not getting any closer: turn aside, and after a few tries give up where it is
            if (--this.progressCheck <= 0) {
                this.progressCheck = 200;
                if (dist > this.lastDist - 3.0D && ++this.stuck >= 2) {
                    if (this.stuck >= 5) {
                        ModLog.info("{} can't go on - the migration ends here", ModLog.who(this.rex));
                        this.rex.endMigration();
                        return;
                    }
                    double a = Math.atan2(flat.z, flat.x) + (this.rex.getRandom().nextBoolean() ? 1.0D : -1.0D) * (0.8D + this.rex.getRandom().nextDouble() * 0.8D);
                    this.rex.migrateTo = here.add(Math.cos(a) * dist, 0.0D, Math.sin(a) * dist);
                    ModLog.debug("{} turns aside on the migration", ModLog.who(this.rex));
                }
                this.lastDist = dist;
            }
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 40;
            if (this.waited < 400 && this.rex.straggler()) {                        // the column has strung out: wait
                this.waited += 40;
                this.rex.getNavigation().stop();
                this.progressCheck = 200;
                return;
            }
            this.waited = 0;
            Vec3 step = here.add(flat.scale(Math.min(dist, 20.0D) / dist));
            BlockPos bp = BlockPos.containing(step);
            if (!this.rex.level().hasChunkAt(bp)) {
                this.rex.endMigration();
                return;
            }
            int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bp.getX(), bp.getZ());
            if (!this.rex.getNavigation().moveTo(step.x, y, step.z, SPEED_WALK)) this.repath = 10;
        }

        private void follow() {
            Camarasaurus a = this.rex.ahead;
            if (a == null || !a.isAlive() || !a.isMigrating()) a = this.rex.migrateLeader;
            if (a == null || !a.isAlive()) return;
            float yaw = a.yBodyRot * Mth.DEG_TO_RAD;
            double gap = a.getBbWidth() * 0.5D + this.rex.getBbWidth() * 0.5D + (a.isBaby() || this.rex.isBaby() ? 2.0D : 5.0D);
            Vec3 spot = a.position().add(Mth.sin(yaw) * gap, 0.0D, -Mth.cos(yaw) * gap);   // behind its tail
            double d = this.rex.position().distanceToSqr(spot.x, this.rex.getY(), spot.z);
            if (d < 2.5D * 2.5D) {
                this.rex.getNavigation().stop();
                return;
            }
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 10;
            this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, d > 20.0D * 20.0D ? SPEED_TROT : SPEED_WALK);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.calfRing().tick();
        this.tickMigration();
        this.tickBleat();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MigrateCooldown", this.migrateCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MigrateCooldown")) this.migrateCooldown = tag.getInt("MigrateCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.camaraNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.camaraMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.camaraAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.camaraArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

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
        int colours = mate instanceof Camarasaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CAMARASAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Camarasaurus baby = ModEntities.CAMARASAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Camarasaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkCamarasaurusSpawnRules(EntityType<Camarasaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Camarasaurus recordings)

    /** The calf's bleat (a cousin built on it has its own). */
    protected SoundEvent calfSound() {
        return ModSounds.CAMARA_CALF.get();
    }

    /** The soft contact call on the march (a cousin built on it has its own). */
    protected SoundEvent contactSound() {
        return ModSounds.CAMARA_CONTACT.get();
    }

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.CAMARA_CALF.get() : ModSounds.CAMARA_CALL.get();
    }

    /** It doesn't sneeze (that is the Brachiosaurus). */
    @Override
    @Nullable
    protected SoundEvent sneezeSound() {
        return null;
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.CAMARA_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.CAMARA_CALF.get() : ModSounds.CAMARA_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.CAMARA_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.CAMARA_CALF.get() : ModSounds.CAMARA_THREAT.get();
            case STOMP, STAGGER -> ModSounds.CAMARA_STEP.get();
            case CHIRP -> ModSounds.CAMARA_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.CAMARA_CALF.get() : ModSounds.CAMARA_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case HISS, SNARL, RUMBLE -> 2.2F;
            default -> super.volumeFor(action);
        };
    }

    /** A bellow, not a predator's roar: it doesn't freeze players. */
    @Override
    protected boolean roarShakesPlayers() {
        return false;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.CAMARA_RUMBLE.get();
    }

    @Override
    protected float softAmbientShare() {
        return 0.5F;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isHidden()) return null;                                       // (a hiding calf keeps quiet)
        if (this.isBaby()) return ModSounds.CAMARA_CALF.get();
        return this.random.nextInt(3) == 0 ? ModSounds.CAMARA_CONTACT.get() : ModSounds.CAMARA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAMARA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAMARA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 3.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CAMARA_STEP.get();
    }

    /** Client, on each footfall: an adult's steps shake the ground a little for anyone close by. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        if (this.level().isClientSide() && !this.isBaby()) SauropodDinosaur.thudListener.accept(this, 0.15F + 0.15F * strength);
        return this.footstepSound();
    }
}
