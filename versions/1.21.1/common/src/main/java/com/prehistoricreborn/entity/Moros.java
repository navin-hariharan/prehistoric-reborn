package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.MorosConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Moros intrepidus, the "harbinger of doom" (Zanno et al. 2019): a small early tyrannosauroid from the Mussentuchit
 * Member of the Cedar Mountain Formation, Utah (~96 million years ago) - ~3 m long and ~78 kg, known from a hind leg
 * whose long, slender shin and foot say it was built for speed (the fastest of the tyrants, for its size). Jurassic
 * World Dominion's stowaway (the one that hides in the cargo plane), and Jurassic World Evolution 2's. Built on the
 * T. rex - males and females, the coats' system, the tyrants teaming up (Moros run in packs), never tamed - and small:
 * prey for the big hunters, and a player is hunted only by the small hunters' rule. Its own:
 * <ul>
 *   <li><b>Sprint bursts</b>: chasing, it bursts into a flat-out sprint for a few seconds (far faster than a sprinting
 *       player), then has to catch its breath.</li>
 *   <li><b>The harrier</b>: it runs its quarry into the ground - the longer it (and its pack) keeps after something,
 *       the more winded it gets (slower; a player hungry too).</li>
 *   <li><b>Hit-and-run</b>: against anything its size or bigger it slashes and darts back out of reach, then comes in
 *       again.</li>
 *   <li><b>The stowaway</b>: calm and fed, it climbs into an empty boat or minecart and lies low there - riding along
 *       wherever it goes - and bursts out with a surprise bite at whatever it would hunt that comes close.</li>
 * </ul>
 * Coats: Dominion (the film), Evolution (the game), Feathered, Harbinger (males) and Mussentuchit (females); every
 * hatchling wears the spotted juvenile coat.
 */
public class Moros extends TyrannosaurusRex {

