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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Carcharodontosaurus saharicus, the "shark-toothed lizard": the giant carcharodontosaurid of the Kem Kem beds of
 * Cenomanian North Africa (~12-13 m, rivalling its cousin the Giganotosaurus), the land-bound apex predator that shared
 * its world with the river-hunting Spinosaurus. Built on the shared senses and AI; a natural predator
 * ({@link #killsOnSight()} is false) that attacks players and villagers on sight. What makes it a Carcharodontosaurus
 * (palaeontology, Planet Dinosaur, ARK, Jurassic World Evolution):
 * <ul>
 *   <li><b>The shredding bite</b>: its teeth - among the largest of any theropod, thin, flat and serrated like a
 *       shark's or a steak knife - slice flesh: every bite leaves a bleeding
 *       {@link com.prehistoricreborn.effect.LacerationEffect laceration} that deepens with each bite (milk cures it),
 *       and the shredded wound won't close (the bite strips Regeneration - ARK's "Shredded").</li>
 *   <li><b>Bloodrage</b> (ARK): every kill feeds its blood-lust - a stack of Bloodrage (more for big kills, up to
 *       {@value #MAX_RAGE}); each one makes its bite harder and its wounds heal faster. It ebbs away slowly, faster when
 *       it goes long without a kill. Its mate close by shares half of it.</li>
 *   <li><b>The killing frenzy</b> (ARK): a kill throws it into a 10-second frenzy: faster, and nothing staggers,
 *       rocks or slows it.</li>
 *   <li><b>The war cry</b> (ARK): roaring with Bloodrage in it and its mate or young about, it spends it all on a
 *       rallying roar - they run faster and hit harder for a while (longer, the more it spent).</li>
 *   <li><b>The tail sweep</b> (ARK): something at its flanks or behind it - or a crowd round it - gets a sweeping tail
 *       blow that throws it off its feet.</li>
 *   <li><b>Wound, then follow the blood</b> (Planet Dinosaur's Ouranosaurus hunt; the slashing-bite hunting of
 *       carcharodontosaurids): on prey bigger than itself it bites and backs off, shadowing the bleeding animal until it
 *       has weakened, then goes in for the kill. It follows a bleeding quarry's scent from up to 48 blocks away, out of
 *       sight (rain washes it out).</li>
 *   <li><b>Eyes for movement</b> (Stevens 2006: crocodile-like binocular vision, judging distance by motion): it
 *       notices anything that moves quickly, but is slow to pick out a creature that keeps still.</li>
 *   <li><b>The rivals of the Kem Kem</b>: it roars a challenge at a Spinosaurus, a Giganotosaurus or a T. rex before it
 *       fights it, and the rival answers. Hungry, it goes for the kill another predator is feeding on (Planet Dinosaur's
 *       drought: the carcass fight with the Spinosaurus).</li>
 *   <li><b>Dominance, not death</b> (Planet Dinosaur's rival males): a fight with its own kind - or with its bigger
 *       cousin the Giganotosaurus - ends when the loser (below 40 %) backs down and walks away.</li>
 *   <li><b>Hunts in pairs</b> (Jurassic World Evolution's groups of 2-3; ARK's mated pair): its mate joins its hunts
 *       and they share what they see.</li>
 *   <li>Four colour schemes: Kem Kem, Sirocco, Tethys and Bloodrage; a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed, never ridden.
 */
public class Carcharodontosaurus extends IndominusRex {

    /** Renderer scale: ~16 blocks from snout to tail tip, ~5.5 blocks to the top of the head (the Giganotosaurus: 1.25). */
    public static final float CARCHA_MODEL_SCALE = 1.15F;
    /** The colour schemes, by variant id (textures/entity/carcharodontosaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"kem_kem", "sirocco", "tethys", "bloodrage"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/carcharodontosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID,
                    "textures/entity/carcharodontosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Most Bloodrage stacks. */
    public static final int MAX_RAGE = 20;
    /** Bite damage per stack (x base). */
    public static final double RAGE_DAMAGE = 0.04D;
    /** Stacks needed for the war cry. */
    public static final int WARCRY_MIN = 6;
    /** The killing frenzy, ticks. */
    public static final int FRENZY_TICKS = 200;
    private static final double RIVAL_RANGE = 48.0D;
    private static final double BLOOD_SCENT_RANGE = 48.0D;
    private static final double SCENT_RANGE = 16.0D;
    private static final double PAIR_RANGE = 32.0D;
    private static final double WAIT_MIN = 10.0D;
    private static final double WAIT_MAX = 18.0D;
    /** Below this share of its health, a fight with its own kind (or a Giganotosaurus) ends: it backs down. */
    private static final float SUBMIT_AT = 0.4F;
    private static final ResourceLocation RAGE_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "carcharodontosaurus_bloodrage");
    private static final ResourceLocation FRENZY_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "carcharodontosaurus_frenzy");

    private static final EntityDataAccessor<Integer> DATA_RAGE = SynchedEntityData.defineId(Carcharodontosaurus.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FRENZY = SynchedEntityData.defineId(Carcharodontosaurus.class, EntityDataSerializers.BOOLEAN);

    // ---- Bloodrage / frenzy
    private int ticksSinceKill = 100000;
    private int frenzyTicks;
    // ---- attacks
    private int sweepCooldown = 80;
    private boolean pendingSweep;
    // ---- wound and follow
    private int waitTicks;
    @Nullable
    private LivingEntity waitTarget;
    private int waitsOnTarget;
    @Nullable
    private LivingEntity lastWaited;
    // ---- rivals, scent
    private int roarOffCooldown;
    @Nullable
    private IndominusRex roarOffWith;
    private int roarOffIn;
    private int rivalCooldown = 100;
    private int scentCooldown = 40;
    private boolean answering;

    public Carcharodontosaurus(EntityType<? extends Carcharodontosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        // the very long, low head on the strong neck (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 6.4F, 3.8F);
        this.placePart("neck", 3.9F, 3.4F);
    }

    public static AttributeSupplier.Builder createCarcharodontosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 155.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.8D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RAGE, 0);
        builder.define(DATA_FRENZY, false);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Carcharodontosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFrenzied()) return name + " (killing frenzy)";
        if (this.waitTicks > 0) return name + " (following the blood)";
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
        return CARCHA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No chromatophores: it hunts in the open. */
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

    // =========================================================================== temperament

    /** A natural predator: it hunts for food, attacks people on sight and fights every big rival. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * What it goes for once it SEES it: players and villagers on sight (config); every big carnivorous dinosaur (a
     * rival, see {@link IndominusRex#isRival}); small dinosaurs and animals when it wants food - and a big plant-eater
     * then too, once it is bleeding; anything else only if it attacked first.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e == this.waitTarget && this.waitTicks > 0) return false;                // (it is letting it bleed)
        if (e instanceof IndominusRex other) {
            if (this.isAlly(other)) return false;
            boolean bleedingGiant = other.isHerbivore() && !other.isBaby() && e.hasEffect(ModEffects.LACERATION.delegate())
                    && (this.wantsFood() || this.needsHealing());
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || bleedingGiant || this.isPrey(other)
                    || this.provokedBy(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.3F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        return this.provokedBy(e) && strongEnough;
    }

    /** Stubborn: it breaks off a fight to heal only when badly hurt - and never in a frenzy. */
    @Override
    public void beginRetreat(@Nullable Entity threat) {
        if (this.isFrenzied() || this.getHealth() > this.getMaxHealth() * 0.25F) return;
        super.beginRetreat(threat);
    }

    /**
     * Eyes for movement: crocodile-like binocular vision that judges distance by motion (Stevens 2006). Anything
     * moving fast catches its eye sooner; a creature that keeps still is much slower to be picked out.
     */
    @Override
    public float visionGain(LivingEntity e) {
        float gain = super.visionGain(e);
        if (gain <= 0.0F || gain >= 1.0F || !IndominusConfig.carchaMotionVision()) return gain;
        double speed = Math.sqrt(Mth.square(e.getX() - e.xo) + Mth.square(e.getZ() - e.zo));
        return gain * (speed > 0.2D ? 1.3F : speed > 0.03D ? 1.1F : 0.55F);
    }

    // =========================================================================== Bloodrage and the killing frenzy

    public int getBloodrage() {
        return this.entityData.get(DATA_RAGE);
    }

    private void setBloodrage(int stacks) {
        int s = Mth.clamp(stacks, 0, MAX_RAGE);
        if (s != this.getBloodrage()) this.entityData.set(DATA_RAGE, s);
        this.applyRage();
    }

    public boolean isFrenzied() {
        return this.entityData.get(DATA_FRENZY);
    }

    /** The frenzy pose, eased in and out (client: the renderer's CarcharodontosaurusPoser; plain fields, server-safe). */
    private float frenzyAnim, frenzyAnimO;

    public float frenzyAmount(float partialTick) {
        return Mth.lerp(partialTick, this.frenzyAnimO, this.frenzyAnim);
    }

    /** The bite grows harder with every stack. */
    private void applyRage() {
        AttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg == null) return;
        int s = this.getBloodrage();
        if (s <= 0) {
            dmg.removeModifier(RAGE_ID);
        } else {
            dmg.addOrUpdateTransientModifier(new AttributeModifier(RAGE_ID, RAGE_DAMAGE * s, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    /** How many stacks a kill is worth: one, more for a big kill (a person counts as big game to it). */
    private static int rageFor(LivingEntity victim) {
        if (victim instanceof Player) return 3;
        float hp = victim.getMaxHealth();
        return hp >= 100.0F ? 5 : hp >= 40.0F ? 3 : 1;
    }

    /** Any kill it makes - with its jaws, its tail, its feet: the blood-lust grows, and the frenzy comes. */
    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        boolean result = super.killedEntity(level, victim);
        if (IndominusConfig.carchaBloodrage() && !this.isBaby() && victim != this) {
            int gain = rageFor(victim);
            this.setBloodrage(this.getBloodrage() + gain);
            this.ticksSinceKill = 0;
            this.startFrenzy();
            ModLog.info("{} KILLED {}: Bloodrage {} (+{}), killing frenzy", ModLog.who(this), ModLog.who(victim), this.getBloodrage(), gain);
            // a mate close by shares in the blood (ARK: a pair shares the Bloodrage of the same kill)
            for (Carcharodontosaurus mate : this.level().getEntitiesOfClass(Carcharodontosaurus.class, this.getBoundingBox().inflate(PAIR_RANGE),
                    m -> m != this && m.isAlive() && !m.isBaby() && this.isAlly(m))) {
                mate.setBloodrage(mate.getBloodrage() + Math.max(1, gain / 2));
                mate.ticksSinceKill = Math.min(mate.ticksSinceKill, 200);
            }
        }
        return result;
    }

    private void startFrenzy() {
        this.frenzyTicks = FRENZY_TICKS;
        this.entityData.set(DATA_FRENZY, true);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(FRENZY_ID, 0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        this.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.headCenter().x, this.headCenter().y + 0.5D, this.headCenter().z, 4, 0.6D, 0.3D, 0.6D, 0.0D);
        }
    }

    private void endFrenzy() {
        this.frenzyTicks = 0;
        this.entityData.set(DATA_FRENZY, false);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(FRENZY_ID);
    }

    /** The frenzy, the slow ebb of the blood-lust, the healing it speeds. */
    private void tickRage() {
        this.ticksSinceKill++;
        if (this.frenzyTicks > 0 && --this.frenzyTicks <= 0) this.endFrenzy();
        int s = this.getBloodrage();
        if (s <= 0) return;
        // it ebbs: a stack every 30 s, every 10 s once it has gone two minutes without a kill
        int period = this.ticksSinceKill > 2400 ? 200 : 600;
        if (this.ticksSinceKill % period == 0) this.setBloodrage(s - 1);
        // its wounds close faster, the more blood-lust it has
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(0.06F * s);
    }

    /** In the frenzy nothing staggers it or rocks it back. */
    @Override
    public void playAction(IndominusAction action) {
        if (this.isFrenzied() && (action == IndominusAction.STAGGER || action == IndominusAction.RECOIL || action == IndominusAction.FLINCH)) return;
        super.playAction(action);
    }

    /** ...and nothing slows it. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (this.isFrenzied() && effect.is(MobEffects.MOVEMENT_SLOWDOWN)) return false;
        return super.canBeAffected(effect);
    }

    @Override
    //#if MC >= 260200
    //$$ public void knockback(double strength, double x, double z, net.minecraft.world.damagesource.DamageSource source, float damage, boolean fromEffect) {
    //$$     if (this.isFrenzied()) return;
    //$$     super.knockback(strength, x, z, source, damage, fromEffect);
    //$$ }
    //#else
    public void knockback(double strength, double x, double z) {
        if (this.isFrenzied()) return;
        super.knockback(strength, x, z);
    }
    //#endif

    /** Fed on a kill: blood-lust makes a meal go further. */
    @Override
    public void onAteCarcass() {
        super.onAteCarcass();
        if (this.getBloodrage() > 0) this.heal(this.getMaxHealth() * 0.01F * this.getBloodrage());
    }

    // =========================================================================== the war cry

    /** Its mate and its young close by: those it can rally. */
    private java.util.List<Carcharodontosaurus> rallied() {
        return this.level().getEntitiesOfClass(Carcharodontosaurus.class, this.getBoundingBox().inflate(PAIR_RANGE),
                m -> m != this && m.isAlive() && (this.isAlly(m) || m.isBaby() && this.isSameSpecies(m) && this.getClan().equals(m.getClan())));
    }

    private boolean warCryReady() {
        return IndominusConfig.carchaWarCry() && !this.isBaby() && this.getBloodrage() >= WARCRY_MIN && !this.rallied().isEmpty();
    }

    /** The war cry: all its Bloodrage spent on rallying its own - faster and stronger for 5 s + 2.5 s a stack (max 55 s). */
    @Override
    protected void afterRoar() {
        if (this.level().isClientSide() || !this.warCryReady()) return;
        int stacks = this.getBloodrage();
        int ticks = Math.min(1100, 100 + 50 * stacks);
        java.util.List<Carcharodontosaurus> allies = this.rallied();
        for (Carcharodontosaurus m : allies) {
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, stacks >= 14 ? 1 : 0), this);
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks, 0), this);
        }
        this.setBloodrage(0);
        ModLog.info("{} WAR CRY: {} stacks spent, {} rallied for {} s", ModLog.who(this), stacks, allies.size(), ticks / 20);
    }

    // =========================================================================== attacks: the shredding bite, the tail sweep

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.isBaby() || this.isInWater() || this.isAttacking() || this.isActionLocked() || this.sweepCooldown > 0
                || !IndominusConfig.carchaTailSweep()) {
            return false;
        }
        // the tail sweep: its quarry at its flank or behind it - or a crowd round it
        int crowd = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0D * this.sizeScale() / MODEL_SCALE),
                e -> e != this && e.isAlive() && this.isHuntable(e)).size();
        if (this.canWhip(target) && (crowd >= 3 || !this.inArc(target, 9.0D, 50.0F, false) || this.random.nextInt(3) == 0)) {
            ModLog.info("{} TAIL SWEEP at {} ({} round it)", ModLog.who(this), ModLog.who(target), crowd);
            this.pendingSweep = true;
            this.startAttack(IndominusAction.TAIL_WHIP, target);
            this.sweepCooldown = 120 + this.random.nextInt(80);
            return true;
        }
        return false;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        super.resolveAttack(action, target);
        if (action == IndominusAction.TAIL_WHIP && this.pendingSweep) {
            this.pendingSweep = false;
            // the sweep throws whatever it caught off its feet
            double r = 10.0D * this.sizeScale() / MODEL_SCALE;
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 1.0D, r),
                    e -> e != this && e.isAlive() && e.hurtTime > 0 && this.inArc(e, r, 80.0F, true)
                            && !(e instanceof Carcharodontosaurus c && this.isAlly(c)))) {
                Vec3 away = e.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
                e.push(away.x * 0.9D, 0.45D, away.z * 0.9D);
                e.hurtMarked = true;
            }
        }
    }

    /** The shredding bite: the wound keeps bleeding, deeper with every bite, and won't close. */
    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && !this.level().isClientSide() && entity instanceof LivingEntity victim && victim.isAlive()
                && IndominusConfig.carchaLaceration() && !(victim instanceof Carcharodontosaurus)
                && !(victim instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            MobEffectInstance old = victim.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            victim.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 180 + 40 * level, level), this);
            victim.removeEffect(MobEffects.REGENERATION);                     // shredded: the wound won't close
            ModLog.debug("{} SHREDS {} (laceration level {})", ModLog.who(this), ModLog.who(victim), level + 1);
            // a giant: back off and let it bleed (twice at most per quarry; then it finishes it)
            boolean giant = !(victim instanceof Player) && (victim.getMaxHealth() >= this.getMaxHealth() * 0.8F
                    || victim.getBbWidth() * victim.getBbHeight() >= this.getBbWidth() * this.getBbHeight());
            if (giant && IndominusConfig.carchaWoundAndFollow() && level >= 1 && !this.isFrenzied()
                    && victim.getHealth() > victim.getMaxHealth() * 0.4F) {
                if (victim != this.lastWaited) {
                    this.lastWaited = victim;
                    this.waitsOnTarget = 0;
                }
                if (this.waitsOnTarget < 2) this.beginWait(victim);
            }
        }
        return hit;
    }

    // =========================================================================== wound, then follow the blood

    private void beginWait(LivingEntity t) {
        ModLog.info("{} backs off and lets {} BLEED", ModLog.who(this), ModLog.who(t));
        this.waitsOnTarget++;
        this.waitTarget = t;
        this.waitTicks = 100 + this.random.nextInt(60);
        this.ignoreTarget(t, this.waitTicks);
        this.setTarget(null);
        this.setCharging(false);
    }

    private void endWait(boolean resume) {
        LivingEntity t = this.waitTarget;
        this.waitTicks = 0;
        this.waitTarget = null;
        if (t != null) this.ignoreTarget(t, 0);
        if (resume && t != null && t.isAlive() && this.getTarget() == null && !this.isRetreating() && this.canAttack(t)) {
            ModLog.info("{} goes back in on {} - it has bled long enough", ModLog.who(this), ModLog.who(t));
            this.setTarget(t);
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
        }
    }

    private void tickWait() {
        if (this.waitTicks <= 0) return;
        LivingEntity t = this.waitTarget;
        if (t == null || !t.isAlive() || t.level() != this.level() || this.isRetreating() || this.distanceToSqr(t) > 64.0D * 64.0D) {
            this.endWait(false);
            return;
        }
        if (this.getTarget() != null && this.getTarget() != t) {             // something else came for it
            this.endWait(false);
            return;
        }
        if (--this.waitTicks <= 0 || t.getHealth() < t.getMaxHealth() * 0.4F) {
            this.endWait(true);
            return;
        }
        double d = this.distanceTo(t);
        if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            if (d < WAIT_MIN) {
                Vec3 to = this.fleePoint(t.position(), 10);
                if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_TROT);
            } else if (d > WAIT_MAX) {
                this.getNavigation().moveTo(t, SPEED_WALK);
            } else {
                this.getNavigation().stop();
            }
        }
        this.getLookControl().setLookAt(t, 20.0F, 20.0F);
    }

    public boolean isFollowingBlood() {
        return this.waitTicks > 0;
    }

    // =========================================================================== scent: the blood trail

    private double scentRange(LivingEntity e) {
        double range = e.hasEffect(ModEffects.LACERATION.delegate()) ? BLOOD_SCENT_RANGE : SCENT_RANGE;
        if (this.level().isRainingAt(e.blockPosition())) range *= 0.6D;           // rain washes the trail out
        return range * this.sizeScale() / CARCHA_MODEL_SCALE;
    }

    /** It follows a quarry it can't see by its scent - a bleeding one from far off - unless it took to the water. */
    @Override
    public boolean smells(LivingEntity target) {
        if (!IndominusConfig.carchaScentTracking() || target.isInWater() || this.isInWater()) return false;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return this.distanceTo(target) <= this.scentRange(target);
    }

    /** Idle and hungry: it picks up a blood trail and follows it. */
    private void tickScent() {
        if (--this.scentCooldown > 0) return;
        this.scentCooldown = 40;
        if (!IndominusConfig.carchaScentTracking() || this.isBaby() || this.getTarget() != null || this.waitTicks > 0 || this.isRetreating()
                || this.isSleeping() || !(this.wantsFood() || this.needsHealing() || this.getBloodrage() > 0) || this.shouldInvestigate()) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(BLOOD_SCENT_RANGE, 12.0D, BLOOD_SCENT_RANGE);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.hasEffect(ModEffects.LACERATION.delegate()) && this.isHuntable(e))) {
            double d = this.distanceTo(e);
            if (d > this.scentRange(e) || e.isInWater() || this.canSee(e, false)) continue;
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best != null) {
            ModLog.info("{} picks up the BLOOD TRAIL of {} ({} blocks)", ModLog.who(this), ModLog.who(best), ModLog.num(bestD, 0));
            this.onGlimpse(best.position());
        }
    }

    // =========================================================================== rivals and the pair

    /** The challenge: going into a fight with a Spinosaurus, a Giganotosaurus, a T. rex or a strange one of its kind. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        boolean rival = target instanceof Spinosaurus || target instanceof Giganotosaurus || target instanceof TyrannosaurusRex
                || target instanceof Carcharodontosaurus;
        if (rival && IndominusConfig.carchaRivalry() && this.roarOffCooldown <= 0 && this.distanceTo(target) > 8.0D && !this.isActionLocked()) {
            ModLog.info("{} ROARS a challenge at {}", ModLog.who(this), ModLog.who(target));
            this.playAction(IndominusAction.ROAR);
            this.roarOffWith = (IndominusRex) target;
            this.roarOffIn = 30 + this.random.nextInt(15);
            this.roarOffCooldown = 900;
        }
        // the pair: its mate close by joins the hunt (not a fight with one of their own kind)
        if (!this.answering && IndominusConfig.carchaPairHunting() && !(target instanceof Carcharodontosaurus)) {
            for (Carcharodontosaurus mate : this.level().getEntitiesOfClass(Carcharodontosaurus.class, this.getBoundingBox().inflate(PAIR_RANGE),
                    m -> m != this && m.isAlive() && !m.isBaby() && this.isAlly(m) && m.getTarget() == null && !m.isRetreating())) {
                if (!mate.canAttack(target)) continue;
                ModLog.info("{} joins its mate {} on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(target));
                mate.answering = true;
                mate.setTarget(target);
                mate.answering = false;
            }
        }
    }

    /** The pair share what they see of their quarry. */
    @Override
    public boolean packSees(LivingEntity target) {
        if (!IndominusConfig.carchaPairHunting()) return false;
        for (Carcharodontosaurus mate : this.level().getEntitiesOfClass(Carcharodontosaurus.class, this.getBoundingBox().inflate(PAIR_RANGE * 1.5D),
                m -> m != this && m.isAlive() && this.isAlly(m) && m.getTarget() == target)) {
            if (mate.canSee(target, true)) return true;
        }
        return false;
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

    /** Hungry, with nothing to fight: it goes for the kill another predator is feeding on (the carcass fight). */
    private void tickRivalry() {
        if (--this.rivalCooldown > 0) return;
        this.rivalCooldown = 100;
        if (this.isBaby() || this.getTarget() != null || this.waitTicks > 0 || this.isRetreating() || this.isSleeping() || !this.canHunt()
                || !IndominusConfig.carchaRivalry() || !(this.wantsFood() || this.needsHealing()) || this.getKillSpot() != null) {
            return;
        }
        for (IndominusRex other : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(RIVAL_RANGE, 16.0D, RIVAL_RANGE),
                o -> o != this && o.isAlive() && !(o instanceof Carcharodontosaurus c && this.isAlly(c)) && !o.isHerbivore() && o.getKillSpot() != null)) {
            ModLog.info("{} smells the kill of {} and comes to TAKE it", ModLog.who(this), ModLog.who(other));
            this.scavengeAt(other.getKillSpot());
            return;
        }
    }

    // =========================================================================== being hurt: dominance

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive() || this.isBaby()) return result;
        Entity src = source.getEntity();
        if (this.waitTicks > 0 && src == this.waitTarget) this.endWait(false);  // it fought back: fight it
        // a dominance fight with its own kind, or its bigger cousin: the loser backs down and walks away
        if ((src instanceof Carcharodontosaurus || src instanceof Giganotosaurus) && src != this
                && this.getHealth() < this.getMaxHealth() * SUBMIT_AT && !this.isFrenzied()) {
            IndominusRex winner = (IndominusRex) src;
            ModLog.info("{} BACKS DOWN to {} - the fight is over", ModLog.who(this), ModLog.who(winner));
            this.beginSubmit(winner, 300, true);
            this.ignoreTarget(winner, 2400);
            if (winner.getTarget() == this) winner.setTarget(null);
            winner.ignoreTarget(this, 2400);
            if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.frenzyAnimO = this.frenzyAnim;
        this.frenzyAnim = Mth.approach(this.frenzyAnim, this.isFrenzied() && this.isAlive() ? 1.0F : 0.0F, 0.08F);
        if (this.level().isClientSide() || !this.isAlive()) return;
        if (this.sweepCooldown > 0) this.sweepCooldown--;
        if (!this.isAttacking()) this.pendingSweep = false;
        this.tickRage();
        this.tickWait();
        this.tickRoarOff();
        this.tickRivalry();
        this.tickScent();
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Bloodrage", this.getBloodrage());
        tag.putInt("SinceKill", Math.min(this.ticksSinceKill, 100000));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ticksSinceKill = tag.contains("SinceKill") ? tag.getInt("SinceKill") : 100000;
        this.setBloodrage(tag.getInt("Bloodrage"));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.carchaAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.carchaAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.carchaNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.carchaMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.carchaAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.carchaArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Carcharodontosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Carcharodontosaurus;
    }

    /** The egg keeps a parent's colours (the hatchling wears them). */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Carcharodontosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CARCHARODONTOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Carcharodontosaurus baby = ModEntities.CARCHARODONTOSAURUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Carcharodontosaurus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());                          // family: never fights its parents
        }
        return baby;
    }

    public static boolean checkCarcharodontosaurusSpawnRules(EntityType<Carcharodontosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                            BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (its own recordings: tools/sound_tools/library_sounds.py)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.warCryReady() ? ModSounds.CARCHA_WARCRY.get() : ModSounds.CARCHA_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.CARCHA_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.CARCHA_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.CARCHA_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.CARCHA_CHIRP.get() : ModSounds.CARCHA_GROWL.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.CARCHA_GROWL.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return action == IndominusAction.ROAR ? 4.2F : super.volumeFor(action);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CARCHA_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 1.1F;
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.CARCHA_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.CARCHA_CHIRP.get();
        if (this.isFrenzied() || this.waitTicks > 0) return ModSounds.CARCHA_GROWL.get();
        return this.random.nextInt(3) == 0 ? ModSounds.CARCHA_GROWL.get() : ModSounds.CARCHA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.CARCHA_CHIRP.get() : ModSounds.CARCHA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CARCHA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.4F;
    }
}
