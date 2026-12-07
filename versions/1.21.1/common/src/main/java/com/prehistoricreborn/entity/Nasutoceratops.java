package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.NasutoceratopsConfig;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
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
 * Nasutoceratops titusi - the "big-nosed horned face" (Sampson et al. 2013) of the Late Cretaceous Kaiparowits
 * Formation of southern Utah (Grand Staircase-Escalante, ~76 million years ago): a centrosaurine about 4.5-5 m long with
 * an oversized nose (a huge nasal cavity), hardly a nasal horn, a simple frill without spikes - and the LONGEST BROW
 * HORNS of any centrosaurine, sweeping out to the sides and curving forward like a longhorn steer's. It appears in
 * Jurassic World Dominion, Jurassic World: Chaos Theory and Jurassic World Evolution 2. Built on the Triceratops
 * ({@link Triceratops}: the horn charge, territory, the herd that stands its ground, horn-locking contests, gentle calves
 * all come with it; not the lilac sickness of the Jurassic Park Triceratops). Its own:
 * <ul>
 *   <li><b>The longhorn hook</b>: up close its long horns sweep a wide arc - everything in front of it is hooked at once
 *       and flung aside; its gore tears a bleeding wound.</li>
 *   <li><b>The bull's temper</b>: more territorial than a Triceratops (a wider circle).</li>
 *   <li><b>The keen nose</b>: it SMELLS hunters long before it sees them - through walls and undergrowth, even a stalker
 *       lying in wait - snorts the alarm and faces them with its herd.</li>
 *   <li><b>Sounding the alarm</b>: its snort warns every plant-eater round about, of any kind - their herds turn to face
 *       the hunter.</li>
 *   <li>Five colour schemes: Dominion (the film), Evolution (the park game), Kaiparowits, Longhorn and Grand Staircase; a
 *       calf takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches or feeds it.</li>
 * </ul>
 */
public class Nasutoceratops extends Triceratops {

    /** Renderer scale: ~1.9 blocks to the top of the hips, ~6.3 blocks from beak to tail tip (a little smaller than a Styracosaurus). */
    public static final float NASUTO_MODEL_SCALE = 0.6F;
    public static final String[] VARIANT_NAMES = {"dominion", "evolution", "kaiparowits", "longhorn", "grand_staircase"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/nasutoceratops/" + VARIANT_NAMES[i];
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

    // ---- the keen nose
    private int noseScan;
    private int smellCooldown;
    @Nullable
    private LivingEntity smelled;
    private int smelledTicks;

    public Nasutoceratops(EntityType<? extends Nasutoceratops> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the Styracosaurus' proportions (a centrosaurine), the head a little shorter than a Triceratops'
        this.placePart("head", 5.2F, 0.85F);
        this.placePart("neck", 3.35F, 1.3F);
        this.placePart("tail_base", -2.0F, 1.55F);
        this.placePart("tail_mid", -3.35F, 0.85F);
        this.placePart("tail_tip", -5.0F, 0.55F);
    }

    public static AttributeSupplier.Builder createNasutoceratopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 85.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Nasutoceratops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isCharging()) return name + " (charging)";
        if (this.smelledTicks > 0) return name + " (smells a hunter)";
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
        return NASUTO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== the herbivore hooks

    @Override
    public boolean territorial() {
        return NasutoceratopsConfig.territorial();
    }

