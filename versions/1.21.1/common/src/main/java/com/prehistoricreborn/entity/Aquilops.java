package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.AquilopsConfig;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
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
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Aquilops americanus - the "eagle face" (Farke et al. 2014) of the Early Cretaceous Cloverly Formation of Montana (~108
 * million years ago): the oldest named ceratopsian of North America, a tiny early neoceratopsian about 60 cm long and
 * 1.5 kg - the size of a raven - known from a skull no bigger than a palm, with a strongly hooked, eagle-like beak, a
 * short frill and no horns. It appears in Jurassic World Evolution 3. Built on the Protoceratops ({@link Protoceratops}:
 * the pet, tamed like it with its favourite plants; the colony, the frill display, grazing, the alarm calls and the
 * nest all come with it) - but far smaller: it does not stand up to raptors (it runs), and it digs burrows, not for
 * finds. Its own:
 * <ul>
 *   <li><b>The burrow</b>: with a big hunter close by, or to sleep the night, it digs itself into soft ground until only
 *       its beak and frill show - no hunter can pick it out; it digs out again when the danger has gone (a tamed one when
 *       its owner comes to it).</li>
 *   <li><b>Beak nips</b>: the hooked beak is sharp - a nip draws blood; a tamed one sees off silverfish and endermites
 *       coming at its owner.</li>
 *   <li><b>The danger sense</b> (tamed): a monster or hunter creeping up on its owner from behind gets a warning squawk,
 *       and glows for the owner, through walls, for a few seconds.</li>
 *   <li>Five colour schemes: Evolution (the park game), Cloverly, Raven, Fern and Sagebrush; a hatchling takes a
 *       parent's.</li>
 * </ul>
 */
public class Aquilops extends Protoceratops {

