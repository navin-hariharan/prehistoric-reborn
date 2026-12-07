package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.CeratosaurusWaterHuntGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Ceratosaurus, the horned hunter of the Late Jurassic rivers (the Morrison Formation, Lourinha), as palaeontology,
 * Jurassic Park III, Jurassic World: Fallen Kingdom and Camp Cretaceous show it. Smaller than the Allosaurus it lived
 * beside; built on the shared senses and AI, a natural predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The water ambush</b> (real life: a semi-aquatic hunter of fish and crocodiles; Camp Cretaceous' watering
 *       hole): hungry, it slips into a river or a lake and lies low with only its eyes and horn above the water. An
 *       animal or a player that comes to the bank or into the water near it gets an explosive lunge - its first bite
 *       out of the water strikes harder.</li>
 *   <li><b>A strong swimmer</b> (the deep, flat-sided tail): it swims nearly as fast as it walks, holds its breath a
 *       long time, catches fish and squid in its jaws and goes after what swims.</li>
 *   <li><b>The blade teeth</b>: its huge upper teeth slice - a bite often leaves a bleeding
 *       {@link com.prehistoricreborn.effect.LacerationEffect laceration}.</li>
 *   <li><b>The osteoderm row</b>: the bony plates down its neck, back and tail take the edge off blows from behind and
 *       from above (a quarter less damage).</li>
 *   <li><b>The horn display</b>: it tosses its nasal horn at a rival before a fight; the Allosaurus is its great
 *       rival - and a hungry one challenges a feeding Allosaurus for its kill, backing down from a bigger one.</li>
 *   <li><b>Afraid of the Spinosaurus</b> (Jurassic Park III: it smells Spinosaurus dung on the riverbank and quietly
 *       leaves): it slinks away from a Spinosaurus (and the Scorpios rex that killed one in Camp Cretaceous) it sees
 *       or smells near it.</li>
 *   <li><b>Lava stops it</b> (Fallen Kingdom: it comes for the paralysed Owen, and the lava drives it off): it never
 *       goes near lava, gives up a quarry that stands by it and backs away. Burnt or caught in a blast, it
 *       <b>stampedes</b> with the others of its kind (the Isla Nublar stampede).</li>
 *   <li><b>Calm when fed</b> (Camp Cretaceous: it ignored the campers and drank alongside the herbivores): a fed
 *       Ceratosaurus leaves players alone unless provoked, and a curious one comes over to sniff at them.</li>
 *   <li>Four colour schemes: Fallen Kingdom (the film look), Camp Cretaceous (the series' red head and yellow,
 *       black-barred body), Riverbank and Lourinha; a hatchling takes a parent's. Male and female; never tamed.</li>
 * </ul>
 */
public class Ceratosaurus extends IndominusRex {

    /** Renderer scale: hips ~1.9 blocks up, ~9 blocks from snout to tail tip (an Allosaurus is ~11). */
    public static final float CERATO_MODEL_SCALE = 0.66F;
    /** The colour schemes, by variant id (textures/entity/ceratosaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"fallen_kingdom", "camp_cretaceous", "riverbank", "lourinha"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ceratosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/ceratosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Its rivals (by entity id): the Allosaurus (by class) and the Torvosaurus of the Morrison Formation. */
    public static final Set<String> RIVALS = Set.of("torvosaurus", "saurophaganax");
    /** What it fears (by entity id; the Spinosaurus and Scorpios rex by class). */
    public static final Set<String> FEARED = Set.of("spinosaurus", "scorpios_rex", "suchomimus");
    /** How far it looks for water to lurk in, and how close a quarry must come to the water for the lunge. */
    public static final double LURK_SEARCH = 20.0D;
    public static final double LUNGE_RANGE = 11.0D;
    /** Fish it looks for this far away (blocks, horizontally). */
    public static final double FISH_RANGE = 14.0D;
    private static final float AMBUSH_BITE = 1.5F;
    private static final double FEAR_SIGHT = 32.0D;
    private static final double FEAR_SMELL = 16.0D;

    // ---- the water ambush
    @Nullable
    private BlockPos lurkSpot;
    private int lurkTicks;
    private int lurkCooldown = 400;
    private boolean ambushBite;
    // ---- fishing
    @Nullable
    private LivingEntity fishQuarry;
    private int fishTicks;
    private int snapIn;
    private int fishCooldown = 200;
    // ---- rivals, fear, lava, stampede, curiosity
    private int challengeCooldown = 400;
    private int fearCooldown;
    private int lavaCooldown;
    private int stampedeTicks;
    @Nullable
    private Vec3 stampedeFrom;
    private int curiosityCooldown = 600;
    private boolean displayed;

