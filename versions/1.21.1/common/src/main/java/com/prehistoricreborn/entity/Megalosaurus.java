package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.MegalosaurusConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Megalosaurus bucklandii, the "great lizard" - the first dinosaur ever named (William Buckland, 1824, from the
 * Stonesfield Slate of Oxfordshire; Middle Jurassic, ~166 million years ago): a heavily built 6-7 m megalosaurid with a
 * long, low skull, short but very powerful arms with a huge thumb claw, and strong legs. The 1854 Crystal Palace statue
 * made it a scaly, four-legged "lizard" - the first life-size dinosaur ever built. Built on the shared senses and AI (an
 * Allosaurus' cousin in its frame: eyesight-only targeting, hearing, touch, retreat-heal-return, nests and eggs); a
 * natural predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The river ambush</b> (its world was a land of rivers, lagoons and islands): hungry, it settles at the water's
 *       edge and waits, still, for something to come and drink - and lunges from the bank (a heavier blow).</li>
 *   <li><b>Raking claws</b> (the megalosaurids' short, robust arms and huge thumb claws): at close quarters it grapples
 *       and rakes - a claw hit tears a bleeding wound and hooks its victim, slowing it.</li>
 *   <li><b>The scavenger</b> (a big theropod takes what it finds): hungry, it smells meat lying about - dropped raw or
 *       cooked meat, rotten flesh - and eats it.</li>
 * </ul>
 * Five colour schemes (Stonesfield, Crystal Palace - the statue's weathered stone-green -, Buckland, Bathonian and
 * Wessex); a hatchling takes a parent's. Male and female; never tamed.
 */
public class Megalosaurus extends IndominusRex {

    /** Renderer scale: hips ~1.9 blocks up, ~9 blocks from snout to tail tip (the Allosaurus is 0.78, ~11 blocks). */
    public static final float MEGALO_MODEL_SCALE = 0.68F;
    /** The colour schemes, by variant id (textures/entity/megalosaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"stonesfield", "crystal_palace", "buckland", "bathonian", "wessex"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/megalosaurus/" + VARIANT_NAMES[i];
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

    /** What it scavenges (meat lying about). */
    private static final Set<net.minecraft.world.item.Item> CARRION = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN,
            Items.RABBIT, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT,
            Items.ROTTEN_FLESH);
    private static final double CARRION_RANGE = 24.0D;
    private static final float LUNGE_DAMAGE = 1.6F;
    private static final int BANK_WAIT_TICKS = 1600;

    // ---- the river ambush
    @Nullable
    private BlockPos bankSpot;
    private int bankTicks;
    private int bankCheck = 200;
    private int lungeCooldown = 60;
    private boolean pendingLunge;
    // ---- the claws
    private int clawCooldown = 40;
    // ---- scavenging
    @Nullable
    private ItemEntity carrion;
    private int carrionTicks;
    private int carrionCheck = 100;

    public Megalosaurus(EntityType<? extends Megalosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the long, low head on its thick neck, the heavy tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.7F, 4.4F);
        this.placePart("neck", 3.7F, 3.8F);
        this.placePart("tail_base", -2.8F, 2.6F);
        this.placePart("tail_mid", -4.7F, 2.3F);
        this.placePart("tail_tip", -7.1F, 2.1F);
    }

    public static AttributeSupplier.Builder createMegalosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    // =========================================================================== identity & body

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Megalosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isWaitingAtBank()) return name + " (lying in wait at the water)";
        if (this.carrion != null) return name + " (scavenging)";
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
        return MEGALO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** Its own kind is not fought on sight. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    // =========================================================================== the river ambush

    public boolean isWaitingAtBank() {
        return this.bankSpot != null && this.bankTicks > 0 && this.distanceToSqr(Vec3.atBottomCenterOf(this.bankSpot)) < 4.0D;
    }

    /** Water (a river or lake, at least 2 deep) within a few blocks of this spot. */
    private boolean waterBeside(BlockPos at, int r) {
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -2, -r), at.offset(r, 1, r))) {
            if (this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getFluidState(p.below()).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** A dry spot on the bank: solid ground under it, water right beside it. */
    @Nullable
    private BlockPos findBank() {
        BlockPos me = this.blockPosition();
        for (int tries = 0; tries < 40; tries++) {
            BlockPos p = me.offset(this.random.nextInt(33) - 16, this.random.nextInt(7) - 3, this.random.nextInt(33) - 16);
            if (!this.level().getFluidState(p).isEmpty() || !this.level().getBlockState(p).isAir()
                    || !this.level().getBlockState(p.below()).isSolid()) {
                continue;
            }
            if (this.waterBeside(p, 2)) return p.immutable();
        }
        return null;
    }

    private void tickBank() {
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        if (this.pendingLunge && !this.isAttacking()) this.pendingLunge = false;
        if (this.bankSpot != null) {
            if (this.getTarget() != null || !this.wantsFood() || --this.bankTicks <= 0 || this.isSleeping() || this.isRetreating()) {
                this.bankSpot = null;
                this.bankTicks = 0;
                return;
            }
            Vec3 at = Vec3.atBottomCenterOf(this.bankSpot);
            if (this.distanceToSqr(at) > 2.0D * 2.0D) {
                if (this.tickCount % 20 == 0) this.getNavigation().moveTo(at.x, at.y, at.z, SPEED_WALK);
            } else {
                // still as a log at the water's edge, looking out over it
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            }
            return;
        }
        if (--this.bankCheck > 0) return;
        this.bankCheck = 300 + this.random.nextInt(200);
        if (!MegalosaurusConfig.riverAmbush() || this.isBaby() || !this.wantsFood() || this.getTarget() != null || this.isInWater()
                || this.isSleeping() || this.carrion != null) {
            return;
        }
        BlockPos bank = this.findBank();
        if (bank == null) return;
        this.bankSpot = bank;
        this.bankTicks = BANK_WAIT_TICKS;
        ModLog.info("{} settles in to wait at the water's edge at {}", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(bank)));
    }

    /** By the water (in it, or on the bank): where the lunge comes from. */
    private boolean byTheWater() {
        return this.isWaitingAtBank() || this.isInWater() || this.waterBeside(this.blockPosition(), 3);
    }

    // =========================================================================== attacks: the lunge, the claws

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.pendingLunge) return true;                                     // (in the air: the hunt goal waits)
        if (!sees || this.isBaby() || this.isAttacking() || this.isActionLocked()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        // the lunge from the bank: at something that came to the water, close
        if (MegalosaurusConfig.riverAmbush() && this.lungeCooldown <= 0 && this.onGround() && dist > 3.0D * s && dist < 10.0D * s
                && this.byTheWater() && Math.abs(target.getY() - this.getY()) < 2.5D && this.clearSight(target)) {
            this.lungeAt(target);
            return true;
        }
        // at close quarters: it grapples and rakes with the thumb claws
        if (MegalosaurusConfig.rakingClaws() && this.clawCooldown <= 0 && dist < 5.0D * s && this.random.nextInt(3) == 0) {
            this.clawCooldown = 50 + this.random.nextInt(40);
            this.startAttack(IndominusAction.CLAW_SWIPE, target);
            return true;
        }
        return false;
    }

    private void lungeAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        ModLog.info("{} LUNGES from the water's edge at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.9D, 6.0D, 12.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        this.setDeltaMovement(dx * horizontal, 0.35D, dz * horizontal);
        this.hasImpulse = true;
        this.pendingLunge = true;
        this.bankSpot = null;
        this.bankTicks = 0;
        this.startAttack(IndominusAction.POUNCE, target);
        this.lungeCooldown = 160 + this.random.nextInt(80);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE && this.pendingLunge) {
            this.pendingLunge = false;
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.8D * s + target.getBbWidth() + 1.0D) {
                ModLog.info("{} lands its LUNGE on {}", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, LUNGE_DAMAGE, 0.8F);
            }
            return;
        }
        float before = target == null ? 0.0F : target.getHealth();
        super.resolveAttack(action, target);
        if (action == IndominusAction.CLAW_SWIPE && MegalosaurusConfig.rakingClaws() && target != null && target.isAlive()
                && target.getHealth() < before && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            // the thumb claw tears and hooks: a bleeding wound, and it holds you back
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 60 * level, level), this);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
            ModLog.info("{} RAKES {} with its thumb claws", ModLog.who(this), ModLog.who(target));
        }
    }

    // =========================================================================== the scavenger

    private void tickCarrion() {
        if (this.carrion != null) {
            ItemEntity it = this.carrion;
            if (!it.isAlive() || this.getTarget() != null || ++this.carrionTicks > 600 || this.isRetreating()) {
                this.carrion = null;
                return;
            }
            float s = this.sizeScale() / MODEL_SCALE;
            if (this.distanceToSqr(it) > (2.5D + 2.5D * s) * (2.5D + 2.5D * s)) {
                if (this.carrionTicks % 15 == 1) this.getNavigation().moveTo(it.getX(), it.getY(), it.getZ(), SPEED_WALK);
                return;
            }
            this.getNavigation().stop();
            this.getLookControl().setLookAt(it.getX(), it.getY(), it.getZ());
            ItemStack stack = it.getItem();
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack), it.getX(), it.getY() + 0.3D, it.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.05D);
            }
            if (!this.isActionLocked()) this.playAction(IndominusAction.TEAR);
            ModLog.info("{} SCAVENGES {} x{}", ModLog.who(this), stack.getItem(), stack.getCount());
            it.discard();
            this.carrion = null;
            this.onAte();
            return;
        }
        if (--this.carrionCheck > 0) return;
        this.carrionCheck = 80 + this.random.nextInt(60);
        if (!MegalosaurusConfig.scavenging() || this.isBaby() && !this.wantsFood() || !this.wantsFood() || this.getTarget() != null
                || this.isSleeping()) {
            return;
        }
        List<ItemEntity> meat = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(CARRION_RANGE, 8.0D, CARRION_RANGE),
                e -> e.isAlive() && CARRION.contains(e.getItem().getItem()));
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : meat) {
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return;
        this.carrion = best;
        this.carrionTicks = 0;
        this.bankSpot = null;
        if (!this.isActionLocked()) this.playAction(IndominusAction.SNIFF);
        ModLog.info("{} smells meat - goes to scavenge it ({} blocks)", ModLog.who(this), Math.round(Math.sqrt(bestD)));
    }

    // =========================================================================== ticking

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide()) {
            this.bankSpot = null;
            this.carrion = null;
        }
        return r;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.clawCooldown > 0) this.clawCooldown--;
        this.tickBank();
        this.tickCarrion();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MegaloLungeCooldown", this.lungeCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lungeCooldown = tag.getInt("MegaloLungeCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isWaitingAtBank()) data.putBoolean("MegaloBank", true);
        if (this.carrion != null) data.putBoolean("MegaloCarrion", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.megalosaurus.colours",
                Component.translatable("variant.prehistoricreborn.megalosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("MegaloBank")) lines.add(Component.translatable("jade.prehistoricreborn.megalosaurus.bank").withStyle(ChatFormatting.DARK_AQUA));
        if (data.getBoolean("MegaloCarrion")) lines.add(Component.translatable("jade.prehistoricreborn.megalosaurus.scavenging").withStyle(ChatFormatting.GOLD));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return MegalosaurusConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return MegalosaurusConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return MegalosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return MegalosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return MegalosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return MegalosaurusConfig.armor();
    }

    // =========================================================================== breeding: a male and a female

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
        int colours = mate instanceof Megalosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MEGALOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Megalosaurus baby = ModEntities.MEGALOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Megalosaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMegalosaurusSpawnRules(EntityType<Megalosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Allosaurus' and Ceratosaurus' recordings, deeper)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.MEGALO_CHIRP.get() : ModSounds.MEGALO_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP, POUNCE, TEAR -> ModSounds.MEGALO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.MEGALO_CHIRP.get() : ModSounds.MEGALO_THREAT.get();
            case RUMBLE, SNIFF -> ModSounds.MEGALO_GROWL.get();
            case STOMP, STAGGER -> ModSounds.MEGALO_STEP.get();
            case CHIRP -> this.isBaby() ? ModSounds.MEGALO_CHIRP.get() : ModSounds.MEGALO_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MEGALO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.MEGALO_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isWaitingAtBank()) return null;                     // lying in wait: silent
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.MEGALO_CHIRP.get() : ModSounds.MEGALO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MEGALO_CHIRP.get() : ModSounds.MEGALO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MEGALO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MEGALO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
