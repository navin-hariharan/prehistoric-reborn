package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.TherizinosaurusFightGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDefendGoal;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Therizinosaurus cheloniformis, the "scythe lizard" of the Late Cretaceous Nemegt Formation (Mongolia): a huge,
 * pot-bellied, feathered plant-eater about 9-10 m long and ~5 m tall with its neck raised, with the longest claws of any
 * animal known - up to a metre on the first finger. Built on the shared herbivore brain ({@link HerbivoreDinosaur}:
 * grazing, keeping watch, defending its young, imprinting) and the shared biped rig (the Gallimimus' frame, its own
 * model). Its own:
 * <ul>
 *   <li><b>The scythe claws</b> (Jurassic World Dominion): it fights with its arms - a sweeping claw SLASH that hits
 *       everything in front of it, cuts deep (a bleeding wound, laceration, that deepens with every slash), knocks a
 *       raised shield aside and shears through leaves, vines, cobwebs and glass panes in its way; and the IMPALE - both
 *       arms driven forward together into a big opponent, the claws run right through it (huge damage, the victim pinned
 *       in place, bleeding badly): how it killed the Giganotosaurus. A match for a T. rex or a Giganotosaurus.</li>
 *   <li><b>Territorial</b> (Dominion: Claire in its forest): a player who comes close is warned off - it rears up and
 *       spreads its arms wide, claws out, hissing - and charged if they keep coming.</li>
 *   <li><b>Near-blind, sharp-eared</b> (Dominion: Claire hides in the pool, it leans in, its beak inches from her, and
 *       doesn't see her): its eyes only pick up MOVEMENT. Stand still - and quiet - and it loses you, even close up; it
 *       goes to where it last saw you, sniffs about, and gives up. Move, or make a noise (it hears very well), and it is
 *       on you again. Sneaking helps; touching it gives you away.</li>
 *   <li><b>A browser</b> (palaeontology): it feeds high, pulling branches down to its beak with its long arms and
 *       stripping them (a stick or an apple may drop); it grazes ferns and bushes too, and is fed by hand on leaves and
 *       fruit. A toothless beak and a huge gut - it never hunts.</li>
 *   <li><b>Sits on its haunches</b> to rest, like a giant bird; mostly solitary (two or three at most keep together);
 *       males size each other up with claw displays.</li>
 *   <li><b>No easy prey</b>: predators take a calf, or an old, badly wounded adult - never a healthy one.</li>
 *   <li>Four skins, all wearing the shaggy feather coat: Dominion (the film), Nemegt, Russet and Pied (the panda of
 *       its formula); a calf takes a parent's.</li>
 * </ul>
 */
public class Therizinosaurus extends HerbivoreDinosaur {

    /** Renderer scale: hips ~2.6 blocks up, the head ~5.4 blocks up, ~8.5 blocks from beak to tail tip. */
    public static final float THERI_MODEL_SCALE = 0.9F;
    /** The colour schemes, by variant id (textures/entity/therizinosaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"dominion", "nemegt", "russet", "pied"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** The slash's reach (blocks from its centre at the Indominus' scale) and the half-angle of the arc it sweeps. */
    private static final double SLASH_REACH = 7.5D;
    private static final float SLASH_ARC = 70.0F;
    /** How long a creature that stopped moving stays "seen" (ticks): after that, standing still hides it. */
    private static final int MOVEMENT_MEMORY = 30;
    /** How long a sound keeps its maker located (ticks). */
    private static final int SOUND_MEMORY = 60;

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/therizinosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/therizinosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- what it perceives (movement and sound): entity id -> (last position sampled, last tick it moved / was heard)
    private final Map<Integer, Vec3> lastPos = new HashMap<>();
    private final Map<Integer, Long> lastMoved = new HashMap<>();
    private final Map<Integer, Long> lastSampled = new HashMap<>();
    private final Map<Integer, Long> lastHeard = new HashMap<>();
    /** Where it last perceived its target (the fight goal goes there when it loses it). */
    @Nullable
    private Vec3 lastKnown;
    // ---- the impale
    private int impaleCooldown = 100;
    @Nullable
    private LivingEntity impaleTarget;
    @Nullable
    private LivingEntity slashTarget;

    public Therizinosaurus(EntityType<? extends Therizinosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the small head high on the long neck, the short tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 4.1F, 6.3F);
        this.placePart("neck", 2.5F, 5.4F);
        this.placePart("tail_base", -1.9F, 3.1F);
        this.placePart("tail_mid", -2.8F, 3.6F);
        this.placePart("tail_tip", -4.0F, 4.2F);
    }

    public static AttributeSupplier.Builder createTherizinosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)          // a plodder (see IndominusRex SPEED_*)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // the claws replace the herbivores' plain fighting back
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreDefendGoal);
        this.goalSelector.addGoal(3, new TherizinosaurusFightGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Therizinosaurus";
    }

    @Override
    public String variantName() {
        return VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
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
        return THERI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** The threat display: it rears up and spreads its long arms wide, claws out (the model's arm fan). */
    @Override
    public boolean fansArms() {
        return true;
    }

    /** It never claws through the shared hunting code: its claws are its own (TherizinosaurusFightGoal). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return this.canSlash(target);
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.theriTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.theriWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.5D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.HIGH_BROWSE;
    }

    /** It reaches up with its neck and pulls branches down with its arms: leaves up to 7 blocks up. */
    @Override
    public int browseReach() {
        return 7;
    }

    /** Mostly solitary: two or three at most keep together. */
    @Override
    public int maxHerdSize() {
        return 3;
    }

    @Override
    public double herdRadius() {
        return 20.0D;
    }

    /** Males size each other up: arms spread, claws raised. */
    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    /** Poor eyes: it notices a hunter late (its hearing does the rest). */
    @Override
    public double watchRange() {
        return 16.0D;
    }

    /** Leaves, fruit and greens by hand (also what it breeds on). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(net.minecraft.tags.ItemTags.LEAVES) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES)
                || stack.is(Items.CHORUS_FRUIT) || stack.is(Items.BAMBOO);
    }

    /** It strips the branch it pulled down: the arm reaches up, the claws hook it and drag it to the beak. */
    @Override
    protected void onGrazed(BlockState plant) {
        if (!plant.is(BlockTags.LEAVES) || this.isBaby()) return;
        if (!this.isActionLocked()) this.playAction(IndominusAction.GRAB);
        if (this.random.nextInt(5) == 0 && this.level() instanceof ServerLevel sl) {
            ItemStack drop = plant.is(Blocks.OAK_LEAVES) || plant.is(Blocks.DARK_OAK_LEAVES) && this.random.nextBoolean()
                    ? new ItemStack(Items.APPLE) : new ItemStack(Items.STICK, 1 + this.random.nextInt(2));
            Vec3 at = this.headCenter();
            sl.addFreshEntity(new ItemEntity(sl, at.x, at.y - 1.0D, at.z, drop));
        }
    }

    /**
     * No easy prey: a hungry predator takes a calf (small enough for it), or an adult that is badly wounded (under 30 %)
     * and alone - never a healthy one.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return dwarfs(predator, this);
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        return theirs >= mine * 0.8F && this.getHealth() < this.getMaxHealth() * 0.3F && this.herdSize(20.0D) <= 1;
    }

    // =========================================================================== senses: it sees movement, and hears well

    private boolean movementVision() {
        return IndominusConfig.theriMovementVision();
    }

    /** Records where a creature is; if it has moved since the last look, it is "moving" (seen) for a while. */
    private void sample(Entity e) {
        long now = this.level().getGameTime();
        Long at = this.lastSampled.get(e.getId());
        if (at != null && now - at < 10L && this.lastPos.containsKey(e.getId())) return;   // (one look per half second:
        this.lastSampled.put(e.getId(), now);                                    //  a slow creep still adds up)
        Vec3 p = e.position();
        Vec3 old = this.lastPos.put(e.getId(), p);
        if (old == null || old.distanceToSqr(p) > 0.3D * 0.3D) this.lastMoved.put(e.getId(), now);
    }

    /** Has it seen this creature move recently (or heard it)? Anything it has never looked at counts as moving. */
    public boolean isGivingItselfAway(Entity e) {
        if (!this.movementVision()) return true;
        this.sample(e);
        long now = this.level().getGameTime();
        Long moved = this.lastMoved.get(e.getId());
        Long heard = this.lastHeard.get(e.getId());
        return moved != null && now - moved < MOVEMENT_MEMORY || heard != null && now - heard < SOUND_MEMORY;
    }

    /** Does it perceive this creature right now: in its line of sight AND moving / heard - or touching it. */
    public boolean perceives(Entity e) {
        if (this.touching(e)) return true;
        if (!super.hasLineOfSight(e)) {
            Long heard = this.lastHeard.get(e.getId());
            return heard != null && this.level().getGameTime() - heard < 10 && this.distanceToSqr(e) < 16.0D * 16.0D;
        }
        return this.isGivingItselfAway(e);
    }

    /**
     * Its "sight" for every goal (warning intruders off, fighting, keeping watch): a creature standing still is
     * invisible to it, however close - unless it touches it or makes a sound.
     */
    @Override
    public boolean hasLineOfSight(Entity e) {
        if (!this.movementVision() || this.level().isClientSide()) return super.hasLineOfSight(e);
        boolean sees = this.perceives(e);
        if (sees && e == this.getTarget()) this.lastKnown = e.position();
        return sees;
    }

    /** Poor eyes: it sees about half as far as a hunter. */
    @Override
    public double sightRange(LivingEntity e) {
        return super.sightRange(e) * 0.5D;
    }

    /** A creature that is not moving never fills its detection meter. */
    @Override
    public float visionGain(LivingEntity e) {
        if (this.movementVision() && !this.isGivingItselfAway(e) && !this.touching(e)) return 0.0F;
        return super.visionGain(e);
    }

    /** It hears very well: a sound locates its maker for a few seconds (players about its territory included). */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        super.onHeard(pos, source, volume, kind);
        if (this.level().isClientSide() || source == null || source == this) return;
        if (kind == SoundKind.CONSPECIFIC || source instanceof Therizinosaurus) return;
        this.lastHeard.put(source.getId(), this.level().getGameTime());
        if (source == this.getTarget()) this.lastKnown = source.position();
    }

    /** Where it last saw / heard its target (null if it never did). */
    @Nullable
    public Vec3 getLastKnown() {
        return this.lastKnown;
    }

    public void setLastKnown(@Nullable Vec3 pos) {
        this.lastKnown = pos;
    }

    /** It has lost its quarry: it can neither see it move nor hear it (Jade / the fight goal). */
    public boolean hasLostTarget() {
        LivingEntity t = this.getTarget();
        return t != null && this.movementVision() && !this.perceives(t);
    }

    // =========================================================================== the claws

    private double slashReach() {
        return SLASH_REACH;
    }

    /** Would a slash started now reach it? (in the arc in front, within the arms' long reach) */
    public boolean canSlash(LivingEntity target) {
        return this.inArc(target, this.slashReach(), SLASH_ARC, false)
                && Math.abs(target.getY() - this.getY()) < 5.0D * this.sizeScale() / MODEL_SCALE;
    }

    /** Big enough to impale (a big dinosaur, a ravager...), and the impale is ready. */
    public boolean canImpale(LivingEntity target) {
        return IndominusConfig.theriImpale() && this.impaleCooldown <= 0 && !this.isBaby() && target.getBbWidth() >= 1.4F
                && this.inArc(target, this.slashReach() * 0.85D, 35.0F, false);
    }

    /** The slash: a sweep of one arm (CLAW_SWIPE: the claws land on its hit frame). */
    public void slash(LivingEntity target) {
        this.slashTarget = target;
        this.turnBodyToward(target.getX(), target.getZ(), 30.0F);
        this.startAttack(IndominusAction.CLAW_SWIPE, target);
    }

    /** The impale: both arms driven forward together (POUNCE: the claws go in on its hit frame). */
    public void impale(LivingEntity target) {
        ModLog.info("{} rears up to IMPALE {}", ModLog.who(this), ModLog.who(target));
        this.impaleTarget = target;
        this.impaleCooldown = 160 + this.random.nextInt(80);
        this.turnBodyToward(target.getX(), target.getZ(), 40.0F);
        this.startAttack(IndominusAction.POUNCE, target);
    }

    /** The charge ends in a slash rather than a gore (the charge itself is the herbivores' straight-line rush). */
    @Override
    protected void gore(LivingEntity t) {
        ModLog.info("{} charges home - SLASHES {}", ModLog.who(this), ModLog.who(t));
        this.playAction(IndominusAction.CLAW_SWIPE);
        this.claw(t, 1.3F, 2.0F);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.CLAW_SWIPE) {
            float size = this.sizeScale() / MODEL_SCALE;
            LivingEntity main = this.slashTarget != null ? this.slashTarget : target;
            this.slashTarget = null;
            AABB area = this.getBoundingBox().inflate(this.slashReach() * size, 2.5D * size, this.slashReach() * size);
            List<LivingEntity> hits = this.level().getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != this && e.isAlive() && (!(e instanceof IndominusRex) || e == main || e == this.getTarget())
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && !this.isFriend(e)
                            && !(e instanceof Therizinosaurus));
            for (LivingEntity e : hits) {
                if (this.inArc(e, this.slashReach(), SLASH_ARC, false)) this.claw(e, 1.0F, 1.4F);
            }
            this.shearBlocks();
            return;
        }
        if (action == IndominusAction.POUNCE) {
            LivingEntity t = this.impaleTarget != null ? this.impaleTarget : target;
            this.impaleTarget = null;
            if (t != null && t.isAlive() && this.inArc(t, this.slashReach() * 1.1D, 45.0F, false)) {
                ModLog.info("{} IMPALES {}", ModLog.who(this), ModLog.who(t));
                boolean big = t.getBbWidth() >= 1.4F;
                this.claw(t, big ? 2.5F : 1.6F, 0.2F);
                if (t.isAlive()) {
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 4), this);   // pinned on the claws
                    t.setDeltaMovement(t.getDeltaMovement().multiply(0.1D, 1.0D, 0.1D));
                    t.hurtMarked = true;
                    if (t instanceof IndominusRex rex && !rex.isActionLocked()) rex.playAction(IndominusAction.STAGGER);
                } else if (big && !this.isActionLocked()) {
                    this.playAction(IndominusAction.ROAR);                                              // over the fallen giant
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** One raking blow of the claws: cuts deep (bleeding), knocks a raised shield aside. */
    private void claw(LivingEntity e, float damageMul, float knockback) {
        if (e instanceof Player p && p.isBlocking()) {
            p.getCooldowns().addCooldown(Items.SHIELD, 100);          // the claws rip the shield aside (like an axe)
            p.stopUsingItem();
            this.level().broadcastEntityEvent(p, (byte) 30);
        }
        this.hurtOne(e, damageMul, knockback);
        if (e.isAlive() && !this.isBaby() && IndominusConfig.theriClawsBleed()) {
            MobEffectInstance old = e.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(3, old.getAmplifier() + 1);
            if (damageMul >= 2.0F) lvl = Math.min(3, lvl + 1);
            e.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 160 + 40 * lvl, lvl), this);
        }
    }

    /** The claws shear through soft stuff in front of it: leaves, vines, cobwebs, glass panes (needs mobGriefing). */
    private void shearBlocks() {
        if (this.isBaby() || !(this.level() instanceof ServerLevel sl) || !sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        float s = this.sizeScale() / MODEL_SCALE;
        Vec3 dir = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 c = this.position().add(dir.scale(4.0D * s)).add(0.0D, 2.5D * s, 0.0D);
        BlockPos lo = BlockPos.containing(c.x - 1.5D, c.y - 2.0D, c.z - 1.5D);
        BlockPos hi = BlockPos.containing(c.x + 1.5D, c.y + 1.5D, c.z + 1.5D);
        for (BlockPos pos : BlockPos.betweenClosed(lo, hi)) {
            BlockState st = sl.getBlockState(pos);
            if (st.is(BlockTags.LEAVES) || st.is(Blocks.VINE) || st.is(Blocks.COBWEB) || st.is(Blocks.GLASS_PANE)
                    || st.is(net.minecraft.tags.BlockTags.CAVE_VINES) || st.is(Blocks.SWEET_BERRY_BUSH)) {
                sl.destroyBlock(pos, false, this);
            }
        }
    }

    // =========================================================================== reactions

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && source.getEntity() instanceof LivingEntity attacker && attacker != this) {
            this.lastHeard.put(attacker.getId(), this.level().getGameTime());          // it knows where the blow came from
            if (attacker == this.getTarget()) this.lastKnown = attacker.position();
        }
        return result;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.impaleCooldown > 0) this.impaleCooldown--;
        // watch the players about it and its quarry: who moves, who keeps still
        if (this.tickCount % 5 == 0 && this.movementVision()) {
            for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0D))) this.sample(p);
            LivingEntity t = this.getTarget();
            if (t != null) this.sample(t);
        }
        if (this.tickCount % 200 == 0) {
            long now = this.level().getGameTime();
            this.lastMoved.values().removeIf(v -> now - v > 1200L);
            this.lastSampled.values().removeIf(v -> now - v > 1200L);
            this.lastHeard.values().removeIf(v -> now - v > 1200L);
            this.lastPos.keySet().removeIf(id -> !this.lastMoved.containsKey(id) && !this.lastHeard.containsKey(id)
                    && this.level().getEntity(id) == null);
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.theriNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.theriMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.theriAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.theriArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Therizinosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Therizinosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Therizinosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.THERIZINOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Therizinosaurus baby = ModEntities.THERIZINOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Therizinosaurus t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkTherizinosaurusSpawnRules(EntityType<Therizinosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                         BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Therizinosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        if (this.isBaby()) {
            return switch (action) {
                case ROAR, HISS, SNARL, STARTLE, FRILL_DISPLAY, CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.THERI_CALF.get();
                case CLAW_SWIPE, POUNCE, HEADBUTT, STOMP -> ModSounds.THERI_ATTACK.get();
                default -> super.soundFor(action);
            };
        }
        return switch (action) {
            case ROAR -> ModSounds.THERI_ROAR.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP -> ModSounds.THERI_THREAT.get();
            case CLAW_SWIPE, POUNCE, HEADBUTT, STOMP, BITE -> ModSounds.THERI_ATTACK.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.THERI_AMBIENT.get();
            case STAGGER -> ModSounds.THERI_STEP.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.0F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.THERI_CALF.get() : ModSounds.THERI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.THERI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.THERI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.THERI_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return ModSounds.THERI_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.9F;
    }
}
