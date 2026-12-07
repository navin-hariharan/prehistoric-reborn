package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.HerbivoreDefendGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Chilesaurus diegosuarezi, the "platypus dinosaur" of the latest Jurassic Toqui Formation (Aysen, southern Chile; found
 * in 2004 by seven-year-old Diego Suarez): about 3.2 m long and ~0.9 m at the hip as an adult. A meat-eater's body
 * built from a plant-eater's parts - a small head with a short beaked tip and leaf-shaped, forward-leaning teeth, stout
 * arms with two blunt-clawed fingers, a backward-turned pubis like a bird-hipped dinosaur's (room for a long gut), a
 * broad four-toed foot. Whether it was an odd theropod or an early ornithischian is still argued. Built on the shared
 * herbivore brain ({@link HerbivoreDinosaur}: herds, keeping watch, imprinting chicks...) as a timid
 * {@link #smallSpecies() small species}, on the shared biped rig (its own model). Its own:
 * <ul>
 *   <li><b>The bluff</b> (the herbivore that looks like a predator): a SMALL hunter coming at it or its herd - a
 *       Compsognathus, a Coelurus, a Velociraptor, a wolf or a fox - is met with a display: it rears up tall on its
 *       hind legs, spreads its stout arms wide, claws out, and hisses like a meat-eater, and the herd's adults close by
 *       join in. Often (by the hunter's size and hunger) the hunter takes it for a theropod and breaks off: it backs
 *       away and leaves that herd alone for a while. A big hunter is never fooled - from that the whole herd runs.</li>
 *   <li><b>Cornered, it swipes</b>: hit up close, pinned against a wall, or when its bluff is called, it rakes with the
 *       big blunt claw of its first finger - a hard, bruising shove (knocked back, slowed) rather than a cut - then
 *       runs.</li>
 *   <li><b>Big herds</b> (more than a dozen skeletons from one site; it was the commonest dinosaur there): up to twenty
 *       keep together; the one that spots a big hunter gives the alarm and the herd bolts (prey: it runs from frightening
 *       sounds - SoundResponse PREY_FLEE).</li>
 *   <li><b>A ground and low browser</b>: ferns, horsetails, grass and the leaves of bushes and low branches; it crops
 *       with the beak and chews with its leaf-shaped teeth. Hand-fed on ferns, leaves, berries and greens.</li>
 *   <li><b>Prey</b>: every big hunter takes it when it is hungry.</li>
 *   <li>Not tameable, not a mount; a chick imprints on whoever hatches or feeds it (the herbivores' imprinting).</li>
 *   <li>Four skins: Toqui (scaly, banded olive-brown), Aysen (grey-brown filaments, a dark eye mask and a white throat),
 *       Ashfall (sooty filaments speckled with ash, a rust face) and Bluff (scaly, a hunter's bold stripes and blood-red
 *       arms) - it is in no film or game to copy.</li>
 * </ul>
 */
public class Chilesaurus extends HerbivoreDinosaur {

    /** Renderer scale: hips ~0.86 blocks up, the head ~1.5 blocks up, ~3.3 blocks from beak to tail tip. */
    public static final float CHILE_MODEL_SCALE = 0.3F;
    /** The colour schemes, by variant id (textures/entity/chilesaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"toqui", "aysen", "ashfall", "bluff"};
    private static final boolean[] FEATHERED = {false, true, true, false};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final EntityDataAccessor<Boolean> DATA_BLUFF = SynchedEntityData.defineId(Chilesaurus.class, EntityDataSerializers.BOOLEAN);
    /** How long the display lasts (ticks), and how long a hunter it fooled leaves the herd alone. */
    private static final int BLUFF_TICKS = 50;
    private static final int FOOLED_TICKS = 600;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/chilesaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/chilesaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this skin wear the filament fuzz (the model's feather tufts)? */
    public static boolean feathered(int variant) {
        return FEATHERED[Mth.clamp(variant, 0, FEATHERED.length - 1)];
    }

    // ---- the bluff
    private int bluffTicks;
    private int bluffCooldown;
    @Nullable
    private LivingEntity bluffing;
    // ---- the swipe
    private int swipeCooldown;
    @Nullable
    private LivingEntity swipeTarget;

    public Chilesaurus(EntityType<? extends Chilesaurus> type, Level level) {
        super(type, level);
        this.xpReward = 6;
        // the small head on the S-curved neck, the tail held out behind (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.3F, 5.4F);
        this.placePart("neck", 2.9F, 5.0F);
        this.placePart("tail_base", -1.6F, 3.6F);
        this.placePart("tail_mid", -3.4F, 3.4F);
        this.placePart("tail_tip", -5.5F, 3.25F);
    }

    public static AttributeSupplier.Builder createChilesaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)          // no long-distance runner (stout legs): quick in a dash
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.15D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BLUFF, false);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it runs rather than fights: its swipe is its own (hurt / the bluff called)
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreDefendGoal);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Chilesaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isBluffing() ? name + " (bluffing)" : name;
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
        return CHILE_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The bluff: it spreads its stout arms wide (the model's arm fan) while the display is on. */
    @Override
    public boolean fansArms() {
        return true;
    }

    @Override
    public boolean isFrillFlared() {
        return this.isBluffing();
    }

    /** Rearing up tall, arms spread, hissing at a small hunter (synced: the model's display). */
    public boolean isBluffing() {
        return this.entityData.get(DATA_BLUFF);
    }

    /** It never claws through the shared hunting code: its swipe is its own. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== the herbivore hooks

    @Override
    public boolean smallSpecies() {
        return true;
    }

    @Override
    public boolean fleesFromPredators() {
        return true;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** Big herds: it was the commonest dinosaur of its place and time. */
    @Override
    public int maxHerdSize() {
        return IndominusConfig.chileHerdSize();
    }

    @Override
    public double herdRadius() {
        return 14.0D;
    }

    @Override
    public double watchRange() {
        return 26.0D;
    }

    /** Ferns, leaves, berries and greens (also what it breeds on). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(ItemTags.LEAVES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.MOSS_BLOCK)
                || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.SWEET_BERRIES);
    }

    /** It crops with the beak, then chews with its leaf-shaped teeth. */
    @Override
    protected void onGrazed(BlockState plant) {
        if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.CHEW);
    }

    // =========================================================================== the bluff

    /** Is this a hunter small enough to fall for the bluff? (not much bigger than itself, and not a big predator's calf). */
    public boolean bluffable(LivingEntity hunter) {
        if (this.isBaby() || hunter instanceof Player) return false;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = hunter.getBbWidth() * hunter.getBbHeight();
        return theirs <= mine * 1.25F;
    }

    /** A hunter coming: a small one is bluffed (the herd rears up together); a big one - the alarm, and the herd runs. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.chileBluff() && this.bluffable(predator) && !this.isFleeing() && this.distanceToSqr(predator) < 14.0D * 14.0D) {
            if (this.isBluffing()) return;                                 // (already rearing up at it: let the bluff run)
            if (this.bluffCooldown <= 0) {
                this.startBluff(predator, true);
                return;
            }
            if (this.distanceToSqr(predator) > 3.5D * 3.5D) return;          // still facing it down, out of reach
        }
        super.onPredatorSpotted(predator);
    }

    /** Rears up and spreads its arms at the hunter; the herd's adults close by join in. */
    public void startBluff(LivingEntity hunter, boolean rallyHerd) {
        if (this.level().isClientSide() || this.isBaby()) return;
        if (!this.isBluffing()) ModLog.info("{} BLUFFS {} - rears up, arms spread", ModLog.who(this), ModLog.who(hunter));
        this.bluffing = hunter;
        this.bluffTicks = BLUFF_TICKS;
        this.bluffCooldown = 200 + this.random.nextInt(100);
        this.entityData.set(DATA_BLUFF, true);
        this.getNavigation().stop();
        this.setTarget(null);
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
        if (!rallyHerd) return;
        for (Chilesaurus c : this.level().getEntitiesOfClass(Chilesaurus.class, this.getBoundingBox().inflate(12.0D),
                c -> c != this && c.isAlive() && !c.isBaby() && !c.isBluffing())) {
            c.startBluff(hunter, false);
        }
    }

    /** Does the hunter fall for it? More often the more of the herd are rearing up; less often the hungrier it is. */
    private void judgeBluff(LivingEntity hunter) {
        int displaying = 1 + this.level().getEntitiesOfClass(Chilesaurus.class, this.getBoundingBox().inflate(12.0D),
                c -> c != this && c.isBluffing()).size();
        float chance = (float) IndominusConfig.chileBluffChance() + 0.08F * Math.min(4, displaying - 1);
        if (hunter instanceof IndominusRex r && r.isHungry()) chance -= 0.2F;
        if (this.random.nextFloat() < Mth.clamp(chance, 0.05F, 0.95F)) {
            ModLog.info("{} is FOOLED by {}'s bluff - backs off", ModLog.who(hunter), ModLog.who(this));
            fool(hunter, this);
        } else {
            ModLog.info("{} CALLS {}'s bluff", ModLog.who(hunter), ModLog.who(this));
            if (this.distanceToSqr(hunter) < 3.5D * 3.5D) this.swipe(hunter);
            this.fleeFrom(hunter, 140);
        }
    }

    /** The hunter takes the herd for a meat-eater: it leaves every Chilesaurus nearby alone for a while, and backs off. */
    private static void fool(LivingEntity hunter, Chilesaurus at) {
        for (Chilesaurus c : at.level().getEntitiesOfClass(Chilesaurus.class, at.getBoundingBox().inflate(16.0D), Entity::isAlive)) {
            if (hunter instanceof IndominusRex r) r.ignoreTarget(c, FOOLED_TICKS);
        }
        if (hunter instanceof IndominusRex r) {
            r.fleeFrom(at, 40);                                                  // a startled step back, then away
            if (!r.isActionLocked()) r.playAction(IndominusAction.STARTLE);
        } else if (hunter instanceof Mob m) {
            if (m.getTarget() instanceof Chilesaurus) m.setTarget(null);
            if (m instanceof PathfinderMob pm) {
                Vec3 away = DefaultRandomPos.getPosAway(pm, 12, 5, at.position());
                if (away != null) pm.getNavigation().moveTo(away.x, away.y, away.z, 1.3D);
            }
        }
    }

    private void tickBluff() {
        if (this.bluffCooldown > 0) this.bluffCooldown--;
        if (this.bluffTicks <= 0) return;
        LivingEntity h = this.bluffing;
        if (h == null || !h.isAlive() || this.distanceToSqr(h) > 24.0D * 24.0D || this.isFleeing()) {
            this.endBluff();
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(h.getX(), h.getZ(), 15.0F);
        this.getLookControl().setLookAt(h, 30.0F, 30.0F);
        if (this.bluffTicks == BLUFF_TICKS - 20 && !this.isActionLocked()) this.playAction(IndominusAction.HISS);
        if (--this.bluffTicks <= 0) {
            this.judgeBluff(h);
            this.endBluff();
        }
    }

    private void endBluff() {
        this.bluffTicks = 0;
        this.bluffing = null;
        this.entityData.set(DATA_BLUFF, false);
    }

    // =========================================================================== the swipe: cornered

    /** The blunt-clawed swipe of a stout arm (CLAW_SWIPE: lands on its hit frame). */
    public void swipe(LivingEntity target) {
        if (this.swipeCooldown > 0 || this.isActionLocked() || !IndominusConfig.chileSwipe()) return;
        this.swipeCooldown = 50 + this.random.nextInt(30);
        this.swipeTarget = target;
        this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
        this.startAttack(IndominusAction.CLAW_SWIPE, target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.CLAW_SWIPE) {
            LivingEntity t = this.swipeTarget != null ? this.swipeTarget : target;
            this.swipeTarget = null;
            if (t != null && t.isAlive() && !this.isDeadOrDying() && this.distanceTo(t) < 2.2D + t.getBbWidth() * 0.5D) {
                ModLog.info("{} SWIPES {} with its blunt claws", ModLog.who(this), ModLog.who(t));
                this.hurtOne(t, 1.0F, 1.4F);
                if (t.isAlive()) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);   // a bruising shove
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isBluffing() && !this.level().isClientSide()) this.endBluff();
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive() || this.isBaby()) return result;
        // cornered: hit up close - backed against something, or half its strength gone - it swipes before it runs
        if (source.getEntity() instanceof LivingEntity attacker && attacker != this && this.distanceToSqr(attacker) < 3.0D * 3.0D) {
            boolean cornered = this.horizontalCollision || this.getHealth() < this.getMaxHealth() * 0.5F || this.random.nextFloat() < 0.4F;
            if (cornered && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) this.swipe(attacker);
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.swipeCooldown > 0) this.swipeCooldown--;
        this.tickBluff();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ChileBluffCooldown", this.bluffCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bluffCooldown = tag.getInt("ChileBluffCooldown");
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.chileNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.chileMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.chileAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.chileArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Chilesaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Chilesaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Chilesaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CHILESAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Chilesaurus baby = ModEntities.CHILESAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Chilesaurus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkChilesaurusSpawnRules(EntityType<Chilesaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Chilesaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP, CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.CHILE_CHIRP.get();
                case CLAW_SWIPE, STOMP, HEADBUTT, BITE -> ModSounds.CHILE_ATTACK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR, FRILL_DISPLAY, HISS, SNARL -> ModSounds.CHILE_THREAT.get();
            case CHIRP, ALERT_SNAP, STARTLE -> ModSounds.CHILE_ALARM.get();
            case CLAW_SWIPE, STOMP, HEADBUTT, BITE -> ModSounds.CHILE_ATTACK.get();
            case RUMBLE, NUZZLE, EGG_NUDGE -> ModSounds.CHILE_CALL.get();
            case YAWN -> ModSounds.CHILE_AMBIENT.get();
            case STAGGER -> ModSounds.CHILE_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case FRILL_DISPLAY, HISS, ROAR -> 1.6F;
            case CHIRP, ALERT_SNAP -> 1.8F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.CHILE_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.CHILE_CALL.get() : ModSounds.CHILE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CHILE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CHILE_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 1.0F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CHILE_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.CHILE_STEP_RUN.get() : ModSounds.CHILE_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.5F;
    }
}
