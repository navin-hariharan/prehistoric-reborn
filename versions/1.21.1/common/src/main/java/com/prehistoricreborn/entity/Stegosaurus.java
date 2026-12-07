package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Stegosaurus stenops, the plated dinosaur of the Late Jurassic Morrison Formation - on the shared herbivore brain
 * ({@link HerbivoreDinosaur}: grazing, herds with a leader, keeping watch, defending its calves, imprinting) and the
 * shared quadruped rig (QuadrupedModel). Its own:
 * <ul>
 *   <li><b>The thagomizer</b> (palaeontology: an Allosaurus tail vertebra holed by a Stegosaurus spike): it doesn't
 *       charge - it turns side-on and SWINGS its tail sideways, the four long spikes raking everything round its hind
 *       quarters: heavy damage, a big knockback and a bleeding wound (laceration) that deepens with every hit.</li>
 *   <li><b>The plates flush red</b>: their skin is laced with blood vessels; when it is alarmed - startled, threatened,
 *       fighting or fleeing - blood floods them and they flush crimson (the renderer fades in
 *       textures/entity/stegosaurus/&lt;variant&gt;_flush.png), and fade back when it calms down.</li>
 *   <li><b>Parents defending a calf</b> (The Lost World: Sarah and the baby Stegosaurus): it isn't territorial - it
 *       ignores players who keep their distance - but come near its calves and it warns you off, then swings at you.
 *       A stranger who grabs at (right-clicks) a calf makes it cry out, and every adult close by comes for them.</li>
 *   <li><b>A small brain, easily startled</b>: a loud noise close by (an explosion, a fuse, a door slammed, something
 *       landing next to it) or a blow from behind makes it jump - an alarm honk, plates flushing - and lash out with
 *       the tail at whatever is behind it, before it has worked out what is there.</li>
 *   <li><b>A gentle grazer</b> (Jurassic World's Gyrosphere valley, Camp Cretaceous): slow, browsing low ferns and
 *       bushes (a low browser: leaves up to ~3 blocks up), lives in small herds that tolerate people; calves follow their
 *       mother, or imprint on the player who hatches or feeds them (Bumpy's friends) and follow them about.</li>
 *   <li><b>The sick Stegosaurus</b> (the Jurassic Park novel, where it is the Stegosaurus that falls sick): eating lilac
 *       poisons it - it lies down, breathing heavily, plates pale; a bucket of milk cures it.</li>
 *   <li><b>Armoured, but beatable</b>: the throat ossicles and the plates (good armour), but slow and not as sturdy as
 *       a Triceratops: the big hunters take a lone or weak adult, or a calf.</li>
 *   <li>Four colour schemes: Sorna (the films), Morrison, Fern and Dusk; a calf takes a parent's.</li>
 * </ul>
 */
public class Stegosaurus extends HerbivoreDinosaur {

    /** Renderer scale: ~4.5 blocks to the tips of the biggest plates, ~10 blocks from the beak to the thagomizer. */
    public static final float STEGO_MODEL_SCALE = 0.95F;
    public static final String[] VARIANT_NAMES = {"sorna", "morrison", "fern", "dusk"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_FLUSH = SynchedEntityData.defineId(Stegosaurus.class, EntityDataSerializers.BOOLEAN);
    /** How long the lilac poisoning lasts (ticks). */
    private static final int SICK_TICKS = 6000;
    /** The thagomizer's reach (blocks from its centre, adult) and the half-angle of the arc behind it it sweeps. */
    private static final double SWING_REACH = 6.5D;
    private static final float SWING_ARC = 115.0F;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/stegosaurus/" + VARIANT_NAMES[i];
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

    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** > 0 while it is sick (lilac poisoning). Saved. */
    private int sickTicks;
    private int breathCooldown;
    /** > 0 for a while after a fright (the plates stay flushed). */
    private int startledTicks;
    private int startleCooldown;

    public Stegosaurus(EntityType<? extends Stegosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        // the small low head, the short neck, the long tail with the thagomizer (adult offsets in blocks)
        this.placePart("head", 4.6F, 0.6F);
        this.placePart("neck", 3.2F, 1.2F);
        this.placePart("tail_base", -2.4F, 2.0F);
        this.placePart("tail_mid", -4.0F, 1.7F);
        this.placePart("tail_tip", -5.6F, 1.4F);
    }

    public static AttributeSupplier.Builder createStegosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLUSH, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Stegosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isSick()) return name + " (sick)";
        if (this.isPlatesFlushed()) return name + " (plates flushed)";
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
        return STEGO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its tail. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** Blood floods the plates when it is alarmed (synced: the client fades the flush overlay in and out). */
    public boolean isPlatesFlushed() {
        return this.entityData.get(DATA_FLUSH);
    }

    /** (Drives the shared animation state's flare value, which the renderer uses for the flush overlay.) */
    @Override
    public boolean isFrillFlared() {
        return this.isPlatesFlushed();
    }

    private void updateFlush() {
        boolean alarmed = !this.isSick() && this.isAlive() && IndominusConfig.stegoPlateFlush()
                && (this.startledTicks > 0 || this.getTarget() != null || this.isFleeing()
                || this.getBehaviourState() == IndominusState.THREAT
                || this.getLastHurtByMob() != null && this.tickCount - this.getLastHurtByMobTimestamp() < 100);
        if (alarmed != this.isPlatesFlushed()) this.entityData.set(DATA_FLUSH, alarmed);
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    /** Not territorial - except round its calves (The Lost World): then it warns off, and swings at, anyone close. */
    @Override
    public boolean territorial() {
        return IndominusConfig.stegoGuardsCalves() && !this.calvesNear(14.0D).isEmpty();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.stegoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.6D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** A low browser: ferns, bushes and low leaves, about 3 blocks up at most. */
    @Override
    public int browseReach() {
        return 3;
    }

    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 14.0D;
    }

    @Override
    public boolean isLethargic() {
        return this.isSick();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.MOSS_BLOCK)
                || stack.is(Items.OAK_LEAVES) || stack.is(Items.BIRCH_LEAVES);
    }

    // =========================================================================== the thagomizer

    /** Is it within the sweep of the tail: round the hind quarters and the sides (the tail swings sideways)? */
    @Override
    public boolean canWhip(LivingEntity target) {
        double reach = SWING_REACH * this.sizeScale() / MODEL_SCALE;
        return target.isAlive() && this.inArc(target, SWING_REACH, SWING_ARC, true)
                && this.distanceTo(target) < reach + target.getBbWidth() * 0.5D
                && Math.abs(target.getY() - this.getY()) < 4.0D * this.sizeScale() / MODEL_SCALE;
    }

    /** The tail swing lands: the spikes rake everything in the sweep - hard, thrown aside, bleeding. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.TAIL_WHIP) {
            double reach = SWING_REACH * this.sizeScale() / MODEL_SCALE + 1.5D;
            AABB area = this.getBoundingBox().inflate(reach, 2.0D, reach);
            List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != this && e.isAlive() && (e == target || this.isHuntable(e))
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
            for (LivingEntity e : hits) {
                if (!this.canWhip(e)) continue;
                ModLog.info("{} THAGOMIZER hits {}", ModLog.who(this), ModLog.who(e));
                this.hurtOne(e, 1.6F, 2.6F);
                if (e.isAlive() && !this.isBaby()) {
                    Vec3 side = new Vec3(e.getX() - this.getX(), 0.0D, e.getZ() - this.getZ());
                    if (side.lengthSqr() > 1.0E-4D) side = side.normalize();
                    e.push(side.x * 0.6D, 0.35D, side.z * 0.6D);
                    e.hurtMarked = true;
                    if (IndominusConfig.stegoThagomizerBleeds()) {
                        MobEffectInstance old = e.getEffect(ModEffects.LACERATION.delegate());
                        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
                        e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
                    }
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== a small brain: easily startled

    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || this.isBaby()) return;
        double d = this.position().distanceTo(pos);
        boolean loud = kind.alarming && d < 24.0D || (kind == SoundKind.IMPACT || kind == SoundKind.MECHANISM) && d < 6.0D;
        if (loud) this.startle(source instanceof LivingEntity l ? l : null);
    }

    /** A fright: it jumps, honks, its plates flush - and the tail lashes out at whatever is behind it. */
    public void startle(@Nullable LivingEntity cause) {
        if (!IndominusConfig.stegoStartle() || this.startleCooldown > 0 || this.isSick() || this.isSleeping()
                || this.isDeadOrDying()) return;
        this.startleCooldown = 120;
        this.startledTicks = 100;
        ModLog.info("{} is STARTLED{}", ModLog.who(this), cause == null ? "" : " by " + ModLog.who(cause));
        if (!this.isActionLocked()) this.playAction(IndominusAction.STARTLE);
        LivingEntity behind = null;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SWING_REACH),
                e -> e != this && !(e instanceof Stegosaurus) && !this.isFriend(e) && this.canWhip(e)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            behind = e;
            break;
        }
        if (behind != null && !this.isAttacking()) {
            ModLog.info("{} lashes out at {} behind it", ModLog.who(this), ModLog.who(behind));
            this.startAttack(IndominusAction.TAIL_WHIP, behind);
        }
    }

    // =========================================================================== The Lost World: the crying calf

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.MILK_BUCKET) && this.isSick()) {
            if (!this.level().isClientSide()) {
                this.cure();
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.stegosaurus.cured"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        if (stack.is(Items.LILAC)) {
            if (!this.level().isClientSide()) {
                this.playAction(IndominusAction.CHEW);
                this.poison();
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        // a stranger grabbing at a calf that doesn't know them: it cries out and the parents come for them
        if (this.isBaby() && stack.isEmpty() && !this.isFriend(player) && !player.isCreative() && IndominusConfig.stegoGuardsCalves()) {
            List<Stegosaurus> adults = this.level().getEntitiesOfClass(Stegosaurus.class, this.getBoundingBox().inflate(24.0D),
                    s -> this.isSameSpecies(s) && s.isAlive() && !s.isBaby() && !s.isFriend(player));
            if (!adults.isEmpty()) {
                if (!this.level().isClientSide()) {
                    ModLog.info("{} CRIES OUT - {} grabbed at it", ModLog.who(this), player.getName().getString());
                    this.playAction(IndominusAction.CHIRP, true);
                    this.fleeFrom(player, 100);
                    for (Stegosaurus s : adults) {
                        s.startle(player);
                        s.engage(player, 1200);
                    }
                    player.displayClientMessage(Component.translatable("message.prehistoricreborn.stegosaurus.calf_cries"), true);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide());
            }
        }
        return super.mobInteract(player, hand);
    }

    // =========================================================================== the sick Stegosaurus (the novel)

    public boolean isSick() {
        return this.sickTicks > 0;
    }

    @Override
    protected void onGrazed(BlockState plant) {
        if (plant.is(Blocks.LILAC)) this.poison();
    }

    public void poison() {
        if (!IndominusConfig.stegoSickness() || this.level().isClientSide() || this.isSick()) return;
        ModLog.info("{} ate lilac - it is SICK", ModLog.who(this));
        this.sickTicks = SICK_TICKS + this.random.nextInt(1200);
        this.setTarget(null);
        this.getNavigation().stop();
        this.playAction(IndominusAction.STAGGER);
    }

    public void cure() {
        if (!this.isSick()) return;
        ModLog.info("{} is cured", ModLog.who(this));
        this.sickTicks = 0;
        this.setBehaviourState(IndominusState.IDLE);
        this.playAction(IndominusAction.GET_UP);
    }

    private void tickSickness() {
        if (this.sickTicks <= 0) return;
        if (--this.sickTicks == 0) {
            this.cure();
            return;
        }
        this.getNavigation().stop();
        IndominusState s = this.getBehaviourState();
        if (s != IndominusState.REST && s != IndominusState.SLEEP) this.setBehaviourState(IndominusState.REST);
        this.claimState();
        if (--this.breathCooldown <= 0) {
            this.breathCooldown = 70 + this.random.nextInt(50);
            this.playSound(ModSounds.STEGO_SICK.get(), 1.2F, 0.85F + this.random.nextFloat() * 0.1F);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickSickness();
        if (this.startledTicks > 0) this.startledTicks--;
        if (this.startleCooldown > 0) this.startleCooldown--;
        this.updateFlush();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasSick = this.isSick();
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (wasSick && this.getHealth() < this.getMaxHealth() * 0.5F) this.sickTicks = Math.min(this.sickTicks, 200);
            // struck from behind: it jumps and the tail lashes back before it has turned to look
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && this.inArc(attacker, 10.0D, 100.0F, true)) {
                this.startle(attacker);
            }
        }
        return result;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.stegoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.stegoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.stegoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.stegoArmor();
    }

    // =========================================================================== breeding: a male and a female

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
        int colours = mate instanceof Stegosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.STEGOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Stegosaurus baby = ModEntities.STEGOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Stegosaurus s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkStegosaurusSpawnRules(EntityType<Stegosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Sick", this.sickTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.sickTicks = tag.getInt("Sick");
    }

    // =========================================================================== sounds (the Stegosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.STEGO_CALF.get() : ModSounds.STEGO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.STEGO_ATTACK.get();
            case STARTLE -> this.isBaby() ? ModSounds.STEGO_CALF.get() : ModSounds.STEGO_ALARM.get();
            case HISS, SNARL, FRILL_DISPLAY -> this.isBaby() ? ModSounds.STEGO_CALF.get() : ModSounds.STEGO_ALARM.get();
            case STOMP, STAGGER -> ModSounds.STEGO_STEP.get();
            case CHIRP -> ModSounds.STEGO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.STEGO_CALF.get() : ModSounds.STEGO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 1.8F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSick()) return null;
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.STEGO_CALF.get() : ModSounds.STEGO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STEGO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STEGO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.9F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.STEGO_STEP.get();
    }
}
