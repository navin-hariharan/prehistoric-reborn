package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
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
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Proceratosaurus bradleyi, one of the oldest tyrannosauroids (the Middle Jurassic of England, ~166 million years ago:
 * a single skull from Minchinhampton, Gloucestershire; a close relative of Guanlong), as palaeontology and Jurassic
 * World: The Game show it: a small (~3 m, ~30 kg), light, crested hunter with long, slender jaws. Built on the shared
 * senses and AI, a natural predator ({@link #killsOnSight()} is false) and a small dinosaur, with:
 * <ul>
 *   <li><b>The scissor bite</b> (JW: The Game: "its long, slender jaws allow fast, scissor-like bites"): a bite that
 *       lands is followed at once by a second fast snap; its bites come quickly, one after another.</li>
 *   <li><b>A glass cannon</b> (The Game's "low health, high attack"): it bites hard for its size, but it is frail.</li>
 *   <li><b>The leap</b>: agile, it leaps at its quarry across open ground and up onto ledges (and the agile gait's
 *       leaps over gaps and up two blocks).</li>
 *   <li><b>Small hunting groups</b>: Proceratosaurus never fight each other; one that finds prey gives a call and up to
 *       three others close by join the hunt. A healthy player is only attacked by a group (the small hunters' rule,
 *       [aggression] smallCarnivorePackSize) - or when hurt or asleep.</li>
 *   <li><b>The nasal crest display</b>: the hollow crest over its nostrils flushes red and it bobs its head - side-on, a
 *       hiss - to warn off a player or a bigger animal before it attacks (its group displays with it), and, with its
 *       mate call, to court a mate.</li>
 *   <li><b>Wary of the big predators</b> (The Game: "it must watch for larger predators, even while hunting"): one
 *       that comes near makes it break off its hunt, give the alarm and run - its whole group with it.</li>
 *   <li>Four colour schemes: Cotswold, Oolite, Fernbrake and Firecrest; a hatchling takes a parent's. Male and female;
 *       never tamed (not a pet, not a mount).</li>
 * </ul>
 */
public class Proceratosaurus extends IndominusRex {

    /** Renderer scale: hips ~0.7 blocks up, ~3.6 blocks from snout to tail tip (a ~3 m animal; the Herrerasaurus' frame at half its size). */
    public static final float PROCERA_MODEL_SCALE = 0.25F;
    /** The colour schemes, by variant id (textures/entity/proceratosaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"cotswold", "oolite", "fernbrake", "firecrest"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/proceratosaurus/" + VARIANT_NAMES[i];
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

    /** The crest display's flush overlay (transparent but for the crest and the snout round it). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** The crest flushed in a display (synced: the renderer's flush overlay, the head-bob, Jade). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Proceratosaurus.class, EntityDataSerializers.BOOLEAN);

    /** How far its group is: the call carries this far, and these count toward the small hunters' rule. */
    public static final double GROUP_RANGE = 24.0D;
    /** At most this many others answer a hunting call (a group of two to four). */
    public static final int GROUP_MAX_JOIN = 3;
    /** How close a big predator may come before it breaks off and runs. */
    public static final double WARY_RANGE = 14.0D;
    /** The second snap of the scissor bite: this long after the first (ticks), this strong. */
    private static final int SNAP_DELAY = 4;
    private static final float SNAP_DAMAGE = 0.6F;

    // ---- the leap
    private int pounceCooldown;
    // ---- the scissor bite
    @Nullable
    private LivingEntity snapTarget;
    private int snapTicks;
    // ---- the group
    private int callCooldown;
    private boolean answering;
    private int groupNear = 1;
    // ---- the crest display
    private int displayTicks;
    private int displayCooldown = 100;
    private boolean courting;
    private int courtCooldown = 600;
    // ---- wary of the big predators
    private int waryCooldown;

    public Proceratosaurus(EntityType<? extends Proceratosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        // the long low head on its slim S-neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.6F, 3.4F);
        this.placePart("neck", 3.0F, 3.0F);
        this.placePart("tail_base", -2.3F, 2.2F);
        this.placePart("tail_mid", -3.9F, 2.1F);
        this.placePart("tail_tip", -6.0F, 1.9F);
    }

    public static AttributeSupplier.Builder createProceratosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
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
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Proceratosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) return name + " (crest display)";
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
        return PROCERA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** Small and light: it slips under branches, it doesn't smash through the undergrowth. */
    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Small: a meal for the big predators, not a rival of theirs. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** Its kind are its group: Proceratosaurus never fight each other (with groupHunting off they just ignore each other). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Proceratosaurus && other != this || super.isAlly(other);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Proceratosaurus) return false;
        return super.isRival(other);
    }

    /**
     * The small hunters' rule ([aggression]): a healthy player only when enough of its group is close by; a player who
     * is hurt or asleep even by one alone. (With carnivoresAttackPlayers off: only a hurt or sleeping player.)
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity) || !(entity instanceof Player p)) return false;
        if (IndominusConfig.carnivoresAttackPlayers()) return IndominusRex.smallHunterMayAttack(p, this.groupNear);
        return p.getHealth() <= p.getMaxHealth() * 0.5F || p.isSleeping();
    }

    /** How many of its group (itself included) are close by (server; the small hunters' rule, Jade). */
    public int groupSize() {
        return this.groupNear;
    }

    private void countGroup() {
        this.groupNear = 1 + this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(16.0D),
                p -> p != this && p.isAlive() && !p.isBaby()).size();
    }

    // =========================================================================== the leap

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !IndominusConfig.proceraPounce()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // a leap across open ground - or up onto the ledge its quarry has climbed to
        if (this.pounceCooldown <= 0 && this.onGround() && h > 2.0D && h < 6.5D && dy < 2.6D && dy > -3.0D
                && this.clearSight(target) && (dy > 1.0D || this.random.nextInt(3) == 0)) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, claws thrown forward, jaws open (lands on tick 10). */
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
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.75D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 40 + this.random.nextInt(40);
    }

    // =========================================================================== attacks: the leap's landing, the scissor bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.4D * s + target.getBbWidth() + 0.8D) {
                this.hurtOne(target, 1.2F, 0.2F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1), this);    // bowled into, stumbling
                this.queueSnap(target);
            } else {
                ModLog.debug("{} leap missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || this.getLastHurtMob() != target || target.getHealth() >= before
                || !target.isAlive()) {
            return;
        }
        this.queueSnap(target);
    }

    /** The scissor bite: the long, slender jaws snap shut again at once. */
    private void queueSnap(LivingEntity target) {
        if (!IndominusConfig.proceraScissorBite() || this.isBaby()) return;
        this.snapTarget = target;
        this.snapTicks = SNAP_DELAY;
    }

    private void tickSnap() {
        if (this.snapTicks <= 0 || --this.snapTicks > 0) return;
        LivingEntity t = this.snapTarget;
        this.snapTarget = null;
        if (t == null || !t.isAlive() || this.isDeadOrDying() || t instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (this.distanceTo(t) > 3.4D * s + t.getBbWidth() + 0.6D || !this.inArc(t, 7.5D, 70.0F, false)) return;
        ModLog.debug("{} SCISSOR SNAP at {}", ModLog.who(this), ModLog.who(t));
        this.hurtOne(t, SNAP_DAMAGE, 0.05F);
        this.playAction(IndominusAction.BITE);                 // the jaws snap again (the animation and the snap; no hit frame)
    }

    // =========================================================================== the group

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering) return;
        if (IndominusConfig.proceraGroupHunting() && !this.isBaby() && this.callCooldown <= 0 && !(target instanceof Proceratosaurus)) {
            this.callGroup(target);
        }
    }

    /** Found something to hunt (or was attacked): a call, and up to three others close by join in. */
    public void callGroup(LivingEntity enemy) {
        if (!enemy.isAlive() || enemy instanceof Proceratosaurus) return;
        boolean meal = HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Proceratosaurus mate : this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                d -> d != this && d.isAlive() && !d.isBaby())) {
            if (joined >= GROUP_MAX_JOIN) break;
            if (mate.getTarget() != null || mate.isRetreating() || mate.isFleeing() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            mate.callCooldown = 200;
            joined++;
        }
        this.callCooldown = 200 + this.random.nextInt(100);
        if (joined > 0) {
            ModLog.info("{} CALLS its group against {} ({} join)", ModLog.who(this), ModLog.who(enemy), joined);
            this.playSound(ModSounds.PROCERA_CALL.get(), 2.0F, this.getVoicePitch() * 1.08F);
        }
    }

    /** Its group shares what it sees: another one hunting the same quarry has it in sight. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Proceratosaurus mate : this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                d -> d != this && d.isAlive() && d.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== the crest display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The crest is flushed: in the display, and in the shared threat display (the THREAT state). */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    /** Worth a display: a player or something bigger than itself it is about to take on, not too close yet. */
    private boolean wantsDisplayAt(LivingEntity target) {
        if (!IndominusConfig.proceraCrestDisplay() || this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()
                || this.isBaby()) {
            return false;
        }
        double d = this.distanceTo(target);
        if (d < 4.0D || d > 20.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() > this.getBbWidth() * this.getBbHeight();
    }

    /** Side-on to {@code toward}: the crest flushes, the head bobs, a hiss (or, courting, its mate call). */
    public void displayAt(@Nullable Entity toward, int ticks, boolean court) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 400 + this.random.nextInt(300);
        this.courting = court;
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            ModLog.info("{} CREST DISPLAY at {}{}", ModLog.who(this), ModLog.who(toward), court ? " (courting)" : "");
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        if (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater()) {
            this.displayTicks = 0;
            this.courting = false;
            this.entityData.set(DATA_DISPLAY, false);
            return;
        }
        if (this.isActionLocked()) {
            this.getNavigation().stop();
            LivingEntity t = this.getTarget();
            if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        }
    }

    /** In love: it courts a partner in love close by - the crest flushed, the head bobbing, its mate call. */
    private void tickCourtship() {
        if (this.courtCooldown > 0) {
            this.courtCooldown--;
            return;
        }
        this.courtCooldown = 100;
        if (!this.isInLove() || this.isBaby() || this.getTarget() != null || this.isDisplaying() || !IndominusConfig.proceraCrestDisplay()) return;
        List<Proceratosaurus> partners = this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(16.0D),
                p -> p != this && p.isAlive() && !p.isBaby() && p.isInLove() && this.oppositeSex(p));
        if (partners.isEmpty()) return;
        this.courtCooldown = 300 + this.random.nextInt(200);
        this.displayAt(partners.get(0), 50, true);
    }

    // =========================================================================== wary of the big predators

    /** Something much bigger that eats meat is close (or coming for it): break off, alarm call, the group runs. */
    private void tickWary() {
        if (this.waryCooldown > 0) {
            this.waryCooldown--;
            return;
        }
        this.waryCooldown = 20;
        if (!IndominusConfig.proceraWary() || this.isFleeing()) return;
        List<IndominusRex> big = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(WARY_RANGE),
                r -> r.isAlive() && !r.isBaby() && !r.isHerbivore() && !(r instanceof Proceratosaurus) && dwarfs(r, this));
        for (IndominusRex r : big) {
            // a sleeping one far off is let be; one awake and close - or coming for it - is not
            boolean coming = r.getTarget() == this || r.getTarget() instanceof Proceratosaurus;
            if (!coming && (r.isSleeping() || this.distanceTo(r) > WARY_RANGE * 0.7D || !r.hasLineOfSight(this))) continue;
            if (this.provokedBy(r) && this.getHealth() > this.getMaxHealth() * 0.7F && this.distanceTo(r) < 4.0F) continue;
            ModLog.info("{} spots {} - breaks off and runs", ModLog.who(this), ModLog.who(r));
            this.alarm(r);
            return;
        }
    }

    /** The alarm: a sharp call, and it runs with every one of its group close by. */
    private void alarm(LivingEntity predator) {
        this.playSound(ModSounds.PROCERA_THREAT.get(), 1.6F, this.getVoicePitch() * 1.2F);
        for (Proceratosaurus mate : this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                d -> d.isAlive() && !d.isFleeing())) {
            if (mate.getTarget() != null && mate.getTarget() != predator) mate.setTarget(null);
            mate.displayTicks = 0;
            mate.entityData.set(DATA_DISPLAY, false);
            mate.fleeFrom(predator, 160);
            mate.waryCooldown = 60;
        }
    }

    // =========================================================================== damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        Entity attacker = source.getEntity();
        if (this.displayTicks > 0) {             // struck mid-display: the display is over
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
        }
        if (attacker instanceof IndominusRex big && !big.isHerbivore() && dwarfs(big, this) && IndominusConfig.proceraWary()) {
            this.alarm(big);
        } else if (attacker instanceof LivingEntity le && !(attacker instanceof Proceratosaurus) && IndominusConfig.proceraGroupHunting()
                && this.callCooldown <= 0 && !(le instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.callGroup(le);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if ((this.tickCount + this.getId()) % 20 == 0) this.countGroup();
        LivingEntity t = this.getTarget();
        // something worth a warning: the crest display first - and the group close by shows it too
        if (t != null && t.isAlive() && this.wantsDisplayAt(t) && !this.isFleeing()) {
            this.displayAt(t, 30, false);
            for (Proceratosaurus mate : this.level().getEntitiesOfClass(Proceratosaurus.class, this.getBoundingBox().inflate(10.0D),
                    d -> d != this && d.isAlive() && !d.isBaby() && d.getTarget() == t && !d.isDisplaying() && d.displayCooldown <= 0)) {
                mate.displayAt(t, 24 + this.random.nextInt(10), false);
            }
        }
        this.tickSnap();
        this.tickDisplay();
        this.tickCourtship();
        this.tickWary();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.proceraAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.proceraAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.proceraNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.proceraMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.proceraAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.proceraArmor();
    }

    // =========================================================================== breeding: a male and a female

    /** A group animal that never fights its own kind: any adult of the other sex is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Proceratosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Proceratosaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Proceratosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PROCERATOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Proceratosaurus baby = ModEntities.PROCERATOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Proceratosaurus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkProceratosaurusSpawnRules(EntityType<Proceratosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                         BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ProceraDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.displayCooldown = tag.getInt("ProceraDisplayCooldown");
    }

    // =========================================================================== sounds (the Proceratosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.PROCERA_ROAR.get();
            case BITE, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.PROCERA_ATTACK.get();
            case FRILL_DISPLAY -> this.courting ? ModSounds.PROCERA_CALL.get() : ModSounds.PROCERA_THREAT.get();
            case HEADBUTT, HISS, SNARL, STARTLE -> ModSounds.PROCERA_THREAT.get();
            case STOMP, STAGGER -> ModSounds.PROCERA_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.PROCERA_CALL.get();
            case CHIRP, YAWN -> ModSounds.PROCERA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.8F;
            case FRILL_DISPLAY -> 1.4F;
            case HEADBUTT, HISS, SNARL -> 1.2F;
            default -> super.volumeFor(action) * 0.55F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        // at dusk and dawn its group keeps in touch with its call
        long t = this.level().getDayTime() % 24000L;
        boolean twilight = t > 11500L && t < 13500L || t > 22500L || t < 500L;
        return twilight && this.random.nextInt(4) == 0 ? ModSounds.PROCERA_CALL.get() : ModSounds.PROCERA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PROCERA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PROCERA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.5F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PROCERA_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.PROCERA_STEP_RUN.get() : ModSounds.PROCERA_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 0.95F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.2F;
    }
}
