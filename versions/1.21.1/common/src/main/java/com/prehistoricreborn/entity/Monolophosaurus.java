package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.MonolophosaurusConfig;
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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
 * Monolophosaurus jiangi, the "single-crested lizard" (Zhao &amp; Currie 1993): a ~5.5 m early tetanuran from the
 * Middle Jurassic Shishugou Formation of Xinjiang, China (~165 million years ago), with one long, hollow crest along
 * the top of its snout - for display, and perhaps a resonator for its calls. It lived among lakes and rivers. In
 * Jurassic World Evolution it is a mid-sized carnivore that lives in pairs or small groups and is at home by the
 * water. Built on the shared senses
 * and AI, a natural predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The crest display</b>: side-on to a rival or a quarry, head high, a hiss - small creatures scatter and a
 *       smaller predator squaring up to it backs down.</li>
 *   <li><b>The resonating call</b>: the hollow crest booms - at dawn and dusk, and when it starts a hunt or is
 *       attacked; its mate hears it from far off and comes.</li>
 *   <li><b>Hunting in pairs</b>: a bonded pair hunts together - when one goes after something, its mate joins in, and
 *       they never fight each other.</li>
 *   <li><b>The lake fisher</b> ({@link RiverFishing}): hungry by a lake or a river with fish in it, it wades in, stands
 *       still over the water and snaps a fish out.</li>
 * </ul>
 * Five colour schemes (Evolution, Tigerstripe, Shishugou, Junggar and Lakeshore), each with its own crest colours;
 * a hatchling takes a parent's. Male and female; never tamed.
 */
public class Monolophosaurus extends IndominusRex {

    /** Renderer scale: hips ~1.7 blocks up, ~8 blocks from snout to tail tip (the Allosaurus is 0.78, ~11 blocks). */
    public static final float MONO_MODEL_SCALE = 0.58F;
    /** The colour schemes, by variant id (textures/entity/monolophosaurus/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"evolution", "tigerstripe", "shishugou", "junggar", "lakeshore"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/monolophosaurus/" + VARIANT_NAMES[i];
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

    /** How far its crest call carries to its mate, and how far the display reaches. */
    public static final double CALL_RANGE = 64.0D;
    private static final double DISPLAY_RANGE = 14.0D;

