package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.MicroceratusGoals;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Microceratus gobiensis - the smallest ceratopsian: a hooked beak, cheek bosses and a little frill on a 60 cm
 * two-legged runner from the Late Cretaceous of the Gobi (named Microceratops in 1953; the name was a wasp's, so it
 * became Microceratus in 2008). Built on the shared small-pet code ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>Skittish herds</b> (Jurassic World's Gyrosphere valley, Camp Cretaceous): small herds that keep together
 *       and call to each other all the time ("very communicative" - Evolution 2). Walk or run at them and the whole
 *       herd <b>scatters in every direction</b>, each its own way, with an alarm squeak - then they <b>hide in the
 *       undergrowth</b> (tall grass, ferns, bushes, flowers) and keep still, where a hunting predator can't pick them out
 *       from more than a few blocks away. Sneak up slowly and they let you come close.</li>
 *   <li><b>Very fast and nimble</b>: it darts and jinks, turning on the spot.</li>
 *   <li><b>A plant-eater</b>: it crops ferns, grass and flowers with its beak and strips ripe berry bushes. In Jurassic
 *       World they took the visitors' litter for food: a wild one snaps up bread, cookies, apples and the like lying
 *       about.</li>
 *   <li><b>Prey</b>: every hunter here will take one; it is only brave against things its own size (a beak nip).</li>
 *   <li><b>As a pet</b> (the Cretaceous Cruise's Microceratus ate from visitors' hands): tame it with sweet or glow
 *       berries (about 1 in 3; other plant food less often). A tamed one is a <i>forager</i> - it sniffs out ripe
 *       berries, glow berries and mushrooms near you, harvests them and brings them back (and picks wild flowers for
 *       you now and then) - an <i>early warning</i> - it hears and smells hunters and monsters long before you see
 *       them: an alarm call, which way the danger lies, and a burst of speed for you to get away - and a <i>decoy</i>:
 *       rather than fight, it runs rings round whatever attacks you, dodging its blows, and two or more of them lure
 *       it off you.</li>
 * </ul>
 * Four colour schemes: Jurassic World (the film's slate blue with a yellow belly, spots and a mustard frill), Ember
 * (the film's other look: a red-and-yellow head fading into a green body), Gobi and Fern; a hatchling takes a parent's.
 */
public class Microceratus extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.2 blocks up, about 60 cm (0.6 blocks) from beak to tail tip - a real Microceratus. */
    public static final float MICROCERA_MODEL_SCALE = 0.07F;
    /** The colour schemes, by variant id (textures/entity/microceratus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"jurassic_world", "gobi", "fern", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/microceratus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/microceratus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: berries are its favourite - sweet and glow berries tame it best (1 in 3) and get a tamed pair
     * breeding; apples, melon, carrots, beetroot and wheat less often; ferns, flowers and leaves (what it crops in the
     * wild) now and then; bread and cookies (the visitors' litter) it gladly eats but they don't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 2.0F, Items.SWEET_BERRIES, Items.GLOW_BERRIES)
            .food(0.15F, 2.0F, Items.APPLE, Items.MELON_SLICE, Items.CARROT, Items.BEETROOT, Items.WHEAT)
            .food(0.08F, 1.5F, Items.FERN, Items.SHORT_GRASS, Items.DANDELION, Items.POPPY, Items.CORNFLOWER, Items.OXEYE_DAISY,
                    Items.AZURE_BLUET, Items.ALLIUM, Items.BLUE_ORCHID, Items.LILY_OF_THE_VALLEY, Items.OAK_LEAVES)
            .treat(1.5F, Items.BREAD, Items.COOKIE, Items.PUMPKIN_PIE, Items.BAKED_POTATO)
            .build();

    /** Litter a wild one snaps up (Jurassic World: they mistook the visitors' litter for food). */
    private static final Set<Item> LITTER = Set.of(Items.BREAD, Items.COOKIE, Items.APPLE, Items.MELON_SLICE, Items.CARROT,
            Items.BAKED_POTATO, Items.PUMPKIN_PIE, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.BEETROOT, Items.WHEAT, Items.CAKE);

    /** How far the herd's calls carry; how far a scatter spreads to the rest of the herd. */
    public static final double HERD_RANGE = 16.0D;
    /** How far off a tamed one hears / smells danger coming for its owner. */
    public static final double WARNING_RANGE = 28.0D;
    private static final String[] DIRECTIONS = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};

    private int herdSize = 1;
    private int herdCheck;
    // ---- scattering & hiding
    /** This one's own way, when the herd scatters (an angle off "straight away", radians). */
    private float scatterBias;
    private int scatterCooldown;
    private boolean wasFleeing;
    private int hideTicks;
    // ---- tamed: the decoy, the early warning, foraging
    @Nullable
    private LivingEntity decoyTarget;
    private int decoyTicks;
    private int warnCooldown = 60;
    private int forageCooldown = 200;
    // ---- calls
    private int callCooldown;
    private int contactCooldown = 100;
    private boolean calling;
    private boolean alarm;

    public Microceratus(EntityType<? extends Microceratus> type, Level level) {
        super(type, level);
        this.xpReward = 1;
        // the big head on its short neck, the tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.4F, 3.0F);
        this.placePart("neck", 2.4F, 2.6F);
        this.placePart("tail_base", -2.0F, 2.2F);
        this.placePart("tail_mid", -3.6F, 2.0F);
        this.placePart("tail_tip", -5.2F, 1.8F);
    }

    public static AttributeSupplier.Builder createMicroceratusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a plant-eater: it never lies in wait and never goes for meat (it crops plants instead: MicroceratusGoals.Nibble)
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.addPetGoals();                                                // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(2, new MicroceratusGoals.Hide(this));     // keeping still in the undergrowth
        this.goalSelector.addGoal(2, new MicroceratusGoals.Decoy(this));    // running rings round its owner's attacker
        this.goalSelector.addGoal(5, new MicroceratusGoals.Forage(this));   // sniffing out berries & mushrooms (tamed)
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 10.0D, 4));     // bringing them back; snapping up litter (wild)
        this.goalSelector.addGoal(7, new MicroceratusGoals.Nibble(this));   // cropping ferns, grass, flowers, berries
        this.goalSelector.addGoal(9, new PetPackGoal(this, 8.0D));          // the wild herd keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Microceratus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (herd of " + this.herdSize + (this.isHiding() ? ", hiding)" : ")");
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
        return MICROCERA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Tiny and nimble: it darts and jinks, turning on the spot. */
    @Override
    public float turnAgility() {
        return 3.0F;
    }

    @Override
    public double followStartDistance() {
        return 6.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.0D;
    }

    /** A plant-eater: never a predator's rival, only its quarry. */
    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** Wild: how many adults are in its herd (itself included). */
    public int getHerdSize() {
        return this.herdSize;
    }

    /** Keeping still in the undergrowth after a scatter (synced: Jade, the model's crouch). */
    public boolean isHiding() {
        return this.petFlag(FLAG_SPECIES_1);
    }

    /** Running rings round an attacker (synced). */
    public boolean isDecoying() {
        return this.petFlag(FLAG_SPECIES_2);
    }

    /** Hidden in the undergrowth, it's hard to pick out: a predator only finds it when it is almost on top of it. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isHiding() && this.distanceToSqr(predator) > 4.0D * 4.0D) return false;
        return super.isQuarryFor(predator);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.microceraTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.MICROCERA_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.stopHiding();
        this.scatterCooldown = 0;
    }

    /** Fed by hand, a wild one calls - the herd, reassured, stops running from that player for a while. */
    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        this.stopHiding();
        if (!wasWild || this.isTame()) return;
        this.call(false);
        this.scatterCooldown = Math.max(this.scatterCooldown, 400);
        for (Microceratus mate : this.packmates(Microceratus.class, HERD_RANGE)) {
            mate.scatterCooldown = Math.max(mate.scatterCooldown, 200);
            if (!mate.isPeering()) mate.peerAt(player, 60);
        }
    }

    /** Tamed: it brings back what it foraged (PetFetchGoal delivers it); it doesn't fetch other things. */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    /** Wild: litter it takes for food. */
    @Override
    public boolean wildTakes(ItemEntity item) {
        return IndominusConfig.microceraLitter() && !this.isTame() && LITTER.contains(item.getItem().getItem())
                && (this.isHungry() || this.random.nextInt(3) == 0);
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame()) this.eatHeld();
    }

    /** It only stands up to something its own size (a beak nip); anything bigger it runs from. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (!super.isHuntable(e)) return false;
        return e.getBbWidth() * e.getBbHeight() <= 0.45F;
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;                                                     // a plant-eater
    }

    // =========================================================================== scattering & hiding

    /** Cover a tiny animal can vanish into: tall grass, ferns, bushes, flowers, low leaves. */
    public static boolean isCover(BlockState state) {
        if (!state.getFluidState().isEmpty()) return false;
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.DEAD_BUSH) || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.LEAVES) || state.is(Blocks.AZALEA) || state.is(Blocks.FLOWERING_AZALEA);
    }

    /** Is it standing in cover now? */
    public boolean inCover() {
        return isCover(this.level().getBlockState(this.blockPosition())) || isCover(this.level().getBlockState(this.blockPosition().above()));
    }

    /**
     * Scattering: each one runs its own way (straight away from the danger, bent by its own bias - the herd bursts apart
     * in every direction), and makes for cover in that direction if there is any.
     */
    @Nullable
    @Override
    public Vec3 fleePoint(Vec3 from, int radius) {
        if (!IndominusConfig.microceraScatter()) return super.fleePoint(from, radius);
        Vec3 away = this.position().subtract(from);
        double base = away.horizontalDistanceSqr() < 1.0E-4D ? this.random.nextDouble() * Math.PI * 2.0D : Math.atan2(away.z, away.x);
        base += this.scatterBias;
        for (int i = 0; i < 16; i++) {
            double a = base + (this.random.nextDouble() - 0.5D) * 0.9D;
            double d = 4.0D + this.random.nextDouble() * 9.0D;
            int x = Mth.floor(this.getX() + Math.cos(a) * d);
            int z = Mth.floor(this.getZ() + Math.sin(a) * d);
            int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - this.getY()) > 3.0D) continue;
            BlockPos p = new BlockPos(x, y, z);
            if (isCover(this.level().getBlockState(p)) && from.distanceToSqr(Vec3.atCenterOf(p)) > this.position().distanceToSqr(from)) {
                return Vec3.atBottomCenterOf(p);
            }
        }
        double a = base + (this.random.nextDouble() - 0.5D) * 0.5D;
        int x = Mth.floor(this.getX() + Math.cos(a) * radius);
        int z = Mth.floor(this.getZ() + Math.sin(a) * radius);
        int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(y - this.getY()) > 6.0D) return super.fleePoint(from, radius);
        return new Vec3(x + 0.5D, y, z + 0.5D);
    }

    /** Startled by {@code from}: it squeaks, jumps and bolts its own way. */
    public void scatter(Entity from, int ticks) {
        if (this.isSitting() || this.isTame() && this.isBaby() || this.trusts(from)) return;
        if (this.isSleeping()) this.wakeUp();
        this.stopHiding();
        this.scatterBias = (this.random.nextFloat() - 0.5F) * (IndominusConfig.microceraScatter() ? 3.4F : 0.6F);
        this.scatterCooldown = 60;
        if (this.getFleeFrom() == null && !this.isActionLocked()) this.playAction(IndominusAction.STARTLE);
        this.flee(from, ticks);
    }

    /** Hunted by a predator (IndominusRex.tickPreyFlight): a wild herd scatters; a tamed one just runs. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (!this.isTame() && this.getFleeFrom() == null && this.scatterCooldown <= 0) {
            this.scatterHerd(predator, Math.max(ticks, 100));
            return;
        }
        super.fleeFrom(predator, ticks);
    }

    /** The whole herd within {@link #HERD_RANGE} bursts apart, one alarm squeak first. */
    public void scatterHerd(Entity from, int ticks) {
        ModLog.debug("{} (herd of {}) startled by {} - the herd scatters", ModLog.who(this), this.herdSize, ModLog.who(from));
        this.call(true);
        this.scatter(from, ticks);
        for (Microceratus mate : this.packmates(Microceratus.class, HERD_RANGE)) {
            mate.callCooldown = Math.max(mate.callCooldown, 30);
            mate.scatter(from, ticks + mate.random.nextInt(30));
        }
    }

    public void startHiding(int ticks) {
        this.hideTicks = ticks;
        this.setPetFlag(FLAG_SPECIES_1, true);
        this.getNavigation().stop();
        ModLog.debug("{} hides in the undergrowth", ModLog.who(this));
    }

    public void stopHiding() {
        this.hideTicks = 0;
        this.setPetFlag(FLAG_SPECIES_1, false);
    }

    /** What startles a wild herd: a player walking or running at it (sneak up slowly and it lets you come), a hunter. */
    private void tickSkittish() {
        if (--this.herdCheck <= 0) {
            this.herdCheck = 20;
            int n = 1;
            for (Microceratus mate : this.packmates(Microceratus.class, HERD_RANGE)) if (!mate.isBaby()) n++;
            this.herdSize = n;
        }
        if (this.scatterCooldown > 0) this.scatterCooldown--;
        // a scatter ended in cover: keep still there for a while
        boolean fleeing = this.getFleeFrom() != null;
        if (this.wasFleeing && !fleeing && !this.isTame() && this.inCover()) this.startHiding(200 + this.random.nextInt(200));
        this.wasFleeing = fleeing;
        if (this.hideTicks > 0 && --this.hideTicks == 0) this.stopHiding();
        if (this.tickCount % 5 != 0 || this.isSleeping() && this.random.nextInt(3) != 0) return;
        // a big hunter close by: the alarm - everyone scatters (tamed ones too)
        if (this.tickCount % 20 == 0 && this.scatterCooldown <= 0) {
            IndominusRex rex = this.bigPredatorInSight(this.isHiding() ? 5.0D : 14.0D);
            if (rex != null && !rex.isHerbivore() && (rex.getTarget() == this || this.distanceToSqr(rex) < 9.0D * 9.0D || rex.getTarget() != null)) {
                if (this.isTame()) {
                    this.call(true);
                    this.flee(rex, 100);
                } else {
                    this.scatterHerd(rex, 140);
                }
                return;
            }
        }
        if (this.isTame() || this.scatterCooldown > 0 || fleeing) return;
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 12.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null) return;
        double d = this.distanceTo(p);
        boolean holdsFood = this.isFood(p.getMainHandItem()) || this.isFood(p.getOffhandItem());
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = v.horizontalDistanceSqr() > 0.012D && v.x * to.x + v.z * to.z > 0.0D;
        boolean startled;
        if (p.isShiftKeyDown()) {
            startled = d < 1.2D && !holdsFood;                                // creeping up slowly: it lets you come
        } else {
            startled = p.isSprinting() && d < 12.0D || rushing && d < 8.0D || d < (holdsFood ? 2.5D : 4.5D);
        }
        if (startled && (this.clearSight(p) || d < 4.0D)) {
            this.scatterHerd(p, 80 + this.random.nextInt(40));
        } else if (d < 10.0D && !this.isPeering() && !this.isHiding() && this.random.nextInt(12) == 0) {
            this.peerAt(p, 30 + this.random.nextInt(40));
        }
    }

    // =========================================================================== the companion abilities (tamed)

    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.warnCooldown > 0) this.warnCooldown--;
        if (this.forageCooldown > 0) this.forageCooldown--;
        if (this.warnCooldown > 0 || (this.tickCount + this.getId()) % 20 != 0 || !IndominusConfig.microceraEarlyWarning()) return;
        if (this.isSleeping() && this.random.nextInt(4) != 0) return;
        Mob threat = null;
        double best = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(WARNING_RANGE, 10.0D, WARNING_RANGE),
                m -> m.isAlive() && !this.isFriend(m) && !this.trusts(m) && !m.isInvisible())) {
            boolean hostile = m instanceof Enemy && !(m instanceof net.minecraft.world.entity.monster.Slime s && s.isTiny())
                    || m instanceof IndominusRex rex && !rex.isHerbivore() && !rex.isBaby() && !(rex instanceof SmallPetDinosaur)
                    && (rex.getTarget() == owner || rex.killsOnSight() || rex.isHungry());
            if (!hostile) continue;
            double d = m.distanceToSqr(owner);
            if (d < 6.0D * 6.0D && m.getTarget() != owner) continue;            // (right beside you and minding its own business)
            if (d < best) {
                best = d;
                threat = m;
            }
        }
        if (threat == null) return;
        this.warn(owner, threat);
    }

    /** The early warning: an alarm squeak, which way the danger is, and a burst of speed for its owner. */
    private void warn(LivingEntity owner, Mob threat) {
        this.warnCooldown = 400;
        for (Microceratus mate : this.packmates(Microceratus.class, 32.0D)) mate.warnCooldown = Math.max(mate.warnCooldown, 300);
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.turnBodyToward(threat.getX(), threat.getZ(), 90.0F);
        this.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        this.call(true);
        owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, false, true, true), this);
        if (owner instanceof Player p) {
            double dx = threat.getX() - owner.getX();
            double dz = threat.getZ() - owner.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;   // Minecraft yaw: 0 = south, 90 = west
            int i = Math.floorMod(Math.round(Mth.wrapDegrees(yaw) / 45.0F), 8);
            int dist = Mth.floor(Math.sqrt(dx * dx + dz * dz));
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.microceratus.warning", this.getDisplayName(),
                    threat.getDisplayName(), Component.translatable("message.prehistoricreborn.microceratus.dir." + DIRECTIONS[i]), dist), true);
        }
        ModLog.debug("{} warns {} of {}", ModLog.who(this), owner.getName().getString(), ModLog.who(threat));
    }

    public boolean canForage() {
        return IndominusConfig.microceraForaging() && this.forageCooldown <= 0 && this.isFollowing() && !this.isBaby()
                && !this.isCarrying() && this.getTarget() == null && this.getFleeFrom() == null && !this.isDecoying();
    }

    public void foraged(boolean found) {
        this.forageCooldown = found ? 300 + this.random.nextInt(300) : 160 + this.random.nextInt(160);
    }

    /** What it gets from a plant it forages (null: nothing there for it) - and harvests it (server). */
    @Nullable
    public ItemStack harvest(BlockPos pos, boolean simulate) {
        BlockState st = this.level().getBlockState(pos);
        boolean grief = this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        if (st.getBlock() instanceof SweetBerryBushBlock && st.getValue(SweetBerryBushBlock.AGE) >= 2) {
            int n = st.getValue(SweetBerryBushBlock.AGE) == 3 ? 2 + this.random.nextInt(2) : 1;
            if (!simulate) this.level().setBlock(pos, st.setValue(SweetBerryBushBlock.AGE, 1), 2);
            return new ItemStack(Items.SWEET_BERRIES, n);
        }
        if ((st.is(Blocks.CAVE_VINES) || st.is(Blocks.CAVE_VINES_PLANT)) && st.getValue(net.minecraft.world.level.block.CaveVines.BERRIES)) {
            if (!simulate) this.level().setBlock(pos, st.setValue(net.minecraft.world.level.block.CaveVines.BERRIES, false), 2);
            return new ItemStack(Items.GLOW_BERRIES);
        }
        if (!grief) return null;
        if (st.is(Blocks.BROWN_MUSHROOM) || st.is(Blocks.RED_MUSHROOM)) {
            if (!simulate) this.level().removeBlock(pos, false);
            return new ItemStack(st.getBlock().asItem());
        }
        if (IndominusConfig.microceraPickFlowers() && st.is(BlockTags.SMALL_FLOWERS) && !st.is(Blocks.WITHER_ROSE)
                && !st.is(Blocks.TORCHFLOWER) && st.getBlock().asItem() != Items.AIR) {
            if (!simulate) this.level().removeBlock(pos, false);
            return new ItemStack(st.getBlock().asItem());
        }
        return null;
    }

    /** The decoy: instead of fighting what attacks (or what is attacked by) its owner, it runs rings round it. */
    @Override
    public void defend(LivingEntity target) {
        if (!IndominusConfig.microceraDecoy() || !(target instanceof Mob)) {
            if (target.getBbWidth() * target.getBbHeight() <= 0.45F) super.defend(target);   // something its own size: a nip
            return;
        }
        if (this.isSitting() || this.isBaby() || target == this || this.isFriend(target) || !target.isAlive()) return;
        boolean fresh = this.decoyTarget != target;
        this.decoyTarget = target;
        this.decoyTicks = 300;
        if (!fresh) return;
        ModLog.debug("{} runs rings round {} to draw it off its owner", ModLog.who(this), ModLog.who(target));
        for (Microceratus mate : this.packmates(Microceratus.class, 24.0D)) {
            if (mate.decoyTarget != target && !mate.isSitting() && !mate.isBaby()) mate.defend(target);
        }
    }

    @Nullable
    public LivingEntity getDecoyTarget() {
        return this.decoyTicks > 0 && this.decoyTarget != null && this.decoyTarget.isAlive() ? this.decoyTarget : null;
    }

    public void setDecoying(boolean on) {
        this.setPetFlag(FLAG_SPECIES_2, on);
    }

    public void endDecoy() {
        this.decoyTicks = 0;
        this.decoyTarget = null;
        this.setDecoying(false);
    }

    /** Running rings round an attacker it dodges most of its blows; hurt by something bigger it bolts (and scatters the herd). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity src = source.getEntity();
        if (!this.level().isClientSide() && this.isDecoying() && src != null && src == this.getDecoyTarget() && this.random.nextFloat() < 0.6F) {
            this.dodge(src);
            return false;
        }
        if (!this.level().isClientSide()) this.stopHiding();
        return super.hurt(source, amount);
    }

    private void dodge(Entity from) {
        Vec3 away = this.position().subtract(from.position());
        away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
        Vec3 side = new Vec3(-away.z, 0.0D, away.x).scale(this.random.nextBoolean() ? 1.0D : -1.0D);
        Vec3 hop = away.scale(0.25D).add(side.scale(0.35D));
        this.setDeltaMovement(hop.x, 0.3D, hop.z);
        this.hasImpulse = true;
        this.playAction(IndominusAction.STARTLE);
        ModLog.debug("{} dodges {}", ModLog.who(this), ModLog.who(from));
    }

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (attacker.getBbWidth() * attacker.getBbHeight() <= 0.45F) return;   // something its size: it nips back (provoke)
        this.setTarget(null);
        if (this.isTame()) {
            if (attacker instanceof Mob && !this.trusts(attacker)) {
                this.defend(attacker);
                for (Microceratus mate : this.packmates(Microceratus.class, 16.0D)) mate.defend(attacker);
                if (this.isDecoying() && this.getDecoyTarget() == attacker) return;     // it keeps dodging round it
            }
            this.flee(attacker, 60);
            this.call(true);
            return;
        }
        this.scatterHerd(attacker, 120);
    }

    // =========================================================================== calls

    /** Its alarm at a frightening sound (SoundFrightGoal): the alarm call. */
    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the herd's contact chirp, or the alarm squeak. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 30 + this.random.nextInt(30);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.MICROCERA_ALARM.get() : ModSounds.MICROCERA_CALL.get(), alarmCall ? 1.2F : 0.9F, this.getVoicePitch());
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

    /** "Very communicative": the herd keeps in touch with soft calls, answered by the others. */
    private void tickContact() {
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.contactCooldown > 0) {
            this.contactCooldown--;
            return;
        }
        this.contactCooldown = 200 + this.random.nextInt(300);
        if (this.isSleeping() || this.isHiding() || this.getFleeFrom() != null || this.isBaby() || this.herdSize < 2 && !this.isTame()) return;
        this.call(false);
        for (Microceratus mate : this.packmates(Microceratus.class, HERD_RANGE)) {
            if (mate.random.nextInt(3) == 0 && !mate.isHiding()) {
                mate.contactCooldown = Math.max(mate.contactCooldown, 20 + mate.random.nextInt(30));
            }
        }
    }

    // =========================================================================== no roaring, no threat display

    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            return;
        }
        super.playAction(action);
    }

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        return false;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.decoyTicks > 0 && --this.decoyTicks == 0) this.endDecoy();
        this.tickSkittish();
        this.tickContact();
    }

    /** Active by day; it rests in the heat of the day (hidden in the undergrowth) and sleeps at night. */
    @Override
    public boolean isRestTime() {
        long time = this.level().getDayTime() % 24000L;
        return time > 5500L && time < 7000L || this.level().isNight();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.microceraNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.microceraMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.microceraAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.microceraArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Microceratus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MICROCERATUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Microceratus baby = ModEntities.MICROCERATUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Microceratus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkMicroceratusSpawnRules(EntityType<Microceratus> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                      net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.hideTicks > 0) tag.putInt("HideTicks", this.hideTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getInt("HideTicks") > 0) this.startHiding(tag.getInt("HideTicks"));
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.MICROCERA_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.MICROCERA_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.MICROCERA_CALL.get() : ModSounds.MICROCERA_AMBIENT.get();
            case STARTLE -> ModSounds.MICROCERA_ALARM.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.MICROCERA_ATTACK.get();
            case HISS, SNARL, FRILL_DISPLAY -> ModSounds.MICROCERA_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN, SNIFF -> ModSounds.MICROCERA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.0F;
            case CHIRP, ALERT_SNAP -> this.calling ? (this.alarm ? 1.2F : 0.9F) : 0.6F;
            case STARTLE -> 0.9F;
            case HISS, SNARL -> 0.8F;
            case SNIFF -> 0.3F;
            default -> super.volumeFor(action) * 0.3F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isHiding()) return null;
        return this.getTarget() != null ? ModSounds.MICROCERA_THREAT.get() : ModSounds.MICROCERA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MICROCERA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MICROCERA_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.05F) + (this.random.nextFloat() - 0.5F) * 0.14F;
    }

    // ---- footsteps: the step sound of whatever block it scampers over, very quiet

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.GRASS;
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
        return this.stepType().getPitch() * (1.4F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.02F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }
}