    /** Renderer scale: ~3.4 blocks long, the hips ~1 block up (the T. rex is 1.1). */
    public static final float MOROS_MODEL_SCALE = 0.31F;
    /** Coat names by variant id - the ids line up with TyrannosaurusVariant's (feathered 2, sex-specific 3 / 4). */
    public static final String[] VARIANT_NAMES = {"dominion", "evolution", "feathered", "harbinger", "mussentuchit"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    public static final ResourceLocation JUVENILE_TEXTURE = tex("juvenile");
    public static final ResourceLocation JUVENILE_GLOW = tex("juvenile_glow");
    private static final ResourceLocation SPRINT_BOOST = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "moros_sprint");
    private static final int SPRINT_TICKS = 50;
    private static final double PACK_RANGE = 24.0D;
    private static final int STOW_MAX_TICKS = 6000;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = tex(VARIANT_NAMES[i]);
            GLOW_TEXTURES[i] = tex(VARIANT_NAMES[i] + "_glow");
        }
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/moros/" + name + ".png");
    }

    public static ResourceLocation textureFor(int variant, boolean baby) {
        return baby ? JUVENILE_TEXTURE : TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant, boolean baby) {
        return baby ? JUVENILE_GLOW : GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- sprint bursts
    private int sprintTicks;
    private int sprintCooldown = 60;
    // ---- the harrier
    @Nullable
    private LivingEntity harried;
    private int harryTicks;
    // ---- hit-and-run
    private int dartTicks;
    @Nullable
    private LivingEntity dartTarget;
    // ---- the stowaway
    @Nullable
    private Entity stowVehicle;
    private int stowTicks;
    private int stowCheck = 200;
    private int stowCooldown;
    private boolean surpriseBite;

    public Moros(EntityType<? extends Moros> type, Level level) {
        super(type, level);
        this.xpReward = 14;
        // a light runner: the head out on the slim neck, the long thin tail (adult offsets in blocks, the Indominus' scale)
        this.placePart("head", 4.6F, 4.0F);
        this.placePart("neck", 3.2F, 3.9F);
        this.placePart("tail_base", -2.2F, 3.1F);
        this.placePart("tail_mid", -4.3F, 2.9F);
        this.placePart("tail_tip", -6.6F, 2.6F);
    }

    public static AttributeSupplier.Builder createMorosAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.62D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Moros";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)] + (this.isFemale() ? " F" : " M");
        if (this.isStowaway()) return name + " (stowaway)";
        if (this.sprintTicks > 0) return name + " (sprinting)";
        if (this.harried != null) return name + " (harrying)";
        return name;
    }

    @Override
    public float modelScale() {
        return MOROS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The feathered coat (id 2) wears the filament coat. */
    public boolean hasFeathers() {
        return this.getVariantId() == 2;
    }

    /** Small: prey for the big predators (a T. rex takes it when hungry), not their rival - it runs from them. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return MorosConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return MorosConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return MorosConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return MorosConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return MorosConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return MorosConfig.armor();
    }

    // =========================================================================== the pack, and players

    /** A player only by the small hunters' rule (a pack of them, or a hurt or sleeping player) - unless provoked. */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (entity instanceof Player p && !this.provokedBy(p)) return IndominusRex.smallHunterMayAttack(p, this.packNear());
        return true;
    }

    /** How many grown Moros are within {@link #PACK_RANGE}, itself included (they all team up, like the T. rex). */
    public int packNear() {
        return 1 + this.level().getEntitiesOfClass(Moros.class, this.getBoundingBox().inflate(PACK_RANGE),
                m -> m != this && m.isAlive() && !m.isBaby()).size();
    }

    // =========================================================================== sprint bursts

    public boolean isSprinting() {
        return this.sprintTicks > 0;
    }

    private void tickSprint() {
        if (this.sprintCooldown > 0) this.sprintCooldown--;
        LivingEntity t = this.getTarget();
        if (this.sprintTicks > 0) {
            if (t == null || !t.isAlive() || this.isExhausted() || this.isInWater() || this.isPassenger() || --this.sprintTicks <= 0) {
                this.endSprint();
                return;
            }
            this.setCharging(true);
            this.useStamina(1.2F);
            if (this.sprintTicks % 12 == 0) this.playSound(ModSounds.MOROS_PANT.get(), 0.7F, this.getVoicePitch());
            return;
        }
        if (!MorosConfig.sprintBursts() || t == null || this.sprintCooldown > 0 || this.isBaby() || this.isExhausted()
                || this.isInWater() || this.isPassenger() || this.isRetreating() || !this.onGround()) {
            return;
        }
        double d = this.distanceTo(t);
        if (d < 5.0D || d > 28.0D || !this.isTargetVisible()) return;
        this.sprintTicks = SPRINT_TICKS;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && !speed.hasModifier(SPRINT_BOOST)) {
            speed.addTransientModifier(new AttributeModifier(SPRINT_BOOST, 0.45D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        ModLog.info("{} SPRINTS after {} ({} blocks)", ModLog.who(this), ModLog.who(t), Math.round(d));
        if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
    }

    private void endSprint() {
        this.sprintTicks = 0;
        this.sprintCooldown = 90 + this.random.nextInt(50);
        this.setCharging(false);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPRINT_BOOST);
    }

    // =========================================================================== the harrier

    /** Keeping after its quarry wears it down: winded (slower), and a player gets hungry too. Packmates add to it. */
    private void tickHarry() {
        if (this.dartTicks > 0) return;                              // (darting back: still on its heels)
        LivingEntity t = this.getTarget();
        if (!MorosConfig.harrier() || t == null || !t.isAlive() || this.isBaby()) {
            this.harried = null;
            this.harryTicks = 0;
            return;
        }
        if (t != this.harried) {
            this.harried = t;
            this.harryTicks = 0;
        }
        if (this.distanceToSqr(t) > 14.0D * 14.0D) return;          // it has to be on its heels
        this.harryTicks++;
        if (this.harryTicks % 40 != 0 || this.harryTicks < 160) return;
        // the pack keeping after the same quarry: each one of them wears it down further
        int chasers = 1 + this.level().getEntitiesOfClass(Moros.class, t.getBoundingBox().inflate(16.0D),
                m -> m != this && m.getTarget() == t && m.isAlive()).size();
        int level = Mth.clamp((this.harryTicks - 160) / 200 + (chasers - 1), 0, 2);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, level, false, true), this);
        if (t instanceof Player p) {
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, level, false, true), this);
            p.causeFoodExhaustion(0.6F * (level + 1));
        }
        if (this.harryTicks % 160 == 0) {
            ModLog.info("{} HARRIES {} (winded {}; {} chasing)", ModLog.who(this), ModLog.who(t), level + 1, chasers);
            this.playSound(ModSounds.MOROS_CALL.get(), 1.2F, this.getVoicePitch());
        }
    }

    // =========================================================================== hit-and-run

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        float before = target == null ? 0.0F : target.getHealth();
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null) return;
        boolean landed = target.getHealth() < before || !target.isAlive();
        if (landed && this.surpriseBite && target.isAlive()) {
            // the stowaway's surprise: it caught you unawares - a deeper bite
            this.hurtOne(target, 0.5F, 0.3F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.1D);
            }
            ModLog.info("{} SURPRISE BITE on {}", ModLog.who(this), ModLog.who(target));
        }
        this.surpriseBite = false;
        if (landed && target.isAlive() && MorosConfig.hitAndRun() && !this.isBaby() && this.bigFoe(target) && this.dartTicks <= 0) {
            this.dartTicks = 16 + this.random.nextInt(10);
            this.dartTarget = target;
            this.ignoreTarget(target, this.dartTicks);
            this.setTarget(null);
            ModLog.info("{} darts back out of {}'s reach", ModLog.who(this), ModLog.who(target));
        }
    }

    /** Its own size or bigger (a player, a cow, a big dinosaur): not to be wrestled with - slash and run. */
    private boolean bigFoe(LivingEntity t) {
        return t instanceof Player || t.getBbWidth() * t.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.7F;
    }

    private void tickDart() {
        if (this.dartTicks <= 0) return;
        LivingEntity t = this.dartTarget;
        if (t == null || !t.isAlive() || this.isPassenger() || this.getTarget() != null && this.getTarget() != t) {
            this.endDart(false);
            return;
        }
        if (--this.dartTicks <= 0) {
            this.endDart(true);
            return;
        }
        Vec3 away = this.position().subtract(t.position()).multiply(1.0D, 0.0D, 1.0D);
        if (away.lengthSqr() < 1.0E-3D) away = Vec3.directionFromRotation(0.0F, this.getYRot() + 180.0F);
        away = away.normalize();
        if (this.distanceToSqr(t) < 7.0D * 7.0D) {
            Vec3 to = this.position().add(away.scale(4.0D));
            this.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_CHARGE);
            if (this.onGround() && this.dartTicks % 8 == 0) this.setDeltaMovement(this.getDeltaMovement().add(away.x * 0.22D, 0.1D, away.z * 0.22D));
        } else {
            this.getNavigation().stop();
        }
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
    }

    /** Back in: the dart is over (or something else came up). */
    private void endDart(boolean resume) {
        LivingEntity t = this.dartTarget;
        this.dartTicks = 0;
        this.dartTarget = null;
        if (t == null) return;
        this.ignoreTarget(t, 0);
        if (resume && t.isAlive() && this.getTarget() == null && !this.isRetreating() && this.canAttack(t)) this.setTarget(t);
    }

    /** Keeps out of the bite while darting back (the hunt goal would close in straight away). */
    public boolean isDarting() {
        return this.dartTicks > 0;
    }

    // =========================================================================== the stowaway

    public boolean isStowaway() {
        Entity v = this.getVehicle();
        return v instanceof Boat || v instanceof AbstractMinecart;
    }

    private static boolean rideable(Entity v) {
        //#if MC >= 12102
        //$$ return (v instanceof Boat || v instanceof AbstractMinecart m && m.isRideable())
        //#else
        return (v instanceof Boat || v instanceof AbstractMinecart m && m.getMinecartType() == AbstractMinecart.Type.RIDEABLE)
        //#endif
                && v.isAlive() && v.getPassengers().isEmpty();
    }

    private void tickStowaway() {
        if (this.stowCooldown > 0) this.stowCooldown--;
        if (this.isStowaway()) {
            Entity v = this.getVehicle();
            this.stowTicks++;
            this.getNavigation().stop();
            // lying low: something it would hunt comes close - or climbs in with it - and it bursts out
            LivingEntity prey = this.getTarget();
            if (prey == null) prey = this.stowPrey();
            if (prey != null) {
                this.burstOut(prey);
                return;
            }
            boolean hungry = this.wantsFood() && this.tickCount % 200 == 0 && this.random.nextInt(4) == 0;
            if (this.stowTicks > STOW_MAX_TICKS || hungry || this.isInWater() && !(v instanceof Boat)) this.hopOut();
            return;
        }
        if (this.stowVehicle != null) {
            Entity v = this.stowVehicle;
            if (!rideable(v) || this.getTarget() != null || ++this.stowTicks > 200) {
                this.stowVehicle = null;
                return;
            }
            if (this.distanceToSqr(v) < 2.6D * 2.6D) {
                if (this.startRiding(v)) {
                    this.stowTicks = 0;
                    this.stowVehicle = null;
                    ModLog.info("{} STOWS AWAY in {}", ModLog.who(this), v.getType().getDescriptionId());
                    this.playSound(ModSounds.MOROS_CALL.get(), 0.6F, this.getVoicePitch() * 1.1F);
                } else {
                    this.stowVehicle = null;
                }
            } else if (this.stowTicks % 20 == 1) {
                this.getNavigation().moveTo(v, IndominusRex.SPEED_WALK);
            }
            return;
        }
        if (--this.stowCheck > 0) return;
        this.stowCheck = 200 + this.random.nextInt(200);
        if (!MorosConfig.stowaway() || this.stowCooldown > 0 || this.isBaby() || this.getTarget() != null || this.isSleeping()
                || this.isRetreating() || this.wantsFood() || this.isInWater() || this.random.nextInt(3) != 0) {
            return;
        }
        List<Entity> vs = this.level().getEntities(this, this.getBoundingBox().inflate(10.0D, 4.0D, 10.0D), Moros::rideable);
        if (vs.isEmpty()) return;
        this.stowVehicle = vs.get(this.random.nextInt(vs.size()));
        this.stowTicks = 0;
        ModLog.info("{} eyes up {} to hide in", ModLog.who(this), this.stowVehicle.getType().getDescriptionId());
    }

    /** Something it would hunt, close by (or sharing its ride): the chance it lay low for. */
    @Nullable
    private LivingEntity stowPrey() {
        if (this.tickCount % 5 != 0) return null;
        Entity v = this.getVehicle();
        if (v != null) {
            for (Entity e : v.getPassengers()) {
                if (e != this && e instanceof LivingEntity l && this.isHuntable(l)) return l;
            }
        }
        LivingEntity best = null;
        double bestD = 5.0D * 5.0D;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0D, 2.0D, 5.0D),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e))) {
            double d = this.distanceToSqr(e);
            if (d < bestD && this.isHuntable(e) && this.hasLineOfSight(e)) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    private void burstOut(LivingEntity prey) {
        this.stopRiding();
        this.stowCooldown = 1200;
        this.surpriseBite = true;
        Vec3 d = prey.position().subtract(this.position());
        Vec3 h = new Vec3(d.x, 0.0D, d.z);
        if (h.lengthSqr() > 1.0E-3D) {
            h = h.normalize();
            this.setDeltaMovement(h.x * 0.6D, 0.45D, h.z * 0.6D);
            this.setYRot((float) (Mth.atan2(h.z, h.x) * Mth.RAD_TO_DEG) - 90.0F);
            this.yBodyRot = this.getYRot();
        }
        ModLog.info("{} BURSTS OUT of hiding at {}", ModLog.who(this), ModLog.who(prey));
        this.setTarget(prey);
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
    }

    private void hopOut() {
        ModLog.info("{} hops out of its hiding place", ModLog.who(this));
        this.stopRiding();
        this.stowCooldown = 2400;
        this.stowTicks = 0;
    }

    /** Lying low in its hiding place: silent. */
    /** Its everyday idle sound is mostly its panting (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.MOROS_PANT.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isStowaway()) return null;
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.MOROS_CHIRP.get() : ModSounds.MOROS_AMBIENT.get();
    }

    /** Hurt in its hiding place: it bolts out. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isStowaway()) {
            if (source.getEntity() instanceof LivingEntity l && l != this && l.isAlive()) this.burstOut(l);
            else this.hopOut();
        }
        return r;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickStowaway();
        this.tickSprint();
        this.tickHarry();
        this.tickDart();
    }

    @Override
    public void die(DamageSource source) {
        if (this.sprintTicks > 0) this.endSprint();
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StowCooldown", this.stowCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.stowCooldown = tag.getInt("StowCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.sprintTicks > 0) data.putBoolean("MorosSprint", true);
        if (this.harried != null && this.harryTicks >= 160) data.putBoolean("MorosHarry", true);
        if (this.dartTicks > 0) data.putBoolean("MorosDart", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.moros.colours",
                Component.translatable("variant.prehistoricreborn.moros." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isStowaway()) lines.add(Component.translatable("jade.prehistoricreborn.moros.stowaway").withStyle(ChatFormatting.DARK_AQUA));
        if (data.getBoolean("MorosSprint")) lines.add(Component.translatable("jade.prehistoricreborn.moros.sprinting").withStyle(ChatFormatting.YELLOW));
        else if (data.getBoolean("MorosDart")) lines.add(Component.translatable("jade.prehistoricreborn.moros.darting").withStyle(ChatFormatting.YELLOW));
        if (data.getBoolean("MorosHarry")) lines.add(Component.translatable("jade.prehistoricreborn.moros.harrying").withStyle(ChatFormatting.RED));
    }

    // =========================================================================== breeding (its own kind)

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Moros baby = ModEntities.MOROS.get().create(level);
        if (baby != null) {
            baby.setFemale(level.getRandom().nextBoolean());
            baby.setTrexVariant(TyrannosaurusVariant.byId(this.coatFrom(otherParent, level.getRandom())));
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    private int coatFrom(@Nullable Entity other, RandomSource random) {
        if (random.nextInt(10) == 0) return TyrannosaurusVariant.random(random, random.nextBoolean()).getId();
        if (other instanceof Moros m && random.nextBoolean()) return m.getVariantId();
        return this.getVariantId();
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.MOROS_EGG.get().defaultBlockState()
                .setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, this.coatFrom(mate, random));
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMorosSpawnRules(EntityType<Moros> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                               BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the T. rex's and the Guanlong's, small and quick)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.MOROS_CHIRP.get() : ModSounds.MOROS_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, TEAR -> ModSounds.MOROS_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.MOROS_STEP.get();
            case HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.MOROS_CHIRP.get() : ModSounds.MOROS_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.MOROS_CHIRP.get() : ModSounds.MOROS_CALL.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MOROS_CALL.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MOROS_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F || this.sprintTicks > 0 ? ModSounds.MOROS_STEP_RUN.get() : ModSounds.MOROS_STEP.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MOROS_CHIRP.get() : ModSounds.MOROS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MOROS_DEATH.get();
    }
}
