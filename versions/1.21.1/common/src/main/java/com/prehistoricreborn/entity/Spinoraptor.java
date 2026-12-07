package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/**
 * The Spinoraptor (Jurassic World Evolution: Secrets of Dr. Wu, 2018; back in Evolution 2's Secret Species Pack, 2024):
 * Dr. Henry Wu's hybrid of the Spinosaurus and the Velociraptor - "the cunning and ferociousness of its parent species",
 * Spinosaurus size and power with the Velociraptor's speed and intelligence (~6.5 m long, 2.8 m tall, 800 kg, 20 cm
 * claws; its name means "spined thief"). Built on the shared senses and AI, with:
 * <ul>
 *   <li><b>The look</b> (Evolution: "a Velociraptor with a Spinosaurus head, neck and a greatly reduced sail"): the
 *       raptor frame built heavier, the long crocodile snout with its rosette of conical teeth, a thick neck, a low
 *       sail of spines down the back, the sickle claws, long arms with a big hooked thumb claw, a deep finned tail.</li>
 *   <li><b>Four colour schemes</b>: Evolution (the Secrets of Dr. Wu look), Arid (Evolution's Arid Pattern), Lux
 *       (Evolution 2's bioluminescent skin: its band, sail spots and brow dots glow in the dark) and Marsh. A hatchling
 *       takes a parent's.</li>
 *   <li><b>A lab-made killer</b> (Evolution: "a large, aggressive hybrid carnivore", "particularly notable for its
 *       aggression and tenacity"): it attacks every creature it sees - players and villagers too - except its own kind
 *       and, as in Evolution 2 where it "likes" them, the Velociraptor (unless one goes for it).</li>
 *   <li><b>A social animal</b> (Evolution: it needs a group of two to four; Evolution 2: "as a social creature the
 *       Spinoraptor requires a small group to remain content"): Spinoraptors are one pack - they never fight, the one
 *       that finds prey barks and the others within 48 blocks bark back and join in; they share what they see and hunt
 *       with the pack's flank (PackTactics: driver, flankers, the cut-off). With its kind close by it is content (it
 *       heals a little faster); kept alone it grows <b>agitated</b>: it calls for its kind, paces and roams to look
 *       for them - and, with mobGriefing on, it breaks out of a pen of fences and glass.</li>
 *   <li><b>Raptor attacks</b>: from 3.5 to 9 blocks it pounces, sickle claws first, and <b>pins</b> what it lands on
 *       (the sickle claws leave a bleeding wound); the hooked thumb claw drags its victim in; the agile raptor's leaps
 *       across gaps.</li>
 *   <li><b>The Spinosaurus in it</b>: a piscivore (Evolution) - it swims well, wades into rivers and lakes and snaps
 *       fish out of the water (RiverFishing), eats raw fish from your hand, and bursts out of the water at prey on
 *       the bank.</li>
 *   <li><b>The sail display</b>: before it goes for something big - a player, a big dinosaur - it turns side-on, raises
 *       its sail and flushes it red (the Lux skin: cyan), hissing; the sail flushes in its threat display too.</li>
 *   <li><b>A toughened hide</b> (the first Spinoraptor of the Tacaño Research Facility, its embryo tampered with,
 *       could not be subdued; Evolution: dart and sedative resistance far above other species): nothing slows,
 *       weakens, poisons, blinds or drugs it - no slowness, weakness, poison, nausea, blindness, darkness, mining
 *       fatigue, nor the Dilophosaurus' or Scorpios' venom - and arrows and other missiles do 40 % less.</li>
 *   <li>Hunts by day, sleeps at night (the Lux skin glows on as it sleeps). Male and female. Lab-made only.</li>
 * </ul>
 */
public class Spinoraptor extends IndominusRex {

    /** Renderer scale: hips ~1.5 blocks up, ~6.8 blocks from snout to tail tip, the sail ~2.4 blocks up. */
    public static final float SPINOR_MODEL_SCALE = 0.52F;
    /** The colour schemes, by variant id (textures/entity/spinoraptor/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"evolution", "arid", "lux", "marsh"};
    /** The bioluminescent skin (Evolution 2's Lux). */
    public static final int LUX = 2;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/spinoraptor/" + VARIANT_NAMES[i];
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

