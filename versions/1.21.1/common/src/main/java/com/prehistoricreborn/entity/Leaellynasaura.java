package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.LeaellynasauraGoals;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Leaellynasaura amicagraphica - "Leaellyn's lizard", named by Tom Rich and Patricia Vickers-Rich (1989) for their
 * daughter: a small ornithopod of the Early Cretaceous Eumeralla Formation at Dinosaur Cove, Victoria (about 118-110
 * million years ago), when southern Australia lay inside the Antarctic circle - months of winter darkness, frost and
 * snow. About 1.8-2 m long, three quarters of it tail (more tail vertebrae than almost any other ornithischian, and no
 * ossified tendons to stiffen it), a small light body on long slender legs, and a small head with ENORMOUS eyes (the
 * braincase cast shows big optic lobes). Walking with Dinosaurs ("Spirits of the Ice Forest") made it famous: a small
 * clan wintering in the dark forest, led by its eldest, a sentry on watch with soft clicks while the coast is clear and
 * a loud call when a predator comes, huddling together against the cold. Built on the shared small-pet code
 * ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>The polar specialist</b>: it never freezes (powder snow does nothing to it), walks over powder snow like a fox,
 *       and grazes in the snow - pawing a snow layer aside to get at the grass under it; ferns, horsetail-like grasses,
 *       moss, berries.</li>
 *   <li><b>Night eyes</b>: it sees as well by night as by day - it is active through the night (it rests at midday, and
 *       through a snowstorm), and it spots a monster creeping up in the dark at full range.</li>
 *   <li><b>The clan and its matriarch</b>: a wild herd follows its eldest adult (she walks a little taller); one of the
 *       others keeps watch in turn, clicking "all clear" now and then - whoever spots a predator calls the alarm, and the
 *       whole clan runs.</li>
 *   <li><b>The huddle and the tail-wrap</b>: resting, it lies down with its long tail wrapped right round its body (the
 *       renderer's LeaellynasauraPoser); a clan rests huddled round its matriarch, and in the cold the huddle keeps them
 *       warm (they heal slowly).</li>
 *   <li><b>The dodge</b>: caught, it jinks aside - a blow aimed at an alert or fleeing one may miss as it springs away.</li>
 *   <li><b>As a pet</b> (tame it by hand with ferns, sweet berries or glow berries): the <i>Winter Warden</i> - near it
 *       you never freeze (it keeps you warm: powder snow's frost wears off), and in the dark its night eyes find the
 *       monsters you can't see: it calls the alarm and the monster glows (you can see it through the dark and through
 *       walls) - you are told what it saw.</li>
 * </ul>
 * Four colour schemes: Ice Forest (after Walking with Dinosaurs), Dinosaur Cove (the summer coat), and two winter coats
 * of fuzz, Polar Night and Hibernal (snow-white, like an Arctic fox); a hatchling takes a parent's.
 */
public class Leaellynasaura extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.4 blocks up, ~2 blocks from beak to tail tip - a real Leaellynasaura. */
    public static final float MODEL_SCALE = 0.14F;
    /** The matriarch is a little bigger. */
    public static final float MATRIARCH_SCALE = 1.08F;
    /** The colour schemes, by variant id (textures/entity/leaellynasaura/<name>.png). */
    public static final String[] VARIANT_NAMES = {"ice_forest", "dinosaur_cove", "polar_night", "hibernal"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/leaellynasaura/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/leaellynasaura/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this skin wear the winter coat (the model's fuzz)? Polar Night and Hibernal. */
    public static boolean coated(int variant) {
        return variant == 2 || variant == 3;
    }

    /**
     * Feeding preferences: ferns, sweet berries and glow berries are its favourites - they tame it best (1 in 3), and a
     * tamed pair fed them breeds; other plant food less often; grass, moss and seeds it nibbles but they won't win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.FERN, Items.LARGE_FERN, Items.SWEET_BERRIES, Items.GLOW_BERRIES)
            .food(0.12F, 2.5F, Items.APPLE, Items.CARROT, Items.BEETROOT, Items.MELON_SLICE)
            .food(0.06F, 2.0F, Items.WHEAT, Items.KELP, Items.DRIED_KELP)
            .treat(1.5F, Items.SHORT_GRASS, Items.TALL_GRASS, Items.MOSS_CARPET, Items.WHEAT_SEEDS, Items.HANGING_ROOTS)
            .build();

    /** How far apart the members of a clan may be. */
    public static final double HERD_RANGE = 20.0D;
    /** Synced pet flags: the clan's sentry, the clan's matriarch. */
    private static final int FLAG_SENTRY = FLAG_SPECIES_1;
    private static final int FLAG_MATRIARCH = FLAG_SPECIES_2;
    /** A blow aimed at an alert or fleeing one misses this often (it springs aside). */
    private static final float DODGE_CHANCE = 0.35F;

    private int herdSize = 1;
    private int herdCheck;
    @Nullable
    private Leaellynasaura matriarch;
    private int dodgeCooldown;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int clickCooldown = 200;
    private int sentryCooldown = 60;
    private boolean calling;
    private boolean alarm;
    // ---- the companion
    private int watchCooldown = 100;
    private int warmthTicks;

    public Leaellynasaura(EntityType<? extends Leaellynasaura> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the big head on its short neck, the very long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.3F, 4.8F);
        this.placePart("neck", 2.2F, 4.3F);
        this.placePart("tail_base", -2.7F, 3.45F);
        this.placePart("tail_mid", -6.0F, 3.1F);
        this.placePart("tail_tip", -10.0F, 2.8F);
    }

    public static AttributeSupplier.Builder createLeaellynasauraAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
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
        this.addPetGoals();                                                       // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(5, new LeaellynasauraGoals.Sentry(this));       // the clan's sentry keeps watch
        this.goalSelector.addGoal(6, new LeaellynasauraGoals.Huddle(this));       // resting: the clan huddles round its matriarch
        this.goalSelector.addGoal(7, new LeaellynasauraGoals.Forage(this));       // ferns, grass, moss, berries - grass under the snow
        this.goalSelector.addGoal(8, new LeaellynasauraGoals.FollowMatriarch(this));   // the clan follows its eldest
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Leaellynasaura";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isTame()) return name + " (tamed)";
        return name + (this.isMatriarch() ? " (matriarch, clan of " : " (clan of ") + this.herdSize + ")";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** A snowy place: the winter coats; elsewhere any of the four. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        boolean cold = biome.value().coldEnoughToSnow(this.blockPosition());
        this.setVariantId(cold ? 2 + this.random.nextInt(2) : this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return MODEL_SCALE * (this.isBaby() ? BABY_SCALE : this.isMatriarch() ? MATRIARCH_SCALE : 1.0F);
    }

    /** Light and quick: it turns on the spot. */
    @Override
    public float turnAgility() {
        return 2.3F;
    }

    @Override
    public double followStartDistance() {
        return 7.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.5D;
    }

    @Override
    public boolean isHerbivore() {
        return true;
    }

    /** Every hunter takes an adult when hungry; no plant-eater (or hatchling) ever does. */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby() || predator instanceof Leaellynasaura) return false;
        return super.isQuarryFor(predator);
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;
    }

    // ---- the polar specialist

    /** It never freezes: powder snow does nothing to it (it also walks on top of it: the powder_snow_walkable_mobs tag). */
    @Override
    public boolean canFreeze() {
        return !IndominusConfig.leaellynColdResistant() && super.canFreeze();
    }

    /** Is it cold where it stands (a biome cold enough to snow)? */
    public boolean isColdHere() {
        return this.level().getBiome(this.blockPosition()).value().coldEnoughToSnow(this.blockPosition());
    }

    /** A snowstorm on it: snowing here, under the open sky. */
    public boolean inSnowstorm() {
        return this.level().isRaining() && this.isColdHere() && this.level().canSeeSky(this.blockPosition().above());
    }

    // ---- the clan

    /** Wild: how many adults are in its clan (itself included). */
    public int getHerdSize() {
        return this.herdSize;
    }

    /** The clan's sentry (synced: the model stands it tall, Jade shows it). */
    public boolean isSentry() {
        return this.petFlag(FLAG_SENTRY);
    }

    /** The clan's matriarch, its eldest adult (synced: she is drawn a little bigger, Jade shows it). */
    public boolean isMatriarch() {
        return this.petFlag(FLAG_MATRIARCH);
    }

    /** Server: the matriarch of its clan (null: none, or it is her). */
    @Nullable
    public Leaellynasaura getMatriarch() {
        Leaellynasaura m = this.matriarch;
        return m != null && m.isAlive() && m != this && !this.isTame() && m.isMatriarch() && this.isPackmate(m) ? m : null;
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.leaellynTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.CHEW;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.LEAELLYN_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.setPetFlag(FLAG_SENTRY, false);
        this.setPetFlag(FLAG_MATRIARCH, false);
    }

    @Override
    protected void onFedByHand(Player player, ItemStack food, PetDiet.Food value, boolean wasWild) {
        if (wasWild && !this.isTame()) this.peerAt(player, 60);
    }

    @Override
    public boolean wantsToFetch(ItemEntity item) {
        return false;
    }

    // =========================================================================== the Winter Warden (tamed)

    /** Is it dark where {@code e} is (night outdoors, or a dark cave / forest)? */
    public boolean isDarkAt(LivingEntity e) {
        return this.level().getMaxLocalRawBrightness(e.blockPosition().above()) <= 7;
    }

    @Override
    protected void companionTick(LivingEntity owner) {
        if (!(owner instanceof Player p) || this.isSitting() && this.distanceToSqr(owner) > 8.0D * 8.0D) return;
        // warmth: near it its owner's frost wears off (it never builds up: powder snow can't freeze them)
        if (IndominusConfig.leaellynWarmth() && this.distanceToSqr(owner) < 8.0D * 8.0D) {
            int frozen = p.getTicksFrozen();
            if (frozen > 0) {
                p.setTicksFrozen(Math.max(0, frozen - 3));
                if (++this.warmthTicks % 40 == 1 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.WHITE_ASH, p.getX(), p.getY() + 1.0D, p.getZ(), 4, 0.3D, 0.4D, 0.3D, 0.0D);
                }
            }
        }
        // the night watch: in the dark its night eyes find the monsters its owner can't see
        if (this.watchCooldown > 0) this.watchCooldown--;
        if (this.watchCooldown > 0 || !IndominusConfig.leaellynNightWatch() || this.isSleeping() || this.tickCount % 10 != 0) return;
        if (!this.isDarkAt(owner) && !this.isDarkAt(this)) return;
        Mob seen = null;
        double best = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                m -> m.isAlive() && m instanceof Enemy && !this.trusts(m) && !m.hasEffect(MobEffects.GLOWING))) {
            double d = m.distanceToSqr(owner);
            if (d < best) {
                best = d;
                seen = m;
            }
        }
        if (seen == null) {
            this.watchCooldown = 20;
            return;
        }
        this.watchCooldown = 300;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(24.0D, 8.0D, 24.0D),
                m -> m.isAlive() && m instanceof Enemy && !this.trusts(m))) {
            m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false), this);
        }
        this.getLookControl().setLookAt(seen, 30.0F, 30.0F);
        this.call(true);
        p.displayClientMessage(Component.translatable("message.prehistoricreborn.leaellynasaura.night_watch", this.getDisplayName(),
                seen.getDisplayName(), (int) Math.sqrt(best)), true);
        ModLog.debug("{} spots {} in the dark", ModLog.who(this), ModLog.who(seen));
    }

    // =========================================================================== the clan: watching for danger

    /** What it runs from: the hunting dinosaurs (not the plant-eaters, not the small pets), monsters, wolves, foxes. */
    private boolean isThreat(LivingEntity e) {
        if (!e.isAlive() || this.isFriend(e) || this.trusts(e)) return false;
        if (e instanceof IndominusRex r) return !r.isHerbivore() && !(r instanceof SmallPetDinosaur) && !r.isBaby();
        if (e instanceof Wolf w) return !w.isTame();
        return e instanceof Enemy || e instanceof Fox || e instanceof PolarBear;
    }

    /**
     * The nearest threat it can see within {@code range} blocks. Night eyes: unlike its kin it sees a small hunter or a
     * monster at the full range even in the dark (the others spot those only half as far).
     */
    @Nullable
    private LivingEntity spotThreat(double range) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(range, 6.0D, range), this::isThreat)) {
            double d = this.distanceToSqr(m);
            double r = m instanceof IndominusRex || IndominusConfig.leaellynNightEyes() ? range : range * 0.5D;
            if (d > r * r || d >= bestD || !this.clearSight(m)) continue;
            bestD = d;
            best = m;
        }
        return best;
    }

    /** The adults of its wild clan within {@link #HERD_RANGE}, itself included, eldest (lowest id) first. */
    private List<Leaellynasaura> clan() {
        List<Leaellynasaura> all = new ArrayList<>(this.packmates(Leaellynasaura.class, HERD_RANGE));
        all.removeIf(l -> l.isBaby() || l.isTame());
        all.add(this);
        all.sort(Comparator.comparingInt(Leaellynasaura::getId));
        return all;
    }

    /** The alarm: a loud call, and the whole clan runs. */
    public void raiseAlarm(LivingEntity threat) {
        this.alarmCooldown = 120;
        this.call(true);
        if (!this.isTame()) this.flee(threat, 120);
        int n = 0;
        for (Leaellynasaura mate : this.packmates(Leaellynasaura.class, HERD_RANGE + 8.0D)) {
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 100);
            if (mate.isTame()) continue;
            if (mate.isSleeping()) mate.wakeUp();
            mate.flee(threat, 120);
            n++;
        }
        ModLog.debug("{} calls the alarm at {} - {} more run", ModLog.who(this), ModLog.who(threat), n);
    }

    /** Twice a second: who leads, who keeps watch, and has anyone spotted danger? */
    private void tickClan() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.sentryCooldown > 0) this.sentryCooldown--;
        if (this.clickCooldown > 0) this.clickCooldown--;
        if ((this.tickCount + this.getId()) % 10 != 0) return;
        if (--this.herdCheck <= 0) {
            this.herdCheck = 4;
            List<Leaellynasaura> clan = this.isTame() || this.isBaby() ? List.of(this) : this.clan();
            this.herdSize = clan.size();
            boolean wild = !this.isTame() && !this.isBaby() && clan.size() > 1;
            Leaellynasaura eldest = clan.get(0);
            this.matriarch = wild ? eldest : null;
            this.setPetFlag(FLAG_MATRIARCH, wild && eldest == this);
            // the sentry duty goes round the rest of the clan every half minute (the matriarch leads, she doesn't keep watch)
            boolean sentry = false;
            if (wild) {
                List<Leaellynasaura> rest = clan.subList(1, clan.size());
                sentry = rest.get((int) ((this.level().getGameTime() / 600L) % rest.size())) == this;
            }
            this.setPetFlag(FLAG_SENTRY, sentry);
        }
        if (this.isSleeping()) return;
        if (this.isTame()) {
            if (this.isBaby() || this.alarmCooldown > 0) return;
            LivingEntity threat = this.spotThreat(16.0D);
            if (threat instanceof IndominusRex) {
                this.alarmCooldown = 200;
                this.call(true);
                if (this.getOwner() instanceof Player p && p.distanceToSqr(this) < 32.0D * 32.0D) {
                    p.displayClientMessage(Component.translatable("message.prehistoricreborn.leaellynasaura.alarm", this.getDisplayName(),
                            threat.getDisplayName()), true);
                }
                if (threat instanceof Mob m && (m.getTarget() == this || this.distanceToSqr(m) < 8.0D * 8.0D)) this.flee(threat, 100);
            }
            return;
        }
        if (this.alarmCooldown > 0 || this.getFleeFrom() != null) return;
        if (IndominusConfig.leaellynClanAlarm()) {
            double range = this.isSentry() ? 28.0D : this.getBehaviourState() == IndominusState.FEED ? 10.0D : 16.0D;
            LivingEntity threat = this.spotThreat(range);
            if (threat != null) {
                this.raiseAlarm(threat);
                return;
            }
            // the sentry's soft "all clear" clicks while nothing is about
            if (this.isSentry() && this.clickCooldown <= 0 && !this.isActionLocked()) {
                this.clickCooldown = 160 + this.random.nextInt(160);
                this.playSound(ModSounds.LEAELLYN_CHIRP.get(), 0.6F, this.getVoicePitch());
            }
        }
        if (this.isBaby()) return;
        // shy: it runs from anyone walking up to it - but not from someone creeping up, or holding out its favourite food
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 14.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        boolean lure = !p.isSprinting() && (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem()));
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = p.isSprinting() && v.x * to.x + v.z * to.z > 0.0D;
        double shy = p.isCrouching() ? 1.5D : lure ? 0.0D : 5.0D;
        if (rushing && d < (this.isSentry() ? 14.0D : 10.0D) || d < shy) {
            if (this.herdSize > 1 && IndominusConfig.leaellynClanAlarm()) {
                this.raiseAlarm(p);
            } else {
                this.playAction(IndominusAction.STARTLE);
                this.flee(p, 80);
            }
        } else if (lure && d < 9.0D && !this.isPeering()) {
            this.peerAt(p, 60 + this.random.nextInt(40));
        }
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        super.fleeFrom(predator, ticks);
        if (!this.isTame() && this.alarmCooldown <= 0 && !this.isBaby()) this.raiseAlarm(predator);
    }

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

    // =========================================================================== the dodge

    /** Is it on its toes (alert, fleeing, or fighting) - ready to spring aside from a blow? */
    private boolean onItsToes() {
        return this.getFleeFrom() != null || this.isFleeing() || this.isRetreating() || this.isSoundFleeing()
                || this.getTarget() != null || this.getBehaviourState() == IndominusState.ALERT || this.isSentry();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && IndominusConfig.leaellynDodge() && this.dodgeCooldown <= 0 && !this.isBaby()
                && !this.isSleeping() && !this.isSitting() && this.onGround() && !this.isInWater()
                && source.getDirectEntity() instanceof LivingEntity attacker && source.getEntity() == attacker
                && !this.isOwnedBy(attacker) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.onItsToes()
                && this.random.nextFloat() < DODGE_CHANCE) {
            this.dodge(attacker);
            return false;
        }
        return super.hurt(source, amount);
    }

    /** Springs aside, away from {@code attacker}, and the blow misses. */
    private void dodge(LivingEntity attacker) {
        this.dodgeCooldown = 50;
        Vec3 away = this.position().subtract(attacker.position());
        away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
        Vec3 side = new Vec3(-away.z, 0.0D, away.x).scale(this.random.nextBoolean() ? 1.0D : -1.0D);
        Vec3 nv = side.scale(0.5D).add(away.scale(0.3D));
        this.setDeltaMovement(nv.x, 0.32D, nv.z);
        this.hasImpulse = true;
        this.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.6F, 1.3F);
        if (!this.isTame()) this.flee(attacker, 100);
        ModLog.debug("{} springs aside - {}'s blow misses", ModLog.who(this), ModLog.who(attacker));
    }

    // =========================================================================== fighting, calls

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    /** No roar: the contact call. */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            return;
        }
        super.playAction(action);
    }

    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the trilling contact call, or the loud alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 30 + this.random.nextInt(30);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.LEAELLYN_ALARM.get() : ModSounds.LEAELLYN_CALL.get(), 1.4F, this.getVoicePitch());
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
        if (this.dodgeCooldown > 0) this.dodgeCooldown--;
        this.tickClan();
        // the huddle: resting in the cold beside its clan-mates (or its owner's other pets) it keeps warm - and heals
        if (this.tickCount % 200 == 0 && this.isSleeping() && this.isColdHere() && this.getHealth() < this.getMaxHealth()
                && !this.level().getEntitiesOfClass(Leaellynasaura.class, this.getBoundingBox().inflate(2.5D),
                        l -> l != this && l.isSleeping() && (this.isPackmate(l) || this.isFriend(l))).isEmpty()) {
            this.heal(1.0F);
        }
    }

    /** Sentry duty: now and then it stretches its neck up and looks round. */
    public boolean wantsToLookAround() {
        if (this.sentryCooldown > 0) return false;
        this.sentryCooldown = 60 + this.random.nextInt(80);
        return true;
    }

    /**
     * Night eyes: active through the night and the long polar dark; it rests in the middle of the day - and through a
     * snowstorm, huddled with its clan, tails wrapped round. The sentry keeps watch.
     */
    @Override
    public boolean isRestTime() {
        if (this.isSentry()) return false;
        long time = this.level().getDayTime() % 24000L;
        return time > 5000L && time < 8000L || IndominusConfig.leaellynStormRest() && this.inSnowstorm();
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
        return IndominusConfig.leaellynNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.leaellynMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.leaellynAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.leaellynArmor();
    }

    // =========================================================================== breeding & the nest

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Leaellynasaura other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.LEAELLYNASAURA_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Leaellynasaura baby = ModEntities.LEAELLYNASAURA.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Leaellynasaura l && this.random.nextBoolean() ? l.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkLeaellynasauraSpawnRules(EntityType<Leaellynasaura> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                        net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.LEAELLYN_CALL.get();
            case ALERT_SNAP -> this.calling && this.alarm ? ModSounds.LEAELLYN_ALARM.get() : null;
            case CHIRP -> this.calling ? ModSounds.LEAELLYN_CALL.get() : ModSounds.LEAELLYN_CHIRP.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.LEAELLYN_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.LEAELLYN_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case SCRATCH -> this.stepType().getHitSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.LEAELLYN_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.4F;
            case CHIRP, ALERT_SNAP -> this.calling ? 1.5F : 0.6F;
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
        return this.getTarget() != null ? ModSounds.LEAELLYN_THREAT.get() : ModSounds.LEAELLYN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LEAELLYN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LEAELLYN_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 180;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.45F : 0.75F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.45F : this.isMatriarch() ? 0.94F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: the step sound of whatever block it runs over (the crunch of snow), quiet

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
        return this.stepType().getPitch() * (1.25F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return 0.05F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }
}
