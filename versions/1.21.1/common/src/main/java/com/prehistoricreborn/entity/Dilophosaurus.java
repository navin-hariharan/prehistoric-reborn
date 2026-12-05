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
import net.minecraft.world.entity.AgeableMob;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Dilophosaurus: a slender, light, crested pack hunter (an original look for this mod: sandy hide with dark saddles,
 * twin bone-white crests, a folding teal neck frill on golden ribs). Built on the shared senses and AI, with:
 * <ul>
 *   <li><b>The frill</b>: folded back along the neck most of the time; it fans out round the head, rattling, with a
 *       hiss when it threatens something - and every time it spits.</li>
 *   <li><b>The venom spit</b>: from 3 to 11 blocks it rears back and spits a gob of black venom at the face. A hit
 *       blinds, sickens (nausea), slows and weakens - and a player sees the venom splattered over the screen, dripping
 *       down. A raised shield facing it catches the venom. Then it closes in to bite.</li>
 *   <li><b>A pack hunter</b>: one that finds prey gives its call; every other Dilophosaurus within 48 blocks answers
 *       and comes to join the hunt (they share what each of them sees). Attacked, it calls for help too.</li>
 *   <li>Curious and playful when calm (the hooting calls, the head-tilting), a hunter at dusk and dawn.</li>
 * </ul>
 */
public class Dilophosaurus extends IndominusRex {

    /** Renderer scale: hips ~1.2 blocks up, ~5 blocks from snout to tail tip. */
    public static final float DILO_MODEL_SCALE = 0.42F;
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dilophosaurus/wild.png");
    public static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dilophosaurus/wild_glow.png");
    private static final EntityDataAccessor<Boolean> DATA_FRILL = SynchedEntityData.defineId(Dilophosaurus.class, EntityDataSerializers.BOOLEAN);
    /** How far the call carries: every other Dilophosaurus in this range comes to join the hunt. */
    public static final double PACK_RANGE = 48.0D;
    private static final double SPIT_MIN = 3.0D, SPIT_MAX = 11.0D;

    private int spitCooldown = 40;
    private int frillTicks;
    private int callCooldown;
    private int displayCooldown;
    /** Playing the ROAR action as the pack call (soundFor picks the call over the screech). */
    private boolean calling;
    private boolean answering;
    @Nullable
    private LivingEntity lastCalledFor;

    public Dilophosaurus(EntityType<? extends Dilophosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        // the head at the end of the long neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.2F, 3.4F);
        this.placePart("neck", 2.4F, 3.0F);
        this.placePart("tail_base", -2.1F, 2.3F);
        this.placePart("tail_mid", -3.9F, 2.1F);
        this.placePart("tail_tip", -5.8F, 1.9F);
    }