    public Ceratosaurus(EntityType<? extends Ceratosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 70;
        // the big head on its S-curved neck, the deep tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.8F, 3.9F);
        this.placePart("neck", 3.1F, 3.3F);
        this.placePart("tail_base", -2.4F, 2.2F);
        this.placePart("tail_mid", -3.9F, 2.0F);
        this.placePart("tail_tip", -6.0F, 1.8F);
        // at home in the water; lava and fire it keeps well away from (Fallen Kingdom)
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, -1.0F);
    }

    public static AttributeSupplier.Builder createCeratosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 85.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.9D)        // the deep tail: a strong swimmer
                .add(Attributes.OXYGEN_BONUS, 4.0D);                    // lies submerged a long time
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new CeratosaurusWaterHuntGoal(this));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Ceratosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isLurking()) return name + " (lurking in the water)";
        if (this.fishQuarry != null) return name + " (fishing)";
        if (this.stampedeTicks > 0) return name + " (stampeding)";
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
        return CERATO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** It doesn't hide in the undergrowth: it waits in the water instead (see the water ambush). */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    private static String idOf(Entity e) {
        return EntityType.getKey(e.getType()).getPath();
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Ceratosaurus never fight their own kind on sight; the Allosaurus (and the Torvosaurus) are its rivals. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other == this || !other.isAlive() || this.isBaby() || other.isBaby()) return false;
        if (other instanceof Ceratosaurus || isFeared(other)) return false;
        if (other instanceof Allosaurus || RIVALS.contains(idOf(other))) return true;
        return super.isRival(other);
    }

    /** Pairs with any adult of the other sex (they don't fight strangers of their kind). */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** What it fears: the Spinosaurus (Jurassic Park III) and the Scorpios rex (Camp Cretaceous). */
    public static boolean isFeared(Entity e) {
        return e instanceof Spinosaurus || e instanceof ScorpiosRex || FEARED.contains(idOf(e));
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.stampedeTicks > 0 || isFeared(e) && !this.provokedBy(e)) return false;
        return super.isHuntable(e);
    }

    /**
     * Camp Cretaceous: fed, it leaves people alone (it is curious about them instead) - unless they attack it. Only with
     * [aggression] carnivoresAttackPlayers off: on (the default), it is a meat-eater like the others and hunts you on sight.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (IndominusConfig.carnivoresAttackPlayers()) return true;
        if (!IndominusConfig.ceratoCalmWhenFed() || this.provokedBy(entity) || entity == this.getTarget()) return true;
        return this.wantsFood() || this.needsHealing();
    }

    /** It hunts what swims: a player or a mob in the water near it is in reach (fish are caught by the fishing goal). */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e.isInWater() && !(e instanceof AbstractFish) && !(e instanceof Squid) && (this.isInWater() || e.getY() > this.getY() - 4.0D)
                && e.getY() <= this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE) {
            return true;
        }
        return super.canReach(e);
    }

    /** Raw fish by hand, as well as meat. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || super.isFood(stack);
    }

    // =========================================================================== the horn display / rival at the kill

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old) return;
        this.endLurk(false);
        this.abandonFishing();
        // a rival gets the horn display first: a toss of the head, the nasal horn shown side-on
        if (target instanceof IndominusRex r && this.isRival(r) && !this.isActionLocked() && !this.displayed) {
            this.displayed = true;
            ModLog.info("{} tosses its horn at its rival {}", ModLog.who(this), ModLog.who(r));
            this.playAction(IndominusAction.HEADBUTT);
        }
    }

    /** Hungry, it challenges an Allosaurus feeding nearby for its kill - and backs down from a stronger one. */
    private void tickKillChallenge() {
        if (this.challengeCooldown > 0) {
            this.challengeCooldown--;
            return;
        }
        this.challengeCooldown = 60;
        if (!IndominusConfig.ceratoRivalry() || this.isBaby() || this.getTarget() != null || !this.wantsFood() || this.isRetreating()
                || this.stampedeTicks > 0 || this.isLurking()) {
            return;
        }
        Allosaurus allo = this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(24.0D),
                        a -> a.isAlive() && !a.isBaby() && a.getBehaviourState() == IndominusState.FEED).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (allo == null) return;
        this.challengeCooldown = 1200;
        this.getLookControl().setLookAt(allo, 30.0F, 30.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HEADBUTT);              // the horn display
        if (allo.getHealth() > this.getHealth() * 1.3F) {
            ModLog.info("{} sizes up {} at its kill - and backs down", ModLog.who(this), ModLog.who(allo));
            this.beginSubmit(allo, 100, true);
            return;
        }
        ModLog.info("{} CHALLENGES {} for its kill", ModLog.who(this), ModLog.who(allo));
        this.setTarget(allo);
    }

    // =========================================================================== blade teeth, ambush bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean ambush = this.ambushBite && action == IndominusAction.BITE;
        if (ambush) this.ambushBite = false;
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || this.getLastHurtMob() != target || target.getHealth() >= before) return;
        if (ambush && target.isAlive()) {                                    // the lunge out of the water: a second, deeper bite
            ModLog.info("{} AMBUSH BITE on {}", ModLog.who(this), ModLog.who(target));
            this.hurtOne(target, AMBUSH_BITE - 1.0F, 0.6F);
        }
        // the blade teeth slice: a bleeding wound (deeper if it is already bleeding)
        if (target.isAlive() && IndominusConfig.ceratoBladeTeeth() && (ambush || this.random.nextInt(3) != 0)
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(1, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * level, level), this);
        }
    }

    // =========================================================================== osteoderms, stampede

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && IndominusConfig.ceratoOsteoderms() && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            Vec3 from = source.getSourcePosition();
            if (from != null) {
                Vec3 to = from.subtract(this.position());
                Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);
                boolean behind = to.x * facing.x + to.z * facing.z < -0.3D * Math.sqrt(to.x * to.x + to.z * to.z);
                boolean above = from.y > this.getY() + this.getBbHeight() * 0.85D;
                if (behind || above) amount *= 0.75F;                       // the bony plates down its back
            }
        }
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        this.endLurk(false);
        this.abandonFishing();
        if (IndominusConfig.ceratoStampede() && !this.isBaby()
                && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION))) {
            this.stampede(source.getSourcePosition() != null ? source.getSourcePosition() : this.position(), true);
        }
        return result;
    }

    /** Panic (Fallen Kingdom): it runs from the fire / the blast; every Ceratosaurus near it runs too. */
    private void stampede(Vec3 from, boolean spread) {
        if (this.stampedeTicks > 0) {
            this.stampedeTicks = Math.max(this.stampedeTicks, 60);
            return;
        }
        ModLog.info("{} STAMPEDES away from {}", ModLog.who(this), ModLog.pos(from));
        this.stampedeTicks = 100 + this.random.nextInt(40);
        this.stampedeFrom = from;
        this.setTarget(null);
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(IndominusAction.STARTLE);
        if (!spread) return;
        for (Ceratosaurus other : this.level().getEntitiesOfClass(Ceratosaurus.class, this.getBoundingBox().inflate(24.0D),
                c -> c != this && c.isAlive() && !c.isBaby() && c.stampedeTicks <= 0)) {
            other.stampede(from, false);
        }
    }

    private void tickStampede() {
        if (this.stampedeTicks <= 0) return;
        Vec3 from = this.stampedeFrom != null ? this.stampedeFrom : this.position();
        if (--this.stampedeTicks <= 0) {
            this.stampedeFrom = null;
            return;
        }
        if (this.getTarget() != null) this.setTarget(null);
        this.useStamina(0.5F);
        if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            Vec3 to = this.fleePoint(from, 24);
            if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_RUN);
        }
    }

    public boolean isStampeding() {
        return this.stampedeTicks > 0;
    }

    // =========================================================================== fear of the Spinosaurus, lava

    /** Jurassic Park III: a Spinosaurus seen (or smelled) close by - it quietly leaves. */
    private void tickFear() {
        if (this.fearCooldown > 0) {
            this.fearCooldown--;
            return;
        }
        this.fearCooldown = 20;
        if (!IndominusConfig.ceratoFearsSpinosaurus() || this.isFleeing()) return;
        List<IndominusRex> feared = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(FEAR_SIGHT),
                r -> r.isAlive() && !r.isBaby() && isFeared(r));
        for (IndominusRex r : feared) {
            if (this.getTarget() == r && this.provokedBy(r)) continue;                  // cornered and attacked: it fights
            double d = this.distanceTo(r);
            if (d > FEAR_SMELL && !this.canSee(r, false)) continue;
            ModLog.info("{} {} {} - it slinks away", ModLog.who(this), d > FEAR_SMELL ? "sees" : "smells", ModLog.who(r));
            this.endLurk(false);
            this.abandonFishing();
            if (this.getTarget() != null) this.setTarget(null);
            this.fleeFrom(r, 200);
            this.setHuntCooldown(400);
            return;
        }
    }

    /** Fallen Kingdom: lava near it, or by its quarry - it won't go near it; it backs off and leaves the quarry be. */
    private void tickLava() {
        if (this.lavaCooldown > 0) {
            this.lavaCooldown--;
            return;
        }
        this.lavaCooldown = 10;
        if (!IndominusConfig.ceratoFearsLava()) return;
        BlockPos lava = this.lavaNear(this.blockPosition(), 5);
        LivingEntity t = this.getTarget();
        if (lava == null && t != null) lava = this.lavaNear(t.blockPosition(), 3);
        if (lava == null) return;
        if (t != null) {
            ModLog.info("{} won't go near the lava by {} - it gives up", ModLog.who(this), ModLog.who(t));
            this.setTarget(null);
            this.ignoreTarget(t, 200);
        }
        if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.STARTLE);
        Vec3 to = this.fleePoint(Vec3.atCenterOf(lava), 12);
        if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_TROT);
        this.lavaCooldown = 30;
    }

    @Nullable
    private BlockPos lavaNear(BlockPos around, int r) {
        for (BlockPos pos : BlockPos.betweenClosed(around.offset(-r, -2, -r), around.offset(r, 2, r))) {
            if (this.level().getFluidState(pos).is(FluidTags.LAVA)) return pos.immutable();
        }
        return null;
    }

    // =========================================================================== curiosity (Camp Cretaceous)

    /** Fed and calm, it comes over to sniff at a player standing near it (and then leaves them be). */
    private void tickCuriosity() {
        if (this.curiosityCooldown > 0) {
            this.curiosityCooldown--;
            return;
        }
        this.curiosityCooldown = 100;
        if (!IndominusConfig.ceratoCalmWhenFed() || IndominusConfig.carnivoresAttackPlayers() || this.isBaby() || this.getTarget() != null
                || this.wantsFood() || this.isLurking()
                || this.isFishing() || this.getBehaviourState() != IndominusState.IDLE || this.isActionLocked()) {
            return;
        }
        Player p = this.level().getNearestPlayer(this, 12.0D);
        if (p == null || p.isCreative() || p.isSpectator() || !this.canSee(p, false)) return;
        this.curiosityCooldown = 900 + this.random.nextInt(600);
        ModLog.info("{} is curious about {} - comes to sniff", ModLog.who(this), ModLog.who(p));
        this.getLookControl().setLookAt(p, 30.0F, 30.0F);
        if (this.distanceTo(p) > 5.0F) this.getNavigation().moveTo(p, SPEED_WALK);
        this.playAction(IndominusAction.SNIFF);
    }

    // =========================================================================== the water ambush

    public boolean isLurking() {
        return this.lurkTicks > 0;
    }

    /** Water-hunt goal: hungry, near water deep enough to lie in? Picks a spot in it. */
    public boolean wantsToLurk() {
        if (!IndominusConfig.ceratoWaterAmbush() || this.lurkCooldown > 0 || this.isBaby() || this.getTarget() != null
                || this.isRetreating() || this.isFleeing() || this.isSleeping() || this.stampedeTicks > 0
                || this.getBehaviourState() != IndominusState.IDLE || !(this.wantsFood() || this.needsHealing())) {
            return false;
        }
        this.lurkCooldown = 200;
        BlockPos spot = this.findLurkSpot();
        if (spot == null) return false;
        this.lurkSpot = spot;
        this.lurkTicks = 1200 + this.random.nextInt(600);
        ModLog.info("{} slips into the water at {} to lie in wait", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(spot)));
        return true;
    }

    /** Water two blocks deep (or more) near a bank, within reach. */
    @Nullable
    private BlockPos findLurkSpot() {
        BlockPos home = this.blockPosition();
        int r = (int) LURK_SEARCH;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            BlockPos p = home.offset(this.random.nextInt(2 * r + 1) - r, this.random.nextInt(7) - 4, this.random.nextInt(2 * r + 1) - r);
            if (!this.level().getFluidState(p).is(FluidTags.WATER) || !this.level().getFluidState(p.below()).is(FluidTags.WATER)) continue;
            if (!this.level().getFluidState(p.above()).isEmpty() && this.level().getFluidState(p.above(2)).is(FluidTags.WATER)) continue;
            double d = p.distSqr(home);
            if (d < bestD) {
                bestD = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /** Water-hunt goal, each tick: wade out to the spot, sink low and wait; a quarry by the water gets the lunge. */
    public void tickLurk() {
        if (this.lurkSpot == null || --this.lurkTicks <= 0) {
            this.endLurk(true);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.lurkSpot);
        if (this.position().distanceToSqr(spot) > 2.5D * 2.5D) {
            if (this.lurkTicks % 10 == 0 || this.getNavigation().isDone()) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
            return;
        }
        // in place: still, low in the water, only the eyes and horn above it
        this.getNavigation().stop();
        if (this.isInWater()) this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 0.3D, 0.6D).add(0.0D, -0.015D, 0.0D));
        if (this.lurkTicks % 80 == 0) this.playSound(ModSounds.CERATO_BREATH.get(), 0.4F, this.getVoicePitch());
        if (this.lurkTicks % 5 != 0) return;
        LivingEntity quarry = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(LUNGE_RANGE, 4.0D, LUNGE_RANGE),
                        e -> e != this && e.isAlive() && !(e instanceof Ceratosaurus) && this.byTheWater(e) && this.isHuntable(e)
                                && this.canSee(e, true)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (quarry != null) this.lunge(quarry);
    }

    /** At the water's edge or in the water. */
    private boolean byTheWater(LivingEntity e) {
        if (e.isInWater()) return true;
        BlockPos p = e.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -2, -2), p.offset(2, 0, 2))) {
            if (this.level().getFluidState(q).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Out of the water in an explosion of spray: a burst at the quarry, the first bite harder. */
    private void lunge(LivingEntity quarry) {
        ModLog.info("{} LUNGES out of the water at {}", ModLog.who(this), ModLog.who(quarry));
        this.endLurk(false);
        this.lurkCooldown = 600;
        this.ambushBite = true;
        this.setTarget(quarry);
        this.setCharging(true);
        Vec3 dir = quarry.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (dir.lengthSqr() > 1.0E-4D) {
            dir = dir.normalize().scale(0.9D);
            this.setDeltaMovement(this.getDeltaMovement().add(dir.x, 0.45D, dir.z));
            this.hurtMarked = true;
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0D, this.getZ(), 40, 1.2D, 0.4D, 1.2D, 0.2D);
        }
        SoundEvent splash = VanillaSounds.get("entity.generic.splash");
        if (splash != null) this.playSound(splash, 1.6F, 0.8F);
        this.playSound(ModSounds.CERATO_ATTACK.get(), 2.0F, this.getVoicePitch());
    }

    public void endLurk(boolean timedOut) {
        if (this.lurkTicks > 0 && timedOut) ModLog.debug("{} gives up waiting in the water", ModLog.who(this));
        this.lurkTicks = 0;
        this.lurkSpot = null;
        if (timedOut && this.lurkCooldown < 600) this.lurkCooldown = 600;
    }

    // =========================================================================== fishing

    /** Water-hunt goal: hungry (or now and then peckish) with a fish or a squid in the water nearby. */
    public boolean wantsToFish() {
        if (!IndominusConfig.ceratoFishing() || this.fishCooldown > 0 || this.isBaby() || this.getTarget() != null || this.isLurking()
                || this.isRetreating() || this.isFleeing() || this.isActionLocked() || this.isSleeping() || this.stampedeTicks > 0
                || this.getBehaviourState() != IndominusState.IDLE) {
            return false;
        }
        if (!this.wantsFood() && !this.needsHealing() && this.random.nextInt(8) != 0) {
            this.fishCooldown = 200;
            return false;
        }
        this.fishCooldown = 60;
        AABB area = this.getBoundingBox().inflate(FISH_RANGE, 6.0D, FISH_RANGE);
        LivingEntity fish = this.level().getEntitiesOfClass(LivingEntity.class, area,
                        f -> (f instanceof AbstractFish || f instanceof Squid) && f.isAlive() && f.isInWater()).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (fish == null) return false;
        this.fishQuarry = fish;
        this.fishTicks = 0;
        this.snapIn = 0;
        ModLog.info("{} goes FISHING for {}", ModLog.who(this), ModLog.who(fish));
        return true;
    }

    public boolean isFishing() {
        return this.fishQuarry != null;
    }

    /** Water-hunt goal, each tick: swim to the fish and snap it up. */
    public void tickFishing() {
        LivingEntity fish = this.fishQuarry;
        if (fish == null || !fish.isAlive() || ++this.fishTicks > 500) {
            this.abandonFishing();
            return;
        }
        float s = this.sizeScale() / CERATO_MODEL_SCALE;
        Vec3 jaws = this.position().add(Vec3.directionFromRotation(0.0F, this.yBodyRot).scale(3.2D * s));
        double h = Math.sqrt(fish.distanceToSqr(jaws.x, fish.getY(), jaws.z));
        double dy = fish.getY() - this.getY();
        this.getLookControl().setLookAt(fish, 30.0F, 30.0F);
        if (this.snapIn > 0) {
            this.getNavigation().stop();
            if (--this.snapIn == 0) {
                if (h < 2.6D * s + 1.0D && dy > -3.0D && dy < 3.5D * s) this.eatFish(fish);
                else if (this.fishTicks > 300) this.abandonFishing();
            }
            return;
        }
        if (h < 2.4D * s + 0.8D && dy > -3.0D && dy < 3.0D * s && !this.isActionLocked()) {
            this.getNavigation().stop();
            this.turnBodyToward(fish.getX(), fish.getZ(), 30.0F);
            this.playAction(IndominusAction.BITE);
            this.snapIn = IndominusAction.BITE.hitTick;
            return;
        }
        if (this.fishTicks % 10 == 1 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(fish, this.distanceTo(fish) > 8.0D ? SPEED_TROT : SPEED_WALK);
        }
    }

    private void eatFish(LivingEntity fish) {
        boolean puffer = fish instanceof Pufferfish;
        ModLog.info("{} snaps up {}", ModLog.who(this), ModLog.who(fish));
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, fish.getX(), fish.getY() + 0.3D, fish.getZ(), 16, 0.4D, 0.2D, 0.4D, 0.1D);
        }
        fish.discard();
        this.fishQuarry = null;
        this.playAction(IndominusAction.SWALLOW);
        SoundEvent eat = VanillaSounds.get(VanillaSounds.EAT);
        if (eat != null) this.playSound(eat, 1.2F, 0.7F);
        this.fishCooldown = puffer ? 2400 : 300 + this.random.nextInt(300);
        if (puffer) {
            this.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 200, 0));
            return;
        }
        this.onAte();
    }

    public void abandonFishing() {
        if (this.fishQuarry != null) ModLog.debug("{} stops fishing", ModLog.who(this));
        this.fishQuarry = null;
        this.snapIn = 0;
        if (this.fishCooldown < 100) this.fishCooldown = 100;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lurkCooldown > 0) this.lurkCooldown--;
        if (this.fishCooldown > 0) this.fishCooldown--;
        if (this.getTarget() == null) {
            this.displayed = false;
            this.ambushBite = false;
        }
        this.tickStampede();
        this.tickFear();
        this.tickLava();
        this.tickKillChallenge();
        this.tickCuriosity();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.ceratoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.ceratoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.ceratoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.ceratoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.ceratoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.ceratoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Ceratosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Ceratosaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ceratosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CERATOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ceratosaurus baby = ModEntities.CERATOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ceratosaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkCeratosaurusSpawnRules(EntityType<Ceratosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CeratoLurkCooldown", this.lurkCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lurkCooldown = tag.getInt("CeratoLurkCooldown");
    }

    // =========================================================================== sounds (the Ceratosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.CERATO_ROAR.get();
            case BITE, CLAW_SWIPE, TAIL_WHIP -> ModSounds.CERATO_ATTACK.get();
            case HEADBUTT, HISS, SNARL, STARTLE -> ModSounds.CERATO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.CERATO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.CERATO_CALL.get();
            case YAWN, SNIFF -> ModSounds.CERATO_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HEADBUTT, HISS, SNARL -> 1.8F;
            case SNIFF, YAWN -> 0.8F;
            default -> super.volumeFor(action) * 0.85F;
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.CERATO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isLurking()) return null;                         // silent in the water
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        return base == null ? null : ModSounds.CERATO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CERATO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CERATO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.6F : 1.04F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CERATO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.7F;
    }
}
