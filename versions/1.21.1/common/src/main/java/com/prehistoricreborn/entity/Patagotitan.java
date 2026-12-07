package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.entity.sauropod.SauropodNavigation;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Patagotitan mayorum - the "giant of Patagonia" - an Early Cretaceous titanosaur of the Cerro Barcino Formation
 * (Chubut, Argentina; ~101.6 million years ago): one of the largest land animals that ever lived, ~31 m (Paul) to ~37 m
 * (Carballido et al. 2017) long and ~50-57 t. Six young adults were found together at La Flecha ranch, in a conifer
 * floodplain. THE BIGGEST ANIMAL IN THE MOD (~34 blocks from nose to tail tip, the back 8 blocks up), built on the shared
 * sauropod body ({@link SauropodDinosaur}: neck / tail hitboxes, the neck's reach, hand-feeding, the sneeze, the herd
 * song...). Its own:
 * <ul>
 *   <li><b>The infrasound call</b> (speculative: the biggest sauropods may have called below the range of hearing, like
 *       elephants): a deep, ground-felt rumble - the neck lowered, the chest heaving - that carries a very long way. Its
 *       herd answers and gathers to it from far off; every other sauropod that hears it lifts its head toward it and
 *       calls back. It rumbles at dawn and dusk, to set the herd off on a trek, and when a calf is in danger.</li>
 *   <li><b>Herds on the move</b> (the La Flecha bonebed: six animals together): every day or two the herd leader
 *       rumbles and leads off on a long trek - the herd travels SIDE BY SIDE in a broad front, the calves in the middle
 *       behind the adults; the leader waits for stragglers and rumbles again to gather them.</li>
 *   <li><b>Earth-shaking footsteps</b>: every footfall of an adult shakes the ground - dust at its feet, the camera of
 *       anyone close by trembles, and small animals round about scatter out of its way.</li>
 *   <li><b>It walks through forests</b>: leaves are torn out of its way and trees of up to ten logs pushed over as it
 *       goes (mobGriefing) - a forest of fifteen-metre conifers was its home.</li>
 *   <li><b>The titanic stomp</b>: far too heavy to rear up high (only its fore quarters heave up), it slams its fore
 *       feet down - every creature on the ground round about is knocked off its feet, hurt the more the closer it
 *       stood; a big predator staggers. Used up close in front, or when several attackers crowd it.</li>
 *   <li><b>The tail swipe</b>: the long, muscular tail (broad at the base) sweeps what attacks it from behind or the side
 *       away.</li>
 *   <li><b>Guardians of the young</b> (Jurassic World Evolution 3: protective and nurturing toward its juveniles): a
 *       calf's distress cry brings every adult within 64 blocks to fight whatever hurt it, the first with an alarm
 *       rumble.</li>
 *   <li><b>Hatchlings keep to the forest</b>: a calf wanders under the trees, and in danger runs for the thickest cover
 *       and freezes there - a hunter's eyes slide over it until it comes very close.</li>
 *   <li><b>A long-lived giant</b> (Evolution 3): a grown one slowly heals when it is not fighting.</li>
 *   <li>STANDS ITS GROUND (SoundResponse); not tameable, not a mount - a calf imprints on whoever hatches it. Herds of up to
 *       six. Four natural colour schemes: Maximo, Barcino, Araucaria and Flecha; a calf takes a parent's.</li>
 * </ul>
 */
public class Patagotitan extends SauropodDinosaur {

    /** Renderer scale: ~34 blocks from the nose to the tail tip, the back ~8 blocks up, the head carried ~9.5 up. */
    public static final float PATAGO_MODEL_SCALE = 2.0F;
    public static final String[] VARIANT_NAMES = {"maximo", "barcino", "araucaria", "flecha"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_patagotitan.py and
     * PatagoHarness' head positions). maxRear 0.22: far too heavy to rear high - only the fore quarters heave up.
     */
    private static final SauropodBody BODY = new SauropodBody(4.0F, 6.8F, 16.2F, 9.6F, 14.6F, 14.4F, 13.3F,
            -3.25F, 5.7F, -4.8F, 6.4F, 10.9F, 3.4F, 2.7F, 1.5F, 2.8F, 0.22F);
    private static final EntityDataAccessor<Integer> DATA_RUMBLE = SynchedEntityData.defineId(Patagotitan.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_MIGRATING = SynchedEntityData.defineId(Patagotitan.class, EntityDataSerializers.BOOLEAN);
    /** How long the infrasound rumble pose lasts (ticks). */
    public static final int RUMBLE_TICKS = 100;
    /** How long a migration may last (ticks) before the herd settles where it is. */
    private static final int MIGRATION_TICKS = 7200;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/patagotitan/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/patagotitan/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the infrasound call
    private int rumbleCooldown;
    private int rumbleDelay = -1;
    private final List<Answer> answers = new ArrayList<>();
    // ---- the migration
    private int migrateCooldown;
    @Nullable
    private Vec3 migrateTo;
    @Nullable
    private Patagotitan migrateLeader;
    private int migrateSlot;
    private int migrateTicks;
    private int migrateAge;
    // ---- feet, the forest, the stomp
    private int tremorTimer;
    private int bulldozeTimer;
    private int treeCooldown;
    private int crowdCheck;
    // ---- the young
    private int guardCooldown;
    private int calfCryCooldown;
    // ---- client
    private int cRumbleSeq;
    private int cRumbleT = -1;

    /** Another sauropod that heard the rumble and will call back (when, and where the rumble came from). */
    private record Answer(SauropodDinosaur who, long at, Vec3 from) {
    }

    public Patagotitan(EntityType<? extends Patagotitan> type, Level level) {
        super(type, level);
        this.xpReward = 180;
        this.rumbleCooldown = 1200 + this.random.nextInt(2400);
        this.migrateCooldown = 8000 + this.random.nextInt(20000);
    }

    public static AttributeSupplier.Builder createPatagotitanAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 520.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 3.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** The neck is held out long and low: little bend takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 1.2F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RUMBLE, 0);
        builder.define(DATA_MIGRATING, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Patagotitan";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isRearing() ? name + " (heaving up)" : name;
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
        return PATAGO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is tiny next to the adult (a titanosaur egg was grapefruit-sized; the hatchling ~0.5 m long). */
    @Override
    protected float babyFactor() {
        return 0.1F;
    }

    /** No arms to swipe with: the tail, the weight, the stomp. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.2F;
    }

    /** Herds of up to six (the La Flecha bonebed: six animals together). */
    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 40.0D;
    }

    @Override
    public double watchRange() {
        return 48.0D;                                         // (the head is ~10 blocks up)
    }

    /** True blocks per adult block for this animal now (hatchlings are tiny; the SCALE attribute). */
    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    private Vec3 along(float forward, float up) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float k = this.k();
        return new Vec3(this.getX() - Mth.sin(yaw) * forward * k, this.getY() + up * k, this.getZ() + Mth.cos(yaw) * forward * k);
    }

