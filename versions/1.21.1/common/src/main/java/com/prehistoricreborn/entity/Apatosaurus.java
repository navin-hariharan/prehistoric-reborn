package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import java.util.List;

/**
 * Apatosaurus louisae / ajax - the "deceptive lizard", the whip-tailed sauropod of Jurassic World's Gyrosphere valley,
 * built on the shared sauropod body ({@link SauropodDinosaur}) and the herbivore brain. At the true scale: ~23 blocks
 * from the nose to the tip of the whip, the hips ~4.5 blocks up, the head carried ~7 blocks up on a massive neck held
 * out in front. Its own:
 * <ul>
 *   <li><b>The whip crack</b> (real life: the thin end of a diplodocid tail could likely move faster than sound, like a
 *       bullwhip): its tail swing ends in a supersonic CRACK - a bang and a shockwave that throws everything in the sweep
 *       back, and leaves players close to it dazed. It also cracks it in the air as a WARNING at predators that come
 *       near the herd: smaller hunters back off.</li>
 *   <li><b>The herd mourns</b> (Jurassic World: the Apatosaurus herd the Indominus killed, and the dying one Owen and
 *       Claire comforted): when one dies, the others gather round where it fell, lower their heads to it and low-call
 *       over it for a while.</li>
 *   <li><b>Comforting the wounded</b>: a badly hurt adult can be stroked (empty hand) - it calms, rumbles, and its
 *       strength slowly comes back.</li>
 *   <li><b>The stampede</b> (Fallen Kingdom: the herd fleeing the eruption of Mount Sibo): fire, lava and explosions
 *       panic the herd - it runs together, away from it, trampling whatever smaller is in the way.</li>
 *   <li><b>Calves in the middle</b> (the Camp Cretaceous herd): on the move the calves keep to the heart of the herd,
 *       and when a predator comes the adults ring them ({@link CalfRing}).</li>
 *   <li><b>Grazes low to mid height</b>: the neck is held out more than up - it crops ferns, grass and bushes and the
 *       lower leaves (it can't browse the tree tops like a Brachiosaurus); <b>ground-shaking footsteps</b>: the camera
 *       trembles as an adult walks past.</li>
 *   <li>Peaceful, fights back: the tail crack and, up close in front, the rear-up stomp. Four colour schemes:
 *       Jurassic World (the films), Morrison, Louisae and Floodplain; a calf takes a parent's.</li>
 * </ul>
 */
public class Apatosaurus extends SauropodDinosaur implements CalfRing.Holder {

    /** Renderer scale (the sauropods' true scale): ~23 blocks from the nose to the tip of the whip. */
    public static final float APATO_MODEL_SCALE = 1.85F;
    public static final String[] VARIANT_NAMES = {"jurassic_world", "morrison", "louisae", "floodplain"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_apatosaurus.py and
     * the SauropodHarness's head positions).
     */
    private static final SauropodBody BODY = new SauropodBody(3.4F, 4.7F, 9.3F, 7.2F, 6.5F, 8.1F, 9.0F,
            -2.7F, 4.45F, -3.9F, 5.1F, 8.0F, 1.7F, 2.4F, 1.6F, 2.2F, 0.55F);
    /** How far behind it the whip reaches (adult blocks) - where the crack goes off. */
    private static final double WHIP_REACH = 11.0D;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/apatosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/apatosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private CalfRing ring;
    // ---- the warning crack
    private int warnCrackCooldown = 100;
    private int crackDelay = -1;
    // ---- mourning
    @Nullable
    private Vec3 mournAt;
    private int mournTicks;
    // ---- the stampede
    private int stampedeTicks;
    private Vec3 stampedeFrom = Vec3.ZERO;
    private int fireScan = 40;
    private int trampleCooldown;
    // ---- comforting the wounded
    private int comfortCooldown;

    public Apatosaurus(EntityType<? extends Apatosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 110;
    }

    public static AttributeSupplier.Builder createApatosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 280.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 15.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Apatosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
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
        return APATO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** No arms to swipe with: it fights with its tail and its weight. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.2F;
    }