    /** The sail display's flush overlay (transparent but for the sail and the tail fin). */
    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /** What an agitated one breaks out through (fences, fence gates, glass): data/prehistoricreborn/tags/block. */
    public static final TagKey<Block> BREAKOUT_TAG = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "spinoraptor_breakout"));

    /** Showing its sail (synced: the model raises it, the renderer flushes it). */
    private static final EntityDataAccessor<Boolean> DATA_DISPLAY = SynchedEntityData.defineId(Spinoraptor.class, EntityDataSerializers.BOOLEAN);
    /** Kept away from its kind too long (synced: Jade, the restless pacing). */
    private static final EntityDataAccessor<Boolean> DATA_AGITATED = SynchedEntityData.defineId(Spinoraptor.class, EntityDataSerializers.BOOLEAN);

    /** How far the bark carries: every other Spinoraptor in this range comes to join the hunt. */
    public static final double PACK_RANGE = 48.0D;
    /** Others of its kind this close keep it content. */
    public static final double SOCIAL_RANGE = 32.0D;
    /** Fish it looks for this far away (blocks, horizontally). */
    public static final double FISH_RANGE = 16.0D;
    /** Projectiles (arrows, tridents, darts...) do this share of their damage on its toughened hide. */
    public static final float MISSILE_SHARE = 0.6F;

    private int callCooldown;
    private int answerIn;
    /** Answering a packmate's bark (so it doesn't call everyone again). */
    private boolean answering;
    /** Playing the ROAR action as the pack's bark (soundFor picks the bark). */
    private boolean calling;
    @Nullable
    private LivingEntity lastCalledFor;
    private int pounceCooldown = 40;
    private int lungeCooldown = 40;
    // ---- the sail display
    private int displayTicks;
    private int displayCooldown = 100;
    private float displayYaw;
    // ---- social needs
    private int lonelyTicks;
    private int contactCallCooldown = 200;
    private int roamCooldown;
    private int breakoutCooldown;
    /** Seconds' worth of company it has had lately (for Jade: how many of its kind are close). */
    private int companions;
    // ---- fishing (RiverFishing: the jaw snap of the spinosaurid snout)
    /** (Made on first use: registerGoals runs inside the superclass constructor, before field initialisers.) */
    @Nullable
    private RiverFishing fishing;

    private RiverFishing fishing() {
        if (this.fishing == null) this.fishing = new RiverFishing(this, new FishingStyle());
        return this.fishing;
    }

    private static final class FishingStyle extends RiverFishing.Style {
        @Override
        public boolean enabled() {
            return IndominusConfig.spinorFishing();
        }

        @Override
        public float adultModelScale() {
            return SPINOR_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.SPINOR_ATTACK.get();
        }

        @Override
        public double range() {
            return FISH_RANGE;
        }

        @Override
        public double strikeAhead() {
            return 2.6D;                                                 // the crocodile snout
        }

        @Override
        public double reach() {
            return 1.8D;
        }

        @Override
        public IndominusAction strike() {
            return IndominusAction.BITE;
        }

        @Override
        public int stillTicks() {
            return 14;
        }

        @Override
        public double mouthAhead() {
            return 5.2D;
        }

        @Override
        public double mouthUp() {
            return 4.3D;
        }

        @Override
        public String catchVerb() {
            return "SNAPS {} out of the water";
        }
    }

    public Spinoraptor(EntityType<? extends Spinoraptor> type, Level level) {
        super(type, level);
        this.xpReward = 70;
        // the long crocodile head out on the neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.8F, 4.0F);
        this.placePart("neck", 3.3F, 3.6F);
        this.placePart("tail_base", -2.4F, 2.9F);
        this.placePart("tail_mid", -4.6F, 2.7F);
        this.placePart("tail_tip", -7.0F, 2.4F);
        // semi-aquatic (the Spinosaurus in it): no detour round a river
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createSpinoraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)           // the toughened hide: hard to knock about
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.75D)       // swims well: three quarters of its land speed
                .add(Attributes.OXYGEN_BONUS, 3.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, false);
        builder.define(DATA_AGITATED, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Spinoraptor";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDisplaying()) name += " (sail display)";
        if (this.fishing().isHolding()) name += " (eating a fish)";
        else if (this.fishing().isFishing()) name += " (fishing)";
        if (this.isAgitated()) name += " (agitated: alone)";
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
        return SPINOR_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    public boolean isLux() {
        return this.getVariantId() == LUX;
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

    /** A fish (or anything it holds) is held crosswise in its crocodile jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** Raw fish by hand, as well as meat (Evolution: a piscivore). */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || super.isFood(stack);
    }

    // =========================================================================== temperament: the pack, its kin

    /** Every Spinoraptor is pack: they never fight each other. */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Spinoraptor && other != this;
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Spinoraptor) return false;
        return super.isRival(other);
    }

    /** Any adult of its kind is a possible mate (one pack, no clans). */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /**
     * Everything it sees (a lab-made killer), but its kin the Velociraptor (Evolution 2: it "likes" them) only if one
     * went for it first.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof Velociraptor raptor && !this.provokedBy(raptor)) return false;
        return super.isHuntable(e);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.isBaby()) return;
        this.fishing().abandon();
        if (target instanceof Spinoraptor) return;
        // something big to face: the sail display first (unless a packmate already called it in)
        if (!this.answering && this.wantsDisplayAt(target)) this.displayAt(target, 36);
        // found something to hunt: the bark - the pack comes
        if (this.answering) return;
        if (IndominusConfig.spinorPackCalls() && target != this.lastCalledFor && this.callCooldown <= 0) {
            this.callPack(target, false);
        }
    }

    /** Barks for the pack: every other Spinoraptor within {@link #PACK_RANGE} that isn't busy answers and joins in. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Spinoraptor) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Spinoraptor mate : this.level().getEntitiesOfClass(Spinoraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && !r.isBaby())) {
            if (mate.getTarget() != null || mate.isRetreating() || !mate.canAttack(enemy) || !mate.canReach(enemy)) continue;
            if (meal && !mate.isHuntable(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !mate.canHuntPlayer(p))) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.answering = true;
            try {
                mate.setTarget(enemy);
            } finally {
                mate.answering = false;
            }
            mate.lastCalledFor = enemy;
            mate.callCooldown = 200;
            mate.answerIn = 6 + mate.random.nextInt(14);
            joined++;
            ModLog.info("{} answers the bark of {} - joins the hunt on {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked || this.random.nextInt(3) == 0) {
            this.callCooldown = 200 + this.random.nextInt(100);
            this.lastCalledFor = enemy;
            this.bark();
            ModLog.info("{} BARKS for the pack against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private void bark() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.SPINOR_CALL.get(), 2.6F, this.getVoicePitch());
        }
    }

    /** The pack shares what it sees: another one hunting the same quarry has it in sight - this one knows where it is. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Spinoraptor mate : this.level().getEntitiesOfClass(Spinoraptor.class, this.getBoundingBox().inflate(PACK_RANGE),
                r -> r != this && r.isAlive() && r.getTarget() == target)) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== attacks: the pounce, the pin, the lunge from the water

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        // the lunge from the water (the Spinosaurus in it): it bursts out at prey on the bank or in the shallows
        if (this.lungeCooldown <= 0 && this.isInWater() && !target.isUnderWater() && h > 2.5D && h < 8.0D && dy > -2.0D && dy < 3.5D
                && this.isFacing(target.getX(), target.getZ(), 50.0F)) {
            this.lungeFromWater(target);
            return true;
        }
        if (this.isInWater()) return false;
        // the pounce: a leap across open ground, sickle claws first
        if (this.pounceCooldown <= 0 && this.onGround() && h > 3.5D && h < 9.0D && dy < 1.5D && dy > -3.5D
                && this.clearSight(target) && this.random.nextInt(3) == 0) {
            this.pounceAt(target);
            return true;
        }
        return false;
    }

    /** A leap at the quarry, legs and sickle claws thrown forward (lands on it on tick 10). */
    public void pounceAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} POUNCES on {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 5.0D, 12.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.1D, 0.8D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 70 + this.random.nextInt(60);
    }

    /** Bursts out of the water at its quarry: a surge forward and up, jaws first (lands on tick 10). */
    public void lungeFromWater(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} BURSTS OUT OF THE WATER at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.85D, 5.0D, 11.0D);
        double horizontal = 0.1D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 1.0D + 0.04D * t * t) / t * 1.1D, 0.3D, 0.85D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.lungeCooldown = 100 + this.random.nextInt(60);
        if (this.level() instanceof ServerLevel sl) {
            float s = this.sizeScale() / MODEL_SCALE;
            sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0D * s, this.getZ(), 50, 1.0D * s, 0.5D, 1.0D * s, 0.3D);
            sl.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.4D, this.getZ(), 20, 0.8D * s, 0.4D, 0.8D * s, 0.1D);
        }
        SoundEvent splash = VanillaSounds.get("entity.player.splash.high_speed");
        if (splash != null) this.playSound(splash, 2.0F, 0.8F);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeScale() / MODEL_SCALE;
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.6D * s + target.getBbWidth() + 1.0D) {
                this.hurtOne(target, 1.4F, 0.6F);
                if (target.isAlive()) {
                    // pinned under its weight, the sickle claws in
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3), this);
                    this.sickleWound(target);
                    ModLog.debug("{} PINS {} under its sickle claws", ModLog.who(this), ModLog.who(target));
                }
            } else {
                ModLog.debug("{} pounce missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
        if (target == null || !target.isAlive()) return;
        // the hooked thumb claw: the victim is dragged toward its jaws and slowed
        if (action == IndominusAction.CLAW_SWIPE && this.inArc(target, 6.5D * s, 55.0F, false) && this.getLastHurtMob() == target) {
            Vec3 pull = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
            if (pull.lengthSqr() > 1.0E-4D && !(target instanceof IndominusRex big && big.getBbWidth() > this.getBbWidth() * 1.4F)) {
                pull = pull.normalize().scale(0.45D);
                target.setDeltaMovement(target.getDeltaMovement().add(pull.x, 0.1D, pull.z));
                target.hurtMarked = true;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
            ModLog.debug("{} HOOKS {} with its thumb claw", ModLog.who(this), ModLog.who(target));
        }
    }

    /** The sickle claws' wound: a bleeding cut (Laceration) that deepens with each pounce; milk cures it. */
    private void sickleWound(LivingEntity target) {
        if (!IndominusConfig.spinorSickleClaws() || target instanceof IndominusRex big && big.getBbWidth() > this.getBbWidth() * 1.6F) return;
        MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
        int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 140 + 40 * lvl, lvl), this);
    }

    // =========================================================================== the sail display

    public boolean isDisplaying() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The sail is raised and flushed: in the display, and in the shared threat display (the THREAT state). */
    @Override
    public boolean isFrillFlared() {
        return this.isDisplaying() || this.getBehaviourState() == IndominusState.THREAT;
    }

    /** Worth a display: something big it is about to take on (a player, a big animal), not too close yet. */
    private boolean wantsDisplayAt(LivingEntity target) {
        if (!IndominusConfig.spinorSailDisplay() || this.displayCooldown > 0 || this.isInWater() || this.isActionLocked()
                || this.opensWithPounce()) {
            return false;
        }
        double d = this.distanceTo(target);
        if (d < 5.0D || d > 28.0D) return false;
        return target instanceof Player || target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.6F;
    }

    /** Turns side-on to {@code toward}, raises its sail and flushes it, hissing - then the attack. */
    public void displayAt(@Nullable Entity toward, int ticks) {
        if (this.isBaby()) return;
        this.displayTicks = Math.max(this.displayTicks, ticks);
        this.displayCooldown = 600 + this.random.nextInt(300);
        this.entityData.set(DATA_DISPLAY, true);
        if (toward != null) {
            float to = (float) (Mth.atan2(toward.getZ() - this.getZ(), toward.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            // broadside, half turned: the sail shown along the line to it, the head still on it
            float a = to + 60.0F, b = to - 60.0F;
            this.displayYaw = Math.abs(Mth.wrapDegrees(a - this.yBodyRot)) < Math.abs(Mth.wrapDegrees(b - this.yBodyRot)) ? a : b;
            this.getLookControl().setLookAt(toward, 30.0F, 30.0F);
            ModLog.info("{} raises its SAIL at {}", ModLog.who(this), ModLog.who(toward));
        } else {
            this.displayYaw = this.yBodyRot;
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks <= 0) return;
        if (--this.displayTicks <= 0 || this.isDeadOrDying() || this.isInWater()) {
            this.displayTicks = 0;
            this.entityData.set(DATA_DISPLAY, false);
            return;
        }
        if (this.isActionLocked()) {
            this.getNavigation().stop();
            this.turnBodyToward(this.getX() - Mth.sin(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D,
                    this.getZ() + Mth.cos(this.displayYaw * Mth.DEG_TO_RAD) * 4.0D, 12.0F);
            LivingEntity t = this.getTarget();
            if (t != null) this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        }
    }

    // =========================================================================== social needs: content with its kind, agitated alone

    public boolean isAgitated() {
        return this.entityData.get(DATA_AGITATED);
    }

    /** How many of its kind are close (server; Jade). */
    public int companions() {
        return this.companions;
    }

    /** Seconds it has been without its kind (server). */
    public int lonelySeconds() {
        return this.lonelyTicks / 20;
    }

    private void tickSocial() {
        if (!IndominusConfig.spinorSocialNeeds() || this.isBaby()) {
            this.lonelyTicks = 0;
            if (this.isAgitated()) this.entityData.set(DATA_AGITATED, false);
            return;
        }
        if (this.contactCallCooldown > 0) this.contactCallCooldown--;
        if (this.roamCooldown > 0) this.roamCooldown--;
        if (this.breakoutCooldown > 0) this.breakoutCooldown--;
        if ((this.tickCount + this.getId()) % 40 == 0) {
            int n = this.level().getEntitiesOfClass(Spinoraptor.class, this.getBoundingBox().inflate(SOCIAL_RANGE),
                    r -> r != this && r.isAlive()).size();
            this.companions = n;
            if (n > 0) {
                if (this.lonelyTicks > 0 && this.isAgitated()) ModLog.info("{} found its kind again - calms down", ModLog.who(this));
                this.lonelyTicks = Math.max(0, this.lonelyTicks - 400);
                // content with its kind about: it heals a little faster, resting or not
                if (this.getHealth() < this.getMaxHealth() && this.getTarget() == null && this.tickCount % 200 < 40) this.heal(1.0F);
            } else {
                this.lonelyTicks += 40;
            }
            boolean agitated = this.lonelyTicks >= IndominusConfig.spinorLonelyTicks();
            if (agitated != this.isAgitated()) {
                this.entityData.set(DATA_AGITATED, agitated);
                if (agitated) ModLog.info("{} has been alone for {} s - AGITATED, it calls and roams to find its kind",
                        ModLog.who(this), this.lonelySeconds());
            }
        }
        if (!this.isAgitated() || this.getTarget() != null || this.isSleeping() || this.isRetreating() || this.fishing().isFishing()) return;
        // the contact call: barks for its kind (now and then, with its sail up)
        if (this.contactCallCooldown <= 0 && !this.isActionLocked()) {
            this.contactCallCooldown = 400 + this.random.nextInt(400);
            ModLog.info("{} CALLS for its kind (alone {} s)", ModLog.who(this), this.lonelySeconds());
            if (this.random.nextInt(3) == 0) this.displayAt(null, 30);
            else this.bark();
            return;
        }
        // pacing and roaming: goes looking for its kind - straight to one it can scent, or off somewhere new
        if (this.roamCooldown <= 0 && !this.isActionLocked()) {
            this.roamCooldown = 300 + this.random.nextInt(300);
            Spinoraptor far = this.level().getEntitiesOfClass(Spinoraptor.class, this.getBoundingBox().inflate(96.0D),
                            r -> r != this && r.isAlive()).stream()
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (far != null) {
                this.rushTo(far.position(), 0.6F, "scents its kind (" + ModLog.who(far) + ")", true);
            } else {
                float a = this.random.nextFloat() * Mth.TWO_PI;
                double r = 18.0D + this.random.nextDouble() * 18.0D;
                Vec3 to = this.position().add(Mth.cos(a) * r, 0.0D, Mth.sin(a) * r);
                this.rushTo(to, 0.5F, "roams, looking for its kind,", true);
            }
        }
        this.tryBreakOut();
    }

    /** Pushing against its pen (agitated, alone): a fence, gate or glass in its way is smashed (mobGriefing). */
    private void tryBreakOut() {
        if (!this.horizontalCollision || this.breakoutCooldown > 0 || !IndominusConfig.spinorBreakOut()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double ahead = this.getBbWidth() * 0.5D + 0.6D;
        BlockPos front = BlockPos.containing(this.getX() - Mth.sin(yaw) * ahead, this.getY() + 0.5D, this.getZ() + Mth.cos(yaw) * ahead);
        int broken = 0;
        for (BlockPos p : new BlockPos[]{front, front.above()}) {
            BlockState state = this.level().getBlockState(p);
            if (state.is(BREAKOUT_TAG) && this.level().destroyBlock(p, true, this)) broken++;
        }
        if (broken > 0) {
            this.breakoutCooldown = 30;
            ModLog.info("{} BREAKS OUT of its pen at {} (alone, agitated)", ModLog.who(this), front.toShortString());
            if (!this.isActionLocked()) this.playAction(IndominusAction.HEADBUTT);
        } else {
            this.breakoutCooldown = 10;
        }
    }

    // =========================================================================== the toughened hide

    /** Nothing subdues it (Tacaño: the tampered embryo; Evolution: dart and sedative resistance 158). */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (IndominusConfig.spinorToughHide() && subdues(effect.getEffect())) return false;
        return super.canBeAffected(effect);
    }

    private static boolean subdues(Holder<MobEffect> e) {
        MobEffect v = e.value();
        return v == MobEffects.MOVEMENT_SLOWDOWN.value() || v == MobEffects.WEAKNESS.value() || v == MobEffects.POISON.value()
                || v == MobEffects.CONFUSION.value() || v == MobEffects.BLINDNESS.value() || v == MobEffects.DARKNESS.value()
                || v == MobEffects.DIG_SLOWDOWN.value()
                || e.is(ModEffects.DILOPHOSAURUS_VENOM.getKey()) || e.is(ModEffects.SCORPIOS_VENOM.getKey());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // arrows, darts and thrown things: the toughened hide takes much of it
        if (IndominusConfig.spinorToughHide() && source.is(DamageTypeTags.IS_PROJECTILE) && !this.level().isClientSide()) {
            amount *= MISSILE_SHARE;
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (amount >= 4.0F) this.fishing().drop();                 // startled: the fish slips out
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Spinoraptor)
                    && this.callCooldown <= 0 && IndominusConfig.spinorPackCalls()) {
                this.callPack(attacker, true);
            }
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        if (this.answerIn > 0 && --this.answerIn == 0 && this.isAlive()) this.bark();   // the bark back
        if (this.isInWater() && this.isThirsty()) this.onDrank();                       // it drinks as it swims
        this.fishing().tick();
        this.tickDisplay();
        this.tickSocial();
    }

    /** Going after a fish or eating one (RiverFishing). */
    public boolean isFishing() {
        return this.fishing().isFishing();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.spinorAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.spinorAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.spinorNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.spinorMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.spinorAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.spinorArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Spinoraptor && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Spinoraptor;          // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Spinoraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.SPINORAPTOR_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Spinoraptor baby = ModEntities.SPINORAPTOR.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Spinoraptor other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched in the lab (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkSpinoraptorSpawnRules(EntityType<Spinoraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                     BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("LonelyTicks", this.lonelyTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lonelyTicks = tag.getInt("LonelyTicks");
    }

    // =========================================================================== sounds (the Spinoraptor recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, BITE, HISS, SNARL, CHIRP, STARTLE, FRILL_DISPLAY -> ModSounds.SPINOR_CHIRP.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.SPINOR_CALL.get() : ModSounds.SPINOR_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.SPINOR_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.SPINOR_THREAT.get();
            case STOMP, STAGGER -> ModSounds.SPINOR_STEP.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.SPINOR_AMBIENT.get();
            case RUMBLE, YAWN -> ModSounds.SPINOR_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.8F : 3.2F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.8F;
            default -> super.volumeFor(action) * 0.8F;
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.SPINOR_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) return this.random.nextInt(3) == 0 ? ModSounds.SPINOR_BREATH.get() : null;
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.SPINOR_THREAT.get() : null;
        if (this.isBaby()) return ModSounds.SPINOR_CHIRP.get();
        return this.random.nextInt(4) == 0 ? ModSounds.SPINOR_BREATH.get() : ModSounds.SPINOR_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.SPINOR_CHIRP.get() : ModSounds.SPINOR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SPINOR_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.SPINOR_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.SPINOR_STEP_RUN.get() : ModSounds.SPINOR_STEP.get();
    }

    /** Heavier than a Velociraptor's footfalls, quicker the faster it runs. */
    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.3F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected float footstepVolume() {
        return 0.4F;
    }
}
