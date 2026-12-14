package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.block.KairukuEggBlock;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Kairuku;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * The Kairuku's own behaviour (see {@link Kairuku}): fishing (diving after fish and squid), feeding a begging chick,
 * the huddle, the chicks' creche, keeping to the coast, the ecstatic display (the colony's braying chorus), preening and
 * mutual preening, brooding the egg on its feet, and dancing to a jukebox.
 */
public final class KairukuGoals {
    private KairukuGoals() {}

    /** Idle enough for a social behaviour: nothing to flee, fight or finish. */
    static boolean free(Kairuku k) {
        return k.getTarget() == null && !k.isFleeing() && !k.isActionLocked() && !k.isSleeping() && !k.isRetreating()
                && k.getBehaviourState() == IndominusState.IDLE;
    }

    // =========================================================================== fishing

    /**
     * Hungry (or now and then just peckish) with a fish or squid in the water nearby - or a raw fish lying about - it goes
     * for it: into the water, and under it - it flies down to the fish (Kairuku#travel steers to its quarry), stabs it with
     * the bill and swallows it whole. Pufferfish it leaves alone.
     */
    public static final class Fish extends Goal {
        private final Kairuku k;
        @Nullable
        private LivingEntity fish;
        @Nullable
        private ItemEntity item;
        private int ticks, repath, cooldown = 100;

        public Fish(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        static boolean prey(LivingEntity e) {
            return e.isAlive() && (e instanceof AbstractFish && !(e instanceof Pufferfish) || e instanceof Squid);
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!IndominusConfig.kairuFishing() || this.k.isBaby() || !free(this.k) && !(this.k.isInWater() && this.k.getTarget() == null
                    && !this.k.isFleeing()) || this.k.isBrooding()) return false;
            boolean hungry = this.k.wantsFood() || this.k.isInWater() && this.k.getRandom().nextInt(4) == 0;
            if (!hungry) {
                this.cooldown = 100;
                return false;
            }
            this.cooldown = 40;
            List<ItemEntity> items = this.k.level().getEntitiesOfClass(ItemEntity.class, this.k.getBoundingBox().inflate(10.0D, 4.0D, 10.0D),
                    i -> i.isAlive() && this.k.isFood(i.getItem()));
            if (!items.isEmpty()) {
                items.sort(Comparator.comparingDouble(i -> i.distanceToSqr(this.k)));
                this.item = items.get(0);
                this.fish = null;
                return true;
            }
            List<LivingEntity> fish = this.k.level().getEntitiesOfClass(LivingEntity.class, this.k.getBoundingBox().inflate(20.0D, 10.0D, 20.0D),
                    e -> prey(e) && e.isInWater());
            if (fish.isEmpty()) return false;
            fish.sort(Comparator.comparingDouble(e -> e.distanceToSqr(this.k)));
            this.fish = fish.get(0);
            this.item = null;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.ticks > 400 || this.k.getTarget() != null || this.k.isFleeing()) return false;
            return this.item != null ? this.item.isAlive() : this.fish != null && this.fish.isAlive() && this.fish.isInWater();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.repath = 0;
            if (this.fish != null) {
                this.k.setQuarry(this.fish);
                ModLog.debug("{} goes fishing for {}", ModLog.who(this.k), ModLog.who(this.fish));
            }
        }

