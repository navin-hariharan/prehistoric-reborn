package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Raphus rex, the "DodoRex": a lab-made hybrid of the Tyrannosaurus rex and the dodo (Raphus cucullatus) - ARK: Survival
 * Evolved's DodoRex (2015), "from a distance a T. rex with a dodo's head", built here as a plain hybrid (no fire breath,
 * no regeneration, no summoned Zomdodos: those were ARK's Halloween-event powers). Built on the shared senses and AI;
 * what makes it a DodoRex:
 * <ul>
 *   <li><b>A lab-made killer</b> ({@link #killsOnSight()}): like the other hybrids it goes for everything it sees -
 *       players, villagers, animals, monsters and every other dinosaur - sparing only its own family.</li>
 *   <li><b>The crushing beak</b>: a dodo's huge, hooked beak (lined with tomial "fangs", ARK) instead of a mouthful of
 *       teeth. It crushes rather than slices: a raised shield is wrenched aside (disabled for 5 seconds and badly
 *       damaged) and every bite grinds the armour it closes on.</li>
 *   <li><b>Hook and toss</b>: it hooks smaller creatures - a player, a villager, a sheep - on its beak and flings them
 *       over its shoulder like a bird tossing a morsel.</li>
 *   <li><b>The feather display</b>: squaring up to a quarry it puffs up its whole coat, spreads its stubby dodo wings
 *       and booms - small creatures nearby scatter, and its quarry knows it is coming.</li>
 *   <li><b>The clumsy charge</b>: it charges like a T. rex - but a missed charge carries it on and it stumbles and
 *       staggers before it can turn: a moment to get away (or to strike).</li>
 *   <li><b>A greedy dodo</b>: fruit (an apple, melon, berries...) dropped near it catches its eye - unless its quarry is
 *       right at its beak it breaks off and goes to gobble it; each lure works less well than the last. It eats fruit and
 *       seeds as well as meat.</li>
 *   <li><b>Binocular vision</b> (the T. rex's forward-facing eyes): it picks out what is in front of it faster.</li>
 *   <li>A dodo's habits: the pigeon-like head-bob and a waddling strut at a walk; it preens its coat, dust-bathes when it
 *       rests on sand or dirt, and calls with deep booms. It swims like the T. rex.</li>
 *   <li><b>Four colour schemes</b>: ARK (brown and dark-brown feathers, rusted gold in places), White Dodo, Slate (the
 *       real dodo's blue-grey) and Nightfall; a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed. No natural spawning: lab only (T. rex DNA + Chicken DNA).
 */
public class RaphusRex extends IndominusRex {

    /** Renderer scale: the T. rex's frame (~4.5 blocks to the back, ~15 blocks from the tip of the hook to the tail). */
    public static final float RAPHUS_MODEL_SCALE = 1.1F;
    /** The colour schemes, by variant id (textures/entity/raphus_rex/<name>.png); 0 is ARK's look. */
    public static final String[] VARIANT_NAMES = {"ark", "white_dodo", "slate", "nightfall"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/raphus_rex/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID,
                    "textures/entity/raphus_rex/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The feather display is on (the coat puffed up, the wings spread): synced for the model. */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(RaphusRex.class, EntityDataSerializers.BOOLEAN);
    /** How far dropped fruit catches its eye. */
    private static final double FRUIT_RANGE = 24.0D;
    /** How far the display scatters small creatures. */
    private static final double DISPLAY_RANGE = 14.0D;

    private int displayTicks;
    private int displayCooldown = 60;
    @Nullable
    private LivingEntity displayedAt;
    private int tossCooldown = 80;
    private boolean pendingToss;
    private int stumbleCooldown;
    @Nullable
    private ItemEntity fruit;
    private int fruitCooldown;
    /** Fruit lures it fell for lately: each one works less well (decays a step a minute). */
    private int luresTaken;
    private int lureDecay;
    private int gobbleTicks;
    private int callCooldown = 600;

    public RaphusRex(EntityType<? extends RaphusRex> type, Level level) {
        super(type, level);
        this.xpReward = 140;
        // the T. rex's short neck, the head a little further forward for the long beak (adult offsets in blocks)
        this.placePart("head", 6.0F, 3.85F);
        this.placePart("neck", 3.6F, 3.2F);
    }

    public static AttributeSupplier.Builder createRaphusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Raphus rex";
    }

    @Override
    public String variantName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)] + (this.isFrillFlared() ? " (display)" : "");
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
        return RAPHUS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores: a feathered animal. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** The stubby wings spread out for the display (the model's arm fan, on the display flag). */
    @Override
    public boolean fansArms() {
        return true;
    }

    /** The feather display (the model reads it as the "frill": the coat puffed up, the wings spread). */
    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_DISPLAY);
    }

    // =========================================================================== senses: binocular vision

    /** Forward-facing eyes (the T. rex's): what is straight ahead of its beak it picks out faster. */
    @Override
    public float visionGain(LivingEntity e) {
        float gain = super.visionGain(e);
        if (gain > 0.0F && this.inViewCone(e, 30.0F)) gain *= 1.25F;
        return gain;
    }

    // =========================================================================== food: meat, fruit and seeds

    /** A dodo's diet on top of a tyrannosaur's: meat, and fruit and seeds. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || isFruit(stack) || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS) || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.TORCHFLOWER_SEEDS)
                || stack.is(Items.PITCHER_POD);
    }

    /** What it can't resist: fruit. */
    public static boolean isFruit(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.APPLE) || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)
                || stack.is(Items.MELON_SLICE) || stack.is(Items.GLISTERING_MELON_SLICE) || stack.is(Items.MELON)
                || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.CHORUS_FRUIT));
    }

    /**
     * The greedy dodo: fruit lying within 24 blocks catches its eye. Unless its quarry is right at its beak (or it is
     * fighting another dinosaur) it breaks off and goes to gobble it - each lure it fell for lately makes the next less
     * likely to work (back to full after a few minutes).
     */
    private void tickFruit() {
        if (this.gobbleTicks > 0) {
            this.tickGobble();
            return;
        }
        if (this.fruitCooldown > 0) this.fruitCooldown--;
        if (this.luresTaken > 0 && ++this.lureDecay >= 1200) {
            this.luresTaken--;
            this.lureDecay = 0;
        }
        if (!IndominusConfig.raphusFruitLure() || this.isBaby() || this.tickCount % 10 != 0 || this.isSleeping() || this.isRetreating()) return;
        if (this.fruit != null && (!this.fruit.isAlive() || !isFruit(this.fruit.getItem()))) this.fruit = null;
        if (this.fruit == null) {
            if (this.fruitCooldown > 0) return;
            ItemEntity found = null;
            double best = FRUIT_RANGE * FRUIT_RANGE;
            for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(FRUIT_RANGE, 8.0D, FRUIT_RANGE),
                    i -> i.isAlive() && isFruit(i.getItem()))) {
                double d = this.distanceToSqr(item);
                if (d < best) {
                    best = d;
                    found = item;
                }
            }
            if (found == null) return;
            LivingEntity target = this.getTarget();
            if (target != null) {
                float s = this.sizeScale() / MODEL_SCALE;
                if (target instanceof IndominusRex || this.distanceTo(target) < 6.0D * s) return;          // busy
                float chance = 1.0F / (1.0F + this.luresTaken);
                if (this.random.nextFloat() > chance) {
                    ModLog.info("{} ignores the fruit - it has fallen for that before", ModLog.who(this));
                    this.fruitCooldown = 200;
                    return;
                }
                ModLog.info("{} abandons {} - it can't resist the FRUIT", ModLog.who(this), ModLog.who(target));
                this.ignoreTarget(target, 160);
                this.setTarget(null);
                this.luresTaken++;
                this.lureDecay = 0;
            }
            this.fruit = found;
            this.rushTo(found.position(), 1.2F, "spots FRUIT");
            if (!this.isActionLocked() && this.random.nextBoolean()) this.playAction(IndominusAction.CHIRP);
            return;
        }
        if (this.getTarget() != null) {
            this.fruit = null;
            return;
        }
        double reach = 5.5D * this.sizeScale() / MODEL_SCALE;
        if (this.distanceToSqr(this.fruit) < reach * reach) {
            this.getNavigation().stop();
            this.turnBodyToward(this.fruit.getX(), this.fruit.getZ(), 30.0F);
            this.gobbleTicks = 1;
            this.playAction(IndominusAction.TEAR);
        } else if (this.tickCount % 20 == 0) {
            this.rushTo(this.fruit.position(), 1.2F, "goes for the fruit", false);
        }
    }

    /** Pecks it up, two beakfuls and a gulp. */
    private void tickGobble() {
        this.getNavigation().stop();
        ItemEntity f = this.fruit;
        if (f != null && f.isAlive()) this.getLookControl().setLookAt(f.getX(), f.getY(), f.getZ(), 30.0F, 40.0F);
        if (++this.gobbleTicks == 12) this.playAction(IndominusAction.TEAR);
        if (this.gobbleTicks < 26) return;
        this.gobbleTicks = 0;
        this.fruit = null;
        this.fruitCooldown = 60;
        if (f == null || !f.isAlive() || !isFruit(f.getItem())) return;
        ItemStack rest = f.getItem().copy();
        rest.shrink(1);
        if (rest.isEmpty()) {
            f.discard();
        } else {
            f.setItem(rest);
        }
        this.playAction(IndominusAction.SWALLOW);
        this.onAte();
        ModLog.info("{} GOBBLES the fruit", ModLog.who(this));
    }

    // =========================================================================== the feather display

    /** Squaring up to a quarry: the coat puffed up, the wings spread, the beak open - a boom. */
    public void featherDisplay(@Nullable LivingEntity at) {
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 8;
        this.entityData.set(DATA_DISPLAY, true);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        this.displayCooldown = 500 + this.random.nextInt(300);
        this.displayedAt = at;
        if (at != null) this.revealTo(at);
        ModLog.info("{} puts on its FEATHER DISPLAY{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        // small creatures nearby scatter
        double r = DISPLAY_RANGE * this.sizeScale() / MODEL_SCALE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive() && e != at)) {
            if (e instanceof IndominusRex d) {
                if (!d.isAlly(this) && (d.isBaby() || d.isSmallDinosaur())) d.fleeFrom(this, 120);
            } else if (e instanceof Animal a && a.getBbWidth() < 1.2F
                    && !(a instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 16, 7, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.8D);
            }
        }
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.getBehaviourState() == IndominusState.THREAT) this.displayTicks = Math.max(this.displayTicks, 10);
        if (this.displayTicks > 0) this.displayTicks--;
        boolean on = this.displayTicks > 0 && this.isAlive() && !this.isBaby();
        if (on != this.isFrillFlared()) this.entityData.set(DATA_DISPLAY, on);
    }

    // =========================================================================== attacks: the display, hook and toss

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isAttacking() || this.isActionLocked()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        // the display: once, as it squares up to a quarry that is still a little way off
        if (IndominusConfig.raphusFeatherDisplay() && this.displayCooldown <= 0 && target != this.displayedAt
                && dist > 7.0D * s && dist < 22.0D * s && this.random.nextInt(3) == 0) {
            this.getNavigation().stop();
            this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
            this.featherDisplay(target);
            return true;
        }
        // hook and toss: a smaller creature in front of the beak is hooked and flung
        if (IndominusConfig.raphusHookToss() && this.tossCooldown <= 0 && tossable(target) && this.inArc(target, 6.5D, 40.0F, false)
                && this.canBite(target) && this.random.nextInt(3) == 0) {
            ModLog.info("{} lunges to HOOK {}", ModLog.who(this), ModLog.who(target));
            this.turnBodyToward(target.getX(), target.getZ(), 40.0F);
            this.pendingToss = true;
            this.startAttack(IndominusAction.BITE, target);
            this.tossCooldown = 120 + this.random.nextInt(80);
            return true;
        }
        return false;
    }

    /** Small enough to hook up and fling: people, villagers, animals up to a pig or a sheep - no dinosaur but a small one. */
    private static boolean tossable(LivingEntity e) {
        if (!e.isAlive() || e.isPassenger() || e.isVehicle()) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (e instanceof IndominusRex r && !(r.isSmallDinosaur() || r.isBaby())) return false;
        return e.getBbWidth() <= 1.0F && e.getBbHeight() <= 2.0F;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        boolean toss = action == IndominusAction.BITE && this.pendingToss;
        this.pendingToss = false;
        super.resolveAttack(action, target);
        if (toss && target != null && target.isAlive() && tossable(target) && this.inArc(target, 7.5D, 50.0F, false)
                && this.getLastHurtMob() == target) {
            // over its shoulder: up, and back past its side
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            double side = this.random.nextBoolean() ? 1.0D : -1.0D;
            double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
            double rx = -fz * side, rz = fx * side;
            target.setDeltaMovement(-fx * 0.55D + rx * 0.6D, 0.75D, -fz * 0.55D + rz * 0.6D);
            target.hurtMarked = true;
            target.fallDistance = 0.0F;
            ModLog.info("{} HOOKS {} on its beak and FLINGS it", ModLog.who(this), ModLog.who(target));
        }
    }

    /** The crushing beak: a raised shield is wrenched aside, armour is ground. */
    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean crush = IndominusConfig.raphusBeakCrush() && !this.isBaby() && !this.level().isClientSide();
        if (crush && entity instanceof Player p && p.isBlocking() && !p.isCreative()) this.wrenchShield(p);
        boolean hit = super.doHurtTarget(entity);
        if (hit && crush && entity instanceof LivingEntity victim) this.grindArmour(victim);
        return hit;
    }

    private void wrenchShield(Player p) {
        ItemStack shield = p.getUseItem();
        if (!shield.isEmpty() && shield.isDamageableItem()) shield.hurtAndBreak(20, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
        p.getCooldowns().addCooldown(Items.SHIELD, 100);
        p.stopUsingItem();
        this.level().broadcastEntityEvent(p, (byte) 30);
        ModLog.info("{} wrenches the shield of {} aside with its beak", ModLog.who(this), ModLog.who(p));
    }

    private void grindArmour(LivingEntity target) {
        int wear = 3 + this.random.nextInt(3);
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = target.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.isDamageableItem()) stack.hurtAndBreak(wear, target, slot);
        }
    }

    /** The clumsy charge: a missed charge carries it on further - and it stumbles before it can turn. */
    @Override
    public void skidForward(double strength) {
        if (strength <= 0.0D || this.isBaby()) {
            super.skidForward(strength);
            return;
        }
        super.skidForward(strength * 1.5D);
        if (IndominusConfig.raphusClumsyCharge() && this.stumbleCooldown <= 0 && this.onGround() && !this.isInWater()) {
            ModLog.info("{} overshoots and STUMBLES", ModLog.who(this));
            this.playAction(IndominusAction.STAGGER);
            this.stumbleCooldown = 120;
        }
    }

    // =========================================================================== its habits: the dust bath, the boom

    private void tickHabits() {
        if (this.stumbleCooldown > 0) this.stumbleCooldown--;
        if (this.tossCooldown > 0) this.tossCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.isBaby() || this.isActionLocked() || this.getTarget() != null) return;
        IndominusState state = this.getBehaviourState();
        // the dust bath: resting on sand, dirt or gravel by day, it wriggles and throws the dust over its feathers
        if (state == IndominusState.REST && this.level().isDay() && this.random.nextInt(240) == 0) {
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (ground.is(BlockTags.SAND) || ground.is(BlockTags.DIRT) || ground.is(net.minecraft.world.level.block.Blocks.GRAVEL)) {
                this.playAction(IndominusAction.SHAKE);
                if (this.level() instanceof ServerLevel level) {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.6D, this.getZ(),
                            50, 1.6D, 0.5D, 1.6D, 0.12D);
                }
                ModLog.debug("{} DUST-BATHES", ModLog.who(this));
            }
        }
        // the booming territorial call, now and then, when it is calm
        if (state == IndominusState.IDLE && this.callCooldown <= 0 && !this.isStalking() && this.random.nextInt(400) == 0) {
            this.playAction(IndominusAction.RUMBLE);
            this.playSound(ModSounds.RAPHUS_CALL.get(), 3.5F, this.getVoicePitch());
            this.callCooldown = 1800 + this.random.nextInt(1800);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || !this.isAlive()) return;
        if (!this.isAttacking()) this.pendingToss = false;               // (an attack cut short)
        this.tickDisplay();
        this.tickFruit();
        this.tickHabits();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide()) {
            this.gobbleTicks = 0;                                        // (hurt: it forgets the fruit)
            this.fruit = null;
        }
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RaphusLures", this.luresTaken);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.luresTaken = tag.getInt("RaphusLures");
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.raphusAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.raphusAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.raphusNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.raphusMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.raphusAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.raphusArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof RaphusRex && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof RaphusRex;            // (super checks the sexes)
    }

    /** The egg keeps a parent's colours (the hatchling wears them). */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof RaphusRex other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.RAPHUS_REX_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        RaphusRex baby = ModEntities.RAPHUS_REX.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof RaphusRex other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());                          // family: never fights its parents
        }
        return baby;
    }

    public static boolean checkRaphusSpawnRules(EntityType<RaphusRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Raphus rex recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.RAPHUS_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.RAPHUS_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.RAPHUS_STEP.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> ModSounds.RAPHUS_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.RAPHUS_CHIRP.get() : ModSounds.RAPHUS_GROWL.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.RAPHUS_GROWL.get();
            case YAWN -> ModSounds.RAPHUS_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case FRILL_DISPLAY -> 3.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.RAPHUS_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 1.05F;
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.RAPHUS_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(4) == 0 ? ModSounds.RAPHUS_BREATH.get() : null;
        if (this.isBaby()) return ModSounds.RAPHUS_CHIRP.get();
        if (this.getBehaviourState() == IndominusState.REST) return ModSounds.RAPHUS_BREATH.get();
        return this.random.nextInt(3) == 0 ? ModSounds.RAPHUS_GROWL.get() : ModSounds.RAPHUS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.RAPHUS_CHIRP.get() : ModSounds.RAPHUS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RAPHUS_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.5F;
    }
}