    public static AttributeSupplier.Builder createDilophosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FRILL, false);
    }

    // =========================================================================== identity & body

    /** Small: prey for the big predators (and the Oviraptor for the Dilophosaurus), not a rival of theirs. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** A pack animal that never fights its own kind: any adult of its kind is a possible mate. */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Dilophosaurus";
    }

    @Override
    public String variantName() {
        return this.isFrillFlared() ? "wild (frill out)" : "wild";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return 0;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(0);
    }

    @Override
    public float modelScale() {
        return DILO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    protected boolean usesHeadCollision() {
        return false;
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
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

    // =========================================================================== the frill

    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_FRILL);
    }

    /** Fans the frill out for this many ticks (it folds away again on its own). */
    public void flareFrill(int ticks) {
        this.frillTicks = Math.max(this.frillTicks, ticks);
        if (!this.isFrillFlared()) this.entityData.set(DATA_FRILL, true);
    }

    private void tickFrill() {
        boolean threat = this.getBehaviourState() == IndominusState.THREAT;
        if (threat) this.frillTicks = Math.max(this.frillTicks, 10);
        if (this.frillTicks > 0) this.frillTicks--;
        boolean out = this.frillTicks > 0 && this.isAlive() && !this.isBaby();
        if (out != this.isFrillFlared()) this.entityData.set(DATA_FRILL, out);
    }

    /** The threat display: frill fanned and rattling, jaws open, a hiss. */
    public void frillDisplay() {
        this.flareFrill(IndominusAction.FRILL_DISPLAY.duration + 6);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        this.displayCooldown = 160 + this.random.nextInt(120);
    }

    // =========================================================================== the spit

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !IndominusConfig.diloSpit()) return false;
        // the display first, now and then, when it squares up to something at a distance
        if (this.displayCooldown <= 0 && dist > 5.0D && dist < 14.0D && this.random.nextInt(3) == 0) {
            this.getNavigation().stop();
            this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
            ModLog.info("{} FANS ITS FRILL at {}", ModLog.who(this), ModLog.who(target));
            this.frillDisplay();
            return true;
        }
        if (this.spitCooldown <= 0 && dist >= SPIT_MIN && dist <= SPIT_MAX && this.clearSight(target)
                && !target.hasEffect(com.prehistoricreborn.registry.ModEffects.DILOPHOSAURUS_VENOM.delegate())) {
            this.spitAt(target);
            return true;
        }
        return false;
    }

    /** Rears back, frill out, and spits (the venom flies on the SPIT action's hit tick). */
    public void spitAt(LivingEntity target) {
        ModLog.info("{} rears back to SPIT at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(this.distanceTo(target), 1));
        this.getNavigation().stop();
        this.turnBodyToward(target.getX(), target.getZ(), 90.0F);
        this.yHeadRot = this.yBodyRot;
        this.flareFrill(IndominusAction.SPIT.duration + 10);
        this.startAttack(IndominusAction.SPIT, target);
        this.spitCooldown = 70 + this.random.nextInt(50);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.SPIT) {
            if (target == null || !target.isAlive()) return;
            Vec3 mouth = this.headCenter().add(this.getLookAngle().scale(0.35D));
            Vec3 aim = target.getEyePosition().add(target.getDeltaMovement().scale(4.0D));   // leads a moving target a little
            Vec3 d = aim.subtract(mouth);
            double h = Math.sqrt(d.x * d.x + d.z * d.z);
            double speed = 1.05D;
            double t = Math.max(1.0D, h / speed);
            VenomSpit spit = new VenomSpit(this.level(), this, mouth);
            // a low arc that lands on the face: aim a little above to make up for the drop over the flight
            spit.setDeltaMovement(d.x / t, d.y / t + 0.02D * t, d.z / t);
            this.level().addFreshEntity(spit);
            this.playSound(ModSounds.DILO_SPIT.get(), 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
            ModLog.debug("{} spits at {}", ModLog.who(this), ModLog.who(target));
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the pack

    /** Every Dilophosaurus is pack: they never fight each other. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Dilophosaurus && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Dilophosaurus) return false;
        return super.isRival(other);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering) return;
        // found something to hunt: the call - the others come
        if (IndominusConfig.diloPackCalls() && !this.isBaby() && target != this.lastCalledFor && this.callCooldown <= 0
                && !(target instanceof Dilophosaurus)) {
            this.callPack(target, false);
        }
    }

    /**
     * Calls the pack (the "dilophosaur call"): every other Dilophosaurus within {@link #PACK_RANGE} that isn't busy
     * answers - a call back - and joins the hunt on the same quarry.
     */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Dilophosaurus) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Dilophosaurus mate : this.level().getEntitiesOfClass(Dilophosaurus.class, this.getBoundingBox().inflate(PACK_RANGE),
                d -> d != this && d.isAlive() && !d.isBaby())) {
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
            mate.answerCallLater();
            joined++;
            ModLog.info("{} answers the call of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            if (!this.isActionLocked()) {
                this.calling = true;
                try {
                    this.playAction(IndominusAction.ROAR);
                } finally {
                    this.calling = false;
                }
            } else {
                this.playSound(ModSounds.DILO_CALL.get(), 3.0F, this.getVoicePitch());
            }
            ModLog.info("{} CALLS the pack against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private int answerIn;

    private void answerCallLater() {
        this.answerIn = 8 + this.random.nextInt(16);
    }

    /** The pack shares what it sees: another one hunting the same quarry has it in sight - this one knows where it is. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Dilophosaurus mate : this.level().getEntitiesOfClass(Dilophosaurus.class, this.getBoundingBox().inflate(PACK_RANGE),
                d -> d != this && d.isAlive() && d.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && source.getEntity() instanceof LivingEntity attacker
                && attacker != this && !(attacker instanceof Dilophosaurus) && this.callCooldown <= 0 && IndominusConfig.diloPackCalls()) {
            this.callPack(attacker, true);
            this.flareFrill(40);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.spitCooldown > 0) this.spitCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive() && !this.isActionLocked()) {
            this.calling = true;                                   // the call back
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
            this.flareFrill(30);
        }
        this.tickFrill();
    }

    /** Hunts at dusk and dawn, rests in the heat of the day and sleeps at night. */
    @Override
    public boolean isRestTime() {
        long t = this.level().getDayTime() % 24000L;
        return t > 4000L && t < 9000L;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.diloAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.diloAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.diloNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.diloMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.diloAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.diloArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Dilophosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Dilophosaurus;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.DILOPHOSAURUS_EGG.get().defaultBlockState();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dilophosaurus baby = ModEntities.DILOPHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** In small packs in jungles and wooded swamps, now and then. */
    public static boolean checkDilophosaurusSpawnRules(EntityType<Dilophosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        // (the cheap ground test first: the entity count searches a wide area)
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Dilophosaurus.class, new AABB(pos).inflate(96.0D)).size() < 4;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SpitCooldown", this.spitCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.spitCooldown = tag.getInt("SpitCooldown");
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.DILO_CALL.get() : ModSounds.DILO_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.DILO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.DILO_HISS.get();
            case STOMP, STAGGER -> ModSounds.DILO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.DILO_AMBIENT.get();
            case SPIT -> null;                                    // (the spit sound plays as the venom flies)
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 3.2F : 2.6F;
            case FRILL_DISPLAY, HISS -> 1.8F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isStalking() || this.getTarget() != null) return null;
        return ModSounds.DILO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DILO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DILO_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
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
        return ModSounds.DILO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.DILO_STEP_RUN.get() : ModSounds.DILO_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.05F + 0.35F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.25F;
    }
}