    /** It crops ferns, grass, bushes and the lower leaves: the neck is held out more than up. */
    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** Leaves up to its head's highest reach standing - it doesn't rear up to browse the tree tops. */
    @Override
    public int browseReach() {
        return Math.max(1, Mth.floor(BODY.highU() * (this.isBaby() ? this.babyFactor() : 1.0F)));
    }

    /**
     * The model's neck reach: its head is carried much lower than a Brachiosaurus', so the shared full bend down would
     * push the head into the ground - it bends a little less to reach it (the hitboxes use the body plan's lowF).
     */
    @Override
    public float neckReach(float pt) {
        float r = super.neckReach(pt);
        return r < 0.0F ? r * 0.8F : r;
    }

    @Override
    public int maxHerdSize() {
        return 10;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.apatoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.apatoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.apatoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.apatoArmor();
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new StampedeGoal(this));
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(5, new MournGoal(this));
        this.goalSelector.addGoal(5, new CalfMiddleGoal(this));
    }

    // =========================================================================== the whip crack

    /** The tail swing lands: the whip goes supersonic - CRACK. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.TAIL_WHIP) {
            if (this.isBaby() || !IndominusConfig.apatoTailCrack()) {
                super.resolveAttack(action, target);
                return;
            }
            this.crack(target, true);
            return;
        }
        super.resolveAttack(action, target);
    }

    /** Where the whip's tip is when it cracks: behind it, swung out toward this target (or straight behind). */
    private Vec3 crackPoint(@Nullable LivingEntity toward) {
        float s = this.sizeScale() / MODEL_SCALE;
        double reach = WHIP_REACH * s;
        Vec3 dir;
        if (toward != null) {
            dir = new Vec3(toward.getX() - this.getX(), 0.0D, toward.getZ() - this.getZ());
            double d = dir.length();
            if (d > 1.0E-3D) {
                reach = Mth.clamp(d, 3.0D * s, reach);
                dir = dir.scale(1.0D / d);
            } else {
                dir = null;
            }
        } else {
            dir = null;
        }
        if (dir == null) {
            float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
            dir = new Vec3(Mth.sin(yaw), 0.0D, -Mth.cos(yaw));           // (straight behind)
        }
        return this.position().add(dir.scale(reach)).add(0.0D, BODY.tailTipU() * s + 0.8D, 0.0D);
    }

    /**
     * The crack: a bang heard far off, a puff of shock at the whip's tip. A real blow (attack) hurts what it was aimed at
     * and throws everything in the sweep back; anyone close to it is left dazed. A warning crack hurts nothing - but
     * the smaller hunters near it back off.
     */
    public void crack(@Nullable LivingEntity aimed, boolean attack) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 p = this.crackPoint(aimed);
        ModLog.info("{} CRACKS its whip tail{}{}", ModLog.who(this), attack ? " at " : " (a warning)", attack ? ModLog.who(aimed) : "");
        SoundEvent bang = VanillaSounds.get("entity.lightning_bolt.impact");
        if (bang != null) sl.playSound(null, p.x, p.y, p.z, bang, this.getSoundSource(), 3.0F, 1.7F + this.random.nextFloat() * 0.2F);
        SoundEvent pop = VanillaSounds.get("entity.firework_rocket.blast");
        if (pop != null) sl.playSound(null, p.x, p.y, p.z, pop, this.getSoundSource(), 3.0F, 0.55F);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 3, 0.6D, 0.2D, 0.6D, 0.0D);
        sl.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 10, 0.3D, 0.3D, 0.3D, 0.08D);
        double wave = 4.5D * s;
        AABB area = new AABB(p, p).inflate(wave, 3.0D, wave);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, area.inflate(4.0D),
                e -> e != this && e.isAlive() && !(e instanceof Apatosaurus) && !(e instanceof Player pl && (pl.isCreative() || pl.isSpectator())))) {
            double d = e.position().distanceTo(p);
            if (e instanceof Player pl && d < 9.0D) {                        // the bang right by your ear
                pl.addEffect(new MobEffectInstance(MobEffects.CONFUSION, attack ? 100 : 60, 0), this);
            }
            if (!attack) {
                if (d < wave + 6.0D && e instanceof IndominusRex r && !r.isHerbivore() && !r.killsOnSight() && !r.isBaby()
                        && r.getBbWidth() < this.getBbWidth() * 0.75F && r.getTarget() == null) {
                    ModLog.info("{} backs off from the crack", ModLog.who(r));
                    r.beginSubmit(this, 60, true);                        // the warning works on the smaller hunters
                }
                continue;
            }
            if (d > wave + e.getBbWidth() * 0.5D || this.isFriend(e)) continue;
            if (e != aimed && !this.isHuntable(e)) continue;
            this.hurtOne(e, e == aimed ? 1.0F : 0.6F, 3.0F);
            if (e.isAlive()) {
                Vec3 away = e.position().subtract(p).multiply(1.0D, 0.0D, 1.0D);
                away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
                double k = 1.2D * (1.0D - Math.min(1.0D, d / (wave + 1.0D))) + 0.4D;
                e.push(away.x * k, 0.45D, away.z * k);
                e.hurtMarked = true;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
            }
        }
    }

    /** A crack in the air at a predator coming near the herd (not too often). */
    private void warnCrack(LivingEntity predator) {
        if (this.isBaby() || !IndominusConfig.apatoTailCrack() || this.warnCrackCooldown > 0 || this.isActionLocked()
                || this.isRearing() || this.isAttacking() || this.distanceToSqr(predator) > 32.0D * 32.0D) return;
        this.warnCrackCooldown = 240 + this.random.nextInt(160);
        this.playAction(IndominusAction.TAIL_WHIP);
        this.crackDelay = IndominusAction.TAIL_WHIP.hitTick > 0 ? IndominusAction.TAIL_WHIP.hitTick : 11;
        this.warnTarget = predator;
    }

    @Nullable
    private LivingEntity warnTarget;

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.apatoCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
        this.warnCrack(predator);
    }

    /** Facing a predator that keeps its distance: in the ring if there are calves, and a warning crack of the whip. */
    @Override
    public void watch(LivingEntity predator) {
        this.warnCrack(predator);
        if (IndominusConfig.apatoCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    /** In the ring it holds its place until the hunter breaches it. */
    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    /** A calf in the ring stays in the middle instead of running. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    // =========================================================================== mourning (Jurassic World)

    /** It dies: the herd gathers round where it fell. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide() || !IndominusConfig.apatoMourning()) return;
        Vec3 at = this.position();
        int n = 0;
        for (Apatosaurus h : this.level().getEntitiesOfClass(Apatosaurus.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                h -> h != this && h.isAlive())) {
            h.beginMourning(at, 900 + h.random.nextInt(600));
            n++;
        }
        if (n > 0) ModLog.info("{} has died - {} of the herd come to mourn", ModLog.who(this), n);
    }

    public void beginMourning(Vec3 at, int ticks) {
        this.mournAt = at;
        this.mournTicks = ticks;
    }

    public boolean isMourning() {
        return this.mournTicks > 0 && this.mournAt != null;
    }

    // =========================================================================== comforting the wounded (Owen & Claire)

    /** Badly hurt: it lies low and can be comforted. */
    public boolean isBadlyWounded() {
        return !this.isBaby() && this.isAlive() && this.getHealth() < this.getMaxHealth() * 0.3F;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() && this.isBadlyWounded() && this.getTarget() == null && !this.isRearing()) {
            if (!this.level().isClientSide()) {
                this.playAction(IndominusAction.NUZZLE);
                this.playSound(this.rumbleSound(), 1.6F, 0.8F + this.random.nextFloat() * 0.1F);
                if (this.level() instanceof ServerLevel sl) {
                    Vec3 h = this.headCenter();
                    sl.sendParticles(ParticleTypes.HEART, h.x, h.y + 0.5D, h.z, 3, 0.4D, 0.3D, 0.4D, 0.0D);
                }
                if (this.comfortCooldown <= 0) {
                    this.comfortCooldown = 600;
                    ModLog.info("{} is comforted by {}", ModLog.who(this), player.getName().getString());
                    this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0), player);
                    player.displayClientMessage(Component.translatable("message.prehistoricreborn.apatosaurus.comforted", this.getDisplayName()), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== the stampede (Fallen Kingdom)

    public boolean isStampeding() {
        return this.stampedeTicks > 0;
    }

    /** Fire, lava, a blast: the herd runs together, away from it. */
    public void startStampede(@Nullable Vec3 from) {
        if (from == null || !IndominusConfig.apatoStampede() || this.isStampeding() || !this.isAlive()) return;
        ModLog.info("{} STAMPEDES away from {}", ModLog.who(this), ModLog.pos(from));
        this.stampedeTicks = 180 + this.random.nextInt(80);
        this.stampedeFrom = from;
        this.mournTicks = 0;
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(this.isBaby() ? IndominusAction.CHIRP : IndominusAction.ROAR, true);
        for (Apatosaurus a : this.level().getEntitiesOfClass(Apatosaurus.class, this.getBoundingBox().inflate(32.0D),
                a -> a != this && a.isAlive() && !a.isStampeding())) {
            a.startStampede(from);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isAlive()
                && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION))) {
            Vec3 from = source.getSourcePosition();
            this.startStampede(from != null ? from : this.position().add(this.random.nextGaussian(), 0.0D, this.random.nextGaussian()));
        }
        return r;
    }

    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide()) return;
        if (kind == SoundKind.EXPLOSION && this.position().distanceTo(pos) < 48.0D) this.startStampede(pos);
    }

    private void tickStampede() {
        if (this.trampleCooldown > 0) this.trampleCooldown--;
        if (--this.fireScan <= 0) {
            this.fireScan = 40;
            if (IndominusConfig.apatoStampede() && !this.isStampeding()) {
                Vec3 fire = this.isOnFire() || this.isInLava() ? this.position() : this.nearbyFire(6);
                if (fire != null) this.startStampede(fire);
            }
        }
        if (this.stampedeTicks <= 0) return;
        this.stampedeTicks--;
        // bowling over whatever smaller stands in its way
        if (this.isBaby() || this.trampleCooldown > 0 || this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) return;
        Vec3 dir = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize();
        AABB ahead = this.getBoundingBox().move(dir.scale(1.5D)).inflate(0.4D, 0.0D, 0.4D);
        float mine = this.getBbWidth() * this.getBbHeight();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, ahead,
                e -> e != this && e.isAlive() && !(e instanceof Apatosaurus) && !this.isFriend(e)
                        && e.getBbWidth() * e.getBbHeight() < mine * 0.5F && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            ModLog.info("{} tramples {} in the stampede", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 0.5F, 2.2F);
            e.push(dir.x * 0.8D, 0.4D, dir.z * 0.8D);
            e.hurtMarked = true;
            this.trampleCooldown = 10;
        }
    }

    /** The nearest fire or lava within this many blocks (null if none). */
    @Nullable
    private Vec3 nearbyFire(int r) {
        BlockPos c = this.blockPosition();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dy = -2; dy <= 4; dy++) {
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

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.calfRing().tick();
        if (this.warnCrackCooldown > 0) this.warnCrackCooldown--;
        if (this.comfortCooldown > 0) this.comfortCooldown--;
        if (this.mournTicks > 0 && --this.mournTicks <= 0) this.mournAt = null;
        if (this.crackDelay >= 0 && --this.crackDelay < 0) {
            LivingEntity t = this.warnTarget;
            this.warnTarget = null;
            if (this.isAlive() && !this.isBaby()) this.crack(t != null && t.isAlive() ? t : null, false);
        }
        this.tickStampede();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.isMourning()) {
            tag.putInt("MournTicks", this.mournTicks);
            tag.putDouble("MournX", this.mournAt.x);
            tag.putDouble("MournY", this.mournAt.y);
            tag.putDouble("MournZ", this.mournAt.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MournTicks")) {
            this.mournTicks = tag.getInt("MournTicks");
            this.mournAt = new Vec3(tag.getDouble("MournX"), tag.getDouble("MournY"), tag.getDouble("MournZ"));
        }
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
        int colours = mate instanceof Apatosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.APATOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Apatosaurus baby = ModEntities.APATOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Apatosaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkApatosaurusSpawnRules(EntityType<Apatosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Apatosaurus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.APATO_CALF.get() : ModSounds.APATO_CALL.get();
    }

    /** The contented rumble (stroked when hurt). */
    protected SoundEvent rumbleSound() {
        return ModSounds.APATO_RUMBLE.get();
    }

    /** The low moan over a dead herd-mate. */
    protected SoundEvent mournSound() {
        return ModSounds.APATO_MOURN.get();
    }

    protected SoundEvent calfSound() {
        return ModSounds.APATO_CALF.get();
    }

    /** It doesn't sneeze (that is the Brachiosaurus). */
    @Override
    @Nullable
    protected SoundEvent sneezeSound() {
        return null;
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.APATO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.APATO_CALF.get() : ModSounds.APATO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.APATO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.APATO_CALF.get() : ModSounds.APATO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.APATO_STEP.get();
            case CHIRP -> ModSounds.APATO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.APATO_CALF.get() : ModSounds.APATO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.0F;
            case HISS, SNARL, RUMBLE -> 2.2F;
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
        return ModSounds.APATO_RUMBLE.get();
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
        if (this.isMourning()) return null;                                  // (the mourning moans instead)
        return this.isBaby() ? ModSounds.APATO_CALF.get() : ModSounds.APATO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.APATO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.APATO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 3.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.APATO_STEP.get();
    }

    /** Client, on each footfall: an adult's steps shake the ground - the camera of anyone close by trembles. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        if (this.level().isClientSide() && !this.isBaby()) SauropodDinosaur.thudListener.accept(this, 0.22F + 0.22F * strength);
        return this.footstepSound();
    }

    // =========================================================================== goals

    /** Running with the herd from the fire / the blast; the trampling is done in tickStampede. */
    static final class StampedeGoal extends Goal {
        private final Apatosaurus rex;
        private int repath;

        StampedeGoal(Apatosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.isStampeding() && !this.rex.isRearing();
        }

        @Override
        public void start() {
            this.repath = 0;
            if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
            this.repath = 10;
            Vec3 to = this.rex.fleePoint(this.rex.stampedeFrom, 24);
            if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, SPEED_RUN);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }

    /**
     * Mourning: it walks to where the herd member fell, stands over the place with its head lowered to it, and moans -
     * a low, drawn-out call - now and then, for a minute or so. Anything that threatens it ends it (the defence goals
     * come first).
     */
    static final class MournGoal extends Goal {
        private final Apatosaurus rex;
        private int repath;
        private int moan;
        private int bow;

        MournGoal(Apatosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.rex.isMourning() && this.rex.getTarget() == null && !this.rex.isFleeing() && !this.rex.isStampeding()
                    && !this.rex.isSleeping() && !this.rex.isRearing();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.repath = 0;
            this.moan = 20 + this.rex.getRandom().nextInt(60);
            this.bow = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        /** Its place round the body: a ring, each one on its own side. */
        private Vec3 place(Vec3 at) {
            double a = (this.rex.getId() * 2.399D) % (2.0D * Math.PI);
            double r = this.rex.getBbWidth() * 0.5D + 4.0D * (this.rex.isBaby() ? 0.3D : 1.0D);
            return at.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r);
        }

        @Override
        public void tick() {
            Vec3 at = this.rex.mournAt;
            if (at == null) return;
            Vec3 spot = this.place(at);
            double d = this.rex.position().distanceToSqr(spot.x, this.rex.getY(), spot.z);
            if (d > 3.0D * 3.0D) {
                if (this.rex.getBehaviourState() == IndominusState.DRINK) this.rex.setBehaviourState(IndominusState.IDLE);
                if (--this.repath <= 0 || this.rex.getNavigation().isDone()) {
                    this.repath = 20;
                    this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
                }
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(at.x, at.z, 3.0F);
            this.rex.getLookControl().setLookAt(at.x, at.y + 0.3D, at.z, 10.0F, 30.0F);
            // the head lowered to where it fell (the drinking pose brings the neck down to the ground), then raised
            if (--this.bow <= 0) {
                boolean low = this.rex.getBehaviourState() != IndominusState.DRINK;
                this.rex.setBehaviourState(low ? IndominusState.DRINK : IndominusState.IDLE);
                this.bow = low ? 60 + this.rex.getRandom().nextInt(60) : 40 + this.rex.getRandom().nextInt(40);
                if (low && !this.rex.isActionLocked() && this.rex.getRandom().nextInt(3) == 0) this.rex.playAction(IndominusAction.NUZZLE);
            }
            if (--this.moan <= 0) {
                this.moan = 140 + this.rex.getRandom().nextInt(120);
                this.rex.playSound(this.rex.isBaby() ? this.rex.calfSound() : this.rex.mournSound(),
                        this.rex.isBaby() ? 1.0F : 3.0F, 0.9F + this.rex.getRandom().nextFloat() * 0.15F);
            }
        }

        @Override
        public void stop() {
            if (this.rex.getBehaviourState() == IndominusState.DRINK) this.rex.setBehaviourState(IndominusState.IDLE);
            this.rex.getNavigation().stop();
        }
    }

    /**
     * Calves in the middle (the Camp Cretaceous herd): a calf with no friend to follow keeps to the heart of the herd -
     * among the adults, not out on the edge.
     */
    static final class CalfMiddleGoal extends Goal {
        private final Apatosaurus rex;
        private Vec3 centre = Vec3.ZERO;
        private int repath;

        CalfMiddleGoal(Apatosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        /** The middle of the adults of its herd nearby (null: fewer than two). */
        @Nullable
        private Vec3 middle() {
            List<Apatosaurus> adults = this.rex.level().getEntitiesOfClass(Apatosaurus.class, this.rex.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                    h -> h.isAlive() && !h.isBaby());
            if (adults.size() < 2) return null;
            double x = 0.0D, y = 0.0D, z = 0.0D;
            for (Apatosaurus h : adults) {
                x += h.getX();
                y += h.getY();
                z += h.getZ();
            }
            return new Vec3(x / adults.size(), y / adults.size(), z / adults.size());
        }

        private double slack() {
            return 3.0D + (this.rex.getId() % 5) * 0.6D;
        }

        @Override
        public boolean canUse() {
            if (!this.rex.isBaby() || this.rex.hasFriend() || this.rex.isMourning() || this.rex.getTarget() != null
                    || this.rex.isFleeing() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getRandom().nextInt(10) != 0) {
                return false;
            }
            Vec3 m = this.middle();
            if (m == null) return false;
            this.centre = m;
            return this.rex.position().distanceToSqr(m) > (this.slack() + 3.0D) * (this.slack() + 3.0D);
        }

        @Override
        public boolean canContinueToUse() {
            return this.rex.isBaby() && this.rex.getTarget() == null && !this.rex.isFleeing()
                    && this.rex.position().distanceToSqr(this.centre) > this.slack() * this.slack();
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            if (--this.repath > 0) return;
            this.repath = 20;
            Vec3 m = this.middle();
            if (m != null) this.centre = m;
            double a = (this.rex.getId() * 2.399D) % (2.0D * Math.PI);
            this.rex.getNavigation().moveTo(this.centre.x + Math.cos(a) * 1.5D, this.centre.y, this.centre.z + Math.sin(a) * 1.5D, SPEED_TROT);
        }

        @Override
        public void stop() {
            this.rex.getNavigation().stop();
        }
    }
}
