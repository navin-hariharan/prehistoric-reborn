package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.GuanlongDisplayGoal;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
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

import java.util.List;

/**
 * Guanlong wucaii, the "crowned dragon" (Xu et al. 2006, Nature): one of the earliest tyrannosauroids, from the Late
 * Jurassic Shishugou Formation of Xinjiang (~160 million years ago) - a small (~3 m), long-legged, three-fingered hunter
 * with a tall, thin, hollow crest along its snout, most likely for display. Built on the shared senses and AI, a natural
 * predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The crest display</b>: it shows its crest side-on with a bobbing of the head, the crest flushing with blood
 *       (the renderer's flush overlay). Rival males from other families duel by display, never by force at first
 *       ({@link GuanlongDisplayGoal}): the lesser crest gives way. A male courts a grown female the same way - if she
 *       likes his crest they bond and start a family. It flares its crest at a player or a big animal that it squares
 *       up to.</li>
 *   <li><b>The fragile crest</b>: as thin as paper and full of air spaces - it never head-butts (a head-butt becomes a
 *       bite), a rival fight that does break out is all bites and ends when one gives in, and a heavy blow can crack
 *       the crest: a cracked crest loses every duel until it heals (a few days).</li>
 *   <li><b>Family groups</b> (the adult and the juvenile found together): a bonded pair and their young share a clan;
 *       one that finds prey calls and the grown family within 32 blocks joins the hunt; one that is attacked - or whose
 *       young is - brings the family down on the attacker.</li>
 *   <li><b>An agile small hunter</b>: fast, long-legged; it leaps at its quarry (up onto ledges too) and leaps gaps.
 *       It hunts small animals and the smallest dinosaurs; a player only by the small hunters' rule
 *       ({@link IndominusRex#smallHunterMayAttack}: a family group of [aggression] smallCarnivorePackSize, or a hurt or
 *       sleeping player). Whatever hurts it gets a fight back.</li>
 *   <li><b>Wary of sauropods</b>: it keeps out from under the feet of a walking sauropod (the Shishugou "death pits":
 *       small theropods, Guanlong among them, were trapped in the mud of giant footprints).</li>
 *   <li>Four colour schemes (Wucaiwan, Shishugou, Crowned Dragon, Steppe); a hatchling takes a parent's - and its
 *       crest is small (as on the juvenile fossil). Male and female; never tamed; lab-made only.</li>
 * </ul>
 */
public class Guanlong extends IndominusRex {

    /** Renderer scale: hips ~0.85 blocks up, the crest ~1.45 blocks up, ~3.3 blocks from snout to tail tip. */
    public static final float GUANLONG_MODEL_SCALE = 0.29F;
    /** The colour schemes, by variant id (textures/entity/guanlong/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"wucaiwan", "shishugou", "crowned_dragon", "steppe"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/guanlong/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            FLUSH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_flush.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The crest display's flush overlay (transparent but for the crest and the bare face round the eye). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** Showing its crest (synced: the poser bobs the head, the renderer flushes the crest). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Guanlong.class, EntityDataSerializers.BOOLEAN);
    /** A cracked crest (synced: the model shows it knocked askew; Jade). */
    private static final EntityDataAccessor<Boolean> DATA_CRACKED = SynchedEntityData.defineId(Guanlong.class, EntityDataSerializers.BOOLEAN);

    /** How far the family call carries. */
    public static final double FAMILY_RANGE = 32.0D;
    /** A blow of at least this share of its max health may crack the crest. */
    public static final float CRACK_SHARE = 0.3F;
    /** Ticks a cracked crest takes to heal (three days). */
    public static final int CRACK_HEAL_TICKS = 72000;

    private int displayTicks;
    private int displayCooldown = 200;
    private float displayYaw;
    private int crackTicks;
    private int callCooldown;
    private int answerIn;
    private boolean answering;
    /** Playing the ROAR action as the family call (soundFor picks the call). */
    private boolean calling;
    @Nullable
    private LivingEntity lastCalledFor;
    private int pounceCooldown = 40;
    private int sauropodCheck;
    /** The rival it is fighting (a duel that came to blows); never more than one. */
    @Nullable
    private Guanlong rivalFight;
    private int rivalFightTicks;
    /** (Made in registerGoals, which runs inside the superclass constructor.) */
    @Nullable
    private GuanlongDisplayGoal displayGoal;

    public Guanlong(EntityType<? extends Guanlong> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        // the head out on the slim neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.6F, 4.0F);
        this.placePart("neck", 3.2F, 3.9F);
        this.placePart("tail_base", -2.2F, 3.1F);
        this.placePart("tail_mid", -4.3F, 2.9F);
        this.placePart("tail_tip", -6.6F, 2.6F);
    }

