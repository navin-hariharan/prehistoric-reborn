package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.CompyShadowGoal;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Compsognathus longipes - the "compy": a chicken-sized theropod of the Late Jurassic lagoon islands of Bavaria and
 * southern France, about a metre long, most of it neck and tail, built to run. Built on the shared small-pet code
 * ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>Brave in a pack, timid alone</b> (The Lost World): a lone compy or a pair runs from you, peering at you from
 *       a safe distance. Three or more are bold: a scout comes up close, cocks its head, chirps; the rest trail you at
 *       a distance - and once you are hurt (half health), asleep or stuck, or once the pack is big, they swarm you
 *       (Dieter Stark). Hurt one of them and the whole pack comes for you.</li>
 *   <li><b>The beach</b> (Cathy Bowman): feed a wild one from your hand and it calls - the rest of the pack comes
 *       running and begs around your feet. Keep the food in your hand with four of them about and they start nipping.</li>
 *   <li><b>Swarm attacks</b>: quick nips and hops back out of reach, little leaps at your legs; each one biting the
 *       same target makes the others bolder (+25% damage each, up to double).</li>
 *   <li><b>A mildly venomous bite</b> (the novels' procompsognathids, Camp Cretaceous' "trace amounts of venom"): a
 *       bitten creature is slowed; bitten again and again it is left weak and dizzy - easy prey for the pack.</li>
 *   <li><b>A scavenger</b>: it eats meat and rotten flesh lying around, gathers at a big predator's kill to pick at the
 *       carcass once it can, and snaps up insects in the grass; it hunts silverfish, endermites, rabbits and chicks.</li>
 *   <li><b>A magpie</b> (Dominion, Camp Cretaceous): wild ones steal shiny things left lying about - nuggets, ingots,
 *       gems, compasses, clocks - and run off with them (kill it, or tame it, to get them back).</li>
 *   <li><b>Fear of the big ones</b> (Jurassic Park III): a big predator close by sends the pack fleeing with an alarm
 *       chirp.</li>
 *   <li><b>As a pet</b>: tame it with raw chicken or rabbit (about 1 in 3; other meat and fish less often, cooked
 *       meat rarely; rotten flesh it eats but it won't win it over). A tamed compy is a tiny, quick companion: it
 *       <i>fetches</i> dropped items (loot, anything lying around) and brings them to you, it is a <i>sentinel</i> -
 *       a hostile mob or a hunting dinosaur coming for you gets an alarm chirp, a warning on your screen, and glows
 *       for a few seconds - and a <i>pack</i> of tamed compys harasses whatever you fight, all of them at once.</li>
 * </ul>
 * Four colour schemes: Lost World (the film's green with dark stripes and a yellow belly), Solnhofen, Canjuers and
 * Russet; a hatchling takes a parent's.
 */
public class Compsognathus extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.3 blocks up, about a metre (1.2 blocks) from snout to tail tip - a real compy. */
    public static final float COMPY_MODEL_SCALE = 0.11F;
    /** The colour schemes, by variant id (textures/entity/compsognathus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"lost_world", "solnhofen", "canjuers", "russet"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/compsognathus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/compsognathus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: small prey whole (raw chicken, rabbit) is its favourite - it tames it best (1 in 3), and a
     * tamed pair fed it breeds; other raw meat, fish and bugs (spider eyes) less often; cooked meat rarely; rotten flesh
     * (carrion) it eats gladly but never takes it as a sign of friendship.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.CHICKEN, Items.RABBIT)
            .food(0.15F, 2.5F, Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.SPIDER_EYE)
            .food(0.07F, 2.0F, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_BEEF, Items.COOKED_PORKCHOP,
                    Items.COOKED_MUTTON, Items.COOKED_COD, Items.COOKED_SALMON)
            .treat(1.5F, Items.ROTTEN_FLESH)
            .build();

    /** What a magpie of a compy steals (wild) - shiny things. */
    private static final Set<Item> SHINY = Set.of(Items.GOLD_NUGGET, Items.IRON_NUGGET, Items.GOLD_INGOT, Items.IRON_INGOT,
            Items.COPPER_INGOT, Items.RAW_GOLD, Items.DIAMOND, Items.EMERALD, Items.AMETHYST_SHARD, Items.QUARTZ,
            Items.LAPIS_LAZULI, Items.COMPASS, Items.RECOVERY_COMPASS, Items.CLOCK, Items.SPYGLASS, Items.GOLDEN_APPLE,
            Items.NETHERITE_SCRAP, Items.ECHO_SHARD, Items.PRISMARINE_CRYSTALS);

    /** How far the pack's calls carry; how close packmates must be to count toward its courage. */
    public static final double PACK_RANGE = 16.0D;
    /** A pack this big is bold (follows you, attacks the weak); this big it attacks whatever it likes. */
    public static final int BOLD_PACK = 3;
    public static final int SWARM_PACK = 6;

    private int packSize = 1;
    private int packCheck;
    // ---- following a player about (the bold pack), begging (fed by hand)
    @Nullable
    private Player shadowing;
    private int shadowTicks;
    private boolean begging;
    // ---- swarming a target
    @Nullable
    private LivingEntity swarmTarget;
    private int swarmTicks;
    // ---- cooldowns
    private int pounceCooldown = 40;
    private int snapCooldown = 200;
    private int snapChew;
    private int warnCooldown = 60;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int scavengeCooldown = 100;
    /** Playing the ROAR action as a call (soundFor picks the call / alarm over the threat). */
    private boolean calling;
    private boolean alarm;

    public Compsognathus(EntityType<? extends Compsognathus> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the little head on the long neck, the very long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.7F, 2.6F);
        this.placePart("neck", 2.3F, 2.4F);
        this.placePart("tail_base", -2.2F, 2.1F);
        this.placePart("tail_mid", -4.3F, 1.95F);
        this.placePart("tail_tip", -6.6F, 1.75F);
    }

    public static AttributeSupplier.Builder createCompsognathusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 1.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it never lies in wait; it keeps the shared eat goal (a scavenger: meat on the ground, kills it can reach)
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.addPetGoals();                                             // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(5, new CompyShadowGoal(this));        // trailing / begging round a player (wild pack)
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 12.0D, 16));  // fetching (tamed), stealing shiny things (wild)
        this.goalSelector.addGoal(9, new PetPackGoal(this, 10.0D));     // the wild pack keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Compsognathus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + " (pack of " + this.packSize + ")";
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
        return COMPY_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Tiny and nimble: it darts and jinks, turning on the spot. */
    @Override
    public float turnAgility() {
        return 2.5F;
    }

    /** A tiny companion keeps close: it trots after you once you are 6 blocks off and stops at your heels. */
    @Override
    public double followStartDistance() {
        return 6.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.0D;
    }

    /** Wild: how many adults are in its pack (itself included). */
    public int getPackSize() {
        return this.packSize;
    }

    /** Three or more: a bold pack. */
    public boolean isBold() {
        return this.packSize >= BOLD_PACK;
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.compyTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.TEAR;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.COMPY_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.shadowing = null;
        this.begging = false;
        this.swarmTarget = null;
        this.swarmTicks = 0;
    }

    /** The beach (The Lost World): a wild one fed by hand calls - and the pack comes running to beg. */
    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (!wasWild || this.isTame() || this.isBaby()) return;
        this.call(false);
        int come = 0;
        this.beg(player);
        for (Compsognathus mate : this.packmates(Compsognathus.class, 24.0D)) {
            if (mate.isBaby() || mate.getTarget() != null) continue;
            mate.beg(player);
            come++;
        }
        ModLog.debug("{} fed by {} - calls, {} more come to beg", ModLog.who(this), player.getName().getString(), come);
    }

    /** Trails {@code player} round, begging (close in) for a while. */
    public void beg(Player player) {
        this.shadowing = player;
        this.shadowTicks = Math.max(this.shadowTicks, 400);
        this.begging = true;
    }

    @Nullable
    public Player getShadowing() {
        return this.shadowTicks > 0 && this.shadowing != null && this.shadowing.isAlive() ? this.shadowing : null;
    }

    public boolean isBegging() {
        return this.begging && this.getShadowing() != null;
    }

    /** The one of the pack nearest the player it trails comes up close (the scout); the others hang back. */
    public boolean isScout() {
        Player p = this.getShadowing();
        if (p == null) return false;
        double mine = this.distanceToSqr(p);
        for (Compsognathus mate : this.packmates(Compsognathus.class, PACK_RANGE)) {
            if (mate.getShadowing() == p && mate.distanceToSqr(p) < mine) return false;
        }
        return true;
    }

    // ---- fetching (tamed) and stealing (wild)

    /** Tamed and following: anything lying around (dropped loot) - but food it eats if it is hungry. */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        if (!IndominusConfig.compyFetch() || !this.isFollowing()) return false;      // (left to wander, it leaves things be)
        return !(this.isFood(item.getItem()) && (this.isHungry() || this.needsHealing()));
    }

    /** Wild: shiny things. */
    @Override
    public boolean wildTakes(ItemEntity item) {
        return IndominusConfig.compyHoarding() && !this.isBaby() && SHINY.contains(item.getItem().getItem());
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame() && this.isFood(stack)) {
            this.eatHeld();
            return;
        }
        if (!this.isTame()) {
            // the magpie: off it goes with its prize, chirping
            this.playAction(IndominusAction.CHIRP);
            Player p = this.level().getNearestPlayer(this, 10.0D);
            if (p != null && !p.isCreative()) this.flee(p, 80);
        }
    }

    // =========================================================================== the companion abilities (tamed)

    /** The sentinel: something hostile coming for its owner gets an alarm chirp, a warning and a glow. */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.warnCooldown > 0) this.warnCooldown--;
        if (this.warnCooldown > 0 || (this.tickCount + this.getId()) % 20 != 0 || !IndominusConfig.compySentinel()) return;
        if (this.isSleeping()) return;
        Mob threat = null;
        double best = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                m -> m.isAlive() && !m.hasEffect(MobEffects.GLOWING) && !this.isFriend(m) && !this.trusts(m))) {
            boolean hostile = m instanceof Enemy || m instanceof IndominusRex rex && !rex.isBaby() && rex.getTarget() == owner;
            if (!hostile) continue;
            double d = m.distanceToSqr(owner);
            boolean coming = m.getTarget() == owner || d < 10.0D * 10.0D;
            if (!coming || d >= best || !this.hasLineOfSight(m) && !owner.hasLineOfSight(m)) continue;
            best = d;
            threat = m;
        }
        if (threat == null) return;
        this.warn(owner, threat);
    }

    private void warn(LivingEntity owner, Mob threat) {
        this.warnCooldown = 200;
        for (Compsognathus mate : this.packmates(Compsognathus.class, 32.0D)) mate.warnCooldown = Math.max(mate.warnCooldown, 120);
        threat.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false), this);
        if (!this.isActionLocked()) this.turnBodyToward(threat.getX(), threat.getZ(), 90.0F);
        this.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        this.call(true);
        if (owner instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.compsognathus.warning", this.getDisplayName(),
                    threat.getDisplayName()), true);
        }
        ModLog.debug("{} warns {} of {}", ModLog.who(this), owner.getName().getString(), ModLog.who(threat));
    }

    /** The harassing pack: every tamed compy of the owner nearby joins in on its owner's fight. */
    @Override
    public void defend(LivingEntity target) {
        boolean fresh = this.getDefendTarget() != target;
        super.defend(target);
        if (!fresh || this.isSitting()) return;
        for (Compsognathus mate : this.packmates(Compsognathus.class, 24.0D)) {
            if (mate.getDefendTarget() != target && !mate.isSitting() && !mate.isBaby()) mate.defend(target);
        }
    }

    // =========================================================================== prey, swarming, the pack's courage

    /** Small things, whole: silverfish, endermites, rabbits, chicks. */
    public static boolean isSmallPrey(LivingEntity e) {
        return e instanceof Silverfish || e instanceof Endermite || e instanceof Rabbit || e instanceof Chicken c && c.isBaby();
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !(this.wantsFood() || this.needsHealing())) return false;
        return isSmallPrey(entity);
    }

    @Override
    protected boolean extraHuntable(LivingEntity e) {
        if (this.swarmTarget == e && this.swarmTicks > 0) return true;
        return this.isPrey(e);
    }

    /** Join the pack's attack on {@code target}. */
    public void swarm(LivingEntity target, int ticks) {
        if (this.isTame() || this.isBaby() || target == this || this.isFriend(target)) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        this.swarmTarget = target;
        this.swarmTicks = Math.max(this.swarmTicks, ticks);
        this.begging = false;
        if (this.getTarget() != target && this.getFleeFrom() == null && !this.isRetreating()) {
            if (this.isSleeping()) this.wakeUp();
            this.setTarget(target);
        }
    }

    /** The whole pack within {@link #PACK_RANGE} goes for {@code target}. */
    public void swarmPack(LivingEntity target, int ticks) {
        if (this.swarmTarget != target) this.call(false);
        this.swarm(target, ticks);
        for (Compsognathus mate : this.packmates(Compsognathus.class, PACK_RANGE)) mate.swarm(target, ticks);
    }

    /**
     * Easy prey: badly hurt, asleep, stuck in powder snow - or anything at all for a big enough pack ([aggression]
     * smallCarnivorePackSize / smallCarnivoreHurtFraction; with carnivoresAttackPlayers off, half health or a pack of 6).
     */
    private boolean looksWeak(Player p) {
        if (p.isInPowderSnow) return true;
        if (IndominusConfig.carnivoresAttackPlayers()) return IndominusRex.smallHunterMayAttack(p, this.packSize);
        return p.getHealth() <= p.getMaxHealth() * 0.5F || p.isSleeping() || this.packSize >= SWARM_PACK;
    }

    /** Something hurt it: a bold pack swarms the attacker, a lone one bolts; from a big predator the pack runs. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (this.isTame()) {
            for (Compsognathus mate : this.packmates(Compsognathus.class, 16.0D)) {
                if (!mate.isSitting() && !mate.isBaby() && !isBigPredator(attacker)) mate.defend(attacker);
            }
            return;
        }
        if (isBigPredator(attacker)) {
            this.packFlees(attacker, 120);
            return;
        }
        if (this.isBold() && !this.isBaby() && (!(attacker instanceof Player) || IndominusConfig.compyAttackPlayers())) {
            this.swarmPack(attacker, 600);                              // you tased one (Dieter Stark): the pack remembers
        } else {
            this.setTarget(null);
            this.flee(attacker, 100);
            this.call(true);
        }
    }

    private void packFlees(LivingEntity from, int ticks) {
        this.call(true);
        if (!this.isTame()) this.flee(from, ticks);
        for (Compsognathus mate : this.packmates(Compsognathus.class, PACK_RANGE)) {
            if (!mate.isTame()) mate.flee(from, ticks);
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
        }
    }

    /** Twice a second: what does the wild pack make of the nearest player? */
    private void tickPack() {
        if (--this.packCheck <= 0) {
            this.packCheck = 20;
            int n = 1;
            for (Compsognathus mate : this.packmates(Compsognathus.class, PACK_RANGE)) if (!mate.isBaby()) n++;
            this.packSize = n;
        }
        if (this.shadowTicks > 0 && --this.shadowTicks == 0) {
            this.shadowing = null;
            this.begging = false;
        }
        if (this.swarmTicks > 0 && --this.swarmTicks == 0) {
            if (this.getTarget() == this.swarmTarget && !this.isAngryAt(this.swarmTarget)) this.setTarget(null);
            this.swarmTarget = null;
        }
        if (this.isTame() || this.isBaby() || this.tickCount % 10 != 0 || this.getTarget() != null || this.getFleeFrom() != null) return;
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 16.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        if (this.isBegging() && p == this.shadowing) {
            // four or more begging round someone who still holds the food out: they start helping themselves
            int beggars = 1;
            for (Compsognathus mate : this.packmates(Compsognathus.class, 8.0D)) if (mate.isBegging() && mate.shadowing == p) beggars++;
            boolean holdsFood = this.isFood(p.getMainHandItem()) || this.isFood(p.getOffhandItem());
            if (beggars >= 4 && holdsFood && IndominusConfig.compyAttackPlayers() && this.random.nextInt(8) == 0) {
                ModLog.info("{} and its pack mob {} for the food", ModLog.who(this), p.getName().getString());
                this.swarmPack(p, 200);
            }
            return;
        }
        if (!this.isBold() && IndominusConfig.compyAttackPlayers() && IndominusConfig.carnivoresAttackPlayers() && this.looksWeak(p)
                && d < 12.0D && this.canAttack(p)) {
            ModLog.info("{} (pack of {}) sees {} is easy prey - SWARM", ModLog.who(this), this.packSize, p.getName().getString());
            this.swarmPack(p, 600);                                 // even a lone one goes for a player hurt / asleep
            return;
        }
        if (!this.isBold()) {
            // alone or a pair: cautious - it runs if you come close, and watches you from a distance
            Vec3 v = p.getDeltaMovement();
            Vec3 to = this.position().subtract(p.position());
            boolean rushing = v.horizontalDistanceSqr() > 0.02D && v.x * to.x + v.z * to.z > 0.0D;
            if (d < 5.0D || rushing && d < 9.0D) {
                if (this.getFleeFrom() == null) this.playAction(IndominusAction.STARTLE);
                this.flee(p, 60);
            } else if (d < 12.0D && !this.isPeering() && this.random.nextInt(4) == 0) {
                this.peerAt(p, 40 + this.random.nextInt(40));
            }
            return;
        }
        // a bold pack: trail the player - and go for the weak
        this.shadowing = p;
        this.shadowTicks = Math.max(this.shadowTicks, 200);
        if (IndominusConfig.compyAttackPlayers() && this.looksWeak(p) && d < 12.0D && this.canAttack(p)) {   // (not on Peaceful)
            ModLog.info("{} (pack of {}) sees {} is easy prey - SWARM", ModLog.who(this), this.packSize, p.getName().getString());
            this.swarmPack(p, 600);
        }
    }

    /** Every second: a big predator close by? The alarm - and the pack runs. Hungry: off to pick at a kill. */
    private void tickWatch() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.scavengeCooldown > 0) this.scavengeCooldown--;
        if (this.tickCount % 20 != 0 || this.isBaby() || this.isSleeping()) return;
        if (this.alarmCooldown <= 0) {
            IndominusRex rex = this.bigPredatorInSight(12.0D);
            if (rex != null && (rex.getTarget() == this || this.distanceToSqr(rex) < 8.0D * 8.0D || rex.getTarget() != null)) {
                ModLog.debug("{} spots {} - alarm, the pack runs", ModLog.who(this), ModLog.who(rex));
                this.alarmCooldown = 200;
                this.packFlees(rex, 120);
                return;
            }
        }
        // the scavenger: a big predator's kill nearby, and it's hungry - it goes to pick at the carcass
        if (this.scavengeCooldown <= 0 && this.getKillSpot() == null && (this.wantsFood() || this.needsHealing())
                && this.getTarget() == null && !this.isSitting()) {
            this.scavengeCooldown = 200;
            for (IndominusRex rex : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(32.0D, 8.0D, 32.0D),
                    r -> !(r instanceof SmallPetDinosaur) && r.getKillSpot() != null)) {
                Vec3 kill = rex.getKillSpot();
                if (kill != null && rex.position().distanceToSqr(kill) > 6.0D * 6.0D) {      // (once the big one has moved off it)
                    ModLog.debug("{} goes to scavenge {}'s kill", ModLog.who(this), ModLog.who(rex));
                    this.scavengeAt(kill);
                    break;
                }
            }
        }
    }

    /** Hungry and idle in the grass: it darts its head down after insects (a snack). */
    private void tickInsects() {
        if (this.snapCooldown > 0) this.snapCooldown--;
        if (this.snapChew > 0 && --this.snapChew == 0) {
            this.playAction(IndominusAction.CHEW);
            this.onAte();
        }
        if (this.snapCooldown > 0 || !this.isHungry() || this.getTarget() != null || this.isActionLocked() || this.isSitting()
                || this.getBehaviourState() != IndominusState.IDLE || !this.onGround() || this.random.nextInt(5) != 0) return;
        BlockState under = this.level().getBlockState(this.blockPosition().below());
        BlockState at = this.level().getBlockState(this.blockPosition());
        if (!under.is(net.minecraft.tags.BlockTags.DIRT) && !at.is(net.minecraft.tags.BlockTags.REPLACEABLE_BY_TREES)) return;
        this.snapCooldown = 160 + this.random.nextInt(200);
        this.getNavigation().stop();
        float yaw = (this.yBodyRot + (this.random.nextFloat() - 0.5F) * 60.0F) * Mth.DEG_TO_RAD;
        this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(yaw) * 0.12D, 0.25D, Mth.cos(yaw) * 0.12D));
        this.hasImpulse = true;
        this.playAction(IndominusAction.BITE);
        this.snapChew = 10;
        ModLog.debug("{} snaps at an insect", ModLog.who(this));
    }

    // =========================================================================== fighting: nips, hops, pounces, venom

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        // the little leap at your legs
        if (this.pounceCooldown <= 0 && sees && this.onGround() && !this.isBaby() && dist > 1.0D && dist < 3.0D
                && this.random.nextInt(3) == 0) {
            this.pounce(target);
            return true;
        }
        return false;
    }

    private void pounce(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.45D, 4.0D, 8.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 1.05D, 0.12D, 0.5D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.pounceCooldown = 50 + this.random.nextInt(50);
        ModLog.debug("{} leaps at {}", ModLog.who(this), ModLog.who(target));
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE) {
            if (target != null && target.isAlive() && this.canBite(target)) this.nip(target, 1.0F);
            return;
        }
        if (action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 0.9D + target.getBbWidth()) this.nip(target, 1.2F);
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A nip: bolder with every packmate biting the same target, maybe venom, then a hop back out of reach. */
    private void nip(LivingEntity target, float mul) {
        int others = this.level().getEntitiesOfClass(Compsognathus.class, target.getBoundingBox().inflate(2.5D),
                c -> c != this && c.isAlive() && c.getTarget() == target).size();
        float m = mul * (1.0F + 0.25F * Math.min(4, others));
        this.hurtOne(target, m, 0.05F);
        boolean landed = target.getLastHurtByMob() == this && target.getLastHurtByMobTimestamp() == target.tickCount;
        if (!landed) return;
        if (target.isAlive()) {
            this.venom(target);
        } else if (isSmallPrey(target)) {
            this.snapChew = 6;                                         // swallowed whole
        }
        if (this.onGround()) {
            Vec3 away = this.position().subtract(target.position());
            away = away.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(away.x, 0.0D, away.z).normalize();
            this.setDeltaMovement(away.x * 0.3D, 0.26D, away.z * 0.3D);
            this.hasImpulse = true;
        }
    }

    /** The mild venom: slowed; bitten again and again, weak and dizzy. */
    private void venom(LivingEntity target) {
        if (!IndominusConfig.compyVenom() || this.random.nextFloat() > 0.4F) return;
        MobEffectInstance cur = target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        int amp = cur == null ? 0 : Math.min(2, cur.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, amp), this);
        if (amp >= 2) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0), this);
        }
    }

    /** No long roar from a compy: a quick rallying call (and the pack comes). */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            this.afterRoar();
            return;
        }
        super.playAction(action);
    }

    /** No drawn-out threat display before it goes in: the pack just comes. */
    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    /** The scout's call rallies the pack onto what it is after. */
    @Override
    protected void afterRoar() {
        LivingEntity t = this.getTarget();
        if (t != null && !this.isTame() && this.isBold() && (!(t instanceof Player) || IndominusConfig.compyAttackPlayers())) {
            for (Compsognathus mate : this.packmates(Compsognathus.class, 24.0D)) mate.swarm(t, 400);
        }
    }

    /** Its alarm at a frightening sound (SoundFrightGoal): the alarm call. */
    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the contact / rally call, or the shrill alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 40 + this.random.nextInt(40);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.COMPY_ALARM.get() : ModSounds.COMPY_CALL.get(), 1.4F, this.getVoicePitch());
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
        if (this.pounceCooldown > 0) this.pounceCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        this.tickPack();
        this.tickWatch();
        this.tickInsects();
    }

    /** Active by day; it rests in the heat of the day and sleeps at night. */
    @Override
    public boolean isRestTime() {
        long time = this.level().getDayTime() % 24000L;
        return time > 5500L && time < 7000L || this.level().isNight();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.compyAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.compyNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.compyMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.compyAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.compyArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Compsognathus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.COMPSOGNATHUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Compsognathus baby = ModEntities.COMPSOGNATHUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Compsognathus c && this.random.nextBoolean() ? c.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkCompsognathusSpawnRules(EntityType<Compsognathus> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                       net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.COMPY_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.COMPY_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.COMPY_CALL.get() : ModSounds.COMPY_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.COMPY_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.COMPY_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.COMPY_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.4F;
            case CHIRP, ALERT_SNAP -> this.calling ? 1.4F : 0.7F;
            case HISS, SNARL, STARTLE -> 0.9F;
            default -> super.volumeFor(action) * 0.3F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        return this.getTarget() != null ? ModSounds.COMPY_THREAT.get() : ModSounds.COMPY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.COMPY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.COMPY_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 140;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.7F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.14F;
    }

    // ---- footsteps: the step sound of whatever block it scampers over, very quiet

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(net.minecraft.tags.BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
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
        return this.stepType().getPitch() * (1.3F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.03F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }
}
