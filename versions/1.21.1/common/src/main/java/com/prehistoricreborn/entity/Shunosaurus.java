package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.ShunosaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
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
 * Shunosaurus lii - the club-tailed sauropod of the Middle Jurassic Lower Shaximiao Formation (Dashanpu, Zigong, Sichuan,
 * China; ~170-160 million years ago): a small early eusauropod, ~10 m and ~3 t, one of the best-known sauropods (dozens of
 * skeletons, some complete with the skull) and the first found with a TAIL CLUB - a knob of fused tail vertebrae armed
 * with two pairs of short spikes. It appears in Jurassic World Evolution 2. Built on its cousin the Camarasaurus
 * ({@link Camarasaurus}): spoon teeth and a tough diet, the migration in a column, the vocal herd, hatchlings hiding in
 * the undergrowth, the calf ring and the rear-up stomp all come with it (and follow the Camarasaurus' config switches).
 * Its own - the club, after the Ankylosaurus' and the Ankylodocus' club fighting:
 * <ul>
 *   <li><b>The spiked tail club</b>: what the club strikes is crushed and torn - a heavy blow, a BROKEN BONE (each blow
 *       deepens it) and bleeding from the spikes; a big predator struck on the leg STAGGERS. The thick of the tail only
 *       shoves.</li>
 *   <li><b>The club stance</b>: an enemy coming at it is met side-on, the tail swung round toward it, not head-on.</li>
 *   <li><b>The warning swing</b>: a predator prowling round the herd sees the club swung through the air - an ordinary
 *       one often thinks better of it (not a starving one, never a lab hybrid).</li>
 *   <li><b>The club contest</b>: now and then two adult males stand tail to tail and knock their clubs together in turn
 *       until one gives up and walks off (no real wounds).</li>
 *   <li>Four colour schemes: Evolution (the park game), Dashanpu, Bamboo and Zigong (after the lantern dinosaurs of the
 *       Zigong festival); a calf takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches it.</li>
 * </ul>
 */
public class Shunosaurus extends Camarasaurus {

    /** Renderer scale: ~11 blocks from the nose to the club, the hips ~2 blocks up, the head carried ~4 up. */
    public static final float SHUNO_MODEL_SCALE = 0.95F;
    public static final String[] VARIANT_NAMES = {"evolution", "dashanpu", "bamboo", "zigong"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale (tools/model_generator/geometry_shunosaurus.py), the club at the tail's end. */
    private static final SauropodBody BODY = new SauropodBody(1.27F, 2.94F, 4.1F, 4.2F, 3.85F, 3.6F, 5.0F,
            -0.95F, 2.05F, -1.55F, 2.28F, 4.56F, 1.07F, 0.9F, 0.6F, 0.9F, 0.5F);
    /** Where the club strikes: beyond this share of the tail's reach. */
    private static final float CLUB_FROM = 0.62F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/shunosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/shunosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the warning swing, the stance
    private int warnCooldown;
    private boolean swingWarns;
    private boolean squaring;
    // ---- the club contest
    @Nullable
    private Shunosaurus rival;
    private int contestTicks;
    private int contestCooldown = 3000;
    private int contestHits;
    private boolean contestSwing;

    public Shunosaurus(EntityType<? extends Shunosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createShunosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 130.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Shunosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.rival != null) return name + " (club contest)";
        if (this.squaring) return name + " (club ready)";
        return this.isRearing() ? name + " (reared up)" : name;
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
        return SHUNO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling: bigger next to its small parent than a Camarasaurus calf. */
    @Override
    protected float babyFactor() {
        return 0.2F;
    }

    /** Its neck is carried up at ~30 degrees (lower than the Camarasaurus'): a little less bend takes the head down. */
    @Override
    public float neckDownBend() {
        return 1.8F;
    }

    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    private Vec3 along(float forward, float up) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float k = this.k();
        return new Vec3(this.getX() - Mth.sin(yaw) * forward * k, this.getY() + up * k, this.getZ() + Mth.cos(yaw) * forward * k);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return ShunosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return ShunosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return ShunosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return ShunosaurusConfig.armor();
    }

    // =========================================================================== the spiked tail club

    private double clubReach() {
        return (BODY.tailLength() + 1.8D) * this.k();
    }

    /** Within the sweep of the tail: behind it and to the sides, as far as the club reaches. */
    @Override
    public boolean canWhip(LivingEntity target) {
        if (!target.isAlive() || target == this) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        if (dist > this.clubReach() || Math.abs(target.getY() - this.getY()) > 3.5D * this.k() + 1.0D) return false;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + 180.0F);
        if (Math.abs(diff) > (dist < 2.0D * this.k() ? 115.0F : 90.0F)) return false;
        return this.strikeClear(this.along(BODY.tailF(), BODY.tailU()), target);
    }

    /** The tail lands: the club crushes and tears what it strikes; the thick of the tail shoves. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action != IndominusAction.TAIL_WHIP) {
            super.resolveAttack(action, target);
            return;
        }
        double reach = this.clubReach();
        boolean contest = this.contestSwing;
        this.contestSwing = false;
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach + 1.0D, 3.0D, reach + 1.0D),
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        boolean any = false;
        for (LivingEntity e : hits) {
            if (!this.canWhip(e)) continue;
            if (contest) {                                                      // the contest: a knock of the clubs, no wound
                if (e != this.rival) continue;
                any = true;
                Vec3 out = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ()).normalize();
                e.push(out.x * 0.3D, 0.05D, out.z * 0.3D);
                e.hurtMarked = true;
                this.contestHits++;
                continue;
            }
            if (e != target && !this.isHuntable(e) || this.isSameSpecies(e) || this.sparedBySplash(e)) continue;
            any = true;
            double d = Math.sqrt(e.distanceToSqr(this.getX(), e.getY(), this.getZ())) - e.getBbWidth() * 0.5D;
            if (!this.isBaby() && d > reach * CLUB_FROM && ShunosaurusConfig.spikedClub()) this.clubHit(e);
            else {
                ModLog.info("{} TAIL SWEEP shoves {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 0.8F, 1.6F);
            }
        }
        if (any || contest) {
            Vec3 c = this.along(BODY.tailF() - BODY.tailLength(), BODY.tailTipU());
            this.level().playSound(null, c.x, c.y, c.z, ModSounds.SHUNO_CLUB.get(), SoundSource.NEUTRAL, contest ? 2.0F : 2.6F,
                    0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /** The club lands: crushed and torn - a broken bone, bleeding; a big predator struck on the leg staggers. */
    private void clubHit(LivingEntity e) {
        ModLog.info("{} TAIL CLUB hits {}", ModLog.who(this), ModLog.who(e));
        float before = e.getHealth() + e.getAbsorptionAmount();
        this.hurtOne(e, 1.9F, 2.2F);
        if (e.isAlive() && e.getHealth() + e.getAbsorptionAmount() >= before) return;
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.25D);
        }
        if (!e.isAlive()) return;
        MobEffectInstance old = e.getEffect(ModEffects.BROKEN_BONE.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        e.addEffect(new MobEffectInstance(ModEffects.BROKEN_BONE.delegate(), 240 + 80 * lvl, lvl), this);
        e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100, 0), this);     // torn on the spikes
        if (e instanceof IndominusRex big && !big.isHerbivore() && !big.isBaby() && !big.isActionLocked()) {
            ModLog.info("{} STAGGERS - its leg struck by the club", ModLog.who(big));
            big.playAction(IndominusAction.STAGGER);
        }
    }

    // =========================================================================== the club stance

    /** Facing an enemy up close: it turns side-on, its tail toward it, ready to swing the club. */
    private void tickStance() {
        this.squaring = false;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || this.isBaby() || !ShunosaurusConfig.clubStance() || this.isRearing() || this.isActionLocked()
                || this.rival != null) {
            return;
        }
        double d = this.distanceTo(t);
        if (d > this.clubReach() * 1.4D + 2.0D || d < 2.5D * this.k() || this.canWhip(t)) return;
        this.squaring = true;
        this.getNavigation().stop();
        // face away from it, a little to the side: the tail swings round toward it
        Vec3 away = new Vec3(this.getX() - t.getX(), 0.0D, this.getZ() - t.getZ()).normalize();
        double a = ((this.getId() & 1) == 0 ? 1 : -1) * 0.6D;
        double ax = away.x * Math.cos(a) - away.z * Math.sin(a);
        double az = away.x * Math.sin(a) + away.z * Math.cos(a);
        this.turnBodyToward(this.getX() + ax, this.getZ() + az, 12.0F);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
    }

    // =========================================================================== the warning swing

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isBaby() || this.warnCooldown > 0 || this.getTarget() != null || this.isFleeing() || this.isActionLocked()
                || !ShunosaurusConfig.warningSwing() || this.isRearing()) {
            return;
        }
        this.warnCooldown = 300 + this.random.nextInt(200);
        this.swingWarns = true;
        ModLog.info("{} swings its club in the air at {} - a WARNING", ModLog.who(this), ModLog.who(predator));
        this.playAction(IndominusAction.TAIL_WHIP);
    }

    private void deter() {
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(28.0D, 8.0D, 28.0D),
                p -> p.isAlive() && !p.isHerbivore() && !p.isBaby() && !p.killsOnSight())) {
            LivingEntity quarry = p.getTarget();
            boolean herd = quarry instanceof HerbivoreDinosaur h && this.isSameSpecies(h);
            if (quarry != null && !herd) continue;
            if (this.random.nextFloat() < (p.isHungry() ? 0.3F : 0.7F)) {
                ModLog.info("{} is DETERRED by {}'s club", ModLog.who(p), ModLog.who(this));
                if (quarry != null) {
                    p.setTarget(null);
                    p.ignoreTarget(quarry, 600);
                }
                p.ignoreTarget(this, 600);
            }
        }
    }

    // =========================================================================== the club contest

    public boolean isContesting() {
        return this.rival != null;
    }

    private void tickContest() {
        if (this.contestCooldown > 0) this.contestCooldown--;
        Shunosaurus r = this.rival;
        if (r == null) {
            if (this.contestCooldown > 0 || this.isBaby() || this.isFemale() || this.getTarget() != null || !ShunosaurusConfig.clubContest()
                    || this.getBehaviourState() != IndominusState.IDLE || this.isMigrating() || this.random.nextInt(600) != 0
                    || this.getHealth() < this.getMaxHealth() * 0.7F) {
                return;
            }
            for (Shunosaurus o : this.level().getEntitiesOfClass(Shunosaurus.class, this.getBoundingBox().inflate(16.0D),
                    o -> o != this && this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && !o.isFemale() && o.rival == null
                            && o.contestCooldown <= 0 && o.getTarget() == null && o.getBehaviourState() == IndominusState.IDLE)) {
                ModLog.info("{} and {} square up for a CLUB CONTEST", ModLog.who(this), ModLog.who(o));
                this.rival = o;
                o.rival = this;
                this.contestTicks = o.contestTicks = 0;
                this.contestHits = o.contestHits = 0;
                return;
            }
            return;
        }
        if (!r.isAlive() || r.rival != this || this.getTarget() != null || ++this.contestTicks > 900 || this.isInWater()) {
            this.endContest(null);
            return;
        }
        this.claimState();
        // tail to tail, a club's reach apart
        double d = this.distanceTo(r);
        double want = this.clubReach() * 0.85D;
        if (d > want + 3.0D) {
            this.getNavigation().moveTo(r, 0.8D);
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(this.getX() * 2.0D - r.getX(), this.getZ() * 2.0D - r.getZ(), 8.0F);
        boolean myTurn = (this.contestTicks / 40) % 2 == (this.getId() < r.getId() ? 0 : 1);
        if (myTurn && this.contestTicks % 40 == 8 && !this.isActionLocked()) {
            this.contestSwing = true;
            this.playAction(IndominusAction.TAIL_WHIP);
        }
        if (this.contestHits + r.contestHits >= 6 + this.random.nextInt(3) && this.getId() < r.getId()) {
            boolean iWin = this.contestHits > r.contestHits || this.contestHits == r.contestHits && this.getHealth() >= r.getHealth();
            this.endContest(iWin ? this : r);
        }
    }

    private void endContest(@Nullable Shunosaurus winner) {
        Shunosaurus r = this.rival;
        this.rival = null;
        this.contestCooldown = 3600 + this.random.nextInt(2400);
        if (r != null && r.rival == this) {
            r.rival = null;
            r.contestCooldown = 3600 + r.random.nextInt(2400);
        }
        if (winner == null) return;
        Shunosaurus loser = winner == this ? r : this;
        ModLog.info("{} wins the club contest{}", ModLog.who(winner), loser != null ? " against " + ModLog.who(loser) : "");
        winner.playAction(IndominusAction.ROAR);
        if (loser != null) {
            float yaw = loser.yBodyRot * Mth.DEG_TO_RAD;
            loser.getNavigation().moveTo(loser.getX() - Mth.sin(yaw) * 12.0D, loser.getY(), loser.getZ() + Mth.cos(yaw) * 12.0D, 0.8D);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.warnCooldown > 0) this.warnCooldown--;
        // the warning swing's hit frame has passed: the predators round about think again
        if (this.swingWarns && !this.isActionLocked()) {
            this.swingWarns = false;
            this.deter();
        }
        this.tickStance();
        this.tickContest();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.rival != null && source.getEntity() != null && source.getEntity() != this.rival) this.endContest(null);
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ContestCooldown", this.contestCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ContestCooldown")) this.contestCooldown = tag.getInt("ContestCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.squaring) data.putBoolean("ShunoStance", true);
        if (this.rival != null) data.putBoolean("ShunoContest", true);
        if (this.isMigrating()) data.putBoolean("ShunoTrek", true);
        if (this.isHidden()) data.putBoolean("ShunoHiding", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.shunosaurus.colours",
                Component.translatable("variant.prehistoricreborn.shunosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("ShunoStance")) lines.add(Component.translatable("jade.prehistoricreborn.shunosaurus.stance").withStyle(ChatFormatting.RED));
        if (data.getBoolean("ShunoContest")) lines.add(Component.translatable("jade.prehistoricreborn.shunosaurus.contest").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("ShunoTrek")) lines.add(Component.translatable("jade.prehistoricreborn.shunosaurus.migrating").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("ShunoHiding")) lines.add(Component.translatable("jade.prehistoricreborn.shunosaurus.hiding").withStyle(ChatFormatting.DARK_GREEN));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Shunosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SHUNOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Shunosaurus baby = ModEntities.SHUNOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Shunosaurus s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkShunosaurusSpawnRules(EntityType<Shunosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (from the Camarasaurus' recordings, higher)

    @Override
    protected SoundEvent calfSound() {
        return ModSounds.SHUNO_CALF.get();
    }

    @Override
    protected SoundEvent contactSound() {
        return ModSounds.SHUNO_CONTACT.get();
    }

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.SHUNO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.SHUNO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.SHUNO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.SHUNO_STEP.get();
            case CHIRP -> ModSounds.SHUNO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_CONTACT.get();
            default -> super.soundFor(action);
        };
    }

    /** (No low rumble of its own: its ambient call, rationed.) */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return null;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.SHUNO_CALF.get() : ModSounds.SHUNO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SHUNO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.7F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SHUNO_STEP.get();
    }
}
