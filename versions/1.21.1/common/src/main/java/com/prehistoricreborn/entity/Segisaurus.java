package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Segisaurus halli - a goose-sized coelophysoid of the Early Jurassic of Arizona, found in 1933 by Max Littlesalt in
 * Tsegi Canyon and named by Charles Camp in 1936: about a metre long, 4-7 kg, light and fast on long, powerful legs,
 * with long arms, hollow bones and a furcula (the "clavicles" Camp described: a wishbone like a bird's). It lived among
 * the great dunes of the Navajo Sandstone, mostly on insects and small animals; its skeleton was found crouched like a
 * "sitting hen". In the Jurassic Park canon InGen worked on its genome (48% when Isla Nublar fell), its paddock was
 * planned for the south of the island, and Masrani later cloned it; in games it ran across The Lost World: Jurassic
 * Park (Game Gear, 1997: blue, a yellow belly) and Jurassic World Evolution 2 ("depends on speed and cleverness").
 * Built on the shared small-pet code ({@link SmallPetDinosaur}):
 * <ul>
 *   <li><b>A desert sprinter</b>: quick and nimble, it jinks and leaps; small flocks of a few keep together.</li>
 *   <li><b>A small hunter</b>: rabbits, chicks, frogs, tadpoles, silverfish, endermites - run down and taken with a
 *       little leap; hungry and idle it snaps up insects, or scratches in the sand for beetles. Players: the small
 *       hunters' rules ({@link IndominusRex#smallHunterMayAttack}) - a flock takes on a healthy player, a lone one only
 *       a hurt or sleeping one; otherwise it keeps its distance and runs when you rush it.</li>
 *   <li><b>The midday heat</b>: in a hot biome (a desert, badlands, a savanna) it gets out of the noon sun - into the
 *       shade of an overhang or a tree - or scrapes a hollow in the sand and hunkers down in it like a "sitting hen"
 *       until the heat passes; caught out in the sun it pants with its throat fluttering.</li>
 *   <li><b>The sand bath</b>: on sand, gravel or dry dirt it dust-bathes - rolling and flicking sand through its coat -
 *       then shakes it off: it clears whatever ails it (harmful effects) and soothes a scratch or two.</li>
 *   <li><b>Fear of the big ones</b>: a big predator close by sends the flock off with an alarm call.</li>
 *   <li><b>As a pet</b>: tame it by hand with raw rabbit or chicken (about 1 in 3; spider eyes - bugs - and other raw
 *       meat less often). A tamed Segisaurus is the <b>Dune Scout</b>: it sniffs out suspicious sand and gravel near
 *       you and excavates it (the archaeology loot pops out as if brushed), now and then digs a find out of the desert
 *       sand (bones, string, rabbit hide, nuggets, flint, now and then a pottery sherd) and brings it to you, and it
 *       hears what you can't: a hostile mob coming for you over the dunes, unseen, gets an alarm call and a warning on
 *       your screen saying where it is (a creeper also glows). It defends you, and never runs from you.</li>
 * </ul>
 * Four colour schemes: Navajo, Tsegi, Game Gear and Ghost Dune; a hatchling takes a parent's.
 */
public class Segisaurus extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.36 blocks up, ~1.15 blocks from snout to tail tip. */
    public static final float SEGI_MODEL_SCALE = 0.125F;
    /** The colour schemes, by variant id (textures/entity/segisaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"navajo", "tsegi", "game_gear", "ghost_dune"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/segisaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/segisaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The Game Gear skin is scaly: no feather coat on the model. */
    public static boolean feathered(int variant) {
        return variant != 2;
    }

    /** What it digs up from the desert sand (data/prehistoricreborn/loot_table/gameplay/segisaurus_dig.json). */
    //#if MC >= 12005
    public static final ResourceKey<LootTable> DIG_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "gameplay/segisaurus_dig"));
    //#else
    //$$ public static final ResourceLocation DIG_LOOT = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "gameplay/segisaurus_dig");
    //#endif

    /**
     * Feeding preferences: small prey whole (raw rabbit, chicken) tames it best (1 in 3) and gets a tamed pair breeding;
     * bugs (spider eyes) and other raw meat or fish less often; cooked meat rarely; rotten flesh it eats, but it won't
     * win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.RABBIT, Items.CHICKEN)
            .food(0.18F, 2.0F, Items.SPIDER_EYE, Items.FERMENTED_SPIDER_EYE)
            .food(0.12F, 2.5F, Items.MUTTON, Items.BEEF, Items.PORKCHOP, Items.COD, Items.SALMON)
            .food(0.06F, 2.0F, Items.COOKED_RABBIT, Items.COOKED_CHICKEN, Items.COOKED_MUTTON, Items.COOKED_BEEF, Items.COOKED_PORKCHOP)
            .treat(1.5F, Items.ROTTEN_FLESH)
            .build();

    /** How far its flock counts; a flock this big takes on a healthy player (with the small-hunter rule). */
    public static final double FLOCK_RANGE = 16.0D;
    /** How far it hears / smells a hostile mob coming for its owner (the dune scout: no line of sight needed). */
    public static final double SCOUT_RANGE = 20.0D;
    /** How far it sniffs out suspicious sand and gravel. */
    public static final int SNIFF_RANGE = 10;

    private static final int FLAG_BATH = FLAG_SPECIES_1;
    private static final int FLAG_DIG = FLAG_SPECIES_2;
    private static final int FLAG_PANT = FLAG_SPECIES_3;

    private int flockSize = 1;
    private int flockCheck;
    @Nullable
    private LivingEntity mobTarget;
    private int mobTicks;
    // ---- cooldowns
    private int pounceCooldown = 40;
    private int snapCooldown = 200;
    private int snapChew;
    private int warnCooldown = 60;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int findCooldown = 2400;
    private int sniffCooldown = 60;
    private int bathCooldown = 1200;
    // ---- the dune scout: the find it just dug up (it carries it to its owner)
    @Nullable
    private Vec3 findAt;
    private int findTicks;
    /** Sheltering from the midday heat: in shade, or in a hollow it scraped. */
    private boolean sheltered;
    /** Playing CHIRP / ALERT_SNAP as a call (soundFor picks the call / alarm). */
    private boolean calling;
    private boolean alarm;
    // ---- client: the poser's blends (eased toward the synced flags)
    private float bath, bathO, dig, digO, pant, pantO;

    public Segisaurus(EntityType<? extends Segisaurus> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the small head on the long neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.3F, 2.55F);
        this.placePart("neck", 2.0F, 2.35F);
        this.placePart("tail_base", -2.0F, 2.1F);
        this.placePart("tail_mid", -3.2F, 2.0F);
        this.placePart("tail_tip", -4.4F, 1.85F);
    }

    public static AttributeSupplier.Builder createSegisaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);   // a runner: it never lies in wait
        this.addPetGoals();                                             // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new ExcavateGoal(this));           // the dune scout at suspicious sand / gravel
        this.goalSelector.addGoal(5, new SiestaGoal(this));             // out of the midday sun
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 12.0D, 16));  // bringing its finds to its owner
        this.goalSelector.addGoal(8, new SandBathGoal(this));           // the dust bath
        this.goalSelector.addGoal(9, new PetPackGoal(this, 10.0D));     // the wild flock keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Segisaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (flock of " + this.flockSize + ")";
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
        return SEGI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Small and nimble: it darts and jinks. */
    @Override
    public float turnAgility() {
        return 2.2F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    /** Wild: how many adults are in its flock (itself included). */
    public int getFlockSize() {
        return this.flockSize;
    }

    // ---- the poser's states (synced)

    public boolean isSandBathing() {
        return this.petFlag(FLAG_BATH);
    }

    public boolean isDigging() {
        return this.petFlag(FLAG_DIG);
    }

    public boolean isPanting() {
        return this.petFlag(FLAG_PANT);
    }

    public boolean isSheltering() {
        return this.sheltered && this.getBehaviourState() == IndominusState.REST;
    }

    /** Client: the sand bath's blend (0..1). */
    public float sandBath(float pt) {
        return Mth.lerp(pt, this.bathO, this.bath);
    }

    public float digging(float pt) {
        return Mth.lerp(pt, this.digO, this.dig);
    }

    public float panting(float pt) {
        return Mth.lerp(pt, this.pantO, this.pant);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.bathO = this.bath;
            this.digO = this.dig;
            this.pantO = this.pant;
            this.bath = approach(this.bath, this.isSandBathing() ? 1.0F : 0.0F);
            this.dig = approach(this.dig, this.isDigging() ? 1.0F : 0.0F);
            this.pant = approach(this.pant, this.isPanting() && !this.isSleeping() ? 1.0F : 0.0F);
            if (this.isSandBathing() && this.random.nextInt(3) == 0) this.sandPuff(2);
            if (this.isDigging() && this.random.nextInt(2) == 0) this.sandPuff(1);
        }
    }

    private static float approach(float v, float to) {
        return v + Mth.clamp(to - v, -0.1F, 0.1F);
    }

    /** A puff of whatever it stands on (the sand bath, digging). */
    private void sandPuff(int n) {
        BlockState under = this.level().getBlockState(this.getOnPos());
        if (under.isAir()) return;
        for (int i = 0; i < n; i++) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under),
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.6D, this.getY() + 0.1D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.6D,
                    (this.random.nextDouble() - 0.5D) * 0.2D, 0.15D + this.random.nextDouble() * 0.1D, (this.random.nextDouble() - 0.5D) * 0.2D);
        }
    }

    // =========================================================================== the heat

    /** A hot biome (a desert, badlands, a savanna) in the heat of the day (about 10:30 to 15:30), under the open sky. */
    public boolean middayHeat() {
        if (!IndominusConfig.segiHeatShelter()) return false;
        long t = this.level().getDayTime() % 24000L;
        if (t < 4500L || t > 9500L || this.level().isRaining()) return false;
        return this.level().getBiome(this.blockPosition()).value().getBaseTemperature() >= 1.0F;
    }

    /** Out of the sun: something overhead. */
    public boolean inShade(BlockPos pos) {
        return !this.level().canSeeSky(pos);
    }

    private boolean onLooseGround() {
        BlockState under = this.level().getBlockState(this.getOnPos());
        return under.is(BlockTags.SAND) || under.is(Blocks.GRAVEL) || under.is(Blocks.COARSE_DIRT) || under.is(Blocks.DIRT)
                || under.is(Blocks.ROOTED_DIRT) || under.is(Blocks.SUSPICIOUS_SAND) || under.is(Blocks.RED_SAND);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.segiTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.TEAR;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.SEGI_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.mobTarget = null;
        this.mobTicks = 0;
        this.findCooldown = 1200;
    }

    /** Tamed and following: the find it just dug up (it brings it to you). */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        if (!this.isFollowing() || this.findAt == null || this.findTicks <= 0) return false;
        return item.position().distanceToSqr(this.findAt) < 3.0D * 3.0D && !(this.isFood(item.getItem()) && this.isHungry());
    }

    // =========================================================================== the dune scout (tamed)

    /** Its companion abilities: hearing hostile mobs coming for its owner, and digging up finds in the sand. */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.warnCooldown > 0) this.warnCooldown--;
        if (this.findCooldown > 0) this.findCooldown--;
        if (this.isSleeping()) return;
        if (this.warnCooldown <= 0 && (this.tickCount + this.getId()) % 20 == 0 && IndominusConfig.segiScout()) this.listen(owner);
        if (this.findCooldown <= 0 && owner instanceof Player p && this.isFollowing() && IndominusConfig.segiDigging()) this.digFind(p);
    }

    /** The scout's ears: a hostile mob coming for its owner over the dunes - unseen - gets the alarm and a warning. */
    private void listen(LivingEntity owner) {
        Mob threat = null;
        double best = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(SCOUT_RANGE, 8.0D, SCOUT_RANGE),
                m -> m.isAlive() && m instanceof Enemy && !this.isFriend(m) && !this.trusts(m))) {
            double d = m.distanceToSqr(owner);
            boolean coming = m.getTarget() == owner || m instanceof Creeper && d < 12.0D * 12.0D || d < 8.0D * 8.0D;
            if (!coming || d >= best) continue;
            // only what its owner can't see for themselves (behind a dune, round a corner) or a creeper
            if (owner.hasLineOfSight(m) && !(m instanceof Creeper) && d > 4.0D * 4.0D) continue;
            best = d;
            threat = m;
        }
        if (threat == null) return;
        this.warnCooldown = 240;
        for (Segisaurus mate : this.packmates(Segisaurus.class, 32.0D)) mate.warnCooldown = Math.max(mate.warnCooldown, 160);
        if (threat instanceof Creeper) threat.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false), this);
        if (!this.isActionLocked()) this.turnBodyToward(threat.getX(), threat.getZ(), 90.0F);
        this.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        this.call(true);
        if (owner instanceof Player p) {
            int blocks = Mth.floor(Math.sqrt(best));
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.segisaurus.warning", this.getDisplayName(),
                    threat.getDisplayName(), Component.translatable("message.prehistoricreborn.segisaurus.dir." + compass(owner, threat)),
                    blocks), true);
        }
        ModLog.debug("{} hears {} coming for {}", ModLog.who(this), ModLog.who(threat), owner.getName().getString());
    }

    /** The eight compass points, from {@code from} to {@code to} (north = -z). */
    static String compass(LivingEntity from, LivingEntity to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double deg = Math.toDegrees(Math.atan2(dx, -dz));                    // 0 = north, 90 = east
        int i = Math.floorMod((int) Math.round(deg / 45.0D), 8);
        return new String[] {"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"}[i];
    }

    /** On the desert sand, now and then: it stops, digs, and turns up a find (the dig loot table), then brings it over. */
    private void digFind(Player owner) {
        this.findCooldown = 20 * (IndominusConfig.segiDigMinutes() * 60) / 2 + this.random.nextInt(20 * IndominusConfig.segiDigMinutes() * 60);
        BlockState under = this.level().getBlockState(this.getOnPos());
        if (!(under.is(BlockTags.SAND)) || !this.onGround() || this.isActionLocked() || this.getTarget() != null
                || !(this.level() instanceof ServerLevel server)) {
            this.findCooldown = 400;                                    // not now: try again in a while
            return;
        }
        this.getNavigation().stop();
        this.playAction(IndominusAction.SCRATCH);
        this.setPetFlag(FLAG_DIG, true);
        this.digTicks = 50;
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, this.position())
                .withParameter(LootContextParams.THIS_ENTITY, owner).withLuck(owner.getLuck()).create(LootContextParamSets.GIFT);
        List<ItemStack> loot = server.getServer()
                //#if MC >= 12005
                .reloadableRegistries().getLootTable(DIG_LOOT)
                //#else
                //$$ .getLootData().getLootTable(DIG_LOOT)
                //#endif
                .getRandomItems(params);
        this.pendingFind = loot.isEmpty() ? ItemStack.EMPTY : loot.get(0);
        ModLog.info("{} digs in the sand for {}: {}", ModLog.who(this), owner.getName().getString(), this.pendingFind);
    }

    private int digTicks;
    private ItemStack pendingFind = ItemStack.EMPTY;

    private void tickDig() {
        if (this.digTicks <= 0) return;
        this.getNavigation().stop();
        if (--this.digTicks == 0) {
            this.setPetFlag(FLAG_DIG, false);
            if (!this.pendingFind.isEmpty()) {
                ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY() + 0.2D, this.getZ(), this.pendingFind);
                item.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.1D, 0.2D, (this.random.nextDouble() - 0.5D) * 0.1D);
                this.level().addFreshEntity(item);
                this.findAt = item.position();
                this.findTicks = 400;
                this.playSound(ModSounds.SEGI_FIND.get(), 0.9F, this.getVoicePitch());
            } else if (!this.isTame()) {
                this.playAction(IndominusAction.CHEW);                      // a wild one: beetles out of the sand
                if (this.random.nextInt(2) == 0) this.onAte();
            }
            this.pendingFind = ItemStack.EMPTY;
        } else if (this.digTicks % 8 == 0) {
            this.playSound(SoundEvents.SAND_HIT, 0.4F, 1.3F);
        }
    }

    /** The scout at suspicious sand / gravel it has sniffed out: it brushes it out with its claws, ten strokes. */
    static final class ExcavateGoal extends Goal {
        private final Segisaurus s;
        @Nullable
        private BlockPos target;
        @Nullable
        private BlockPos stand;
        private int ticks;
        private int strokes;

        ExcavateGoal(Segisaurus s) {
            this.s = s;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.segiExcavating() || !this.s.isTame() || this.s.isBaby() || !this.s.isFollowing()
                    || this.s.getTarget() != null || this.s.isSleeping()) return false;
            if (--this.s.sniffCooldown > 0) return false;
            this.s.sniffCooldown = 60;
            if (!(this.s.getOwner() instanceof Player owner) || owner.distanceToSqr(this.s) > 16.0D * 16.0D) return false;
            if (!this.s.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
            BlockPos me = this.s.blockPosition();
            double best = Double.MAX_VALUE;
            this.target = null;
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int dx = -SNIFF_RANGE; dx <= SNIFF_RANGE; dx++) {
                for (int dz = -SNIFF_RANGE; dz <= SNIFF_RANGE; dz++) {
                    for (int dy = -4; dy <= 3; dy++) {
                        m.set(me.getX() + dx, me.getY() + dy, me.getZ() + dz);
                        BlockState st = this.s.level().getBlockState(m);
                        if (!st.is(Blocks.SUSPICIOUS_SAND) && !st.is(Blocks.SUSPICIOUS_GRAVEL)) continue;
                        BlockPos open = openSide(m);
                        if (open == null) continue;
                        double d = me.distSqr(m);
                        if (d < best) {
                            best = d;
                            this.target = m.immutable();
                            this.stand = open;
                        }
                    }
                }
            }
            return this.target != null;
        }

        /** Where it can stand to reach it (an open spot beside or above it with ground under it). */
        @Nullable
        private BlockPos openSide(BlockPos pos) {
            for (Direction d : new Direction[] {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                BlockPos p = pos.relative(d);
                if (!this.s.level().getBlockState(p).isAir()) continue;
                if (d == Direction.UP || this.s.level().getBlockState(p.below()).isSolidRender(this.s.level(), p.below())) return p;
            }
            return null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.strokes = 0;
            ModLog.info("{} sniffs out {} at {}", ModLog.who(this.s), this.s.level().getBlockState(this.target).getBlock(), this.target);
            this.s.playAction(IndominusAction.SNIFF);
            this.s.call(false);
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && this.ticks < 600 && this.s.getTarget() == null && this.s.isTame()
                    && this.s.level().getBlockEntity(this.target) instanceof BrushableBlockEntity;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            Vec3 c = Vec3.atCenterOf(this.target);
            this.s.getLookControl().setLookAt(c.x, c.y, c.z);
            if (this.s.position().distanceToSqr(Vec3.atBottomCenterOf(this.stand)) > 1.4D * 1.4D) {
                this.s.setPetFlag(FLAG_DIG, false);
                if (this.ticks % 10 == 1) this.s.getNavigation().moveTo(this.stand.getX() + 0.5D, this.stand.getY(), this.stand.getZ() + 0.5D, SPEED_TROT);
                return;
            }
            this.s.getNavigation().stop();
            this.s.setPetFlag(FLAG_DIG, true);
            if (this.ticks % 10 != 0) return;
            if (!(this.s.level().getBlockEntity(this.target) instanceof BrushableBlockEntity be) || !(this.s.getOwner() instanceof Player owner)) return;
            if (this.strokes % 4 == 0 && !this.s.isActionLocked()) this.s.playAction(IndominusAction.SCRATCH);
            BlockState st = this.s.level().getBlockState(this.target);
            this.s.playSound(st.is(Blocks.SUSPICIOUS_GRAVEL) ? SoundEvents.BRUSH_GRAVEL : SoundEvents.BRUSH_SAND, 0.8F, 1.1F);
            Direction from = Direction.getNearest(this.stand.getX() - this.target.getX(), this.stand.getY() - this.target.getY(),
                    this.stand.getZ() - this.target.getZ());
            this.strokes++;
            if (be.brush(this.s.level().getGameTime(), owner, from)) {
                ModLog.info("{} excavated it: the find pops out for {}", ModLog.who(this.s), owner.getName().getString());
                this.s.findAt = Vec3.atCenterOf(this.target.relative(from));
                this.s.findTicks = 400;
                this.s.playSound(ModSounds.SEGI_FIND.get(), 0.9F, this.s.getVoicePitch());
                this.target = null;
            }
        }

        @Override
        public void stop() {
            this.s.setPetFlag(FLAG_DIG, false);
            this.target = null;
            this.s.sniffCooldown = 100;
        }
    }

    // =========================================================================== the midday heat: shade, or a hollow in the sand

    static final class SiestaGoal extends Goal {
        private final Segisaurus s;
        @Nullable
        private BlockPos shade;
        private int ticks;
        private int dug;

        SiestaGoal(Segisaurus s) {
            this.s = s;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.s.getBehaviourState() != IndominusState.IDLE || this.s.getTarget() != null || this.s.isFleeing()
                    || this.s.isInLove() || this.s.isFollowing() && this.s.isTame() || !this.s.onGround() || this.s.isInWater()
                    || this.s.isActionLocked() || this.s.digTicks > 0 || this.s.random.nextInt(40) != 0 || !this.s.middayHeat()) return false;
            if (this.s.inShade(this.s.blockPosition())) {
                this.shade = this.s.blockPosition();
                return true;
            }
            this.shade = this.findShade(12);
            return true;                                                  // no shade near: it digs a hollow instead
        }

        @Nullable
        private BlockPos findShade(int r) {
            BlockPos me = this.s.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int i = 0; i < 48; i++) {
                BlockPos p = me.offset(this.s.random.nextInt(2 * r + 1) - r, this.s.random.nextInt(5) - 2, this.s.random.nextInt(2 * r + 1) - r);
                if (!this.s.level().getBlockState(p).isAir() || !this.s.level().getBlockState(p.below()).isSolidRender(this.s.level(), p.below())
                        || !this.s.inShade(p)) continue;
                double d = p.distSqr(me);
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            return best;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.dug = 0;
            this.s.sheltered = false;
            if (this.shade != null) {
                ModLog.debug("{} heads for the shade at {}", ModLog.who(this.s), this.shade);
                this.s.getNavigation().moveTo(this.shade.getX() + 0.5D, this.shade.getY(), this.shade.getZ() + 0.5D, SPEED_WALK);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.s.getTarget() == null && !this.s.isFleeing() && this.s.middayHeat() && this.ticks < 6000
                    && !(this.s.isTame() && this.s.isFollowing()) && this.s.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.s.sheltered) {                                       // the "sitting hen": hunkered down, still
                this.s.getNavigation().stop();
                this.s.setBehaviourState(IndominusState.REST);
                this.s.claimState();
                return;
            }
            if (this.shade != null) {
                if (this.s.inShade(this.s.blockPosition()) || this.s.position().distanceToSqr(Vec3.atBottomCenterOf(this.shade)) < 1.2D) {
                    this.shelter("in the shade");
                } else if (this.s.getNavigation().isDone()) {
                    if (this.ticks > 200) this.shade = null;              // couldn't get there: dig in instead
                    else this.s.getNavigation().moveTo(this.shade.getX() + 0.5D, this.shade.getY(), this.shade.getZ() + 0.5D, SPEED_WALK);
                }
                return;
            }
            // no shade: it scrapes a hollow in loose ground (sand, gravel, dirt) and settles into it
            this.s.getNavigation().stop();
            if (!this.s.onLooseGround()) {
                if (this.dug == 0) this.dug = -1;                         // hard ground: it just hunkers down and pants
                this.shelter("hunkered down in the open");
                return;
            }
            if (this.dug == 0) {
                this.s.playAction(IndominusAction.SCRATCH);
                this.s.setPetFlag(FLAG_DIG, true);
            }
            if (++this.dug >= 50) {
                this.s.setPetFlag(FLAG_DIG, false);
                this.shelter("in a hollow scraped in the sand");
            } else if (this.dug % 8 == 0) {
                this.s.playSound(SoundEvents.SAND_HIT, 0.4F, 1.2F);
            }
        }

        private void shelter(String where) {
            this.s.sheltered = true;
            this.s.exposed = this.dug < 0;                                // (on bare hard ground it rests in the sun: it pants)
            ModLog.debug("{} rests out the heat {}", ModLog.who(this.s), where);
        }

        @Override
        public void stop() {
            this.s.setPetFlag(FLAG_DIG, false);
            if (this.s.sheltered && this.s.getBehaviourState() == IndominusState.REST) {
                this.s.setBehaviourState(IndominusState.IDLE);
                this.s.playAction(IndominusAction.GET_UP);
            }
            this.s.sheltered = false;
            this.s.exposed = false;
            this.shade = null;
        }
    }

    /** Resting on bare hard ground in the sun (no shade, nothing to dig into): it still pants. */
    private boolean exposed;

    // =========================================================================== the sand bath

    static final class SandBathGoal extends Goal {
        private final Segisaurus s;
        private int ticks;
        private int length;

        SandBathGoal(Segisaurus s) {
            this.s = s;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.segiSandBath()) return false;
            if (this.s.bathCooldown > 0) {
                this.s.bathCooldown--;
                return false;
            }
            return this.s.getBehaviourState() == IndominusState.IDLE && this.s.getTarget() == null && !this.s.isFleeing()
                    && !(this.s.isTame() && this.s.isFollowing() && this.s.getOwner() != null && this.s.getOwner().distanceToSqr(this.s) > 6.0D * 6.0D)
                    && this.s.onGround() && !this.s.isInWater() && !this.s.isActionLocked() && this.s.onLooseGround()
                    && this.s.random.nextInt(this.s.hasHarmfulEffect() ? 20 : 300) == 0;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.length = 100 + this.s.random.nextInt(60);
            this.s.getNavigation().stop();
            this.s.setBehaviourState(IndominusState.REST);
            ModLog.debug("{} takes a sand bath", ModLog.who(this.s));
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < this.length && this.s.getTarget() == null && !this.s.isFleeing()
                    && this.s.getBehaviourState() == IndominusState.REST;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            this.s.getNavigation().stop();
            this.s.claimState();
            if (this.ticks == 15) this.s.setPetFlag(FLAG_BATH, true);   // (once it is down)
            if (this.ticks > 15 && this.ticks % 12 == 0) this.s.playSound(SoundEvents.SAND_STEP, 0.35F, 1.4F);
        }

        @Override
        public void stop() {
            boolean done = this.ticks >= this.length;
            this.s.setPetFlag(FLAG_BATH, false);
            this.s.bathCooldown = 2400 + this.s.random.nextInt(2400);
            if (this.s.getBehaviourState() == IndominusState.REST) this.s.setBehaviourState(IndominusState.IDLE);
            if (done) {
                this.s.playAction(IndominusAction.SHAKE);                 // shaking the sand out of its coat
                List<Holder<net.minecraft.world.effect.MobEffect>> bad = this.s.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                        .filter(e -> e.value().getCategory() == MobEffectCategory.HARMFUL).toList();
                for (Holder<net.minecraft.world.effect.MobEffect> e : bad) this.s.removeEffect(e);
                this.s.heal(2.0F);
                ModLog.debug("{} shakes off the sand ({} effects cleared)", ModLog.who(this.s), bad.size());
            } else {
                this.s.playAction(IndominusAction.GET_UP);
            }
        }
    }

    private boolean hasHarmfulEffect() {
        return this.getActiveEffects().stream().anyMatch(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
    }

    // =========================================================================== prey, the flock, players

    /** Small things, whole: rabbits, chicks, frogs, tadpoles, silverfish, endermites. */
    public static boolean isSmallPrey(LivingEntity e) {
        return e instanceof Silverfish || e instanceof Endermite || e instanceof Rabbit || e instanceof Frog || e instanceof Tadpole
                || e instanceof Chicken c && c.isBaby();
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !(this.wantsFood() || this.needsHealing())) return false;
        return isSmallPrey(entity);
    }

    @Override
    protected boolean extraHuntable(LivingEntity e) {
        if (this.mobTarget == e && this.mobTicks > 0) return true;
        return this.isPrey(e);
    }

    /** Join the flock's attack on {@code target}. */
    public void mob(LivingEntity target, int ticks) {
        if (this.isTame() || this.isBaby() || target == this || this.isFriend(target)) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.mobTarget = target;
        this.mobTicks = Math.max(this.mobTicks, ticks);
        if (this.getTarget() != target && this.getFleeFrom() == null && !this.isRetreating()) {
            if (this.isSleeping()) this.wakeUp();
            this.setTarget(target);
        }
    }

    private void flockMobs(LivingEntity target, int ticks) {
        if (this.mobTarget != target) this.call(false);
        this.mob(target, ticks);
        for (Segisaurus mate : this.packmates(Segisaurus.class, FLOCK_RANGE)) mate.mob(target, ticks);
    }

    /** May the wild flock go for this player? ([aggression] the small hunters' rule: a flock, or a hurt / sleeping player.) */
    private boolean mayHunt(Player p) {
        if (!IndominusConfig.segiAttackPlayers() || !IndominusConfig.carnivoresAttackPlayers() || p.isCreative() || p.isSpectator()) return false;
        return IndominusRex.smallHunterMayAttack(p, this.flockSize) && this.canAttack(p);
    }

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (this.isTame()) {
            for (Segisaurus mate : this.packmates(Segisaurus.class, 16.0D)) {
                if (!mate.isSitting() && !mate.isBaby() && !isBigPredator(attacker)) mate.defend(attacker);
            }
            return;
        }
        if (isBigPredator(attacker)) {
            this.flockFlees(attacker, 120);
            return;
        }
        if (!this.isBaby() && (attacker instanceof Player p ? this.mayHunt(p) : this.flockSize >= 2)) {
            this.flockMobs(attacker, 400);
        } else {
            this.setTarget(null);
            this.flee(attacker, 100);
            this.call(true);
        }
    }

    private void flockFlees(LivingEntity from, int ticks) {
        this.call(true);
        if (!this.isTame()) this.flee(from, ticks);
        for (Segisaurus mate : this.packmates(Segisaurus.class, FLOCK_RANGE)) {
            if (!mate.isTame()) mate.flee(from, ticks);
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
        }
    }

    /** Twice a second: the flock's size; what does a wild flock make of the nearest player? */
    private void tickFlock() {
        if (--this.flockCheck <= 0) {
            this.flockCheck = 20;
            int n = 1;
            for (Segisaurus mate : this.packmates(Segisaurus.class, FLOCK_RANGE)) if (!mate.isBaby()) n++;
            this.flockSize = n;
        }
        if (this.mobTicks > 0 && --this.mobTicks == 0) {
            if (this.getTarget() == this.mobTarget && !this.isAngryAt(this.mobTarget)) this.setTarget(null);
            this.mobTarget = null;
        }
        if (this.isTame() || this.isBaby() || this.tickCount % 10 != 0 || this.getTarget() != null || this.getFleeFrom() != null) return;
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 16.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        if (d < 12.0D && this.mayHunt(p)) {
            ModLog.info("{} (flock of {}) goes for {}", ModLog.who(this), this.flockSize, p.getName().getString());
            this.flockMobs(p, 600);
            return;
        }
        // otherwise wary: it runs if you come close or rush it, and watches you from a distance
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = v.horizontalDistanceSqr() > 0.02D && v.x * to.x + v.z * to.z > 0.0D;
        if (d < 5.0D || rushing && d < 9.0D) {
            if (this.getFleeFrom() == null) this.playAction(IndominusAction.STARTLE);
            this.flee(p, 60);
        } else if (d < 12.0D && !this.isPeering() && this.random.nextInt(4) == 0) {
            this.peerAt(p, 40 + this.random.nextInt(40));
        }
    }

    /** Every second: a big predator close by? The alarm - and the flock runs. */
    private void tickWatch() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.tickCount % 20 != 0 || this.isBaby() || this.isSleeping() || this.alarmCooldown > 0) return;
        IndominusRex rex = this.bigPredatorInSight(12.0D);
        if (rex != null && (rex.getTarget() == this || this.distanceToSqr(rex) < 8.0D * 8.0D || rex.getTarget() != null)) {
            ModLog.debug("{} spots {} - alarm, the flock runs", ModLog.who(this), ModLog.who(rex));
            this.alarmCooldown = 200;
            this.flockFlees(rex, 120);
        }
    }

    /** Hungry and idle: it snaps up insects - and on sand it scratches a beetle out (wild ones). */
    private void tickInsects() {
        if (this.snapCooldown > 0) this.snapCooldown--;
        if (this.snapChew > 0 && --this.snapChew == 0) {
            this.playAction(IndominusAction.CHEW);
            this.onAte();
        }
        if (this.snapCooldown > 0 || !this.isHungry() || this.getTarget() != null || this.isActionLocked() || this.isSitting()
                || this.digTicks > 0 || this.getBehaviourState() != IndominusState.IDLE || !this.onGround() || this.random.nextInt(5) != 0) return;
        BlockState under = this.level().getBlockState(this.getOnPos());
        BlockState at = this.level().getBlockState(this.blockPosition());
        this.snapCooldown = 160 + this.random.nextInt(200);
        if (under.is(BlockTags.SAND) && !this.isTame()) {                // digging beetles out of the sand
            this.getNavigation().stop();
            this.playAction(IndominusAction.SCRATCH);
            this.setPetFlag(FLAG_DIG, true);
            this.digTicks = 40;
            this.pendingFind = ItemStack.EMPTY;
            return;
        }
        if (!under.is(BlockTags.DIRT) && !under.is(BlockTags.SAND) && !at.is(BlockTags.REPLACEABLE_BY_TREES)) return;
        this.getNavigation().stop();
        float yaw = (this.yBodyRot + (this.random.nextFloat() - 0.5F) * 60.0F) * Mth.DEG_TO_RAD;
        this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(yaw) * 0.12D, 0.25D, Mth.cos(yaw) * 0.12D));
        this.hasImpulse = true;
        this.playAction(IndominusAction.BITE);
        this.snapChew = 10;
    }

    // =========================================================================== fighting: snaps and the little leap

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.pounceCooldown <= 0 && sees && this.onGround() && !this.isBaby() && dist > 1.0D && dist < 3.5D
                && this.random.nextInt(3) == 0) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
            this.setYRot(this.yBodyRot);
            this.yHeadRot = this.yBodyRot;
            double k = Mth.clamp(h, 1.5D, 3.5D) * 0.17D / Math.max(h, 0.1D);
            this.setDeltaMovement(dx * k, 0.3D, dz * k);
            this.hasImpulse = true;
            this.startAttack(IndominusAction.POUNCE, target);
            this.pounceCooldown = 50 + this.random.nextInt(40);
            ModLog.debug("{} leaps at {}", ModLog.who(this), ModLog.who(target));
            return true;
        }
        return false;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE || action == IndominusAction.POUNCE) {
            if (target == null || !target.isAlive()) return;
            boolean reach = action == IndominusAction.BITE ? this.canBite(target) : this.distanceTo(target) < 1.0D + target.getBbWidth();
            if (!reach) return;
            this.hurtOne(target, action == IndominusAction.POUNCE ? 1.25F : 1.0F, 0.05F);
            if (!target.isAlive() && isSmallPrey(target)) this.snapChew = 6;   // swallowed whole
            return;
        }
        super.resolveAttack(action, target);
    }

    /** No long roar: a quick call (and the flock comes). */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            this.afterRoar();
            return;
        }
        super.playAction(action);
    }

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    @Override
    protected void afterRoar() {
        LivingEntity t = this.getTarget();
        if (t != null && !this.isTame() && (!(t instanceof Player p) || this.mayHunt(p))) {
            for (Segisaurus mate : this.packmates(Segisaurus.class, FLOCK_RANGE)) mate.mob(t, 400);
        }
    }

    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the contact call, or the alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 40 + this.random.nextInt(40);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.SEGI_ALARM.get() : ModSounds.SEGI_CALL.get(), 1.3F, this.getVoicePitch());
            return;
        }
        this.calling = true;
        this.alarm = alarmCall;
        try {
            this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
        } finally {
            this.calling = false;
            this.alarm = false;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.findTicks > 0 && --this.findTicks == 0) this.findAt = null;
        this.tickDig();
        this.tickFlock();
        this.tickWatch();
        this.tickInsects();
        // panting: in the midday heat, out in the sun (or resting on bare ground in it)
        boolean hot = this.tickCount % 10 == 0 ? this.middayHeat() : this.isPanting();
        boolean shaded = this.isSheltering() && !this.exposed || this.inShade(this.blockPosition());
        this.setPetFlag(FLAG_PANT, hot && !shaded && !this.isSleeping() && !this.isInWater());
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.segiAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.segiNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.segiMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.segiAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.segiArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Segisaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SEGISAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Segisaurus baby = ModEntities.SEGISAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Segisaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkSegisaurusSpawnRules(EntityType<Segisaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SegiFindCooldown", this.findCooldown);
        tag.putInt("SegiBathCooldown", this.bathCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SegiFindCooldown")) this.findCooldown = tag.getInt("SegiFindCooldown");
        if (tag.contains("SegiBathCooldown")) this.bathCooldown = tag.getInt("SegiBathCooldown");
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/segisaurus)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.SEGI_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.SEGI_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.SEGI_CALL.get() : this.isBaby() ? ModSounds.SEGI_CHIRP.get() : ModSounds.SEGI_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.SEGI_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.SEGI_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.SEGI_CHIRP.get() : ModSounds.SEGI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.3F;
            case CHIRP, ALERT_SNAP -> this.calling ? 1.3F : 0.7F;
            case HISS, SNARL, STARTLE -> 0.9F;
            default -> super.volumeFor(action) * 0.3F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        if (this.getTarget() != null) return ModSounds.SEGI_THREAT.get();
        return this.isBaby() ? ModSounds.SEGI_CHIRP.get() : ModSounds.SEGI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SEGI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SEGI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.75F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the step sound of whatever it runs over (sand, mostly), very quiet

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.SAND;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (1.25F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.04F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }
}
