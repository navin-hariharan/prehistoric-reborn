package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.RiverFishingGoal;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Baryonyx: the fish-eating spinosaurid ("heavy claw"), a natural predator a little over two thirds the length of the
 * T. rex. A long, low crocodile snout full of small conical teeth, strong arms with a huge hooked thumb claw, the
 * films' armoured back. Built on the shared senses and AI, with:
 * <ul>
 *   <li><b>Fishing</b> (real life: fish scales in its stomach): hungry, it wades into a river or a lake, gaffs a fish
 *       out of the water with its thumb claw, holds it in its jaws and swallows it (a pufferfish makes it sick).
 *       Feed one raw fish by hand, too.</li>
 *   <li><b>At home in the water</b>: it swims and wades nearly as fast as it walks, holds its breath for a long time,
 *       and hunts what swims - it can reach a player or a mob in the water.</li>
 *   <li><b>The hook claw</b>: its claw swipe reaches further than other theropods' and hooks its victim, dragging it in
 *       and slowing it.</li>
 *   <li><b>Fire doesn't stop it</b> (Fallen Kingdom: it stalked Claire and Franklin through the bunker with lava
 *       pouring in): fire, lava, sparks and burning take a quarter of the damage and never startle it, it walks through
 *       fire after its quarry, and it sees well in the dark.</li>
 *   <li><b>The sibling pack</b> (Camp Cretaceous: Limbo, Chaos and Grim): Baryonyx that grow up together - hatchlings
 *       raised side by side, a pair and their young - are a pack for life. When one finds prey or is attacked it calls,
 *       and the others come; and when one is killed, the others <b>track its killer down</b> to avenge it.</li>
 *   <li>Never fights its own kind; a natural predator: it hunts animals and fish when hungry, fights back, and goes for
 *       people (config).</li>
 *   <li><b>Four colour schemes</b>: Fallen Kingdom (the film's drab grey, a greyish-black back flecked with turquoise,
 *       turquoise round the eyes), Riverine, Sandbar and Umber; a hatchling takes a parent's.</li>
 *   <li>Males and females.</li>
 * </ul>
 */
public class Baryonyx extends IndominusRex {

    /** Renderer scale: hips ~2.4 blocks up, ~11 blocks from snout to tail tip. */
    public static final float BARYONYX_MODEL_SCALE = 0.82F;
    /** The colour schemes, by variant id (textures/entity/baryonyx/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"fallen_kingdom", "riverine", "sandbar", "umber"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/baryonyx/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/baryonyx/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** How far its call carries: the rest of its pack within this range comes. */
    public static final double PACK_RANGE = 48.0D;
    /** How far the pack hears that one of them was killed. */
    private static final double AVENGE_RANGE = 96.0D;
    /** How long (ticks) the pack tracks the killer of one of its own. */
    private static final int AVENGE_TICKS = 6000;
    /** Fish it looks for this far away (blocks, horizontally). */
    public static final double FISH_RANGE = 20.0D;

