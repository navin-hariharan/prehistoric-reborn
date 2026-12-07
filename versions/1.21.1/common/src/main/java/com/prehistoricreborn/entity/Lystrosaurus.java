package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.LystrosaurusConfig;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetMode;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lystrosaurus - "shovel lizard": a pig-sized dicynodont, a plant-eating SYNAPSID (a distant cousin of the mammals, not a
 * dinosaur) with a short, high skull, a steeply down-turned horny beak and a pair of tusks, a stocky barrel of a body on
 * sprawling digging legs, and a stubby tail. It lived through the Great Dying (the end-Permian extinction, ~252 million
 * years ago) and then was everywhere: in the earliest Triassic of South Africa's Karoo, India, China, Russia and
 * Antarctica, perhaps nine land animals in ten were Lystrosaurus; it likely dug burrows. On screen: Walking with Monsters
 * (the survivors' herds of the Early Triassic), Jurassic World Dominion (the Amber Clave market's fighting Lystrosaurus
 * that bites Delacourt and won't let go) and the park games (Jurassic World Evolution 2); in ARK: Survival Evolved the
 * "Lystro" is a hand-fed tame whose petting makes its tribe learn faster. A tameable small pet ({@link SmallPetDinosaur});
 * its model is the Dimetrodon's sprawling synapsid frame made stocky (LystrosaurusPoser). Its own:
 * <ul>
 *   <li><b>The den</b>: it scrapes a den in the ground and sleeps sunk down in it - hard to hurt, unseen by hunters;
 *       chased near home, it runs back to its den and goes to ground.</li>
 *   <li><b>The survivor</b>: poison, wither and hunger don't touch it, it shrugs off heat (half damage from fire, none from
 *       magma), and once a day a blow that would kill it leaves it alive on a heart - and it bolts for its den.</li>
 *   <li><b>Eats almost anything green</b>, and <b>digs with its tusks</b>: grass, ferns, flowers, berries, crops, leaves,
 *       roots it grubs up when there is nothing green; a tamed one now and then digs something up for its owner.</li>
 *   <li><b>The fast learner</b> (ARK): groom your tamed one with a brush and you (and the players on your side near it)
 *       get more experience from every orb for a few minutes - while you stay near it.</li>
 *   <li><b>The clinging bite</b> (Jurassic World Dominion): its bite holds on - the bitten are slowed for a few seconds.</li>
 * </ul>
 * Five colour schemes: Dominion, Survivor (ARK), Karoo, Great Dying and Triassic (Walking with Monsters); a hatchling
 * takes a parent's. Tamed by hand-feeding, like ARK's: flowers (the rarer the better: a torchflower or a pitcher plant
 * almost always) and sweet berries.
 */
public class Lystrosaurus extends SmallPetDinosaur {

