package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Dreadnoughtus schrani - "fears nothing" - a giant TITANOSAUR of Late Cretaceous Patagonia (the Cerro Fortaleza
 * Formation): the heaviest land animal whose weight can be worked out from a near-complete skeleton, ~26 m long and still
 * growing when it died. The heaviest animal in the mod. Built on the shared sauropod body ({@link SauropodDinosaur}:
 * neck/tail hitboxes, rearing, the thud, hand-feeding, the sneeze, the herd song...). Its own:
 * <ul>
 *   <li><b>Fears nothing</b> (the name; Jurassic World Evolution: "impervious to most predators, except the Indominus"):
 *       an adult never runs and never retreats; no natural predator even tries it - only the lab hybrids, and only
 *       when they are hungry. Its calves are another matter.</li>
 *   <li><b>Armoured hide</b>: bony osteoderms (titanosaur scutes) set in the hide - arrows and thrown things glance off
 *       or barely dent it, small attackers hardly hurt it, no single blow does much (a cap per hit), it can't be knocked
 *       back, and it shrugs off whatever clings to it or snaps at its legs.</li>
 *   <li><b>The tail swipe</b>: what attacks it from behind or the side is swept away by the deep, heavy tail - sent
 *       flying; a big predator staggers.</li>
 *   <li><b>Earth-shaking footsteps</b>: every footfall of an adult shakes the ground - dust, and the camera of anyone
 *       close by trembles.</li>
 *   <li><b>It walks through forests</b>: leaves are torn out of its way and small trees pushed over as it shoulders
 *       through (mobGriefing).</li>
 *   <li><b>A giant's appetite</b>: once it starts feeding it keeps on for several mouthfuls, stripping the plants round
 *       about bare - leaves, bushes, grass, down to the soil in places.</li>
 *   <li><b>The throat-sac display</b> (Prehistoric Planet's titanosaurs - speculative): a male blows up the loose skin
 *       of his throat into a flushed sac and booms - to the females in the breeding season, and at a predator.</li>
 *   <li><b>Warm nests</b> (Prehistoric Planet: titanosaurs nesting in geothermally heated ground): the egg is buried in
 *       soft soil, warm ground - near lava or magma, or a hot dry land - preferred; the warmth hatches it sooner.</li>
 *   <li>Herds of few (Evolution: alone, in pairs or threes). Four colour schemes: Dominion (the film / Evolution 2),
 *       Moss (Evolution), Patagonia and Ashfall; a calf takes a parent's.</li>
 * </ul>
 */
public class Dreadnoughtus extends SauropodDinosaur {

    /** Renderer scale: ~26 blocks from the nose to the tail tip, the back ~6.5 blocks up, ~4.3 blocks wide. */
    public static final float DREAD_MODEL_SCALE = 1.8F;
    public static final String[] VARIANT_NAMES = {"dominion", "moss", "patagonia", "ashfall"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Body plan in blocks at the true scale, measured from the model (geometry_dreadnoughtus.py / DreadHarness). */
    private static final SauropodBody BODY = new SauropodBody(3.4F, 4.9F, 12.2F, 7.8F, 11.5F, 10.7F, 10.5F,
            -2.5F, 4.6F, -3.8F, 5.1F, 8.0F, 2.4F, 2.4F, 1.5F, 2.2F, 0.36F);
    private static final EntityDataAccessor<Integer> DATA_SAC = SynchedEntityData.defineId(Dreadnoughtus.class, EntityDataSerializers.INT);
    /** How long the throat-sac display lasts (ticks). */
    public static final int SAC_TICKS = 90;

    // ---- the feeding bout
    private int boutLeft;
    private int boutCooldown;
    // ---- the throat sac
    private int sacCooldown = 600;
    // ---- shouldering through the forest, shrugging off attackers
    private int bulldozeTimer;
    private int treeCooldown;
    private int shrugCooldown;
    // ---- client
    private int cSacSeq;
    private int cSacT = -1;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dreadnoughtus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dreadnoughtus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Dreadnoughtus(EntityType<? extends Dreadnoughtus> type, Level level) {
        super(type, level);
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createDreadnoughtusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 420.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** The neck is held out nearly level: little bend takes the head to the ground. */
    @Override
    public float neckDownBend() {
        return 1.1F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SAC, 0);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Dreadnoughtus";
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
        return DREAD_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling is tiny next to the adult (a titanosaur egg was the size of a grapefruit). */
    @Override
    protected float babyFactor() {
        return 0.12F;
    }

    /** No arms to swipe with: the tail, the weight, the rear-up stomp. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    public float chargeDamage() {
        return 1.2F;
    }

    /** Herds of few: alone, in pairs or threes (Jurassic World Evolution). */
    @Override
    public int maxHerdSize() {
        return 3;
    }

    @Override
    public double herdRadius() {
        return 32.0D;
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

    // =========================================================================== fears nothing

    /**
     * Calves are prey like any sauropod's. A grown one fears nothing: no natural predator even tries it - only the lab
     * hybrids (which attack everything), and only when they are hungry.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isBaby() || !IndominusConfig.dreadFearsNothing()) return super.isQuarryFor(predator);
        if (predator.isHerbivore() || predator.isBaby()) return false;
        return predator.killsOnSight() && predator.getBbWidth() >= 2.0F && predator.isHungry();
    }

    /** An adult never runs: it turns and fights, whatever the odds. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (!this.isBaby() && IndominusConfig.dreadFearsNothing() && !this.level().isClientSide()) {
            if (predator.isAlive()) this.engage(predator, 1200);
            return;
        }
        super.fleeFrom(predator, ticks);
    }

    /** Nor does it ever slink off to lick its wounds. */
    @Override
    public void beginRetreat(@Nullable Entity threat) {
        if (!this.isBaby() && IndominusConfig.dreadFearsNothing()) {
            if (threat instanceof LivingEntity le && le.isAlive() && this.getTarget() == null) this.engage(le, 1200);
            return;
        }
        super.beginRetreat(threat);
    }

    /** A predator in sight: the herd's alarm - and a male puffs up his throat sac at it. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (!this.isBaby() && !this.isFemale() && this.sacCooldown <= 0 && IndominusConfig.dreadThroatDisplay() && this.random.nextInt(3) == 0) {
            ModLog.info("{} puffs up its THROAT SAC at {}", ModLog.who(this), ModLog.who(predator));
            this.getLookControl().setLookAt(predator, 20.0F, 20.0F);
            this.display(true);
        }
    }

    // =========================================================================== the armoured hide

    /**
     * The osteoderms: arrows and thrown things glance off (or barely dent it), small attackers hardly hurt it and no
     * single blow from a creature does much; damage that ignores armour (magic, starving, the void...) is untouched.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide() || this.isBaby() || !IndominusConfig.dreadOsteoderms() || source.is(DamageTypeTags.BYPASSES_ARMOR)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        float factor = 1.0F;
        Entity attacker = source.getEntity();
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            if (this.random.nextFloat() < 0.5F) {                                // glances off a plate
                this.level().playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.7D, this.getZ(), SoundEvents.SHIELD_BLOCK,
                        SoundSource.NEUTRAL, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
                ModLog.debug("{}: a projectile GLANCES OFF its osteoderms", ModLog.who(this));
                if (attacker instanceof LivingEntity la && la != this) this.engage(la, 1200);
                return false;
            }
            factor = 0.35F;
        } else if (attacker instanceof LivingEntity la && la.getBbWidth() * la.getBbHeight() < 2.5F) {
            factor = 0.6F;                                                       // a small thing barely dents the hide
        }
        float dealt = amount * factor;
        if (attacker != null) dealt = Math.min(dealt, Math.max(4.0F, this.getMaxHealth() * 0.08F));   // no single blow does much
        boolean result = super.hurt(source, dealt);
        if (result && this.isAlive() && source.getDirectEntity() instanceof LivingEntity close && close != this) this.maybeShrug(close);
        return result;
    }

    /** Something smaller biting at it up close (or clinging on): it shrugs it off - shaken loose and shoved away. */
    private void maybeShrug(LivingEntity e) {
        if (this.shrugCooldown > 0 || e instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (e.getBbWidth() * e.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 0.5F) return;
        double reach = this.getBbWidth() * 0.5D + 3.0D * this.k() + e.getBbWidth();
        if (this.distanceTo(e) > reach && e.getVehicle() != this) return;
        if (this.random.nextFloat() > 0.45F) return;
        this.shrugCooldown = 50;
        if (e.getVehicle() == this) e.stopRiding();
        Vec3 away = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        e.push(away.x * 1.3D, 0.45D, away.z * 1.3D);
        e.hurtMarked = true;
        this.playSound(ModSounds.DREAD_RUMBLE.get(), 2.0F, 0.8F);
        ModLog.info("{} SHRUGS OFF {}", ModLog.who(this), ModLog.who(e));
    }

    // =========================================================================== the tail swipe

    private double tailReach() {
        return (BODY.tailLength() + 2.0D) * this.k();
    }

    /** Within the sweep of the tail: behind it and to the sides, as far as the tail reaches. */
    @Override
    public boolean canWhip(LivingEntity target) {
        if (!target.isAlive() || target == this) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz) - target.getBbWidth() * 0.5D;
        if (dist > this.tailReach() || Math.abs(target.getY() - this.getY()) > 5.0D * this.k() + 1.0D) return false;
        float angle = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(angle - this.yBodyRot + 180.0F);
        if (Math.abs(diff) > (dist < 3.5D * this.k() ? 115.0F : 85.0F)) return false;
        return this.strikeClear(this.along(BODY.tailF(), BODY.tailU()), target);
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
            double power = this.isBaby() ? 0.4D : !IndominusConfig.dreadTailSwipe() ? 0.8D : big ? 1.0D : 2.4D;
            e.push(side.x * power, big ? 0.25D : 0.4D + 0.25D * power, side.z * power);
            e.hurtMarked = true;
            if (big && IndominusConfig.dreadTailSwipe() && e instanceof IndominusRex r && !r.isHerbivore() && !r.isActionLocked()) {
                ModLog.info("{} STAGGERS - swept by the tail", ModLog.who(r));
                r.playAction(IndominusAction.STAGGER);
            } else {
                ModLog.info("{} TAIL SWIPE sends {} flying", ModLog.who(this), ModLog.who(e));
            }
        }
        if (any && this.level() instanceof ServerLevel sl) {
            Vec3 c = this.along(BODY.tailF() - BODY.tailLength() * 0.6F, BODY.tailU() * 0.7F);
            SoundEvent whoosh = VanillaSounds.get("entity.player.attack.knockback");
            if (whoosh != null) this.level().playSound(null, c.x, c.y, c.z, whoosh, this.getSoundSource(), 2.5F, 0.5F);
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 3, 1.5D, 0.5D, 1.5D, 0.0D);
        }
    }

    // =========================================================================== earth-shaking footsteps

    /** Client, on each footfall of an adult: the ground shakes - dust at its feet, the camera of anyone close by trembles. */
    @Override
    protected SoundEvent footstepSound(float strength) {
        if (this.level().isClientSide() && !this.isBaby() && IndominusConfig.dreadGroundShake()) {
            SauropodDinosaur.thudListener.accept(this, 0.3F + 0.3F * strength);
            BlockState ground = this.level().getBlockState(this.blockPosition().below());
            if (!ground.isAir()) {
                double r = this.getBbWidth() * 0.5D;
                for (int i = 0; i < 10; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0D;
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + Math.cos(a) * r,
                            this.getY() + 0.1D, this.getZ() + Math.sin(a) * r, (this.random.nextDouble() - 0.5D) * 0.2D, 0.15D,
                            (this.random.nextDouble() - 0.5D) * 0.2D);
                }
            }
        }
        return this.footstepSound();
    }

    // =========================================================================== through the forest

    /**
     * Shouldering through the trees: the leaves in front of its whole body are torn away and a small tree (a thin trunk
     * no taller than eight logs) in its way is pushed over (mobGriefing).
     */
    private void tickBulldoze() {
        if (this.treeCooldown > 0) this.treeCooldown--;
        if (this.isBaby() || ++this.bulldozeTimer < 6) return;
        this.bulldozeTimer = 0;
        if (!IndominusConfig.dreadForestTrampling() || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D
                || this.getNavigation() instanceof SauropodNavigation nav && nav.isSteeringDirect() || !this.getNavigation().isDone();
        if (!moving) return;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw)).scale(1.6D);
        AABB box = this.getBoundingBox().move(ahead).deflate(0.3D, 0.0D, 0.3D).setMinY(this.getY() + 1.0D);
        int leaves = 0;
        BlockPos trunk = null;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX),
                Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState st = this.level().getBlockState(pos);
            if (st.is(BlockTags.LEAVES) && leaves < 24) {
                if (this.level().destroyBlock(pos.immutable(), this.random.nextInt(5) == 0, this)) leaves++;
            } else if (trunk == null && st.is(BlockTags.LOGS) && this.treeCooldown <= 0) {
                trunk = pos.immutable();
            }
        }
        if (trunk != null) this.pushOverTree(trunk);
    }

    /** A thin trunk no taller than eight logs, standing near its feet: down it goes, log by log (the logs drop). */
    private void pushOverTree(BlockPos hit) {
        Level level = this.level();
        BlockPos base = hit;
        int guard = 0;
        while (level.getBlockState(base.below()).is(BlockTags.LOGS) && guard++ < 16) base = base.below();
        if (base.getY() < this.getBlockY() - 2 || base.getY() > this.getBlockY() + 2) return;   // (not a tree it stands among)
        BlockPos top = hit;
        guard = 0;
        while (level.getBlockState(top.above()).is(BlockTags.LOGS) && guard++ < 16) top = top.above();
        int height = top.getY() - base.getY() + 1;
        if (height > 8) {
            this.treeCooldown = 40;
            return;                                                              // a big tree: it walks round
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(base.relative(d)).is(BlockTags.LOGS)) {
                this.treeCooldown = 40;
                return;                                                          // a thick (2x2) trunk
            }
        }
        this.treeCooldown = 30;
        for (BlockPos p = top; p.getY() >= base.getY(); p = p.below()) level.destroyBlock(p, true, this);
        SoundEvent crash = VanillaSounds.get("entity.zombie.break_wooden_door");
        if (crash != null) level.playSound(null, base, crash, this.getSoundSource(), 1.6F, 0.5F);
        ModLog.info("{} PUSHES OVER a tree ({} logs) at {}", ModLog.who(this), height, base.toShortString());
    }

    // =========================================================================== a giant's appetite

    /** Feeding: once it starts it keeps on for a bout of several mouthfuls. */
    @Override
    public boolean wantsFood() {
        return super.wantsFood() || this.boutLeft > 0;
    }

    @Override
    public void onAte() {
        super.onAte();
        if (this.isBaby() || !IndominusConfig.dreadBigAppetite()) return;
        if (this.boutLeft > 0) {
            this.boutLeft--;
        } else if (this.boutCooldown <= 0) {
            this.boutLeft = 3 + this.random.nextInt(3);
            this.boutCooldown = 2400;
            ModLog.debug("{} starts a feeding bout ({} more mouthfuls)", ModLog.who(this), this.boutLeft);
        }
    }

    /** It strips the plants round its mouthful bare: leaves, bushes and grass - down to the soil in places. */
    @Override
    protected void onGrazed(BlockState plant) {
        super.onGrazed(plant);
        if (this.isBaby() || !IndominusConfig.dreadBigAppetite() || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        Vec3 h = this.headCenter();
        BlockPos c = BlockPos.containing(h.x, h.y, h.z);
        int stripped = 0;
        int bared = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-2, -3, -2), c.offset(2, 2, 2))) {
            if (stripped >= 7) break;
            if (this.random.nextInt(3) == 0) continue;
            BlockState st = this.level().getBlockState(p);
            if (st.is(BlockTags.LEAVES) || st.getBlock() instanceof BushBlock) {
                if (this.level().destroyBlock(p.immutable(), false, this)) stripped++;
            } else if (st.is(Blocks.GRASS_BLOCK) && bared < 2 && this.level().getBlockState(p.above()).isAir() && this.random.nextInt(4) == 0) {
                this.level().setBlock(p.immutable(), Blocks.DIRT.defaultBlockState(), 3);   // grazed down to the soil
                bared++;
            }
        }
        if (stripped > 0) ModLog.debug("{} strips {} plants bare round its mouthful", ModLog.who(this), stripped);
    }

    /** In a feeding bout (Jade). */
    public boolean isFeedingBout() {
        return this.boutLeft > 0;
    }

    // =========================================================================== the throat-sac display

    /** Client: how far through the throat-sac display (0..1), or -1. */
    public float sacProgress(float pt) {
        return this.cSacT < 0 ? -1.0F : Mth.clamp((this.cSacT + pt) / SAC_TICKS, 0.0F, 1.0F);
    }

    public boolean isDisplaying() {
        return this.cSacT >= 0;
    }

    /** A male blows up his throat sac and booms: to the females (courtship) or at a predator (threat). */
    public void display(boolean threat) {
        if (this.level().isClientSide() || this.isBaby() || this.isFemale()) return;
        this.sacCooldown = threat ? 500 : 1400 + this.random.nextInt(1200);
        this.entityData.set(DATA_SAC, this.entityData.get(DATA_SAC) + 1);
        this.playSound(ModSounds.DREAD_DISPLAY.get(), 5.0F, 0.9F + this.random.nextFloat() * 0.15F);
        if (this.getTarget() == null) this.getNavigation().stop();
        if (threat) return;
        int watching = 0;
        for (Dreadnoughtus f : this.level().getEntitiesOfClass(Dreadnoughtus.class, this.getBoundingBox().inflate(32.0D),
                f -> f != this && f.isAlive() && !f.isBaby() && f.isFemale())) {
            f.getLookControl().setLookAt(this, 20.0F, 20.0F);
            watching++;
        }
        ModLog.info("{} DISPLAYS - the throat sac blown up, booming ({} females watching)", ModLog.who(this), watching);
    }

    private void tickDisplay() {
        if (this.sacCooldown > 0) {
            this.sacCooldown--;
            return;
        }
        if (this.isBaby() || this.isFemale() || !IndominusConfig.dreadThroatDisplay() || this.getTarget() != null || this.isSleeping()
                || this.getBehaviourState() != IndominusState.IDLE || this.isRearing()) return;
        if (this.random.nextInt(this.isInLove() ? 80 : 1600) != 0) return;
        boolean female = !this.level().getEntitiesOfClass(Dreadnoughtus.class, this.getBoundingBox().inflate(32.0D),
                f -> f != this && f.isAlive() && !f.isBaby() && f.isFemale()).isEmpty();
        if (female) this.display(false);
        else this.sacCooldown = 400;
    }

    // =========================================================================== warm nests, buried eggs

    private static boolean softSoil(BlockState st) {
        return st.is(BlockTags.DIRT) || st.is(BlockTags.SAND) || st.is(Blocks.GRAVEL) || st.is(Blocks.SOUL_SOIL)
                || st.is(Blocks.CLAY);
    }

    /** Is there heat in the ground here: lava, magma or a fire close by? */
    public static boolean warmGround(Level level, BlockPos pos, int r) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -2, -r), pos.offset(r, 1, r))) {
            BlockState st = level.getBlockState(p);
            if (st.is(Blocks.LAVA) || st.is(Blocks.MAGMA_BLOCK) || st.is(BlockTags.CAMPFIRES) || st.is(Blocks.FIRE)) return true;
        }
        return false;
    }

    /**
     * Where the egg goes: BURIED in soft soil (the egg takes the place of a block of ground, its top showing), the
     * warmest ground about preferred - near lava or magma, a fire, or a hot, dry land; anywhere it can dig otherwise.
     */
    @Nullable
    @Override
    protected BlockPos findNestSpot(ServerLevel level) {
        if (!IndominusConfig.dreadWarmNests()) return super.findNestSpot(level);
        BlockPos o = this.blockPosition();
        BlockPos best = null;
        int bestScore = -1;
        for (int i = 0; i < 48; i++) {
            BlockPos p = o.offset(this.random.nextInt(25) - 12, this.random.nextInt(5) - 3, this.random.nextInt(25) - 12);
            BlockState st = level.getBlockState(p);
            if (!softSoil(st) || !level.isEmptyBlock(p.above()) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
            int score = this.random.nextInt(3);
            if (warmGround(level, p, 4)) score += 10;
            if (level.getBiome(p).value().getBaseTemperature() >= 1.0F) score += 4;
            if (st.is(BlockTags.SAND)) score += 2;
            if (score > bestScore) {
                bestScore = score;
                best = p.immutable();
            }
        }
        if (best != null) {
            ModLog.info("{} digs a nest pit at {}{}", ModLog.who(this), best.toShortString(), bestScore >= 10 ? " - in WARM ground" : "");
            return best;
        }
        return super.findNestSpot(level);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.boutCooldown > 0) this.boutCooldown--;
        if (this.shrugCooldown > 0) this.shrugCooldown--;
        this.tickBulldoze();
        this.tickDisplay();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            int seq = this.entityData.get(DATA_SAC);
            if (seq != this.cSacSeq) {
                if (this.tickCount > 5) this.cSacT = 0;
                this.cSacSeq = seq;
            } else if (this.cSacT >= 0 && ++this.cSacT > SAC_TICKS) {
                this.cSacT = -1;
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SacCooldown", this.sacCooldown);
        tag.putInt("BoutCooldown", this.boutCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SacCooldown")) this.sacCooldown = tag.getInt("SacCooldown");
        if (tag.contains("BoutCooldown")) this.boutCooldown = tag.getInt("BoutCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.dreadNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dreadMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dreadAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dreadArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Dreadnoughtus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Dreadnoughtus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Dreadnoughtus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DREADNOUGHTUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dreadnoughtus baby = ModEntities.DREADNOUGHTUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Dreadnoughtus d && this.random.nextBoolean() ? d.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkDreadnoughtusSpawnRules(EntityType<Dreadnoughtus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Dreadnoughtus recordings)

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.DREAD_CALF.get() : ModSounds.DREAD_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.DREAD_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.DREAD_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.DREAD_CALF.get() : ModSounds.DREAD_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.DREAD_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.DREAD_CALF.get() : ModSounds.DREAD_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.DREAD_STEP.get();
            case CHIRP -> ModSounds.DREAD_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.DREAD_CALF.get() : ModSounds.DREAD_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 4.5F;
            case HISS, SNARL, RUMBLE -> 2.4F;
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
        return ModSounds.DREAD_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.DREAD_CALF.get() : ModSounds.DREAD_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DREAD_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DREAD_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 3.2F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.DREAD_STEP.get();
    }

    /** The heaviest footfalls in the mod. */
    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 2.0F;
    }
}
