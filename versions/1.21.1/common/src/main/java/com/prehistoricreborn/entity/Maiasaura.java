package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.MaiasauraEggBlock;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.entity.herbivore.HadrosaurSentinel;
import com.prehistoricreborn.entity.herbivore.HerbivoreGrazeGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreMigrationGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Maiasaura peeblesorum, the "good mother lizard" of the Two Medicine Formation, Montana (Horner & Makela 1979) - a
 * ~9 m duck-bill with a short, solid crest between the eyes, on the shared hadrosaur brain ({@link HadrosaurDinosaur}:
 * grazing, herds, the alarm call, the stampede, fighting back with tail, kick and rearing strike) and the hadrosaur
 * rig (HadrosaurModel: on four legs to graze, on two to run). Its own - what Egg Mountain showed:
 * <ul>
 *   <li><b>Nesting colonies</b>: a female lays her clutch a few blocks from the other Maiasaura nests nearby (the
 *       nests were about an adult's length apart, like a seabird colony); she builds the nest - a mound of earth
 *       (coarse dirt) under the eggs, covered with plants (moss carpet) whose rotting warmth incubates them (eggs under
 *       it hatch faster: {@link MaiasauraEggBlock}); 2-3 hatchlings come out of each clutch.</li>
 *   <li><b>Nestlings</b>: the hatchlings could not walk far (their leg joints were not yet formed) and STAY IN THE NEST
 *       for the first {@link IndominusConfig#maiaNestlingTicks() few minutes}, begging when an adult comes near; an
 *       orphan that gets really hungry forages for itself.</li>
 *   <li><b>Fed by the adults</b> (their worn teeth): a grown one with nests to tend carries mouthfuls back from grazing
 *       and brings them to a begging nestling - head down, the food dropped in front of it (the poser's feeding
 *       pose): the nestling eats, heals and grows a little (they grew from ~41 cm to ~1.5 m in their first year).</li>
 *   <li><b>Standing guard</b>: adults with eggs or nestlings stay by the colony, rear up on their hind legs to watch
 *       (HadrosaurSentinel) when something comes near, and STAND THEIR GROUND (SoundResponse STAND_GROUND) - a hunter
 *       coming for the nests is fought, not fled.</li>
 *   <li><b>The colony mobs egg thieves</b>: an Oviraptor, a Troodon, a fox or a small hunter among the nests, a player
 *       who breaks an egg or hurts a nestling - the honking threat call, and every grown Maiasaura near goes for it.</li>
 *   <li><b>Huge migrating herds</b> (bonebeds of thousands): with no nests to tend, herds of three or more migrate
 *       ({@link HerbivoreMigrationGoal}) and join other duck-bills' herds.</li>
 *   <li>Males settle rivalries in shoving contests (the brow crest; Jurassic World Evolution's head-butting).</li>
 *   <li>Four colour schemes - Evolution (Jurassic World Evolution's brown, white-striped, white-headed animal), Egg
 *       Mountain, Two Medicine and Teton; a calf takes a parent's.</li>
 * </ul>
 */
public class Maiasaura extends HadrosaurDinosaur implements HadrosaurSentinel, HerbivoreMigrationGoal.Migrant {

    /** Renderer scale: ~10.5 blocks from the bill to the tail tip, ~2.6 blocks at the hip. */
    public static final float MAIA_MODEL_SCALE = 0.86F;
    public static final String[] VARIANT_NAMES = {"evolution", "egg_mountain", "two_medicine", "teton"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Synced flags (the model, the poser and Jade read them on the client). */
    private static final EntityDataAccessor<Integer> DATA_MAIA = SynchedEntityData.defineId(Maiasaura.class, EntityDataSerializers.INT);
    private static final int F_STAND = 1, F_FEEDING = 2, F_NESTLING = 4, F_GUARDING = 8, F_CARRYING = 16, F_MOBBING = 32, F_MIGRATING = 64;
    /** How far from its nest the colony's guard keeps, and the colony's reach for thieves (blocks). */
    private static final double GUARD_RADIUS = 14.0D;
    private static final double COLONY_RADIUS = 22.0D;
    private static final int MAX_FOOD = 3;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/maiasaura/" + VARIANT_NAMES[i];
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

    // ---- a nestling (server)
    @Nullable
    private BlockPos homeNest;
    // ---- a parent (server)
    private int food;
    @Nullable
    private BlockPos colony;
    private int colonyCheck;
    private int standTicks;
    private int mobCooldown;
    @Nullable
    private LivingEntity mobbing;
    private long mobUntil;
    private boolean soundingThreat;
    private int feedingTicks;
    // ---- migration (server)
    @Nullable
    private BlockPos migrationTarget;
    private float migrationHeading;
    private int migrationCooldown = 24000;
    // ---- client smoothing
    private float standO, stand, feedO, feed;

    public Maiasaura(EntityType<? extends Maiasaura> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.migrationHeading = level.getRandom().nextFloat() * 360.0F - 180.0F;
        // the deep head on its thick neck, the deep tail (adult offsets at the Indominus' scale)
        this.placePart("head", 5.0F, 3.2F);
        this.placePart("neck", 3.4F, 2.2F);
        this.placePart("tail_base", -2.3F, 3.0F);
        this.placePart("tail_mid", -4.6F, 3.1F);
        this.placePart("tail_tip", -7.0F, 3.2F);
    }

    public static AttributeSupplier.Builder createMaiasauraAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.55D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MAIA, 0);
    }

    private boolean flag(int f) {
        return (this.entityData.get(DATA_MAIA) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        int v = this.entityData.get(DATA_MAIA);
        int n = on ? v | f : v & ~f;
        if (n != v) this.entityData.set(DATA_MAIA, n);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Maiasaura";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFleeing()) return name + (this.isExhausted() ? " (exhausted)" : " (stampeding)");
        if (this.isNestling()) return name + " (nestling)";
        if (this.isMobbing()) return name + " (mobbing)";
        if (this.isFeedingYoung()) return name + " (feeding the young)";
        if (this.isGuardingNests()) return name + " (guarding the nests)";
        if (this.isMigrating()) return name + " (migrating)";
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
        return MAIA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== config & herd

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.maiaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.maiaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.maiaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.maiaArmor();
    }

    /** The huge herds of the bonebeds. */
    @Override
    public int maxHerdSize() {
        return 24;
    }

    @Override
    public double herdRadius() {
        return 20.0D;
    }

    /** Males shove each other with their brow crests in the breeding season. */
    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    // =========================================================================== state (synced flags)

    /** A hatchling still in its nest (fed by the adults). */
    public boolean isNestling() {
        return this.flag(F_NESTLING);
    }

    /** A grown one with eggs or nestlings in the colony to look after. */
    public boolean isGuardingNests() {
        return this.flag(F_GUARDING);
    }

    public boolean isCarryingFood() {
        return this.flag(F_CARRYING);
    }

    public boolean isFeedingYoung() {
        return this.flag(F_FEEDING);
    }

    public boolean isMobbing() {
        return this.flag(F_MOBBING);
    }

    public boolean isMigrating() {
        return this.level().isClientSide() ? this.flag(F_MIGRATING) : this.migrationTarget != null;
    }

    /** Up on its hind legs to watch the colony (the hadrosaur rig rises through HadrosaurSentinel). */
    @Override
    public float sentinelStand(float partialTick) {
        return Mth.lerp(partialTick, this.standO, this.stand);
    }

    /** 0..1: the head-down feeding of a nestling (MaiasauraPoser). */
    public float feedYoung(float partialTick) {
        return Mth.lerp(partialTick, this.feedO, this.feed);
    }

    /** Just hatched in this nest: it stays here as a nestling. */
    public void setHomeNest(@Nullable BlockPos pos) {
        this.homeNest = pos;
    }

    private boolean stillNestling() {
        return this.isBaby() && this.homeNest != null && IndominusConfig.maiaNestlingTicks() > 0
                && this.getAge() < -24000 + IndominusConfig.maiaNestlingTicks();
    }

    private void updateColony() {
        if (--this.colonyCheck > 0) return;
        this.colonyCheck = 40 + this.random.nextInt(10);
        BlockPos found = null;
        if (!this.isBaby() && (IndominusConfig.maiaNestDefence() || IndominusConfig.maiaParentFeeding() || IndominusConfig.maiaColonyMobbing())) {
            BlockPos own = this.getNestPos();
            if (own != null && isMaiaEgg(this.level(), own)) {
                found = own;
            } else {
                double best = Double.MAX_VALUE;
                for (Maiasaura m : this.level().getEntitiesOfClass(Maiasaura.class, this.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                        m -> m != this && m.isAlive())) {
                    BlockPos p = m.isBaby() ? (m.stillNestling() ? m.homeNest : null)
                            : m.getNestPos() != null && isMaiaEgg(this.level(), m.getNestPos()) ? m.getNestPos() : null;
                    if (p == null) continue;
                    double d = this.distanceToSqr(Vec3.atCenterOf(p));
                    if (d < best) {
                        best = d;
                        found = p;
                    }
                }
            }
        }
        if (found != null && this.colony == null) ModLog.debug("{} takes up its watch over the colony at {}", ModLog.who(this), found.toShortString());
        this.colony = found;
        this.setFlag(F_GUARDING, found != null);
    }

    static boolean isMaiaEgg(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof MaiasauraEggBlock;
    }

    /** The colony's nestlings near a point. */
    private List<Maiasaura> nestlingsNear(Vec3 at, double r) {
        return this.level().getEntitiesOfClass(Maiasaura.class, new net.minecraft.world.phys.AABB(at, at).inflate(r, 8.0D, r),
                m -> m.isAlive() && m.stillNestling());
    }

    // =========================================================================== standing its ground at the nests

    /** Tending eggs or nestlings it faces a sound (STAND_GROUND); otherwise a duck-bill runs (PREY_FLEE). */
    @Override
    public com.prehistoricreborn.entity.sound.SoundResponse soundResponse() {
        com.prehistoricreborn.entity.sound.SoundResponse base = super.soundResponse();
        if (base == com.prehistoricreborn.entity.sound.SoundResponse.PREY_FLEE && IndominusConfig.maiaNestDefence() && !this.isBaby()
                && this.colony != null) {
            return com.prehistoricreborn.entity.sound.SoundResponse.STAND_GROUND;
        }
        return base;
    }

    /**
     * A nestling can't run (it stays in the nest; the adults defend it). A grown one with nests to tend stands its
     * ground: a hunter coming close to the nests is fought, one further off faced in a threat display.
     */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.level().isClientSide()) return;
        if (this.isBaby() && this.stillNestling()) {
            if (this.isSleeping()) this.wakeUp();
            return;
        }
        if (!this.isBaby() && this.colony != null && IndominusConfig.maiaNestDefence() && predator.isAlive()
                && this.getHealth() > this.getMaxHealth() * 0.4F && !this.isLethargic()) {
            Vec3 nest = Vec3.atCenterOf(this.colony);
            double d = predator.position().distanceTo(nest);
            if (d < COLONY_RADIUS) {
                this.standTicks = Math.max(this.standTicks, 60);
                if (d < GUARD_RADIUS || this.isEnemy(predator)) {
                    this.engage(predator, 900);
                } else {
                    this.watch(predator);
                }
                return;
            }
        }
        super.fleeFrom(predator, ticks);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isBaby() && source.getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof Maiasaura)) {
            colonyAlarm((ServerLevel) this.level(), this.blockPosition(), attacker);       // a nestling cries: the colony comes
        }
        return r;
    }

    // =========================================================================== the colony mobs egg thieves

    /** An egg thief among the nests: an Oviraptor, a Troodon, a fox, a small hunter (not a tamed pet). */
    private boolean isEggThief(LivingEntity e) {
        if (!e.isAlive() || e instanceof Maiasaura || e instanceof Player) return false;
        if (e instanceof OwnableEntity o && o.getOwnerUUID() != null) return false;
        if (e instanceof Oviraptor || e instanceof Fox) return true;
        if ("troodon".equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath())) return true;
        if (e instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby()) {
            return e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.35F;
        }
        return false;
    }

    private void watchColony() {
        if (this.colony == null || !IndominusConfig.maiaColonyMobbing() || this.isBaby() || this.mobCooldown > 0
                || this.tickCount % 10 != (this.getId() & 7)) return;
        Vec3 nest = Vec3.atCenterOf(this.colony);
        LivingEntity thief = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(nest, nest).inflate(COLONY_RADIUS * 0.75D, 6.0D, COLONY_RADIUS * 0.75D), this::isEggThief)) {
            double d = e.distanceToSqr(nest);
            if (d < best && (d < 10.0D * 10.0D || this.hasLineOfSight(e))) {
                best = d;
                thief = e;
            }
        }
        // a nestling of the colony hurt lately: whoever did it
        if (thief == null) {
            for (Maiasaura chick : this.nestlingsNear(nest, COLONY_RADIUS)) {
                LivingEntity a = chick.getLastHurtByMob();
                if (a != null && a.isAlive() && !(a instanceof Maiasaura) && chick.tickCount - chick.getLastHurtByMobTimestamp() < 100) {
                    thief = a;
                    break;
                }
            }
        }
        if (thief != null) this.mob(thief);
    }

    /** The honking threat call: every grown Maiasaura of the colony goes for the thief. */
    private void mob(LivingEntity thief) {
        if (this.level().isClientSide()) return;
        this.mobCooldown = 100;
        this.standTicks = Math.max(this.standTicks, 50);
        ModLog.info("{} honks the THREAT call: the colony MOBS {}", ModLog.who(this), ModLog.who(thief));
        if (!this.isActionLocked() && this.onGround()) {
            this.soundingThreat = true;
            this.playAction(IndominusAction.ROAR);
            this.soundingThreat = false;
        } else {
            this.playSound(ModSounds.MAIA_THREAT.get(), 4.0F, this.getVoicePitch());
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() + 0.5D, this.getZ(), 2, 0.4D, 0.2D, 0.4D, 0.0D);
        }
        long until = this.level().getGameTime() + 300;
        for (Maiasaura m : this.level().getEntitiesOfClass(Maiasaura.class, this.getBoundingBox().inflate(28.0D, 8.0D, 28.0D),
                m -> m.isAlive() && !m.isBaby() && m.getHealth() >= m.getMaxHealth() * 0.3F)) {
            m.mobbing = thief;
            m.mobUntil = until;
            m.mobCooldown = Math.max(m.mobCooldown, 60);
            m.engage(thief, 600);
        }
    }

    /**
     * Someone broke an egg of the colony (MaiasauraEggBlock) or hurt a nestling: the grown Maiasaura near go for them
     * (creative / spectator players and the animals' friend excepted).
     */
    public static void colonyAlarm(ServerLevel level, BlockPos at, LivingEntity culprit) {
        if (!IndominusConfig.maiaColonyMobbing() || culprit instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        Maiasaura caller = null;
        double best = Double.MAX_VALUE;
        for (Maiasaura m : level.getEntitiesOfClass(Maiasaura.class, new net.minecraft.world.phys.AABB(at).inflate(32.0D, 10.0D, 32.0D),
                m -> m.isAlive() && !m.isBaby() && !m.isFriend(culprit))) {
            double d = m.distanceToSqr(Vec3.atCenterOf(at));
            if (d < best) {
                best = d;
                caller = m;
            }
        }
        if (caller != null) caller.mob(culprit);
    }

    // =========================================================================== nests: the colony, the mound, the clutch

    /** In a colony: a few blocks from the other Maiasaura nests nearby, never on top of one (else anywhere near). */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        if (IndominusConfig.maiaColonyNesting()) {
            List<BlockPos> nests = new ArrayList<>();
            for (Maiasaura m : level.getEntitiesOfClass(Maiasaura.class, this.getBoundingBox().inflate(48.0D, 10.0D, 48.0D),
                    m -> m != this && m.isAlive() && !m.isBaby())) {
                if (m.getNestPos() != null && isMaiaEgg(level, m.getNestPos())) nests.add(m.getNestPos());
            }
            if (!nests.isEmpty()) {
                RandomSource r = this.random;
                for (int i = 0; i < 48; i++) {
                    BlockPos c = nests.get(r.nextInt(nests.size()));
                    double a = r.nextDouble() * Math.PI * 2.0D, dist = 4.0D + r.nextDouble() * 3.0D;
                    BlockPos p = c.offset(Mth.floor(Math.cos(a) * dist), r.nextInt(3) - 1, Mth.floor(Math.sin(a) * dist));
                    if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
                    boolean clear = true;
                    for (BlockPos n : nests) clear &= n.distSqr(p) >= 3.5D * 3.5D;
                    if (clear) {
                        ModLog.info("{} nests in the COLONY ({} nests) at {}", ModLog.who(this), nests.size(), p.toShortString());
                        return p;
                    }
                }
            }
        }
        return super.findNestSpot(level);
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        super.spawnChildFromBreeding(level, mate);
        BlockPos nest = this.getNestPos();
        if (nest != null && isMaiaEgg(level, nest)) this.buildNest(level, nest);
    }

    /** The nest: a mound of earth under the eggs, plants heaped round them to rot and keep them warm. */
    private void buildNest(ServerLevel level, BlockPos egg) {
        if (!IndominusConfig.maiaBuildNests() || !IndominusConfig.smashBlocks() || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockState under = level.getBlockState(egg.below());
        if (under.is(BlockTags.DIRT) || under.is(Blocks.SAND) || under.is(Blocks.GRAVEL)) level.setBlock(egg.below(), Blocks.COARSE_DIRT.defaultBlockState(), 3);
        int placed = 0;
        for (Direction d : Direction.Plane.HORIZONTAL.shuffledCopy(this.random)) {
            BlockPos p = egg.relative(d);
            if (placed >= 3 || !level.isEmptyBlock(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
            level.setBlock(p, Blocks.MOSS_CARPET.defaultBlockState(), 3);
            placed++;
        }
        ModLog.info("{} builds its NEST at {} (a mound, {} heaps of plants)", ModLog.who(this), egg.toShortString(), placed);
    }

    // =========================================================================== feeding the young

    /** Grazing with nests to tend, it carries a mouthful back for the nestlings. */
    @Override
    protected void onGrazed(BlockState plant) {
        super.onGrazed(plant);
        if (!this.isBaby() && this.colony != null && IndominusConfig.maiaParentFeeding() && this.food < MAX_FOOD) {
            this.food++;
            this.setFlag(F_CARRYING, true);
        }
    }

    /** It also takes moss (the nest's plants) and sweet berries from the hand. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.MOSS_CARPET) || stack.is(Items.SWEET_BERRIES);
    }

    /** The food dropped in front of a nestling: it eats, heals and grows a little. */
    void deliverFood(Maiasaura chick) {
        if (this.food <= 0 || !(this.level() instanceof ServerLevel sl)) return;
        this.food--;
        this.setFlag(F_CARRYING, this.food > 0);
        Vec3 c = chick.position();
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(this.random.nextBoolean() ? Items.FERN : Items.SHORT_GRASS)),
                c.x, c.y + 0.3D, c.z, 10, 0.2D, 0.15D, 0.2D, 0.05D);
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + chick.getBbHeight() + 0.2D, c.z, 3, 0.25D, 0.15D, 0.25D, 0.0D);
        this.playSound(ModSounds.MAIA_FEED.get(), 1.4F, this.getVoicePitch());
        chick.onAte();
        chick.ageUp(15, false);                                    // (they grew fast: +300 ticks of growth a meal)
        if (!chick.isActionLocked()) chick.playAction(IndominusAction.CHEW);
        ModLog.info("{} FEEDS the nestling {}", ModLog.who(this), ModLog.who(chick));
    }

    /** An adult brings what it carries to a begging nestling of the colony. */
    static final class FeedYoungGoal extends Goal {
        private final Maiasaura rex;
        @Nullable
        private Maiasaura chick;
        private int ticks, feedAt, cooldown = 100;

        FeedYoungGoal(Maiasaura rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--this.cooldown > 0 || this.rex.food <= 0 || this.rex.isBaby() || this.rex.getTarget() != null || this.rex.isFleeing()
                    || this.rex.isActionLocked() || !IndominusConfig.maiaParentFeeding()) return false;
            IndominusState s = this.rex.getBehaviourState();
            if (s != IndominusState.IDLE && s != IndominusState.ALERT) return false;
            this.cooldown = 40;
            this.chick = null;
            double best = Double.MAX_VALUE;
            for (Maiasaura m : this.rex.nestlingsNear(this.rex.position(), 32.0D)) {
                if (!m.wantsFood()) continue;
                double d = this.rex.distanceToSqr(m);
                if (d < best) {
                    best = d;
                    this.chick = m;
                }
            }
            return this.chick != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.chick != null && this.chick.isAlive() && this.rex.food > 0 && this.rex.getTarget() == null && !this.rex.isFleeing()
                    && this.ticks < 400 && (this.feedAt == 0 || this.ticks < this.feedAt + 30);
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.feedAt = 0;
            this.rex.getNavigation().moveTo(this.chick, IndominusRex.SPEED_WALK);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            Maiasaura c = this.chick;
            if (c == null) return;
            this.rex.getLookControl().setLookAt(c, 30.0F, 40.0F);
            double reach = 2.0D + this.rex.getBbWidth() * 0.6D;
            if (this.feedAt == 0) {
                if (this.rex.distanceToSqr(c) < reach * reach) {
                    this.rex.getNavigation().stop();
                    this.rex.turnBodyToward(c.getX(), c.getZ(), 8.0F);
                    if (this.rex.isFacing(c.getX(), c.getZ(), 30.0F)) {
                        this.feedAt = this.ticks + 25;
                        this.rex.feedingTicks = 55;
                        this.rex.playSound(ModSounds.MAIA_FEED.get(), 1.2F, this.rex.getVoicePitch());
                    }
                } else if (this.ticks % 20 == 0) {
                    this.rex.getNavigation().moveTo(c, IndominusRex.SPEED_WALK);
                }
            } else {
                this.rex.getNavigation().stop();
                if (this.ticks == this.feedAt) this.rex.deliverFood(c);
            }
        }

        @Override
        public void stop() {
            this.chick = null;
            this.cooldown = 60 + this.rex.getRandom().nextInt(60);
            this.rex.getNavigation().stop();
        }
    }

    /** A grown one with nests to tend keeps close to the colony. */
    static final class StayByColonyGoal extends Goal {
        private final Maiasaura rex;

        StayByColonyGoal(Maiasaura rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            BlockPos c = this.rex.colony;
            return c != null && !this.rex.isBaby() && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isHungry()
                    && !this.rex.isThirsty() && this.rex.getBehaviourState() == IndominusState.IDLE
                    && this.rex.distanceToSqr(Vec3.atCenterOf(c)) > GUARD_RADIUS * GUARD_RADIUS;
        }

        @Override
        public boolean canContinueToUse() {
            BlockPos c = this.rex.colony;
            return c != null && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.getNavigation().isDone()
                    && this.rex.distanceToSqr(Vec3.atCenterOf(c)) > 6.0D * 6.0D;
        }

        @Override
        public void start() {
            BlockPos c = this.rex.colony;
            if (c != null) this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }
    }

    /** A nestling stays in its nest: back to it if it strays, a few shuffling steps about it otherwise. */
    static final class NestlingGoal extends Goal {
        private final Maiasaura rex;
        private int shuffleIn;

        NestlingGoal(Maiasaura rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.rex.stillNestling() && !this.rex.isHungry() && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            BlockPos h = this.rex.homeNest;
            if (h == null) return;
            Vec3 c = Vec3.atBottomCenterOf(h);
            if (this.rex.distanceToSqr(c) > 2.5D * 2.5D) {
                if (this.rex.getNavigation().isDone() || this.rex.tickCount % 20 == 0) {
                    this.rex.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK * 0.8D);
                }
            } else if (--this.shuffleIn <= 0) {
                this.shuffleIn = 80 + this.rex.getRandom().nextInt(160);
                double a = this.rex.getRandom().nextDouble() * Math.PI * 2.0D;
                this.rex.getNavigation().moveTo(c.x + Math.cos(a) * 1.2D, c.y, c.z + Math.sin(a) * 1.2D, IndominusRex.SPEED_WALK * 0.6D);
            }
        }
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a nestling doesn't graze (it is fed) - unless it is really hungry, an orphan
        this.goalSelector.removeAllGoals(g -> g.getClass() == HerbivoreGrazeGoal.class);
        this.goalSelector.addGoal(7, new HerbivoreGrazeGoal(this) {
            @Override
            public boolean canUse() {
                return (!Maiasaura.this.stillNestling() || Maiasaura.this.isHungry()) && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new NestlingGoal(this));
        this.goalSelector.addGoal(5, new FeedYoungGoal(this));
        this.goalSelector.addGoal(5, new StayByColonyGoal(this));
        this.goalSelector.addGoal(6, new HerbivoreMigrationGoal(this));
    }

    // =========================================================================== migration (HerbivoreMigrationGoal)

    @Override
    @Nullable
    public BlockPos migrationTarget() {
        return this.migrationTarget;
    }

    @Override
    public void setMigrationTarget(@Nullable BlockPos target) {
        this.migrationTarget = target;
    }

    @Override
    public float migrationHeading() {
        return this.migrationHeading;
    }

    @Override
    public void setMigrationHeading(float yaw) {
        this.migrationHeading = yaw;
    }

    /** Herds migrate - but not while they have nests to tend. */
    @Override
    public boolean migrates() {
        return IndominusConfig.maiaMigration() && this.colony == null;
    }

    @Override
    public int migrationInterval() {
        return IndominusConfig.maiaMigrationDays() * 24000;
    }

    @Override
    public int migrationDistance() {
        return IndominusConfig.maiaMigrationDistance();
    }

    @Override
    public int migrationCooldown() {
        return this.migrationCooldown;
    }

    @Override
    public void setMigrationCooldown(int ticks) {
        this.migrationCooldown = ticks;
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Maiasaura && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Maiasaura;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Maiasaura other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MAIASAURA_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Maiasaura baby = ModEntities.MAIASAURA.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Maiasaura m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMaiasauraSpawnRules(EntityType<Maiasaura> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== ticking & saving

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.standO = this.stand;
            this.stand += Mth.clamp((this.flag(F_STAND) && this.isAlive() ? 1.0F : 0.0F) - this.stand, -0.06F, 0.06F);
            this.feedO = this.feed;
            this.feed += Mth.clamp((this.flag(F_FEEDING) && this.isAlive() ? 1.0F : 0.0F) - this.feed, -0.1F, 0.1F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.mobCooldown > 0) this.mobCooldown--;
        if (this.mobbing != null && (!this.mobbing.isAlive() || this.level().getGameTime() > this.mobUntil)) this.mobbing = null;
        this.updateColony();
        this.watchColony();
        // up on its hind legs watching the colony: while something it watches / mobs is about, and on the ground
        if (this.standTicks > 0) this.standTicks--;
        boolean upright = this.standTicks > 0 && this.getTarget() == null && this.onGround() && !this.isInWater() && !this.isBaby();
        this.setFlag(F_STAND, upright);
        if (this.feedingTicks > 0) this.feedingTicks--;
        this.setFlag(F_FEEDING, this.feedingTicks > 0);
        this.setFlag(F_MOBBING, this.mobbing != null);
        this.setFlag(F_MIGRATING, this.migrationTarget != null);
        if (this.colony == null && this.food > 0 && this.tickCount % 200 == 0) this.food = 0;   // (no nests any more: it eats it)
        this.setFlag(F_CARRYING, this.food > 0);
        if (this.migrationTarget == null && this.migrationCooldown > 0) this.migrationCooldown--;
        // a nestling: in the nest until it can walk; it begs when an adult comes near
        if (this.isBaby()) {
            boolean n = this.stillNestling();
            this.setFlag(F_NESTLING, n);
            if (n && this.wantsFood() && this.tickCount % 70 == 0 && !this.isActionLocked()
                    && !this.level().getEntitiesOfClass(Maiasaura.class, this.getBoundingBox().inflate(8.0D), m -> !m.isBaby()).isEmpty()) {
                this.playAction(IndominusAction.CHIRP);                       // begging
            }
        } else {
            this.setFlag(F_NESTLING, false);
            this.homeNest = null;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.homeNest != null) {
            tag.putInt("HomeNestX", this.homeNest.getX());
            tag.putInt("HomeNestY", this.homeNest.getY());
            tag.putInt("HomeNestZ", this.homeNest.getZ());
        }
        tag.putInt("FoodCarried", this.food);
        if (this.migrationTarget != null) {
            tag.putInt("MigrateX", this.migrationTarget.getX());
            tag.putInt("MigrateY", this.migrationTarget.getY());
            tag.putInt("MigrateZ", this.migrationTarget.getZ());
        }
        tag.putFloat("MigrationHeading", this.migrationHeading);
        tag.putInt("MigrationCooldown", this.migrationCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.homeNest = tag.contains("HomeNestX") ? new BlockPos(tag.getInt("HomeNestX"), tag.getInt("HomeNestY"), tag.getInt("HomeNestZ")) : null;
        this.food = Mth.clamp(tag.getInt("FoodCarried"), 0, MAX_FOOD);
        this.migrationTarget = tag.contains("MigrateX") ? new BlockPos(tag.getInt("MigrateX"), tag.getInt("MigrateY"), tag.getInt("MigrateZ")) : null;
        if (tag.contains("MigrationHeading")) this.migrationHeading = tag.getFloat("MigrationHeading");
        if (tag.contains("MigrationCooldown")) this.migrationCooldown = tag.getInt("MigrationCooldown");
    }

    // =========================================================================== sounds (the Maiasaura recordings)

    /** Every animal has its own voice; a calf's is high and deepens as it grows. */
    @Override
    public float getVoicePitch() {
        long bits = this.getUUID().getMostSignificantBits();
        float voice = 0.93F + ((bits >>> 40) & 0xFF) / 255.0F * 0.14F;
        float jitter = (this.random.nextFloat() - this.random.nextFloat()) * 0.04F;
        if (this.isBaby()) {
            float youth = Mth.clamp(-this.getAge() / 24000.0F, 0.0F, 1.0F);
            return voice * (1.05F + 0.25F * youth) + jitter;
        }
        return voice + jitter;
    }

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.MAIA_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.MAIA_CALL.get();
    }

    private SoundEvent calfSound() {
        return this.stillNestling() && this.wantsFood() ? ModSounds.MAIA_BEG.get() : ModSounds.MAIA_CALF.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? this.calfSound()
                    : this.soundingThreat ? ModSounds.MAIA_THREAT.get() : this.isSoundingAlarm() ? this.alarmSound() : this.callSound();
            case RUMBLE -> this.isBaby() ? this.calfSound() : this.callSound();
            case FRILL_DISPLAY, SNARL, HISS -> this.isBaby() ? this.calfSound() : ModSounds.MAIA_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.MAIA_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.MAIA_STEP.get();
            case EGG_NUDGE, NUZZLE -> this.isBaby() ? this.calfSound() : ModSounds.MAIA_FEED.get();
            case STARTLE, CHIRP, YAWN -> this.isBaby() ? this.calfSound() : ModSounds.MAIA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 8.0F : this.soundingThreat ? 4.0F : 5.0F;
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
        return this.isBaby() ? this.calfSound() : ModSounds.MAIA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MAIA_CALF.get() : ModSounds.MAIA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MAIA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MAIA_STEP.get();
    }
}