        @Override
        public void stop() {
            this.k.setQuarry(null);
            this.fish = null;
            this.item = null;
            this.k.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.item != null) {
                this.k.getLookControl().setLookAt(this.item, 30.0F, 30.0F);
                if (this.k.distanceToSqr(this.item) < 1.6D * 1.6D) {
                    net.minecraft.world.item.ItemStack left = this.item.getItem().copy();   // (shrink a copy and set it back:
                    left.shrink(1);                                                        //  the change reaches the clients)
                    if (left.isEmpty()) this.item.discard();
                    else this.item.setItem(left);
                    this.swallow();
                    this.item = null;
                    return;
                }
                if (--this.repath <= 0) {
                    this.repath = 10;
                    this.k.getNavigation().moveTo(this.item, IndominusRex.SPEED_TROT);
                }
                return;
            }
            LivingEntity f = this.fish;
            if (f == null) return;
            this.k.getLookControl().setLookAt(f, 30.0F, 30.0F);
            double reach = this.k.getBbWidth() * 0.5D + 1.1D;
            if (this.k.isInWater() && this.k.distanceToSqr(f) < reach * reach) {
                if (!this.k.isActionLocked()) this.k.playAction(IndominusAction.BITE);
                if (this.k.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.BUBBLE, f.getX(), f.getY() + 0.2D, f.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.02D);
                }
                ModLog.info("{} catches {}", ModLog.who(this.k), ModLog.who(f));
                f.discard();
                this.swallow();
                this.fish = null;
                return;
            }
            // on land / wading: walk to the water by the fish; deep in it, Kairuku#travel flies straight to it
            if (!this.k.isSwimmingDeep() && --this.repath <= 0) {
                this.repath = 15;
                this.k.getNavigation().moveTo(f.getX(), f.getY(), f.getZ(), IndominusRex.SPEED_TROT);
            }
        }

        private void swallow() {
            this.k.onAte();
            this.k.playAction(IndominusAction.SWALLOW);
            this.cooldown = 60 + this.k.getRandom().nextInt(100);
        }
    }

    // =========================================================================== feeding a chick

    /** An adult that has just eaten goes to a hungry chick (its colony's: a chick begs from any adult) and feeds it. */
    public static final class FeedChick extends Goal {
        private final Kairuku k;
        @Nullable
        private Kairuku chick;
        private int ticks, cooldown = 200;

        public FeedChick(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            this.cooldown = 100;
            if (this.k.isBaby() || !free(this.k) || !this.k.hasFoodForChick() || this.k.isInWater()) return false;
            List<Kairuku> chicks = this.k.level().getEntitiesOfClass(Kairuku.class, this.k.getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                    c -> c.isBaby() && c.isAlive() && c.wantsFood() && !c.isInWater());
            if (chicks.isEmpty()) return false;
            chicks.sort(Comparator.comparingDouble(c -> c.distanceToSqr(this.k)));
            this.chick = chicks.get(0);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.chick != null && this.chick.isAlive() && this.ticks < 200 && this.k.getTarget() == null && !this.k.isFleeing();
        }

        @Override
        public void start() {
            this.ticks = 0;
        }

        @Override
        public void stop() {
            this.chick = null;
            this.k.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.ticks++;
            Kairuku c = this.chick;
            if (c == null) return;
            this.k.getLookControl().setLookAt(c, 30.0F, 30.0F);
            if (this.k.distanceToSqr(c) > 1.8D * 1.8D) {
                if (this.ticks % 10 == 1) this.k.getNavigation().moveTo(c, IndominusRex.SPEED_WALK);
                return;
            }
            this.k.getNavigation().stop();
            // the chick begs, the parent bends down and feeds it from its bill
            c.getLookControl().setLookAt(this.k, 30.0F, 30.0F);
            if (!c.isActionLocked()) c.playAction(IndominusAction.CHIRP);
            this.k.playAction(IndominusAction.NUZZLE);
            c.onAte();
            c.ageUp(60, true);
            this.k.gaveFood();
            ModLog.debug("{} feeds the chick {}", ModLog.who(this.k), ModLog.who(c));
            this.chick = null;
            this.cooldown = 600;
        }
    }

    // =========================================================================== the huddle

    /**
     * At night, in a cold biome, in snow or a storm, the colony huddles: each bird walks in toward the middle of the
     * colony (three or more birds) and stands pressed close to the others (flippers tight, head drawn in), shuffling now
     * and then. A player among the huddle is kept from freezing (Kairuku#warmPlayers).
     */
    public static final class Huddle extends Goal {
        private final Kairuku k;
        private int ticks, recheck;
        @Nullable
        private Vec3 centre;

        public Huddle(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        static boolean cold(Kairuku k) {
            Level l = k.level();
            BlockPos p = k.blockPosition();
            return l.isNight() || l.getBiome(p).value().coldEnoughToSnow(p) || l.isThundering()
                    || l.isRaining() && l.getBiome(p).value().getBaseTemperature() < 0.3F;
        }

        @Nullable
        Vec3 colonyCentre() {
            List<Kairuku> all = this.k.level().getEntitiesOfClass(Kairuku.class, this.k.getBoundingBox().inflate(14.0D, 4.0D, 14.0D),
                    o -> o.isAlive() && !o.isInWater());
            if (all.size() < 3) return null;
            double x = 0, y = 0, z = 0;
            for (Kairuku o : all) {
                x += o.getX();
                y += o.getY();
                z += o.getZ();
            }
            return new Vec3(x / all.size(), y / all.size(), z / all.size());
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.kairuColony() || this.k.isInWater() || this.k.isBrooding() || !free(this.k) && !this.k.isSleeping()
                    || this.k.getRandom().nextInt(40) != 0 || !cold(this.k)) return false;
            this.centre = this.colonyCentre();
            return this.centre != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.centre != null && this.k.getTarget() == null && !this.k.isFleeing() && !this.k.isInWater() && !this.k.isBrooding();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.recheck = 100;
            this.k.setHuddling(true);
        }

        @Override
        public void stop() {
            this.k.setHuddling(false);
            this.centre = null;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (--this.recheck <= 0) {
                this.recheck = 100;
                this.centre = cold(this.k) ? this.colonyCentre() : null;
                if (this.centre == null) return;
            }
            Vec3 c = this.centre;
            if (c == null) return;
            // in close to the middle, then stand pressed against the others; a slow shuffle now and then
            double d = this.k.position().distanceTo(c);
            double want = 0.7D + this.k.getBbWidth();
            if (d > want && this.k.getNavigation().isDone() && this.ticks % 20 == 0) {
                Vec3 to = c.add(this.k.position().subtract(c).normalize().scale(want * 0.8D));
                this.k.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_STALK);
            } else if (d <= want && this.k.getRandom().nextInt(300) == 0) {
                Vec3 side = this.k.position().subtract(c).yRot(0.6F).normalize().scale(want);
                this.k.getNavigation().moveTo(c.x + side.x, c.y, c.z + side.z, IndominusRex.SPEED_STALK);
            }
        }
    }

    // =========================================================================== the creche

    /** Chicks keep together in a creche (near the other chicks, among the adults), waddling over to the nearest one. */
    public static final class Creche extends Goal {
        private final Kairuku k;
        @Nullable
        private Kairuku other;

        public Creche(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.k.isBaby() || !free(this.k) || this.k.getRandom().nextInt(60) != 0) return false;
            List<Kairuku> chicks = this.k.level().getEntitiesOfClass(Kairuku.class, this.k.getBoundingBox().inflate(16.0D, 4.0D, 16.0D),
                    c -> c != this.k && c.isBaby() && c.isAlive());
            if (chicks.isEmpty()) return false;
            chicks.sort(Comparator.comparingDouble(c -> c.distanceToSqr(this.k)));
            this.other = chicks.get(0);
            return this.other.distanceToSqr(this.k) > 2.0D * 2.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.other != null && this.other.isAlive() && this.other.distanceToSqr(this.k) > 1.0D && !this.k.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.other != null) this.k.getNavigation().moveTo(this.other, IndominusRex.SPEED_WALK);
        }

        @Override
        public void stop() {
            this.other = null;
        }
    }

    // =========================================================================== keeping to the coast

    /** A seabird: idle far from water, the colony makes its way back to the shore (a dry spot right by the water). */
    public static final class Shore extends Goal {
        private final Kairuku k;
        @Nullable
        private BlockPos spot;
        private int cooldown = 200;

        public Shore(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        static boolean water(Level l, BlockPos p) {
            return l.getFluidState(p).is(FluidTags.WATER);
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            this.cooldown = 400 + this.k.getRandom().nextInt(400);
            if (!IndominusConfig.kairuColony() || this.k.isInWater() || this.k.isBrooding() || !free(this.k) || this.k.hasFriend() && this.k.isBaby()) {
                return false;
            }
            BlockPos me = this.k.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(me.offset(-10, -3, -10), me.offset(10, 2, 10))) {
                if (water(this.k.level(), p)) return false;                // water close by: at home
            }
            for (int r = 12; r <= 32 && this.spot == null; r += 4) {
                for (int i = 0; i < 24; i++) {
                    BlockPos p = me.offset(this.k.getRandom().nextInt(2 * r + 1) - r, this.k.getRandom().nextInt(7) - 3,
                            this.k.getRandom().nextInt(2 * r + 1) - r);
                    if (!water(this.k.level(), p)) continue;
                    // a dry, standable spot next to it
                    for (BlockPos n : new BlockPos[] {p.north(), p.south(), p.east(), p.west()}) {
                        BlockPos stand = n.above();
                        BlockState under = this.k.level().getBlockState(n);
                        if (!water(this.k.level(), n) && !under.getCollisionShape(this.k.level(), n).isEmpty()
                                && this.k.level().getBlockState(stand).getCollisionShape(this.k.level(), stand).isEmpty()) {
                            this.spot = stand.immutable();
                            break;
                        }
                    }
                    if (this.spot != null) break;
                }
            }
            return this.spot != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.spot != null && !this.k.getNavigation().isDone() && free(this.k);
        }

        @Override
        public void start() {
            if (this.spot != null) {
                ModLog.debug("{} heads back to the shore at {}", ModLog.who(this.k), this.spot.toShortString());
                this.k.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, IndominusRex.SPEED_WALK);
            }
        }

        @Override
        public void stop() {
            this.spot = null;
        }
    }

    // =========================================================================== the ecstatic display

    /**
     * Music: a jukebox playing within {@link #HEAR} blocks draws it over - it waddles up to within a few blocks of it - and
     * there it dances, facing the music, for as long as the song plays (KairukuPoser: the flippers waving out one after
     * the other, bobbing to the beat, the bill open; every bird in step, chicks too - the beat runs on the world's
     * clock). The song ending, the jukebox broken or emptied, a threat, a fight, sleep or the sea end it. Not on its egg.
     */
    public static final class Dance extends Goal {
        /** How far it hears a jukebox (blocks), and how close it goes before it dances. */
        public static final double HEAR = 16.0D, NEAR = 4.5D;
        private static final int WALK_TICKS = 600;
        private final Kairuku k;
        @Nullable
        private BlockPos jukebox;
        private int listen, check, walk, shortPaths;

        public Dance(Kairuku k) {
            this.k = k;
            this.listen = k.getRandom().nextInt(20);
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        private boolean able() {
            return this.k.isAlive() && this.k.onGround() && !this.k.isInWater() && !this.k.isBrooding() && !this.k.isPassenger()
                    && this.k.getTarget() == null && !this.k.isFleeing() && !this.k.isSleeping() && !this.k.isRetreating();
        }

        @Override
        public boolean canUse() {
            if (--this.listen > 0) return false;
            this.listen = 20;                                                   // (it listens once a second)
            if (!this.able() || !free(this.k)) return false;
            this.jukebox = Kairuku.playingJukebox(this.k.level(), this.k.position(), HEAR);
            return this.jukebox != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.jukebox != null && this.able();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.check = 20;
            this.walk = 0;
            this.shortPaths = 0;
            ModLog.debug("{} hears a jukebox at {}", ModLog.who(this.k), this.jukebox);
        }

        @Override
        public void tick() {
            BlockPos at = this.jukebox;
            if (at == null) return;
            if (--this.check <= 0) {                                            // the song still on? (once a second)
                this.check = 20;
                if (!Kairuku.jukeboxPlaying(this.k.level(), at) || this.k.distanceToSqr(Vec3.atCenterOf(at)) > HEAR * HEAR) {
                    this.jukebox = null;
                    return;
                }
            }
            Vec3 c = Vec3.atCenterOf(at);
            double d2 = this.k.distanceToSqr(c.x, this.k.getY(), c.z);
            if (!this.k.isDancing() && d2 > NEAR * NEAR && this.walk < WALK_TICKS) {
                // drawn to the music: it waddles over, a little quicker than its stroll (and dances where it got to if
                // it can get no closer: its path ended twice short of the music, or it has been on its way 30 s)
                if (this.walk == 0 || this.walk % 60 == 0 || this.k.getNavigation().isDone()) {
                    if (this.walk > 0 && this.k.getNavigation().isDone() && ++this.shortPaths >= 2) this.walk = WALK_TICKS;
                    else {
                        // (to open ground beside it: the jukebox itself is a solid block no path can end in)
                        BlockPos spot = this.spotBeside(at);
                        if (spot != null) this.k.getNavigation().moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 1.15D);
                        else this.k.getNavigation().moveTo(c.x, c.y, c.z, 1.15D);
                    }
                }
                this.walk++;
                this.k.getLookControl().setLookAt(c.x, c.y, c.z, 10.0F, 30.0F);
                return;
            }
            if (!this.k.isDancing()) {
                this.k.getNavigation().stop();
                this.k.turnBodyToward(c.x, c.z, 180.0F);
                this.k.setDancing(true);
                ModLog.debug("{} dances to the jukebox at {} ({} blocks away)", ModLog.who(this.k), at, String.format(java.util.Locale.ROOT, "%.1f", Math.sqrt(d2)));
            }
            this.k.getNavigation().stop();
            this.k.getLookControl().setLookAt(c.x, c.y + 0.5D, c.z, 10.0F, 20.0F);
        }

        /**
         * The nearest open spot (to it) within 3 blocks of the jukebox, at the jukebox's height or a step either way,
         * where it can stand: room for it, solid ground under it. Null: none (it heads for the jukebox itself).
         */
        @Nullable
        private BlockPos spotBeside(BlockPos at) {
            net.minecraft.world.level.Level level = this.k.level();
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int r = 1; r <= 3 && best == null; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;   // (this ring only)
                        for (int dy = -1; dy <= 1; dy++) {
                            p.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
                            if (!level.isLoaded(p) || !standable(level, p)) continue;
                            double d = this.k.distanceToSqr(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
                            if (d < bestD) {
                                bestD = d;
                                best = p.immutable();
                            }
                        }
                    }
                }
            }
            return best;
        }

        private static boolean standable(net.minecraft.world.level.Level level, BlockPos p) {
            BlockPos below = p.below(), head = p.above();
            return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty()
                    && level.getBlockState(head).getCollisionShape(level, head).isEmpty()
                    && level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP);
        }

        @Override
        public void stop() {
            if (this.k.isDancing()) ModLog.debug("{} stops dancing", ModLog.who(this.k));
            this.jukebox = null;
            this.k.setDancing(false);
            this.k.getNavigation().stop();
        }
    }

    /**
     * Now and then an adult gives the ecstatic display - head and bill thrown to the sky, flippers spread, the long
     * braying call - to its mate, if it is close (both display, facing each other), or to the colony; it is catching:
     * others nearby often answer a moment later, and a chorus rolls through the colony.
     */
    public static final class Display extends Goal {
        private final Kairuku k;
        private int ticks;
        @Nullable
        private Kairuku mate;

        public Display(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        /** Another bird's display: the others near by may answer it in a moment (Kairuku#promptDisplay). */
        public static void answer(Kairuku from) {
            for (Kairuku o : from.level().getEntitiesOfClass(Kairuku.class, from.getBoundingBox().inflate(16.0D, 4.0D, 16.0D),
                    o -> o != from && o.isAlive() && !o.isBaby() && !o.isInWater())) {
                if (o.getRandom().nextFloat() < 0.4F) o.promptDisplay(10 + o.getRandom().nextInt(40));
            }
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.kairuColony() || this.k.isBaby() || this.k.isInWater() || this.k.isBrooding()) return false;
            if (!this.k.displayDue() || !free(this.k)) return false;
            this.k.promptDisplay(-(1200 + this.k.getRandom().nextInt(2400)));
            List<Kairuku> mates = this.k.level().getEntitiesOfClass(Kairuku.class, this.k.getBoundingBox().inflate(4.0D, 2.0D, 4.0D),
                    o -> o != this.k && o.isAlive() && !o.isBaby() && this.k.oppositeSex(o) && free(o));
            this.mate = mates.isEmpty() ? null : mates.get(0);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < IndominusAction.FRILL_DISPLAY.duration && this.k.getTarget() == null && !this.k.isFleeing();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.k.getNavigation().stop();
            if (this.mate != null) {
                this.k.turnBodyToward(this.mate.getX(), this.mate.getZ(), 180.0F);
                this.mate.turnBodyToward(this.k.getX(), this.k.getZ(), 180.0F);
                this.mate.getNavigation().stop();
                this.mate.playAction(IndominusAction.FRILL_DISPLAY);
                ModLog.debug("{} and its mate {} display to each other", ModLog.who(this.k), ModLog.who(this.mate));
            }
            this.k.playAction(IndominusAction.FRILL_DISPLAY);
            if (this.k.getRandom().nextInt(3) != 0) answer(this.k);
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.mate != null) this.k.getLookControl().setLookAt(this.mate, 30.0F, 30.0F);
        }

        @Override
        public void stop() {
            this.mate = null;
        }
    }

    // =========================================================================== preening

    /**
     * It preens - its own feathers (the breast, under the flippers), or, with a partner close by (its mate first), each
     * other: they waddle up, face each other and nibble at each other's neck and head (allopreening).
     */
    public static final class Preen extends Goal {
        private final Kairuku k;
        private int cooldown, ticks;
        @Nullable
        private Kairuku partner;

        public Preen(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            this.cooldown = 400 + k.getRandom().nextInt(800);
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            if (!IndominusConfig.kairuColony() || this.k.isInWater() || this.k.isBrooding() || !free(this.k)) return false;
            this.cooldown = 600 + this.k.getRandom().nextInt(1200);
            List<Kairuku> near = this.k.level().getEntitiesOfClass(Kairuku.class, this.k.getBoundingBox().inflate(6.0D, 2.0D, 6.0D),
                    o -> o != this.k && o.isAlive() && o.isBaby() == this.k.isBaby() && free(o) && !o.isInWater());
            near.sort(Comparator.comparingDouble((Kairuku o) -> this.k.oppositeSex(o) ? 0 : 1).thenComparingDouble(o -> o.distanceToSqr(this.k)));
            this.partner = !near.isEmpty() && this.k.getRandom().nextBoolean() ? near.get(0) : null;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < 140 && this.k.getTarget() == null && !this.k.isFleeing()
                    && (this.partner == null || this.partner.isAlive() && this.partner.getTarget() == null);
        }

        @Override
        public void start() {
            this.ticks = 0;
            if (this.partner == null) {
                this.k.getNavigation().stop();
                this.k.playAction(IndominusAction.GROOM);
                this.ticks = 80;                                          // (just the one bout)
            }
        }

        @Override
        public void tick() {
            this.ticks++;
            Kairuku p = this.partner;
            if (p == null) return;
            this.k.getLookControl().setLookAt(p, 30.0F, 30.0F);
            double d = this.k.distanceToSqr(p);
            double close = this.k.getBbWidth() + 0.6D;
            if (d > close * close) {
                if (this.ticks % 10 == 1) this.k.getNavigation().moveTo(p, IndominusRex.SPEED_WALK);
                if (this.ticks > 80) this.ticks = 140;                   // (it never got there)
                return;
            }
            this.k.getNavigation().stop();
            p.getNavigation().stop();
            this.k.turnBodyToward(p.getX(), p.getZ(), 20.0F);
            p.turnBodyToward(this.k.getX(), this.k.getZ(), 20.0F);
            if (!this.k.isActionLocked() && this.ticks % 45 == 0) {
                this.k.playAction(IndominusAction.NUZZLE);
                if (!p.isActionLocked()) p.playAction(this.k.getRandom().nextBoolean() ? IndominusAction.NUZZLE : IndominusAction.GROOM);
                if (this.k.level() instanceof ServerLevel sl && this.k.oppositeSex(p) && this.k.getRandom().nextInt(3) == 0) {
                    sl.sendParticles(ParticleTypes.HEART, (this.k.getX() + p.getX()) / 2, this.k.getY() + this.k.getBbHeight() + 0.2D,
                            (this.k.getZ() + p.getZ()) / 2, 1, 0.2D, 0.1D, 0.2D, 0.0D);
                }
            }
        }

        @Override
        public void stop() {
            this.partner = null;
        }
    }

    // =========================================================================== brooding the egg on its feet

    /**
     * A Kairuku egg near by: an adult (the pair take turns: one broods while the other goes to sea) stands on it - the egg
     * on its feet, the belly fold let down over it - for a long spell (longer at night), turning it now and then with its
     * bill; brooded, it hatches sooner. Anything that comes close gets the threat call; it leaves the egg only for a fight
     * or a flight (or when its spell is over and another bird takes over).
     */
    public static final class Brood extends Goal {
        private final Kairuku k;
        @Nullable
        private BlockPos egg;
        private int ticks, spell, cooldown = 200, threatCooldown;

        public Brood(Kairuku k) {
            this.k = k;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean isEgg(BlockPos p) {
            return this.k.level().getBlockState(p).getBlock() instanceof KairukuEggBlock;
        }

        private boolean taken(BlockPos p) {
            return !this.k.level().getEntitiesOfClass(Kairuku.class, new net.minecraft.world.phys.AABB(p).inflate(0.6D),
                    o -> o != this.k && o.isBrooding()).isEmpty();
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            this.cooldown = 100;
            if (!IndominusConfig.kairuBrooding() || this.k.isBaby() || this.k.isInWater() || !free(this.k) && !this.k.isHuddling()) return false;
            BlockPos known = this.k.getNestPos();
            BlockPos found = known != null && this.isEgg(known) && !this.taken(known) ? known : null;
            if (found == null) {
                BlockPos me = this.k.blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(me.offset(-10, -2, -10), me.offset(10, 2, 10))) {
                    if (this.isEgg(p) && !this.taken(p)) {
                        found = p.immutable();
                        break;
                    }
                }
            }
            if (found == null) {
                this.cooldown = 400 + this.k.getRandom().nextInt(400);
                return false;
            }
            this.egg = found;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.egg != null && this.isEgg(this.egg) && this.ticks < this.spell && this.k.getTarget() == null && !this.k.isFleeing()
                    && !this.k.isInWater();
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.spell = (this.k.level().isNight() ? 2400 : 1200) + this.k.getRandom().nextInt(1200);
            this.k.setNestPos(this.egg);
            ModLog.debug("{} goes to brood its egg at {}", ModLog.who(this.k), this.egg.toShortString());
        }

        @Override
        public void stop() {
            this.k.setBrooding(false);
            if (this.k.getBehaviourState() == IndominusState.NEST) this.k.setBehaviourState(IndominusState.IDLE);
            this.egg = null;
            this.cooldown = 300 + this.k.getRandom().nextInt(300);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            BlockPos e = this.egg;
            if (e == null) return;
            this.ticks++;
            Vec3 c = Vec3.atBottomCenterOf(e);
            double d = this.k.position().multiply(1, 0, 1).distanceTo(c.multiply(1, 0, 1));
            if (d > 0.35D) {
                this.k.setBrooding(false);
                if (this.ticks % 10 == 1) this.k.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK);
                if (d < 1.2D && this.k.getNavigation().isDone()) {
                    this.k.getMoveControl().setWantedPosition(c.x, c.y, c.z, IndominusRex.SPEED_STALK);
                }
                if (this.ticks > 400 && d > 1.5D) this.ticks = this.spell;          // (it can't get to it)
                return;
            }
            // on the egg: the egg on its feet
            this.k.getNavigation().stop();
            this.k.setBrooding(true);
            if (this.k.getBehaviourState() == IndominusState.IDLE) this.k.setBehaviourState(IndominusState.NEST);
            if (this.ticks % 300 == 0 && !this.k.isActionLocked()) this.k.playAction(IndominusAction.EGG_NUDGE);
            // the warmth of the brood patch: it hatches sooner
            if (this.ticks % 200 == 0 && this.k.level() instanceof ServerLevel sl) {
                BlockState s = sl.getBlockState(e);
                if (s.getBlock() instanceof KairukuEggBlock && sl.getRandom().nextInt(2) == 0) s.randomTick(sl, e, sl.getRandom());
            }
            // an intruder close by: the threat call, the bill toward it - but it stays on the egg
            if (this.threatCooldown > 0) this.threatCooldown--;
            if (this.threatCooldown <= 0 && this.ticks % 20 == 0) {
                for (LivingEntity o : this.k.level().getEntitiesOfClass(LivingEntity.class, this.k.getBoundingBox().inflate(4.0D, 2.0D, 4.0D),
                        o -> o != this.k && o.isAlive() && !(o instanceof Kairuku) && !(o instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    this.k.getLookControl().setLookAt(o, 30.0F, 30.0F);
                    if (!this.k.isActionLocked()) this.k.playAction(IndominusAction.HISS);
                    this.threatCooldown = 100;
                    break;
                }
            }
        }
    }
}
