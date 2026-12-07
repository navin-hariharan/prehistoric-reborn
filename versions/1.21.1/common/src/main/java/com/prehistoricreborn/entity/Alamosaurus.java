package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.AlamosaurusConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Alamosaurus sanjuanensis - the LAST North American titanosaur (latest Cretaceous, Maastrichtian, ~70-66 million years
 * ago: New Mexico's San Juan Basin, Utah's North Horn Formation, Texas' Javelina Formation): ~26-30 m long, one of the
 * biggest dinosaurs of the continent, and it lived alongside Tyrannosaurus rex. A saltasaurid - stockier than its
 * cousin the Patagotitan, with a shorter, higher-carried neck and OSTEODERMS (a titanosaur scute was found with its
 * bones; Jurassic World Evolution 2: "armoured spikes on its back for defence against predators"). In Prehistoric
 * Planet ("North America") an old one dies of age and its carcass feeds the badlands for days.
 * <p>
 * Built on its cousin ({@link Patagotitan}): the infrasound call, the herd's treks side by side, the earth-shaking
 * steps, walking through forests, the titanic stomp, the tail swipe, the hidden calves and the guardians of the young
 * all come with it (and follow the Patagotitan's config switches). Its own:
 * <ul>
 *   <li><b>The armoured back</b>: hits on its back and flanks - from anything that reaches up over its belly line (a big
 *       predator's bite, a blow from above) - and arrows and thrown things are partly stopped by its osteoderms (they
 *       glance off with a clack); a big predator that bites the armour jars its teeth (weakness, a moment's slowness).
 *       Small things that go for its legs and belly do full damage.</li>
 *   <li><b>The tyrant's old foe</b>: a T. rex (or its cousin the Tarbosaurus) in sight is bellowed at - the herd turns to
 *       face it - and its tail and stomp hit a tyrannosaur half as hard again.</li>
 *   <li><b>The shield wall</b>: when hunters come and there are calves about, the adults close up side by side between
 *       the hunter and the calves, their armoured flanks outward.</li>
 *   <li><b>The giant's carcass</b> (Prehistoric Planet): a grown one's death leaves a mountain of meat, and every hungry
 *       meat-eater within 96 blocks comes to the feast.</li>
 *   <li>Five colour schemes: Evolution (the park game), Ojo Alamo, Javelina, North Horn and Badlands (Prehistoric
 *       Planet); a calf takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches it.</li>
 * </ul>
 */
public class Alamosaurus extends Patagotitan {

    /** Renderer scale: ~26 blocks from the nose to the tail tip, the back ~7.4 blocks up, the head carried ~11.5 up. */
    public static final float ALAMO_MODEL_SCALE = 1.8F;
    public static final String[] VARIANT_NAMES = {"evolution", "ojo_alamo", "javelina", "north_horn", "badlands"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /**
     * Body plan in blocks at the true scale, measured from the model (tools/model_generator/geometry_alamosaurus.py): a
     * shorter neck carried higher than the Patagotitan's, a shorter tail. maxRear 0.3: a little lighter, it heaves up
     * a little higher for the stomp.
     */
    private static final SauropodBody BODY = new SauropodBody(2.7F, 6.6F, 11.4F, 11.4F, 11.0F, 10.0F, 13.6F,
            -2.9F, 5.1F, -4.3F, 5.7F, 8.3F, 2.9F, 2.8F, 1.4F, 2.8F, 0.3F);
    /** How long the shield wall holds after the last hunter was seen (ticks). */
    private static final int WALL_TICKS = 100;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/alamosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/alamosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the tyrant's foe
    private int bellowCooldown;
    // ---- the shield wall
    private int wallTicks;
    private int wallCheck;
    @Nullable
    private LivingEntity wallFrom;
    // ---- the armour
    private int clackCooldown;

    public Alamosaurus(EntityType<? extends Alamosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 160;
    }

    public static AttributeSupplier.Builder createAlamosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 440.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 3.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 7.0D)
                .add(Attributes.STEP_HEIGHT, 1.6D);
    }

    @Override
    protected SauropodBody body() {
        return BODY;
    }

    /** The neck rises from the shoulders: a little more bend takes the head to the ground than the Patagotitan's. */
    @Override
    public float neckDownBend() {
        return 1.35F;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Alamosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isShieldWall()) return name + " (shield wall)";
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
        return ALAMO_MODEL_SCALE * (this.isBaby() ? this.babyFactor() : 1.0F);
    }

    /** A hatchling: a grapefruit-sized egg's calf, a little bigger next to its parent than a Patagotitan's. */
    @Override
    protected float babyFactor() {
        return 0.11F;
    }

    /** Herds of up to eight (juveniles of the Javelina Formation were found together). */
    @Override
    public int maxHerdSize() {
        return 8;
    }

    @Override
    public double watchRange() {
        return 44.0D;
    }

    private float k() {
        return (this.isBaby() ? this.babyFactor() : 1.0F) * this.getScale();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return AlamosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return AlamosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return AlamosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return AlamosaurusConfig.armor();
    }

    // =========================================================================== the armoured back

    /** Is this blow aimed at the armour (the back and flanks) rather than the legs and belly? */
    private boolean hitsArmour(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_ARMOR) || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING) || source.getEntity() == null && source.getDirectEntity() == null) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return true;        // arrows and thrown things: they hit the big target - its back
        Entity e = source.getDirectEntity() != null ? source.getDirectEntity() : source.getEntity();
        if (!(e instanceof LivingEntity l)) return false;
        double belly = this.getY() + BODY.hipU() * 0.55D * this.k();      // the belly line
        return l.getY() + l.getBbHeight() * 0.85D > belly;                 // it reaches up over it: the back and flanks
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && !this.isBaby() && AlamosaurusConfig.osteodermArmour() && amount > 0.0F && this.hitsArmour(source)) {
            float kept = 1.0F - (float) AlamosaurusConfig.armourReduction();
            if (this.clackCooldown <= 0) {
                this.clackCooldown = 10;
                this.playSound(ModSounds.ALAMO_ARMOUR.get(), 1.6F, 0.85F + this.random.nextFloat() * 0.25F);
                if (this.level() instanceof ServerLevel sl) {
                    Vec3 at = source.getSourcePosition() != null ? source.getSourcePosition() : this.position().add(0.0D, BODY.hipU() * this.k(), 0.0D);
                    sl.sendParticles(ParticleTypes.CRIT, at.x, Math.max(at.y, this.getY() + BODY.hipU() * this.k()), at.z, 6, 0.4D, 0.3D, 0.4D, 0.1D);
                }
            }
            // a big predator that bites the armour jars its teeth
            if (source.getEntity() instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby() && source.getDirectEntity() == r
                    && r.getBbWidth() * r.getBbHeight() > 4.0F) {
                r.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
                r.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1), this);
            }
            ModLog.debug("{}: osteoderms take {} of {}", ModLog.who(this), ModLog.num(amount * (1.0F - kept), 1), ModLog.num(amount, 1));
            amount *= kept;
        }
        boolean result = super.hurt(source, amount);
        if (result && this.isAlive() && !this.level().isClientSide() && source.getEntity() instanceof LivingEntity a && this.isTyrant(a)) {
            this.bellowAtTyrant(a);
        }
        return result;
    }

    public boolean isArmoured() {
        return !this.isBaby() && AlamosaurusConfig.osteodermArmour();
    }

    // =========================================================================== the tyrant's old foe

    private boolean isTyrant(Entity e) {
        return e instanceof TyrannosaurusRex t && t.isAlive() && !t.isBaby();
    }

    /** A tyrannosaur in sight: the bellow, and the herd turns to face it. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        super.onPredatorSpotted(predator);
        if (this.isTyrant(predator)) this.bellowAtTyrant(predator);
        if (!this.isBaby() && AlamosaurusConfig.shieldWall() && !this.calvesNear(24.0D).isEmpty()) this.formWall(predator);
    }

    private void bellowAtTyrant(LivingEntity tyrant) {
        if (this.bellowCooldown > 0 || this.isBaby() || !AlamosaurusConfig.tyrantFoe()) return;
        this.bellowCooldown = 300;
        ModLog.info("{} BELLOWS at its old foe {}", ModLog.who(this), ModLog.who(tyrant));
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.ALAMO_BELLOW.get(), SoundSource.NEUTRAL, 6.0F,
                0.9F + this.random.nextFloat() * 0.1F);
        for (Alamosaurus o : this.level().getEntitiesOfClass(Alamosaurus.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                o -> o != this && this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && o.getTarget() == null)) {
            o.bellowCooldown = Math.max(o.bellowCooldown, 200);
            o.watch(tyrant);
        }
    }

    /** Its tail and stomp land half as hard again on a tyrannosaur. */
    @Override
    protected void hurtOne(LivingEntity target, float damageMul, float knockback) {
        if (AlamosaurusConfig.tyrantFoe() && this.isTyrant(target)) damageMul *= 1.5F;
        super.hurtOne(target, damageMul, knockback);
    }

    // =========================================================================== the shield wall

    public boolean isShieldWall() {
        return this.wallTicks > 0;
    }

    private void formWall(LivingEntity hunter) {
        for (Alamosaurus o : this.level().getEntitiesOfClass(Alamosaurus.class, this.getBoundingBox().inflate(32.0D, 12.0D, 32.0D),
                o -> this.isSameSpecies(o) && o.isAlive() && !o.isBaby())) {
            if (o.wallTicks <= 0) ModLog.info("{} closes up in the SHIELD WALL against {}", ModLog.who(o), ModLog.who(hunter));
            o.wallTicks = WALL_TICKS;
            o.wallFrom = hunter;
        }
    }

    /**
     * Holding the wall: each adult takes its place in a line across the hunter's way, between it and the calves (the
     * middle of the calves), a body's width apart, its flank to the hunter - the line re-forms as the hunter circles.
     */
    private void tickShieldWall() {
        if (this.wallTicks <= 0) return;
        LivingEntity h = this.wallFrom;
        if (h == null || !h.isAlive() || this.isBaby() || !AlamosaurusConfig.shieldWall() || this.distanceToSqr(h) > 48.0D * 48.0D) {
            this.endWall();
            return;
        }
        this.wallTicks--;
        if (this.getTarget() != null || this.isRearing() || this.isFleeing()) return;     // (fighting: the fight comes first)
        if (++this.wallCheck < 10) return;
        this.wallCheck = 0;
        List<HerbivoreDinosaur> calves = this.calvesNear(28.0D);
        if (calves.isEmpty()) {
            this.endWall();
            return;
        }
        Vec3 mid = Vec3.ZERO;
        for (HerbivoreDinosaur c : calves) mid = mid.add(c.position());
        mid = mid.scale(1.0D / calves.size());
        Vec3 toward = new Vec3(h.getX() - mid.x, 0.0D, h.getZ() - mid.z);
        if (toward.lengthSqr() < 1.0E-3D) return;
        toward = toward.normalize();
        Vec3 across = new Vec3(-toward.z, 0.0D, toward.x);
        List<Alamosaurus> wall = this.level().getEntitiesOfClass(Alamosaurus.class, this.getBoundingBox().inflate(40.0D, 12.0D, 40.0D),
                o -> this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && o.wallTicks > 0);
        wall.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        int n = wall.size();
        int i = Math.max(0, wall.indexOf(this));
        double spacing = this.getBbWidth() + 2.0D;
        double off = (i - (n - 1) * 0.5D) * spacing;
        Vec3 spot = mid.add(toward.scale(7.0D * Math.max(0.5D, this.k()) + this.getBbWidth())).add(across.scale(off));
        if (this.position().distanceToSqr(spot.x, this.getY(), spot.z) > 4.0D) {
            this.getNavigation().moveTo(spot.x, spot.y, spot.z, 0.9D);
        } else {
            this.getNavigation().stop();
            // flank to the hunter: face along the line
            double sgn = (this.getId() & 1) == 0 ? 1.0D : -1.0D;
            this.turnBodyToward(this.getX() + across.x * sgn, this.getZ() + across.z * sgn, 6.0F);
            this.getLookControl().setLookAt(h, 20.0F, 20.0F);
        }
    }

    private void endWall() {
        this.wallTicks = 0;
        this.wallFrom = null;
    }

    // =========================================================================== the giant's carcass

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide() || this.isBaby() || !AlamosaurusConfig.giantsCarcass()) return;
        int came = 0;
        for (IndominusRex r : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(96.0D, 32.0D, 96.0D),
                r -> r != this && r.isAlive() && !r.isHerbivore() && r.getTarget() == null && r.wantsFood()
                        && !(r instanceof OwnableEntity o && o.getOwnerUUID() != null))) {
            if (came++ >= 12) break;
            r.getNavigation().moveTo(this.getX(), this.getY(), this.getZ(), 1.0D);
        }
        if (came > 0) ModLog.info("{} dies - {} meat-eaters come to the GIANT'S CARCASS", ModLog.who(this), came);
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.bellowCooldown > 0) this.bellowCooldown--;
        if (this.clackCooldown > 0) this.clackCooldown--;
        this.tickShieldWall();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BellowCooldown", this.bellowCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BellowCooldown")) this.bellowCooldown = tag.getInt("BellowCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isShieldWall()) data.putBoolean("AlamoWall", true);
        if (this.isMigrating()) data.putBoolean("AlamoTrek", true);
        if (this.isHidden()) data.putBoolean("AlamoHidden", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.colours",
                Component.translatable("variant.prehistoricreborn.alamosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isArmoured()) lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.armoured").withStyle(ChatFormatting.GOLD));
        if (data.getBoolean("AlamoWall")) lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.wall").withStyle(ChatFormatting.RED));
        if (data.getBoolean("AlamoTrek")) lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.trek").withStyle(ChatFormatting.AQUA));
        if (data.getBoolean("AlamoHidden")) lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.hidden").withStyle(ChatFormatting.DARK_GREEN));
        if (this.isRumbling()) lines.add(Component.translatable("jade.prehistoricreborn.alamosaurus.rumble").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Alamosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ALAMOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Alamosaurus baby = ModEntities.ALAMOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Alamosaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAlamosaurusSpawnRules(EntityType<Alamosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (from the Patagotitan's and Dreadnoughtus' recordings)

    @Override
    protected SoundEvent infrasoundSound() {
        return ModSounds.ALAMO_INFRASOUND.get();
    }

    @Override
    protected SoundEvent callSound() {
        return this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_CALL.get();
    }

    @Override
    protected SoundEvent sneezeSound() {
        return ModSounds.ALAMO_SNEEZE.get();
    }

    @Override
    protected SoundEvent thudSound() {
        return ModSounds.ALAMO_STEP.get();
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_THREAT.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.ALAMO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.ALAMO_STEP.get();
            case CHIRP -> ModSounds.ALAMO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    /** (No low rumble of its own: its ambient call, rationed.) */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return null;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.ALAMO_CALF.get() : ModSounds.ALAMO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ALAMO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 3.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ALAMO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return this.isBaby() ? 0.4F : 2.0F;
    }
}