    /** Renderer scale: about 60 cm (0.6 blocks) from beak to tail tip - a real Aquilops. */
    public static final float AQUILOPS_MODEL_SCALE = 0.085F;
    public static final String[] VARIANT_NAMES = {"evolution", "cloverly", "raven", "fern", "sagebrush"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/aquilops/" + VARIANT_NAMES[i];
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

    /**
     * Feeding preferences (taming as the Protoceratops': its favourites about 1 in 3): ferns and beetroot are its
     * favourites (the Early Cretaceous understorey); grass, berries, wheat and carrots less often; seeds are a snack.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 2.0F, Items.FERN, Items.LARGE_FERN, Items.BEETROOT)
            .food(0.15F, 1.5F, Items.SHORT_GRASS, Items.SWEET_BERRIES, Items.WHEAT, Items.CARROT)
            .food(0.06F, 1.5F, Items.APPLE, Items.MELON_SLICE, Items.DEAD_BUSH)
            .treat(1.0F, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.PUMPKIN_SEEDS)
            .build();

    /** Burrowed (synced: the renderer sinks it into the ground). */
    private static final EntityDataAccessor<Boolean> DATA_BURROWED = SynchedEntityData.defineId(Aquilops.class, EntityDataSerializers.BOOLEAN);

    private int burrowTicks;
    private int burrowCheck = 20;
    private int burrowCooldown;
    private int warnCooldown = 60;
    private int squawkCooldown;
    // ---- client: the burrow eased in and out
    private float burrowAnim, burrowAnimO;

    public Aquilops(EntityType<? extends Aquilops> type, Level level) {
        super(type, level);
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder createAquilopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BURROWED, false);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Aquilops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)] + (this.isFemale() ? " female" : " male");
        if (this.isBurrowed()) return name + " (burrowed)";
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
        return AQUILOPS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public float turnAgility() {
        return 2.0F;
    }

    @Override
    public double followStartDistance() {
        return 5.0D;
    }

    @Override
    public double followStopDistance() {
        return 1.6D;
    }

    // =========================================================================== not a Protoceratops: small, and no digger for finds

    /** Far too small to take on a raptor: it runs from them (and hides in its burrow). */
    @Override
    protected boolean fightsRaptors() {
        return false;
    }

    /** Any hunter will take one - a raptor, a Compsognathus, a big predator: it is the size of a raven. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (this.isBurrowed()) return false;                         // burrowed: nothing can pick it out
        return !predator.isHerbivore() && !(predator instanceof Protoceratops) && dwarfs(predator, this);
    }

    @Override
    public boolean readyToDig() {
        return false;
    }

    @Override
    public boolean readyToExcavate() {
        return false;
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return AquilopsConfig.taming();
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.AQUILOPS_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.setBurrowed(false);
    }

    /** Tamed: it watches its owner's back (the danger sense) and sees off the small pests that come at them. */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.isBurrowed() && this.distanceToSqr(owner) < 4.0D * 4.0D && this.burrowTicks > 20 && !this.dangerNear(10.0D)) {
            this.unburrow("its owner comes");
        }
        if (this.isSitting() || (this.tickCount + this.getId()) % 10 != 0) return;
        if (AquilopsConfig.dangerSense()) this.watchOwnersBack(owner);
        if (AquilopsConfig.beakNip() && this.getTarget() == null && !this.isBurrowed()) {
            for (Mob pest : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(8.0D, 3.0D, 8.0D),
                    m -> m.isAlive() && (m instanceof Silverfish || m instanceof Endermite))) {
                ModLog.debug("{} sees off {} for {}", ModLog.who(this), ModLog.who(pest), owner.getName().getString());
                this.defend(pest);
                return;
            }
        }
    }

    // =========================================================================== the danger sense

    /** A monster or hunter coming at its owner from behind (out of the owner's sight): a squawk, and it glows for the owner. */
    private void watchOwnersBack(LivingEntity owner) {
        if (this.warnCooldown > 0) {
            this.warnCooldown -= 10;
            return;
        }
        double range = AquilopsConfig.dangerRange();
        Vec3 look = owner.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        if (look.lengthSqr() < 1.0E-4D) return;
        look = look.normalize();
        LivingEntity sneak = null;
        double best = range * range;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(range, 6.0D, range),
                m -> m.isAlive() && !this.isFriend(m) && (m.getTarget() == owner || m instanceof Enemy && m.distanceToSqr(owner) < 10.0D * 10.0D
                        || m instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby() && r.getTarget() == owner))) {
            Vec3 to = new Vec3(m.getX() - owner.getX(), 0.0D, m.getZ() - owner.getZ());
            double d = to.lengthSqr();
            if (d < 1.0E-4D || d > best) continue;
            boolean behind = to.normalize().dot(look) < 0.2D;                      // outside the owner's view
            boolean unseen = !(owner instanceof Player p) || !p.hasLineOfSight(m);
            if (!behind && !unseen) continue;
            best = d;
            sneak = m;
        }
        if (sneak == null) return;
        this.warnCooldown = 200;
        ModLog.info("{} warns {} of {} behind them", ModLog.who(this), owner.getName().getString(), ModLog.who(sneak));
        this.squawk();
        sneak.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0), this);
        if (owner instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.aquilops.warning", this.getDisplayName(),
                    sneak.getDisplayName()).withStyle(ChatFormatting.GOLD), true);
        }
        this.turnBodyToward(sneak.getX(), sneak.getZ(), 60.0F);
        this.getLookControl().setLookAt(sneak, 30.0F, 30.0F);
    }

    private void squawk() {
        if (this.squawkCooldown > 0) return;
        this.squawkCooldown = 40;
        this.playSound(ModSounds.AQUILOPS_ALARM.get(), 1.2F, this.getVoicePitch());
        if (!this.isActionLocked()) this.playAction(IndominusAction.ALERT_SNAP);
    }

    // =========================================================================== beak nips

    /** The eagle's beak: a nip that draws blood; a small pest is flicked away. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (action != IndominusAction.BITE || target == null || !target.isAlive() || this.isBaby() || !AquilopsConfig.beakNip()) return;
        if (this.distanceTo(target) > 1.3D + target.getBbWidth()) return;
        target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 50, 0), this);
        if (target.getBbWidth() * target.getBbHeight() < 0.4F) {
            Vec3 away = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() > 1.0E-4D) target.push(away.normalize().x * 0.3D, 0.15D, away.normalize().z * 0.3D);
        }
    }

    // =========================================================================== the burrow

    public boolean isBurrowed() {
        return this.entityData.get(DATA_BURROWED);
    }

    private void setBurrowed(boolean b) {
        if (b != this.isBurrowed()) this.entityData.set(DATA_BURROWED, b);
    }

    /** Client: how far it is sunk into the ground (0..1). */
    public float burrowAmount(float pt) {
        return Mth.lerp(pt, this.burrowAnimO, this.burrowAnim);
    }

    private static boolean soft(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.MUD) || s.is(Blocks.CLAY)
                || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.SOUL_SOIL);
    }

    private boolean canBurrowHere() {
        return this.onGround() && !this.isInWater() && soft(this.level().getBlockState(this.getOnPos()));
    }

    @Nullable
    private LivingEntity dangerNearby(double range) {
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 4.0D, range),
                e -> e.isAlive() && e != this && !this.isFriend(e) && (e instanceof IndominusRex r && !r.isHerbivore() && !r.isBaby()
                        && !(r instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null) || e instanceof Enemy))) {
            return e;
        }
        return null;
    }

    private boolean dangerNear(double range) {
        return this.dangerNearby(range) != null;
    }

    private void burrow(String why) {
        ModLog.info("{} BURROWS ({})", ModLog.who(this), why);
        this.setBurrowed(true);
        this.burrowTicks = 0;
        this.getNavigation().stop();
        this.setTarget(null);
        this.playSound(ModSounds.AQUILOPS_DIG.get(), 0.8F, 1.0F + this.random.nextFloat() * 0.2F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.SCRATCH);
        this.dirt(14);
    }

    private void unburrow(String why) {
        ModLog.debug("{} digs out of its burrow ({})", ModLog.who(this), why);
        this.setBurrowed(false);
        this.burrowCooldown = 200;
        if (this.getBehaviourState() == IndominusState.REST) this.setBehaviourState(IndominusState.IDLE);
        this.playSound(ModSounds.AQUILOPS_DIG.get(), 0.7F, 1.15F);
        this.dirt(10);
    }

    private void dirt(int n) {
        if (!(this.level() instanceof ServerLevel sl)) return;
        BlockState ground = this.level().getBlockState(this.getOnPos());
        if (ground.isAir()) return;
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1D, this.getZ(), n, 0.2D, 0.05D, 0.2D, 0.05D);
    }

    private void tickBurrow() {
        if (this.burrowCooldown > 0) this.burrowCooldown--;
        if (this.isBurrowed()) {
            this.burrowTicks++;
            this.getNavigation().stop();
            IndominusState st = this.getBehaviourState();
            if (st != IndominusState.REST && st != IndominusState.SLEEP) this.setBehaviourState(IndominusState.REST);   // lying low in it
            this.claimState();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
            boolean night = this.isRestTime() && !this.isTame();
            if (!this.canBurrowHere() || this.isInWater() || this.getTarget() != null) {
                this.unburrow("disturbed");
            } else if (this.burrowTicks > 200 && (this.burrowTicks % 40 == 0) && !night && !this.dangerNear(14.0D)) {
                this.unburrow("the danger has gone");
            } else if (this.burrowTicks > 12000) {
                this.unburrow("too long");
            }
            return;
        }
        if (--this.burrowCheck > 0) return;
        this.burrowCheck = 20;
        if (!AquilopsConfig.burrow() || this.burrowCooldown > 0 || this.isBaby() && this.random.nextBoolean() || !this.canBurrowHere()
                || this.getTarget() != null || this.isPassenger()) {
            return;
        }
        LivingEntity danger = this.dangerNearby(10.0D);
        if (danger != null && !(this.isTame() && this.isFollowing() && this.getOwner() != null && this.distanceToSqr(this.getOwner()) < 6.0D * 6.0D)) {
            this.squawk();
            this.burrow("hiding from " + danger.getName().getString());
            return;
        }
        if (!this.isTame() && this.isRestTime() && this.random.nextInt(4) == 0) this.burrow("for the night");
    }

    /** Hurt in its burrow: it bolts. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && this.isBurrowed() && !this.level().isClientSide()) this.unburrow("hurt");
        return r;
    }

    // =========================================================================== ticking & saving

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.burrowAnimO = this.burrowAnim;
            this.burrowAnim = Mth.approach(this.burrowAnim, this.isBurrowed() ? 1.0F : 0.0F, this.isBurrowed() ? 0.06F : 0.12F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.squawkCooldown > 0) this.squawkCooldown--;
        this.tickBurrow();
    }

    /** No long roar from it: its call, or the alarm squawk (its own voice, not the Protoceratops'). */
    @Override
    public void call(boolean alarmCall) {
        if (alarmCall) {
            this.squawk();
            return;
        }
        if (this.squawkCooldown > 0) return;
        this.squawkCooldown = 60;
        this.playSound(ModSounds.AQUILOPS_CALL.get(), 0.9F, this.getVoicePitch());
        if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burrowed", this.isBurrowed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setBurrowed(tag.getBoolean("Burrowed"));
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return AquilopsConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return AquilopsConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return AquilopsConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return AquilopsConfig.armor();
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.isBurrowed()) data.putBoolean("AquilopsBurrow", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.aquilops.colours",
                Component.translatable("variant.prehistoricreborn.aquilops." + colours)).withStyle(ChatFormatting.GRAY));
        if (!this.isBaby()) lines.add(Component.translatable(this.isFemale() ? "jade.prehistoricreborn.aquilops.female" : "jade.prehistoricreborn.aquilops.male")
                .withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("AquilopsBurrow")) lines.add(Component.translatable("jade.prehistoricreborn.aquilops.burrowed").withStyle(ChatFormatting.DARK_GREEN));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Aquilops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.AQUILOPS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Aquilops baby = ModEntities.AQUILOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Aquilops a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setSexFromGenes(this.random.nextBoolean());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkAquilopsSpawnRules(EntityType<Aquilops> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                  net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds (the Protoceratops' and Microceratus' recordings, high)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.AQUILOPS_CALL.get();
            case ALERT_SNAP -> ModSounds.AQUILOPS_ALARM.get();
            case CHIRP -> this.isBaby() ? ModSounds.AQUILOPS_CHICK.get() : ModSounds.AQUILOPS_AMBIENT.get();
            case BITE, HEADBUTT, POUNCE -> ModSounds.AQUILOPS_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.AQUILOPS_THREAT.get();
            case SCRATCH -> ModSounds.AQUILOPS_DIG.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.AQUILOPS_CHICK.get() : ModSounds.AQUILOPS_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isBurrowed()) return null;
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.AQUILOPS_CHICK.get();
        return this.getTarget() != null ? ModSounds.AQUILOPS_THREAT.get() : ModSounds.AQUILOPS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.AQUILOPS_CHICK.get() : ModSounds.AQUILOPS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.AQUILOPS_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.35F : 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.3F : this.isFemale() ? 1.06F : 0.96F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }
}
