package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * FEEDING BY HEIGHT: hungry (or hurt), it looks round for plant food it can reach - plant food lying on the ground
 * first, then the plants ({@link PlantFood}): at the ground, in the bushes, in the tree tops, on tall stems - each
 * rated by its diet ({@link HerbivoreDinosaur#grazeHeight()}: a grazer prefers the ground, a browser the leaves; a
 * species' own fare: {@link HerbivoreDinosaur#extraPlantAppeal}, {@link #appeal}) and by HEIGHT: only what lies inside its
 * feeding envelope ({@link HerbivoreDinosaur#feedReach}: where its real model's mouth reaches, measured by the anim
 * harness - or, for a sauropod, its body plan with rearing) and has an open side to bite from.
 * <p>
 * It then walks to the spot where its mouth reaches the plant at that height (in front of it, the right distance off -
 * a sauropod stands well back from the tree, a Microceratus right next to the fern), steers the last bit in, turns to
 * face it and eats a MEAL ({@link FeedingCycle}): the plant is synced to the client ({@link FeedTarget}), where the
 * feeding animation brings the mouth to it - down to the grass, into the bush, up into the canopy (a hadrosaur on its
 * hind legs, a Brachiosaurus rearing) - bites twice (bits of the plant fly), chews between the bites and swallows.
 * Then the plant is eaten (mobGriefing permitting: {@link PlantFood#consume}), its hunger is reset and it heals a little.
 * A plant it can't get to is left alone for a while.
 */
public class HerbivoreGrazeGoal extends Goal {
    private final HerbivoreDinosaur rex;
    @Nullable
    private BlockPos plant;
    @Nullable
    private PlantFood.Kind kind;
    @Nullable
    private ItemEntity food;
    /** Where the mouth closes on it, and where it stands to reach it. */
    private Vec3 bite = Vec3.ZERO;
    @Nullable
    private Vec3 stand;
    private int ticks;
    private int steer;
    /** Meal ticks (-1: still getting there). */
    private int meal = -1;
    private int scanCooldown;
    /** The block being rated by {@link #appeal} (for the plants that depend on their neighbours). */
    private BlockPos scanPos = BlockPos.ZERO;
    /** Plants it couldn't get to, and until when it leaves them alone (game time). */
    private final Map<Long, Long> unreachable = new HashMap<>();

    public HerbivoreGrazeGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = 30 + this.rex.getRandom().nextInt(20);
        if (!this.rex.wantsFood() && !this.rex.needsHealing() && this.rex.getRandom().nextInt(6) != 0) return false;   // (a nibble now and then)
        if (!HerbivoreDinosaur.idle(this.rex) || this.rex.isLethargic() || this.rex.isFleeing()) return false;
        long now = this.rex.level().getGameTime();
        this.unreachable.values().removeIf(t -> t < now);
        this.food = this.findFood();
        if (this.food != null) {
            this.plant = null;
            this.kind = null;
            this.bite = this.food.position().add(0.0D, 0.1D, 0.0D);
            this.stand = this.standFor(this.bite, null);
            if (this.stand != null) return true;
            this.food = null;
        }
        return this.findPlant();
    }

    @Nullable
    private ItemEntity findFood() {
        List<ItemEntity> items = this.rex.level().getEntitiesOfClass(ItemEntity.class, this.rex.getBoundingBox().inflate(14.0D, 4.0D, 14.0D),
                e -> e.isAlive() && this.rex.isFood(e.getItem()));
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : items) {
            double d = this.rex.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /**
     * How much it wants this plant (0 = not food): a species' own fare first ({@link HerbivoreDinosaur#extraPlantAppeal}),
     * then the shared table by kind and feeding height ({@link PlantFood#appeal}). Override to give a species its own
     * tastes (the Lambeosaurus' flowers and berries).
     */
    protected int appeal(BlockState state) {
        int extra = this.rex.extraPlantAppeal(state);
        if (extra > 0) return extra;
        PlantFood.Kind k = PlantFood.kindOf(state, this.rex.level(), this.scanPos);
        return k == null ? 0 : PlantFood.appeal(k, this.rex.grazeHeight());
    }

    /** Is this still food (the meal not taken from under it)? */
    private boolean stillThere() {
        if (this.food != null) return this.food.isAlive();
        if (this.plant == null) return false;
        BlockState st = this.rex.level().getBlockState(this.plant);
        this.scanPos = this.plant;
        return this.appeal(st) > 0;
    }

    /** Samples the plants round it, at every height it reaches, for the best it can get to. */
    private boolean findPlant() {
        BlockPos origin = this.rex.blockPosition();
        double top = this.rex.feedTop();
        int up = Mth.ceil(top) + 1;
        int range = Mth.clamp(10 + Mth.ceil(this.rex.getBbWidth() * 2.0F), 10, 22);
        long now = this.rex.level().getGameTime();
        BlockPos best = null;
        PlantFood.Kind bestKind = null;
        Vec3 bestBite = null;
        double bestScore = 0.0D;
        Vec3 head = this.rex.headCenter();
        for (int i = 0; i < 56; i++) {
            int dx = this.rex.getRandom().nextInt(range * 2 + 1) - range;
            int dz = this.rex.getRandom().nextInt(range * 2 + 1) - range;
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            int ground = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(ground - origin.getY()) > 4) continue;
            for (int y = ground - 2; y <= origin.getY() + up; y++) {
                BlockPos p = new BlockPos(x, y, z);
                if (this.unreachable.containsKey(p.asLong())) continue;
                BlockState st = this.rex.level().getBlockState(p);
                if (st.isAir()) continue;
                PlantFood.Kind k = PlantFood.kindOf(st, this.rex.level(), p);
                if (k == null && this.rex.extraPlantAppeal(st) <= 0) continue;
                this.scanPos = p;
                int a = this.appeal(st);
                if (a <= 0) continue;
                if (k == null) k = PlantFood.Kind.SHRUB;                       // (a species' own fare: plucked like a bush)
                Vec3 b = PlantFood.bitePoint(k, st, p, head);
                double h = b.y - Math.min(ground, origin.getY());
                if (h < -0.5D || h > top + 0.25D) continue;                     // (out of its reach, high or low)
                if (!PlantFood.exposed(this.rex.level(), p, k, this.rex.position())) continue;
                double score = a * 4.0D - (Math.abs(dx) + Math.abs(dz)) / 4.0D + this.heightPreference(h, top);
                if (score > bestScore) {
                    bestScore = score;
                    best = p;
                    bestKind = k;
                    bestBite = b;
                }
            }
        }
        if (best == null) return false;
        Vec3 st = this.standFor(bestBite, best);
        if (st == null) {
            this.unreachable.put(best.asLong(), now + 600L);
            return false;
        }
        this.plant = best;
        this.kind = bestKind;
        this.bite = bestBite;
        this.stand = st;
        return true;
    }

    /** Browsers like their food up high, grazers low (score points). */
    private double heightPreference(double h, double top) {
        double u = top > 0.1D ? Mth.clamp(h / top, 0.0D, 1.0D) : 0.0D;
        return switch (this.rex.grazeHeight()) {
            case HIGH_BROWSE -> 3.0D * u;
            case LOW_BROWSE -> 1.5D - 3.0D * Math.abs(u - 0.4D);
            case GROUND -> -2.0D * u;
        };
    }

    /**
     * Where to stand to reach a bite point: in front of it at the distance its mouth reaches at that height - on the side
     * it comes from if it can, else round it - on ground it can stand on, with room for its body. Null if nowhere.
     */
    @Nullable
    private Vec3 standFor(Vec3 b, @Nullable BlockPos plantPos) {
        Vec3 me = this.rex.position();
        double ax = me.x - b.x, az = me.z - b.z;
        double base = Math.atan2(az, ax);
        if (ax * ax + az * az < 1.0E-4D) base = this.rex.getRandom().nextDouble() * Math.PI * 2.0D;
        double[] turns = {0.0D, 0.5D, -0.5D, 1.0D, -1.0D, 1.6D, -1.6D, 2.3D, -2.3D, Math.PI};
        for (double t : turns) {
            double ang = base + t;
            double cx = Math.cos(ang), cz = Math.sin(ang);
            // the band at the ground under where it would stand
            double[] band = null;
            double sx = 0.0D, sz = 0.0D;
            int g = 0;
            double f = 0.0D;
            for (int pass = 0; pass < 2; pass++) {
                double probeF = band == null ? this.guessReach(b.y - me.y) : f;
                sx = b.x + cx * probeF;
                sz = b.z + cz * probeF;
                g = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(sx), Mth.floor(sz));
                band = this.rex.feedReach(b.y - g);
                if (band == null) break;
                f = 0.5D * (band[0] + band[1]);
            }
            if (band == null) continue;
            sx = b.x + cx * f;
            sz = b.z + cz * f;
            g = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(sx), Mth.floor(sz));
            if (Math.abs(g - me.y) > 6.0D) continue;
            BlockPos feet = BlockPos.containing(sx, g, sz);
            if (!this.rex.level().getFluidState(feet.below()).isEmpty() && !this.rex.level().getFluidState(feet.below(2)).isEmpty()) continue;   // (deep water)
            AABB box = this.rex.getBoundingBox().move(sx - me.x, g - me.y + 0.05D, sz - me.z);
            if (!this.rex.level().noCollision(this.rex, box)) continue;
            if (plantPos != null && box.intersects(new AABB(plantPos))) continue;   // (not standing in the bush it eats)
            return new Vec3(sx, g, sz);
        }
        return null;
    }

    private double guessReach(double h) {
        double[] band = this.rex.feedReach(Math.max(0.0D, h));
        if (band == null) band = this.rex.feedReach(0.0D);
        return band == null ? this.rex.getBbWidth() : 0.5D * (band[0] + band[1]);
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.steer = 0;
        this.meal = -1;
        Vec3 s = this.stand;
        if (s != null) this.rex.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.rex.getTarget() != null || this.rex.isFleeing()) return false;
        if (this.meal < 0 && !this.stillThere()) return false;
        if (this.food != null && !this.food.isAlive()) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (this.meal >= 0) return s == IndominusState.FEED && this.meal <= FeedingCycle.LENGTH;
        return s == IndominusState.IDLE && this.ticks < 320;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        Vec3 b = this.food != null ? this.food.position().add(0.0D, 0.1D, 0.0D) : this.bite;
        if (this.meal >= 0) {
            this.tickMeal(b);
            return;
        }
        Vec3 s = this.stand;
        if (s == null) return;
        this.rex.getLookControl().setLookAt(b.x, b.y, b.z, 30.0F, 40.0F);
        double dx = s.x - this.rex.getX(), dz = s.z - this.rex.getZ();
        double off = Math.sqrt(dx * dx + dz * dz);
        double tol = Math.max(0.3D, 0.12D * this.rex.getBbWidth());
        if (off > tol) {
            if (off < 2.0D + this.rex.getBbWidth() * 0.5D) {
                // the last bit: steered straight in, slowly
                this.rex.getNavigation().stop();
                this.rex.getMoveControl().setWantedPosition(s.x, s.y, s.z, IndominusRex.SPEED_WALK * 0.7D);
                if (++this.steer > 60) this.arrive(b, true);                   // (as close as it gets)
            } else if (this.ticks % 20 == 0 || this.rex.getNavigation().isDone()) {
                if (!this.rex.getNavigation().moveTo(s.x, s.y, s.z, IndominusRex.SPEED_WALK) && this.ticks > 60) this.giveUp();
            }
            return;
        }
        this.arrive(b, false);
    }

    /** At the spot: face the plant, then start the meal (or, not quite there, check it still reaches). */
    private void arrive(Vec3 b, boolean approx) {
        this.rex.getNavigation().stop();
        if (approx) {
            double dx = b.x - this.rex.getX(), dz = b.z - this.rex.getZ();
            double[] band = this.rex.feedReach(b.y - this.rex.getY());
            double d = Math.sqrt(dx * dx + dz * dz);
            if (band == null || d < band[0] - 0.6D || d > band[1] + 0.6D) {
                this.giveUp();
                return;
            }
        }
        if (!this.rex.isFacing(b.x, b.z, 12.0F)) {
            this.rex.turnBodyToward(b.x, b.z, 7.0F);
            return;
        }
        this.meal = 0;
        this.rex.setBehaviourState(IndominusState.FEED);
        this.rex.feedTarget().set(b, this.style(b));
        if (this.plant != null) ModLog.debug("{} feeds on {} {} blocks up", ModLog.who(this.rex), this.rex.level().getBlockState(this.plant).getBlock(),
                ModLog.num(b.y - this.rex.getY(), 1));
    }

    private FeedingCycle.Style style(Vec3 b) {
        if (this.kind == null) return FeedingCycle.Style.GRAZE;
        FeedingCycle.Style st = this.kind.style;
        // a low plant up on a bank at head height is plucked, not grazed
        if (st == FeedingCycle.Style.GRAZE && b.y - this.rex.getY() > 0.45D * this.rex.feedTop()) st = FeedingCycle.Style.BROWSE;
        return st;
    }

    private void giveUp() {
        if (this.plant != null) this.unreachable.put(this.plant.asLong(), this.rex.level().getGameTime() + 600L);
        this.stand = null;
        this.plant = null;
        this.food = null;
    }

    private void tickMeal(Vec3 b) {
        this.rex.getNavigation().stop();
        this.rex.getLookControl().setLookAt(b.x, b.y, b.z, 10.0F, 20.0F);
        if (!this.rex.isFacing(b.x, b.z, 6.0F)) this.rex.turnBodyToward(b.x, b.z, 1.5F);
        int event = FeedingCycle.eventAt(this.meal);
        if (event == 1) {
            this.rex.playAction(IndominusAction.TEAR);                     // the jaws close on a mouthful
            if (this.plant != null && this.rex.level() instanceof ServerLevel sl) {
                PlantFood.bite(sl, this.plant, this.rex.level().getBlockState(this.plant), b, this.rex);
            }
        } else if (event == 2) {
            this.rex.playAction(IndominusAction.CHEW);
        } else if (event == 3) {
            this.rex.playAction(IndominusAction.SWALLOW);
            this.eat();
        }
        this.meal++;
    }

    private void eat() {
        if (this.food != null) {
            ItemStack rest = this.food.getItem().copy();
            rest.shrink(1);
            if (rest.isEmpty()) this.food.discard();
            else this.food.setItem(rest);
            this.rex.onAte();
            return;
        }
        if (this.plant == null || !this.stillThere()) return;
        BlockState st = this.rex.level().getBlockState(this.plant);
        PlantFood.Kind k = PlantFood.kindOf(st, this.rex.level(), this.plant);
        ModLog.debug("{} eats {}", ModLog.who(this.rex), st.getBlock());
        if (k != null) PlantFood.consume(this.rex.level(), this.plant, st, k, this.rex);
        else if (this.rex.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
            this.rex.level().destroyBlock(this.plant, false, this.rex);     // (a species' own fare)
        }
        this.rex.onAte();
        this.rex.onGrazed(st);
    }

    @Override
    public void stop() {
        this.rex.feedTarget().clear();
        if (this.rex.getBehaviourState() == IndominusState.FEED) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.food = null;
        this.plant = null;
        this.stand = null;
        this.meal = -1;
    }
}