    /** Renderer scale (the model is built at 1.4x): ~1.25 blocks from beak to tail tip, the back ~0.4 blocks up. */
    public static final float LYSTRO_MODEL_SCALE = 0.2F;
    public static final String[] VARIANT_NAMES = {"dominion", "survivor", "karoo", "great_dying", "triassic"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/lystrosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/lystrosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Its diet (ARK's Lystro: rare flowers and berries): a torchflower or a pitcher plant tames it almost at once, sweet
     * berries and the common flowers often; it eats almost any plant besides.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.8F, 4.0F, Items.TORCHFLOWER, Items.PITCHER_PLANT)
            .favourite(0.3F, 3.0F, Items.SWEET_BERRIES, Items.POPPY, Items.DANDELION, Items.CORNFLOWER, Items.AZURE_BLUET,
                    Items.OXEYE_DAISY, Items.ALLIUM, Items.BLUE_ORCHID, Items.LILY_OF_THE_VALLEY)
            .food(0.12F, 3.0F, Items.CARROT, Items.POTATO, Items.BEETROOT, Items.APPLE, Items.MELON_SLICE, Items.GLOW_BERRIES, Items.WHEAT)
            .food(0.05F, 2.0F, Items.KELP, Items.DRIED_KELP, Items.SUGAR_CANE, Items.CACTUS, Items.BAMBOO)
            .treat(1.5F, Items.SHORT_GRASS, Items.TALL_GRASS, Items.FERN, Items.LARGE_FERN, Items.WHEAT_SEEDS, Items.HANGING_ROOTS,
                    Items.OAK_LEAVES, Items.BIRCH_LEAVES, Items.MOSS_BLOCK)
            .build();

    /** What its tusks turn up for its owner now and then. */
    private static final Item[] DUG_UP = {Items.CARROT, Items.POTATO, Items.POTATO, Items.BEETROOT, Items.CARROT, Items.BONE, Items.FLINT};
    /** XP orbs it has already boosted (so a boost never boosts itself). */
    private static final String BOOSTED = "prehistoricreborn_lystro_boost";

    /** Synced pet flags: down in its den; digging; being groomed. */
    private static final int FLAG_DEN = FLAG_SPECIES_1;
    private static final int FLAG_DIG = FLAG_SPECIES_2;
    private static final int FLAG_GROOMED = FLAG_SPECIES_3;

    // ---- the den
    @Nullable
    private BlockPos denPos;
    private int denTicks;
    private int denCooldown = 100;
    // ---- digging
    private int digTicks;
    private boolean digForOwner;
    private int digCooldown = 1200;
    // ---- the survivor
    private long survivedAt = -24000L;
    // ---- the fast learner: player -> game time the boost ends
    private final Map<UUID, Long> learners = new HashMap<>();
    private int groomTicks;
    // client: the poser's blends
    public float denAnim, denAnimO, digAnim, digAnimO, petAnim, petAnimO;

    public Lystrosaurus(EntityType<? extends Lystrosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        // the big head on its short neck, the stub of a tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 2.1F, 0.0F);
        this.placePart("neck", 1.4F, 0.0F);
        this.placePart("tail_base", -1.1F, 0.0F);
        this.placePart("tail_mid", -1.3F, 0.0F);
        this.placePart("tail_tip", -1.5F, 0.0F);
    }

    public static AttributeSupplier.Builder createLystrosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a plant-eater: it never lies in wait and never goes for meat
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.addPetGoals();                                          // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new GoToDenGoal(this));         // chased near home: back to the den
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 10.0D, 1));   // what it dug up, to its owner's feet
        this.goalSelector.addGoal(7, new CropGoal(this));            // grass, ferns, flowers, berries, crops, leaves - or roots
        this.goalSelector.addGoal(9, new PetPackGoal(this, 10.0D));  // the herd keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Lystrosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isInDen()) return name + " (in its den)";
        return this.isTame() ? name + " (tamed)" : name;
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
        return LYSTRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** It never hunts. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    /** Every hunter takes one when hungry - unless it is down in its den. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isInDen() || predator.isHerbivore() || predator.isBaby() || predator instanceof Lystrosaurus) return false;
        return super.isQuarryFor(predator);
    }

    public boolean isInDen() {
        return this.petFlag(FLAG_DEN);
    }

    public boolean isDigging() {
        return this.petFlag(FLAG_DIG);
    }

    public boolean isGroomed() {
        return this.petFlag(FLAG_GROOMED);
    }

    @Nullable
    public BlockPos getDenPos() {
        return this.denPos;
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return LystrosaurusConfig.taming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.LYSTRO_CALL.get();
    }

    /** Tamed: only what it dug up itself (the fetch goal carries it over). */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame() && this.isFood(stack)) this.eatHeld();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.BRUSH) && this.isTame() && this.isOwnedBy(player)) {
            if (this.level().isClientSide()) return InteractionResult.CONSUME;
            this.groom(player, stack, hand);
            return InteractionResult.SUCCESS;
        }
        if (!this.level().isClientSide() && this.isInDen() && this.isOwnedBy(player)) this.leaveDen();
        return super.mobInteract(player, hand);
    }

    // =========================================================================== the fast learner (ARK)

    /** Groomed with a brush by its owner: the owner and the players on their side near it learn faster for a while. */
    private void groom(Player owner, ItemStack brush, InteractionHand hand) {
        if (this.isInDen()) this.leaveDen();
        this.groomTicks = 60;
        this.setPetFlag(FLAG_GROOMED, true);
        brush.hurtAndBreak(1, owner, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        this.playSound(SoundEvents.BRUSH_GENERIC, 0.8F, 1.0F);
        this.playSound(ModSounds.LYSTRO_AMBIENT.get(), 0.8F, this.getVoicePitch() * 1.1F);
        this.level().broadcastEntityEvent(this, (byte) 7);                 // hearts
        if (!LystrosaurusConfig.fastLearner()) return;
        long until = this.level().getGameTime() + LystrosaurusConfig.fastLearnerMinutes() * 1200L;
        int n = 0;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(12.0D),
                p -> p.isAlive() && !p.isSpectator() && (p == owner || this.trusts(p)))) {
            this.learners.put(p.getUUID(), until);
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.lystrosaurus.fast_learner", this.getDisplayName(),
                    (int) Math.round(LystrosaurusConfig.fastLearnerBonus() * 100.0D), LystrosaurusConfig.fastLearnerMinutes()), true);
            n++;
        }
        ModLog.info("{} is groomed: {} player(s) learn faster", ModLog.who(this), n);
    }

    /** While a learner stays within 24 blocks of it, the experience orbs about them are worth more. */
    private void tickLearners() {
        if (this.learners.isEmpty() || !(this.level() instanceof ServerLevel sl) || this.tickCount % 4 != 0) return;
        long now = sl.getGameTime();
        double bonus = LystrosaurusConfig.fastLearnerBonus();
        this.learners.entrySet().removeIf(e -> e.getValue() < now);
        if (!LystrosaurusConfig.fastLearner() || bonus <= 0.0D) return;
        for (Map.Entry<UUID, Long> e : this.learners.entrySet()) {
            Player p = sl.getPlayerByUUID(e.getKey());
            if (p == null || !p.isAlive() || p.distanceToSqr(this) > 24.0D * 24.0D) continue;
            for (ExperienceOrb orb : sl.getEntitiesOfClass(ExperienceOrb.class, p.getBoundingBox().inflate(3.0D),
                    o -> o.isAlive() && !o.getTags().contains(BOOSTED))) {
                orb.addTag(BOOSTED);
                double v = orb.getValue() * bonus;
                int extra = (int) v + (this.random.nextDouble() < v - (int) v ? 1 : 0);
                if (extra <= 0) continue;
                ExperienceOrb more = new ExperienceOrb(sl, orb.getX(), orb.getY(), orb.getZ(), extra);
                more.addTag(BOOSTED);
                sl.addFreshEntity(more);
            }
        }
    }

    public boolean isTeaching(Player p) {
        Long until = this.learners.get(p.getUUID());
        return until != null && until > this.level().getGameTime();
    }

    // =========================================================================== the den

    /** Soft ground it can scrape a den in. */
    private boolean diggable(BlockPos below) {
        BlockState s = this.level().getBlockState(below);
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.FARMLAND) || s.is(Blocks.MUD)
                || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.DIRT_PATH);
    }

    private void enterDen(int ticks) {
        this.denPos = this.blockPosition();
        this.denTicks = ticks;
        this.setPetFlag(FLAG_DEN, true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.dustUp(16);
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(24.0D), m -> m.getTarget() == this)) {
            m.setTarget(null);
            if (m instanceof IndominusRex r) r.ignoreTarget(this, 300);
        }
        ModLog.debug("{} goes to ground in its den at {}", ModLog.who(this), this.denPos);
    }

    public void leaveDen() {
        if (!this.isInDen()) return;
        this.denTicks = 0;
        this.denCooldown = 200;
        this.setPetFlag(FLAG_DEN, false);
        this.dustUp(10);
        if (this.isSleeping()) this.wakeUp();
    }

    private void dustUp(int n) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        BlockState under = this.level().getBlockState(this.blockPosition().below());
        if (under.isAir()) return;
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.15D, this.getZ(), n,
                0.3D, 0.05D, 0.3D, 0.05D);
        this.playSound(ModSounds.LYSTRO_DIG.get(), 0.6F, this.getVoicePitch());
    }

    private void tickDen() {
        if (this.denCooldown > 0) this.denCooldown--;
        boolean enabled = LystrosaurusConfig.den();
        if (this.isInDen()) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
            if (this.tickCount % 40 == 0) this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1, true, false, false));
            LivingEntity owner = this.getOwner();
            boolean called = owner != null && this.getMode() == PetMode.FOLLOW && this.distanceToSqr(owner) > 10.0D * 10.0D;
            boolean done = this.denTicks > 0 && --this.denTicks == 0 && !this.isRestTime();
            if (!enabled || this.isInWater() || called || done || this.denPos != null && this.distanceToSqr(this.denPos.getCenter()) > 4.0D
                    || this.denTicks <= 0 && !this.isRestTime() && !this.isSleeping()) {
                this.leaveDen();
            }
            return;
        }
        if (!enabled || this.denCooldown > 0 || !this.onGround() || this.isInWater() || this.isCarrying() || this.isActionLocked()) return;
        // bedtime (or a thunderstorm): it digs in where it is - or, if its den is near, goes back to it (the sleep goal moves it)
        boolean bed = this.isSleeping() || this.isRestTime() && this.getBehaviourState() == IndominusState.REST;
        boolean storm = !bed && this.level().isThundering() && (this.tickCount + this.getId()) % 40 == 0;
        if ((bed || storm) && this.getFleeFrom() == null && !(this.isTame() && this.isFollowing()) && this.diggable(this.blockPosition().below())) {
            this.enterDen(storm ? 600 : 0);                       // (a storm: it sits it out a while; bedtime: till morning)
        }
    }

    /** Chased near its den: back to the den and to ground (GoToDenGoal); there it stays a while. */
    public void reachedDen() {
        if (!this.isInDen() && this.diggable(this.blockPosition().below())) this.enterDen(300 + this.random.nextInt(200));
    }

    // =========================================================================== digging with the tusks

    /** Digs here a while: for roots to eat, or (tamed) to turn something up for its owner. */
    public void startDig(boolean forOwner) {
        this.digTicks = 50;
        this.digForOwner = forOwner;
        this.setPetFlag(FLAG_DIG, true);
        this.getNavigation().stop();
        this.playAction(IndominusAction.SCRATCH);
    }

    private void tickDig() {
        if (this.digCooldown > 0) this.digCooldown--;
        if (this.digTicks > 0) {
            this.getNavigation().stop();
            if (this.tickCount % 10 == 0) this.dustUp(5);
            if (--this.digTicks == 0) {
                this.setPetFlag(FLAG_DIG, false);
                if (this.digForOwner) {
                    this.setHeldItem(new ItemStack(DUG_UP[this.random.nextInt(DUG_UP.length)]));
                    this.playAction(IndominusAction.CHIRP, true);                // "look what I found"
                    ModLog.debug("{} digs up {} for its owner", ModLog.who(this), this.getHeldItem());
                } else {
                    this.onAte();                                   // the roots it grubbed up
                    this.playAction(IndominusAction.CHEW);
                }
            }
        }
    }

    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.digCooldown > 0 || this.digTicks > 0 || !LystrosaurusConfig.tuskDigging() || this.isCarrying() || this.isSitting()
                || this.isInDen() || this.getTarget() != null || this.getFleeFrom() != null || !this.onGround() || this.isActionLocked()
                || this.distanceToSqr(owner) > 16.0D * 16.0D) return;
        this.digCooldown = 3600 + this.random.nextInt(3600);
        if (this.diggable(this.blockPosition().below())) this.startDig(true);
        else this.digCooldown = 200;
    }

    // =========================================================================== the survivor

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (LystrosaurusConfig.survivor() && (effect.is(MobEffects.POISON) || effect.is(MobEffects.WITHER) || effect.is(MobEffects.HUNGER))) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        if (this.isInDen() && source.getEntity() != null) this.leaveDen();
        if (LystrosaurusConfig.survivor() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.is(DamageTypes.HOT_FLOOR)) return false;               // magma: nothing to it
            if (source.is(DamageTypeTags.IS_FIRE)) amount *= 0.5F;           // the heat of the Triassic hothouse
            long now = this.level().getGameTime();
            if (amount >= this.getHealth() && this.getHealth() > 1.0F && now - this.survivedAt >= 24000L) {
                this.survivedAt = now;
                amount = this.getHealth() - 2.0F;
                ModLog.info("{} SURVIVES a killing blow (the survivor of the Great Dying)", ModLog.who(this));
                this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2, true, false, true));
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, true, false, true));
                if (source.getEntity() != null) this.flee(source.getEntity(), 160);
                this.playSound(ModSounds.LYSTRO_CALL.get(), 1.2F, this.getVoicePitch() * 1.2F);
                if (amount <= 0.0F) return false;
            }
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== the clinging bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (action == IndominusAction.BITE && LystrosaurusConfig.clingingBite() && target != null && target.isAlive() && !this.isBaby()
                && this.distanceTo(target) < 1.5D + target.getBbWidth() * 0.5D) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
        }
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        this.denAnimO = this.denAnim;
        this.digAnimO = this.digAnim;
        this.petAnimO = this.petAnim;
        this.denAnim = Mth.approach(this.denAnim, this.isInDen() ? 1.0F : 0.0F, 0.06F);
        this.digAnim = Mth.approach(this.digAnim, this.isDigging() ? 1.0F : 0.0F, 0.15F);
        this.petAnim = Mth.approach(this.petAnim, this.isGroomed() ? 1.0F : 0.0F, 0.1F);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.groomTicks > 0 && --this.groomTicks == 0) this.setPetFlag(FLAG_GROOMED, false);
        this.tickDen();
        this.tickDig();
        this.tickLearners();
    }

    /** Active by day; asleep (in its den) at night. */
    @Override
    public boolean isRestTime() {
        return this.level().isNight();
    }

    // =========================================================================== saving & Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.denPos != null) tag.putLong("DenPos", this.denPos.asLong());
        tag.putBoolean("InDen", this.isInDen());
        tag.putInt("DenTicks", this.denTicks);
        tag.putLong("SurvivedAt", this.survivedAt);
        tag.putInt("DigCooldown", this.digCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.denPos = tag.contains("DenPos") ? BlockPos.of(tag.getLong("DenPos")) : null;
        this.setPetFlag(FLAG_DEN, tag.getBoolean("InDen"));
        this.denTicks = tag.getInt("DenTicks");
        if (tag.contains("SurvivedAt")) this.survivedAt = tag.getLong("SurvivedAt");
        if (tag.contains("DigCooldown")) this.digCooldown = tag.getInt("DigCooldown");
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        long left = 24000L - (this.level().getGameTime() - this.survivedAt);
        if (left > 0L) data.putBoolean("LystroSpent", true);
        if (!this.learners.isEmpty()) data.putInt("LystroLearners", this.learners.size());
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.lystrosaurus.colours",
                Component.translatable("variant.prehistoricreborn.lystrosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isInDen()) lines.add(Component.translatable("jade.prehistoricreborn.lystrosaurus.den").withStyle(ChatFormatting.GOLD));
        if (this.isDigging()) lines.add(Component.translatable("jade.prehistoricreborn.lystrosaurus.digging").withStyle(ChatFormatting.GRAY));
        if (data.getInt("LystroLearners") > 0) {
            lines.add(Component.translatable("jade.prehistoricreborn.lystrosaurus.learners", data.getInt("LystroLearners")).withStyle(ChatFormatting.GREEN));
        }
        if (data.getBoolean("LystroSpent")) lines.add(Component.translatable("jade.prehistoricreborn.lystrosaurus.survived").withStyle(ChatFormatting.DARK_RED));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return LystrosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return LystrosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return LystrosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return LystrosaurusConfig.armor();
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Lystrosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LYSTROSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Lystrosaurus baby = ModEntities.LYSTROSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Lystrosaurus l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkLystrosaurusSpawnRules(EntityType<Lystrosaurus> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                      net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds (the Protoceratops' and Dimetrodon's recordings: grunts and snorts)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            // the loud call only when it means it (alarmed, threatened); its everyday voice is the soft grunt, rationed
            // by the VoiceGate - and eating, nuzzling, yawning make no voice at all (it used to grunt on every mouthful)
            case ROAR -> this.isBaby() ? ModSounds.LYSTRO_CHIRP.get() : ModSounds.LYSTRO_CALL.get();
            case RUMBLE, CHIRP -> this.isBaby() ? ModSounds.LYSTRO_CHIRP.get() : ModSounds.LYSTRO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.LYSTRO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP -> ModSounds.LYSTRO_THREAT.get();
            case SCRATCH -> ModSounds.LYSTRO_DIG.get();
            case NUZZLE, EGG_NUDGE, YAWN -> null;
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isActionLocked() || this.getBehaviourState() == IndominusState.SLEEP) return null;
        return this.isBaby() ? ModSounds.LYSTRO_CHIRP.get() : ModSounds.LYSTRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LYSTRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LYSTRO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.LYSTRO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.25F;
    }

    // =========================================================================== its goals

    /** Chased near home: it runs back to its den and goes to ground there. */
    static final class GoToDenGoal extends Goal {
        private final Lystrosaurus l;

        GoToDenGoal(Lystrosaurus l) {
            this.l = l;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            BlockPos den = this.l.denPos;
            return LystrosaurusConfig.den() && den != null && !this.l.isInDen() && this.l.getFleeFrom() != null && !this.l.isSitting()
                    && this.l.distanceToSqr(den.getCenter()) < 14.0D * 14.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            BlockPos den = this.l.denPos;
            if (den != null) this.l.getNavigation().moveTo(den.getX() + 0.5D, den.getY(), den.getZ() + 0.5D, 1.5D);
        }

        @Override
        public void tick() {
            BlockPos den = this.l.denPos;
            if (den == null) return;
            if (this.l.distanceToSqr(den.getCenter()) < 1.6D * 1.6D) {
                this.l.reachedDen();
            } else if (this.l.getNavigation().isDone()) {
                this.l.getNavigation().moveTo(den.getX() + 0.5D, den.getY(), den.getZ() + 0.5D, 1.5D);
            }
        }
    }

    /**
     * Cropping: when hungry it walks to the nearest green thing - grass, ferns, flowers, berries (it strips the bush), ripe
     * crops (mobGriefing: it eats them back to seedlings), leaves within reach - and eats it; with nothing green near, it
     * digs for roots with its tusks.
     */
    static final class CropGoal extends Goal {
        private final Lystrosaurus l;
        @Nullable
        private BlockPos plant;
        private int ticks;

        CropGoal(Lystrosaurus l) {
            this.l = l;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean edible(BlockPos p, BlockState s) {
            if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN) || s.is(BlockTags.SMALL_FLOWERS)) return true;
            if (s.getBlock() instanceof SweetBerryBushBlock) return s.getValue(SweetBerryBushBlock.AGE) >= 2;
            if (s.getBlock() instanceof CropBlock c) return c.isMaxAge(s);
            return s.is(BlockTags.LEAVES) && p.getY() <= this.l.blockPosition().getY() + 1;
        }

        @Override
        public boolean canUse() {
            if (!this.l.wantsFood() || this.l.isSitting() || this.l.isInDen() || this.l.isCarrying() || this.l.getTarget() != null
                    || this.l.getFleeFrom() != null || this.l.isSleeping() || (this.l.tickCount + this.l.getId()) % 20 != 0) return false;
            BlockPos at = this.l.blockPosition();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, -1, -6), at.offset(6, 2, 6))) {
                BlockState s = this.l.level().getBlockState(p);
                if (!this.edible(p, s)) continue;
                double d = p.distSqr(at);
                if (d < bestD) {
                    bestD = d;
                    best = p.immutable();
                }
            }
            this.plant = best;
            if (best == null && LystrosaurusConfig.tuskDigging() && this.l.digTicks <= 0 && this.l.onGround()
                    && this.l.diggable(at.below())) {
                this.l.startDig(false);                            // nothing green: roots
                return false;
            }
            return best != null;
        }

        @Override
        public void start() {
            this.ticks = 160;
            if (this.plant != null) this.l.getNavigation().moveTo(this.plant.getX() + 0.5D, this.plant.getY(), this.plant.getZ() + 0.5D, 1.0D);
        }

        @Override
        public boolean canContinueToUse() {
            return this.plant != null && this.ticks > 0 && this.l.getTarget() == null && this.l.getFleeFrom() == null && !this.l.isSitting();
        }

        @Override
        public void tick() {
            this.ticks--;
            BlockPos p = this.plant;
            if (p == null) return;
            this.l.getLookControl().setLookAt(p.getX() + 0.5D, p.getY() + 0.3D, p.getZ() + 0.5D);
            if (this.l.distanceToSqr(p.getCenter()) > 1.8D * 1.8D) {
                if (this.l.getNavigation().isDone()) this.l.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.0D);
                return;
            }
            Level level = this.l.level();
            BlockState s = level.getBlockState(p);
            if (this.edible(p, s)) {
                boolean grief = level instanceof ServerLevel sl && sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                if (s.getBlock() instanceof SweetBerryBushBlock) {
                    level.setBlock(p, s.setValue(SweetBerryBushBlock.AGE, 1), 2);
                } else if (s.getBlock() instanceof CropBlock c) {
                    if (grief) level.setBlock(p, c.getStateForAge(0), 2);
                } else if (grief && !s.is(BlockTags.LEAVES)) {
                    level.destroyBlock(p, false, this.l);
                }
                this.l.playAction(IndominusAction.CHEW);
                this.l.onAte();
            }
            this.plant = null;
        }
    }
}
