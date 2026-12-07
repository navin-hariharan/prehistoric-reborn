package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The shared HADROSAUR brain (Parasaurolophus first; the Corythosaurus, Lambeosaurus and Edmontosaurus extend it too):
 * the {@link HerbivoreDinosaur herbivore} (grazing, herds, keeping watch, defending its calves, imprinting) as a
 * duck-bill lives it - an animal that RUNS rather than fights. Its model is built on the hadrosaur rig
 * (tools/model_generator/hadrosaur_rig.py + HadrosaurModel.java.tpl: on four legs to graze and walk, up on two to run,
 * to call and to browse high - the model does that on its own from the gait and the actions below).
 * <ul>
 *   <li><b>The ALARM CALL</b> ({@link #soundAlarm}): the first to spot a predator rears up and sounds its crest - a
 *       long, low note that carries a long way ({@link #alarmRadius()}): its herd and every other plant-eater within
 *       range take flight (the big ones that stand their ground turn to face the danger), vanilla animals scatter, and
 *       players far off are told where the call came from. A predator already close gets a short honk on the run.</li>
 *   <li><b>The stampede</b> ({@link HadrosaurStampedeGoal}): the herd runs together on its hind legs, in one direction,
 *       knocking over whatever is in its way - people and smaller animals bowled aside and hurt, flowers, crops,
 *       saplings, fences trampled (mobGriefing permitting) - Jurassic Park's Gallimimus flock, the Fallen Kingdom
 *       eruption. A long chase tires it: exhausted, it slows to a trot (that's when the hunters catch up - The Lost
 *       World's round-up).</li>
 *   <li><b>Fighting back</b>: a big predator is fled, but something small that attacks it (a raptor, a wolf, a
 *       player) gets the tail swung into it from behind, a backward kick from the side, and in front the rearing strike
 *       - up on its hind legs and down on it with the fore feet.</li>
 *   <li><b>Herd calls</b>: a herd keeps in touch with contact calls; one that strays calls and the leader answers.</li>
 *   <li><b>Mixed herds</b> (Jurassic World's Gyrosphere valley): one without a herd of its own joins whatever other
 *       herd of plant-eaters is near and follows its leader.</li>
 *   <li><b>Prey</b>: the staple of the big hunters - a hungry Allosaurus, T. rex, Carnotaurus... takes an adult;
 *       raptors take a lone or weak one (Jurassic Park III's herd and the raptors).</li>
 *   <li>It browses low trees on its hind legs as well as grazing, drinks at rivers and swims.</li>
 * </ul>
 * To plug in a hadrosaur: extend this as the Parasaurolophus does (stats, variants, sounds - {@link #alarmSound()} and
 * {@link #callSound()} for the calls, {@link #isSoundingAlarm()} in soundFor(ROAR)), and override {@link #alarmRadius},
 * {@link #standsAgainst}, {@link #joinsMixedHerds}, {@link #mixedHerdWeight}, {@link #trampleDamage} if it differs.
 */
public abstract class HadrosaurDinosaur extends HerbivoreDinosaur {

    /** Re-alarm only this often (ticks): a herd's alarm doesn't echo round forever. */
    private int hadroAlarmCooldown;
    /** Set while the alarm call's ROAR is being played (soundFor(ROAR) then gives the alarm sound). */
    private boolean soundingAlarm;
    private int contactCooldown = 400;
    private int answerIn;
    @Nullable
    private HerbivoreDinosaur mixedLeader;
    private int mixedCheckAt;
    /** Who it has bowled over recently (no hitting the same one every tick). */
    private final Map<UUID, Long> trampled = new HashMap<>();

    protected HadrosaurDinosaur(EntityType<? extends IndominusRex> type, Level level) {
        super(type, level);
    }

    // =========================================================================== species hooks

    /** The far-carrying alarm call (the crest's long note). */
    protected abstract SoundEvent alarmSound();

    /** The herd's contact call. */
    protected abstract SoundEvent callSound();

    /** How far its alarm call sets plant-eaters running (blocks); players are told up to twice as far. */
    public double alarmRadius() {
        return IndominusConfig.hadrosaurAlarmRadius();
    }

    /** It fights this attacker instead of running: something well under its size, when it isn't badly hurt. */
    public boolean standsAgainst(LivingEntity e) {
        if (this.isBaby() || this.isLethargic() || this.getHealth() < this.getMaxHealth() * 0.4F) return false;
        return e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.45F;
    }

    /** Without a herd of its own, it joins other plant-eaters (the Gyrosphere valley's mixed herds). */
    public boolean joinsMixedHerds() {
        return true;
    }

    /** Damage to whatever it bowls over in a stampede. */
    public float trampleDamage() {
        return 3.0F;
    }

    /** True while its alarm ROAR plays: soundFor(ROAR) should give {@link #alarmSound()}. */
    protected boolean isSoundingAlarm() {
        return this.soundingAlarm;
    }

    // =========================================================================== the herbivore hooks: it runs

    @Override
    public boolean fleesFromPredators() {
        return true;
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.TAIL_SWING;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    @Override
    public int browseReach() {
        return 4;
    }

    @Override
    public int maxHerdSize() {
        return 14;
    }

    @Override
    public double herdRadius() {
        return 16.0D;
    }

    /** Keen eyes on a tall head: it sees danger coming from further than most. */
    @Override
    public double watchRange() {
        return 32.0D;
    }

    /** Runs - unless a small attacker it has been hurt by is worth seeing off. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (!this.level().isClientSide() && predator.isAlive() && this.isEnemy(predator) && this.standsAgainst(predator)) {
            this.engage(predator, 600);
            return;
        }
        super.fleeFrom(predator, ticks);
    }

    /**
     * The staple of the big hunters: its calves for anything bigger; an adult for a hungry hunter of at least ~60 % of
     * its size, or one that is alone or weak; raptors and other small hunters only take a lone or weak adult.
     */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        if (predator.isHerbivore() || predator.isBaby()) return false;
        if (this.isBaby()) return dwarfs(predator, this);
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = predator.getBbWidth() * predator.getBbHeight();
        boolean weak = this.getHealth() < this.getMaxHealth() * 0.5F;
        boolean alone = this.herdSize(20.0D) <= 1;
        if (theirs >= mine * 0.6F) return predator.isHungry() || weak || alone;
        return theirs >= mine * 0.12F && predator.isHungry() && (weak || alone);
    }

    // =========================================================================== the alarm call

    /** A frightening sound (no hunter seen): a short honk on the run - the herd hears it (SoundFrightGoal sets it off). */
    @Override
    public void soundAlarmCall() {
        this.playSound(this.isBaby() ? this.callSound() : this.alarmSound(), this.isBaby() ? 1.0F : 3.0F, 1.1F + this.random.nextFloat() * 0.1F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.CHIRP, true);
    }

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (!this.isBaby() && this.hadroAlarmCooldown <= 0) this.soundAlarm(predator);
        super.onPredatorSpotted(predator);
    }

    /**
     * The crest's alarm: with the predator still some way off it rears up and calls (the full ROAR); close by it honks
     * on the run. Every plant-eater within {@link #alarmRadius()} is warned (the timid run, the big ones face it),
     * vanilla animals scatter, players within twice the range are told where the call came from.
     */
    public void soundAlarm(LivingEntity predator) {
        if (this.level().isClientSide() || !(this.level() instanceof ServerLevel sl)) return;
        this.hadroAlarmCooldown = 400;
        double r = this.alarmRadius();
        ModLog.info("{} sounds the ALARM CALL (predator {}, radius {})", ModLog.who(this), ModLog.who(predator), (int) r);
        if (this.distanceToSqr(predator) > 12.0D * 12.0D && this.onGround() && !this.isInWater() && !this.isActionLocked()) {
            this.soundingAlarm = true;
            this.playAction(IndominusAction.ROAR);
            this.soundingAlarm = false;
        } else {
            this.playSound(this.alarmSound(), 6.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        sl.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + this.getBbHeight() + 0.6D, this.getZ(), 5, 0.6D, 0.3D, 0.6D, 1.0D);
        // every plant-eater in earshot: the herd and the mixed herd run, the big ones that stand their ground face it
        for (HerbivoreDinosaur h : sl.getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(r, 16.0D, r),
                h -> h != this && h.isAlive())) {
            if (h instanceof HadrosaurDinosaur other) other.hadroAlarmCooldown = Math.max(other.hadroAlarmCooldown, 300);
            if (h.fleesFromPredators() || h.isBaby()) {
                h.fleeFrom(predator, 160);
            } else {
                h.watch(predator);
            }
        }
        // vanilla animals bolt too
        double rv = r * 0.5D;
        for (Animal a : sl.getEntitiesOfClass(Animal.class, this.getBoundingBox().inflate(rv, 8.0D, rv),
                a -> a.isAlive() && !(a instanceof IndominusRex) && !(a instanceof TamableAnimal t && t.isTame()))) {
            Vec3 to = DefaultRandomPos.getPosAway(a, 16, 7, predator.position());
            if (to != null) a.getNavigation().moveTo(to.x, to.y, to.z, 1.6D);
        }
        // and players hear it from far away
        if (!IndominusConfig.hadrosaurAlarmMessages()) return;
        double rp = r * 2.0D;
        for (ServerPlayer p : sl.players()) {
            if (p.isSpectator() || p.distanceToSqr(this) > rp * rp || p.distanceToSqr(this) < 6.0D * 6.0D) continue;
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.hadrosaur.alarm", this.getDisplayName(),
                    Component.translatable("direction.prehistoricreborn." + compass(p.position(), this.position()))), true);
        }
    }

    /** Compass direction (n, ne, e, ...) from one point to another (Minecraft: north is -z). */
    static String compass(Vec3 from, Vec3 to) {
        double ang = Math.toDegrees(Math.atan2(to.x - from.x, -(to.z - from.z)));
        int i = Mth.positiveModulo((int) Math.round(ang / 45.0D), 8);
        return new String[] {"n", "ne", "e", "se", "s", "sw", "w", "nw"}[i];
    }

    // =========================================================================== fighting back: tail, kick, rearing strike

    /** Up close, it has no horns to butt with: in front it rears and strikes (STOMP), to the side it kicks. */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isBaby()) {
            action = this.isFacing(target.getX(), target.getZ(), 50.0F) ? IndominusAction.STOMP : IndominusAction.CLAW_SWIPE;
        }
        super.startAttack(action, target);
    }

    /** No claws to swipe with (its CLAW_SWIPE is the kick). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.CLAW_SWIPE) {                    // the kick: a hind foot driven back / to the side
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 2.0D + 3.0D * s + target.getBbWidth() * 0.5D
                    && !this.inArc(target, 8.0D, 45.0F, false)) {
                this.hurtOne(target, 1.1F, 2.5F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== herds: contact calls, mixed herds

    /** Its own herd's leader; with no herd of its own, the leader of another plant-eaters' herd nearby. */
    @Override
    @Nullable
    public HerbivoreDinosaur getHerdLeader() {
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own != null || this.isBaby() || !this.joinsMixedHerds()) return own;
        if (this.tickCount >= this.mixedCheckAt || this.mixedLeader != null && !this.mixedLeader.isAlive()) {
            this.mixedCheckAt = this.tickCount + 200 + this.random.nextInt(40);
            this.mixedLeader = null;
            if (this.herdSize(32.0D) <= 1) {
                double best = Double.MAX_VALUE;
                for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(40.0D, 12.0D, 40.0D),
                        h -> h != this && h.isAlive() && !h.isBaby() && !this.isSameSpecies(h)
                                && !(h instanceof HadrosaurDinosaur hd && hd.getBornAt() >= this.getBornAt()))) {
                    HerbivoreDinosaur lead = h.getHerdLeader();
                    HerbivoreDinosaur pick = lead != null && lead != this ? lead : h;
                    double d = this.distanceToSqr(pick) * this.mixedHerdWeight(pick);
                    if (d < best) {
                        best = d;
                        this.mixedLeader = pick;
                    }
                }
            }
        }
        return this.mixedLeader;
    }

    /**
     * How it ranks another species' herd to join (its distance squared is multiplied by this: lower = preferred).
     * Duck-bills run together first (Jurassic Park III's mixed Parasaurolophus / Corythosaurus herds), any other
     * plant-eaters' herd after.
     */
    protected double mixedHerdWeight(HerbivoreDinosaur leader) {
        return leader instanceof HadrosaurDinosaur ? 0.25D : 1.0D;
    }

    public boolean inMixedHerd() {
        return this.mixedLeader != null && this.mixedLeader.isAlive();
    }

    private void tickCalls() {
        if (this.answerIn > 0 && --this.answerIn == 0 && !this.isActionLocked()) this.playAction(IndominusAction.RUMBLE, true);   // the answer
        if (--this.contactCooldown > 0 || this.isBaby() || !idle(this)) return;
        this.contactCooldown = 1200 + this.random.nextInt(1200);              // a contact call every minute or two, not every few seconds
        HerbivoreDinosaur leader = super.getHerdLeader();
        if (leader == null) return;
        boolean strayed = this.distanceToSqr(leader) > this.herdRadius() * this.herdRadius() * 2.25D;
        if (strayed || this.random.nextInt(3) == 0) {
            this.playAction(IndominusAction.RUMBLE);                          // the contact call (callSound)
            if (leader instanceof HadrosaurDinosaur hl && hl.answerIn <= 0) hl.answerIn = 25 + this.random.nextInt(20);
        }
    }

    // =========================================================================== the stampede

    /** Running for its life, it knocks over what is in its way: people and smaller animals, plants, fences. */
    private void trample() {
        if (this.isBaby() || !this.isFleeing() || this.getDeltaMovement().horizontalDistanceSqr() < 0.04D || this.tickCount % 3 != 0) return;
        Vec3 dir = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize();
        AABB box = this.getBoundingBox().move(dir.scale(this.getBbWidth() * 0.6D)).inflate(0.3D, 0.0D, 0.3D);
        long now = this.level().getGameTime();
        List<LivingEntity> hit = this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && e.isAlive() && !(e instanceof HerbivoreDinosaur) && !this.sparedBySplash(e)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                        && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.5F);
        for (LivingEntity e : hit) {
            Long last = this.trampled.get(e.getUUID());
            if (last != null && now - last < 20) continue;
            this.trampled.put(e.getUUID(), now);
            Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale(e.position().subtract(this.position()).dot(new Vec3(-dir.z, 0, dir.x)) >= 0 ? 1 : -1);
            e.hurt(this.damageSources().mobAttack(this), this.trampleDamage());
            e.push(dir.x * 0.6D + side.x * 0.5D, 0.35D, dir.z * 0.6D + side.z * 0.5D);
            e.hurtMarked = true;
            ModLog.debug("{} bowls over {} in the stampede", ModLog.who(this), ModLog.who(e));
        }
        if (now % 200 == 0) this.trampled.values().removeIf(t -> now - t > 100);
        if (!IndominusConfig.hadrosaurTrample() || !IndominusConfig.smashBlocks()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        int broken = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX) && broken < 6; x++) {
            for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ) && broken < 6; z++) {
                for (int y = Mth.floor(this.getY()); y <= Mth.floor(this.getY()) + 1 && broken < 6; y++) {
                    m.set(x, y, z);
                    if (tramples(this.level().getBlockState(m)) && this.level().destroyBlock(m, true, this)) broken++;
                }
            }
        }
    }

    /** What a stampede knocks over: plants, crops, saplings, fences and gates. */
    protected static boolean tramples(BlockState s) {
        return s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || s.is(BlockTags.CROPS) || s.is(BlockTags.FENCES)
                || s.is(BlockTags.FENCE_GATES) || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN)
                || s.is(Blocks.LARGE_FERN) || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.DEAD_BUSH);
    }

    // =========================================================================== goals & ticking

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new HadrosaurStampedeGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.hadroAlarmCooldown > 0) this.hadroAlarmCooldown--;
        this.tickCalls();
        this.trample();
        // asleep or resting with a predator about? (the herd's watch wakes it: keepWatch in HerbivoreDinosaur)
        if (this.isFleeing() && this.getBehaviourState() == IndominusState.REST) this.setBehaviourState(IndominusState.IDLE);
    }
}
