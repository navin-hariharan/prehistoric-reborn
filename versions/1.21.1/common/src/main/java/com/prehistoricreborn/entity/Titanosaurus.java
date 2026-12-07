package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.TitanosaurusConfig;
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
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Titanosaurus indicus - the NAMESAKE titanosaur (Lydekker 1877, the Lameta Formation of central India, the latest
 * Cretaceous): the first titanosaur ever named, the one the whole family is named for - and known only from a few tail
 * vertebrae (today a "dubious name"). On screen it is ARK: Survival Evolved's "Titanosaur": the biggest creature of the
 * island, a WALKING BASE that players build on and ride, that crushes what it walks over and hardly notices small
 * attackers. Here the biggest-built titanosaur after the Patagotitan: ~32 blocks long, a massive, broad body, a thick
 * neck carried high, a row of big bony knobs down the back.
 * <p>
 * Built on its cousin ({@link Patagotitan}): the infrasound call, the herd's treks side by side, the earth-shaking
 * steps, walking through forests, the titanic stomp, the tail swipe, the hidden calves and the guardians of the young
 * all come with it (and follow the Patagotitan's config switches). Its own:
 * <ul>
 *   <li><b>The walking base</b> (ARK): a grown one lets the players who have hand-fed it climb onto its back - sneak and
 *       use it with an empty hand - up to four at once, seated along the back. It does not take orders: it walks, grazes
 *       and treks where it pleases, and its riders go with it. Not taming (as its cousins, it cannot be tamed): trust.</li>
 *   <li><b>The crushing tread</b> (ARK's titan crushes what it walks over): small creatures under its feet as it walks
 *       are trampled - hurt and thrown aside - and the flowers, grass, saplings, crops and snow it treads on are flattened
 *       (mobGriefing).</li>
 *   <li><b>Too big to bother</b> (ARK: it hardly notices small creatures): small animals that peck at it are not worth
 *       turning round for - it walks on, and maybe over them.</li>
 *   <li>Five colour schemes: ARK Titan (the game), Lameta, Deccan, Narmada and Monsoon; a calf takes a parent's.</li>
 * </ul>
 */
public class Titanosaurus extends Patagotitan {

    /** Renderer scale: ~32 blocks from the nose to the tail tip, the back ~8 blocks up, the head carried ~12 up. */
    public static final float TITANO_MODEL_SCALE = 1.95F;
    public static final String[] VARIANT_NAMES = {"ark_titan", "lameta", "deccan", "narmada", "monsoon"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_titanosaurus.py): a
     * thick neck carried high, a heavy tail. maxRear 0.2: the heaviest build - only the fore quarters heave up.
     */
    private static final SauropodBody BODY = new SauropodBody(3.7F, 7.1F, 14.8F, 12.3F, 14.0F, 13.0F, 15.5F,
            -3.2F, 5.5F, -4.7F, 6.2F, 10.6F, 3.4F, 3.2F, 1.7F, 3.2F, 0.2F);
    /** The top of its back (blocks above its feet, adult): where the riders sit. */
    private static final float BACK_TOP = 7.9F;
    /** The riders' seats along the back (blocks forward of the centre, and to the side). */
    private static final float[][] SEATS = {{-1.6F, 0.0F}, {1.4F, 0.0F}, {-4.0F, 0.0F}, {3.6F, -0.2F}};
    private static final int MAX_TRUSTED = 16;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/titanosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/titanosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The players who have hand-fed it (it lets them climb aboard). */
    private final List<UUID> trusted = new ArrayList<>();
    private int treadTimer;

    public Titanosaurus(EntityType<? extends Titanosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createTitanosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 560.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 11.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 7.0D)
                .add(Attributes.STEP_HEIGHT, 1.8D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    @Override
    public float neckDownBend() {
        return 1.3F;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Titanosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        int riders = this.getPassengers().size();
        if (riders > 0) return name + " (carrying " + riders + ")";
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
        return TITANO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return TitanosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return TitanosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return TitanosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return TitanosaurusConfig.armor();
    }

    // =========================================================================== the walking base

    public boolean trusts(Player player) {
        return this.trusted.contains(player.getUUID()) || this.isFriend(player);
    }

    public int riders() {
        return this.getPassengers().size();
    }

    /** Hand-feeding a grown one wins its trust; sneaking with an empty hand, one it trusts climbs aboard. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean food = this.isFood(stack);
        if (stack.isEmpty() && player.isSecondaryUseActive() && !this.isBaby() && TitanosaurusConfig.walkingBase()) {
            if (this.level().isClientSide()) return InteractionResult.SUCCESS;
            if (!this.trusts(player)) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.titanosaurus.not_trusted"), true);
                return InteractionResult.CONSUME;
            }
            if (this.getTarget() != null || this.riders() >= TitanosaurusConfig.maxRiders() || player.isPassenger()) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.titanosaurus.no_room"), true);
                return InteractionResult.CONSUME;
            }
            if (player.startRiding(this)) {
                ModLog.info("{} lets {} climb onto its back ({} aboard)", ModLog.who(this), player.getName().getString(), this.riders());
                this.playSound(ModSounds.TITANO_RUMBLE.get(), 2.0F, 0.9F + this.random.nextFloat() * 0.1F);
            }
            return InteractionResult.CONSUME;
        }
        InteractionResult r = super.mobInteract(player, hand);
        if (food && r.consumesAction() && !this.level().isClientSide() && !this.isBaby() && !this.trusted.contains(player.getUUID())) {
            if (this.trusted.size() >= MAX_TRUSTED) this.trusted.remove(0);
            this.trusted.add(player.getUUID());
            ModLog.info("{} now trusts {} (hand-fed)", ModLog.who(this), player.getName().getString());
            if (TitanosaurusConfig.walkingBase()) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.titanosaurus.trusts"), true);
            }
            if (this.level() instanceof ServerLevel sl) {
                Vec3 h = this.headCenter();
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, h.x, h.y + 0.5D, h.z, 8, 0.6D, 0.4D, 0.6D, 0.0D);
            }
        }
        return r;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && !this.isBaby() && this.getPassengers().size() < TitanosaurusConfig.maxRiders();
    }

    /** It takes no orders: nobody steers it. */
    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return null;
    }

    /** The riders sit along the top of its back, one behind the other. */
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        int i = Math.max(0, this.getPassengers().indexOf(passenger)) % SEATS.length;
        float k = this.k();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);         // forward
        double rx = -Mth.cos(yaw), rz = -Mth.sin(yaw);        // its right
        float f = SEATS[i][0] * k, s = SEATS[i][1] * k;
        // the back is highest over the withers and the hips; a little lower between
        float up = (BACK_TOP - 0.25F * Math.abs(SEATS[i][0]) / 4.0F) * k;
        callback.accept(passenger, this.getX() + fx * f + rx * s, this.getY() + up, this.getZ() + fz * f + rz * s);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // down at its side, clear of its feet
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double side = this.getBbWidth() * 0.5D + 1.5D;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0D, -Mth.sin(yaw));
        for (int sgn : new int[] {1, -1}) {
            Vec3 at = this.position().add(right.scale(side * sgn));
            BlockPos p = BlockPos.containing(at.x, this.getY() + 2.0D, at.z);
            for (int dy = 0; dy < 8; dy++) {
                BlockPos q = p.below(dy);
                if (!this.level().getBlockState(q.below()).getCollisionShape(this.level(), q.below()).isEmpty()
                        && this.level().getBlockState(q).getCollisionShape(this.level(), q).isEmpty()
                        && this.level().getBlockState(q.above()).getCollisionShape(this.level(), q.above()).isEmpty()) {
                    return new Vec3(at.x, q.getY(), at.z);
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    // =========================================================================== the crushing tread

    /** Where its four feet are now (world, at ground level). */
    private Vec3[] feet() {
        float k = this.k();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0.0D, -Mth.sin(yaw));
        float[][] at = {{BODY.hipF() + 0.3F, 1.7F}, {BODY.hipF() + 0.3F, -1.7F}, {BODY.neckF() - 0.6F, 1.9F}, {BODY.neckF() - 0.6F, -1.9F}};
        Vec3[] out = new Vec3[4];
        for (int i = 0; i < 4; i++) out[i] = this.position().add(fwd.scale(at[i][0] * k)).add(right.scale(at[i][1] * k));
        return out;
    }

    private boolean crushable(LivingEntity e) {
        if (e == this || !e.isAlive() || this.hasPassenger(e) || e.getVehicle() == this) return false;
        if (e instanceof Player p && (p.isCreative() || p.isSpectator() || this.trusts(p))) return false;
        if (e instanceof OwnableEntity o && o.getOwnerUUID() != null && this.sparedBySplash(e)) return false;
        if (e instanceof IndominusRex r && (this.isSameSpecies(r) || r instanceof com.prehistoricreborn.entity.sauropod.SauropodDinosaur && !r.isBaby())) {
            return false;
        }
        return e.getBbHeight() < 2.0F && e.getBbWidth() < 1.6F;              // (small: under the feet, not beside them)
    }

    private void tickTread() {
        if (this.isBaby() || ++this.treadTimer < 5) return;
        this.treadTimer = 0;
        if (!TitanosaurusConfig.crushingTread() || !this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() < 4.0E-4D) return;
        float k = this.k();
        double r = 1.25D * k;
        boolean grief = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        for (Vec3 f : this.feet()) {
            AABB box = new AABB(f.x - r, this.getY() - 0.5D, f.z - r, f.x + r, this.getY() + 1.5D, f.z + r);
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, box, this::crushable)) {
                if (e.invulnerableTime > 10) continue;
                if (e.hurt(this.damageSources().mobAttack(this), (float) TitanosaurusConfig.treadDamage())) {
                    Vec3 out = new Vec3(e.getX() - f.x, 0.0D, e.getZ() - f.z);
                    out = out.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : out.normalize();
                    e.push(out.x * 0.9D, 0.35D, out.z * 0.9D);
                    e.hurtMarked = true;
                    ModLog.info("{} TREADS ON {}", ModLog.who(this), ModLog.who(e));
                }
            }
            if (grief) this.flatten(BlockPos.containing(f.x, this.getY(), f.z), (int) Math.ceil(r * 0.8D));
        }
    }

    /** The plants and snow under one foot are trodden flat. */
    private void flatten(BlockPos c, int rad) {
        int crushed = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-rad, 0, -rad), c.offset(rad, 1, rad))) {
            BlockState s = this.level().getBlockState(p);
            if (s.isAir()) continue;
            boolean plant = s.getBlock() instanceof BushBlock || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || s.is(BlockTags.CROPS)
                    || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN);
            boolean snow = s.getBlock() instanceof SnowLayerBlock;
            if (!plant && !snow) continue;
            if (this.level() instanceof ServerLevel sl && crushed < 3) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + 0.5D, p.getY() + 0.3D, p.getZ() + 0.5D, 4,
                        0.3D, 0.1D, 0.3D, 0.05D);
            }
            this.level().destroyBlock(p, false, this);
            crushed++;
        }
    }

    // =========================================================================== too big to bother

    private static boolean tiny(LivingEntity e) {
        return !(e instanceof Player) && e.getBbWidth() * e.getBbHeight() < 0.6F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && !this.isBaby() && TitanosaurusConfig.tooBigToBother()
                && source.getEntity() instanceof LivingEntity a && tiny(a) && this.getTarget() == a) {
            this.setTarget(null);
            ModLog.debug("{} doesn't bother with {}", ModLog.who(this), ModLog.who(a));
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        this.tickTread();
        if (this.isBaby() && this.isVehicle()) this.ejectPassengers();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        for (UUID u : this.trusted) list.add(NbtUtils.createUUID(u));
        tag.put("Trusted", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.trusted.clear();
        if (tag.contains("Trusted", Tag.TAG_LIST)) {
            for (Tag t : tag.getList("Trusted", Tag.TAG_INT_ARRAY)) {
                if (this.trusted.size() < MAX_TRUSTED) this.trusted.add(NbtUtils.loadUUID(t));
            }
        }
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        data.putInt("TitanoTrusted", this.trusted.size());
        if (this.isMigrating()) data.putBoolean("TitanoTrek", true);
        if (this.isHidden()) data.putBoolean("TitanoHidden", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.titanosaurus.colours",
                Component.translatable("variant.prehistoricreborn.titanosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (!this.isBaby()) {
            int riders = this.riders();
            lines.add(riders > 0 ? Component.translatable("jade.prehistoricreborn.titanosaurus.riders", riders).withStyle(ChatFormatting.GOLD)
                    : Component.translatable("jade.prehistoricreborn.titanosaurus.base").withStyle(ChatFormatting.GOLD));
            int trusted = data.getInt("TitanoTrusted");
            if (trusted > 0) lines.add(Component.translatable("jade.prehistoricreborn.titanosaurus.trusted", trusted).withStyle(ChatFormatting.GREEN));
        }
        if (data.getBoolean("TitanoTrek")) lines.add(Component.translatable("jade.prehistoricreborn.titanosaurus.trek").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("TitanoHidden")) lines.add(Component.translatable("jade.prehistoricreborn.titanosaurus.hidden").withStyle(ChatFormatting.DARK_GREEN));
        if (this.isRumbling()) lines.add(Component.translatable("jade.prehistoricreborn.titanosaurus.rumble").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Titanosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TITANOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Titanosaurus baby = ModEntities.TITANOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Titanosaurus t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkTitanosaurusSpawnRules(EntityType<Titanosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Patagotitan's and Brachiosaurus' recordings, deeper)

    @Override
    protected SoundEvent infrasoundSound() {
        return ModSounds.TITANO_INFRASOUND.get();
    }

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.TITANO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.TITANO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.TITANO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_RUMBLE.get();
            case STOMP, STAGGER -> ModSounds.TITANO_STEP.get();
            case CHIRP -> ModSounds.TITANO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.TITANO_RUMBLE.get();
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
        return this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.TITANO_CALF.get() : ModSounds.TITANO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TITANO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 3.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TITANO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 2.4F;
    }
}
