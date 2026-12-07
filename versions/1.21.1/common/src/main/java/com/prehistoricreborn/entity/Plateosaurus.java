package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.PlateosaurusConfig;
import com.prehistoricreborn.entity.herbivore.FeedingEnvelope;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Plateosaurus engelhardti - the "flat lizard" of the Late Triassic of Europe (~214-204 million years ago): an early
 * sauropodomorph, ~8 m long and up to ~4 t, the best-known early dinosaur - hundreds of skeletons from the bonebeds of
 * Trossingen (Germany) and Frick (Switzerland), many of them animals that sank in the mud. It walked on its hind legs
 * (its hands could not turn palm-down to walk on), with a long neck, a long, low head of leaf-shaped teeth and grasping
 * hands with a huge thumb claw. On screen: Walking with Dinosaurs ("New Blood", 1999) - herds trekking across the
 * Triassic desert to water, stalked by a Postosuchus. Built on its sauropodomorph cousin the Mussaurus
 * ({@link Mussaurus}): growing from four legs onto two, the herds by age (the creche, the juveniles' cohort, the adults),
 * the communal nesting ground, rearing up to browse, the rearing display and the thumb-claw swipe all come with it (and
 * follow the Mussaurus' config switches). Its own:
 * <ul>
 *   <li><b>The trek to water</b> (Walking with Dinosaurs): when the grown ones are thirsty - or now and then in dry
 *       country - the herd's eldest leads them to the nearest water, the others following in a loose file.</li>
 *   <li><b>Pulling branches down</b>: browsing leaves, it hooks the branch with its thumb claws and pulls it down - the
 *       leaves round the bite are stripped too, and an apple or a stick may fall.</li>
 *   <li><b>Its old enemy</b> (Walking with Dinosaurs: the Postosuchus stalking the herd): a Postosuchus that comes for
 *       the herd is turned on by every grown one near.</li>
 *   <li><b>Mired in the mud</b> (the Trossingen and Frick bonebeds): a grown one that walks onto mud now and then sinks in
 *       and is stuck for a few seconds, bellowing - its herd waits round it.</li>
 *   <li>Five skins: New Blood (Walking with Dinosaurs), Trossingen, Frick, Keuper and Engelhardt (the classic museum
 *       restoration); a chick takes a parent's. Not tameable, not a mount (as the Mussaurus) - a chick imprints on whoever
 *       hatches or feeds it.</li>
 * </ul>
 */
public class Plateosaurus extends Mussaurus {

    /** Renderer scale: hips ~2 blocks up, ~8.5 blocks from snout to tail tip, the head ~3.3 blocks up. */
    public static final float PLATEO_MODEL_SCALE = 0.72F;
    public static final String[] VARIANT_NAMES = {"new_blood", "trossingen", "frick", "keuper", "engelhardt"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/plateosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/plateosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the trek to water
    private int trekCooldown = 2400;
    @Nullable
    private BlockPos trekTo;
    @Nullable
    private Plateosaurus trekLeader;
    private int trekTicks;
    // ---- the mud, the foe
    private int miredTicks;
    private int mudCooldown;
    private int foeCooldown;

    public Plateosaurus(EntityType<? extends Plateosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 15;
        // the longer neck: the head further forward and higher (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 6.6F, 6.0F);
        this.placePart("neck", 4.4F, 5.4F);
        this.placePart("tail_base", -2.6F, 3.9F);
        this.placePart("tail_mid", -4.9F, 3.8F);
        this.placePart("tail_tip", -7.5F, 3.8F);
    }

    public static AttributeSupplier.Builder createPlateosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Plateosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isMired()) return name + " (mired in mud)";
        if (this.isDisplaying()) return name + " (rearing)";
        if (this.trekTo != null) return name + " (trekking to water)";
        return this.isHatchling() ? name + " (hatchling)" : this.isJuvenile() ? name + " (juvenile)" : name;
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
        return PLATEO_MODEL_SCALE * this.ageSize();
    }

    /** Its cousin's measured feeding envelope (the same frame; scaled by its size), a little more reach for the neck. */
    @Override
    protected FeedingEnvelope feedingEnvelope() {
        return FeedingEnvelope.of("mussaurus");
    }

    @Override
    protected double clawReach() {
        return 3.0D;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return PlateosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return PlateosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return PlateosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return PlateosaurusConfig.armor();
    }

    @Override
    protected boolean isOwnEgg(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.PLATEOSAURUS_EGG.get());
    }

    // =========================================================================== pulling branches down

    @Override
    protected void onGrazed(BlockState plant) {
        super.onGrazed(plant);
        if (this.isBaby() || !plant.is(BlockTags.LEAVES) || !PlateosaurusConfig.branchPull()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        BlockPos h = BlockPos.containing(this.headCenter());
        int pulled = 0;
        for (BlockPos p : BlockPos.betweenClosed(h.offset(-1, -1, -1), h.offset(1, 3, 1))) {
            if (pulled >= 3) break;
            if (this.random.nextInt(2) != 0 || !this.level().getBlockState(p).is(BlockTags.LEAVES)) continue;
            BlockState s = this.level().getBlockState(p);
            if (this.level().destroyBlock(p.immutable(), false, this)) {
                pulled++;
                if (s.is(Blocks.OAK_LEAVES) && this.random.nextInt(6) == 0) this.spawnAtLocation(new ItemStack(Items.APPLE), 0.0F);
                else if (this.random.nextInt(5) == 0) this.spawnAtLocation(new ItemStack(Items.STICK), 0.0F);
            }
        }
        if (pulled > 0) {
            ModLog.debug("{} pulls a branch down ({} more leaves)", ModLog.who(this), pulled);
            if (!this.isActionLocked()) this.playAction(IndominusAction.CHEW);
        }
    }

    // =========================================================================== its old enemy

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (predator instanceof Postosuchus p && !this.isBaby()) this.turnOn(p);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && source.getEntity() instanceof Postosuchus p) this.turnOn(p);
        return result;
    }

    /** The herd turns on the Postosuchus: every grown one near goes for it. */
    private void turnOn(Postosuchus foe) {
        if (!PlateosaurusConfig.rauisuchianFoe() || this.foeCooldown > 0 || !foe.isAlive()) return;
        LivingEntity quarry = foe.getTarget();
        boolean onHerd = quarry instanceof Plateosaurus pl && this.isSameSpecies(pl) || this.distanceTo(foe) < 16.0D;
        if (!onHerd) return;
        this.foeCooldown = 200;
        int n = 0;
        for (Plateosaurus o : this.level().getEntitiesOfClass(Plateosaurus.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                o -> this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && !o.isMired())) {
            o.foeCooldown = 200;
            o.engage(foe, 1200);
            n++;
        }
        ModLog.info("{} - the herd ({}) turns on its old enemy {}", ModLog.who(this), n, ModLog.who(foe));
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
    }

    // =========================================================================== the trek to water

    public boolean isTrekking() {
        return this.trekTo != null;
    }

    private boolean dryCountry() {
        Holder<Biome> b = this.level().getBiome(this.blockPosition());
        return b.is(BiomeTags.IS_BADLANDS) || !b.value().hasPrecipitation() || b.value().getBaseTemperature() >= 1.5F;
    }

    /** The nearest open water at the surface within 72 blocks (sampled), or null. */
    @Nullable
    private BlockPos findWater() {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos c = this.blockPosition();
        for (int i = 0; i < 96; i++) {
            double a = this.random.nextDouble() * Mth.TWO_PI;
            double r = 12.0D + this.random.nextDouble() * 60.0D;
            int x = c.getX() + Mth.floor(Math.cos(a) * r), z = c.getZ() + Mth.floor(Math.sin(a) * r);
            if (!this.level().hasChunkAt(new BlockPos(x, c.getY(), z))) continue;
            int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            BlockPos p = new BlockPos(x, y, z);
            if (!this.level().getFluidState(p).is(FluidTags.WATER)) continue;
            double d = p.distSqr(c);
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    private void tickTrek() {
        if (this.trekCooldown > 0) this.trekCooldown--;
        if (this.trekTo != null) {
            Plateosaurus lead = this.trekLeader;
            if (++this.trekTicks > 2400 || this.getTarget() != null || this.isFleeing() || this.isInWater()
                    || lead != null && lead != this && (!lead.isAlive() || lead.trekTo == null)) {
                this.endTrek();
                return;
            }
            if (this.trekTicks % 20 != 0 || this.isMired()) return;
            if (lead == this) {
                if (this.position().distanceToSqr(Vec3.atCenterOf(this.trekTo)) < 4.0D * 4.0D) {
                    ModLog.info("{} has led the herd to water at {}", ModLog.who(this), this.trekTo.toShortString());
                    this.endTrek();
                    return;
                }
                this.getNavigation().moveTo(this.trekTo.getX() + 0.5D, this.trekTo.getY() + 1.0D, this.trekTo.getZ() + 0.5D, 1.0D);
            } else if (lead != null && this.distanceToSqr(lead) > 6.0D * 6.0D) {
                Vec3 behind = lead.position().add(lead.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize().scale(-4.0D));
                this.getNavigation().moveTo(behind.x, behind.y, behind.z, 1.05D);
            }
            return;
        }
        if (this.trekCooldown > 0 || this.isBaby() || !PlateosaurusConfig.waterTrek() || this.getTarget() != null || this.isSleeping()
                || this.getBehaviourState() != IndominusState.IDLE || this.isMired()) {
            return;
        }
        boolean want = this.isThirsty() || this.dryCountry() && this.random.nextInt(4) == 0;
        this.trekCooldown = 1200 + this.random.nextInt(2400);
        if (!want) return;
        // the eldest grown one of the herd leads
        List<Plateosaurus> herd = this.level().getEntitiesOfClass(Plateosaurus.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                o -> this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && o.trekTo == null && o.getTarget() == null);
        Plateosaurus eldest = herd.stream().min(Comparator.comparingLong(Plateosaurus::getBornAt)).orElse(this);
        if (eldest != this) return;
        BlockPos water = this.findWater();
        if (water == null) return;
        ModLog.info("{} leads the herd ({} grown) off on a TREK TO WATER at {}", ModLog.who(this), herd.size(), water.toShortString());
        if (!this.isActionLocked()) this.playAction(IndominusAction.RUMBLE);
        for (Plateosaurus o : herd) {
            o.trekTo = water;
            o.trekLeader = this;
            o.trekTicks = 0;
            o.trekCooldown = 3600;
        }
        this.trekTo = water;
        this.trekLeader = this;
        this.trekTicks = 0;
    }

    private void endTrek() {
        this.trekTo = null;
        this.trekLeader = null;
        this.trekTicks = 0;
        this.trekCooldown = Math.max(this.trekCooldown, 2400);
    }

    // =========================================================================== mired in the mud

    public boolean isMired() {
        return this.miredTicks > 0;
    }

    private void tickMud() {
        if (this.mudCooldown > 0) this.mudCooldown--;
        if (this.miredTicks > 0) {
            this.miredTicks--;
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
            if (this.miredTicks % 25 == 0) {
                this.playSound(ModSounds.PLATEO_BELLOW.get(), 1.8F, 0.9F + this.random.nextFloat() * 0.15F);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY() + 0.2D,
                            this.getZ(), 10, 0.5D, 0.1D, 0.5D, 0.05D);
                }
            }
            if (this.miredTicks == 0) ModLog.info("{} pulls itself out of the mud", ModLog.who(this));
            return;
        }
        if (this.isBaby() || !PlateosaurusConfig.miredInMud() || this.mudCooldown > 0 || !this.onGround() || this.getTarget() != null) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D) return;
        if (!this.level().getBlockState(this.blockPosition().below()).is(Blocks.MUD)) return;
        this.mudCooldown = 2400;
        if (this.random.nextInt(3) != 0) return;
        this.miredTicks = 60 + this.random.nextInt(60);
        ModLog.info("{} is MIRED in the mud", ModLog.who(this));
        this.playSound(ModSounds.PLATEO_BELLOW.get(), 2.2F, 0.85F);
        // its herd gathers round and waits
        for (Plateosaurus o : this.level().getEntitiesOfClass(Plateosaurus.class, this.getBoundingBox().inflate(24.0D, 6.0D, 24.0D),
                o -> o != this && this.isSameSpecies(o) && o.isAlive() && o.getTarget() == null && !o.isMired())) {
            if (o.distanceToSqr(this) > 6.0D * 6.0D) o.getNavigation().moveTo(this, 0.9D);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.foeCooldown > 0) this.foeCooldown--;
        this.tickMud();
        this.tickTrek();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TrekCooldown", this.trekCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("TrekCooldown")) this.trekCooldown = tag.getInt("TrekCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        data.putInt("PlateoStage", this.isHatchling() ? 0 : this.isJuvenile() ? 1 : 2);
        data.putInt("PlateoGroup", this.groupSize());
        if (this.isDisplaying()) data.putBoolean("PlateoRearing", true);
        if (this.isTrekking()) data.putBoolean("PlateoTrek", true);
        if (this.isMired()) data.putBoolean("PlateoMired", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.plateosaurus.colours",
                Component.translatable("variant.prehistoricreborn.plateosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        int stage = data.getInt("PlateoStage");
        lines.add(Component.translatable(stage == 0 ? "jade.prehistoricreborn.plateosaurus.hatchling" : stage == 1
                ? "jade.prehistoricreborn.plateosaurus.juvenile" : "jade.prehistoricreborn.plateosaurus.adult").withStyle(ChatFormatting.GRAY));
        int group = data.getInt("PlateoGroup");
        if (group > 1) lines.add(Component.translatable(stage == 0 ? "jade.prehistoricreborn.plateosaurus.creche" : stage == 1
                ? "jade.prehistoricreborn.plateosaurus.cohort" : "jade.prehistoricreborn.plateosaurus.herd", group).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("PlateoRearing")) lines.add(Component.translatable("jade.prehistoricreborn.plateosaurus.rearing").withStyle(ChatFormatting.RED));
        if (data.getBoolean("PlateoTrek")) lines.add(Component.translatable("jade.prehistoricreborn.plateosaurus.trek").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("PlateoMired")) lines.add(Component.translatable("jade.prehistoricreborn.plateosaurus.mired").withStyle(ChatFormatting.GOLD));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Plateosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PLATEOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Plateosaurus baby = ModEntities.PLATEOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Plateosaurus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkPlateosaurusSpawnRules(EntityType<Plateosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (from the Mussaurus' recordings, deeper)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP, CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.PLATEO_CHIRP.get();
                case CLAW_SWIPE, TAIL_WHIP, STOMP, HEADBUTT, BITE -> ModSounds.PLATEO_ATTACK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR, FRILL_DISPLAY, HISS, SNARL -> ModSounds.PLATEO_THREAT.get();
            case CHIRP, ALERT_SNAP, STARTLE -> ModSounds.PLATEO_ALARM.get();
            case CLAW_SWIPE, TAIL_WHIP, STOMP, HEADBUTT, BITE -> ModSounds.PLATEO_ATTACK.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.PLATEO_CALL.get();
            case YAWN -> ModSounds.PLATEO_AMBIENT.get();
            case STAGGER -> ModSounds.PLATEO_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.PLATEO_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.PLATEO_CALL.get() : ModSounds.PLATEO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PLATEO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PLATEO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F + 0.5F * this.growth() : 1.5F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PLATEO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.9F;
    }
}
