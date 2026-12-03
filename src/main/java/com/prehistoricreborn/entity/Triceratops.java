package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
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
import org.jetbrains.annotations.Nullable;

/**
 * Triceratops horridus, the three-horned face of the Late Cretaceous - the first herbivore, built on the shared
 * herbivore brain ({@link HerbivoreDinosaur}: grazing, herds with a leader, keeping watch, defending its calves,
 * territory, contests, imprinting) and the shared quadruped rig (QuadrupedModel). Its own:
 * <ul>
 *   <li><b>The horn charge</b> (The Lost World's Triceratops wrecking the hunters' camp; the rhino of the dinosaurs):
 *       it squares up, paws the ground and snorts, then charges head-down in a straight line, smashing through
 *       glass, fences and doors; the brow horns gore whatever they meet - thrown into the air and dazed. Up close it
 *       hooks with its horns. It can barely turn mid-charge: step aside and it thunders past.</li>
 *   <li><b>Territorial</b>: come within ~12 blocks of an adult (more with calves about) and it turns to face you, frill
 *       up, bellowing and pawing the ground; back off and it calms down, keep coming and it charges.</li>
 *   <li><b>A herd that stands its ground</b> (the Jurassic World and Dominion herds): the oldest adult leads; a predator
 *       coming is faced in a threat display - head low, the horns and the frill to the front - and charged if it comes
 *       close or goes for the herd; calves run in among the adults. It defends its calves ferociously.</li>
 *   <li><b>The frill display and horn-locking contests</b> (palaeontology: the healed horn wounds on real skulls):
 *       rival males flare their frills, lock horns and shove until one gives way.</li>
 *   <li><b>The sick Triceratops</b> (Jurassic Park): eating lilac (the film's West Indian lilac) poisons it - it lies
 *       down, breathing heavily, and won't get up or eat for a few minutes. A bucket of milk cures it.</li>
 *   <li><b>Gentle calves</b> (Jurassic World's petting zoo, Camp Cretaceous' Bumpy): a calf imprints on the player who
 *       hatches or feeds it, follows them about and loves being petted; grown up, it never charges them and comes
 *       to their defence.</li>
 *   <li><b>Sturdy</b>: a thick hide and a bony frill (high armour and health, hard to knock back). A hungry T. rex - or
 *       any big hunter - takes a lone or weak adult, or a calf; it won't take on a healthy herd unless it is starving.</li>
 *   <li>Four colour schemes: Nublar (the films), Hell Creek, Prairie and Slate; a calf takes a parent's.</li>
 * </ul>
 */
public class Triceratops extends HerbivoreDinosaur {

    /** Renderer scale: ~3.5 blocks to the top of the back, ~10.5 blocks from the beak to the tail tip. */
    public static final float TRIKE_MODEL_SCALE = 0.95F;
    public static final String[] VARIANT_NAMES = {"nublar", "hell_creek", "prairie", "slate"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** How long the lilac poisoning lasts (ticks). */
    private static final int SICK_TICKS = 6000;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/triceratops/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/triceratops/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** > 0 while it is sick (lilac poisoning). Saved. */
    private int sickTicks;
    private int breathCooldown;

    public Triceratops(EntityType<? extends Triceratops> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the huge head with its frill, the short neck, the thick tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.85F, 0.9F);
        this.placePart("neck", 3.75F, 1.35F);
        this.placePart("tail_base", -2.25F, 1.65F);
        this.placePart("tail_mid", -3.75F, 0.9F);
        this.placePart("tail_tip", -5.6F, 0.6F);
    }

    public static AttributeSupplier.Builder createTriceratopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 130.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Triceratops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isSick()) return name + " (sick)";
        if (this.isCharging()) return name + " (charging)";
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
        return TRIKE_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with, and no stomp of a biped: it fights with its horns. */
    @Override
    public boolean canClaw(net.minecraft.world.entity.LivingEntity target) {
        return false;
    }

    /** The frill flushes and flares in its threat display and while it charges (client: the model fans it out). */
    @Override
    public boolean isFrillFlared() {
        return this.getBehaviourState() == IndominusState.THREAT || this.isCharging();
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.trikeTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.trikeWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.55D);
    }

    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    @Override
    public int maxHerdSize() {
        return 10;
    }

    @Override
    public double herdRadius() {
        return 16.0D;
    }

    @Override
    public float chargeDamage() {
        return 1.8F;
    }

    @Override
    public boolean isLethargic() {
        return this.isSick();
    }

    // =========================================================================== the sick Triceratops (Jurassic Park)

    public boolean isSick() {
        return this.sickTicks > 0;
    }

    @Override
    protected void onGrazed(BlockState plant) {
        if (plant.is(Blocks.LILAC)) this.poison();
    }

    /** Poisoned (lilac): it lies down, breathing heavily, and won't eat or get up for a few minutes. */
    public void poison() {
        if (!IndominusConfig.trikeSickness() || this.level().isClientSide() || this.isSick()) return;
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
        if (--this.breathCooldown <= 0) {                      // the slow, laboured breathing
            this.breathCooldown = 70 + this.random.nextInt(50);
            this.playSound(ModSounds.TRIKE_SICK.get(), 1.2F, 0.85F + this.random.nextFloat() * 0.1F);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.MILK_BUCKET) && this.isSick()) {
            if (!this.level().isClientSide()) {
                this.cure();
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.triceratops.cured"), true);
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
        return super.mobInteract(player, hand);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickSickness();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasSick = this.isSick();
        boolean result = super.hurt(source, amount);
        // badly hurt while sick: the will to live gets it up on its feet (the poisoning wears off sooner)
        if (result && wasSick && this.getHealth() < this.getMaxHealth() * 0.5F) this.sickTicks = Math.min(this.sickTicks, 200);
        return result;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.trikeNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.trikeMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.trikeAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.trikeArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;                                          // any adult of the herd
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Triceratops && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Triceratops;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Triceratops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TRICERATOPS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Triceratops baby = ModEntities.TRICERATOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Triceratops t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkTriceratopsSpawnRules(EntityType<Triceratops> type, ServerLevelAccessor level, MobSpawnType spawnType,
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

    // =========================================================================== sounds (the Triceratops recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.TRIKE_CALF.get() : ModSounds.TRIKE_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.TRIKE_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.TRIKE_CALF.get() : ModSounds.TRIKE_SNORT.get();
            case STOMP, STAGGER -> ModSounds.TRIKE_STEP.get();
            case CHIRP -> ModSounds.TRIKE_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.TRIKE_CALF.get() : ModSounds.TRIKE_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.2F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.8F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSick()) return null;                      // (its laboured breathing: tickSickness)
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.TRIKE_CALF.get() : ModSounds.TRIKE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TRIKE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TRIKE_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TRIKE_STEP.get();
    }
}