    public static AttributeSupplier.Builder createGuanlongAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.6D)                    // agile: hops up onto ledges
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
        builder.define(DATA_CRACKED, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.displayGoal = new GuanlongDisplayGoal(this);
        this.goalSelector.addGoal(3, this.displayGoal);
    }

    @Nullable
    public GuanlongDisplayGoal getDisplayGoal() {
        return this.displayGoal;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Guanlong";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) name += " (crest display)";
        if (this.isCrestCracked()) name += " (cracked crest)";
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
        return GUANLONG_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** Small and light: its head doesn't shove blocks aside. */
    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    // =========================================================================== temperament: a small hunter in families

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Small: prey for the big predators, not a rival of theirs. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /**
     * Strangers of its kind are not fought on sight: the males settle it by display ({@link GuanlongDisplayGoal}). Only a
     * duel that came to blows makes a rival - and then only that one.
     */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Guanlong g) return this.rivalFight == g || g.rivalFight == this;
        return super.isRival(other);
    }

    /** Players: only by the small hunters' rule (a family group, or a weak / sleeping player) - unless it was provoked. */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (entity instanceof Player p && !this.provokedBy(p)) return IndominusRex.smallHunterMayAttack(p, this.familyNear());
        return true;
    }

    /** How many of its grown family are within 16 blocks, itself included. */
    public int familyNear() {
        return 1 + this.level().getEntitiesOfClass(Guanlong.class, this.getBoundingBox().inflate(16.0D),
                g -> g != this && g.isAlive() && !g.isBaby() && g.isClanmate(this)).size();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        if (target instanceof Guanlong) return;
        // something big to face: the crest flares first
        if (!this.answering && this.wantsDisplayAt(target)) this.crestDisplay(target, 34);
        if (this.answering) return;
        if (IndominusConfig.guanFamilyCalls() && target != this.lastCalledFor && this.callCooldown <= 0) this.callFamily(target, false);
    }

    /**
     * The family call: every grown clanmate within {@link #FAMILY_RANGE} that isn't busy answers and joins in (on a
     * hunt, only those that would hunt it; when attacked - itself or its young - all of them).
     */
    public void callFamily(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Guanlong g && g.isClanmate(this)) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Guanlong mate : this.level().getEntitiesOfClass(Guanlong.class, this.getBoundingBox().inflate(FAMILY_RANGE),
                g -> g != this && g.isAlive() && !g.isBaby() && g.isClanmate(this))) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !attacked && !mate.canHuntPlayer(p))) continue;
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
            ModLog.info("{} answers the call of {} - joins in against {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            this.familyCall();
            ModLog.info("{} CALLS its family against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private void familyCall() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.GUAN_CALL.get(), 2.2F, this.getVoicePitch());
        }
    }

    /** The family shares what it sees: another one hunting the same quarry has it in sight - this one knows where it is. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Guanlong mate : this.level().getEntitiesOfClass(Guanlong.class, this.getBoundingBox().inflate(FAMILY_RANGE),
                g -> g != this && g.isAlive() && g.getTarget() == target && g.isClanmate(this))) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== the crest display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The crest is shown and flushed: in its display, and in the shared threat display (the THREAT state). */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    public boolean canDisplay() {
        return IndominusConfig.guanCrestDisplay() && this.isAlive() && !this.isBaby() && this.displayCooldown <= 0
                && this.getTarget() == null && !this.isInWater() && !this.isSleeping() && !this.isRetreating() && !this.isFleeing()
                && this.rivalFight == null;
    }

    public void setDisplayCooldown(int ticks) {
        this.displayCooldown = Math.max(this.displayCooldown, ticks);
    }

    /** Worth a display: a player or a big animal it squares up to, not too close yet. */
    private boolean wantsDisplayAt(LivingEntity target) {
        if (!IndominusConfig.guanCrestDisplay() || this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()) return false;
        double d = this.distanceTo(target);
        if (d < 4.0D || d > 20.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight();
    }

    /**
     * The display: side-on to {@code toward} (or where it faces), the crest flushed, the head bobbing (GuanlongPoser);
     * the FRILL_DISPLAY action carries the bob and the display call.
     */
    public void crestDisplay(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = Math.max(this.displayCooldown, 120);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            float to = (float) (Mth.atan2(toward.getZ() - this.getZ(), toward.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            // three-quarters on: the crest shown in profile, one eye still on it
            float a = to + 55.0F, b = to - 55.0F;
            this.displayYaw = Math.abs(Mth.wrapDegrees(a - this.yBodyRot)) < Math.abs(Mth.wrapDegrees(b - this.yBodyRot)) ? a : b;
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            ModLog.debug("{} shows its CREST to {}", ModLog.who(this), ModLog.who(toward));
        } else {
            this.displayYaw = this.yBodyRot;
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    public void stopDisplay() {
        this.displayTicks = 0;
        if (this.isDisplaying()) this.entityData.set(DATA_DISPLAY, false);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        if (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater()) {
            this.stopDisplay();
            return;
        }
        if (this.isActionLocked() && this.getTarget() != null) {
            this.getNavigation().stop();
            this.turnBodyToward(this.getX() - Mth.sin(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D,
                    this.getZ() + Mth.cos(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D, 10.0F);
            this.getLookControl().setLookAt(this.getTarget(), 30.0F, 30.0F);
        }
    }

    /**
     * How impressive its display is: a healthy, big animal with a whole crest (a cracked crest hardly counts). Rival
     * duels and courtship compare this.
     */
    public float crestScore() {
        float health = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        float crest = this.isCrestCracked() ? 0.4F : 1.0F;
        return (0.4F + 0.6F * health) * this.getScale() * crest;
    }

    // =========================================================================== the fragile crest

    public boolean isCrestCracked() {
        return this.entityData.get(DATA_CRACKED);
    }

    private void crackCrest() {
        this.crackTicks = CRACK_HEAL_TICKS;
        if (!this.isCrestCracked()) {
            this.entityData.set(DATA_CRACKED, true);
            this.playSound(net.minecraft.sounds.SoundEvents.BONE_BLOCK_BREAK, 0.8F, 1.6F);
            ModLog.info("{} CRACKS its crest", ModLog.who(this));
        }
    }

    private void tickCrest() {
        if (this.crackTicks > 0 && --this.crackTicks == 0 && this.isCrestCracked()) {
            this.entityData.set(DATA_CRACKED, false);
            ModLog.info("{} - its cracked crest has healed", ModLog.who(this));
        }
    }

    /** Never a head-butt (the crest would break): the head goes in jaws first. */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        super.startAttack(action == IndominusAction.HEADBUTT ? IndominusAction.BITE : action, target);
    }

    @Override
    public void playAction(IndominusAction action) {
        super.playAction(action == IndominusAction.HEADBUTT ? IndominusAction.BITE : action);
    }

    // =========================================================================== the pounce

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !IndominusConfig.guanPounce()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // a leap across open ground - or up onto the ledge its quarry has climbed to
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.0D && h < 8.0D && dy < 2.6D && dy > -3.0D
                && this.clearSight(target) && (dy > 1.0D || this.random.nextInt(3) == 0)) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, three-fingered hands and claws thrown forward, jaws open (lands on tick 10). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} LEAPS at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 5.0D, 10.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 60 + this.random.nextInt(50);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, 1.3F, 0.3F);
                // the long three-fingered hands clutch at it: small prey is pinned, anything else stumbles
                boolean small = target.getBbWidth() * target.getBbHeight() <= this.getBbWidth() * this.getBbHeight();
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, small ? 40 : 20, small ? 3 : 1), this);
            } else {
                ModLog.debug("{} leap missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== damage: the crest, the family, rivals

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        Entity attacker = source.getEntity();
        // a heavy blow can crack the thin, hollow crest
        if (IndominusConfig.guanFragileCrest() && !this.isBaby() && amount >= this.getMaxHealth() * CRACK_SHARE
                && this.random.nextInt(3) == 0) {
            this.crackCrest();
        }
        if (this.isDisplaying()) this.stopDisplay();
        // a duel that came to blows ends when one gives in (half its health gone): it submits and slinks off
        if (attacker instanceof Guanlong rival && rival == this.rivalFight && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.yieldTo(rival);
            return result;
        }
        if (attacker instanceof LivingEntity living && attacker != this && !(attacker instanceof Guanlong g && g.isClanmate(this))
                && IndominusConfig.guanFamilyCalls()) {
            if (this.isBaby()) {
                // the young cries out: the grown family comes for whatever hurt it
                for (Guanlong parent : this.level().getEntitiesOfClass(Guanlong.class, this.getBoundingBox().inflate(24.0D),
                        g -> g.isAlive() && !g.isBaby() && g.isClanmate(this) && g.getTarget() == null)) {
                    if (parent.canAttack(living)) {
                        parent.answering = true;
                        try {
                            parent.setTarget(living);
                        } finally {
                            parent.answering = false;
                        }
                        ModLog.info("{} DEFENDS its young {} from {}", ModLog.who(parent), ModLog.who(this), ModLog.who(living));
                    }
                }
            } else if (this.callCooldown <= 0) {
                this.callFamily(living, true);
            }
        }
        return result;
    }

    /** Rival duel: the two come to blows (bites only - never the crest). */
    public void startRivalFight(Guanlong other) {
        this.rivalFight = other;
        this.rivalFightTicks = 400;
        other.rivalFight = this;
        other.rivalFightTicks = 400;
        this.setTarget(other);
        other.setTarget(this);
        ModLog.info("{} and {} come to BLOWS over their territory", ModLog.who(this), ModLog.who(other));
    }

    /** It gives way to a rival: submits, backs off and leaves it alone for a good while. */
    public void yieldTo(Guanlong winner) {
        ModLog.info("{} GIVES WAY to {}", ModLog.who(this), ModLog.who(winner));
        this.endRivalFight();
        winner.endRivalFight();
        this.setTarget(null);
        this.ignoreTarget(winner, 2400);
        winner.ignoreTarget(this, 2400);
        if (winner.getTarget() == this) winner.setTarget(null);
        this.beginSubmit(winner, 120, true);
        this.setDisplayCooldown(2400);
        if (!winner.isActionLocked()) winner.playAction(IndominusAction.ROAR);
    }

    private void endRivalFight() {
        this.rivalFight = null;
        this.rivalFightTicks = 0;
    }

    /** A courting male the female accepts: the two bond (one family, one clan). */
    public void acceptSuitor(Guanlong male) {
        IndominusRex.bond(male, this);
        if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP);
        ModLog.info("{} ACCEPTS the crest display of {} - a bonded pair", ModLog.who(this), ModLog.who(male));
    }

    // =========================================================================== the sauropods' feet

    /** A walking sauropod close by: it gets out from under its feet (the Shishugou "death pits"). */
    private void tickSauropods() {
        if (!IndominusConfig.guanSauropodWary() || --this.sauropodCheck > 0) return;
        this.sauropodCheck = 20;
        if (this.getTarget() != null || this.isFleeing() || this.isSleeping()) return;
        List<SauropodDinosaur> giants = this.level().getEntitiesOfClass(SauropodDinosaur.class, this.getBoundingBox().inflate(6.0D),
                s -> s.isAlive() && !s.isBaby() && s.getDeltaMovement().horizontalDistanceSqr() > 0.0004D);
        for (SauropodDinosaur s : giants) {
            if (this.distanceTo(s) > s.getBbWidth() * 0.5F + 3.0F) continue;
            Vec3 away = this.position().subtract(s.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 to = this.position().add(away.normalize().scale(s.getBbWidth() * 0.5D + 6.0D));
            this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_TROT);
            ModLog.debug("{} steps clear of {}'s feet", ModLog.who(this), ModLog.who(s));
            return;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive() && !this.isActionLocked()) this.familyCall();   // the call back
        if (this.rivalFight != null && (--this.rivalFightTicks <= 0 || !this.rivalFight.isAlive() || this.distanceTo(this.rivalFight) > 32.0F)) {
            this.endRivalFight();
        }
        this.tickDisplay();
        this.tickCrest();
        this.tickSauropods();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.guanAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.guanAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.guanNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.guanMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.guanAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.guanArmor();
    }

    // =========================================================================== breeding: a bonded pair, a family

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Guanlong && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Guanlong;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Guanlong other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.GUANLONG_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Guanlong baby = ModEntities.GUANLONG.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Guanlong g && this.random.nextBoolean() ? g.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkGuanlongSpawnRules(EntityType<Guanlong> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GuanCrestCrack", this.crackTicks);
        tag.putInt("GuanDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.crackTicks = tag.getInt("GuanCrestCrack");
        this.displayCooldown = tag.getInt("GuanDisplayCooldown");
        this.entityData.set(DATA_CRACKED, this.crackTicks > 0);
    }

    // =========================================================================== sounds (the Guanlong recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, BITE, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY -> ModSounds.GUAN_CHIRP.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.GUAN_CALL.get() : ModSounds.GUAN_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE, SHAKE -> ModSounds.GUAN_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.GUAN_THREAT.get();
            case FRILL_DISPLAY -> ModSounds.GUAN_DISPLAY.get();
            case STOMP, STAGGER -> ModSounds.GUAN_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.GUAN_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.2F : 1.8F;
            case FRILL_DISPLAY, HISS, SNARL -> 1.3F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isStalking() || this.getTarget() != null) return null;
        return this.isBaby() ? ModSounds.GUAN_CHIRP.get() : ModSounds.GUAN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.GUAN_CHIRP.get() : ModSounds.GUAN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GUAN_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.GUAN_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.GUAN_STEP_RUN.get() : ModSounds.GUAN_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.1F + 0.35F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.2F;
    }
}
