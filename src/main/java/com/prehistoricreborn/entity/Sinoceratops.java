package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sinoceratops zhuchengensis, the "Chinese horned face" of the Late Cretaceous Wangshi Group (Shandong) - the only
 * centrosaurine known from Asia, about 7 m long (between a Styracosaurus and a Triceratops). On the shared herbivore
 * brain ({@link HerbivoreDinosaur}: grazing, herds with a leader, keeping watch, defending its calves, territory,
 * contests, imprinting) and the shared quadruped rig (QuadrupedModel). Its own:
 * <ul>
 *   <li><b>Gentle and curious</b> (Fallen Kingdom: the Sinoceratops that licks the paralysed Owen): a player lying down
 *       - asleep in a bed, crawling, or knocked down and badly hurt - is not a threat but a curiosity: it walks over,
 *       sniffs them and licks their face, and trusts them for a while afterwards.</li>
 *   <li><b>Easily calmed</b>: territorial like the Triceratops (a smaller circle), but food settles it - hold out its
 *       food and it stops warning you and comes over to sniff; feed an angry one by hand (or hold food out to one you
 *       haven't hurt) and it forgives you; fed, it tolerates you for a few minutes.</li>
 *   <li><b>Breaking free</b> (Fallen Kingdom: the Carnotaurus seizes a straggler, which fights free and runs): bitten by
 *       a big predator, an adult twists round and rams it with its crowned head - the hunter is thrown back, takes a
 *       heavy blow and staggers; badly hurt, the Sinoceratops then bolts.</li>
 *   <li><b>The crown</b>: ten short hornlets curling forward over its frill and two knobs on its back - with the frill
 *       they turn blows aimed at its face (a quarter less damage from the front). Its weapon is a short, stout nasal
 *       horn and the massive head behind it: the charge ends in a ram that knocks the target flying.</li>
 *   <li><b>Stampede</b> (Camp Cretaceous: the herd fleeing the Scorpios rex, one knocking a gyrosphere aside, another
 *       crashing into a rock): a lab hybrid sends the whole herd stampeding - it bowls aside whatever stands in its way
 *       and can run headlong into a wall.</li>
 *   <li><b>Fire and lava</b> (Fallen Kingdom's eruption: the lava drives it off Owen): it backs away from them.</li>
 *   <li><b>The calf ring</b> ({@link CalfRing}, a centrosaurine herd) and <b>mixed herds</b> (Dominion's Biosyn Valley):
 *       a lone adult joins a Triceratops or Styracosaurus herd.</li>
 *   <li>Rival males shove frill to frill; calves imprint on the player who hatches or feeds them; hunted by the big
 *       predators (a calf, or a lone or weak adult).</li>
 *   <li>Four colour schemes: Nublar (Fallen Kingdom: forest green, the frill ringed orange and white), Wangshi, Loess
 *       and Dusk; a calf takes a parent's.</li>
 * </ul>
 */
public class Sinoceratops extends HerbivoreDinosaur implements CalfRing.Holder {

    /** Renderer scale: ~2.5 blocks to the top of the hips, ~3.2 to the crown, ~8.2 blocks from beak to tail tip. */
    public static final float SINO_MODEL_SCALE = 0.78F;
    public static final String[] VARIANT_NAMES = {"nublar", "wangshi", "loess", "dusk"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** How long a player it was fed by / licked is tolerated (ticks). */
    private static final int TRUST_TICKS = 6000;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/sinoceratops/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/sinoceratops/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** (Made on first use: registerGoals runs inside the Mob constructor, before field initialisers.) */
    private CalfRing ring;
    /** Players it tolerates (fed it, or it licked them): game time until which it won't warn or charge them. */
    private final Map<UUID, Long> trusted = new HashMap<>();
    /** > 0: just calmed (fed / food held out) - not territorial for now. */
    private int calmTicks;
    /** > 0: a lab hybrid is about - the herd stampedes. */
    private int panicTicks;
    /** > 0: it broke free badly hurt and runs. */
    private int boltTicks;
    private int breakFreeCooldown;
    private int shoveCooldown;
    private int crashCooldown;
    private int heatScan;
    /** The fire / lava it is backing away from. */
    @Nullable
    private Vec3 heatFrom;
    private int heatTicks;
    /** Which hitbox part was struck this tick (the head / neck: the crown). */
    private String partHit = "";
    private int partHitTick = -1;
    /** Mixed herds: the Triceratops / Styracosaurus a lone adult tags along with. */
    @Nullable
    private HerbivoreDinosaur mixedLeader;
    private int mixedCheck;
    /** The player it is being curious about right now (for Jade). */
    private boolean curious;

    public Sinoceratops(EntityType<? extends Sinoceratops> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        // the big head with its crowned frill, the short neck, the short thick tail (offsets in blocks at the Indominus'
        // scale: the Styracosaurus' frame, scaled up by the model scale)
        this.placePart("head", 5.3F, 0.9F);
        this.placePart("neck", 3.35F, 1.3F);
        this.placePart("tail_base", -2.0F, 1.55F);
        this.placePart("tail_mid", -3.35F, 0.85F);
        this.placePart("tail_tip", -5.0F, 0.55F);
    }

    public static AttributeSupplier.Builder createSinoceratopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Sinoceratops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isStampeding()) return name + " (stampeding)";
        if (this.calfRing().isHolding()) return name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)");
        if (this.isCharging()) return name + " (charging)";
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
        return SINO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its horn and its massive, crowned head. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** The frill comes up in its threat display, in the ring and while it charges. */
    @Override
    public boolean isFrillFlared() {
        return this.getBehaviourState() == IndominusState.THREAT || this.isCharging();
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new HeatGoal(this));
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(3, new CuriousGoal(this));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    /** Territorial - but not for a while after it has been calmed with food. */
    @Override
    public boolean territorial() {
        return IndominusConfig.sinoTerritorial() && this.calmTicks <= 0;
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.sinoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.5D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** A low browser: ferns, cycads and shrubs up to about 2 blocks up. */
    @Override
    public int browseReach() {
        return 2;
    }

    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    @Override
    public int maxHerdSize() {
        return 10;
    }

    @Override
    public double herdRadius() {
        return 16.0D;
    }

    /** The short horn and the massive head: a heavy ram rather than a deep gore. */
    @Override
    public float chargeDamage() {
        return 1.9F;
    }

    /** It runs - calves, a herd stampeding from a lab hybrid, or an adult that broke free badly hurt. */
    @Override
    public boolean fleesFromPredators() {
        return super.fleesFromPredators() || this.panicTicks > 0 || this.boltTicks > 0;
    }

    public boolean isStampeding() {
        return this.panicTicks > 0 && this.isFleeing();
    }

    public boolean isCurious() {
        return this.curious;
    }

    // =========================================================================== the ram

    /** The charge ends in a ram: the target is knocked flying (further than a Triceratops' gore throws it). */
    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (t.isAlive() && !this.isBaby()) {
            Vec3 d = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
            d = d.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : d.normalize();
            t.push(d.x * 0.5D, 0.15D, d.z * 0.5D);
            t.hurtMarked = true;
        }
    }

    // =========================================================================== trust: food calms it, licks bond it

    public void trust(Player player, int ticks) {
        this.trusted.put(player.getUUID(), this.level().getGameTime() + ticks);
    }

    public boolean trusts(LivingEntity e) {
        Long until = e instanceof Player ? this.trusted.get(e.getUUID()) : null;
        return until != null && until > this.level().getGameTime();
    }

    private boolean holdsFood(Player p) {
        return this.isFood(p.getMainHandItem()) || this.isFood(p.getOffhandItem());
    }

    /** Did this player hurt it lately? (then holding food out doesn't fool it - only feeding it by hand does) */
    private boolean hurtBy(Player p) {
        return this.getLastHurtByMob() == p && this.tickCount - this.getLastHurtByMobTimestamp() < 400;
    }

    /** Settles down: the warning or the charge is called off. */
    private void calmDown(@Nullable Player p, String why) {
        ModLog.info("{} CALMS down ({})", ModLog.who(this), why);
        this.calmTicks = Math.max(this.calmTicks, 600);
        if (p != null) {
            this.trust(p, TRUST_TICKS);
            if (this.getTarget() == p) this.setTarget(null);
        }
        if (this.getBehaviourState() == IndominusState.THREAT) this.setBehaviourState(IndominusState.IDLE);
        if (!this.isActionLocked()) this.playAction(IndominusAction.CALM_SETTLE);
    }

    /** Never warns or charges a player it trusts (unless they hurt it again). */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.trusts(e) && !(e instanceof Player p && this.hurtBy(p))) return false;
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack) && !this.isBaby() && !this.level().isClientSide() && IndominusConfig.sinoFoodCalms()) {
            boolean angry = this.getTarget() == player || this.getBehaviourState() == IndominusState.THREAT;
            this.trusted.put(player.getUUID(), this.level().getGameTime() + TRUST_TICKS);
            this.calmTicks = Math.max(this.calmTicks, 1200);
            if (this.getTarget() == player) this.setTarget(null);
            if (angry) {
                ModLog.info("{} is CALMED by {}'s food", ModLog.who(this), player.getName().getString());
                if (this.getBehaviourState() == IndominusState.THREAT) this.setBehaviourState(IndominusState.IDLE);
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.sinoceratops.calmed", this.getDisplayName()), true);
            }
        }
        return super.mobInteract(player, hand);
    }

    /** A warning called off by food held out; a charge at someone holding food who hasn't hurt it, called off too. */
    private void tickCalming() {
        if (this.calmTicks > 0) this.calmTicks--;
        if (!IndominusConfig.sinoFoodCalms() || this.isBaby() || (this.tickCount + this.getId()) % 10 != 0) return;
        if (this.getTarget() instanceof Player p && !this.isCharging() && this.holdsFood(p) && !this.hurtBy(p)
                && this.distanceToSqr(p) < 16.0D * 16.0D) {
            this.calmDown(p, "food held out by its target");
            return;
        }
        if (this.getTarget() == null && this.getBehaviourState() == IndominusState.THREAT) {
            double r = this.warnRadius() * 1.6D;
            for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(r),
                    p -> p.isAlive() && !p.isSpectator() && this.holdsFood(p) && !this.hurtBy(p))) {
                this.calmDown(p, "food held out");
                return;
            }
        }
    }

    // =========================================================================== breaking free (Fallen Kingdom)

    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        this.partHit = part.name;
        this.partHitTick = this.tickCount;
        return super.hurtFromPart(part, source, amount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // the crown: the frill and its hornlets turn blows aimed at its face
        if (IndominusConfig.sinoCrownShield() && !this.isBaby() && source.getEntity() instanceof LivingEntity a && a != this
                && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
            boolean headHit = this.partHitTick == this.tickCount && ("head".equals(this.partHit) || "neck".equals(this.partHit));
            if (headHit || this.inArc(a, 9.0D, 55.0F, false)) amount *= 0.75F;
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (source.getEntity() instanceof Player p && this.trusts(p)) this.trusted.remove(p.getUUID());   // betrayed
            if (source.getEntity() instanceof IndominusRex r && source.getDirectEntity() == r) this.tryBreakFree(r);
        }
        return result;
    }

    /** Bitten by a big hunter: it twists round and rams it with its crowned head - then fights on, or bolts. */
    private void tryBreakFree(IndominusRex r) {
        if (!IndominusConfig.sinoBreakFree() || this.isBaby() || r.isHerbivore() || r.isBaby() || this.breakFreeCooldown > 0) return;
        if (this.distanceTo(r) > 3.0D + this.getBbWidth() + r.getBbWidth()) return;
        this.breakFreeCooldown = 120 + this.random.nextInt(80);
        ModLog.info("{} BREAKS FREE of {} with a headbutt", ModLog.who(this), ModLog.who(r));
        this.turnBodyToward(r.getX(), r.getZ(), 90.0F);
        this.getLookControl().setLookAt(r, 60.0F, 60.0F);
        this.playAction(IndominusAction.HEADBUTT);
        this.hurtOne(r, 1.4F, 3.5F);
        Vec3 away = new Vec3(r.getX() - this.getX(), 0.0D, r.getZ() - this.getZ());
        away = away.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : away.normalize();
        float size = Math.min(1.0F, (this.getBbWidth() * this.getBbHeight()) / Math.max(0.1F, r.getBbWidth() * r.getBbHeight()));
        r.push(away.x * (0.6D + 0.6D * size), 0.25D, away.z * (0.6D + 0.6D * size));
        r.hurtMarked = true;
        if (r.isAlive()) {
            r.playAction(IndominusAction.STAGGER);
            r.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2), this);
        }
        if (this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.boltTicks = 160;
            if (this.getTarget() == r) this.setTarget(null);
            this.fleeFrom(r, 160);
        }
    }

    // =========================================================================== the stampede (Camp Cretaceous)

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.sinoStampede() && predator instanceof IndominusRex r && r.killsOnSight() && !r.isBaby()) {
            this.panicHerd(predator);
        } else if (IndominusConfig.sinoCalfRing() && this.panicTicks <= 0 && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
        }
        super.onPredatorSpotted(predator);
    }

    /** A lab hybrid: the whole herd panics and runs. */
    private void panicHerd(LivingEntity predator) {
        if (this.panicTicks <= 0) ModLog.info("{} - the herd STAMPEDES from {}", ModLog.who(this), ModLog.who(predator));
        for (Sinoceratops s : this.level().getEntitiesOfClass(Sinoceratops.class, this.getBoundingBox().inflate(32.0D), Sinoceratops::isAlive)) {
            s.panicTicks = Math.max(s.panicTicks, 240);
            s.calfRing().end();
            if (s.getTarget() == predator) s.setTarget(null);
            s.fleeFrom(predator, 240);
        }
    }

    /** Facing a predator that keeps its distance: in the ring, if there are calves to guard (not when panicking). */
    @Override
    public void watch(LivingEntity predator) {
        if (this.panicTicks > 0) return;
        if (IndominusConfig.sinoCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    /** A calf in the ring stays in the middle instead of running. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.panicTicks <= 0 && this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    /** Stampeding: whatever smaller stands in its path is bowled aside; a wall stops it - hard. */
    private void tickStampede() {
        if (this.shoveCooldown > 0) this.shoveCooldown--;
        if (this.crashCooldown > 0) this.crashCooldown--;
        if (this.panicTicks <= 0 || !this.isFleeing() || this.isBaby()) return;
        Vec3 v = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
        if (v.lengthSqr() < 0.01D) {
            if (this.horizontalCollision && this.crashCooldown <= 0 && this.getNavigation().isInProgress() && this.random.nextInt(6) == 0) {
                this.crashCooldown = 200;
                ModLog.info("{} runs headlong into a WALL", ModLog.who(this));
                this.hurt(this.damageSources().flyIntoWall(), 3.0F);
                this.playAction(IndominusAction.STAGGER);
            }
            return;
        }
        if (this.shoveCooldown > 0) return;
        Vec3 dir = v.normalize();
        AABB ahead = this.getBoundingBox().move(dir.scale(1.2D)).inflate(0.3D, 0.0D, 0.3D);
        float mine = this.getBbWidth() * this.getBbHeight();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, ahead,
                e -> e != this && e.isAlive() && !(e instanceof Sinoceratops) && !this.isFriend(e) && e.getBbWidth() * e.getBbHeight() < mine * 0.7F
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            ModLog.info("{} knocks {} aside in the stampede", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 0.3F, 1.6F);
            Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);
            if (side.dot(e.position().subtract(this.position())) < 0.0D) side = side.scale(-1.0D);
            e.push(side.x * 0.7D + dir.x * 0.3D, 0.35D, side.z * 0.7D + dir.z * 0.3D);
            e.hurtMarked = true;
            this.shoveCooldown = 10;
        }
        // vehicles too (the gyrosphere): boats and minecarts are shoved aside
        for (net.minecraft.world.entity.vehicle.VehicleEntity car : this.level().getEntitiesOfClass(net.minecraft.world.entity.vehicle.VehicleEntity.class, ahead)) {
            car.push(dir.x * 0.8D - dir.z * 0.6D, 0.2D, dir.z * 0.8D + dir.x * 0.6D);
            this.shoveCooldown = 10;
        }
    }

    // =========================================================================== fire and lava (Fallen Kingdom)

    private void tickHeat() {
        if (this.heatTicks > 0 && --this.heatTicks <= 0) this.heatFrom = null;
        if (!IndominusConfig.sinoFearsFire() || --this.heatScan > 0) return;
        this.heatScan = 30;
        if (this.isInWater()) return;
        Vec3 fire = this.isOnFire() || this.isInLava() ? this.position() : this.nearbyHeat(4);
        if (fire != null) {
            if (this.heatFrom == null) ModLog.info("{} backs away from the heat at {}", ModLog.who(this), ModLog.pos(fire));
            this.heatFrom = fire;
            this.heatTicks = 60;
        }
    }

    /** The nearest fire or lava within this many blocks (null if none). */
    @Nullable
    private Vec3 nearbyHeat(int r) {
        BlockPos c = this.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    p.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    BlockState s = this.level().getBlockState(p);
                    if (s.is(BlockTags.FIRE) || s.getFluidState().is(FluidTags.LAVA)) return Vec3.atCenterOf(p);
                }
            }
        }
        return null;
    }

    @Nullable
    Vec3 getHeatFrom() {
        return this.heatTicks > 0 ? this.heatFrom : null;
    }

    // =========================================================================== mixed herds (Dominion)

    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own != null || this.isBaby() || !IndominusConfig.sinoMixedHerds()) return own;
        if (this.mixedLeader != null && !this.mixedLeader.isAlive()) this.mixedLeader = null;
        return this.mixedLeader;
    }

    public boolean inMixedHerd() {
        return this.mixedLeader != null && this.mixedLeader.isAlive();
    }

    private void tickMixedHerd() {
        if (--this.mixedCheck > 0) return;
        this.mixedCheck = 200 + this.random.nextInt(40);
        this.mixedLeader = null;
        if (this.isBaby() || !IndominusConfig.sinoMixedHerds() || this.herdSize(32.0D) > 1) return;
        HerbivoreDinosaur best = null;
        double bestD = 40.0D * 40.0D;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(40.0D),
                h -> h.isAlive() && !h.isBaby() && (h instanceof Triceratops || h instanceof Styracosaurus))) {
            double d = this.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        if (best != null) {
            HerbivoreDinosaur lead = best.getHerdLeader();
            this.mixedLeader = lead != null ? lead : best;
            ModLog.debug("{} joins the mixed herd of {}", ModLog.who(this), ModLog.who(this.mixedLeader));
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.panicTicks > 0) this.panicTicks--;
        if (this.boltTicks > 0) this.boltTicks--;
        if (this.breakFreeCooldown > 0) this.breakFreeCooldown--;
        this.calfRing().tick();
        this.tickMixedHerd();
        this.tickCalming();
        this.tickStampede();
        this.tickHeat();
        if (this.tickCount % 1200 == 0) {
            long now = this.level().getGameTime();
            this.trusted.values().removeIf(t -> t < now);
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.sinoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.sinoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.sinoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.sinoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;                                          // any adult of the herd
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Sinoceratops && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Sinoceratops;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Sinoceratops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SINOCERATOPS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Sinoceratops baby = ModEntities.SINOCERATOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Sinoceratops s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkSinoceratopsSpawnRules(EntityType<Sinoceratops> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Sinoceratops recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.SINO_CALF.get() : ModSounds.SINO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.SINO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.SINO_CALF.get() : ModSounds.SINO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.SINO_STEP.get();
            case CHIRP -> ModSounds.SINO_CALF.get();
            case SNIFF, NUZZLE -> ModSounds.SINO_LICK.get();
            case RUMBLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.SINO_CALF.get()
                    : this.isInLove() ? ModSounds.SINO_MATE.get() : ModSounds.SINO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.8F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.7F;
            case SNIFF, NUZZLE -> 0.9F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.SINO_CALF.get();
        return this.isInLove() ? ModSounds.SINO_MATE.get() : ModSounds.SINO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SINO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SINO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.7F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SINO_STEP.get();
    }

    // =========================================================================== goals

    /** Fallen Kingdom's eruption: it backs away from fire and lava close by. */
    static final class HeatGoal extends Goal {
        private final Sinoceratops rex;
        private int repath;

        HeatGoal(Sinoceratops rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.getHeatFrom() != null && this.rex.getBehaviourState() != IndominusState.SLEEP && !this.rex.isLethargic();
        }

        @Override
        public void start() {
            this.repath = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.STARTLE);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Vec3 from = this.rex.getHeatFrom();
            if (from == null || --this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 10;
            Vec3 to = this.rex.fleePoint(from, 12);
            if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, SPEED_TROT);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    /**
     * Fallen Kingdom (Owen paralysed on the ground): a player lying down - asleep, crawling, or knocked down and badly
     * hurt - draws it over to sniff them and lick their face; a player holding out its food draws it over to sniff
     * (and wait to be fed). Afterwards it trusts them for a while.
     */
    static final class CuriousGoal extends Goal {
        private final Sinoceratops rex;
        @Nullable
        private Player player;
        private int ticks;
        private int licks;
        private int cooldown = 200;
        private int repath;

        CuriousGoal(Sinoceratops rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        static boolean lyingDown(Player p) {
            return p.isSleeping() || p.isVisuallyCrawling() || p.getHealth() <= p.getMaxHealth() * 0.3F;
        }

        private boolean interesting(Player p) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative() && !p.isSleeping()) return false;
            if (this.rex.getLastHurtByMob() == p && this.rex.tickCount - this.rex.getLastHurtByMobTimestamp() < 600) return false;
            return lyingDown(p) || IndominusConfig.sinoFoodCalms() && this.rex.holdsFood(p);
        }

        private boolean calm() {
            IndominusState s = this.rex.getBehaviourState();
            return this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isLethargic() && this.rex.getHeatFrom() == null
                    && !this.rex.isInLove() && !this.rex.calfRing().isHolding()
                    && (s == IndominusState.IDLE || s == IndominusState.ALERT || s == IndominusState.FEED);
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!IndominusConfig.sinoCurious() || (this.rex.tickCount + this.rex.getId()) % 20 != 0 || !this.calm()) return false;
            Player best = null;
            double bestD = 16.0D * 16.0D;
            for (Player p : this.rex.level().getEntitiesOfClass(Player.class, this.rex.getBoundingBox().inflate(16.0D, 6.0D, 16.0D), this::interesting)) {
                double d = this.rex.distanceToSqr(p) * (lyingDown(p) ? 0.5D : 1.0D);      // the one lying down first
                if (d < bestD && this.rex.hasLineOfSight(p)) {
                    bestD = d;
                    best = p;
                }
            }
            this.player = best;
            return best != null;
        }

        @Override
        public boolean canContinueToUse() {
            Player p = this.player;
            return p != null && this.interesting(p) && this.calm() && this.ticks < 320 && this.licks < 3
                    && this.rex.distanceToSqr(p) < 22.0D * 22.0D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.licks = 0;
            this.repath = 0;
            this.rex.curious = true;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
            if (this.player != null) ModLog.info("{} is CURIOUS about {}", ModLog.who(this.rex), this.player.getName().getString());
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Player p = this.player;
            if (p == null) return;
            this.ticks++;
            this.rex.getLookControl().setLookAt(p.getX(), p.getY() + 0.3D, p.getZ(), 30.0F, 30.0F);
            double reach = 1.6D + this.rex.getBbWidth() * 0.5D + 2.2D * this.rex.sizeScale() / MODEL_SCALE;
            double d = Math.sqrt(this.rex.distanceToSqr(p));
            if (d > reach) {
                if (--this.repath <= 0) {
                    this.repath = 10;
                    this.rex.getNavigation().moveTo(p, SPEED_WALK);
                }
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(p.getX(), p.getZ(), 10.0F);
            if (this.rex.isActionLocked() || this.ticks % 40 != 0) return;
            if (!lyingDown(p)) {                                   // food held out: a good sniff, and it waits to be fed
                this.rex.playAction(IndominusAction.SNIFF);
                return;
            }
            if (this.licks == 0 && this.ticks % 80 != 0) {
                this.rex.playAction(IndominusAction.SNIFF);
                return;
            }
            this.licks++;
            this.rex.playAction(IndominusAction.NUZZLE);           // the lick
            ModLog.info("{} LICKS {}", ModLog.who(this.rex), p.getName().getString());
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.sinoceratops.licked", this.rex.getDisplayName()), true);
            if (this.rex.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getEyeY() - (p.isSleeping() || p.isVisuallyCrawling() ? 0.8D : 0.2D), p.getZ(),
                        10, 0.25D, 0.15D, 0.25D, 0.1D);
                if (this.licks == 1) sl.sendParticles(ParticleTypes.HEART, this.rex.getX(), this.rex.getY() + this.rex.getBbHeight() + 0.3D,
                        this.rex.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.0D);
            }
            this.rex.trust(p, TRUST_TICKS);
        }

        @Override
        public void stop() {
            this.rex.curious = false;
            this.rex.getNavigation().stop();
            this.cooldown = this.licks > 0 ? 600 + this.rex.getRandom().nextInt(600) : 200 + this.rex.getRandom().nextInt(200);
            this.player = null;
        }
    }
}
