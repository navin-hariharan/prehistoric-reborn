package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.sound.HearingRules;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * Achillobator giganticus ("Achilles' hero", after the big Achilles tendon scar on its foot): the giant dromaeosaurid of
 * the Late Cretaceous Bayan Shireh Formation of Mongolia (~96-89 million years ago; Perle, Norell &amp; Clark, 1999) -
 * ~5-6 m long and 250-350 kg, more than twice the length of a Velociraptor. Its skeleton is unusually robust for a
 * dromaeosaur (a deep maxilla, a femur longer than the tibia): a power hunter of big prey, not built for long chases.
 * In Path of Titans (2024) it is the largest raptor, with a pounce, a talon kick and abilities to lead the smaller raptors;
 * it appears in Jurassic World Play and the Jurassic World: Rebirth toy line. Built on the shared senses and AI, with:
 * <ul>
 *   <li><b>The look</b>: the raptor frame built robust - a big, deep skull with heavy jaws, a thick feathered neck, a barrel
 *       chest, massive thighs, a fan of flight feathers on the arms and the tail, a coat of contour feathers.</li>
 *   <li><b>Four colour schemes</b>: Rebirth (the Jurassic World: Rebirth figure: rust orange, a black mantle, tangerine
 *       tail plumes, green eyes), Gobi, Eagle and Goshawk. A hatchling takes a parent's.</li>
 *   <li><b>A wild carnivore</b>: it attacks players on sight, hunts animals and smaller dinosaurs when hungry and fights
 *       back; Velociraptors it leaves alone unless one goes for it.</li>
 *   <li><b>The pack</b>: Achillobators never fight in earnest; the one that finds prey barks and the others within 48
 *       blocks bark back and join (the pack's flank: PackTactics). <b>A raptor leader</b> (Path of Titans): its bark brings
 *       the Velociraptors close by into its hunt too.</li>
 *   <li><b>The heavy pounce</b>: from 4 to 10 blocks it leaps, sickle claws first, and its weight knocks down and pins prey
 *       up to twice its size (they stagger, slowed); the sickle claws leave a bleeding wound (Laceration).</li>
 *   <li><b>The talon kick</b>: close in, a hop and a kick with both sickle claws (a bleeding wound too).</li>
 *   <li><b>The display</b>: before it goes for a player or a bigger animal it spreads its feathered arms and tail, bristles
 *       and hisses; one ready to breed does the same with its mate call, and others ready to breed come to it.</li>
 *   <li><b>Dominance fights</b>: now and then two adults hold a ritual fight - hissing, claw swipes, shoves, no real
 *       wounds; the loser submits and the winner <b>leads the pack</b> (the others keep near it).</li>
 *   <li>An ambusher rather than a runner (built for power, not sustained speed); active by day, sleeps at night. Male and
 *       female.</li>
 * </ul>
 */
public class Achillobator extends IndominusRex {

    /** Renderer scale: hips ~1.45 blocks up, ~5.4 blocks from snout to tail tip. */
    public static final float ACHILLO_MODEL_SCALE = 0.50F;
    /** The colour schemes, by variant id (textures/entity/achillobator/&lt;name&gt;.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"rebirth", "gobi", "eagle", "goshawk"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/achillobator/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Showing off (synced: the model spreads its arm and tail feathers, bristles). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Achillobator.class, EntityDataSerializers.BOOLEAN);
    /** Won its last dominance fight: leads the pack (synced: Jade). */
    private static final EntityDataAccessor<Boolean> DATA_LEADER = SynchedEntityData.defineId(Achillobator.class, EntityDataSerializers.BOOLEAN);
    /** In a dominance fight right now (synced: Jade). */
    private static final EntityDataAccessor<Boolean> DATA_FIGHTING = SynchedEntityData.defineId(Achillobator.class, EntityDataSerializers.BOOLEAN);

    /** How far the bark carries: every other Achillobator (and Velociraptor) in this range comes to join the hunt. */
    public static final double PACK_RANGE = 48.0D;
    /** Prey up to this many times its own hitbox (width x height) is knocked down by the pounce. */
    public static final float KNOCKDOWN_RATIO = 2.0F;
    /** Length of a dominance fight (ticks). */
    public static final int FIGHT_TICKS = 140;

    private int callCooldown;
    private int answerIn;
    private boolean answering;
    /** Playing the ROAR action as the pack's bark (soundFor picks the bark). */
    private boolean calling;
    /** The current POUNCE action is the talon kick (not the leap). */
    private boolean kicking;
    @Nullable
    private LivingEntity lastCalledFor;
    private int pounceCooldown = 60;
    private int kickCooldown = 40;
    // ---- the display (threat / courtship)
    private int displayTicks;
    private int displayCooldown = 100;
    private int mateCallCooldown = 400;
    // ---- the pack and its dominance fights
    @Nullable
    private Achillobator rival;
    private int fightTicks;
    private int fightCooldown;
    private int followCooldown = 200;

    public Achillobator(EntityType<? extends Achillobator> type, Level level) {
        super(type, level);
        this.xpReward = 45;
        // the big head at the end of the thick neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.4F, 3.6F);
        this.placePart("neck", 2.6F, 3.2F);
        this.placePart("tail_base", -2.1F, 2.5F);
        this.placePart("tail_mid", -3.9F, 2.3F);
        this.placePart("tail_tip", -5.9F, 2.1F);
        this.fightCooldown = 1200 + this.random.nextInt(2400);
    }

    public static AttributeSupplier.Builder createAchillobatorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)                  // a power hunter: a little slower than the Velociraptor
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 7.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
        builder.define(DATA_LEADER, false);
        builder.define(DATA_FIGHTING, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Achillobator";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) name += " (display)";
        if (this.isFighting()) name += " (dominance fight)";
        if (this.isLeader()) name += " (pack leader)";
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
        return ACHILLO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** A raptor: prey for the big theropods (it is a fraction of their size), not their rival. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts for food and fights back (players it attacks on sight: attackPlayers). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** The feathered arms spread in its display (the shared rig's arm fan). */
    @Override
    public boolean fansArms() {
        return true;
    }

    // =========================================================================== temperament: the pack, the raptors

    /** Every Achillobator is pack: they never fight in earnest (their dominance fights are ritual). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Achillobator && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Achillobator) return false;
        return super.isRival(other);
    }

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** It leads Velociraptors (Path of Titans) - it hunts one only if it went for it first. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof Velociraptor raptor && !this.provokedBy(raptor)) return false;
        return super.isHuntable(e);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        if (this.rival != null) this.endFight(null);
        if (target instanceof Achillobator) return;
        if (!this.answering && this.wantsDisplayAt(target)) this.displayAt(target, 32);
        if (this.answering) return;
        if (IndominusConfig.achilloPackCalls() && target != this.lastCalledFor && this.callCooldown <= 0) {
            this.callPack(target, false);
        }
    }

    /** Barks for the pack: every other Achillobator (and, as their leader, every Velociraptor) close by joins in. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Achillobator) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Achillobator mate : this.level().getEntitiesOfClass(Achillobator.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && !r.isBaby())) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            mate.lastCalledFor = enemy;
            mate.callCooldown = 200;
            mate.answerIn = 6 + mate.random.nextInt(14);
            joined++;
            ModLog.info("{} answers the bark of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        int raptors = IndominusConfig.achilloLeadsRaptors() ? this.rallyRaptors(enemy) : 0;
        if (joined > 0 || raptors > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            this.bark();
            ModLog.info("{} BARKS for the pack against {} ({} answer, {} Velociraptors follow its lead)", ModLog.who(this),
                    ModLog.who(enemy), joined, raptors);
        }
    }

    /** The raptor leader: idle adult Velociraptors close by take up its quarry (by their own rules: isHuntable). */
    private int rallyRaptors(LivingEntity enemy) {
        if (enemy instanceof Velociraptor) return 0;
        int n = 0;
        for (Velociraptor v : this.level().getEntitiesOfClass(Velociraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r.isAlive() && !r.isBaby() && r.getTarget() == null)) {
            if (v.isRetreating() || !v.canAttack(enemy) || !v.canReach(enemy) || !v.isHuntable(enemy)) continue;
            if (v.isSleeping()) v.wakeUp();
            v.setTarget(enemy);
            n++;
            ModLog.info("{} follows the lead of {} - joins the hunt on {}", ModLog.who(v), ModLog.who(this), ModLog.who(enemy));
        }
        return n;
    }

    private void bark() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.ACHILLO_CALL.get(), 2.6F, this.getVoicePitch());
        }
    }

    /** The pack shares what it sees. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Achillobator mate : this.level().getEntitiesOfClass(Achillobator.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && r.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== attacks: the heavy pounce, the talon kick

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !this.onGround() || this.rival != null) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        double dy = target.getY() - this.getY();
        // the talon kick: close in, a hop and both sickle claws
        if (this.kickCooldown <= 0 && h > 1.2D && h < 3.8D && Math.abs(dy) < 1.5D && this.isFacing(target.getX(), target.getZ(), 40.0F)
                && this.random.nextInt(3) == 0) {
            this.kickAt(target);
            return true;
        }
        // the heavy pounce across open ground
        if (this.pounceCooldown <= 0 && h > 4.0D && h < 10.0D && dy < 1.5D && dy > -3.5D && this.clearSight(target)
                && this.random.nextInt(3) == 0) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, both sickle claws thrown forward; its weight lands on it on tick 10. */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.75D, 5.0D, 13.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.75D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.kicking = false;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 80 + this.random.nextInt(60);
    }

    /** The talon kick: a short hop in, both feet up, the sickle claws raking down (hit on tick 10). */
    public void kickAt(LivingEntity target) {
        ModLog.info("{} TALON KICK at {}", ModLog.who(this), ModLog.who(target));
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        Vec3 to = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.lengthSqr() > 1.0E-4D) to = to.normalize().scale(0.22D);
        this.setDeltaMovement(this.getDeltaMovement().add(to.x, 0.28D, to.z));
        this.hasImpulse = true;
        this.kicking = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.kickCooldown = 50 + this.random.nextInt(40);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (action == IndominusAction.POUNCE) {
            boolean kick = this.kicking;
            this.kicking = false;
            double reach = (kick ? 3.0D : 3.4D) * s + (target == null ? 0.0D : target.getBbWidth()) + 1.0D;
            if (target != null && target.isAlive() && this.distanceTo(target) < reach) {
                this.hurtOne(target, kick ? 1.15F : 1.5F, kick ? 0.8F : 0.4F);
                if (target.isAlive()) {
                    this.sickleWound(target);
                    if (!kick) this.knockDown(target);
                }
            } else {
                ModLog.debug("{} {} missed {}", ModLog.who(this), kick ? "kick" : "pounce", ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Its weight lands on prey up to twice its size: knocked down (a stagger) and pinned (slowed). */
    private void knockDown(LivingEntity target) {
        if (!IndominusConfig.achilloHeavyPounce()) return;
        float ratio = target.getBbWidth() * target.getBbHeight() / Math.max(0.01F, this.getBbWidth() * this.getBbHeight());
        if (ratio > KNOCKDOWN_RATIO) {
            ModLog.debug("{} pounce: {} too big to knock down", ModLog.who(this), ModLog.who(target));
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, target instanceof Player ? 40 : 60, 3), this);
        if (target instanceof IndominusRex rex && !rex.isActionLocked()) rex.playAction(IndominusAction.STAGGER);
        if (target instanceof Mob mob) mob.getNavigation().stop();
        ModLog.info("{} KNOCKS DOWN and pins {} ({}x its size)", ModLog.who(this), ModLog.who(target), ModLog.num(ratio, 1));
    }

    /** The sickle claws' wound: a bleeding cut (Laceration) that deepens with each strike; milk cures it. */
    private void sickleWound(LivingEntity target) {
        if (!IndominusConfig.achilloSickleClaws() || target instanceof IndominusRex big && big.getBbWidth() > this.getBbWidth() * 2.0F) return;
        MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
    }

    // =========================================================================== the display (threat, courtship)

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The feathered arms and tail spread, the coat bristled: its display, and the shared threat display. */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    private boolean wantsDisplayAt(LivingEntity target) {
        if (this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()) return false;
        double d = this.distanceTo(target);
        if (d < 6.0D || d > 24.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight();
    }

    /** Spreads its feathered arms and tail toward {@code toward}, bristling and hissing. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 500 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            this.turnBodyToward(toward.getX(), toward.getZ(), 40.0F);
            ModLog.info("{} spreads its feathers at {}", ModLog.who(this), ModLog.who(toward));
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.mateCallCooldown > 0) this.mateCallCooldown--;
        if (this.displayTicks > 0 && (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater())) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
        if (!IndominusConfig.achilloMateDisplay() || this.isBaby() || this.mateCallCooldown > 0 || this.getTarget() != null
                || this.isSleeping() || this.rival != null) {
            return;
        }
        // courtship: ready to breed, it spreads its feathers and gives its mate call; others ready to breed come
        boolean dawn = this.level().getDayTime() % 24000L < 1500L && this.random.nextInt(600) == 0;
        if (this.isInLove() || dawn) {
            this.mateCallCooldown = this.isInLove() ? 160 + this.random.nextInt(80) : 2400;
            if (!this.isActionLocked()) this.displayAt(null, 50);
            this.playSound(ModSounds.ACHILLO_MATE_CALL.get(), 3.2F, this.getVoicePitch());
            ModLog.info("{} gives its MATE CALL{}", ModLog.who(this), this.isInLove() ? " (ready to breed)" : " (at dawn)");
            if (!this.isInLove()) return;
            for (Achillobator other : this.level().getEntitiesOfClass(Achillobator.class, this.getBoundingBox().inflate(48.0D),
                    r -> r != this && r.isAlive() && r.isInLove() && r.getTarget() == null && this.oppositeSex(r))) {
                if (other.distanceTo(this) > 4.0D) other.rushTo(this.position(), 0.5F, "answers the mate call of " + ModLog.who(this), false);
            }
        }
    }

    // =========================================================================== the pack: leader, dominance fights

    public boolean isLeader() {
        return this.entityData.get(DATA_LEADER);
    }

    public boolean isFighting() {
        return this.entityData.get(DATA_FIGHTING);
    }

    private boolean freeForFight() {
        return this.isAlive() && !this.isBaby() && this.getTarget() == null && this.rival == null && this.fightCooldown <= 0
                && !this.isSleeping() && !this.isRetreating() && !this.isInWater() && !this.isInLove()
                && this.getHealth() > this.getMaxHealth() * 0.7F && this.getBehaviourState() != IndominusState.SUBMIT;
    }

    private void tickPack() {
        if (this.fightCooldown > 0) this.fightCooldown--;
        if (this.followCooldown > 0) this.followCooldown--;
        if (this.isBaby()) return;
        if (this.rival != null) {
            this.tickFight();
            return;
        }
        // a challenge: two free adults close together
        if (IndominusConfig.achilloDominanceFights() && (this.tickCount + this.getId()) % 40 == 0 && this.freeForFight()) {
            Achillobator other = this.level().getEntitiesOfClass(Achillobator.class, this.getBoundingBox().inflate(14.0D),
                            r -> r != this && r.freeForFight()).stream()
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (other != null && this.random.nextInt(4) == 0) this.startFight(other);
        }
        // the pack keeps near its leader
        if (this.followCooldown <= 0 && !this.isLeader() && this.getTarget() == null && !this.isSleeping() && !this.isActionLocked()) {
            this.followCooldown = 200 + this.random.nextInt(200);
            Achillobator leader = this.level().getEntitiesOfClass(Achillobator.class, this.getBoundingBox().inflate(48.0D),
                    r -> r != this && r.isAlive() && r.isLeader()).stream().findFirst().orElse(null);
            if (leader != null && leader.distanceTo(this) > 16.0D) {
                Vec3 near = leader.position().add((this.random.nextDouble() - 0.5D) * 8.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 8.0D);
                this.rushTo(near, 0.35F, "keeps near its pack leader " + ModLog.who(leader), false);
            }
        }
    }

    private void startFight(Achillobator other) {
        this.rival = other;
        other.rival = this;
        this.fightTicks = FIGHT_TICKS;
        other.fightTicks = FIGHT_TICKS;
        this.entityData.set(DATA_FIGHTING, true);
        other.entityData.set(DATA_FIGHTING, true);
        this.playSound(ModSounds.ACHILLO_FIGHT.get(), 2.4F, this.getVoicePitch());
        ModLog.info("{} CHALLENGES {} - a dominance fight", ModLog.who(this), ModLog.who(other));
    }

    /** One fight: the one with the lower id runs it (both sides), so it is ticked once. */
    private void tickFight() {
        Achillobator other = this.rival;
        if (other == null) return;
        if (!other.isAlive() || other.rival != this || !this.isAlive() || this.getTarget() != null || other.getTarget() != null
                || this.distanceTo(other) > 20.0D) {
            this.endFight(null);
            return;
        }
        if (this.getId() > other.getId()) return;
        int t = --this.fightTicks;
        other.fightTicks = t;
        for (Achillobator a : new Achillobator[]{this, other}) {
            Achillobator b = a == this ? other : this;
            a.getLookControl().setLookAt(b, 30.0F, 30.0F);
            a.turnBodyToward(b.getX(), b.getZ(), 10.0F);
            if (a.distanceTo(b) > 3.5D) a.getNavigation().moveTo(b, 1.0D);
            else a.getNavigation().stop();
        }
        if (t % 50 == 25) this.playSound(ModSounds.ACHILLO_FIGHT.get(), 2.2F, this.getVoicePitch());
        // the exchanges: hiss, claw swipes, chest shoves - a push, no wounds
        if (t % 18 == 0 && t > 0) {
            Achillobator a = this.random.nextBoolean() ? this : other;
            Achillobator b = a == this ? other : this;
            if (!a.isActionLocked()) {
                IndominusAction move = switch (this.random.nextInt(4)) {
                    case 0 -> IndominusAction.HISS;
                    case 1 -> IndominusAction.HEADBUTT;
                    default -> IndominusAction.CLAW_SWIPE;
                };
                a.playAction(move);
                if (move != IndominusAction.HISS && a.distanceTo(b) < 4.5D) {
                    double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ();
                    double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
                    b.knockback(0.45D, -dx / len, -dz / len);
                    b.playAction(IndominusAction.FLINCH);
                }
            }
        }
        if (t <= 0) {
            // the winner: the bigger and stronger (genes: size, health), with luck in it
            double sa = this.sizeScale() * this.getHealth() * (0.75D + this.random.nextDouble() * 0.5D);
            double sb = other.sizeScale() * other.getHealth() * (0.75D + this.random.nextDouble() * 0.5D);
            this.endFight(sa >= sb ? this : other);
        }
    }

    private void endFight(@Nullable Achillobator winner) {
        Achillobator other = this.rival;
        this.rival = null;
        this.entityData.set(DATA_FIGHTING, false);
        this.fightCooldown = 3000 + this.random.nextInt(3000);
        if (other != null && other.rival == this) {
            other.rival = null;
            other.entityData.set(DATA_FIGHTING, false);
            other.fightCooldown = 3000 + other.random.nextInt(3000);
        }
        if (winner == null || other == null) return;
        Achillobator loser = winner == this ? other : this;
        loser.beginSubmit(winner, 100, false);
        loser.entityData.set(DATA_LEADER, false);
        winner.entityData.set(DATA_LEADER, true);
        for (Achillobator r : this.level().getEntitiesOfClass(Achillobator.class, winner.getBoundingBox().inflate(PACK_RANGE),
                r -> r != winner && r.isLeader())) {
            r.entityData.set(DATA_LEADER, false);                    // one leader per pack
        }
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
        ModLog.info("{} WINS the dominance fight against {} - it leads the pack", ModLog.who(winner), ModLog.who(loser));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (this.rival != null) this.endFight(null);
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Achillobator)
                    && this.callCooldown <= 0 && IndominusConfig.achilloPackCalls()) {
                this.callPack(attacker, true);
            }
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.kickCooldown > 0) this.kickCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive()) this.bark();     // the bark back
        this.tickDisplay();
        this.tickPack();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.achilloAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.achilloAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.achilloNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.achilloMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.achilloAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.achilloArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Achillobator && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Achillobator;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Achillobator other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ACHILLOBATOR_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Achillobator baby = ModEntities.ACHILLOBATOR.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Achillobator other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched in the lab (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkAchillobatorSpawnRules(EntityType<Achillobator> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PackLeader", this.isLeader());
        tag.putInt("FightCooldown", this.fightCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_LEADER, tag.getBoolean("PackLeader"));
        if (tag.contains("FightCooldown")) this.fightCooldown = tag.getInt("FightCooldown");
    }

    // =========================================================================== sounds (the Achillobator recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, BITE, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY, POUNCE -> ModSounds.ACHILLO_CHIRP.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.ACHILLO_CALL.get() : ModSounds.ACHILLO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> this.isFighting() ? null : ModSounds.ACHILLO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isFighting() ? null : ModSounds.ACHILLO_THREAT.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.ACHILLO_AMBIENT.get();
            case RUMBLE, YAWN -> ModSounds.ACHILLO_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.6F : 3.0F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.6F;
            default -> super.volumeFor(action) * 0.8F;
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.ACHILLO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) return this.random.nextInt(3) == 0 ? ModSounds.ACHILLO_BREATH.get() : null;
        if (this.isFighting()) return null;
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.ACHILLO_THREAT.get() : null;
        if (this.isBaby()) return ModSounds.ACHILLO_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.ACHILLO_BREATH.get() : ModSounds.ACHILLO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ACHILLO_CHIRP.get() : ModSounds.ACHILLO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ACHILLO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ACHILLO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.ACHILLO_STEP_RUN.get() : ModSounds.ACHILLO_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.35F;
    }
}
