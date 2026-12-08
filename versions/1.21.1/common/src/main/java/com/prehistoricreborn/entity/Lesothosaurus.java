package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.LesothosaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.pet.PetDiet;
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
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lesothosaurus diagnosticus - "lizard from Lesotho": one of the earliest ornithischians, from the Early Jurassic of
 * southern Africa (the upper Elliot Formation, ~200-190 million years ago), about 1-2 m long, most of it tail - a small,
 * light, fast runner with a small triangular head, big eyes, a short beak and leaf-shaped teeth. Two of them were found
 * curled up together, as if they had been sleeping out a drought (the idea of aestivation). Long known as Fabrosaurus.
 * Built on its cousin the Hypsilophodon ({@link Hypsilophodon}): the herd's lookout and alarm, the zig-zag sprint, its
 * shyness, the taming (sweet berries and carrots), the running mate and the forager come with it (and follow the
 * Hypsilophodon's switches). Its own:
 * <ul>
 *   <li><b>The flock</b>: it lives in flocks that keep close and bolt as one.</li>
 *   <li><b>The sentinel</b>: the flock's alarm warns every plant-eater about - the other small plant-eaters and the
 *       grazing animals run, the big plant-eaters turn to face the danger.</li>
 *   <li><b>The sprint</b>: very fast and very skittish - it bolts from further off, and running for its life it puts on a
 *       burst of speed.</li>
 *   <li><b>The drought sleep</b>: in hot, dry country the flock lies up through the heat of the day, huddled in pairs in
 *       scrapes, and is hard to hurt while it sleeps it out.</li>
 * </ul>
 * Four colour schemes: Lesotho, Maloti, Drought and Fabrosaurus; a hatchling takes a parent's.
 */
public class Lesothosaurus extends Hypsilophodon {

    /** Renderer scale: hips ~0.35 blocks up, ~1.3 blocks from beak to tail tip. */
    public static final float LESOTHO_MODEL_SCALE = 0.12F;
    public static final String[] VARIANT_NAMES = {"lesotho", "maloti", "drought", "fabrosaurus"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/lesothosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/lesothosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Its diet: the Hypsilophodon's favourites tame it (sweet berries, carrots); roots and greens it digs and crops. */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.SWEET_BERRIES, Items.CARROT)
            .food(0.15F, 2.5F, Items.POTATO, Items.BEETROOT, Items.APPLE, Items.GLOW_BERRIES, Items.MELON_SLICE)
            .food(0.07F, 2.0F, Items.WHEAT, Items.KELP, Items.DRIED_KELP)
            .treat(1.5F, Items.FERN, Items.LARGE_FERN, Items.SHORT_GRASS, Items.TALL_GRASS, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS,
                    Items.HANGING_ROOTS)
            .build();

    /** Synced pet flag: sleeping out the heat (the drought sleep). */
    private static final int FLAG_AESTIVATING = FLAG_SPECIES_2;

    private int sprintCooldown;
    private int heatCheck;
    private boolean hotCountry;
    private int warnedCooldown;

    public Lesothosaurus(EntityType<? extends Lesothosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the small head, the slim neck, the very long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.4F, 4.7F);
        this.placePart("neck", 2.3F, 4.2F);
        this.placePart("tail_base", -1.4F, 3.6F);
        this.placePart("tail_mid", -3.8F, 3.45F);
        this.placePart("tail_tip", -6.6F, 3.3F);
    }

    public static AttributeSupplier.Builder createLesothosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.46D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Lesothosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        if (this.isAestivating()) return name + " (sleeping out the heat)";
        return name + " (flock of " + this.getHerdSize() + ")";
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
        return LESOTHO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Lighter still than the Hypsilophodon: it turns on a pin. */
    @Override
    public float turnAgility() {
        return 2.8F;
    }

    public boolean isAestivating() {
        return this.petFlag(FLAG_AESTIVATING);
    }

    // =========================================================================== the pet (as the Hypsilophodon)

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return LesothosaurusConfig.taming();
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.LESOTHO_CALL.get();
    }

    /** It leads no one home (that is the Hypsilophodon's); it does dig roots and keep pace with you. */
    @Override
    protected boolean pathfinder() {
        return false;
    }

    @Override
    protected SoundEvent callSound(boolean alarmCall) {
        return alarmCall ? ModSounds.LESOTHO_ALARM.get() : ModSounds.LESOTHO_CALL.get();
    }

    @Override
    protected String alarmMessage() {
        return "message.prehistoricreborn.lesothosaurus.alarm";
    }

    /** Very skittish: it bolts from a walking player 8 blocks off (the Hypsilophodon lets you within 5). */
    @Override
    protected double shyDistance() {
        return LesothosaurusConfig.sprint() ? 8.0D : super.shyDistance();
    }

    // =========================================================================== the sentinel

    /** The flock's alarm: the flock bolts - and every plant-eater about hears it. */
    @Override
    public void raiseAlarm(LivingEntity threat) {
        super.raiseAlarm(threat);
        if (LesothosaurusConfig.sentinel() && this.warnedCooldown <= 0) {
            this.warnedCooldown = 100;
            this.warnNeighbours(threat);
        }
    }

    private void warnNeighbours(LivingEntity threat) {
        int n = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(24.0D, 6.0D, 24.0D),
                e -> e != this && e.isAlive() && e != threat && !(e instanceof Lesothosaurus))) {
            if (e instanceof HerbivoreDinosaur h) {
                if (h.isBaby() || h.fleesFromPredators() || h.smallSpecies()) h.fleeFrom(threat, 120);
                else h.watch(threat);
                n++;
            } else if (e instanceof SmallPetDinosaur p) {
                if (p.isHerbivore() && !p.isTame()) {
                    p.flee(threat, 100);
                    n++;
                }
            } else if (e instanceof Animal a && !(e instanceof IndominusRex) && !(a instanceof TamableAnimal t && t.isTame())
                    && a.distanceToSqr(this) < 16.0D * 16.0D) {
                PathfinderMob pm = a;
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(pm, 16, 6, threat.position());
                if (to != null) {
                    a.getNavigation().moveTo(to.x, to.y, to.z, 1.6D);
                    n++;
                }
            }
        }
        if (n > 0) ModLog.debug("{}'s alarm warns {} other animals of {}", ModLog.who(this), n, ModLog.who(threat));
    }

    // =========================================================================== the sprint

    private void tickSprint() {
        if (this.sprintCooldown > 0) this.sprintCooldown--;
        if (!LesothosaurusConfig.sprint() || this.sprintCooldown > 0 || this.isBaby()) return;
        boolean running = this.getFleeFrom() != null || this.isFleeing() || this.isRetreating() || this.isSoundFleeing();
        if (running && this.onGround()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, true, false, false));
            this.sprintCooldown = 200;
            ModLog.debug("{} puts on a burst of speed", ModLog.who(this));
        }
    }

    // =========================================================================== the drought sleep

    private boolean middayHeat() {
        long t = this.level().getDayTime() % 24000L;
        return this.hotCountry && t > 4500L && t < 8500L;
    }

    /** The flock lies up through the midday heat in hot, dry country (as at night). */
    @Override
    public boolean isRestTime() {
        if (LesothosaurusConfig.droughtSleep() && this.middayHeat() && !this.isGuiding() && (!this.isTame() || !this.isFollowing())
                && !this.isLookout()) return true;
        return super.isRestTime();
    }

    private void tickDrought() {
        if (--this.heatCheck <= 0) {
            this.heatCheck = 100;
            Holder<Biome> b = this.level().getBiome(this.blockPosition());
            this.hotCountry = b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_SAVANNA)
                    || b.value().getBaseTemperature() >= 1.5F && !b.value().hasPrecipitation();
        }
        boolean aestivating = LesothosaurusConfig.droughtSleep() && this.isSleeping() && this.middayHeat();
        if (aestivating != this.isAestivating()) {
            this.setPetFlag(FLAG_AESTIVATING, aestivating);
            if (aestivating && this.level() instanceof ServerLevel sl) {          // it scrapes out a hollow and curls up
                BlockState under = this.level().getBlockState(this.blockPosition().below());
                if (!under.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.1D,
                        this.getZ(), 10, 0.2D, 0.05D, 0.2D, 0.05D);
                ModLog.debug("{} curls up to sleep out the heat", ModLog.who(this));
            }
        }
        if (aestivating && this.tickCount % 40 == 0) {
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, false));
        }
        // before it lies down at midday it goes to lie by a flockmate (the pair found curled up together)
        if (LesothosaurusConfig.droughtSleep() && this.middayHeat() && !this.isSleeping() && !this.isTame() && this.getFleeFrom() == null
                && this.tickCount % 40 == 0) {
            for (Lesothosaurus mate : this.packmates(Lesothosaurus.class, 12.0D)) {
                if (this.distanceToSqr(mate) > 2.0D * 2.0D) this.getNavigation().moveTo(mate, 1.0D);
                break;
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.warnedCooldown > 0) this.warnedCooldown--;
        this.tickSprint();
        this.tickDrought();
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.hotCountry) data.putBoolean("LesothoHot", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.lesothosaurus.colours",
                Component.translatable("variant.prehistoricreborn.lesothosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (!this.isTame() && !this.isBaby() && this.getHerdSize() > 1) {
            lines.add(Component.translatable("jade.prehistoricreborn.lesothosaurus.flock", this.getHerdSize()).withStyle(ChatFormatting.GRAY));
        }
        if (this.isLookout()) lines.add(Component.translatable("jade.prehistoricreborn.lesothosaurus.sentinel").withStyle(ChatFormatting.YELLOW));
        if (this.isAestivating()) lines.add(Component.translatable("jade.prehistoricreborn.lesothosaurus.aestivating").withStyle(ChatFormatting.GOLD));
        else if (data.getBoolean("LesothoHot")) lines.add(Component.translatable("jade.prehistoricreborn.lesothosaurus.hot").withStyle(ChatFormatting.GRAY));
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return LesothosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return LesothosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return LesothosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return LesothosaurusConfig.armor();
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Lesothosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LESOTHOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Lesothosaurus baby = ModEntities.LESOTHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Lesothosaurus l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkLesothosaurusSpawnRules(EntityType<Lesothosaurus> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                       net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds (the Othnielia's and Leaellynasaura's recordings, high; a piping alarm)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.LESOTHO_CALL.get();
            case ALERT_SNAP -> this.alarmCallNow() ? ModSounds.LESOTHO_ALARM.get() : null;
            case CHIRP -> this.callingNow() ? ModSounds.LESOTHO_CALL.get() : this.isBaby() ? ModSounds.LESOTHO_CHIRP.get() : ModSounds.LESOTHO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.LESOTHO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.LESOTHO_ALARM.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.LESOTHO_CHIRP.get() : ModSounds.LESOTHO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isActionLocked() || this.getBehaviourState() == IndominusState.SLEEP) return null;
        return this.isBaby() ? ModSounds.LESOTHO_CHIRP.get() : ModSounds.LESOTHO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LESOTHO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LESOTHO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.35F : 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.14F;
    }
}
