package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rugops primus, the "wrinkle face" - a small abelisaurid (~4.4-6 m) of Late Cretaceous Niger (Echkar Formation, ~95
 * million years ago; Sereno, Wilson and Conrad 2004). Its skull is short, tall and lightly built, the face rough and
 * wrinkled, an armour-like papillate texture over the snout and a row of seven pits down each nasal bone - perhaps the
 * anchors of a crest or of display skin. Paul Sereno suggested it may have been mostly a scavenger; Planet Dinosaur
 * (BBC, 2011) shows one living off the scraps of a Spinosaurus' kills. Built on the shared senses and AI; what makes it
 * a Rugops:
 * <ul>
 *   <li><b>A scavenger's nose</b>: when anything dies within ~64 blocks a hungry Rugops smells the blood and comes to feed
 *       on the carcass (RugopsEvents); it scents meat lying on the ground from 48 blocks and a wounded creature (below
 *       half its health) from 40 - it goes to see, and it can follow a bleeding quarry it can no longer see.</li>
 *   <li><b>The kill thief</b>: a bigger predator feeding on its kill draws it in; it hangs back, shows its face, then
 *       DASHES in, snatches a mouthful (fed and healed) and runs with the meat in its jaws - the owner may chase it off.
 *       A smaller or equal predator at a carcass is simply driven off it by the face display.</li>
 *   <li><b>The face display</b>: the fleshy crest along its nasals swells and the crest and the wrinkled face FLUSH
 *       (the renderer's flush overlay); it turns its head to show the face and hisses. Small creatures and smaller
 *       predators scatter; it uses it to bluff bigger quarry and to settle contests with its own kind.</li>
 *   <li><b>An opportunist</b>: like every carnivore it attacks players on sight (config), but it reads its quarry. A
 *       wounded or weak one (below half health, or unarmoured and unarmed) it goes for at once and bites harder (+30%).
 *       A strong one (well armoured or armed, and healthy) it SIZES UP: it keeps its distance, circles, displays and
 *       growls - and commits only when the quarry is hurt, turns its back, or a packmate joins; if it is badly hurt
 *       while sizing up it gives up and slinks away. Animals that are hurt are fair game even when it is not hungry.</li>
 *   <li><b>A weak bite, a rough head</b>: many small slicing teeth (the highest tooth count of the abelisaurids) but a
 *       light bite; its own kind settle rivalry with low, shoving head-butts with their rough, armour-like snouts
 *       (Delcourt 2018, like marine iguanas) - the loser yields instead of fighting to the death.</li>
 *   <li>A smaller predator: the giants (T. rex, Giganotosaurus, Spinosaurus...) treat it as prey and it runs from them
 *       (unless it is stealing their meal); tiny abelisaurid arms (no claw swipe); it sniffs the wind (the poser).</li>
 *   <li>Four colour schemes (Echkar, Vulture, Sahara, Tegama); a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed, not a mount. No natural spawning: lab only (Carnotaurus DNA + Fox + Armadillo).
 */
public class Rugops extends IndominusRex {

    /** Renderer scale: hips ~1.55 blocks up, ~7.4 blocks from snout to tail tip (the Carnotaurus is ~10). */
    public static final float RUGOPS_MODEL_SCALE = 0.52F;
    /** The colour schemes, by variant id (textures/entity/rugops/<name>.png). */
    public static final String[] VARIANT_NAMES = {"echkar", "vulture", "sahara", "tegama"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/rugops/" + VARIANT_NAMES[i];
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

    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** The face display is on (crest swollen, face flushed): synced for the model and the flush overlay. */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Rugops.class, EntityDataSerializers.BOOLEAN);

    /** How far it smells a death (blocks; RugopsEvents), meat on the ground, a wounded creature. */
    public static final double BLOOD_SCENT = 64.0D;
    private static final double MEAT_SCENT = 48.0D;
    private static final double WOUND_SCENT = 40.0D;
    /** How far a feeding predator's kill draws it in to steal. */
    private static final double STEAL_RANGE = 48.0D;
    /** The display scatters small creatures this far. */
    private static final double DISPLAY_RANGE = 12.0D;
    /** Sizing up a strong quarry: the distance it keeps, the longest it hesitates before it commits anyway. */
    private static final double SIZE_UP_DIST = 8.0D;
    private static final int SIZE_UP_MAX = 200;

    // ---- the face display
    private int displayTicks;
    private int displayCooldown = 60;
    @Nullable
    private LivingEntity displayedAt;
    // ---- scent
    private int scentCooldown = 40;
    private int sniffCooldown;
    // ---- the kill thief
    private enum Steal { NONE, APPROACH, DASH, ESCAPE }
    private Steal steal = Steal.NONE;
    @Nullable
    private IndominusRex stealFrom;
    @Nullable
    private Vec3 stealSpot;
    private int stealTicks;
    private int stealCooldown = 200;
    // ---- the opportunist: sizing up a strong quarry
    @Nullable
    private LivingEntity sizingUp;
    private int sizeUpTicks;
    private int circleSide = 1;
    @Nullable
    private LivingEntity committedTo;
    private int growlCooldown;

    public Rugops(EntityType<? extends Rugops> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the short, tall head on its short neck, the tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.4F, 3.9F);
        this.placePart("neck", 3.4F, 3.3F);
        this.placePart("tail_base", -2.3F, 2.6F);
        this.placePart("tail_mid", -4.2F, 2.4F);
        this.placePart("tail_tip", -6.3F, 2.1F);
    }

    public static AttributeSupplier.Builder createRugopsAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
    }

    // =========================================================================== identity & body

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Herrerasaurus-sized: prey for the giants rather than their rival, and it gives way to them. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    @Override
    public String speciesLabel() {
        return "Rugops";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isFrillFlared()) return name + " (face display)";
        if (this.steal != Steal.NONE) return name + " (stealing a kill)";
        if (this.sizingUp != null) return name + " (sizing up its quarry)";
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
        return RUGOPS_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Tiny abelisaurid arms: no claw swipe (it bites, head-butts, stomps and swings its tail). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** No chromatophores. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** The face display (the model reads it as the "frill": the crest swollen, the face flushed). */
    @Override
    public boolean isFrillFlared() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** Running off with a stolen mouthful (the shared jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    public boolean isStealing() {
        return this.steal != Steal.NONE;
    }

    public boolean isSizingUp() {
        return this.sizingUp != null;
    }

    // =========================================================================== temperament: the opportunist

    /** Below half its health: bleeding - it smells it, and goes for it more readily. */
    public static boolean isWounded(LivingEntity e) {
        return e.isAlive() && e.getHealth() < e.getMaxHealth() * 0.5F;
    }

    /**
     * A quarry it would rather size up than rush: a healthy player in good armour or with a real weapon in hand, or a
     * healthy creature with much more health than its own.
     */
    public boolean isStrong(LivingEntity e) {
        if (isWounded(e) || e.getHealth() < e.getMaxHealth() * 0.6F) return false;
        if (e instanceof Player p) {
            ItemStack hand = p.getMainHandItem();
            boolean armed = hand.getItem() instanceof SwordItem || hand.getItem() instanceof AxeItem || hand.getItem() instanceof TridentItem
                    || hand.is(Items.BOW) || hand.is(Items.CROSSBOW) || hand.is(Items.MACE);
            return p.getArmorValue() >= 12 || armed && p.getArmorValue() >= 6;
        }
        return e.getMaxHealth() > this.getMaxHealth() * 1.25F;
    }

    /**
     * Food: as for the others, plus any hurt animal small enough for it, hungry or not (an opportunist takes what is
     * easy).
     */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (super.isPrey(entity)) return true;
        if (!IndominusConfig.rugopsOpportunist() || !this.canHunt() || !(entity instanceof Animal) || !HearingRules.isFoodAnimal(entity)) return false;
        return isWounded(entity) && com.prehistoricreborn.entity.ecology.FoodChain.preyFits(this, entity);
    }

    /** A bleeding quarry is easier to pick out. */
    @Override
    public float visionGain(LivingEntity e) {
        float gain = super.visionGain(e);
        if (gain > 0.0F && IndominusConfig.rugopsOpportunist() && isWounded(e)) gain *= 1.5F;
        return gain;
    }

    /** The scavenger's nose: it follows a wounded quarry it can't see by the smell of its blood. */
    @Override
    public boolean smells(LivingEntity target) {
        return IndominusConfig.rugopsScavenging() && target == this.getTarget() && isWounded(target)
                && this.distanceToSqr(target) < WOUND_SCENT * WOUND_SCENT || super.smells(target);
    }

    /** Its own kind (strangers) are rivals; the bigger carnivores are not: it gives way to them. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Rugops && this.isAlly(other)) return false;
        if (!(other instanceof Rugops) && !other.isHerbivore() && !dwarfs(this, other)
                && other.getBbWidth() * other.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 1.2F) {
            return false;
        }
        return super.isRival(other);
    }

    // =========================================================================== senses: the scavenger's nose

    /** Something died nearby (RugopsEvents): the smell of fresh blood draws a hungry Rugops in to scavenge. */
    public void smellKill(LivingEntity victim) {
        if (!IndominusConfig.rugopsScavenging() || this.isBaby() || this.getTarget() != null || this.isRetreating()
                || this.steal != Steal.NONE || !this.wantsFood() && !this.needsHealing()) {
            return;
        }
        if (this.distanceTo(victim) > BLOOD_SCENT) return;
        ModLog.info("{} smells BLOOD ({} died) and comes to scavenge", ModLog.who(this), ModLog.who(victim));
        if (this.isSleeping()) this.wakeUp();
        this.sniff();
        if (HearingRules.isFoodAnimal(victim)) {
            this.scavengeAt(victim.position());
        } else {
            this.onGlimpse(victim.position());
        }
    }

    /** A quick snuffle at the air (the sound and the SNIFF action, when it can). */
    private void sniff() {
        if (this.sniffCooldown > 0) return;
        this.sniffCooldown = 60;
        this.playSound(ModSounds.RUGOPS_SNIFF.get(), 0.8F, this.getVoicePitch());
        if (!this.isActionLocked() && this.getTarget() == null) this.playAction(IndominusAction.SNIFF);
    }

    /** Every couple of seconds: meat lying about, a wounded creature nearby - and a predator's kill to steal. */
    private void tickScent() {
        if (this.sniffCooldown > 0) this.sniffCooldown--;
        if (this.stealCooldown > 0) this.stealCooldown--;
        if (--this.scentCooldown > 0) return;
        this.scentCooldown = 40;
        if (!IndominusConfig.rugopsScavenging() || this.isBaby() || this.isSleeping() || this.isRetreating() || this.getTarget() != null
                || this.steal != Steal.NONE || this.isFleeing()) {
            return;
        }
        boolean hungry = this.wantsFood() || this.needsHealing();
        // a bigger predator feeding on its kill: steal from it
        if (hungry && IndominusConfig.rugopsKillStealing() && this.stealCooldown <= 0 && this.tryStartSteal()) return;
        // meat (or rotten flesh) on the ground, far off: the eat goal takes it from closer up
        if (hungry && this.getKillSpot() == null) {
            ItemEntity meat = null;
            double best = MEAT_SCENT * MEAT_SCENT;
            for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(MEAT_SCENT, 12.0D, MEAT_SCENT),
                    i -> i.isAlive() && this.isFood(i.getItem()))) {
                double d = this.distanceToSqr(item);
                if (d < best) {
                    best = d;
                    meat = item;
                }
            }
            if (meat != null && best > 18.0D * 18.0D) {
                ModLog.info("{} smells MEAT on the ground and goes for it", ModLog.who(this));
                this.sniff();
                this.rushTo(meat.position(), 0.8F, "smells meat");
                return;
            }
        }
        // a wounded creature within its nose's reach: it goes to see (the eyes take it from there)
        if (IndominusConfig.rugopsOpportunist() && this.getBehaviourState() != IndominusState.ALERT) {
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(WOUND_SCENT, 10.0D, WOUND_SCENT),
                    e -> e != this && isWounded(e) && !(e instanceof Rugops r && this.isAlly(r)) && this.isHuntable(e))) {
                if (this.canSee(e, false)) return;                  // (seen: the spot goal handles it)
                ModLog.info("{} smells the BLOOD of {} and goes to look", ModLog.who(this), ModLog.who(e));
                this.sniff();
                this.onGlimpse(e.position());
                return;
            }
        }
    }

    // =========================================================================== the kill thief

    private boolean tryStartSteal() {
        IndominusRex owner = null;
        double best = STEAL_RANGE * STEAL_RANGE;
        for (IndominusRex other : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(STEAL_RANGE, 16.0D, STEAL_RANGE),
                o -> o != this && o.isAlive() && !(o instanceof Rugops) && !o.isHerbivore() && o.getKillSpot() != null)) {
            double d = this.distanceToSqr(Vec3.atCenterOf(BlockPos.containing(other.getKillSpot())));
            if (d < best) {
                best = d;
                owner = other;
            }
        }
        if (owner == null) return false;
        Vec3 kill = owner.getKillSpot();
        // a smaller (or equal) predator: it drives it off with the face display and takes the carcass
        if (!dwarfs(owner, this)) {
            ModLog.info("{} smells {}'s kill - comes to drive it off", ModLog.who(this), ModLog.who(owner));
            this.scavengeAt(kill);
            this.stealFrom = owner;
            this.stealSpot = kill;
            this.steal = Steal.APPROACH;
            this.stealTicks = 0;
            return true;
        }
        ModLog.info("{} smells the kill of {} and comes to STEAL from it", ModLog.who(this), ModLog.who(owner));
        this.sniff();
        this.stealFrom = owner;
        this.stealSpot = kill;
        this.steal = Steal.APPROACH;
        this.stealTicks = 0;
        return true;
    }

    private void tickSteal() {
        if (this.steal == Steal.NONE) return;
        this.stealTicks++;
        IndominusRex owner = this.stealFrom;
        Vec3 spot = this.stealSpot;
        if (spot == null || this.isRetreating() || this.getTarget() != null && this.steal != Steal.ESCAPE || this.isBaby()) {
            this.endSteal(200);
            return;
        }
        double d = Math.sqrt(this.distanceToSqr(spot));
        boolean ownerHere = owner != null && owner.isAlive() && owner.distanceToSqr(spot) < 12.0D * 12.0D;
        switch (this.steal) {
            case APPROACH -> {
                if (this.stealTicks > 900) {
                    this.endSteal(400);
                    return;
                }
                if (!ownerHere) {                                      // the owner has gone: a free meal
                    this.scavengeAt(spot);
                    this.endSteal(100);
                    return;
                }
                if (!dwarfs(owner, this)) {                             // a smaller predator: drive it off
                    if (d < 12.0D) {
                        this.faceDisplay(owner);
                        owner.fleeFrom(this, 200);
                        this.scavengeAt(spot);
                        ModLog.info("{} drives {} off its kill", ModLog.who(this), ModLog.who(owner));
                        this.endSteal(300);
                    } else if (this.stealTicks % 15 == 1) {
                        this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_TROT);
                    }
                    return;
                }
                // a bigger predator: creep up to the edge, show the face, then dash in
                if (d > 11.0D) {
                    if (this.stealTicks % 15 == 1) this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_WALK);
                    return;
                }
                this.getNavigation().stop();
                this.turnBodyToward(spot.x, spot.z, 12.0F);
                this.getLookControl().setLookAt(spot.x, spot.y + 0.5D, spot.z);
                if (this.displayCooldown <= 0 && this.random.nextInt(3) == 0) this.faceDisplay(null);
                // the moment: the owner looks away (or after a while), it goes
                boolean ownerLooking = owner.isFacing(this.getX(), this.getZ(), 40.0F);
                if (this.displayTicks <= 0 && (!ownerLooking || this.stealTicks > 160) && this.random.nextInt(4) == 0) {
                    ModLog.info("{} DASHES in to snatch {}'s kill", ModLog.who(this), ModLog.who(owner));
                    this.steal = Steal.DASH;
                    this.stealTicks = 0;
                    this.setCharging(true);
                }
            }
            case DASH -> {
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, 1.7D);
                this.getLookControl().setLookAt(spot.x, spot.y + 0.3D, spot.z);
                this.useStamina(1.0F);
                double reach = 2.2D + this.getBbWidth();
                if (d < reach) {
                    this.snatch(owner);
                } else if (this.stealTicks > 80) {
                    this.endSteal(300);
                }
            }
            case ESCAPE -> {
                if (this.stealTicks == 100 || this.stealTicks > 100 && !this.isFleeing()) {
                    // safe: the stolen mouthful is swallowed
                    this.setHoldingPrey(false);
                    this.playAction(IndominusAction.SWALLOW);
                    this.endSteal(600);
                }
            }
            default -> { }
        }
    }

    /** The snatch: a mouthful torn off the carcass (fed, healed) - and away, with the meat in its jaws. */
    private void snatch(@Nullable IndominusRex owner) {
        ModLog.info("{} SNATCHES a mouthful of {}'s kill and RUNS", ModLog.who(this), owner == null ? "a" : ModLog.who(owner));
        this.setCharging(false);
        this.playAction(IndominusAction.TEAR);
        this.onAte();
        this.heal(this.getMaxHealth() * 0.15F);
        this.setHoldingPrey(true);
        if (this.level() instanceof ServerLevel sl && this.stealSpot != null) {
            sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, this.stealSpot.x, this.stealSpot.y + 0.4D, this.stealSpot.z, 4, 0.3D, 0.2D, 0.3D, 0.1D);
        }
        this.steal = Steal.ESCAPE;
        this.stealTicks = 0;
        if (owner != null && owner.isAlive()) {
            this.fleeFrom(owner, 140);
            // the owner may chase the thief off
            if (owner.getTarget() == null && owner.canAttack(this) && this.random.nextInt(5) < 3) {
                owner.setTarget(this);
                if (!owner.isActionLocked()) owner.playAction(IndominusAction.ROAR);
            }
        }
    }

    private void endSteal(int cooldown) {
        if (this.steal == Steal.DASH) this.setCharging(false);
        if (this.steal == Steal.ESCAPE) this.setHoldingPrey(false);
        this.steal = Steal.NONE;
        this.stealFrom = null;
        this.stealSpot = null;
        this.stealTicks = 0;
        this.stealCooldown = cooldown;
    }

    // =========================================================================== the face display

    /** The crest swells, the face and the crest flush, the head turns to show them, a hiss. */
    public void faceDisplay(@Nullable LivingEntity at) {
        if (!IndominusConfig.rugopsFaceDisplay() || this.isBaby()) return;
        this.displayTicks = IndominusAction.FRILL_DISPLAY.duration + 10;
        this.entityData.set(DATA_DISPLAY, true);
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
        this.displayCooldown = 300 + this.random.nextInt(200);
        this.displayedAt = at;
        if (at != null) this.revealTo(at);
        ModLog.info("{} puts on its FACE DISPLAY{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        // small creatures and smaller predators nearby scatter
        double r = DISPLAY_RANGE * this.sizeScale() / (RUGOPS_MODEL_SCALE);
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0D, r),
                e -> e != this && e.isAlive() && e != at)) {
            if (e instanceof IndominusRex d) {
                if (!d.isAlly(this) && !(d instanceof Rugops) && (d.isBaby() || dwarfs(this, d))) d.fleeFrom(this, 120);
            } else if (e instanceof Animal a && a.getBbWidth() < 1.0F
                    && !(a instanceof net.minecraft.world.entity.TamableAnimal tame && tame.isTame())) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(a, 14, 7, this.position());
                if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.7D);
            }
        }
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.getBehaviourState() == IndominusState.THREAT) this.displayTicks = Math.max(this.displayTicks, 10);
        if (this.displayTicks > 0) this.displayTicks--;
        boolean on = this.displayTicks > 0 && this.isAlive() && !this.isBaby();
        if (on != this.isFrillFlared()) this.entityData.set(DATA_DISPLAY, on);
    }

    // =========================================================================== attacks

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || this.isAttacking() || this.isActionLocked()) return false;
        if (this.sizingUp == target) return true;                              // (busy sizing it up)
        // a strong quarry: hold off and size it up first (once per quarry)
        if (IndominusConfig.rugopsOpportunist() && target != this.committedTo && this.isStrong(target) && !(target instanceof Rugops)) {
            this.beginSizeUp(target);
            return true;
        }
        // the face display: as it squares up to a quarry a little way off (a rival of its own kind: always)
        if (this.displayCooldown <= 0 && target != this.displayedAt && dist > 5.0D && dist < 18.0D
                && (target instanceof Rugops || this.random.nextInt(3) == 0)) {
            this.getNavigation().stop();
            this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
            this.faceDisplay(target);
            return true;
        }
        // its own kind: the low, shoving head-butt with the rough snout
        if (target instanceof Rugops && this.inArc(target, 5.0D, 45.0F, false) && this.random.nextInt(2) == 0) {
            this.startAttack(IndominusAction.HEADBUTT, target);
            return true;
        }
        return false;
    }

    private void beginSizeUp(LivingEntity target) {
        ModLog.info("{} SIZES UP {} (a strong quarry) before it commits", ModLog.who(this), ModLog.who(target));
        this.sizingUp = target;
        this.sizeUpTicks = 0;
        this.circleSide = this.random.nextBoolean() ? 1 : -1;
        if (this.displayCooldown <= 0) this.faceDisplay(target);
    }

    /** Sizing up: it keeps its distance and circles, growling - and commits when the quarry shows a weakness. */
    private void tickSizeUp() {
        LivingEntity t = this.sizingUp;
        if (t == null) return;
        if (!t.isAlive() || this.getTarget() != t || this.isRetreating()) {
            this.sizingUp = null;
            return;
        }
        this.sizeUpTicks++;
        int allies = this.sizeUpTicks % 10 != 0 ? 0 : this.level().getEntitiesOfClass(Rugops.class, this.getBoundingBox().inflate(16.0D),
                r -> r != this && r.isAlive() && !r.isBaby() && r.getTarget() == t).size();     // (a packmate joining: checked twice a second)
        boolean turned = !(t instanceof Mob) && !isFacingMe(t);
        if (!this.isStrong(t) || turned && this.sizeUpTicks > 30 || allies > 0 || this.sizeUpTicks > SIZE_UP_MAX) {
            ModLog.info("{} COMMITS to {} ({})", ModLog.who(this), ModLog.who(t), !this.isStrong(t) ? "it is hurt" : turned ? "it turned its back"
                    : allies > 0 ? "a packmate joined" : "it waited long enough");
            this.committedTo = t;
            this.sizingUp = null;
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
            return;
        }
        // circle at a distance
        Vec3 from = t.position();
        Vec3 away = this.position().subtract(from);
        away = new Vec3(away.x, 0.0D, away.z);
        if (away.lengthSqr() < 1.0E-3D) away = new Vec3(1.0D, 0.0D, 0.0D);
        away = away.normalize();
        Vec3 side = new Vec3(-away.z * this.circleSide, 0.0D, away.x * this.circleSide);
        Vec3 goal = from.add(away.scale(SIZE_UP_DIST)).add(side.scale(3.0D));
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(goal.x, this.getY(), goal.z, SPEED_WALK);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (this.sizeUpTicks % 80 == 0) this.circleSide = -this.circleSide;
        if (--this.growlCooldown <= 0) {
            this.growlCooldown = 60 + this.random.nextInt(60);
            this.playSound(ModSounds.RUGOPS_GROWL.get(), 1.4F, this.getVoicePitch());
        }
    }

    private boolean isFacingMe(LivingEntity t) {
        Vec3 look = t.getViewVector(1.0F);
        Vec3 to = this.position().subtract(t.position()).normalize();
        return look.x * to.x + look.z * to.z > 0.3D;
    }

    /** A weak bite - but a wounded quarry is finished off harder. */
    @Override
    public boolean doHurtTarget(Entity entity) {
        if (entity instanceof LivingEntity victim && IndominusConfig.rugopsOpportunist() && isWounded(victim)) {
            var dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmg != null) {
                double base = dmg.getBaseValue();
                dmg.setBaseValue(base * 1.3D);
                try {
                    return super.doHurtTarget(entity);
                } finally {
                    dmg.setBaseValue(base);
                }
            }
        }
        return super.doHurtTarget(entity);
    }

    /** The head-butt: a low shove with the rough snout - light damage, a push. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.HEADBUTT) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 6.0D, 50.0F, false)
                    && this.distanceTo(target) < 3.0D * s + 2.0D + target.getBbWidth() * 0.5D) {
                this.hurtOne(target, 0.7F, 2.5F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        // hurt while stealing: it drops it and runs
        if (this.steal == Steal.APPROACH || this.steal == Steal.DASH) this.endSteal(400);
        // hurt while sizing up a strong quarry: badly hurt, it gives up and slinks away
        if (this.sizingUp != null && attacker == this.sizingUp && this.getHealth() < this.getMaxHealth() * 0.5F) {
            ModLog.info("{} gives up on {} - too strong", ModLog.who(this), ModLog.who(attacker));
            LivingEntity t = this.sizingUp;
            this.sizingUp = null;
            this.setTarget(null);
            this.ignoreTarget(t, 1200);
            this.fleeFrom(t, 160);
            return result;
        }
        // the head-butting contest: a rival of its own kind that has it beaten - it yields
        if (attacker instanceof Rugops rival && !this.isAlly(rival) && !this.isBaby() && this.getHealth() < this.getMaxHealth() * 0.45F) {
            ModLog.info("{} YIELDS the head-butting contest to {}", ModLog.who(this), ModLog.who(rival));
            this.setClan(rival.getClan());
            this.beginSubmit(rival, 240, true);
            this.ignoreTarget(rival, 2400);
            rival.ignoreTarget(this, 2400);
            if (rival.getTarget() == this) rival.setTarget(null);
            if (!rival.isActionLocked()) rival.faceDisplay(null);
        }
        return result;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != old) {
            this.sizingUp = null;
            if (target == null) this.committedTo = null;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.growlCooldown > 0 && this.sizingUp == null) this.growlCooldown--;
        this.tickDisplay();
        this.tickScent();
        this.tickSteal();
        this.tickSizeUp();
        this.tickCarcassRival();
    }

    /** Its own kind at the carcass with it: a growl now and then to keep its place (alone it eats quietly). */
    private void tickCarcassRival() {
        if (this.getBehaviourState() == IndominusState.FEED && this.tickCount % 100 == 0 && this.random.nextInt(3) == 0
                && !this.level().getEntitiesOfClass(Rugops.class, this.getBoundingBox().inflate(6.0D), r -> r != this && r.isAlive()).isEmpty()) {
            this.playSound(ModSounds.RUGOPS_GROWL.get(), 1.2F, this.getVoicePitch());
        }
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.rugopsAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.rugopsAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.rugopsNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.rugopsMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.rugopsAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.rugopsArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Rugops && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Rugops;              // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Rugops other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.RUGOPS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Rugops baby = ModEntities.RUGOPS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Rugops r && this.random.nextBoolean() ? r.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkRugopsSpawnRules(EntityType<Rugops> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RugopsStealCooldown", this.stealCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.stealCooldown = tag.getInt("RugopsStealCooldown");
    }

    // =========================================================================== sounds (the Rugops recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.RUGOPS_ROAR.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.RUGOPS_ATTACK.get();
            case FRILL_DISPLAY, HISS, SNARL, STARTLE -> ModSounds.RUGOPS_THREAT.get();
            case STOMP, STAGGER -> ModSounds.RUGOPS_STEP.get();
            case SNIFF -> ModSounds.RUGOPS_SNIFF.get();
            case CHIRP -> this.isBaby() ? ModSounds.RUGOPS_CHIRP.get() : ModSounds.RUGOPS_GROWL.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.RUGOPS_GROWL.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.8F;
            case FRILL_DISPLAY, HISS, SNARL -> 1.8F;
            case SNIFF -> 0.8F;
            default -> super.volumeFor(action);
        };
    }

    /** Its everyday idle sound is mostly a low growl (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.RUGOPS_GROWL.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.RUGOPS_CHIRP.get();
        if (this.random.nextInt(6) == 0) return ModSounds.RUGOPS_SNIFF.get();
        if (this.random.nextInt(8) == 0) return ModSounds.RUGOPS_CALL.get();
        return ModSounds.RUGOPS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.RUGOPS_CHIRP.get() : ModSounds.RUGOPS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.RUGOPS_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.RUGOPS_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.6F;
    }
}
