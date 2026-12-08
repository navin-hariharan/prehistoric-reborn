package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDefendGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Megatherium americanum, the giant ground sloth of the Pleistocene Pampas of South America - a MAMMAL (a xenarthran,
 * kin of the living sloths and anteaters), about 6 m from nose to tail and ~4 tonnes, as big as an elephant (Walking
 * with Beasts' "Sabre Tooth"; Sid's giant relatives in Ice Age; ARK's Megatherium). Built on the shared herbivore brain
 * ({@link HerbivoreDinosaur}: browsing, keeping watch, defending its calf, territory, imprinting) and the shared
 * quadruped rig (QuadrupedModel + MegatheriumPoser). Its own:
 * <ul>
 *   <li><b>Walks on its knuckles</b>: its three great fore claws could not be put down flat, so it walked on the
 *       knuckles and the outer side of the hand, the claws folded in, and on the outer edges of its inturned hind feet -
 *       a slow, rolling plod (the model; the heavy gait).</li>
 *   <li><b>Rears up on a tripod</b>: up on its hind legs and its thick tail, the claws unfolded - to reach the tree tops
 *       (its feeding envelope rises with the plant: leaves 3.5 blocks up), and to THREATEN. It hooks branches down with
 *       its claws and strips them with its prehensile lip (a stick or an apple may drop).</li>
 *   <li><b>The claws</b> (Fariña and Blanco, "Megatherium, the stabber"): a sweeping SWIPE of one fore limb - it cuts
 *       deep (a bleeding wound, laceration, that deepens with every swipe), knocks a raised shield aside - and, reared
 *       up, the STAB: both arms brought down together on a big enemy (huge damage, bleeding badly, staggered). In
 *       Walking with Beasts one kills a Smilodon with a single blow.</li>
 *   <li><b>Stands its ground</b>: it never runs from a hunter. A predator that comes close - a Smilodon, a raptor
 *       pack, even an Allosaurus - is met with the rearing display (up on the tripod, claws spread, a bellow) and backs
 *       off unless it is starving, a lab hybrid or a giant; one that keeps coming is clawed. A healthy adult is no
 *       one's prey (only a calf, or an old, badly wounded adult alone).</li>
 *   <li><b>A thick hide</b>: shaggy fur over skin studded with small bony ossicles (dermal ossicles, as in its mylodont
 *       cousins; Walking with Beasts' "armour-plated skin"): blows, bites and arrows do less.</li>
 *   <li><b>The kill thief</b> (Fariña 1996; Walking with Beasts: "large enough and strong enough to take carrion from
 *       predators"): mostly a plant-eater, but an opportunist - it smells a fresh kill from far off, lumbers over and,
 *       rearing up and bellowing, drives the predator off its carcass (anything that doesn't dwarf it) and feeds on it;
 *       it also eats meat it finds lying about.</li>
 *   <li><b>Hates insects</b> (ARK: "passive, but aggressive to insects"): spiders, cave spiders, silverfish, endermites
 *       and angry bees are attacked on sight and clawed for extra damage; killing one sends it into a rage (stronger,
 *       harder to hurt) for two minutes.</li>
 *   <li>Solitary (a mother keeps her single calf with her); slow; loves melons (Ice Age); not tameable, not a mount.</li>
 *   <li>Four coats: Pampas (Walking with Beasts' reddish brown), Sid (Ice Age), Bradypus and Tawny (after its living
 *       cousins, the three- and two-toed sloths); a calf takes a parent's.</li>
 * </ul>
 * A mammal: the lab grows it as an embryo in an embryo pod (the egg block), like the Smilodon.
 */
public class Megatherium extends HerbivoreDinosaur {

    /** Renderer scale: ~2.6 blocks to the top of the rump, ~6 blocks from nose to tail tip, ~4 blocks tall reared up. */
    public static final float MEGA_MODEL_SCALE = 0.9F;
    /** The coats, by variant id (textures/entity/megatherium/<name>.png). */
    public static final String[] VARIANT_NAMES = {"pampas", "sid", "bradypus", "tawny"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** What the rearing is for (synced: the poser raises it on its tripod). */
    public static final byte REAR_NONE = 0, REAR_THREAT = 1, REAR_FIGHT = 2, REAR_CLAIM = 3;
    private static final EntityDataAccessor<Byte> DATA_REAR = SynchedEntityData.defineId(Megatherium.class, EntityDataSerializers.BYTE);
    /** Synced: the insect rage (ARK's "insect killer"). */
    private static final EntityDataAccessor<Boolean> DATA_RAGE = SynchedEntityData.defineId(Megatherium.class, EntityDataSerializers.BOOLEAN);
    /** The swipe's reach (blocks from its centre at the Indominus' scale) and the half-angle of the arc it sweeps. */
    private static final double SWIPE_REACH = 6.0D;
    private static final float SWIPE_ARC = 65.0F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/megatherium/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/megatherium/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the claws
    private int stabCooldown = 80;
    @Nullable
    private LivingEntity swipeTarget;
    @Nullable
    private LivingEntity stabTarget;
    /** > 0: reared up to fight (it stays up a little after a blow). */
    private int fightRearTicks;
    // ---- the kill thief
    @Nullable
    private IndominusRex stealFrom;
    @Nullable
    private Vec3 carcass;
    private int stealCooldown = 400;
    // ---- the insect rage
    private int rageTicks;
    /** Client: the rearing, eased (MegatheriumPoser) - this tick and the last. */
    private float rearAnim, rearAnimO;

    public Megatherium(EntityType<? extends Megatherium> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the small head low in front on the short neck, the thick tail sloping to the ground (adult offsets in blocks
        // at the Indominus' scale, measured on the model)
        this.placePart("head", 3.9F, 1.9F);
        this.placePart("neck", 2.4F, 2.1F);
        this.placePart("tail_base", -2.2F, 2.6F);
        this.placePart("tail_mid", -2.85F, 1.85F);
        this.placePart("tail_tip", -3.4F, 0.9F);
    }

    public static AttributeSupplier.Builder createMegatheriumAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 180.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)          // a slow plodder (see IndominusRex SPEED_*)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REAR, REAR_NONE);
        builder.define(DATA_RAGE, false);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // the claws replace the herbivores' plain fighting back
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreDefendGoal);
        this.goalSelector.addGoal(3, new FightGoal(this));
        this.goalSelector.addGoal(4, new KillThiefGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Megatherium";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isStealing()) return name + " (taking a kill)";
        return switch (this.getRear()) {
            case REAR_THREAT -> name + " (rearing up)";
            case REAR_FIGHT -> name + " (fighting, reared up)";
            case REAR_CLAIM -> name + " (claiming a carcass)";
            default -> this.isRaging() ? name + " (insect rage)" : name;
        };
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
        return MEGA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** It fights with its claws (FightGoal). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return this.canSwipe(target);
    }

    /** What the rearing is for now (REAR_*; synced). */
    public byte getRear() {
        return this.entityData.get(DATA_REAR);
    }

    public boolean isRearing() {
        return this.getRear() != REAR_NONE;
    }

    public boolean isRaging() {
        return this.entityData.get(DATA_RAGE);
    }

    public boolean isStealing() {
        return this.stealFrom != null || this.carcass != null;
    }

    /** 0..1 how far it is reared up on its tripod for a display or a fight (client, eased; MegatheriumPoser). */
    public float rearAnim(float pt) {
        return Mth.lerp(pt, this.rearAnimO, this.rearAnim);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.rearAnimO = this.rearAnim;
            boolean up = this.isRearing() && !this.isBaby() && this.isAlive() && !this.isInWater();
            // a slow heave up onto the tripod, a quicker drop back down
            this.rearAnim = up ? Math.min(1.0F, this.rearAnim + 0.06F) : Math.max(0.0F, this.rearAnim - 0.08F);
        }
    }

    private void updateRear() {
        byte r = REAR_NONE;
        if (this.isAlive() && !this.isBaby() && !this.isInWater() && this.onGround()) {
            IndominusState s = this.getBehaviourState();
            boolean down = s == IndominusState.SLEEP || s == IndominusState.REST || s == IndominusState.NEST || s == IndominusState.SUBMIT;
            if (!down) {
                if (this.fightRearTicks > 0) r = REAR_FIGHT;
                else if (this.carcass != null && this.stealFrom != null) r = REAR_CLAIM;
                else if (IndominusConfig.megaRearingDisplay() && s == IndominusState.THREAT) r = REAR_THREAT;
            }
        }
        if (r != this.getRear()) this.entityData.set(DATA_REAR, r);
    }

    // =========================================================================== the herbivore hooks

    /** (Its own FightGoal does the fighting; the warning display ends in it.) */
    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.HEADBUTT;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.megaTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.megaWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.45D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    /** Reared up on its tripod, its neck stretched and the branch hooked down with a claw: leaves up to 3.5 blocks up (the measured envelope). */
    @Override
    public int browseReach() {
        return 4;
    }

    /** Solitary: a mother and her calf at most. */
    @Override
    public int maxHerdSize() {
        return 2;
    }

    @Override
    public double herdRadius() {
        return 14.0D;
    }

    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** It never runs: it stands its ground and rears up (a calf runs to its mother). */
    @Override
    public boolean fleesFromPredators() {
        return this.isBaby();
    }

    /** Leaves, fruit and greens by hand (also what it breeds on) - and a melon above all (Ice Age's last melon). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(net.minecraft.tags.ItemTags.LEAVES) || stack.is(Items.APPLE) || stack.is(Items.MELON_SLICE)
                || stack.is(Items.MELON) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.CACTUS);
    }

    /** It hooks the branch down with a claw and strips it with its lip (a stick or an apple may drop). */
    @Override
    protected void onGrazed(BlockState plant) {
        if (!plant.is(BlockTags.LEAVES) || this.isBaby()) return;
        if (!this.isActionLocked()) this.playAction(IndominusAction.GRAB);
        if (IndominusConfig.megaBranchPulling() && this.random.nextInt(4) == 0 && this.level() instanceof ServerLevel sl) {
            ItemStack drop = plant.is(Blocks.OAK_LEAVES) || plant.is(Blocks.DARK_OAK_LEAVES) && this.random.nextBoolean()
                    ? new ItemStack(Items.APPLE) : new ItemStack(Items.STICK, 1 + this.random.nextInt(2));
            Vec3 at = this.headCenter();
            sl.addFreshEntity(new ItemEntity(sl, at.x, at.y - 1.0D, at.z, drop));
        }
    }

    /**
     * No one's prey once grown: a hungry predator takes a calf (small enough for it), or an adult that is badly wounded
     * (under 30 %) and alone - never a healthy one (and the hybrids still try).
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return dwarfs(predator, this);
        if (predator.killsOnSight()) return super.isQuarryFor(predator);
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        return theirs >= mine * 0.8F && this.getHealth() < this.getMaxHealth() * 0.3F && this.herdSize(20.0D) <= 1;
    }

    /** A predator coming: it rears up to meet it (the display) - and the claws if it comes on. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (!this.isBaby() && IndominusConfig.megaRearingDisplay() && !this.isActionLocked() && this.getTarget() == null) {
            this.playAction(IndominusAction.FRILL_DISPLAY);
        }
    }

    /** Insects (ARK): spiders, cave spiders, silverfish, endermites, angry bees - fought on sight. */
    public static boolean isInsect(LivingEntity e) {
        //#if MC >= 12005
        return e.getType().is(EntityTypeTags.ARTHROPOD) || e instanceof net.minecraft.world.entity.monster.Spider
        //#else
        //$$ return e.getMobType() == net.minecraft.world.entity.MobType.ARTHROPOD || e instanceof net.minecraft.world.entity.monster.Spider
        //#endif
                || e instanceof net.minecraft.world.entity.monster.Silverfish || e instanceof net.minecraft.world.entity.monster.Endermite
                || e instanceof net.minecraft.world.entity.animal.Bee;
    }

    // =========================================================================== the rearing display: predators back off

    /** Would its display face down this hunter? (not a starving one, a lab hybrid, or one that dwarfs it) */
    private boolean cows(IndominusRex p) {
        if (p.isBaby() || p.killsOnSight() || p.isHungry() || p.getBehaviourState() == IndominusState.SUBMIT || p.isHerbivore()) return false;
        // reared up it stands ~4 blocks tall: it faces down hunters up to a big theropod's size
        return p.getBbWidth() * p.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 2.2F;
    }

    private void intimidate() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(14.0D),
                r -> r.isAlive() && !r.isHerbivore() && r != this)) {
            if (!this.cows(p)) continue;
            LivingEntity pt = p.getTarget();
            boolean menacing = pt == this || pt instanceof Megatherium || pt == null && p.distanceToSqr(this) < 10.0D * 10.0D;
            if (!menacing || !p.hasLineOfSight(this)) continue;
            ModLog.info("{} backs off from the rearing {}", ModLog.who(p), ModLog.who(this));
            p.beginSubmit(this, 80, true);
        }
    }

    // =========================================================================== the claws

    /** Would a swipe started now reach it? (in the arc in front, within the long fore limbs' reach) */
    public boolean canSwipe(LivingEntity target) {
        return this.inArc(target, SWIPE_REACH, SWIPE_ARC, false)
                && Math.abs(target.getY() - this.getY()) < 4.5D * this.sizeScale() / MODEL_SCALE;
    }

    /** Big enough to be worth the stab (a big dinosaur, a ravager, a Smilodon...), and the stab is ready. */
    public boolean canStab(LivingEntity target) {
        return IndominusConfig.megaClawStab() && this.stabCooldown <= 0 && !this.isBaby() && target.getBbWidth() >= 1.0F
                && this.inArc(target, SWIPE_REACH * 0.9D, 35.0F, false);
    }

    /** The swipe: one fore limb swung in from the side, the claws unfolded (CLAW_SWIPE: the claws land on its hit frame). */
    public void swipe(LivingEntity target) {
        this.swipeTarget = target;
        this.fightRearTicks = Math.max(this.fightRearTicks, 30);
        this.turnBodyToward(target.getX(), target.getZ(), 30.0F);
        this.startAttack(IndominusAction.CLAW_SWIPE, target);
    }

    /** The stab: up on the tripod, both arms brought down together (POUNCE: the claws go in on its hit frame). */
    public void stab(LivingEntity target) {
        ModLog.info("{} rears up to STAB {} with both claws", ModLog.who(this), ModLog.who(target));
        this.stabTarget = target;
        this.stabCooldown = 140 + this.random.nextInt(80);
        this.fightRearTicks = Math.max(this.fightRearTicks, 50);
        this.turnBodyToward(target.getX(), target.getZ(), 40.0F);
        this.startAttack(IndominusAction.POUNCE, target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.CLAW_SWIPE) {
            float size = this.sizeScale() / MODEL_SCALE;
            LivingEntity main = this.swipeTarget != null ? this.swipeTarget : target;
            this.swipeTarget = null;
            AABB area = this.getBoundingBox().inflate(SWIPE_REACH * size, 2.5D * size, SWIPE_REACH * size);
            List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != this && e.isAlive() && (e == main || e == this.getTarget()
                            // (the sweep also catches what is fighting it or a monster - never a bystander: a villager,
                            // a passing player, someone's dog)
                            || !(e instanceof IndominusRex) && (e instanceof net.minecraft.world.entity.monster.Enemy
                                || e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == this))
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && !this.isFriend(e)
                            && !(e instanceof Megatherium));
            for (LivingEntity e : hits) {
                if (this.inArc(e, SWIPE_REACH, SWIPE_ARC, false)) this.claw(e, 1.0F, 1.6F, 0);
            }
            return;
        }
        if (action == IndominusAction.POUNCE) {
            LivingEntity t = this.stabTarget != null ? this.stabTarget : target;
            this.stabTarget = null;
            if (t != null && t.isAlive() && this.inArc(t, SWIPE_REACH * 1.1D, 45.0F, false)) {
                ModLog.info("{} STABS {} with both fore claws", ModLog.who(this), ModLog.who(t));
                this.claw(t, 2.2F, 0.4F, 1);
                if (t.isAlive()) {
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 3), this);      // knocked down, staggered
                    if (t instanceof IndominusRex rex && !rex.isActionLocked()) rex.playAction(IndominusAction.STAGGER);
                } else if (!this.isActionLocked()) {
                    this.playAction(IndominusAction.ROAR);                                              // over the fallen enemy
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** One raking blow of the claws: cuts deep (bleeding), knocks a raised shield aside; insects take far worse. */
    private void claw(LivingEntity e, float damageMul, float knockback, int extraBleed) {
        if (e instanceof Player p && p.isBlocking()) {
            p.getCooldowns().addCooldown(Items.SHIELD, 100);          // the claws rip the shield aside (like an axe)
            p.stopUsingItem();
            this.level().broadcastEntityEvent(p, (byte) 30);
        }
        if (IndominusConfig.megaInsectHater() && isInsect(e)) damageMul *= 2.5F;
        this.hurtOne(e, damageMul, knockback);
        if (e.isAlive() && !this.isBaby() && IndominusConfig.megaClawsBleed()) {
            MobEffectInstance old = e.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(3, old.getAmplifier() + 1);
            lvl = Math.min(3, lvl + extraBleed);
            e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 40 * lvl, lvl), this);
        }
        if (!e.isAlive() && isInsect(e) && IndominusConfig.megaInsectHater()) this.startRage();
    }

    /** The insect rage (ARK's "insect killer"): two minutes stronger and harder to hurt. */
    private void startRage() {
        if (this.rageTicks <= 0) ModLog.info("{} flies into an INSECT RAGE", ModLog.who(this));
        this.rageTicks = 2400;
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 1, false, false, true));
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 1, false, false, true));
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
    }

    // =========================================================================== the hide

    /** Shaggy fur over a hide studded with bony ossicles: blows, bites, claws and arrows do less (not fire, magic...). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && IndominusConfig.megaOssicleHide() && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            if (source.is(DamageTypeTags.IS_PROJECTILE)) amount *= 0.6F;
            else if (source.getDirectEntity() instanceof LivingEntity) amount *= 0.8F;
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== the kill thief

    /** A predator feeding on a kill within smelling range (and not one that dwarfs it), or null. */
    @Nullable
    private IndominusRex findKill() {
        IndominusRex owner = null;
        double best = 48.0D * 48.0D;
        for (IndominusRex other : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                o -> o != this && o.isAlive() && !o.isHerbivore() && o.getKillSpot() != null && !dwarfs(o, this) && !o.killsOnSight())) {
            Vec3 k = other.getKillSpot();
            if (k == null || other.distanceToSqr(k) > 14.0D * 14.0D) continue;
            double d = this.distanceToSqr(k);
            if (d < best) {
                best = d;
                owner = other;
            }
        }
        return owner;
    }

    /** Meat lying about (a dropped carcass): it eats it where it finds it. */
    @Nullable
    private ItemEntity findMeat() {
        List<ItemEntity> meat = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(24.0D, 6.0D, 24.0D),
                i -> i.isAlive() && isMeat(i.getItem()));
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity i : meat) {
            double d = this.distanceToSqr(i);
            if (d < bestD) {
                bestD = d;
                best = i;
            }
        }
        return best;
    }

    private static boolean isMeat(ItemStack s) {
        return s.is(Items.BEEF) || s.is(Items.PORKCHOP) || s.is(Items.MUTTON) || s.is(Items.CHICKEN) || s.is(Items.RABBIT)
                || s.is(Items.ROTTEN_FLESH);
    }

    @Nullable
    public IndominusRex getStealFrom() {
        return this.stealFrom;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.stabCooldown > 0) this.stabCooldown--;
        if (this.fightRearTicks > 0 && this.getTarget() == null) this.fightRearTicks--;
        if (this.stealCooldown > 0) this.stealCooldown--;
        if (this.rageTicks > 0 && --this.rageTicks == 0) ModLog.info("{} calms down (the insect rage is over)", ModLog.who(this));
        if (this.isRaging() != this.rageTicks > 0) this.entityData.set(DATA_RAGE, this.rageTicks > 0);
        if ((this.tickCount + this.getId()) % 20 == 0 && !this.isBaby()) {
            if (IndominusConfig.megaRearingDisplay() && this.isRearing()) this.intimidate();
            // insects (ARK): taken on at sight
            if (IndominusConfig.megaInsectHater() && this.getTarget() == null && !this.isLethargic()) {
                for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                        e -> e.isAlive() && isInsect(e) && (!(e instanceof net.minecraft.world.entity.animal.Bee b) || b.isAngry()))) {
                    if (!this.hasLineOfSight(e)) continue;
                    ModLog.info("{} spots an insect - {} - and goes for it", ModLog.who(this), ModLog.who(e));
                    this.engage(e, 600);
                    break;
                }
            }
        }
        this.updateRear();
    }

    @Override
    public void die(DamageSource source) {
        this.stealFrom = null;
        this.carcass = null;
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.megaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.megaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.megaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.megaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Megatherium && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Megatherium;
    }

    /** (A mammal: the "egg" is the lab's embryo pod - a parent leaves one at its den, standing in for a birth.) */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Megatherium other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MEGATHERIUM_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Megatherium baby = ModEntities.MEGATHERIUM.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Megatherium m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("InsectRage", this.rageTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("InsectRage")) this.rageTicks = tag.getInt("InsectRage");
    }

    // =========================================================================== spawning

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMegatheriumSpawnRules(EntityType<Megatherium> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Megatherium recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MEGA_CALF.get();
                case CLAW_SWIPE, POUNCE, GRAB, STOMP -> ModSounds.MEGA_ATTACK.get();
                case SNIFF -> ModSounds.MEGA_SNIFF.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.MEGA_BELLOW.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP -> ModSounds.MEGA_THREAT.get();
            case CLAW_SWIPE, POUNCE, HEADBUTT, BITE, GRAB -> ModSounds.MEGA_ATTACK.get();
            case SNIFF -> ModSounds.MEGA_SNIFF.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MEGA_AMBIENT.get();
            case STOMP, STAGGER -> ModSounds.MEGA_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.MEGA_CALF.get() : ModSounds.MEGA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MEGA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MEGA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.7F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MEGA_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return ModSounds.MEGA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 1.0F;
    }

    // =========================================================================== goals

    /**
     * The Megatherium fighting (it replaces the herbivores' HerbivoreDefendGoal): it lumbers in - it does not charge, it
     * is too slow - and fights reared up on its tripod: sweeping SWIPES of one fore limb at whatever is in front of it,
     * and against a big enemy the STAB, both claws brought down together. Like the other plant-eaters it drives an enemy
     * off rather than hunting it down: once the enemy is a good way from where the fight started, it lets it go.
     */
    static final class FightGoal extends Goal {
        private final Megatherium rex;
        private Vec3 home = Vec3.ZERO;
        private int attackCooldown;
        private int repath;

        FightGoal(Megatherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.rex.getTarget();
            return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isRetreating() && !this.rex.isFleeing()
                    && this.rex.getBehaviourState() != IndominusState.SUBMIT && this.rex.getBehaviourState() != IndominusState.SLEEP;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.home = this.rex.position();
            this.repath = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
            LivingEntity t = this.rex.getTarget();
            if (t != null && !this.rex.isActionLocked()) {
                this.rex.turnBodyToward(t.getX(), t.getZ(), 40.0F);
                this.rex.fightRearTicks = 40;
                this.rex.playAction(IndominusAction.FRILL_DISPLAY);           // up on the tripod, claws spread, a bellow
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.rex.getTarget();
            if (t == null) return;
            if (this.attackCooldown > 0) this.attackCooldown--;
            double chase = 18.0D + 6.0D * this.rex.sizeScale();
            if (t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 8.0D * 8.0D
                    || this.rex.distanceToSqr(t) > 40.0D * 40.0D) {
                ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
                this.rex.setTarget(null);
                if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
                return;
            }
            if (this.rex.isAttacking()) return;
            this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
            double dist = Math.sqrt(this.rex.distanceToSqr(t));
            float size = this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
            double close = 4.0D * size + t.getBbWidth() * 0.5D;
            if (dist <= close + 0.5D) {
                this.rex.getNavigation().stop();
                this.rex.fightRearTicks = Math.max(this.rex.fightRearTicks, 20);       // reared up while it is in claw reach
                if (!this.rex.isFacing(t.getX(), t.getZ(), 30.0F)) {
                    this.rex.turnBodyToward(t.getX(), t.getZ(), 10.0F);
                    return;
                }
                if (this.attackCooldown <= 0) {
                    if (this.rex.canStab(t) && (t.getHealth() < t.getMaxHealth() * 0.5F || this.rex.getRandom().nextInt(3) == 0)) {
                        this.rex.stab(t);
                        this.attackCooldown = 36;
                    } else if (this.rex.canSwipe(t)) {
                        this.rex.swipe(t);
                        this.attackCooldown = 22 + this.rex.getRandom().nextInt(10);
                    }
                }
                return;
            }
            if (--this.repath <= 0) {
                this.repath = 10;
                this.rex.getNavigation().moveTo(t, IndominusRex.SPEED_RUN);
            }
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    /**
     * The kill thief: it smells a predator's fresh kill (or meat lying about), lumbers over, and - reared up on its
     * tripod, bellowing, the claws spread - drives the predator off the carcass (anything that doesn't dwarf it; a
     * starving one stands and fights), then feeds on it: fed and healed. A carcass left unguarded it simply eats.
     */
    static final class KillThiefGoal extends Goal {
        private static final int GIVE_UP = 900;
        private final Megatherium rex;
        @Nullable
        private ItemEntity meat;
        private int ticks;
        private int eating;
        private int repath;

        KillThiefGoal(Megatherium rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Megatherium m = this.rex;
            if (!IndominusConfig.megaKillThief() || m.isBaby() || m.getTarget() != null || m.stealCooldown > 0 || m.isLethargic()
                    || m.isFleeing() || m.isInWater() || (m.tickCount + m.getId()) % 40 != 0) return false;
            IndominusState s = m.getBehaviourState();
            if (s != IndominusState.IDLE && s != IndominusState.FEED && s != IndominusState.ALERT) return false;
            // an opportunist: when it is peckish, or now and then just because a kill smells good
            if (!m.wantsFood() && m.getRandom().nextInt(3) != 0) return false;
            IndominusRex owner = m.findKill();
            if (owner != null) {
                m.stealFrom = owner;
                m.carcass = owner.getKillSpot();
                this.meat = null;
                ModLog.info("{} smells the kill of {} - lumbers over to take it", ModLog.who(m), ModLog.who(owner));
                return true;
            }
            ItemEntity found = m.findMeat();
            if (found != null) {
                this.meat = found;
                m.carcass = found.position();
                m.stealFrom = null;
                ModLog.info("{} smells meat lying about - goes to eat it", ModLog.who(m));
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Megatherium m = this.rex;
            return m.carcass != null && this.ticks < GIVE_UP && m.getTarget() == null && !m.isFleeing() && !m.isRetreating()
                    && m.getBehaviourState() != IndominusState.SLEEP && m.isAlive();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.eating = 0;
            this.repath = 0;
            this.rex.playAction(IndominusAction.SNIFF);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Megatherium m = this.rex;
            Vec3 spot = m.carcass;
            if (spot == null) return;
            this.ticks++;
            m.claimState();
            IndominusRex owner = m.stealFrom;
            if (owner != null && (!owner.isAlive() || owner.getKillSpot() == null || owner.distanceToSqr(spot) > 16.0D * 16.0D
                    || owner.getBehaviourState() == IndominusState.SUBMIT && owner.distanceToSqr(spot) > 8.0D * 8.0D)) {
                if (owner.isAlive()) ModLog.info("{} has the carcass to itself", ModLog.who(m));
                m.stealFrom = null;                                    // the owner has gone: a free meal
                owner = null;
            }
            if (this.meat != null && !this.meat.isAlive()) {
                m.carcass = null;                                      // someone else had it
                return;
            }
            double d = Math.sqrt(m.distanceToSqr(spot));
            float size = m.sizeScale() / IndominusRex.MODEL_SCALE;
            if (owner != null) {
                // the owner still on its kill: walk up reared, bellowing, claws spread; it gives way (or it is clawed)
                m.getLookControl().setLookAt(owner, 30.0F, 30.0F);
                if (d > 9.0D * size + 2.0D) {
                    if (--this.repath <= 0) {
                        this.repath = 15;
                        m.getNavigation().moveTo(spot.x, spot.y, spot.z, IndominusRex.SPEED_WALK);
                    }
                    return;
                }
                m.getNavigation().stop();
                m.turnBodyToward(owner.getX(), owner.getZ(), 10.0F);
                m.setBehaviourState(IndominusState.THREAT);
                if (this.ticks % 40 == 0 && !m.isActionLocked()) {
                    m.playAction(this.ticks % 80 == 0 ? IndominusAction.ROAR : IndominusAction.FRILL_DISPLAY);
                }
                if (this.ticks % 20 == 0) {
                    if (owner.isHungry()) {
                        // a starving hunter won't give up its meal: it is fought for it
                        ModLog.info("{} won't give up its kill - {} fights for it", ModLog.who(owner), ModLog.who(m));
                        m.setBehaviourState(IndominusState.IDLE);
                        m.engage(owner, 600);
                        return;
                    }
                    ModLog.info("{} is DRIVEN OFF its kill by {}", ModLog.who(owner), ModLog.who(m));
                    owner.beginSubmit(m, 200, true);
                    owner.fleeFrom(m, 160);
                }
                return;
            }
            // the carcass (or the meat) is free: over to it, and feed - tearing, chewing
            if (m.getBehaviourState() == IndominusState.THREAT) m.setBehaviourState(IndominusState.IDLE);
            if (d > 3.0D * size + 1.0D) {
                if (--this.repath <= 0) {
                    this.repath = 15;
                    m.getNavigation().moveTo(spot.x, spot.y, spot.z, IndominusRex.SPEED_WALK);
                }
                return;
            }
            m.getNavigation().stop();
            m.getLookControl().setLookAt(spot.x, spot.y, spot.z, 20.0F, 30.0F);
            m.setBehaviourState(IndominusState.FEED);
            this.eating++;
            if (this.eating % 20 == 5 && !m.isActionLocked()) m.playAction(this.eating % 40 == 5 ? IndominusAction.TEAR : IndominusAction.CHEW);
            if (this.eating >= 120) {
                ModLog.info("{} has fed on the carcass", ModLog.who(m));
                if (this.meat != null && this.meat.isAlive()) {
                    this.meat.getItem().shrink(1);
                    if (this.meat.getItem().isEmpty()) this.meat.discard();
                }
                m.onAte();
                m.heal(m.getMaxHealth() * 0.1F);
                m.carcass = null;
            }
        }

        @Override
        public void stop() {
            Megatherium m = this.rex;
            m.stealFrom = null;
            m.carcass = null;
            this.meat = null;
            m.stealCooldown = 1200 + m.getRandom().nextInt(1200);
            m.getNavigation().stop();
            IndominusState s = m.getBehaviourState();
            if (s == IndominusState.THREAT || s == IndominusState.FEED) m.setBehaviourState(IndominusState.IDLE);
        }
    }
}
