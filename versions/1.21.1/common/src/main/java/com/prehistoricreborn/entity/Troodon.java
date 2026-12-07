package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.ai.TroodonBroodGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Troodon formosus (Stenonychosaurus) - the "wounding tooth" of the Late Cretaceous of North America (Alberta, Montana,
 * and the Arctic of Alaska): about 2.4 m long and 50 kg, long-legged, feathered, with the largest brain for its size of
 * any dinosaur, huge, forward-facing eyes (binocular, built for low light), a retractable sickle claw on each foot and
 * many small, coarsely serrated teeth. Clutches of paired eggs in dish-shaped nests, brooded - it seems - by the males.
 * Jurassic Park: The Game made it a venomous night hunter with glowing eyes that hunts in packs, bites and backs off
 * while the venom works; Jurassic World Evolution keeps the venom and the night (the Nocturnal trait); ARK's is a night
 * pack hunter whose bite knocks you out; The Isle's stacks its venom bite by bite. Built on the shared small-pet code
 * ({@link SmallPetDinosaur}):
 * <ul>
 *   <li><b>Nocturnal</b>: it hunts from dusk to dawn and sleeps through the day; its eyes catch the light (the glow
 *       layer, brighter the darker it is round it), and the dark hides little from them ({@link #sightRange}).</li>
 *   <li><b>The venomous bite</b>: every bite that lands slows the victim more; the third in a row paralyses it for a
 *       moment (and leaves it dizzy); then it is immune for a while. A wild one <i>bites and backs off</i>, circling
 *       out of reach while the venom works, then comes back in.</li>
 *   <li><b>A cunning pack hunter</b>: it creeps up low in the dark (unseen in the night it is hard to make out),
 *       clicking softly to its pack; players only under the small hunters' rule (a pack, or a hurt or sleeping player).</li>
 *   <li><b>Clever</b>: a wild one remembers a player who hurt it - and its pack learns it too: alone it won't take that
 *       player on again and keeps out of reach. It shies away from torchlight carried toward it. Taming is learning to
 *       trust: every meal from the same hand makes the next more likely to win it over.</li>
 *   <li><b>The brooding male</b>: the male (or a lone female) sits on the clutch of paired eggs - all day long, and
 *       now and then at night - hissing at anything that comes close; brooded eggs hatch sooner.</li>
 *   <li><b>As a pet</b> (raw rabbit, chicken or cod; other meat, fish and eggs less often): a <b>night watcher</b> - in
 *       the dark near it you see with its eyes (Night Vision), and the monsters it spots in the dark round you are
 *       marked (they glow); it defends you with its venomous bite.</li>
 * </ul>
 * Four colour schemes: Evolution (the Jurassic World games' scaly look), Dinosaur Park, Prince Creek (the Arctic
 * troodontids) and Dusk; a hatchling takes a parent's.
 */
public class Troodon extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.77 blocks up, ~2.4 blocks from snout to tail tip, the head ~1.15 blocks up. */
    public static final float TROODON_MODEL_SCALE = 0.27F;
    /** The colour schemes, by variant id (textures/entity/troodon/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"evolution", "dinosaur_park", "prince_creek", "dusk"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/troodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/troodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The film skin (Evolution) is scaly: no feather coat on the model. */
    public static boolean feathered(int variant) {
        return variant != 0;
    }

    /**
     * Feeding preferences: small prey is its favourite - raw rabbit, chicken and cod tame it best and get a tamed pair
     * breeding; other raw meat, fish, eggs (an egg thief) and bugs less often; cooked meat rarely; berries it nibbles
     * (an omnivore, maybe) but they never win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.25F, 3.0F, Items.RABBIT, Items.CHICKEN, Items.COD)
            .food(0.12F, 2.5F, Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.SALMON, Items.TROPICAL_FISH, Items.EGG, Items.SPIDER_EYE)
            .food(0.05F, 2.0F, Items.COOKED_RABBIT, Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKED_BEEF, Items.COOKED_PORKCHOP,
                    Items.COOKED_MUTTON, Items.COOKED_SALMON)
            .treat(1.0F, Items.SWEET_BERRIES, Items.GLOW_BERRIES)
            .build();

    /** Its own kind within this range count as its pack (the small-hunter rule). */
    public static final double PACK_RANGE = 16.0D;
    /** How far the night watcher looks for monsters in the dark round its owner, and how close it keeps its owner's eyes. */
    public static final double WATCH_RANGE = 24.0D;
    public static final double NIGHT_EYES_RANGE = 16.0D;
    /** Block light at or under this: "in the dark" for the night watcher. */
    public static final int DARK = 7;
    /** The bites before the venom paralyses; how long the victim is immune after (ticks). */
    public static final int VENOM_STACKS = 3;
    public static final int VENOM_IMMUNE_TICKS = 200;
    private static final String VENOM_IMMUNE_TAG = "prehistoricreborn:troodon_venom_immune";
    /** The players a wild one remembers (who hurt it or its pack): at most this many. */
    private static final int MEMORY = 8;
    /** How much each meal from the same hand adds to the chance to tame it, and the cap. */
    private static final float TRUST_STEP = 0.07F;
    private static final float TRUST_MAX = 0.35F;

    private int groupNear = 1;
    private int packCheck;
    // ---- bite and back off
    @Nullable
    private LivingEntity venomQuarry;
    private int backOffTicks;
    // ---- the night watcher
    private int watchCooldown = 40;
    // ---- memory: players who hurt it (or its pack)
    private final List<UUID> wary = new ArrayList<>();
    // ---- trust: who fed it, how many times
    @Nullable
    private UUID feeder;
    private int feeds;
    // ---- cooldowns, brooding
    private int alarmCooldown = 40;
    private int callCooldown;
    private int clickCooldown = 100;
    private int shyCooldown;
    private boolean brooding;

    public Troodon(EntityType<? extends Troodon> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        // the big-eyed head on its S-curved neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.1F, 2.55F);
        this.placePart("neck", 1.9F, 2.35F);
        this.placePart("tail_base", -2.0F, 2.1F);
        this.placePart("tail_mid", -3.4F, 2.0F);
        this.placePart("tail_tip", -4.7F, 1.9F);
    }

    public static AttributeSupplier.Builder createTroodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.37D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.JUMP_STRENGTH, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 6.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // it never lies in wait for big game; it broods its own clutch (TroodonBroodGoal) instead of the shared tending
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusTendNestGoal);
        this.addPetGoals();                                             // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(3, new TroodonBroodGoal(this));       // the brooding male on the clutch
        this.goalSelector.addGoal(9, new PetPackGoal(this, 12.0D));     // the wild pack keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Troodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.brooding) return name + " (brooding)";
        if (this.isBackingOff()) return name + " (backing off - the venom works)";
        return this.isTame() ? name + " (tamed)" : name + " (pack of " + this.groupNear + ")";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        if (biome.is(net.minecraft.tags.BiomeTags.SPAWNS_SNOW_FOXES) || biome.value().coldEnoughToSnow(this.blockPosition())) {
            this.setVariantId(this.random.nextInt(3) == 0 ? this.random.nextInt(VARIANT_NAMES.length) : 2);   // mostly the Arctic coat
            return;
        }
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return TROODON_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public float turnAgility() {
        return 1.8F;
    }

    @Override
    public double followStartDistance() {
        return 8.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    /** It carries prey in its jaws (the model's jaw-hold pose). */
    @Override
    public boolean holdsInJaws() {
        return true;
    }

    /** It creeps up on its quarry low to the ground. */
    @Override
    public boolean stalksLow() {
        return true;
    }

    /** The adults of its kind about, itself included (the wild pack - counted every second). */
    public int groupSize() {
        return this.groupNear;
    }

    // =========================================================================== nocturnal: the eyes and the clock

    /** A night hunter: it sleeps through the day (unless it is brooding its clutch). */
    @Override
    public boolean isRestTime() {
        if (!IndominusConfig.troodonNocturnal()) return super.isRestTime();
        if (this.brooding) return false;
        return !this.level().isNight();
    }

    /** Huge eyes for low light: the dark hides a creature from it far less than from the others. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        if (!IndominusConfig.troodonNocturnal()) return range;
        int light = this.level().getMaxLocalRawBrightness(e.blockPosition());
        double normal = 0.55D + 0.45D * light / 15.0D;
        double night = 0.92D + 0.08D * light / 15.0D;
        return range * night / normal;
    }

    /** Is it dark where it is (client and server: for the eye-shine and the watcher)? 0 = full light .. 1 = pitch dark. */
    public float darkness() {
        BlockPos p = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
        int light = this.level().getMaxLocalRawBrightness(p);
        return Mth.clamp((12.0F - light) / 10.0F, 0.0F, 1.0F);
    }

    // =========================================================================== brooding (TroodonBroodGoal)

    public boolean isBrooding() {
        return this.brooding;
    }

    public void setBrooding(boolean brooding) {
        this.brooding = brooding;
    }

    /** The brooder of a clutch: a male - or a female with no male of its kind about. */
    public boolean broods() {
        if (this.isBaby() || !IndominusConfig.troodonBrooding()) return false;
        if (!this.isFemale()) return true;
        return this.level().getEntitiesOfClass(Troodon.class, this.getBoundingBox().inflate(24.0D),
                t -> t != this && t.isAlive() && !t.isBaby() && !t.isFemale() && this.sameSide(t) && this.isSameSpecies(t)).isEmpty();
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.troodonTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.TEAR;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.TROODON_MATE_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.wary.clear();
        this.venomQuarry = null;
        this.backOffTicks = 0;
        this.feeds = 0;
    }

    /**
     * A quick learner: every meal from the same hand that did not win it over makes the next one likelier to (up to
     * +35%): the chance is taken here, on top of the food's own chance rolled by the shared code.
     */
    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (!wasWild || this.isTame() || !this.tamingEnabled() || value.tameChance() <= 0.0F) return;
        if (!player.getUUID().equals(this.feeder)) {
            this.feeder = player.getUUID();
            this.feeds = 0;
        }
        this.wary.remove(player.getUUID());                                 // fed by hand: it forgives
        float extra = Math.min(TRUST_MAX, this.feeds * TRUST_STEP);
        this.feeds++;
        if (extra > 0.0F && this.random.nextFloat() < extra && !com.prehistoricreborn.platform.Services.PLATFORM.onAnimalTame(this, player)) {
            ModLog.info("{} learns to trust {} (meal {})", ModLog.who(this), player.getName().getString(), this.feeds);
            this.tame(player);
        }
    }

    // =========================================================================== the night watcher (tamed)

    /**
     * In the dark near its owner: the owner sees with its eyes (Night Vision while within 16 blocks of it), and the
     * monsters it spots in the dark round them are marked - a soft click, a line on the screen, a glow for a while.
     */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.watchCooldown > 0) this.watchCooldown--;
        if (!IndominusConfig.troodonNightWatcher() || this.isSleeping() || (this.tickCount + this.getId()) % 20 != 0) return;
        boolean dark = this.level().getMaxLocalRawBrightness(owner.blockPosition()) <= DARK || this.darkness() > 0.6F;
        if (!dark) return;
        if (this.distanceToSqr(owner) < NIGHT_EYES_RANGE * NIGHT_EYES_RANGE) {
            MobEffectInstance cur = owner.getEffect(MobEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 260 && cur.getDuration() != -1) {
                owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true), this);
            }
        }
        if (this.watchCooldown > 0) return;
        List<Mob> spotted = new ArrayList<>();
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(WATCH_RANGE, 8.0D, WATCH_RANGE),
                m -> m.isAlive() && !m.hasEffect(MobEffects.GLOWING) && !this.isFriend(m) && !this.trusts(m))) {
            boolean hostile = m instanceof Enemy || m instanceof IndominusRex rex && !rex.isBaby() && !(rex instanceof SmallPetDinosaur)
                    && (rex.getTarget() == owner || rex.killsOnSight());
            if (!hostile) continue;
            if (this.level().getMaxLocalRawBrightness(m.blockPosition()) > DARK) continue;      // (only what hides in the dark)
            if (!this.hasLineOfSight(m) && !owner.hasLineOfSight(m)) continue;
            spotted.add(m);
        }
        if (spotted.isEmpty()) return;
        spotted.sort((a, b) -> Double.compare(a.distanceToSqr(owner), b.distanceToSqr(owner)));
        this.watchCooldown = 200;
        for (int i = 0; i < Math.min(3, spotted.size()); i++) {
            spotted.get(i).addEffect(new MobEffectInstance(MobEffects.GLOWING, 140, 0, false, false), this);
        }
        Mob first = spotted.get(0);
        this.getLookControl().setLookAt(first, 30.0F, 30.0F);
        this.click();
        if (owner instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.troodon.watch", this.getDisplayName(),
                    first.getDisplayName(), spotted.size()), true);
        }
        ModLog.debug("{} spots {} in the dark round {}", ModLog.who(this), spotted.size(), owner.getName().getString());
    }

    // =========================================================================== prey, players, memory

    /** Small prey (the food chain's size rule): rabbits, chickens, frogs, silverfish... and the smallest dinosaurs. */
    @Override
    public boolean isPrey(LivingEntity entity) {
        if (entity instanceof Silverfish || entity instanceof Endermite) return this.canHunt() && (this.wantsFood() || this.needsHealing());
        if (!super.isPrey(entity)) return false;
        return entity.getBbWidth() * entity.getBbHeight() <= this.getBbWidth() * this.getBbHeight() * 1.1F;
    }

    /** What it snaps up whole (no backing off for these). */
    public static boolean isSmallPrey(LivingEntity e) {
        return e instanceof Rabbit || e instanceof Chicken || e instanceof Frog || e instanceof Silverfish || e instanceof Endermite
                || e.getMaxHealth() <= 6.0F;
    }

    @Override
    protected boolean extraHuntable(LivingEntity e) {
        if (e == this.venomQuarry && !this.isTame()) return !this.isBackingOff();       // (circling while the venom works)
        return this.isPrey(e) || e instanceof Player p && this.goesForPlayer(p);
    }

    /** Remembers {@code p} (who hurt it or its pack)? */
    public boolean remembers(@Nullable LivingEntity e) {
        return e != null && this.wary.contains(e.getUUID());
    }

    private void remember(Player p) {
        if (this.wary.contains(p.getUUID())) return;
        if (this.wary.size() >= MEMORY) this.wary.remove(0);
        this.wary.add(p.getUUID());
    }

    /**
     * A wild adult and a player ([aggression] carnivoresAttackPlayers): the small hunters' rule - a pack takes on a
     * healthy player, a lone one only a hurt or sleeping one; a player it remembers counts one hunter less; a player
     * carrying a light toward it in the dark is left alone; never one holding out its favourite food.
     */
    private boolean goesForPlayer(Player p) {
        if (this.isTame() || this.isBaby() || !IndominusConfig.troodonAttackPlayers()) return false;
        if (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem())) return false;
        if (this.shiesFrom(p)) return false;
        int group = this.groupNear - (this.remembers(p) ? 1 : 0);
        return IndominusRex.smallHunterMayAttack(p, group);
    }

    /** A torch, lantern or the like in a player's hand, in the dark (it shies away: Jurassic Park: The Game's flare). */
    public boolean shiesFrom(Player p) {
        if (!IndominusConfig.troodonLightShy() || this.isTame()) return false;
        if (!holdsLight(p.getMainHandItem()) && !holdsLight(p.getOffhandItem())) return false;
        return this.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, this.blockPosition()) < 8 || this.level().isNight();
    }

    private static boolean holdsLight(ItemStack s) {
        return s.is(Items.TORCH) || s.is(Items.SOUL_TORCH) || s.is(Items.LANTERN) || s.is(Items.SOUL_LANTERN) || s.is(Items.REDSTONE_TORCH)
                || s.is(Items.GLOWSTONE) || s.is(Items.SHROOMLIGHT) || s.is(Items.JACK_O_LANTERN) || s.is(Items.CAMPFIRE)
                || s.is(Items.SEA_LANTERN) || s.is(Items.FIRE_CHARGE) || s.is(Items.FLINT_AND_STEEL);
    }

    /** Something hurt it: a tamed one's packmates help; a wild one (and its pack) remembers a player who did it. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (this.isTame()) {
            for (Troodon mate : this.packmates(Troodon.class, 16.0D)) {
                if (!mate.isSitting() && !mate.isBaby() && !isBigPredator(attacker)) mate.defend(attacker);
            }
            return;
        }
        if (attacker instanceof Player p && !p.isCreative()) {
            this.remember(p);
            for (Troodon mate : this.packmates(Troodon.class, PACK_RANGE)) if (!mate.isTame()) mate.remember(p);
            ModLog.debug("{} (and its pack) will remember {}", ModLog.who(this), p.getName().getString());
        }
        if (isBigPredator(attacker) || attacker instanceof Player p2 && !this.goesForPlayer(p2)) {
            this.setTarget(null);
            this.flee(attacker, 100);
            this.call(true);
            for (Troodon mate : this.packmates(Troodon.class, 12.0D)) if (!mate.isTame()) mate.flee(attacker, 80);
        }
    }

    // =========================================================================== the venom, bite and back off

    public boolean isBackingOff() {
        return this.backOffTicks > 0 && this.venomQuarry != null;
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        // the leap: a short pounce, sickle claws first, from a couple of blocks off
        if (!sees || this.isBaby() || !this.onGround() || this.isInWater() || dist < 1.5D || dist > 4.0D || this.random.nextInt(3) != 0
                || Math.abs(target.getY() - this.getY()) > 1.5D || !this.clearSight(target)) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double k = Mth.clamp(h, 1.5D, 4.0D) * 0.15D / Math.max(h, 0.1D);
        this.setDeltaMovement(dx * k, 0.32D, dz * k);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        return true;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE || action == IndominusAction.POUNCE) {
            if (target == null || !target.isAlive() || this.distanceTo(target) > 1.4D + target.getBbWidth()) return;
            this.hurtOne(target, action == IndominusAction.POUNCE ? 1.3F : 1.0F, 0.05F);
            boolean landed = target.getLastHurtByMob() == this && target.getLastHurtByMobTimestamp() == target.tickCount;
            if (!landed) return;
            if (!target.isAlive()) {
                if (isSmallPrey(target)) {
                    this.playAction(IndominusAction.SWALLOW);
                    this.onAte();
                }
                return;
            }
            boolean paralysed = this.envenom(target);
            if (!this.isTame() && !isSmallPrey(target) && IndominusConfig.troodonHitAndRun() && !paralysed) this.backOff(target);
            return;
        }
        super.resolveAttack(action, target);
    }

    /**
     * The venom: each bite that lands deepens the slowing (Slowness I, II, III); the bite after that paralyses - it
     * can hardly move or swing for a few seconds and the world swims (Nausea) - then the victim is immune for 10 s.
     * Returns true if this bite paralysed it.
     */
    public boolean envenom(LivingEntity target) {
        if (!IndominusConfig.troodonVenom()) return false;
        long now = this.level().getGameTime();
        CompoundTag pd = com.prehistoricreborn.platform.Services.PLATFORM.getPersistentData(target);
        boolean immune = pd.getLong(VENOM_IMMUNE_TAG) > now;
        MobEffectInstance cur = target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        int stacks = cur == null ? 0 : Math.min(VENOM_STACKS, cur.getAmplifier() + 1);
        if (stacks >= VENOM_STACKS && !immune) {
            int t = IndominusConfig.troodonParalysisTicks();
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 6, false, true), this);
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, t, 3, false, true), this);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t + 40, 1, false, true), this);
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, t + 60, 0, false, true), this);
            if (target instanceof Mob m) m.getNavigation().stop();
            pd.putLong(VENOM_IMMUNE_TAG, now + t + VENOM_IMMUNE_TICKS);
            ModLog.info("{} PARALYSES {} with its venom ({} ticks)", ModLog.who(this), ModLog.who(target), t);
            return true;
        }
        int amp = Math.min(immune ? 1 : VENOM_STACKS - 1, stacks);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, amp, false, true), this);
        return false;
    }

    /** Bite and back off (Jurassic Park: The Game): it skips out of reach and circles while the venom works. */
    private void backOff(LivingEntity target) {
        this.venomQuarry = target;
        this.backOffTicks = 30 + this.random.nextInt(20);
        if (this.getTarget() == target) this.setTarget(null);
        Vec3 away = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : away.normalize();
        if (this.onGround()) {
            this.setDeltaMovement(away.x * 0.35D, 0.3D, away.z * 0.35D);
            this.hasImpulse = true;
        }
        ModLog.debug("{} bites {} and backs off", ModLog.who(this), ModLog.who(target));
    }

    private void tickBackOff() {
        LivingEntity q = this.venomQuarry;
        if (q == null) return;
        if (!q.isAlive() || q.level() != this.level() || this.distanceToSqr(q) > 32.0D * 32.0D || this.isTame()
                || q instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.venomQuarry = null;
            this.backOffTicks = 0;
            return;
        }
        if (this.backOffTicks > 0) {
            this.backOffTicks--;
            // circle out of reach: a point 6 blocks off the quarry, round to the side
            if (this.backOffTicks % 10 == 0) {
                Vec3 off = this.position().subtract(q.position()).multiply(1.0D, 0.0D, 1.0D);
                off = off.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : off.normalize();
                Vec3 side = new Vec3(-off.z, 0.0D, off.x);
                Vec3 spot = q.position().add(off.scale(6.0D)).add(side.scale(3.0D));
                this.getNavigation().moveTo(spot.x, spot.y, spot.z, SPEED_TROT);
            }
            this.getLookControl().setLookAt(q, 30.0F, 30.0F);
            if (this.backOffTicks == 0) {
                ModLog.debug("{} goes back in on {}", ModLog.who(this), ModLog.who(q));
                if (this.isHuntable(q)) this.setTarget(q);
            }
            return;
        }
        if (this.getTarget() != q && this.tickCount % 40 == 0) this.venomQuarry = null;      // (lost interest)
    }

    // =========================================================================== the pack, wariness, the night clicks

    /** Twice a second: count its pack; a big predator close sends the pack off; a wild one keeps its distance from players. */
    private void tickWary() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.shyCooldown > 0) this.shyCooldown--;
        if (--this.packCheck <= 0) {
            this.packCheck = 20;
            int n = 1;
            for (Troodon mate : this.packmates(Troodon.class, PACK_RANGE)) if (!mate.isBaby()) n++;
            this.groupNear = n;
        }
        if ((this.tickCount + this.getId()) % 10 != 0 || this.isBaby() || this.isSleeping() || this.brooding) return;
        if (this.alarmCooldown <= 0 && (this.tickCount + this.getId()) % 20 == 0) {   // (same stagger as above: once a second)
            IndominusRex rex = this.bigPredatorInSight(12.0D);
            if (rex != null && !(rex instanceof Troodon) && (rex.getTarget() == this || this.distanceToSqr(rex) < 8.0D * 8.0D)) {
                this.alarmCooldown = 200;
                this.call(true);
                if (!this.isSitting()) this.flee(rex, 120);
                for (Troodon mate : this.packmates(Troodon.class, PACK_RANGE)) {
                    if (!mate.isTame()) mate.flee(rex, 120);
                    mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
                }
                return;
            }
        }
        if (this.isTame() || this.getTarget() != null || this.getFleeFrom() != null || this.isBackingOff()) return;
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 14.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        if (this.goesForPlayer(p) && this.canAttack(p) && d < 14.0D) {
            ModLog.info("{} (pack of {}) goes for {}", ModLog.who(this), this.groupNear, p.getName().getString());
            this.setTarget(p);
            return;
        }
        if (this.shiesFrom(p) && d < 9.0D) {                                          // the light: back off from it
            if (this.shyCooldown <= 0) {
                this.shyCooldown = 60;
                this.playAction(IndominusAction.HISS);
            }
            this.flee(p, 50);
            return;
        }
        boolean holdsFood = this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem());
        if (holdsFood && !p.isSprinting() && !this.remembers(p)) {                    // food held out: curious, it stays
            if (!this.isPeering() && this.random.nextInt(3) == 0) this.peerAt(p, 40 + this.random.nextInt(40));
            return;
        }
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = v.horizontalDistanceSqr() > 0.02D && v.x * to.x + v.z * to.z > 0.0D;
        double keep = this.remembers(p) ? 9.0D : 4.5D;                                // it learned: well out of reach
        if (d < keep || rushing && d < 8.0D) {
            if (this.getFleeFrom() == null) this.playAction(IndominusAction.STARTLE);
            this.flee(p, 60);
        } else if (d < 10.0D && !this.isPeering() && this.random.nextInt(4) == 0) {
            this.peerAt(p, 40 + this.random.nextInt(40));
        }
    }

    /** Creeping up in the dark: now and then a soft click to its pack. */
    private void tickClicks() {
        if (this.clickCooldown > 0) {
            this.clickCooldown--;
            return;
        }
        if (this.isStalking() && this.getTarget() != null && this.random.nextInt(4) == 0) this.click();
        else this.clickCooldown = 40;
    }

    /** The soft click (the pack's contact while hunting; the watcher's warning). */
    public void click() {
        this.clickCooldown = 80 + this.random.nextInt(80);
        this.playSound(ModSounds.TROODON_CLICK.get(), 0.6F, this.getVoicePitch());
    }

    /** A call: the contact call, or the shrill alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 40 + this.random.nextInt(40);
        this.playSound(alarmCall ? ModSounds.TROODON_ALARM.get() : ModSounds.TROODON_CALL.get(), 1.2F, this.getVoicePitch());
        if (!this.isActionLocked()) this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
    }

    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** No long roar: a call to the pack. */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            this.afterRoar();
            return;
        }
        super.playAction(action);
    }

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        this.tickWary();
        this.tickBackOff();
        this.tickClicks();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.troodonAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.troodonNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.troodonMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.troodonAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.troodonArmor();
    }

    // =========================================================================== breeding & saving

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Troodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.TROODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Troodon baby = ModEntities.TROODON.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Troodon t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkTroodonSpawnRules(EntityType<Troodon> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                 net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag mem = new ListTag();
        for (UUID u : this.wary) mem.add(NbtUtils.createUUID(u));
        tag.put("TroodonWary", mem);
        if (this.feeder != null) tag.putUUID("TroodonFeeder", this.feeder);
        tag.putInt("TroodonFeeds", this.feeds);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.wary.clear();
        for (Tag t : tag.getList("TroodonWary", Tag.TAG_INT_ARRAY)) this.wary.add(NbtUtils.loadUUID(t));
        this.feeder = tag.hasUUID("TroodonFeeder") ? tag.getUUID("TroodonFeeder") : null;
        this.feeds = tag.getInt("TroodonFeeds");
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/troodon)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.TROODON_CHIRP.get() : ModSounds.TROODON_CALL.get();
            case ALERT_SNAP, STARTLE -> ModSounds.TROODON_ALARM.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> this.isBaby() ? ModSounds.TROODON_CHIRP.get() : ModSounds.TROODON_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE, GRAB -> ModSounds.TROODON_ATTACK.get();
            case HISS, SNARL, FRILL_DISPLAY -> ModSounds.TROODON_THREAT.get();
            case STOMP, STAGGER -> ModSounds.TROODON_STEP.get();
            case RUMBLE, YAWN -> ModSounds.TROODON_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.3F;
            case HISS, SNARL, STARTLE, ALERT_SNAP -> 1.0F;
            case CHIRP -> 0.7F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.isBackingOff()) return null;
        if (this.isStalking()) return null;                                       // silent on the stalk (the clicks aside)
        if (this.isBaby()) return ModSounds.TROODON_CHIRP.get();
        if (this.getTarget() != null) return ModSounds.TROODON_THREAT.get();
        return this.random.nextInt(6) == 0 ? ModSounds.TROODON_CALL.get() : ModSounds.TROODON_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TROODON_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TROODON_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.5F : 0.85F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.4F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TROODON_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.TROODON_STEP_RUN.get() : ModSounds.TROODON_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.2F * speed + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected float footstepVolume() {
        return 0.14F;
    }
}
