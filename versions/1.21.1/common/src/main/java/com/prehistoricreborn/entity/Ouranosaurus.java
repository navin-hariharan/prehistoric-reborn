package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.OuranosaurusConfig;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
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
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ouranosaurus nigeriensis - the "brave monitor lizard" of the Early Cretaceous of Niger (~115 million years ago; the
 * Elrhaz Formation at Gadoufaoua, in what is now the Tenere desert), named by Philippe Taquet in 1976: an iguanodont
 * about 7-8 m long with a SAIL of tall neural spines over its back, hips and tail (or a hump of muscle and fat, some
 * think) and a long, low, flat skull ending in a broad, duck-like bill. On screen: Jurassic World: Camp Cretaceous
 * (the territorial pair of "Safe Harbor"), Chaos Theory, a cameo in Jurassic World Rebirth, and the park games
 * (Jurassic World Evolution 2's Camp Cretaceous pack). Built on its cousin the Iguanodon ({@link Iguanodon}): the
 * shared hadrosaur brain and rig (grazing on four legs, running on two, herds, the alarm), the thumb-spike stab,
 * standing together as a herd and the long treks all come with it (and follow the Iguanodon's switches). Its own:
 * <ul>
 *   <li><b>The sail display</b>: a predator coming, an intruder or a mate - it turns broadside with the sail flushed red
 *       and bellows; a smaller hunter backs off and leaves it be, little animals scatter.</li>
 *   <li><b>The sun-warmed sail</b> (the sail as a radiator, as real hypotheses have it): on a sunny morning it stands
 *       broadside to the sun a while, the sail flushing as it warms, and is quicker for two in-game hours.</li>
 *   <li><b>Built for the desert</b>: in hot, dry country the sail sheds its heat - it needs water a third as often and its
 *       treks cross the dunes; it crops tough dry-country plants (it takes cactus and dead bushes from your hand).</li>
 *   <li><b>Territorial pairs</b> (Camp Cretaceous, "Safe Harbor"): a grown male and female keeping together warn off a
 *       player who comes close with the sail display, and charge one who keeps coming.</li>
 * </ul>
 * Five colour schemes: Camp Cretaceous, Gadoufaoua, Elrhaz, Tenere and Rebirth; a calf takes a parent's.
 */
public class Ouranosaurus extends Iguanodon {

    /** Renderer scale: ~8 blocks from the bill to the tail tip, ~2.2 blocks at the hip, the sail ~3.2 blocks up. */
    public static final float OURANO_MODEL_SCALE = 0.72F;
    public static final String[] VARIANT_NAMES = {"camp_cretaceous", "gadoufaoua", "elrhaz", "tenere", "rebirth"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/ouranosaurus/" + VARIANT_NAMES[i];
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

    /** The sail's flush (drawn translucent over the hide in the display; a little of it while basking). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** The sail flushed in display (synced: the renderer's flush layer). */
    private static final EntityDataAccessor<Boolean> DATA_SAIL = SynchedEntityData.defineId(Ouranosaurus.class, EntityDataSerializers.BOOLEAN);
    /** Basking broadside to the sun (synced: the sail flushes a little as it warms). */
    private static final EntityDataAccessor<Boolean> DATA_BASK = SynchedEntityData.defineId(Ouranosaurus.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation WARM_SPEED = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "ouranosaurus_warm_speed");
    /** How long the sun's warmth lasts (two in-game hours) and how long a bask takes. */
    private static final int WARM_TICKS = 2400;
    private static final int BASK_TICKS = 220;
    /** The ordinary thirst limit (IndominusRex#isThirsty) - in hot, dry country three times as long. */
    private static final int THIRST_TICKS = 4800;

    // ---- the sail display
    private int displayTicks;
    private int displayCooldown = 100;
    @Nullable
    private LivingEntity displayedAt;
    // ---- the sun
    private int warmTicks;
    private int baskTicks;
    private int baskCheck = 200;
    // ---- the desert
    private int dryTicks;
    private int dryCheck;
    private boolean hotCountry;
    // ---- the pair
    private int pairCheck;
    private boolean paired;

    public Ouranosaurus(EntityType<? extends Ouranosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the long, low head, the neck, the long tail (adult offsets at the Indominus' scale)
        this.placePart("head", 4.4F, 2.9F);
        this.placePart("neck", 3.0F, 2.2F);
        this.placePart("tail_base", -1.7F, 2.3F);
        this.placePart("tail_mid", -3.3F, 2.1F);
        this.placePart("tail_tip", -5.2F, 2.1F);
    }

    public static AttributeSupplier.Builder createOuranosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SAIL, false);
        builder.define(DATA_BASK, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Ouranosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFrillFlared()) return name + " (sail display)";
        if (this.isBasking()) return name + " (basking)";
        if (this.isStandingTogether()) return name + " (standing together)";
        if (this.migrationTarget() != null) return name + " (trekking)";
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
        return OURANO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Smaller herds than the Iguanodon's (up to 12). */
    @Override
    public int maxHerdSize() {
        return 12;
    }

    /** Its feeding envelope, measured from its model by the anim harness (OuranosaurusHarness: the mouth's reach, on four legs
     *  and up on two), in model units. */
    private static final com.prehistoricreborn.entity.herbivore.FeedingEnvelope ENVELOPE = new com.prehistoricreborn.entity.herbivore.FeedingEnvelope(
            new float[] {0.5F, 10.6F, 21.2F, 31.9F, 42.5F, 53.1F, 63.7F, 74.3F, 85.0F, 95.6F, 106.2F, 116.8F, 127.5F},
            new float[] {61.2F, 61.2F, 61.2F, 65.5F, 69.8F, 74.0F, 69.8F, 69.8F, 61.2F, 61.2F, 52.7F, Float.NaN, Float.NaN},
            new float[] {78.3F, 86.9F, 91.1F, 91.1F, 95.4F, 95.4F, 91.1F, 91.1F, 86.9F, 82.6F, 74.0F, Float.NaN, Float.NaN});

    @Override
    protected com.prehistoricreborn.entity.herbivore.FeedingEnvelope feedingEnvelope() {
        return ENVELOPE;
    }

    /** The sail flushed (the display): synced for the renderer. */
    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_SAIL);
    }

    public boolean isBasking() {
        return this.entityData.get(DATA_BASK);
    }

    public boolean isWarmed() {
        return this.warmTicks > 0;
    }

    /** The Iguanodon's food - and the tough plants of dry country, cropped with its broad bill. */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.CACTUS) || stack.is(Items.DEAD_BUSH);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return OuranosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return OuranosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return OuranosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return OuranosaurusConfig.armor();
    }

    // =========================================================================== the sail display

    /** Broadside, the sail flushed red, a bellow: smaller hunters back off, little animals scatter. */
    public void sailDisplay(@Nullable LivingEntity at) {
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 20;
        this.displayCooldown = 300 + this.random.nextInt(300);
        this.displayedAt = at;
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
        this.playSound(ModSounds.OURANO_DISPLAY.get(), 2.5F, this.getVoicePitch());
        ModLog.info("{} RAISES ITS SAIL{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        double r = 14.0D;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e))) {
            if (e instanceof IndominusRex d) {
                if (d.isHerbivore() || d.isAlly(this)) continue;
                if (d.isBaby() || d.isSmallDinosaur() || this.outsails(d)) {
                    ModLog.info("{} backs down from {}'s sail display", ModLog.who(d), ModLog.who(this));
                    d.beginSubmit(this, 80, true);
                    d.ignoreTarget(this, 600);
                }
            } else if (e instanceof Animal a && a.getBbWidth() < 1.0F && !(a instanceof TamableAnimal t && t.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 14, 6, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.6D);
            }
        }
    }

    /** Does its sail look bigger than that hunter? (its size and health against the hunter's; a warm sail flushes brighter) */
    private boolean outsails(IndominusRex hunter) {
        double mine = this.getBbWidth() * this.getBbHeight() * this.getHealth() * (this.isWarmed() ? 1.3D : 1.0D);
        double theirs = hunter.getBbWidth() * hunter.getBbHeight() * hunter.getHealth();
        return mine > theirs * 1.15D;
    }

    /** A predator coming: first the sail display - a smaller hunter backs off; else the Iguanodon's way (run, or stand together). */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (OuranosaurusConfig.sailDisplay() && !this.isBaby() && this.displayCooldown <= 0 && predator.isAlive()
                && this.distanceToSqr(predator) < 24.0D * 24.0D && this.hasLineOfSight(predator)) {
            this.sailDisplay(predator);
            if (predator instanceof IndominusRex r && !r.isHerbivore() && (r.isBaby() || r.isSmallDinosaur() || this.outsails(r))) return;
        }
        super.onPredatorSpotted(predator);
    }

    /** Turns broadside to something (the sail shows side-on): what it displays at, or the sun. */
    private void sideOnTo(double x, double z) {
        double yaw = Mth.atan2(z - this.getZ(), x - this.getX()) * Mth.RAD_TO_DEG - 90.0D;
        float side = (this.getId() & 1) == 0 ? 80.0F : -80.0F;
        this.setYBodyRot(Mth.approachDegrees(this.yBodyRot, (float) yaw + side, 6.0F));
        this.setYRot(this.yBodyRot);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.getBehaviourState() == IndominusState.THREAT) this.displayTicks = Math.max(this.displayTicks, 10);
        if (this.displayTicks > 0) {
            this.displayTicks--;
            LivingEntity at = this.displayedAt;
            if (at != null && at.isAlive() && this.isActionLocked() && !this.isFleeing()) {
                this.sideOnTo(at.getX(), at.getZ());
                this.getLookControl().setLookAt(at, 30.0F, 30.0F);
            }
        }
        // courting: a grown one in love shows its sail to its mate
        if (this.isInLove() && this.displayCooldown <= 0 && !this.isBaby() && this.random.nextInt(200) == 0) {
            Ouranosaurus mate = this.nearestMate(16.0D);
            if (mate != null) this.sailDisplay(mate);
        }
        boolean on = this.displayTicks > 0 && this.isAlive() && !this.isBaby() && OuranosaurusConfig.sailDisplay();
        if (on != this.isFrillFlared()) this.entityData.set(DATA_SAIL, on);
    }

    // =========================================================================== the sun-warmed sail

    private boolean inSun() {
        return this.level().isDay() && !this.level().isRaining() && this.level().canSeeSky(this.blockPosition().above(3));
    }

    private void tickBask() {
        if (this.warmTicks > 0) this.warmTicks--;
        boolean enabled = OuranosaurusConfig.sunBasking() && !this.isBaby();
        if (this.baskTicks > 0) {
            if (!enabled || this.getTarget() != null || this.isFleeing() || !this.inSun() || this.isInWater()) {
                this.endBask(false);
            } else {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
                long t = this.level().getDayTime() % 24000L;
                this.sideOnTo(this.getX() + (t < 6000L ? 10.0D : -10.0D), this.getZ());    // broadside to the sun
                if (--this.baskTicks <= 0) this.endBask(true);
            }
        } else if (enabled && --this.baskCheck <= 0) {
            this.baskCheck = 200 + this.random.nextInt(200);
            long t = this.level().getDayTime() % 24000L;
            boolean morning = t < 4000L;
            if (this.warmTicks < WARM_TICKS / 3 && (morning || this.random.nextInt(4) == 0) && this.getTarget() == null && !this.isFleeing()
                    && !this.isSleeping() && !this.isInWater() && this.inSun() && this.random.nextInt(2) == 0) {
                this.baskTicks = BASK_TICKS;
                this.entityData.set(DATA_BASK, true);
                ModLog.info("{} BASKS broadside to the sun, warming its sail", ModLog.who(this));
            }
        }
        if (this.tickCount % 20 == 0) this.setModifier(WARM_SPEED, enabled && this.isWarmed() ? 0.12D : 0.0D);
    }

    private void endBask(boolean warmed) {
        this.baskTicks = 0;
        this.entityData.set(DATA_BASK, false);
        if (warmed) {
            this.warmTicks = WARM_TICKS;
            ModLog.info("{} is WARMED by the sun (quicker)", ModLog.who(this));
            if (!this.isActionLocked()) this.playAction(IndominusAction.STRETCH_NECK);
        }
    }

    private void setModifier(ResourceLocation id, double amount) {
        AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (inst == null) return;
        AttributeModifier old = inst.getModifier(id);
        if (old != null && old.amount() == amount) return;
        inst.removeModifier(id);
        if (amount != 0.0D) inst.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    // =========================================================================== built for the desert

    /** Hot, dry country: a desert, badlands or a savanna (or anywhere as hot). */
    public boolean inHotCountry() {
        return this.hotCountry;
    }

    private void tickDesert() {
        this.dryTicks++;
        if (--this.dryCheck <= 0) {
            this.dryCheck = 100;
            Holder<Biome> b = this.level().getBiome(this.blockPosition());
            this.hotCountry = OuranosaurusConfig.heatTolerant() && (b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_SAVANNA)
                    || b.value().getBaseTemperature() >= 1.5F && !b.value().hasPrecipitation());
        }
    }

    /** In hot, dry country the sail sheds its heat: it needs water only a third as often. */
    @Override
    public boolean isThirsty() {
        if (this.hotCountry) return this.dryTicks > THIRST_TICKS * 3;
        return super.isThirsty();
    }

    @Override
    public void onDrank() {
        super.onDrank();
        this.dryTicks = 0;
    }

    // =========================================================================== territorial pairs

    @Nullable
    private Ouranosaurus nearestMate(double range) {
        Ouranosaurus best = null;
        double bestD = Double.MAX_VALUE;
        for (Ouranosaurus o : this.level().getEntitiesOfClass(Ouranosaurus.class, this.getBoundingBox().inflate(range),
                o -> o != this && o.isAlive() && !o.isBaby() && this.isSameSpecies(o) && this.oppositeSex(o))) {
            double d = this.distanceToSqr(o);
            if (d < bestD) {
                bestD = d;
                best = o;
            }
        }
        return best;
    }

    /** A grown male and female keeping together (within 12 blocks) hold a territory against players. */
    public boolean isPaired() {
        return this.paired;
    }

    @Override
    public boolean territorial() {
        return OuranosaurusConfig.territorialPairs() && this.paired && !this.isBaby();
    }

    @Override
    public double warnRadius() {
        return 10.0D;
    }

    @Override
    public double chargeRadius() {
        return 5.0D;
    }

    private void tickPair() {
        if (--this.pairCheck > 0) return;
        this.pairCheck = 60;
        boolean was = this.paired;
        this.paired = !this.isBaby() && OuranosaurusConfig.territorialPairs() && this.nearestMate(12.0D) != null;
        if (this.paired && !was) ModLog.debug("{} pairs up and holds a territory", ModLog.who(this));
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickDesert();
        this.tickPair();
        this.tickDisplay();
        this.tickBask();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("OuranoWarm", this.warmTicks);
        tag.putInt("OuranoDry", this.dryTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.warmTicks = tag.getInt("OuranoWarm");
        this.dryTicks = tag.getInt("OuranoDry");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isStandingTogether()) data.putBoolean("OuranoStand", true);
        if (this.isWarmed()) data.putBoolean("OuranoWarm", true);
        if (this.hotCountry) data.putBoolean("OuranoHot", true);
        if (this.paired) data.putBoolean("OuranoPair", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.colours",
                Component.translatable("variant.prehistoricreborn.ouranosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isFrillFlared()) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.display").withStyle(ChatFormatting.RED));
        if (this.isBasking()) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.basking").withStyle(ChatFormatting.GOLD));
        else if (data.getBoolean("OuranoWarm")) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.warmed").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("OuranoStand")) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.standing").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("OuranoPair")) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.pair").withStyle(ChatFormatting.YELLOW));
        if (data.getBoolean("OuranoHot")) lines.add(Component.translatable("jade.prehistoricreborn.ouranosaurus.desert").withStyle(ChatFormatting.GRAY));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Ouranosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.OURANOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Ouranosaurus baby = ModEntities.OURANOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Ouranosaurus o && this.random.nextBoolean() ? o.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkOuranosaurusSpawnRules(EntityType<Ouranosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Iguanodon's and Parasaurolophus' recordings, a hollow sail-backed bellow)

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.OURANO_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.OURANO_CALL.get();
    }

    @Override
    protected SoundEvent stabSound() {
        return ModSounds.OURANO_STAB.get();
    }

    @Override
    protected SoundEvent standSound() {
        return ModSounds.OURANO_DISPLAY.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, RUMBLE, HISS, SNARL, STARTLE, CHIRP, NUZZLE, EGG_NUDGE, YAWN, FRILL_DISPLAY -> ModSounds.OURANO_CALF.get();
                case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.OURANO_ATTACK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? this.alarmSound() : this.isStandingTogether() ? ModSounds.OURANO_DISPLAY.get() : this.callSound();
            case RUMBLE -> this.callSound();
            case FRILL_DISPLAY -> null;                                         // (sailDisplay plays the bellow itself)
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.OURANO_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.OURANO_STEP.get();
            case HISS, SNARL, STARTLE, CHIRP, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.OURANO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.OURANO_CALF.get() : ModSounds.OURANO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OURANO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OURANO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.4F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.OURANO_STEP.get();
    }
}