    @Override
    public double warnRadius() {
        return NasutoceratopsConfig.warnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.6D);
    }

    @Override
    public int maxHerdSize() {
        return 8;
    }

    /** Not the Jurassic Park Triceratops: lilac doesn't make it sick. */
    @Override
    public void poison() {
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return NasutoceratopsConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return NasutoceratopsConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return NasutoceratopsConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return NasutoceratopsConfig.armor();
    }

    // =========================================================================== the longhorn hook

    /** The gore: hooked on a long horn, flung aside - and torn. */
    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (!t.isAlive() || this.isBaby() || !NasutoceratopsConfig.longhornHook()) return;
        this.hookAside(t, 0.5D);
        MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 100 + 40 * lvl, lvl), this);
    }

    /** Up close, the horn thrust becomes a wide sweep: everything in front of it is hooked at once and flung aside. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action != IndominusAction.HEADBUTT || this.isDeadOrDying() || this.isBaby() || !NasutoceratopsConfig.longhornHook()) {
            super.resolveAttack(action, target);
            return;
        }
        float s = this.sizeScale() / MODEL_SCALE;
        double reach = 3.5D * s + 2.0D;
        List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 2.0D, reach),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                        && (e == target || this.isHuntable(e)) && !this.sparedBySplash(e) && this.inArc(e, 8.0D, 80.0F, false)
                        && this.distanceTo(e) < reach + e.getBbWidth() * 0.5D);
        for (LivingEntity e : hits) {
            ModLog.info("{} HOOKS {} on its long horns", ModLog.who(this), ModLog.who(e));
            this.hurtOne(e, 1.1F, 2.0F);
            if (e.isAlive()) this.hookAside(e, 0.45D);
        }
    }

    /** Flung sideways off the horn (to whichever side it is on). */
    private void hookAside(LivingEntity e, double strength) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        Vec3 side = new Vec3(-fwd.z, 0.0D, fwd.x);
        if (side.dot(e.position().subtract(this.position())) < 0.0D) side = side.scale(-1.0D);
        e.push(side.x * strength + fwd.x * 0.15D, 0.3D, side.z * strength + fwd.z * 0.15D);
        e.hurtMarked = true;
    }

    // =========================================================================== the keen nose

    /** Is this a hunter it can smell (a meat-eating dinosaur - even a stalker lying in wait - or a monster after its kind)? */
    private boolean smellable(LivingEntity e) {
        if (!e.isAlive() || e == this) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !r.isBaby() && !(r instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null);
        return this.isPredator(e);
    }

    private void tickNose() {
        if (this.smelledTicks > 0 && --this.smelledTicks == 0) this.smelled = null;
        if (this.smellCooldown > 0) this.smellCooldown--;
        if (--this.noseScan > 0) return;
        this.noseScan = 40;
        if (!NasutoceratopsConfig.keenNose() || this.isSleeping() && this.random.nextInt(3) != 0 || this.isLethargic()) return;
        double range = NasutoceratopsConfig.noseRange();
        LivingEntity best = null;
        double bestD = range * range;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range, 10.0D, range), this::smellable)) {
            double d = this.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null || this.smellCooldown > 0 && best == this.smelled) return;
        boolean fresh = best != this.smelled;
        this.smelled = best;
        this.smelledTicks = 200;
        if (!fresh) return;
        this.smellCooldown = 300;
        ModLog.info("{} SMELLS {} ({} blocks off)", ModLog.who(this), ModLog.who(best), ModLog.num(Math.sqrt(bestD), 1));
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(IndominusAction.SNIFF);
        this.playSound(ModSounds.NASUTO_SNORT.get(), 2.2F, 0.95F + this.random.nextFloat() * 0.1F);
        this.getLookControl().setLookAt(best, 30.0F, 30.0F);
        if (!this.isBaby()) this.onPredatorSpotted(best);                    // the herd's alarm: watch it, or face it
        if (NasutoceratopsConfig.soundsTheAlarm()) {
            for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                    h -> h != this && h.isAlive() && !this.isSameSpecies(h))) {
                if (h.isSleeping()) h.wakeUp();
                if (h.fleesFromPredators()) h.fleeFrom(best, 120);
                else if (!h.isBaby()) h.watch(best);
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        this.tickNose();
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.smelledTicks > 0 && this.smelled != null && this.smelled.isAlive()) data.putString("NasutoSmells", this.smelled.getName().getString());
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.nasutoceratops.colours",
                Component.translatable("variant.prehistoricreborn.nasutoceratops." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.contains("NasutoSmells")) {
            lines.add(Component.translatable("jade.prehistoricreborn.nasutoceratops.smells", data.getString("NasutoSmells")).withStyle(ChatFormatting.GOLD));
        }
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Nasutoceratops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.NASUTOCERATOPS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Nasutoceratops baby = ModEntities.NASUTOCERATOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Nasutoceratops n && this.random.nextBoolean() ? n.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkNasutoceratopsSpawnRules(EntityType<Nasutoceratops> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                        BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Sinoceratops' and Triceratops' recordings, nasal)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.NASUTO_CALF.get() : ModSounds.NASUTO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.NASUTO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY, SNIFF -> this.isBaby() ? ModSounds.NASUTO_CALF.get() : ModSounds.NASUTO_SNORT.get();
            case STOMP, STAGGER -> ModSounds.NASUTO_STEP.get();
            case CHIRP -> ModSounds.NASUTO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.NASUTO_CALF.get() : ModSounds.NASUTO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.NASUTO_CALF.get() : ModSounds.NASUTO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.NASUTO_CALF.get() : ModSounds.NASUTO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NASUTO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.NASUTO_STEP.get();
    }
}