    private static boolean griefing(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    // =========================================================================== prey

    /** A hidden calf is all but invisible; otherwise the sauropods' rules (an adult only when weak or alone, to the biggest). */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isHidden() && predator.distanceTo(this) > 4.0D) return false;
        return super.isQuarryFor(predator);
    }

    /** A predator in sight: the herd's alarm - and an adult with calves about gives the alarm rumble. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (!this.isBaby() && IndominusConfig.patagoInfrasound() && this.rumbleCooldown < 600 && !this.calvesNear(32.0D).isEmpty()) {
            ModLog.info("{} sees {} near the calves - the ALARM RUMBLE", ModLog.who(this), ModLog.who(predator));
            this.rumble(false, 0.85F);
        }
    }

    // =========================================================================== hurt: the calf's cry, the guardians

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        if (attacker == null || this.isSameSpecies(attacker)) return result;
        if (this.isBaby() && this.calfCryCooldown <= 0) {                        // (its cry: the shared CHIRP)
            this.calfCryCooldown = 40;
            this.callGuardians(attacker);
        }
        return result;
    }

    /** A calf cries out: every adult within 64 blocks comes to fight what hurt it - the first with an alarm rumble. */
    private void callGuardians(LivingEntity attacker) {
        if (!IndominusConfig.patagoGuardianParents() || attacker instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        boolean first = true;
        int came = 0;
        for (Patagotitan p : this.level().getEntitiesOfClass(Patagotitan.class, this.getBoundingBox().inflate(64.0D, 24.0D, 64.0D),
                p -> p != this && this.isSameSpecies(p) && p.isAlive() && !p.isBaby())) {
            if (p.guardCooldown > 0 && p.getTarget() == attacker) continue;
            p.guardCooldown = 100;
            p.endMigration();
            p.engage(attacker, 2400);
            if (p.getTarget() == attacker) {
                came++;
                if (first && IndominusConfig.patagoInfrasound()) {
                    p.rumble(true, 0.8F);
                    first = false;
                }
            }
        }
        if (came > 0) ModLog.info("{} CRIES OUT - {} adults come to guard it from {}", ModLog.who(this), came, ModLog.who(attacker));
    }

    // =========================================================================== the infrasound call

    /** Client: how far through the infrasound rumble (0..1), or -1. */
    public float rumbleProgress(float pt) {
        return this.cRumbleT < 0 ? -1.0F : Mth.clamp((this.cRumbleT + pt) / RUMBLE_TICKS, 0.0F, 1.0F);
    }

    public boolean isRumbling() {
        return this.cRumbleT >= 0;
    }

    /**
     * The deep, ground-felt rumble. Played loud (heard ~190 blocks off), a ring of dust shaken off the ground round its
     * feet; unless it is itself an answer, its herd answers in turn and gathers to it, and every other sauropod that
     * hears it looks toward it and calls back.
     */
    public void rumble(boolean answer, float pitch) {
        if (this.level().isClientSide() || this.isBaby() || this.isDeadOrDying() || !IndominusConfig.patagoInfrasound()) return;
        this.rumbleCooldown = 2400 + this.random.nextInt(3600);
        this.entityData.set(DATA_RUMBLE, this.entityData.get(DATA_RUMBLE) + 1);
        this.playSound(this.infrasoundSound(), 12.0F, pitch);
        if (this.level() instanceof ServerLevel sl) {
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                double r = this.getBbWidth() * 0.5D + 2.0D;
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI * 2.0D / 24.0D;
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + Math.cos(a) * r, this.getY() + 0.1D,
                            this.getZ() + Math.sin(a) * r, 2, 0.3D, 0.0D, 0.3D, 0.05D);
                }
            }
        }
        if (this.getTarget() == null && this.getBehaviourState() == IndominusState.IDLE) this.getNavigation().stop();
        if (answer) return;
        double range = IndominusConfig.patagoInfrasoundRange();
        int herd = 0;
        int others = 0;
        for (SauropodDinosaur s : this.level().getEntitiesOfClass(SauropodDinosaur.class, this.getBoundingBox().inflate(range, 48.0D, range),
                s -> s != this && s.isAlive() && !s.isBaby())) {
            double d = s.distanceTo(this);
            if (d > range) continue;
            int delay = 30 + (int) (d / 4.0D) + this.random.nextInt(30);          // (the sound takes time to travel)
            if (s instanceof Patagotitan p && this.isSameSpecies(p)) {
                if (herd >= 10 || p.rumbleDelay >= 0) continue;
                herd++;
                p.rumbleDelay = delay;
                // the herd gathers to the caller (not when it is busy - and the trek has its own order)
                if (d > 40.0D && p.getTarget() == null && !p.isFleeing() && !p.isMigrating() && !p.isSleeping() && !this.isMigrating()) {
                    p.getNavigation().moveTo(this.getX(), this.getY(), this.getZ(), SPEED_WALK);
                }
            } else if (others < 12 && s.getTarget() == null && !s.isSleeping()) {
                others++;
                s.getLookControl().setLookAt(this.getX(), this.getEyeY(), this.getZ());
                this.answers.add(new Answer(s, this.level().getGameTime() + delay, this.position()));
            }
        }
        ModLog.info("{} gives the INFRASOUND CALL - {} of its kind and {} other sauropods hear it", ModLog.who(this), herd, others);
    }

    private void tickInfrasound() {
        if (this.rumbleCooldown > 0) this.rumbleCooldown--;
        if (this.calfCryCooldown > 0) this.calfCryCooldown--;
        if (this.guardCooldown > 0) this.guardCooldown--;
        if (this.rumbleDelay >= 0 && --this.rumbleDelay < 0) this.rumble(true, 0.85F + this.random.nextFloat() * 0.2F);
        // the other sauropods that heard it call back
        if (!this.answers.isEmpty()) {
            long now = this.level().getGameTime();
            this.answers.removeIf(a -> {
                if (a.at() > now) {
                    if (a.who().isAlive()) a.who().getLookControl().setLookAt(a.from().x, a.from().y + 8.0D, a.from().z);
                    return false;
                }
                if (a.who().isAlive() && a.who().getTarget() == null) a.who().sing(true, 0.9F + this.random.nextFloat() * 0.2F);
                return true;
            });
        }
        if (this.rumbleCooldown > 0 || this.isBaby() || !IndominusConfig.patagoInfrasound() || this.getTarget() != null || this.isSleeping()
                || this.getBehaviourState() != IndominusState.IDLE || this.isRearing()) {
            return;
        }
        long day = this.level().getDayTime() % 24000L;
        boolean twilight = day > 22500L || day < 1000L || day > 11500L && day < 13000L;
        if (this.random.nextInt(twilight ? 400 : 3600) == 0) this.rumble(false, 0.9F + this.random.nextFloat() * 0.1F);
    }

    // =========================================================================== herds on the move (side by side)

    public boolean isMigrating() {
        return this.level().isClientSide() ? this.entityData.get(DATA_MIGRATING) : this.migrateTicks > 0 && this.migrateTo != null;
    }

    private void joinMigration(Patagotitan leader, int slot, Vec3 to) {
        this.migrateLeader = leader;
        this.migrateSlot = slot;
        this.migrateTo = to;
        this.migrateTicks = MIGRATION_TICKS;
        this.migrateAge = 0;
        this.entityData.set(DATA_MIGRATING, true);
        if (this.getBehaviourState() == IndominusState.FEED || this.getBehaviourState() == IndominusState.DRINK) {
            this.setBehaviourState(IndominusState.IDLE);
        }
    }

    void endMigration() {
        if (this.migrateTo != null) ModLog.debug("{} ends its migration", ModLog.who(this));
        this.migrateTo = null;
        this.migrateLeader = null;
        this.migrateTicks = 0;
        this.entityData.set(DATA_MIGRATING, false);
        this.migrateCooldown = Math.max(this.migrateCooldown, 24000 + this.random.nextInt(24000));
    }

    /**
     * The leader sets off toward a far point: the adults fall in to either side of it (alternately left and right),
     * the calves behind the middle of the line - a broad front, not a column.
     */
    private void startMigration() {
        Vec3 dir = null;
        for (int i = 0; i < 8 && dir == null; i++) {
            double a = this.random.nextDouble() * Mth.TWO_PI;
            Vec3 d = new Vec3(Math.cos(a), 0.0D, Math.sin(a));
            if (this.level().hasChunkAt(BlockPos.containing(this.position().add(d.scale(24.0D))))) dir = d;
        }
        if (dir == null) {
            this.migrateCooldown = 2400;
            return;
        }
        List<Patagotitan> herd = this.level().getEntitiesOfClass(Patagotitan.class, this.getBoundingBox().inflate(56.0D, 16.0D, 56.0D),
                h -> h != this && this.isSameSpecies(h) && h.isAlive() && !h.isMigrating() && h.getTarget() == null && !h.isFleeing());
        herd.sort((p, q) -> Double.compare(p.distanceToSqr(this), q.distanceToSqr(this)));
        int adults = 0;
        for (Patagotitan h : herd) if (!h.isBaby()) adults++;
        if (adults == 0) {                                                        // (a herd, not a lone wanderer)
            this.migrateCooldown = 6000;
            return;
        }
        Vec3 to = this.position().add(dir.scale(128.0D + this.random.nextInt(128)));
        this.joinMigration(this, 0, to);
        int slot = 1;
        int calf = 0;
        for (Patagotitan h : herd) {
            if (h.isBaby()) h.joinMigration(this, -(++calf), to);                 // (negative slots: the calves, behind)
            else h.joinMigration(this, slot++, to);
        }
        ModLog.info("{} rumbles and leads the herd off on a MIGRATION toward {} - {} abreast, {} calves", ModLog.who(this), ModLog.pos(to),
                adults + 1, calf);
        this.rumble(false, 0.9F);
    }

    private void tickMigration() {
        if (this.migrateCooldown > 0) this.migrateCooldown--;
        if (this.isMigrating()) {
            if (++this.migrateAge > MIGRATION_TICKS * 3) {
                this.endMigration();
                return;
            }
            Patagotitan lead = this.migrateLeader;
            if (lead != this && (lead == null || !lead.isAlive() || !lead.isMigrating())) this.endMigration();
            return;
        }
        if (this.migrateCooldown > 0 || this.isBaby() || !IndominusConfig.patagoMigration() || this.getTarget() != null || this.isFleeing()
                || this.isSleeping() || this.getBehaviourState() != IndominusState.IDLE || this.getNestPos() != null || this.isRearing()
                || this.getHerdLeader() != null) {
            return;
        }
        this.startMigration();
    }

    /** Is a member of its herd far behind the line (the leader waits, and rumbles to gather it)? */
    private boolean straggler() {
        for (Patagotitan c : this.level().getEntitiesOfClass(Patagotitan.class, this.getBoundingBox().inflate(80.0D, 24.0D, 80.0D),
                c -> c != this && c.isAlive() && c.migrateLeader == this)) {
            if (c.distanceToSqr(this) > 44.0D * 44.0D) return true;
        }
        return false;
    }

    /**
     * The trek. The leader walks toward the far point in steps of ~20 blocks (waiting for stragglers and rumbling to
     * gather them, turning aside when it gets stuck, giving up where it can't go on); the others keep their place in the
     * line - to its side for an adult, behind the middle for a calf.
     */
    static final class MigrateGoal extends Goal {
        private final Patagotitan rex;
        private int repath;
        private int progressCheck;
        private double lastDist;
        private int stuck;
        private int waited;

        MigrateGoal(Patagotitan rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.rex.isMigrating() && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isRearing()
                    && !this.rex.isSleeping() && !this.rex.isActionLocked()
                    && (this.rex.getBehaviourState() == IndominusState.IDLE || this.rex.getBehaviourState() == IndominusState.ALERT);
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.repath = 0;
            this.progressCheck = 200;
            this.lastDist = Double.MAX_VALUE;
            this.stuck = 0;
            this.waited = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (--this.rex.migrateTicks <= 0) {
                this.rex.endMigration();
                return;
            }
            if (this.rex.migrateLeader == this.rex) this.lead();
            else this.keepPlace();
        }

        private void lead() {
            Vec3 to = this.rex.migrateTo;
            if (to == null) return;
            Vec3 here = this.rex.position();
            Vec3 flat = new Vec3(to.x - here.x, 0.0D, to.z - here.z);
            double dist = flat.length();
            if (dist < 12.0D) {
                ModLog.info("{} reaches the end of the trek - the herd settles", ModLog.who(this.rex));
                this.rex.rumble(false, 1.0F);
                this.rex.endMigration();
                return;
            }
            if (--this.progressCheck <= 0) {
                this.progressCheck = 200;
                if (dist > this.lastDist - 3.0D && ++this.stuck >= 2) {
                    if (this.stuck >= 5) {
                        ModLog.info("{} can't go on - the trek ends here", ModLog.who(this.rex));
                        this.rex.endMigration();
                        return;
                    }
                    double a = Math.atan2(flat.z, flat.x) + (this.rex.getRandom().nextBoolean() ? 1.0D : -1.0D) * (0.8D + this.rex.getRandom().nextDouble() * 0.8D);
                    this.rex.migrateTo = here.add(Math.cos(a) * dist, 0.0D, Math.sin(a) * dist);
                    ModLog.debug("{} turns aside on the trek", ModLog.who(this.rex));
                }
                this.lastDist = dist;
            }
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 40;
            if (this.waited < 600 && this.rex.straggler()) {                       // the line has strung out: wait, and call
                if (this.waited == 0 && this.rex.rumbleCooldown <= 1200) this.rex.rumble(false, 0.95F);
                this.waited += 40;
                this.rex.getNavigation().stop();
                this.progressCheck = 200;
                return;
            }
            this.waited = 0;
            Vec3 step = here.add(flat.scale(Math.min(dist, 20.0D) / dist));
            BlockPos bp = BlockPos.containing(step);
            if (!this.rex.level().hasChunkAt(bp)) {
                this.rex.endMigration();
                return;
            }
            int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bp.getX(), bp.getZ());
            if (!this.rex.getNavigation().moveTo(step.x, y, step.z, SPEED_WALK)) this.repath = 10;
        }

        /** Its place in the line: abreast of the leader (alternately right and left), or behind the middle (a calf). */
        private void keepPlace() {
            Patagotitan lead = this.rex.migrateLeader;
            Vec3 to = this.rex.migrateTo;
            if (lead == null || !lead.isAlive() || to == null) return;
            Vec3 fwd = new Vec3(to.x - lead.getX(), 0.0D, to.z - lead.getZ());
            fwd = fwd.lengthSqr() < 1.0E-4D ? new Vec3(0.0D, 0.0D, 1.0D) : fwd.normalize();
            Vec3 right = new Vec3(-fwd.z, 0.0D, fwd.x);
            Vec3 spot;
            int slot = this.rex.migrateSlot;
            if (slot > 0) {
                double side = (slot % 2 == 1 ? 1.0D : -1.0D) * ((slot + 1) / 2) * (lead.getBbWidth() + 7.0D);
                spot = lead.position().add(right.scale(side)).add(fwd.scale(-2.0D));
            } else {
                int c = -slot - 1;                                                   // calves: two by two behind the middle
                double side = (c % 2 == 0 ? 2.0D : -2.0D);
                spot = lead.position().add(right.scale(side)).add(fwd.scale(-(lead.getBbWidth() * 0.5D + 12.0D + (c / 2) * 3.0D)));
            }
            double d = this.rex.position().distanceToSqr(spot.x, this.rex.getY(), spot.z);
            if (d < 3.0D * 3.0D && lead.getNavigation().isDone()) {
                this.rex.getNavigation().stop();
                return;
            }
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 15;
            this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, d > 24.0D * 24.0D ? SPEED_TROT : SPEED_WALK);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    // =========================================================================== the young: kept to the forest

    /** Leaves overhead (within 12 blocks): the forest's canopy. */
    public boolean canopyAt(BlockPos pos) {
        BlockPos.MutableBlockPos m = pos.mutable();
        for (int i = 1; i <= 12; i++) {
            m.setY(pos.getY() + i);
            if (this.level().getBlockState(m).is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    /** Undergrowth round a hatchling's body: tall grass, ferns, bushes, leaves. */
    public boolean undergrowthAt(BlockPos pos) {
        BlockState at = this.level().getBlockState(pos);
        BlockState up = this.level().getBlockState(pos.above());
        return at.getBlock() instanceof BushBlock || at.is(BlockTags.LEAVES) || up.getBlock() instanceof BushBlock || up.is(BlockTags.LEAVES);
    }

    /** A hatchling keeping still under the trees or in the undergrowth. */
    public boolean isHidden() {
        return this.isBaby() && IndominusConfig.patagoHatchlingsHide() && this.isAlive()
                && this.getDeltaMovement().horizontalDistanceSqr() < 0.003D
                && (this.undergrowthAt(this.blockPosition()) || this.canopyAt(this.blockPosition()));
    }

    /** Hidden, it is very hard to see (in the undergrowth hardest of all; in the shade of the canopy less so). */
    @Override
    public double getVisibilityPercent(@Nullable Entity looker) {
        double v = super.getVisibilityPercent(looker);
        if (!this.isHidden()) return v;
        return v * (this.undergrowthAt(this.blockPosition()) ? 0.12D : 0.3D);
    }

    @Override
    public boolean isSteppingCarefully() {
        return this.isHidden() || super.isSteppingCarefully();
    }

    @Nullable
    private LivingEntity hunterNear(double range) {
        for (IndominusRex r : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(range, 6.0D, range),
                r -> r.isAlive() && !r.isHerbivore() && !r.isBaby())) {
            return r;
        }
        return null;
    }

    /** A spot in cover near it, away from the danger: undergrowth best, the canopy's shade next. */
    @Nullable
    private BlockPos findCover(int radius, @Nullable LivingEntity from) {
        BlockPos o = this.blockPosition();
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            int x = o.getX() + this.random.nextInt(radius * 2 + 1) - radius;
            int z = o.getZ() + this.random.nextInt(radius * 2 + 1) - radius;
            int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - o.getY()) > 3) continue;
            BlockPos p = new BlockPos(x, y, z);
            if (this.level().getBlockState(p).isSuffocating(this.level(), p)) continue;
            boolean brush = this.undergrowthAt(p);
            if (!brush && !this.canopyAt(p)) continue;
            double score = p.distSqr(o) + (brush ? 0.0D : 60.0D);
            if (from != null && from.distanceToSqr(Vec3.atCenterOf(p)) < from.distanceToSqr(this)) score += 400.0D;   // not toward it
            if (score < bestScore) {
                bestScore = score;
                best = p;
            }
        }
        return best;
    }

    /** A calf in danger runs for the thickest cover near it and freezes there until the danger is gone. */
    static final class HideGoal extends Goal {
        private final Patagotitan rex;
        @Nullable
        private BlockPos cover;
        private int ticks;
        private int cooldown;
        private int check;

        HideGoal(Patagotitan rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || !IndominusConfig.patagoHatchlingsHide() || this.rex.isSleeping()) return false;
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (--this.check > 0) return false;
            this.check = 10;
            if (!this.rex.isFleeing() && this.rex.hunterNear(20.0D) == null) return false;
            LivingEntity from = this.rex.getRunningFrom() != null ? this.rex.getRunningFrom() : this.rex.hunterNear(20.0D);
            this.cover = this.rex.undergrowthAt(this.rex.blockPosition()) ? this.rex.blockPosition() : this.rex.findCover(12, from);
            if (this.cover == null) this.cooldown = 60;
            return this.cover != null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            BlockPos c = this.cover;
            if (c != null && !c.equals(this.rex.blockPosition())) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, SPEED_RUN);
                ModLog.info("{} runs for the trees to hide", ModLog.who(this.rex));
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.cover != null && this.ticks < 600 && this.rex.isAlive() && this.rex.isBaby()
                    && (this.ticks < 80 || this.rex.isFleeing() || this.rex.hunterNear(24.0D) != null);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos c = this.cover;
            if (c == null) return;
            if (this.rex.blockPosition().distSqr(c) <= 1.0D || this.rex.undergrowthAt(this.rex.blockPosition()) && this.ticks > 10) {
                this.rex.getNavigation().stop();                          // in cover: freeze
                this.rex.setDeltaMovement(this.rex.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
            } else if (this.ticks % 20 == 0) {
                this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, SPEED_RUN);
            }
        }

        @Override
        public void stop() {
            this.cover = null;
            this.cooldown = 100;
        }
    }

    /** At peace, a calf drifts in under the trees now and then (the young kept to the forest). */
    static final class NurseryGoal extends Goal {
        private final Patagotitan rex;
        private int ticks;

        NurseryGoal(Patagotitan rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || !IndominusConfig.patagoHatchlingsHide() || this.rex.isSleeping() || this.rex.isMigrating()
                    || this.rex.hasFriend() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getRandom().nextInt(240) != 0) {
                return false;
            }
            if (this.rex.canopyAt(this.rex.blockPosition())) return false;
            BlockPos c = this.rex.findCover(14, null);
            if (c == null) return false;
            this.ticks = 0;
            return this.rex.getNavigation().moveTo(c.getX() + 0.5D, c.getY(), c.getZ() + 0.5D, SPEED_WALK);
        }

        @Override
        public boolean canContinueToUse() {
            return ++this.ticks < 200 && !this.rex.getNavigation().isDone() && this.rex.getBehaviourState() == IndominusState.IDLE;
        }
    }

    // =========================================================================== the tail swipe

    private double tailReach() {
        return (this.body().tailLength() + 2.0D) * this.k();
    }

    /** Within the sweep of the tail: behind it and to the sides, as far as the tail reaches. */
    @Override
    public boolean canWhip(LivingEntity target) {
        if (!target.isAlive() || target == this) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        if (dist > this.tailReach() || Math.abs(target.getY() - this.getY()) > 6.0D * this.k() + 1.0D) return false;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + 180.0F);
        if (Math.abs(diff) > (dist < 4.0D * this.k() ? 115.0F : 80.0F)) return false;
        return this.strikeClear(this.along(this.body().tailF(), this.body().tailU()), target);
    }

    /** The tail lands: everything it sweeps is sent flying; a big hunter staggers. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action != IndominusAction.TAIL_WHIP) {
            super.resolveAttack(action, target);
            return;
        }
        double reach = this.tailReach();
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach + 1.0D, 3.0D, reach + 1.0D),
                e -> e != this && e.isAlive() && (e == target || this.isHuntable(e))
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        boolean any = false;
        for (LivingEntity e : hits) {
            if (!this.canWhip(e)) continue;
            this.hurtOne(e, 1.0F, 1.5F);
            if (!e.isAlive()) continue;
            any = true;
            Vec3 side = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
            side = side.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : side.normalize();
            boolean big = e instanceof IndominusRex r && !r.isBaby() && r.getBbWidth() * r.getBbHeight() > 8.0F;
            double power = this.isBaby() ? 0.4D : !IndominusConfig.patagoTailSwipe() ? 0.8D : big ? 1.1D : 2.6D;
            e.push(side.x * power, big ? 0.25D : 0.4D + 0.25D * power, side.z * power);
            e.hurtMarked = true;
            if (big && IndominusConfig.patagoTailSwipe() && e instanceof IndominusRex r && !r.isHerbivore() && !r.isActionLocked()) {
                ModLog.info("{} STAGGERS - swept by the tail", ModLog.who(r));
                r.playAction(IndominusAction.STAGGER);
            } else {
                ModLog.info("{} TAIL SWIPE sends {} flying", ModLog.who(this), ModLog.who(e));
            }
        }
        if (any && this.level() instanceof ServerLevel sl) {
            Vec3 c = this.along(this.body().tailF() - this.body().tailLength() * 0.6F, this.body().tailU() * 0.7F);
            SoundEvent whoosh = VanillaSounds.get("entity.player.attack.knockback");
            if (whoosh != null) this.level().playSound(null, c.x, c.y, c.z, whoosh, this.getSoundSource(), 2.5F, 0.45F);
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 3, 1.5D, 0.5D, 1.5D, 0.0D);
        }
    }

    // =========================================================================== the titanic stomp

    /**
     * Coming down from the heave: the shared thud (dust, the jolt, the aimed stomp) - and, for the stomp, a shock through
     * the ground: every creature standing round about is knocked off its feet - thrown outward, slowed, hurt the more
     * the closer it stood; a big predator staggers.
     */
    @Override
    protected void thud(float strength, @Nullable LivingEntity aimed) {
        super.thud(strength, aimed);
        if (strength < 1.0F || this.isBaby() || !IndominusConfig.patagoTitanicStomp() || !(this.level() instanceof ServerLevel sl)) return;
        float k = this.k();
        Vec3 c = this.along(this.body().neckF() * 0.8F, 0.0F);
        double radius = 10.0D * k;
        int knocked = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius, 2.5D, radius),
                e -> e != this && e != aimed && e.isAlive() && !(e instanceof Patagotitan))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (e instanceof OwnableEntity o && o.getOwnerUUID() != null && e instanceof IndominusRex) continue;
            if (this.sparedBySplash(e)) continue;                                  // (its friend and their pets)
            if (!e.onGround() && e.getY() > this.getY() + 1.5D) continue;          // (in the air: it doesn't feel it)
            double dx = e.getX() - c.x;
            double dz = e.getZ() - c.z;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > radius) continue;
            float f = (float) (1.0D - d / radius);
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.25F + 1.15F * f);
            boolean big = e instanceof IndominusRex r && !r.isBaby() && r.getBbWidth() * r.getBbHeight() > 8.0F;
            if (e.hurt(this.damageSources().mobAttack(this), big ? damage * 0.6F : damage)) knocked++;
            Vec3 out = d < 0.01D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(dx / d, 0.0D, dz / d);
            double push = big ? 0.3D : 0.5D + 1.1D * f;
            e.push(out.x * push, big ? 0.15D : 0.35D + 0.35D * f, out.z * push);
            e.hurtMarked = true;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40 + (int) (60 * f), f > 0.5F ? 2 : 1), this);
            if (big && e instanceof IndominusRex r && !r.isActionLocked()) r.playAction(IndominusAction.STAGGER);
        }
        // the shock ring through the ground
        BlockState ground = this.level().getBlockState(BlockPos.containing(c.x, this.getY() - 0.5D, c.z));
        if (!ground.isAir()) {
            for (int ring = 1; ring <= 3; ring++) {
                double r = radius * ring / 3.0D;
                int n = 12 * ring;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2.0D / n;
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), c.x + Math.cos(a) * r, this.getY() + 0.2D,
                            c.z + Math.sin(a) * r, 3, 0.2D, 0.05D, 0.2D, 0.15D);
                }
            }
        }
        sl.sendParticles(ParticleTypes.EXPLOSION, c.x, this.getY() + 0.5D, c.z, 2, 1.0D, 0.1D, 1.0D, 0.0D);
        ModLog.info("{} TITANIC STOMP - {} creatures knocked off their feet", ModLog.who(this), knocked);
    }

    /** Crowded by attackers (two or more close round it), it heaves up and stomps - whichever side they come from. */
    private void tickCrowded() {
        if (++this.crowdCheck < 20) return;
        this.crowdCheck = 0;
        LivingEntity t = this.getTarget();
        if (t == null || this.isBaby() || this.isRearing() || !IndominusConfig.patagoTitanicStomp() || !IndominusConfig.sauropodRearing()) return;
        double r = 8.0D * this.k();
        int close = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 2.0D, r),
                e -> e != this && e.isAlive() && (e == t || this.isHuntable(e))).size();
        if (close >= 2 && this.beginRear(RearMode.STRIKE, t, 4)) {
            ModLog.info("{} is crowded by {} attackers - heaves up to STOMP", ModLog.who(this), close);
        }
    }

    // =========================================================================== earth-shaking footsteps

    /** Client, on each footfall of an adult: the ground shakes - dust at its feet, the camera of anyone close by trembles. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        if (this.level().isClientSide() && !this.isBaby() && IndominusConfig.patagoGroundShake()) {
            SauropodDinosaur.thudListener.accept(this, 0.35F + 0.35F * strength);
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                double r = this.getBbWidth() * 0.55D;
                for (int i = 0; i < 12; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + Math.cos(a) * r,
                            this.getY() + 0.1D, this.getZ() + Math.sin(a) * r, (this.random.nextDouble() - 0.5D) * 0.2D, 0.15D,
                            (this.random.nextDouble() - 0.5D) * 0.2D);
                }
            }
        }
        return this.footstepSound();
    }

    /** Is this a small creature that scatters from the shaking ground (not a pet, not one of its own)? */
    private boolean scatters(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof Player || e instanceof OwnableEntity o && o.getOwnerUUID() != null) return false;
        if (e instanceof IndominusRex r) {
            if (r.isSameSpecies(this) || r instanceof SauropodDinosaur && !r.isBaby()) return false;
            return r.isBaby() || r.isSmallDinosaur() || r instanceof HerbivoreDinosaur h && h.smallSpecies();
        }
        return e instanceof Animal && e.getBbWidth() * e.getBbHeight() < 1.3F;
    }

    /** Server: small animals round about scatter out of its way as the ground shakes under its steps. */
    private void tickTremor() {
        if (this.isBaby() || ++this.tremorTimer < 12) return;
        this.tremorTimer = 0;
        if (!IndominusConfig.patagoGroundShake() || this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D || !this.onGround()) return;
        double r = 14.0D * this.k();
        int n = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 3.0D, r), this::scatters)) {
            if (n++ >= 12) break;
            if (e instanceof IndominusRex rex) {
                rex.fleeFrom(this, 60);
            } else if (e instanceof PathfinderMob mob && (mob.getNavigation().isDone() || this.random.nextInt(3) == 0)) {
                Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 5, this.position());
                if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.6D);
            }
        }
    }

    // =========================================================================== through the forest

    /**
     * Walking through the trees: the leaves in front of its whole body are torn away and a tree (a single trunk no
     * taller than ten logs) in its way is pushed over (mobGriefing).
     */
    private void tickBulldoze() {
        if (this.treeCooldown > 0) this.treeCooldown--;
        if (this.isBaby() || ++this.bulldozeTimer < 6) return;
        this.bulldozeTimer = 0;
        if (!IndominusConfig.patagoForestTrampling() || !griefing(this.level())) return;
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D
                || this.getNavigation() instanceof SauropodNavigation nav && nav.isSteeringDirect() || !this.getNavigation().isDone();
        if (!moving) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw)).scale(1.8D);
        AABB box = this.getBoundingBox().move(ahead).deflate(0.3D, 0.0D, 0.3D).setMinY(this.getY() + 1.0D);
        int leaves = 0;
        BlockPos trunk = null;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX),
                Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState st = this.level().getBlockState(pos);
            if (st.is(BlockTags.LEAVES) && leaves < 28) {
                if (this.level().destroyBlock(pos.immutable(), this.random.nextInt(5) == 0, this)) leaves++;
            } else if (trunk == null && st.is(BlockTags.LOGS) && this.treeCooldown <= 0) {
                trunk = pos.immutable();
            }
        }
        if (trunk != null) this.pushOverTree(trunk);
    }

    /** A single trunk no taller than ten logs, standing near its feet: down it goes, log by log (the logs drop). */
    private void pushOverTree(BlockPos hit) {
        Level level = this.level();
        BlockPos base = hit;
        int guard = 0;
        while (level.getBlockState(base.below()).is(BlockTags.LOGS) && guard++ < 20) base = base.below();
        if (base.getY() < this.getBlockY() - 2 || base.getY() > this.getBlockY() + 2) return;   // (not a tree it stands among)
        BlockPos top = hit;
        guard = 0;
        while (level.getBlockState(top.above()).is(BlockTags.LOGS) && guard++ < 20) top = top.above();
        int height = top.getY() - base.getY() + 1;
        if (height > 10) {
            this.treeCooldown = 40;
            return;                                                              // a giant tree: it walks round
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(base.relative(d)).is(BlockTags.LOGS)) {
                this.treeCooldown = 40;
                return;                                                          // a thick (2x2) trunk
            }
        }
        this.treeCooldown = 24;
        for (BlockPos p = top; p.getY() >= base.getY(); p = p.below()) level.destroyBlock(p, true, this);
        SoundEvent crash = VanillaSounds.get("entity.zombie.break_wooden_door");
        if (crash != null) level.playSound(null, base, crash, this.getSoundSource(), 1.8F, 0.45F);
        ModLog.info("{} PUSHES OVER a tree ({} logs) at {}", ModLog.who(this), height, base.toShortString());
    }

    // =========================================================================== a long-lived giant

    private void tickLongLived() {
        if (this.isBaby() || !IndominusConfig.patagoLongLived() || this.tickCount % 100 != 0 || this.getTarget() != null) return;
        if (this.getHealth() < this.getMaxHealth() && this.tickCount - this.getLastHurtByMobTimestamp() > 400) this.heal(1.0F);
    }

    // =========================================================================== goals & ticking

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new HideGoal(this));
        this.goalSelector.addGoal(5, new MigrateGoal(this));
        this.goalSelector.addGoal(7, new NurseryGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickInfrasound();
        this.tickMigration();
        this.tickTremor();
        this.tickBulldoze();
        this.tickCrowded();
        this.tickLongLived();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            int seq = this.entityData.get(DATA_RUMBLE);
            if (seq != this.cRumbleSeq) {
                if (this.tickCount > 5) {
                    this.cRumbleT = 0;
                    SauropodDinosaur.thudListener.accept(this, 0.3F);           // the ground trembles with the rumble
                }
                this.cRumbleSeq = seq;
            } else if (this.cRumbleT >= 0 && ++this.cRumbleT > RUMBLE_TICKS) {
                this.cRumbleT = -1;
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RumbleCooldown", this.rumbleCooldown);
        tag.putInt("MigrateCooldown", this.migrateCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RumbleCooldown")) this.rumbleCooldown = tag.getInt("RumbleCooldown");
        if (tag.contains("MigrateCooldown")) this.migrateCooldown = tag.getInt("MigrateCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.patagoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.patagoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.patagoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.patagoArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Patagotitan other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PATAGOTITAN_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Patagotitan baby = ModEntities.PATAGOTITAN.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Patagotitan p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkPatagotitanSpawnRules(EntityType<Patagotitan> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Patagotitan recordings)

    /** The infrasound call (a cousin built on it has its own). */
    protected SoundEvent infrasoundSound() {
        return ModSounds.PATAGO_INFRASOUND.get();
    }

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.PATAGO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.PATAGO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.PATAGO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.PATAGO_STEP.get();
            case CHIRP -> ModSounds.PATAGO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 5.0F;
            case HISS, SNARL, RUMBLE -> 2.6F;
            default -> super.volumeFor(action);
        };
    }

    /** A bellow, not a predator's roar: it doesn't freeze players. */
    @Override
    protected boolean roarShakesPlayers() {
        return false;
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.PATAGO_RUMBLE.get();
    }

    @Override
    protected float softAmbientShare() {
        return 0.5F;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.PATAGO_CALF.get() : ModSounds.PATAGO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PATAGO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 3.4F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PATAGO_STEP.get();
    }

    /** The heaviest footfalls in the mod. */
    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 2.2F;
    }
}
