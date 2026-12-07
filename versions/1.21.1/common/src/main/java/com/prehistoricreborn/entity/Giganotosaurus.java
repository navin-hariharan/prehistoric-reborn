package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Giganotosaurus: the apex predator of Jurassic World Dominion and the biggest land carnivore in the mod (~18 blocks
 * long). Built on the shared senses and AI; what makes it a Giganotosaurus (from the film, Chaos Theory and
 * palaeontology):
 * <ul>
 *   <li><b>A natural predator, but the most aggressive one</b> ({@link #killsOnSight()} is false: it doesn't attack
 *       every creature it sees). Players and villagers are attacked on sight; animals when it wants food; but it
 *       "kills for dominance": <b>every big dinosaur</b> it sees is a rival, hungry or not, and so is any big creature
 *       (a horse, a golem, a ravager...) that comes within its territory (24 blocks). Small dinosaurs are food.
 *       Monsters and other mods' creatures only if they attack it.</li>
 *   <li><b>Arch-rival of the T. rex</b>: it seeks out any T. rex within 64 blocks and challenges it with a roar - the
 *       T. rex roars back and the fight is on (Dominion's two fights; the prologue's ancient kill).</li>
 *   <li><b>Dominance among its own kind</b>: two strange Giganotosaurus fight, but not to the death - the one that
 *       drops below 40 % submits and slinks off, and the winner lets it go.</li>
 *   <li><b>The slashing bite</b>: blade-like, serrated (ziphodont) teeth that slice flesh instead of crushing bone -
 *       every bite leaves a bleeding {@link com.prehistoricreborn.effect.LacerationEffect laceration} that deepens with
 *       each bite (milk cures it).</li>
 *   <li><b>The body slam</b>: it shoulders into big rivals (they stagger) and shoves people aside (as it flattened
 *       Rexy in the Biosyn facility).</li>
 *   <li><b>The ground-shaking stomp</b>: its stomp sends a shockwave - creatures on the ground around it are jolted and
 *       slowed.</li>
 *   <li><b>Tracks by smell</b> (carcharodontosaurids had big olfactory bulbs; in Chaos Theory it tracked the Nublar
 *       Six): it follows a quarry it can't see; a bleeding one (or one carrying raw meat) it smells from twice as far.
 *       Hungry, it smells a kill another predator is feeding on and comes to steal it (it took the
 *       Therizinosaurus' kill and Rexy backed off).</li>
 *   <li><b>Distracted by a flare</b> (Kayla's flare): a firework rocket nearby draws it off its quarry.</li>
 *   <li><b>Its weak spot is the face</b> (Claire's taser in the eye, Owen's knife in the snout): a hard hit on the head
 *       makes it rear back.</li>
 *   <li>Stubborn: it only breaks off a fight to heal when it is badly hurt (below 25 %).</li>
 *   <li><b>Four colour schemes</b>: Dominion (the film's grey-green with its facial battle scars), Patagonia, Ash and
 *       Umber; a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed.
 */
public class Giganotosaurus extends IndominusRex {

    /** Renderer scale: ~18 blocks from snout to tail tip, ~6 blocks to the top of the head. */
    public static final float GIGA_MODEL_SCALE = 1.25F;
    /** The colour schemes, by variant id (textures/entity/giganotosaurus/<name>.png); 0 is the film's look. */
    public static final String[] VARIANT_NAMES = {"dominion", "patagonia", "ash", "umber"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/giganotosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID,
                    "textures/entity/giganotosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Its territory: a big creature this close is an intruder, hungry or not. */
    public static final double TERRITORY_RANGE = 24.0D;
    /** How far it goes looking for a T. rex to challenge. */
    private static final double RIVAL_RANGE = 64.0D;
    /** How far it smells a quarry it can't see (twice that for a bleeding one, or one carrying raw meat). */
    private static final double SCENT_RANGE = 24.0D;
    /** How far a flare (firework rocket) draws its attention. */
    private static final double FLARE_RANGE = 48.0D;
    /** Below this share of its health, a Giganotosaurus fighting its own kind gives up and submits. */
    private static final float SUBMIT_AT = 0.4F;

    private int slamCooldown = 60;
    private boolean pendingSlam;
    private int stompCooldown = 80;
    private int rivalCooldown = 100;
    private int scentCooldown = 40;
    private int roarOffCooldown;
    @Nullable
    private IndominusRex roarOffWith;
    private int roarOffIn;
    @Nullable
    private Entity flare;
    private int flinchCooldown;

    public Giganotosaurus(EntityType<? extends Giganotosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 160;
        // the long, low head at the end of the longer neck (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 6.1F, 4.0F);
        this.placePart("neck", 3.9F, 3.4F);
    }

    public static AttributeSupplier.Builder createGiganotosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 165.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.88D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.5D)
                .add(Attributes.STEP_HEIGHT, 1.8D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Giganotosaurus";
    }

    @Override
    public String variantName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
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
        return GIGA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores: it stalks in the open. */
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

    // =========================================================================== temperament: the most aggressive natural predator

    /** A natural predator: not everything it sees is attacked (see {@link #isHuntable}). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * What it goes for once it SEES it:
     * <ul>
     *   <li>players and villagers: on sight (config)</li>
     *   <li>every big dinosaur (rivals, see {@link IndominusRex#isRival}) - hungry or not; a strange Giganotosaurus too
     *       (a dominance fight); small dinosaurs when it wants food</li>
     *   <li>animals when it wants food; any big creature (a horse, a camel, a golem, a ravager...) inside its territory,
     *       hungry or not (config)</li>
     *   <li>anything else (monsters, other mods' mobs): only if it attacked first</li>
     * </ul>
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof IndominusRex other) {
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.provokedBy(other) && !this.isAlly(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.3F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        if (strongEnough && this.isIntruder(e)) return true;                   // territory: big creatures are driven off
        return this.provokedBy(e) && strongEnough;
    }

    /** A big creature (about a horse's size or more) inside its territory. */
    public boolean isIntruder(LivingEntity e) {
        if (!IndominusConfig.gigaTerritorial() || this.isBaby() || e instanceof Giganotosaurus) return false;
        return e.getBbWidth() * e.getBbHeight() >= 2.0F && this.distanceToSqr(e) < TERRITORY_RANGE * TERRITORY_RANGE;
    }

    /** Stubborn: it only breaks off a fight to heal when it is badly hurt. */
    @Override
    public void beginRetreat(@Nullable Entity threat) {
        if (this.getHealth() > this.getMaxHealth() * 0.25F) return;
        super.beginRetreat(threat);
    }

    // =========================================================================== rivals: the T. rex challenge, dominance among its own kind

    /** Going into a fight with a T. rex or another Giganotosaurus: the dominance roar (the rival roars back). */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        if ((target instanceof TyrannosaurusRex || target instanceof Giganotosaurus) && this.roarOffCooldown <= 0
                && this.distanceTo(target) > 8.0D && !this.isActionLocked()) {
            ModLog.info("{} ROARS a challenge at {}", ModLog.who(this), ModLog.who(target));
            this.playAction(IndominusAction.ROAR);
            this.roarOffWith = (IndominusRex) target;
            this.roarOffIn = 30 + this.random.nextInt(15);
            this.roarOffCooldown = 900;
        }
    }

    /** The challenged rival answers the roar - and takes up the fight. */
    private void tickRoarOff() {
        if (this.roarOffCooldown > 0) this.roarOffCooldown--;
        if (this.roarOffWith == null || --this.roarOffIn > 0) return;
        IndominusRex rival = this.roarOffWith;
        this.roarOffWith = null;
        if (!rival.isAlive() || rival.isBaby() || rival.isRetreating()) return;
        if (rival.isSleeping()) rival.wakeUp();
        if (!rival.isActionLocked()) rival.playAction(IndominusAction.ROAR);
        if (rival.getTarget() == null && rival.canAttack(this)) rival.setTarget(this);
        ModLog.info("{} ANSWERS the challenge of {}", ModLog.who(rival), ModLog.who(this));
    }

    /**
     * Every few seconds, when it has nothing to fight: goes looking for a T. rex it knows is around (within 64
     * blocks, seen or not), and - hungry - for a kill another predator is feeding on, to steal it.
     */
    private void tickRivalry() {
        if (--this.rivalCooldown > 0) return;
        this.rivalCooldown = 100;
        if (this.isBaby() || this.getTarget() != null || this.isRetreating() || this.isSleeping() || !this.canHunt()) return;
        if (IndominusConfig.gigaRivalry()) {
            TyrannosaurusRex rex = null;
            double best = RIVAL_RANGE * RIVAL_RANGE;
            for (TyrannosaurusRex t : this.level().getEntitiesOfClass(TyrannosaurusRex.class, this.getBoundingBox().inflate(RIVAL_RANGE, 24.0D, RIVAL_RANGE),
                    t -> t.isAlive() && !t.isBaby())) {
                double d = this.distanceToSqr(t);
                if (d < best) {
                    best = d;
                    rex = t;
                }
            }
            if (rex != null) {
                ModLog.info("{} goes looking for its rival {} ({} blocks)", ModLog.who(this), ModLog.who(rex), ModLog.num(Math.sqrt(best), 0));
                this.onGlimpse(rex.position());
                return;
            }
        }
        if (IndominusConfig.gigaScentTracking() && (this.wantsFood() || this.needsHealing()) && this.getKillSpot() == null) {
            for (IndominusRex other : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(40.0D, 16.0D, 40.0D),
                    o -> o != this && o.isAlive() && !(o instanceof Giganotosaurus) && o.getKillSpot() != null)) {
                ModLog.info("{} smells the kill of {} and comes to STEAL it", ModLog.who(this), ModLog.who(other));
                this.scavengeAt(other.getKillSpot());
                return;
            }
        }
    }

    // =========================================================================== attacks: the slashing bite, the body slam, the stomp

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isAttacking() || this.isActionLocked()) return false;
        // the body slam: it shoulders into a big rival, and now and then shoves a person aside
        boolean big = target instanceof IndominusRex r && !r.isSmallDinosaur();
        if (this.slamCooldown <= 0 && this.inArc(target, 8.0D, 40.0F, false) && this.clearSight(target)
                && this.random.nextInt(big ? 3 : 6) == 0) {
            ModLog.info("{} lunges to SLAM into {}", ModLog.who(this), ModLog.who(target));
            this.turnBodyToward(target.getX(), target.getZ(), 40.0F);
            this.pendingSlam = true;
            this.startAttack(IndominusAction.HEADBUTT, target);
            this.slamCooldown = 160 + this.random.nextInt(80);
            return true;
        }
        // the ground-shaking stomp: something underfoot
        if (this.stompCooldown <= 0 && this.canStomp(target) && this.random.nextInt(3) == 0) {
            this.startAttack(IndominusAction.STOMP, target);
            this.stompCooldown = 200 + this.random.nextInt(100);
            return true;
        }
        return false;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT && this.pendingSlam) {
            this.pendingSlam = false;
            if (target != null && target.isAlive() && this.inArc(target, 9.0D, 55.0F, false)) {
                ModLog.info("{} SLAMS into {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, 0.9F, 4.0F);
                target.push(0.0D, 0.35D, 0.0D);
                target.hurtMarked = true;
                if (target instanceof IndominusRex rival) {
                    if (!rival.isActionLocked()) rival.playAction(IndominusAction.STAGGER);
                } else {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);
                }
            } else {
                ModLog.debug("{} slam missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
        if (action == IndominusAction.STOMP) this.shockwave();
    }

    /** The bite: blade-like teeth slice - the wound keeps bleeding (and deepens with every bite). */
    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && !this.level().isClientSide() && entity instanceof LivingEntity victim && victim.isAlive()
                && IndominusConfig.gigaLaceration() && !(victim instanceof Giganotosaurus)
                && !(victim instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            MobEffectInstance old = victim.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            victim.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 40 * level, level), this);
            ModLog.debug("{} LACERATES {} (level {})", ModLog.who(this), ModLog.who(victim), level + 1);
        }
        return hit;
    }

    /** The stomp shakes the ground: everything standing on it close by is jolted off its feet and slowed. */
    private void shockwave() {
        if (!IndominusConfig.gigaStompShockwave() || this.isBaby()) return;
        double r = 9.0D * this.sizeScale() / MODEL_SCALE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 2.0D, r),
                e -> e != this && e.isAlive() && e.onGround() && !(e instanceof Giganotosaurus)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            double d = this.distanceTo(e);
            if (d > r) continue;
            float k = (float) (1.0D - d / r);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30 + (int) (40 * k), k > 0.5F ? 2 : 1), this);
            e.push(0.0D, 0.1D + 0.3D * k, 0.0D);
            e.hurtMarked = true;
        }
        if (this.level() instanceof ServerLevel level) {
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1D, this.getZ(),
                        60, r * 0.35D, 0.1D, r * 0.35D, 0.15D);
            }
        }
        ModLog.debug("{} stomp SHOCKWAVE ({} blocks)", ModLog.who(this), ModLog.num(r, 1));
    }

    // =========================================================================== being hurt: dominance, the face

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        // a dominance fight with its own kind: the loser submits and slinks off, the winner lets it go
        if (source.getEntity() instanceof Giganotosaurus winner && winner != this && !this.isBaby()
                && this.getHealth() < this.getMaxHealth() * SUBMIT_AT) {
            ModLog.info("{} SUBMITS to {} - the dominance fight is over", ModLog.who(this), ModLog.who(winner));
            this.beginSubmit(winner, 300, true);
            this.ignoreTarget(winner, 2400);
            if (winner.getTarget() == this) winner.setTarget(null);
            winner.ignoreTarget(this, 2400);
            if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        }
        return result;
    }

    /** Its weak spot: a hard blow to the face (the eyes, the snout) makes it rear back. */
    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        boolean hit = super.hurtFromPart(part, source, amount);
        if (hit && !this.level().isClientSide() && this.isAlive() && "head".equals(part.name) && this.flinchCooldown <= 0
                && amount * part.damageScale >= 4.0F && source.getEntity() instanceof Player) {
            this.flinchCooldown = 160;
            ModLog.info("{} is hit in the FACE - rears back", ModLog.who(this));
            if (!this.isActionLocked()) this.playAction(IndominusAction.RECOIL);
            this.skidForward(-0.8D);
        }
        return hit;
    }

    // =========================================================================== scent

    /** Bleeding (a laceration, or below half health) or carrying raw meat: it smells it from twice as far. */
    private static boolean smellsStrongly(LivingEntity e) {
        if (e.hasEffect(ModEffects.LACERATION.delegate()) || e.getHealth() < e.getMaxHealth() * 0.5F) return true;
        if (isRawMeat(e.getMainHandItem()) || isRawMeat(e.getOffhandItem())) return true;
        if (e instanceof Player p) {
            for (ItemStack stack : p.getInventory().items) {
                if (isRawMeat(stack)) return true;
            }
        }
        return false;
    }

    private static boolean isRawMeat(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(net.minecraft.world.item.Items.BEEF) || stack.is(net.minecraft.world.item.Items.PORKCHOP)
                || stack.is(net.minecraft.world.item.Items.MUTTON) || stack.is(net.minecraft.world.item.Items.CHICKEN)
                || stack.is(net.minecraft.world.item.Items.RABBIT) || stack.is(net.minecraft.world.item.Items.ROTTEN_FLESH));
    }

    private double scentRange(LivingEntity e) {
        double range = SCENT_RANGE * (smellsStrongly(e) ? 2.0D : 1.0D);
        if (this.level().isRainingAt(e.blockPosition())) range *= 0.6D;           // rain washes the scent away
        return range * this.sizeScale() / GIGA_MODEL_SCALE;
    }

    /** Tracking by scent: it can follow a quarry it can no longer see - unless it took to the water. */
    @Override
    public boolean smells(LivingEntity target) {
        if (!IndominusConfig.gigaScentTracking() || target.isInWater() || this.isInWater()) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return this.distanceTo(target) <= this.scentRange(target);
    }

    /** Idle and wanting food: it picks up the scent of a quarry it hasn't seen (a bleeding one from far off). */
    private void tickScent() {
        if (--this.scentCooldown > 0) return;
        this.scentCooldown = 40;
        if (!IndominusConfig.gigaScentTracking() || this.isBaby() || this.getTarget() != null || this.isRetreating()
                || this.isSleeping() || !(this.wantsFood() || this.needsHealing()) || this.shouldInvestigate()) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(SCENT_RANGE * 2.0D, 12.0D, SCENT_RANGE * 2.0D);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this && this.isHuntable(e))) {
            double d = this.distanceTo(e);
            if (d > this.scentRange(e) || e.isInWater() || this.canSee(e, false)) continue;
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best != null) {
            ModLog.info("{} picks up the SCENT of {} ({} blocks)", ModLog.who(this), ModLog.who(best), ModLog.num(bestD, 0));
            this.onGlimpse(best.position());
            return;
        }
        ItemEntity meat = null;
        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(48.0D, 12.0D, 48.0D),
                i -> i.isAlive() && this.isFood(i.getItem()))) {
            double d = this.distanceToSqr(item);
            if (d < bestD) {
                bestD = d;
                meat = item;
            }
        }
        if (meat != null && bestD > 18.0D * 18.0D) {          // (closer, the eat goal already goes for it)
            ModLog.info("{} smells MEAT on the ground and goes for it", ModLog.who(this));
            this.onGlimpse(meat.position());
        }
    }

    // =========================================================================== the flare

    /**
     * A flare (a firework rocket) within 48 blocks catches its eye: unless its quarry is right in front of its jaws (or
     * it is fighting another dinosaur), it breaks off and goes after the light.
     */
    private void tickFlares() {
        if (!IndominusConfig.gigaFlareDistraction() || this.isBaby() || this.tickCount % 10 != 0) return;
        FireworkRocketEntity found = null;
        double bestD = FLARE_RANGE * FLARE_RANGE;
        for (FireworkRocketEntity rocket : this.level().getEntitiesOfClass(FireworkRocketEntity.class,
                this.getBoundingBox().inflate(FLARE_RANGE, 32.0D, FLARE_RANGE))) {
            double d = this.distanceToSqr(rocket);
            if (d < bestD) {
                bestD = d;
                found = rocket;
            }
        }
        if (found == null) {
            this.flare = null;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null) {
            if (target instanceof IndominusRex || this.distanceTo(target) < 7.0D * this.sizeScale() / MODEL_SCALE) return;   // busy
            ModLog.info("{} abandons {} - the FLARE draws it away", ModLog.who(this), ModLog.who(target));
            this.ignoreTarget(target, 120);
            this.setTarget(null);
        }
        boolean fresh = found != this.flare;
        this.flare = found;
        this.rushTo(found.position(), 1.5F, "is distracted by the FLARE", fresh);
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || !this.isAlive()) return;
        if (this.slamCooldown > 0) this.slamCooldown--;
        if (this.stompCooldown > 0) this.stompCooldown--;
        if (this.flinchCooldown > 0) this.flinchCooldown--;
        if (!this.isAttacking()) this.pendingSlam = false;            // (an attack cut short)
        this.tickRoarOff();
        this.tickRivalry();
        this.tickScent();
        this.tickFlares();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.gigaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.gigaAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.gigaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.gigaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.gigaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.gigaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Giganotosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Giganotosaurus;        // (super checks the sexes)
    }

    /** The egg keeps a parent's colours (the hatchling wears them). */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Giganotosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.GIGANOTOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Giganotosaurus baby = ModEntities.GIGANOTOSAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Giganotosaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());                          // family: never fights its parents
        }
        return baby;
    }

    public static boolean checkGiganotosaurusSpawnRules(EntityType<Giganotosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Giganotosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.GIGA_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.GIGA_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.GIGA_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.GIGA_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.GIGA_CHIRP.get() : ModSounds.GIGA_RUMBLE.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.GIGA_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return action == IndominusAction.ROAR ? 4.5F : super.volumeFor(action);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.GIGA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 1.15F;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.GIGA_RUMBLE.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.GIGA_CHIRP.get();
        return this.random.nextInt(3) == 0 ? ModSounds.GIGA_RUMBLE.get() : ModSounds.GIGA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.GIGA_CHIRP.get() : ModSounds.GIGA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GIGA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.5F;
    }
}
