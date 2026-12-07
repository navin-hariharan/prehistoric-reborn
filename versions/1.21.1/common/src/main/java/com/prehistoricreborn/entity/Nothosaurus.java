package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.NothosaurusConfig;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.entity.swim.SwimProfile;
import com.prehistoricreborn.entity.swim.SwimStyle;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Salmon;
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

import java.util.EnumSet;
import java.util.List;

/**
 * Nothosaurus - the "false lizard" of the Middle Triassic shores of the Tethys sea (the German Muschelkalk, the Alps,
 * China; ~240-210 million years ago): a SAUROPTERYGIAN, the plesiosaurs' cousin from before they went fully to sea -
 * built like a seal crossed with a lizard, with a long neck, a long flat head bristling with needle fangs, paddle-like
 * limbs and webbed hind feet. It hunted fish in the shallows and hauled out on the shore. ~3 m (here ~3.4 blocks: a
 * slender, low animal). A tameable SHORE PET (the small pets' framework: SmallPetDinosaur - follows, sits, defends its
 * owner, fetches), on the quadruped rig laid out as the Deinosuchus' crocodile (NothosaurusPoser). Its own:
 * <ul>
 *   <li><b>Twice at home</b>: it waddles and galumphs over the shore like a seal (slow on land), and flies through the
 *       water - far faster swimming than walking; it dives, and swims alongside its owner.</li>
 *   <li><b>The fish trap</b>: its needle fangs interlock - it slips into the water after the fish swimming nearby and
 *       snaps them up (the shared RiverFishing), and a tamed one BRINGS some of its catch back to its owner, dropping the
 *       fish at their feet. It fetches the fish you drop too.</li>
 *   <li><b>Hauling out</b> (Walking with Dinosaurs' "Sea Monsters", 2003: the Nothosaurus colony on the beach): on a
 *       sunny day it climbs out onto the shore near the water and basks like a seal, flat on its belly, head up - healing
 *       a little.</li>
 *   <li><b>The bark</b>: it greets its owner with a bark, barks a warning at a threat, and the others nearby answer.</li>
 *   <li>Five colour schemes: Sea Monsters (Walking with Dinosaurs), Muschelkalk, Harbour Seal and Tethys - and the
 *       youngsters' dark, yellow-banded coat (Juvenile). Lays a clutch of eggs in the sand.</li>
 * </ul>
 */
public class Nothosaurus extends SmallPetDinosaur {

