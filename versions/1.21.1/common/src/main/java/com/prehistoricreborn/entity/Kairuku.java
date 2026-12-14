package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.ai.KairukuGoals;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreGrazeGoal;
import com.prehistoricreborn.entity.swim.SwimController;
import com.prehistoricreborn.entity.swim.SwimProfile;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Kairuku - the giant penguin of the Late Oligocene of New Zealand, about 27-25 million years ago (K. grebneffi and
 * K. waitaki from the Kokoamu Greensand of North Otago and South Canterbury, Ksepka et al. 2012; the long-legged
 * K. waewaeroa from Kawhia Harbour and the Waikato, found by schoolchildren on a field trip in 2006 and named in 2021).
 * About 1.3 m tall standing (waewaeroa up to 1.38 m) and ~60 kg - half as heavy again as an emperor penguin; the
 * longest flippers (humerus) of any penguin, probably more flexible than living penguins', and a long, slender, straight
 * bill - a spear for fish and squid. Its name is Maori: kai "food" + ruku "to dive" - "diver who returns with food".
 * It probably dived deeper and swam farther than living penguins, bred on the rocky outcrops of the Oligocene
 * archipelago, shared the seas with at least four other penguins and was hunted by sharks and squalodont dolphins.
 * In ARK it is a docile, friendly colony bird that runs when attacked, pecks, swims superbly and waddles clumsily, and
 * keeps survivors warm. Built on the shared herbivore brain ({@link HerbivoreDinosaur}: the colony, the alarm, flight
 * from predators, the chicks' imprinting) on the shared biped rig with an upright penguin's body. Its own:
 * <ul>
 *   <li><b>Flies under water</b> (see {@link #travel}): in deep water it tips forward and beats its long flippers like
 *       wings - far faster than it walks - steering in three dimensions after fish and squid, diving to them and
 *       coming up for air (it holds its breath for two minutes); fleeing a marine predator (the Mosasaurus, the
 *       Livyatan, the Dunkleosteus...) it races away just under the surface, <b>porpoising</b> - leaping clear of the
 *       water in arcs to breathe without slowing - and hauls out onto the shore.</li>
 *   <li><b>Waddles</b> slowly on land - and <b>toboggans</b> on its belly on snow and ice (and down slopes when it
 *       flees), pushing with its feet and rowing with its flippers, much faster than it walks.</li>
 *   <li><b>A colony on the coast</b>: it keeps near the water; adults give the <b>ecstatic display</b> - head and bill
 *       thrown to the sky, flippers spread, the braying call - and the colony answers in a chorus; pairs <b>preen each
 *       other</b>; it preens itself and shakes itself dry after a swim.</li>
 *   <li><b>The egg on its feet</b>: a single egg, brooded by both parents in turn - standing over it, the belly fold let
 *       down over it (it hatches faster brooded); an adult who has eaten feeds a begging chick.</li>
 *   <li><b>It dances to music</b>: a jukebox playing within 16 blocks draws it over, and it dances there for as long as
 *       the song plays - the flippers waving out one after the other, bobbing to the beat, the bill open (KairukuGoals.
 *       Dance; the whole colony, chicks too, in step: the beat runs on the world's clock).</li>
 *   <li><b>Chicks huddle</b> in a creche; at night, in the cold or the snow the colony <b>huddles</b> close - and a player
 *       standing among the huddle thaws out (no freezing in powder snow); a Kairuku itself never freezes.</li>
 *   <li><b>Not a threat to players</b>: it never hunts anything but fish and squid; it pecks back when it is hurt up
 *       close, and parents peck at whatever goes for their chick - but a big predator it simply flees.</li>
 * </ul>
 * Four plumages: Otago (the museum reconstruction: grey-black back, white front), Sooty, Fledgling (a brownish juvenile
 * moulting out of its down) and Waewaeroa (speckled, a dark breast band); chicks wear their down.
 */
public class Kairuku extends HerbivoreDinosaur {

    /** Renderer scale: ~1.3 blocks tall standing, the bill ~0.34 blocks long - a real Kairuku (1 model unit ~ 1 cm). */
    public static final float MODEL_SCALE = 0.16F;
    /** The plumages, by variant id (textures/entity/kairuku/<name>.png). Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"otago", "sooty", "fledgling", "waewaeroa"};
    /** The plumages that still show tufts of down (the model's feather group); chicks always do. */
    private static final boolean[] DOWNY = {false, false, true, false};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/kairuku/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/kairuku/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this one show the tufts of down (a chick, or the fledgling plumage)? */
    public static boolean downy(int variant, boolean baby) {
        return baby || DOWNY[Mth.clamp(variant, 0, DOWNY.length - 1)];
    }

    /** Its swimming: a real swimmer far faster in the water than on land (three times its waddle), floating low with the
     *  back awash, diving freely (and after prey); no detour round water at all, and it stays in a long while. */
    public static final SwimProfile SWIM = new SwimProfile(com.prehistoricreborn.entity.swim.SwimStyle.THEROPOD, 3.0F, 0.9F, 50.0F,
            SwimProfile.Dive.FREE, 0.0F, 1200, SwimProfile.Group.FISH_EATERS);

    // ---- synced flags (the poser's states)
    private static final EntityDataAccessor<Byte> DATA_KAIRU = SynchedEntityData.defineId(Kairuku.class, EntityDataSerializers.BYTE);
    private static final int FLAG_SLIDE = 1, FLAG_HUDDLE = 2, FLAG_BROOD = 4, FLAG_LEAP = 8, FLAG_DANCE = 16;

    /** Under water flight speeds (blocks per tick): cruising, and flat out (chasing a fish, fleeing). */
    public static final double CRUISE = 0.16D, BURST = 0.30D;
    /** Belly-slide: how much faster than its waddle. */
    public static final float SLIDE_BOOST = 2.2F;

    // ---- server
    @Nullable
    private LivingEntity quarry;
    private int quarryTicks;
    private int slideTicks, slideIdle;
    private int porpoiseCooldown;
    private boolean airborne;
    private int leapTicks;
    private int bigThreatTicks;
    private int chickCheck;
    private boolean chickNear;
    private int peckCooldown;
    @Nullable
    private LivingEntity peckTarget;
    private int warmthTimer;
    private boolean wasSwimming;
    /** Ticks until its next ecstatic display (the colony's chorus brings it forward: KairukuGoals.Display). */
    private int displayIn;
    /** Game time it last ate (an adult that ate recently has food for a begging chick). */
    /** When it last ate (game time); NEVER = not lately (a far-negative sentinel that cannot overflow now - lastMeal). */
    private static final long NEVER = -1_000_000L;
    private long lastMeal = NEVER;
    // ---- client: the poser's blends
    private float slide, slideO, huddle, huddleO, brood, broodO, leap, leapO, leapPitch, leapPitchO, dance, danceO;

    public Kairuku(EntityType<? extends Kairuku> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        this.displayIn = 600 + this.random.nextInt(1800);
        // the head high on the short neck over the upright body, the short tail low behind (adult offsets in blocks at
        // the Indominus' scale: units / 16 * 1.2)
        this.placePart("head", 0.9F, 8.4F);
        this.placePart("neck", 0.2F, 7.3F);
        this.placePart("tail_base", -0.9F, 2.6F);
        this.placePart("tail_mid", -1.2F, 2.2F);
        this.placePart("tail_tip", -1.4F, 1.9F);
    }

    public static AttributeSupplier.Builder createKairukuAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.12D)          // a slow waddle on land (it slides, and swims, far faster)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
                .add(Attributes.ARMOR, 2.0D)                    // (dense feathers over thick blubber)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_KAIRU, (byte) 0);
    }

    private boolean flag(int f) {
        return (this.entityData.get(DATA_KAIRU) & f) != 0;
    }

    private void setFlag(int f, boolean on) {
        byte b = this.entityData.get(DATA_KAIRU);
        byte n = (byte) (on ? b | f : b & ~f);
        if (n != b) this.entityData.set(DATA_KAIRU, n);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // a fish- and squid-eater: no grazing; its own brooding replaces the shared nest-tending
        this.goalSelector.removeAllGoals(g -> g instanceof HerbivoreGrazeGoal || g instanceof IndominusTendNestGoal);
        this.goalSelector.addGoal(4, new KairukuGoals.Brood(this));
        this.goalSelector.addGoal(5, new KairukuGoals.Dance(this));
        this.goalSelector.addGoal(5, new KairukuGoals.Fish(this));
        this.goalSelector.addGoal(6, new KairukuGoals.FeedChick(this));
        this.goalSelector.addGoal(6, new KairukuGoals.Huddle(this));
        this.goalSelector.addGoal(7, new KairukuGoals.Creche(this));
        this.goalSelector.addGoal(8, new KairukuGoals.Shore(this));
        this.goalSelector.addGoal(9, new KairukuGoals.Display(this));
        this.goalSelector.addGoal(9, new KairukuGoals.Preen(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Kairuku";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isDancing()) return name + " (dancing)";
        if (this.isSliding()) return name + " (tobogganing)";
        if (this.isBrooding()) return name + " (brooding)";
        if (this.isHuddling()) return name + " (huddling)";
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
        return MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Flippers, not hands: no clawing. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** Dense plumage over thick blubber: it never freezes (powder snow included). */
    @Override
    public boolean canFreeze() {
        return false;
    }

    /** It holds its breath for two minutes (the deepest-diving penguin of its day); it surfaces with a third left. */
    @Override
    public int getMaxAirSupply() {
        return 2400;
    }

    // ---- the poser's states (synced)

    public boolean isSliding() {
        return this.flag(FLAG_SLIDE);
    }

    public boolean isHuddling() {
        return this.flag(FLAG_HUDDLE);
    }

    public boolean isBrooding() {
        return this.flag(FLAG_BROOD);
    }

    public boolean isLeaping() {
        return this.flag(FLAG_LEAP);
    }

    public boolean isDancing() {
        return this.flag(FLAG_DANCE);
    }

    public void setDancing(boolean on) {
        this.setFlag(FLAG_DANCE, on);
    }

    public void setHuddling(boolean on) {
        this.setFlag(FLAG_HUDDLE, on);
    }

    public void setBrooding(boolean on) {
        this.setFlag(FLAG_BROOD, on);
    }

    public float slideBlend(float pt) {
        return Mth.lerp(pt, this.slideO, this.slide);
    }

    public float huddleBlend(float pt) {
        return Mth.lerp(pt, this.huddleO, this.huddle);
    }

    public float broodBlend(float pt) {
        return Mth.lerp(pt, this.broodO, this.brood);
    }

    public float leapBlend(float pt) {
        return Mth.lerp(pt, this.leapO, this.leap);
    }

    /** Client: its pitch along a porpoising leap (radians, + = nose down). */
    /** Client: 0..1 dancing to a jukebox (KairukuPoser). */
    public float danceBlend(float pt) {
        return Mth.lerp(pt, this.danceO, this.dance);
    }

    /**
     * The nearest jukebox playing a song within {@code range} blocks of {@code at}, or null. Reads only the chunks already
     * loaded (never loads one), the block entities in them only - a handful of chunks, every second or so.
     */
    @Nullable
    public static BlockPos playingJukebox(Level level, Vec3 at, double range) {
        BlockPos best = null;
        double bestD = range * range;
        int c0x = Mth.floor(at.x - range) >> 4, c1x = Mth.floor(at.x + range) >> 4;
        int c0z = Mth.floor(at.z - range) >> 4, c1z = Mth.floor(at.z + range) >> 4;
        for (int cx = c0x; cx <= c1x; cx++) {
            for (int cz = c0z; cz <= c1z; cz++) {
                net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (net.minecraft.world.level.block.entity.BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!(be instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox)
                            || !com.prehistoricreborn.platform.version.VersionCompat.jukeboxPlaying(jukebox)) continue;
                    double d = Vec3.atCenterOf(be.getBlockPos()).distanceToSqr(at);
                    if (d <= bestD) {
                        bestD = d;
                        best = be.getBlockPos();
                    }
                }
            }
        }
        return best;
    }

    /** Dancing to a jukebox keeps it awake (no nap in the middle of the song). */
    @Override
    public boolean staysAwake() {
        return this.isDancing();
    }

    /**
     * Music is no threat to a Kairuku: a playing jukebox (its sound comes round every second while it plays) draws it
     * over to dance (KairukuGoals.Dance) - it never runs from it. Every other noise as for any animal.
     */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, com.prehistoricreborn.entity.sound.SoundKind kind) {
        if (kind == com.prehistoricreborn.entity.sound.SoundKind.MECHANISM && jukeboxPlaying(this.level(), BlockPos.containing(pos))) return;
        if (kind == com.prehistoricreborn.entity.sound.SoundKind.EXPLOSION) this.explosionHeard = this.level().getGameTime();
        // with music playing it is at ease: a footstep, a door, a block set down don't send it running - only a hunter
        // (or an explosion) does
        if (this.hearsMusic() && kind != com.prehistoricreborn.entity.sound.SoundKind.EXPLOSION
                && !(source instanceof net.minecraft.world.entity.LivingEntity hunter && this.isPredator(hunter))) return;
        super.onHeard(pos, source, volume, kind);
    }

    /** The game time it last heard a jukebox playing within earshot (it listens once a second). */
    private long musicHeard = Long.MIN_VALUE / 2;

    /**
     * Once a second: a jukebox playing within earshot? Then it is at ease - and if it was startled by a noise (not a
     * hunter it can see, nor a fight, nor an explosion just now) the music settles it, so that it can come over and
     * dance (KairukuGoals.Dance). Here and not in the dance goal: while it runs from or watches a noise, that goal (a
     * lesser one) isn't even asked.
     */
    private void listenForMusic() {
        if (this.isNoAi() || this.isBrooding()) return;
        BlockPos j = playingJukebox(this.level(), this.position(), com.prehistoricreborn.entity.ai.KairukuGoals.Dance.HEAR);
        if (j == null) return;
        this.musicHeard = this.level().getGameTime();
        if (this.preyFright().isActive() && this.getTarget() == null && !this.isFleeing() && !this.isRetreating()
                && !this.shakenByExplosion()) {
            this.preyFright().calm();
            this.getNavigation().stop();
            com.prehistoricreborn.util.ModLog.debug("{} is calmed by the music at {}", com.prehistoricreborn.util.ModLog.who(this), j);
        }
    }

    /** The game time it last heard an explosion. */
    private long explosionHeard = Long.MIN_VALUE / 2;

    /** Did an explosion go off within earshot in the last 10 s? (no music settles it after that till then) */
    public boolean shakenByExplosion() {
        return this.level().getGameTime() - this.explosionHeard < 200L;
    }

    /** Has it heard music within the last two seconds? */
    public boolean hearsMusic() {
        return this.level().getGameTime() - this.musicHeard <= 40L;
    }

    /** Is the jukebox at pos (still) playing? */
    public static boolean jukeboxPlaying(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox
                && com.prehistoricreborn.platform.version.VersionCompat.jukeboxPlaying(jukebox);
    }

    public float leapPitch(float pt) {
        return Mth.lerp(pt, this.leapPitchO, this.leapPitch);
    }

    /** Client: 0..1 the death topple. */
    public float deadBlend(float pt) {
        return this.deathTime <= 0 ? 0.0F : Mth.clamp((this.deathTime + pt) / 20.0F, 0.0F, 1.0F);
    }

    // =========================================================================== the herbivore hooks

    /** A colony seabird: it runs from every predator - unless it has a chick to defend from a small one. */
    @Override
    public boolean smallSpecies() {
        return true;
    }

    @Override
    public boolean fleesFromPredators() {
        return this.isBaby() || this.bigThreatTicks > 0 || !this.chickNear;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.GROUND;
    }

    /** Colonies: many birds keep together. */
    @Override
    public int maxHerdSize() {
        return 24;
    }

    @Override
    public double herdRadius() {
        return 10.0D;
    }

    @Override
    public double watchRange() {
        return 24.0D;
    }

    /** Fish and squid (raw cod, salmon, tropical fish; also what it breeds on and what a chick is hand-fed). */
    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
    }

    /** No horn charges: a penguin only pecks. */
    @Override
    public boolean canStartCharge() {
        return false;
    }

    /** Its weapon is the bill: the shared defence's head-butt becomes a peck. */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        super.startAttack(action == IndominusAction.HEADBUTT || action == IndominusAction.TAIL_WHIP ? IndominusAction.BITE : action, target);
    }

    /** The peck: a stab of the long, sharp bill. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.BITE) {
            LivingEntity t = this.peckTarget != null ? this.peckTarget : target;
            this.peckTarget = null;
            if (t != null && t.isAlive() && !this.isDeadOrDying() && this.distanceTo(t) < (this.isBaby() ? 1.2D : 2.6D) + t.getBbWidth() * 0.5D) {
                ModLog.info("{} PECKS {}", ModLog.who(this), ModLog.who(t));
                this.hurtOne(t, 1.0F, 0.5F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** A big predator - or any hunter in the water with it - it flees even from beside its chick. */
    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        boolean big = predator.getBbWidth() * predator.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 3.0F;
        if (big || this.isInWater() || predator.isInWater()) this.bigThreatTicks = 160;
        super.onPredatorSpotted(predator);
    }

    // =========================================================================== flying under water

    /** The fish or squid it is chasing (the fishing goal sets it; the flight steers to it). */
    public void setQuarry(@Nullable LivingEntity quarry) {
        this.quarry = quarry;
        this.quarryTicks = 0;
    }

    /** Its display is due (counts down; KairukuGoals.Display). */
    public boolean displayDue() {
        return --this.displayIn <= 0;
    }

    /** Display within this many ticks (another's display is catching) - or, negative, not for that long (it just did). */
    public void promptDisplay(int ticks) {
        if (ticks < 0) this.displayIn = -ticks;
        else if (this.displayIn > ticks) this.displayIn = ticks;
    }

    /** Has it food to give a chick (it ate in the last couple of minutes)? */
    public boolean hasFoodForChick() {
        return this.level().getGameTime() - this.lastMeal < 2400L;
    }

    public void gaveFood() {
        this.lastMeal = NEVER;
    }

    @Override
    public void onAte() {
        super.onAte();
        this.lastMeal = this.level().getGameTime();
    }

    /**
     * Under water it flies: in deep water with somewhere to go (a fish, a predator to escape, a destination further than
     * a few blocks) it steers straight there in three dimensions with its flippers - diving to a fish's depth, racing
     * just under the surface when it flees (porpoising out of the water as it goes) - instead of paddling at the surface.
     */
    @Override
    public void travel(Vec3 input) {
        if (this.isEffectiveAi() && this.isAlive() && !this.isBaby() && this.isInWater() && this.isSwimmingDeep()
                && IndominusConfig.kairuSwimming() && SwimController.active(this) != null) {
            if (this.flyUnderWater()) return;
        }
        super.travel(input);
    }

    private boolean flyUnderWater() {
        double surface = SwimController.surfaceY(this.level(), this.position(), this.getBbHeight() + 2.0D);
        if (Double.isNaN(surface)) return false;
        Vec3 goal = null;
        double speed = CRUISE;
        boolean shallow = false;                     // keep just under the surface (porpoising)
        LivingEntity q = this.quarry;
        LivingEntity from = this.getRunningFrom();
        if (q != null && q.isAlive() && q.isInWater()) {
            goal = new Vec3(q.getX(), q.getY() + q.getBbHeight() * 0.3D - this.getBbHeight() * 0.35D, q.getZ());
            speed = BURST;
        } else if (this.isFleeing() && from != null) {
            Vec3 away = this.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) away = Vec3.directionFromRotation(0.0F, this.getYRot());
            Vec3 shore = this.getMoveControl().hasWanted()
                    ? new Vec3(this.getMoveControl().getWantedX(), surface, this.getMoveControl().getWantedZ()) : null;
            goal = shore != null && shore.subtract(this.position()).multiply(1, 0, 1).dot(away) > 0.0D ? shore
                    : this.position().add(away.normalize().scale(16.0D));
            goal = new Vec3(goal.x, surface - this.getBbHeight() * 0.6D, goal.z);
            speed = BURST;
            shallow = true;
        } else if (this.getMoveControl().hasWanted() && !this.getNavigation().isDone()) {
            Vec3 w = new Vec3(this.getMoveControl().getWantedX(), this.getMoveControl().getWantedY(), this.getMoveControl().getWantedZ());
            if (w.distanceToSqr(this.position()) < 4.0D * 4.0D && this.getNavigation().getPath() != null
                    && this.getNavigation().getPath().getNodeCount() - this.getNavigation().getPath().getNextNodeIndex() <= 2) {
                return false;                         // (nearly there: the shared paddle brings it in)
            }
            goal = new Vec3(w.x, surface - SWIM.floatDepth(this), w.z);
            speed = CRUISE * Mth.clamp(this.getSpeed() / Math.max(0.01F, (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED)), 0.7F, 1.4F);
            shallow = true;
        }
        if (goal == null) return false;
        Vec3 d = goal.subtract(this.position());
        double h = d.horizontalDistance();
        double dy = Mth.clamp(goal.y - this.getY(), -2.0D, 2.0D);
        Vec3 dir = new Vec3(d.x, dy, d.z);
        if (dir.lengthSqr() < 1.0E-4D) return false;
        dir = dir.normalize();
        Vec3 v = this.getDeltaMovement();
        v = v.add(dir.scale(speed).subtract(v).scale(0.2D));
        // nose into a bank: heave up it (the shared haul-out does the climbing)
        if (this.horizontalCollision) v = new Vec3(v.x, Math.max(v.y, 0.2D), v.z);
        // porpoising: racing along just under the surface, it leaps clear of the water now and then to breathe
        if (shallow && speed >= BURST * 0.9D && IndominusConfig.kairuPorpoising() && this.porpoiseCooldown <= 0 && h > 6.0D
                && surface - this.getY() < this.getBbHeight() * 1.1D && v.horizontalDistance() > 0.2D && this.random.nextInt(6) == 0) {
            this.porpoiseCooldown = 40 + this.random.nextInt(40);
            v = new Vec3(v.x * 1.15D, 0.5D, v.z * 1.15D);
            this.setFlag(FLAG_LEAP, true);
            this.airborne = false;
            this.leapTicks = 0;
            this.playSound(ModSounds.KAIRU_SWIM.get(), 0.6F, this.getVoicePitch());
            ModLog.debug("{} porpoises", ModLog.who(this));
        }
        float yaw = (float) (Mth.atan2(d.z, d.x) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 14.0F));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.setDeltaMovement(v);
        this.move(MoverType.SELF, v);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        this.calculateEntityAnimation(false);
        return true;
    }

    // =========================================================================== reactions

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide()) return result;
        Entity src = source.getEntity();
        if (this.isSliding()) this.stopSlide();
        this.setBrooding(false);
        // the peck: hit up close by something small enough, it stabs back with its bill before it runs
        if (this.isAlive() && !this.isBaby() && src instanceof LivingEntity attacker && attacker != this && this.peckCooldown <= 0
                && !this.isInWater() && this.distanceToSqr(attacker) < 2.6D * 2.6D && !dwarfsMe(attacker) && !this.isActionLocked()) {
            this.peckCooldown = 40 + this.random.nextInt(30);
            this.peckTarget = attacker;
            this.turnBodyToward(attacker.getX(), attacker.getZ(), 60.0F);
            this.startAttack(IndominusAction.BITE, attacker);
        }
        return result;
    }

    private boolean dwarfsMe(LivingEntity e) {
        return e.getBbWidth() * e.getBbHeight() > this.getBbWidth() * this.getBbHeight() * 3.0F;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.slideO = this.slide;
            this.huddleO = this.huddle;
            this.broodO = this.brood;
            this.leapO = this.leap;
            this.leapPitchO = this.leapPitch;
            this.danceO = this.dance;
            this.dance = approach(this.dance, this.isDancing() ? 1.0F : 0.0F, 0.1F);
            this.slide = approach(this.slide, this.isSliding() ? 1.0F : 0.0F, 0.15F);
            this.huddle = approach(this.huddle, this.isHuddling() ? 1.0F : 0.0F, 0.08F);
            this.brood = approach(this.brood, this.isBrooding() ? 1.0F : 0.0F, 0.1F);
            this.leap = approach(this.leap, this.isLeaping() ? 1.0F : 0.0F, 0.2F);
            Vec3 v = this.position().subtract(this.xo, this.yo, this.zo);
            float target = this.isLeaping() ? (float) Mth.clamp(Math.atan2(-v.y, Math.max(0.05D, v.horizontalDistance())), -0.9D, 0.9D) : 0.0F;
            this.leapPitch += (target - this.leapPitch) * 0.35F;
            if (this.isSliding() && this.onGround() && this.random.nextInt(2) == 0) this.slideSpray();
        }
    }

    private static float approach(float v, float to, float rate) {
        return v + Mth.clamp(to - v, -rate, rate);
    }

    /** Client: snow (or dust) thrown up as it toboggans. */
    private void slideSpray() {
        BlockState under = this.level().getBlockState(this.getOnPos());
        if (under.isAir()) return;
        this.level().addParticle(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, under),
                this.getX() + (this.random.nextDouble() - 0.5D) * 0.6D, this.getY() + 0.1D,
                this.getZ() + (this.random.nextDouble() - 0.5D) * 0.6D, 0.0D, 0.05D, 0.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.peckCooldown > 0) this.peckCooldown--;
        if (this.porpoiseCooldown > 0) this.porpoiseCooldown--;
        if (this.bigThreatTicks > 0) this.bigThreatTicks--;
        if (--this.chickCheck <= 0) {
            this.chickCheck = 20;
            this.chickNear = !this.isBaby() && !this.calvesNear(12.0D).isEmpty();
            this.listenForMusic();
        }
        if (this.quarry != null && (!this.quarry.isAlive() || ++this.quarryTicks > 400)) this.quarry = null;
        // the porpoising leap: in the air until it is back in the water (or lands)
        if (this.isLeaping()) {
            if (++this.leapTicks > 60) this.setFlag(FLAG_LEAP, false);           // (it never left the water)
            if (!this.isInWater()) this.airborne = true;
            else if (this.airborne) {
                this.setFlag(FLAG_LEAP, false);
                this.airborne = false;
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3D, this.getZ(), 12, 0.3D, 0.1D, 0.3D, 0.0D);
                }
            }
            if (this.onGround() && !this.isInWater()) this.setFlag(FLAG_LEAP, false);
        }
        // out of the water after a swim: it shakes itself dry
        boolean swimming = this.isInWater() && this.isSwimmingDeep();
        if (this.wasSwimming && !this.isInWater() && this.onGround() && !this.isActionLocked() && this.getTarget() == null && !this.isFleeing()) {
            this.wasSwimming = false;
            this.playAction(IndominusAction.SHAKE);
        } else if (swimming) {
            this.wasSwimming = true;
        }
        this.tickSlide();
        if (this.isHuddling() && --this.warmthTimer <= 0) {
            this.warmthTimer = 10;
            this.warmPlayers();
        }
        if (this.isBrooding() && (this.isInWater() || this.getTarget() != null || this.isFleeing())) this.setBrooding(false);
    }

    // ---- tobogganing

    private boolean slippery(BlockState s) {
        return s.is(BlockTags.ICE) || s.is(Blocks.SNOW) || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.POWDER_SNOW);
    }

    private void tickSlide() {
        if (!IndominusConfig.kairuSliding() || this.isBaby()) {
            if (this.isSliding()) this.stopSlide();
            return;
        }
        double sp = this.getDeltaMovement().horizontalDistance();
        boolean ground = this.onGround() && !this.isInWater();
        BlockPos on = this.getOnPos();
        boolean snow = this.slippery(this.level().getBlockState(on)) || this.slippery(this.level().getBlockState(on.above()));
        boolean going = !this.getNavigation().isDone() && this.getNavigation().getPath() != null
                && this.getNavigation().getPath().getNodeCount() - this.getNavigation().getPath().getNextNodeIndex() > 4;
        boolean downhill = this.getY() < this.yo - 0.03D;
        if (!this.isSliding()) {
            if (ground && sp > 0.02D && !this.isActionLocked() && this.getTarget() == null
                    && (snow && (going || this.isFleeing()) || this.isFleeing() && downhill)) {
                this.setFlag(FLAG_SLIDE, true);
                this.slideTicks = 40;
                this.slideIdle = 0;
                ModLog.debug("{} drops onto its belly and toboggans", ModLog.who(this));
            }
            return;
        }
        if (this.slideTicks > 0) this.slideTicks--;
        this.slideIdle = sp < 0.015D ? this.slideIdle + 1 : 0;
        boolean keep = ground ? (snow || this.isFleeing() || this.slideTicks > 0) : !this.isInWater();
        if (!keep || this.slideIdle > 10 || this.getTarget() != null) this.stopSlide();
    }

    private void stopSlide() {
        this.setFlag(FLAG_SLIDE, false);
        this.slideTicks = 0;
    }

    /** On its belly it goes much faster than it waddles. */
    @Override
    public void setSpeed(float speed) {
        super.setSpeed(this.isSliding() && this.onGround() ? speed * SLIDE_BOOST : speed);
    }

    // ---- the warmth of the huddle

    /** Huddled with at least two more, it keeps a player standing among them from freezing (ARK: it keeps you warm). */
    private void warmPlayers() {
        if (!IndominusConfig.kairuWarmth()) return;
        int huddled = this.level().getEntitiesOfClass(Kairuku.class, this.getBoundingBox().inflate(3.0D), Kairuku::isHuddling).size();
        if (huddled < 3) return;
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(2.5D, 1.0D, 2.5D))) {
            if (p.getTicksFrozen() > 0) p.setTicksFrozen(Math.max(0, p.getTicksFrozen() - 12));
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.kairuNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.kairuMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.kairuAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.kairuArmor();
    }

    // =========================================================================== breeding: a pair, a single egg

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Kairuku && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Kairuku;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Kairuku other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.KAIRUKU_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Kairuku baby = ModEntities.KAIRUKU.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Kairuku k && this.random.nextBoolean() ? k.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs, commands and the hatchery always work). */
    public static boolean checkKairukuSpawnRules(EntityType<Kairuku> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                 BlockPos pos, RandomSource random) {
        return spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== saving

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("KairukuLastMeal", this.lastMeal);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("KairukuLastMeal")) this.lastMeal = Math.max(NEVER, tag.getLong("KairukuLastMeal"));
    }

    // =========================================================================== sounds (its own recordings: tools/sound_library/dinosaurs/kairuku)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case FRILL_DISPLAY -> this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_BRAY.get();
            case ROAR, HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_THREAT.get();
            case CHIRP, ALERT_SNAP -> this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_CALL.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.KAIRU_ATTACK.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_AMBIENT.get();
            case GROOM, STRETCH_NECK, STRETCH_LEGS, STRETCH_TAIL, SNIFF, SCRATCH, LOOK_AROUND -> null;
            case STOMP, STAGGER -> null;
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case FRILL_DISPLAY -> 2.0F;
            case ROAR, CHIRP, ALERT_SNAP -> 1.4F;
            case HISS, SNARL, STARTLE -> 1.0F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();          // null while listening or fighting
        if (base == null) return null;
        if (this.isUnderWater()) return ModSounds.KAIRU_SWIM.get();
        return this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.KAIRU_CHICK.get() : ModSounds.KAIRU_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.KAIRU_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.1F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.3F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the slap of big webbed feet on whatever it waddles over

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.STONE;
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
        return this.stepType().getPitch() * (1.15F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return this.isSliding() ? 0.0F : 0.12F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.15F * this.stepType().getVolume();
    }
}
