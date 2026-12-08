package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.HypsilophodonGoals;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
//#if MC >= 12005
import net.minecraft.core.component.DataComponents;
//#endif
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//#if MC >= 12005
import net.minecraft.world.item.component.LodestoneTracker;
//#endif
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Hypsilophodon foxii - "high-ridged tooth": a small, fast plant-eater of the Early Cretaceous Wessex Formation (the
 * Isle of Wight), about 1.8-2 m long (most of it a stiff tail), ~0.6 m at the hip and 20 kg: a gazelle of the fern
 * brakes. A short horny beak with little peg teeth behind it, cheeks over its tooth rows (it chewed its food), a big
 * eye, long runner's legs. Built on the shared small-pet code ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>A herbivore</b>: it never hunts. It crops low plants - ferns above all, grass, flowers - grubs up roots
 *       (rooted dirt, hanging roots, the roots under the turf) and eats berries; every mouthful is chewed a long time
 *       (the cheeks: it stores food in them while it grinds it). Hungry wild ones raid farms: ripe carrots, potatoes,
 *       beetroots, berry bushes.</li>
 *   <li><b>The herd keeps watch</b> (Walking with Dinosaurs, the real animal's herds): a wild herd always has one
 *       lookout standing tall while the others feed (the duty goes round), and the lookout sees much further. Whoever
 *       spots a predator - or a player rushing them - honks the alarm, and the whole herd bolts.</li>
 *   <li><b>The zig-zag sprint</b>: running for its life it cuts sharply left and right, bounding, and a blow aimed at it
 *       in the middle of a cut may miss altogether. It is very fast and turns on the spot.</li>
 *   <li><b>Timid</b>: wild, it runs from anyone walking up to it - but not from someone sneaking up slowly, and it
 *       stays to peer at someone holding out berries or carrots (that's how you tame one).</li>
 *   <li><b>Prey</b>: every hunter takes it when hungry; it fights back only with a kick when cornered.</li>
 *   <li><b>As a pet</b> (tame it with sweet berries or carrots): the <i>running mate</i> - sprint with it at your side
 *       and its pace is catching (Speed I); the <i>forager</i> - now and then it scratches in the soil and brings
 *       you a root it dug up (a carrot, a potato or a beetroot); the <i>pathfinder</i> - show it a compass and it
 *       leads you home to your bed (or the world spawn), a lodestone compass to its lodestone, a recovery compass to
 *       where you died: it runs ahead and waits for you to catch up. It also honks an alarm when a big predator
 *       comes near you.</li>
 * </ul>
 * Four colour schemes: Jurassic World (Mattel's dark red and amber, with a shaggy feather coat - the only feathered
 * skin), Wessex, Dappled and Slate; a hatchling takes a parent's.
 */
public class Hypsilophodon extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.53 blocks up, ~1.85 blocks from beak to tail tip - a real Hypsilophodon. */
    public static final float HYPSI_MODEL_SCALE = 0.19F;
    /** The colour schemes, by variant id (textures/entity/hypsilophodon/<name>.png). */
    public static final String[] VARIANT_NAMES = {"jurassic_world", "wessex", "dappled", "slate"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/hypsilophodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/hypsilophodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this skin wear the feather coat (the model's feather tufts)? Only the Jurassic World one. */
    public static boolean feathered(int variant) {
        return variant == 0;
    }

    /**
     * Feeding preferences: sweet berries and carrots are its favourites - they tame it best (1 in 3), and a tamed pair
     * fed them breeds; other roots, fruit and greens less often; ferns, grass and seeds it nibbles gladly but they
     * won't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.SWEET_BERRIES, Items.CARROT)
            .food(0.15F, 2.5F, Items.POTATO, Items.BEETROOT, Items.APPLE, Items.GLOW_BERRIES, Items.MELON_SLICE)
            .food(0.07F, 2.0F, Items.WHEAT, Items.KELP, Items.DRIED_KELP)
            .treat(1.5F, Items.FERN, Items.LARGE_FERN, Items.SHORT_GRASS, Items.TALL_GRASS, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS,
                    Items.HANGING_ROOTS)
            .build();

    /** The roots it digs up for its owner (the forager). */
    private static final Item[] ROOTS = {Items.CARROT, Items.CARROT, Items.POTATO, Items.POTATO, Items.BEETROOT};

    /** How far apart the members of a herd may be. */
    public static final double HERD_RANGE = 16.0D;
    /** Free bit of the synced pet flags: this one is the herd's lookout. */
    private static final int FLAG_LOOKOUT = FLAG_SPECIES_1;
    /** A blow aimed at it in the middle of a cut misses this often. */
    private static final float DODGE_CHANCE = 0.4F;

    private int herdSize = 1;
    private int herdCheck;
    // ---- the zig-zag
    private int jinkTicks;
    private int jinkCooldown;
    private int jinkSide = 1;
    // ---- watching for danger
    private int alarmCooldown = 40;
    private int callCooldown;
    private int lookoutCooldown = 60;
    /** Playing an action as a call (soundFor picks the call / alarm). */
    private boolean calling;
    private boolean alarm;
    // ---- the companion
    private int forageCooldown = 1200;
    private int digTicks;
    private int warnCooldown;
    @Nullable
    private BlockPos guideTarget;
    private String guideKind = "";
    private int guideTicks;

    public Hypsilophodon(EntityType<? extends Hypsilophodon> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the short head on its neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.5F, 4.8F);
        this.placePart("neck", 2.3F, 4.2F);
        this.placePart("tail_base", -1.3F, 3.6F);
        this.placePart("tail_mid", -3.3F, 3.45F);
        this.placePart("tail_tip", -5.6F, 3.3F);
    }

    public static AttributeSupplier.Builder createHypsilophodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, 1.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a plant-eater: it never lies in wait and never goes for meat
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusEatGoal);
        this.addPetGoals();                                                     // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new HypsilophodonGoals.Guide(this));       // the pathfinder: leading its owner home
        this.goalSelector.addGoal(5, new HypsilophodonGoals.Lookout(this));     // the herd's lookout stands tall and watches
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 10.0D, 1));         // carrying the roots it dug up to its owner
        this.goalSelector.addGoal(7, new HypsilophodonGoals.Forage(this));      // ferns, grass, roots, berries - and crops
        this.goalSelector.addGoal(9, new PetPackGoal(this, 8.0D));              // the wild herd keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Hypsilophodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (herd of " + this.herdSize + ")";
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
        return HYPSI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Built to jink: it turns on the spot. */
    @Override
    public float turnAgility() {
        return 2.5F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    /** A plant-eater: never a predator's rival - only its quarry. */
    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** Every hunter takes an adult when hungry; no plant-eater (or hatchling) ever does. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Hypsilophodon) return false;
        return super.isQuarryFor(predator);
    }

    /** It never hunts. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    /** Wild: how many adults are in its herd (itself included). */
    public int getHerdSize() {
        return this.herdSize;
    }

    /** The herd's lookout (synced: the model stands it tall and Jade shows it). */
    public boolean isLookout() {
        return this.petFlag(FLAG_LOOKOUT);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.hypsiTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.HYPSI_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.setPetFlag(FLAG_LOOKOUT, false);
    }

    /** A cheekful: a hand-fed one goes on chewing a while (the cheeks). */
    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (wasWild && !this.isTame()) this.peerAt(player, 60);
    }

    /** Tamed: only the roots it dug up itself (the fetch goal carries them over); it never collects other things. */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    /** Hungry, it eats what it carries. */
    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame() && this.isFood(stack)) this.eatHeld();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean compass = stack.is(Items.COMPASS) || stack.is(Items.RECOVERY_COMPASS);
        if (compass && this.isTame() && this.isOwnedBy(player) && this.pathfinder()) {
            if (this.level().isClientSide()) return InteractionResult.CONSUME;
            if (this.isBaby()) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide.too_young", this.getDisplayName()), true);
                return InteractionResult.SUCCESS;
            }
            if (this.guideTarget != null) {
                this.stopGuiding("stop");
                return InteractionResult.SUCCESS;
            }
            this.startGuiding(player, stack);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    // ---- hooks for a cousin built on it (each its own companion abilities, calls and shyness)

    /** The pathfinder (shown a compass, it leads its owner home). */
    protected boolean pathfinder() {
        return IndominusConfig.hypsiPathfinder();
    }

    /** The running mate (sprint with it and its pace is catching). */
    protected boolean runningMate() {
        return IndominusConfig.hypsiRunningMate();
    }

    /** The forager (now and then it digs up a root for its owner). */
    protected boolean forager() {
        return IndominusConfig.hypsiForaging();
    }

    /** What the forager digs up. */
    protected ItemStack dugUp() {
        return new ItemStack(ROOTS[this.random.nextInt(ROOTS.length)]);
    }

    /** Its call (the contact call, or the alarm) when it can't play the calling action. */
    protected SoundEvent callSound(boolean alarmCall) {
        return alarmCall ? ModSounds.HYPSI_ALARM.get() : ModSounds.HYPSI_CALL.get();
    }

    /** The message its owner sees when it warns them of a predator (%s: it, the predator). */
    protected String alarmMessage() {
        return "message.prehistoricreborn.hypsilophodon.alarm";
    }

    /** Playing an action as its call right now (a cousin's soundFor picks its own call / alarm by these). */
    protected boolean callingNow() {
        return this.calling;
    }

    protected boolean alarmCallNow() {
        return this.calling && this.alarm;
    }

    /** How close a wild one lets a walking player come before it bolts (blocks). */
    protected double shyDistance() {
        return 5.0D;
    }

    // =========================================================================== the pathfinder

    /** Shown a compass: where to? A lodestone compass: its lodestone; a recovery compass: where you died; else your bed. */
    private void startGuiding(Player player, ItemStack compass) {
        GlobalPos where = null;
        String kind;
        if (compass.is(Items.RECOVERY_COMPASS)) {
            kind = "death";
            where = player.getLastDeathLocation().orElse(null);
        } else {
            //#if MC >= 12005
            LodestoneTracker tracker = compass.get(DataComponents.LODESTONE_TRACKER);
            GlobalPos lodestone = tracker != null ? tracker.target().orElse(null) : null;
            //#else
            //$$ GlobalPos lodestone = net.minecraft.world.item.CompassItem.isLodestoneCompass(compass)
            //$$         ? net.minecraft.world.item.CompassItem.getLodestonePosition(compass.getOrCreateTag()) : null;
            //#endif
            if (lodestone != null) {
                kind = "lodestone";
                where = lodestone;
            } else {
                kind = "bed";
                //#if MC >= 12109
                //$$ if (player instanceof ServerPlayer sp && sp.getRespawnConfig() != null) {
                //$$     where = GlobalPos.of(sp.getRespawnConfig().respawnData().dimension(), sp.getRespawnConfig().respawnData().pos());
                //$$ }
                //#else
                if (player instanceof ServerPlayer sp && sp.getRespawnPosition() != null) {
                    where = GlobalPos.of(sp.getRespawnDimension(), sp.getRespawnPosition());
                }
                //#endif
                if (where == null || where.dimension() != this.level().dimension()) {
                    kind = "spawn";
                    //#if MC >= 12109
                    //$$ where = this.level() instanceof ServerLevel sl ? GlobalPos.of(sl.getRespawnData().dimension(), sl.getRespawnData().pos()) : null;
                    //#else
                    where = this.level() instanceof ServerLevel sl ? GlobalPos.of(sl.dimension(), sl.getSharedSpawnPos()) : null;
                    //#endif
                }
            }
        }
        if (where == null) {
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide.unknown", this.getDisplayName()), true);
            return;
        }
        if (where.dimension() != this.level().dimension()) {
            player.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide.elsewhere", this.getDisplayName()), true);
            return;
        }
        this.guideTarget = where.pos();
        this.guideKind = kind;
        this.guideTicks = 12000;
        if (this.isSitting()) this.setMode(com.prehistoricreborn.entity.pet.PetMode.FOLLOW);
        if (this.isSleeping()) this.wakeUp();
        this.call(false);
        player.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide." + kind, this.getDisplayName(),
                (int) Math.sqrt(this.distanceToSqr(Vec3.atCenterOf(this.guideTarget)))), true);
        ModLog.info("{} leads {} to {} {}", ModLog.who(this), player.getName().getString(), kind, this.guideTarget);
    }

    /** Stops leading the way; tells its owner why ({@code why}: arrived / lost / stop / tired). */
    public void stopGuiding(String why) {
        if (this.guideTarget == null) return;
        this.guideTarget = null;
        this.guideTicks = 0;
        if (this.getOwner() instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.hypsilophodon.guide." + why, this.getDisplayName()), true);
        }
        if ("arrived".equals(why)) {
            this.call(false);
            this.level().broadcastEntityEvent(this, (byte) 7);
        }
        ModLog.debug("{} stops leading the way ({})", ModLog.who(this), why);
    }

    /** Where it is leading its owner (null: nowhere). */
    @Nullable
    public BlockPos getGuideTarget() {
        return this.guideTicks > 0 ? this.guideTarget : null;
    }

    public boolean isGuiding() {
        return this.getGuideTarget() != null;
    }

    // =========================================================================== the companion abilities (tamed)

    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.warnCooldown > 0) this.warnCooldown--;
        // the running mate: sprint with it at your side and its pace is catching
        if (this.runningMate() && owner instanceof Player p && p.isSprinting() && !this.isSitting()
                && this.getFleeFrom() == null && this.distanceToSqr(owner) < 8.0D * 8.0D && this.tickCount % 10 == 0) {
            MobEffectInstance cur = p.getEffect(MobEffects.MOVEMENT_SPEED);
            if (cur == null || cur.getAmplifier() == 0 && cur.getDuration() < 40) {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, true), this);
            }
        }
        // the forager: now and then it scratches in the soil and digs up a root for you
        if (this.forageCooldown > 0) this.forageCooldown--;
        if (this.digTicks > 0) {
            this.getNavigation().stop();
            if (--this.digTicks == 0) this.finishDig();
            return;
        }
        if (this.forageCooldown <= 0 && this.forager() && !this.isCarrying() && !this.isSitting() && !this.isGuiding()
                && this.getTarget() == null && this.getFleeFrom() == null && this.onGround() && !this.isActionLocked()
                && this.getBehaviourState() == IndominusState.IDLE && this.distanceToSqr(owner) < 16.0D * 16.0D) {
            BlockState under = this.level().getBlockState(this.blockPosition().below());
            if (under.is(BlockTags.DIRT) || under.is(net.minecraft.world.level.block.Blocks.FARMLAND)) {
                this.forageCooldown = 3600 + this.random.nextInt(3600);
                this.digTicks = 40;
                this.getNavigation().stop();
                this.playAction(IndominusAction.SCRATCH);
                ModLog.debug("{} scratches for roots", ModLog.who(this));
            } else {
                this.forageCooldown = 200;
            }
        }
    }

    private void finishDig() {
        BlockPos below = this.blockPosition().below();
        BlockState under = this.level().getBlockState(below);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.1D, this.getZ(),
                    12, 0.25D, 0.05D, 0.25D, 0.05D);
        }
        this.playSound(com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(under, this.level(), below, this).getHitSound(), 0.6F, 1.1F);
        this.setHeldItem(this.dugUp());
        this.playAction(IndominusAction.CHIRP, true);
        ModLog.debug("{} digs up {}", ModLog.who(this), this.getHeldItem());
    }

    /** A tamed one honks an alarm (and its owner sees what) when a big predator comes near. */
    private void warnOwner(LivingEntity threat) {
        if (this.warnCooldown > 0) return;
        this.warnCooldown = 600;
        this.call(true);
        if (this.getOwner() instanceof Player p && p.distanceToSqr(this) < 32.0D * 32.0D) {
            p.displayClientMessage(Component.translatable(this.alarmMessage(), this.getDisplayName(),
                    threat.getDisplayName()), true);
        }
    }

    // =========================================================================== the herd: watching for danger

    /** What it runs from: the hunting dinosaurs (not the plant-eaters, not the small pets), monsters, wolves, foxes. */
    protected boolean isThreat(LivingEntity e) {
        if (!e.isAlive() || this.isFriend(e) || this.trusts(e)) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !(r instanceof SmallPetDinosaur) && !r.isBaby();
        if (e instanceof Wolf w) return !w.isTame();
        return e instanceof Enemy || e instanceof Fox || e instanceof PolarBear;
    }

    /** The nearest threat it can see within {@code range} blocks (monsters and small hunters only half as far). */
    @Nullable
    private LivingEntity spotThreat(double range) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(range, 6.0D, range), this::isThreat)) {
            double d = this.distanceToSqr(m);
            double r = m instanceof IndominusRex ? range : range * 0.5D;
            if (d > r * r || d >= bestD || !this.clearSight(m)) continue;
            bestD = d;
            best = m;
        }
        return best;
    }

    /** The adults of its wild herd within {@link #HERD_RANGE}, itself included, oldest id first. */
    private List<Hypsilophodon> herd() {
        List<Hypsilophodon> all = new ArrayList<>(this.packmates(Hypsilophodon.class, HERD_RANGE));
        all.removeIf(Hypsilophodon::isBaby);
        all.add(this);
        all.sort(Comparator.comparingInt(Hypsilophodon::getId));
        return all;
    }

    /** The alarm: a honk, and the whole herd bolts (each in its own zig-zag). */
    public void raiseAlarm(LivingEntity threat) {
        this.alarmCooldown = 120;
        this.call(true);
        if (!this.isTame()) this.flee(threat, 120);
        int n = 0;
        for (Hypsilophodon mate : this.packmates(Hypsilophodon.class, HERD_RANGE + 8.0D)) {
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 100);
            if (mate.isTame()) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.flee(threat, 120);
            n++;
        }
        ModLog.debug("{} sounds the alarm at {} - {} more bolt", ModLog.who(this), ModLog.who(threat), n);
    }

    /** Twice a second: who keeps watch, and has anyone spotted danger? */
    private void tickHerd() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.lookoutCooldown > 0) this.lookoutCooldown--;
        if ((this.tickCount + this.getId()) % 10 != 0) return;
        if (--this.herdCheck <= 0) {
            this.herdCheck = 4;
            List<Hypsilophodon> herd = this.isTame() || this.isBaby() ? List.of(this) : this.herd();
            this.herdSize = herd.size();
            // the lookout duty goes round the herd every half minute
            boolean lookout = !this.isTame() && !this.isBaby() && herd.size() > 1
                    && herd.get((int) ((this.level().getGameTime() / 600L) % herd.size())) == this;
            this.setPetFlag(FLAG_LOOKOUT, lookout);
        }
        if (this.isSleeping()) return;
        if (this.isTame()) {
            if (this.isBaby() || this.alarmCooldown > 0) return;
            LivingEntity threat = this.spotThreat(16.0D);
            if (threat instanceof IndominusRex) {
                this.warnOwner(threat);
                this.alarmCooldown = 200;
                if (threat instanceof Mob m && (m.getTarget() == this || this.distanceToSqr(m) < 8.0D * 8.0D)) this.flee(threat, 100);
            }
            return;
        }
        if (this.alarmCooldown > 0 || this.getFleeFrom() != null) return;
        if (IndominusConfig.hypsiHerdAlarm()) {
            double range = this.isLookout() ? 28.0D : this.getBehaviourState() == IndominusState.FEED ? 9.0D : 16.0D;
            LivingEntity threat = this.spotThreat(range);
            if (threat != null) {
                this.raiseAlarm(threat);
                return;
            }
        }
        if (this.isBaby()) return;
        // timid: it runs from anyone walking up to it - but not from someone creeping up, or holding out its favourite food
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 14.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        boolean lure = !p.isSprinting() && (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem()));
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = p.isSprinting() && v.x * to.x + v.z * to.z > 0.0D;
        double shy = p.isCrouching() ? 1.5D : lure ? 0.0D : this.shyDistance();
        if (rushing && d < (this.isLookout() ? 14.0D : 10.0D) || d < shy) {
            if (this.herdSize > 1 && IndominusConfig.hypsiHerdAlarm()) {
                this.raiseAlarm(p);
            } else {
                this.playAction(IndominusAction.STARTLE);
                this.flee(p, 80);
            }
        } else if (lure && d < 9.0D && !this.isPeering()) {
            this.peerAt(p, 60 + this.random.nextInt(40));
        }
    }

    /** Hunted by a predator: it runs - and the herd runs with it. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        super.fleeFrom(predator, ticks);
        if (!this.isTame() && this.alarmCooldown <= 0 && !this.isBaby()) this.raiseAlarm(predator);
    }

    /** Hurt: a wild one (or one hurt by a big predator) runs and sounds the alarm; a tamed one kicks back at the small stuff. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        boolean big = isBigPredator(attacker) || attacker instanceof IndominusRex;
        if (this.isTame() && !big) return;
        if (!this.isTame() && !big && this.getHealth() > this.getMaxHealth() * 0.5F && this.herdSize <= 1 && this.random.nextBoolean()) {
            return;                                                         // cornered and alone: it kicks back
        }
        this.setTarget(null);
        if (this.alarmCooldown <= 0 && !this.isTame()) this.raiseAlarm(attacker);
        else this.flee(attacker, 120);
    }

    // =========================================================================== the zig-zag sprint

    /** Running for its life: every few steps a sharp sideways cut, alternately left and right. */
    private void tickZigzag() {
        if (this.jinkTicks > 0) this.jinkTicks--;
        if (this.jinkCooldown > 0) {
            this.jinkCooldown--;
            return;
        }
        boolean running = this.getFleeFrom() != null || this.isFleeing() || this.isRetreating() || this.isSoundFleeing();
        if (!running || !IndominusConfig.hypsiZigzag() || !this.onGround() || this.isInWater() || this.isActionLocked()) return;
        Vec3 v = this.getDeltaMovement();
        double h = v.horizontalDistance();
        if (h < 0.06D) return;
        Vec3 dir = new Vec3(v.x / h, 0.0D, v.z / h);
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale(this.jinkSide);
        this.jinkSide = -this.jinkSide;
        double push = this.isBaby() ? 0.25D : 0.42D;
        Vec3 nv = new Vec3(v.x + side.x * push + dir.x * 0.1D, this.isBaby() ? 0.15D : 0.24D, v.z + side.z * push + dir.z * 0.1D);
        this.setDeltaMovement(nv);
        this.hasImpulse = true;
        float yaw = (float) (Mth.atan2(nv.z, nv.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.jinkTicks = 8;
        this.jinkCooldown = 7 + this.random.nextInt(7);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && this.jinkTicks > 0 && IndominusConfig.hypsiZigzag()
                && source.getDirectEntity() instanceof LivingEntity && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && this.random.nextFloat() < DODGE_CHANCE) {
            ModLog.debug("{} jinks - {}'s blow misses", ModLog.who(this), ModLog.who(source.getDirectEntity()));
            this.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.6F, 1.3F);
            return false;
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== fighting: the kick

    /** No drawn-out threat display: a quick hiss, then it kicks. */
    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    /** No roar: the honking call. */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            return;
        }
        super.playAction(action);
    }

    /** Its alarm at a frightening sound: the shrill alarm call. */
    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the honking contact call, or the shrill alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 30 + this.random.nextInt(30);
        if (this.isActionLocked()) {
            this.playSound(this.callSound(alarmCall), 1.4F, this.getVoicePitch());
            return;
        }
        this.calling = true;
        this.alarm = alarmCall;
        try {
            this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
        } finally {
            this.calling = false;
            this.alarm = false;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.guideTicks > 0 && --this.guideTicks == 0 && this.guideTarget != null) {
            this.guideTicks = 1;
            this.stopGuiding("tired");
        }
        this.tickHerd();
        this.tickZigzag();
    }

    /** Lookout duty: now and then it stretches its neck up and looks round. */
    public boolean wantsToLookAround() {
        if (this.lookoutCooldown > 0) return false;
        this.lookoutCooldown = 60 + this.random.nextInt(80);
        return true;
    }

    /** Active by day, and at dusk and dawn; it sleeps at night - all but the herd's lookout, which keeps watch. */
    @Override
    public boolean isRestTime() {
        if (this.isLookout() || this.isGuiding()) return false;
        long time = this.level().getDayTime() % 24000L;
        return time > 6000L && time < 7000L || this.level().isNight();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.hypsiNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.hypsiMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.hypsiAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.hypsiArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Hypsilophodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.HYPSILOPHODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Hypsilophodon baby = ModEntities.HYPSILOPHODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Hypsilophodon h && this.random.nextBoolean() ? h.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkHypsilophodonSpawnRules(EntityType<Hypsilophodon> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                       net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.guideTarget != null && this.guideTicks > 0) {
            tag.putLong("GuideTarget", this.guideTarget.asLong());
            tag.putString("GuideKind", this.guideKind);
            tag.putInt("GuideTicks", this.guideTicks);
        }
        tag.putInt("ForageCooldown", this.forageCooldown);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.guideTarget = tag.contains("GuideTarget") ? BlockPos.of(tag.getLong("GuideTarget")) : null;
        this.guideKind = tag.getString("GuideKind");
        this.guideTicks = tag.getInt("GuideTicks");
        if (tag.contains("ForageCooldown")) this.forageCooldown = tag.getInt("ForageCooldown");
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.HYPSI_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.HYPSI_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.HYPSI_CALL.get() : ModSounds.HYPSI_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.HYPSI_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.HYPSI_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case SCRATCH -> this.stepType().getHitSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.HYPSI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.4F;
            case CHIRP, ALERT_SNAP -> this.calling ? 1.5F : 0.7F;
            case HISS, SNARL, STARTLE -> 0.9F;
            case SCRATCH -> 0.5F;
            default -> super.volumeFor(action) * 0.35F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        return this.getTarget() != null ? ModSounds.HYPSI_THREAT.get() : ModSounds.HYPSI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HYPSI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HYPSI_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.45F : 0.8F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the step sound of whatever block it runs over, quiet

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.GRASS;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (1.2F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.06F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }
}