    /** Renderer scale: ~3.4 blocks from snout to tail tip. */
    public static final float NOTHO_MODEL_SCALE = 0.42F;
    /** The colour schemes (textures/entity/nothosaurus/<name>.png): the adults' four, then the youngsters' coat. */
    public static final String[] VARIANT_NAMES = {"sea_monsters", "muschelkalk", "harbour_seal", "tethys", "juvenile"};
    public static final int ADULT_VARIANTS = 4;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** Synced pet flags: basking hauled out, barking. */
    private static final int FLAG_BASK = FLAG_SPECIES_1, FLAG_BARK = FLAG_SPECIES_2;
    /** How it swims: the crocodilian's stroke (tail and paddles), much faster than it walks, diving after fish. */
    public static final SwimProfile SWIM = new SwimProfile(SwimStyle.CROCODILIAN, 1.7F, 0.9F, 13.0F, SwimProfile.Dive.FREE, 0.0F, 900,
            SwimProfile.Group.OTHERS);
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 4.0F, Items.COD, Items.SALMON)
            .food(0.15F, 3.0F, Items.TROPICAL_FISH, Items.COOKED_COD, Items.COOKED_SALMON)
            .food(0.07F, 2.0F, Items.INK_SAC, Items.CHICKEN, Items.RABBIT)
            .build();

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/nothosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/nothosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    @Nullable
    private RiverFishing fishing;
    private int barkTicks;
    private int barkCooldown = 100;
    // client: the poser's blends
    public float floatAnim, floatAnimO, baskAnim, baskAnimO, barkAnim, barkAnimO, carryAnim, carryAnimO, crawlAnim, crawlAnimO;

    public Nothosaurus(EntityType<? extends Nothosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        // the head out on its long neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.55F, 0.0F);
        this.placePart("neck", 2.3F, 0.0F);
        this.placePart("tail_base", -2.2F, 0.0F);
        this.placePart("tail_mid", -3.6F, 0.0F);
        this.placePart("tail_tip", -4.9F, 0.0F);
    }

    public static AttributeSupplier.Builder createNothosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    /** The fish trap: a quick sideways snap of the long, needle-toothed jaws. */
    private final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return NothosaurusConfig.fishing();
        }

        @Override
        public float adultModelScale() {
            return NOTHO_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.NOTHO_ATTACK.get();
        }

        @Override
        public double range() {
            return 14.0D;
        }

        @Override
        public double strikeAhead() {
            return 1.3D;
        }

        @Override
        public double reach() {
            return 1.2D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public double mouthAhead() {
            return 4.3D;
        }

        @Override
        public double mouthUp() {
            return 0.8D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} up in its needle fangs";
        }

        @Override
        public int holdTicks() {
            return 30;
        }

        /** A tamed one brings some of its catch back to its owner (the fetch goal carries it to their feet). */
        @Override
        public void onSwallowed(AbstractFish fish) {
            Nothosaurus n = Nothosaurus.this;
            if (!NothosaurusConfig.bringsFish() || !n.isTame() || n.isBaby() || n.isCarrying()) return;
            LivingEntity owner = n.getOwner();
            if (owner == null || owner.distanceToSqr(n) > 32.0D * 32.0D || n.random.nextInt(3) == 0) return;
            n.setHeldItem(new ItemStack(fish instanceof Salmon ? Items.SALMON : Items.COD));
            ModLog.info("{} keeps a fish for its owner {}", ModLog.who(n), owner.getName().getString());
        }
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof com.prehistoricreborn.entity.ai.IndominusAmbushGoal);   // no land ambusher
        this.addPetGoals();                                             // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new RiverFishingGoal(this, this.fishing()));
        this.goalSelector.addGoal(5, new PetFetchGoal(this, 10.0D, 1));  // the fish it catches (and that you drop) to your feet
        this.goalSelector.addGoal(8, new BaskGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Nothosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isTame() ? name + " (tamed)" : name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(ADULT_VARIANTS));
    }

    /** The texture drawn: a youngster wears the dark, banded juvenile coat. */
    public int coatId() {
        return this.isBaby() ? ADULT_VARIANTS : this.getVariantId();
    }

    @Override
    public float modelScale() {
        return NOTHO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public float turnAgility() {
        return 1.6F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    /** A real swimmer: it flies through the water (SwimController), far faster than it waddles. */
    @Nullable
    @Override
    public SwimProfile swimProfile() {
        float speed = (float) NothosaurusConfig.swimSpeed();
        if (this.swim == null || this.swim.speed() != speed) {
            this.swim = new SwimProfile(SWIM.style(), speed, SWIM.wade(), SWIM.waterlinePx(), SWIM.dive(), SWIM.waterMalus(), SWIM.linger(),
                    SWIM.group());
        }
        return this.swim;
    }

    @Nullable
    private SwimProfile swim;

    @Override
    public SwimStyle swimStyle() {
        return SwimStyle.CROCODILIAN;
    }

    /** A sea reptile holds its breath for minutes. */
    @Override
    public int getMaxAirSupply() {
        return 2400;
    }

    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** Prey for the bigger hunters (and the sea's: the Liopleurodon, the Mosasaurus...), never its own kind. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Nothosaurus || this.isBaby() && this.isTame()) return false;
        return predator.getBbWidth() * predator.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.5F;
    }

    // ---- the poser's states (synced)

    public boolean isBasking() {
        return this.petFlag(FLAG_BASK);
    }

    public boolean isBarking() {
        return this.petFlag(FLAG_BARK);
    }

    public boolean isFishing() {
        return this.fishing != null && this.fishing.isFishing();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.floatAnimO = this.floatAnim;
            this.baskAnimO = this.baskAnim;
            this.barkAnimO = this.barkAnim;
            this.carryAnimO = this.carryAnim;
            this.crawlAnimO = this.crawlAnim;
            boolean surface = this.isInWater() && !this.isEyeInFluid(FluidTags.WATER) && !this.onGround();
            this.floatAnim = Mth.approach(this.floatAnim, surface ? 1.0F : 0.0F, 0.08F);
            this.baskAnim = Mth.approach(this.baskAnim, this.isBasking() ? 1.0F : 0.0F, 0.04F);
            this.barkAnim = Mth.approach(this.barkAnim, this.isBarking() ? 1.0F : 0.0F, 0.25F);
            this.carryAnim = Mth.approach(this.carryAnim, this.isCarrying() || this.isHoldingPrey() ? 1.0F : 0.0F, 0.15F);
            double sp = new Vec3(this.getX() - this.xo, 0.0D, this.getZ() - this.zo).length();
            boolean galumph = !this.isInWater() && this.onGround() && sp > 0.02D;    // the seal's galumph over the shore
            this.crawlAnim = Mth.approach(this.crawlAnim, galumph ? 0.6F : 0.0F, 0.06F);
        }
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return NothosaurusConfig.taming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.SWALLOW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.NOTHO_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.setPetFlag(FLAG_BASK, false);
        this.bark();
    }

    /** Tamed: it fetches dropped fish (and the fish it catches) to your feet. */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        ItemStack s = item.getItem();
        return s.is(Items.COD) || s.is(Items.SALMON) || s.is(Items.TROPICAL_FISH);
    }

    /** Wild and hungry: a fish lying about is eaten. */
    @Override
    public boolean wildTakes(ItemEntity item) {
        return this.wantsFood() && this.getFleeFrom() == null && this.wantsToFetch(item);
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame()) this.eatHeld();
    }

    /** Small prey: fish and squid in the water, frogs and tadpoles at the shore. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || this.isTame() && entity instanceof net.minecraft.world.entity.OwnableEntity) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        return entity instanceof AbstractFish || entity instanceof net.minecraft.world.entity.animal.frog.Tadpole
                || entity instanceof net.minecraft.world.entity.animal.frog.Frog;
    }

    @Override
    protected boolean extraHuntable(LivingEntity e) {
        return this.isPrey(e);
    }

    /** The greeting: a bark. */
    @Override
    public void greetOwner(LivingEntity owner) {
        super.greetOwner(owner);
        this.bark();
    }

    /** Barks (the jaws snapping open with each one), and the others close by answer. */
    public void bark() {
        if (!NothosaurusConfig.bark() || this.barkCooldown > 0 || this.level().isClientSide()) return;
        this.barkCooldown = 80;
        this.barkTicks = 24;
        this.setPetFlag(FLAG_BARK, true);
        this.playSound(ModSounds.NOTHO_CALL.get(), this.getSoundVolume(), this.getVoicePitch());
        for (Nothosaurus other : this.level().getEntitiesOfClass(Nothosaurus.class, this.getBoundingBox().inflate(16.0D),
                o -> o != this && o.isAlive() && o.barkCooldown <= 0 && !o.isSleeping())) {
            if (this.random.nextInt(2) == 0) other.barkCooldown = 0;
            other.barkSoon = 10 + this.random.nextInt(20);
        }
    }

    private int barkSoon;

    @Override
    protected void onHurtBy(LivingEntity attacker) {
        this.setPetFlag(FLAG_BASK, false);
        if (this.random.nextInt(2) == 0) this.bark();
    }

    // =========================================================================== hauling out to bask

    /**
     * Hauling out, like a seal (Walking with Dinosaurs' "Sea Monsters"): fed, on a sunny day, it climbs out onto the shore
     * near the water and lies there basking, head up - healing a little - for half a minute to a minute or two.
     */
    static final class BaskGoal extends Goal {
        private final Nothosaurus n;
        @Nullable
        private BlockPos spot;
        private int ticks, duration, cooldown = 400;

        BaskGoal(Nothosaurus n) {
            this.n = n;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
        }

        private boolean ok() {
            Nothosaurus n = this.n;
            return NothosaurusConfig.basking() && n.getTarget() == null && n.getFleeFrom() == null && !n.isSitting() && !n.isCarrying()
                    && !n.isFishing() && n.level().isDay() && !n.level().isRaining() && !n.wantsFood();
        }

        @Override
        public boolean canUse() {
            if (--this.cooldown > 0 || !this.ok()) return false;
            this.cooldown = 600 + this.n.getRandom().nextInt(600);
            if (this.n.isTame() && this.n.isFollowing()) {
                LivingEntity o = this.n.getOwner();
                if (o != null && o.distanceToSqr(this.n) > 6.0D * 6.0D) return false;   // (not while it should keep up)
            }
            this.spot = this.findShore();
            return this.spot != null;
        }

        /** Dry, open ground by the water, in the sun. */
        @Nullable
        private BlockPos findShore() {
            Level level = this.n.level();
            BlockPos base = this.n.blockPosition();
            RandomSource r = this.n.getRandom();
            for (int i = 0; i < 24; i++) {
                BlockPos p = base.offset(r.nextInt(17) - 8, r.nextInt(5) - 2, r.nextInt(17) - 8);
                if (!level.getFluidState(p).isEmpty() || !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) continue;
                if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
                if (!level.canSeeSky(p)) continue;
                boolean water = false;
                for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, -2, -3), p.offset(3, 0, 3))) {
                    if (level.getFluidState(q).is(FluidTags.WATER)) {
                        water = true;
                        break;
                    }
                }
                if (water) return p;
            }
            return null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && this.ok() && this.ticks < this.duration + 400;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.duration = 600 + this.n.getRandom().nextInt(1200);
            BlockPos s = this.spot;
            if (s != null) this.n.getNavigation().moveTo(s.getX() + 0.5D, s.getY(), s.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }

        @Override
        public void stop() {
            this.spot = null;
            this.n.setPetFlag(FLAG_BASK, false);
            if (this.n.getBehaviourState() == IndominusState.REST) {
                this.n.setBehaviourState(IndominusState.IDLE);
                this.n.playAction(IndominusAction.GET_UP);
            }
        }

        @Override
        public void tick() {
            BlockPos s = this.spot;
            if (s == null) return;
            this.ticks++;
            boolean there = this.n.distanceToSqr(s.getX() + 0.5D, s.getY(), s.getZ() + 0.5D) < 2.5D * 2.5D && !this.n.isInWater();
            if (!there) {
                if (this.n.getNavigation().isDone()) {
                    if (this.ticks > 200) this.spot = null;               // (couldn't get there)
                    else this.n.getNavigation().moveTo(s.getX() + 0.5D, s.getY(), s.getZ() + 0.5D, IndominusRex.SPEED_WALK);
                }
                return;
            }
            this.n.getNavigation().stop();
            if (!this.n.isBasking()) {
                this.n.setPetFlag(FLAG_BASK, true);
                ModLog.debug("{} hauls out to bask", ModLog.who(this.n));
            }
            if (this.n.getBehaviourState() != IndominusState.REST) this.n.setBehaviourState(IndominusState.REST);
            this.n.claimState();
            if (this.ticks % 100 == 0) this.n.heal(1.0F);
            if (this.ticks > this.duration) this.spot = null;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.fishing().tick();
        if (this.barkCooldown > 0) this.barkCooldown--;
        if (this.barkTicks > 0 && --this.barkTicks == 0) this.setPetFlag(FLAG_BARK, false);
        if (this.barkSoon > 0 && --this.barkSoon == 0) this.bark();
        // a threat close by: a warning bark
        if (this.tickCount % 40 == 0 && this.getFleeFrom() != null && this.random.nextInt(3) == 0) this.bark();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide()) {
            if (amount >= 2.0F) this.fishing().drop();
            this.fishing().abandon();
        }
        return r;
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Nothosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.NOTHOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT,
                Mth.clamp(colours, 0, ADULT_VARIANTS - 1));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Nothosaurus baby = ModEntities.NOTHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Nothosaurus o && this.random.nextBoolean() ? o.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    @Override
    protected boolean naturalBreeding() {
        return NothosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return NothosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return NothosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return NothosaurusConfig.armor();
    }

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    /** On a shore: by the water. */
    public static boolean checkNothosaurusSpawnRules(EntityType<Nothosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-4, -2, -4), pos.offset(4, 1, 4))) {
            if (level.getFluidState(q).is(FluidTags.WATER)) return random.nextInt(3) == 0;
        }
        return false;
    }

    // =========================================================================== sounds (derived from the Deinosuchus and the Kairuku)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.NOTHO_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE, GRAB -> ModSounds.NOTHO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.NOTHO_CALL.get();
            case CHIRP -> this.isBaby() ? ModSounds.NOTHO_CHIRP.get() : ModSounds.NOTHO_AMBIENT.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.NOTHO_CHIRP.get() : ModSounds.NOTHO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR, HISS, SNARL -> 1.0F;
            case CHIRP -> 0.7F;
            default -> super.volumeFor(action) * 0.4F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isActionLocked() || this.isSleeping()) return null;
        return this.isBaby() ? ModSounds.NOTHO_CHIRP.get() : ModSounds.NOTHO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.NOTHO_CHIRP.get() : ModSounds.NOTHO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NOTHO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 0.9F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.NOTHO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.6F ? ModSounds.NOTHO_STEP_RUN.get() : ModSounds.NOTHO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.25F;
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F;
    }

    // =========================================================================== saving & Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BarkCooldown", this.barkCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.barkCooldown = tag.getInt("BarkCooldown");
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isBasking()) data.putBoolean("NothoBask", true);
        if (this.isFishing()) data.putBoolean("NothoFish", true);
        if (this.isTame() && this.isCarrying()) data.putBoolean("NothoBringing", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.coatId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.nothosaurus.colours",
                Component.translatable("variant.prehistoricreborn.nothosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("NothoBask")) lines.add(Component.translatable("jade.prehistoricreborn.nothosaurus.basking").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("NothoFish")) lines.add(Component.translatable("jade.prehistoricreborn.nothosaurus.fishing").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("NothoBringing")) lines.add(Component.translatable("jade.prehistoricreborn.nothosaurus.bringing").withStyle(ChatFormatting.GREEN));
    }
}