    // ---- the sibling pack
    private int callCooldown;
    /** Answering a packmate's call (so it doesn't call everyone again). */
    private boolean answering;
    /** Playing the ROAR action as the pack call (soundFor picks the call). */
    private boolean calling;
    @Nullable
    private UUID avengeId;
    private String avengeName = "";
    private int avengeUntil;
    // ---- fishing (shared with the Suchomimus: RiverFishing - the thumb-claw gaff is the default style)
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
            return IndominusConfig.baryFishing();
        }

        @Override
        public float adultModelScale() {
            return BARYONYX_MODEL_SCALE;
        }

        @Override
        public SoundEvent catchSound() {
            return ModSounds.BARY_ATTACK.get();
        }

        @Override
        public double range() {
            return FISH_RANGE;
        }
    }

    public Baryonyx(EntityType<? extends Baryonyx> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the long low head on the long neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 6.7F, 5.0F);
        this.placePart("neck", 3.9F, 4.5F);
        this.placePart("tail_base", -2.6F, 3.5F);
        this.placePart("tail_mid", -5.1F, 3.2F);
        this.placePart("tail_tip", -7.4F, 2.9F);
        // fire doesn't stop it: it walks through a burning room after its quarry (never into lava)
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 2.0F);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createBaryonyxAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.85D)       // swims and wades nearly as fast as it walks
                .add(Attributes.OXYGEN_BONUS, 4.0D)                     // holds its breath a long time
                .add(Attributes.BURNING_TIME, 0.3D);                    // a fire on its hide soon goes out
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RiverFishingGoal(this, this.fishing()));
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Baryonyx";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.fishing().isHolding()) name += " (eating a fish)";
        else if (this.fishing().isFishing()) name += " (fishing)";
        if (this.avengeId != null) name += " (avenging its packmate on " + this.avengeName + ")";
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
        return BARYONYX_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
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

    /** No chameleon skin to lie hidden with: having lost its quarry it searches for it instead. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    /** A fish (or anything it holds) is held in its jaws (the model's jaw-hold pose: head up, a shake, then a swallow). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    // =========================================================================== temperament

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Baryonyx never fight each other (a stranger is not a rival; only its own pack hunts with it). */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Baryonyx) return false;
        return super.isRival(other);
    }

    /** A pair can be any male and female Baryonyx (they don't fight strangers, so they don't need to bond first). */
    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    /** Its pack: the Baryonyx it grew up with (its clan). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return other instanceof Baryonyx && other != this && this.isClanmate(other);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        if (this.isAvengeTarget(e) && e.isAlive() && this.canAttack(e) && !this.isBaby()
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            return true;
        }
        return super.isHuntable(e);
    }

    /** It hunts what swims: a player or a mob in the water is in reach (fish are caught by the fishing goal instead). */
    @Override
    public boolean canReach(LivingEntity e) {
        if (e.isInWater() && !(e instanceof AbstractFish) && (this.isInWater() || e.getY() > this.getY() - 4.0D)
                && e.getY() <= this.getY() + 4.0D * this.sizeScale() / MODEL_SCALE) {
            return true;
        }
        return super.canReach(e);
    }

    /** Tracks the killer of its packmate by scent: it knows where it is, seen or not. */
    @Override
    public boolean smells(LivingEntity target) {
        return this.isAvengeTarget(target) && target.isAlive() || super.smells(target);
    }

    /** Eyes made for murky water (and the dark tunnels of the Fallen Kingdom bunker): the dark hides little from it. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double darkness = 0.55D + 0.45D * light / 15.0D;                 // what the shared eyes lose in the dark
        double own = 0.85D + 0.15D * light / 15.0D;                      // what the Baryonyx loses
        return range / darkness * own;
    }

    /** Raw fish by hand, as well as meat. */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || super.isFood(stack);
    }

    // =========================================================================== the hook claw

    /** The long arms and hooked thumb claws reach further and lower than other theropods' claws. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return super.canClaw(target) || this.inArc(target, 7.0D, 50.0F, false) && this.clearSight(target)
                && target.getBoundingBox().maxY > this.getY() + 0.4D;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        super.resolveAttack(action, target);
        // the thumb claw hooks in: the victim is dragged toward its jaws and slowed
        if (action == IndominusAction.CLAW_SWIPE && target != null && target.isAlive() && this.inArc(target, 7.5D, 55.0F, false)
                && this.getLastHurtMob() == target) {
            Vec3 pull = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
            if (pull.lengthSqr() > 1.0E-4D) {
                pull = pull.normalize().scale(0.55D);
                target.setDeltaMovement(target.getDeltaMovement().add(pull.x, 0.15D, pull.z));
                target.hurtMarked = true;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), this);
            ModLog.debug("{} HOOKS {} with its thumb claw", ModLog.who(this), ModLog.who(target));
        }
    }

    // =========================================================================== fire doesn't stop it

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // fire, lava, sparks and burning: a quarter of the damage, and it doesn't even flinch (no alarm, no retreat)
        if (source.is(DamageTypeTags.IS_FIRE) && source.getEntity() == null && !this.level().isClientSide()) {
            return this.rawHurt(source, amount * 0.25F);
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive()) {
            if (amount >= 4.0F) this.fishing().drop();                 // startled: the fish slips out
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof Baryonyx)
                    && this.callCooldown <= 0) {
                this.callPack(attacker, true);
            }
        }
        return result;
    }

    // =========================================================================== the sibling pack

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (this.level().isClientSide() || target == null || target == old || this.answering || this.isBaby()) return;
        if (target instanceof Baryonyx) return;
        this.fishing().abandon();
        if (this.callCooldown <= 0) this.callPack(target, false);
    }

    /** Calls its pack: every packmate within {@link #PACK_RANGE} that isn't busy answers and joins the fight. */
    public void callPack(LivingEntity enemy, boolean attacked) {
        if (!IndominusConfig.barySiblingPack() || !enemy.isAlive() || enemy instanceof Baryonyx) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (Baryonyx mate : this.level().getEntitiesOfClass(Baryonyx.class, this.getBoundingBox().inflate(PACK_RANGE),
                b -> b != this && b.isAlive() && !b.isBaby() && this.isAlly(b))) {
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
            mate.callCooldown = 200;
            joined++;
            ModLog.info("{} answers the call of {} - joins it against {}", ModLog.who(mate), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 || attacked) {
            this.callCooldown = 240 + this.random.nextInt(120);
            this.call();
            ModLog.info("{} CALLS its pack against {} ({} answer)", ModLog.who(this), ModLog.who(enemy), joined);
        }
    }

    private void call() {
        if (!this.isActionLocked()) {
            this.calling = true;
            try {
                this.playAction(IndominusAction.ROAR);
            } finally {
                this.calling = false;
            }
        } else {
            this.playSound(ModSounds.BARY_CALL.get(), 3.0F, this.getVoicePitch());
        }
    }

    /** The pack shares what it sees: a packmate fighting the same enemy has it in sight - so this one knows where it is. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Baryonyx mate : this.level().getEntitiesOfClass(Baryonyx.class, this.getBoundingBox().inflate(PACK_RANGE),
                b -> b != this && b.isAlive() && b.getTarget() == target && this.isAlly(b))) {
            if (mate.isTargetVisible()) return true;
        }
        return false;
    }

    /** Killed: its pack hears it and goes after the killer - they track it by scent until it is dead (or a long while). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide() || !IndominusConfig.barySiblingPack()) return;
        Entity killer = source.getEntity();
        if (!(killer instanceof LivingEntity k) || killer instanceof Baryonyx || !k.isAlive()) return;
        for (Baryonyx mate : this.level().getEntitiesOfClass(Baryonyx.class, this.getBoundingBox().inflate(AVENGE_RANGE),
                b -> b != this && b.isAlive() && !b.isBaby() && this.isAlly(b))) {
            mate.avenge(k);
        }
    }

    private void avenge(LivingEntity killer) {
        if (killer instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.avengeId = killer.getUUID();
        this.avengeName = killer.getName().getString();
        this.avengeUntil = this.tickCount + AVENGE_TICKS;
        this.setPersistenceRequired();
        ModLog.info("{} swears REVENGE on {} for its packmate", ModLog.who(this), ModLog.who(killer));
        if (this.isSleeping()) this.wakeUp();
        this.fishing().abandon();
        if (this.isRetreating()) this.endRetreat();
        this.answering = true;
        try {
            if (this.canAttack(killer)) this.setTarget(killer);
        } finally {
            this.answering = false;
        }
        if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
    }

    private boolean isAvengeTarget(@Nullable Entity e) {
        return e != null && this.avengeId != null && this.avengeId.equals(e.getUUID());
    }

    public boolean isAvenging() {
        return this.avengeId != null;
    }

    public String avengeName() {
        return this.avengeName;
    }

    /** It finds its quarry again after losing it (the killer of its packmate, tracked by scent). */
    private void tickAvenge() {
        if (this.avengeId == null) return;
        if (this.tickCount > this.avengeUntil) {
            ModLog.info("{} gives up the hunt for {}", ModLog.who(this), this.avengeName);
            this.avengeId = null;
            return;
        }
        if (this.tickCount % 20 != 0 || this.getTarget() != null || this.isBaby() || this.isRetreating()) return;
        if (!(this.level() instanceof ServerLevel sl)) return;
        Entity e = sl.getEntity(this.avengeId);
        if (e == null) return;                                           // not loaded / not in this world: keep waiting
        if (!(e instanceof LivingEntity killer) || !killer.isAlive()) {
            ModLog.info("{}: its packmate is avenged ({} is dead)", ModLog.who(this), this.avengeName);
            this.avengeId = null;
            return;
        }
        if (this.distanceToSqr(killer) < 128.0D * 128.0D && this.canAttack(killer) && this.isHuntable(killer)) {
            this.answering = true;
            try {
                this.setTarget(killer);
            } finally {
                this.answering = false;
            }
        }
    }

    /** Hatchlings raised side by side become a pack for life (Camp Cretaceous' siblings): they share a clan. */
    private void tickSiblings() {
        if (!this.isBaby() || (this.tickCount + this.getId()) % 100 != 0) return;
        for (Baryonyx other : this.level().getEntitiesOfClass(Baryonyx.class, this.getBoundingBox().inflate(12.0D),
                b -> b != this && b.isAlive() && b.isBaby() && !b.getClan().equals(this.getClan()))) {
            UUID shared = this.getClan().compareTo(other.getClan()) <= 0 ? this.getClan() : other.getClan();
            if (!shared.equals(this.getClan())) this.setClan(shared);
            if (!shared.equals(other.getClan())) other.setClan(shared);
            ModLog.info("{} and {} grow up together: siblings (one pack)", ModLog.who(this), ModLog.who(other));
        }
    }

    // =========================================================================== fishing

    /** Going after a fish or eating one (RiverFishing). */
    public boolean isFishing() {
        return this.fishing().isFishing();
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        this.fishing().tick();
        this.tickAvenge();
        this.tickSiblings();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.baryAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.baryAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.baryNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.baryMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.baryAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.baryArmor();
    }

    // =========================================================================== breeding

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Baryonyx && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Baryonyx;              // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Baryonyx other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.BARYONYX_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Baryonyx baby = ModEntities.BARYONYX.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Baryonyx other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());                                     // family: its parents' pack
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** Only ever hatched (no natural spawns): the placement check just asks for solid ground. */
    public static boolean checkBaryonyxSpawnRules(EntityType<Baryonyx> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                  BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.avengeId != null) {
            tag.putUUID("Avenge", this.avengeId);
            tag.putString("AvengeName", this.avengeName);
            tag.putInt("AvengeTicks", Math.max(0, this.avengeUntil - this.tickCount));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.avengeId = tag.hasUUID("Avenge") ? tag.getUUID("Avenge") : null;
        this.avengeName = tag.getString("AvengeName");
        this.avengeUntil = this.tickCount + tag.getInt("AvengeTicks");
    }

    // =========================================================================== sounds (the Baryonyx recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? ModSounds.BARY_CALL.get() : ModSounds.BARY_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.BARY_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.BARY_THREAT.get();
            case STOMP, STAGGER -> ModSounds.BARY_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.BARY_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 3.2F : 3.0F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action) * 0.85F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return this.getTarget() != null && this.random.nextInt(3) == 0 ? ModSounds.BARY_THREAT.get() : null;
        return ModSounds.BARY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BARY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BARY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.2F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.6F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.BARY_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.8F;
    }
}
