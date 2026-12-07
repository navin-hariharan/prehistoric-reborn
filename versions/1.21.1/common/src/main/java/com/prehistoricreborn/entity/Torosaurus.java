package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.TorosaurusConfig;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Torosaurus latus - the "perforated lizard" (Marsh 1891: Greek toreo, to pierce - not "bull") of the very end of the
 * Cretaceous of western North America (Hell Creek, Lance, the Javelina Formation of Texas; ~68-66 million years ago):
 * a chasmosaurine as big as a Triceratops (~8-9 m, 6+ t) with the BIGGEST SKULL of any land animal ever found (~2.8 m),
 * nearly half of it a long, broad frill pierced by two big oval openings, and long brow horns. In 2010 Scannella and
 * Horner proposed that it is only a fully grown Triceratops (the "Toroceratops" debate); most specimens since point to two
 * animals. It appears in Jurassic World Evolution 1 and 2. Built on the Triceratops ({@link Triceratops}: the horn charge,
 * territory, the herd that stands its ground, horn-locking contests, the lilac sickness and gentle calves all come with
 * it). Its own:
 * <ul>
 *   <li><b>The great frill display</b>: the biggest skull of any land animal turned broadside and flushed with blood (the
 *       renderer's flush overlay) - a hunter SMALLER than it that sees the display backs off and leaves it and its herd
 *       alone for a while (raptors, Dilophosaurus, the mid-sized hunters); a big one is not impressed, nor a starving
 *       one, nor a lab hybrid.</li>
 *   <li><b>The frill shield</b>: the great frill turns what comes at its face - a quarter less damage from the front, and
 *       arrows and other missiles from the front glance off it.</li>
 *   <li><b>The herd ring</b> ({@link CalfRing}): when a predator comes and there are calves about, the adults ring them,
 *       horns out.</li>
 *   <li><b>The elder of the herd</b> (the "Toroceratops" nod): a lone adult walks with a Triceratops herd close by and
 *       guards its calves as its own.</li>
 *   <li>Five colour schemes: Evolution (the park game), Lance, Javelina, Elder (an old Triceratops' look) and Bison; a calf
 *       takes a parent's. Not tameable, not a mount - a calf imprints on whoever hatches or feeds it.</li>
 * </ul>
 */
public class Torosaurus extends Triceratops implements CalfRing.Holder {

    /** Renderer scale: ~3.6 blocks to the top of the back, the frill ~5 up, ~11 blocks from the beak to the tail tip. */
    public static final float TORO_MODEL_SCALE = 1.0F;
    public static final String[] VARIANT_NAMES = {"evolution", "lance", "javelina", "elder", "bison"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/torosaurus/" + VARIANT_NAMES[i];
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

    /** The frill's display flush overlay (drawn translucent over the hide while the frill is flared). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    @Nullable
    private CalfRing ring;
    /** The elder of the herd: the Triceratops herd's leader a lone adult walks with. */
    @Nullable
    private HerbivoreDinosaur elderOf;
    private int elderCheck;
    private int displayCooldown;
    private int scareCooldown;

    public Torosaurus(EntityType<? extends Torosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 65;
        // the huge head with its very long frill: the head hitbox a little further out and higher than the Triceratops'
        this.placePart("head", 6.3F, 1.1F);
        this.placePart("neck", 3.9F, 1.4F);
    }

    public static AttributeSupplier.Builder createTorosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 140.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Torosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isSick()) return name + " (sick)";
        if (this.calfRing().isHolding()) return name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)");
        if (this.isCharging()) return name + " (charging)";
        if (this.isFrillFlared()) return name + " (frill display)";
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
        return TORO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
    }

    @Override
    public boolean territorial() {
        return TorosaurusConfig.territorial();
    }

    @Override
    public double warnRadius() {
        return TorosaurusConfig.warnRadius();
    }

    /** Smaller herds than the Triceratops' (its fossils are rare: a few animals together). */
    @Override
    public int maxHerdSize() {
        return 6;
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return TorosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return TorosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return TorosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return TorosaurusConfig.armor();
    }

    // =========================================================================== the great frill display

    /** A predator coming: the frill flashed at it (and the herd rings up round the calves). */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (TorosaurusConfig.herdRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
        if (!this.isBaby() && TorosaurusConfig.frillDisplay() && this.displayCooldown <= 0 && !this.isActionLocked() && !this.isLethargic()) {
            this.displayCooldown = 160 + this.random.nextInt(80);
            this.getLookControl().setLookAt(predator, 30.0F, 30.0F);
            this.playAction(IndominusAction.FRILL_DISPLAY);
        }
    }

    @Override
    public void watch(LivingEntity predator) {
        if (TorosaurusConfig.herdRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    /** While its frill is up (the threat display, the ring, the flash, the charge): smaller hunters that see it back off. */
    private void scareSmallerHunters() {
        float mine = this.getBbWidth() * this.getBbHeight();
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(18.0D, 8.0D, 18.0D),
                r -> r.isAlive() && !r.isHerbivore() && !r.isBaby() && !r.killsOnSight() && !(r instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null))) {
            if (p.getBehaviourState() == IndominusState.SUBMIT || p.isHungry()) continue;      // a starving hunter isn't bluffed
            if (p.getBbWidth() * p.getBbHeight() >= mine * 0.85F || !p.hasLineOfSight(this)) continue;   // a big one isn't impressed
            LivingEntity pt = p.getTarget();
            boolean menacing = pt == this || pt instanceof HerbivoreDinosaur h && (this.isSameSpecies(h) || h.isBaby())
                    || pt == null && p.distanceToSqr(this) < 14.0D * 14.0D;
            if (!menacing) continue;
            ModLog.info("{} is FACED DOWN by {}'s great frill", ModLog.who(p), ModLog.who(this));
            if (pt != null) {
                p.setTarget(null);
                p.ignoreTarget(pt, 600);
            }
            p.ignoreTarget(this, 600);
            p.beginSubmit(this, 60, true);
        }
    }

    // =========================================================================== the frill shield

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (TorosaurusConfig.frillShield() && !this.isBaby() && !source.is(DamageTypeTags.BYPASSES_ARMOR) && !this.level().isClientSide()) {
            Entity direct = source.getDirectEntity();
            if (direct instanceof Projectile pr && this.inArc(pr, 12.0D, 60.0F, false)) {
                amount *= 0.2F;                                       // the missile glances off the frill
                this.level().playSound(null, pr.getX(), pr.getY(), pr.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 1.0F,
                        0.7F + this.random.nextFloat() * 0.2F);
                ModLog.debug("{} - a missile glances off its frill", ModLog.who(this));
            } else if (source.getEntity() instanceof LivingEntity a && a != this && this.inArc(a, 9.0D, 55.0F, false)) {
                amount *= 0.75F;                                      // a blow at its face: the frill and horns take it
            }
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== the elder of the herd

    /** Its own herd's leader - or, alone, the leader of a Triceratops herd close by (the "Toroceratops" nod). */
    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own != null || this.isBaby() || !TorosaurusConfig.elderOfTheHerd()) return own;
        if (this.elderOf != null && !this.elderOf.isAlive()) this.elderOf = null;
        return this.elderOf;
    }

    /** A lone adult walking with a Triceratops herd. */
    public boolean isElderOfHerd() {
        return this.elderOf != null && this.elderOf.isAlive();
    }

    private void tickElder() {
        if (--this.elderCheck > 0) return;
        this.elderCheck = 200 + this.random.nextInt(40);
        this.elderOf = null;
        if (this.isBaby() || !TorosaurusConfig.elderOfTheHerd() || this.herdSize(32.0D) > 1) return;
        HerbivoreDinosaur best = null;
        double bestD = 40.0D * 40.0D;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(40.0D),
                h -> h.isAlive() && !h.isBaby() && h.getClass() == Triceratops.class)) {
            double d = this.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        if (best != null) {
            HerbivoreDinosaur lead = best.getHerdLeader();
            this.elderOf = lead != null ? lead : best;
            ModLog.debug("{} walks with the Triceratops herd of {}", ModLog.who(this), ModLog.who(this.elderOf));
        }
    }

    /** The Triceratops calves of the herd it walks with: a hunter going for one is taken on. */
    private void guardHerdCalves() {
        if (!this.isElderOfHerd() || this.getTarget() != null || this.isLethargic()) return;
        for (HerbivoreDinosaur calf : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(16.0D),
                h -> h.isAlive() && h.isBaby() && h.getClass() == Triceratops.class)) {
            LivingEntity attacker = calf.getLastHurtByMob();
            if (attacker == null || !attacker.isAlive() || calf.tickCount - calf.getLastHurtByMobTimestamp() > 200) {
                attacker = null;
                for (Mob m : this.level().getEntitiesOfClass(Mob.class, calf.getBoundingBox().inflate(12.0D), m -> m.getTarget() == calf && m.isAlive())) {
                    attacker = m;
                    break;
                }
            }
            if (attacker != null && !(attacker instanceof HerbivoreDinosaur) && !this.isFriend(attacker)) {
                ModLog.info("{} defends the Triceratops calf {} from {}", ModLog.who(this), ModLog.who(calf), ModLog.who(attacker));
                this.engage(attacker, 1200);
                return;
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isDeadOrDying()) return;
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.scareCooldown > 0) this.scareCooldown--;
        this.calfRing().tick();
        this.tickElder();
        if ((this.tickCount + this.getId()) % 20 == 0) {
            if (!this.isBaby() && TorosaurusConfig.frillDisplay() && this.isFrillFlared() && this.scareCooldown <= 0) {
                this.scareCooldown = 40;
                this.scareSmallerHunters();
            }
            this.guardHerdCalves();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FrillDisplayCooldown", this.displayCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.displayCooldown = tag.getInt("FrillDisplayCooldown");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.calfRing().isHolding()) data.putBoolean("ToroRing", true);
        if (this.isElderOfHerd()) data.putBoolean("ToroElder", true);
        if (!this.isBaby() && this.isFrillFlared() && !this.isCharging()) data.putBoolean("ToroDisplay", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.torosaurus.colours",
                Component.translatable("variant.prehistoricreborn.torosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (data.getBoolean("Sick")) lines.add(Component.translatable("jade.prehistoricreborn.torosaurus.sick").withStyle(ChatFormatting.DARK_GREEN));
        if (data.getBoolean("ToroDisplay")) lines.add(Component.translatable("jade.prehistoricreborn.torosaurus.display").withStyle(ChatFormatting.RED));
        if (data.getBoolean("ToroRing")) {
            lines.add(Component.translatable(this.isBaby() ? "jade.prehistoricreborn.torosaurus.ring_calf" : "jade.prehistoricreborn.torosaurus.ring")
                    .withStyle(ChatFormatting.RED));
        }
        if (data.getBoolean("ToroElder")) lines.add(Component.translatable("jade.prehistoricreborn.torosaurus.elder").withStyle(ChatFormatting.GOLD));
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Torosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TOROSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Torosaurus baby = ModEntities.TOROSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Torosaurus t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkTorosaurusSpawnRules(EntityType<Torosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (from the Triceratops' and Chasmosaurus' recordings, deeper)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.TORO_ATTACK.get();
            case FRILL_DISPLAY -> this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_DISPLAY.get();
            case HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_SNORT.get();
            case STOMP, STAGGER -> ModSounds.TORO_STEP.get();
            case CHIRP -> ModSounds.TORO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while sick, listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.TORO_CALF.get() : ModSounds.TORO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TORO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TORO_STEP.get();
    }
}
