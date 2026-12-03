package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Parasaurolophus walkeri, the crested duck-bill of the Late Cretaceous - the first hadrosaur, built on the shared
 * hadrosaur brain ({@link HadrosaurDinosaur}, itself the herbivore brain: grazing, herds, keeping watch, calves,
 * imprinting) and the hadrosaur rig (HadrosaurModel: on four legs to graze, on two to run). Its own:
 * <ul>
 *   <li><b>The crest call</b> (palaeontology: the hollow crest is a resonating tube - a long, low note): the herd keeps
 *       in touch with it, and the first to see a predator rears up and sounds the ALARM, which carries far: every
 *       plant-eater within ~48 blocks runs (or turns to face the danger), animals scatter, players hear where it came
 *       from.</li>
 *   <li><b>The stampede</b> (Jurassic Park III's herd with the raptors, Fallen Kingdom's eruption): the herd runs as
 *       one on its hind legs, bowling over people and smaller animals and trampling plants and fences; it tires on a
 *       long chase (The Lost World's round-up).</li>
 *   <li><b>Peaceful</b>: it flees big predators; something small that attacks it gets a tail swing, a kick or the
 *       rearing strike. A favourite prey of the big hunters.</li>
 *   <li><b>Mixed herds</b> (Jurassic World's Gyrosphere valley): alone, it joins other plant-eaters.</li>
 *   <li>Grazes ferns, grass and crops and rears up to browse leaves; drinks at rivers; swims.</li>
 *   <li>Calves (a small bump of a crest, like the juvenile "Joe") imprint on whoever hatches or feeds them.</li>
 *   <li>Four colour schemes: Isla Sorna (the films), Walkeri, Tubicen and Dusk; a calf takes a parent's.</li>
 * </ul>
 */
public class Parasaurolophus extends HadrosaurDinosaur {

    /** Renderer scale: ~11 blocks from the bill to the tail tip, ~2.65 blocks at the hip, the crest ~4 blocks up. */
    public static final float PARA_MODEL_SCALE = 0.92F;
    public static final String[] VARIANT_NAMES = {"isla_sorna", "walkeri", "tubicen", "dusk"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/parasaurolophus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/parasaurolophus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public Parasaurolophus(EntityType<? extends Parasaurolophus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the long head with its crest, the S-necked reach, the long tail held out (adult offsets at the Indominus' scale)
        this.placePart("head", 5.35F, 3.2F);
        this.placePart("neck", 3.4F, 2.2F);
        this.placePart("tail_base", -2.3F, 3.0F);
        this.placePart("tail_mid", -4.5F, 3.1F);
        this.placePart("tail_tip", -7.15F, 3.2F);
    }

    public static AttributeSupplier.Builder createParasaurolophusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Parasaurolophus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFleeing()) return name + (this.isExhausted() ? " (exhausted)" : " (stampeding)");
        if (this.inMixedHerd()) return name + " (mixed herd)";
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
        return PARA_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.paraNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.paraMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.paraAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.paraArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Parasaurolophus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Parasaurolophus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Parasaurolophus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PARASAUROLOPHUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Parasaurolophus baby = ModEntities.PARASAUROLOPHUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Parasaurolophus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkParasaurolophusSpawnRules(EntityType<Parasaurolophus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                         BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Parasaurolophus recordings)

    @Override
    protected SoundEvent alarmSound() {
        return ModSounds.PARA_ALARM.get();
    }

    @Override
    protected SoundEvent callSound() {
        return ModSounds.PARA_CALL.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.PARA_CALF.get() : this.isSoundingAlarm() ? this.alarmSound() : this.callSound();
            case RUMBLE -> this.isBaby() ? ModSounds.PARA_CALF.get() : this.callSound();
            case BITE, HEADBUTT, TAIL_WHIP, CLAW_SWIPE -> ModSounds.PARA_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.PARA_STEP.get();
            case HISS, SNARL, STARTLE, CHIRP -> this.isBaby() ? ModSounds.PARA_CALF.get() : ModSounds.PARA_AMBIENT.get();
            case NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PARA_CALF.get() : ModSounds.PARA_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isSoundingAlarm() ? 8.0F : 3.5F;        // the alarm carries ~130 blocks
            case RUMBLE -> 3.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.PARA_CALF.get() : ModSounds.PARA_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PARA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PARA_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.8F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PARA_STEP.get();
    }
}
