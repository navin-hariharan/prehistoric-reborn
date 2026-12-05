package com.prehistoricreborn.entity.locomotion;

/**
 * Notices an animal that is getting nowhere - pushing against a trunk, wedged in a corner, nosing a fence - and
 * decides what it does about it, escalating each time it happens again soon after:
 * <ol>
 *   <li>a leap (if it can) or a sidestep toward the open side, and a new path with the obstacle marked;</li>
 *   <li>backing up a few steps, then a new path;</li>
 *   <li>backing up and stepping out the other way, then a new path;</li>
 *   <li>giving up this path (the goal that asked picks something else).</li>
 * </ol>
 * It never stands still pushing against a tree. Pure logic: fed one sample per tick (SteerTest / StuckTest drive it).
 */
public final class StuckMonitor {
    public enum Action { NONE, LEAP, SIDESTEP_LEFT, SIDESTEP_RIGHT, BACK_UP, GIVE_UP }

    private static final int WINDOW = 20;
    private final double[] xs = new double[WINDOW], zs = new double[WINDOW];
    private int filled, head;
    private int collideTicks;
    private int cooldown;
    private int level;
    private int calm;
    private boolean lastSideLeft;

    public void reset() {
        this.filled = 0;
        this.collideTicks = 0;
        this.cooldown = 0;
    }

    /** The escalation level (0 = fine). */
    public int level() {
        return this.level;
    }

    /**
     * One tick.
     *
     * @param moving    it is trying to go somewhere (a path / a wanted position, speed > 0)
     * @param speed     the speed it is trying to go at (blocks per tick)
     * @param collided  it ran into something this tick (horizontal collision, or its head against a wall)
     * @param leftOpen  room to step out to its left; {@code rightOpen} to its right
     * @param canLeap   a leap would take it past (an agile animal, a landing found)
     */
    public Action tick(double x, double z, boolean moving, double speed, boolean collided, boolean leftOpen, boolean rightOpen, boolean canLeap) {
        this.xs[this.head] = x;
        this.zs[this.head] = z;
        this.head = (this.head + 1) % WINDOW;
        if (this.filled < WINDOW) this.filled++;
        if (this.cooldown > 0) {
            this.cooldown--;
            return Action.NONE;
        }
        if (!moving || speed < 0.02D) {
            this.collideTicks = 0;
            this.filled = Math.min(this.filled, 1);
            return Action.NONE;
        }
        int oldest = (this.head - this.filled + WINDOW) % WINDOW;
        int newest = (this.head - 1 + WINDOW) % WINDOW;
        double dx = this.xs[newest] - this.xs[oldest], dz = this.zs[newest] - this.zs[oldest];
        double moved = Math.sqrt(dx * dx + dz * dz);
        int prev = (this.head - 2 + WINDOW) % WINDOW;
        double step = this.filled >= 2 ? Math.hypot(this.xs[newest] - this.xs[prev], this.zs[newest] - this.zs[prev]) : speed;
        this.collideTicks = collided && step < speed * 0.35D ? this.collideTicks + 1 : 0;
        boolean pushing = this.collideTicks >= 10;                                   // nose against a trunk for half a second
        boolean crawling = this.filled >= WINDOW && moved < Math.max(0.35D, speed * WINDOW * 0.15D);
        if (!pushing && !crawling) {
            if (++this.calm > 200) this.level = 0;
            return Action.NONE;
        }
        this.calm = 0;
        this.collideTicks = 0;
        this.filled = 0;
        this.level++;
        this.cooldown = 16;
        if (this.level == 1) {
            if (canLeap) return Action.LEAP;
            return this.side(leftOpen, rightOpen, false);
        }
        if (this.level == 2) return Action.BACK_UP;
        if (this.level == 3) {
            this.cooldown = 24;
            return this.side(leftOpen, rightOpen, true);
        }
        this.level = 0;
        return Action.GIVE_UP;
    }

    private Action side(boolean left, boolean right, boolean other) {
        boolean goLeft;
        if (left && !right) goLeft = true;
        else if (right && !left) goLeft = false;
        else goLeft = other ? !this.lastSideLeft : this.lastSideLeft;
        if (!left && !right) return Action.BACK_UP;
        this.lastSideLeft = goLeft;
        return goLeft ? Action.SIDESTEP_LEFT : Action.SIDESTEP_RIGHT;
    }
}
