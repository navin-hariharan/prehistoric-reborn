package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.BeelzebufoGoals;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.ai.StealthRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Beelzebufo ampinga - the "devil frog" of the Late Cretaceous of Madagascar (the Maevarano Formation, ~70 million years
 * ago), the biggest frog known: ~40 cm and ~4.5 kg (Evans, Jones & Krause 2008), a round, squat frog with a huge head and
 * an enormous mouth, the skull roof armoured with rough bone, probably a sit-and-wait ambush hunter like its look-alikes,
 * the South American horned frogs (Ceratophrys, the "Pac-Man frogs"), with a bite strong enough (500-2200 N: Lappin et
 * al. 2017) to take lizards, small crocodiles - and baby dinosaurs (Prehistoric Planet's devil frog leaps out of a puddle
 * and swallows a Masiakasaurus hatchling whole; its males call at the waterholes). It rides on the shared animal brain
 * (senses, hunting, hunger, breeding), a natural predator ({@link #killsOnSight()} false), a small one - it hunts
 * players only in a group or when they are hurt - never tamed, never a mount, with:
 * <ul>
 *   <li><b>The ambush</b> (BeelzebufoGoals.Ambush): hungry, it digs itself backwards into mud, soft earth or the shallows
 *       of a pond - only the top of its armoured head and its eyes showing - and waits; hungry, it raises a hind foot and
 *       WRIGGLES ITS TOES like a worm (the pedal lure of the horned frogs) and small animals come to look. Whatever comes
 *       within reach it strikes at from the mud: a lunging gulp, or a LEAP.</li>
 *   <li><b>The gulp</b>: its huge mouth swallows small animals WHOLE - chickens, rabbits, frogs, silverfish, baby
 *       dinosaurs (even its own kind's froglets, if they are not family); anything bigger it bites and HANGS ON
 *       (horned frogs do not let go: the bitten one is slowed while it worries it).</li>
 *   <li><b>The tongue</b> (ARK's Beelzebufo): it flicks out its broad sticky tongue at insects and small slimes up to
 *       four blocks off and reels them in - and an insect gives "cementing paste" (a slime ball; a magma cube, magma
 *       cream).</li>
 *   <li><b>The hop and the leap</b>: faster than a crawl it hops like a frog; it leaps gaps (the agile build) and lands
 *       unhurt from a height.</li>
 *   <li><b>The armoured head</b>: a blow from in front strikes its bony head shield (a quarter of it is turned).</li>
 *   <li><b>The threat</b>: something too big to eat comes close - it PUFFS ITSELF UP, rises tall, gapes and screams (and
 *       is harder to hurt while puffed); come closer and it bites. Picked up - handled - it bites the hand.</li>
 *   <li><b>The chorus</b>: at night and in the rain, near water, the males call - a long, deep call that carries 48
 *       blocks - and the others answer; females come to the caller. A loud noise silences the chorus.</li>
 *   <li><b>Spawn and tadpoles</b>: a pair lays a clutch of spawn in the water (a jelly clutch: BeelzebufoEggBlock); 2-4
 *       TADPOLES hatch - legless, finned swimmers that cannot leave the water (out of it they dry out) - which grow legs,
 *       lose their tails and climb out as FROGLETS, then grow up. Spawn on dry land hatches straight into froglets (as in
 *       the frogs that skip the tadpole). Feed a tadpole or a froglet slime balls and it grows faster.</li>
 *   <li>Four skins: Ceratophrys (the horned-frog green with dark blotches), Dark Olive, Pac-Man (the orange-red pet
 *       morph) and Muddy. Male and female; never tamed; never a mount.</li>
 * </ul>
 */
public class Beelzebufo extends IndominusRex {

    /** Renderer scale: ~0.8 blocks across, ~1.1 blocks from the snout to the rump, ~0.5 blocks tall sitting. */
    public static final float BEELZ_MODEL_SCALE = 0.5F;
    /** The skins, by variant id (textures/entity/beelzebufo/<name>.png). Saved to NBT and spawn: never reorder. */
    public static final String[] VARIANT_NAMES = {"ceratophrys", "dark_olive", "pacman", "muddy"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/beelzebufo/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/beelzebufo/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The insects its tongue takes (and the paste they give), by entity id path. */
    public static final Set<String> INSECTS = Set.of("silverfish", "endermite", "bee", "cave_spider");

    /** The tongue's reach (adult blocks) and the reach of a strike from the mud. */
    public static final double TONGUE_RANGE = 4.0D;
    public static final double STRIKE_RANGE = 3.2D;
    /** How far its toes lure small animals from (blocks). */
    public static final double LURE_RANGE = 10.0D;
    /** How far the call carries (the others answer within it). */
    public static final double CALL_RANGE = 48.0D;
    /** A blow from in front: the share the bony head shield turns; puffed up: the share the air-filled body takes off. */
    private static final float SHIELD = 0.25F, PUFFED = 0.25F;
    /** Metamorphosis: the growth (0 hatched .. 1 grown) by which the legs are out / the tail is gone. */
    public static final float LEGS_OUT = 0.45F, TAIL_GONE = 0.7F;

    private static final EntityDataAccessor<Byte> DATA_FROG = SynchedEntityData.defineId(Beelzebufo.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_GROWTH = SynchedEntityData.defineId(Beelzebufo.class, EntityDataSerializers.BYTE);
    private static final int F_BURIED = 1, F_INFLATED = 2, F_LURING = 4, F_DIRECT = 8;

    // ---- server
    private int buryCooldown = 200;
    private int buryTicks;
    @Nullable
    private BlockPos burySpot;
    private boolean buryHunting;
    private int inflateTicks;
    private int inflateCooldown;
    @Nullable
    private LivingEntity threat;
    private int tongueCooldown;
    private int leapCooldown;
    @Nullable
    private LivingEntity latched;
    private int latchTicks;
    private int callCooldown = 400;
    private int answerIn = -1;
    private int dryTicks;
    private int groupNear = 1;
    private boolean nestInWater;
    // ---- client
    private final com.prehistoricreborn.entity.anim.BeelzebufoHop.State hop = new com.prehistoricreborn.entity.anim.BeelzebufoHop.State();
    private float buriedBlend, buriedBlendO, inflateBlend, inflateBlendO, lureBlend, lureBlendO;

    public Beelzebufo(EntityType<? extends Beelzebufo> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        // the huge head right in front; no neck, no tail: those hitboxes sit inside the round body
        this.placePart("head", 1.05F, 0.0F);
        this.placePart("neck", 0.55F, 0.0F);
        this.placePart("tail_base", -0.3F, 0.0F);
        this.placePart("tail_mid", -0.4F, 0.0F);
        this.placePart("tail_tip", -0.5F, 0.0F);
    }

    public static AttributeSupplier.Builder createBeelzebufoAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.7D)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a frog cares nothing for its spawn or its young: no nest guarding, the tadpoles do not trail after the adults
        this.goalSelector.removeAllGoals(g -> g instanceof FollowParentGoal || g instanceof IndominusTendNestGoal);
        this.goalSelector.addGoal(2, new BeelzebufoGoals.Ambush(this));
        this.goalSelector.addGoal(2, new BeelzebufoGoals.TadpoleSwim(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FROG, (byte) 0);
        builder.define(DATA_GROWTH, (byte) 100);
    }

    private boolean flag(int f) {
        return (this.entityData.get(DATA_FROG) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_FROG);
        this.entityData.set(DATA_FROG, (byte) (on ? b | f : b & ~f));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Beelzebufo";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTadpole()) return name + " (tadpole)";
        if (this.isBuried()) return name + (this.buryHunting ? " (buried, lying in wait)" : " (buried, resting)");
        if (this.isInflated()) return name + " (puffed up)";
        if (this.latched != null) return name + " (hanging on to " + ModLog.who(this.latched) + ")";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** Swamps the muddy skin, jungles the horned frog's green, dry savanna and badlands the orange-red. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        if (biome.is(BiomeTags.HAS_SWAMP_HUT) || biome.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)) {
            this.setVariantId(this.random.nextBoolean() ? 3 : 1);
        } else if (biome.is(BiomeTags.IS_JUNGLE) && this.random.nextInt(3) != 0) {
            this.setVariantId(0);
        } else if ((biome.is(BiomeTags.IS_SAVANNA) || biome.is(BiomeTags.IS_BADLANDS)) && this.random.nextInt(3) != 0) {
            this.setVariantId(2);
        } else {
            this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
        }
    }

    @Override
    public float modelScale() {
        return BEELZ_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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
    protected boolean breaksLeaves() {
        return false;
    }

    /** A frog's weapons are its mouth and its tongue: no tail, no claws, no stomp. */
    @Override
    public boolean canWhip(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canStomp(LivingEntity target) {
        return false;
    }

    /** Its call does not make anyone flinch. */
    @Override
    protected boolean roarShakesPlayers() {
        return false;
    }

    // =========================================================================== state (synced)

    public boolean isBuried() {
        return this.flag(F_BURIED);
    }

    public boolean isInflated() {
        return this.flag(F_INFLATED);
    }

    public boolean isLuring() {
        return this.flag(F_LURING);
    }

    /** Hatched on dry land: no tadpole stage (a direct developer). */
    public boolean isDirectDeveloper() {
        return this.flag(F_DIRECT);
    }

    public void setDirectDeveloper(boolean direct) {
        this.setFlag(F_DIRECT, direct);
    }

    /** 0 just hatched .. 1 grown up (synced in percent). */
    public float growth() {
        return this.entityData.get(DATA_GROWTH) / 100.0F;
    }

    private float serverGrowth() {
        return this.isBaby() ? Mth.clamp(1.0F + this.getAge() / 24000.0F, 0.0F, 1.0F) : 1.0F;
    }

    /** A legless tadpole: it lives in the water. */
    public boolean isTadpole() {
        return this.isBaby() && !this.isDirectDeveloper() && this.growth() < LEGS_OUT && IndominusConfig.beelzTadpoles();
    }

    /** Client, 0..1: how much of a legless tadpole it still is (the legs growing out through the froglet stage). */
    public float tadpoleBlend() {
        if (!this.isBaby() || this.isDirectDeveloper() || !IndominusConfig.beelzTadpoles()) return 0.0F;
        return 1.0F - smooth01((this.growth() - 0.3F) / (LEGS_OUT - 0.3F));
    }

    /** Client, 0..1: the tadpole's tail (shrinking away after the legs are out). */
    public float tailBlend() {
        if (!this.isBaby() || this.isDirectDeveloper() || !IndominusConfig.beelzTadpoles()) return 0.0F;
        return 1.0F - smooth01((this.growth() - LEGS_OUT) / (TAIL_GONE - LEGS_OUT));
    }

    private static float smooth01(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** Client: its hop cycle (one per hop), its own ground speed (own blocks per tick, smoothed) and the blend into the hop. */
    public float hopPhase(float pt) {
        return this.hop.phase(pt);
    }

    public float groundSpeed(float pt) {
        return this.hop.speed(pt);
    }

    public float hopBlend(float pt) {
        return this.hop.blend(pt);
    }

    public float buriedBlend(float pt) {
        return Mth.lerp(pt, this.buriedBlendO, this.buriedBlend);
    }

    public float inflateBlend(float pt) {
        return Mth.lerp(pt, this.inflateBlendO, this.inflateBlend);
    }

    public float lureBlend(float pt) {
        return Mth.lerp(pt, this.lureBlendO, this.lureBlend);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.buriedBlendO = this.buriedBlend;
            this.inflateBlendO = this.inflateBlend;
            this.lureBlendO = this.lureBlend;
            this.buriedBlend = approach(this.buriedBlend, this.isBuried() ? 1.0F : 0.0F, 0.06F);
            this.inflateBlend = approach(this.inflateBlend, this.isInflated() ? 1.0F : 0.0F, 0.12F);
            this.lureBlend = approach(this.lureBlend, this.isLuring() && this.isBuried() ? 1.0F : 0.0F, 0.08F);
            // the hop: counted off over the ground it covers, in its own size (com.prehistoricreborn.entity.anim.BeelzebufoHop)
            double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
            float d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d > 2.0F || this.isInWater()) d = 0.0F;                      // (a teleport; swimming is the frog kick)
            float own = Math.max(0.05F, this.sizeScale() / BEELZ_MODEL_SCALE);
            this.hop.tick(d / own);
            if (this.isBuried() && this.buriedBlend < 0.95F && this.random.nextInt(3) == 0) this.mudPuff();
        }
    }

    private static float approach(float v, float to, float step) {
        return v + Mth.clamp(to - v, -step, step);
    }

    /** A puff of whatever it digs into (client). */
    private void mudPuff() {
        BlockState under = this.level().getBlockState(this.getOnPos());
        if (under.isAir()) return;
        this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getRandomX(0.6D), this.getY() + 0.1D,
                this.getRandomZ(0.6D), 0.0D, 0.1D, 0.0D);
    }

    // =========================================================================== temperament

    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Small: a meal (or a nuisance) for the big predators, not a rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** Its froglets are fair game for anything big enough - its own kind included, if not family (horned frogs eat each other). */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isBaby() && dwarfs(predator, this)) return !(predator instanceof Beelzebufo b) || !b.getClan().equals(this.getClan());
        return super.isQuarryFor(predator);
    }

    /**
     * Players: the small-carnivore rule - two or more of them together ([beelzebufo] groupSizeForPlayers) go for a healthy
     * player; a lone one only a hurt ([aggression] smallCarnivoreHurtFraction) or sleeping one.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (!(entity instanceof Player p)) return true;
        return StealthRules.smallHunterAttacks(this.groupNear, IndominusConfig.beelzGroupForPlayers(), p.getHealth(), p.getMaxHealth(),
                IndominusConfig.smallCarnivoreHurtFraction(), p.isSleeping());
    }

    /** Its group (itself included, adults within 16 blocks, counted every second). */
    public int groupSize() {
        return this.groupNear;
    }

    /** Food: small animals it can swallow, close by (it does not chase far: an ambush hunter); and baby dinosaurs. */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (this.distanceToSqr(e) > 12.0D * 12.0D) return false;
        if (e instanceof IndominusRex r && r.isBaby() && this.canHunt() && (this.wantsFood() || this.needsHealing()) && this.gulpable(e)
                && !(r instanceof Beelzebufo b && b.getClan().equals(this.getClan()))) {
            return true;
        }
        return super.isPrey(e) || this.isInsect(e) && this.canHunt() && (this.wantsFood() || this.needsHealing());
    }

    /** A hatchling of another species is something to eat - when it is small enough to swallow. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof IndominusRex r && r.isBaby() && !this.isSameSpecies(r) && this.isPrey(r) && e.isAlive() && this.canAttack(e)) return true;
        return super.isHuntable(e);
    }

    public boolean isInsect(Entity e) {
        return INSECTS.contains(EntityType.getKey(e.getType()).getPath());
    }

    /** A small slime or magma cube: the tongue takes it as a vanilla frog does. */
    private static boolean smallSlime(Entity e) {
        return e instanceof Slime s && s.getSize() <= 1;
    }

    /** Small enough to swallow whole (never a player): a chicken, a rabbit, a frog, an insect, a hatchling. */
    public boolean gulpable(Entity e) {
        if (!(e instanceof LivingEntity le) || e instanceof Player || !IndominusConfig.beelzSwallowWhole()) return false;
        if (this.isInsect(e) || smallSlime(e)) return true;
        if (e instanceof IndominusRex r && !r.isBaby() && !(r.getBbWidth() < 0.5F)) return false;
        float s = this.isBaby() ? 0.6F : 1.0F;
        return le.getBbWidth() <= this.getBbWidth() * 0.85F * s && le.getBbHeight() <= this.getBbHeight() * 1.35F * s
                && le.getHealth() <= Math.max(10.0F, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 3.0F);
    }

    // =========================================================================== attacks

    /** The hunt's special moves: the tongue at a small or insect quarry in reach, the leap at anything a few blocks off. */
    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isInWater() && !this.isBaby()) return false;
        if (this.tryTongue(target)) return true;
        if (this.isBaby() || this.leapCooldown > 0 || !this.onGround()) return false;
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (h > 2.0D && h < 5.5D && dy < 2.0D && dy > -2.5D && this.clearSight(target) && this.random.nextInt(3) == 0) {
            this.leapAt(target);
            return true;
        }
        return false;
    }

    /** The tongue: at something small (or an insect, a small slime) in reach and in front. */
    private boolean tryTongue(LivingEntity target) {
        if (!IndominusConfig.beelzTongue() || this.tongueCooldown > 0 || this.isActionLocked() || this.isTadpole()) return false;
        if (!(this.isInsect(target) || smallSlime(target) || this.gulpable(target))) return false;
        double reach = TONGUE_RANGE * this.sizeScale() / BEELZ_MODEL_SCALE + target.getBbWidth() * 0.5D;
        if (this.distanceTo(target) > reach || !this.inArc(target, 30.0D, 40.0F, false) || !this.clearSight(target)) return false;
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        this.startAttack(IndominusAction.GRAB, target);
        this.tongueCooldown = 30 + this.random.nextInt(20);
        return true;
    }

    /** A frog's leap at its quarry, mouth wide open (it lands on the hit frame). */
    public void leapAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} LEAPS at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.endBury(false);
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.7D, 4.0D, 10.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 0.9D, 0.2D, 0.65D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.leapCooldown = 50 + this.random.nextInt(40);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / BEELZ_MODEL_SCALE;
        if (action == IndominusAction.GRAB) {
            // the tongue: whatever it sticks to comes in - swallowed if small, yanked to its jaws if not
            if (target == null || !target.isAlive()) return;
            double reach = TONGUE_RANGE * s + target.getBbWidth() * 0.5D + 0.5D;
            if (this.distanceTo(target) > reach || !this.clearSight(target)) {
                ModLog.debug("{} tongue missed {}", ModLog.who(this), ModLog.who(target));
                return;
            }
            if (this.gulpable(target)) {
                this.swallow(target);
            } else {
                Vec3 pull = this.position().subtract(target.position()).normalize().scale(0.5D);
                target.setDeltaMovement(target.getDeltaMovement().add(pull.x, 0.15D, pull.z));
                target.hurtMarked = true;
                this.hurtOne(target, 0.35F, 0.0F);
            }
            return;
        }
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 1.6D * s + target.getBbWidth() + 0.6D) {
                if (this.gulpable(target)) this.swallow(target);
                else this.biteAndHold(target, 1.2F);
            } else {
                ModLog.debug("{} leap missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.BITE && target != null && target.isAlive() && this.gulpable(target)
                && this.distanceTo(target) < 1.8D * s + target.getBbWidth()) {
            this.swallow(target);
            return;
        }
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action == IndominusAction.BITE && target != null && target.isAlive() && target.getHealth() < before) this.hold(target);
    }

    /** A bite that sticks: the damage, then it hangs on. */
    private void biteAndHold(LivingEntity target, float mul) {
        float before = target.getHealth();
        this.hurtOne(target, mul, 0.1F);
        if (target.isAlive() && target.getHealth() < before) this.hold(target);
    }

    /** Horned frogs do not let go: the bitten one is slowed while it is worried (and bitten again). */
    private void hold(LivingEntity target) {
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.latched = target;
        this.latchTicks = 30;
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);
        ModLog.info("{} HANGS ON to {}", ModLog.who(this), ModLog.who(target));
    }

    private void tickHold() {
        LivingEntity t = this.latched;
        if (t == null) return;
        if (!t.isAlive() || --this.latchTicks <= 0 || this.distanceTo(t) > 2.2D * this.sizeScale() / BEELZ_MODEL_SCALE + t.getBbWidth()) {
            this.latched = null;
            return;
        }
        this.getLookControl().setLookAt(t);
        if (this.latchTicks == 15) {
            this.hurtOne(t, 0.4F, 0.0F);                              // it worries it
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
        }
    }

    /** Swallowed whole: gone (no carcass), hunger sated; an insect leaves "cementing paste" (ARK), a slime its jelly. */
    public void swallow(LivingEntity victim) {
        if (victim instanceof Player || this.level().isClientSide()) return;
        ModLog.info("{} SWALLOWS {} WHOLE", ModLog.who(this), ModLog.who(victim));
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.05D);
        }
        if (IndominusConfig.beelzCementingPaste()) {
            if (victim instanceof MagmaCube) this.spawnAtLocation(new ItemStack(Items.MAGMA_CREAM));
            else if (victim instanceof Slime || this.isInsect(victim)) this.spawnAtLocation(new ItemStack(Items.SLIME_BALL));
        }
        this.playSound(ModSounds.BEELZ_GULP.get(), 1.2F, this.getVoicePitch());
        victim.discard();
        this.onAte();
        if (!this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
    }

    // =========================================================================== damage: the head shield, the puffed body

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && amount > 0.0F && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
            Vec3 from = source.getSourcePosition();
            if (from != null && IndominusConfig.beelzHeadShield()) {
                Vec3 look = Vec3.directionFromRotation(0.0F, this.yBodyRot);
                Vec3 to = from.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                if (to.lengthSqr() > 1.0E-4D && look.dot(to.normalize()) > 0.5D) {
                    amount *= 1.0F - SHIELD;                               // the blow lands on the bony head shield
                }
            }
            if (this.isInflated()) amount *= 1.0F - PUFFED;
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (this.isBuried()) this.endBury(false);
            if (this.isTadpole()) return result;
            Entity attacker = source.getEntity();
            // whoever hurts it gets the threat - or, if it is small enough, the jaws
            if (attacker instanceof LivingEntity le && le != this && !this.isBaby()) {
                if (this.distanceTo(le) < 2.5D && !this.isActionLocked()) this.startAttack(IndominusAction.BITE, le);
                else if (IndominusConfig.beelzInflate() && !this.isInflated()) this.inflateAt(le);
            }
        }
        return result;
    }

    // =========================================================================== handled: it bites

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // slime balls: a tadpole or a froglet grows faster on them
        if (this.isBaby() && stack.is(Items.SLIME_BALL)) {
            if (!this.level().isClientSide()) {
                this.usePlayerItem(player, hand, stack);
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                this.playSound(ModSounds.BEELZ_GULP.get(), 0.5F, 1.6F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        // picked up with a bare hand: a horned frog bites the hand that handles it (a name tag, a lead, food... work as usual)
        if (stack.isEmpty() && IndominusConfig.beelzBiteWhenHandled() && !this.isTadpole() && !player.isSpectator()) {
            if (!this.level().isClientSide()) {
                ModLog.info("{} is handled by {} - it BITES", ModLog.who(this), ModLog.who(player));
                this.endBury(false);
                this.turnBodyToward(player.getX(), player.getZ(), 180.0F);
                this.playAction(IndominusAction.BITE);
                this.biteAndHold(player, this.isBaby() ? 0.5F : 0.8F);
                if (!this.isBaby() && IndominusConfig.beelzInflate()) this.inflateAt(player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== the threat: puffing up

    /** Puffs itself up at a threat (too big to eat): risen tall, gaping, screaming; it bites if it comes closer. */
    public void inflateAt(LivingEntity threat) {
        if (!IndominusConfig.beelzInflate() || this.isTadpole()) return;
        this.threat = threat;
        this.inflateTicks = 80 + this.random.nextInt(60);
        this.setFlag(F_INFLATED, true);
        this.endBury(false);
        this.turnBodyToward(threat.getX(), threat.getZ(), 90.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
        ModLog.info("{} PUFFS ITSELF UP at {}", ModLog.who(this), ModLog.who(threat));
    }

    /** Every half second: something big and too close that it is not hunting gets the threat display. */
    private void tickThreat() {
        if (this.inflateCooldown > 0) this.inflateCooldown--;
        if (this.isInflated()) {
            LivingEntity t = this.threat;
            if (--this.inflateTicks <= 0 || t == null || !t.isAlive() || this.distanceTo(t) > 10.0D) {
                this.setFlag(F_INFLATED, false);
                this.threat = null;
                this.inflateCooldown = 160;
                return;
            }
            this.getNavigation().stop();
            this.getLookControl().setLookAt(t);
            this.turnBodyToward(t.getX(), t.getZ(), 15.0F);
            if (this.distanceTo(t) < 1.6D + t.getBbWidth() * 0.5D && !this.isActionLocked() && !(t instanceof Player p && p.isCreative())) {
                this.startAttack(IndominusAction.BITE, t);              // too close: it bites
            } else if (this.tickCount % 30 == 0 && !this.isActionLocked()) {
                this.playAction(IndominusAction.HISS);
            }
            return;
        }
        if (!IndominusConfig.beelzInflate() || this.inflateCooldown > 0 || this.isBaby() || this.getTarget() != null || this.isBuried()
                || (this.tickCount + this.getId()) % 10 != 0 || this.isSleeping()) {
            return;
        }
        LivingEntity t = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5D, 2.0D, 4.5D),
                        e -> e != this && e.isAlive() && this.threatens(e) && this.canSee(e, false)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (t != null) this.inflateAt(t);
    }

    /** Too big to eat and close: a player it is not hunting, a bigger predator, a wolf or a fox. */
    private boolean threatens(LivingEntity e) {
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && !this.canHuntPlayer(p);
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !this.isAlly(r) && !(r instanceof Beelzebufo) && !dwarfs(this, r);
        return com.prehistoricreborn.entity.ecology.FoodChain.isDinoHunter(e);
    }

    // =========================================================================== the ambush: buried in the mud

    /** Ambush goal: hungry (or resting by day), not busy - a spot of mud, soft earth or the pond's shallows near by? */
    public boolean wantsToBury() {
        if (!IndominusConfig.beelzAmbush() || this.buryCooldown > 0 || this.isBaby() || this.getTarget() != null || this.isRetreating()
                || this.isFleeing() || this.isInflated() || this.latched != null || this.isInLove()
                || this.getBehaviourState() != IndominusState.IDLE && this.getBehaviourState() != IndominusState.REST) {
            return false;
        }
        boolean hungry = this.wantsFood() || this.needsHealing();
        boolean dayRest = this.level().isDay() && !this.level().isRaining() && this.random.nextInt(3) == 0;
        if (!hungry && !dayRest) {
            this.buryCooldown = 200;
            return false;
        }
        this.buryCooldown = 160;
        BlockPos spot = this.findBurySpot();
        if (spot == null) return false;
        this.burySpot = spot;
        this.buryHunting = hungry;
        this.buryTicks = (hungry ? 1600 : 2400) + this.random.nextInt(1200);
        ModLog.info("{} goes to bury itself at {} ({})", ModLog.who(this), ModLog.pos(Vec3.atBottomCenterOf(spot)),
                hungry ? "to lie in wait" : "to rest out the day");
        return true;
    }

    /** Soft ground it can dig into backwards (mud, earth, sand, clay, moss), the best near water and in cover. */
    public static boolean diggable(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.MUD) || s.is(Blocks.CLAY) || s.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || s.is(Blocks.SOUL_SOIL) || s.is(Blocks.GRAVEL);
    }

    @Nullable
    private BlockPos findBurySpot() {
        BlockPos home = this.blockPosition();
        BlockPos best = null;
        double bestScore = 0.5D;
        for (int i = 0; i < 24; i++) {
            BlockPos p = home.offset(this.random.nextInt(17) - 8, 0, this.random.nextInt(17) - 8);
            p = this.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            // the shallows: a block of water over a soft bottom
            boolean shallow = this.level().getFluidState(p.below()).is(FluidTags.WATER) && diggable(this.level().getBlockState(p.below(2)));
            if (shallow) p = p.below();
            if (Math.abs(p.getY() - home.getY()) > 4) continue;
            if (!shallow && !diggable(this.level().getBlockState(p.below()))) continue;
            Vec3 stand = Vec3.atBottomCenterOf(p);
            if (!this.bodyFits(stand)) continue;
            double score = 1.0D + (shallow ? 2.0D : 0.0D) + (this.waterNear(p, 3) ? 2.5D : 0.0D) + this.coverAround(stand, 1, 1) * 0.5D;
            score -= stand.distanceTo(this.position()) * 0.08D;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        return best;
    }

    private boolean waterNear(BlockPos p, int r) {
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-r, -1, -r), p.offset(r, 1, r))) {
            if (this.level().getFluidState(q).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Ambush goal, each tick: hop to the spot, dig in backwards, wait; the lure; strike at whatever comes. */
    public void tickBury() {
        if (this.burySpot == null || --this.buryTicks <= 0) {
            this.endBury(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.burySpot);
        if (!this.isBuried()) {
            if (this.position().distanceToSqr(spot) > 1.2D * 1.2D) {
                if (this.buryTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
                return;
            }
            this.getNavigation().stop();
            this.setFlag(F_BURIED, true);                                 // it digs in backwards with its hind feet (the model sinks)
            this.playSound(ModSounds.BEELZ_DIG.get(), 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
            ModLog.info("{} BURIES itself - only its eyes show", ModLog.who(this));
        }
        this.getNavigation().stop();
        this.setFlag(F_LURING, this.buryHunting && IndominusConfig.beelzLure());
        if (this.buryTicks % 5 != 0) return;
        // anything that steps on it: it erupts and bites (a defensive bite - whoever it is)
        Player stepper = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 1.0D + this.getBbWidth() * 0.5D,
                p -> p instanceof Player pl && !pl.isCreative() && !pl.isSpectator());
        if (stepper != null) {
            ModLog.info("{} is stepped on by {} - it ERUPTS from the mud", ModLog.who(this), ModLog.who(stepper));
            this.endBury(false);
            this.startAttack(IndominusAction.BITE, stepper);
            if (!this.canHuntPlayer(stepper)) this.inflateAt(stepper);
            return;
        }
        if (!this.buryHunting) return;
        double reach = STRIKE_RANGE * this.sizeScale() / BEELZ_MODEL_SCALE;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(TONGUE_RANGE, 2.0D, TONGUE_RANGE),
                        e -> e != this && e.isAlive() && (this.isHuntable(e) || this.isInsect(e) && this.canAttack(e))
                                && this.inArc(e, 30.0D, 60.0F, false)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) {
            double d = this.distanceTo(quarry);
            if ((this.isInsect(quarry) || smallSlime(quarry)) && this.tryTongue(quarry)) {
                ModLog.info("{} flicks its tongue from the mud at {}", ModLog.who(this), ModLog.who(quarry));
                return;
            }
            if (d <= reach + quarry.getBbWidth() * 0.5D) {
                this.strikeFrom(quarry);
                return;
            }
        }
        if (this.buryTicks % 40 == 0) this.lure();
    }

    /** Out of the mud at it: a lunging gulp close by, a leap a little further. */
    private void strikeFrom(LivingEntity quarry) {
        ModLog.info("{} STRIKES from the mud at {}", ModLog.who(this), ModLog.who(quarry));
        this.endBury(false);
        this.buryCooldown = 300;
        this.setTarget(quarry);
        double d = this.distanceTo(quarry);
        if (d > 1.8D && this.onGround()) {
            this.leapCooldown = 0;
            this.leapAt(quarry);
        } else {
            this.turnBodyToward(quarry.getX(), quarry.getZ(), 180.0F);
            this.startAttack(IndominusAction.BITE, quarry);
        }
    }

    /** The toe lure: a small animal near by comes over to see the wriggling "worm". */
    private void lure() {
        if (!IndominusConfig.beelzLure() || this.random.nextInt(3) != 0) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = this.getX() - Mth.sin(yaw) * 1.4D, fz = this.getZ() + Mth.cos(yaw) * 1.4D;
        List<Mob> lured = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(LURE_RANGE, 3.0D, LURE_RANGE),
                m -> m instanceof PathfinderMob && m.isAlive() && m.getTarget() == null && !(m instanceof IndominusRex) && this.gulpable(m)
                        && m.getNavigation().isDone() && !com.prehistoricreborn.entity.ecology.FoodChain.isOwned(m));
        if (lured.isEmpty()) return;
        Mob m = lured.get(this.random.nextInt(lured.size()));
        m.getNavigation().moveTo(fx, this.getY(), fz, 1.0D);
        ModLog.info("{} LURES {} with its wriggling toes", ModLog.who(this), ModLog.who(m));
    }

    /** Lying in wait it lets things come to it: it only goes for what comes within its strike (or what hurt it). */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && this.isBuried() && !this.level().isClientSide() && target != this.getLastHurtByMob()
                && this.distanceTo(target) > STRIKE_RANGE * this.sizeScale() / BEELZ_MODEL_SCALE + 1.0D) {
            return;
        }
        super.setTarget(target);
    }

    public boolean isBuryingOrBuried() {
        return this.burySpot != null;
    }

    public void endBury(boolean timedOut) {
        if (this.burySpot == null && !this.isBuried()) return;
        if (this.isBuried()) {
            ModLog.debug("{} digs itself out{}", ModLog.who(this), timedOut ? " (gives up waiting)" : "");
            if (timedOut && !this.isActionLocked()) this.playAction(IndominusAction.SHAKE);
        }
        this.setFlag(F_BURIED, false);
        this.setFlag(F_LURING, false);
        this.burySpot = null;
        this.buryTicks = 0;
        if (timedOut && this.buryCooldown < 400) this.buryCooldown = 400;
    }

    /** Buried, it is all but invisible: only something right on top of it (or looking for it) notices it. */
    @Override
    public boolean isSeenBy(LivingEntity viewer) {
        if (this.isBuried() && this.distanceToSqr(viewer) > 3.0D * 3.0D) return false;
        return super.isSeenBy(viewer);
    }

    // =========================================================================== the chorus

    /** The others answer a call; a female comes to the caller; a loud noise silences the chorus. */
    private void tickChorus() {
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isActionLocked() && !this.isSleeping() && !this.isBuried()) {
            this.playAction(IndominusAction.ROAR);
        }
        if (!IndominusConfig.beelzChorus() || this.isBaby() || this.isFemale() || this.callCooldown > 0 || this.getTarget() != null
                || this.isBuried() || this.isInflated() || (this.tickCount + this.getId()) % 20 != 0) {
            return;
        }
        boolean time = this.level().isNight() || this.level().isRaining();
        if (!time || !(this.isInWater() || this.waterNear(this.blockPosition(), 4)) || this.random.nextInt(20) != 0) return;
        this.callCooldown = 1200 + this.random.nextInt(1200);
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
        int answers = 0;
        ModLog.info("{} CALLS - the chorus answers", ModLog.who(this));
        for (Beelzebufo b : this.level().getEntitiesOfClass(Beelzebufo.class, this.getBoundingBox().inflate(CALL_RANGE, 16.0D, CALL_RANGE),
                b -> b != this && b.isAlive() && !b.isBaby())) {
            if (!b.isFemale()) {
                if (b.answerIn <= 0 && b.callCooldown < 200 && answers < 3) {       // a few answer, not the whole pond
                    answers++;
                    b.answerIn = 20 + this.random.nextInt(70);
                    b.callCooldown = 900 + this.random.nextInt(600);
                }
            } else if (b.getTarget() == null && !b.isBuried() && b.getAge() == 0 && b.distanceTo(this) > 3.0D && b.distanceTo(this) < 32.0D
                    && b.getNavigation().isDone()) {
                b.getNavigation().moveTo(this, SPEED_WALK);          // drawn to the caller
                ModLog.debug("{} hops toward the call of {}", ModLog.who(b), ModLog.who(this));
            }
        }
    }

    /** A loud noise: the chorus falls silent (and stays so a while). */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, com.prehistoricreborn.entity.sound.SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || source instanceof Beelzebufo || volume < 1.5F) return;
        this.callCooldown = Math.max(this.callCooldown, 600);
        this.answerIn = -1;
    }

    // =========================================================================== the tadpole

    /** A tadpole breathes with its gills: it never drowns (vanilla's tadpole is a water animal) - its air never runs out. */
    @Override
    protected int decreaseAirSupply(int air) {
        return this.isTadpole() ? air : super.decreaseAirSupply(air);
    }

    /** A tadpole cannot leave the water. */
    @Override
    public boolean readyToLeaveWater() {
        return !this.isTadpole() && super.readyToLeaveWater();
    }

    /** Out of the water a tadpole dries out (it heads back to the nearest water); in it, it swims about. */
    private void tickTadpole() {
        if ((this.tickCount + this.getId()) % 20 == 0) {
            float g = this.serverGrowth();
            this.entityData.set(DATA_GROWTH, (byte) Mth.clamp(Math.round(g * 100.0F), 0, 100));
        }
        if (!this.isTadpole()) {
            this.dryTicks = 0;
            return;
        }
        if (this.isInWater()) {
            this.dryTicks = 0;
            return;
        }
        this.dryTicks++;
        if (this.dryTicks % 20 == 0) {
            BlockPos water = this.findWater(12);
            if (water != null) this.getNavigation().moveTo(water.getX() + 0.5D, water.getY(), water.getZ() + 0.5D, SPEED_TROT);
        }
        if (this.dryTicks > 300 && this.dryTicks % 40 == 0) {
            this.hurt(this.damageSources().dryOut(), 1.0F);
        }
    }

    @Nullable
    public BlockPos findWater(int r) {
        BlockPos home = this.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 40; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, this.random.nextInt(7) - 3, this.random.nextInt(2 * r + 1) - r);
            if (!this.level().getFluidState(p).is(FluidTags.WATER)) continue;
            double d = p.distSqr(home);
            if (d < bestD) {
                bestD = d;
                best = p.immutable();
            }
        }
        return best;
    }

    // =========================================================================== the tongue at passing insects

    private void tickTongue() {
        if (this.tongueCooldown > 0) this.tongueCooldown--;
        if (!IndominusConfig.beelzTongue() || this.tongueCooldown > 0 || this.isBuried() || this.isActionLocked() || this.isTadpole()
                || this.getTarget() != null || (this.tickCount + this.getId()) % 10 != 0) {
            return;
        }
        LivingEntity bug = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(TONGUE_RANGE, 2.0D, TONGUE_RANGE),
                        e -> e.isAlive() && (this.isInsect(e) || smallSlime(e)) && this.canAttack(e)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (bug != null) {
            this.getLookControl().setLookAt(bug);
            if (this.tryTongue(bug)) ModLog.info("{} flicks its tongue at {}", ModLog.who(this), ModLog.who(bug));
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.buryCooldown > 0) this.buryCooldown--;
        if (this.leapCooldown > 0) this.leapCooldown--;
        if ((this.tickCount + this.getId()) % 20 == 0) {
            this.groupNear = 1 + this.level().getEntitiesOfClass(Beelzebufo.class, this.getBoundingBox().inflate(16.0D),
                    b -> b != this && b.isAlive() && !b.isBaby()).size();
        }
        if (this.isBuried() && (this.burySpot == null || this.isInWater() && !this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER))) {
            this.endBury(false);
        }
        this.tickHold();
        this.tickThreat();
        this.tickTongue();
        this.tickChorus();
        this.tickTadpole();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.beelzAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.beelzAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.beelzNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.beelzMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.beelzAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.beelzArmor();
    }

    // =========================================================================== breeding: spawn in the water

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Beelzebufo && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Beelzebufo;
    }

    /** The spawn goes into the water: a shallow pool near by (still water over a bottom); on dry land only if there is none. */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        for (int i = 0; i < 32; i++) {
            BlockPos p = origin.offset(this.random.nextInt(13) - 6, this.random.nextInt(5) - 2, this.random.nextInt(13) - 6);
            if (level.getFluidState(p).isSource() && level.getFluidState(p).is(FluidTags.WATER)
                    && level.getBlockState(p).is(Blocks.WATER) && !level.getFluidState(p.below()).is(FluidTags.WATER)) {
                this.nestInWater = true;
                return p;
            }
        }
        for (int i = 0; i < 32; i++) {
            BlockPos p = origin.offset(this.random.nextInt(13) - 6, this.random.nextInt(5) - 2, this.random.nextInt(13) - 6);
            if (level.getBlockState(p).is(Blocks.WATER) && level.getFluidState(p).isSource()) {
                this.nestInWater = true;
                return p;
            }
        }
        this.nestInWater = false;
        return super.findNestSpot(level);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int skin = mate instanceof Beelzebufo other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.BEELZEBUFO_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, skin)
                .setValue(com.prehistoricreborn.block.AquaticEggBlock.WATERLOGGED, this.nestInWater);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Beelzebufo young = ModEntities.BEELZEBUFO.get().create(level);
        if (young != null) {
            young.markVariantDecided();
            young.setVariantId(otherParent instanceof Beelzebufo b && this.random.nextBoolean() ? b.getVariantId() : this.getVariantId());
            young.setClan(this.getClan());
        }
        return young;
    }

    // =========================================================================== spawning & saving

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkBeelzebufoSpawnRules(EntityType<Beelzebufo> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("BeelzDirect", this.isDirectDeveloper());
        tag.putInt("BeelzCallCooldown", this.callCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDirectDeveloper(tag.getBoolean("BeelzDirect"));
        this.callCooldown = tag.getInt("BeelzCallCooldown");
        this.entityData.set(DATA_GROWTH, (byte) Mth.clamp(Math.round(this.serverGrowth() * 100.0F), 0, 100));
    }

    @Override
    public void setAge(int age) {
        super.setAge(age);
        if (!this.level().isClientSide()) this.entityData.set(DATA_GROWTH, (byte) Mth.clamp(Math.round(this.serverGrowth() * 100.0F), 0, 100));
    }

    // =========================================================================== sounds (the Beelzebufo recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, CHIRP, HISS, SNARL, STARTLE -> this.isTadpole() ? null : ModSounds.BEELZ_FROGLET.get();
                case BITE, POUNCE, GRAB -> ModSounds.BEELZ_SNAP.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.BEELZ_CALL.get();
            case CHIRP, RUMBLE -> ModSounds.BEELZ_CROAK.get();
            case HISS, STARTLE -> ModSounds.BEELZ_THREAT.get();
            case SNARL -> ModSounds.BEELZ_HURT_THREAT.get();
            case BITE, POUNCE -> ModSounds.BEELZ_SNAP.get();
            case GRAB -> ModSounds.BEELZ_TONGUE.get();
            case SWALLOW -> ModSounds.BEELZ_GULP.get();
            case SCRATCH, SHAKE -> ModSounds.BEELZ_DIG.get();
            case STOMP, STAGGER -> ModSounds.BEELZ_STEP.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.BEELZ_CROAK.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;                                            // the long-distance call: heard far off
            case HISS, STARTLE -> 1.6F;
            case CHIRP, RUMBLE -> 1.2F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isTadpole() || this.isBuried()) return null;               // silent in the mud (and a tadpole has no voice)
        if (this.isBaby()) return this.random.nextInt(3) == 0 ? ModSounds.BEELZ_FROGLET.get() : null;
        if (this.isInWater() && this.random.nextInt(3) == 0) return ModSounds.BEELZ_WATER_CALL.get();
        SoundEvent base = super.getAmbientSound();                         // null while listening, stalking or hunting
        return base == null ? null : ModSounds.BEELZ_CROAK.get();
    }

    /** The frogs' chorus: wet nights are when they are heard (VoiceGate's interval divided by this). */
    @Override
    public float chattiness() {
        return this.level().isNight() || this.level().isRaining() ? 1.6F : 0.7F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (this.isBaby()) return ModSounds.BEELZ_FROGLET.get();
        return this.random.nextInt(3) == 0 ? ModSounds.BEELZ_HURT_THREAT.get() : ModSounds.BEELZ_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BEELZ_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.5F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.BEELZ_STEP.get();
    }

    /** Hopping: the slap of each landing; crawling: a soft patter. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.BEELZ_STEP_RUN.get() : ModSounds.BEELZ_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        return 1.0F + (this.random.nextFloat() - 0.5F) * 0.15F;
    }

    /** Soft, wet feet: barely audible. */
    @Override
    protected float footstepVolume() {
        return 0.12F;
    }
}