    // ---- the crest display
    private int displayTicks;
    private int displayCooldown = 100;
    @Nullable
    private LivingEntity displayedAt;
    // ---- the call and the pair
    private int callCooldown;
    private long lastTwilightCall = -1L;
    private boolean answering;
    // ---- fishing (made on first use: registerGoals runs inside the superclass constructor)
    @Nullable
    private RiverFishing fishing;

    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    /** It snaps fish out with its jaws (no thumb-claw gaff): a bite after a still moment over the water. */
    private static final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return MonolophosaurusConfig.fishing();
        }

        @Override
        public float adultModelScale() {
            return MONO_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.MONO_ATTACK.get();
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 24;
        }

        @Override
        public double strikeAhead() {
            return 3.2D;
        }

        @Override
        public double mouthAhead() {
            return 4.6D;
        }

        @Override
        public double mouthUp() {
            return 3.8D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the water";
        }
    }

    public Monolophosaurus(EntityType<? extends Monolophosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        // the long, crested head on its slender neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.6F, 4.6F);
        this.placePart("neck", 3.7F, 3.9F);
        this.placePart("tail_base", -2.8F, 2.6F);
        this.placePart("tail_mid", -4.6F, 2.3F);
        this.placePart("tail_tip", -7.0F, 2.1F);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, 0.0F);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createMonolophosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.6D);
    }

    // =========================================================================== identity & body

    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Monolophosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.fishing().isHolding()) return name + " (eating a fish)";
        if (this.fishing().isFishing()) return name + " (fishing)";
        if (this.isFrillFlared()) return name + " (crest display)";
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
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new com.prehistoricreborn.entity.ai.RiverFishingGoal(this, this.fishing()));
    }

    /** Meat, and the fish it catches (raw or cooked). */
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return stack.is(net.minecraft.world.item.Items.COD) || stack.is(net.minecraft.world.item.Items.SALMON)
                || stack.is(net.minecraft.world.item.Items.TROPICAL_FISH) || stack.is(net.minecraft.world.item.Items.COOKED_COD)
                || stack.is(net.minecraft.world.item.Items.COOKED_SALMON) || super.isFood(stack);
    }

    /** A fish in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return this.fishing().isHolding();
    }

    /** The crest shown (the model reads it as the "frill" channel: the head lifts in display). */
    @Override
    public boolean isFrillFlared() {
        return this.displayTicks > 0;
    }

    @Override
    public float modelScale() {
        return MONO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** Its own kind is not fought on sight. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    /** Its mate (a grown clanmate of its kind) is an ally: they hunt together and share what they see. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other != this && this.isSameSpecies(other) && this.isClanmate(other) || super.isAlly(other);
    }

    // =========================================================================== the crest display

    public void crestDisplay(@Nullable LivingEntity at) {
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 10;
        this.displayCooldown = 400 + this.random.nextInt(300);
        this.displayedAt = at;
        this.playAction(IndominusAction.FRILL_DISPLAY);
        if (at != null) this.revealTo(at);
        ModLog.info("{} SHOWS ITS CREST{}", ModLog.who(this), at != null ? " to " + ModLog.who(at) : "");
        double r = DISPLAY_RANGE * this.sizeScale() / MODEL_SCALE;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive() && !this.isSameSpecies(e))) {
            if (e instanceof IndominusRex d) {
                if (d.isAlly(this)) continue;
                if (d.isBaby() || d.isSmallDinosaur()) {
                    d.fleeFrom(this, 100);
                } else if (!d.isHerbivore() && d.getTarget() == this
                        && d.getBbWidth() * d.getBbHeight() * d.getMaxHealth() < this.getBbWidth() * this.getBbHeight() * this.getMaxHealth()) {
                    ModLog.info("{} backs down from {}'s crest display", ModLog.who(d), ModLog.who(this));
                    d.beginSubmit(this, 80, true);
                    d.ignoreTarget(this, 400);
                }
            } else if (e instanceof Animal a && a.getBbWidth() < 1.2F
                    && !(a instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 16, 7, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.8D);
            }
        }
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        this.displayTicks--;
        LivingEntity at = this.displayedAt;
        if (at != null && at.isAlive() && this.isActionLocked()) {
            // side-on, so the whole crest shows; the head still on it
            double yaw = Mth.atan2(at.getZ() - this.getZ(), at.getX() - this.getX()) * Mth.RAD_TO_DEG - 90.0D;
            float side = (this.getId() & 1) == 0 ? 60.0F : -60.0F;
            this.setYBodyRot(Mth.approachDegrees(this.yBodyRot, (float) yaw + side, 6.0F));
            this.setYRot(this.yBodyRot);
            this.getLookControl().setLookAt(at, 30.0F, 30.0F);
        }
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isAttacking() || this.isActionLocked() || this.isInWater()) return false;
        float s = this.sizeScale() / MODEL_SCALE;
        if (MonolophosaurusConfig.crestDisplay() && this.displayCooldown <= 0 && target != this.displayedAt
                && dist > 7.0D * s && dist < 22.0D * s && this.quarryAware(target) && this.random.nextInt(3) == 0) {
            this.getNavigation().stop();
            this.crestDisplay(target);
            return true;
        }
        return false;
    }

    // =========================================================================== the crest call and the pair

    /** Its mate: the nearest grown clanmate of its kind, of the other sex. */
    @Nullable
    public Monolophosaurus mate(double range) {
        Monolophosaurus best = null;
        double bestD = range * range;
        for (Monolophosaurus m : this.level().getEntitiesOfClass(Monolophosaurus.class, this.getBoundingBox().inflate(range),
                m -> m != this && m.isAlive() && !m.isBaby() && this.isSameSpecies(m) && m.isClanmate(this) && this.oppositeSex(m))) {
            double d = this.distanceToSqr(m);
            if (d < bestD) {
                bestD = d;
                best = m;
            }
        }
        return best;
    }

    /** The resonating call: the hollow crest booms; its mate hears it far off and, if it is a fight, comes. */
    public void crestCall(@Nullable LivingEntity enemy, boolean attacked) {
        if (!MonolophosaurusConfig.crestCall() || this.callCooldown > 0 || this.isBaby()) return;
        this.callCooldown = 200;
        this.playSound(ModSounds.MONO_CALL.get(), 4.5F, this.getVoicePitch());
        ModLog.info("{} gives its CREST CALL{}", ModLog.who(this), enemy != null ? " (" + ModLog.who(enemy) + ")" : "");
        if (enemy == null || !MonolophosaurusConfig.pairHunting()) return;
        Monolophosaurus m = this.mate(CALL_RANGE);
        if (m == null || m.getTarget() != null || m.isRetreating() || !m.canAttack(enemy)) return;
        if (!attacked && !m.isHuntable(enemy)) return;
        if (enemy instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (m.isSleeping()) m.wakeUp();
        m.answering = true;
        try {
            m.setTarget(enemy);
        } finally {
            m.answering = false;
        }
        m.playSound(ModSounds.MONO_CALL.get(), 3.0F, m.getVoicePitch() * 0.95F);
        ModLog.info("{} answers its mate {} and joins the hunt on {}", ModLog.who(m), ModLog.who(this), ModLog.who(enemy));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering || this.isSameSpecies(target)) return;
        this.fishing().abandon();
        this.crestCall(target, false);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide() && this.isAlive()) {
            if (amount >= 4.0F) this.fishing().drop();
            if (source.getEntity() instanceof LivingEntity l && l != this && !this.isSameSpecies(l)) {
                this.callCooldown = 0;
                this.crestCall(l, true);
            }
        }
        return r;
    }

    /** At dawn and at dusk it calls from where it is (once each). */
    private void tickTwilightCall() {
        if (this.isBaby() || this.isSleeping() || this.getTarget() != null || !MonolophosaurusConfig.crestCall()) return;
        long day = this.level().getDayTime();
        long t = day % 24000L;
        long slot = day / 12000L;
        boolean twilight = t > 23000L || t < 600L || t > 12000L && t < 13200L;
        if (twilight && slot != this.lastTwilightCall && this.random.nextInt(60) == 0) {
            this.lastTwilightCall = slot;
            this.callCooldown = 0;
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            this.crestCall(null, false);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        this.fishing().tick();
        this.tickDisplay();
        this.tickTwilightCall();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("MonoTwilightCall", this.lastTwilightCall);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MonoTwilightCall")) this.lastTwilightCall = tag.getLong("MonoTwilightCall");
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.fishing().isFishing()) data.putBoolean("MonoFishing", true);
        Monolophosaurus m = this.isBaby() ? null : this.mate(32.0D);
        if (m != null) data.putString("MonoMate", m.getName().getString());
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.monolophosaurus.colours",
                Component.translatable("variant.prehistoricreborn.monolophosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (this.isFrillFlared()) lines.add(Component.translatable("jade.prehistoricreborn.monolophosaurus.display").withStyle(ChatFormatting.RED));
        if (data.getBoolean("MonoFishing")) lines.add(Component.translatable("jade.prehistoricreborn.monolophosaurus.fishing").withStyle(ChatFormatting.AQUA));
        if (data.contains("MonoMate")) lines.add(Component.translatable("jade.prehistoricreborn.monolophosaurus.mate", data.getString("MonoMate")).withStyle(ChatFormatting.GREEN));
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return MonolophosaurusConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return MonolophosaurusConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return MonolophosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return MonolophosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return MonolophosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return MonolophosaurusConfig.armor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Monolophosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MONOLOPHOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Monolophosaurus baby = ModEntities.MONOLOPHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Monolophosaurus m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkMonolophosaurusSpawnRules(EntityType<Monolophosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Dilophosaurus' and Proceratosaurus' recordings, made bigger and booming)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.MONO_CHIRP.get() : ModSounds.MONO_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP, POUNCE, TEAR -> ModSounds.MONO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.MONO_CHIRP.get() : ModSounds.MONO_THREAT.get();
            case CHIRP -> this.isBaby() ? ModSounds.MONO_CHIRP.get() : ModSounds.MONO_CALL.get();
            case RUMBLE, SNIFF -> ModSounds.MONO_GROWL.get();
            case STOMP, STAGGER -> ModSounds.MONO_STEP.get();
            case NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MONO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.MONO_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();
        if (base == null) return null;
        return this.isBaby() ? ModSounds.MONO_CHIRP.get() : ModSounds.MONO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.MONO_CHIRP.get() : ModSounds.MONO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MONO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.MONO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.75F;
    }
}
